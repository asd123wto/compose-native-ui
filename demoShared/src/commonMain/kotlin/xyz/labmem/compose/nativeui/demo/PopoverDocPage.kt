@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.*
import kotlin.math.max
import kotlin.math.roundToInt

private fun popoverDemoTitleKey(id: String): String = "demo.popover.demos.$id.title"

private fun popoverDemoDescriptionKey(id: String): String = "demo.popover.demos.$id.description"

private fun popoverApiSectionKey(id: String): String = "demo.popover.apiSections.$id"

private fun popoverApiRow(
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
    descriptionKey = "demo.popover.api.$section.$key",
)

@Composable
private fun popoverMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)
}

@Composable
fun PopoverPageAdvanced(onPushMessage: (NativeMessageItem) -> Unit) {
    DocPageHeader(
        title = "弹出信息 Popover",
        subtitle = "Popover 在内容周围弹出一些隐藏的信息。基本文本提示请优先使用 Tooltip。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid(cards = {
            listOf(
                popoverCard("basic", "基础用法", "", popoverBasicCode()) { PopoverBasicDemo() },
                popoverCard("trigger", "触发方式", "支持 hover、click、focus 与 manual。", popoverTriggerCode()) { PopoverTriggerDemo() },
                popoverCard("delay", "延迟", "delayMillis 与 durationMillis 只影响 hover 触发方式。", popoverDelayCode()) { PopoverDelayDemo() },
                popoverCard("noArrow", "不要箭头", "showArrow = false 会隐藏箭头并使用较小间距。", popoverNoArrowCode()) { PopoverNoArrowDemo() },
                popoverCard("event", "事件", "onUpdateShow 在显隐状态变化时触发。", popoverEventCode()) { PopoverEventDemo(onPushMessage) },
                popoverCard("placement", "位置", "12 个方向与 overlap 覆盖触发元素。", popoverPlacementCode()) { PopoverPlacementDemo() },
                popoverCard("raw", "不用基础样式", "raw 模式不添加默认背景、圆角与 padding。", popoverRawCode()) { PopoverRawDemo() },
                popoverCard("style", "样式", "宽度、最大宽度、最大高度、滚动与 padding 可组合使用。", popoverStyleCode()) { PopoverStyleDemo() },
                popoverCard("triggerWidth", "使用触发元素的宽度", "widthMode = Trigger 让弹层宽度跟随触发元素。", popoverTriggerWidthCode()) { PopoverTriggerWidthDemo() },
                popoverCard("manualPosition", "手动定位", "x 与 y 同时设置时使用窗口坐标定位，通常配合 trigger = Manual。", popoverManualPositionCode()) { PopoverManualPositionDemo() },
                popoverCard("slots", "插槽", "header 与 footer 会自动带分割线。", popoverSlotsCode()) { PopoverSlotsDemo() },
                popoverCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.popover 覆盖 Popover token。", popoverThemeCode()) { PopoverThemeDemo() },
            )
        })
    }

    DocApiSection(
        title = "NativePopover Props",
        titleKey = popoverApiSectionKey("props"),
        rows = listOf(
            popoverApiRow("props", "text", "text", "String", "-", "字符串便利用法；复杂内容使用 popover slot。"),
            popoverApiRow("props", "show", "show", "Boolean?", "null", "受控显示状态；null 时使用内部状态。"),
            popoverApiRow("props", "defaultShow", "defaultShow", "Boolean", "false", "非受控模式下的初始显示状态。"),
            popoverApiRow("props", "trigger", "trigger", "NativePopoverTrigger", "Hover", "Hover / Click / Focus / Manual；平台不支持鼠标悬浮时，Hover 自动按 Click 处理。"),
            popoverApiRow("props", "placement", "placement", "NativePopoverPlacement", "Top", "支持 top / right / bottom / left 及 start/end 12 个方向。"),
            popoverApiRow("props", "showArrow", "showArrow", "Boolean", "true", "是否显示箭头；overlap=true 时会自动隐藏。"),
            popoverApiRow("props", "raw", "raw", "Boolean", "false", "不添加默认背景、圆角、文本样式和 padding。"),
            popoverApiRow("props", "overlap", "overlap", "Boolean", "false", "弹层覆盖触发元素；同时隐藏箭头。"),
            popoverApiRow("props", "arrowPointToCenter", "arrowPointToCenter", "Boolean", "false", "start/end 方向时让箭头近似指向触发元素中心。"),
            popoverApiRow("props", "delayMillis", "delayMillis", "Int", "100", "hover 打开延迟，单位毫秒。"),
            popoverApiRow("props", "durationMillis", "durationMillis", "Int", "100", "hover 离开后关闭延迟，单位毫秒。"),
            popoverApiRow("props", "keepAliveOnHover", "keepAliveOnHover", "Boolean", "true", "hover 模式下鼠标移入弹层是否保持显示。"),
            popoverApiRow("props", "flip", "flip", "Boolean", "true", "空间不足时是否翻转到相反方向。"),
            popoverApiRow("props", "animated", "animated", "Boolean", "true", "是否启用 fade + scale 弹出动画。"),
            popoverApiRow("props", "width", "width", "Dp?", "null", "显式弹层宽度。"),
            popoverApiRow("props", "widthMode", "widthMode", "NativePopoverWidthMode", "Content", "Trigger 时弹层宽度跟随触发元素。"),
            popoverApiRow("props", "minMax", "minWidth / maxWidth / maxHeight", "Dp?", "null / 480.dp / null", "弹层尺寸约束；scrollable 默认最大高度 240.dp。"),
            popoverApiRow("props", "padding", "content/header/footerPadding", "PaddingValues?", "null", "覆盖默认 8.dp x 14.dp padding，对应 content/header/footer style。"),
            popoverApiRow("props", "scrollable", "scrollable", "Boolean", "false", "内容使用 NativeScrollbar 滚动。"),
            popoverApiRow("props", "manualPosition", "x / y", "Int?", "null", "同时设置时使用窗口像素坐标手动定位。"),
            popoverApiRow("props", "disabled", "disabled", "Boolean", "false", "禁用触发并隐藏弹层。"),
            popoverApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "触发器外层布局修饰符。"),
        ),
        eventRows = listOf(
            popoverApiRow("events", "onUpdateShow", "onUpdateShow", "(Boolean) -> Unit", "null", "显示状态变化回调，对应 on-update:show。"),
            popoverApiRow("events", "onClickOutside", "onClickOutside", "() -> Unit", "null", "点击实际面板（含箭头）之外时触发；透明阴影安全区也属于外部。只有 Click trigger 会关闭，Hover / Focus / Manual 仅回调。"),
        ),
    )

    DocApiSection(
        title = "Slots / Methods / Theme / Differences",
        titleKey = popoverApiSectionKey("usage"),
        rows = listOf(
            popoverApiRow("usage", "triggerSlot", "content", "@Composable () -> Unit", "-", "触发弹出信息的内容，对应 Naive trigger slot。"),
            popoverApiRow("usage", "defaultSlot", "popover", "@Composable () -> Unit", "-", "弹出的默认内容。"),
            popoverApiRow("usage", "headerFooter", "header / footer", "@Composable () -> Unit", "null", "弹层头部与底部内容，会自动渲染分割线。"),
            DocApiRow(
                "style",
                "NativePopoverStyle",
                "NativePopoverStyle()",
                "按 trigger/panel/arrow/header/content/footer 覆盖单实例样式；Popup 面板独立登记。",
                descriptionKey = "demo.customization.api.popover.style",
            ),
            DocApiRow(
                "interactions",
                "NativePopoverInteractions",
                "NativePopoverInteractions()",
                "内置显示状态先更新，再派发命中 part 与 trigger/panel root；consume 只停止向 root 传播。",
                descriptionKey = "demo.customization.api.popover.interactions",
            ),
            popoverApiRow("usage", "controller", "NativePopoverController", "setShow / syncPosition", "null", "一个 controller 只绑定一个当前 Popover；旧 owner 销毁不会清除新绑定。setShow 只更新非受控内部状态；syncPosition 触发定位刷新。"),
            popoverApiRow("usage", "tokens", "NativeComponentThemeOverrides.popover", "((NativePopoverTokens) -> NativePopoverTokens)?", "null", "可覆盖颜色、文字色、分割线、圆角、字号、padding、间距与箭头尺寸。"),
            popoverApiRow("usage", "shadowPlatform", "platform shadow", "boxShadow2 mapping", "-", "Desktop/Web 使用缓存的三层 Skia blur 对齐 Naive boxShadow2；Android 使用带主题 ambient/spot color 的平台 elevation 近似。"),
            popoverApiRow("usage", "dom", "DOM-only props", "-", "-", "Naive 的 class/style/to/z-index/displayDirective 由 Compose 的 modifier、尺寸参数、Popup 层和主题覆盖替代，不暴露同名假参数。"),
            popoverApiRow("usage", "placement", "positioning difference", "-", "-", "Compose 侧基于 PopupPositionProvider 计算位置；手动定位使用窗口像素坐标而非浏览器 clientX/clientY。"),
        ),
    )
}

