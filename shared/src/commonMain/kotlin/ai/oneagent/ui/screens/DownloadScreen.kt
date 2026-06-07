package ai.oneagent.ui.screens

import ai.oneagent.downloader.DownloadState
import ai.oneagent.presentation.theme.Dimens
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import oneagent.shared.generated.resources.Res
import oneagent.shared.generated.resources.launcher
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DownloadScreen(
    downloadState: DownloadState,
    statusLabel: String,
    progress: Float,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = org.jetbrains.compose.resources.painterResource(Res.drawable.launcher),
            contentDescription = "Downloading",
            modifier = Modifier.size(72.dp)
        )

        Spacer(Modifier.height(24.dp))
        Text(
            "Downloading Model", style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Gemma 4 E2B · 2.58 GB", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(32.dp))

        when (downloadState) {
            is DownloadState.Idle, is DownloadState.Connecting ->
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(Dimens.sm).clip(MaterialTheme.shapes.extraSmall),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

            is DownloadState.Downloading ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(Dimens.sm).clip(MaterialTheme.shapes.extraSmall),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold
                    )
                }

            is DownloadState.Success ->
                LinearProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxWidth().height(Dimens.sm).clip(MaterialTheme.shapes.extraSmall),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )

            is DownloadState.Error -> {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Retry") }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            statusLabel, style = MaterialTheme.typography.bodySmall,
            color = if (downloadState is DownloadState.Error)
                MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
