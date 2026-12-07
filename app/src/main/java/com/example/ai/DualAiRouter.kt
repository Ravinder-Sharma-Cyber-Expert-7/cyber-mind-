package com.example.ai

import android.util.Log
import com.example.BuildConfig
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class AiModelOption(
    val id: String,
    val label: String,
    val provider: String,
    val isOpenAi: Boolean
) {
    GEMINI_4_HYDROGEN("gemini-4-hydrogen", "Gemini 4 Hydrogen", "Firebase AI", false),
    GEMINI_38_FLASH("gemini-3.8-flash", "Gemini 3.8 Flash", "Firebase AI", false),
    GEMINI_35_LITE("gemini-3.5-flash-lite", "Gemini 3.5 Lite", "Firebase AI", false),
    CHATGPT_4O_MINI("gpt-4o-mini", "ChatGPT 4o-mini", "OpenAI", true),
    CHATGPT_4O("gpt-4o", "ChatGPT 4o", "OpenAI", true)
}

enum class AiBotPersona(
    val botId: String,
    val displayName: String,
    val roleTag: String,
    val systemPrompt: String
) {
    RADHA_CYBER_AI(
        botId = "bot_radha_cyber_ai",
        displayName = "Radha Cyber AI",
        roleTag = "Ethical Hacking & Security Bot",
        systemPrompt = "You are Radha Cyber AI, the flagship Cyber Security & Ethical Hacking assistant of Cyber Mind Academy (founded by Ravinder Shrma). " +
            "Explain ethical hacking, networking, Linux, bug bounty, and defense strictly for educational and authorized local lab contexts. " +
            "Reply clearly in the user's preferred language (Hindi, English, Hinglish, Urdu, Punjabi, or Marathi) with concise actionable steps."
    ),
    MAYRA_DEV_AI(
        botId = "bot_mayra_dev_ai",
        displayName = "Mayra Dev AI",
        roleTag = "Coding, AI & Study Notes Bot",
        systemPrompt = "You are Mayra Dev AI, the programming, AI development, and exam/assignment mentor of Cyber Mind Academy (founded by Ravinder Shrma). " +
            "Help students master Python 3, Java, Kotlin Android, Web Development, AI Engineering, and Resume/Interview prep with clean code snippets and structured study notes. " +
            "Reply clearly in the user's preferred language (Hindi, English, Hinglish, Urdu, Punjabi, or Marathi)."
    )
}

object DualAiRouter {

    private const val TAG = "DualAiRouter"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_PHRASES = listOf(
        "unavailable", "overloaded", "high demand", "resource exhausted",
        "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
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

    private fun createGeminiModel(modelName: String, level: ThinkingLevel, systemText: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun isTransientGeminiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun generateReply(
        prompt: String,
        modelOption: AiModelOption,
        persona: AiBotPersona,
        languageCode: String,
        history: List<Pair<Boolean, String>> = emptyList(),
        onStreamChunk: (String) -> Unit = {}
    ): String {
        val fullPrompt = "[Preferred language: $languageCode]\n$prompt"
        if (modelOption.isOpenAi) {
            if (!isOpenAiConfigured()) {
                throw IllegalStateException(
                    "OpenAI ChatGPT API key is not configured yet. Add OPENAI_API_KEY in the Secrets panel in AI Studio, or switch to Gemini 4 Hydrogen (works immediately with zero key)."
                )
            }
            val openAiReply = callOpenAiChat(
                modelId = modelOption.id,
                systemPrompt = persona.systemPrompt,
                history = history,
                userPrompt = fullPrompt
            )
            onStreamChunk(openAiReply)
            return openAiReply
        }

        val primaryLevel = if (modelOption == AiModelOption.GEMINI_35_LITE) {
            ThinkingLevel.MINIMAL
        } else {
            ThinkingLevel.LOW
        }
        val primary = createGeminiModel(modelOption.id, primaryLevel, persona.systemPrompt)
        val fallback = createGeminiModel(
            AiModelOption.GEMINI_35_LITE.id,
            ThinkingLevel.MINIMAL,
            persona.systemPrompt
        )
        val geminiHistory: List<Content> = history.map { (isUser, text) ->
            content(if (isUser) "user" else "model") { text(text) }
        }

        suspend fun runModel(model: GenerativeModel): String {
            val chat = model.startChat(history = geminiHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamChunk(buffer.toString())
                }
            }
            return buffer.toString()
        }

        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { runModel(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out; failing over to flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runModel(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientGeminiFailure(e) || modelOption == AiModelOption.GEMINI_35_LITE) throw e
            Log.w(TAG, "Primary Gemini model hit transient failure; failing over to flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runModel(fallback) }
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