@Composable
private fun PopoverBasicDemo() {
    NativePopover(text = popoverMessage("demo.popover.samples.garden", "或许不想知道你的花园长得咋样")) {
        NativeButton(text = popoverMessage("demo.popover.samples.hover", "悬浮")) {}
    }
}

@Composable
private fun PopoverTriggerDemo() {
    var manualShow by remember { mutableStateOf(false) }
    NativeSpace(horizontalSize = 10.dp, verticalSize = 10.dp) {
        NativePopover(text = popoverMessage("demo.popover.samples.california", "I wish they all could be California girls")) {
            NativeButton(text = popoverMessage("demo.popover.samples.hover", "悬浮")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.california", "I wish they all could be California girls"),
            keepAliveOnHover = false,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.hoverIgnoreBody", "悬浮（忽略主体）")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.california", "I wish they all could be California girls"),
            trigger = NativePopoverTrigger.Click,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.click", "点击")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.california", "I wish they all could be California girls"),
            trigger = NativePopoverTrigger.Focus,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.focus", "聚焦")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.california", "I wish they all could be California girls"),
            trigger = NativePopoverTrigger.Manual,
            show = manualShow,
        ) {
            NativeButton(
                text = popoverMessage("demo.popover.samples.manual", "手动"),
                onClick = { manualShow = !manualShow },
            )
        }
    }
}

