package ai.oneagent.di

import ai.oneagent.data.ChatRepository
import ai.oneagent.db.AppDatabase
import ai.oneagent.downloader.ModelDownloader
import ai.oneagent.engine.AgentEngine
import ai.oneagent.engine.AgentToolSet
import ai.oneagent.engine.LiteRtAgentEngine
import ai.oneagent.viewmodel.AssistantViewModel
import ai.oneagent.viewmodel.DownloadViewModel
import io.ktor.client.*
import io.ktor.client.plugins.*
import org.koin.dsl.module

val sharedModule = module {
    // HTTP client (engine injected per-platform)
    single {
        HttpClient(get()) {
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = Long.MAX_VALUE  // large file download
                socketTimeoutMillis  = 60_000
            }
            install(HttpRedirect) {
                checkHttpMethod = false
                allowHttpsDowngrade = false
            }
        }
    }

    single { ModelDownloader(get()) }
    single<AgentEngine> { LiteRtAgentEngine(get()) }
    single { AgentToolSet(get(), get()) }
    single { AppDatabase(get<ai.oneagent.db.DriverFactory>().createDriver()) }
    single { ChatRepository(get()) }
    single { ai.oneagent.data.MemoryRepository(get()) }

    factory { AssistantViewModel(get(), get(), get()) }
    factory { DownloadViewModel(get(), get(), get(), get()) }
    single { ai.oneagent.viewmodel.PerformanceViewModel() }
    factory { ai.oneagent.viewmodel.MemoryViewModel(get()) }
}
