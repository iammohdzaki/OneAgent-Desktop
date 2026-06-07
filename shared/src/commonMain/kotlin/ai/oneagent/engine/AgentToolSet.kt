package ai.oneagent.engine

import ai.oneagent.data.LocalFileManager
import ai.oneagent.data.MemoryRepository

expect class AgentToolSet(fileManager: LocalFileManager, memoryRepo: MemoryRepository)