@Composable
private fun PopoverDelayDemo() {
    NativePopover(
        text = popoverMessage(
            "demo.popover.samples.delayContent",
            "Lately did you ever feel the pain In the morning rain as it soaks it to the bone",
        ),
        delayMillis = 500,
        durationMillis = 500,
    ) {
        NativeButton(text = popoverMessage("demo.popover.samples.delayButton", "延迟 500ms, 持续 500ms")) {}
    }
}

@Composable
private fun PopoverNoArrowDemo() {
    NativePopover(
        text = popoverMessage("demo.popover.samples.noArrowContent", "没有箭头就是矩形了"),
        showArrow = false,
    ) {
        NativeButton(text = popoverMessage("demo.popover.samples.hover", "悬浮")) {}
    }
}

@Composable
private fun PopoverEventDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    var manualShow by remember { mutableStateOf(false) }
    fun push(show: Boolean) {
        onPushMessage(NativeMessageItem(content = if (show) "show" else "hide", type = NativeMessageType.Success))
    }
    NativeSpace(horizontalSize = 10.dp, verticalSize = 10.dp) {
        NativePopover(
            text = popoverMessage("demo.popover.samples.californiaZh", "我希望她们都是加州女孩"),
            placement = NativePopoverPlacement.Bottom,
            onUpdateShow = ::push,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.hover", "悬浮")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.californiaZh", "我希望她们都是加州女孩"),
            placement = NativePopoverPlacement.Bottom,
            trigger = NativePopoverTrigger.Click,
            onUpdateShow = ::push,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.click", "点击")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.californiaZh", "我希望她们都是加州女孩"),
            placement = NativePopoverPlacement.Bottom,
            trigger = NativePopoverTrigger.Manual,
            show = manualShow,
            onUpdateShow = ::push,
        ) {
            NativeButton(
                text = popoverMessage("demo.popover.samples.click", "点击"),
                onClick = {
                    manualShow = !manualShow
                    push(manualShow)
                },
            )
        }
    }
}

