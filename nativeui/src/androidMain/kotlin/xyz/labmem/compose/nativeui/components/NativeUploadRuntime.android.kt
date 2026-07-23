package xyz.labmem.compose.nativeui.components

import android.app.Activity
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.compose.ui.draganddrop.DragAndDropEvent
import java.io.File
import java.lang.ref.WeakReference
import java.net.URI
import java.util.concurrent.atomic.AtomicInteger

private const val NativeAndroidUploadExtraRequestId = "nativeui.upload.request_id"
private const val NativeAndroidUploadExtraTitle = "nativeui.upload.title"
private const val NativeAndroidUploadExtraMultiple = "nativeui.upload.multiple"
private const val NativeAndroidUploadExtraDirectory = "nativeui.upload.directory"
private const val NativeAndroidUploadExtraAccept = "nativeui.upload.accept"
private const val NativeAndroidUploadExtraSaveFileName = "nativeui.upload.save_file_name"
private const val NativeAndroidUploadExtraInitialDirectory = "nativeui.upload.initial_directory"
private const val NativeAndroidUploadPickerRequestCode = 0x5550
private const val NativeAndroidUploadDownloadDirectory = "NativeUI"

private val nativeAndroidUploadNextRequestId = AtomicInteger(2_400)
private val nativeAndroidUploadPendingCallbacks =
    mutableMapOf<Int, (List<NativeUploadPlatformFile>?) -> Unit>()
internal var nativeAndroidUploadBridge: NativeAndroidUploadBridgeState? = null

actual class NativeUploadPlatformFile(
    val name: String,
    val size: Long? = null,
    val lastModified: Long? = null,
    val type: String? = null,
    val fullPath: String? = null,
    val localPath: String? = null,
    val previewSource: String? = localPath,
    val uri: String? = null,
)

/**
 * Android Upload 文件选择后端句柄。
 *
 * @author ltty
 */
class NativeAndroidUploadHandle internal constructor(
    private val state: NativeAndroidUploadBridgeState,
) {
    fun uninstall() {
        if (nativeAndroidUploadBridge === state) {
            nativeAndroidUploadBridge = null
        }
    }
}

/**
 * 安装 Android 文件选择后端，供 [NativeUpload] 的默认触发器拉起系统文档选择器。
 *
 * 宿主应在 Activity 或 Application 初始化时调用一次。选择后的文件内容仍由业务层在
 * `customRequest` / 自定义上传逻辑中按 `content://` Uri 读取；默认打开/保存也复用该
 * bridge 中的 Context。
 *
 * @author ltty
 */
fun NativeAndroidUploadBridge(context: Context): NativeAndroidUploadHandle {
    val appContext = context.applicationContext ?: context
    val state = NativeAndroidUploadBridgeState(
        appContext = appContext,
        activity = (context as? Activity)?.let(::WeakReference),
    )
    nativeAndroidUploadBridge = state
    return NativeAndroidUploadHandle(state)
}

internal actual fun nativeUploadChooseFiles(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
): List<NativeUploadPlatformFile>? = null

internal actual fun nativeUploadChooseFilesAsync(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
    onSelected: (List<NativeUploadPlatformFile>?) -> Unit,
) {
    val bridge = nativeAndroidUploadBridge
    if (bridge == null) {
        onSelected(null)
        return
    }
    bridge.chooseFiles(
        title = title,
        multiple = multiple,
        directory = directory,
        accept = accept,
        onSelected = onSelected,
    )
}

internal actual fun nativeUploadExpandFiles(
    rawFiles: List<NativeUploadPlatformFile>,
    directory: Boolean,
    allowDirectoryDrop: Boolean,
    fromDrop: Boolean,
): List<NativeUploadSelectedFile> {
    return rawFiles.map { file ->
        NativeUploadSelectedFile(
            file = file,
            fullPath = nativeUploadPlatformFullPath(file) ?: "/${nativeUploadPlatformName(file)}",
        )
    }
}

internal actual fun DragAndDropEvent.nativeUploadHasDroppedFiles(): Boolean = false

internal actual fun DragAndDropEvent.nativeUploadReadDroppedFiles(): List<NativeUploadPlatformFile> = emptyList()

