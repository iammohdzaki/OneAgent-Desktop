<div align="center">
  <img src="https://raw.githubusercontent.com/google/material-design-icons/master/png/hardware/memory/materialicons/48dp/2x/baseline_memory_black_48dp.png" alt="OneAgent Logo" width="100"/>
  <h1>OneAgent Desktop</h1>
  <p><strong>A privacy-first, on-device AI assistant powered by Kotlin Multiplatform & LiteRT</strong></p>

  <!-- Badges -->
  <p>
    <img src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin" alt="KMP" />
    <img src="https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose" alt="Compose" />
    <img src="https://img.shields.io/badge/AI-Gemma_4_E2B-DC2626?logo=google" alt="Gemma" />
    <img src="https://img.shields.io/badge/Status-Experimental-F5A623" alt="Status" />
    <img src="https://img.shields.io/badge/Platform-Windows-0078D6?logo=windows" alt="Platform" />
    <img src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" alt="License" />
  </p>
</div>

---

OneAgent is an experimental privacy-first AI assistant that runs entirely on-device, leveraging local models. By processing data locally, it ensures maximum privacy without relying on cloud servers or sending your data anywhere. It comes with built-in system telemetry, memory context retention, and fluid UI.

## ✨ Features

- 🔒 **Privacy-First:** All processing is done locally on your device. Zero cloud dependency.
- 🧠 **Local AI Engine:** Powered by [Gemma 4 E2B](https://developers.google.com/edge/litert-lm/models/gemma-4) models that run natively via **LiteRT LM**.
- 🗄️ **Memory Context Management:** The agent autonomously remembers user preferences and context across sessions using SQLDelight persistent storage.
- 📊 **Real-time Telemetry:** Built-in performance monitoring tracks CPU, RAM usage, and token generation speed via an OSHI integration.
- 🎨 **Expressive UI:** Built with Compose Multiplatform, featuring spring animations, modern M3 aesthetics, fluid chat interactions, and a fully functional Markdown renderer.
- 🛠️ **System Tooling:** Experimental support for the agent to interact with your local file system securely.

## 🚀 Models

OneAgent natively downloads and leverages the `gemma-4-E2B-it-litert-lm` model on first launch.
- **Hugging Face:** [gemma-4-E2B-it-litert-lm](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm)
- **Google Developers:** [LiteRT Gemma 4 Overview](https://developers.google.com/edge/litert-lm/models/gemma-4)

---

## 🏗️ Architecture Design

Below is a detailed Mermaid diagram representing the high-level architecture of the OneAgent project. It highlights the MVI (Model-View-Intent) pattern, cross-platform modules, local persistence, real-time performance telemetry, context memory management, and the on-device AI integration.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': { 'fontFamily': 'Inter, sans-serif', 'primaryColor': '#ffffff', 'primaryBorderColor': '#d1d5db', 'lineColor': '#9ca3af', 'textColor': '#111827', 'clusterBkg': '#f9fafb', 'clusterBorder': '#e5e7eb'}}}%%
graph TD
    classDef ui fill:#f3f4f6,stroke:#d1d5db,stroke-width:1px,color:#111827,rx:6,ry:6
    classDef viewmodel fill:#e0f2fe,stroke:#bae6fd,stroke-width:1px,color:#0c4a6e,rx:6,ry:6
    classDef data fill:#f3e8ff,stroke:#e9d5ff,stroke-width:1px,color:#581c87,rx:6,ry:6
    classDef engine fill:#fee2e2,stroke:#fecaca,stroke-width:1px,color:#7f1d1d,rx:6,ry:6
    classDef monitor fill:#fef3c7,stroke:#fde68a,stroke-width:1px,color:#78350f,rx:6,ry:6
    classDef external fill:#ffffff,stroke:#d1d5db,stroke-width:1px,color:#374151,rx:6,ry:6,stroke-dasharray: 4 4

    subgraph "💻 Presentation Layer (Compose Multiplatform)"
        App[App Entry Point]:::ui --> Splash[Splash Screen]:::ui
        App --> Home[Home / Chat]:::ui
        App --> Download[Download Screen]:::ui
        App --> Settings[Settings Screen]:::ui
        Home --> PerfWin[Performance Monitor UI]:::ui
        
        Home --> Markdown[Markdown Renderer]:::ui
        Home --> SDUI[SDUI Card Renderer]:::ui
    end

    subgraph "🧠 MVI / ViewModels Layer"
        Home <-->|State/Intent| AVM[Assistant ViewModel]:::viewmodel
        Download <-->|State/Intent| DVM[Download ViewModel]:::viewmodel
        PerfWin <-->|State/Flow| PVM[Performance ViewModel]:::viewmodel
        Settings --> PVM
    end

    subgraph "📊 Telemetry & Monitoring"
        PVM --> SysMon[System Performance Monitor]:::monitor
        SysMon --> OSHI[Desktop OSHI Impl]:::monitor
    end

    subgraph "🗄️ Data & Memory Persistence"
        AVM --> ChatRepo[Chat Repository]:::data
        AVM --> MemRepo[Memory Repository]:::data
        DVM --> Downloader[Model Downloader]:::data
        
        ChatRepo --> SQL[(SQLDelight AppDatabase)]:::data
        MemRepo --> SQL
        
        SQL -.-> ChatTable[ChatMessage Table]:::data
        SQL -.-> MemTable[UserMemory Table]:::data
    end

    subgraph "⚙️ Core AI Engine (LiteRT)"
        AVM --> LiteRT[LiteRT Agent Engine]:::engine
        DVM --> LiteRT
        MemRepo -.->|buildSystemPrompt| LiteRT
        
        LiteRT --> ModelProv[Model Path Provider]:::engine
        LiteRT --> Tools[Agent ToolSet]:::engine
        
        ModelProv --> LocalFS[(Local File System)]:::external
        Downloader --> LocalFS
    end
    
    %% External Dependencies
    Gemma(("Gemma 4 E2B\n(Local Weights)")):::external
    Downloader -. "Downloads weights" .-> Gemma
    LocalFS -. "Loads .bin file" .-> LiteRT
```

### Architecture Layers Explained

1. **💻 Presentation Layer (Light Gray):** Built with Compose Multiplatform, driving the native Desktop UI. Reacts strictly to the `UiState` streams and includes a dedicated Settings Screen and Performance telemetry window.
2. **🧠 MVI / ViewModels Layer (Soft Blue):** Implements the Model-View-Intent pattern. Handles concurrency via Coroutines, aggregates state, and manages application routing.
3. **📊 Telemetry & Monitoring (Soft Amber):** Hardware telemetry powered by the native `oshi-core` JVM library on desktop to track CPU, RAM, and Token generation speed dynamically.
4. **🗄️ Data & Persistence (Soft Purple):** Local database powered by SQLDelight. The **Memory Repository** maps persistent user facts to a `UserMemory` table, keeping the AI's context permanently intact.
5. **⚙️ Core AI Engine (Soft Red):** Wraps Google's LiteRT LM APIs to run the Gemma model natively on the CPU/GPU. Injects dynamically-compiled System Prompts.

---

## 💻 Getting Started

### Prerequisites
- JDK 17+
- Gradle

### Run Locally

To run the desktop application directly:

```bash
./gradlew :desktopApp:run
```

To build a standalone executable JAR:

```bash
./gradlew :desktopApp:package
```

## 📜 License
This project is licensed under the Apache 2.0 License.