@Composable
private fun PopoverPlacementDemo() {
    var overlap by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            NativeSwitch(value = overlap, onValueChange = { overlap = it == true })
            NativeText(popoverMessage("demo.popover.samples.overlap", "覆盖触发元素"))
        }
        NativeDivider()
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PopoverPlacementGrid {
                PlacementButton("Top Start", NativePopoverPlacement.TopStart, overlap)
                PlacementButton("Top", NativePopoverPlacement.Top, overlap)
                PlacementButton("Top End", NativePopoverPlacement.TopEnd, overlap)
                PlacementButton("Left Start", NativePopoverPlacement.LeftStart, overlap)
                PlacementButton("Left", NativePopoverPlacement.Left, overlap)
                PlacementButton("Left End", NativePopoverPlacement.LeftEnd, overlap)
                PlacementButton("Right Start", NativePopoverPlacement.RightStart, overlap)
                PlacementButton("Right", NativePopoverPlacement.Right, overlap)
                PlacementButton("Right End", NativePopoverPlacement.RightEnd, overlap)
                PlacementButton("Bottom Start", NativePopoverPlacement.BottomStart, overlap)
                PlacementButton("Bottom", NativePopoverPlacement.Bottom, overlap)
                PlacementButton("Bottom End", NativePopoverPlacement.BottomEnd, overlap)
            }
        }
    }
}

@Composable
private fun PopoverPlacementGrid(content: @Composable () -> Unit) {
    val gap = 12.dp
    Layout(content = content) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(looseConstraints) }
        val positions = listOf(
            0 to 0,
            0 to 1,
            0 to 2,
            1 to 0,
            2 to 0,
            3 to 0,
            1 to 2,
            2 to 2,
            3 to 2,
            4 to 0,
            4 to 1,
            4 to 2,
        )
        val columnWidths = IntArray(5)
        val rowHeights = IntArray(5)
        placeables.forEachIndexed { index, placeable ->
            if (index >= positions.size) return@forEachIndexed
            val (row, column) = positions[index]
            columnWidths[column] = max(columnWidths[column], placeable.width)
            rowHeights[row] = max(rowHeights[row], placeable.height)
        }

        val gapPx = gap.roundToPx()
        val contentWidth = columnWidths.sum() + gapPx * 4
        val contentHeight = rowHeights.sum() + gapPx * 4
        val layoutWidth = contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        val startX = ((layoutWidth - contentWidth) / 2).coerceAtLeast(0)
        val columnXs = IntArray(5)
        for (index in 1..4) {
            columnXs[index] = columnXs[index - 1] + columnWidths[index - 1] + gapPx
        }
        val rowYs = IntArray(5)
        for (index in 1..4) {
            rowYs[index] = rowYs[index - 1] + rowHeights[index - 1] + gapPx
        }

        layout(layoutWidth, layoutHeight) {
            placeables.forEachIndexed { index, placeable ->
                if (index >= positions.size) return@forEachIndexed
                val (row, column) = positions[index]
                placeable.placeRelative(
                    x = startX + columnXs[column] + (columnWidths[column] - placeable.width) / 2,
                    y = rowYs[row] + (rowHeights[row] - placeable.height) / 2,
                )
            }
        }
    }
}

@Composable
private fun PlacementButton(label: String, placement: NativePopoverPlacement, overlap: Boolean) {
    NativePopover(
        trigger = NativePopoverTrigger.Click,
        placement = placement,
        overlap = overlap,
        popover = { Text(popoverMessage("demo.popover.samples.ah", "啊！"), fontSize = 48.sp) },
    ) {
        NativeButton(text = label, size = NativeSize.Small) {}
    }
}

@Composable
private fun PopoverRawDemo() {
    NativePopover(
        trigger = NativePopoverTrigger.Hover,
        raw = true,
        showArrow = false,
        popover = {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.Red),
            ) {
                Text(
                    text = popoverMessage("demo.popover.samples.rawContent", "Who kicks a hole in the sky so the heaven cry over me."),
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(8.dp),
                )
            }
        },
    ) {
        NativeButton(text = popoverMessage("demo.popover.samples.hover", "悬浮")) {}
    }
}

