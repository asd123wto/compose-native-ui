@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

private val NativeUploadEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private var NativeUploadIdCounter = 0L

/**
 * 文件上传状态，对应 Naive UI 的 pending / uploading / error / finished / removed。
 *
 * @author ltty
 */
enum class NativeUploadFileStatus {
    Pending,
    Uploading,
    Committing,
    Error,
    Finished,
    Removed,
}

/**
 * 单次上传提交的稳定身份。每次 submit 或 retry 都会生成新 token。
 *
 * @author ltty
 */
@Immutable
data class NativeUploadRequestToken(val value: String)

/**
 * 业务侧取消请求的决定。拒绝取消时上传继续保持当前状态。
 *
 * @author ltty
 */
sealed interface NativeUploadCancelDecision {
    data object Accepted : NativeUploadCancelDecision
    data class Rejected(val message: String? = null) : NativeUploadCancelDecision
}

/**
 * 与单次上传请求绑定的状态句柄。终态或旧 token 的回调会返回 false。
 *
 * @author ltty
 */
interface NativeUploadRequestHandle {
    val token: NativeUploadRequestToken
    val active: Boolean

    fun progress(value: NativeUploadTransferProgress): Boolean
    fun beginCommit(): Boolean
    fun finish(): Boolean
    fun fail(message: String? = null): Boolean
    fun registerCancel(cancel: suspend () -> NativeUploadCancelDecision)
}

@OptIn(ExperimentalAtomicApi::class)
internal class NativeUploadRequestHandleImpl(
    override val token: NativeUploadRequestToken,
    private val onProgress: (NativeUploadTransferProgress) -> Unit,
    private val onBeginCommit: () -> Unit,
    private val onFinish: () -> Unit,
    private val onFail: (String?) -> Unit,
    private val onInvalidated: () -> Unit,
) : NativeUploadRequestHandle {
    private enum class Phase { Uploading, Committing, Finished, Failed, Cancelled }
    private data class State(
        val phase: Phase = Phase.Uploading,
        val cancel: (suspend () -> NativeUploadCancelDecision)? = null,
        val cancellationInProgress: Boolean = false,
    )

    private val state = AtomicReference(State())

    override val active: Boolean
        get() = state.load().phase == Phase.Uploading || state.load().phase == Phase.Committing

    override fun progress(value: NativeUploadTransferProgress): Boolean {
        val current = state.load()
        if (current.phase != Phase.Uploading && current.phase != Phase.Committing) return false
        onProgress(value)
        return true
    }

    override fun beginCommit(): Boolean {
        while (true) {
            val current = state.load()
            if (current.phase != Phase.Uploading || current.cancellationInProgress) return false
            val next = current.copy(phase = Phase.Committing)
            if (state.compareAndSet(current, next)) {
                onBeginCommit()
                return true
            }
        }
    }

    override fun finish(): Boolean {
        while (true) {
            val current = state.load()
            if (current.phase != Phase.Uploading && current.phase != Phase.Committing) return false
            if (state.compareAndSet(current, current.copy(phase = Phase.Finished))) {
                onFinish()
                return true
            }
        }
    }

    override fun fail(message: String?): Boolean {
        while (true) {
            val current = state.load()
            if (current.phase != Phase.Uploading && current.phase != Phase.Committing) return false
            if (state.compareAndSet(current, current.copy(phase = Phase.Failed))) {
                onFail(message)
                return true
            }
        }
    }

    override fun registerCancel(cancel: suspend () -> NativeUploadCancelDecision) {
        while (true) {
            val current = state.load()
            if (current.phase != Phase.Uploading || current.cancellationInProgress) return
            if (current.cancel != null) return
            if (state.compareAndSet(current, current.copy(cancel = cancel))) return
        }
    }

    suspend fun requestCancel(): NativeUploadCancelDecision {
        var claimed: State? = null
        while (claimed == null) {
            val current = state.load()
            if (current.phase != Phase.Uploading) {
                return NativeUploadCancelDecision.Rejected("Upload request is no longer cancellable")
            }
            if (current.cancellationInProgress) {
                return NativeUploadCancelDecision.Rejected("Upload cancellation is already in progress")
            }
            val next = current.copy(cancellationInProgress = true)
            if (state.compareAndSet(current, next)) claimed = next
        }
        val claimedState = checkNotNull(claimed)
        val decision = try {
            claimedState.cancel?.invoke() ?: NativeUploadCancelDecision.Accepted
        } catch (error: CancellationException) {
            resetCancellationClaim()
            throw error
        } catch (error: Throwable) {
            NativeUploadCancelDecision.Rejected(error.message)
        }
        if (decision is NativeUploadCancelDecision.Rejected) {
            return if (resetCancellationClaim()) {
                decision
            } else {
                NativeUploadCancelDecision.Rejected("Upload request is no longer cancellable")
            }
        }
        while (true) {
            val current = state.load()
            if (current.phase != Phase.Uploading || !current.cancellationInProgress) {
                return NativeUploadCancelDecision.Rejected("Upload request is no longer cancellable")
            }
            if (state.compareAndSet(current, current.copy(phase = Phase.Cancelled, cancellationInProgress = false))) {
                onInvalidated()
                return NativeUploadCancelDecision.Accepted
            }
        }
    }

    private fun resetCancellationClaim(): Boolean {
        while (true) {
            val current = state.load()
            if (current.phase != Phase.Uploading || !current.cancellationInProgress) return false
            if (state.compareAndSet(current, current.copy(cancellationInProgress = false))) return true
        }
    }

    fun invalidate() {
        while (true) {
            val current = state.load()
            if (!current.phase.let { it == Phase.Uploading || it == Phase.Committing }) return
            if (state.compareAndSet(current, current.copy(phase = Phase.Cancelled))) {
                onInvalidated()
                return
            }
        }
    }
}

/**
 * 文件列表展示类型：普通文本列表、带缩略图列表、照片墙。
 *
 * @author ltty
 */
enum class NativeUploadListType {
    Text,
    Image,
    ImageCard,
}

/**
 * 重复文件处理策略。默认允许重复，业务也可以选择忽略或替换已有项。
 *
 * @author ltty
 */
enum class NativeUploadDuplicatePolicy {
    Allow,
    Ignore,
    Replace,
}

/**
 * 下载按钮默认行为。Open 对齐 Naive UI 的打开语义；SaveAs 是桌面端增强。
 *
 * @author ltty
 */
enum class NativeUploadDownloadMode {
    Open,
    SaveAs,
}

/**
 * 文件选择器入参。默认实现由平台 actual 提供；异步平台会由组件内部桥接系统选择器。
 *
 * @author ltty
 */
data class NativeUploadFileDialogOptions(
    val title: String,
    val multiple: Boolean = false,
    val directory: Boolean = false,
    val accept: String? = null,
)

/** 自定义文件选择器。返回 null 或空列表表示用户取消选择。 */
typealias NativeUploadFileDialog = (NativeUploadFileDialogOptions) -> List<NativeUploadPlatformFile>?

/** 默认同步平台文件选择器；Desktop 使用系统文件对话框，异步平台请直接使用组件默认触发器或宿主注入。 */
fun nativeUploadDefaultFileDialog(options: NativeUploadFileDialogOptions): List<NativeUploadPlatformFile>? {
    return nativeUploadChooseFiles(
        title = options.title,
        multiple = options.multiple,
        directory = options.directory,
        accept = options.accept,
    )
}

/**
 * 文件被组件拒绝加入列表的原因。
 *
 * @author ltty
 */
enum class NativeUploadRejectReason {
    Accept,
    MaxSize,
    MaxCount,
    Duplicate,
    BeforeUpload,
}

/**
 * Upload 的文件信息。受控模式下请保持 [id] 稳定唯一。
 *
 * @author ltty
 */
data class NativeUploadFileInfo(
    val id: String = nativeUploadNextId(),
    val name: String,
    val status: NativeUploadFileStatus = NativeUploadFileStatus.Pending,
    val batchId: String? = null,
    val file: NativeUploadPlatformFile? = null,
    val fullPath: String? = file?.let(::nativeUploadPlatformFullPath),
    val size: Long? = file?.let(::nativeUploadPlatformSize),
    val lastModified: Long? = file?.let(::nativeUploadPlatformLastModified),
    val percentage: Int? = if (status in setOf(NativeUploadFileStatus.Uploading, NativeUploadFileStatus.Committing)) 0 else null,
    val transferredBytes: Long? = null,
    val speedBytesPerSecond: Long? = null,
    val etaMillis: Long? = null,
    val errorMessage: String? = null,
    val thumbnailUrl: String? = null,
    val type: String? = file?.let(::nativeUploadPlatformContentType),
    val url: String? = null,
)

/**
 * 文件列表或文件状态变化事件。
 *
 * @author ltty
 */
data class NativeUploadChange(
    val file: NativeUploadFileInfo,
    val fileList: List<NativeUploadFileInfo>,
)

/**
 * 文件加入列表前的校验事件；回调返回 false 会取消本次添加。
 *
 * @author ltty
 */
data class NativeUploadBeforeUpload(
    val file: NativeUploadFileInfo,
    val fileList: List<NativeUploadFileInfo>,
)

/**
 * 删除文件前事件；回调返回 false 会取消删除。
 *
 * @author ltty
 */
data class NativeUploadRemove(
    val file: NativeUploadFileInfo,
    val fileList: List<NativeUploadFileInfo>,
    val index: Int,
)

/**
 * 单个文件上传完成事件，可返回修改后的文件信息。
 *
 * @author ltty
 */
data class NativeUploadFinish(
    val file: NativeUploadFileInfo,
)

/**
 * 单个文件上传失败事件，可返回修改后的文件信息。
 *
 * @author ltty
 */
data class NativeUploadError(
    val file: NativeUploadFileInfo,
)

/**
 * 文件重试上传前事件；回调返回 false 会取消重试。
 *
 * @author ltty
 */
data class NativeUploadRetry(
    val file: NativeUploadFileInfo,
)

/**
 * 传输进度详情。percent 足够时可只传 percent；需要桌面传输信息时再传字节数、速度和 ETA。
 *
 * @author ltty
 */
