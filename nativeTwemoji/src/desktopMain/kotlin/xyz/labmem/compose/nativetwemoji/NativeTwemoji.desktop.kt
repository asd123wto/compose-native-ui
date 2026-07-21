package xyz.labmem.compose.nativetwemoji

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.Data
import org.jetbrains.skia.Rect
import org.jetbrains.skia.svg.*
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

private object NativeTwemojiSource {
    @Volatile
    var installRoot: Path? = null
}

private object NativeTwemojiSvgResourceCache {
    private val bytesByPath = ConcurrentHashMap<String, ByteArray>()

    fun bytes(path: String): ByteArray? {
        val installRoot = NativeTwemojiSource.installRoot?.toAbsolutePath()?.normalize()
        val cacheKey = "${installRoot ?: "classpath"}|$path"
        return bytesByPath[cacheKey] ?: loadBytes(path, installRoot)?.also { bytesByPath[cacheKey] = it }
    }

    fun clear() {
        bytesByPath.clear()
    }

    private fun loadBytes(path: String, installRoot: Path?): ByteArray? {
        if (installRoot != null) {
            val file = installRoot.resolve(path.removePrefix("/")).normalize()
            if (file.startsWith(installRoot) && Files.isRegularFile(file)) {
                return Files.readAllBytes(file)
            }
        }
        val normalized = path.removePrefix("/")
        NativeTwemojiClasspathBundle.bytes(normalized)?.let { return it }
        val stream = NativeTwemoji::class.java.classLoader.getResourceAsStream(normalized) ?: return null
        return stream.use { it.readBytes() }
    }
}

private object NativeTwemojiClasspathBundle {
    private const val ArchivePath = "twemoji-bundle.zip"

    @Volatile
    private var archive: NativeTwemojiStoredZipArchive? = null

    fun bytes(path: String): ByteArray? {
        val loaded = archive ?: synchronized(this) {
            archive ?: loadArchive()?.also { archive = it }
        } ?: return null
        return loaded.read(path)
    }

    private fun loadArchive(): NativeTwemojiStoredZipArchive? {
        val stream = NativeTwemoji::class.java.classLoader.getResourceAsStream(ArchivePath) ?: return null
        return stream.use { NativeTwemojiStoredZipArchive(it.readBytes()) }
    }
}

internal actual fun nativeTwemojiConfigureInstallRoot(root: Any?) {
    NativeTwemojiSource.installRoot = (root as? Path)?.toAbsolutePath()?.normalize()
    NativeTwemojiSvgResourceCache.clear()
}

internal actual fun nativeTwemojiManifestCacheKey(path: String): String {
    val installRoot = NativeTwemojiSource.installRoot
    if (installRoot != null) {
        val manifestFile = installRoot.resolve(path).normalize()
        if (manifestFile.startsWith(installRoot) && Files.isRegularFile(manifestFile)) {
            return "fs:${manifestFile.toAbsolutePath().normalize()}"
        }
    }
    return "cp:$path"
}

internal actual fun nativeTwemojiReadManifestLines(path: String): List<String> {
    val installRoot = NativeTwemojiSource.installRoot
    if (installRoot != null) {
        val manifestFile = installRoot.resolve(path).normalize()
        if (manifestFile.startsWith(installRoot) && Files.isRegularFile(manifestFile)) {
            return manifestFile.toFile().readLines(Charsets.UTF_8)
        }
    }
    NativeTwemojiClasspathBundle.bytes(path)?.let { bytes ->
        return bytes.toString(Charsets.UTF_8).lineSequence().toList()
    }
    val stream = NativeTwemoji::class.java.classLoader.getResourceAsStream(path) ?: return emptyList()
    return stream.bufferedReader(Charsets.UTF_8).useLines { it.toList() }
}

@Composable
actual fun rememberNativeTwemojiPainter(resourcePath: String): Painter? {
    return remember(resourcePath, NativeTwemojiSource.installRoot) {
        val bytes = NativeTwemojiSvgResourceCache.bytes(resourcePath) ?: return@remember null
        val dom = Data.makeFromBytes(bytes).use(::SVGDOM)
        NativeTwemojiSvgPainter(dom, Density(1f))
    }
}

private class NativeTwemojiSvgPainter(
    private val dom: SVGDOM,
    private val density: Density,
) : Painter() {
    private val root = dom.root
    private val defaultSizePx: Size = run {
        val width = root?.width?.withUnit(SVGLengthUnit.PX)?.value ?: 0f
        val height = root?.height?.withUnit(SVGLengthUnit.PX)?.value ?: 0f
        if (width == 0f && height == 0f) Size.Unspecified else Size(width, height)
    }

    init {
        if (root?.viewBox == null && defaultSizePx.isSpecified) {
            root?.viewBox = Rect.makeXYWH(0f, 0f, defaultSizePx.width, defaultSizePx.height)
        }
    }

    override val intrinsicSize: Size
        get() = if (defaultSizePx.isSpecified) defaultSizePx * density.density else Size.Unspecified

    override fun DrawScope.onDraw() {
        drawIntoCanvas { canvas ->
            root?.width = SVGLength(size.width, SVGLengthUnit.PX)
            root?.height = SVGLength(size.height, SVGLengthUnit.PX)
            root?.preserveAspectRatio = SVGPreserveAspectRatio(SVGPreserveAspectRatioAlign.NONE)
            dom.render(canvas.skiaCanvas)
        }
    }
}
