package ai.oneagent.downloader

import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.utils.io.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import java.io.File
import java.io.FileOutputStream

class ModelDownloader(private val httpClient: HttpClient) {

    companion object {
        const val MODEL_URL =
            "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm?download=true"
        const val MODEL_FILENAME = "gemma-4-E2B.litertlm"
        const val BUFFER_SIZE = 8 * 1024  // 8 KB read chunks
    }

    /**
     * Downloads the model to [destPath], emitting [DownloadState] progress events.
     * Supports resume via HTTP Range header if a partial file already exists.
     */
    fun downloadModel(destPath: String, url: String = MODEL_URL): Flow<DownloadState> = flow {
        emit(DownloadState.Connecting)

        val destFile = File(destPath)
        destFile.parentFile?.mkdirs()

        val existingBytes = if (destFile.exists()) destFile.length() else 0L

        try {
            httpClient.prepareGet(url) {
                if (existingBytes > 0L) {
                    header("Range", "bytes=$existingBytes-")
                }
                onDownload { bytesSentTotal, contentLength ->
                    // Handled manually below via channel
                }
            }.execute { response ->
                val contentLength = response.headers["Content-Length"]?.toLongOrNull() ?: -1L
                val totalBytes = if (existingBytes > 0L && contentLength > 0L)
                    existingBytes + contentLength else contentLength

                val channel: ByteReadChannel = response.bodyAsChannel()
                var downloadedBytes = existingBytes

                val mode = if (existingBytes > 0L) "ab" else "wb"   // append vs write
                FileOutputStream(destFile, existingBytes > 0L).use { fos ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (!channel.isClosedForRead) {
                        if (!kotlinx.coroutines.currentCoroutineContext().isActive) break
                        val read = channel.readAvailable(buffer, 0, BUFFER_SIZE)
                        if (read <= 0) break
                        fos.write(buffer, 0, read)
                        downloadedBytes += read

                        val progress = if (totalBytes > 0L)
                            downloadedBytes.toFloat() / totalBytes.toFloat()
                        else -1f  // indeterminate

                        emit(DownloadState.Downloading(
                            progress       = progress.coerceIn(0f, 1f),
                            downloadedBytes = downloadedBytes,
                            totalBytes      = totalBytes
                        ))
                    }
                }
            }
            emit(DownloadState.Success(destPath))
        } catch (e: Exception) {
            emit(DownloadState.Error(e.message ?: "Unknown download error"))
        }
    }.flowOn(Dispatchers.IO)
}
