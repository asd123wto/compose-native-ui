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
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.theme.*

private fun modalDemoTitleKey(id: String): String = "demo.modal.demos.$id.title"

private fun modalDemoDescriptionKey(id: String): String = "demo.modal.demos.$id.description"

private fun modalApiSectionKey(id: String): String = "demo.modal.apiSections.$id"

@Composable
private fun modalText(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.modal.$key", fallback = fallback)
}

private fun modalApiRow(
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.modal.api.$section.$key",
)

@Composable
fun ModalPageAdvanced() {
    DocPageHeader(
        title = "模态框 Modal",
        subtitle = "它会弹出来，然后给你看点东西。",
    )

    NativeAlert(
        title = modalText("notice.title", "使用前提"),
        type = NativeAlertType.Warning,
        bordered = false,
        text = modalText(
            "notice.content",
            "如果你想通过 useNativeModal() 使用命令式 Modal，需要把调用方放在 NativeModalProvider 内部。",
        ),
    )

    DocSection(title = modalText("section.demos", "演示")) {
        DocCardGrid(
            cards = {
                listOf(
                    modalCard("basic", "基础用法", "模态框的基础用法，你可以把任何东西放进去，比如一个卡片。", modalBasicCode()) {
                        ModalBasicDemo()
                    },
                    modalCard("contentScrollable", "内容滚动", "使用 Card 预设时，开启 contentScrollable 可以让滚动仅发生在内容区域。", modalContentScrollableCode()) {
                        ModalContentScrollableDemo()
                    },
                    modalCard("reactive", "命令式 API", "使用 NativeModalProvider 和 useNativeModal().create() 创建模态框。", modalReactiveCode()) {
                        ModalReactiveDemo()
                    },
                    modalCard("controlled", "受控显示", "模态框的显示可以是受控的。", modalControlledCode()) {
                        ModalControlledDemo()
                    },
                    modalCard("maskClosable", "遮罩关闭", "maskClosable=false 时点击遮罩只触发事件，不会关闭。", modalMaskClosableCode()) {
                        ModalMaskClosableDemo()
                    },
                    modalCard("customPosition", "调整位置", "通过 position 设置 Modal 在窗口中的固定位置。", modalCustomPositionCode()) {
                        ModalCustomPositionDemo()
                    },
                    modalCard("parentMount", "父级容器挂载", "使用 mountTarget=Parent 将遮罩、定位和拖拽边界限制在父级有界容器内。", modalParentMountCode()) {
                        ModalParentMountDemo()
                    },
                    modalCard("presetCard", "使用 Card 预设", "Card 预设复用 NativeCard 的 header、footer、segmented 与滚动能力。", modalPresetCardCode()) {
                        ModalPresetCardDemo()
                    },
                    modalCard("presetDialog", "使用 Dialog 预设", "Dialog/Confirm 预设复用 NativeDialogCard 的按钮和状态图标。", modalPresetDialogCode()) {
                        ModalPresetDialogDemo()
                    },
                    modalCard("presetDialogSlot", "使用 Dialog 预设的插槽", "header、body 和 action slot 会随着预设变动。", modalPresetDialogSlotCode()) {
                        ModalPresetDialogSlotDemo()
                    },
                    modalCard("transformOrigin", "变换原点", "默认 Mouse 会从最近一次点击位置缩放；Center 固定从中心缩放。", modalTransformOriginCode()) {
                        ModalTransformOriginDemo()
                    },
                    modalCard("draggable", "可拖拽", "draggable=true 时，Card/Dialog 预设可通过标题区拖拽；无预设时使用 scope.draggableModifier。", modalDraggableCode()) {
                        ModalDraggableDemo()
                    },
                    modalCard("maskVisible", "不显示遮罩层", "showMask=false 时 Modal 像悬浮窗，不拦截底层页面。", modalMaskVisibleCode()) {
                        ModalMaskVisibleDemo()
                    },
                    modalCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.modal 覆盖遮罩、文字色和阴影。", modalThemeCode()) {
                        ModalThemeDemo()
                    },
                )
            },
        )
    }

    ModalApiSections()
}

private fun modalCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = modalDemoTitleKey(id),
    descriptionKey = modalDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun ModalBasicDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(show = show, onUpdateShow = { show = it }) {
        NativeCard(
            modifier = Modifier.fillMaxWidth(),
            title = modalText("samples.modalTitle", "模态框"),
            bordered = false,
            size = NativeCardSize.Huge,
            headerExtra = { Text(modalText("samples.oh", "噢！")) },
            footer = { Text(modalText("samples.footer", "尾部")) },
        ) {
            Text(modalText("samples.content", "内容"))
        }
    }
}