@Composable
private fun PopoverStyleDemo() {
    val noPadding = PaddingValues(0.dp)
    NativeSpace(horizontalSize = 10.dp, verticalSize = 10.dp) {
        NativePopover(
            text = popoverMessage("demo.popover.samples.longStrip", "长得像根条一样"),
            trigger = NativePopoverTrigger.Click,
            width = 500.dp,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.width500", "宽度 500px")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.maxWidthContent", "内容长度不确定的时候，设置最大宽度可能更好看"),
            trigger = NativePopoverTrigger.Click,
            maxWidth = 100.dp,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.maxWidth100", "最大宽度 100px")) {}
        }
        NativePopover(
            trigger = NativePopoverTrigger.Click,
            scrollable = true,
            maxHeight = 240.dp,
            popover = { PopoverLongPoem() },
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.maxHeight240", "最大高度 240px")) {}
        }
        NativePopover(
            trigger = NativePopoverTrigger.Click,
            scrollable = true,
            maxHeight = 240.dp,
            contentPadding = noPadding,
            popover = { PopoverLongPoem() },
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.scrollNoPadding", "可滚动 & 无 padding")) {}
        }
        NativePopover(
            trigger = NativePopoverTrigger.Click,
            contentPadding = noPadding,
            headerPadding = noPadding,
            header = {
                NativeText(popoverMessage("demo.popover.samples.dividerBelow", "下面就是分割线"), strong = true, depth = NativeTypographyDepth.One)
            },
            popover = {
                NativeText(popoverMessage("demo.popover.samples.dividerAbove", "上面就是分割线"))
            },
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.headerNoPadding", "有 header & 无 padding")) {}
        }
        NativePopover(
            text = popoverMessage("demo.popover.samples.anything", "你可以随便放点什么"),
            trigger = NativePopoverTrigger.Click,
            contentPadding = noPadding,
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.noPadding", "没有 padding")) {}
        }
    }
}

@Composable
private fun PopoverLongPoem() {
    NativeText(
        popoverMessage(
            "demo.popover.samples.longPoem",
            "演员失业 电缆失窃\n共享富裕 共享恐惧\n东方睡衣 涌上街头\n街头嘈杂 公共聋哑\n紧急换电缆 循环追捕令\n紧急换电缆 循环追捕令\n我有迷魂 额头滚烫\n我有迷魂 人间明暗\n危险消息 自然躲避\n西郊有密林 助君出重围\n西郊有密林 助君出重围",
        ),
    )
}

@Composable
private fun PopoverTriggerWidthDemo() {
    NativePopover(
        text = popoverMessage(
            "demo.popover.samples.triggerWidthContent",
            "This old town don't smell too pretty and I can feel the warning signs running around my mind",
        ),
        widthMode = NativePopoverWidthMode.Trigger,
    ) {
        NativeButton(text = popoverMessage("demo.popover.samples.leaveCity", "I would like to leave this city")) {}
    }
}

@Composable
private fun PopoverManualPositionDemo() {
    var show by remember { mutableStateOf(false) }
    var x by remember { mutableIntStateOf(0) }
    var y by remember { mutableIntStateOf(0) }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .background(Color(0x8018A058))
                .border(1.dp, NativeThemeDefaults.palette.primary.copy(alpha = 0.5f))
                .onGloballyPositioned { coordinates = it }
                .nativeOnPointerEvent(PointerEventType.Release) { event ->
                    val position = event.changes.firstOrNull()?.position ?: Offset.Zero
                    val windowOffset = coordinates?.positionInWindow() ?: Offset.Zero
                    if (show) {
                        show = false
                    } else {
                        x = (windowOffset.x + position.x).roundToInt()
                        y = (windowOffset.y + position.y).roundToInt()
                        show = true
                    }
                },
        )
        NativePopover(
            text = popoverMessage("demo.popover.samples.awesome", "厉害！"),
            trigger = NativePopoverTrigger.Manual,
            show = show,
            x = x,
            y = y,
        ) {}
    }
}

@Composable
private fun PopoverSlotsDemo() {
    NativePopover(
        trigger = NativePopoverTrigger.Click,
        header = {
            NativeText(popoverMessage("demo.popover.samples.dividerBelow", "下面就是分割线"), strong = true, depth = NativeTypographyDepth.One)
        },
        footer = {
            NativeText(popoverMessage("demo.popover.samples.dividerAbove", "上面就是分割线"))
        },
        popover = {
            NativeText(popoverMessage("demo.popover.samples.content", "内容"))
        },
    ) {
        NativeButton(text = popoverMessage("demo.popover.samples.slotButton", "提供这个接口是因为分割线不好写")) {}
    }
}

@Composable
private fun PopoverThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    popover = { tokens ->
                        tokens.copy(
                            color = Color(0xFF102A43),
                            textColor = Color(0xFFE6F6FF),
                            dividerColor = Color(0x6648CAE4),
                            borderRadius = 6.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativePopover(
            trigger = NativePopoverTrigger.Click,
            header = {
                Text(popoverMessage("demo.popover.samples.customTheme", "自定义主题"), fontWeight = FontWeight.SemiBold)
            },
            popover = {
                Text(popoverMessage("demo.popover.samples.themeContent", "Popover token 会跟随局部 ConfigProvider。"))
            },
        ) {
            NativeButton(text = popoverMessage("demo.popover.samples.themeButton", "打开 Popover")) {}
        }
    }
}

