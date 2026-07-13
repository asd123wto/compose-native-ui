package xyz.labmem.compose.nativeui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.RectF
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntSize
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.net.URI
import kotlin.math.roundToInt

internal suspend fun nativeAndroidLoadImageBitmap(
    src: String,
    rasterSize: IntSize? = null,
    defaultSvgSize: IntSize = IntSize(256, 256),
): ImageBitmap? {
    val bytes = nativeAndroidReadImageBytes(src) ?: return null
    return withContext(Dispatchers.Default) {
        if (nativeAndroidLooksSvg(src, bytes)) {
            nativeAndroidRenderSvg(bytes, rasterSize, defaultSvgSize)
        } else {
            runCatching {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }
}

internal suspend fun nativeAndroidReadImageBytes(src: String): ByteArray? {
    return withContext(Dispatchers.IO) {
        runCatching {
            when {
                src.startsWith("http://", ignoreCase = true) ||
                    src.startsWith("https://", ignoreCase = true) -> URI(src).toURL().readBytes()
                src.startsWith("file:///android_asset/", ignoreCase = true) ->
                    nativeAndroidImageReadAsset(src.substringAfter("file:///android_asset/"))
                src.startsWith("file:", ignoreCase = true) -> File(URI(src)).readBytes()
                src.startsWith("content:", ignoreCase = true) ->
                    (nativeAndroidUploadContentResolver() ?: nativeAndroidImageContentResolver())
                        ?.openInputStream(Uri.parse(src))
                        ?.use { it.readBytes() }
                else -> File(src).takeIf { it.exists() && it.isFile }?.readBytes()
            }
        }.getOrNull()
    }
}

private fun nativeAndroidLooksSvg(src: String, bytes: ByteArray): Boolean {
    val path = src.substringBefore('?').substringBefore('#').lowercase()
    if (path.endsWith(".svg")) return true
    val header = bytes.decodeToString(endIndex = minOf(bytes.size, 256)).trimStart()
    return header.startsWith("<svg", ignoreCase = true) || header.contains("<svg", ignoreCase = true)
}

private fun nativeAndroidRenderSvg(
    bytes: ByteArray,
    rasterSize: IntSize?,
    defaultSize: IntSize,
): ImageBitmap? = runCatching {
    val svg = SVG.getFromInputStream(ByteArrayInputStream(bytes))
    val resolvedSize = nativeAndroidResolveSvgRasterSize(svg, rasterSize, defaultSize)
    val bitmap = Bitmap.createBitmap(resolvedSize.width, resolvedSize.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    svg.renderToCanvas(
        canvas,
        RectF(0f, 0f, resolvedSize.width.toFloat(), resolvedSize.height.toFloat()),
    )
    bitmap.asImageBitmap()
}.getOrNull()

private fun nativeAndroidResolveSvgRasterSize(
    svg: SVG,
    rasterSize: IntSize?,
    defaultSize: IntSize,
): IntSize {
    val requestedWidth = rasterSize?.width?.takeIf { it > 0 }
    val requestedHeight = rasterSize?.height?.takeIf { it > 0 }
    if (requestedWidth != null && requestedHeight != null) {
        return IntSize(
            width = requestedWidth.coerceIn(1, 4096),
            height = requestedHeight.coerceIn(1, 4096),
        )
    }

    val viewBox = svg.documentViewBox
    val viewBoxWidth = viewBox?.width()?.takeIf { it.isFinite() && it > 0f }
    val viewBoxHeight = viewBox?.height()?.takeIf { it.isFinite() && it > 0f }
    val viewBoxRatio = if (viewBoxWidth != null && viewBoxHeight != null) {
        viewBoxWidth / viewBoxHeight
    } else {
        null
    }
    val documentWidth = svg.documentWidth.takeIf { it.isFinite() && it > 0f }
    val documentHeight = svg.documentHeight.takeIf { it.isFinite() && it > 0f }

    val width = when {
        documentWidth != null -> documentWidth
        documentHeight != null && viewBoxRatio != null -> documentHeight * viewBoxRatio
        viewBoxWidth != null -> viewBoxWidth
        else -> defaultSize.width.toFloat()
    }
    val height = when {
        documentHeight != null -> documentHeight
        documentWidth != null && viewBoxRatio != null -> documentWidth / viewBoxRatio
        viewBoxHeight != null -> viewBoxHeight
        else -> defaultSize.height.toFloat()
    }

    return IntSize(
        width = width.roundToInt().coerceIn(1, 4096),
        height = height.roundToInt().coerceIn(1, 4096),
    )
}
