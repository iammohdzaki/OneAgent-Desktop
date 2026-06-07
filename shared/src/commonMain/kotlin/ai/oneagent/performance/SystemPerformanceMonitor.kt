package ai.oneagent.performance

data class SystemMetrics(
    val cpuUsagePercent: Float,        // 0.0 to 100.0
    val systemMemoryTotalMb: Long,
    val systemMemoryUsedMb: Long,
    val appMemoryUsedMb: Long,
    val gpuUsagePercent: Float? = null // Null if unsupported/unavailable
)

interface SystemPerformanceMonitor {
    fun getMetrics(): SystemMetrics
}
