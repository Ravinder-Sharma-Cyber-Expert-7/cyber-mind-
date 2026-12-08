package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.firebase.AppCheckStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

enum class AiModelOption(
    val id: String,
    val label: String,
    val provider: String,
    val isOpenAi: Boolean
) {
    GEMINI_4_HYDROGEN("gemini-4-hydrogen", "Gemini AI (Pro)", "Gemini", false),
    GEMINI_38_FLASH("gemini-3.8-flash", "Gemini AI (Fast)", "Gemini", false),
    GEMINI_35_LITE("gemini-3.5-flash-lite", "Gemini AI (Lite)", "Gemini", false),
    CHATGPT_4O_MINI("gpt-4o-mini", "ChatGPT 4o-mini", "ChatGPT", true),
    CHATGPT_4O("gpt-4o", "ChatGPT 4o", "ChatGPT", true)
}

data class AiHealthResult(
    val ok: Boolean,
    val appCheckProvider: String,
    val appCheckTokenOk: Boolean,
    val latencyMs: Long,
    val summary: String,
    val errorDetail: String? = null
)

object DualAiRouter {

    private const val TAG = "DualAiRouter"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private const val STUDY_SYSTEM_PROMPT =
        "You are Cyber Mind AI Helpdesk, a clean, expert study assistant built for students of Cyber Mind Academy (founded by Ravinder Sharma). " +
            "Help students master Cyber Security, Ethical Hacking (strictly authorized local lab & defensive education), AI Engineering, Python, Kotlin, Web Development, Linux, exam preparation, and clean code snippets. " +
            "Reply clearly and concisely in the student's preferred language (English, Hindi, Hinglish, Urdu, Punjabi, Marathi, or any requested language) with structured steps."

    private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
    private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_PHRASES = listOf(
        "unavailable", "overloaded", "high demand", "resource exhausted",
        "resource_exhausted", "quota", "rate limit", "too many requests",
        "deadline exceeded", "timed out", "timeout", "connection reset", "unable to resolve host"
    )

    private val okHttp by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun isOpenAiConfigured(): Boolean {
        val key = BuildConfig.OPENAI_API_KEY.trim()
        return key.isNotEmpty() &&
            key != "OPENAI_API_KEY_NOT_SET" &&
            !key.startsWith("MY_")
    }

    private fun createGeminiModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(STUDY_SYSTEM_PROMPT) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val defaultPrimaryModel by lazy {
        createGeminiModel(AiModelOption.GEMINI_4_HYDROGEN.id, ThinkingLevel.LOW)
    }

    private val defaultFlashModel by lazy {
        createGeminiModel(AiModelOption.GEMINI_38_FLASH.id, ThinkingLevel.LOW)
    }

    private val defaultFallbackModel by lazy {
        createGeminiModel(AiModelOption.GEMINI_35_LITE.id, ThinkingLevel.MINIMAL)
    }

    private fun modelFor(option: AiModelOption): GenerativeModel = when (option) {
        AiModelOption.GEMINI_4_HYDROGEN -> defaultPrimaryModel
        AiModelOption.GEMINI_38_FLASH -> defaultFlashModel
        AiModelOption.GEMINI_35_LITE -> defaultFallbackModel
        else -> defaultPrimaryModel
    }

    private fun fullErrorChain(error: Throwable): String =
        generateSequence<Throwable>(error) { it.cause }
            .take(6)
            .joinToString(" -> ") { "${it.javaClass.simpleName}: ${it.message.orEmpty()}" }

    private fun isAppCheckFailure(error: Throwable): Boolean {
        val chain = fullErrorChain(error).lowercase()
        return "app check" in chain ||
            "appcheck" in chain ||
            "recaptcha" in chain ||
            "attestation" in chain ||
            ("403" in chain && "permission" !in chain)
    }

