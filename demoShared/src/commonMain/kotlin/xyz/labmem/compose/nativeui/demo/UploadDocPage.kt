package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.min

private const val DemoKtorUploadUrl = "https://httpbin.org/post"
private const val DemoKtorDownloadUrl = "https://httpbin.org/bytes/4096"

@Composable
fun UploadPageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
    notificationHostState: NativeNotificationHostState? = null,
) {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "上传 Upload",
                subtitle = "如果不在意延迟，我更想用卡车和硬盘。",
            )
        }

        item {
            DocSection(title = "组件示例") {
                DocCardGrid {
                    listOf(
                        uploadCard("基础用法", "", basicUploadCode()) {
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeUpload(
                                action = "mock://upload",
                                headers = mapOf("naive-info" to "hello!"),
                                data = mapOf("naive-data" to "cool! naive!"),
                                customRequest = request,
                            )
                        },
                        uploadCard(
                            "拖拽上传",
                            "你可以把 `directoryDnd` 设为 `true` 来允许拖拽上传文件夹。",
                            dragUploadCode(),
                        ) {
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeUpload(
                                multiple = true,
                                directoryDnd = true,
                                max = 5,
                                dragger = true,
                                customRequest = request,
                                draggerContent = { UploadDraggerDemoContent() },
                            )
                        },
                        uploadCard(
                            "非受控手动提交",
                            "你可以使用 submit 方法来进行非受控状态下的手动提交。当然你也可以在受控模式下完全控制提交行为。",
                            submitManuallyUploadCode(),
                        ) {
                            val controller = rememberNativeUploadController()
                            val request = rememberDemoUploadRequest(onPushMessage)
                            var fileListLength by remember { mutableStateOf(0) }
                            NativeButton(
                                text = demoText("上传文件"),
                                disabled = fileListLength == 0,
                                modifier = Modifier.padding(bottom = 12.dp),
                                onClick = { controller.submit() },
                            )
                            NativeUpload(
                                controller = controller,
                                defaultUpload = false,
                                multiple = true,
                                customRequest = request,
                                triggerText = demoText("选择文件"),
                                onChange = { fileListLength = it.fileList.size },
                            )
                        },
                        uploadCard(
                            "受控的文件列表",
                            "下面的例子纯属玩笑。",
                            controlledUploadCode(),
                        ) {
                            var files by remember { mutableStateOf(controlledUploadFiles()) }
                            NativeUpload(
                                fileList = files,
                                onUpdateFileList = {
                                    files = it
                                    pushUploadMessage(onPushMessage, NativeMessageType.Info, "是的，file-list 的值变了")
                                },
                                onRemove = { data -> handleControlledUploadRemove(data, onPushMessage) },
                            )
                        },
                        uploadCard(
                            "上传完成的回调",
                            "你可以在回调中修改文件的属性。",
                            onFinishUploadCode(),
                        ) {
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeUpload(
                                customRequest = request,
                                onFinish = { data -> handleUploadFinish(data, onPushMessage) },
                            )
                        },
                        uploadCard(
                            "下载文件",
                            "通过 `showDownloadButton` 显示下载按钮；`onDownloadRequest` 可接管保存、进度和打开动作，各平台按 bridge 能力执行。",
                            downloadUploadCode(),
                        ) {
                            val downloadRequest = rememberDemoDownloadRequest(onPushMessage, notificationHostState)
                            NativeUpload(
                                defaultFileList = remember { downloadUploadFiles() },
                                listType = NativeUploadListType.Image,
                                showDownloadButton = true,
                                downloadMode = NativeUploadDownloadMode.SaveAs,
                                onDownloadRequest = downloadRequest,
                            )
                        },
                        uploadCard("默认文件列表", "", defaultFilesUploadCode()) {
                            NativeUpload(defaultFileList = remember { defaultUploadFiles() })
                        },
                        uploadCard(
                            "限制上传文件",
                            "使用 `beforeUpload` 限制上传。",
                            beforeUploadCode(),
                        ) {
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeUpload(
                                accept = ".png,image/png",
                                triggerText = demoText("上传 PNG 文件"),
                                customRequest = request,
                                onBeforeUpload = { data -> beforePngUpload(data, onPushMessage) },
                                onRejected = { rejected -> pushUploadRejectedMessage(onPushMessage, rejected) },
                            )
                        },
                        uploadCard(
                            "文件校验",
                            "可以在组件层限制大小、数量和重复文件，并通过 `onRejected` 收集未进入列表的文件。",
                            fileValidationUploadCode(),
                        ) {
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeUpload(
                                multiple = true,
                                max = 3,
                                maxFileSize = 1024 * 1024,
                                duplicatePolicy = NativeUploadDuplicatePolicy.Ignore,
                                customRequest = request,
                                onRejected = { rejected -> pushUploadRejectedMessage(onPushMessage, rejected) },
                            )
                        },
                        uploadCard(
                            "平台文件选择",
                            "fileDialog 为 null 时组件复用 NativeFileDialog；只有宿主提供同步兼容选择器时才需要传入 fileDialog。",
                            fileDialogUploadCode(),
                        ) {
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeUpload(
                                multiple = true,
                                accept = ".png,image/png",
                                triggerText = demoText("选择 PNG 文件"),
                                customRequest = request,
                                onRejected = { rejected -> pushUploadRejectedMessage(onPushMessage, rejected) },
                            )
                        },
                        uploadCard(
                            NativeThemeDefaults.locale.demoMessage(
                                key = "demo.pages.upload.fileDialog.cardTitle",
                                fallback = "独立文件对话框",
                            ),
                            NativeThemeDefaults.locale.demoMessage(
                                key = "demo.pages.upload.fileDialog.cardDescription",
                                fallback = "showNativeFileDialog 可独立于 Upload 打开文件、保存路径或目录，并返回明确的选择、取消和错误结果。",
                            ),
                            nativeFileDialogCode(),
                        ) {
                            val scope = rememberCoroutineScope()
                            var resultText by remember { mutableStateOf("") }
                            val cancelledText = NativeThemeDefaults.locale.demoMessage(
                                key = "demo.pages.upload.fileDialog.cancelled",
                                fallback = "已取消",
                            )
                            NativeButton(
                                text = NativeThemeDefaults.locale.demoMessage(
                                    key = "demo.pages.upload.fileDialog.openFiles",
                                    fallback = "选择多个文件",
                                ),
                                onClick = {
                                    scope.launch {
                                        resultText = when (
                                            val result = showNativeFileDialog(
                                                NativeFileDialogOptions(
                                                    mode = NativeFileDialogMode.OpenFiles,
                                                    title = "NativeUI",
                                                    filters = listOf(
                                                        NativeFileDialogFilter(
                                                            name = "Images",
                                                            extensions = listOf(".png", ".jpg", ".jpeg"),
                                                            mimeTypes = listOf("image/*"),
                                                        ),
                                                    ),
                                                ),
                                            )
                                        ) {
                                            is NativeFileDialogResult.Selected -> result.files.joinToString { it.name }
                                            NativeFileDialogResult.Cancelled -> cancelledText
                                            is NativeFileDialogResult.Error -> result.error.message
                                        }
                                    }
                                },
                            )
                            if (resultText.isNotBlank()) {
                                Text(
                                    text = resultText,
                                    color = NativeThemeDefaults.palette.textMuted,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }
                        },
                        uploadCard(
                            NativeThemeDefaults.locale.demoMessage(
                                key = "demo.pages.upload.requestState.cardTitle",
                                fallback = "请求句柄与取消状态",
                            ),
                            NativeThemeDefaults.locale.demoMessage(
                                key = "demo.pages.upload.requestState.cardDescription",
                                fallback = "不选择本机文件也可以验证 Accepted、Rejected、Committing、重试新 token 和旧回调失效。",
                            ),
                            requestStateUploadCode(),
                        ) {
                            RequestStateUploadDemo()
                        },
                        uploadCard(
                            "缩略图文件列表",
                            "你可以使用 `createThumbnailSource` 自定义文件的缩略图。",
                            imageStyleUploadCode(),
                        ) {
                            val thumbnailSource = rememberDemoThumbnailSource(onPushMessage)
                            NativeUpload(
                                defaultFileList = remember { imageStyleUploadFiles() },
                                listType = NativeUploadListType.Image,
                                createThumbnailSource = thumbnailSource,
                            )
                        },
                        uploadCard(
                            "照片墙",
                            "照片墙中的预览可以使用 `onPreview` 自定义展示上传文件的方法。",
                            imageCardUploadCode(),
                        ) {
                            NativeUpload(
                                defaultFileList = remember { imageCardUploadFiles() },
                                listType = NativeUploadListType.ImageCard,
                                draggerContent = { Text(demoText("点击上传"), color = NativeThemeDefaults.palette.textMuted) },
                            )
                            UploadDivider()
                            var preview by remember { mutableStateOf<String?>(null) }
                            NativeUpload(
                                defaultFileList = remember { previewImageCardUploadFiles() },
                                listType = NativeUploadListType.ImageCard,
                                onPreview = { file -> preview = uploadDemoImageSource(file) },
                            )
                            NativeImagePreview(
                                src = preview,
                                show = preview != null,
                                onUpdateShow = { next ->
                                    if (!next) preview = null
                                },
                            )
                        },
                        uploadCard(
                            "自定义上传",
                            "使用 `customRequest` 属性来自定义上传请求。",
                            customRequestUploadCode(),
                        ) {
                            val request = rememberDemoUploadRequest(
                                onPushMessage = onPushMessage,
                                onFinishMessage = "customRequest 完成：{name}",
                            )
                            NativeUpload(
                                action = "mock://custom-upload",
                                headers = mapOf("naive-info" to "hello!"),
                                data = mapOf("naive-data" to "cool! naive!"),
                                customRequest = request,
                            )
                        },
                        uploadCard(
                            "Ktor 上传与下载",
                            "组件只暴露状态、进度和回调；示例使用跨端模拟请求，业务可在 customRequest 中接入 Ktor。",
                            ktorUploadDownloadCode(),
                        ) {
                            val uploadRequest = rememberDemoUploadRequest(
                                onPushMessage = onPushMessage,
                                onFinishMessage = "跨端请求完成：{name}",
                            )
                            val downloadRequest = rememberDemoDownloadRequest(onPushMessage, notificationHostState)
                            NativeUpload(
                                action = DemoKtorUploadUrl,
                                multiple = true,
                                customRequest = uploadRequest,
                            )
                            UploadDivider()
                            NativeUpload(
                                defaultFileList = remember { ktorDownloadFiles() },
                                showDownloadButton = true,
                                showOpenFolderButton = true,
                                downloadMode = NativeUploadDownloadMode.SaveAs,
                                onDownloadRequest = downloadRequest,
                            )
                        },
                        uploadCard(
                            "分片上传与断点续传",
                            "`NativeUpload` 不内置具体分片协议；业务层可以在 `customRequest` 中记录断点、上报进度、注册取消并在重试时续传。",
                            chunkUploadCode(),
                        ) {
                            val request = rememberChunkUploadRequest(onPushMessage)
                            NativeUpload(
                                multiple = true,
                                action = "mock://chunk-upload",
                                customRequest = request,
                            )
                        },
                        uploadCard(
                            "自定义下载",
                            "通过 `onDownloadRequest` 可以接管平台下载逻辑，返回 false 可阻止后续默认动作。",
                            customDownloadUploadCode(),
                        ) {
                            val downloadRequest = rememberDemoDownloadRequest(onPushMessage, notificationHostState)
                            NativeUpload(
                                defaultFileList = remember { customDownloadUploadFiles() },
                                listType = NativeUploadListType.Image,
                                showDownloadButton = true,
                                downloadMode = NativeUploadDownloadMode.SaveAs,
                                onDownloadRequest = downloadRequest,
                            )
                        },
                        uploadCard(
                            "拆分触发器和列表",
                            "`NativeUpload` 可以通过受控 fileList 拆分触发器和文件列表。",
                            abstractUploadCode(),
                        ) {
                            var files by remember { mutableStateOf(abstractUploadFiles()) }
                            val request = rememberDemoUploadRequest(onPushMessage)
                            NativeButtonGroup(size = NativeSize.Small) {
                                NativeButton(text = demoText("点我没用"), onClick = {})
                                NativeUpload(
                                    abstract = true,
                                    fileList = files,
                                    onUpdateFileList = { files = it },
                                    showFileList = false,
                                    customRequest = request,
                                    trigger = { open ->
                                        NativeButton(text = demoText("上传"), onClick = open)
                                    },
                                )
                            }
                            NativeCard(
                                title = demoText("文件列表"),
                                size = NativeCardSize.Small,
                                modifier = Modifier.padding(top = 12.dp),
                            ) {
                                NativeUpload(
                                    fileList = files,
                                    onUpdateFileList = { files = it },
                                    showTrigger = false,
                                )
                            }
                        },
                    )
                }
            }
        }

        item {
            DocApiSection(
                title = "Upload API",
                rows = uploadApiRows(),
                eventRows = uploadEventRows(),
            )
        }

        item {
            DocApiSection(
                title = "Upload Types / Controller API",
                rows = uploadTypeRows(),
            )
        }
    }
}

