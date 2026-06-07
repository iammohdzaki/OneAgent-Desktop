package ai.oneagent.data

import ai.oneagent.db.AppDatabase
import ai.oneagent.utils.getCurrentTimeMs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MemoryRepository(private val db: AppDatabase) {
    private val queries = db.userMemoryQueries

    suspend fun saveFact(key: String, value: String) {
        withContext(Dispatchers.Default) {
            queries.insertOrReplace(
                key = key,
                value_ = value,
                timestamp = getCurrentTimeMs()
            )
        }
    }

    suspend fun getFact(key: String): String? {
        return withContext(Dispatchers.Default) {
            queries.selectAll().executeAsList().find { it.key == key }?.value_
        }
    }

    suspend fun getAllFacts(): Map<String, String> {
        return withContext(Dispatchers.Default) {
            queries.selectAll().executeAsList().associate { it.key to it.value_ }
        }
    }

    suspend fun deleteFact(key: String) {
        withContext(Dispatchers.Default) {
            queries.deleteByKey(key)
        }
    }

    suspend fun buildSystemPrompt(): String {
        val facts = getAllFacts()
        val basePrompt = "You are OneAgent, a privacy-first local system agent running on Windows. " +
                "You help users manage their files and system. " +
                "Use the available tools to perform file operations when asked. " +
                "If the user tells you a fact about themselves, use the saveUserFact tool to remember it."
        if (facts.isEmpty()) return basePrompt
        
        val memoryStr = facts.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }
        return "$basePrompt\n\nHere is what you know about the user:\n$memoryStr"
    }
}
