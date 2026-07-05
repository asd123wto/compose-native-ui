package xyz.labmem.compose.nativexicons

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.Comparator
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

data class NativeXIconsBootstrapProgress(
    val stage: String,
    val detail: String,
    val fraction: Float? = null,
)

data class NativeXIconsInstallResult(
    val installRoot: Path,
    val version: String,
    val entryCount: Int,
    val installedNow: Boolean,
)

object NativeXIconsBootstrap {
    private const val BundleArchivePath = "xicons-bundle.zip"
    private const val BundleMetadataPath = "xicons-bundle.properties"
    private const val InstallVersionFileName = ".xicons.version"
    private val lock = Any()

    suspend fun ensureInstalled(
        appName: String = "NativeUI Desktop",
        onProgress: (NativeXIconsBootstrapProgress) -> Unit = {},
    ): NativeXIconsInstallResult = withContext(Dispatchers.IO) {
        synchronized(lock) {
            installBlocking(appName, onProgress)
        }
    }

    private fun installBlocking(
        appName: String,
        onProgress: (NativeXIconsBootstrapProgress) -> Unit,
    ): NativeXIconsInstallResult {
        onProgress(NativeXIconsBootstrapProgress("Checking icon library", "Checking local cache..."))
        detectDevelopmentInstallRoot()?.let { developmentRoot ->
            val manifestFile = developmentRoot.resolve("xicons/manifest.tsv")
            val entryCount = if (Files.isRegularFile(manifestFile)) {
                Files.newBufferedReader(manifestFile).useLines { lines -> lines.count() }
            } else {
                0
            }
            NativeXIcons.configureInstallRoot(developmentRoot)
            onProgress(
                NativeXIconsBootstrapProgress(
                    "Using development icon library",
                    "Loaded $entryCount icons directly from project resources.",
                    1f,
                ),
            )
            return NativeXIconsInstallResult(
                installRoot = developmentRoot,
                version = "dev",
                entryCount = entryCount,
                installedNow = false,
            )
        }

        val metadata = loadBundleMetadata()
        val installRoot = resolveInstallRoot(appName)
        Files.createDirectories(installRoot)

        val versionFile = installRoot.resolve(InstallVersionFileName)
        val manifestFile = installRoot.resolve("xicons/manifest.tsv")
        val installedVersion = versionFile.takeIf { Files.isRegularFile(it) }?.let { Files.readString(it).trim() }
        if (installedVersion == metadata.version && Files.isRegularFile(manifestFile)) {
            NativeXIcons.configureInstallRoot(installRoot)
            onProgress(NativeXIconsBootstrapProgress("Icon library ready", "Loaded ${metadata.entryCount} icons.", 1f))
            return NativeXIconsInstallResult(
                installRoot = installRoot,
                version = metadata.version,
                entryCount = metadata.entryCount,
                installedNow = false,
            )
        }

        val firstInstall = !Files.isRegularFile(manifestFile)
        onProgress(
            NativeXIconsBootstrapProgress(
                stage = if (firstInstall) "Preparing icon library" else "Updating icon library",
                detail = if (firstInstall) {
                    "First launch requires extracting xicons assets."
                } else {
                    "Detected icon library version change. Updating local assets."
                },
                fraction = 0f,
            ),
        )

        val tempRoot = installRoot.parent.resolve("${installRoot.fileName}.tmp-${System.currentTimeMillis()}")
        deleteRecursively(tempRoot)
        Files.createDirectories(tempRoot)

        val archiveStream = NativeXIconsBootstrap::class.java.classLoader.getResourceAsStream(metadata.archive)
            ?: error("Missing bundled xicons archive: ${metadata.archive}")

        archiveStream.use { stream ->
            extractBundle(
                input = stream,
                targetRoot = tempRoot,
                totalEntries = metadata.entryCount,
                onProgress = onProgress,
            )
        }

        Files.writeString(tempRoot.resolve(InstallVersionFileName), metadata.version)

        deleteRecursively(installRoot)
        Files.move(tempRoot, installRoot, StandardCopyOption.REPLACE_EXISTING)
        NativeXIcons.configureInstallRoot(installRoot)

        onProgress(NativeXIconsBootstrapProgress("Icon library ready", "Loaded ${metadata.entryCount} icons.", 1f))
        return NativeXIconsInstallResult(
            installRoot = installRoot,
            version = metadata.version,
            entryCount = metadata.entryCount,
            installedNow = true,
        )
    }

