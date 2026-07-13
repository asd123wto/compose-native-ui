import org.gradle.jvm.tasks.Jar
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.security.MessageDigest

plugins {
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktechMavenPublish)
}

group = "xyz.labmem.compose"
version = "0.3.0"

fun nonBlankGradleProperty(name: String): Boolean =
    providers.gradleProperty(name).map { it.isNotBlank() }.orElse(false).get()

val hasMavenCentralCredentials = nonBlankGradleProperty("mavenCentralUsername") &&
    nonBlankGradleProperty("mavenCentralPassword")
val hasSigningCredentials = nonBlankGradleProperty("signingInMemoryKey") &&
    nonBlankGradleProperty("signingInMemoryKeyPassword")

val rawXiconsDir = layout.projectDirectory.dir("src/desktopMain/resources/xicons")
val generatedBundleResourcesDir = layout.buildDirectory.dir("generated/xiconsBundleResources")
val generatedComposeResourcesDir = layout.buildDirectory.dir("generated/xiconsComposeResources")
val generatedManifestSourceDir = layout.buildDirectory.dir("generated/source/xiconsManifest/commonMain")
val bundleZipName = "xicons-bundle.zip"
val bundleMetadataName = "xicons-bundle.properties"

abstract class GenerateXiconsBundleMetadataTask : org.gradle.api.DefaultTask() {
    @get:InputFile
    abstract val bundleFile: RegularFileProperty

    @get:Input
    abstract val entryCount: Property<Int>

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun writeMetadata() {
        val bundle = bundleFile.get().asFile
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(bundle.readBytes()).joinToString("") { "%02x".format(it) }
        val metadataFile = outputFile.get().asFile
        metadataFile.parentFile.mkdirs()
        metadataFile.writeText(
            buildString {
                appendLine("version=$hash")
                appendLine("archive=${bundle.name}")
                appendLine("entryCount=${entryCount.get()}")
            },
            Charsets.UTF_8,
        )
    }
}

@CacheableTask
abstract class GenerateXiconsManifestSourceTask : org.gradle.api.DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val manifestFile: RegularFileProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun generateManifest() {
        val normalized = manifestFile.get().asFile.readText(Charsets.UTF_8)
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .trimStart('\uFEFF')
            .trimEnd()
        val chunks = normalized.chunked(24_000)
        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        output.writeText(
            buildString {
                appendLine("package xyz.labmem.compose.nativexicons")
                appendLine()
                appendLine("@Suppress(\"MaxLineLength\")")
                appendLine("internal val NativeXIconsGeneratedManifestLines: List<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {")
                appendLine("    NativeXIconsGeneratedManifestChunks.flatMap { chunk ->")
                appendLine("        chunk.lineSequence().filter { it.isNotBlank() }.toList()")
                appendLine("    }")
                appendLine("}")
                appendLine()
                appendLine("private val NativeXIconsGeneratedManifestChunks = arrayOf(")
                chunks.forEach { chunk ->
                    appendLine("    \"\"\"")
                    appendLine(chunk)
                    appendLine("    \"\"\",")
                }
                appendLine(")")
            },
            Charsets.UTF_8,
        )
    }
}

val packageXiconsBundle by tasks.registering(Zip::class) {
    group = "build"
    description = "Packages full xicons resources into a single runtime bundle."
    from(rawXiconsDir) {
        into("xicons")
    }
    archiveFileName.set(bundleZipName)
    destinationDirectory.set(generatedBundleResourcesDir)
    entryCompression = ZipEntryCompression.STORED
    isReproducibleFileOrder = true
    isPreserveFileTimestamps = false
}

val generateXiconsBundleMetadata by tasks.registering(GenerateXiconsBundleMetadataTask::class) {
    group = "build"
    description = "Generates version metadata for the packaged xicons bundle."
    dependsOn(packageXiconsBundle)
    bundleFile.set(packageXiconsBundle.flatMap { it.archiveFile })
    entryCount.set(provider { rawXiconsDir.asFileTree.files.count { it.isFile } })
    outputFile.set(generatedBundleResourcesDir.map { it.file(bundleMetadataName) })
}