@Composable
private fun ModalContentScrollableDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.open", "打开"), onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Card,
        title = "Content Scrollable",
        width = 600.dp,
        contentScrollable = true,
        contentHeight = 280.dp,
        segmented = NativeCardSegmented(content = NativeCardSegment.Line, footer = NativeCardSegment.Line),
        footer = { Text(modalText("samples.fixedFooter", "固定在底部的操作区")) },
        onUpdateShow = { show = it },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(30) { index ->
                Text(
                    text = modalText("samples.scrollLine", "第 {index} 行内容，只有这里会滚动。").replace("{index}", "${index + 1}"),
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun ModalReactiveDemo() {
    NativeModalProvider(modifier = Modifier.fillMaxWidth()) {
        ModalReactiveButtons()
    }
}

@Composable
private fun ModalReactiveButtons() {
    val modal = useNativeModal()
    val scope = rememberCoroutineScope()
    val dialogPresetTitle = modalText("samples.dialogPresetTitle", "Dialog 预设")
    val cardPresetTitle = modalText("samples.cardPresetTitle", "Card 预设")
    val contentText = modalText("samples.content", "内容")
    NativeSpace(wrap = true) {
        NativeButton(text = modalText("samples.dialogPreset", "来吧 Dialog")) {
            val reactive = modal.create(
                NativeModalOptions(
                    preset = NativeModalPreset.Dialog,
                    title = dialogPresetTitle,
                    content = contentText,
                ),
            )
            scope.launch {
                delay(3000)
                reactive.destroy()
            }
        }
        NativeButton(text = modalText("samples.cardPreset", "来吧 Card")) {
            var reactive: xyz.labmem.compose.nativeui.components.NativeModalReactive? = null
            reactive = modal.create(
                NativeModalOptions(
                    preset = NativeModalPreset.Card,
                    title = cardPresetTitle,
                    content = contentText,
                    width = 400.dp,
                    footer = {
                        NativeButton(text = modalText("samples.close", "关闭"), tone = NativeButtonTone.Primary) {
                            reactive?.destroy()
                        }
                    },
                ),
            )
        }
        NativeButton(text = modalText("samples.anything", "来吧 随便啥")) {
            var reactive: xyz.labmem.compose.nativeui.components.NativeModalReactive? = null
            reactive = modal.create(
                NativeModalOptions(
                    preset = NativeModalPreset.None,
                    width = 400.dp,
                    body = {
                        val palette = NativeThemeDefaults.palette
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.card, RoundedCornerShape(4.dp))
                                .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                                .padding(18.dp),
                        ) {
                            NativeSpace {
                                Text(modalText("samples.anythingContent", "随便啥"))
                                NativeButton(text = modalText("samples.close", "关闭"), tone = NativeButtonTone.Primary) {
                                    reactive?.destroy()
                                }
                            }
                        }
                    },
                ),
            )
        }
    }
}

@Composable
private fun ModalControlledDemo() {
    var show by remember { mutableStateOf(false) }
    var timeout by remember { mutableIntStateOf(6000) }
    LaunchedEffect(show) {
        if (!show) return@LaunchedEffect
        timeout = 6000
        while (timeout > 0 && show) {
            delay(1000)
            timeout -= 1000
        }
        if (show && timeout <= 0) show = false
    }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(show = show, onUpdateShow = { show = it }) {
        NativeCard(
            title = modalText("samples.modalTitle", "模态框"),
            bordered = false,
            size = NativeCardSize.Huge,
        ) {
            Text(modalText("samples.countdown", "倒计时 {seconds} 秒").replace("{seconds}", "${timeout / 1000}"))
        }
    }
}

@Composable
private fun ModalMaskClosableDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Dialog,
        title = modalText("samples.confirm", "确认"),
        text = modalText("samples.areYouSure", "你确认?"),
        positiveText = modalText("samples.confirm", "确认"),
        negativeText = modalText("samples.cancel", "算了"),
        maskClosable = false,
        onPositiveClick = {
            show = false
            false
        },
        onNegativeClick = {
            show = false
            false
        },
        onUpdateShow = { show = it },
    )
}

@Composable
private fun ModalCustomPositionDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(
        show = show,
        position = NativeModalPosition(right = 100.dp, bottom = 100.dp),
        onUpdateShow = { show = it },
    ) {
        NativeCard(
            title = modalText("samples.modalTitle", "模态框"),
            bordered = false,
            size = NativeCardSize.Huge,
            headerExtra = { Text(modalText("samples.oh", "噢！")) },
            footer = { Text(modalText("samples.footer", "尾部")) },
        ) {
            Text(modalText("samples.content", "内容"))
        }
    }
}

