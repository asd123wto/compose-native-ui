package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Immutable

/**
 * 平台文件对话框的操作模式。
 *
 * @author ltty
 */
sealed interface NativeFileDialogMode {
    data object OpenFile : NativeFileDialogMode
    data object OpenFiles : NativeFileDialogMode
    data class SaveFile(val suggestedFileName: String? = null) : NativeFileDialogMode
    data object SelectDirectory : NativeFileDialogMode
}

/**
 * 文件类型过滤器。平台会按自身能力使用扩展名、MIME 类型和显示名称。
 *
 * @author ltty
 */
@Immutable
data class NativeFileDialogFilter(
    val name: String? = null,
    val extensions: List<String> = emptyList(),
    val mimeTypes: List<String> = emptyList(),
)

/**
 * 独立文件对话框配置。最近目录只保存在当前进程，且平台不支持时会忽略。
 *
 * @author ltty
 */
@Immutable
data class NativeFileDialogOptions(
    val mode: NativeFileDialogMode,
    val title: String? = null,
    val initialDirectory: String? = null,
    val rememberRecentDirectory: Boolean = true,
    val recentDirectoryKey: String = "default",
    val filters: List<NativeFileDialogFilter> = emptyList(),
    val owner: NativeFileDialogOwner? = null,
)

/**
 * 文件对话框错误分类。
 *
 * @author ltty
 */
enum class NativeFileDialogErrorCode {
    InvalidOptions,
    Unsupported,
    OwnerUnavailable,
    PlatformFailure,
}

/**
 * 文件对话框平台错误。
 *
 * @author ltty
 */
@Immutable
data class NativeFileDialogError(
    val code: NativeFileDialogErrorCode,
    val message: String,
)

/**
 * 文件对话框结果，明确区分选择、取消和平台错误。
 *
 * @author ltty
 */
sealed interface NativeFileDialogResult {
    data class Selected(val files: List<NativeFileDialogFile>) : NativeFileDialogResult
    data object Cancelled : NativeFileDialogResult
    data class Error(val error: NativeFileDialogError) : NativeFileDialogResult
}

/**
 * [showNativeFileDialog] 返回的不透明文件元数据句柄。创建结果不会隐式读取文件正文。
 *
 * @author ltty
 */
class NativeFileDialogFile internal constructor(
    internal val platformFile: NativeUploadPlatformFile,
) {
    val name: String get() = nativeUploadPlatformName(platformFile)
    val path: String? get() = nativeUploadPlatformFullPath(platformFile)
    val size: Long? get() = nativeUploadPlatformSize(platformFile)
    val lastModified: Long? get() = nativeUploadPlatformLastModified(platformFile)
    val type: String? get() = nativeUploadPlatformContentType(platformFile)
}

/**
 * 平台宿主，用于在支持的平台把系统对话框绑定到应用窗口或上下文。
 *
 * @author ltty
 */
expect class NativeFileDialogOwner

/**
 * 打开系统文件对话框，不读取所选文件正文。
 *
 * @author ltty
 */
expect suspend fun showNativeFileDialog(
    options: NativeFileDialogOptions,
): NativeFileDialogResult

internal fun NativeFileDialogFile.asUploadPlatformFile(): NativeUploadPlatformFile = platformFile
