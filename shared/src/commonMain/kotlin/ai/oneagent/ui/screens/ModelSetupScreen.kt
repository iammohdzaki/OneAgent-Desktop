package ai.oneagent.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ModelSetupScreen(progress: Float) {
    Text("Downloading Model: ${(progress * 100).toInt()}%")
}
