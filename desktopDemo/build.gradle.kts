import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask

plugins {
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
}

evaluationDependsOn(":nativeui")

val nativeuiDemoEnableRpm = providers.gradleProperty("nativeuiDemoEnableRpm")
    .map(String::toBoolean)
    .orElse(false)
val nativeuiVersion = project(":nativeui").version.toString().also {
    check(it != "unspecified") { "Demo package version must follow :nativeui.version." }
}

kotlin {
    jvm("desktop")
    jvmToolchain(21)

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(project(":demoShared"))
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                implementation(libs.kotlinx.coroutines.core)
                implementation(project(":nativeui"))
                implementation(project(":nativeXIcons"))
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.cio)
                implementation(libs.dorkbox.system.tray)
                implementation(project(":nativeui-desktop-window"))
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation(libs.kotlin.test.junit)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "xyz.labmem.compose.nativeui.demo.MainKt"

        buildTypes.release.proguard {
            // Compose 1.11.0 + ProGuard 7.7.0 处理大型 Composable 时可能生成
            // 非法 stack map frames，安装后的 release 应用会以 VerifyError 崩溃。
            // demo 安装包优先保证可运行，release 产物不再经过 ProGuard。
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(
                *buildList {
                    add(TargetFormat.Dmg)
                    add(TargetFormat.Msi)
                    add(TargetFormat.Deb)
                    if (nativeuiDemoEnableRpm.get()) add(TargetFormat.Rpm)
                }.toTypedArray(),
            )
            packageName = "NativeUI Demo"
            packageVersion = nativeuiVersion
            description = "NativeUI Compose Desktop interactive documentation app."
            vendor = "LabMem"
            copyright = "Copyright 2026 LabMem"
            licenseFile.set(rootProject.layout.projectDirectory.file("LICENSE"))

            linux {
                packageName = "nativeui-demo"
                appCategory = "Development"
                appRelease = "1"
                debMaintainer = "ltty"
                menuGroup = "Development"
                rpmLicenseType = "Apache-2.0"
            }

            macOS {
                packageName = "NativeUI Demo"
                dockName = "NativeUI Demo"
                bundleID = "xyz.labmem.compose.nativeui.demo"
                appCategory = "public.app-category.developer-tools"
            }

            windows {
                menu = true
                shortcut = true
                menuGroup = "NativeUI"
                upgradeUuid = "6b35ef55-8d5d-4d9a-a3ad-522459c2c3d8"
            }
        }
    }
}

tasks.withType<AbstractJPackageTask>().configureEach {
    when (targetFormat) {
        TargetFormat.Deb -> {
            freeArgs.addAll("--linux-package-deps", "libayatana-appindicator3-1")
        }
        TargetFormat.Rpm -> {
            freeArgs.addAll("--linux-package-deps", "libayatana-appindicator3")
        }
        else -> Unit
    }
}
