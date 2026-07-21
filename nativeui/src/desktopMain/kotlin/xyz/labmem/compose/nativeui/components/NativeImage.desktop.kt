package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Data
import org.jetbrains.skia.Surface
import org.jetbrains.skia.impl.use
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FileNotFoundException
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.math.roundToInt
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.Rect as SkiaRect

internal actual suspend fun nativeImageDecodeBitmap(
    src: String,
    rasterSize: IntSize?,
): Result<ImageBitmap> {
    return try {
        val bytes = nativeImageReadBytes(src)
        val bitmap = if (nativeImageLooksSvg(src, bytes)) {
            nativeImageRenderSvg(bytes, rasterSize)
        } else {
            SkiaImage.makeFromEncoded(bytes).use { image ->
                image.toComposeImageBitmap()
            }
        }
        Result.success(bitmap)
    } catch (cancellation: kotlinx.coroutines.CancellationException) {
        throw cancellation
    } catch (failure: Throwable) {
        Result.failure(failure)
    }
}

private suspend fun nativeImageReadBytes(src: String): ByteArray {
    return withContext(Dispatchers.IO) {
        when {
            src.startsWith("http://", ignoreCase = true) ||
                src.startsWith("https://", ignoreCase = true) -> URI(src).toURL().readBytes()
            src.startsWith("jar:", ignoreCase = true) -> URI(src).toURL().readBytes()
            src.startsWith("file:", ignoreCase = true) -> File(URI(src)).readBytes()
            else -> {
                val file = File(src)
                if (!file.exists() || !file.isFile) {
                    throw FileNotFoundException("Image source does not exist or is not a file: $src")
                }
                file.readBytes()
            }
        }
    }
}

private data class NativeImageSvgSize(
    val width: Int,
    val height: Int,
)

private fun nativeImageLooksSvg(src: String, bytes: ByteArray): Boolean {
    val path = src.substringBefore('?').substringBefore('#').lowercase()
    if (path.endsWith(".svg")) return true
    val header = bytes.decodeToString(endIndex = minOf(bytes.size, 256)).trimStart()
    return header.startsWith("<svg", ignoreCase = true) || header.contains("<svg", ignoreCase = true)
}

private fun nativeImageRenderSvg(bytes: ByteArray, rasterSize: IntSize? = null): ImageBitmap {
    val intrinsicSize = nativeImageReadSvgSize(bytes)
    val svgSize = nativeImageResolveSvgRasterSize(intrinsicSize, rasterSize)
    return Data.makeFromBytes(bytes).use { data ->
        SVGDOM(data).use { dom ->
            Surface.makeRasterN32Premul(svgSize.width, svgSize.height).use { surface ->
                dom.root?.apply {
                    width = SVGLength(svgSize.width.toFloat(), SVGLengthUnit.PX)
                    height = SVGLength(svgSize.height.toFloat(), SVGLengthUnit.PX)
                    if (viewBox == null) {
                        viewBox = SkiaRect.makeXYWH(0f, 0f, svgSize.width.toFloat(), svgSize.height.toFloat())
                    }
                }
                dom.render(surface.canvas)
                surface.makeImageSnapshot().use { snapshot ->
                    snapshot.toComposeImageBitmap()
                }
            }
        }
    }
}

private fun nativeImageResolveSvgRasterSize(
    intrinsicSize: NativeImageSvgSize,
    rasterSize: IntSize?,
): NativeImageSvgSize {
    val requestedWidth = rasterSize?.width?.takeIf { it > 0 }
    val requestedHeight = rasterSize?.height?.takeIf { it > 0 }
    if (requestedWidth == null || requestedHeight == null) return intrinsicSize
    return NativeImageSvgSize(
        width = requestedWidth.coerceIn(1, 4096),
        height = requestedHeight.coerceIn(1, 4096),
    )
}

private fun nativeImageReadSvgSize(bytes: ByteArray): NativeImageSvgSize {
    val fallback = NativeImageSvgSize(256, 256)
    return runCatching {
        val svgTag = Regex("<svg\\b[^>]*>", RegexOption.IGNORE_CASE)
            .find(bytes.decodeToString())
            ?.value
            .orEmpty()
        val width = nativeImageParseSvgLength(nativeImageReadSvgAttribute(svgTag, "width"))
        val height = nativeImageParseSvgLength(nativeImageReadSvgAttribute(svgTag, "height"))
        val viewBoxValues = nativeImageReadSvgAttribute(svgTag, "viewBox")
            .orEmpty()
            .trim()
            .split(Regex("[,\\s]+"))
            .mapNotNull { it.toFloatOrNull() }
        val viewBoxWidth = viewBoxValues.getOrNull(2)?.takeIf { it > 0f }
        val viewBoxHeight = viewBoxValues.getOrNull(3)?.takeIf { it > 0f }
        val viewBoxRatio = if (viewBoxWidth != null && viewBoxHeight != null) {
            viewBoxWidth / viewBoxHeight
        } else {
            null
        }

        val resolvedWidth = when {
            width != null -> width
            height != null && viewBoxRatio != null -> height * viewBoxRatio
            viewBoxWidth != null -> viewBoxWidth
            else -> fallback.width.toFloat()
        }
        val resolvedHeight = when {
            height != null -> height
            width != null && viewBoxRatio != null -> width / viewBoxRatio
            viewBoxHeight != null -> viewBoxHeight
            else -> fallback.height.toFloat()
        }
        NativeImageSvgSize(
            width = resolvedWidth.roundToInt().coerceIn(1, 4096),
            height = resolvedHeight.roundToInt().coerceIn(1, 4096),
        )
    }.getOrDefault(fallback)
}

private fun nativeImageReadSvgAttribute(svgTag: String, name: String): String? {
    return Regex("""\b$name\s*=\s*(['"])(.*?)\1""", RegexOption.IGNORE_CASE)
        .find(svgTag)
        ?.groupValues
        ?.getOrNull(2)
}

private fun nativeImageParseSvgLength(raw: String?): Float? {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty() || value.endsWith("%")) return null
    return Regex("[-+]?\\d*\\.?\\d+")
        .find(value)
        ?.value
        ?.toFloatOrNull()
        ?.takeIf { it > 0f }
}

internal actual suspend fun nativeImageDownload(src: String): Boolean {
    return withContext(Dispatchers.IO) {
        val target = nativeImageChooseSaveFile(nativeImageSuggestedName(src)) ?: return@withContext false
        val local = nativeImageFileFromSource(src)
        runCatching {
            target.parentFile?.mkdirs()
            if (local != null && local.exists()) {
                Files.copy(local.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            } else {
                val bytes = nativeImageReadBytes(src)
                target.writeBytes(bytes)
            }
            true
        }.getOrDefault(false)
    }
}

private fun nativeImageChooseSaveFile(suggestedFileName: String): File? {
    val dialog = FileDialog(null as Frame?, "Save Image", FileDialog.SAVE).apply {
        file = suggestedFileName
    }
    dialog.isVisible = true
    val result = dialog.file?.let { File(dialog.directory, it) }
    dialog.dispose()
    return result
}

private fun nativeImageSuggestedName(src: String): String {
    val parsed = runCatching { URI(src).path.substringAfterLast('/') }.getOrNull()
    return parsed?.takeIf { it.isNotBlank() } ?: File(src).name.takeIf { it.isNotBlank() } ?: "image"
}

private fun nativeImageFileFromSource(src: String): File? {
    return runCatching {
        when {
            src.startsWith("file:", ignoreCase = true) -> File(URI(src))
            else -> File(src).takeIf { it.exists() && it.isFile }
        }
    }.getOrNull()
}
