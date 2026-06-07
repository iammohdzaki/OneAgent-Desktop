package ai.oneagent.viewmodel

import ai.oneagent.performance.SystemMetrics
import ai.oneagent.performance.SystemPerformanceMonitor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

data class PerformanceDataPoint(
    val timestampMs: Long,
    val metrics: SystemMetrics,
    val tokensPerSecond: Float
)

class PerformanceViewModel : ViewModel(), KoinComponent {
    private val monitor: SystemPerformanceMonitor by inject()

    private val _history = MutableStateFlow<List<PerformanceDataPoint>>(emptyList())
    val history: StateFlow<List<PerformanceDataPoint>> = _history.asStateFlow()

    private val _isWindowOpen = MutableStateFlow(false)
    val isWindowOpen: StateFlow<Boolean> = _isWindowOpen.asStateFlow()

    private var currentTkps: Float = 0f

    private val timeSource = kotlin.time.TimeSource.Monotonic
    private val startTime = timeSource.markNow()

    init {
        viewModelScope.launch {
            while (isActive) {
                if (_isWindowOpen.value) {
                    val metrics = monitor.getMetrics()
                    val point = PerformanceDataPoint(
                        timestampMs = startTime.elapsedNow().inWholeMilliseconds,
                        metrics = metrics,
                        tokensPerSecond = currentTkps
                    )
                    
                    val currentList = _history.value.toMutableList()
                    currentList.add(point)
                    if (currentList.size > 60) {
                        currentList.removeAt(0)
                    }
                    _history.value = currentList
                }
                delay(1000)
            }
        }
    }

    fun setWindowOpen(isOpen: Boolean) {
        _isWindowOpen.value = isOpen
        if (!isOpen) {
            _history.value = emptyList() // clear history when closed
        }
    }

    fun updateInferenceSpeed(tokensPerSecond: Float) {
        this.currentTkps = tokensPerSecond
    }
}
