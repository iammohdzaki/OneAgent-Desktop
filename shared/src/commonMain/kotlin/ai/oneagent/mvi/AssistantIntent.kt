package ai.oneagent.mvi

sealed interface AssistantIntent {
    data object StartListening                      : AssistantIntent
    data object StopListening                       : AssistantIntent
    data class  SendText(val text: String)          : AssistantIntent
    data object DismissError                        : AssistantIntent
    data class  DownloadProgress(val progress: Float) : AssistantIntent
    data object ModelReady                          : AssistantIntent
    data object ClearHistory                        : AssistantIntent
    data object NewSession                          : AssistantIntent
}
