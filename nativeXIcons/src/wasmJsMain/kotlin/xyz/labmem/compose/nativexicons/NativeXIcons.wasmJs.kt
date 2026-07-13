package xyz.labmem.compose.nativexicons

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import org.jetbrains.skia.svg.SVGPreserveAspectRatio
import org.jetbrains.skia.svg.SVGPreserveAspectRatioAlign
import xyz.labmem.compose.nativexicons.generated.resources.Res

internal actual fun nativeXIconsConfigureInstallRoot(root: Any?) = Unit

internal actual fun nativeXIconsManifestCacheKey(path: String): String = "wasm:$path"

internal actual fun nativeXIconsReadManifestLines(path: String): List<String> = emptyList()

@Composable
actual fun rememberNativeXIconPainter(
    resourcePath: String,
    tint: Color,
): Painter? {
    // Keep the previous painter while only the tint changes so hover transitions never flash empty.
    var painter by remember(resourcePath) { mutableStateOf<Painter?>(null) }
    LaunchedEffect(resourcePath, tint) {
        val bytes = NativeXIconsWasmBundle.bytes(resourcePath)
        bytes?.let { nativeXIconsWasmSvgPainter(it, tint) }?.let { painter = it }
    }
    return painter
}

private object NativeXIconsWasmBundle {
    private var archive: NativeXIconsStoredZipArchive? = null

    suspend fun bytes(path: String): ByteArray? {
        val loaded = archive ?: NativeXIconsStoredZipArchive(
            Res.readBytes("files/xicons/xicons-bundle.zip"),
        ).also { archive = it }
        return loaded.read(path)
    }
}

private fun nativeXIconsWasmSvgPainter(
    bytes: ByteArray,
    tint: Color,
): Painter? = runCatching {
    val coloredSvg = bytes
        .decodeToString()
        .replace("currentColor", tint.toSvgColor())
        .encodeToByteArray()
    NativeXIconsWasmSvgPainter(SVGDOM(Data.makeFromBytes(coloredSvg)), Density(1f))
}.getOrNull()

private class NativeXIconsWasmSvgPainter(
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
