package xyz.labmem.compose.nativetwemoji

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.InputStream
import java.nio.file.*
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

data class NativeTwemojiBootstrapProgress(
    val stage: String,
    val detail: String,
    val fraction: Float? = null,
)

data class NativeTwemojiInstallResult(
    val installRoot: Path,
    val version: String,
    val entryCount: Int,
    val installedNow: Boolean,
)

object NativeTwemojiBootstrap {
    private const val BundleArchivePath = "twemoji-bundle.zip"
    private const val BundleMetadataPath = "twemoji-bundle.properties"
    private const val InstallVersionFileName = ".twemoji.version"
    private val lock = Any()

    suspend fun ensureInstalled(
        appName: String = "NativeUI Desktop",
        onProgress: (NativeTwemojiBootstrapProgress) -> Unit = {},
    ): NativeTwemojiInstallResult = withContext(Dispatchers.IO) {
        synchronized(lock) {
            installBlocking(appName, onProgress)
        }
    }

    private fun installBlocking(
        appName: String,
        onProgress: (NativeTwemojiBootstrapProgress) -> Unit,
    ): NativeTwemojiInstallResult {
        onProgress(NativeTwemojiBootstrapProgress("Checking twemoji library", "Checking local cache..."))
        detectDevelopmentInstallRoot()?.let { developmentRoot ->
            val manifestFile = developmentRoot.resolve("twemoji/manifest.tsv")
            val entryCount = if (Files.isRegularFile(manifestFile)) {
                Files.newBufferedReader(manifestFile).useLines { lines -> lines.count() }
            } else {
                0
            }
            NativeTwemoji.configureInstallRoot(developmentRoot)
            onProgress(
                NativeTwemojiBootstrapProgress(
                    "Using development twemoji library",
                    "Loaded $entryCount twemoji assets directly from project resources.",
                    1f,
                ),
            )
            return NativeTwemojiInstallResult(
                installRoot = developmentRoot,
                version = "dev",
                entryCount = entryCount,
                installedNow = false,
            )
        }

        val cacheLocation = resolveCacheLocation()
        val cacheRoot = nativeTwemojiPrepareCacheRoot(cacheLocation.root)
        val installRoot = nativeTwemojiResolveInstallRoot(
            appName = appName,
            cacheRoot = cacheRoot,
            includeCacheDirectory = cacheLocation.includeCacheDirectory,
        )
        val metadata = loadBundleMetadata()
        nativeTwemojiCreateCacheDirectories(installRoot, cacheRoot)

        val versionFile = installRoot.resolve(InstallVersionFileName)
        val manifestFile = installRoot.resolve("twemoji/manifest.tsv")
        val installedVersion = versionFile.takeIf { Files.isRegularFile(it) }?.let { Files.readString(it).trim() }
        if (installedVersion == metadata.version && Files.isRegularFile(manifestFile)) {
            NativeTwemoji.configureInstallRoot(installRoot)
            onProgress(NativeTwemojiBootstrapProgress("Twemoji library ready", "Loaded ${metadata.entryCount} assets.", 1f))
            return NativeTwemojiInstallResult(
                installRoot = installRoot,
                version = metadata.version,
                entryCount = metadata.entryCount,
                installedNow = false,
            )
        }

        val firstInstall = !Files.isRegularFile(manifestFile)
        onProgress(
            NativeTwemojiBootstrapProgress(
                stage = if (firstInstall) "Preparing twemoji library" else "Updating twemoji library",
                detail = if (firstInstall) {
                    "First launch requires extracting twemoji assets."
                } else {
                    "Detected twemoji library version change. Updating local assets."
                },
                fraction = 0f,
            ),
        )

        val tempRoot = requireTwemojiCacheContainedPath(
            installRoot.parent.resolve("${installRoot.fileName}.tmp-${System.currentTimeMillis()}"),
            cacheRoot,
        )
        nativeTwemojiDeleteRecursively(tempRoot, cacheRoot)
        nativeTwemojiCreateCacheDirectories(tempRoot, cacheRoot)

        val archiveStream = NativeTwemojiBootstrap::class.java.classLoader.getResourceAsStream(metadata.archive)
            ?: error("Missing bundled twemoji archive: ${metadata.archive}")

        archiveStream.use { stream ->
            extractBundle(
                input = stream,
                targetRoot = tempRoot,
                totalEntries = metadata.archiveEntryCount,
                onProgress = onProgress,
            )
        }

        Files.writeString(tempRoot.resolve(InstallVersionFileName), metadata.version)

        nativeTwemojiDeleteRecursively(installRoot, cacheRoot)
        nativeTwemojiMoveWithinCache(tempRoot, installRoot, cacheRoot)
        NativeTwemoji.configureInstallRoot(installRoot)

        onProgress(NativeTwemojiBootstrapProgress("Twemoji library ready", "Loaded ${metadata.entryCount} assets.", 1f))
        return NativeTwemojiInstallResult(
            installRoot = installRoot,
            version = metadata.version,
            entryCount = metadata.entryCount,
            installedNow = true,
        )
    }

