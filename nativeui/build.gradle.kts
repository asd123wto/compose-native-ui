import org.jetbrains.dokka.gradle.formats.DokkaFormatPlugin
import org.jetbrains.dokka.gradle.internal.InternalDokkaGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

@OptIn(InternalDokkaGradlePluginApi::class)
abstract class DokkaGfmPlugin : DokkaFormatPlugin(formatName = "gfm") {
    override fun DokkaFormatPlugin.DokkaFormatPluginContext.configure() {
        project.dependencies {
            dokkaPlugin(
                dokkaExtension.dokkaEngineVersion.map { version ->
                    create("org.jetbrains.dokka:gfm-plugin:$version")
                },
            )
            formatDependencies.dokkaPublicationPluginClasspathApiOnly.dependencies.addLater(
                dokkaExtension.dokkaEngineVersion.map { version ->
                    create("org.jetbrains.dokka:gfm-template-processing-plugin:$version")
                },
            )
        }
    }
}

plugins {
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktechMavenPublish)
}

apply<DokkaGfmPlugin>()

group = "xyz.labmem.compose"
version = "0.4.0"

fun nonBlankGradleProperty(name: String): Boolean =
    providers.gradleProperty(name).map { it.isNotBlank() }.orElse(false).get()

val hasMavenCentralCredentials = nonBlankGradleProperty("mavenCentralUsername") &&
    nonBlankGradleProperty("mavenCentralPassword")
val hasSigningCredentials = nonBlankGradleProperty("signingInMemoryKey") &&
    nonBlankGradleProperty("signingInMemoryKeyPassword")
val generatedAndroidLicenseResourcesDir = layout.buildDirectory.dir("generated/androidApacheLicenseResources")
val prepareAndroidApacheLicenseResources by tasks.registering(Sync::class) {
    from(rootProject.layout.projectDirectory.file("LICENSE")) {
        into("META-INF/licenses/xyz.labmem.compose/nativeui")
        rename { "LICENSE-APACHE-2.0.txt" }
    }
    into(generatedAndroidLicenseResourcesDir)
}

kotlin {
    jvm("desktop")
    androidLibrary {
        namespace = "xyz.labmem.compose.nativeui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources.enable = true
        withHostTest {}
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    jvmToolchain(21)

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(compose.runtime)
                api(compose.foundation)
                api(compose.material3)
                api(compose.ui)
                api(compose.components.resources)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.common)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.icu4j)
                implementation(libs.zxing.core)
            }
        }
        val androidMain by getting {
            resources.srcDir(prepareAndroidApacheLicenseResources)
            dependencies {
                implementation(libs.androidsvg)
            }
        }
        val wasmJsMain by getting {
            dependencies {
                implementation(npm("intl-messageformat", libs.versions.intlMessageFormat.get()))
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlin.test.junit)
            }
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "xyz.labmem.compose.nativeui.generated.resources"
}

dokka {
    moduleName.set("NativeUI")
    moduleVersion.set(project.version.toString())

    dokkaPublications.named("html") {
        outputDirectory.set(layout.buildDirectory.dir("dokka/html"))
        includes.from("src/dokka/module.md")
    }

    dokkaPublications.named("gfm") {
        outputDirectory.set(layout.buildDirectory.dir("dokka/gfm"))
        includes.from("src/dokka/module.md")
    }

    dokkaSourceSets.configureEach {
        includes.from("src/dokka/module.md")
        jdkVersion.set(21)
        reportUndocumented.set(false)
        skipDeprecated.set(false)
        perPackageOption {
            matchingRegex.set("xyz\\.labmem\\.compose\\.nativeui\\.generated\\.resources.*")
            suppress.set(true)
        }
    }
}

mavenPublishing {
    coordinates(
        groupId = "xyz.labmem.compose",
        artifactId = "nativeui",
        version = project.version.toString(),
    )

    publishToMavenCentral()

    if (hasSigningCredentials) {
        signAllPublications()
    }

    pom {
        name.set("NativeUI Compose Multiplatform")
        description.set(
            "A Compose Multiplatform component library following Naive UI semantics and visual language. " +
                "The Apache-2.0 project license covers library code; bundled Twemoji graphics retain " +
                "their CC-BY-4.0 license and attribution.",
        )
        inceptionYear.set("2026")
        url.set("https://gitee.com/notar_development_group/compose-desktop-ui")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
            license {
                name.set("Creative Commons Attribution 4.0 International")
                url.set("https://creativecommons.org/licenses/by/4.0/")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("ltty")
                name.set("ltty")
                url.set("https://gitee.com/notar_development_group")
            }
        }
        scm {
            url.set("https://gitee.com/notar_development_group/compose-desktop-ui")
            connection.set("scm:git:https://gitee.com/notar_development_group/compose-desktop-ui.git")
            developerConnection.set("scm:git:https://gitee.com/notar_development_group/compose-desktop-ui.git")
        }
    }
}

tasks.matching { task ->
    task.name.contains("MavenCentral", ignoreCase = false)
}.configureEach {
    doFirst {
        check(hasMavenCentralCredentials) {
            "Maven Central publishing requires mavenCentralUsername and mavenCentralPassword Gradle properties."
        }
        check(hasSigningCredentials) {
            "Maven Central publishing requires signingInMemoryKey and signingInMemoryKeyPassword Gradle properties."
        }
    }
}

tasks.matching { it.name == "desktopRun" }.configureEach {
    enabled = false
}

tasks.matching { it.name == "bundleAndroidMainAar" }.configureEach {
    dependsOn(prepareAndroidApacheLicenseResources)
}
