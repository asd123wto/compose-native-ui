package xyz.labmem.compose.nativetwemoji

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.Data
import org.jetbrains.skia.Rect
import org.jetbrains.skia.svg.*
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

data class NativeTwemojiRef(
    val pack: String,
    val name: String,
    val resourcePath: String,
) {
    val key: String
        get() = "$pack:$name"
}

object NativeTwemoji {
    private const val ManifestPath = "twemoji/manifest.tsv"

    val all: List<NativeTwemojiRef>
        get() = registry().all

    val packs: List<String>
        get() = registry().packs

    operator fun get(key: String): NativeTwemojiRef? {
        return registry().byKey[key]
    }

    fun codepoint(codepoint: String): NativeTwemojiRef? {
        return this["twemoji:$codepoint"]
    }

    fun resultStatus(code: Int): NativeTwemojiRef? {
        return codepoint(
            when (code) {
                403 -> "1f91a"
                404 -> "1f914"
                418 -> "1f375"
                500 -> "1f635"
                else -> return null
            },
        )
    }

    internal fun configureInstallRoot(root: Path?) {
        NativeTwemojiSource.installRoot = root?.toAbsolutePath()?.normalize()
        NativeTwemojiRegistryCache.clear()
        NativeTwemojiSvgResourceCache.clear()
    }

    private fun registry(): NativeTwemojiRegistry {
        val source = resolveManifestSource()
        return NativeTwemojiRegistryCache.getOrLoad(source.cacheKey) {
            NativeTwemojiRegistry(
                cacheKey = source.cacheKey,
                all = source.reader().useLines { lines ->
                    lines.mapNotNull { line ->
                        val parts = line.split('\t')
                        if (parts.size != 3) {
                            null
                        } else {
                            NativeTwemojiRef(
                                pack = parts[0],
                                name = parts[1],
                                resourcePath = parts[2],
                            )
                        }
                    }.toList()
                },
            )
        }
    }

    private fun resolveManifestSource(): NativeTwemojiManifestSource {
        val installRoot = NativeTwemojiSource.installRoot
        if (installRoot != null) {
            val manifestFile = installRoot.resolve(ManifestPath)
            if (Files.isRegularFile(manifestFile)) {
                return NativeTwemojiManifestSource.FileSystem(manifestFile)
            }
        }
        return NativeTwemojiManifestSource.Classpath(ManifestPath)
    }
}

private data class NativeTwemojiRegistry(
    val cacheKey: String,
    val all: List<NativeTwemojiRef>,
) {
    val byKey: Map<String, NativeTwemojiRef> = all.associateBy { it.key }
    val packs: List<String> = all.map { it.pack }.distinct().sorted()
}

private sealed interface NativeTwemojiManifestSource {
    val cacheKey: String
    fun reader() = when (this) {
        is FileSystem -> path.toFile().bufferedReader(Charsets.UTF_8)
        is Classpath -> {
            val stream = NativeTwemoji::class.java.classLoader.getResourceAsStream(path)
            if (stream == null) {
                "".reader()
            } else {
                stream.bufferedReader(Charsets.UTF_8)
            }
        }
    }

    data class FileSystem(val path: Path) : NativeTwemojiManifestSource {
        override val cacheKey: String = "fs:${path.toAbsolutePath().normalize()}"
    }

    data class Classpath(val path: String) : NativeTwemojiManifestSource {
        override val cacheKey: String = "cp:$path"
    }
}

private object NativeTwemojiSource {
    @Volatile
    var installRoot: Path? = null
}

private object NativeTwemojiRegistryCache {
    @Volatile
    private var registry: NativeTwemojiRegistry? = null

    fun getOrLoad(cacheKey: String, loader: () -> NativeTwemojiRegistry): NativeTwemojiRegistry {
        registry?.takeIf { it.cacheKey == cacheKey }?.let { return it }
        return synchronized(this) {
            registry?.takeIf { it.cacheKey == cacheKey } ?: loader().also { registry = it }
        }
    }

    fun clear() {
        registry = null
    }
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
            val file = installRoot.resolve(path.removePrefix("/"))
            if (Files.isRegularFile(file)) {
                return Files.readAllBytes(file)
            }
        }
        val normalized = path.removePrefix("/")
        val stream = NativeTwemoji::class.java.classLoader.getResourceAsStream(normalized) ?: return null
        return stream.use { it.readBytes() }
    }
}

@Composable
fun rememberNativeTwemojiPainter(resourcePath: String): Painter? {
    return remember(resourcePath, NativeTwemojiSource.installRoot) {
        val bytes = NativeTwemojiSvgResourceCache.bytes(resourcePath) ?: return@remember null
        NativeTwemojiSvgPainter(SVGDOM(Data.makeFromBytes(bytes)), Density(1f))
    }
}

@Composable
fun NativeTwemojiImage(
    twemoji: NativeTwemojiRef,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    contentDescription: String? = null,
) {
    val painter = rememberNativeTwemojiPainter(twemoji.resourcePath)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = contentDescription ?: twemoji.name,
                modifier = Modifier.fillMaxSize(),
            )
        }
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