data class NativeUploadTransferProgress(
    val percent: Int? = null,
    val transferredBytes: Long? = null,
    val totalBytes: Long? = null,
    val speedBytesPerSecond: Long? = null,
    val etaMillis: Long? = null,
)

/**
 * 被拒绝的文件信息。
 *
 * @author ltty
 */
data class NativeUploadRejectedFile(
    val file: NativeUploadPlatformFile,
    val name: String = nativeUploadPlatformName(file),
    val reason: NativeUploadRejectReason,
    val message: String? = null,
)

/**
 * 自定义上传请求入参。业务层完成请求后需要调用 [onFinish] 或 [onError]。
 * 每次请求只应调用一次 [registerCancel]；重复注册会关闭该请求并取消两个句柄。
 *
 * @author ltty
 */
data class NativeUploadCustomRequestOptions(
    val file: NativeUploadFileInfo,
    val request: NativeUploadRequestHandle,
    val action: String?,
    val name: String,
    val method: String,
    val data: Map<String, String>,
    val headers: Map<String, String>,
    val withCredentials: Boolean,
    val responseType: String,
    val onProgress: (percent: Int) -> Unit,
    val onProgressDetail: (NativeUploadTransferProgress) -> Unit = {},
    val onFinish: () -> Unit,
    val onError: () -> Unit,
    val onErrorMessage: (String?) -> Unit = { onError() },
    val registerCancel: (() -> Unit) -> Unit = {},
) {
    val requestHandle: NativeUploadRequestHandle get() = request
}

@OptIn(ExperimentalAtomicApi::class)
internal class NativeUploadCancelRegistry {
    enum class RegistrationResult {
        Registered,
        Rejected,
        DuplicateClosed,
    }

    data class CallbackIdentity(
        val requestToken: String,
    )

    private data class Request(
        val token: String,
        val cancel: (() -> Unit)? = null,
    )

    private data class State(
        val requests: Map<String, Request> = emptyMap(),
        val closed: Boolean = false,
    )

    private val state = AtomicReference(State())

    fun ids(): List<String> = state.load().requests.keys.toList()

    fun start(fileId: String, token: String): Boolean {
        while (true) {
            val current = state.load()
            if (current.closed) return false
            val previous = current.requests[fileId]
            val next = current.copy(
                requests = current.requests + (fileId to Request(token)),
            )
            if (state.compareAndSet(current, next)) {
                previous?.cancel?.let(::invokeSafely)
                return true
            }
        }
    }

    fun callbackIdentity(fileId: String, token: String): CallbackIdentity? {
        val request = state.load().requests[fileId]
        return if (request?.token == token) {
            CallbackIdentity(requestToken = token)
        } else {
            null
        }
    }

    fun isCurrent(fileId: String, identity: CallbackIdentity): Boolean {
        val request = state.load().requests[fileId]
        return request?.token == identity.requestToken
    }

    fun register(fileId: String, token: String, cancel: () -> Unit): RegistrationResult {
        while (true) {
            val current = state.load()
            val request = current.requests[fileId]
            if (current.closed || request?.token != token) {
                invokeSafely(cancel)
                return RegistrationResult.Rejected
            }
            val previousCancel = request.cancel
            if (previousCancel != null) {
                val next = current.copy(requests = current.requests - fileId)
                if (!state.compareAndSet(current, next)) continue
                invokeSafely(previousCancel)
                invokeSafely(cancel)
                return RegistrationResult.DuplicateClosed
            }
            val next = current.copy(
                requests = current.requests + (fileId to request.copy(cancel = cancel)),
            )
            if (state.compareAndSet(current, next)) return RegistrationResult.Registered
        }
    }

    fun forget(fileId: String, identity: CallbackIdentity): Boolean {
        while (true) {
            val current = state.load()
            val request = current.requests[fileId]
            if (request?.token != identity.requestToken) {
                return false
            }
            val next = current.copy(requests = current.requests - fileId)
            if (state.compareAndSet(current, next)) return true
        }
    }

    fun cancel(fileId: String, token: String? = null): Boolean {
        while (true) {
            val current = state.load()
            val request = current.requests[fileId] ?: return false
            if (token != null && request.token != token) return false
            val next = current.copy(requests = current.requests - fileId)
            if (state.compareAndSet(current, next)) {
                request.cancel?.let(::invokeSafely)
                return true
            }
        }
    }

    fun cancelAllAndClose() {
        while (true) {
            val current = state.load()
            if (current.closed) return
            val next = State(closed = true)
            if (state.compareAndSet(current, next)) {
                current.requests.values.mapNotNull(Request::cancel).forEach(::invokeSafely)
                return
            }
        }
    }

    private fun invokeSafely(cancel: () -> Unit) {
        runCatching(cancel)
    }
}

/**
 * 下载按钮事件入参。用于保存为、打开文件、打开所在目录等桌面端动作。
 *
 * @author ltty
 */
data class NativeUploadDownloadRequest(
    val file: NativeUploadFileInfo,
    val suggestedFileName: String,
    val chooseSaveFile: (suggestedFileName: String) -> NativeUploadPlatformFile?,
    val saveLocalFileAs: (target: NativeUploadPlatformFile?) -> Boolean,
    val openFile: () -> Unit,
    val openContainingFolder: () -> Unit,
)

/**
 * @author ltty
 */
@Stable
class NativeUploadController {
    internal var clearAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var submitAction: ((String?, Boolean) -> Unit)? = null
    internal var cancelAction: ((String?) -> Unit)? = null

    /** 清空当前文件列表。 */
    fun clear() = clearAction?.invoke()

    /** 打开文件选择器；如果传入 fileDialog，会使用应用侧自定义实现。 */
    fun openOpenFileDialog() = openAction?.invoke()

    /** 提交所有 pending 文件；传入 [fileId] 时只提交指定文件。 */
    fun submit(fileId: String? = null, retry: Boolean = false) = submitAction?.invoke(fileId, retry)

    /** 取消所有上传中任务；传入 [fileId] 时只取消指定文件。 */
    fun cancel(fileId: String? = null) = cancelAction?.invoke(fileId)
}

@Composable
fun rememberNativeUploadController(): NativeUploadController = remember { NativeUploadController() }

