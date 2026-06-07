# OneAgent Desktop

OneAgent is an experimental privacy-first AI assistant that runs entirely on-device, leveraging local models. By processing data locally, it ensures maximum privacy without relying on cloud servers.

## Features
- **Privacy-First:** All processing is done locally on your device.
- **Local AI:** Powered by Gemma models that run via LiteRT.
- **Tools Range:** Features a big range of tools that allow the agent to interact with your system (coming soon/experimental).
- **Expressive UI:** Built with Compose Multiplatform, featuring spring animations, modern M3 aesthetics, and fluid chat interactions.
- **Markdown Support:** The assistant responses are rendered with fully formatted Markdown.

## Models
OneAgent currently leverages the `gemma-4-E2B-it-litert-lm` models.
- **Hugging Face:** [gemma-4-E2B-it-litert-lm](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm)
- **Google Developers:** [LiteRT Gemma 4](https://developers.google.com/edge/litert-lm/models/gemma-4)

## Architecture
- Kotlin Multiplatform (KMP)
- Compose Multiplatform for Desktop
- LiteRT LM for on-device inference
- Koin for Dependency Injection
- SQLDelight for local caching
- MVI Architecture

## Setup
To run the desktop application:
```bash
./gradlew :desktopApp:run
```
