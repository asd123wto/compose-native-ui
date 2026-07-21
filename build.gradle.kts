import groovy.json.JsonSlurper
import org.gradle.jvm.tasks.Jar
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidKmpLibrary) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.jetbrainsCompose) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.dokka) apply false
    alias(libs.plugins.vanniktechMavenPublish) apply false
}

val forbiddenDokkaArchivePaths = listOf(
    rootProject.layout.projectDirectory.asFile.absolutePath,
    gradle.gradleUserHomeDir.absolutePath,
    System.getProperty("user.home"),
)
    .map { it.replace('\\', '/') }
    .filter { it.length > 1 }
    .distinct()

@CacheableTask
abstract class VerifyPublishedCodeArchivesTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val archives: ConfigurableFileCollection

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val expectedLicenseFile: RegularFileProperty

    @get:Input
    abstract val licensePath: Property<String>

    @get:Input
    abstract val androidLicensePath: Property<String>

    @TaskAction
    fun verifyArchives() {
        val expectedLicense = expectedLicenseFile.get().asFile.readBytes()
        val archiveFiles = archives.files.filter { archive ->
            archive.isFile && archive.extension.lowercase() in setOf("aar", "jar", "klib")
        }
        check(archiveFiles.isNotEmpty()) { "No published code archives were found for verification." }

        archiveFiles.forEach { archive ->
            val expectedPath = if (archive.extension.equals("aar", ignoreCase = true)) {
                androidLicensePath.get()
            } else {
                licensePath.get()
            }
            val licenseCopies = mutableListOf<ByteArray>()
            ZipFile(archive).use { zip ->
                zip.entries().asSequence()
                    .filter { entry -> !entry.isDirectory && entry.name == expectedPath }
                    .forEach { entry -> licenseCopies += zip.getInputStream(entry).use { it.readBytes() } }

                zip.getEntry("classes.jar")?.let { classesJarEntry ->
                    ZipInputStream(ByteArrayInputStream(zip.getInputStream(classesJarEntry).use { it.readBytes() })).use { nested ->
                        var entry = nested.nextEntry
                        while (entry != null) {
                            if (!entry.isDirectory && entry.name == expectedPath) {
                                licenseCopies += nested.readBytes()
                            }
                            entry = nested.nextEntry
                        }
                    }
                }
            }

            check(licenseCopies.size == 1) {
                "$archive must contain exactly one $expectedPath, directly or inside classes.jar; " +
                    "found ${licenseCopies.size}."
            }
            check(licenseCopies.single().contentEquals(expectedLicense)) {
                "$archive contains a $expectedPath that differs from the project LICENSE."
            }
        }
    }
}

val publishedCodeArchiveTasksByProject = mapOf(
    "nativeui" to listOf("desktopJar", "wasmJsJar", "allMetadataJar", "androidJar"),
    "nativeui-debug" to listOf("desktopJar", "wasmJsJar", "allMetadataJar", "androidJar"),
    "nativeui-desktop-window" to listOf("jar"),
)