private data class NativeUploadCustomization(
    val style: NativeUploadStyle,
    val dispatcher: NativePartInteractionDispatcher<NativeUploadPartScope>,
    val hasCustomization: Boolean,
    val hoveredParts: MutableMap<NativeUploadPartScope, Boolean>,
    val disabled: Boolean,
    val dragOver: Boolean,
    val maxReached: Boolean,
    val listType: NativeUploadListType,
) {
    @Composable
    fun modifier(
        scope: NativeUploadPartScope,
        file: NativeUploadFileInfo? = null,
        selected: Boolean = false,
        disabledOverride: Boolean = disabled,
    ): Modifier {
        val hovered = hoveredParts[scope] == true
        val state = nativeUploadPartState(
            scope = scope,
            disabled = disabledOverride,
            hovered = hovered,
            pressed = dispatcher.pressedPart == scope,
            selected = selected,
            fileStatus = file?.status,
            percentage = file?.percentage,
            dragOver = dragOver,
            maxReached = maxReached,
            listType = listType,
        )
        return nativeTrackedPartModifier(
            modifier = (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativePartInspection(
                component = "NativeUpload",
                part = nativeInspectionPartName(scope.part),
                stableKey = nativeInspectionCompositeKey(scope.fileId, scope.action),
                state = state.state,
                properties = nativeInspectionProperties(
                    "fileId" to scope.fileId?.let(::nativeInspectionChoice),
                    "action" to scope.action?.let(::nativeInspectionChoice),
                    "status" to file?.status?.let(::nativeInspectionChoice),
                    "percentage" to file?.percentage?.let(::nativeInspectionNumber),
                    "listType" to nativeInspectionChoice(listType),
                ),
            ),
            dispatcher = dispatcher,
            part = scope,
            enabled = hasCustomization,
            hovered = hovered,
            onHoverChange = { hoveredParts[scope] = it },
        )
    }
}

/**
 * Upload 文件上传组件。组件本身不绑定 HTTP 客户端；需要真实上传时使用 [customRequest]
 * 接入业务侧请求框架，并通过回调驱动进度、成功和失败状态。缩略图逻辑对应
 * Naive UI 的 should-use-thumbnail-url / create-thumbnail-url：先判定是否使用缩略图，
 * 再允许业务侧异步生成本地路径或 URL。
 */
@Composable
fun NativeUpload(
    modifier: Modifier = Modifier,
    fileList: List<NativeUploadFileInfo>? = null,
    defaultFileList: List<NativeUploadFileInfo> = emptyList(),
    onUpdateFileList: ((List<NativeUploadFileInfo>) -> Unit)? = null,
    size: NativeSize? = null,
    action: String? = null,
    name: String = "file",
    method: String = "POST",
    data: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    withCredentials: Boolean = false,
    responseType: String = "",
    accept: String? = null,
    multiple: Boolean = false,
    directory: Boolean = false,
    directoryDnd: Boolean? = null,
    fileDialog: NativeUploadFileDialog? = null,
    max: Int? = null,
    maxFileSize: Long? = null,
    duplicatePolicy: NativeUploadDuplicatePolicy = NativeUploadDuplicatePolicy.Allow,
    disabled: Boolean? = null,
    defaultUpload: Boolean = true,
    showFileList: Boolean = true,
    showTrigger: Boolean = true,
    showCancelButton: Boolean = true,
    showRemoveButton: Boolean = true,
    showDownloadButton: Boolean = false,
    showOpenFolderButton: Boolean = false,
    showRetryButton: Boolean = true,
    showPreviewButton: Boolean = true,
    listType: NativeUploadListType = NativeUploadListType.Text,
    shouldUseThumbnailSource: (NativeUploadFileInfo) -> Boolean = { nativeUploadIsImage(it) },
    createThumbnailSource: (suspend (NativeUploadFileInfo) -> String?)? = null,
    downloadMode: NativeUploadDownloadMode = NativeUploadDownloadMode.Open,
    triggerText: String? = null,
    dragger: Boolean = false,
    abstract: Boolean = false,
    controller: NativeUploadController? = null,
    customRequest: ((NativeUploadCustomRequestOptions) -> Unit)? = null,
    onBeforeUpload: (suspend (NativeUploadBeforeUpload) -> Boolean?)? = null,
    onChange: ((NativeUploadChange) -> Unit)? = null,
    onFinish: ((NativeUploadFinish) -> NativeUploadFileInfo?)? = null,
    onError: ((NativeUploadError) -> NativeUploadFileInfo?)? = null,
    onRemove: (suspend (NativeUploadRemove) -> Boolean?)? = null,
    onRetry: (suspend (NativeUploadRetry) -> Boolean?)? = null,
    onDownload: (suspend (NativeUploadFileInfo) -> Boolean?)? = null,
    onDownloadRequest: (suspend (NativeUploadDownloadRequest) -> Boolean?)? = null,
    onOpenContainingFolder: (suspend (NativeUploadFileInfo) -> Boolean?)? = null,
    onRejected: ((List<NativeUploadRejectedFile>) -> Unit)? = null,
    onPreview: ((NativeUploadFileInfo) -> Unit)? = null,
    renderIcon: (@Composable (NativeUploadFileInfo) -> Unit)? = null,
    trigger: (@Composable (open: () -> Unit) -> Unit)? = null,
    draggerContent: (@Composable () -> Unit)? = null,
    style: NativeUploadStyle = NativeUploadStyle(),
    interactions: NativeUploadInteractions = NativeUploadInteractions(),
) {
    check(!abstract || listType != NativeUploadListType.ImageCard) {
        "[native/upload]: when the listType is ImageCard, abstract is not supported."
    }
    val locale = NativeThemeDefaults.locale
    val scope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val formState = rememberNativeFormFieldState(size = size, disabled = disabled, status = null)
    val resolvedDisabled = formState.disabled
    var innerFileList by remember { mutableStateOf(defaultFileList.map(::nativeUploadSettleFile)) }
    val mergedFileList = fileList?.map(::nativeUploadSettleFile) ?: innerFileList
    var operationFileList by remember { mutableStateOf<List<NativeUploadFileInfo>?>(null) }
    var activeFileAdditionBatches by remember { mutableIntStateOf(0) }
    val cancelRegistry = remember { NativeUploadCancelRegistry() }
    val requestHandles = remember { mutableMapOf<String, NativeUploadRequestHandleImpl>() }
    LaunchedEffect(mergedFileList) {
        operationFileList = null
    }
    val latestFileList = rememberUpdatedState(mergedFileList)
    val latestCustomRequest = rememberUpdatedState(customRequest)
    val latestOnFinish = rememberUpdatedState(onFinish)
    val latestOnError = rememberUpdatedState(onError)
    val latestOnChange = rememberUpdatedState(onChange)
    val latestOnUpdateFileList = rememberUpdatedState(onUpdateFileList)
    val latestOnBeforeUpload = rememberUpdatedState(onBeforeUpload)
    val latestOnRemove = rememberUpdatedState(onRemove)
    val latestOnRetry = rememberUpdatedState(onRetry)
    val latestOnDownload = rememberUpdatedState(onDownload)
    val latestOnDownloadRequest = rememberUpdatedState(onDownloadRequest)
    val latestOnOpenContainingFolder = rememberUpdatedState(onOpenContainingFolder)
    val latestOnRejected = rememberUpdatedState(onRejected)
    val latestOnPreview = rememberUpdatedState(onPreview)
    val latestFileDialog = rememberUpdatedState(fileDialog)
    val latestShouldUseThumbnailSource = rememberUpdatedState(shouldUseThumbnailSource)
    val latestCreateThumbnailSource = rememberUpdatedState(createThumbnailSource)
    val trackedPlatformFiles = remember { mutableListOf<NativeUploadPlatformFile>() }
    val resolvedDirectoryDnd = directoryDnd ?: directory
    var previewImageSources by remember { mutableStateOf(emptyList<String>()) }
    var previewImageCurrent by remember { mutableStateOf(0) }
    var previewImageVisible by remember { mutableStateOf(false) }
    var rootHovered by remember { mutableStateOf(false) }
    var dragOver by remember { mutableStateOf(false) }
    val rootPart = remember { NativeUploadPartScope(NativeUploadPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hoveredParts = remember { mutableStateMapOf<NativeUploadPartScope, Boolean>() }
    val hasCustomization = style != NativeUploadStyle() || interactions != NativeUploadInteractions()
    dispatcher.enabled = hasCustomization && !resolvedDisabled
    dispatcher.resolveInteractions = interactions::resolve

    fun currentList(): List<NativeUploadFileInfo> = operationFileList ?: latestFileList.value

    val maxReached = max != null && mergedFileList.size >= max

    SideEffect {
        if (nativeUploadShouldClearOperationFileList(fileList != null, activeFileAdditionBatches)) {
            operationFileList = null
        }
        // 受控更新可能被父级拒绝；外部列表与待确认操作列表中的资源都必须保持有效。
        val currentPlatformFiles = nativeUploadDistinctByIdentity(
            (mergedFileList + (operationFileList ?: emptyList()))
                .mapNotNull(NativeUploadFileInfo::file),
        )
        nativeUploadRemovedByIdentity(trackedPlatformFiles, currentPlatformFiles)
            .forEach(::nativeUploadReleasePlatformFile)
        nativeUploadAddedByIdentity(trackedPlatformFiles, currentPlatformFiles)
            .forEach(::nativeUploadRetainPlatformFile)
        trackedPlatformFiles.clear()
        trackedPlatformFiles.addAll(currentPlatformFiles)
    }

    fun emitFileList(next: List<NativeUploadFileInfo>, changedFile: NativeUploadFileInfo) {
        operationFileList = next
        if (fileList == null) innerFileList = next
        latestOnUpdateFileList.value?.invoke(next)
        latestOnChange.value?.invoke(NativeUploadChange(file = changedFile, fileList = next))
    }

    fun replaceFile(nextFile: NativeUploadFileInfo) {
        val next = currentList().map { file -> if (file.id == nextFile.id) nextFile else file }
        if (next.any { it.id == nextFile.id }) emitFileList(next, nextFile)
    }

    fun markFileCanceled(fileId: String) {
        currentList().firstOrNull {
            it.id == fileId && it.status == NativeUploadFileStatus.Uploading
        }?.let { current ->
            replaceFile(
                current.copy(
                    status = NativeUploadFileStatus.Error,
                    errorMessage = locale.t("upload.canceled", fallback = "已取消"),
                ),
            )
        }
    }

    fun cancelFile(fileId: String? = null) {
        val targets = if (fileId == null) {
            (requestHandles.keys + cancelRegistry.ids() + currentList()
                .filter { it.status == NativeUploadFileStatus.Uploading }
                .map(NativeUploadFileInfo::id))
                .distinct()
        } else {
            listOf(fileId)
        }
        targets.forEach { id ->
            val handle = requestHandles[id]
            if (handle == null) {
                cancelRegistry.cancel(id)
                markFileCanceled(id)
            } else {
                scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                    if (handle.requestCancel() == NativeUploadCancelDecision.Accepted) {
                        markFileCanceled(id)
                    }
                }
            }
        }
    }

    fun removeFile(nextFile: NativeUploadFileInfo) {
        requestHandles.remove(nextFile.id)?.invalidate()
        cancelRegistry.cancel(nextFile.id)
        val next = currentList().filterNot { it.id == nextFile.id }
        emitFileList(next, nextFile.copy(status = NativeUploadFileStatus.Removed))
    }

    fun removeFileWithCancel(nextFile: NativeUploadFileInfo) {
        if (nextFile.status == NativeUploadFileStatus.Uploading) {
            cancelRegistry.cancel(nextFile.id)
        }
        removeFile(nextFile)
    }

    fun finishFile(fileId: String, callbackIdentity: NativeUploadCancelRegistry.CallbackIdentity) {
        if (!cancelRegistry.forget(fileId, callbackIdentity)) return
        val existing = currentList().firstOrNull { it.id == fileId } ?: return
        val base = existing.copy(status = NativeUploadFileStatus.Finished, percentage = 100, errorMessage = null)
        val next = latestOnFinish.value?.invoke(NativeUploadFinish(base)) ?: base
        replaceFile(nativeUploadSettleFile(next))
    }

    fun applyErrorFile(fileId: String, message: String? = null) {
        val existing = currentList().firstOrNull { it.id == fileId } ?: return
        val base = existing.copy(status = NativeUploadFileStatus.Error, percentage = existing.percentage ?: 0, errorMessage = message)
        val next = latestOnError.value?.invoke(NativeUploadError(base)) ?: base
        replaceFile(nativeUploadSettleFile(next))
    }

    fun errorFile(
        fileId: String,
        callbackIdentity: NativeUploadCancelRegistry.CallbackIdentity,
        message: String? = null,
    ) {
        if (!cancelRegistry.forget(fileId, callbackIdentity)) return
        applyErrorFile(fileId, message)
    }

    fun updateProgress(
        fileId: String,
        callbackIdentity: NativeUploadCancelRegistry.CallbackIdentity,
        progress: NativeUploadTransferProgress,
    ) {
        if (!cancelRegistry.isCurrent(fileId, callbackIdentity)) return
        val current = currentList().firstOrNull { it.id == fileId } ?: return
        if (current.status !in setOf(NativeUploadFileStatus.Uploading, NativeUploadFileStatus.Committing)) return
        val totalBytes = progress.totalBytes ?: current.size
        val percent = progress.percent ?: if (totalBytes != null && totalBytes > 0 && progress.transferredBytes != null) {
            ((progress.transferredBytes.toDouble() / totalBytes.toDouble()) * 100).toInt()
        } else {
            current.percentage ?: 0
        }
        replaceFile(
            current.copy(
                status = current.status,
                percentage = percent.coerceIn(0, 100),
                transferredBytes = progress.transferredBytes ?: current.transferredBytes,
                size = totalBytes ?: current.size,
                speedBytesPerSecond = progress.speedBytesPerSecond ?: current.speedBytesPerSecond,
                etaMillis = progress.etaMillis ?: current.etaMillis,
                errorMessage = null,
            ),
        )
    }

    fun submit(fileId: String? = null, retry: Boolean = false) {
        if (resolvedDisabled) return
        val shouldReupload = retry || fileId != null
        val candidates = currentList().filter { file ->
            (fileId == null || file.id == fileId) &&
                (file.status == NativeUploadFileStatus.Pending || (file.status == NativeUploadFileStatus.Error && shouldReupload))
        }
        candidates.forEach { candidate ->
            val requestToken = nativeUploadNextId(prefix = "request")
            requestHandles.remove(candidate.id)?.invalidate()
            if (!cancelRegistry.start(candidate.id, requestToken)) return@forEach
            val uploading = candidate.copy(status = NativeUploadFileStatus.Uploading, percentage = candidate.percentage ?: 0)
            replaceFile(uploading)
            val callbackIdentity = NativeUploadCancelRegistry.CallbackIdentity(requestToken)
            lateinit var requestHandle: NativeUploadRequestHandleImpl
            requestHandle = NativeUploadRequestHandleImpl(
                token = NativeUploadRequestToken(requestToken),
                onProgress = { progress ->
                    scope.launch {
                        if (requestHandles[uploading.id] === requestHandle) {
                            updateProgress(uploading.id, callbackIdentity, progress)
                        }
                    }
                },
                onBeginCommit = {
                    scope.launch {
                        if (requestHandles[uploading.id] === requestHandle) {
                            currentList().firstOrNull {
                                it.id == uploading.id && it.status == NativeUploadFileStatus.Uploading
                            }?.let { current -> replaceFile(current.copy(status = NativeUploadFileStatus.Committing)) }
                        }
                    }
                },
                onFinish = {
                    scope.launch {
                        if (requestHandles[uploading.id] === requestHandle) {
                            finishFile(uploading.id, callbackIdentity)
                            requestHandles.remove(uploading.id)
                        }
                    }
                },
                onFail = { message ->
                    scope.launch {
                        if (requestHandles[uploading.id] === requestHandle) {
                            errorFile(uploading.id, callbackIdentity, message)
                            requestHandles.remove(uploading.id)
                        }
                    }
                },
                onInvalidated = {
                    cancelRegistry.cancel(uploading.id, requestToken)
                    if (requestHandles[uploading.id] === requestHandle) requestHandles.remove(uploading.id)
                },
            )
            requestHandles[uploading.id] = requestHandle
            val custom = latestCustomRequest.value
            if (custom != null) {
                try {
                    custom(
                        NativeUploadCustomRequestOptions(
                            file = uploading,
                            request = requestHandle,
                            action = action,
                            name = name,
                            method = method,
                            data = data,
                            headers = headers,
                            withCredentials = withCredentials,
                            responseType = responseType,
                            onProgress = { percent -> requestHandle.progress(NativeUploadTransferProgress(percent = percent)) },
                            onProgressDetail = requestHandle::progress,
                            onFinish = { requestHandle.finish() },
                            onError = { requestHandle.fail() },
                            onErrorMessage = requestHandle::fail,
                            registerCancel = { cancel ->
                                if (
                                    cancelRegistry.register(uploading.id, requestToken, cancel) ==
                                    NativeUploadCancelRegistry.RegistrationResult.DuplicateClosed
                                ) {
                                    scope.launch { markFileCanceled(uploading.id) }
                                }
                            },
                        ),
                    )
                } catch (error: Throwable) {
                    if (error is CancellationException) {
                        requestHandle.invalidate()
                        markFileCanceled(uploading.id)
                        throw error
                    }
                    requestHandle.fail(error.message)
                }
            } else {
                requestHandle.fail(locale.t("upload.requestMissing", fallback = "未配置上传请求"))
            }
        }
    }

    fun addFiles(rawFiles: List<NativeUploadPlatformFile>, fromDrop: Boolean = false) {
        if (resolvedDisabled) return
        scope.launch {
            activeFileAdditionBatches += 1
            try {
                val selected = nativeUploadExpandFiles(
                    rawFiles = rawFiles,
                    directory = directory,
                    allowDirectoryDrop = resolvedDirectoryDnd,
                    fromDrop = fromDrop,
                )
                    .let { expanded -> if (multiple || directory) expanded else expanded.take(1) }
                if (selected.isEmpty()) return@launch
                val batchId = nativeUploadNextId(prefix = "batch")
                val accepted = mutableListOf<NativeUploadFileInfo>()
                val rejected = mutableListOf<NativeUploadRejectedFile>()
                selected.forEach { item ->
                    val info = nativeUploadFileInfoFromSelection(item, batchId)
                    val current = currentList()
                    val duplicateIndex = current.indexOfFirst {
                        nativeUploadDuplicateKey(it) == nativeUploadDuplicateKey(info)
                    }
                    val reject = when {
                        !nativeUploadMatchAccept(item.file, accept) -> NativeUploadRejectedFile(
                            file = item.file,
                            reason = NativeUploadRejectReason.Accept,
                            message = locale.t("upload.rejectAccept", fallback = "文件类型不匹配"),
                        )
                        maxFileSize != null && info.size != null && info.size > maxFileSize -> NativeUploadRejectedFile(
                            file = item.file,
                            reason = NativeUploadRejectReason.MaxSize,
                            message = locale.t("upload.rejectMaxSize", fallback = "文件过大"),
                        )
                        duplicateIndex >= 0 && duplicatePolicy == NativeUploadDuplicatePolicy.Ignore -> NativeUploadRejectedFile(
                            file = item.file,
                            reason = NativeUploadRejectReason.Duplicate,
                            message = locale.t("upload.rejectDuplicate", fallback = "文件已存在"),
                        )
                        max != null && current.size >= max &&
                            !(duplicateIndex >= 0 && duplicatePolicy == NativeUploadDuplicatePolicy.Replace) ->
                            NativeUploadRejectedFile(
                                file = item.file,
                                reason = NativeUploadRejectReason.MaxCount,
                                message = locale.t("upload.rejectMaxCount", fallback = "文件数量超过限制"),
                            )
                        else -> null
                    }
                    if (reject != null) {
                        rejected += reject
                        return@forEach
                    }
                    val allowed = nativeUploadBeforeUploadAllowed(
                        file = info,
                        fileList = currentList(),
                        onBeforeUpload = latestOnBeforeUpload.value,
                    )
                    if (!allowed) {
                        rejected += NativeUploadRejectedFile(
                            file = item.file,
                            reason = NativeUploadRejectReason.BeforeUpload,
                            message = locale.t("upload.rejectBeforeUpload", fallback = "上传前校验未通过"),
                        )
                        return@forEach
                    }
                    val admittedCurrent = currentList()
                    val admittedDuplicateIndex = admittedCurrent.indexOfFirst {
                        nativeUploadDuplicateKey(it) == nativeUploadDuplicateKey(info)
                    }
                    val admissionReject = when {
                        admittedDuplicateIndex >= 0 && duplicatePolicy == NativeUploadDuplicatePolicy.Ignore ->
                            NativeUploadRejectReason.Duplicate
                        max != null && admittedCurrent.size >= max &&
                            !(admittedDuplicateIndex >= 0 && duplicatePolicy == NativeUploadDuplicatePolicy.Replace) ->
                            NativeUploadRejectReason.MaxCount
                        else -> null
                    }
                    if (admissionReject != null) {
                        rejected += NativeUploadRejectedFile(
                            file = item.file,
                            reason = admissionReject,
                            message = locale.t(
                                if (admissionReject == NativeUploadRejectReason.Duplicate) {
                                    "upload.rejectDuplicate"
                                } else {
                                    "upload.rejectMaxCount"
                                },
                                fallback = if (admissionReject == NativeUploadRejectReason.Duplicate) {
                                    "文件已存在"
                                } else {
                                    "文件数量超过限制"
                                },
                            ),
                        )
                        return@forEach
                    }
                    if (admittedDuplicateIndex >= 0 && duplicatePolicy == NativeUploadDuplicatePolicy.Replace) {
                        val replacedFile = admittedCurrent[admittedDuplicateIndex]
                        cancelRegistry.cancel(replacedFile.id)
                        val next = admittedCurrent.filterIndexed { index, _ -> index != admittedDuplicateIndex } + info
                        emitFileList(next, info)
                        accepted += info
                        return@forEach
                    }
                    val next = admittedCurrent + info
                    emitFileList(next, info)
                    accepted += info
                }
                if (rejected.isNotEmpty()) latestOnRejected.value?.invoke(rejected)
                if (defaultUpload && accepted.isNotEmpty()) {
                    accepted.forEach { submit(fileId = it.id) }
                }
            } finally {
                activeFileAdditionBatches -= 1
            }
        }
    }

    fun openFileDialog() {
        if (resolvedDisabled || maxReached) return
        val options = NativeUploadFileDialogOptions(
            title = locale.uploadFileDialogTitle,
            multiple = multiple || directory,
            directory = directory,
            accept = accept,
        )
        val customDialog = latestFileDialog.value
        if (customDialog != null) {
            customDialog(options)?.takeIf { it.isNotEmpty() }?.let { addFiles(it, fromDrop = false) }
        } else {
            scope.launch {
                val result = showNativeFileDialog(
                    NativeFileDialogOptions(
                        mode = when {
                            options.directory -> NativeFileDialogMode.SelectDirectory
                            options.multiple -> NativeFileDialogMode.OpenFiles
                            else -> NativeFileDialogMode.OpenFile
                        },
                        title = options.title,
                        filters = options.accept.orEmpty().split(',').mapNotNull { token ->
                            val value = token.trim()
                            if (value.isBlank()) null else if (value.startsWith('.')) {
                                NativeFileDialogFilter(extensions = listOf(value))
                            } else {
                                NativeFileDialogFilter(mimeTypes = listOf(value))
                            }
                        },
                    ),
                )
                if (result is NativeFileDialogResult.Selected) {
                    addFiles(result.files.map(NativeFileDialogFile::asUploadPlatformFile), fromDrop = false)
                }
            }
        }
    }

    fun showInternalImagePreview(target: NativeUploadFileInfo) {
        val targetSource = nativeUploadPreviewSource(target) ?: return
        val sources = currentList()
            .filter(::nativeUploadCanPreviewImage)
            .mapNotNull(::nativeUploadPreviewSource)
        previewImageSources = sources.ifEmpty { listOf(targetSource) }
        previewImageCurrent = previewImageSources.indexOf(targetSource).takeIf { it >= 0 } ?: 0
        previewImageVisible = true
    }

    fun clear() {
        cancelFile()
        val next = emptyList<NativeUploadFileInfo>()
        if (fileList == null) innerFileList = next
        latestOnUpdateFileList.value?.invoke(next)
    }

    DisposableEffect(controller, resolvedDisabled, mergedFileList) {
        controller?.clearAction = ::clear
        controller?.openAction = ::openFileDialog
        controller?.submitAction = ::submit
        controller?.cancelAction = ::cancelFile
        onDispose {
            controller?.clearAction = null
            controller?.openAction = null
            controller?.submitAction = null
            controller?.cancelAction = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            requestHandles.values.toList().forEach(NativeUploadRequestHandleImpl::invalidate)
            requestHandles.clear()
            cancelRegistry.cancelAllAndClose()
            nativeUploadDistinctByIdentity(trackedPlatformFiles)
                .forEach(::nativeUploadReleasePlatformFile)
            trackedPlatformFiles.clear()
        }
    }

    val triggerDisabled = resolvedDisabled || maxReached
    val customization = NativeUploadCustomization(
        style = style,
        dispatcher = dispatcher,
        hasCustomization = hasCustomization,
        hoveredParts = hoveredParts,
        disabled = resolvedDisabled,
        dragOver = dragOver,
        maxReached = maxReached,
        listType = listType,
    )
    val triggerPart = remember { NativeUploadPartScope(NativeUploadPart.Trigger) }
    val draggerPart = remember { NativeUploadPartScope(NativeUploadPart.Dragger) }
    val fileListPart = remember { NativeUploadPartScope(NativeUploadPart.FileList) }
    val openTrigger = {
        openFileDialog()
        if (hasCustomization) dispatcher.performClick(triggerPart) {}
    }
    val openDragger = {
        openFileDialog()
        if (hasCustomization) dispatcher.performClick(draggerPart) {}
    }
    val triggerContent: @Composable () -> Unit = {
        val triggerModifier = customization.modifier(triggerPart, disabledOverride = triggerDisabled)
        val draggerModifier = customization.modifier(draggerPart, disabledOverride = triggerDisabled)
        when {
            trigger != null -> NativeUploadTriggerContent(
                modifier = triggerModifier,
                disabled = triggerDisabled,
                formState = formState,
            ) {
                trigger(openTrigger)
            }
            dragger -> NativeUploadTriggerContent(
                modifier = triggerModifier,
                disabled = triggerDisabled,
                formState = formState,
            ) {
                NativeUploadDragger(
                    modifier = draggerModifier,
                    disabled = triggerDisabled,
                    onClick = openDragger,
                    onFilesDropped = { addFiles(it, fromDrop = true) },
                    onDragOverChange = { dragOver = it },
                ) {
                    if (draggerContent != null) {
                        draggerContent()
                    } else {
                        NativeUploadDefaultDraggerContent()
                    }
                }
            }
            listType == NativeUploadListType.ImageCard -> NativeUploadTriggerContent(
                modifier = triggerModifier,
                disabled = triggerDisabled,
                formState = formState,
            ) {
                NativeUploadImageCardTrigger(
                    modifier = draggerModifier,
                    disabled = triggerDisabled,
                    onClick = openDragger,
                    content = draggerContent,
                )
            }
            else -> NativeButton(
                text = triggerText ?: locale.uploadButtonText,
                modifier = triggerModifier,
                disabled = triggerDisabled,
                size = formState.size,
                onClick = openTrigger,
            )
        }
    }

    val rootState = nativeUploadPartState(
        scope = rootPart,
        disabled = resolvedDisabled,
        hovered = rootHovered,
        pressed = dispatcher.pressedPart == rootPart,
        dragOver = dragOver,
        maxReached = maxReached,
        listType = listType,
    )
    NativeComponentInspection(
        component = "NativeUpload",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "fileCount" to nativeInspectionNumber(mergedFileList.size),
            "listType" to nativeInspectionChoice(listType),
            "disabled" to nativeInspectionBoolean(resolvedDisabled),
            "maxReached" to nativeInspectionBoolean(maxReached),
            "dragOver" to nativeInspectionBoolean(dragOver),
        ),
    ) { inspectedModifier ->
    Column(
        modifier = inspectedModifier
            .then(if (abstract) Modifier else Modifier.fillMaxWidth())
            .alpha(if (resolvedDisabled) 0.5f else 1f)
            .nativeOnPointerEvent(PointerEventType.Enter) {
                rootHovered = true
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                rootHovered = false
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, scope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) {
                            dispatcher.performPointerClick(rootPart) {}
                        }
                } else Modifier,
            ),
        verticalArrangement = Arrangement.spacedBy(if (listType == NativeUploadListType.ImageCard) 0.dp else 8.dp),
    ) {
        if (showTrigger && listType != NativeUploadListType.ImageCard && !maxReached) {
            triggerContent()
        }
        if (showFileList) {
            if (listType == NativeUploadListType.ImageCard) {
                FlowRow(
                    modifier = customization.modifier(fileListPart).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    mergedFileList.forEachIndexed { index, file ->
                        NativeUploadFileCard(
                            file = file,
                            index = index,
                            disabled = resolvedDisabled,
                            showCancelButton = showCancelButton,
                            showRemoveButton = showRemoveButton,
                            showRetryButton = showRetryButton,
                            showDownloadButton = showDownloadButton,
                            showOpenFolderButton = showOpenFolderButton,
                            showPreviewButton = showPreviewButton,
                            renderIcon = renderIcon,
                            shouldUseThumbnailSource = latestShouldUseThumbnailSource.value,
                            createThumbnailSource = latestCreateThumbnailSource.value,
                            onRemove = { target ->
                                if (target.status == NativeUploadFileStatus.Uploading) {
                                    cancelFile(target.id)
                                    return@NativeUploadFileCard
                                }
                                val current = currentList()
                                val currentIndex = current.indexOfFirst { it.id == target.id }
                                if (currentIndex >= 0) {
                                    val allowed = latestOnRemove.value?.invoke(
                                        NativeUploadRemove(file = target, fileList = current, index = currentIndex),
                                    ) != false
                                    if (allowed) removeFileWithCancel(target)
                                }
                            },
                            onRetry = { target ->
                                val allowed = latestOnRetry.value?.invoke(NativeUploadRetry(target)) != false
                                if (allowed) submit(fileId = target.id, retry = true)
                            },
                            onDownload = { target ->
                                nativeUploadDownload(target, downloadMode, latestOnDownload.value, latestOnDownloadRequest.value)
                            },
                            onOpenContainingFolder = { target ->
                                nativeUploadOpenContainingFolder(target, latestOnOpenContainingFolder.value)
                            },
                            onPreview = { target ->
                                val externalPreview = latestOnPreview.value
                                if (externalPreview != null) {
                                    externalPreview(target)
                                } else {
                                    showInternalImagePreview(target)
                                }
                            },
                            customization = customization,
                        )
                    }
                    if (showTrigger && !maxReached) triggerContent()
                }
            } else {
                Column(modifier = customization.modifier(fileListPart).fillMaxWidth()) {
                    mergedFileList.forEachIndexed { index, file ->
                        NativeUploadFileRow(
                            file = file,
                            index = index,
                            listType = listType,
                            disabled = resolvedDisabled,
                            showCancelButton = showCancelButton,
                            showRemoveButton = showRemoveButton,
                            showRetryButton = showRetryButton,
                            showDownloadButton = showDownloadButton,
                            showOpenFolderButton = showOpenFolderButton,
                            renderIcon = renderIcon,
                            shouldUseThumbnailSource = latestShouldUseThumbnailSource.value,
                            createThumbnailSource = latestCreateThumbnailSource.value,
                            hasCustomPreview = latestOnPreview.value != null,
                            onRemove = { target ->
                                if (target.status == NativeUploadFileStatus.Uploading) {
                                    cancelFile(target.id)
                                    return@NativeUploadFileRow
                                }
                                val current = currentList()
                                val currentIndex = current.indexOfFirst { it.id == target.id }
                                if (currentIndex >= 0) {
                                    val allowed = latestOnRemove.value?.invoke(
                                        NativeUploadRemove(file = target, fileList = current, index = currentIndex),
                                    ) != false
                                    if (allowed) removeFileWithCancel(target)
                                }
                            },
                            onRetry = { target ->
                                val allowed = latestOnRetry.value?.invoke(NativeUploadRetry(target)) != false
                                if (allowed) submit(fileId = target.id, retry = true)
                            },
                            onDownload = { target ->
                                nativeUploadDownload(target, downloadMode, latestOnDownload.value, latestOnDownloadRequest.value)
                            },
                            onOpenContainingFolder = { target ->
                                nativeUploadOpenContainingFolder(target, latestOnOpenContainingFolder.value)
                            },
                            onPreview = { target -> latestOnPreview.value?.invoke(target) ?: nativeUploadOpen(target) },
                            customization = customization,
                        )
                    }
                }
            }
        }
    }
    }

    NativeImagePreview(
        srcList = previewImageSources,
        current = previewImageCurrent,
        show = previewImageVisible,
        onUpdateShow = { next ->
            previewImageVisible = next
            if (!next) previewImageSources = emptyList()
        },
        onUpdateCurrent = { next ->
            previewImageCurrent = next
        },
    )
}

