package xyz.labmem.compose.nativeui.components

import android.content.Context
import kotlin.coroutines.resume

actual class NativeFileDialogOwner(val context: Context)

actual suspend fun showNativeFileDialog(
    options: NativeFileDialogOptions,
): NativeFileDialogResult {
    val bridge = options.owner?.context?.let { context ->
            NativeAndroidUploadBridge(context)
            nativeAndroidUploadBridge
        }
        ?: nativeAndroidUploadBridge
        ?: return NativeFileDialogResult.Error(
            NativeFileDialogError(NativeFileDialogErrorCode.OwnerUnavailable, "Install NativeAndroidUploadBridge before opening a file dialog"),
        )
    return nativeAndroidShowFileDialog(options, bridge)
}

private suspend fun nativeAndroidShowFileDialog(
    options: NativeFileDialogOptions,
    bridge: NativeAndroidUploadBridgeState,
): NativeFileDialogResult = kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
    bridge.chooseFiles(
        title = options.title ?: "Select File",
        multiple = options.mode == NativeFileDialogMode.OpenFiles,
        directory = options.mode == NativeFileDialogMode.SelectDirectory,
        accept = options.filters.flatMap { it.mimeTypes + it.extensions }.joinToString(",").ifBlank { null },
        saveFileName = (options.mode as? NativeFileDialogMode.SaveFile)?.suggestedFileName ?: if (options.mode is NativeFileDialogMode.SaveFile) "untitled" else null,
        initialDirectory = options.initialDirectory,
    ) { files ->
        if (!continuation.isActive) return@chooseFiles
        continuation.resume(
            files?.takeIf { it.isNotEmpty() }?.let { selected ->
                NativeFileDialogResult.Selected(selected.map(::NativeFileDialogFile))
            } ?: NativeFileDialogResult.Cancelled,
        )
    }
}