internal actual fun nativeUploadPlatformName(file: NativeUploadPlatformFile): String = file.name

internal actual fun nativeUploadPlatformFullPath(file: NativeUploadPlatformFile): String? {
    return file.fullPath ?: file.name.takeIf { it.isNotBlank() }?.let { "/$it" }
}

internal actual fun nativeUploadPlatformSize(file: NativeUploadPlatformFile): Long? = file.size

internal actual fun nativeUploadPlatformLastModified(file: NativeUploadPlatformFile): Long? = file.lastModified

internal actual fun nativeUploadPlatformContentType(file: NativeUploadPlatformFile): String? = file.type

internal actual fun nativeUploadPlatformStableKey(file: NativeUploadPlatformFile): String {
    return file.uri ?: file.localPath ?: file.fullPath ?: file.name
}

internal actual fun nativeUploadPlatformPreviewSource(file: NativeUploadPlatformFile): String? {
    return file.previewSource ?: file.uri ?: file.localPath
}

internal actual fun nativeUploadRetainPlatformFile(file: NativeUploadPlatformFile) = Unit

internal actual fun nativeUploadReleasePlatformFile(file: NativeUploadPlatformFile) = Unit

internal actual fun nativeUploadPlatformCanOpen(file: NativeUploadFileInfo): Boolean {
    return nativeAndroidUploadViewUri(file) != null
}

internal actual fun nativeUploadPlatformOpen(file: NativeUploadFileInfo) {
    val bridge = nativeAndroidUploadBridge ?: return
    val target = nativeAndroidUploadViewUri(file) ?: return
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(target.uri, target.mimeType)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        bridge.appContext.startActivity(intent)
    }
}

internal actual fun nativeUploadPlatformOpenContainingFolder(file: NativeUploadFileInfo) = Unit

internal actual fun nativeUploadChooseSaveFile(suggestedFileName: String): NativeUploadPlatformFile? {
    return NativeUploadPlatformFile(name = suggestedFileName.ifBlank { "download" })
}

internal actual fun nativeUploadSaveLocalFileAs(
    file: NativeUploadFileInfo,
    target: NativeUploadPlatformFile?,
): Boolean {
    val bridge = nativeAndroidUploadBridge ?: return false
    val bytes = nativeAndroidUploadReadLocalBytes(bridge.appContext.contentResolver, file) ?: return false
    val fileName = nativeAndroidUploadDownloadName(target?.name ?: file.name, file, bytes)
    val mimeType = nativeAndroidUploadDownloadMimeType(fileName, file)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        nativeAndroidUploadSaveToMediaStore(
            resolver = bridge.appContext.contentResolver,
            bytes = bytes,
            fileName = fileName,
            mimeType = mimeType,
        )
    } else {
        nativeAndroidUploadSaveToAppDownloads(
            context = bridge.appContext,
            bytes = bytes,
            fileName = fileName,
        )
    }
}

private data class NativeAndroidUploadViewTarget(
    val uri: Uri,
    val mimeType: String,
)

private fun nativeAndroidUploadViewUri(file: NativeUploadFileInfo): NativeAndroidUploadViewTarget? {
    val source = file.file
    val uriString = source?.uri?.takeIf { it.isNotBlank() }
        ?: file.url?.takeIf {
            it.startsWith("content:", ignoreCase = true) ||
                it.startsWith("http://", ignoreCase = true) ||
                it.startsWith("https://", ignoreCase = true)
        }
        ?: return null
    val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
    val type = nativeAndroidUploadDownloadMimeType(file.name, file)
    if (type == "vnd.android.document/directory") return null
    return NativeAndroidUploadViewTarget(uri = uri, mimeType = type)
}

