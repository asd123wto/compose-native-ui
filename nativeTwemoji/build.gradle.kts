import org.gradle.jvm.tasks.Jar
import java.security.MessageDigest

plugins {
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
}

val rawTwemojiDir = layout.projectDirectory.dir("src/desktopMain/resources/twemoji")
val generatedBundleResourcesDir = layout.buildDirectory.dir("generated/twemojiBundleResources")
val bundleZipName = "twemoji-bundle.zip"
val bundleMetadataName = "twemoji-bundle.properties"

abstract class GenerateTwemojiBundleMetadataTask : org.gradle.api.DefaultTask() {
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

val packageTwemojiBundle by tasks.registering(Zip::class) {
    group = "build"
    description = "Packages twemoji SVG resources into a single runtime bundle."
    from(rawTwemojiDir) {
        into("twemoji")
    }
    archiveFileName.set(bundleZipName)
    destinationDirectory.set(generatedBundleResourcesDir)
    isReproducibleFileOrder = true
    isPreserveFileTimestamps = false
}

val generateTwemojiBundleMetadata by tasks.registering(GenerateTwemojiBundleMetadataTask::class) {
    group = "build"
    description = "Generates version metadata for the packaged twemoji bundle."
    dependsOn(packageTwemojiBundle)
    bundleFile.set(packageTwemojiBundle.flatMap { it.archiveFile })
    entryCount.set(provider { rawTwemojiDir.asFileTree.files.count { it.isFile } })
    outputFile.set(generatedBundleResourcesDir.map { it.file(bundleMetadataName) })
}

kotlin {
    jvm("desktop")
    jvmToolchain(21)

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
        val desktopMain by getting {
            kotlin.srcDir("src/desktopMain/kotlin")
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

tasks.named<Jar>("desktopJar") {
    dependsOn(packageTwemojiBundle, generateTwemojiBundleMetadata)
    from(generatedBundleResourcesDir) {
        exclude("twemoji/**")
    }
}

tasks.matching { it.name == "desktopRun" }.configureEach {
    enabled = false
}
