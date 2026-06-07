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

### Architecture Diagram

```mermaid
graph TD
    %% Styling configurations
    classDef ui fill:#4A90E2,stroke:#000,stroke-width:2px,color:#fff,rx:8,ry:8
    classDef viewmodel fill:#50E3C2,stroke:#000,stroke-width:2px,color:#000,rx:8,ry:8
    classDef domain fill:#F5A623,stroke:#000,stroke-width:2px,color:#fff,rx:8,ry:8
    classDef data fill:#9B9B9B,stroke:#000,stroke-width:2px,color:#fff,rx:8,ry:8
    classDef engine fill:#D0021B,stroke:#000,stroke-width:2px,color:#fff,rx:8,ry:8
    classDef external fill:#F8E71C,stroke:#000,stroke-width:2px,color:#000,rx:8,ry:8

    subgraph Presentation Layer [Presentation Layer - Compose Multiplatform]
        App[App Entry Point]:::ui --> Splash[Splash Screen]:::ui
        App --> Home[Home / Chat Screen]:::ui
        App --> Download[Download Screen]:::ui
        
        Home --> Markdown[Markdown Renderer]:::ui
        Home --> SDUI[SDUI Card Renderer]:::ui
    end

    subgraph MVI / ViewModels Layer [MVI / ViewModels]
        Home -- "AssistantIntent" --> AVM[Assistant ViewModel]:::viewmodel
        AVM -- "AssistantUiState" --> Home
        
        Download -- "Download Events" --> DVM[Download ViewModel]:::viewmodel
        DVM -- "DownloadUiState" --> Download
    end

    subgraph Data & Persistence [Data & Persistence]
        AVM --> ChatRepo[Chat Repository]:::data
        ChatRepo --> SQL[SQLDelight Database]:::data
        ChatRepo --> FileManager[Local File Manager]:::data
        
        DVM --> Downloader[Model Downloader]:::data
    end

    subgraph Core AI Engine [On-Device AI Engine]
        AVM --> LiteRT[LiteRT Agent Engine]:::engine
        LiteRT --> ModelProv[Model Path Provider]:::engine
        LiteRT --> Tools[Agent ToolSet]:::engine
        
        ModelProv --> LocalFS[(Local File System)]:::external
        Downloader --> LocalFS
    end
    
    %% External Dependencies
    Gemma(("Gemma 4\n(Hugging Face)")):::external
    Downloader -. "Downloads weights" .-> Gemma
    LocalFS -. "Loads .bin file" .-> LiteRT

    %% Styling linkages
    linkStyle default stroke:#333,stroke-width:2px;
```

## Setup
To run the desktop application:
```bash
./gradlew :desktopApp:run
```
