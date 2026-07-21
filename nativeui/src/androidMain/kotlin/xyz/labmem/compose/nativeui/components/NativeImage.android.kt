package xyz.labmem.compose.nativeui.components

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal actual suspend fun nativeImageDecodeBitmap(
    src: String,
    rasterSize: IntSize?,
): Result<ImageBitmap> {
    return nativeAndroidLoadImageBitmap(src, rasterSize)
}

private const val NativeAndroidImageDownloadDirectory = "NativeUI"

private var nativeAndroidImageBridge: NativeAndroidImageBridgeState? = null

/**
 * Android 图片后端句柄。
 *
 * @author ltty
 */
class NativeAndroidImageHandle internal constructor(
    private val state: NativeAndroidImageBridgeState,
) {
    fun uninstall() {
        if (nativeAndroidImageBridge === state) {
            nativeAndroidImageBridge = null
        }
    }
}

/**
 * 安装 Android 图片后端，供 [NativeImage] / [NativeImagePreview] 下载动作使用。
 *
 * 宿主应在 Activity 或 Application 初始化时调用一次。Android 10+ 会保存到
 * Downloads/NativeUI；更旧版本使用应用外部 downloads 目录，避免要求存储权限。
 *
 * @author ltty
 */
fun NativeAndroidImageBridge(context: Context): NativeAndroidImageHandle {
    val appContext = context.applicationContext ?: context
    val state = NativeAndroidImageBridgeState(appContext)
    nativeAndroidImageBridge = state
    return NativeAndroidImageHandle(state)
}

internal fun nativeAndroidImageContentResolver(): ContentResolver? {
    return nativeAndroidImageBridge?.appContext?.contentResolver
}

internal fun nativeAndroidImageReadAsset(path: String): ByteArray? {
    return runCatching {
        nativeAndroidImageBridge
            ?.appContext
            ?.assets
            ?.open(path.trimStart('/'))
            ?.use { it.readBytes() }
    }.getOrNull()
}

internal actual suspend fun nativeImageDownload(src: String): Boolean {
    return nativeAndroidImageBridge?.download(src) ?: false
}

internal class NativeAndroidImageBridgeState(
    internal val appContext: Context,
) {
    suspend fun download(src: String): Boolean {
        return withContext(Dispatchers.IO) {
            val bytes = nativeAndroidReadImageBytes(src) ?: return@withContext false
            val fileName = nativeAndroidImageDownloadName(appContext.contentResolver, src, bytes)
            val mimeType = nativeAndroidImageMimeType(fileName, bytes)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                nativeAndroidImageSaveToMediaStore(appContext.contentResolver, bytes, fileName, mimeType)
            } else {
                nativeAndroidImageSaveToAppDownloads(appContext, bytes, fileName)
            }
        }
    }
}

private fun nativeAndroidImageSaveToMediaStore(
    resolver: ContentResolver,
    bytes: ByteArray,
    fileName: String,
    mimeType: String,
): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
        put(
            MediaStore.MediaColumns.RELATIVE_PATH,
            "${Environment.DIRECTORY_DOWNLOADS}/$NativeAndroidImageDownloadDirectory",
        )
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values)
        ?: return false
    return runCatching {
        resolver.openOutputStream(uri)?.use { output ->
            output.write(bytes)
        } ?: return@runCatching false
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        true
    }.getOrElse {
        runCatching { resolver.delete(uri, null, null) }
        false
    }
}

private fun nativeAndroidImageSaveToAppDownloads(
    context: Context,
    bytes: ByteArray,
    fileName: String,
): Boolean {
    val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
    val directory = File(baseDir, NativeAndroidImageDownloadDirectory)
    val target = nativeAndroidImageUniqueFile(directory, fileName)
    return runCatching {
        directory.mkdirs()
        target.writeBytes(bytes)
        true
    }.getOrDefault(false)
}

private fun nativeAndroidImageUniqueFile(directory: File, fileName: String): File {
    val baseName = fileName.substringBeforeLast('.', fileName).ifBlank { "nativeui-image" }
    val extension = fileName.substringAfterLast('.', "").takeIf { it.isNotBlank() }
    var candidate = File(directory, fileName)
    var index = 1
    while (candidate.exists()) {
        val nextName = if (extension == null) {
            "$baseName-$index"
        } else {
            "$baseName-$index.$extension"
        }
        candidate = File(directory, nextName)
        index += 1
    }
    return candidate
}

private fun nativeAndroidImageDownloadName(
    resolver: ContentResolver,
    src: String,
    bytes: ByteArray,
): String {
    val contentName = nativeAndroidImageContentDisplayName(resolver, src)
    val rawName = contentName
        ?: nativeAndroidImagePathName(src)
        ?: "nativeui-image-${System.currentTimeMillis()}"
    val cleaned = rawName
        .substringBefore('?')
        .substringBefore('#')
        .substringAfterLast('/')
        .let(Uri::decode)
        .orEmpty()
        .replace(Regex("""[\\/:*?"<>|]"""), "_")
        .trim()
        .ifBlank { "nativeui-image-${System.currentTimeMillis()}" }
    return if (cleaned.substringAfterLast('.', "").isNotBlank()) {
        cleaned
    } else {
        "$cleaned.${nativeAndroidImageExtension(bytes)}"
    }
}

private fun nativeAndroidImageContentDisplayName(
    resolver: ContentResolver,
    src: String,
): String? {
    if (!src.startsWith("content:", ignoreCase = true)) return null
    val uri = runCatching { Uri.parse(src) }.getOrNull() ?: return null
    val cursor = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
    }.getOrNull() ?: return null
    return cursor.use { c ->
        if (!c.moveToFirst()) return@use null
        val index = c.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it >= 0 } ?: return@use null
        runCatching { c.getString(index) }.getOrNull()
    }
}

private fun nativeAndroidImagePathName(src: String): String? {
    return runCatching {
        when {
            src.startsWith("http://", ignoreCase = true) ||
                src.startsWith("https://", ignoreCase = true) ||
                src.startsWith("file:", ignoreCase = true) ||
                src.startsWith("content:", ignoreCase = true) -> Uri.parse(src).lastPathSegment
            else -> File(src).name
        }
    }.getOrNull()?.takeIf { it.isNotBlank() }
}

private fun nativeAndroidImageMimeType(fileName: String, bytes: ByteArray): String {
    val extension = fileName.substringAfterLast('.', "").lowercase()
    return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        ?: if (nativeAndroidLooksSvgDownload(bytes)) "image/svg+xml" else "image/png"
}

private fun nativeAndroidImageExtension(bytes: ByteArray): String {
    return when {
        nativeAndroidLooksSvgDownload(bytes) -> "svg"
        bytes.size >= 8 &&
            bytes[0] == 0x89.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() &&
            bytes[3] == 0x47.toByte() -> "png"
        bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte() -> "jpg"
        bytes.size >= 6 &&
            bytes[0] == 'G'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() -> "gif"
        bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'E'.code.toByte() &&
            bytes[10] == 'B'.code.toByte() &&
            bytes[11] == 'P'.code.toByte() -> "webp"
        else -> "png"
    }
}

private fun nativeAndroidLooksSvgDownload(bytes: ByteArray): Boolean {
    val header = bytes.decodeToString(endIndex = minOf(bytes.size, 256)).trimStart()
    return header.startsWith("<svg", ignoreCase = true) || header.contains("<svg", ignoreCase = true)
}