subprojects {
    val archiveTaskNames = publishedCodeArchiveTasksByProject[name] ?: return@subprojects
    afterEvaluate {
        val apacheLicenseFile = rootProject.layout.projectDirectory.file("LICENSE")
        val apacheLicensePath = "META-INF/LICENSE-APACHE-2.0.txt"
        val androidApacheLicensePath =
            "META-INF/licenses/xyz.labmem.compose/${project.name}/LICENSE-APACHE-2.0.txt"
        val mainArchiveTasks = archiveTaskNames.map { taskName -> tasks.named<Jar>(taskName) }

        mainArchiveTasks.forEach { archiveTask ->
            archiveTask.configure {
                from(apacheLicenseFile) {
                    into("META-INF")
                    rename { "LICENSE-APACHE-2.0.txt" }
                }
            }
        }

        val verifyPublishedCodeArchives = tasks.register<VerifyPublishedCodeArchivesTask>(
            "verifyPublishedCodeArchives",
        ) {
            group = "verification"
            description = "Verifies that every published code archive contains one exact Apache-2.0 license copy."
            expectedLicenseFile.set(apacheLicenseFile)
            licensePath.set(apacheLicensePath)
            androidLicensePath.set(androidApacheLicensePath)
            mainArchiveTasks.forEach { archiveTask ->
                dependsOn(archiveTask)
                archives.from(archiveTask.flatMap { it.archiveFile })
            }

            if (project.name != "nativeui-desktop-window") {
                dependsOn("bundleAndroidMainAar")
                archives.from(layout.buildDirectory.file("outputs/aar/${project.name}.aar"))
            }
        }

        tasks.matching { it.name == "check" }.configureEach {
            dependsOn(verifyPublishedCodeArchives)
        }
        tasks.matching { task ->
            task.name in setOf(
                "publishToMavenLocal",
                "publishToMavenCentral",
                "publishAndReleaseToMavenCentral",
            )
        }.configureEach {
            dependsOn(verifyPublishedCodeArchives)
        }
    }
}

subprojects {
    plugins.withId("org.jetbrains.dokka") {
        val dokkaJavadocJars = tasks.withType<Jar>().matching {
            it.name.endsWith("DokkaJavadocJar", ignoreCase = true)
        }
        dokkaJavadocJars.configureEach {
            exclude("**/dokka-configuration.json")
        }

        val dokkaJavadocArchives = files(dokkaJavadocJars)
        val verifyDokkaJavadocArchives = tasks.register("verifyDokkaJavadocArchives") {
            group = "verification"
            description = "Verifies that Dokka javadoc archives do not expose local filesystem paths."
            dependsOn(dokkaJavadocJars)
            inputs.files(dokkaJavadocArchives)

            doLast {
                dokkaJavadocArchives.files
                    .filter { it.extension == "jar" }
                    .forEach { archive ->
                        ZipFile(archive).use { zip ->
                            val entries = zip.entries().asSequence().toList()
                            check(entries.none { it.name.endsWith("dokka-configuration.json") }) {
                                "$archive contains Dokka's machine-specific configuration file."
                            }
                            entries.filterNot { it.isDirectory }.forEach { entry ->
                                val content = zip.getInputStream(entry).use { input ->
                                    input.readBytes().toString(Charsets.ISO_8859_1).replace('\\', '/')
                                }
                                val leakedPath = forbiddenDokkaArchivePaths.firstOrNull(content::contains)
                                check(leakedPath == null) {
                                    "$archive!/${entry.name} exposes local path $leakedPath"
                                }
                            }
                        }
                    }
            }
        }

        tasks.matching { it.name == "check" }.configureEach {
            dependsOn(verifyDokkaJavadocArchives)
        }
    }
}

val publishedComposeApiModulesByProject = mapOf(
    "nativeui" to setOf(
        "org.jetbrains.compose.runtime:runtime",
        "org.jetbrains.compose.foundation:foundation",
        "org.jetbrains.compose.material3:material3",
        "org.jetbrains.compose.ui:ui",
        "org.jetbrains.compose.components:components-resources",
    ),
    "nativeui-debug" to setOf(
        "org.jetbrains.compose.runtime:runtime",
        "org.jetbrains.compose.foundation:foundation",
        "org.jetbrains.compose.ui:ui",
    ),
    "nativeXIcons" to setOf(
        "org.jetbrains.compose.runtime:runtime",
        "org.jetbrains.compose.foundation:foundation",
        "org.jetbrains.compose.material3:material3",
        "org.jetbrains.compose.ui:ui",
        "org.jetbrains.compose.components:components-resources",
    ),
    "nativeTwemoji" to setOf(
        "org.jetbrains.compose.runtime:runtime",
        "org.jetbrains.compose.foundation:foundation",
        "org.jetbrains.compose.material3:material3",
        "org.jetbrains.compose.ui:ui",
        "org.jetbrains.compose.components:components-resources",
    ),
)

