import org.gradle.api.tasks.Copy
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

val generateXiconsBundleMetadata by tasks.registering {
    group = "build"
    description = "Generates version metadata for the packaged xicons bundle."
    dependsOn(packageXiconsBundle)

    val outputFile = generatedBundleResourcesDir.map { it.file(bundleMetadataName) }
    inputs.file(packageXiconsBundle.flatMap { it.archiveFile })
    outputs.file(outputFile)

    doLast {
        val bundleFile = packageXiconsBundle.get().archiveFile.get().asFile
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(bundleFile.readBytes()).joinToString("") { "%02x".format(it) }
        val entryCount = rawXiconsDir.asFileTree.files.count { it.isFile }
        val metadataFile = outputFile.get().asFile
        metadataFile.parentFile.mkdirs()
        metadataFile.writeText(
            buildString {
                appendLine("version=$hash")
                appendLine("archive=$bundleZipName")
                appendLine("entryCount=$entryCount")
            },
            Charsets.UTF_8,
        )
    }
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