@Composable
private fun ModalParentMountDemo() {
    var show by remember { mutableStateOf(false) }
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(palette.cardAlt, RoundedCornerShape(4.dp))
            .border(1.dp, palette.border, RoundedCornerShape(4.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(modalText("samples.parentViewport", "这个区域是 Modal 的父级视口。"))
            NativeButton(text = modalText("samples.open", "打开"), onClick = { show = true })
        }
        NativeModal(
            show = show,
            preset = NativeModalPreset.Card,
            mountTarget = NativeModalMountTarget.Parent,
            title = modalText("samples.parentModalTitle", "父级容器 Modal"),
            width = 360.dp,
            transformOrigin = NativeModalTransformOrigin.Center,
            onUpdateShow = { show = it },
        ) {
            Text(modalText("samples.parentModalContent", "遮罩和面板不会超出这个容器。"))
        }
    }
}

@Composable
private fun ModalPresetCardDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Card,
        title = modalText("samples.cardPresetTitleCn", "卡片预设"),
        width = 600.dp,
        segmented = NativeCardSegmented(content = NativeCardSegment.Soft, footer = NativeCardSegment.Soft),
        headerExtra = { Text(modalText("samples.ohShort", "噢!")) },
        footer = { Text(modalText("samples.footer", "尾部")) },
        onUpdateShow = { show = it },
    ) {
        Text(modalText("samples.content", "内容"))
    }
}

@Composable
private fun ModalPresetDialogDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Dialog,
        title = modalText("samples.confirm", "确认"),
        text = modalText("samples.areYouSure", "你确认?"),
        positiveText = modalText("samples.confirm", "确认"),
        negativeText = modalText("samples.cancel", "算了"),
        dialogType = NativeDialogType.Warning,
        onPositiveClick = {
            show = false
            false
        },
        onNegativeClick = {
            show = false
            false
        },
        onUpdateShow = { show = it },
    )
}

@Composable
private fun ModalPresetDialogSlotDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.comeOn", "来吧"), onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Dialog,
        title = "Dialog",
        header = { Text(modalText("samples.title", "标题")) },
        action = { Text(modalText("samples.action", "操作")) },
        onUpdateShow = { show = it },
    ) {
        Text(modalText("samples.content", "内容"))
    }
}

@Composable
private fun ModalTransformOriginDemo() {
    var mouseShow by remember { mutableStateOf(false) }
    var centerShow by remember { mutableStateOf(false) }
    NativeSpace {
        NativeButton(text = modalText("samples.mouseOrigin", "点击点"), onClick = { mouseShow = true })
        NativeButton(text = modalText("samples.centerOrigin", "中心"), onClick = { centerShow = true })
    }
    NativeModal(
        show = mouseShow,
        onUpdateShow = { mouseShow = it },
    ) {
        NativeCard(
            title = modalText("samples.mouseOrigin", "点击点"),
            bordered = false,
            size = NativeCardSize.Huge,
            headerExtra = { Text(modalText("samples.fine", "行")) },
            footer = { Text(modalText("samples.notBad", "不错")) },
        ) {
            Text(modalText("samples.can", "可以"))
        }
    }
    NativeModal(
        show = centerShow,
        transformOrigin = NativeModalTransformOrigin.Center,
        onUpdateShow = { centerShow = it },
    ) {
        NativeCard(
            title = modalText("samples.centerOrigin", "中心"),
            bordered = false,
            size = NativeCardSize.Huge,
            headerExtra = { Text(modalText("samples.fine", "行")) },
            footer = { Text(modalText("samples.notBad", "不错")) },
        ) {
            Text(modalText("samples.can", "可以"))
        }
    }
}

@Composable
private fun ModalDraggableDemo() {
    var cardOpen by remember { mutableStateOf(false) }
    var dialogOpen by remember { mutableStateOf(false) }
    var rawOpen by remember { mutableStateOf(false) }
    var floatOpen by remember { mutableStateOf(false) }
    NativeSpace(wrap = true) {
        NativeButton(text = modalText("samples.cardPresetLower", "card 预设"), onClick = { cardOpen = true })
        NativeButton(text = modalText("samples.dialogPresetLower", "dialog 预设"), onClick = { dialogOpen = true })
        NativeButton(text = modalText("samples.noPreset", "无预设"), onClick = { rawOpen = true })
        NativeButton(text = modalText("samples.floatingWindow", "悬浮窗"), onClick = { floatOpen = true })
    }
    NativeModal(
        show = cardOpen,
        preset = NativeModalPreset.Card,
        title = modalText("samples.cardDraggable", "card 预设拖拽"),
        width = 800.dp,
        draggable = true,
        onUpdateShow = { cardOpen = it },
    ) {
        DraggableLines()
    }
    NativeModal(
        show = dialogOpen,
        preset = NativeModalPreset.Dialog,
        title = modalText("samples.dialogDraggable", "dialog 预设拖拽"),
        text = modalText("samples.meaningless", "无意义的内容...."),
        width = 800.dp,
        draggable = true,
        onUpdateShow = { dialogOpen = it },
    )
    NativeModal(
        show = rawOpen,
        width = 800.dp,
        draggable = true,
        onUpdateShow = { rawOpen = it },
    ) {
        NativeCard {
            Text(
                text = modalText("samples.dragMe", "点我拖拽"),
                modifier = draggableModifier.fillMaxWidth().padding(12.dp),
            )
            Text(modalText("samples.meaningless", "无意义的内容...."))
        }
    }
    NativeModal(
        show = floatOpen,
        preset = NativeModalPreset.Card,
        title = modalText("samples.floatingWindow", "悬浮窗"),
        width = 800.dp,
        showMask = false,
        draggable = true,
        dragBounds = NativeModalDragBounds.None,
        onUpdateShow = { floatOpen = it },
    ) {
        Text(modalText("samples.floatingWindow", "悬浮窗"))
    }
}