private fun uploadCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(title = title, description = description, code = code, content = content)
}

@Composable
private fun RequestStateUploadDemo() {
    var generation by remember { mutableIntStateOf(0) }
    key(generation) {
        RequestStateUploadScenario(onReset = { generation += 1 })
    }
}

@Composable
private fun RequestStateUploadScenario(onReset: () -> Unit) {
    val locale = NativeThemeDefaults.locale
    val scope = rememberCoroutineScope()
    val controller = rememberNativeUploadController()
    val handles = remember { mutableStateMapOf<String, NativeUploadRequestHandle>() }
    val cancelDecisions = remember { mutableStateMapOf<String, String>() }
    var files by remember { mutableStateOf(requestStateUploadFiles()) }
    var oldHandle by remember { mutableStateOf<NativeUploadRequestHandle?>(null) }
    var oldCallbackResult by remember { mutableStateOf<String?>(null) }
    val request = remember(scope, locale) {
        { options: NativeUploadCustomRequestOptions ->
            handles[options.file.id] = options.request
            if (options.file.id == "accepted" && oldHandle == null) oldHandle = options.request
            val job = scope.launch {
                when (options.file.id) {
                    "accepted" -> {
                        options.request.progress(NativeUploadTransferProgress(percent = 18))
                        delay(1400)
                        options.request.finish()
                    }
                    "rejected" -> {
                        options.request.progress(NativeUploadTransferProgress(percent = 42))
                        delay(2200)
                        options.request.finish()
                    }
                    else -> {
                        options.request.progress(NativeUploadTransferProgress(percent = 38))
                        delay(160)
                        options.request.beginCommit()
                        delay(1200)
                        options.request.finish()
                    }
                }
            }
            options.request.registerCancel {
                when (options.file.id) {
                    "accepted" -> {
                        job.cancel()
                        cancelDecisions[options.file.id] = locale.demoMessage(
                            key = "demo.pages.upload.requestState.decision.accepted",
                            fallback = "Accepted：请求已取消",
                        )
                        NativeUploadCancelDecision.Accepted
                    }
                    "rejected" -> {
                        val message = locale.demoMessage(
                            key = "demo.pages.upload.requestState.rejectedMessage",
                            fallback = "业务请求仍在使用，暂不允许取消",
                        )
                        cancelDecisions[options.file.id] = locale.demoMessage(
                            key = "demo.pages.upload.requestState.decision.rejected",
                            fallback = "Rejected：请求继续上传",
                        )
                        NativeUploadCancelDecision.Rejected(message)
                    }
                    else -> {
                        val message = locale.demoMessage(
                            key = "demo.pages.upload.requestState.commitMessage",
                            fallback = "已进入提交阶段，不能取消",
                        )
                        cancelDecisions[options.file.id] = locale.demoMessage(
                            key = "demo.pages.upload.requestState.decision.committing",
                            fallback = "Rejected：提交阶段不可取消",
                        )
                        NativeUploadCancelDecision.Rejected(message)
                    }
                }
            }
        }
    }
    val text = { key: String, fallback: String ->
        locale.demoMessage(key = key, fallback = fallback)
    }
    val statusLabel = { status: NativeUploadFileStatus ->
        when (status) {
            NativeUploadFileStatus.Pending -> text("demo.pages.upload.requestState.status.pending", "待提交")
            NativeUploadFileStatus.Uploading -> text("demo.pages.upload.requestState.status.uploading", "上传中")
            NativeUploadFileStatus.Committing -> text("demo.pages.upload.requestState.status.committing", "提交中")
            NativeUploadFileStatus.Error -> text("demo.pages.upload.requestState.status.error", "错误")
            NativeUploadFileStatus.Finished -> text("demo.pages.upload.requestState.status.finished", "已完成")
            NativeUploadFileStatus.Removed -> text("demo.pages.upload.requestState.status.removed", "已移除")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeButton(
                text = text("demo.pages.upload.requestState.start", "启动三项请求"),
                size = NativeSize.Small,
                onClick = {
                    controller.submit(fileId = "accepted")
                    controller.submit(fileId = "rejected")
                    controller.submit(fileId = "commit")
                },
            )
            NativeButton(
                text = text("demo.pages.upload.requestState.cancelAccepted", "取消 accepted"),
                size = NativeSize.Small,
                onClick = { controller.cancel(fileId = "accepted") },
            )
            NativeButton(
                text = text("demo.pages.upload.requestState.cancelRejected", "取消 rejected"),
                size = NativeSize.Small,
                onClick = { controller.cancel(fileId = "rejected") },
            )
            NativeButton(
                text = text("demo.pages.upload.requestState.cancelCommit", "尝试取消 commit"),
                size = NativeSize.Small,
                onClick = {
                    controller.cancel(fileId = "commit")
                    cancelDecisions["commit"] = text(
                        "demo.pages.upload.requestState.decision.committing",
                        "Rejected：提交阶段不可取消",
                    )
                },
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeButton(
                text = text("demo.pages.upload.requestState.retry", "重试 accepted"),
                size = NativeSize.Small,
                onClick = { controller.submit(fileId = "accepted", retry = true) },
            )
            NativeButton(
                text = text("demo.pages.upload.requestState.oldCallback", "发送旧回调"),
                size = NativeSize.Small,
                disabled = oldHandle == null,
                onClick = {
                    val handle = oldHandle ?: return@NativeButton
                    val progress = handle.progress(NativeUploadTransferProgress(percent = 77))
                    val finish = handle.finish()
                    oldCallbackResult = "progress=$progress, finish=$finish"
                },
            )
            NativeButton(
                text = text("demo.pages.upload.requestState.reset", "重置"),
                size = NativeSize.Small,
                onClick = onReset,
            )
        }
        NativeUpload(
            controller = controller,
            fileList = files,
            onUpdateFileList = { files = it },
            defaultUpload = false,
            showTrigger = false,
            showCancelButton = false,
            showRemoveButton = false,
            showRetryButton = false,
            customRequest = request,
        )
        files.forEach { file ->
            val handle = handles[file.id]
            Text(
                text = buildString {
                    append(file.name)
                    append("  ")
                    append(statusLabel(file.status))
                    append("  ")
                    append("${file.percentage ?: 0}%")
                    if (handle != null) {
                        append("  token=${handle.token.value.takeLast(8)} active=${handle.active}")
                    }
                    cancelDecisions[file.id]?.let { decision -> append("  $decision") }
                },
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 12.sp,
            )
        }
        if (oldCallbackResult != null) {
            Text(
                text = text("demo.pages.upload.requestState.oldCallbackResult", "旧句柄回调结果：") + oldCallbackResult,
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 12.sp,
            )
        }
    }
}

private fun requestStateUploadFiles(): List<NativeUploadFileInfo> = listOf(
    NativeUploadFileInfo(id = "accepted", name = "accepted.mock"),
    NativeUploadFileInfo(id = "rejected", name = "rejected.mock"),
    NativeUploadFileInfo(id = "commit", name = "commit.mock"),
)

@Composable
private fun rememberDemoUploadRequest(
    onPushMessage: (NativeMessageItem) -> Unit,
    onFinishMessage: String = "模拟上传完成：{name}",
): (NativeUploadCustomRequestOptions) -> Unit {
    val scope = rememberCoroutineScope()
    val latestMessage = rememberUpdatedState(onPushMessage)
    val latestFinishMessage = rememberUpdatedState(onFinishMessage)
    return remember(scope) {
        { options ->
            val job = scope.launch {
                for (percent in listOf(20, 48, 76, 96)) {
                    delay(120)
                    options.request.progress(NativeUploadTransferProgress(percent = percent))
                }
                options.request.beginCommit()
                delay(80)
                latestMessage.value(
                    NativeMessageItem(
                        type = NativeMessageType.Success,
                        content = demoStaticText(latestFinishMessage.value, mapOf("name" to options.file.name)),
                    ),
                )
                options.request.finish()
            }
            options.request.registerCancel {
                job.cancel()
                NativeUploadCancelDecision.Accepted
            }
        }
    }
}

@Composable
private fun rememberDemoThumbnailSource(
    onPushMessage: (NativeMessageItem) -> Unit,
): suspend (NativeUploadFileInfo) -> String? {
    val latestMessage = rememberUpdatedState(onPushMessage)
    return remember {
        thumbnail@{ file ->
            pushUploadMessage(latestMessage.value, NativeMessageType.Info, "createThumbnailSource 产生了图片的 URL，你传什么都会变成 07akioni")
            pushUploadMessage(latestMessage.value, NativeMessageType.Info, "{name}", mapOf("name" to file.name))
            delay(1000)
            DemoImageAssets.akioni
        }
    }
}

@Composable
private fun rememberDemoDownloadRequest(
    onPushMessage: (NativeMessageItem) -> Unit,
    notificationHostState: NativeNotificationHostState?,
): suspend (NativeUploadDownloadRequest) -> Boolean? {
    val scope = rememberCoroutineScope()
    val latestMessage = rememberUpdatedState(onPushMessage)
    val latestNotificationHost = rememberUpdatedState(notificationHostState)
    return remember(scope, notificationHostState) {
        handler@{ request ->
            val target = request.chooseSaveFile(request.suggestedFileName) ?: return@handler false
            val notification = createDownloadNotification(latestNotificationHost.value, request.file.name)
            if (notification == null) {
                pushUploadMessage(latestMessage.value, NativeMessageType.Loading, "下载中：{percent}%", mapOf("percent" to 0))
            }
            scope.launch {
                try {
                    listOf(20, 48, 76).forEach { percent ->
                        delay(80)
                        updateDownloadNotification(notification, percent)
                    }
                    val saved = request.saveLocalFileAs(target)
                    if (!saved) error("当前平台无法保存该文件源")
                    finishDownloadNotification(notification, request)
                    if (notification == null) pushUploadMessage(latestMessage.value, NativeMessageType.Success, "下载完成")
                } catch (error: Throwable) {
                    val message = error.message ?: "unknown"
                    failDownloadNotification(notification, message)
                    pushUploadMessage(latestMessage.value, NativeMessageType.Error, "下载失败：{message}", mapOf("message" to message))
                }
            }
            false
        }
    }
}

@Composable
private fun rememberChunkUploadRequest(
    onPushMessage: (NativeMessageItem) -> Unit,
): (NativeUploadCustomRequestOptions) -> Unit {
    val scope = rememberCoroutineScope()
    val latestMessage = rememberUpdatedState(onPushMessage)
    val checkpoints = remember { mutableMapOf<String, Long>() }
    return remember(scope) {
        { options ->
            val job = scope.launch {
                val totalBytes = options.file.size?.coerceAtLeast(1L) ?: (2L * 1024L * 1024L)
                val chunkSize = 256L * 1024L
                var uploadedBytes = checkpoints[options.file.name]?.coerceIn(0L, totalBytes) ?: 0L
                if (uploadedBytes > 0L) {
                    pushUploadMessage(
                        latestMessage.value,
                        NativeMessageType.Info,
                        "从断点继续：{percent}%",
                        mapOf("percent" to ((uploadedBytes.toDouble() / totalBytes.toDouble()) * 100).toInt()),
                    )
                }
                val startedAt = demoCurrentTimeMillis()
                try {
                    while (uploadedBytes < totalBytes) {
                        delay(120)
                        val nextBytes = min(uploadedBytes + chunkSize, totalBytes)
                        // demo 只模拟分片协议；真实业务应在这里上传 chunk、校验 ETag，并持久化 uploadId / partNumber。
                        uploadedBytes = nextBytes
                        checkpoints[options.file.name] = uploadedBytes
                        val elapsedMillis = (demoCurrentTimeMillis() - startedAt).coerceAtLeast(1L)
                        val speed = uploadedBytes * 1000L / elapsedMillis
                        val eta = if (speed > 0L && totalBytes > uploadedBytes) {
                            (totalBytes - uploadedBytes) * 1000L / speed
                        } else {
                            null
                        }
                        options.onProgressDetail(
                            NativeUploadTransferProgress(
                                transferredBytes = uploadedBytes,
                                totalBytes = totalBytes,
                                speedBytesPerSecond = speed,
                                etaMillis = eta,
                            ),
                        )
                    }
                    checkpoints.remove(options.file.name)
                    pushUploadMessage(latestMessage.value, NativeMessageType.Success, "分片上传完成：{name}", mapOf("name" to options.file.name))
                    options.onFinish()
                } catch (cancelled: CancellationException) {
                    options.onErrorMessage("已暂停，可点击重试继续上传")
                } catch (error: Throwable) {
                    options.onErrorMessage(error.message ?: "分片上传失败")
                }
            }
            options.registerCancel {
                job.cancel()
            }
        }
    }
}

private fun createDownloadNotification(
    hostState: NativeNotificationHostState?,
    fileName: String,
): NativeNotificationReactive? {
    return hostState?.createReactive(
        NativeNotificationItem(
            title = demoStaticText("下载文件"),
            content = demoStaticText("正在下载：{name}", mapOf("name" to fileName)),
            type = NativeNotificationType.Loading,
            durationMillis = null,
            closable = true,
            renderContent = { UploadDownloadProgress(percent = 0) },
        ),
    )
}

private fun updateDownloadNotification(
    notification: NativeNotificationReactive?,
    percent: Int,
) {
    notification ?: return
    notification.content = demoStaticText("下载中：{percent}%", mapOf("percent" to percent.coerceIn(0, 100)))
    notification.renderContent = { UploadDownloadProgress(percent = percent.coerceIn(0, 100)) }
}

private fun finishDownloadNotification(
    notification: NativeNotificationReactive?,
    request: NativeUploadDownloadRequest,
) {
    notification ?: return
    notification.type = NativeNotificationType.Success
    notification.title = demoStaticText("下载完成")
    notification.content = demoStaticText("已保存：{name}", mapOf("name" to request.file.name))
    notification.renderContent = { UploadDownloadProgress(percent = 100) }
    notification.action = {
        NativeButton(text = demoText("打开文件"), size = NativeSize.Small) {
            request.openFile()
        }
        NativeButton(text = demoText("打开文件夹"), size = NativeSize.Small) {
            request.openContainingFolder()
        }
    }
}

private fun failDownloadNotification(
    notification: NativeNotificationReactive?,
    message: String,
) {
    notification ?: return
    notification.type = NativeNotificationType.Error
    notification.title = demoStaticText("下载失败")
    notification.content = message
    notification.renderContent = null
}

@Composable
private fun UploadDownloadProgress(percent: Int) {
    val palette = NativeThemeDefaults.palette
    val progress = percent.coerceIn(0, 100) / 100f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f), RoundedCornerShape(2.dp)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(4.dp)
                .background(palette.primary, RoundedCornerShape(2.dp)),
        )
    }
}

