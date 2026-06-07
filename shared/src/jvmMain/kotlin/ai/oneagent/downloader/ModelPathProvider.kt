package ai.oneagent.downloader

import java.io.File

actual class ModelPathProvider {
    actual fun modelPath(): String {
        val appData = System.getenv("APPDATA") ?: System.getProperty("user.home")
        return "$appData\\OneAgent\\${ModelDownloader.MODEL_FILENAME}"
    }

    actual fun isModelDownloaded(): Boolean =
        File(modelPath()).let { it.exists() && it.length() > 1_000_000L }
}
