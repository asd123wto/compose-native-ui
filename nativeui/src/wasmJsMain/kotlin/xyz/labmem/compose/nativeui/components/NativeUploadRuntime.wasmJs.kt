@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.domDataTransferOrNull
import org.w3c.dom.DataTransfer
import org.w3c.files.File

actual class NativeUploadPlatformFile(
    val name: String,
    val size: Long? = null,
    val lastModified: Long? = null,
    val type: String? = null,
    val fullPath: String? = null,
    val localPath: String? = null,
    val previewSource: String? = localPath,
    val browserFile: File? = null,
    val fileSystemHandle: JsAny? = null,
) {
    internal var objectUrl: String? = null
    internal var objectUrlRetainCount: Int = 0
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
    nativeWasmChooseUploadFiles(
        multiple = multiple || directory,
        directory = directory,
        accept = accept.orEmpty(),
    ) { files ->
        onSelected(
            files
                ?.toList()
                ?.map { file -> nativeWasmUploadPlatformFile(file, directory) }
                ?.takeIf { it.isNotEmpty() },
        )
    }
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

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun DragAndDropEvent.nativeUploadHasDroppedFiles(): Boolean {
    val dataTransfer = transferData?.domDataTransferOrNull ?: return false
    return nativeWasmUploadHasFiles(dataTransfer)
}

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun DragAndDropEvent.nativeUploadReadDroppedFiles(): List<NativeUploadPlatformFile> {
    val dataTransfer = transferData?.domDataTransferOrNull ?: return emptyList()
    return nativeWasmUploadDroppedFiles(dataTransfer)
        .toList()
        .map { file -> nativeWasmUploadPlatformFile(file, directory = false) }
}

internal actual fun nativeUploadPlatformName(file: NativeUploadPlatformFile): String = file.name

internal actual fun nativeUploadPlatformFullPath(file: NativeUploadPlatformFile): String? {
    return file.fullPath ?: file.name.takeIf { it.isNotBlank() }?.let { "/$it" }
}

internal actual fun nativeUploadPlatformSize(file: NativeUploadPlatformFile): Long? = file.size

internal actual fun nativeUploadPlatformLastModified(file: NativeUploadPlatformFile): Long? = file.lastModified

internal actual fun nativeUploadPlatformContentType(file: NativeUploadPlatformFile): String? = file.type

internal actual fun nativeUploadPlatformStableKey(file: NativeUploadPlatformFile): String {
    return listOfNotNull(
        file.fullPath,
        file.name,
        file.size?.toString(),
        file.lastModified?.toString(),
    ).joinToString(":").ifBlank { file.previewSource ?: file.name }
}

internal actual fun nativeUploadPlatformPreviewSource(file: NativeUploadPlatformFile): String? {
    return file.previewSource
        ?: file.localPath
        ?: file.browserFile?.let { browserFile ->
            file.objectUrl ?: nativeWasmUploadCreateObjectUrl(browserFile)
                .takeIf { it.isNotBlank() }
                ?.also { file.objectUrl = it }
        }
}

internal actual fun nativeUploadRetainPlatformFile(file: NativeUploadPlatformFile) {
    file.objectUrlRetainCount += 1
}

internal actual fun nativeUploadReleasePlatformFile(file: NativeUploadPlatformFile) {
    if (file.objectUrlRetainCount > 0) file.objectUrlRetainCount -= 1
    if (file.objectUrlRetainCount > 0) return
    file.objectUrl?.let(::nativeWasmUploadRevokeObjectUrl)
    file.objectUrl = null
}

internal actual fun nativeUploadPlatformCanOpen(file: NativeUploadFileInfo): Boolean {
    return nativeWasmUploadDownloadSource(file) != null
}

internal actual fun nativeUploadPlatformOpen(file: NativeUploadFileInfo) {
    nativeWasmUploadDownloadSource(file)?.let(::nativeWasmUploadOpenUrl)
}

internal actual fun nativeUploadPlatformOpenContainingFolder(file: NativeUploadFileInfo) = Unit

internal actual fun nativeUploadChooseSaveFile(suggestedFileName: String): NativeUploadPlatformFile? {
    return NativeUploadPlatformFile(name = suggestedFileName.ifBlank { "download" })
}

internal actual fun nativeUploadSaveLocalFileAs(
    file: NativeUploadFileInfo,
    target: NativeUploadPlatformFile?,
): Boolean {
    val source = nativeWasmUploadDownloadSource(file) ?: return false
    val fileName = target?.name?.takeIf { it.isNotBlank() }
        ?: file.name.takeIf { it.isNotBlank() }
        ?: "download"
    return nativeWasmUploadDownloadUrl(source, fileName)
}

private fun nativeWasmUploadDownloadSource(file: NativeUploadFileInfo): String? {
    val platformFile = file.file
    return file.url?.takeIf { it.isNotBlank() }
        ?: platformFile?.let(::nativeUploadPlatformPreviewSource)?.takeIf { it.isNotBlank() }
}

private fun nativeWasmUploadPlatformFile(file: File, directory: Boolean): NativeUploadPlatformFile {
    val relativePath = nativeWasmUploadFileRelativePath(file)
        .takeIf { it.isNotBlank() }
        ?.replace('\\', '/')
    val fullPath = when {
        relativePath != null -> "/$relativePath"
        directory -> "/${file.name}"
        else -> "/${file.name}"
    }
    return NativeUploadPlatformFile(
        name = file.name,
        size = nativeWasmUploadFileSize(file).toLong().takeIf { it >= 0L },
        lastModified = nativeWasmUploadFileLastModified(file).toLong().takeIf { it > 0L },
        type = file.type.takeIf { it.isNotBlank() },
        fullPath = fullPath,
        localPath = null,
        previewSource = null,
        browserFile = file,
    )
}

@JsFun(
    """
    (dataTransfer) => {
      if (!dataTransfer) return false;
      if (dataTransfer.files && dataTransfer.files.length > 0) return true;
      return Array.from(dataTransfer.types || []).some((type) => String(type).toLowerCase() === 'files');
    }
    """,
)
private external fun nativeWasmUploadHasFiles(dataTransfer: DataTransfer): Boolean

@JsFun(
    """
    (dataTransfer) => dataTransfer && dataTransfer.files
      ? Array.from(dataTransfer.files)
      : []
    """,
)
private external fun nativeWasmUploadDroppedFiles(dataTransfer: DataTransfer): JsArray<File>

@JsFun(
    """
    (multiple, directory, accept, callback) => {
      try {
        if (typeof document === 'undefined') {
          callback(null);
          return;
        }
        const input = document.createElement('input');
        input.type = 'file';
        input.style.position = 'fixed';
        input.style.left = '-10000px';
        input.style.top = '-10000px';
        input.style.opacity = '0';
        input.multiple = !!multiple || !!directory;
        if (accept) input.accept = accept;
        if (directory) {
          input.webkitdirectory = true;
          input.directory = true;
        }
        let settled = false;
        const cleanup = () => {
          setTimeout(() => {
            input.onchange = null;
            input.oncancel = null;
            input.remove();
          }, 0);
        };
        input.onchange = () => {
          if (settled) return;
          settled = true;
          const files = input.files ? Array.from(input.files) : [];
          callback(files.length > 0 ? files : null);
          cleanup();
        };
        input.oncancel = () => {
          if (settled) return;
          settled = true;
          callback(null);
          cleanup();
        };
        document.body.appendChild(input);
        input.click();
      } catch (_) {
        callback(null);
      }
    }
    """,
)
private external fun nativeWasmChooseUploadFiles(
    multiple: Boolean,
    directory: Boolean,
    accept: String,
    callback: (JsArray<File>?) -> Unit,
)

@JsFun("(file) => Number(file && file.size || 0)")
private external fun nativeWasmUploadFileSize(file: File): Double

@JsFun("(file) => Number(file && file.lastModified || 0)")
private external fun nativeWasmUploadFileLastModified(file: File): Double

@JsFun("(file) => file && file.webkitRelativePath ? String(file.webkitRelativePath) : ''")
private external fun nativeWasmUploadFileRelativePath(file: File): String

@JsFun(
    """
    (file) => {
      if (!file || typeof URL === 'undefined' || typeof URL.createObjectURL !== 'function') return '';
      return URL.createObjectURL(file);
    }
    """,
)
private external fun nativeWasmUploadCreateObjectUrl(file: File): String

@JsFun(
    """
    (url) => {
      try {
        if (url && typeof URL !== 'undefined' && typeof URL.revokeObjectURL === 'function') {
          URL.revokeObjectURL(url);
        }
      } catch (_) {}
    }
    """,
)
private external fun nativeWasmUploadRevokeObjectUrl(url: String)

@JsFun(
    """
    (url) => {
      try {
        if (typeof window === 'undefined' || typeof window.open !== 'function') return false;
        return window.open(url, '_blank', 'noopener,noreferrer') !== null;
      } catch (_) {
        return false;
      }
    }
    """,
)
private external fun nativeWasmUploadOpenUrl(url: String): Boolean

@JsFun(
    """
    (url, fileName) => {
      try {
        if (typeof document === 'undefined') return false;
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName || 'download';
        link.rel = 'noopener noreferrer';
        link.style.display = 'none';
        document.body.appendChild(link);
        link.click();
        setTimeout(() => link.remove(), 0);
        return true;
      } catch (_) {
        return false;
      }
    }
    """,
)
private external fun nativeWasmUploadDownloadUrl(url: String, fileName: String): Boolean