private fun nativeAndroidUploadReadLocalBytes(
    resolver: ContentResolver,
    file: NativeUploadFileInfo,
): ByteArray? {
    val platformFile = file.file
    val uriString = platformFile?.uri
        ?: file.url?.takeIf { it.startsWith("content:", ignoreCase = true) }
    if (!uriString.isNullOrBlank()) {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
        return runCatching {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
    }
    val path = platformFile?.localPath
        ?: file.url?.takeIf { it.startsWith("file:", ignoreCase = true) }
            ?.let { runCatching { File(URI(it)).absolutePath }.getOrNull() }
        ?: file.url?.takeUnless {
            it.startsWith("http://", ignoreCase = true) ||
                it.startsWith("https://", ignoreCase = true)
        }
    return path
        ?.let(::File)
        ?.takeIf { it.exists() && it.isFile }
        ?.let { runCatching { it.readBytes() }.getOrNull() }
}

private fun nativeAndroidUploadDownloadName(
    suggestedName: String,
    file: NativeUploadFileInfo,
    bytes: ByteArray,
): String {
    val cleaned = suggestedName
        .substringBefore('?')
        .substringBefore('#')
        .substringAfterLast('/')
        .let(Uri::decode)
        .orEmpty()
        .replace(Regex("""[\\/:*?"<>|]"""), "_")
        .trim()
        .ifBlank { "download-${System.currentTimeMillis()}" }
    if (cleaned.substringAfterLast('.', "").isNotBlank()) return cleaned
    val extension = nativeAndroidUploadExtension(file, bytes)
    return if (extension.isBlank()) cleaned else "$cleaned.$extension"
}

private fun nativeAndroidUploadDownloadMimeType(
    fileName: String,
    file: NativeUploadFileInfo,
): String {
    return file.type
        ?: file.file?.type
        ?: fileName.substringAfterLast('.', "")
            .takeIf { it.isNotBlank() }
            ?.lowercase()
            ?.let(MimeTypeMap.getSingleton()::getMimeTypeFromExtension)
        ?: "application/octet-stream"
}

private fun nativeAndroidUploadExtension(
    file: NativeUploadFileInfo,
    bytes: ByteArray,
): String {
    val mimeType = nativeAndroidUploadDownloadMimeType(file.name, file)
    MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)?.let { return it }
    return when {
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
        bytes.size >= 4 &&
            bytes[0] == '%'.code.toByte() &&
            bytes[1] == 'P'.code.toByte() &&
            bytes[2] == 'D'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() -> "pdf"
        else -> ""
    }
}