@Composable
private fun ModalMaskVisibleDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = modalText("samples.floatingWindowButton", "来个悬浮窗"), onClick = { show = true })
    NativeModal(
        show = show,
        preset = NativeModalPreset.Card,
        title = modalText("samples.floatingWindow", "悬浮窗"),
        width = 800.dp,
        showMask = false,
        draggable = true,
        onUpdateShow = { show = it },
    ) {
        Text(modalText("samples.floatingWindow", "悬浮窗"))
    }
}

@Composable
private fun ModalThemeDemo() {
    var show by remember { mutableStateOf(false) }
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    modal = { tokens ->
                        tokens.copy(
                            maskColor = Color(0xFF102A43).copy(alpha = 0.46f),
                            boxShadow = Color(0xFF102A43).copy(alpha = 0.36f),
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeButton(text = modalText("samples.open", "打开"), onClick = { show = true })
        NativeModal(
            show = show,
            preset = NativeModalPreset.Card,
            title = modalText("samples.themeTitle", "主题覆盖"),
            text = modalText("samples.themeContent", "遮罩和阴影来自 NativeComponentThemeOverrides.modal。"),
            onUpdateShow = { show = it },
        )
    }
}

@Composable
private fun NativeModalScope.DraggableLines() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(10) {
            Text(modalText("samples.meaningless", "无意义的内容..."))
        }
    }
}

