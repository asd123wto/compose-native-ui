package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val R4FeedbackAccent = Color(0xFF0F766E)
private val R4FeedbackAccentSoft = Color(0x1A14B8A6)

@Composable
private fun r4FeedbackCustomizationCard(
    componentKey: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = { customizationScopedTokenCode(code) },
        titleKey = "demo.customization.$componentKey.card.title",
        descriptionKey = "demo.customization.$componentKey.card.description",
    ) {
        CustomizationDemoBlock(
            title = locale.demoMessage(
                "demo.customization.$componentKey.demo.title",
                fallback = "反馈部件样式与事件",
            ),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "内置行为先执行，再派发命中 part 与组件 root。",
            ),
            content = { CustomizationScopedTokenDemo(content = content) },
        )
    }
}

@Composable
private fun R4FeedbackStatus(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = text,
        color = palette.textMuted,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

private fun r4FeedbackPartModifier(active: Boolean): Modifier = Modifier
    .background(if (active) R4FeedbackAccentSoft else Color.Transparent, RoundedCornerShape(5.dp))
    .border(
        width = if (active) 2.dp else 1.dp,
        color = R4FeedbackAccent.copy(alpha = if (active) 0.9f else 0.35f),
        shape = RoundedCornerShape(5.dp),
    )

@Composable
internal fun alertCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "alert",
    title = "Alert 个性化",
    description = "root/icon/header/content/close 都可样式化并接收语义事件。",
    code = "NativeAlert(style = NativeAlertStyle(header = ...), interactions = NativeAlertInteractions(close = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeAlert(
        title = "Deployment ready",
        closable = true,
        type = NativeAlertType.Success,
        style = NativeAlertStyle(
            header = NativeAlertPartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeAlertInteractions(
            root = NativeInteractions(onClick = { status = "root" }),
            close = NativeInteractions(onClick = { status = "close -> root" }),
        ),
    ) { Text("The release passed all checks.") }
    R4FeedbackStatus(status)
}

@Composable
internal fun dialogCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "dialog",
    title = "Dialog 个性化",
    description = "面板、正文、action 与按钮保持 built-in -> part -> root 的事件顺序。",
    code = "NativeDialogCard(style = NativeDialogStyle(content = ...), interactions = NativeDialogInteractions(positiveButton = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeDialogCard(
        title = "Publish changes?",
        content = "This action updates the shared environment.",
        positiveText = "Publish",
        negativeText = "Cancel",
        style = NativeDialogStyle(
            content = NativeDialogPartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeDialogInteractions(
            root = NativeInteractions(onClick = { status = "root" }),
            positiveButton = NativeInteractions(onClick = { status = "positive -> root" }),
            negativeButton = NativeInteractions(onClick = { status = "negative -> root" }),
        ),
    )
    R4FeedbackStatus(status)
}

@Composable
internal fun drawerCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "drawer",
    title = "Drawer 个性化",
    description = "Window Popup 使用独立 Inspector root；内容 anatomy 与当前 Drawer 实例绑定。",
    code = "NativeDrawer(show = show, style = NativeDrawerStyle(panel = ...), interactions = NativeDrawerInteractions(mask = ...)) { ... }",
) {
    var show by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("waiting") }
    NativeButton(text = "Open drawer", onClick = { show = true })
    NativeDrawer(
        show = show,
        width = 340.dp,
        resizable = true,
        onUpdateShow = { show = it },
        style = NativeDrawerStyle(
            header = NativeDrawerPartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeDrawerInteractions(
            root = NativeInteractions(onClick = { status = "root" }),
            mask = NativeInteractions(onClick = { status = "mask -> root" }),
            close = NativeInteractions(onClick = { status = "close -> root" }),
        ),
    ) {
        NativeDrawerContent(title = "Release details", closable = true) {
            Text("Inspect header, content, close, panel, mask and resizer parts.")
        }
    }
    R4FeedbackStatus(status)
}

@Composable
internal fun messageCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "message",
    title = "Message 个性化",
    description = "消息 part resolver 可读取稳定 messageId，敏感正文不会进入 Inspector 属性。",
    code = "NativeMessage(style = NativeMessageStyle(content = ...), interactions = NativeMessageInteractions(close = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeMessage(
        content = "Backup completed",
        title = "Workspace",
        closable = true,
        durationMillis = 0L,
        inspectionKey = 42L,
        style = NativeMessageStyle(
            content = NativeMessagePartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeMessageInteractions(
            root = NativeMessagePartInteractions { scope ->
                NativeInteractions(onClick = { status = "root id=${scope.messageId}" })
            },
            close = NativeMessagePartInteractions { scope ->
                NativeInteractions(onClick = { status = "close id=${scope.messageId}" })
            },
        ),
    )
    R4FeedbackStatus(status)
}

