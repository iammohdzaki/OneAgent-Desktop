package ai.oneagent.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

class DesktopFileManager : LocalFileManager {

    override suspend fun moveFiles(extension: String, source: String, dest: String): Result<Int> =
        withContext(Dispatchers.IO) {
            try {
                val srcDir = File(source)
                if (!srcDir.exists() || !srcDir.isDirectory) {
                    return@withContext Result.failure(IllegalArgumentException("Source directory not found: $source"))
                }
                val destDir = File(dest).also { it.mkdirs() }
                val matching = srcDir.listFiles { f -> f.extension.equals(extension, ignoreCase = true) } ?: emptyArray()
                var moved = 0
                for (file in matching) {
                    val target = File(destDir, file.name)
                    Files.move(file.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
                    moved++
                }
                Result.success(moved)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun listFiles(directory: String): Result<List<FileEntry>> =
        withContext(Dispatchers.IO) {
            try {
                val dir = File(directory)
                if (!dir.exists()) return@withContext Result.failure(IllegalArgumentException("Directory not found: $directory"))
                val entries = dir.listFiles()?.map { f ->
                    FileEntry(
                        name = f.name,
                        path = f.absolutePath,
                        sizeBytes = if (f.isFile) f.length() else 0L,
                        isDirectory = f.isDirectory
                    )
                } ?: emptyList()
                Result.success(entries)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun deleteFile(path: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(File(path).deleteRecursively())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun renameFile(path: String, newName: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                val target = File(file.parent, newName)
                Files.move(file.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
                Result.success(target.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun readTextFile(path: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(File(path).readText())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun writeTextFile(path: String, content: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                File(path).also { it.parentFile?.mkdirs() }.writeText(content)
                Result.success(true)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun createDirectory(path: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(File(path).mkdirs())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun getStorageInfo(): Result<StorageInfo> =
        withContext(Dispatchers.IO) {
            try {
                // Use root drive on Windows
                val root = File(System.getProperty("user.home") ?: "C:\\")
                    .toPath().root?.toFile() ?: File("C:\\")
                val total = root.totalSpace
                val free = root.freeSpace
                Result.success(StorageInfo(total, free, total - free))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