@Composable
private fun ModalApiSections() {
    DocApiSection(
        title = "NativeModal Props",
        titleKey = modalApiSectionKey("props"),
        rows = listOf(
            modalApiRow("props", "show", "show", "Boolean", "false", "是否展示 Modal。"),
            modalApiRow("props", "preset", "preset", "NativeModalPreset", "None", "预设内容：None / Card / Dialog / Confirm。"),
            modalApiRow("props", "mountTarget", "mountTarget", "NativeModalMountTarget", "Window", "挂载边界：Window 使用独立 Popup 覆盖窗口；Parent 在父级有界 Box 内渲染。"),
            modalApiRow("props", "showMask", "showMask", "Boolean", "true", "是否显示遮罩层。设为 false 时 Modal 作为悬浮窗，不拦截底层页面。"),
            modalApiRow("props", "maskClosable", "maskClosable", "Boolean", "true", "点击遮罩时是否请求关闭。"),
            modalApiRow("props", "closeOnEsc", "closeOnEsc", "Boolean", "true", "按下 Esc 时是否请求关闭。"),
            modalApiRow("props", "closable", "closable", "Boolean", "true", "是否显示预设内容中的关闭按钮。"),
            modalApiRow("props", "transformOrigin", "transformOrigin", "NativeModalTransformOrigin", "Mouse", "动画缩放原点；Mouse 使用最近一次点击位置，Center 固定从中心缩放。"),
            modalApiRow("props", "width", "width", "Dp", "Dp.Unspecified", "Modal 面板宽度；Card/Raw 默认 600.dp，Dialog 默认 446.dp。"),
            modalApiRow("props", "position", "position", "NativeModalPosition?", "null", "窗口内固定定位，支持 left/top/right/bottom。"),
            modalApiRow("props", "draggable", "draggable", "Boolean", "false", "是否可拖拽。Card/Dialog 预设用标题区拖拽，无预设使用 scope.draggableModifier。"),
            modalApiRow("props", "dragBounds", "dragBounds", "NativeModalDragBounds", "Window", "拖拽边界；None 允许拖出窗口。"),
            modalApiRow("props", "displayDirective", "displayDirective", "NativeModalDisplayDirective", "If", "对应 Naive display-directive；Compose 侧优先保证关闭后不拦截交互。"),
            modalApiRow("props", "autoFocus", "autoFocus", "Boolean", "true", "保留 Naive auto-focus 语义；Compose Desktop 不模拟完整浏览器自动聚焦。"),
            modalApiRow("props", "trapFocus", "trapFocus", "Boolean", "true", "保留 Naive trap-focus 语义；showMask=false 时不会强制焦点锁。"),
            modalApiRow("props", "blockScroll", "blockScroll", "Boolean", "true", "保留 Naive block-scroll 语义；Compose 没有 body 滚动锁等价物。"),
            modalApiRow("props", "zIndex", "zIndex", "Float?", "null", "Naive z-index 兼容语义；当前由 Compose Popup 层级管理。"),
            modalApiRow("props", "cardSize", "cardSize", "NativeCardSize", "Huge", "Card 预设的 NativeCard size。"),
            modalApiRow("props", "bordered", "bordered", "Boolean", "false", "Card/Dialog 预设是否显示内部边框；Modal 外层阴影始终由 Modal 绘制。"),
            modalApiRow("props", "segmented", "segmented", "NativeCardSegmented", "NativeCardSegmented()", "Card 预设的 header/content/footer 分隔配置。"),
            modalApiRow("props", "contentScrollable", "contentScrollable", "Boolean", "false", "Card 预设内容区是否独立滚动。"),
            modalApiRow("props", "contentHeight", "contentHeight", "Dp?", "null", "Card 预设内容区高度，通常与 contentScrollable 搭配。"),
            modalApiRow("props", "dialogType", "dialogType", "NativeDialogType", "Default", "Dialog/Confirm 预设的状态类型。"),
            modalApiRow("props", "showIcon", "showIcon", "Boolean", "true", "Dialog/Confirm 预设是否显示状态图标。"),
            DocApiRow(
                "style",
                "NativeModalStyle",
                "NativeModalStyle()",
                "为 root/mask/panel/header/content/footer/action/close/positiveButton/negativeButton 提供状态样式。",
                descriptionKey = "demo.customization.api.modal.style",
            ),
            DocApiRow(
                "interactions",
                "NativeModalInteractions",
                "NativeModalInteractions()",
                "resolver 可读取 modalId；预设内置行为先执行，再派发命中 part 与 Modal root。",
                descriptionKey = "demo.customization.api.modal.interactions",
            ),
        ),
        eventRows = listOf(
            modalApiRow("events", "onUpdateShow", "onUpdateShow", "(Boolean) -> Unit", "null", "Modal 请求更新显示状态时触发。"),
            modalApiRow("events", "onClose", "onClose", "() -> Boolean", "null", "点击关闭按钮时触发；返回 false 阻止关闭。"),
            modalApiRow("events", "onPositiveClick", "onPositiveClick", "() -> Boolean", "null", "Dialog/Confirm 确认按钮点击；返回 false 阻止关闭。"),
            modalApiRow("events", "onNegativeClick", "onNegativeClick", "() -> Boolean", "null", "Dialog/Confirm 取消按钮点击；返回 false 阻止关闭。"),
            modalApiRow("events", "onMaskClick", "onMaskClick", "() -> Unit", "null", "点击遮罩时触发。"),
            modalApiRow("events", "onEsc", "onEsc", "() -> Unit", "null", "按下 Esc 时触发。"),
            modalApiRow("events", "onAfterEnter", "onAfterEnter", "() -> Unit", "null", "进入动画结束后触发。"),
            modalApiRow("events", "onBeforeLeave", "onBeforeLeave", "() -> Unit", "null", "离开动画开始前触发。"),
            modalApiRow("events", "onAfterLeave", "onAfterLeave", "() -> Unit", "null", "离开动画结束后触发。"),
        ),
    )

    DocApiSection(
        title = "Provider / Methods",
        titleKey = modalApiSectionKey("provider"),
        rows = listOf(
            modalApiRow("provider", "provider", "NativeModalProvider", "@Composable", "-", "提供 useNativeModal() 上下文，并自动记录点击位置用于 transformOrigin=Mouse。"),
            modalApiRow("provider", "state", "state", "NativeModalHostState", "rememberNativeModalState()", "Provider 持有的 Modal 队列状态，可外部创建后传入。"),
            modalApiRow("provider", "modifier", "modifier", "Modifier", "Modifier", "Provider 外层容器修饰符。"),
            modalApiRow("provider", "remember", "rememberNativeModalState()", "@Composable () -> NativeModalHostState", "-", "创建并记住一个 Modal host state。"),
            modalApiRow("provider", "use", "useNativeModal()", "@Composable () -> NativeModalHostState", "-", "读取最近的 NativeModalProvider 状态。"),
            modalApiRow("provider", "create", "NativeModalHostState.create", "(NativeModalOptions) -> NativeModalReactive", "-", "命令式创建 Modal；返回 reactive，可更新部分字段或销毁。"),
            modalApiRow("provider", "open", "NativeModalHostState.open", "(...) -> NativeModalReactive", "-", "Card/Dialog 常用场景的便捷创建方法。"),
            modalApiRow("provider", "destroy", "NativeModalHostState.destroy", "(Long) -> Unit", "-", "请求指定 Modal 进入离开动画。"),
            modalApiRow("provider", "destroyAll", "NativeModalHostState.destroyAll", "() -> Unit", "-", "请求所有 Modal 进入离开动画。"),
            modalApiRow("provider", "reactive", "NativeModalReactive", "title/content/positiveText/negativeText/preset/destroy", "-", "命令式 Modal 的响应式句柄，对齐 Naive ModalReactive 的可更新语义。"),
            DocApiRow(
                "NativeModalOptions.style / interactions",
                "NativeModalStyle / NativeModalInteractions",
                "empty",
                "命令式创建时随 item 保留，并通过稳定 modalId 解析重复实例的样式、事件与 Inspector 身份。",
                descriptionKey = "demo.customization.api.modal.command",
            ),
        ),
    )

    DocApiSection(
        title = "Slots / Presets",
        titleKey = modalApiSectionKey("slots"),
        rows = listOf(
            modalApiRow("usage", "body", "body", "@Composable NativeModalScope.() -> Unit", "null", "默认内容 slot。无预设时可使用 scope.draggableModifier 绑定拖拽区域。"),
            modalApiRow("usage", "header", "header", "@Composable RowScope.() -> Unit", "null", "Card/Dialog 预设标题 slot。"),
            modalApiRow("usage", "headerExtra", "headerExtra", "@Composable RowScope.() -> Unit", "null", "Card 预设标题右侧 slot。"),
            modalApiRow("usage", "footer", "footer", "@Composable BoxScope.() -> Unit", "null", "Card 预设 footer slot。"),
            modalApiRow("usage", "action", "action", "@Composable RowScope.() -> Unit", "null", "Dialog/Confirm 预设 action slot。"),
            modalApiRow("usage", "scope", "NativeModalScope.draggableModifier", "Modifier", "-", "无预设内容自定义拖拽触发区时使用。"),
            modalApiRow("usage", "cardPreset", "NativeModalPreset.Card", "NativeCard", "-", "复用 NativeCard 的 title/headerExtra/footer/segmented/contentScrollable 等能力。"),
            modalApiRow("usage", "dialogPreset", "NativeModalPreset.Dialog / Confirm", "NativeDialogCard", "-", "复用 NativeDialogCard 的按钮、状态图标和 action slot。"),
        ),
    )

    DocApiSection(
        title = "Theme / Differences",
        titleKey = modalApiSectionKey("differences"),
        rows = listOf(
            modalApiRow("usage", "theme", "NativeComponentThemeOverrides.modal", "((NativeModalTokens) -> NativeModalTokens)?", "null", "覆盖遮罩、raw 文本色和阴影；Card/Dialog 预设还会读取对应组件 token。"),
            modalApiRow("usage", "shadowPlatform", "platform shadow", "boxShadow3 mapping", "-", "Desktop/Web 使用缓存的三层 Skia blur 对齐 Naive boxShadow3；Android 使用带主题 ambient/spot color 的平台 elevation 近似。Popup 预留 56.dp 阴影安全区。"),
            modalApiRow("usage", "dragCursor", "draggable pointer", "Platform mapping", "-", "draggable=true 时 Desktop/Web 使用 move 光标；Android 外接鼠标使用系统 all-scroll 指针，纯触控拖拽行为不受影响。"),
            modalApiRow("usage", "pointerTracker", "NativeModalPointerTracker", "@Composable BoxScope.() -> Unit", "-", "在应用根部记录最近点击点，让直接使用的 NativeModal 支持 transformOrigin=Mouse；NativeModalProvider 已内置。"),
            modalApiRow("usage", "parentMount", "NativeModalMountTarget.Parent", "Compose extension", "-", "对应 Naive to 的局部挂载意图；调用方必须让页面内容和 Modal 成为同一个有界 Box 的子项。"),
            modalApiRow("usage", "showMaskFalse", "showMask=false", "-", "-", "无遮罩时只创建内容大小 Popup，底层页面仍可交互；Esc/focus trap 不保证生效。"),
            modalApiRow("usage", "animation", "animation", "-", "-", "主体 250ms fade + scale(0.5 -> 1)，阴影位于同一动画层并预留安全区，避免动画结束才出现。"),
            modalApiRow("usage", "dom", "to / class / style / zIndex", "-", "-", "Naive 的 DOM Teleport、class/style 和 z-index 不直接搬运；Compose 使用 Provider 放置位置、Modifier、position 和 Popup 层表达。"),
            modalApiRow("usage", "focus", "autoFocus / trapFocus / blockScroll", "Boolean", "true", "Compose Desktop 的焦点锁定和 body 滚动没有浏览器等价物；参数保留语义，showMask=false 时不强制焦点。"),
            modalApiRow("usage", "asyncCallbacks", "Promise callbacks", "-", "-", "Naive 支持 Promise 返回值；Compose 事件回调同步返回 Boolean，返回 false 阻止关闭。"),
            DocApiRow(
                "Inspector ownership",
                "NativeModal",
                "-",
                "Popup 使用独立 root；Card/Dialog 预设不重复登记内部 NativeCard/NativeDialog，关闭卸载后注销。",
                descriptionKey = "demo.customization.api.modal.inspector",
            ),
        ),
    )
}