@Composable
internal fun modalCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "modal",
    title = "Modal 个性化",
    description = "Card/Dialog/None 预设统一归属 NativeModal，并保留命令式 modalId。",
    code = "NativeModal(show = show, style = NativeModalStyle(panel = ...), interactions = NativeModalInteractions(close = ...))",
) {
    var show by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("waiting") }
    NativeButton(text = "Open modal", onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Card,
        title = "Review release",
        text = "The panel, header, content and close parts belong to this modal.",
        onUpdateShow = { show = it },
        style = NativeModalStyle(
            header = NativeModalPartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeModalInteractions(
            root = NativeModalPartInteractions { NativeInteractions(onClick = { status = "root" }) },
            close = NativeModalPartInteractions { NativeInteractions(onClick = { status = "close -> root" }) },
        ),
    )
    R4FeedbackStatus(status)
}

@Composable
internal fun notificationCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "notification",
    title = "Notification 个性化",
    description = "通知 resolver 获得 notificationId，title/content 等敏感文本不写入 Inspector 属性。",
    code = "NativeNotification(item.copy(style = ..., interactions = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    val item = remember {
        NativeNotificationItem(
            id = 73L,
            title = "Build finished",
            description = "Desktop and Web artifacts are ready.",
            durationMillis = 0L,
            closable = true,
        )
    }
    NativeNotification(
        item = item,
        animateVisibility = false,
        style = NativeNotificationStyle(
            header = NativeNotificationPartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeNotificationInteractions(
            root = NativeNotificationPartInteractions { scope ->
                NativeInteractions(onClick = { status = "root id=${scope.notificationId}" })
            },
            close = NativeNotificationPartInteractions { scope ->
                NativeInteractions(onClick = { status = "close id=${scope.notificationId}" })
            },
        ),
    )
    R4FeedbackStatus(status)
}

@Composable
internal fun loadingBarCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "loading-bar",
    title = "LoadingBar 个性化",
    description = "命令式加载条在可见期间登记 root/bar，完成并淡出后自动注销。",
    code = "NativeLoadingBarProvider(loadingBarStyle = NativeLoadingBarStyle(bar = ...), interactions = NativeLoadingBarInteractions(bar = ...))",
) {
    val state = rememberNativeLoadingBarState()
    var status by remember { mutableStateOf("waiting") }
    Box(modifier = Modifier.fillMaxWidth().height(92.dp)) {
        NativeLoadingBarHost(
            state = state,
            style = NativeLoadingBarStyle(
                bar = NativeLoadingBarPartStyle { r4FeedbackPartModifier(it.hovered) },
            ),
            interactions = NativeLoadingBarInteractions(
                bar = NativeInteractions(onClick = { status = "bar -> root" }),
                root = NativeInteractions(onClick = { status = "root" }),
            ),
        )
        Row(
            modifier = Modifier.padding(top = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeButton(text = "Start", onClick = state::start)
            NativeButton(text = "Finish", onClick = state::finish)
            NativeButton(text = "Error", onClick = state::error)
        }
    }
    R4FeedbackStatus(status)
}

@Composable
internal fun spinCustomizationCard(): DocDemoCardSpec = r4FeedbackCustomizationCard(
    componentKey = "spin",
    title = "Spin 个性化",
    description = "content/overlay/indicator/description 暴露真实 loading 与 delayed 状态。",
    code = "NativeSpin(show = spinning, style = NativeSpinStyle(indicator = ...), interactions = NativeSpinInteractions(indicator = ...)) { ... }",
) {
    var spinning by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("waiting") }
    NativeButton(text = if (spinning) "Stop" else "Start", onClick = { spinning = !spinning })
    NativeSpin(
        show = spinning,
        description = "Synchronizing",
        style = NativeSpinStyle(
            indicator = NativeSpinPartStyle { r4FeedbackPartModifier(it.hovered) },
        ),
        interactions = NativeSpinInteractions(
            root = NativeInteractions(onClick = { status = "root" }),
            indicator = NativeInteractions(onClick = { status = "indicator -> root" }),
        ),
        content = {
            Text(
                "Editable workspace content",
                modifier = Modifier.fillMaxWidth().padding(24.dp),
            )
        },
    )
    R4FeedbackStatus(status)
}
