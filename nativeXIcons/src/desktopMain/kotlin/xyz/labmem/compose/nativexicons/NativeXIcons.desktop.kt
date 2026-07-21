package xyz.labmem.compose.nativexicons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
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

private object NativeXIconsSource {
    @Volatile
    var installRoot: Path? = null
}

private object NativeSvgResourceCache {
    private val bytesByPath = ConcurrentHashMap<String, ByteArray>()

    fun bytes(path: String): ByteArray? {
        val installRoot = NativeXIconsSource.installRoot?.toAbsolutePath()?.normalize()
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
        NativeXIconsClasspathBundle.bytes(normalized)?.let { return it }
        val stream = NativeXIcons::class.java.classLoader.getResourceAsStream(normalized) ?: return null
        return stream.use { it.readBytes() }
    }
}

private object NativeXIconsClasspathBundle {
    private const val ArchivePath = "xicons-bundle.zip"

    @Volatile
    private var archive: NativeXIconsStoredZipArchive? = null

    fun bytes(path: String): ByteArray? {
        val loaded = archive ?: synchronized(this) {
            archive ?: loadArchive()?.also { archive = it }
        } ?: return null
        return loaded.read(path)
    }

    private fun loadArchive(): NativeXIconsStoredZipArchive? {
        val stream = NativeXIcons::class.java.classLoader.getResourceAsStream(ArchivePath) ?: return null
        return stream.use { NativeXIconsStoredZipArchive(it.readBytes()) }
    }
}

internal actual fun nativeXIconsConfigureInstallRoot(root: Any?) {
    NativeXIconsSource.installRoot = (root as? Path)?.toAbsolutePath()?.normalize()
    NativeSvgResourceCache.clear()
}

internal actual fun nativeXIconsManifestCacheKey(path: String): String {
    val installRoot = NativeXIconsSource.installRoot
    if (installRoot != null) {
        val manifestFile = installRoot.resolve(path).normalize()
        if (manifestFile.startsWith(installRoot) && Files.isRegularFile(manifestFile)) {
            return "fs:${manifestFile.toAbsolutePath().normalize()}"
        }
    }
    return "cp:$path"
}

internal actual fun nativeXIconsReadManifestLines(path: String): List<String> {
    val installRoot = NativeXIconsSource.installRoot
    if (installRoot != null) {
        val manifestFile = installRoot.resolve(path).normalize()
        if (manifestFile.startsWith(installRoot) && Files.isRegularFile(manifestFile)) {
            return manifestFile.toFile().readLines(Charsets.UTF_8)
        }
    }
    NativeXIconsClasspathBundle.bytes(path)?.let { bytes ->
        return bytes.toString(Charsets.UTF_8).lineSequence().toList()
    }
    val stream = NativeXIcons::class.java.classLoader.getResourceAsStream(path) ?: return emptyList()
    return stream.bufferedReader(Charsets.UTF_8).useLines { it.toList() }
}

@Composable
actual fun rememberNativeXIconPainter(
    resourcePath: String,
    tint: Color,
): Painter? {
    return remember(resourcePath, tint, NativeXIconsSource.installRoot) {
        val bytes = NativeSvgResourceCache.bytes(resourcePath) ?: return@remember null
        val coloredSvg = bytes
            .toString(Charsets.UTF_8)
            .replace("currentColor", tint.toSvgColor())
            .encodeToByteArray()
        val dom = Data.makeFromBytes(coloredSvg).use(::SVGDOM)
        NativeSvgPainter(dom, Density(1f))
    }
}

private class NativeSvgPainter(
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

private fun Color.toSvgColor(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "rgba($r,$g,$b,$alpha)"
}
