package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import xyz.labmem.nativeui.components.NativeIcon
import xyz.labmem.nativeui.components.NativeIconWrapper
import xyz.labmem.nativeui.components.NativeInputNumber
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSlider
import xyz.labmem.nativeui.components.NativeSliderMark
import xyz.labmem.nativeui.components.NativeSliderRangeValue
import xyz.labmem.nativeui.components.NativeSliderSingleValue
import xyz.labmem.nativeui.components.NativeSliderStep
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun SliderPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette

    DocPageHeader(
        title = "滑动选择 Slider",
        subtitle = "按 naive-ui-ref 的 slider zhCN demo 结构落到当前 Native UI 文档页，覆盖单值、范围、标记、tooltip、反转、垂直、自定义标记与自定义 thumb。",
    )

    DocIntroSection(
        summary = "NativeSlider 保留 Naive UI Slider 的核心交互语义，同时继续走项目现有 token、状态优先级和文档页结构。",
        notes = listOf(
            "颜色、阴影、边框与 tooltip 都来自 NativeThemeDefaults.semantic.slider。",
            "范围模式保留两个 handle 的原始身份，fill 与 mark 激活区按当前最小值和最大值显示。",
            "示例顺序对齐 naive-ui-ref/src/slider/demos/zhCN，避免只补零散 case。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "示例结构对齐 Naive UI slider zhCN demo") {
        DocCardGrid {
            listOf(
                sliderCard("基础用法", "单值滑动，配合数字输入联动。", basicSliderCode()) {
                    var value by remember { mutableStateOf(50f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = NativeSliderSingleValue(value),
                            onValueChange = { value = (it as NativeSliderSingleValue).value },
                            step = NativeSliderStep.Fixed(10f),
                        )
                        NativeInputNumber(
                            value = value.toDouble(),
                            onValueChange = { value = (it ?: 0.0).toFloat() },
                            size = NativeSize.Small,
                        )
                    }
                },
                sliderCard("范围", "双 thumb 范围选择，保留两个 handle 的独立值。", rangeSliderCode()) {
                    var start by remember { mutableStateOf(20f) }
                    var end by remember { mutableStateOf(70f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = NativeSliderRangeValue(start, end),
                            onValueChange = {
                                val range = it as NativeSliderRangeValue
                                start = range.start
                                end = range.end
                            },
                            range = true,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.width(150.dp)) {
                                NativeInputNumber(
                                    value = start.toDouble(),
                                    onValueChange = { start = (it ?: 0.0).toFloat() },
                                    modifier = Modifier.fillMaxWidth(),
                                    size = NativeSize.Small,
                                )
                            }
                            Box(modifier = Modifier.width(150.dp)) {
                                NativeInputNumber(
                                    value = end.toDouble(),
                                    onValueChange = { end = (it ?: 0.0).toFloat() },
                                    modifier = Modifier.fillMaxWidth(),
                                    size = NativeSize.Small,
                                )
                            }
                        }
                    }
                },
                sliderCard("标记", "marks 参与轨道显示，范围内的 mark 使用激活色。", markSliderCode()) {
                    var start by remember { mutableStateOf(34f) }
                    var end by remember { mutableStateOf(75f) }
                    NativeSlider(
                        value = NativeSliderRangeValue(start, end),
                        onValueChange = {
                            val range = it as NativeSliderRangeValue
                            start = range.start
                            end = range.end
                        },
                        range = true,
                        step = NativeSliderStep.Fixed(10f),
                        marks = mapOf(
                            34f to NativeSliderMark.text("太棒了"),
                            75f to NativeSliderMark.text("不错"),
                        ),
                    )
                },
                sliderCard("限制可选值", "step = Mark 时，只能选择 marks 中定义的值。", markOnlySliderCode()) {
                    var value by remember { mutableStateOf(0f) }
                    NativeSlider(
                        value = NativeSliderSingleValue(value),
                        onValueChange = { value = (it as NativeSliderSingleValue).value },
                        marks = mapOf(
                            0f to NativeSliderMark.text("0°C"),
                            20f to NativeSliderMark.text("20°C"),
                            37f to NativeSliderMark.text("37°C"),
                            100f to NativeSliderMark.text("100°C"),
                        ),
                        step = NativeSliderStep.Mark,
                    )
                },
                sliderCard("Tooltip", "支持禁用 tooltip、格式化 tooltip、单值常显 tooltip。", tooltipSliderCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeSlider(defaultValue = NativeSliderSingleValue(50f), tooltip = false, step = NativeSliderStep.Fixed(10f))
                        NativeSlider(
                            defaultValue = NativeSliderSingleValue(50f),
                            step = NativeSliderStep.Fixed(10f),
                            formatTooltip = { "强度 ${it.roundToInt()}%" },
                        )
                        NativeSlider(defaultValue = NativeSliderSingleValue(77f), showTooltip = true)
                    }
                },
                sliderCard("禁用与反向", "禁用态与 reverse 轨道反转。", reverseSliderCode()) {
                    var value by remember { mutableStateOf(30f) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeSlider(defaultValue = NativeSliderSingleValue(50f), disabled = true)
                        NativeSlider(
                            value = NativeSliderSingleValue(value),
                            onValueChange = { value = (it as NativeSliderSingleValue).value },
                            reverse = true,
                            step = NativeSliderStep.Fixed(10f),
                        )
                        NativeInputNumber(
                            value = value.toDouble(),
                            onValueChange = { value = (it ?: 0.0).toFloat() },
                            size = NativeSize.Small,
                        )
                    }
                },
                sliderCard("垂直", "支持 vertical、range、reverse 与 marks。", verticalSliderCode()) {
                    var start by remember { mutableStateOf(20f) }
                    var end by remember { mutableStateOf(70f) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeSlider(
                            defaultValue = NativeSliderSingleValue(77f),
                            modifier = Modifier.height(236.dp),
                            vertical = true,
                        )
                        NativeSlider(
                            defaultValue = NativeSliderSingleValue(20f),
                            modifier = Modifier.height(236.dp),
                            vertical = true,
                            reverse = true,
                        )
                        NativeSlider(
                            defaultValue = NativeSliderSingleValue(30f),
                            modifier = Modifier.height(236.dp),
                            vertical = true,
                            disabled = true,
                        )
                        Box(modifier = Modifier.width(102.dp).height(236.dp), contentAlignment = Alignment.Center) {
                            NativeSlider(
                                value = NativeSliderRangeValue(start, end),
                                onValueChange = {
                                    val range = it as NativeSliderRangeValue
                                    start = range.start
                                    end = range.end
                                },
                                vertical = true,
                                range = true,
                                marks = mapOf(
                                    0f to NativeSliderMark.text("0°C"),
                                    20f to NativeSliderMark.text("20°C"),
                                    37f to NativeSliderMark.text("37°C"),
                                    100f to NativeSliderMark.text("100°C"),
                                ),
                            )
                        }
                    }
                },
                sliderCard("自定义 Thumb", "thumb 插槽对齐 Naive UI 的 thumb slot。", customThumbCode()) {
                    var value by remember { mutableStateOf(50f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = NativeSliderSingleValue(value),
                            onValueChange = { value = (it as NativeSliderSingleValue).value },
                        ) { active ->
                            NativeIconWrapper(
                                size = 24.dp,
                                borderRadius = 12.dp,
                                color = if (active) palette.primary else palette.primary.copy(alpha = 0.92f),
                            ) {
                                NativeIcon(size = 18.dp) {
                                    DemoXIcon("fluent:AnimalCat24Regular", size = 18.dp, tint = Color.White)
                                }
                            }
                        }
                        NativeInputNumber(
                            value = value.toDouble(),
                            onValueChange = { value = (it ?: 0.0).toFloat() },
                            size = NativeSize.Small,
                        )
                    }
                },
                sliderCard("自定义 Marks", "同时展示普通 marks 与自定义 marks 内容。", customMarksCode()) {
                    var start by remember { mutableStateOf(20f) }
                    var end by remember { mutableStateOf(70f) }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(252.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.width(94.dp).height(236.dp), contentAlignment = Alignment.Center) {
                            NativeSlider(
                                value = NativeSliderRangeValue(start, end),
                                onValueChange = {
                                    val range = it as NativeSliderRangeValue
                                    start = range.start
                                    end = range.end
                                },
                                vertical = true,
                                range = true,
                                marks = mapOf(
                                    0f to NativeSliderMark.text("0°C"),
                                    20f to NativeSliderMark.text("20°C"),
                                    60f to NativeSliderMark.text("60°C"),
                                    100f to NativeSliderMark.text("100°C"),
                                ),
                            )
                        }
                        Box(modifier = Modifier.width(142.dp).height(236.dp), contentAlignment = Alignment.Center) {
                            NativeSlider(
                                value = NativeSliderRangeValue(start, end),
                                onValueChange = {
                                    val range = it as NativeSliderRangeValue
                                    start = range.start
                                    end = range.end
                                },
                                vertical = true,
                                range = true,
                                marks = mapOf(
                                    0f to NativeSliderMark.custom { SliderTempMark("0°C", Color(0xFF0048BA)) },
                                    20f to NativeSliderMark.custom { SliderTempMark("20°C", Color(0xFF00BFFF)) },
                                    60f to NativeSliderMark.custom { SliderTempMark("60°C", Color(0xFFFFA500)) },
                                    100f to NativeSliderMark.custom { SliderTempMark("100°C", Color(0xFFFF4500)) },
                                ),
                            )
                        }
                    }
                },
                sliderCard("键盘", "聚焦 thumb 后可用方向键调节。", keyboardCode()) {
                    Text("先点击 thumb 聚焦，再按方向键。", color = palette.textMuted, fontSize = 12.sp)
                    NativeSlider(
                        defaultValue = NativeSliderSingleValue(40f),
                        keyboard = true,
                        step = NativeSliderStep.Fixed(5f),
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeSlider API",
        rows = listOf(
            DocApiRow("value", "NativeSliderValue?", "null", "受控值；单值用 NativeSliderSingleValue，范围用 NativeSliderRangeValue"),
            DocApiRow("defaultValue", "NativeSliderValue", "NativeSliderSingleValue(0f)", "非受控默认值"),
            DocApiRow("marks", "Map<Float, NativeSliderMark>", "emptyMap()", "轨道标记，支持文本或自定义内容"),
            DocApiRow("disabled", "Boolean", "false", "禁用状态"),
            DocApiRow("formatTooltip", "((Float) -> String)?", "null", "格式化 tooltip 文案"),
            DocApiRow("keyboard", "Boolean", "true", "是否允许方向键调节"),
            DocApiRow("min / max", "Float", "0 / 100", "最小值和最大值"),
            DocApiRow("step", "NativeSliderStep", "Fixed(1f)", "固定步进或仅允许 marks 值"),
            DocApiRow("range", "Boolean", "false", "是否启用双 thumb 范围模式"),
            DocApiRow("vertical", "Boolean", "false", "垂直模式"),
            DocApiRow("reverse", "Boolean", "false", "轨道反向"),
            DocApiRow("tooltip", "Boolean", "true", "是否显示 tooltip"),
            DocApiRow("showTooltip", "Boolean", "false", "单值模式下常显 tooltip"),
            DocApiRow("size", "NativeSize", "Medium", "Tiny / Small / Medium / Large"),
            DocApiRow("thumb", "@Composable (Boolean) -> Unit", "null", "自定义 thumb 内容，参数表示当前是否活跃"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange", "((NativeSliderValue) -> Unit)?", "null", "值变化回调"),
            DocApiRow("onUpdateValue", "((NativeSliderValue) -> Unit)?", "null", "对齐 Naive UI 命名的更新回调"),
            DocApiRow("onDragStart", "(() -> Unit)?", "null", "开始拖拽时触发"),
            DocApiRow("onDragEnd", "(() -> Unit)?", "null", "结束拖拽时触发"),
        ),
    )

    DocApiSection(
        title = "辅助类型 API",
        rows = listOf(
            DocApiRow("NativeSliderSingleValue", "data class", "-", "单值模型"),
            DocApiRow("NativeSliderRangeValue", "data class", "-", "范围模型，保留两个 handle 的原始顺序"),
            DocApiRow("NativeSliderStep.Fixed / Mark", "sealed interface", "-", "固定步进 / 仅允许 marks"),
            DocApiRow("NativeSliderMark", "data class", "-", "label 或 content 二选一"),
        ),
    )

    DocSummarySection(
        summary = "Slider 现在按项目主题 token 接入，并把 range、step=mark、tooltip、reverse、vertical、custom thumb、custom marks 的 demo 结构对齐到了 naive-ui-ref。",
        highlights = listOf(
            "范围模式保留两个 thumb 的独立身份，显示区间按当前 min/max 计算。",
            "step = Mark 时只在 marks 定义值之间吸附；键盘步进也走同一套 mark 选择逻辑。",
            "反转、垂直、自定义 thumb 与自定义 marks 都在文档页里单独可验收。",
        ),
    )
}

@Composable
private fun SliderTempMark(
    label: String,
    color: Color,
) {
    Row(
        modifier = Modifier.width(100.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemoXIcon(
            key = "fluent:Temperature16Regular",
            size = 14.dp,
            tint = color,
        )
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
    }
}

private fun sliderCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

private fun basicSliderCode(): String = """
    var value by remember { mutableStateOf(50f) }

    // 基础单值滑动，与输入框联动
    NativeSlider(
        value = NativeSliderSingleValue(value),
        onValueChange = { value = (it as NativeSliderSingleValue).value },
        step = NativeSliderStep.Fixed(10f),
    )

    NativeInputNumber(
        value = value.toDouble(),
        onValueChange = { value = (it ?: 0.0).toFloat() },
        size = NativeSize.Small,
    )
""".trimIndent()

private fun rangeSliderCode(): String = """
    var start by remember { mutableStateOf(20f) }
    var end by remember { mutableStateOf(70f) }

    // 范围模式保留两个 handle 的独立值
    NativeSlider(
        value = NativeSliderRangeValue(start, end),
        onValueChange = {
            val range = it as NativeSliderRangeValue
            start = range.start
            end = range.end
        },
        range = true,
    )

    // 每个 handle 对应一个输入框
    NativeInputNumber(value = start.toDouble(), onValueChange = { start = (it ?: 0.0).toFloat() }, size = NativeSize.Small)
    NativeInputNumber(value = end.toDouble(), onValueChange = { end = (it ?: 0.0).toFloat() }, size = NativeSize.Small)
""".trimIndent()

private fun markSliderCode(): String = """
    var start by remember { mutableStateOf(34f) }
    var end by remember { mutableStateOf(75f) }

    // marks 同时参与轨道刻度点与标签
    NativeSlider(
        value = NativeSliderRangeValue(start, end),
        onValueChange = {
            val range = it as NativeSliderRangeValue
            start = range.start
            end = range.end
        },
        range = true,
        step = NativeSliderStep.Fixed(10f),
        marks = mapOf(
            34f to NativeSliderMark.text("太棒了"),
            75f to NativeSliderMark.text("不错"),
        ),
    )
""".trimIndent()

private fun markOnlySliderCode(): String = """
    var value by remember { mutableStateOf(0f) }

    // step = Mark 时只允许吸附到 marks 定义值
    NativeSlider(
        value = NativeSliderSingleValue(value),
        onValueChange = { value = (it as NativeSliderSingleValue).value },
        marks = mapOf(
            0f to NativeSliderMark.text("0°C"),
            20f to NativeSliderMark.text("20°C"),
            37f to NativeSliderMark.text("37°C"),
            100f to NativeSliderMark.text("100°C"),
        ),
        step = NativeSliderStep.Mark,
    )
""".trimIndent()

private fun tooltipSliderCode(): String = """
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 关闭 tooltip
        NativeSlider(defaultValue = NativeSliderSingleValue(50f), tooltip = false, step = NativeSliderStep.Fixed(10f))

        // 自定义 tooltip 文案
        NativeSlider(
            defaultValue = NativeSliderSingleValue(50f),
            step = NativeSliderStep.Fixed(10f),
            formatTooltip = { "强度 ${'$'}{it.roundToInt()}%" },
        )

        // 单值常显 tooltip
        NativeSlider(defaultValue = NativeSliderSingleValue(77f), showTooltip = true)
    }
""".trimIndent()

private fun reverseSliderCode(): String = """
    var value by remember { mutableStateOf(30f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeSlider(defaultValue = NativeSliderSingleValue(50f), disabled = true)

        // reverse 会反转轨道与键盘方向
        NativeSlider(
            value = NativeSliderSingleValue(value),
            onValueChange = { value = (it as NativeSliderSingleValue).value },
            reverse = true,
            step = NativeSliderStep.Fixed(10f),
        )

        NativeInputNumber(
            value = value.toDouble(),
            onValueChange = { value = (it ?: 0.0).toFloat() },
            size = NativeSize.Small,
        )
    }
""".trimIndent()

private fun verticalSliderCode(): String = """
    var start by remember { mutableStateOf(20f) }
    var end by remember { mutableStateOf(70f) }

    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        // 默认垂直
        NativeSlider(defaultValue = NativeSliderSingleValue(77f), vertical = true)

        // 反向垂直
        NativeSlider(defaultValue = NativeSliderSingleValue(20f), vertical = true, reverse = true)

        // 禁用垂直
        NativeSlider(defaultValue = NativeSliderSingleValue(30f), vertical = true, disabled = true)

        // 带 marks 的范围垂直
        NativeSlider(
            value = NativeSliderRangeValue(start, end),
            onValueChange = {
                val range = it as NativeSliderRangeValue
                start = range.start
                end = range.end
            },
            vertical = true,
            range = true,
            marks = mapOf(
                0f to NativeSliderMark.text("0°C"),
                20f to NativeSliderMark.text("20°C"),
                37f to NativeSliderMark.text("37°C"),
                100f to NativeSliderMark.text("100°C"),
            ),
        )
    }
""".trimIndent()

private fun customThumbCode(): String = """
    var value by remember { mutableStateOf(50f) }

    NativeSlider(
        value = NativeSliderSingleValue(value),
        onValueChange = { value = (it as NativeSliderSingleValue).value },
        step = NativeSliderStep.Fixed(10f),
    ) { active ->
        // 自定义 thumb 内容放在圆钮内部，保留外圈留白
        NativeIconWrapper(
            size = 18.dp,
            borderRadius = 9.dp,
            color = if (active) palette.primary else palette.primary.copy(alpha = 0.92f),
        ) {
            NativeIcon(size = 15.dp) {
                DemoXIcon("fluent:AnimalCat24Regular", size = 15.dp, tint = Color.White)
            }
        }
    }
""".trimIndent()

private fun customMarksCode(): String = """
    var start by remember { mutableStateOf(20f) }
    var end by remember { mutableStateOf(70f) }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
        // 普通文本 marks
        NativeSlider(
            value = NativeSliderRangeValue(start, end),
            onValueChange = {
                val range = it as NativeSliderRangeValue
                start = range.start
                end = range.end
            },
            vertical = true,
            range = true,
            marks = mapOf(
                0f to NativeSliderMark.text("0°C"),
                20f to NativeSliderMark.text("20°C"),
                60f to NativeSliderMark.text("60°C"),
                100f to NativeSliderMark.text("100°C"),
            ),
        )

        // 自定义 marks 内容
        NativeSlider(
            value = NativeSliderRangeValue(start, end),
            onValueChange = {
                val range = it as NativeSliderRangeValue
                start = range.start
                end = range.end
            },
            vertical = true,
            range = true,
            marks = mapOf(
                0f to NativeSliderMark.custom { SliderTempMark("0°C", Color(0xFF0048BA)) },
                20f to NativeSliderMark.custom { SliderTempMark("20°C", Color(0xFF00BFFF)) },
                60f to NativeSliderMark.custom { SliderTempMark("60°C", Color(0xFFFFA500)) },
                100f to NativeSliderMark.custom { SliderTempMark("100°C", Color(0xFFFF4500)) },
            ),
        )
    }
""".trimIndent()

private fun keyboardCode(): String = """
    // 点击或聚焦 thumb 后，可以直接用方向键调整
    NativeSlider(
        defaultValue = NativeSliderSingleValue(40f),
        keyboard = true,
        step = NativeSliderStep.Fixed(5f),
    )
""".trimIndent()
