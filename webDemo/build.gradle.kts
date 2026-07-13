import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName = "webDemo"
        browser {
            commonWebpackConfig {
                outputFileName = "webDemo.js"
            }
        }
        binaries.executable()
    }
    jvmToolchain(21)

    sourceSets {
        val wasmJsMain by getting {
            dependencies {
                implementation(project(":demoShared"))
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
    }
}
