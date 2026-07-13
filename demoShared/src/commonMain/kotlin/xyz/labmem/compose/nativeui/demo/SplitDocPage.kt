package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeInputNumber
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeSplit
import xyz.labmem.compose.nativeui.components.NativeSplitDirection
import xyz.labmem.compose.nativeui.components.NativeSplitValue
import xyz.labmem.compose.nativeui.components.NativeSplitWatchProp
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun SplitPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette

    var controlledSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.8f)) }
    var controlledInput by remember { mutableStateOf<Double?>(0.8) }

    var enhancedSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.35f)) }
    var snapSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }
    val dragStartMessage = demoText("开始滚动")
    val dragMoveMessage = demoText("滚动中")
    val dragEndMessage = demoText("滚动结束")

    DocPageHeader(
        title = "分割面板 Split",
        subtitle = "灵活的布局工具，提供了用户自定义界面布局的可能性。",
    )


    DocSection(
        title = "组件示例",
    ) {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "",
                    code = { """
                        NativeSplit(
                            // Naive UI number size maps to NativeSplitValue.Ratio.
                            min = NativeSplitValue.Ratio(0.25f),
                            max = NativeSplitValue.Ratio(0.75f),
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            min = NativeSplitValue.Ratio(0.25f),
                            max = NativeSplitValue.Ratio(0.75f),
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "垂直布局",
                    description = "",
                    code = { """
                        NativeSplit(
                            // direction="vertical" maps to NativeSplitDirection.Vertical.
                            direction = NativeSplitDirection.Vertical,
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            direction = NativeSplitDirection.Vertical,
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "嵌套布局",
                    description = "",
                    code = { """
                        NativeSplit(
                            defaultSize = NativeSplitValue.Ratio(0.38f),
                            first = { SplitPane("Pane 1") },
                            second = {
                                NativeSplit(direction = NativeSplitDirection.Vertical) {
                                    first = { SplitPane("Pane 2") }
                                    second = {
                                        NativeSplit {
                                            first = { SplitPane("Pane 3") }
                                            second = { SplitPane("Pane 4") }
                                        }
                                    }
                                }
                            },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            defaultSize = NativeSplitValue.Ratio(0.38f),
                            first = { SplitPane("Pane 1") },
                            second = {
                                NativeSplit(
                                    direction = NativeSplitDirection.Vertical,
                                    defaultSize = NativeSplitValue.Ratio(0.5f),
                                    first = { SplitPane("Pane 2") },
                                    second = {
                                        NativeSplit(
                                            defaultSize = NativeSplitValue.Ratio(0.5f),
                                            first = { SplitPane("Pane 3") },
                                            second = { SplitPane("Pane 4") },
                                        )
                                    },
                                )
                            },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "",
                    code = { """
                        NativeSplit(
                            // Official demo uses message.info in each drag callback.
                            onDragStart = { message.info("开始滚动") },
                            onDragMove = { message.info("滚动中") },
                            onDragEnd = { message.info("滚动结束") },
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            onDragStart = { pushSplitMessage(onPushMessage, dragStartMessage) },
                            onDragMove = { pushSplitMessage(onPushMessage, dragMoveMessage) },
                            onDragEnd = { pushSplitMessage(onPushMessage, dragEndMessage) },
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "插槽",
                    description = "",
                    code = { """
                        NativeSplit(
                            defaultSize = NativeSplitValue.Ratio(0.4f),
                            min = NativeSplitValue.Ratio(0.25f),
                            max = NativeSplitValue.Ratio(0.75f),
                            resizeTriggerSize = 16.dp,
                            // Compose slot receives hover / dragging state for desktop rendering.
                            resizeTrigger = { hovered, dragging ->
                                val triggerColor = when {
                                    dragging -> palette.info
                                    hovered -> palette.info.copy(alpha = 0.9f)
                                    else -> palette.info.copy(alpha = 0.78f)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(triggerColor, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    DemoXIcon("ionicons5:SwapHorizontal", size = 16.dp, tint = palette.card)
                                }
                            },
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            defaultSize = NativeSplitValue.Ratio(0.4f),
                            min = NativeSplitValue.Ratio(0.25f),
                            max = NativeSplitValue.Ratio(0.75f),
                            resizeTriggerSize = 16.dp,
                            resizeTrigger = { hovered, dragging ->
                                val triggerColor = when {
                                    dragging -> palette.info
                                    hovered -> palette.info.copy(alpha = 0.9f)
                                    else -> palette.info.copy(alpha = 0.78f)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(triggerColor, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    DemoXIcon("ionicons5:SwapHorizontal", size = 16.dp, tint = palette.card)
                                }
                            },
                            first = { SplitPane("Pane 1") },
                            second = { SplitPane("Pane 2") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "受控的属性值",
                    description = "",
                    code = { """
                        var controlledSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.8f)) }
                        var controlledInput by remember { mutableStateOf<Double?>(0.8) }

                        // Naive UI v-model:size maps to an explicit size + onUpdateSize pair.
                        NativeInputNumber(
                            value = controlledInput,
                            onValueChange = { next ->
                                controlledInput = next
                                next?.let { n ->
                                    controlledSize = NativeSplitValue.Ratio(n.toFloat().coerceIn(0f, 1f))
                                }
                            },
                            step = 0.1,
                            min = 0.0,
                            max = 1.0,
                            clearable = true,
                        )
                        NativeSplit(
                            size = controlledSize,
                            onUpdateSize = { next ->
                                controlledSize = next
                                controlledInput = splitValueToDouble(next)
                            },
                            first = { Box(Modifier.fillMaxSize().background(Color.Black)) },
                            second = { Box(Modifier.fillMaxSize().background(Color.Red)) },
                        )
                    """.trimIndent() },
                ) {
                    NativeInputNumber(
                        value = controlledInput,
                        onValueChange = { next ->
                            controlledInput = next
                            next?.let { n ->
                                controlledSize = NativeSplitValue.Ratio(n.toFloat().coerceIn(0f, 1f))
                            }
                        },
                        step = 0.1,
                        min = 0.0,
                        max = 1.0,
                        clearable = true,
                    )
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            size = controlledSize,
                            onUpdateSize = { next ->
                                controlledSize = next
                                controlledInput = splitValueToDouble(next)
                            },
                            first = { Box(Modifier.fillMaxSize().background(Color.Black)) },
                            second = { Box(Modifier.fillMaxSize().background(Color.Red)) },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "使用像素值控制尺寸",
                    description = "",
                    code = { """
                        NativeSplit(
                            // Naive UI "200px" maps to NativeSplitValue.Px(200.dp).
                            defaultSize = NativeSplitValue.Px(200.dp),
                            min = NativeSplitValue.Px(100.dp),
                            max = NativeSplitValue.Px(300.dp),
                            first = { SplitPane("Pane 1:\nmin 100dp\ndefault 200dp\nmax 300dp") },
                            second = { SplitPane("Pane 2") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 200.dp) {
                        NativeSplit(
                            defaultSize = NativeSplitValue.Px(200.dp),
                            min = NativeSplitValue.Px(100.dp),
                            max = NativeSplitValue.Px(300.dp),
                            first = { SplitPane("Pane 1:\nmin 100dp\ndefault 200dp\nmax 300dp") },
                            second = { SplitPane("Pane 2") },
                        )
                    }
                },
            ) },
        )
    }

    DocSection(title = "Compose 增强", subtitle = "不破坏 Naive 对齐语义，增强桌面交互体验") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "禁用与 watch-props",
                    description = "禁用拖拽，并监听 defaultSize 变化重置非受控值。",
                    code = { """
                        NativeSplit(
                            disabled = true,
                            defaultSize = NativeSplitValue.Ratio(0.5f),
                            watchProps = setOf(NativeSplitWatchProp.DefaultSize),
                            first = { SplitPane("面板一\ndisabled=true") },
                            second = { SplitPane("面板二\n分隔条隐藏") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            disabled = true,
                            defaultSize = NativeSplitValue.Ratio(0.5f),
                            watchProps = setOf(NativeSplitWatchProp.DefaultSize),
                            first = { SplitPane("面板一\ndisabled=true") },
                            second = { SplitPane("面板二\n分隔条隐藏") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "双击重置 + 键盘步进",
                    description = "双击分隔条回到默认值；键盘步进距离可配置，便于桌面精调。",
                    code = { """
                        var enhancedSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.35f)) }
                        NativeSplit(
                            size = enhancedSize,
                            defaultSize = NativeSplitValue.Ratio(0.35f),
                            keyboardStep = 20.dp,
                            doubleClickToReset = true,
                            onUpdateSize = { enhancedSize = it },
                            onResetByDoubleClick = { enhancedSize = it },
                            first = { SplitPane("面板一\n双击分隔条可重置") },
                            second = { SplitPane("面板二\n方向键每次 20dp") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            size = enhancedSize,
                            defaultSize = NativeSplitValue.Ratio(0.35f),
                            keyboardStep = 20.dp,
                            doubleClickToReset = true,
                            onUpdateSize = { enhancedSize = it },
                            onResetByDoubleClick = { enhancedSize = it },
                            first = { SplitPane("面板一\n双击分隔条可重置") },
                            second = { SplitPane("面板二\n方向键每次 20dp") },
                        )
                    }
                    Text(
                        text = demoText(
                            "当前 size：{size}（支持双击重置）",
                            mapOf("size" to splitValueLabel(enhancedSize)),
                        ),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "吸附点 Snap",
                    description = "拖拽结束后吸附到最近预设点，适合固定分栏比例场景。",
                    code = { """
                        var snapSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }
                        NativeSplit(
                            size = snapSize,
                            snapPoints = listOf(
                                NativeSplitValue.Ratio(0.2f),
                                NativeSplitValue.Ratio(0.5f),
                                NativeSplitValue.Ratio(0.8f),
                            ),
                            snapThreshold = 18.dp,
                            onUpdateSize = { snapSize = it },
                            first = { SplitPane("面板一\n20% / 50% / 80%") },
                            second = { SplitPane("面板二\n结束拖拽时自动吸附") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            size = snapSize,
                            snapPoints = listOf(
                                NativeSplitValue.Ratio(0.2f),
                                NativeSplitValue.Ratio(0.5f),
                                NativeSplitValue.Ratio(0.8f),
                            ),
                            snapThreshold = 18.dp,
                            onUpdateSize = { snapSize = it },
                            first = { SplitPane("面板一\n20% / 50% / 80%") },
                            second = { SplitPane("面板二\n结束拖拽时自动吸附") },
                        )
                    }
                    Text(
                        text = demoText(
                            "当前 size：{size}（吸附阈值 18dp）",
                            mapOf("size" to splitValueLabel(snapSize)),
                        ),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeSplit API",
        rows = listOf(
            DocApiRow("direction", "NativeSplitDirection", "Horizontal", "分割方向（Horizontal / Vertical）"),
            DocApiRow("resizeTriggerSize", "Dp", "3.dp", "分隔条触发区域大小（对齐 Naive 默认 3）"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用分割"),
            DocApiRow("defaultSize", "NativeSplitValue", "Ratio(0.5f)", "非受控默认值，对应 default-size"),
            DocApiRow("size", "NativeSplitValue?", "null", "受控值，对应 size"),
            DocApiRow("min", "NativeSplitValue", "Ratio(0f)", "最小值，对应 min"),
            DocApiRow("max", "NativeSplitValue", "Ratio(1f)", "最大值，对应 max"),
            DocApiRow("watchProps", "Set<NativeSplitWatchProp>", "emptySet()", "监听默认属性变化（当前支持 DefaultSize）"),
            DocApiRow("pane1Modifier", "Modifier", "Modifier", "第一面板样式；Compose 对应 pane1-class / pane1-style"),
            DocApiRow("pane2Modifier", "Modifier", "Modifier", "第二面板样式；Compose 对应 pane2-class / pane2-style"),
            DocApiRow("resizeTrigger", "@Composable (hovered, dragging) -> Unit", "null", "分隔条插槽；Compose 额外提供 hovered / dragging 状态"),
            DocApiRow("first / second", "@Composable () -> Unit", "-", "两个面板内容（对应 #1 / #2）"),
            DocApiRow("modifier", "Modifier", "Modifier", "组件外层修饰"),
            DocApiRow("keyboardStep", "Dp", "8.dp", "方向键调整步进（Compose 增强）"),
            DocApiRow("doubleClickToReset", "Boolean", "false", "双击分隔条恢复 defaultSize（Compose 增强）"),
            DocApiRow("snapPoints", "List<NativeSplitValue>", "emptyList()", "拖拽结束时吸附目标点（Compose 增强）"),
            DocApiRow("snapThreshold", "Dp", "8.dp", "触发吸附的距离阈值（Compose 增强）"),
        ),
        eventRows = listOf(
            DocApiRow("onDragStart", "((NativeSplitValue) -> Unit)?", "null", "开始拖拽；Compose 回调返回当前 size，Naive UI 返回 DOM Event"),
            DocApiRow("onDragMove", "((NativeSplitValue) -> Unit)?", "null", "拖拽中；Compose 回调返回当前 size，Naive UI 返回 DOM Event"),
            DocApiRow("onDragEnd", "((NativeSplitValue) -> Unit)?", "null", "结束拖拽；Compose 回调返回最终 size，Naive UI 返回 DOM Event"),
            DocApiRow("onUpdateSize", "((NativeSplitValue) -> Unit)?", "null", "size 更新；对应 on-update:size / onUpdateSize"),
            DocApiRow("onResetByDoubleClick", "((NativeSplitValue) -> Unit)?", "null", "双击重置后回调（Compose 增强）"),
        ),
    )

    DocApiSection(
        title = "类型说明",
        rows = listOf(
            DocApiRow("NativeSplitDirection", "enum", "Horizontal", "Horizontal / Vertical"),
            DocApiRow("NativeSplitWatchProp", "enum", "-", "DefaultSize"),
            DocApiRow("NativeSplitValue.Ratio(value)", "data class", "-", "比例值（0 ~ 1），对应 Naive number"),
            DocApiRow("NativeSplitValue.Px(value)", "data class", "-", "像素值（Dp），对应 Naive \"\${number}px\""),
        ),
    )

    DocApiSection(
        title = "Interaction / Platform Differences",
        titleKey = "demo.pages.split.apiSections.interaction",
        rows = listOf(
            DocApiRow(
                name = "pointer cursor",
                type = "Platform mapping",
                defaultValue = "-",
                description = "Desktop/Web 使用 ew-resize / ns-resize；Android 外接鼠标使用系统双向 resize 指针。纯触控设备没有 hover 光标，但拖拽行为不变。",
                descriptionKey = "demo.pages.split.api.interaction.pointerCursor",
            ),
            DocApiRow(
                name = "input modes",
                type = "Mouse / touch / keyboard",
                defaultValue = "-",
                description = "鼠标和触控可拖拽；分隔条获得焦点后可用方向键按 keyboardStep 调整。组件必须放在宽高有界的容器中。",
                descriptionKey = "demo.pages.split.api.interaction.inputModes",
            ),
        ),
    )

}

@Composable
private fun SplitPanelLane(
    height: Dp = 200.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        content()
    }
}

@Composable
private fun SplitPane(
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Text(
            text = text,
            color = palette.text,
            lineHeight = 20.sp,
            fontSize = 14.sp,
        )
    }
}

private fun splitValueLabel(value: NativeSplitValue): String {
    return when (value) {
        is NativeSplitValue.Ratio -> "${(value.value * 100).toInt()}%"
        is NativeSplitValue.Px -> "${value.value.value.toInt()}dp"
    }
}

private fun splitValueToDouble(value: NativeSplitValue): Double? {
    return when (value) {
        is NativeSplitValue.Ratio -> {
            (value.value * 100).toInt() / 100.0
        }
        is NativeSplitValue.Px -> value.value.value.toDouble()
    }
}

private fun pushSplitMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}
