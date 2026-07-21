package xyz.labmem.compose.nativexicons

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.InputStream
import java.nio.file.*
import java.util.*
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

        val cacheLocation = resolveCacheLocation()
        val cacheRoot = nativeXIconsPrepareCacheRoot(cacheLocation.root)
        val installRoot = nativeXIconsResolveInstallRoot(
            appName = appName,
            cacheRoot = cacheRoot,
            includeCacheDirectory = cacheLocation.includeCacheDirectory,
        )
        val metadata = loadBundleMetadata()
        nativeXIconsCreateCacheDirectories(installRoot, cacheRoot)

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

        val tempRoot = requireXIconsCacheContainedPath(
            installRoot.parent.resolve("${installRoot.fileName}.tmp-${System.currentTimeMillis()}"),
            cacheRoot,
        )
        nativeXIconsDeleteRecursively(tempRoot, cacheRoot)
        nativeXIconsCreateCacheDirectories(tempRoot, cacheRoot)

        val archiveStream = NativeXIconsBootstrap::class.java.classLoader.getResourceAsStream(metadata.archive)
            ?: error("Missing bundled xicons archive: ${metadata.archive}")

        archiveStream.use { stream ->
            extractBundle(
                input = stream,
                targetRoot = tempRoot,
                totalEntries = metadata.archiveEntryCount,
                onProgress = onProgress,
            )
        }

        Files.writeString(tempRoot.resolve(InstallVersionFileName), metadata.version)

        nativeXIconsDeleteRecursively(installRoot, cacheRoot)
        nativeXIconsMoveWithinCache(tempRoot, installRoot, cacheRoot)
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
        val entryCount = properties.getProperty("entryCount")?.toIntOrNull() ?: 0
        return BundleMetadata(
            version = properties.getProperty("version").orEmpty(),
            archive = properties.getProperty("archive").orEmpty().ifBlank { BundleArchivePath },
            entryCount = entryCount,
            archiveEntryCount = properties.getProperty("archiveEntryCount")?.toIntOrNull() ?: entryCount,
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

    private fun resolveCacheLocation(): CacheLocation {
        val localAppData = System.getenv("LOCALAPPDATA")
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { Path.of(it) }.getOrNull() }
        val osName = System.getProperty("os.name").orEmpty()
        val userHome = System.getProperty("user.home").orEmpty().ifBlank { "." }
        val root = when {
            localAppData != null -> localAppData
            osName.contains("Mac", ignoreCase = true) || osName.contains("Darwin", ignoreCase = true) ->
                Path.of(userHome, "Library", "Caches")
            else -> Path.of(userHome, ".cache")
        }
        return CacheLocation(
            root = root.toAbsolutePath().normalize(),
            includeCacheDirectory = localAppData != null,
        )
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

    private data class BundleMetadata(
        val version: String,
        val archive: String,
        val entryCount: Int,
        val archiveEntryCount: Int,
    )

    private data class CacheLocation(
        val root: Path,
        val includeCacheDirectory: Boolean,
    )
}

internal fun nativeXIconsResolveInstallRoot(
    appName: String,
    cacheRoot: Path,
    includeCacheDirectory: Boolean = true,
): Path {
    require(appName.isNotBlank()) { "appName must not be blank" }
    require(appName != "." && appName != "..") { "appName must be a directory name, not a path" }
    require(appName.none { it == '/' || it == '\\' || it == ':' || it.isISOControl() }) {
        "appName must not contain path separators, drive prefixes, or control characters"
    }
    val appPath = runCatching { Path.of(appName) }
        .getOrElse { throw IllegalArgumentException("appName is not a valid directory name", it) }
    require(!appPath.isAbsolute && appPath.nameCount == 1) { "appName must be a single directory name" }

    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    val appRoot = normalizedCacheRoot.resolve(appName)
    val installRoot = (if (includeCacheDirectory) appRoot.resolve("cache") else appRoot)
        .resolve("nativeXIcons")
        .toAbsolutePath()
        .normalize()
    return requireXIconsCacheContainedPath(installRoot, normalizedCacheRoot)
}

private fun nativeXIconsPrepareCacheRoot(cacheRoot: Path): Path {
    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    Files.createDirectories(normalizedCacheRoot)
    require(Files.isDirectory(normalizedCacheRoot)) {
        "XIcons cache root is not a directory: $normalizedCacheRoot"
    }
    return normalizedCacheRoot.toRealPath()
}

