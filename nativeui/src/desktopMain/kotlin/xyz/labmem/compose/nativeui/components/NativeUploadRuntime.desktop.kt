@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import javax.swing.JFileChooser

actual typealias NativeUploadPlatformFile = File

internal actual fun nativeUploadChooseFiles(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
): List<NativeUploadPlatformFile>? {
    if (!directory) {
        return nativeUploadChooseSystemFiles(
            title = title,
            multiple = multiple,
            accept = accept,
        )
    }
    return nativeUploadChooseSystemDirectory(title = title)
        ?: nativeUploadChooseSwingDirectory(title = title, multiple = multiple)
}

internal actual fun nativeUploadChooseFilesAsync(
    title: String,
    multiple: Boolean,
    directory: Boolean,
    accept: String?,
    onSelected: (List<NativeUploadPlatformFile>?) -> Unit,
) {
    onSelected(nativeUploadChooseFiles(title, multiple, directory, accept))
}

private fun nativeUploadChooseSystemFiles(
    title: String,
    multiple: Boolean,
    accept: String?,
): List<File>? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD).apply {
        isMultipleMode = multiple
        val filter = nativeUploadFilenameFilter(accept)
        if (filter != null) {
            filenameFilter = filter
            nativeUploadAcceptPattern(accept)?.let { file = it }
        }
    }
    return try {
        dialog.isVisible = true
        val selected = if (multiple) {
            dialog.files?.toList().orEmpty()
        } else {
            listOfNotNull(dialog.file?.let { File(dialog.directory, it) })
        }
        selected.takeIf { it.isNotEmpty() }
    } finally {
        dialog.dispose()
    }
}

private fun nativeUploadChooseSystemDirectory(title: String): List<File>? {
    if (!nativeUploadIsMacOs()) return null
    val property = "apple.awt.fileDialogForDirectories"
    val oldValue = System.getProperty(property)
    System.setProperty(property, "true")
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD)
    return try {
        dialog.isVisible = true
        listOfNotNull(dialog.file?.let { File(dialog.directory, it) })
            .filter { it.isDirectory }
            .takeIf { it.isNotEmpty() }
    } finally {
        if (oldValue == null) {
            System.clearProperty(property)
        } else {
            System.setProperty(property, oldValue)
        }
        dialog.dispose()
    }
}

private fun nativeUploadChooseSwingDirectory(title: String, multiple: Boolean): List<File>? {
    val chooser = JFileChooser().apply {
        dialogTitle = title
        isMultiSelectionEnabled = multiple
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    }
    return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
        val selected = if (multiple) chooser.selectedFiles.toList() else listOfNotNull(chooser.selectedFile)
        selected.takeIf { it.isNotEmpty() }
    } else {
        null
    }
}

private fun nativeUploadFilenameFilter(accept: String?): FilenameFilter? {
    if (accept.isNullOrBlank()) return null
    return FilenameFilter { directory, name ->
        val candidate = File(directory, name)
        candidate.isDirectory || nativeUploadMatchAccept(candidate, accept)
    }
}

private fun nativeUploadAcceptPattern(accept: String?): String? {
    val extensions = nativeUploadAcceptExtensions(accept)
    return extensions.firstOrNull()?.let { "*.$it" }
}

private fun nativeUploadIsMacOs(): Boolean {
    return System.getProperty("os.name").orEmpty().lowercase().contains("mac")
}

internal actual fun nativeUploadExpandFiles(
    rawFiles: List<NativeUploadPlatformFile>,
    directory: Boolean,
    allowDirectoryDrop: Boolean,
    fromDrop: Boolean,
): List<NativeUploadSelectedFile> {
    return rawFiles.flatMap { root ->
        if ((directory || (fromDrop && allowDirectoryDrop)) && root.isDirectory) {
            root.walkTopDown()
                .filter { it.isFile }
                .map { file ->
                    val relative = root.toPath().relativize(file.toPath()).toString().replace('\\', '/')
                    NativeUploadSelectedFile(file = file, fullPath = "/$relative")
                }
                .toList()
        } else if (root.isFile) {
            listOf(NativeUploadSelectedFile(file = root, fullPath = "/${root.name}"))
        } else {
            emptyList()
        }
    }
}

