package ai.oneagent.engine

import ai.oneagent.data.LocalFileManager
import ai.oneagent.data.MemoryRepository
import com.google.ai.edge.litertlm.Tool
import com.google.ai.edge.litertlm.ToolParam
import com.google.ai.edge.litertlm.ToolSet
import kotlinx.coroutines.runBlocking

actual class AgentToolSet actual constructor(
    private val fileManager: LocalFileManager,
    private val memoryRepo: MemoryRepository
) : ToolSet {

    @Tool(description = "Move files of a given extension from source to destination folder")
    fun organizeFiles(
        @ToolParam(description = "File extension without dot, e.g. 'pdf'") extension: String,
        @ToolParam(description = "Absolute path to source folder") source: String,
        @ToolParam(description = "Absolute path to destination folder, created if absent") destination: String
    ): Map<String, Any> = runBlocking {
        val result = fileManager.moveFiles(extension, source, destination)
        if (result.isSuccess) {
            mapOf("moved" to (result.getOrDefault(0)), "success" to true)
        } else {
            mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
        }
    }

    @Tool(description = "List all files and folders inside a directory")
    fun listDirectory(
        @ToolParam(description = "Absolute path to directory") path: String
    ): Map<String, Any> = runBlocking {
        val result = fileManager.listFiles(path)
        if (result.isSuccess) {
            val entries = result.getOrDefault(emptyList()).map {
                mapOf("name" to it.name, "path" to it.path, "isDir" to it.isDirectory, "size" to it.sizeBytes)
            }
            mapOf("entries" to entries, "count" to entries.size, "success" to true)
        } else {
            mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
        }
    }

    @Tool(description = "Delete a file or directory at the given path")
    fun deleteFile(
        @ToolParam(description = "Absolute path to file or directory to delete") path: String
    ): Map<String, Any> = runBlocking {
        val result = fileManager.deleteFile(path)
        if (result.isSuccess) mapOf("success" to true)
        else mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
    }

    @Tool(description = "Rename a file or folder")
    fun renameFile(
        @ToolParam(description = "Absolute path to file or folder") path: String,
        @ToolParam(description = "New name for the file (just the name, not full path)") newName: String
    ): Map<String, Any> = runBlocking {
        val result = fileManager.renameFile(path, newName)
        if (result.isSuccess) mapOf("success" to true, "newPath" to (result.getOrDefault("")))
        else mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
    }

    @Tool(description = "Read the content of a text file")
    fun readTextFile(
        @ToolParam(description = "Absolute path to the text file") path: String
    ): Map<String, Any> = runBlocking {
        val result = fileManager.readTextFile(path)
        if (result.isSuccess) mapOf("success" to true, "content" to (result.getOrDefault("")))
        else mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
    }

    @Tool(description = "Write content to a text file, creating it if it doesn't exist")
    fun writeTextFile(
        @ToolParam(description = "Absolute path to the text file") path: String,
        @ToolParam(description = "Text content to write") content: String
    ): Map<String, Any> = runBlocking {
        val result = fileManager.writeTextFile(path, content)
        if (result.isSuccess) mapOf("success" to true)
        else mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
    }

    @Tool(description = "Get available and used disk storage information")
    fun getStorageInfo(): Map<String, Any> = runBlocking {
        val result = fileManager.getStorageInfo()
        if (result.isSuccess) {
            val info = result.getOrNull()!!
            mapOf(
                "success" to true,
                "totalGB" to String.format("%.2f", info.totalBytes / 1e9),
                "freeGB" to String.format("%.2f", info.freeBytes / 1e9),
                "usedGB" to String.format("%.2f", info.usedBytes / 1e9)
            )
        } else {
            mapOf("success" to false, "error" to (result.exceptionOrNull()?.message ?: "Unknown error"))
        }
    }

    @Tool(description = "Create a task or checklist for the user")
    fun createTask(
        @ToolParam(description = "Task title") title: String,
        @ToolParam(description = "Checklist items") items: List<String>
    ): Map<String, Any> = mapOf("uiType" to "CHECKLIST", "title" to title, "items" to items)

    @Tool(description = "Save a fact or preference about the user into persistent memory so you can remember it in future conversations.")
    fun saveUserFact(
        @ToolParam(description = "A short, descriptive key for the fact (e.g. 'name', 'favorite_language', 'hobby')") key: String,
        @ToolParam(description = "The value to remember") value: String
    ): Map<String, Any> = runBlocking {
        memoryRepo.saveFact(key, value)
        mapOf("success" to true, "message" to "Saved $key = $value to memory.")
    }
}