@Composable
private fun NativeUploadTriggerContent(
    modifier: Modifier = Modifier,
    disabled: Boolean,
    formState: NativeFormFieldState,
    content: @Composable () -> Unit,
) {
    val triggerFormItemState = formState.formItemState?.copy(
        disabled = disabled,
        size = formState.size,
        inputStatus = formState.status,
    ) ?: NativeFormItemState(
        path = null,
        inputStatus = formState.status,
        validationStatus = null,
        feedback = null,
        disabled = disabled,
        requestValidation = {},
        clearValidation = {},
        size = formState.size,
    )
    CompositionLocalProvider(LocalNativeFormItemState provides triggerFormItemState) {
        Box(
            modifier = modifier
                .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                .then(
                    if (disabled) {
                        Modifier.pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            content()
        }
    }
}

@Composable
fun NativeUploadDragger(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    onClick: () -> Unit,
    onFilesDropped: (List<NativeUploadPlatformFile>) -> Unit = {},
    onDragOverChange: (Boolean) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.upload
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    var hovered by remember { mutableStateOf(false) }
    var dragOver by remember { mutableStateOf(false) }
    val latestFilesDropped = rememberUpdatedState(onFilesDropped)
    val latestDisabled = rememberUpdatedState(disabled)
    val latestDragOverChange = rememberUpdatedState(onDragOverChange)
    val dropTarget = remember {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) {
                if (!latestDisabled.value) {
                    dragOver = true
                    latestDragOverChange.value(true)
                }
            }

            override fun onExited(event: DragAndDropEvent) {
                dragOver = false
                latestDragOverChange.value(false)
            }

            override fun onEnded(event: DragAndDropEvent) {
                dragOver = false
                latestDragOverChange.value(false)
            }

            override fun onDrop(event: DragAndDropEvent): Boolean {
                dragOver = false
                latestDragOverChange.value(false)
                if (latestDisabled.value) return false
                val files = event.nativeUploadReadDroppedFiles()
                if (files.isEmpty()) return false
                latestFilesDropped.value(files)
                return true
            }
        }
    }
    val shouldAcceptDrop: (DragAndDropEvent) -> Boolean = remember {
        { event -> !latestDisabled.value && event.nativeUploadHasDroppedFiles() }
    }
    val borderColor by animateColorAsState(
        targetValue = if (!disabled && (hovered || dragOver)) tokens.draggerBorderHover else tokens.draggerBorder,
        animationSpec = tween(motion.durationMid, easing = NativeUploadEasing),
        label = "nativeUploadDraggerBorder",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .background(tokens.draggerBackground, RoundedCornerShape(metrics.radiusSmall))
            .nativeUploadDashedBorder(borderColor, metrics.radiusSmall)
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            .dragAndDropTarget(
                shouldStartDragAndDrop = shouldAcceptDrop,
                target = dropTarget,
            )
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                enabled = !disabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun NativeUploadDefaultDraggerContent() {
    val palette = NativeThemeDefaults.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NativeUploadLargeIcon(color = palette.textDisabled)
        Spacer(Modifier.height(12.dp))
        Text(
            text = NativeThemeDefaults.locale.t("upload.dragText", fallback = "点击或者拖动文件到该区域来上传"),
            color = palette.text,
            fontSize = 16.sp,
        )
        Text(
            text = NativeThemeDefaults.locale.t("upload.dragHint", fallback = "请不要上传敏感数据"),
            color = palette.textMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun NativeUploadFileRow(
    file: NativeUploadFileInfo,
    index: Int,
    listType: NativeUploadListType,
    disabled: Boolean,
    showCancelButton: Boolean,
    showRemoveButton: Boolean,
    showRetryButton: Boolean,
    showDownloadButton: Boolean,
    showOpenFolderButton: Boolean,
    renderIcon: (@Composable (NativeUploadFileInfo) -> Unit)?,
    shouldUseThumbnailSource: (NativeUploadFileInfo) -> Boolean,
    createThumbnailSource: (suspend (NativeUploadFileInfo) -> String?)?,
    hasCustomPreview: Boolean,
    onRemove: suspend (NativeUploadFileInfo) -> Unit,
    onRetry: suspend (NativeUploadFileInfo) -> Unit,
    onDownload: suspend (NativeUploadFileInfo) -> Unit,
    onOpenContainingFolder: suspend (NativeUploadFileInfo) -> Unit,
    onPreview: (NativeUploadFileInfo) -> Unit,
    customization: NativeUploadCustomization,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.upload
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    var hovered by remember { mutableStateOf(false) }
    val error = file.status == NativeUploadFileStatus.Error
    val nameClickable = !disabled && (hasCustomPreview || nativeUploadCanOpen(file))
    val hoverOverlayAlpha by animateFloatAsState(
        targetValue = if (hovered && !disabled) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeUploadEasing),
        label = "nativeUploadFileHover",
    )
    val actionAlpha by animateFloatAsState(
        targetValue = if (hovered) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeUploadEasing),
        label = "nativeUploadActionAlpha",
    )
    val fileScope = NativeUploadPartScope(NativeUploadPart.File, file.id)
    val nameScope = NativeUploadPartScope(NativeUploadPart.Name, file.id, NativeUploadAction.Preview)
    Column(
        modifier = customization.modifier(fileScope, file = file)
            .fillMaxWidth()
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            .drawBehind {
                if (hoverOverlayAlpha > 0f) {
                    val color = if (error) tokens.itemHoverError else tokens.itemHover
                    val radius = metrics.radiusSmall.toPx()
                    drawRoundRect(
                        color = color.copy(alpha = color.alpha * hoverOverlayAlpha),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                }
            }
            .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(if (listType == NativeUploadListType.Image) 32.dp else 20.dp), contentAlignment = Alignment.Center) {
                NativeUploadFileIcon(
                    file = file,
                    listType = listType,
                    renderIcon = renderIcon,
                    shouldUseThumbnailSource = shouldUseThumbnailSource,
                    createThumbnailSource = createThumbnailSource,
                )
            }
            Text(
                text = file.name,
                color = when {
                    error -> tokens.itemTextError
                    file.url != null && file.status == NativeUploadFileStatus.Finished -> tokens.itemTextSuccess
                    disabled -> palette.textDisabled
                    else -> tokens.itemText
                },
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .then(if (nameClickable) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
                    .then(customization.modifier(nameScope, file = file, disabledOverride = !nameClickable))
                    .clickable(
                        enabled = nameClickable,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (customization.hasCustomization) {
                                customization.dispatcher.performClick(nameScope) { onPreview(file) }
                            } else {
                                onPreview(file)
                            }
                        },
                    ),
            )
            NativeUploadActions(
                file = file,
                disabled = disabled,
                showCancelButton = showCancelButton,
                showRemoveButton = showRemoveButton,
                showRetryButton = showRetryButton,
                showDownloadButton = showDownloadButton,
                showOpenFolderButton = showOpenFolderButton,
                showPreviewButton = false,
                alpha = actionAlpha,
                interactive = hovered,
                onRemove = onRemove,
                onRetry = onRetry,
                onDownload = onDownload,
                onOpenContainingFolder = onOpenContainingFolder,
                onPreview = onPreview,
                customization = customization,
            )
        }
        if (error && !file.errorMessage.isNullOrBlank()) {
            Text(
                text = file.errorMessage,
                color = tokens.itemTextError,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    start = if (listType == NativeUploadListType.Image) 40.dp else 28.dp,
                    end = 8.dp,
                    top = 2.dp,
                ),
            )
        }
        AnimatedVisibility(visible = file.status in setOf(NativeUploadFileStatus.Uploading, NativeUploadFileStatus.Committing)) {
            NativeUploadProgress(
                percent = file.percentage ?: 0,
                error = false,
                modifier = Modifier.padding(top = if (listType == NativeUploadListType.Image) 2.dp else 6.dp),
                customization = customization,
                file = file,
            )
        }
    }
    if (index >= 0) {
        Spacer(Modifier.height(0.dp))
    }
}

