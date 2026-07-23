@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

import kotlin.coroutines.resume

actual class NativeFileDialogOwner

actual suspend fun showNativeFileDialog(
    options: NativeFileDialogOptions,
): NativeFileDialogResult {
    val mode = options.mode
    if (mode is NativeFileDialogMode.SaveFile) {
        return nativeWasmShowSaveFileDialog(options, mode)
    }
    return kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
        nativeUploadChooseFilesAsync(
            title = options.title ?: "Select File",
            multiple = mode == NativeFileDialogMode.OpenFiles,
            directory = mode == NativeFileDialogMode.SelectDirectory,
            accept = options.filters.flatMap { it.mimeTypes + it.extensions }.joinToString(",").ifBlank { null },
        ) { files ->
            if (!continuation.isActive) return@nativeUploadChooseFilesAsync
            continuation.resume(
                files?.takeIf { it.isNotEmpty() }
                    ?.let { selected -> NativeFileDialogResult.Selected(selected.map(::NativeFileDialogFile)) }
                    ?: NativeFileDialogResult.Cancelled,
            )
        }
    }
}

private suspend fun nativeWasmShowSaveFileDialog(
    options: NativeFileDialogOptions,
    mode: NativeFileDialogMode.SaveFile,
): NativeFileDialogResult = kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
    nativeWasmChooseSaveFile(
        suggestedName = mode.suggestedFileName.orEmpty(),
        accept = options.filters.flatMap { it.mimeTypes + it.extensions }.joinToString(","),
    ) { name, handle, outcome ->
        if (!continuation.isActive) return@nativeWasmChooseSaveFile
        continuation.resume(
            when (outcome) {
                "selected" -> NativeFileDialogResult.Selected(
                    listOf(
                        NativeFileDialogFile(
                            NativeUploadPlatformFile(
                                name = name?.takeIf { it.isNotBlank() } ?: mode.suggestedFileName ?: "untitled",
                                fileSystemHandle = handle,
                            ),
                        ),
                    ),
                )
                "cancelled" -> NativeFileDialogResult.Cancelled
                "unsupported" -> NativeFileDialogResult.Error(
                    NativeFileDialogError(NativeFileDialogErrorCode.Unsupported, "The browser does not support the File System Access API"),
                )
                else -> NativeFileDialogResult.Error(
                    NativeFileDialogError(NativeFileDialogErrorCode.PlatformFailure, "The browser save dialog failed"),
                )
            },
        )
    }
}

@JsFun(
    """
    async (suggestedName, accept, callback) => {
      if (typeof window === 'undefined' || typeof window.showSaveFilePicker !== 'function') {
        callback(null, null, 'unsupported');
        return;
      }
      try {
        const rules = String(accept || '').split(',').map((value) => value.trim()).filter(Boolean);
        const extensions = rules.filter((value) => value.startsWith('.'));
        const mime = rules.find((value) => value.includes('/')) || 'application/octet-stream';
        const pickerOptions = {};
        if (suggestedName) pickerOptions.suggestedName = suggestedName;
        if (extensions.length) pickerOptions.types = [{ description: 'Files', accept: { [mime]: extensions } }];
        const handle = await window.showSaveFilePicker(pickerOptions);
        callback(String(handle && handle.name || suggestedName || 'untitled'), handle, 'selected');
      } catch (error) {
        callback(null, null, error && error.name === 'AbortError' ? 'cancelled' : 'error');
      }
    }
    """,
)
private external fun nativeWasmChooseSaveFile(
    suggestedName: String,
    accept: String,
    callback: (String?, JsAny?, String) -> Unit,
)
