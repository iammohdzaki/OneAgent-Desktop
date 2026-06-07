package ai.oneagent.engine

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Per-response performance counters emitted by the engine */
data class InferenceMetrics(
    val ttftMs: Long,       // Time-to-first-token in milliseconds
    val tokenCount: Int,    // Total tokens generated
    val durationMs: Long    // Total generation time in milliseconds
) {
    val tokensPerSecond: Float
        get() = if (durationMs > 0) tokenCount * 1000f / durationMs else 0f
}

interface AgentEngine : AutoCloseable {
    val isReady: StateFlow<Boolean>
    suspend fun initialize(modelPath: String, systemPrompt: String? = null)
    fun infer(userText: String): Flow<String>
    fun resetSession(systemPrompt: String? = null)
    override fun close()
}