private suspend fun handleControlledUploadRemove(
    data: NativeUploadRemove,
    onPushMessage: (NativeMessageItem) -> Unit,
): Boolean {
    return when (data.file.id) {
        "text-message" -> {
            pushUploadMessage(onPushMessage, NativeMessageType.Info, "居然没传上去，算了，删了吧")
            true
        }
        "notification" -> {
            pushUploadMessage(onPushMessage, NativeMessageType.Error, "不行，这个有用，不许删")
            false
        }
        "contact" -> {
            pushUploadMessage(
                onPushMessage = onPushMessage,
                type = NativeMessageType.Loading,
                source = "不知道这个有没有用，等我问问服务器能不能删",
                durationMillis = 4000L,
            )
            delay(4000)
            pushUploadMessage(onPushMessage, NativeMessageType.Error, "不行，他们也不许删这个")
            false
        }
        else -> true
    }
}

private fun handleUploadFinish(
    data: NativeUploadFinish,
    onPushMessage: (NativeMessageItem) -> Unit,
): NativeUploadFileInfo {
    val ext = data.file.name.substringAfterLast('.', missingDelimiterValue = "txt")
    pushUploadMessage(onPushMessage, NativeMessageType.Success, "文件已更名")
    return data.file.copy(name = "更名.$ext", url = "mock://finished/${data.file.id}")
}

