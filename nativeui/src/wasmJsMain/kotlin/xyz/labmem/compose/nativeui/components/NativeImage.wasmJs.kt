@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.IntSize
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.await
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.skia.Data
import org.jetbrains.skia.Surface
import org.jetbrains.skia.impl.use
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import org.khronos.webgl.ArrayBuffer
import org.w3c.files.Blob
import kotlin.js.Promise
import kotlin.math.roundToInt
import kotlin.wasm.unsafe.Pointer
import kotlin.wasm.unsafe.UnsafeWasmMemoryApi
import kotlin.wasm.unsafe.withScopedMemoryAllocator
import org.jetbrains.skia.Rect as SkiaRect

internal actual suspend fun nativeImageDecodeBitmap(
    src: String,
    rasterSize: IntSize?,
): Result<ImageBitmap> {
    return nativeWasmLoadImageBitmap(src, rasterSize = rasterSize)
}

internal actual suspend fun nativeImageDownload(src: String): Boolean {
    val blob = nativeWasmFetchBlob(src) ?: return false
    return nativeWasmDownloadBlob(blob, nativeWasmSuggestedImageName(src))
}

internal suspend fun nativeWasmLoadImageBitmap(
    src: String,
    rasterSize: IntSize? = null,
    defaultSvgSize: IntSize = IntSize(256, 256),
): Result<ImageBitmap> {
    val bytes = nativeWasmFetchBytesResult(src).getOrElse { return Result.failure(it) }
    return try {
        val bitmap = if (nativeWasmLooksSvg(src, bytes)) {
            nativeWasmRenderSvg(bytes, rasterSize, defaultSvgSize)
        } else {
            bytes.decodeToImageBitmap()
        }
        Result.success(bitmap)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (failure: Throwable) {
        Result.failure(failure)
    }
}

private suspend fun nativeWasmFetchBytesResult(src: String): Result<ByteArray> {
    if (!nativeWasmCanFetch(src)) {
        return Result.failure(IllegalArgumentException("Unsupported Wasm image source: $src"))
    }
    return try {
        val response = window.fetch(src).await()
        if (!response.ok) {
            return Result.failure(
                IllegalStateException("Image request failed with HTTP ${response.status}: $src"),
            )
        }
        val buffer = nativeWasmBlobAsArrayBuffer(response.blob().await()).await()
        Result.success(nativeWasmArrayBufferToByteArray(buffer))
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (failure: Throwable) {
        Result.failure(failure)
    }
}

private suspend fun nativeWasmFetchBlob(src: String): Blob? {
    if (!nativeWasmCanFetch(src)) return null
    return try {
        val response = window.fetch(src).await()
        if (!response.ok) return null
        response.blob().await()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Throwable) {
        null
    }
}

private fun nativeWasmCanFetch(src: String): Boolean {
    val value = src.trim()
    if (value.isEmpty()) return false
    if (value.startsWith("file:", ignoreCase = true)) return false
    if (value.startsWith("data:", ignoreCase = true)) return true
    if (value.startsWith("http://", ignoreCase = true)) return true
    if (value.startsWith("https://", ignoreCase = true)) return true
    if (value.startsWith("/")) return true
    return !value.substringBefore('/').contains(':')
}

private fun nativeWasmLooksSvg(src: String, bytes: ByteArray): Boolean {
    val path = src.substringBefore('?').substringBefore('#').lowercase()
    if (path.endsWith(".svg")) return true
    val header = bytes.decodeToString(endIndex = minOf(bytes.size, 256)).trimStart()
    return header.startsWith("<svg", ignoreCase = true) || header.contains("<svg", ignoreCase = true)
}

private fun nativeWasmRenderSvg(
    bytes: ByteArray,
    rasterSize: IntSize?,
    defaultSize: IntSize,
): ImageBitmap {
    val intrinsicSize = nativeWasmReadSvgSize(bytes, defaultSize)
    val svgSize = nativeWasmResolveSvgRasterSize(intrinsicSize, rasterSize)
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

private fun nativeWasmResolveSvgRasterSize(
    intrinsicSize: IntSize,
    rasterSize: IntSize?,
): IntSize {
    val requestedWidth = rasterSize?.width?.takeIf { it > 0 }
    val requestedHeight = rasterSize?.height?.takeIf { it > 0 }
    if (requestedWidth != null && requestedHeight != null) {
        return IntSize(
            width = requestedWidth.coerceIn(1, 4096),
            height = requestedHeight.coerceIn(1, 4096),
        )
    }
    return intrinsicSize
}

private fun nativeWasmReadSvgSize(bytes: ByteArray, defaultSize: IntSize): IntSize {
    return runCatching {
        val svgTag = Regex("<svg\\b[^>]*>", RegexOption.IGNORE_CASE)
            .find(bytes.decodeToString())
            ?.value
            .orEmpty()
        val width = nativeWasmParseSvgLength(nativeWasmReadSvgAttribute(svgTag, "width"))
        val height = nativeWasmParseSvgLength(nativeWasmReadSvgAttribute(svgTag, "height"))
        val viewBoxValues = nativeWasmReadSvgAttribute(svgTag, "viewBox")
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
            else -> defaultSize.width.toFloat()
        }
        val resolvedHeight = when {
            height != null -> height
            width != null && viewBoxRatio != null -> width / viewBoxRatio
            viewBoxHeight != null -> viewBoxHeight
            else -> defaultSize.height.toFloat()
        }
        IntSize(
            width = resolvedWidth.roundToInt().coerceIn(1, 4096),
            height = resolvedHeight.roundToInt().coerceIn(1, 4096),
        )
    }.getOrDefault(defaultSize)
}

private fun nativeWasmReadSvgAttribute(svgTag: String, name: String): String? {
    return Regex("""\b$name\s*=\s*(['"])(.*?)\1""", RegexOption.IGNORE_CASE)
        .find(svgTag)
        ?.groupValues
        ?.getOrNull(2)
}

private fun nativeWasmParseSvgLength(raw: String?): Float? {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty() || value.endsWith("%")) return null
    return Regex("[-+]?\\d*\\.?\\d+")
        .find(value)
        ?.value
        ?.toFloatOrNull()
        ?.takeIf { it > 0f }
}

@OptIn(UnsafeWasmMemoryApi::class)
private fun nativeWasmArrayBufferToByteArray(buffer: ArrayBuffer): ByteArray {
    val size = buffer.byteLength
    return withScopedMemoryAllocator { allocator ->
        val pointer = allocator.allocate(size)
        nativeWasmCopyArrayBufferToMemory(buffer, pointer.address.toInt())
        nativeWasmReadFromLinearMemory(pointer, size)
    }
}

private fun nativeWasmSuggestedImageName(src: String): String {
    return src
        .substringBefore('?')
        .substringBefore('#')
        .substringAfterLast('/')
        .takeIf { it.isNotBlank() }
        ?: "image"
}

@JsFun("(blob) => blob.arrayBuffer()")
private external fun nativeWasmBlobAsArrayBuffer(blob: Blob): Promise<ArrayBuffer>

@OptIn(UnsafeWasmMemoryApi::class)
private fun nativeWasmReadFromLinearMemory(pointer: Pointer, length: Int): ByteArray {
    val bytes = ByteArray(length)
    val intCount = length / 4
    var index = 0
    for (i in 0 until intCount) {
        val value = (pointer + index).loadInt()
        bytes[index] = (value and 0xFF).toByte()
        bytes[index + 1] = ((value shr 8) and 0xFF).toByte()
        bytes[index + 2] = ((value shr 16) and 0xFF).toByte()
        bytes[index + 3] = ((value shr 24) and 0xFF).toByte()
        index += 4
    }
    for (i in index until length) {
        bytes[i] = (pointer + i).loadByte()
    }
    return bytes
}

private fun nativeWasmCopyArrayBufferToMemory(buffer: ArrayBuffer, pointer: Int): Unit = js(
    """
    {
      const data = new Uint8Array(buffer);
      new Uint8Array(wasmExports.memory.buffer).set(data, pointer);
    }
    """,
)

@JsFun(
    """
    (blob, fileName) => {
      if (typeof document === 'undefined' || typeof URL === 'undefined') return false;
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement('a');
      anchor.href = url;
      anchor.download = fileName || 'image';
      anchor.style.display = 'none';
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      return true;
    }
    """,
)
private external fun nativeWasmDownloadBlob(blob: Blob, fileName: String): Boolean