    private fun loadBundleMetadata(): BundleMetadata {
        val stream = NativeTwemojiBootstrap::class.java.classLoader.getResourceAsStream(BundleMetadataPath)
            ?: error("Missing bundled twemoji metadata: $BundleMetadataPath")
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
        onProgress: (NativeTwemojiBootstrapProgress) -> Unit,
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
                                NativeTwemojiBootstrapProgress(
                                    stage = "Extracting twemoji library",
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
            .map { it.resolve("nativeTwemoji").resolve("src").resolve("desktopMain").resolve("resources") }
            .firstOrNull { root ->
                Files.isRegularFile(root.resolve("twemoji/manifest.tsv"))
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

internal fun nativeTwemojiResolveInstallRoot(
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
        .resolve("nativeTwemoji")
        .toAbsolutePath()
        .normalize()
    return requireTwemojiCacheContainedPath(installRoot, normalizedCacheRoot)
}

private fun nativeTwemojiPrepareCacheRoot(cacheRoot: Path): Path {
    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    Files.createDirectories(normalizedCacheRoot)
    require(Files.isDirectory(normalizedCacheRoot)) {
        "Twemoji cache root is not a directory: $normalizedCacheRoot"
    }
    return normalizedCacheRoot.toRealPath()
}

internal fun nativeTwemojiCreateCacheDirectories(path: Path, cacheRoot: Path): Path {
    val normalizedCacheRoot = requireTwemojiCacheRoot(cacheRoot)
    val safePath = requireTwemojiCacheContainedPath(path, normalizedCacheRoot)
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
            "Refusing to use a non-directory or symbolic link in the Twemoji cache: $current"
        }
        requireTwemojiCacheContainedPath(current, normalizedCacheRoot)
    }
    return safePath
}

internal fun nativeTwemojiDeleteRecursively(path: Path, cacheRoot: Path) {
    val normalizedCacheRoot = requireTwemojiCacheRoot(cacheRoot)
    val safePath = requireTwemojiCacheContainedPath(
        path = path,
        cacheRoot = normalizedCacheRoot,
        allowFinalSymbolicLink = true,
    )
    if (!Files.exists(safePath, LinkOption.NOFOLLOW_LINKS)) return
    val paths = Files.walk(safePath).use { walk -> walk.toList() }
    paths.forEach { candidate ->
        requireTwemojiCacheContainedPath(
            path = candidate,
            cacheRoot = normalizedCacheRoot,
            allowFinalSymbolicLink = true,
        )
    }
    paths.sortedWith(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
}

internal fun nativeTwemojiMoveWithinCache(source: Path, target: Path, cacheRoot: Path) {
    val normalizedCacheRoot = requireTwemojiCacheRoot(cacheRoot)
    val safeSource = requireTwemojiCacheContainedPath(source, normalizedCacheRoot)
    val safeTarget = requireTwemojiCacheContainedPath(target, normalizedCacheRoot)
    nativeTwemojiCreateCacheDirectories(
        safeTarget.parent ?: error("Twemoji cache target has no parent: $safeTarget"),
        normalizedCacheRoot,
    )
    requireTwemojiCacheContainedPath(
        safeSource.parent ?: error("Twemoji cache source has no parent: $safeSource"),
        normalizedCacheRoot,
    )
    requireTwemojiCacheContainedPath(
        safeTarget.parent ?: error("Twemoji cache target has no parent: $safeTarget"),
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
    requireTwemojiCacheContainedPath(safeTarget, normalizedCacheRoot)
}

private fun requireTwemojiCacheRoot(cacheRoot: Path): Path {
    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    require(Files.isDirectory(normalizedCacheRoot, LinkOption.NOFOLLOW_LINKS)) {
        "Twemoji cache root is missing, is not a directory, or is a symbolic link: $normalizedCacheRoot"
    }
    require(!Files.isSymbolicLink(normalizedCacheRoot)) {
        "Twemoji cache root must be resolved before use: $normalizedCacheRoot"
    }
    return normalizedCacheRoot
}

private fun requireTwemojiCacheContainedPath(
    path: Path,
    cacheRoot: Path,
    allowFinalSymbolicLink: Boolean = false,
): Path {
    val normalizedCacheRoot = cacheRoot.toAbsolutePath().normalize()
    val normalizedPath = path.toAbsolutePath().normalize()
    require(normalizedPath != normalizedCacheRoot && normalizedPath.startsWith(normalizedCacheRoot)) {
        "Refusing to access a path outside the twemoji cache root: $normalizedPath"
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
                "Refusing to follow a symbolic link in the Twemoji cache: $current"
            }
        } else {
            require(current.toRealPath().startsWith(realCacheRoot)) {
                "Refusing to access a path outside the Twemoji cache root: $current"
            }
        }
    }
    return normalizedPath
}
