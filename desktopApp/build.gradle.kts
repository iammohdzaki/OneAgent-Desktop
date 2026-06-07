import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.shared)

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.litertlm.jvm)
    implementation(libs.sqldelight.jvm.driver)
    implementation(libs.ktor.client.cio)
    implementation(libs.compose.uiToolingPreview)
    implementation(compose.components.resources)
    implementation(libs.androidx.lifecycle.viewmodelCompose)
    implementation(libs.androidx.lifecycle.runtimeCompose)
}

compose.desktop {
    application {
        mainClass = "ai.oneagent.MainKt"

        jvmArgs(
            "-Xms128m",
            "-Xmx2g",
            "-XX:+UseG1GC",
            "-XX:MaxGCPauseMillis=50",
            "-Dfile.encoding=UTF-8"
        )

        nativeDistributions {
            targetFormats(
                TargetFormat.Msi,
                TargetFormat.Exe
            )
            packageName = "OneAgent"
            packageVersion = "1.0.0"
            description = "Privacy-first local AI assistant"
            vendor = "OneAgent"

            windows {
                menuGroup = "OneAgent"
                upgradeUuid = "8d3b9f6e-4a2c-4f1d-b8e5-7c3d6a9f2b1e"
                perUserInstall = true
                dirChooser = true
                iconFile.set(project.file("metadata/launcher.ico"))
            }
            macOS {
                iconFile.set(project.file("metadata/launcher.icns"))
            }
            linux {
                iconFile.set(project.file("metadata/launcher.png"))
            }
        }
    }
}
