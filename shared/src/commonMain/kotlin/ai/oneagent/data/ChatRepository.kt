package ai.oneagent.data

import ai.oneagent.db.AppDatabase
import ai.oneagent.mvi.ChatMessage
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ChatRepository(private val db: AppDatabase) {

    // ── Observe ────────────────────────────────────────────────────────────

    fun observeSession(sessionId: String): Flow<List<ChatMessage>> =
        db.chatMessageQueries
            .selectBySession(sessionId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { rows -> rows.map { it.toDomain() } }

    // ── Write ──────────────────────────────────────────────────────────────

    suspend fun insertMessage(msg: ChatMessage): Long = withContext(Dispatchers.IO) {
        db.chatMessageQueries.insertMessage(
            sessionId = msg.sessionId,
            role      = msg.role.name,
            content   = msg.content,
            toolName  = msg.toolName,
            createdAt = nowMs()
        )
        // Return the rowid of the last insert
        db.chatMessageQueries.selectBySession(msg.sessionId)
            .executeAsList().lastOrNull()?.id ?: -1L
    }

    suspend fun appendAgentToken(sessionId: String, fullContent: String) =
        withContext(Dispatchers.IO) {
            db.chatMessageQueries.updateLastAgentContent(fullContent, sessionId)
        }

    suspend fun deleteSession(sessionId: String) = withContext(Dispatchers.IO) {
        db.chatMessageQueries.deleteSession(sessionId)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        db.chatMessageQueries.deleteAll()
    }

    // ── Session list ───────────────────────────────────────────────────────

    suspend fun allSessions(): List<Pair<String, Long>> = withContext(Dispatchers.IO) {
        db.chatMessageQueries.selectAllSessions().executeAsList()
            .map { it.sessionId to (it.startedAt ?: 0L) }
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private fun nowMs() = System.currentTimeMillis()

    private fun ai.oneagent.db.ChatMessage.toDomain() = ChatMessage(
        id        = id,
        sessionId = sessionId,
        role      = ChatMessage.Role.valueOf(role),
        content   = content,
        toolName  = toolName,
        createdAt = createdAt
    )
}
