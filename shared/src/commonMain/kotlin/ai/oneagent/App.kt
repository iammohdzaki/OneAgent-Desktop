package ai.oneagent

import ai.oneagent.downloader.DownloadState
import ai.oneagent.presentation.theme.AppTheme
import ai.oneagent.ui.screens.HomeScreen
import ai.oneagent.ui.screens.SplashScreen
import ai.oneagent.ui.screens.DownloadScreen
import ai.oneagent.viewmodel.DownloadViewModel
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable
object SplashRoute

@Serializable
object HomeRoute

@Serializable
object DownloadRoute

@Serializable
object SettingsRoute

@Serializable
object MemoryManagerRoute

@Composable
fun App(onCloseRequest: () -> Unit = {}) {
    val downloadVm: DownloadViewModel = koinInject()
    val dlState by downloadVm.state.collectAsState()

    val navController = rememberNavController()

    AppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.background)
        ) {
            NavHost(
                navController = navController,
                startDestination = SplashRoute,
                enterTransition = { fadeIn(tween(400)) },
                exitTransition = { fadeOut(tween(300)) }
            ) {
                composable<SplashRoute> {
                    SplashScreen()
                    
                    LaunchedEffect(Unit) {
                        delay(1200)
                        downloadVm.bootstrap()
                    }
                    
                    LaunchedEffect(dlState) {
                        if (dlState.engineReady) {
                            navController.navigate(HomeRoute) { popUpTo<SplashRoute> { inclusive = true } }
                        } else if (dlState.downloadState !is DownloadState.Idle && dlState.downloadState !is DownloadState.Success) {
                            navController.navigate(DownloadRoute) { popUpTo<SplashRoute> { inclusive = true } }
                        }
                    }
                }
                
                composable<DownloadRoute> {
                    DownloadScreen(
                        downloadState = dlState.downloadState,
                        statusLabel = dlState.statusLabel,
                        progress = dlState.progressFraction,
                        onRetry = { downloadVm.startDownload() }
                    )
                    
                    LaunchedEffect(dlState.engineReady) {
                        if (dlState.engineReady) {
                            navController.navigate(HomeRoute) { popUpTo<DownloadRoute> { inclusive = true } }
                        }
                    }
                }
                
                composable<HomeRoute> {
                    HomeScreen(
                        dlState = dlState,
                        onRetryDownload = { downloadVm.startDownload() },
                        onNavigateSettings = { navController.navigate(SettingsRoute) },
                        onCloseRequest = onCloseRequest
                    )
                }

                composable<SettingsRoute> {
                    ai.oneagent.ui.screens.SettingsScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateMemoryManager = { navController.navigate(MemoryManagerRoute) }
                    )
                }

                composable<MemoryManagerRoute> {
                    ai.oneagent.ui.screens.MemoryManagerScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}


