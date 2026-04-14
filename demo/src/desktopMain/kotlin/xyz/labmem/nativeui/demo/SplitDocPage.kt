package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSplit
import xyz.labmem.nativeui.components.NativeSplitDirection
import xyz.labmem.nativeui.components.NativeSplitValue
import xyz.labmem.nativeui.components.NativeSplitWatchProp
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun SplitPageAdvanced() {
    val palette = NativeThemeDefaults.palette

    var basicSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }
    var verticalSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }
    var eventSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }
    var controlledSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.8f)) }
    var controlledInput by remember { mutableStateOf("0.8") }

    var dragStartCount by remember { mutableIntStateOf(0) }
    var dragMoveCount by remember { mutableIntStateOf(0) }
    var dragEndCount by remember { mutableIntStateOf(0) }

    var enhancedSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.35f)) }
    var snapSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }

    DocPageHeader(
        title = "分割面板 Split",
        subtitle = "按 Naive UI 文档结构展示，并补充 Compose Desktop 增强能力。",
    )

    DocIntroSection(
        summary = "Split 用于把容器拆成两个可调区域，用户可通过拖拽分隔条调整占比或像素尺寸。",
        notes = listOf(
            "官方示例顺序已对齐：basic / vertical / nest / event / slot / controlled / pixel-value。",
            "语义一致：default-size、size、min、max、resize-trigger-size、watch-props。",
            "本页增加 Compose 扩展：双击重置、吸附点、键盘步进。",
        ),
    )

    NativeSection(
        title = "组件示例",
        subtitle = "每个官方用法单独卡片展示，可切换查看当前示例代码",
    ) {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "对应 Naive UI basic：横向分割，限制最小和最大比例。",
                    code = { """
                        var basicSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.5f)) }
                        NativeSplit(
                            size = basicSize,
                            min = NativeSplitValue.Ratio(0.25f),
                            max = NativeSplitValue.Ratio(0.75f),
                            onUpdateSize = { basicSize = it },
                            first = { SplitPane("面板一", "最小 25% / 最大 75%") },
                            second = { SplitPane("面板二", "拖拽中间分隔条") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            size = basicSize,
                            min = NativeSplitValue.Ratio(0.25f),
                            max = NativeSplitValue.Ratio(0.75f),
                            onUpdateSize = { basicSize = it },
                            first = { SplitPane("面板一", "最小 25% / 最大 75%") },
                            second = { SplitPane("面板二", "拖拽中间分隔条") },
                        )
                    }
                    Text(
                        text = "当前 size：${splitValueLabel(basicSize)}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "垂直分割",
                    description = "对应 Naive UI vertical：direction = Vertical。",
                    code = { """
                        NativeSplit(
                            direction = NativeSplitDirection.Vertical,
                            size = verticalSize,
                            onUpdateSize = { verticalSize = it },
                            first = { SplitPane("上方面板", "可拖拽调整高度") },
                            second = { SplitPane("下方面板", "支持键盘上下微调") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 320.dp) {
                        NativeSplit(
                            direction = NativeSplitDirection.Vertical,
                            size = verticalSize,
                            onUpdateSize = { verticalSize = it },
                            first = { SplitPane("上方面板", "可拖拽调整高度") },
                            second = { SplitPane("下方面板", "支持键盘上下微调") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "嵌套分割",
                    description = "对应 Naive UI nest：Split 内再嵌套 Split。",
                    code = { """
                        NativeSplit(
                            defaultSize = NativeSplitValue.Ratio(0.38f),
                            first = { SplitPane("Pane 1", "左侧") },
                            second = {
                                NativeSplit(direction = NativeSplitDirection.Vertical) {
                                    first = { SplitPane("Pane 2", "右上") }
                                    second = {
                                        NativeSplit {
                                            first = { SplitPane("Pane 3", "右下左") }
                                            second = { SplitPane("Pane 4", "右下右") }
                                        }
                                    }
                                }
                            },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane(height = 320.dp) {
                        NativeSplit(
                            defaultSize = NativeSplitValue.Ratio(0.38f),
                            first = { SplitPane("Pane 1", "左侧") },
                            second = {
                                NativeSplit(
                                    direction = NativeSplitDirection.Vertical,
                                    defaultSize = NativeSplitValue.Ratio(0.5f),
                                    first = { SplitPane("Pane 2", "右上") },
                                    second = {
                                        NativeSplit(
                                            defaultSize = NativeSplitValue.Ratio(0.5f),
                                            first = { SplitPane("Pane 3", "右下左") },
                                            second = { SplitPane("Pane 4", "右下右") },
                                        )
                                    },
                                )
                            },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "对应 Naive UI event：drag-start / drag-move / drag-end。",
                    code = { """
                        NativeSplit(
                            size = eventSize,
                            onUpdateSize = { eventSize = it },
                            onDragStart = { dragStartCount += 1 },
                            onDragMove = { dragMoveCount += 1 },
                            onDragEnd = { dragEndCount += 1 },
                            first = { SplitPane("面板一", "拖拽查看事件计数") },
                            second = { SplitPane("面板二", "start / move / end") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            size = eventSize,
                            onUpdateSize = { eventSize = it },
                            onDragStart = { dragStartCount += 1 },
                            onDragMove = { dragMoveCount += 1 },
                            onDragEnd = { dragEndCount += 1 },
                            first = { SplitPane("面板一", "拖拽查看事件计数") },
                            second = { SplitPane("面板二", "start / move / end") },
                        )
                    }
                    Text(
                        text = "start=$dragStartCount  move=$dragMoveCount  end=$dragEndCount  size=${splitValueLabel(eventSize)}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "插槽自定义分隔条",
                    description = "对应 Naive UI slot：自定义 resize-trigger 内容。",
                    code = { """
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
                                    Text("⇆", color = palette.card)
                                }
                            },
                            first = { SplitPane("面板一", "支持自定义分隔条") },
                            second = { SplitPane("面板二", "根据 hovered / dragging 渲染不同状态") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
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
                                    Text("⇆", color = palette.card, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            },
                            first = { SplitPane("面板一", "自定义触发器左侧") },
                            second = { SplitPane("面板二", "自定义触发器右侧") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "受控模式",
                    description = "对应 Naive UI controlled：外部输入值控制 split size。",
                    code = { """
                        var controlledSize by remember { mutableStateOf<NativeSplitValue>(NativeSplitValue.Ratio(0.8f)) }
                        var controlledInput by remember { mutableStateOf("0.8") }

                        NativeTextField(
                            value = controlledInput,
                            onValueChange = { next ->
                                controlledInput = next
                                next.toFloatOrNull()?.let { n ->
                                    controlledSize = NativeSplitValue.Ratio(n.coerceIn(0f, 1f))
                                }
                            },
                            type = NativeInputType.Number,
                        )
                        NativeSplit(
                            size = controlledSize,
                            onUpdateSize = { next ->
                                controlledSize = next
                                controlledInput = splitValueToInput(next)
                            },
                            first = { SplitPane("面板一", "受控值：${'$'}controlledInput") },
                            second = { SplitPane("面板二", "拖拽会反向更新输入框") },
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = controlledInput,
                        onValueChange = { next ->
                            controlledInput = next
                            next.toFloatOrNull()?.let { n ->
                                controlledSize = NativeSplitValue.Ratio(n.coerceIn(0f, 1f))
                            }
                        },
                        type = NativeInputType.Number,
                        placeholder = "请输入 0 ~ 1 之间的比例值",
                    )
                    SplitPanelLane {
                        NativeSplit(
                            size = controlledSize,
                            onUpdateSize = { next ->
                                controlledSize = next
                                controlledInput = splitValueToInput(next)
                            },
                            first = { SplitPane("面板一", "受控值：$controlledInput") },
                            second = { SplitPane("面板二", "拖拽会反向更新输入框") },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "像素值",
                    description = "对应 Naive UI pixel-value：min/max/default-size 使用像素值。",
                    code = { """
                        NativeSplit(
                            defaultSize = NativeSplitValue.Px(200.dp),
                            min = NativeSplitValue.Px(100.dp),
                            max = NativeSplitValue.Px(300.dp),
                            first = { SplitPane("面板一", "min 100dp / default 200dp / max 300dp") },
                            second = { SplitPane("面板二", "像素值分割") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            defaultSize = NativeSplitValue.Px(200.dp),
                            min = NativeSplitValue.Px(100.dp),
                            max = NativeSplitValue.Px(300.dp),
                            first = { SplitPane("面板一", "min 100dp / default 200dp / max 300dp") },
                            second = { SplitPane("面板二", "像素值分割") },
                        )
                    }
                },
            ) },
        )
    }

    NativeSection(title = "Compose 增强", subtitle = "不破坏 Naive 对齐语义，增强桌面交互体验") {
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
                            first = { SplitPane("面板一", "disabled=true") },
                            second = { SplitPane("面板二", "分隔条隐藏") },
                        )
                    """.trimIndent() },
                ) {
                    SplitPanelLane {
                        NativeSplit(
                            disabled = true,
                            defaultSize = NativeSplitValue.Ratio(0.5f),
                            watchProps = setOf(NativeSplitWatchProp.DefaultSize),
                            first = { SplitPane("面板一", "disabled=true") },
                            second = { SplitPane("面板二", "分隔条隐藏") },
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
                            first = { SplitPane("面板一", "双击分隔条可重置") },
                            second = { SplitPane("面板二", "方向键每次 20dp") },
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
                            first = { SplitPane("面板一", "双击分隔条可重置") },
                            second = { SplitPane("面板二", "方向键每次 20dp") },
                        )
                    }
                    Text(
                        text = "当前 size：${splitValueLabel(enhancedSize)}（支持双击重置）",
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
                            first = { SplitPane("面板一", "20% / 50% / 80%") },
                            second = { SplitPane("面板二", "结束拖拽时自动吸附") },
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
                            first = { SplitPane("面板一", "20% / 50% / 80%") },
                            second = { SplitPane("面板二", "结束拖拽时自动吸附") },
                        )
                    }
                    Text(
                        text = "当前 size：${splitValueLabel(snapSize)}（吸附阈值 18dp）",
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
            DocApiRow("pane1Modifier", "Modifier", "Modifier", "第一面板样式（对应 pane1-style/class）"),
            DocApiRow("pane2Modifier", "Modifier", "Modifier", "第二面板样式（对应 pane2-style/class）"),
            DocApiRow("resizeTrigger", "@Composable (hovered, dragging) -> Unit", "null", "分隔条插槽（对应 resize-trigger）"),
            DocApiRow("first / second", "@Composable () -> Unit", "-", "两个面板内容（对应 #1 / #2）"),
            DocApiRow("modifier", "Modifier", "Modifier", "组件外层修饰"),
            DocApiRow("keyboardStep", "Dp", "8.dp", "方向键调整步进（Compose 增强）"),
            DocApiRow("doubleClickToReset", "Boolean", "false", "双击分隔条恢复 defaultSize（Compose 增强）"),
            DocApiRow("snapPoints", "List<NativeSplitValue>", "emptyList()", "拖拽结束时吸附目标点（Compose 增强）"),
            DocApiRow("snapThreshold", "Dp", "8.dp", "触发吸附的距离阈值（Compose 增强）"),
        ),
        eventRows = listOf(
            DocApiRow("onDragStart", "((NativeSplitValue) -> Unit)?", "null", "开始拖拽"),
            DocApiRow("onDragMove", "((NativeSplitValue) -> Unit)?", "null", "拖拽中"),
            DocApiRow("onDragEnd", "((NativeSplitValue) -> Unit)?", "null", "结束拖拽"),
            DocApiRow("onUpdateSize", "((NativeSplitValue) -> Unit)?", "null", "size 更新（对应 on-update:size）"),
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

    DocSummarySection(
        summary = "Split 已完成官方语义对齐，并加上桌面端高频交互增强。",
        highlights = listOf(
            "官方 7 个核心示例全部覆盖，顺序一致。",
            "关键参数默认值、事件语义、插槽能力全部可对照。",
            "新增双击重置、吸附点、键盘步进，提升 Compose Desktop 可用性。",
        ),
    )
}

@Composable
private fun SplitPanelLane(
    height: Dp = 260.dp,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(palette.cardAlt)
            .border(1.dp, palette.border)
            .padding(10.dp),
    ) {
        content()
    }
}

@Composable
private fun SplitPane(
    title: String,
    desc: String,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.card)
            .border(1.dp, palette.border)
            .padding(12.dp),
    ) {
        Text(
            text = "$title\n$desc",
            color = palette.textMuted,
            lineHeight = 20.sp,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun splitValueLabel(value: NativeSplitValue): String {
    return when (value) {
        is NativeSplitValue.Ratio -> "${(value.value * 100).toInt()}%"
        is NativeSplitValue.Px -> "${value.value.value.toInt()}dp"
    }
}

private fun splitValueToInput(value: NativeSplitValue): String {
    return when (value) {
        is NativeSplitValue.Ratio -> {
            val raw = ((value.value * 100).toInt() / 100f)
            raw.toString()
        }
        is NativeSplitValue.Px -> value.value.value.toString()
    }
}