private fun beforePngUpload(
    data: NativeUploadBeforeUpload,
    onPushMessage: (NativeMessageItem) -> Unit,
): Boolean {
    val isPng = data.file.type == "image/png" || data.file.name.endsWith(".png", ignoreCase = true)
    if (!isPng) {
        pushUploadMessage(onPushMessage, NativeMessageType.Error, "只能上传 png 格式的图片文件，请重新上传")
    }
    return isPng
}

private fun pushUploadMessage(
    onPushMessage: (NativeMessageItem) -> Unit,
    type: NativeMessageType,
    source: String,
    args: Map<String, Any?> = emptyMap(),
    durationMillis: Long? = null,
) {
    onPushMessage(NativeMessageItem(type = type, content = demoStaticText(source, args), durationMillis = durationMillis))
}

private fun pushUploadRejectedMessage(
    onPushMessage: (NativeMessageItem) -> Unit,
    rejected: List<NativeUploadRejectedFile>,
) {
    val first = rejected.firstOrNull() ?: return
    pushUploadMessage(
        onPushMessage = onPushMessage,
        type = NativeMessageType.Warning,
        source = "已拒绝 {count} 个文件，首个原因：{reason}",
        args = mapOf(
            "count" to rejected.size,
            "reason" to (first.message ?: first.reason.name),
        ),
    )
}

