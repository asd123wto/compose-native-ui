package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.draganddrop.DragAndDropEvent

/**
 * Upload 跨平台文件句柄。
 *
 * Desktop actual 直接 typealias 到 `java.io.File`，Android/Web actual 是轻量文件引用。
 * common 组件只读取元数据和展示源，真正的文件选择、保存、打开由平台 actual 或宿主注入完成。
 */
expect class NativeUploadPlatformFile

internal expect fun nativeUploadChooseFiles(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
): List<NativeUploadPlatformFile>?

internal expect fun nativeUploadChooseFilesAsync(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
    onSelected: (List<NativeUploadPlatformFile>?) -> Unit,
)

internal expect fun nativeUploadExpandFiles(
    rawFiles: List<NativeUploadPlatformFile>,
    directory: Boolean,
    allowDirectoryDrop: Boolean,
    fromDrop: Boolean,
): List<NativeUploadSelectedFile>

internal expect fun DragAndDropEvent.nativeUploadHasDroppedFiles(): Boolean

internal expect fun DragAndDropEvent.nativeUploadReadDroppedFiles(): List<NativeUploadPlatformFile>

internal expect fun nativeUploadPlatformName(file: NativeUploadPlatformFile): String

internal expect fun nativeUploadPlatformFullPath(file: NativeUploadPlatformFile): String?

internal expect fun nativeUploadPlatformSize(file: NativeUploadPlatformFile): Long?

internal expect fun nativeUploadPlatformLastModified(file: NativeUploadPlatformFile): Long?

internal expect fun nativeUploadPlatformContentType(file: NativeUploadPlatformFile): String?

internal expect fun nativeUploadPlatformStableKey(file: NativeUploadPlatformFile): String

internal expect fun nativeUploadPlatformPreviewSource(file: NativeUploadPlatformFile): String?

internal expect fun nativeUploadRetainPlatformFile(file: NativeUploadPlatformFile)

internal expect fun nativeUploadReleasePlatformFile(file: NativeUploadPlatformFile)

internal expect fun nativeUploadPlatformCanOpen(file: NativeUploadFileInfo): Boolean

internal expect fun nativeUploadPlatformOpen(file: NativeUploadFileInfo)

internal expect fun nativeUploadPlatformOpenContainingFolder(file: NativeUploadFileInfo)

internal expect fun nativeUploadChooseSaveFile(suggestedFileName: String): NativeUploadPlatformFile?

internal expect fun nativeUploadSaveLocalFileAs(
    file: NativeUploadFileInfo,
    target: NativeUploadPlatformFile?,
): Boolean
