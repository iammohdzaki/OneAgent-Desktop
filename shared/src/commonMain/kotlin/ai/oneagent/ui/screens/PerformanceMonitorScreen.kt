package ai.oneagent.ui.screens

import ai.oneagent.presentation.theme.Dimens
import ai.oneagent.viewmodel.PerformanceDataPoint
import ai.oneagent.viewmodel.PerformanceViewModel
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject

@Composable
fun PerformanceMonitorScreen() {
    val vm: PerformanceViewModel = koinInject()
    val history by vm.history.collectAsState()

    Scaffold(
        topBar = {
            Surface(tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(Dimens.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Real-Time Telemetry",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(Dimens.md),
            verticalArrangement = Arrangement.spacedBy(Dimens.md)
        ) {
            val latest = history.lastOrNull()

            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Dimens.md)) {
                ChartCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    title = "CPU Usage",
                    currentValue = latest?.let { "%.1f %%".format(it.metrics.cpuUsagePercent) } ?: "--",
                    data = history.map { it.metrics.cpuUsagePercent },
                    maxExpectedValue = 100f,
                    lineColor = MaterialTheme.colorScheme.primary
                )
                ChartCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    title = "Inference Speed",
                    currentValue = latest?.let { "%.1f tk/s".format(it.tokensPerSecond) } ?: "--",
                    data = history.map { it.tokensPerSecond },
                    maxExpectedValue = maxOf(20f, (history.maxOfOrNull { it.tokensPerSecond } ?: 0f) * 1.2f),
                    lineColor = MaterialTheme.colorScheme.tertiary
                )
            }

            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Dimens.md)) {
                val totalMemMb = latest?.metrics?.systemMemoryTotalMb ?: 16000L
                ChartCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    title = "System RAM",
                    currentValue = latest?.let { "${it.metrics.systemMemoryUsedMb} MB" } ?: "--",
                    data = history.map { it.metrics.systemMemoryUsedMb.toFloat() },
                    maxExpectedValue = totalMemMb.toFloat(),
                    lineColor = MaterialTheme.colorScheme.secondary
                )
                ChartCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    title = "App RAM (JVM Heap)",
                    currentValue = latest?.let { "${it.metrics.appMemoryUsedMb} MB" } ?: "--",
                    data = history.map { it.metrics.appMemoryUsedMb.toFloat() },
                    maxExpectedValue = maxOf(500f, (history.maxOfOrNull { it.metrics.appMemoryUsedMb.toFloat() } ?: 0f) * 1.2f),
                    lineColor = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun ChartCard(
    modifier: Modifier = Modifier,
    title: String,
    currentValue: String,
    data: List<Float>,
    maxExpectedValue: Float,
    lineColor: Color
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(Dimens.md).fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(currentValue, style = MaterialTheme.typography.titleMedium, color = lineColor, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(Dimens.md))

            Canvas(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Draw Grid
                val gridLines = 4
                for (i in 0..gridLines) {
                    val y = canvasHeight * (i.toFloat() / gridLines)
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.2f),
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1f
                    )
                }

                if (data.isEmpty()) return@Canvas

                val maxItems = 60
                val effectiveData = if (data.size > maxItems) data.takeLast(maxItems) else data
                val stepX = canvasWidth / (maxItems - 1).coerceAtLeast(1)

                val path = Path()
                effectiveData.forEachIndexed { index, value ->
                    val x = index * stepX
                    // Clamp value
                    val clamped = value.coerceIn(0f, maxExpectedValue)
                    val normalizedY = 1f - (clamped / maxExpectedValue)
                    val y = normalizedY * canvasHeight

                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(
                        width = 4f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