@Composable
private fun UploadDraggerDemoContent() {
    val palette = NativeThemeDefaults.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.padding(bottom = 12.dp)) {
            DemoXIcon("ionicons5:ArchiveOutline", size = 48.dp, tint = palette.textDisabled)
        }
        Text(
            text = demoText("点击或者拖动文件到该区域来上传"),
            color = palette.text,
            fontSize = 16.sp,
        )
        Text(
            text = demoText("请不要上传敏感数据，比如你的银行卡号和密码，信用卡号有效期和安全码"),
            color = palette.textMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun UploadDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(NativeThemeDefaults.palette.border),
    )
}

private fun controlledUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(id = "url-test", name = "URL 测试", url = "mock://url-test", status = NativeUploadFileStatus.Finished),
        NativeUploadFileInfo(id = "text-message", name = "你的短信", status = NativeUploadFileStatus.Error),
        NativeUploadFileInfo(id = "notification", name = "你的通知", status = NativeUploadFileStatus.Finished),
        NativeUploadFileInfo(id = "contact", name = "你的联系人信息", status = NativeUploadFileStatus.Finished),
    )
}

private fun downloadUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(id = "a", name = "我错了，但我可以改.png", status = NativeUploadFileStatus.Error, type = "image/png"),
        NativeUploadFileInfo(id = "d", name = "现在还不行呢.doc", status = NativeUploadFileStatus.Uploading, percentage = 50, type = "application/msword"),
        NativeUploadFileInfo(
            id = "akioni-download",
            name = "现在就可下载哟.jpeg",
            status = NativeUploadFileStatus.Finished,
            url = DemoImageAssets.akioni,
            type = "image/jpeg",
        ),
    )
}

private fun defaultUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(id = "razars", name = "刀", status = NativeUploadFileStatus.Finished),
        NativeUploadFileInfo(id = "edge", name = "锋", status = NativeUploadFileStatus.Finished),
    )
}

private fun imageStyleUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(id = "a", name = "我错了.png", status = NativeUploadFileStatus.Error, type = "image/png"),
        NativeUploadFileInfo(id = "b", name = "普通文本.doc", status = NativeUploadFileStatus.Finished, type = "text/plain"),
        NativeUploadFileInfo(
            id = "akioni-image",
            name = "图片.jpeg",
            status = NativeUploadFileStatus.Finished,
            thumbnailUrl = DemoImageAssets.akioni,
            url = DemoImageAssets.akioni,
            type = "image/jpeg",
        ),
        NativeUploadFileInfo(id = "d", name = "没传完.doc", status = NativeUploadFileStatus.Uploading, percentage = 50, type = "application/msword"),
    )
}

private fun imageCardUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(id = "a", name = "我是上传出错的普通文件.png", status = NativeUploadFileStatus.Error, type = "image/png"),
        NativeUploadFileInfo(id = "b", name = "我是普通文本.doc", status = NativeUploadFileStatus.Finished, type = "text/plain"),
        NativeUploadFileInfo(
            id = "akioni-card",
            name = "我是自带url的图片.jpeg",
            status = NativeUploadFileStatus.Finished,
            url = DemoImageAssets.akioni,
            type = "image/jpeg",
        ),
        NativeUploadFileInfo(id = "d", name = "我是上传进度99%的文本.doc", status = NativeUploadFileStatus.Uploading, percentage = 99, type = "application/msword"),
    )
}

private fun previewImageCardUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(
            id = "akioni-preview",
            name = "我是 07akioni.jpeg",
            status = NativeUploadFileStatus.Finished,
            url = DemoImageAssets.akioni,
            type = "image/jpeg",
        ),
        NativeUploadFileInfo(
            id = "github-avatar-preview",
            name = "我是 GitHub 头像.jpg",
            status = NativeUploadFileStatus.Finished,
            url = DemoImageAssets.githubAvatar,
            type = "image/jpeg",
        ),
    )
}

private fun customDownloadUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(
            id = "github-avatar-download",
            name = "自定义下载文件.jpg",
            status = NativeUploadFileStatus.Finished,
            url = DemoImageAssets.githubAvatar,
            type = "image/jpeg",
        ),
    )
}

private fun uploadDemoImageSource(file: NativeUploadFileInfo): String? {
    return file.url ?: file.thumbnailUrl
}

private fun ktorDownloadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(
            id = "ktor-download",
            name = "ktor-demo.bin",
            status = NativeUploadFileStatus.Finished,
            url = DemoKtorDownloadUrl,
            type = "application/octet-stream",
            size = 4096,
        ),
    )
}

private fun abstractUploadFiles(): List<NativeUploadFileInfo> {
    return listOf(
        NativeUploadFileInfo(id = "b", name = "file.doc", status = NativeUploadFileStatus.Finished, type = "text/plain"),
    )
}

