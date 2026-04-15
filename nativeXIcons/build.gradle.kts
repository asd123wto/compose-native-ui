import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.bundling.Zip
import org.gradle.jvm.tasks.Jar
import java.security.MessageDigest

plugins {
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
}

val rawXiconsDir = layout.projectDirectory.dir("src/desktopMain/resources/xicons")
val generatedBundleResourcesDir = layout.buildDirectory.dir("generated/xiconsBundleResources")
val bundleZipName = "xicons-bundle.zip"
val bundleMetadataName = "xicons-bundle.properties"

abstract class GenerateXiconsBundleMetadataTask : org.gradle.api.DefaultTask() {
    @get:InputFile
    abstract val bundleFile: org.gradle.api.file.RegularFileProperty

    @get:Input
    abstract val entryCount: org.gradle.api.provider.Property<Int>

    @get:OutputFile
    abstract val outputFile: org.gradle.api.file.RegularFileProperty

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

val packageXiconsBundle by tasks.registering(Zip::class) {
    group = "build"
    description = "Packages full xicons resources into a single runtime bundle."
    from(rawXiconsDir) {
        into("xicons")
    }
    archiveFileName.set(bundleZipName)
    destinationDirectory.set(generatedBundleResourcesDir)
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
    dependsOn(packageXiconsBundle, generateXiconsBundleMetadata)
    from(generatedBundleResourcesDir) {
        exclude("xicons/**")
    }
}

tasks.matching { it.name == "desktopRun" }.configureEach {
    enabled = false
}