private fun modalBasicCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来吧") { show = true }
NativeModal(show = show, onUpdateShow = { show = it }) {
    NativeCard(
        title = "模态框",
        bordered = false,
        size = NativeCardSize.Huge,
        headerExtra = { Text("噢！") },
        footer = { Text("尾部") }
    ) {
        Text("内容")
    }
}
""".trimIndent()

private fun modalContentScrollableCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "打开") { show = true }
NativeModal(
    show = show,
    preset = NativeModalPreset.Card,
    title = "Content Scrollable",
    width = 600.dp,
    contentScrollable = true,
    contentHeight = 280.dp,
    segmented = NativeCardSegmented(content = NativeCardSegment.Line, footer = NativeCardSegment.Line),
    footer = { Text("固定在底部的操作区") },
    onUpdateShow = { show = it }
) {
    repeat(30) { Text("第 ${'$'}{it + 1} 行内容，只有这里会滚动。") }
}
""".trimIndent()

private fun modalReactiveCode(): String = """
NativeModalProvider(modifier = Modifier.fillMaxWidth()) {
    val modal = useNativeModal()
    val scope = rememberCoroutineScope()

    NativeSpace(wrap = true) {
        NativeButton(text = "来吧 Dialog") {
            val reactive = modal.create(
                NativeModalOptions(
                    preset = NativeModalPreset.Dialog,
                    title = "Dialog 预设",
                    content = "内容"
                )
            )
            scope.launch {
                delay(3000)
                reactive.destroy()
            }
        }
        NativeButton(text = "来吧 Card") {
            var reactive: NativeModalReactive? = null
            reactive = modal.create(
                NativeModalOptions(
                    preset = NativeModalPreset.Card,
                    title = "Card 预设",
                    content = "内容",
                    width = 400.dp,
                    footer = {
                        NativeButton(text = "关闭", tone = NativeButtonTone.Primary) {
                            reactive?.destroy()
                        }
                    }
                )
            )
        }
        NativeButton(text = "来吧 随便啥") {
            var reactive: NativeModalReactive? = null
            reactive = modal.create(
                NativeModalOptions(
                    preset = NativeModalPreset.None,
                    width = 400.dp,
                    body = {
                        NativeSpace {
                            Text("随便啥")
                            NativeButton(text = "关闭", tone = NativeButtonTone.Primary) {
                                reactive?.destroy()
                            }
                        }
                    }
                )
            )
        }
    }
}
""".trimIndent()