private fun uploadApiRows(): List<DocApiRow> {
    return listOf(
        DocApiRow("fileList", "List<NativeUploadFileInfo>?", "null", "受控文件列表。传入后组件只通过 onUpdateFileList 通知外部更新。"),
        DocApiRow("defaultFileList", "List<NativeUploadFileInfo>", "emptyList()", "非受控状态下默认的文件列表。"),
        DocApiRow("size", "NativeSize?", "null", "默认触发按钮尺寸；null 时继承 Form / ConfigProvider。"),
        DocApiRow("action", "String?", "null", "请求地址；Compose 不内置 HTTP，请在 customRequest 中自行使用。"),
        DocApiRow("name", "String", "\"file\"", "上传字段名，会传入 customRequest。"),
        DocApiRow("method", "String", "\"POST\"", "请求方法，会传入 customRequest；真实请求由业务层执行。"),
        DocApiRow("data / headers", "Map<String, String>", "emptyMap()", "提交附加数据和请求头，会原样传入 customRequest。"),
        DocApiRow("withCredentials / responseType", "Boolean / String", "false / \"\"", "与 Naive UI 对应的请求边界参数，会传入 customRequest。"),
        DocApiRow("accept", "String?", "null", "允许的文件类型，支持 .png、image/*、image/png 等规则。"),
        DocApiRow("multiple", "Boolean", "false", "是否允许多选文件。"),
        DocApiRow("directory", "Boolean", "false", "是否在文件选择器中选择目录。"),
        DocApiRow("directoryDnd", "Boolean?", "null", "是否允许拖拽目录；null 时跟随 directory。"),
        DocApiRow("fileDialog", "NativeUploadFileDialog?", "null", "自定义同步文件选择器；null 时组件使用平台异步选择桥。"),
        DocApiRow("max", "Int?", "null", "限制文件数量，达到上限后隐藏触发器。"),
        DocApiRow("maxFileSize", "Long?", "null", "单文件最大字节数；超过后不会加入列表，并触发 onRejected。"),
        DocApiRow("duplicatePolicy", "NativeUploadDuplicatePolicy", "Allow", "重复文件处理策略：允许、忽略或替换已有项。"),
        DocApiRow("disabled", "Boolean?", "null", "禁用状态；null 时继承 Form。"),
        DocApiRow("defaultUpload", "Boolean", "true", "选择文件后是否立即提交。false 时需要调用 controller.submit。"),
        DocApiRow("showFileList / showTrigger", "Boolean", "true", "是否显示文件列表和触发器。"),
        DocApiRow("showCancelButton", "Boolean", "true", "pending、uploading、error 状态是否显示取消/删除按钮。"),
        DocApiRow("showRemoveButton", "Boolean", "true", "finished 状态是否显示删除按钮。"),
        DocApiRow("showDownloadButton", "Boolean", "false", "finished 状态是否显示下载按钮。"),
        DocApiRow("showOpenFolderButton", "Boolean", "false", "finished 状态是否显示打开所在目录按钮。"),
        DocApiRow("showRetryButton", "Boolean", "true", "error 状态是否显示重试按钮。"),
        DocApiRow("showPreviewButton", "Boolean", "true", "image-card 类型下是否显示预览按钮。"),
        DocApiRow("listType", "NativeUploadListType", "Text", "文件列表样式：Text、Image、ImageCard。"),
        DocApiRow("shouldUseThumbnailSource", "(NativeUploadFileInfo) -> Boolean", "图片文件 true", "是否对文件使用缩略图，只在 Image / ImageCard 列表类型下生效。"),
        DocApiRow("createThumbnailSource", "suspend (NativeUploadFileInfo) -> String?", "null", "自定义缩略图来源；返回 null 时使用默认平台文件源 / thumbnailUrl / url 逻辑。"),
        DocApiRow("downloadMode", "NativeUploadDownloadMode", "Open", "下载按钮默认行为：打开文件或保存为。Android 需安装 NativeAndroidUploadBridge；Web 使用浏览器打开或下载。"),
        DocApiRow("dragger", "Boolean", "false", "使用拖拽上传触发器。"),
        DocApiRow("abstract", "Boolean", "false", "不强制撑满父容器，便于拆分触发器与列表。"),
        DocApiRow("controller", "NativeUploadController?", "null", "暴露 clear、openOpenFileDialog、submit 方法。"),
        DocApiRow(
            "style",
            "NativeUploadStyle",
            "NativeUploadStyle()",
            "为 root/trigger/dragger/fileList/file/name/action/progress 提供实例级样式；文件 part 使用稳定 fileId。",
            descriptionKey = "demo.customization.api.upload.style",
        ),
        DocApiRow(
            "interactions",
            "NativeUploadInteractions",
            "NativeUploadInteractions()",
            "文件与操作 resolver 读取 fileId/action；异步删除、重试、下载和打开目录完成后，再派发 part 与 root。",
            descriptionKey = "demo.customization.api.upload.interactions",
        ),
        DocApiRow("customRequest", "(NativeUploadCustomRequestOptions) -> Unit", "null", "自定义上传；组件不引入请求库，由回调驱动进度、完成和错误。"),
        DocApiRow("customRequest + onProgressDetail", "callback", "-", "可接入分片上传、断点续传、秒传等业务协议；组件只负责展示状态与进度。"),
        DocApiRow("trigger / draggerContent / renderIcon", "@Composable slot", "null", "自定义触发器、拖拽区内容和非缩略图状态下的文件图标。"),
    )
}

private fun uploadEventRows(): List<DocApiRow> {
    return listOf(
        DocApiRow("onUpdateFileList", "(List<NativeUploadFileInfo>) -> Unit", "null", "文件列表变化回调，对应 on-update:file-list。"),
        DocApiRow("onChange", "(NativeUploadChange) -> Unit", "null", "任意文件状态变化后触发。"),
        DocApiRow("onBeforeUpload", "suspend (NativeUploadBeforeUpload) -> Boolean?", "null", "上传前校验；返回 false 取消本次添加。"),
        DocApiRow("onFinish", "(NativeUploadFinish) -> NativeUploadFileInfo?", "null", "上传完成回调，可返回修改后的文件信息。"),
        DocApiRow("onError", "(NativeUploadError) -> NativeUploadFileInfo?", "null", "上传失败回调，可返回修改后的文件信息。"),
        DocApiRow("onRemove", "suspend (NativeUploadRemove) -> Boolean?", "null", "删除前回调；返回 false 取消删除。"),
        DocApiRow("onRetry", "suspend (NativeUploadRetry) -> Boolean?", "null", "重试前回调；返回 false 取消重试。"),
        DocApiRow("onDownload", "suspend (NativeUploadFileInfo) -> Boolean?", "null", "下载按钮回调；返回 false 取消默认打开行为。"),
        DocApiRow("onDownloadRequest", "suspend (NativeUploadDownloadRequest) -> Boolean?", "null", "平台下载增强回调，可在默认动作前接管；Desktop、Android 和 Web 均提供对应平台操作。"),
        DocApiRow("onOpenContainingFolder", "suspend (NativeUploadFileInfo) -> Boolean?", "null", "打开所在目录前回调；返回 false 取消默认行为。"),
        DocApiRow("onRejected", "(List<NativeUploadRejectedFile>) -> Unit", "null", "文件因类型、大小、数量、重复或 beforeUpload 被拒绝时触发。"),
        DocApiRow("onPreview", "(NativeUploadFileInfo) -> Unit", "null", "点击文件名或预览按钮时触发。"),
    )
}

