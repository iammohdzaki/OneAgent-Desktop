package ai.oneagent.downloader

/**
 * Provides platform-specific paths for model storage and detection.
 */
expect class ModelPathProvider {
    /** Absolute path where the model file should be stored */
    fun modelPath(): String
    /** Returns true if the model file already exists at [modelPath] */
    fun isModelDownloaded(): Boolean
}
