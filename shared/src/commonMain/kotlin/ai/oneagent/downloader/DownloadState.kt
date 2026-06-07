package ai.oneagent.downloader

sealed interface DownloadState {
    data object Idle : DownloadState
    data object Connecting : DownloadState
    data class  Downloading(
        val progress: Float,          // 0f..1f, or -1f if content-length unknown
        val downloadedBytes: Long,
        val totalBytes: Long          // -1 if unknown
    ) : DownloadState
    data class  Success(val modelPath: String) : DownloadState
    data class  Error(val message: String) : DownloadState
}