@Composable
private fun NativeUploadFileCard(
    file: NativeUploadFileInfo,
    index: Int,
    disabled: Boolean,
    showCancelButton: Boolean,
    showRemoveButton: Boolean,
    showRetryButton: Boolean,
    showDownloadButton: Boolean,
    showOpenFolderButton: Boolean,
    showPreviewButton: Boolean,
    renderIcon: (@Composable (NativeUploadFileInfo) -> Unit)?,
    shouldUseThumbnailSource: (NativeUploadFileInfo) -> Boolean,
    createThumbnailSource: (suspend (NativeUploadFileInfo) -> String?)?,
    onRemove: suspend (NativeUploadFileInfo) -> Unit,
    onRetry: suspend (NativeUploadFileInfo) -> Unit,
    onDownload: suspend (NativeUploadFileInfo) -> Unit,
    onOpenContainingFolder: suspend (NativeUploadFileInfo) -> Unit,
    onPreview: (NativeUploadFileInfo) -> Unit,
    customization: NativeUploadCustomization,
) {
    val tokens = NativeThemeDefaults.semantic.upload
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    var hovered by remember { mutableStateOf(false) }
    val error = file.status == NativeUploadFileStatus.Error
    val previewable = nativeUploadCanPreviewImage(file)
    val previewButtonVisible = showPreviewButton && previewable
    val borderColor by animateColorAsState(
        targetValue = if (error) tokens.imageCardBorderError else tokens.imageCardBorder,
        animationSpec = tween(motion.durationMid, easing = NativeUploadEasing),
        label = "nativeUploadCardBorder",
    )
    val fileScope = NativeUploadPartScope(NativeUploadPart.File, file.id)
    Box(
        modifier = customization.modifier(fileScope, file = file)
            .size(96.dp)
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            .background(Color.Transparent, RoundedCornerShape(metrics.radiusSmall))
            .nativeUploadSolidBorder(borderColor, metrics.radiusSmall)
            .then(if (previewable && !disabled) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
            .clickable(
                enabled = previewable && !disabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (customization.hasCustomization) {
                        customization.dispatcher.performClick(fileScope) { onPreview(file) }
                    } else {
                        onPreview(file)
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.fillMaxSize().alpha(if (hovered) 0.18f else 1f), contentAlignment = Alignment.Center) {
            NativeUploadFileIcon(
                file = file,
                listType = NativeUploadListType.ImageCard,
                renderIcon = renderIcon,
                shouldUseThumbnailSource = shouldUseThumbnailSource,
                createThumbnailSource = createThumbnailSource,
            )
        }
        if (hovered) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (NativeThemeDefaults.palette.isDark) 0.28f else 0.10f)),
            )
        }
        NativeUploadActions(
            file = file,
            disabled = disabled,
            showCancelButton = showCancelButton,
            showRemoveButton = showRemoveButton,
            showRetryButton = showRetryButton,
            showDownloadButton = showDownloadButton,
            showOpenFolderButton = showOpenFolderButton,
            showPreviewButton = previewButtonVisible,
            alpha = if (hovered) 1f else 0f,
            interactive = hovered,
            onRemove = onRemove,
            onRetry = onRetry,
            onDownload = onDownload,
            onOpenContainingFolder = onOpenContainingFolder,
            onPreview = onPreview,
            customization = customization,
        )
        AnimatedVisibility(
            visible = file.status in setOf(NativeUploadFileStatus.Uploading, NativeUploadFileStatus.Committing),
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            NativeUploadProgress(
                percent = file.percentage ?: 0,
                error = false,
                customization = customization,
                file = file,
            )
        }
    }
    if (index < 0) Unit
}