private fun uploadTypeRows(): List<DocApiRow> {
    return listOf(
        DocApiRow("NativeUploadFileInfo", "id, name, status, file, url, size, progress...", "-", "文件信息。file 为 NativeUploadPlatformFile?；id 需要稳定唯一；包含路径、大小、修改时间、进度、速度和错误信息。"),
        DocApiRow("NativeUploadFileStatus", "Pending / Uploading / Committing / Error / Finished / Removed", "-", "文件上传状态枚举；Committing 表示不可取消的最终提交阶段。"),
        DocApiRow("NativeUploadListType", "Text / Image / ImageCard", "Text", "文件列表展示类型。"),
        DocApiRow("NativeUploadDuplicatePolicy", "Allow / Ignore / Replace", "Allow", "重复文件处理策略。"),
        DocApiRow("NativeUploadDownloadMode", "Open / SaveAs", "Open", "下载按钮默认行为。"),
        DocApiRow("NativeUploadFileDialogOptions", "title, multiple, directory, accept", "-", "文件选择器入参。"),
        DocApiRow("NativeUploadPlatformFile", "expect class", "-", "跨平台文件句柄。Desktop actual 为 java.io.File；Android/Web 为轻量文件引用。"),
        DocApiRow("NativeUploadFileDialog", "(NativeUploadFileDialogOptions) -> List<NativeUploadPlatformFile>?", "-", "自定义同步文件选择接口。返回 null 或空列表表示取消；Android/Web 通常保持 null，使用组件内置异步平台桥。"),
        DocApiRow("nativeUploadDefaultFileDialog", "(NativeUploadFileDialogOptions) -> List<NativeUploadPlatformFile>?", "-", "同步兼容入口。Desktop 打开系统选择器；Android/Web 返回 null，但组件默认触发器会使用异步平台桥。"),
        DocApiRow("NativeUploadCustomRequestOptions", "file, request, action, name, method, data, headers...", "-", "自定义请求入参。推荐通过 request 句柄提交进度、进入 commit、完成、失败和注册异步取消；旧回调继续兼容。"),
        DocApiRow("NativeUploadRequestHandle", "token, active, progress, beginCommit, finish, fail, registerCancel", "-", "每次提交/重试独立的请求句柄；终态和旧 token 的迟到回调返回 false，beginCommit 后取消返回 Rejected。"),
        DocApiRow("NativeUploadCancelDecision", "Accepted / Rejected(message)", "-", "异步取消决定；Rejected 保留 Uploading 状态和文件项。"),
        DocApiRow("NativeUploadTransferProgress", "transferredBytes, totalBytes, percent, speedBytesPerSecond, etaMillis", "-", "上传进度详情；适合分片上传和大文件进度展示。"),
        DocApiRow("NativeFileDialog", "options / Selected / Cancelled / Error", "-", "独立跨平台文件对话框；支持单选、多选、保存和目录，返回元数据句柄且不读取正文。"),
        DocApiRow("NativeUploadDownloadRequest", "file, chooseSaveFile, saveLocalFileAs, openFile, openContainingFolder", "-", "平台下载请求入参。Desktop 支持保存、打开和定位；Android bridge 支持保存和打开；Web 支持浏览器打开和下载，Android/Web 不支持打开所在目录。"),
        DocApiRow("NativeUploadRejectedFile", "file, name, reason, message", "-", "被拒绝文件信息。"),
        DocApiRow("NativeUploadController.clear", "() -> Unit", "-", "清空文件列表。"),
        DocApiRow("NativeUploadController.openOpenFileDialog", "() -> Unit", "-", "打开文件选择器；组件 disabled 或达到 max 时不会打开。如果传入 fileDialog，会使用应用侧自定义实现。"),
        DocApiRow("NativeUploadController.submit", "(fileId: String? = null, retry: Boolean = false) -> Unit", "-", "提交所有 pending 文件，或提交指定文件。"),
        DocApiRow("NativeUploadController.cancel", "(fileId: String? = null) -> Unit", "-", "取消上传中任务；传入 fileId 时只取消指定文件。"),
    )
}

private fun basicUploadCode(): String = """
var files by remember { mutableStateOf(emptyList<NativeUploadFileInfo>()) }
val request = rememberDemoUploadRequest()

NativeUpload(
    fileList = files,
    onUpdateFileList = { files = it },
    action = "mock://upload",
    headers = mapOf("naive-info" to "hello!"),
    data = mapOf("naive-data" to "cool! naive!"),
    // 这里是 demo 的模拟请求；真实上传请在 customRequest 中接入自己的 HTTP 客户端。
    customRequest = request,
)
""".trimIndent()

private fun dragUploadCode(): String = """
NativeUpload(
    multiple = true,
    directoryDnd = true,
    max = 5,
    dragger = true,
    customRequest = request,
) {
    // draggerContent 中放置自定义拖拽区内容。
}
""".trimIndent()

private fun submitManuallyUploadCode(): String = """
val controller = rememberNativeUploadController()
var fileListLength by remember { mutableStateOf(0) }

NativeButton(
    text = "上传文件",
    disabled = fileListLength == 0,
    onClick = { controller.submit() },
)
NativeUpload(
    controller = controller,
    defaultUpload = false,
    multiple = true,
    triggerText = "选择文件",
    onChange = { fileListLength = it.fileList.size },
    customRequest = request,
)
""".trimIndent()

private fun controlledUploadCode(): String = """
var files by remember { mutableStateOf(defaultFiles) }

NativeUpload(
    fileList = files,
    onUpdateFileList = { files = it },
    onRemove = { data ->
        when (data.file.id) {
            "notification" -> false
            "contact" -> {
                // suspend 回调会被等待；返回 false 后文件不会被删除。
                message.loading("不知道这个有没有用，等我问问服务器能不能删", durationMillis = 4000)
                delay(4000)
                message.error("不行，他们也不许删这个")
                false
            }
            else -> true
        }
    },
)
""".trimIndent()

private fun onFinishUploadCode(): String = """
NativeUpload(
    customRequest = request,
    onFinish = { data ->
        val ext = data.file.name.substringAfterLast('.', "txt")
        data.file.copy(name = "更名.${'$'}ext", url = "mock://finished")
    },
)
""".trimIndent()

private fun downloadUploadCode(): String = """
NativeUpload(
    defaultFileList = files,
    listType = NativeUploadListType.Image,
    showDownloadButton = true,
    downloadMode = NativeUploadDownloadMode.SaveAs,
    onDownloadRequest = download@ { request ->
        // 各平台可用 onDownloadRequest 接管保存、进度和完成后的打开操作。
        val target = request.chooseSaveFile(request.suggestedFileName) ?: return@download false
        saveFileWithProgress(target)
        notification.success("下载完成")
        // 返回 false 后不会继续执行默认打开行为。
        false
    },
)
""".trimIndent()

private fun defaultFilesUploadCode(): String = """
NativeUpload(
    defaultFileList = listOf(
        NativeUploadFileInfo(id = "razars", name = "刀", status = NativeUploadFileStatus.Finished),
        NativeUploadFileInfo(id = "edge", name = "锋", status = NativeUploadFileStatus.Finished),
    ),
)
""".trimIndent()

private fun beforeUploadCode(): String = """
NativeUpload(
    accept = ".png,image/png",
    triggerText = "上传 PNG 文件",
    onBeforeUpload = { data ->
        data.file.type == "image/png" || data.file.name.endsWith(".png", ignoreCase = true)
    },
    onRejected = {
        message.error("只能上传 png 格式的图片文件，请重新上传")
    },
    customRequest = request,
)
""".trimIndent()

private fun fileValidationUploadCode(): String = """
NativeUpload(
    multiple = true,
    max = 3,
    maxFileSize = 1024 * 1024,
    duplicatePolicy = NativeUploadDuplicatePolicy.Ignore,
    onRejected = { rejected ->
        // 被 accept、max、maxFileSize、重复策略或 beforeUpload 拒绝的文件会走这里。
        message.warning("已拒绝 ${'$'}{rejected.size} 个文件")
    },
    customRequest = request,
)
""".trimIndent()

private fun fileDialogUploadCode(): String = """
NativeUpload(
    multiple = true,
    accept = ".png,image/png",
    // fileDialog 保持 null 时复用 showNativeFileDialog：
    // Desktop 系统对话框，Android 文档选择器，Web File API。
    // 只有宿主提供同步选择器时才传入 fileDialog。
    onRejected = { rejected ->
        message.warning("已拒绝 ${'$'}{rejected.size} 个文件")
    },
    customRequest = request,
)
""".trimIndent()

private fun nativeFileDialogCode(): String = """
val result = showNativeFileDialog(
    NativeFileDialogOptions(
        mode = NativeFileDialogMode.OpenFiles,
        title = "Select images",
        filters = listOf(
            NativeFileDialogFilter(
                name = "Images",
                extensions = listOf(".png", ".jpg"),
                mimeTypes = listOf("image/*"),
            ),
        ),
    ),
)
when (result) {
    is NativeFileDialogResult.Selected -> result.files.forEach { file -> println(file.name) }
    NativeFileDialogResult.Cancelled -> Unit
    is NativeFileDialogResult.Error -> println(result.error.message)
}
""".trimIndent()

