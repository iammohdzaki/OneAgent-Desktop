package ai.oneagent.data

data class FileEntry(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val isDirectory: Boolean
)

interface LocalFileManager {
    suspend fun moveFiles(extension: String, source: String, dest: String): Result<Int>
    suspend fun listFiles(directory: String): Result<List<FileEntry>>
    suspend fun deleteFile(path: String): Result<Boolean>
    suspend fun renameFile(path: String, newName: String): Result<String>
    suspend fun readTextFile(path: String): Result<String>
    suspend fun writeTextFile(path: String, content: String): Result<Boolean>
    suspend fun createDirectory(path: String): Result<Boolean>
    suspend fun getStorageInfo(): Result<StorageInfo>
}

data class StorageInfo(
    val totalBytes: Long,
    val freeBytes: Long,
    val usedBytes: Long
)
