package xyz.labmem.compose.nativetwemoji

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.skia.Data
import org.jetbrains.skia.Rect
import org.jetbrains.skia.impl.use
import org.jetbrains.skia.svg.*
import xyz.labmem.compose.nativetwemoji.generated.resources.Res

internal actual fun nativeTwemojiConfigureInstallRoot(root: Any?) = Unit

internal actual fun nativeTwemojiManifestCacheKey(path: String): String = "wasm:$path"

internal actual fun nativeTwemojiReadManifestLines(path: String): List<String> = emptyList()

@Composable
actual fun rememberNativeTwemojiPainter(resourcePath: String): Painter? {
    var painter by remember(resourcePath) { mutableStateOf<Painter?>(null) }
    LaunchedEffect(resourcePath) {
        val bytes = NativeTwemojiWasmBundle.bytes(resourcePath)
        painter = bytes?.let { nativeTwemojiWasmSvgPainter(it) }
    }
    return painter
}

private object NativeTwemojiWasmBundle {
    private var archive: NativeTwemojiStoredZipArchive? = null
    private val archiveMutex = Mutex()

    suspend fun bytes(path: String): ByteArray? {
        val loaded = archive ?: archiveMutex.withLock {
            archive ?: NativeTwemojiStoredZipArchive(
                Res.readBytes("files/twemoji/twemoji-bundle.zip"),
            ).also { archive = it }
        }
        return loaded.read(path)
    }
}

private fun nativeTwemojiWasmSvgPainter(bytes: ByteArray): Painter? = runCatching {
    val dom = Data.makeFromBytes(bytes).use(::SVGDOM)
    NativeTwemojiWasmSvgPainter(dom, Density(1f))
}.getOrNull()

private class NativeTwemojiWasmSvgPainter(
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