subprojects {
    val requiredComposeApiModules = publishedComposeApiModulesByProject[name] ?: return@subprojects
    val publicationPlatforms = listOf("desktop", "android", "wasmJs")
    val rootArtifactId = name.lowercase()
    val rootModuleMetadata = layout.buildDirectory.file("publications/kotlinMultiplatform/module.json")
    val rootPom = layout.buildDirectory.file("publications/kotlinMultiplatform/pom-default.xml")
    val moduleMetadataByPlatform = publicationPlatforms.associateWith { platform ->
        layout.buildDirectory.file("publications/$platform/module.json")
    }
    val pomByPlatform = publicationPlatforms.associateWith { platform ->
        layout.buildDirectory.file("publications/$platform/pom-default.xml")
    }
    val verifyPublicationApiDependencies = tasks.register("verifyPublicationApiDependencies") {
        group = "verification"
        description = "Verifies that published KMP root and platform metadata expose required Compose dependencies."
        dependsOn("generateMetadataFileForKotlinMultiplatformPublication")
        dependsOn("generatePomFileForKotlinMultiplatformPublication")
        publicationPlatforms.forEach { platform ->
            val publicationName = platform.replaceFirstChar(Char::uppercaseChar)
            dependsOn("generateMetadataFileFor${publicationName}Publication")
            dependsOn("generatePomFileFor${publicationName}Publication")
        }

        inputs.file(rootModuleMetadata)
        inputs.file(rootPom)
        inputs.files(moduleMetadataByPlatform.values)
        inputs.files(pomByPlatform.values)

        doLast {
            val rootMetadataFile = rootModuleMetadata.get().asFile
            val rootMetadata = JsonSlurper().parse(rootMetadataFile) as Map<*, *>
            val rootComponent = rootMetadata["component"] as? Map<*, *>
                ?: error("component coordinates are missing from $rootMetadataFile")
            val publicationGroup = rootComponent["group"] as? String
                ?: error("component group is missing from $rootMetadataFile")
            val publicationVersion = rootComponent["version"] as? String
                ?: error("component version is missing from $rootMetadataFile")
            check(rootComponent["module"] == rootArtifactId) {
                "$rootMetadataFile declares unexpected root module ${rootComponent["module"]}"
            }
            val rootVariants = (rootMetadata["variants"] as? List<*>)
                .orEmpty()
                .mapNotNull { it as? Map<*, *> }
            val metadataApiVariant = rootVariants.firstOrNull { it["name"] == "metadataApiElements" }
                ?: error("metadataApiElements is missing from $rootMetadataFile")
            val rootApiModules = (metadataApiVariant["dependencies"] as? List<*>)
                .orEmpty()
                .mapNotNull { dependency ->
                    (dependency as? Map<*, *>)?.let { "${it["group"]}:${it["module"]}" }
                }
                .toSet()
            val missingFromRootMetadata = requiredComposeApiModules - rootApiModules
            check(missingFromRootMetadata.isEmpty()) {
                "KMP root API metadata for $path is missing public Compose dependencies: " +
                    missingFromRootMetadata.sorted()
            }

            publicationPlatforms.forEach { platform ->
                val platformArtifact = "$rootArtifactId-${if (platform == "wasmJs") "wasm-js" else platform}"
                val expectedVariantNames = buildSet {
                    add("${platform}ApiElements-published")
                    add("${platform}RuntimeElements-published")
                    add("${platform}SourcesElements-published")
                    if (platform == "wasmJs") add("wasmJsResourcesElements-published")
                }
                expectedVariantNames.forEach { variantName ->
                    val variant = rootVariants.firstOrNull { it["name"] == variantName }
                        ?: error("$variantName is missing from $rootMetadataFile")
                    val availableAt = variant["available-at"] as? Map<*, *>
                        ?: error("$variantName in $rootMetadataFile has no available-at target")
                    check(availableAt["group"] == publicationGroup) {
                        "$variantName in $rootMetadataFile points to group ${availableAt["group"]}"
                    }
                    check(availableAt["module"] == platformArtifact) {
                        "$variantName in $rootMetadataFile points to module ${availableAt["module"]}"
                    }
                    check(availableAt["version"] == publicationVersion) {
                        "$variantName in $rootMetadataFile points to version ${availableAt["version"]}"
                    }
                    val expectedUrlSuffix =
                        "/$platformArtifact/$publicationVersion/$platformArtifact-$publicationVersion.module"
                    check((availableAt["url"] as? String)?.endsWith(expectedUrlSuffix) == true) {
                        "$variantName in $rootMetadataFile has invalid URL ${availableAt["url"]}"
                    }
                }
            }

            val rootPomFile = rootPom.get().asFile
            val rootPomDocument = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(rootPomFile)
            val rootPomModules = rootPomDocument.getElementsByTagName("dependency")
                .let { nodes ->
                    buildSet {
                        repeat(nodes.length) { index ->
                            val dependency = nodes.item(index) as Element
                            val dependencyGroup = dependency.getElementsByTagName("groupId").item(0)?.textContent
                            val artifact = dependency.getElementsByTagName("artifactId").item(0)?.textContent
                            if (dependencyGroup != null && artifact != null) add("$dependencyGroup:$artifact")
                        }
                    }
                }
            val missingFromRootPom = requiredComposeApiModules - rootPomModules
            check(missingFromRootPom.isEmpty()) {
                "KMP root POM for $path is missing public Compose dependencies: ${missingFromRootPom.sorted()}"
            }

            publicationPlatforms.forEach { platform ->
                val moduleMetadata = moduleMetadataByPlatform.getValue(platform).get().asFile
                val metadata = JsonSlurper().parse(moduleMetadata) as Map<*, *>
                val expectedVariantName = "${platform}ApiElements-published"
                val apiVariant = (metadata["variants"] as? List<*>)
                    .orEmpty()
                    .asSequence()
                    .mapNotNull { it as? Map<*, *> }
                    .firstOrNull { it["name"] == expectedVariantName }
                    ?: error("$expectedVariantName is missing from $moduleMetadata")
                val publishedApiModules = (apiVariant["dependencies"] as? List<*>)
                    .orEmpty()
                    .mapNotNull { dependency ->
                        (dependency as? Map<*, *>)?.let { "${it["group"]}:${it["module"]}" }
                    }
                    .toSet()
                val missing = requiredComposeApiModules - publishedApiModules
                check(missing.isEmpty()) {
                    "$platform API metadata for $path is missing public Compose dependencies: ${missing.sorted()}"
                }

                val pomFile = pomByPlatform.getValue(platform).get().asFile
                val pom = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(pomFile)
                val compilePomModules = pom.getElementsByTagName("dependency")
                    .let { nodes ->
                        buildSet {
                            repeat(nodes.length) { index ->
                                val dependency = nodes.item(index) as Element
                                val group = dependency.getElementsByTagName("groupId").item(0)?.textContent
                                val artifact = dependency.getElementsByTagName("artifactId").item(0)?.textContent
                                val scope = dependency.getElementsByTagName("scope").item(0)?.textContent
                                if (scope == "compile" && group != null && artifact != null) {
                                    val module = when (platform) {
                                        "desktop" -> artifact.removeSuffix("-desktop")
                                        "android" -> artifact.removeSuffix("-android")
                                        "wasmJs" -> artifact.removeSuffix("-wasm-js").removeSuffix("-wasmJs")
                                        else -> artifact
                                    }
                                    add("$group:$module")
                                }
                            }
                        }
                    }
                val missingFromPom = requiredComposeApiModules - compilePomModules
                check(missingFromPom.isEmpty()) {
                    "$platform POM for $path is missing compile-scope Compose dependencies: ${missingFromPom.sorted()}"
                }
            }
        }
    }

    tasks.matching { it.name == "check" }.configureEach {
        dependsOn(verifyPublicationApiDependencies)
    }
}
