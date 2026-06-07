package ai.oneagent.di

import ai.oneagent.data.DesktopFileManager
import ai.oneagent.data.LocalFileManager
import ai.oneagent.db.DriverFactory
import ai.oneagent.downloader.ModelPathProvider
import io.ktor.client.engine.cio.*
import org.koin.dsl.module

val desktopModule = module {
    single<io.ktor.client.engine.HttpClientEngine> { CIO.create() }
    single<LocalFileManager> { DesktopFileManager() }
    single                   { DriverFactory() }
    single                   { ModelPathProvider() }
    single<ai.oneagent.performance.SystemPerformanceMonitor> { ai.oneagent.performance.DesktopSystemPerformanceMonitor() }
}