    private fun isTransientGeminiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is IOException) return true
        val chain = fullErrorChain(e).lowercase()
        if (isAppCheckFailure(e) || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(chain)) return false
        if (e is ServerException) {
            return TRANSIENT_HTTP_REGEX.containsMatchIn(chain) ||
                TRANSIENT_PHRASES.any { it in chain }
        }
        return TRANSIENT_HTTP_REGEX.containsMatchIn(chain) ||
            TRANSIENT_PHRASES.any { it in chain }
    }

    /**
     * Gemini startChat() strictly requires history to start with a "user" turn, strictly alternate
     * user -> model -> user -> model, and end with a "model" turn before sendMessageStream() sends
     * the new user prompt. Passing a leading welcome ("model") turn causes HTTP 400 / InvalidStateException.
     */
    private fun sanitizeGeminiHistory(history: List<Pair<Boolean, String>>): List<Content> {
        val cleaned = mutableListOf<Pair<Boolean, String>>()
        for ((isUser, rawText) in history) {
            val text = rawText.trim()
            if (text.isEmpty()) continue
            if (cleaned.isEmpty()) {
                if (!isUser) continue
                cleaned.add(true to text)
            } else {
                val lastIsUser = cleaned.last().first
                if (lastIsUser == isUser) {
                    cleaned[cleaned.lastIndex] = isUser to text
                } else {
                    cleaned.add(isUser to text)
                }
            }
        }
        if (cleaned.isNotEmpty() && cleaned.last().first) {
            cleaned.removeAt(cleaned.lastIndex)
        }
        return cleaned.map { (isUser, text) ->
            content(if (isUser) "user" else "model") { text(text) }
        }
    }

    suspend fun generateReply(
        prompt: String,
        modelOption: AiModelOption,
        languageCode: String,
        history: List<Pair<Boolean, String>> = emptyList(),
        onStreamChunk: (String) -> Unit = {}
    ): String {
        val fullPrompt = "[Preferred language: $languageCode]\n$prompt"
        if (modelOption.isOpenAi) {
            if (!isOpenAiConfigured()) {
                throw IllegalStateException(
                    "ChatGPT (OpenAI) key is not set yet. Add OPENAI_API_KEY in the Secrets panel in AI Studio, or switch to Gemini AI."
                )
            }
            val openAiReply = callOpenAiChat(
                modelId = modelOption.id,
                systemPrompt = STUDY_SYSTEM_PROMPT,
                history = history,
                userPrompt = fullPrompt
            )
            onStreamChunk(openAiReply)
            return openAiReply
        }

        val primary = modelFor(modelOption)
        val fallback = defaultFallbackModel
        val geminiHistory = sanitizeGeminiHistory(history)

        suspend fun runModel(model: GenerativeModel): String {
            val buffer = StringBuilder()
            if (geminiHistory.isEmpty()) {
                model.generateContentStream(fullPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onStreamChunk(buffer.toString())
                    }
                }
            } else {
                val chat = model.startChat(history = geminiHistory)
                chat.sendMessageStream(fullPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onStreamChunk(buffer.toString())
                    }
                }
            }
            return buffer.toString().trim()
        }

        return try {
            val primaryReply = withTimeout(PRIMARY_TIMEOUT_MS) { runModel(primary) }
            if (primaryReply.isNotBlank() || modelOption == AiModelOption.GEMINI_35_LITE) {
                primaryReply
            } else {
                Log.w(TAG, "Primary Gemini model returned empty text; failing over to flash-lite")
                withTimeout(FALLBACK_TIMEOUT_MS) { runModel(fallback) }
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out; failing over to flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runModel(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val chain = fullErrorChain(e)
            Log.e(TAG, "Gemini primary call failed [${modelOption.id}]: $chain", e)
            if (isAppCheckFailure(e)) {
                val provider = AppCheckStatus.activeProviderLabel
                throw IllegalStateException(
                    "App Check blocked Gemini ($provider). Check internet & Google Play Services, or tap 'Test AI' in the top bar for details. (${e.localizedMessage ?: "HTTP 403"})",
                    e
                )
            }
            if (!isTransientGeminiFailure(e) || modelOption == AiModelOption.GEMINI_35_LITE) {
                throw IllegalStateException(
                    e.localizedMessage?.takeIf { it.isNotBlank() } ?: chain.take(260),
                    e
                )
            }
            Log.w(TAG, "Primary Gemini model hit transient failure; failing over to flash-lite")
            withTimeout(FALLBACK_TIMEOUT_MS) { runModel(fallback) }
        }
    }

    /**
     * Live end-to-end diagnostic verifying App Check token minting + Gemini Flash-Lite response
     * directly on the student's device.
     */
    suspend fun runAiHealthCheck(): AiHealthResult {
        val startedAt = System.currentTimeMillis()
        val provider = AppCheckStatus.activeProviderLabel
        var tokenOk = false
        try {
            val tokenResult = withTimeout(10_000L) {
                FirebaseAppCheck.getInstance().getAppCheckToken(false).await()
            }
            tokenOk = tokenResult.token.isNotBlank()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
            Log.e(TAG, "AI health check failed at App Check token step", e)
            return AiHealthResult(
                ok = false,
                appCheckProvider = provider,
                appCheckTokenOk = false,
                latencyMs = elapsed,
                summary = "App Check token failed ($provider)",
                errorDetail = fullErrorChain(e).take(260)
            )
        }

        return try {
            val response = withTimeout(18_000L) {
                defaultFallbackModel.generateContent("Reply with only the word READY.")
            }
            val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
            val replyText = response.text.orEmpty().trim()
            if (replyText.isNotBlank()) {
                AiHealthResult(
                    ok = true,
                    appCheckProvider = provider,
                    appCheckTokenOk = tokenOk,
                    latencyMs = elapsed,
                    summary = "Gemini AI Connected (${elapsed}ms • $provider)",
                    errorDetail = null
                )
            } else {
                AiHealthResult(
                    ok = false,
                    appCheckProvider = provider,
                    appCheckTokenOk = tokenOk,
                    latencyMs = elapsed,
                    summary = "Gemini returned empty response",
                    errorDetail = "Model responded with no text tokens."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
            Log.e(TAG, "AI health check failed at Gemini ping step", e)
            AiHealthResult(
                ok = false,
                appCheckProvider = provider,
                appCheckTokenOk = tokenOk,
                latencyMs = elapsed,
                summary = "Gemini server rejected request ($provider)",
                errorDetail = fullErrorChain(e).take(260)
            )
        }
    }

    private suspend fun callOpenAiChat(
        modelId: String,
        systemPrompt: String,
        history: List<Pair<Boolean, String>>,
        userPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            history.takeLast(8).forEach { (isUser, text) ->
                put(JSONObject().put("role", if (isUser) "user" else "assistant").put("content", text))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val bodyJson = JSONObject()
            .put("model", modelId)
            .put("messages", messages)
            .put("temperature", 0.6)
            .toString()

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .header("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY.trim()}")
            .header("Content-Type", "application/json")
            .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        okHttp.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val errMsg = try {
                    JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
                } catch (_: Exception) {
                    ""
                }
                throw IllegalStateException(
                    errMsg.ifBlank { "OpenAI API returned HTTP ${response.code}. Verify OPENAI_API_KEY in Secrets." }
                )
            }
            val parsed = JSONObject(raw)
            val choices = parsed.optJSONArray("choices")
            val content = choices?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                .orEmpty()
            content.trim().ifBlank { throw IllegalStateException("OpenAI returned an empty response.") }
        }
    }
}
