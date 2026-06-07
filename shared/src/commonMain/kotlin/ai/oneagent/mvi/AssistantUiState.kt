package ai.oneagent.mvi

import ai.oneagent.engine.InferenceMetrics
import ai.oneagent.sdui.SduiCard
import ai.oneagent.sdui.SduiParser
import androidx.compose.runtime.Stable

data class ChatMessage(
    val id: Long = 0L,
    val sessionId: String,
    val role: Role,
    val content: String,
    val toolName: String? = null,
    val createdAt: Long = 0L
) {
    enum class Role { USER, AGENT, TOOL }

    val card: SduiCard? by lazy {
        when (role) {
            Role.TOOL  -> SduiParser.parse(content, toolName)
            Role.AGENT -> if (content.trimStart().startsWith("{"))
                              SduiParser.parse(content) else null
            else       -> null
        }
    }
}

@Stable
data class AssistantUiState(
    val sessionId: String = "session_${System.currentTimeMillis()}",
    val isLoading: Boolean = false,
    val isModelReady: Boolean = false,
    val downloadProgress: Float = 0f,
    val messages: List<ChatMessage> = emptyList(),
    val error: String? = null,
    val lastMetrics: InferenceMetrics? = null
) {
    val isTyping: Boolean
        get() = isLoading && messages.lastOrNull()?.role == ChatMessage.Role.AGENT
}
