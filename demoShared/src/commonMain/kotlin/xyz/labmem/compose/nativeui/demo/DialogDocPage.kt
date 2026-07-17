package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun DialogPageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    val scope = rememberCoroutineScope()
    var warningOpen by remember { mutableStateOf(false) }
    var successOpen by remember { mutableStateOf(false) }
    var errorOpen by remember { mutableStateOf(false) }
    var asyncOpen by remember { mutableStateOf(false) }
    var asyncLoading by remember { mutableStateOf(false) }
    var asyncContent by remember { mutableStateOf("点击，倒计时 3 秒") }
    var maskOpen by remember { mutableStateOf(false) }
    var actionOpen by remember { mutableStateOf(false) }
    var parentMountOpen by remember { mutableStateOf(false) }
    var composeNativeOpen by remember { mutableStateOf(false) }

    fun push(content: String, type: NativeMessageType = NativeMessageType.Info) {
        onPushMessage?.invoke(NativeMessageItem(id = 0L, content = content, type = type))
    }

    val openDialogCount = listOf(
        warningOpen,
        successOpen,
        errorOpen,
        asyncOpen,
        maskOpen,
        actionOpen,
        parentMountOpen,
        composeNativeOpen,
    ).count { it }

    DocPageHeader(
        title = "对话框 Dialog",
        subtitle = "执行之前，请确认。",
    )

    DocSection(title = "演示", subtitle = "代码展示为当前卡片实际实现（省略 import）") {
        DocCardGrid(
            cards = {
                listOf(
                    DocDemoCardSpec(
                        title = "基础用法",
                        description = "注入 dialog 来创建一个弹框。Compose 示例使用页面注入的 message 回调展示点击结果。",
                        code = { dialogBasicCode() },
                    ) {
                        DocDemoRow {
                            NativeButton(text = demoText("警告"), onClick = { warningOpen = true })
                            NativeButton(text = demoText("成功"), onClick = { successOpen = true })
                            NativeButton(text = demoText("错误"), onClick = { errorOpen = true })
                        }
                    },
                    DocDemoCardSpec(
                        title = "异步",
                        description = "对话框可以异步。回调期间把 loading 置为 true，并在任务结束后关闭。",
                        code = { dialogAsyncCode() },
                    ) {
                        NativeButton(
                            text = demoText("成功"),
                            onClick = {
                                asyncContent = "点击，倒计时 3 秒"
                                asyncLoading = false
                                asyncOpen = true
                            },
                        )
                    },
                    DocDemoCardSpec(
                        title = "使用组件",
                        description = "有的时候你可能想把它用作一个组件。",
                        code = { dialogComponentCode() },
                    ) {
                        NativeDialogCard(
                            modifier = Modifier.fillMaxWidth(),
                            title = demoText("确认"),
                            content = demoText("你确定？"),
                            negativeText = demoText("不确认"),
                            positiveText = demoText("确认"),
                            onNegativeClick = { push("取消", NativeMessageType.Warning) },
                            onPositiveClick = { push("确认", NativeMessageType.Success) },
                        )
                    },
                    DocDemoCardSpec(
                        title = "点击遮罩",
                        description = "需要用户明确确认时，可以阻止遮罩点击关闭，同时保留遮罩点击事件。",
                        code = { dialogMaskCode() },
                    ) {
                        NativeButton(text = demoText("点击遮罩的事件"), onClick = { maskOpen = true })
                    },
                    DocDemoCardSpec(
                        title = "自定义 Action",
                        description = "有的时候你想自定义 action 和 content。",
                        code = { dialogActionCode() },
                    ) {
                        NativeButton(text = demoText("使用渲染函数"), onClick = { actionOpen = true })
                    },
                    DocDemoCardSpec(
                        title = "访问全部 Dialog 实例",
                        description = "Compose 没有 Vue 的 Ref；这里展示当前页面受控 Dialog 实例数量。",
                        code = { dialogReactiveListCode() },
                    ) {
                        Text(
                            text = demoText("当前页面中共有 {count} 个对话框。", mapOf("count" to openDialogCount)),
                            color = NativeThemeDefaults.palette.text,
                            fontSize = 14.sp,
                        )
                    },
                    DocDemoCardSpec(
                        title = "父级容器挂载",
                        description = "使用 mountTarget=Parent 将遮罩和对话框限制在父级有界容器内。",
                        code = { dialogParentMountCode() },
                        titleKey = "demo.pages.dialog.parentMount.title",
                        descriptionKey = "demo.pages.dialog.parentMount.description",
                    ) {
                        val locale = NativeThemeDefaults.locale
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(NativeThemeDefaults.palette.cardAlt),
                        ) {
                            Box(Modifier.padding(16.dp)) {
                                NativeButton(
                                    text = locale.demoMessage(
                                        key = "demo.pages.dialog.parentMount.open",
                                        fallback = "打开页面内对话框",
                                    ),
                                    onClick = { parentMountOpen = true },
                                )
                            }
                            NativeDialog(
                                show = parentMountOpen,
                                mountTarget = NativeDialogMountTarget.Parent,
                                type = NativeDialogType.Warning,
                                title = locale.demoMessage(
                                    key = "demo.pages.dialog.parentMount.dialogTitle",
                                    fallback = "页面内确认",
                                ),
                                content = locale.demoMessage(
                                    key = "demo.pages.dialog.parentMount.dialogContent",
                                    fallback = "遮罩只覆盖当前父级容器。",
                                ),
                                positiveText = locale.dialogConfirmText,
                                negativeText = locale.dialogCancelText,
                                onConfirm = { parentMountOpen = false },
                                onCancel = { parentMountOpen = false },
                                onDismissRequest = { parentMountOpen = false },
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "Compose 原生对话框",
                        description = "使用 Compose Desktop DialogWindow 承载，内部仍渲染 Native UI 风格的 Dialog 卡片。",
                        code = { dialogComposeNativeCode() },
                    ) {
                        NativeButton(text = demoText("打开 Compose 原生对话框"), tone = NativeButtonTone.Success) {
                            composeNativeOpen = true
                        }
                    },
                )
            },
        )
    }

    DocApiSection(
        title = "NativeDialog API",
        rows = listOf(
            DocApiRow("show", "Boolean", "-", "是否显示弹窗；对应 DialogProvider 创建后的可见状态"),
            DocApiRow("mode", "NativeDialogMode", "InWindow", "弹窗承载方式；InWindow 在当前窗口内弹出，ComposeNative 使用 Compose Desktop DialogWindow，ScreenCentered 为旧别名"),
            DocApiRow(
                "mountTarget",
                "NativeDialogMountTarget",
                "Window",
                "挂载边界：Window 使用独立 Popup 覆盖窗口；Parent 在父级有界 Box 内渲染。",
                descriptionKey = "demo.pages.dialog.api.mountTarget",
            ),
            DocApiRow("type", "NativeDialogType", "Default", "类型：Default / Info / Success / Warning / Error"),
            DocApiRow("title", "String?", "null", "标题；对应 title"),
            DocApiRow("content", "String?", "null", "正文；对应 content"),
            DocApiRow("positiveText", "String?", "null", "确认按钮文案；不传则不显示确认按钮"),
            DocApiRow("negativeText", "String?", "null", "取消按钮文案；不传则不显示取消按钮"),
            DocApiRow("confirmText / cancelText", "String?", "null", "兼容旧 Compose API；分别映射到 positiveText / negativeText"),
            DocApiRow("closable", "Boolean?", "null", "是否显示右上角关闭按钮；null 时读取全局 Dialog 默认，最终默认 true"),
            DocApiRow("closeOnEsc", "Boolean?", "null", "是否允许 ESC 关闭；null 时读取全局 Dialog 默认，最终默认 true"),
            DocApiRow("maskClosable", "Boolean?", "null", "是否允许点击遮罩关闭；优先级高于 closeOnClickOutside，最终默认 true"),
            DocApiRow("loading", "Boolean", "false", "确认按钮 loading 状态"),
            DocApiRow("bordered", "Boolean", "false", "是否显示边框"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示类型图标"),
            DocApiRow("iconPlacement", "NativeDialogIconPlacement", "Left", "图标位置：Left / Top"),
            DocApiRow("modifier", "Modifier", "Modifier", "弹窗卡片修饰符"),
            DocApiRow(
                "style",
                "NativeDialogStyle",
                "NativeDialogStyle()",
                "为 root/mask/panel/icon/header/content/action/positiveButton/negativeButton/close 提供状态样式。",
                descriptionKey = "demo.customization.api.dialog.style",
            ),
            DocApiRow(
                "interactions",
                "NativeDialogInteractions",
                "NativeDialogInteractions()",
                "内置关闭与按钮回调先执行，再派发命中 part 与 Dialog root；Popup 使用独立 Inspector root。",
                descriptionKey = "demo.customization.api.dialog.interactions",
            ),
        ),
        eventRows = listOf(
            DocApiRow("onPositiveClick", "() -> Boolean", "null", "确认点击回调；返回 false 可阻止后续 onConfirm"),
            DocApiRow("onNegativeClick", "() -> Boolean", "null", "取消点击回调；返回 false 可阻止后续 onCancel"),
            DocApiRow("onClose", "() -> Boolean", "null", "右上角关闭回调；返回 false 可阻止关闭请求"),
            DocApiRow("onMaskClick", "() -> Unit", "null", "点击遮罩后的回调"),
            DocApiRow("onEsc", "() -> Unit", "null", "按下 ESC 后的回调"),
            DocApiRow("onConfirm", "() -> Unit", "null", "确认后的状态更新回调；兼容旧 Compose API"),
            DocApiRow("onCancel", "() -> Unit", "null", "取消后的状态更新回调；兼容旧 Compose API"),
            DocApiRow("onDismissRequest", "(() -> Unit)?", "null", "关闭请求回调，未传时回落到 onCancel"),
        ),
    )

    DocApiSection(
        title = "NativeDialogCard Slots",
        rows = listOf(
            DocApiRow("header", "@Composable () -> Unit", "null", "标题区域内容，对应 header slot"),
            DocApiRow("body", "@Composable () -> Unit", "null", "正文区域内容，对应 default slot"),
            DocApiRow("icon", "@Composable () -> Unit", "null", "图标区域内容，对应 icon slot"),
            DocApiRow("close", "@Composable () -> Unit", "null", "关闭按钮内容，对应 close slot"),
            DocApiRow("action", "@Composable () -> Unit", "null", "操作区域内容，对应 action slot；存在时替代 positive/negative 按钮"),
        ),
    )

    NativeDialog(
        show = warningOpen,
        type = NativeDialogType.Warning,
        title = demoText("警告"),
        content = demoText("你确定？"),
        positiveText = demoText("确定"),
        negativeText = demoText("不确定"),
        onConfirm = {
            push("确定", NativeMessageType.Success)
            warningOpen = false
        },
        onCancel = {
            push("不确定", NativeMessageType.Error)
            warningOpen = false
        },
        onDismissRequest = { warningOpen = false },
    )

    NativeDialog(
        show = successOpen,
        type = NativeDialogType.Success,
        title = demoText("成功"),
        content = demoText("厉害"),
        positiveText = demoText("哇"),
        onConfirm = {
            push("耶！", NativeMessageType.Success)
            successOpen = false
        },
        onDismissRequest = { successOpen = false },
    )

    NativeDialog(
        show = errorOpen,
        type = NativeDialogType.Error,
        title = demoText("错误"),
        content = demoText("错了"),
        positiveText = demoText("啊"),
        onConfirm = {
            push("我就知道", NativeMessageType.Success)
            errorOpen = false
        },
        onDismissRequest = { errorOpen = false },
    )

    NativeDialog(
        show = asyncOpen,
        type = NativeDialogType.Success,
        title = demoText("异步"),
        content = demoText(asyncContent),
        positiveText = demoText("确认"),
        loading = asyncLoading,
        onConfirm = {
            if (!asyncLoading) {
                scope.launch {
                    asyncLoading = true
                    delay(1000)
                    asyncContent = "倒计时 2 秒"
                    delay(1000)
                    asyncContent = "倒计时 1 秒"
                    delay(1000)
                    asyncContent = "倒计时 0 秒"
                    delay(250)
                    asyncLoading = false
                    asyncOpen = false
                }
            }
        },
        onDismissRequest = {
            if (!asyncLoading) asyncOpen = false
        },
    )

    NativeDialog(
        show = maskOpen,
        type = NativeDialogType.Success,
        title = demoText("关闭"),
        content = demoText("你确定？"),
        positiveText = demoText("确定"),
        negativeText = demoText("不确定"),
        maskClosable = false,
        onMaskClick = { push("不能关闭", NativeMessageType.Success) },
        onEsc = { push("通过 esc 关闭", NativeMessageType.Success) },
        onConfirm = { maskOpen = false },
        onCancel = { maskOpen = false },
        onDismissRequest = { maskOpen = false },
    )

    NativeDialog(
        show = actionOpen,
        type = NativeDialogType.Warning,
        title = demoText("使用渲染函数"),
        iconPlacement = NativeDialogIconPlacement.Left,
        body = {
            Text(
                text = demoText("Content"),
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 14.sp,
            )
        },
        action = {
            Text(
                text = demoText("Action"),
                color = NativeThemeDefaults.palette.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        },
        onDismissRequest = { actionOpen = false },
    )

    NativeDialog(
        show = composeNativeOpen,
        mode = NativeDialogMode.ComposeNative,
        type = NativeDialogType.Info,
        title = demoText("Compose 原生对话框"),
        content = demoText("使用 Compose Desktop DialogWindow 承载，卡片样式仍和 Native UI Dialog 一致。"),
        positiveText = demoText("确认"),
        negativeText = demoText("取消"),
        onConfirm = { composeNativeOpen = false },
        onCancel = { composeNativeOpen = false },
        onDismissRequest = { composeNativeOpen = false },
    )
}

private fun dialogBasicCode(): String = """
    // Compose 页面通过 onPushMessage 使用全局 message host。
    NativeButton(text = "警告", onClick = { warningOpen = true })

    NativeDialog(
        show = warningOpen,
        type = NativeDialogType.Warning,
        title = "警告",
        content = "你确定？",
        positiveText = "确定",
        negativeText = "不确定",
        onConfirm = {
            push("确定", NativeMessageType.Success)
            warningOpen = false
        },
        onCancel = {
            push("不确定", NativeMessageType.Error)
            warningOpen = false
        }
    )
""".trimIndent()

private fun dialogAsyncCode(): String = """
    NativeDialog(
        show = asyncOpen,
        type = NativeDialogType.Success,
        title = "异步",
        content = asyncContent,
        positiveText = "确认",
        loading = asyncLoading,
        onConfirm = {
            // 返回 Promise 的语义在 Compose 中映射为协程 + loading 受控。
            scope.launch {
                asyncLoading = true
                delay(1000)
                asyncContent = "倒计时 2 秒"
                delay(1000)
                asyncContent = "倒计时 1 秒"
                delay(1000)
                asyncOpen = false
                asyncLoading = false
            }
        }
    )
""".trimIndent()

private fun dialogComponentCode(): String = """
    NativeDialogCard(
        title = "确认",
        content = "你确定？",
        negativeText = "不确认",
        positiveText = "确认",
        onNegativeClick = { push("取消", NativeMessageType.Warning) },
        onPositiveClick = { push("确认", NativeMessageType.Success) }
    )
""".trimIndent()

private fun dialogMaskCode(): String = """
    NativeDialog(
        show = maskOpen,
        type = NativeDialogType.Success,
        title = "关闭",
        content = "你确定？",
        positiveText = "确定",
        negativeText = "不确定",
        maskClosable = false,
        onMaskClick = { push("不能关闭", NativeMessageType.Success) },
        onEsc = { push("通过 esc 关闭", NativeMessageType.Success) },
        onConfirm = { maskOpen = false },
        onCancel = { maskOpen = false }
    )
""".trimIndent()

private fun dialogActionCode(): String = """
    NativeDialog(
        show = actionOpen,
        type = NativeDialogType.Warning,
        title = "使用渲染函数",
        body = { Text("Content") },
        // action slot 存在时会替代 positiveText / negativeText 按钮。
        action = { Text("Action") },
        onDismissRequest = { actionOpen = false }
    )
""".trimIndent()

private fun dialogReactiveListCode(): String = """
    val openDialogCount = listOf(
        warningOpen,
        successOpen,
        errorOpen,
        asyncOpen,
        maskOpen,
        actionOpen
    ).count { it }

    Text("当前页面中共有 ${'$'}openDialogCount 个对话框。")
""".trimIndent()

private fun dialogParentMountCode(): String = """
    Box(Modifier.fillMaxWidth().height(220.dp)) {
        NativeButton(
            text = "打开页面内对话框",
            onClick = { parentMountOpen = true }
        )
        NativeDialog(
            show = parentMountOpen,
            mountTarget = NativeDialogMountTarget.Parent,
            type = NativeDialogType.Warning,
            title = "页面内确认",
            content = "遮罩只覆盖当前父级容器。",
            positiveText = "确认",
            negativeText = "取消",
            onConfirm = { parentMountOpen = false },
            onCancel = { parentMountOpen = false },
            onDismissRequest = { parentMountOpen = false }
        )
    }
""".trimIndent()

private fun dialogComposeNativeCode(): String = """
    // 使用 Compose Desktop 原生 DialogWindow 承载。
    // 视觉内容仍由 NativeDialogCard 渲染，所以样式和 Native UI Dialog 保持一致。
    NativeDialog(
        show = composeNativeOpen,
        mode = NativeDialogMode.ComposeNative,
        type = NativeDialogType.Info,
        title = "Compose 原生对话框",
        content = "使用 Compose Desktop DialogWindow 承载，卡片样式仍和 Native UI Dialog 一致。",
        positiveText = "确认",
        negativeText = "取消",
        onConfirm = { composeNativeOpen = false },
        onCancel = { composeNativeOpen = false }
    )
""".trimIndent()