val prepareXiconsComposeResources by tasks.registering(Sync::class) {
    group = "build"
    description = "Copies xicons runtime bundle into Compose resources."
    dependsOn(packageXiconsBundle, generateXiconsBundleMetadata)
    into(generatedComposeResourcesDir)
    from(packageXiconsBundle.flatMap { it.archiveFile }) {
        into("files/xicons")
    }
    from(generateXiconsBundleMetadata.flatMap { it.outputFile }) {
        into("files/xicons")
    }
}

val generateXiconsManifestSource by tasks.registering(GenerateXiconsManifestSourceTask::class) {
    group = "build"
    description = "Generates synchronous common registry data for xicons."
    manifestFile.set(rawXiconsDir.file("manifest.tsv"))
    outputFile.set(
        generatedManifestSourceDir.map {
            it.file("xyz/labmem/compose/nativexicons/NativeXIconsGeneratedManifest.kt")
        },
    )
}

kotlin {
    jvm("desktop")
    androidLibrary {
        namespace = "xyz.labmem.compose.nativexicons"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources.enable = true
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    jvmToolchain(21)

    sourceSets {
        val commonMain by getting {
            kotlin.srcDir(generatedManifestSourceDir)
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.common)
            }
        }
        val androidMain by getting {
            dependencies {
                implementation(libs.androidsvg)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "xyz.labmem.compose.nativexicons.generated.resources"
    customDirectory("commonMain", generatedComposeResourcesDir)
}

dokka {
    moduleName.set("NativeXIcons")
    moduleVersion.set(project.version.toString())

    dokkaPublications.named("html") {
        outputDirectory.set(layout.buildDirectory.dir("dokka/html"))
        includes.from("src/dokka/module.md")
    }

    dokkaSourceSets.configureEach {
        includes.from("src/dokka/module.md")
        jdkVersion.set(21)
        reportUndocumented.set(false)
        skipDeprecated.set(false)
    }
}

mavenPublishing {
    coordinates(
        groupId = "xyz.labmem.compose",
        artifactId = "nativexicons",
        version = project.version.toString(),
    )

    publishToMavenCentral()

    if (hasSigningCredentials) {
        signAllPublications()
    }

    pom {
        name.set("NativeXIcons Compose Multiplatform")
        description.set("A Compose Multiplatform icon resource module for NativeUI.")
        inceptionYear.set("2026")
        url.set("https://gitee.com/notar_development_group/compose-desktop-ui")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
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

tasks.named<Jar>("desktopJar") {
    dependsOn(packageXiconsBundle, generateXiconsBundleMetadata)
    from(generatedBundleResourcesDir) {
        exclude("xicons/**")
    }
}

tasks.matching { it.name == "prepareComposeResourcesTaskForCommonMain" }.configureEach {
    dependsOn(prepareXiconsComposeResources)
}

// 发布任务会读取生成 manifest；不同 Gradle 插件生成的任务名大小写并不一致。
tasks.matching { task ->
    task.name.endsWith("sourcesJar", ignoreCase = true) ||
        task.name.contains("dokka", ignoreCase = true)
}.configureEach {
    dependsOn(generateXiconsManifestSource)
}

tasks.matching {
    it.name == "copyNonXmlValueResourcesForCommonMain" ||
        it.name == "convertXmlValueResourcesForCommonMain"
}.configureEach {
    dependsOn(prepareXiconsComposeResources)
}

tasks.matching {
    it.name == "processAndroidMainJavaRes" ||
        it.name == "mergeAndroidMainJavaResource" ||
        it.name == "syncAndroidMainLibJars" ||
        it.name == "bundleAndroidMainAar"
}.configureEach {
    dependsOn(prepareXiconsComposeResources)
}

tasks.matching { it.name.startsWith("compile") }.configureEach {
    dependsOn(generateXiconsManifestSource)
}

tasks.matching { it.name == "desktopRun" }.configureEach {
    enabled = false
}