internal fun nativeXIconsCreateCacheDirectories(path: Path, cacheRoot: Path): Path {
    val normalizedCacheRoot = requireXIconsCacheRoot(cacheRoot)
    val safePath = requireXIconsCacheContainedPath(path, normalizedCacheRoot)
    var current = normalizedCacheRoot
    normalizedCacheRoot.relativize(safePath).forEach { segment ->
        current = current.resolve(segment)
        if (!Files.exists(current, LinkOption.NOFOLLOW_LINKS)) {
            try {
                Files.createDirectory(current)
            } catch (_: FileAlreadyExistsException) {
                // Another process may have created it; validate the resulting entry below.
            }
        }
        require(Files.isDirectory(current, LinkOption.NOFOLLOW_LINKS) && !Files.isSymbolicLink(current)) {
            "Refusing to use a non-directory or symbolic link in the XIcons cache: $current"
        }
        requireXIconsCacheContainedPath(current, normalizedCacheRoot)
    }
    return safePath
}

internal fun nativeXIconsDeleteRecursively(path: Path, cacheRoot: Path) {
    val normalizedCacheRoot = requireXIconsCacheRoot(cacheRoot)
    val safePath = requireXIconsCacheContainedPath(
        path = path,
        cacheRoot = normalizedCacheRoot,
        allowFinalSymbolicLink = true,
    )
    if (!Files.exists(safePath, LinkOption.NOFOLLOW_LINKS)) return
    val paths = Files.walk(safePath).use { walk -> walk.toList() }
    paths.forEach { candidate ->
        requireXIconsCacheContainedPath(
            path = candidate,
            cacheRoot = normalizedCacheRoot,
            allowFinalSymbolicLink = true,
        )
    }
    paths.sortedWith(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
}

internal fun nativeXIconsMoveWithinCache(source: Path, target: Path, cacheRoot: Path) {
    val normalizedCacheRoot = requireXIconsCacheRoot(cacheRoot)
    val safeSource = requireXIconsCacheContainedPath(source, normalizedCacheRoot)
    val safeTarget = requireXIconsCacheContainedPath(target, normalizedCacheRoot)
    nativeXIconsCreateCacheDirectories(
        safeTarget.parent ?: error("XIcons cache target has no parent: $safeTarget"),
        normalizedCacheRoot,
    )
    requireXIconsCacheContainedPath(
        safeSource.parent ?: error("XIcons cache source has no parent: $safeSource"),
        normalizedCacheRoot,
    )
    requireXIconsCacheContainedPath(
        safeTarget.parent ?: error("XIcons cache target has no parent: $safeTarget"),
        normalizedCacheRoot,
    )
    try {
        Files.move(
            safeSource,
            safeTarget,
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING,
        )
    } catch (_: AtomicMoveNotSupportedException) {
        Files.move(safeSource, safeTarget, StandardCopyOption.REPLACE_EXISTING)
    }
    requireXIconsCacheContainedPath(safeTarget, normalizedCacheRoot)
}

private fun requireXIconsCacheRoot(cacheRoot: Path): Path {
    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    require(Files.isDirectory(normalizedCacheRoot, LinkOption.NOFOLLOW_LINKS)) {
        "XIcons cache root is missing, is not a directory, or is a symbolic link: $normalizedCacheRoot"
    }
    require(!Files.isSymbolicLink(normalizedCacheRoot)) {
        "XIcons cache root must be resolved before use: $normalizedCacheRoot"
    }
    return normalizedCacheRoot
}

private fun requireXIconsCacheContainedPath(
    path: Path,
    cacheRoot: Path,
    allowFinalSymbolicLink: Boolean = false,
): Path {
    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    val normalizedPath = path.toAbsolutePath().normalize()
    require(normalizedPath != normalizedCacheRoot && normalizedPath.startsWith(normalizedCacheRoot)) {
        "Refusing to access a path outside the xicons cache root: $normalizedPath"
    }
    if (!Files.exists(normalizedCacheRoot, LinkOption.NOFOLLOW_LINKS)) return normalizedPath

    val realCacheRoot = normalizedCacheRoot.toRealPath()
    var current = normalizedCacheRoot
    val segments = normalizedCacheRoot.relativize(normalizedPath).toList()
    segments.forEachIndexed { index, segment ->
        current = current.resolve(segment)
        if (!Files.exists(current, LinkOption.NOFOLLOW_LINKS)) return@forEachIndexed
        val isFinalSegment = index == segments.lastIndex
        if (Files.isSymbolicLink(current)) {
            require(isFinalSegment && allowFinalSymbolicLink) {
                "Refusing to follow a symbolic link in the XIcons cache: $current"
            }
        } else {
            require(current.toRealPath().startsWith(realCacheRoot)) {
                "Refusing to access a path outside the XIcons cache root: $current"
            }
        }
    }
    return normalizedPath
}
