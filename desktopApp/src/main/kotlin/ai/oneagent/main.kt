package ai.oneagent

import ai.oneagent.di.desktopModule
import ai.oneagent.di.sharedModule

import androidx.compose.runtime.getValue
import oneagent.shared.generated.resources.Res
import oneagent.shared.generated.resources.launcher
import org.jetbrains.compose.resources.painterResource
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.koin.core.context.startKoin

fun main() = application {
    remember {
        startKoin {
            modules(sharedModule, desktopModule)
        }
    }

    var isWindowVisible by remember { mutableStateOf(true) }
    val iconPainter = painterResource(Res.drawable.launcher)

    Tray(
        icon = iconPainter,
        tooltip = "OneAgent",
        onAction = { isWindowVisible = true }, // Double click tray icon
        menu = {
            Item("Show OneAgent", onClick = { isWindowVisible = true })
            Separator()
            Item("Exit", onClick = ::exitApplication)
        }
    )

    if (isWindowVisible) {
        val windowState = rememberWindowState(
            position = WindowPosition(Alignment.BottomEnd),
            size = DpSize(450.dp, 750.dp)
        )

        Window(
            onCloseRequest = { isWindowVisible = false },
            state = windowState,
            title = "OneAgent",
            icon = iconPainter,
            undecorated = true,
            transparent = true
        ) {
            App(onCloseRequest = { isWindowVisible = false })
        }
    }

    val perfVm = remember { org.koin.core.context.GlobalContext.get().get<ai.oneagent.viewmodel.PerformanceViewModel>() }
    val showPerfWindow by perfVm.isWindowOpen.collectAsState()

    if (showPerfWindow) {
        val perfWindowState = rememberWindowState(
            position = WindowPosition(Alignment.Center),
            size = DpSize(800.dp, 600.dp)
        )
        Window(
            onCloseRequest = { perfVm.setWindowOpen(false) },
            state = perfWindowState,
            title = "OneAgent - Performance Monitor",
            icon = iconPainter
        ) {
            ai.oneagent.presentation.theme.AppTheme {
                ai.oneagent.ui.screens.PerformanceMonitorScreen()
            }
        }
    }
}
