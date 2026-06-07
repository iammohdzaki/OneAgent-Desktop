package ai.oneagent.viewmodel

import ai.oneagent.data.MemoryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MemoryUiState(
    val facts: Map<String, String> = emptyMap(),
    val isLoading: Boolean = true
)

class MemoryViewModel(
    private val memoryRepo: MemoryRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _state = MutableStateFlow(MemoryUiState())
    val state: StateFlow<MemoryUiState> = _state.asStateFlow()

    init {
        loadFacts()
    }

    private fun loadFacts() {
        scope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val facts = memoryRepo.getAllFacts()
            _state.value = _state.value.copy(facts = facts, isLoading = false)
        }
    }

    fun addFact(key: String, value: String) {
        scope.launch {
            memoryRepo.saveFact(key, value)
            loadFacts()
        }
    }

    fun deleteFact(key: String) {
        scope.launch {
            memoryRepo.deleteFact(key)
            loadFacts()
        }
    }

    fun clear() {
        scope.cancel()
    }
}
