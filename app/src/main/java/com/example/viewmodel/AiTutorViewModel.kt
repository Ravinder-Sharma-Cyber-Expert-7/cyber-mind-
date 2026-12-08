package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiHealthResult
import com.example.ai.AiModelOption
import com.example.ai.DualAiRouter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val AI_TAG = "CyberMindAiTutor"

data class TutorMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val modelLabel: String = "Gemini AI (Pro)"
)

sealed interface TutorStreamState {
    data object Idle : TutorStreamState
    data object Loading : TutorStreamState
    data class Streaming(val partialText: String) : TutorStreamState
    data class Error(val message: String) : TutorStreamState
}

class AiTutorViewModel : ViewModel() {

    private val _selectedModel = MutableStateFlow(AiModelOption.GEMINI_4_HYDROGEN)
    val selectedModel: StateFlow<AiModelOption> = _selectedModel.asStateFlow()

    val isOpenAiConfigured: Boolean
        get() = DualAiRouter.isOpenAiConfigured()

    private fun welcomeMessage() = TutorMessage(
        id = "welcome",
        fromUser = false,
        text = "Welcome to Cyber Mind AI Helpdesk! Switch cleanly between Gemini AI (Pro / Fast / Lite) and ChatGPT (4o / 4o-mini). Ask any Cyber Security, Ethical Hacking lab, Python, Kotlin, Web Dev, or Exam Prep question in Hindi, English, Hinglish, or any language!",
        modelLabel = AiModelOption.GEMINI_4_HYDROGEN.label
    )

    private val _messages = MutableStateFlow<List<TutorMessage>>(listOf(welcomeMessage()))
    val messages: StateFlow<List<TutorMessage>> = _messages.asStateFlow()

    private val _streamState = MutableStateFlow<TutorStreamState>(TutorStreamState.Idle)
    val streamState: StateFlow<TutorStreamState> = _streamState.asStateFlow()

    private val _healthResult = MutableStateFlow<AiHealthResult?>(null)
    val healthResult: StateFlow<AiHealthResult?> = _healthResult.asStateFlow()

    private val _isTestingHealth = MutableStateFlow(false)
    val isTestingHealth: StateFlow<Boolean> = _isTestingHealth.asStateFlow()

    fun selectModel(option: AiModelOption) {
        _selectedModel.value = option
    }

    fun askQuestion(question: String, languageCode: String) {
        val clean = question.trim()
        if (clean.isEmpty() || _streamState.value is TutorStreamState.Loading || _streamState.value is TutorStreamState.Streaming) {
            return
        }
        val historySnapshot = _messages.value
            .filter { it.id != "welcome" }
            .takeLast(8)
            .map { it.fromUser to it.text }
        val userMsg = TutorMessage("u_${System.currentTimeMillis()}", true, clean)
        _messages.value = _messages.value + userMsg
        executeAiRequest(clean, languageCode, historySnapshot)
    }

    fun retryLastQuestion(languageCode: String) {
        if (_streamState.value is TutorStreamState.Loading || _streamState.value is TutorStreamState.Streaming) {
            return
        }
        val currentMessages = _messages.value
        val lastUserIdx = currentMessages.indexOfLast { it.fromUser }
        if (lastUserIdx == -1) return
        val lastQuestion = currentMessages[lastUserIdx].text.trim()
        if (lastQuestion.isEmpty()) return
        val historyBeforeLast = currentMessages
            .take(lastUserIdx)
            .filter { it.id != "welcome" }
            .takeLast(8)
            .map { it.fromUser to it.text }
        executeAiRequest(lastQuestion, languageCode, historyBeforeLast)
    }

    private fun executeAiRequest(
        cleanPrompt: String,
        languageCode: String,
        historySnapshot: List<Pair<Boolean, String>>
    ) {
        val activeModel = _selectedModel.value
        _streamState.value = TutorStreamState.Loading

        viewModelScope.launch {
            try {
                val reply = DualAiRouter.generateReply(
                    prompt = cleanPrompt,
                    modelOption = activeModel,
                    languageCode = languageCode,
                    history = historySnapshot,
                    onStreamChunk = { partial ->
                        _streamState.value = TutorStreamState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _messages.value = _messages.value + TutorMessage(
                        id = "a_${System.currentTimeMillis()}",
                        fromUser = false,
                        text = reply.trim(),
                        modelLabel = activeModel.label
                    )
                    _streamState.value = TutorStreamState.Idle
                } else {
                    _streamState.value = TutorStreamState.Error("AI returned an empty response. Tap Retry or Test AI.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "AI tutor timed out after fallback", e)
                _streamState.value = TutorStreamState.Error("Request timed out. Please check your internet connection and tap Retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "AI tutor call failed", e)
                _streamState.value = TutorStreamState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun runAiHealthCheck() {
        if (_isTestingHealth.value) return
        _isTestingHealth.value = true
        viewModelScope.launch {
            try {
                _healthResult.value = DualAiRouter.runAiHealthCheck()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "AI health check failed unexpectedly", e)
                _healthResult.value = AiHealthResult(
                    ok = false,
                    appCheckProvider = "Unknown",
                    appCheckTokenOk = false,
                    latencyMs = 0L,
                    summary = "AI Health Check error",
                    errorDetail = e.localizedMessage ?: e.javaClass.simpleName
                )
            } finally {
                _isTestingHealth.value = false
            }
        }
    }

    fun dismissHealthResult() {
        _healthResult.value = null
    }

    fun resetChat() {
        if (_streamState.value is TutorStreamState.Loading || _streamState.value is TutorStreamState.Streaming) {
            return
        }
        _messages.value = listOf(welcomeMessage())
        _streamState.value = TutorStreamState.Idle
    }

    fun clearError() {
        if (_streamState.value is TutorStreamState.Error) {
            _streamState.value = TutorStreamState.Idle
        }
    }
}