@Composable
private fun NativeUploadActions(
    file: NativeUploadFileInfo,
    disabled: Boolean,
    showCancelButton: Boolean,
    showRemoveButton: Boolean,
    showRetryButton: Boolean,
    showDownloadButton: Boolean,
    showOpenFolderButton: Boolean,
    showPreviewButton: Boolean,
    alpha: Float,
    interactive: Boolean,
    onRemove: suspend (NativeUploadFileInfo) -> Unit,
    onRetry: suspend (NativeUploadFileInfo) -> Unit,
    onDownload: suspend (NativeUploadFileInfo) -> Unit,
    onOpenContainingFolder: suspend (NativeUploadFileInfo) -> Unit,
    onPreview: (NativeUploadFileInfo) -> Unit,
    customization: NativeUploadCustomization,
) {
    Row(
        modifier = Modifier.alpha(alpha),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showPreviewButton && file.status == NativeUploadFileStatus.Finished) {
            NativeUploadActionButton(
                icon = NativeUploadIconKind.Eye,
                disabled = disabled || !interactive,
                action = NativeUploadAction.Preview,
                file = file,
                customization = customization,
                onClick = { onPreview(file) },
            )
        }
        if (!disabled && showCancelButton && file.status in setOf(NativeUploadFileStatus.Pending, NativeUploadFileStatus.Uploading, NativeUploadFileStatus.Error)) {
            val icon = if (file.status == NativeUploadFileStatus.Uploading) NativeUploadIconKind.Cancel else NativeUploadIconKind.Trash
            NativeUploadActionButton(
                icon = icon,
                disabled = !interactive,
                action = if (file.status == NativeUploadFileStatus.Uploading) {
                    NativeUploadAction.Cancel
                } else {
                    NativeUploadAction.Remove
                },
                file = file,
                customization = customization,
                onClick = { onRemove(file) },
            )
        }
        if (!disabled && showRemoveButton && file.status == NativeUploadFileStatus.Finished) {
            NativeUploadActionButton(NativeUploadIconKind.Trash, !interactive, NativeUploadAction.Remove, file, customization) {
                onRemove(file)
            }
        }
        if (!disabled && showRetryButton && file.status == NativeUploadFileStatus.Error) {
            NativeUploadActionButton(NativeUploadIconKind.Retry, !interactive, NativeUploadAction.Retry, file, customization) {
                onRetry(file)
            }
        }
        if (showDownloadButton && file.status == NativeUploadFileStatus.Finished) {
            NativeUploadActionButton(NativeUploadIconKind.Download, disabled || !interactive, NativeUploadAction.Download, file, customization) {
                onDownload(file)
            }
        }
        if (showOpenFolderButton && file.status == NativeUploadFileStatus.Finished) {
            NativeUploadActionButton(NativeUploadIconKind.Folder, disabled || !interactive, NativeUploadAction.OpenFolder, file, customization) {
                onOpenContainingFolder(file)
            }
        }
    }
}

