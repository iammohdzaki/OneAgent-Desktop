package ai.oneagent.viewmodel

import ai.oneagent.downloader.DownloadState
import ai.oneagent.downloader.ModelDownloader
import ai.oneagent.downloader.ModelPathProvider
import ai.oneagent.engine.AgentEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DownloadUiState(
    val downloadState: DownloadState = DownloadState.Idle,
    val engineReady: Boolean = false,
    val error: String? = null
) {
    val progressFraction: Float
        get() = when (val s = downloadState) {
            is DownloadState.Downloading -> s.progress
            is DownloadState.Success     -> 1f
            else                         -> 0f
        }

    val statusLabel: String
        get() = when (val s = downloadState) {
            is DownloadState.Idle        -> "Ready to download"
            is DownloadState.Connecting  -> "Connecting…"
            is DownloadState.Downloading -> {
                val mb = s.downloadedBytes / 1_048_576f
                val totalGb = String.format("%.1f", s.totalBytes / 1_048_576f / 1024f)
                val total = if (s.totalBytes > 0) " / $totalGb GB" else ""
                "Downloading… ${mb.toLong()} MB$total"
            }
            is DownloadState.Success     -> "Model ready — initializing engine…"
            is DownloadState.Error       -> "Error: ${s.message}"
        }
}

class DownloadViewModel(
    private val downloader: ModelDownloader,
    private val pathProvider: ModelPathProvider,
    private val engine: AgentEngine,
    private val memoryRepo: ai.oneagent.data.MemoryRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _state = MutableStateFlow(DownloadUiState())
    val state: StateFlow<DownloadUiState> = _state.asStateFlow()

    /** Called once on startup. Skips download if model already exists. */
    fun bootstrap() {
        if (pathProvider.isModelDownloaded()) {
            initEngine(pathProvider.modelPath())
        } else {
            startDownload()
        }
    }

    fun startDownload() {
        scope.launch {
            downloader.downloadModel(pathProvider.modelPath())
                .collect { state ->
                    _state.value = _state.value.copy(downloadState = state)
                    if (state is DownloadState.Success) {
                        initEngine(state.modelPath)
                    }
                }
        }
    }

    private fun initEngine(modelPath: String) {
        scope.launch(Dispatchers.Default) {
            try {
                val prompt = memoryRepo.buildSystemPrompt()
                engine.initialize(modelPath, prompt)
                _state.value = _state.value.copy(engineReady = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Engine init failed: ${e.message}")
            }
        }
    }

    fun clear() = scope.cancel()
}