private fun popoverCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = popoverDemoTitleKey(id),
    descriptionKey = popoverDemoDescriptionKey(id),
    content = content,
)

private fun popoverBasicCode(): String = """
NativePopover(text = "或许不想知道你的花园长得咋样") {
    NativeButton(text = "悬浮") {}
}
""".trimIndent()

private fun popoverTriggerCode(): String = """
var showPopover by remember { mutableStateOf(false) }

NativeSpace {
    NativePopover(text = "I wish they all could be California girls") {
        NativeButton(text = "悬浮") {}
    }
    NativePopover(text = "I wish they all could be California girls", keepAliveOnHover = false) {
        NativeButton(text = "悬浮（忽略主体）") {}
    }
    NativePopover(text = "I wish they all could be California girls", trigger = NativePopoverTrigger.Click) {
        NativeButton(text = "点击") {}
    }
    NativePopover(text = "I wish they all could be California girls", trigger = NativePopoverTrigger.Focus) {
        NativeButton(text = "聚焦") {}
    }
    NativePopover(
        text = "I wish they all could be California girls",
        trigger = NativePopoverTrigger.Manual,
        show = showPopover,
    ) {
        NativeButton(text = "手动", onClick = { showPopover = !showPopover })
    }
}
""".trimIndent()

private fun popoverDelayCode(): String = """
NativePopover(
    text = "Lately did you ever feel the pain In the morning rain as it soaks it to the bone",
    delayMillis = 500,
    durationMillis = 500,
) {
    NativeButton(text = "延迟 500ms, 持续 500ms") {}
}
""".trimIndent()

private fun popoverNoArrowCode(): String = """
NativePopover(
    text = "没有箭头就是矩形了",
    showArrow = false,
) {
    NativeButton(text = "悬浮") {}
}
""".trimIndent()

private fun popoverEventCode(): String = """
NativePopover(
    text = "我希望她们都是加州女孩",
    placement = NativePopoverPlacement.Bottom,
    onUpdateShow = { show -> message.success(if (show) "show" else "hide") },
) {
    NativeButton(text = "悬浮") {}
}
""".trimIndent()

private fun popoverPlacementCode(): String = """
var overlap by remember { mutableStateOf(false) }

Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        NativeSwitch(value = overlap, onValueChange = { overlap = it == true })
        NativeText("覆盖触发元素")
    }
    NativeDivider()
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        PopoverPlacementGrid {
            PlacementButton("Top Start", NativePopoverPlacement.TopStart, overlap)
            PlacementButton("Top", NativePopoverPlacement.Top, overlap)
            PlacementButton("Top End", NativePopoverPlacement.TopEnd, overlap)
            PlacementButton("Left Start", NativePopoverPlacement.LeftStart, overlap)
            PlacementButton("Left", NativePopoverPlacement.Left, overlap)
            PlacementButton("Left End", NativePopoverPlacement.LeftEnd, overlap)
            PlacementButton("Right Start", NativePopoverPlacement.RightStart, overlap)
            PlacementButton("Right", NativePopoverPlacement.Right, overlap)
            PlacementButton("Right End", NativePopoverPlacement.RightEnd, overlap)
            PlacementButton("Bottom Start", NativePopoverPlacement.BottomStart, overlap)
            PlacementButton("Bottom", NativePopoverPlacement.Bottom, overlap)
            PlacementButton("Bottom End", NativePopoverPlacement.BottomEnd, overlap)
        }
    }
}

@Composable
private fun PopoverPlacementGrid(content: @Composable () -> Unit) {
    val gap = 12.dp
    Layout(content = content) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val positions = listOf(
            0 to 0, 0 to 1, 0 to 2,
            1 to 0, 2 to 0, 3 to 0,
            1 to 2, 2 to 2, 3 to 2,
            4 to 0, 4 to 1, 4 to 2,
        )
        val columns = IntArray(5)
        val rows = IntArray(5)
        placeables.forEachIndexed { index, placeable ->
            val (row, column) = positions[index]
            columns[column] = max(columns[column], placeable.width)
            rows[row] = max(rows[row], placeable.height)
        }
        val gapPx = gap.roundToPx()
        val width = (columns.sum() + gapPx * 4).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = (rows.sum() + gapPx * 4).coerceIn(constraints.minHeight, constraints.maxHeight)
        val columnXs = IntArray(5)
        val rowYs = IntArray(5)
        for (index in 1..4) columnXs[index] = columnXs[index - 1] + columns[index - 1] + gapPx
        for (index in 1..4) rowYs[index] = rowYs[index - 1] + rows[index - 1] + gapPx

        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val (row, column) = positions[index]
                placeable.placeRelative(
                    x = columnXs[column] + (columns[column] - placeable.width) / 2,
                    y = rowYs[row] + (rows[row] - placeable.height) / 2,
                )
            }
        }
    }
}

@Composable
private fun PlacementButton(label: String, placement: NativePopoverPlacement, overlap: Boolean) {
    NativePopover(
        trigger = NativePopoverTrigger.Click,
        placement = placement,
        overlap = overlap,
        popover = { Text("啊！", fontSize = 48.sp) },
    ) {
        NativeButton(text = label, size = NativeSize.Small) {}
    }
}
""".trimIndent()