@Composable
private fun NativeUploadActionButton(
    icon: NativeUploadIconKind,
    disabled: Boolean,
    action: NativeUploadAction,
    file: NativeUploadFileInfo,
    customization: NativeUploadCustomization,
    onClick: suspend () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val coroutineScope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hovered && !disabled) 1f else 0f,
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeUploadEasing),
        label = "nativeUploadActionHover",
    )
    val hoverColor = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)
    val actionScope = NativeUploadPartScope(NativeUploadPart.Action, file.id, action)
    Box(
        modifier = customization.modifier(actionScope, file = file, disabledOverride = disabled)
            .size(24.dp)
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            .drawBehind {
                if (hoverAlpha > 0f) {
                    val radius = metrics.radiusSmall.toPx()
                    drawRoundRect(
                        color = hoverColor.copy(alpha = hoverColor.alpha * hoverAlpha),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                }
            }
            .then(if (!disabled) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
            .clickable(
                enabled = !disabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (customization.hasCustomization) {
                        customization.dispatcher.performSuspendingClick(actionScope, coroutineScope, onClick)
                    } else {
                        coroutineScope.launch { onClick() }
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        NativeIconSwitchTransition(targetState = icon, label = "nativeUploadActionIcon") {
            NativeUploadSmallIcon(it, if (disabled) palette.textDisabled else palette.textMuted)
        }
    }
}

@Composable
private fun NativeUploadImageCardTrigger(
    modifier: Modifier = Modifier,
    disabled: Boolean,
    onClick: () -> Unit,
    content: (@Composable () -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.upload
    val metrics = NativeThemeDefaults.metrics
    var hovered by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (hovered && !disabled) tokens.draggerBorderHover else tokens.imageCardBorder,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeUploadEasing),
        label = "nativeUploadCardTriggerBorder",
    )
    Box(
        modifier = modifier
            .size(96.dp)
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            .background(tokens.draggerBackground, RoundedCornerShape(metrics.radiusSmall))
            .nativeUploadDashedBorder(borderColor, metrics.radiusSmall)
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                enabled = !disabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content?.invoke() ?: NativeUploadSmallIcon(NativeUploadIconKind.Plus, palette.textMuted, 24.dp)
    }
}

@Composable
private fun NativeUploadProgress(
    percent: Int,
    error: Boolean,
    modifier: Modifier = Modifier,
    customization: NativeUploadCustomization,
    file: NativeUploadFileInfo,
) {
    val palette = NativeThemeDefaults.palette
    val progress = percent.coerceIn(0, 100) / 100f
    Box(
        modifier = modifier
            .then(customization.modifier(NativeUploadPartScope(NativeUploadPart.Progress, file.id), file = file))
            .fillMaxWidth()
            .height(2.dp)
            .background(if (palette.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f), RoundedCornerShape(1.dp)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(2.dp)
                .background(if (error) palette.error else palette.primary, RoundedCornerShape(1.dp)),
        )
    }
}

@Composable
private fun NativeUploadFileIcon(
    file: NativeUploadFileInfo,
    listType: NativeUploadListType,
    renderIcon: (@Composable (NativeUploadFileInfo) -> Unit)?,
    shouldUseThumbnailSource: (NativeUploadFileInfo) -> Boolean,
    createThumbnailSource: (suspend (NativeUploadFileInfo) -> String?)?,
) {
    val tokens = NativeThemeDefaults.semantic.upload
    val canUseThumbnail = listType != NativeUploadListType.Text && shouldUseThumbnailSource(file)
    val explicitThumbnailSource = file.thumbnailUrl?.takeIf { it.isNotBlank() }
    val defaultThumbnailSource = if (canUseThumbnail) nativeUploadThumbnailSource(file) else null
    var thumbnailSource by remember(file.id, file.thumbnailUrl, file.url, file.file, file.type, canUseThumbnail, createThumbnailSource) {
        mutableStateOf(if (explicitThumbnailSource != null || createThumbnailSource == null) defaultThumbnailSource else null)
    }
    LaunchedEffect(file.id, file.thumbnailUrl, file.url, file.file, file.type, canUseThumbnail, createThumbnailSource) {
        thumbnailSource = when {
            !canUseThumbnail -> null
            explicitThumbnailSource != null -> explicitThumbnailSource
            else -> createThumbnailSource?.invoke(file) ?: defaultThumbnailSource
        }
    }
    val resolvedThumbnailSource = thumbnailSource
    if (resolvedThumbnailSource != null) {
        NativeImage(
            src = resolvedThumbnailSource,
            alt = file.name,
            previewDisabled = true,
            objectFit = NativeImageObjectFit.Cover,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(if (listType == NativeUploadListType.ImageCard) NativeThemeDefaults.metrics.radiusSmall else 2.dp)),
        )
        return
    }
    if (renderIcon != null) {
        renderIcon(file)
        return
    }
    val color = when {
        file.status == NativeUploadFileStatus.Error -> tokens.itemTextError
        nativeUploadIsImage(file) -> tokens.itemTextSuccess
        else -> tokens.itemIcon
    }
    val icon = when {
        nativeUploadIsImage(file) -> NativeUploadIconKind.Image
        listType == NativeUploadListType.Text -> NativeUploadIconKind.Attach
        else -> NativeUploadIconKind.Document
    }
    NativeUploadSmallIcon(icon, color, if (listType == NativeUploadListType.ImageCard) 36.dp else 18.dp)
}

@Composable
private fun NativeUploadSmallIcon(
    kind: NativeUploadIconKind,
    color: Color,
    size: Dp = 18.dp,
) {
    val painter = rememberNativeResourcePainter(kind.iconResourcePath()) ?: return
    Image(
        painter = painter,
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = Modifier.size(size),
    )
}

@Composable
private fun NativeUploadLargeIcon(color: Color) {
    Canvas(modifier = Modifier.size(48.dp)) {
        val stroke = 3f
        drawRoundRect(color, Offset(size.width * 0.18f, size.height * 0.30f), Size(size.width * 0.64f, size.height * 0.46f), CornerRadius(6f), style = Stroke(width = stroke))
        drawLine(color, Offset(size.width * 0.32f, size.height * 0.30f), Offset(size.width * 0.40f, size.height * 0.20f), stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.40f, size.height * 0.20f), Offset(size.width * 0.62f, size.height * 0.20f), stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.62f, size.height * 0.20f), Offset(size.width * 0.70f, size.height * 0.30f), stroke, cap = StrokeCap.Round)
    }
}