private fun requestStateUploadCode(): String = """
val controller = rememberNativeUploadController()
var files by remember {
    mutableStateOf(
        listOf(
            NativeUploadFileInfo(id = "accepted", name = "accepted.mock"),
            NativeUploadFileInfo(id = "rejected", name = "rejected.mock"),
            NativeUploadFileInfo(id = "commit", name = "commit.mock"),
        ),
    )
}
var firstAcceptedHandle by remember { mutableStateOf<NativeUploadRequestHandle?>(null) }

NativeUpload(
    controller = controller,
    fileList = files,
    onUpdateFileList = { files = it },
    defaultUpload = false,
    showTrigger = false,
    customRequest = { options ->
        if (options.file.id == "accepted" && firstAcceptedHandle == null) {
            firstAcceptedHandle = options.request
        }
        options.request.registerCancel {
            when (options.file.id) {
                "accepted" -> NativeUploadCancelDecision.Accepted
                else -> NativeUploadCancelDecision.Rejected("Request is still committing")
            }
        }
        if (options.file.id == "commit") options.request.beginCommit()
    },
)

NativeButton(text = "Start") { controller.submit() }
NativeButton(text = "Cancel accepted") { controller.cancel(fileId = "accepted") }
NativeButton(text = "Retry accepted") {
    controller.submit(fileId = "accepted", retry = true) // creates a new token
}
NativeButton(text = "Send stale callback") {
    check(firstAcceptedHandle?.progress(NativeUploadTransferProgress(percent = 80)) == false)
}
""".trimIndent()

private fun imageStyleUploadCode(): String = """
NativeUpload(
    defaultFileList = files,
    listType = NativeUploadListType.Image,
    createThumbnailSource = { file ->
        // 对应 Naive UI create-thumbnail-url。
        // 返回 null 时继续使用默认的 file / thumbnailUrl / url 缩略图逻辑。
        file.file?.let {
            delay(1000)
            createLocalPreviewUrl(it)
        }
    },
)
""".trimIndent()

private fun imageCardUploadCode(): String = """
NativeUpload(
    defaultFileList = files,
    listType = NativeUploadListType.ImageCard,
    draggerContent = { Text("点击上传") },
    // 未传 onPreview 时，image-card 会使用内置 NativeImagePreview 预览图片。
)

var preview by remember { mutableStateOf<String?>(null) }
NativeUpload(
    defaultFileList = previewFiles,
    listType = NativeUploadListType.ImageCard,
    onPreview = { file ->
        // 自定义预览只会在可预览图片上触发；普通文件没有查看按钮。
        preview = file.file?.absolutePath ?: file.url
    },
)
NativeImagePreview(
    src = preview,
    show = preview != null,
    onUpdateShow = { if (!it) preview = null },
)
""".trimIndent()

private fun customRequestUploadCode(): String = """
NativeUpload(
    action = "mock://custom-upload",
    headers = mapOf("naive-info" to "hello!"),
    data = mapOf("naive-data" to "cool! naive!"),
    customRequest = { options ->
        // 业务层在这里接入 Ktor、OkHttp 或自己的请求框架。
        options.request.progress(NativeUploadTransferProgress(percent = 50))
        options.request.beginCommit()
        options.request.finish()
    },
)
""".trimIndent()

private fun ktorUploadDownloadCode(): String = """
val client = remember { HttpClient(CIO) }

NativeUpload(
    action = "https://httpbin.org/post",
    multiple = true,
    customRequest = { options ->
        val job = scope.launch {
            try {
                val file = options.file.file ?: return@launch
                client.post(options.action!!) {
                    onUpload { sent, total ->
                        options.onProgressDetail(
                            NativeUploadTransferProgress(
                                transferredBytes = sent,
                                totalBytes = total,
                            ),
                        )
                    }
                    setBody(MultiPartFormDataContent(formData {
                        append(options.name, file.readBytes())
                    }))
                }
                options.onFinish()
            } catch (error: Throwable) {
                options.onErrorMessage(error.message)
            }
        }
        options.registerCancel { job.cancel() }
    },
)

NativeUpload(
    defaultFileList = remoteFiles,
    showDownloadButton = true,
    downloadMode = NativeUploadDownloadMode.SaveAs,
    onDownloadRequest = download@ { request ->
        // demo 使用 Ktor 下载远程文件；组件库本身不内置 HTTP。
        val target = request.chooseSaveFile(request.suggestedFileName) ?: return@download false
        val response = client.get(request.file.url!!)
        target.writeBytes(response.bodyAsBytes())
        // 下载进度和完成操作可以用 Notification 展示，完成后提供打开文件/文件夹按钮。
        false
    },
)
""".trimIndent()

private fun chunkUploadCode(): String = """
val checkpoints = remember { mutableMapOf<String, Long>() }

NativeUpload(
    multiple = true,
    action = "mock://chunk-upload",
    customRequest = { options ->
        val job = scope.launch {
            val file = options.file.file ?: return@launch
            val totalBytes = file.length().coerceAtLeast(1L)
            val chunkSize = 256L * 1024L
            var uploadedBytes = checkpoints[options.file.name] ?: 0L

            try {
                while (uploadedBytes < totalBytes) {
                    val nextBytes = min(uploadedBytes + chunkSize, totalBytes)
                    // 上传当前分片，并在服务端返回后记录 uploadId / partNumber / ETag。
                    uploadChunk(file, from = uploadedBytes, to = nextBytes)
                    uploadedBytes = nextBytes
                    checkpoints[options.file.name] = uploadedBytes
                    options.onProgressDetail(
                        NativeUploadTransferProgress(
                            transferredBytes = uploadedBytes,
                            totalBytes = totalBytes,
                        ),
                    )
                }
                // 所有分片完成后调用服务端合并接口。
                completeMultipartUpload(file)
                checkpoints.remove(options.file.name)
                options.onFinish()
            } catch (error: Throwable) {
                // 取消或失败时不清理 checkpoints，重试时从上一次分片继续。
                options.onErrorMessage(error.message)
            }
        }
        options.registerCancel { job.cancel() }
    },
)
""".trimIndent()

private fun customDownloadUploadCode(): String = """
NativeUpload(
    defaultFileList = files,
    listType = NativeUploadListType.Image,
    showDownloadButton = true,
    downloadMode = NativeUploadDownloadMode.SaveAs,
    onDownloadRequest = download@ { request ->
        // 对应 Naive UI custom-download；各平台在这里接入保存、下载和通知。
        val target = request.chooseSaveFile(request.suggestedFileName) ?: return@download false
        downloadTo(target)
        notification.success("下载完成")
        false
    },
)
""".trimIndent()

private fun abstractUploadCode(): String = """
var files by remember { mutableStateOf(defaultFiles) }

NativeButtonGroup {
    NativeButton(text = "点我没用", onClick = {})
    NativeUpload(
        abstract = true,
        fileList = files,
        onUpdateFileList = { files = it },
        showFileList = false,
        trigger = { open -> NativeButton(text = "上传", onClick = open) },
    )
}
NativeCard(title = "文件列表") {
    NativeUpload(
        fileList = files,
        onUpdateFileList = { files = it },
        showTrigger = false,
    )
}
""".trimIndent()
