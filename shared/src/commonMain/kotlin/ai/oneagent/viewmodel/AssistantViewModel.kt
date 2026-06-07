package ai.oneagent.viewmodel

import ai.oneagent.data.ChatRepository
import ai.oneagent.engine.AgentEngine
import ai.oneagent.engine.InferenceMetrics
import ai.oneagent.mvi.AssistantEffect
import ai.oneagent.mvi.AssistantIntent
import ai.oneagent.mvi.AssistantUiState
import ai.oneagent.mvi.ChatMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssistantViewModel(
    private val engine: AgentEngine,
    private val chatRepo: ChatRepository,
    private val memoryRepo: ai.oneagent.data.MemoryRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _state = MutableStateFlow(AssistantUiState())
    val state: StateFlow<AssistantUiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<AssistantEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<AssistantEffect> = _effects.asSharedFlow()

    init {
        scope.launch {
            chatRepo.observeSession(_state.value.sessionId).collect { messages ->
                reduce { copy(messages = messages) }
            }
        }
    }

    fun onIntent(intent: AssistantIntent) {
        when (intent) {
            is AssistantIntent.SendText         -> handleInference(intent.text)
            is AssistantIntent.StartListening   -> {}
            is AssistantIntent.StopListening    -> {}
            is AssistantIntent.DismissError     -> reduce { copy(error = null) }
            is AssistantIntent.ModelReady       -> reduce { copy(isModelReady = true, isLoading = false) }
            is AssistantIntent.DownloadProgress -> reduce { copy(downloadProgress = intent.progress) }
            is AssistantIntent.ClearHistory     -> clearHistory()
            is AssistantIntent.NewSession       -> newSession()
        }
    }

    private fun handleInference(text: String) {
        val sessionId = _state.value.sessionId
        scope.launch {
            reduce { copy(isLoading = true) }

            chatRepo.insertMessage(ChatMessage(
                sessionId = sessionId, role = ChatMessage.Role.USER,
                content = text, createdAt = System.currentTimeMillis()
            ))
            chatRepo.insertMessage(ChatMessage(
                sessionId = sessionId, role = ChatMessage.Role.AGENT,
                content = "", createdAt = System.currentTimeMillis() + 1
            ))

            var accumulated = ""
            var tokenCount = 0
            val startMs = System.currentTimeMillis()
            var ttftMs = -1L

            try {
                engine.infer(text).collect { token ->
                    if (ttftMs < 0L) ttftMs = System.currentTimeMillis() - startMs
                    accumulated += token
                    tokenCount++

                    reduce {
                        val updated = messages.toMutableList()
                        val idx = updated.indexOfLast { it.role == ChatMessage.Role.AGENT }
                        if (idx >= 0) updated[idx] = updated[idx].copy(content = accumulated)
                        copy(messages = updated, isLoading = true)
                    }
                }

                val durationMs = System.currentTimeMillis() - startMs
                val metrics = InferenceMetrics(
                    ttftMs     = if (ttftMs < 0) durationMs else ttftMs,
                    tokenCount = tokenCount,
                    durationMs = durationMs
                )
                chatRepo.appendAgentToken(sessionId, accumulated)
                reduce { copy(lastMetrics = metrics) }

            } catch (e: Exception) {
                e.printStackTrace()
                reduce { copy(error = e.message ?: "Inference error") }
                chatRepo.appendAgentToken(sessionId, "[Error: ${e.message}]")
            } finally {
                reduce { copy(isLoading = false) }
            }
        }
    }

    private fun clearHistory() {
        scope.launch {
            chatRepo.deleteSession(_state.value.sessionId)
            reduce { copy(messages = emptyList(), lastMetrics = null) }
        }
    }

    private fun newSession() {
        val newId = "session_${System.currentTimeMillis()}"
        reduce { copy(sessionId = newId, messages = emptyList(), lastMetrics = null) }
        scope.launch {
            val prompt = memoryRepo.buildSystemPrompt()
            engine.resetSession(prompt)
            chatRepo.observeSession(newId).collect { messages ->
                reduce { copy(messages = messages) }
            }
        }
    }

    private fun reduce(block: AssistantUiState.() -> AssistantUiState) {
        _state.update { it.block() }
    }

    fun clear() = scope.cancel()
}
