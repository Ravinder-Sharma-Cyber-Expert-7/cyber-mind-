package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiBotPersona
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
    val botName: String = "Radha Cyber AI",
    val modelLabel: String = "Gemini 4 Hydrogen"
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

    private val _selectedPersona = MutableStateFlow(AiBotPersona.RADHA_CYBER_AI)
    val selectedPersona: StateFlow<AiBotPersona> = _selectedPersona.asStateFlow()

    val isOpenAiConfigured: Boolean
        get() = DualAiRouter.isOpenAiConfigured()

    private val _messages = MutableStateFlow<List<TutorMessage>>(
        listOf(
            TutorMessage(
                id = "welcome",
                fromUser = false,
                text = "Welcome to Cyber Mind Dual-AI Hub! Switch freely between Gemini 4 Hydrogen, Gemini 3.8 Flash, Gemini 3.5 Lite, and ChatGPT 4o — with both Radha Cyber AI (Ethical Hacking & Security) and Mayra Dev AI (Coding, Notes & Assignments). Ask in Hindi, English, Hinglish, or any language!",
                botName = AiBotPersona.RADHA_CYBER_AI.displayName,
                modelLabel = AiModelOption.GEMINI_4_HYDROGEN.label
            )
        )
    )
    val messages: StateFlow<List<TutorMessage>> = _messages.asStateFlow()

    private val _streamState = MutableStateFlow<TutorStreamState>(TutorStreamState.Idle)
    val streamState: StateFlow<TutorStreamState> = _streamState.asStateFlow()

    fun selectModel(option: AiModelOption) {
        _selectedModel.value = option
    }

    fun selectPersona(persona: AiBotPersona) {
        _selectedPersona.value = persona
    }

    fun askQuestion(question: String, languageCode: String) {
        val clean = question.trim()
        if (clean.isEmpty() || _streamState.value is TutorStreamState.Loading || _streamState.value is TutorStreamState.Streaming) {
            return
        }
        val activeModel = _selectedModel.value
        val activePersona = _selectedPersona.value
        val userMsg = TutorMessage("u_${System.currentTimeMillis()}", true, clean)
        val historySnapshot = _messages.value.takeLast(8).map { it.fromUser to it.text }
        _messages.value = _messages.value + userMsg
        _streamState.value = TutorStreamState.Loading

        viewModelScope.launch {
            try {
                val reply = DualAiRouter.generateReply(
                    prompt = clean,
                    modelOption = activeModel,
                    persona = activePersona,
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
                        botName = activePersona.displayName,
                        modelLabel = activeModel.label
                    )
                    _streamState.value = TutorStreamState.Idle
                } else {
                    _streamState.value = TutorStreamState.Error("AI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "AI tutor timed out after fallback", e)
                _streamState.value = TutorStreamState.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "AI tutor call failed", e)
                _streamState.value = TutorStreamState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun clearError() {
        if (_streamState.value is TutorStreamState.Error) {
            _streamState.value = TutorStreamState.Idle
        }
    }
}
