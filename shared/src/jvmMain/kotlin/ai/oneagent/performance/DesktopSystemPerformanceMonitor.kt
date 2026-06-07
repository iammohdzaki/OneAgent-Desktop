package ai.oneagent.performance

import oshi.SystemInfo
import oshi.hardware.CentralProcessor
import oshi.hardware.GlobalMemory

class DesktopSystemPerformanceMonitor : SystemPerformanceMonitor {
    private val systemInfo = SystemInfo()
    private val hardware = systemInfo.hardware
    private val processor: CentralProcessor = hardware.processor
    private val memory: GlobalMemory = hardware.memory
    
    // For CPU load, OSHI needs a previous tick to compare against.
    private var previousTicks: LongArray = processor.systemCpuLoadTicks

    override fun getMetrics(): SystemMetrics {
        // CPU Usage
        val cpuLoad = processor.getSystemCpuLoadBetweenTicks(previousTicks) * 100.0
        previousTicks = processor.systemCpuLoadTicks
        
        // Memory
        val totalMemoryBytes = memory.total
        val availableMemoryBytes = memory.available
        val usedMemoryBytes = totalMemoryBytes - availableMemoryBytes
        
        val totalMb = totalMemoryBytes / (1024 * 1024)
        val usedMb = usedMemoryBytes / (1024 * 1024)
        
        // App Memory (JVM Heap)
        val runtime = Runtime.getRuntime()
        val appUsedBytes = runtime.totalMemory() - runtime.freeMemory()
        val appUsedMb = appUsedBytes / (1024 * 1024)
        
        // GPU Usage (OSHI hardware.graphicsCards)
        // OSHI provides hardware info but getting real-time % load reliably pure-Java is spotty.
        // We will just provide null for now or leave it as a placeholder.
        val gpuLoad: Float? = null 

        return SystemMetrics(
            cpuUsagePercent = cpuLoad.toFloat(),
            systemMemoryTotalMb = totalMb,
            systemMemoryUsedMb = usedMb,
            appMemoryUsedMb = appUsedMb,
            gpuUsagePercent = gpuLoad
        )
    }
}