private fun modalControlledCode(): String = """
var show by remember { mutableStateOf(false) }
var timeout by remember { mutableIntStateOf(6000) }

LaunchedEffect(show) {
    if (!show) return@LaunchedEffect
    timeout = 6000
    while (timeout > 0 && show) {
        delay(1000)
        timeout -= 1000
    }
    if (show && timeout <= 0) show = false
}

NativeButton(text = "来吧") { show = true }
NativeModal(show = show, onUpdateShow = { show = it }) {
    NativeCard(title = "模态框", bordered = false, size = NativeCardSize.Huge) {
        Text("倒计时 ${'$'}{timeout / 1000} 秒")
    }
}
""".trimIndent()

private fun modalMaskClosableCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来吧") { show = true }
NativeModal(
    show = show,
    preset = NativeModalPreset.Dialog,
    title = "确认",
    text = "你确认?",
    positiveText = "确认",
    negativeText = "算了",
    maskClosable = false,
    onPositiveClick = {
        show = false
        false
    },
    onNegativeClick = {
        show = false
        false
    },
    onUpdateShow = { show = it }
)
""".trimIndent()

private fun modalCustomPositionCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来吧") { show = true }
NativeModal(
    show = show,
    position = NativeModalPosition(right = 100.dp, bottom = 100.dp),
    onUpdateShow = { show = it }
) {
    NativeCard(title = "模态框", bordered = false, size = NativeCardSize.Huge) {
        Text("内容")
    }
}
""".trimIndent()

private fun modalParentMountCode(): String = """
var show by remember { mutableStateOf(false) }

Box(Modifier.fillMaxWidth().height(280.dp)) {
    NativeButton(text = "打开") { show = true }
    NativeModal(
        show = show,
        preset = NativeModalPreset.Card,
        mountTarget = NativeModalMountTarget.Parent,
        title = "父级容器 Modal",
        width = 360.dp,
        transformOrigin = NativeModalTransformOrigin.Center,
        onUpdateShow = { show = it }
    ) {
        Text("遮罩和面板不会超出这个容器。")
    }
}
""".trimIndent()