private enum class NativeUploadIconKind {
    Attach,
    Document,
    Image,
    Trash,
    Cancel,
    Retry,
    Download,
    Folder,
    Eye,
    Plus,
}

private fun NativeUploadIconKind.iconResourcePath(): String {
    return when (this) {
        NativeUploadIconKind.Attach -> "drawable/upload_attach.svg"
        NativeUploadIconKind.Document -> "drawable/upload_document.svg"
        NativeUploadIconKind.Image -> "drawable/upload_image.svg"
        NativeUploadIconKind.Trash -> "drawable/upload_trash.svg"
        NativeUploadIconKind.Cancel -> "drawable/upload_cancel.svg"
        NativeUploadIconKind.Retry -> "drawable/upload_retry.svg"
        NativeUploadIconKind.Download -> "drawable/upload_download.svg"
        NativeUploadIconKind.Folder -> "drawable/upload_folder.svg"
        NativeUploadIconKind.Eye -> "drawable/upload_eye.svg"
        NativeUploadIconKind.Plus -> "drawable/upload_add.svg"
    }
}

private fun Modifier.nativeUploadDashedBorder(color: Color, radius: Dp): Modifier {
    return drawWithContent {
        drawContent()
        val strokeWidth = 1.dp.toPx()
        val inset = strokeWidth / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = Size(size.width - strokeWidth, size.height - strokeWidth),
            cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
            style = Stroke(width = strokeWidth, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
        )
    }
}

private fun Modifier.nativeUploadSolidBorder(color: Color, radius: Dp): Modifier {
    return drawWithContent {
        drawContent()
        val strokeWidth = 1.dp.toPx()
        val inset = strokeWidth / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = Size(size.width - strokeWidth, size.height - strokeWidth),
            cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
            style = Stroke(width = strokeWidth),
        )
    }
}

internal data class NativeUploadSelectedFile(
    val file: NativeUploadPlatformFile,
    val fullPath: String,
)

private fun nativeUploadNextId(prefix: String = "upload"): String {
    NativeUploadIdCounter += 1
    return "$prefix-$NativeUploadIdCounter"
}

private fun nativeUploadSettleFile(file: NativeUploadFileInfo): NativeUploadFileInfo {
    return file.copy(
        percentage = when (file.status) {
            NativeUploadFileStatus.Uploading,
            NativeUploadFileStatus.Committing,
            -> file.percentage ?: 0
            NativeUploadFileStatus.Finished -> file.percentage ?: 100
            else -> file.percentage
        },
        type = file.type ?: file.file?.let(::nativeUploadPlatformContentType),
        fullPath = file.fullPath ?: file.file?.let(::nativeUploadPlatformFullPath),
        size = file.size ?: file.file?.let(::nativeUploadPlatformSize),
        lastModified = file.lastModified ?: file.file?.let(::nativeUploadPlatformLastModified),
    )
}

private fun nativeUploadFileInfoFromSelection(
    selected: NativeUploadSelectedFile,
    batchId: String,
): NativeUploadFileInfo {
    return NativeUploadFileInfo(
        id = nativeUploadNextId(),
        name = nativeUploadPlatformName(selected.file),
        batchId = batchId,
        file = selected.file,
        fullPath = selected.fullPath,
        size = nativeUploadPlatformSize(selected.file),
        lastModified = nativeUploadPlatformLastModified(selected.file),
        type = nativeUploadPlatformContentType(selected.file),
        percentage = 0,
    )
}

private fun nativeUploadDuplicateKey(file: NativeUploadFileInfo): String {
    return file.file?.let(::nativeUploadPlatformStableKey)
        ?: file.fullPath
        ?: file.name
}

internal suspend fun nativeUploadBeforeUploadAllowed(
    file: NativeUploadFileInfo,
    fileList: List<NativeUploadFileInfo>,
    onBeforeUpload: (suspend (NativeUploadBeforeUpload) -> Boolean?)?,
): Boolean {
    return try {
        onBeforeUpload?.invoke(NativeUploadBeforeUpload(file = file, fileList = fileList)) != false
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Throwable) {
        false
    }
}

internal fun <T : Any> nativeUploadRemovedByIdentity(
    previous: List<T>,
    current: List<T>,
): List<T> = nativeUploadDistinctByIdentity(previous).filter { candidate ->
    current.none { it === candidate }
}

internal fun <T : Any> nativeUploadAddedByIdentity(
    previous: List<T>,
    current: List<T>,
): List<T> = nativeUploadRemovedByIdentity(current, previous)

internal fun <T : Any> nativeUploadDistinctByIdentity(values: List<T>): List<T> = buildList {
    values.forEach { candidate ->
        if (none { it === candidate }) add(candidate)
    }
}

internal fun nativeUploadShouldClearOperationFileList(
    controlled: Boolean,
    activeFileAdditionBatches: Int,
): Boolean = controlled && activeFileAdditionBatches == 0

internal fun nativeUploadAcceptExtensions(accept: String?): List<String> {
    if (accept.isNullOrBlank()) return emptyList()
    return accept.split(',')
        .map { it.trim() }
        .filter { it.startsWith(".") && it.length > 1 }
        .map { it.removePrefix(".") }
}

private fun nativeUploadAcceptDescription(accept: String?): String {
    if (accept.isNullOrBlank()) return "All Files"
    val rules = accept.split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val extensions = rules
        .filter { it.startsWith(".") }
        .joinToString(", ") { "*$it" }
    return when {
        extensions.isNotBlank() -> extensions
        rules.isNotEmpty() -> rules.joinToString(", ")
        else -> "Accepted Files"
    }
}

internal fun nativeUploadMatchAccept(file: NativeUploadPlatformFile, accept: String?): Boolean {
    if (accept.isNullOrBlank()) return true
    val type = nativeUploadPlatformContentType(file).orEmpty()
    val name = nativeUploadPlatformName(file).lowercase()
    return accept.split(',').map { it.trim().lowercase() }.any { rule ->
        when {
            rule.isBlank() -> false
            rule.startsWith(".") -> name.endsWith(rule)
            "/" in rule -> {
                val acceptParts = rule.split('/', limit = 2)
                val typeParts = type.split('/', limit = 2)
                acceptParts.size == 2 &&
                    typeParts.size == 2 &&
                    (acceptParts[0] == "*" || acceptParts[0] == typeParts[0]) &&
                    (acceptParts[1] == "*" || acceptParts[1] == typeParts[1])
            }
            else -> true
        }
    }
}

private fun nativeUploadIsImage(file: NativeUploadFileInfo): Boolean {
    return file.type?.startsWith("image/") == true ||
        file.name.lowercase().let { it.endsWith(".png") || it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".gif") || it.endsWith(".webp") || it.endsWith(".bmp") }
}

private fun nativeUploadThumbnailSource(file: NativeUploadFileInfo): String? {
    if (!nativeUploadIsImage(file)) return null
    return listOfNotNull(
        file.thumbnailUrl,
        file.file?.let(::nativeUploadPlatformPreviewSource),
        file.url,
    )
        .firstOrNull { it.isNotBlank() }
}

private fun nativeUploadPreviewSource(file: NativeUploadFileInfo): String? {
    if (!nativeUploadIsImage(file)) return null
    return listOfNotNull(
        file.file?.let(::nativeUploadPlatformPreviewSource),
        file.url,
        file.thumbnailUrl,
    )
        .firstOrNull { it.isNotBlank() }
}

private fun nativeUploadCanPreviewImage(file: NativeUploadFileInfo): Boolean {
    return file.status == NativeUploadFileStatus.Finished &&
        nativeUploadPreviewSource(file) != null
}

private fun nativeUploadCanOpen(file: NativeUploadFileInfo): Boolean {
    return nativeUploadPlatformCanOpen(file)
}

private suspend fun nativeUploadDownload(
    file: NativeUploadFileInfo,
    mode: NativeUploadDownloadMode,
    onDownload: (suspend (NativeUploadFileInfo) -> Boolean?)?,
    onDownloadRequest: (suspend (NativeUploadDownloadRequest) -> Boolean?)?,
) {
    val request = NativeUploadDownloadRequest(
        file = file,
        suggestedFileName = file.name,
        chooseSaveFile = { suggested -> nativeUploadChooseSaveFile(suggested) },
        saveLocalFileAs = { target -> nativeUploadSaveLocalFileAs(file, target) },
        openFile = { nativeUploadOpen(file) },
        openContainingFolder = { nativeUploadOpenContainingFolderDefault(file) },
    )
    val allowed = onDownload?.invoke(file) != false
    if (!allowed) return
    val requestAllowed = onDownloadRequest?.invoke(request) != false
    if (!requestAllowed) return
    when (mode) {
        NativeUploadDownloadMode.Open -> nativeUploadOpen(file)
        NativeUploadDownloadMode.SaveAs -> nativeUploadSaveLocalFileAs(file, nativeUploadChooseSaveFile(file.name))
    }
}

private fun nativeUploadOpen(file: NativeUploadFileInfo) {
    nativeUploadPlatformOpen(file)
}

private suspend fun nativeUploadOpenContainingFolder(
    file: NativeUploadFileInfo,
    onOpenContainingFolder: (suspend (NativeUploadFileInfo) -> Boolean?)? = null,
) {
    val allowed = onOpenContainingFolder?.invoke(file) != false
    if (allowed) nativeUploadOpenContainingFolderDefault(file)
}

private fun nativeUploadOpenContainingFolderDefault(file: NativeUploadFileInfo) {
    nativeUploadPlatformOpenContainingFolder(file)
}