private fun nativeAndroidUploadSaveToMediaStore(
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
            "${Environment.DIRECTORY_DOWNLOADS}/$NativeAndroidUploadDownloadDirectory",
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

private fun nativeAndroidUploadSaveToAppDownloads(
    context: Context,
    bytes: ByteArray,
    fileName: String,
): Boolean {
    val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
    val directory = File(baseDir, NativeAndroidUploadDownloadDirectory)
    val target = nativeAndroidUploadUniqueFile(directory, fileName)
    return runCatching {
        directory.mkdirs()
        target.writeBytes(bytes)
        true
    }.getOrDefault(false)
}

private fun nativeAndroidUploadUniqueFile(directory: File, fileName: String): File {
    val baseName = fileName.substringBeforeLast('.', fileName).ifBlank { "download" }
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

internal class NativeAndroidUploadBridgeState(
    internal val appContext: Context,
    private val activity: WeakReference<Activity>?,
) {
    fun chooseFiles(
        title: String,
        multiple: Boolean,
        directory: Boolean,
        accept: String?,
        saveFileName: String? = null,
        initialDirectory: String? = null,
        onSelected: (List<NativeUploadPlatformFile>?) -> Unit,
    ) {
        val requestId = nativeAndroidUploadRegisterCallback(onSelected)
        val intent = Intent(appContext, NativeUploadPickerActivity::class.java).apply {
            putExtra(NativeAndroidUploadExtraRequestId, requestId)
            putExtra(NativeAndroidUploadExtraTitle, title)
            putExtra(NativeAndroidUploadExtraMultiple, multiple)
            putExtra(NativeAndroidUploadExtraDirectory, directory)
            putExtra(NativeAndroidUploadExtraAccept, accept)
            putExtra(NativeAndroidUploadExtraSaveFileName, saveFileName)
            putExtra(NativeAndroidUploadExtraInitialDirectory, initialDirectory)
        }
        runCatching {
            activity?.get()?.startActivity(intent)
                ?: appContext.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            nativeAndroidUploadComplete(requestId, null)
        }
    }
}

/**
 * 透明 Activity 只负责承接 Android 系统文档选择器结果。
 *
 * @author ltty
 */
class NativeUploadPickerActivity : Activity() {
    private var requestId: Int = -1
    private var completed = false

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        requestId = intent.getIntExtra(NativeAndroidUploadExtraRequestId, -1)
        if (requestId < 0) {
            finish()
            return
        }
        val pickerIntent = nativeAndroidUploadCreatePickerIntent(
            title = intent.getStringExtra(NativeAndroidUploadExtraTitle).orEmpty(),
            multiple = intent.getBooleanExtra(NativeAndroidUploadExtraMultiple, false),
            directory = intent.getBooleanExtra(NativeAndroidUploadExtraDirectory, false),
            accept = intent.getStringExtra(NativeAndroidUploadExtraAccept),
            saveFileName = intent.getStringExtra(NativeAndroidUploadExtraSaveFileName),
            initialDirectory = intent.getStringExtra(NativeAndroidUploadExtraInitialDirectory),
        )
        runCatching {
            @Suppress("DEPRECATION")
            startActivityForResult(pickerIntent, NativeAndroidUploadPickerRequestCode)
        }.onFailure {
            nativeAndroidUploadComplete(requestId, null)
            completed = true
            finish()
        }
    }

    @Deprecated("Deprecated by Android; Activity Result APIs would add an appcompat dependency here.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != NativeAndroidUploadPickerRequestCode) return
        val selected = if (resultCode == RESULT_OK && data != null) {
            nativeAndroidUploadReadSelection(
                resolver = contentResolver,
                data = data,
                directory = intent.getBooleanExtra(NativeAndroidUploadExtraDirectory, false),
                writable = intent.getStringExtra(NativeAndroidUploadExtraSaveFileName) != null,
            )
        } else {
            null
        }
        nativeAndroidUploadComplete(requestId, selected)
        completed = true
        finish()
    }

    override fun onDestroy() {
        if (!completed && requestId >= 0) {
            nativeAndroidUploadComplete(requestId, null)
        }
        super.onDestroy()
    }
}

internal fun nativeAndroidUploadContentResolver(): ContentResolver? {
    return nativeAndroidUploadBridge?.appContext?.contentResolver
}

private fun nativeAndroidUploadRegisterCallback(
    callback: (List<NativeUploadPlatformFile>?) -> Unit,
): Int {
    val requestId = nativeAndroidUploadNextRequestId.incrementAndGet()
    synchronized(nativeAndroidUploadPendingCallbacks) {
        nativeAndroidUploadPendingCallbacks[requestId] = callback
    }
    return requestId
}

private fun nativeAndroidUploadComplete(
    requestId: Int,
    files: List<NativeUploadPlatformFile>?,
) {
    val callback = synchronized(nativeAndroidUploadPendingCallbacks) {
        nativeAndroidUploadPendingCallbacks.remove(requestId)
    }
    callback?.invoke(files)
}

private fun nativeAndroidUploadCreatePickerIntent(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
    saveFileName: String?,
    initialDirectory: String?,
): Intent {
    if (directory) {
        return Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            putExtra(Intent.EXTRA_TITLE, title)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !initialDirectory.isNullOrBlank()) {
                putExtra("android.provider.extra.INITIAL_URI", Uri.parse(initialDirectory))
            }
            addFlags(nativeAndroidUploadReadFlags(directory = true))
        }
    }
    val mimeTypes = nativeAndroidUploadMimeTypes(accept)
    return Intent(if (saveFileName != null) Intent.ACTION_CREATE_DOCUMENT else Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = nativeAndroidUploadPrimaryMimeType(mimeTypes)
        putExtra(Intent.EXTRA_TITLE, saveFileName ?: title)
        if (saveFileName == null) putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multiple)
        if (mimeTypes.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes.toTypedArray())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !initialDirectory.isNullOrBlank()) {
            putExtra("android.provider.extra.INITIAL_URI", Uri.parse(initialDirectory))
        }
        addFlags(nativeAndroidUploadReadFlags(directory = false, writable = saveFileName != null))
    }
}

