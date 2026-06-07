package ai.oneagent.engine

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.tool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

actual class LiteRtAgentEngine actual constructor(
    private val toolSet: AgentToolSet
) : AgentEngine {

    private lateinit var engine: Engine
    private var conversation: Conversation? = null

    private val _isReady = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    override suspend fun initialize(modelPath: String, systemPrompt: String?) = withContext(Dispatchers.IO) {
        println("Model path: $modelPath")
        engine = Engine(
            EngineConfig(
                modelPath = modelPath,
                backend = Backend.CPU(), // Safe default for Desktop Windows
                audioBackend = Backend.CPU()
            )
        )
        engine.initialize()
        val defaultInstruction = "You are OneAgent, a privacy-first local system agent running on Windows. " +
                "You help users manage their files and system. " +
                "Use the available tools to perform file operations when asked."
        conversation = engine.createConversation(
            ConversationConfig(
                systemInstruction = Contents.of(systemPrompt ?: defaultInstruction),
                tools = listOf(tool(toolSet)),
                automaticToolCalling = true
            )
        )
        _isReady.value = true
    }

    override fun infer(userText: String): Flow<String> {
        val conv = conversation ?: throw IllegalStateException("Conversation not initialized")
        return conv.sendMessageAsync(userText).map { message -> 
            message.toString()
        }.flowOn(Dispatchers.Default)
    }

    override fun resetSession(systemPrompt: String?) {
        conversation?.close()
        conversation = engine.createConversation(
            ConversationConfig(
                systemInstruction = Contents.of(systemPrompt ?: "You are OneAgent, a privacy-first local system agent."),
                tools = listOf(tool(toolSet)),
                automaticToolCalling = true
            )
        )
    }

    override fun close() {
        conversation?.close()
        if (::engine.isInitialized) engine.close()
    }
}