internal actual fun DragAndDropEvent.nativeUploadReadDroppedFiles(): List<NativeUploadPlatformFile> {
    val data = runCatching { dragData() }.getOrNull() ?: return emptyList()
    if (data !is DragData.FilesList) return emptyList()
    return data.readFiles().mapNotNull { path ->
        runCatching {
            val uri = URI(path)
            if (uri.scheme.equals("file", ignoreCase = true)) File(uri) else File(path)
        }.recoverCatching {
            File(path)
        }.getOrNull()
    }
}

internal actual fun DragAndDropEvent.nativeUploadHasDroppedFiles(): Boolean {
    return runCatching { dragData() is DragData.FilesList }.getOrDefault(false)
}

internal actual fun nativeUploadPlatformName(file: NativeUploadPlatformFile): String = file.name

internal actual fun nativeUploadPlatformFullPath(file: NativeUploadPlatformFile): String? = "/${file.name}"

internal actual fun nativeUploadPlatformSize(file: NativeUploadPlatformFile): Long? = file.length()

internal actual fun nativeUploadPlatformLastModified(file: NativeUploadPlatformFile): Long? = file.lastModified()

internal actual fun nativeUploadPlatformContentType(file: NativeUploadPlatformFile): String? {
    return runCatching { Files.probeContentType(file.toPath()) }.getOrNull()
}

internal actual fun nativeUploadPlatformStableKey(file: NativeUploadPlatformFile): String {
    return runCatching { file.canonicalPath }.getOrDefault(file.absolutePath)
}

internal actual fun nativeUploadPlatformPreviewSource(file: NativeUploadPlatformFile): String? {
    return file.takeIf { it.exists() && it.isFile }?.absolutePath
}

internal actual fun nativeUploadRetainPlatformFile(file: NativeUploadPlatformFile) = Unit

internal actual fun nativeUploadReleasePlatformFile(file: NativeUploadPlatformFile) = Unit

private fun nativeUploadLocalOpenTarget(file: NativeUploadFileInfo): File? {
    return file.file?.takeIf { it.exists() }
        ?: file.url?.let(::nativeUploadFileFromFileUrl)?.takeIf { it.exists() }
}

internal actual fun nativeUploadPlatformCanOpen(file: NativeUploadFileInfo): Boolean {
    return nativeUploadLocalOpenTarget(file) != null
}

internal actual fun nativeUploadPlatformOpen(file: NativeUploadFileInfo) {
    runCatching {
        if (!Desktop.isDesktopSupported()) return
        nativeUploadLocalOpenTarget(file)?.let(Desktop.getDesktop()::open)
    }
}

internal actual fun nativeUploadPlatformOpenContainingFolder(file: NativeUploadFileInfo) {
    runCatching {
        if (!Desktop.isDesktopSupported()) return
        val target = nativeUploadLocalOpenTarget(file) ?: return
        val desktop = Desktop.getDesktop()
        runCatching { desktop.browseFileDirectory(target) }
            .onFailure { target.parentFile?.takeIf { it.exists() }?.let(desktop::open) }
    }
}

internal actual fun nativeUploadChooseSaveFile(suggestedFileName: String): NativeUploadPlatformFile? {
    val dialog = FileDialog(null as Frame?, "Save File", FileDialog.SAVE).apply {
        file = suggestedFileName
    }
    dialog.isVisible = true
    val result = dialog.file?.let { File(dialog.directory, it) }
    dialog.dispose()
    return result
}

internal actual fun nativeUploadSaveLocalFileAs(
    file: NativeUploadFileInfo,
    target: NativeUploadPlatformFile?,
): Boolean {
    if (target == null) return false
    val source = nativeUploadLocalOpenTarget(file) ?: return false
    return runCatching {
        target.parentFile?.mkdirs()
        Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        true
    }.getOrDefault(false)
}

private fun nativeUploadFileFromFileUrl(url: String): File? {
    return runCatching {
        val uri = URI(url)
        if (uri.scheme.equals("file", ignoreCase = true)) File(uri) else null
    }.getOrNull()
}
