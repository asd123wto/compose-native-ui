package xyz.labmem.compose.nativexicons

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.Data
import org.jetbrains.skia.Rect
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import org.jetbrains.skia.svg.SVGPreserveAspectRatio
import org.jetbrains.skia.svg.SVGPreserveAspectRatioAlign
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

data class NativeXIconRef(
    val pack: String,
    val name: String,
    val resourcePath: String,
) {
    val key: String
        get() = "$pack:$name"
}

object NativeXIcons {
    private const val ManifestPath = "xicons/manifest.tsv"

    val all: List<NativeXIconRef>
        get() = registry().all

    val packs: List<String>
        get() = registry().packs

    operator fun get(key: String): NativeXIconRef? {
        return registry().byKey[key]
    }

    internal fun configureInstallRoot(root: Path?) {
        NativeXIconsSource.installRoot = root?.toAbsolutePath()?.normalize()
        NativeXIconsRegistryCache.clear()
        NativeSvgResourceCache.clear()
    }

    private fun registry(): NativeXIconRegistry {
        val source = resolveManifestSource()
        return NativeXIconsRegistryCache.getOrLoad(source.cacheKey) {
            NativeXIconRegistry(
                cacheKey = source.cacheKey,
                all = source.reader().useLines { lines ->
                    lines.mapNotNull { line ->
                        val parts = line.split('\t')
                        if (parts.size != 3) null
                        else NativeXIconRef(
                            pack = parts[0],
                            name = parts[1],
                            resourcePath = parts[2],
                        )
                    }.toList()
                },
            )
        }
    }

    private fun resolveManifestSource(): NativeManifestSource {
        val installRoot = NativeXIconsSource.installRoot
        if (installRoot != null) {
            val manifestFile = installRoot.resolve(ManifestPath)
            if (Files.isRegularFile(manifestFile)) {
                return NativeManifestSource.FileSystem(manifestFile)
            }
        }
        return NativeManifestSource.Classpath(ManifestPath)
    }
}

private data class NativeXIconRegistry(
    val cacheKey: String,
    val all: List<NativeXIconRef>,
) {
    val byKey: Map<String, NativeXIconRef> = all.associateBy { it.key }
    val packs: List<String> = all.map { it.pack }.distinct().sorted()
}

private sealed interface NativeManifestSource {
    val cacheKey: String
    fun reader() = when (this) {
        is FileSystem -> path.toFile().bufferedReader(Charsets.UTF_8)
        is Classpath -> {
            val stream = NativeXIcons::class.java.classLoader.getResourceAsStream(path)
            if (stream == null) {
                "".reader()
            } else {
                stream.bufferedReader(Charsets.UTF_8)
            }
        }
    }

    data class FileSystem(val path: Path) : NativeManifestSource {
        override val cacheKey: String = "fs:${path.toAbsolutePath().normalize()}"
    }

    data class Classpath(val path: String) : NativeManifestSource {
        override val cacheKey: String = "cp:$path"
    }
}

private object NativeXIconsSource {
    @Volatile
    var installRoot: Path? = null
}

private object NativeXIconsRegistryCache {
    @Volatile
    private var registry: NativeXIconRegistry? = null

    fun getOrLoad(cacheKey: String, loader: () -> NativeXIconRegistry): NativeXIconRegistry {
        registry?.takeIf { it.cacheKey == cacheKey }?.let { return it }
        return synchronized(this) {
            registry?.takeIf { it.cacheKey == cacheKey } ?: loader().also { registry = it }
        }
    }

    fun clear() {
        registry = null
    }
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
            val file = installRoot.resolve(path.removePrefix("/"))
            if (Files.isRegularFile(file)) {
                return Files.readAllBytes(file)
            }
        }
        val normalized = path.removePrefix("/")
        val stream = NativeXIcons::class.java.classLoader.getResourceAsStream(normalized) ?: return null
        return stream.use { it.readBytes() }
    }
}

@Composable
fun rememberNativeXIconPainter(
    resourcePath: String,
    tint: Color = Color.Black,
): Painter? {
    return remember(resourcePath, tint, NativeXIconsSource.installRoot) {
        val bytes = NativeSvgResourceCache.bytes(resourcePath) ?: return@remember null
        val coloredSvg = bytes
            .toString(Charsets.UTF_8)
            .replace("currentColor", tint.toSvgColor())
            .encodeToByteArray()
        NativeSvgPainter(SVGDOM(Data.makeFromBytes(coloredSvg)), Density(1f))
    }
}

@Composable
fun NativeXIcon(
    icon: NativeXIconRef,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
    contentDescription: String? = null,
) {
    val inheritedTint = LocalContentColor.current
    val effectiveTint = if (tint == Color.Unspecified) inheritedTint else tint
    val painter = rememberNativeXIconPainter(icon.resourcePath, effectiveTint)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (painter != null) {
            Icon(
                painter = painter,
                contentDescription = contentDescription ?: icon.name,
                tint = Color.Unspecified,
                modifier = Modifier.fillMaxSize(),
            )
        }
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
            dom.render(canvas.nativeCanvas)
        }
    }
}

private fun Color.toSvgColor(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "rgba($r,$g,$b,$alpha)"
}
