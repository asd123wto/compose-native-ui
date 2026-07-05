import org.gradle.jvm.tasks.Jar
import java.security.MessageDigest

plugins {
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktechMavenPublish)
}

group = "xyz.labmem.compose"
version = "0.1.0"

fun nonBlankGradleProperty(name: String): Boolean =
    providers.gradleProperty(name).map { it.isNotBlank() }.orElse(false).get()

val hasMavenCentralCredentials = nonBlankGradleProperty("mavenCentralUsername") &&
    nonBlankGradleProperty("mavenCentralPassword")
val hasSigningCredentials = nonBlankGradleProperty("signingInMemoryKey") &&
    nonBlankGradleProperty("signingInMemoryKeyPassword")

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
            dependencies {
                implementation(compose.desktop.common)
            }
        }
    }
}

dokka {
    moduleName.set("NativeTwemoji")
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
        artifactId = "nativetwemoji",
        version = project.version.toString(),
    )

    publishToMavenCentral()

    if (hasSigningCredentials) {
        signAllPublications()
    }

    pom {
        name.set("NativeTwemoji Compose Desktop")
        description.set("A Compose Desktop Twemoji resource module for NativeUI.")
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
    dependsOn(packageTwemojiBundle, generateTwemojiBundleMetadata)
    from(generatedBundleResourcesDir) {
        exclude("twemoji/**")
    }
}

tasks.matching { it.name == "desktopRun" }.configureEach {
    enabled = false
}