    private fun loadBundleMetadata(): BundleMetadata {
        val stream = NativeXIconsBootstrap::class.java.classLoader.getResourceAsStream(BundleMetadataPath)
            ?: error("Missing bundled xicons metadata: $BundleMetadataPath")
        val properties = Properties()
        stream.use { properties.load(it) }
        return BundleMetadata(
            version = properties.getProperty("version").orEmpty(),
            archive = properties.getProperty("archive").orEmpty().ifBlank { BundleArchivePath },
            entryCount = properties.getProperty("entryCount")?.toIntOrNull() ?: 0,
        )
    }

    private fun extractBundle(
        input: InputStream,
        targetRoot: Path,
        totalEntries: Int,
        onProgress: (NativeXIconsBootstrapProgress) -> Unit,
    ) {
        var processedEntries = 0
        ZipInputStream(BufferedInputStream(input)).use { zip ->
            generateSequence { zip.nextEntry }
                .forEach { entry ->
                    extractEntry(zip, entry, targetRoot)
                    if (!entry.isDirectory) {
                        processedEntries += 1
                        val fraction = if (totalEntries > 0) processedEntries / totalEntries.toFloat() else null
                        if (processedEntries == 1 || processedEntries % 200 == 0 || processedEntries >= totalEntries) {
                            onProgress(
                                NativeXIconsBootstrapProgress(
                                    stage = "Extracting icon library",
                                    detail = "Processed $processedEntries / $totalEntries files",
                                    fraction = fraction,
                                ),
                            )
                        }
                    }
                    zip.closeEntry()
                }
        }
    }

    private fun extractEntry(
        zip: ZipInputStream,
        entry: ZipEntry,
        targetRoot: Path,
    ) {
        val target = targetRoot.resolve(entry.name).normalize()
        require(target.startsWith(targetRoot)) { "Zip entry escapes target directory: ${entry.name}" }
        if (entry.isDirectory) {
            Files.createDirectories(target)
            return
        }
        target.parent?.let { Files.createDirectories(it) }
        Files.newOutputStream(target).use { output ->
            zip.copyTo(output)
        }
    }

    private fun resolveInstallRoot(appName: String): Path {
        val localAppData = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }?.let(Path::of)
        return when {
            localAppData != null -> localAppData.resolve(appName).resolve("cache").resolve("nativeXIcons")
            System.getProperty("os.name").contains("Mac", ignoreCase = true) ->
                Path.of(System.getProperty("user.home"), "Library", "Caches", appName, "nativeXIcons")
            else -> Path.of(System.getProperty("user.home"), ".cache", appName, "nativeXIcons")
        }
    }

    private fun detectDevelopmentInstallRoot(): Path? {
        val userDir = runCatching { Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize() }.getOrNull()
            ?: return null
        return generateSequence(userDir) { current -> current.parent }
            .take(8)
            .map { it.resolve("nativeXIcons").resolve("src").resolve("desktopMain").resolve("resources") }
            .firstOrNull { root ->
                Files.isRegularFile(root.resolve("xicons/manifest.tsv"))
            }
    }

    private fun deleteRecursively(path: Path) {
        if (!Files.exists(path)) return
        Files.walk(path).use { walk ->
            walk.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
        }
    }

    private data class BundleMetadata(
        val version: String,
        val archive: String,
        val entryCount: Int,
    )
}