private fun popoverRawCode(): String = """
NativePopover(
    trigger = NativePopoverTrigger.Hover,
    raw = true,
    showArrow = false,
    popover = {
        Box(
            Modifier
                .size(100.dp)
                .background(Color.Red)
        ) {
            Text("Who kicks a hole in the sky so the heaven cry over me.")
        }
    },
) {
    NativeButton(text = "悬浮") {}
}
""".trimIndent()

private fun popoverStyleCode(): String = """
NativePopover(text = "长得像根条一样", trigger = NativePopoverTrigger.Click, width = 500.dp) {
    NativeButton(text = "宽度 500px") {}
}

NativePopover(
    trigger = NativePopoverTrigger.Click,
    scrollable = true,
    maxHeight = 240.dp,
    contentPadding = PaddingValues(0.dp),
    popover = { Text(longContent) },
) {
    NativeButton(text = "可滚动 & 无 padding") {}
}
""".trimIndent()

private fun popoverTriggerWidthCode(): String = """
NativePopover(
    text = "This old town don't smell too pretty and I can feel the warning signs running around my mind",
    widthMode = NativePopoverWidthMode.Trigger,
) {
    NativeButton(text = "I would like to leave this city") {}
}
""".trimIndent()

private fun popoverManualPositionCode(): String = """
var show by remember { mutableStateOf(false) }
var x by remember { mutableIntStateOf(0) }
var y by remember { mutableIntStateOf(0) }
var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

Box(
    Modifier
        .size(200.dp)
        .background(Color(0x8018A058))
        .onGloballyPositioned { coordinates = it }
        .onPointerEvent(PointerEventType.Release) { event ->
            val position = event.changes.first().position
            val windowOffset = coordinates?.positionInWindow() ?: Offset.Zero
            show = !show
            x = (windowOffset.x + position.x).roundToInt()
            y = (windowOffset.y + position.y).roundToInt()
        },
)

NativePopover(text = "厉害！", trigger = NativePopoverTrigger.Manual, show = show, x = x, y = y) {}
""".trimIndent()

private fun popoverSlotsCode(): String = """
NativePopover(
    trigger = NativePopoverTrigger.Click,
    header = { NativeText("下面就是分割线", strong = true) },
    footer = { NativeText("上面就是分割线") },
    popover = { NativeText("内容") },
) {
    NativeButton(text = "提供这个接口是因为分割线不好写") {}
}
""".trimIndent()

private fun popoverThemeCode(): String = """
NativeConfigProvider(
    themeOverrides = NativeThemeOverrides(
        componentThemeOverrides = NativeComponentThemeOverrides(
            popover = { tokens ->
                tokens.copy(
                    color = Color(0xFF102A43),
                    textColor = Color(0xFFE6F6FF),
                    dividerColor = Color(0x6648CAE4),
                    borderRadius = 6.dp,
                )
            },
        ),
    ),
) {
    NativePopover(text = "Popover token 会跟随局部 ConfigProvider。", trigger = NativePopoverTrigger.Click) {
        NativeButton(text = "打开 Popover") {}
    }
}
""".trimIndent()
