package ai.oneagent.mvi

sealed interface AssistantEffect {
    data class ShowToast(val message: String) : AssistantEffect
    data object NavigateToTaskScreen : AssistantEffect
}
