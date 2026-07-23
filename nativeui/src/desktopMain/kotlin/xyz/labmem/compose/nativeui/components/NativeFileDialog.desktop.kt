package xyz.labmem.compose.nativeui.components

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.swing.Swing
import kotlinx.coroutines.withContext
import java.awt.Dialog
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Window
import java.io.File
import java.io.FilenameFilter
import javax.swing.JFileChooser

actual class NativeFileDialogOwner(val window: Window)

private val nativeFileDialogRecentDirectories = mutableMapOf<String, String>()

actual suspend fun showNativeFileDialog(
    options: NativeFileDialogOptions,
): NativeFileDialogResult = withContext(Dispatchers.Swing) {
    runCatching {
        val key = options.recentDirectoryKey.ifBlank { "default" }
        val initialDirectory = options.initialDirectory
            ?.let(::File)
            ?.takeIf(File::isDirectory)
            ?: if (options.rememberRecentDirectory) nativeFileDialogRecentDirectories[key]?.let(::File) else null
        val selected = when (val mode = options.mode) {
            NativeFileDialogMode.OpenFile,
            NativeFileDialogMode.OpenFiles,
            -> nativeDesktopOpenFiles(options, initialDirectory)

            NativeFileDialogMode.SelectDirectory -> nativeDesktopOpenDirectory(options, initialDirectory)
            is NativeFileDialogMode.SaveFile -> nativeDesktopSaveFile(options, initialDirectory, mode)
        }
        if (selected.isNullOrEmpty()) {
            NativeFileDialogResult.Cancelled
        } else {
            selected.firstOrNull()?.parentFile?.let { parent ->
                if (options.rememberRecentDirectory) nativeFileDialogRecentDirectories[key] = parent.absolutePath
            }
            NativeFileDialogResult.Selected(selected.map(::NativeFileDialogFile))
        }
    }.getOrElse { error ->
        NativeFileDialogResult.Error(
            NativeFileDialogError(
                code = NativeFileDialogErrorCode.PlatformFailure,
                message = error.message ?: "Native file dialog failed",
            ),
        )
    }
}

private fun nativeDesktopOwner(options: NativeFileDialogOptions): Window? = options.owner?.window

private fun nativeDesktopOpenFiles(options: NativeFileDialogOptions, initialDirectory: File?): List<File>? {
    val owner = nativeDesktopOwner(options)
    val dialog = nativeDesktopFileDialog(owner, options.title ?: "Open File", FileDialog.LOAD).apply {
        isMultipleMode = options.mode == NativeFileDialogMode.OpenFiles
        initialDirectory?.let { directory = it.absolutePath }
        nativeDesktopFilenameFilter(options.filters)?.let { filenameFilter = it }
    }
    return try {
        dialog.isVisible = true
        if (dialog.isMultipleMode) dialog.files?.toList() else listOfNotNull(dialog.file?.let { File(dialog.directory, it) })
    } finally {
        dialog.dispose()
    }
}

private fun nativeDesktopOpenDirectory(options: NativeFileDialogOptions, initialDirectory: File?): List<File>? {
    val owner = nativeDesktopOwner(options)
    if (nativeDesktopIsMacOs()) {
        val property = "apple.awt.fileDialogForDirectories"
        val oldValue = System.getProperty(property)
        System.setProperty(property, "true")
        val dialog = nativeDesktopFileDialog(owner, options.title ?: "Select Directory", FileDialog.LOAD).apply {
            initialDirectory?.let { directory = it.absolutePath }
        }
        return try {
            dialog.isVisible = true
            listOfNotNull(dialog.file?.let { File(dialog.directory, it) }).filter(File::isDirectory)
        } finally {
            if (oldValue == null) System.clearProperty(property) else System.setProperty(property, oldValue)
            dialog.dispose()
        }
    }
    val chooser = JFileChooser(initialDirectory).apply {
        dialogTitle = options.title ?: "Select Directory"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    }
    return if (chooser.showOpenDialog(owner) == JFileChooser.APPROVE_OPTION) listOfNotNull(chooser.selectedFile) else null
}

private fun nativeDesktopSaveFile(
    options: NativeFileDialogOptions,
    initialDirectory: File?,
    mode: NativeFileDialogMode.SaveFile,
): List<File>? {
    val owner = nativeDesktopOwner(options)
    val dialog = nativeDesktopFileDialog(owner, options.title ?: "Save File", FileDialog.SAVE).apply {
        file = mode.suggestedFileName?.takeIf { it.isNotBlank() }
        initialDirectory?.let { directory = it.absolutePath }
        nativeDesktopFilenameFilter(options.filters)?.let { filenameFilter = it }
    }
    return try {
        dialog.isVisible = true
        listOfNotNull(dialog.file?.let { File(dialog.directory, it) })
    } finally {
        dialog.dispose()
    }
}

private fun nativeDesktopFilenameFilter(filters: List<NativeFileDialogFilter>): FilenameFilter? {
    val extensions = filters.flatMap { it.extensions }
        .map { it.removePrefix(".").lowercase() }
        .filter(String::isNotBlank)
        .toSet()
    if (extensions.isEmpty()) return null
    return FilenameFilter { _, name ->
        name.substringAfterLast('.', "").lowercase() in extensions
    }
}

private fun nativeDesktopFileDialog(owner: Window?, title: String, mode: Int): FileDialog {
    return when (owner) {
        is Frame -> FileDialog(owner, title, mode)
        is Dialog -> FileDialog(owner, title, mode)
        else -> FileDialog(null as Frame?, title, mode)
    }
}

private fun nativeDesktopIsMacOs(): Boolean = System.getProperty("os.name").orEmpty().lowercase().contains("mac")