private fun modalPresetCardCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来吧") { show = true }
NativeModal(
    show = show,
    preset = NativeModalPreset.Card,
    title = "卡片预设",
    width = 600.dp,
    bordered = false,
    segmented = NativeCardSegmented(content = NativeCardSegment.Soft, footer = NativeCardSegment.Soft),
    headerExtra = { Text("噢!") },
    footer = { Text("尾部") },
    onUpdateShow = { show = it }
) {
    Text("内容")
}
""".trimIndent()

private fun modalPresetDialogCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来吧") { show = true }
NativeModal(
    show = show,
    preset = NativeModalPreset.Dialog,
    title = "确认",
    text = "你确认?",
    positiveText = "确认",
    negativeText = "算了",
    dialogType = NativeDialogType.Warning,
    onPositiveClick = {
        show = false
        false
    },
    onNegativeClick = {
        show = false
        false
    },
    onUpdateShow = { show = it }
)
""".trimIndent()

private fun modalPresetDialogSlotCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来吧") { show = true }
NativeModal(
    show = show,
    preset = NativeModalPreset.Dialog,
    title = "Dialog",
    header = { Text("标题") },
    action = { Text("操作") },
    onUpdateShow = { show = it }
) {
    Text("内容")
}
""".trimIndent()

private fun modalTransformOriginCode(): String = """
var mouseShow by remember { mutableStateOf(false) }
var centerShow by remember { mutableStateOf(false) }

NativeSpace {
    NativeButton(text = "点击点") { mouseShow = true }
    NativeButton(text = "中心") { centerShow = true }
}

NativeModal(
    show = mouseShow,
    onUpdateShow = { mouseShow = it }
) {
    NativeCard(title = "点击点", bordered = false, size = NativeCardSize.Huge) {
        Text("可以")
    }
}

NativeModal(
    show = centerShow,
    transformOrigin = NativeModalTransformOrigin.Center,
    onUpdateShow = { centerShow = it }
) {
    NativeCard(title = "中心", bordered = false, size = NativeCardSize.Huge) {
        Text("可以")
    }
}
""".trimIndent()

private fun modalDraggableCode(): String = """
var cardOpen by remember { mutableStateOf(false) }
var dialogOpen by remember { mutableStateOf(false) }
var rawOpen by remember { mutableStateOf(false) }
var floatOpen by remember { mutableStateOf(false) }

NativeSpace(wrap = true) {
    NativeButton(text = "card 预设") { cardOpen = true }
    NativeButton(text = "dialog 预设") { dialogOpen = true }
    NativeButton(text = "无预设") { rawOpen = true }
    NativeButton(text = "悬浮窗") { floatOpen = true }
}

NativeModal(
    show = cardOpen,
    preset = NativeModalPreset.Card,
    title = "card 预设拖拽",
    width = 800.dp,
    draggable = true,
    onUpdateShow = { cardOpen = it }
) {
    Text("无意义的内容...")
}

NativeModal(show = rawOpen, width = 800.dp, draggable = true, onUpdateShow = { rawOpen = it }) {
    NativeCard {
        Text("点我拖拽", modifier = draggableModifier.fillMaxWidth().padding(12.dp))
        Text("无意义的内容...")
    }
}

NativeModal(
    show = floatOpen,
    preset = NativeModalPreset.Card,
    title = "悬浮窗",
    width = 800.dp,
    showMask = false,
    draggable = true,
    dragBounds = NativeModalDragBounds.None,
    onUpdateShow = { floatOpen = it }
) {
    Text("悬浮窗")
}
""".trimIndent()

private fun modalMaskVisibleCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(text = "来个悬浮窗") { show = true }
NativeModal(
    show = show,
    preset = NativeModalPreset.Card,
    title = "悬浮窗",
    width = 800.dp,
    showMask = false,
    draggable = true,
    onUpdateShow = { show = it }
) {
    Text("悬浮窗")
}
""".trimIndent()

private fun modalThemeCode(): String = """
var show by remember { mutableStateOf(false) }

NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                modal = { tokens ->
                    tokens.copy(
                        maskColor = Color(0xFF102A43).copy(alpha = 0.46f),
                        boxShadow = Color(0xFF102A43).copy(alpha = 0.36f)
                    )
                }
            )
        )
    )
) {
    NativeButton(text = "打开") { show = true }
    NativeModal(
        show = show,
        preset = NativeModalPreset.Card,
        title = "主题覆盖",
        text = "遮罩和阴影来自 NativeComponentThemeOverrides.modal。",
        onUpdateShow = { show = it }
    )
}
""".trimIndent()