private fun nativeAndroidUploadReadSelection(
    resolver: ContentResolver,
    data: Intent,
    directory: Boolean,
    writable: Boolean = false,
): List<NativeUploadPlatformFile>? {
    val uris = buildList {
        data.clipData?.let { clip ->
            repeat(clip.itemCount) { index ->
                clip.getItemAt(index).uri?.let(::add)
            }
        }
        if (isEmpty()) data.data?.let(::add)
    }
    uris.forEach { uri ->
        runCatching {
            val flags = nativeAndroidUploadPersistableModeFlags(data.flags).let { granted ->
                if (writable) granted or Intent.FLAG_GRANT_WRITE_URI_PERMISSION else granted
            }
            if (flags != 0) resolver.takePersistableUriPermission(uri, flags)
        }
    }
    return uris
        .map { uri -> nativeAndroidUploadPlatformFile(resolver, uri, directory) }
        .takeIf { it.isNotEmpty() }
}

private fun nativeAndroidUploadPlatformFile(
    resolver: ContentResolver,
    uri: Uri,
    directory: Boolean,
): NativeUploadPlatformFile {
    val meta = nativeAndroidUploadQueryOpenableMeta(resolver, uri)
    val name = meta.name
        ?: uri.lastPathSegment?.substringAfterLast('/')
        ?: if (directory) "directory" else "file"
    val uriString = uri.toString()
    return NativeUploadPlatformFile(
        name = name,
        size = meta.size,
        type = if (directory) "vnd.android.document/directory" else resolver.getType(uri),
        fullPath = "/$name",
        localPath = null,
        previewSource = uriString,
        uri = uriString,
    )
}

private data class NativeAndroidUploadOpenableMeta(
    val name: String? = null,
    val size: Long? = null,
)

private fun nativeAndroidUploadQueryOpenableMeta(
    resolver: ContentResolver,
    uri: Uri,
): NativeAndroidUploadOpenableMeta {
    val cursor = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
    }.getOrNull() ?: return NativeAndroidUploadOpenableMeta()
    return cursor.use { c ->
        if (!c.moveToFirst()) return@use NativeAndroidUploadOpenableMeta()
        NativeAndroidUploadOpenableMeta(
            name = c.nativeAndroidUploadString(OpenableColumns.DISPLAY_NAME),
            size = c.nativeAndroidUploadLong(OpenableColumns.SIZE),
        )
    }
}

private fun Cursor.nativeAndroidUploadString(columnName: String): String? {
    val index = getColumnIndex(columnName).takeIf { it >= 0 } ?: return null
    return runCatching { getString(index) }.getOrNull()
}

private fun Cursor.nativeAndroidUploadLong(columnName: String): Long? {
    val index = getColumnIndex(columnName).takeIf { it >= 0 } ?: return null
    if (isNull(index)) return null
    return runCatching { getLong(index) }.getOrNull()
}

private fun nativeAndroidUploadReadFlags(directory: Boolean, writable: Boolean = false): Int {
    val base = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
    val directoryFlags = if (directory) Intent.FLAG_GRANT_PREFIX_URI_PERMISSION else 0
    val writeFlags = if (writable) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0
    return base or directoryFlags or writeFlags
}

private fun nativeAndroidUploadPersistableModeFlags(flags: Int): Int {
    return flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
}

private fun nativeAndroidUploadPrimaryMimeType(mimeTypes: List<String>): String {
    if (mimeTypes.isEmpty()) return "*/*"
    if (mimeTypes.size == 1) return mimeTypes.first()
    val firstGroup = mimeTypes.first().substringBefore('/')
    val sameGroup = mimeTypes.all { it.substringBefore('/') == firstGroup }
    return if (sameGroup) "$firstGroup/*" else "*/*"
}

private fun nativeAndroidUploadMimeTypes(accept: String?): List<String> {
    if (accept.isNullOrBlank()) return emptyList()
    val map = MimeTypeMap.getSingleton()
    return accept.split(',')
        .mapNotNull { rule ->
            val trimmed = rule.trim().lowercase()
            when {
                trimmed.isBlank() -> null
                trimmed.startsWith(".") -> map.getMimeTypeFromExtension(trimmed.removePrefix("."))
                "/" in trimmed -> trimmed
                else -> null
            }
        }
        .distinct()
}
