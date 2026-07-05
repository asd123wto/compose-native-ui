package xyz.labmem.compose.nativeui.demo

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
import xyz.labmem.compose.nativeui.components.NativeIcon
import xyz.labmem.compose.nativeui.components.NativeIconWrapper
import xyz.labmem.compose.nativeui.components.NativeInputNumber
import xyz.labmem.compose.nativeui.components.NativeSlider
import xyz.labmem.compose.nativeui.components.NativeSliderMark
import xyz.labmem.compose.nativeui.components.NativeSliderMultiValue
import xyz.labmem.compose.nativeui.components.NativeSliderRangeValue
import xyz.labmem.compose.nativeui.components.NativeSliderSingleValue
import xyz.labmem.compose.nativeui.components.NativeSliderStep
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.core.NativeSize

@Composable
fun SliderPageAdvanced() {
    DocPageHeader(
        title = "滑动选择 Slider",
        subtitle = "就我所知，这东西一般就用来控制音量。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                sliderCard("基础用法", "", basicSliderCode()) {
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
                sliderCard("范围", "", rangeSliderCode()) {
                    var value by remember { mutableStateOf(NativeSliderRangeValue(50f, 70f)) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = value,
                            onValueChange = { value = it as NativeSliderRangeValue },
                            range = true,
                        )
                        NativeSpace(size = 10.dp) {
                            NativeInputNumber(
                                value = value.start.toDouble(),
                                onValueChange = { value = value.copy(start = (it ?: 0.0).toFloat()) },
                                size = NativeSize.Small,
                            )
                            NativeInputNumber(
                                value = value.end.toDouble(),
                                onValueChange = { value = value.copy(end = (it ?: 0.0).toFloat()) },
                                size = NativeSize.Small,
                            )
                        }
                    }
                },
                sliderCard("标记", "", markSliderCode()) {
                    var value by remember { mutableStateOf(NativeSliderRangeValue(50f, 70f)) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = value,
                            onValueChange = { value = it as NativeSliderRangeValue },
                            range = true,
                            step = NativeSliderStep.Fixed(10f),
                            marks = sliderBasicMarks(),
                        )
                        NativeSpace(size = 10.dp) {
                            NativeInputNumber(
                                value = value.start.toDouble(),
                                onValueChange = { value = value.copy(start = (it ?: 0.0).toFloat()) },
                                size = NativeSize.Small,
                            )
                            NativeInputNumber(
                                value = value.end.toDouble(),
                                onValueChange = { value = value.copy(end = (it ?: 0.0).toFloat()) },
                                size = NativeSize.Small,
                            )
                        }
                    }
                },
                sliderCard("限制可选值", "设定 `step=\"mark\"` 将可选值限制为标记属性所提供的值。", restrictSliderCode()) {
                    var value by remember { mutableStateOf(0f) }
                    NativeSlider(
                        value = NativeSliderSingleValue(value),
                        onValueChange = { value = (it as NativeSliderSingleValue).value },
                        marks = sliderTemperatureMarks(),
                        step = NativeSliderStep.Mark,
                    )
                },
                sliderCard("禁用", "", disabledSliderCode()) {
                    NativeSlider(defaultValue = NativeSliderSingleValue(50f), disabled = true)
                },
                sliderCard("禁用 Tooltip", "设定 `:tooltip=\"false\"` 来禁用 tooltip。", disableTooltipCode()) {
                    NativeSlider(
                        defaultValue = NativeSliderSingleValue(50f),
                        tooltip = false,
                        step = NativeSliderStep.Fixed(10f),
                    )
                },
                sliderCard("格式化弹出提示", "", formatSliderCode()) {
                    NativeSlider(
                        defaultValue = NativeSliderSingleValue(50f),
                        step = NativeSliderStep.Fixed(10f),
                        formatTooltip = { "${it.toInt()}%" },
                    )
                },
                sliderCard("倒转", "设定 `reverse` 可以将轨道倒转过来。", reverseSliderCode()) {
                    var value by remember { mutableStateOf(0f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = NativeSliderSingleValue(value),
                            onValueChange = { value = (it as NativeSliderSingleValue).value },
                            step = NativeSliderStep.Fixed(10f),
                            reverse = true,
                        )
                        NativeInputNumber(
                            value = value.toDouble(),
                            onValueChange = { value = (it ?: 0.0).toFloat() },
                            size = NativeSize.Small,
                        )
                    }
                },
                sliderCard("垂直", "设定 `vertical` 来启用垂直模式，它的高度默认依赖于容器的高度，你也可以自定义高度。", verticalSliderCode()) {
                    var value by remember { mutableStateOf(NativeSliderRangeValue(20f, 70f)) }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeSlider(defaultValue = NativeSliderSingleValue(77f), vertical = true)
                        NativeSlider(defaultValue = NativeSliderSingleValue(20f), vertical = true, reverse = true)
                        NativeSlider(defaultValue = NativeSliderSingleValue(30f), vertical = true, disabled = true)
                        NativeSlider(
                            value = value,
                            onValueChange = { value = it as NativeSliderRangeValue },
                            marks = sliderTemperatureMarks(),
                            vertical = true,
                            range = true,
                        )
                    }
                },
                sliderCard("始终显示 Tooltip", "设定 `show-tooltip` 来让 Tooltip 被一直显示。", showTooltipCode()) {
                    NativeSlider(showTooltip = true)
                },
                sliderCard("多于两个滑块", "虽然我也不知道有啥用，但是这看起来很屌。", multipleSliderCode()) {
                    var value by remember { mutableStateOf(listOf(50f, 70f, 80f, 90f)) }
                    NativeSlider(
                        value = NativeSliderMultiValue(value),
                        onValueChange = { value = (it as NativeSliderMultiValue).values },
                        range = true,
                    )
                },
                sliderCard("自定义标识", "可以使用 `thumb` 插槽自定义滑块按钮。", customThumbCode()) {
                    var value by remember { mutableStateOf(50f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = NativeSliderSingleValue(value),
                            onValueChange = { value = (it as NativeSliderSingleValue).value },
                            step = NativeSliderStep.Fixed(10f),
                        ) {
                            NativeIconWrapper(size = 24.dp, borderRadius = 12.dp) {
                                NativeIcon(size = 18.dp) {
                                    DemoXIcon("fluent:AnimalCat24Regular", size = 18.dp)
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
                sliderCard("自定义标记", "可以使用 `marks` 插槽自定义刻度。", customMarksCode()) {
                    var value by remember { mutableStateOf(NativeSliderRangeValue(20f, 70f)) }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeSlider(
                            value = value,
                            onValueChange = { value = it as NativeSliderRangeValue },
                            marks = sliderCustomBaseMarks(),
                            vertical = true,
                            range = true,
                        )
                        NativeSlider(
                            value = value,
                            onValueChange = { value = it as NativeSliderRangeValue },
                            marks = sliderCustomMarks(),
                            vertical = true,
                            range = true,
                        )
                    }
                },
                sliderCard("键盘事件", "", keyboardCode()) {
                    var value by remember { mutableStateOf(50f) }
                    var keyboard by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSwitch(
                            value = keyboard,
                            onUpdateValue = { keyboard = it as Boolean },
                        )
                        NativeSlider(
                            value = NativeSliderSingleValue(value),
                            onValueChange = { value = (it as NativeSliderSingleValue).value },
                            step = NativeSliderStep.Fixed(10f),
                            keyboard = keyboard,
                        )
                        NativeInputNumber(
                            value = value.toDouble(),
                            onValueChange = { value = (it ?: 0.0).toFloat() },
                            size = NativeSize.Small,
                        )
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeSlider API",
        rows = listOf(
            DocApiRow("value", "NativeSliderValue?", "null", "受控值"),
            DocApiRow("defaultValue", "NativeSliderValue", "NativeSliderSingleValue(0f)", "默认值"),
            DocApiRow("marks", "Map<Float, NativeSliderMark>", "emptyMap()", "Slider 上的标记"),
            DocApiRow("disabled", "Boolean?", "null", "是否禁用"),
            DocApiRow("formatTooltip", "((Float) -> String)?", "null", "格式化 tooltip"),
            DocApiRow("keyboard", "Boolean", "true", "是否可键盘控制"),
            DocApiRow("min / max", "Float", "0 / 100", "最小值和最大值"),
            DocApiRow("placement", "NativeSliderTooltipPlacement?", "null", "Tooltip 的弹出位置；null 时水平为 Top，垂直为 Right"),
            DocApiRow("range", "Boolean", "false", "是否选择范围值"),
            DocApiRow("reverse", "Boolean", "false", "是否倒转轨道"),
            DocApiRow("showTooltip", "Boolean", "false", "是否一直显示 tooltip，仅对非 range 生效"),
            DocApiRow("step", "NativeSliderStep", "Fixed(1f)", "步长或仅允许 marks 值"),
            DocApiRow("tooltip", "Boolean", "true", "是否展示 tooltip"),
            DocApiRow("vertical", "Boolean", "false", "是否启用垂直模式"),
            DocApiRow("size", "NativeSize?", "null", "Compose 扩展尺寸；显式值优先，null 时继承 FormItem 或 Slider 全局默认，最终默认 Medium"),
            DocApiRow("thumb", "@Composable (Boolean) -> Unit", "null", "滑块按钮插槽"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange", "((NativeSliderValue) -> Unit)?", "null", "值更新的回调"),
            DocApiRow("onUpdateValue", "((NativeSliderValue) -> Unit)?", "null", "值更新的回调"),
            DocApiRow("onDragStart", "(() -> Unit)?", "null", "开始拖拽的回调函数"),
            DocApiRow("onDragEnd", "(() -> Unit)?", "null", "拖拽结束的回调函数"),
        ),
    )

    DocApiSection(
        title = "辅助类型 API",
        rows = listOf(
            DocApiRow("NativeSliderSingleValue", "data class", "-", "单值模型"),
            DocApiRow("NativeSliderRangeValue", "data class", "-", "双滑块范围模型"),
            DocApiRow("NativeSliderMultiValue", "data class", "-", "多于两个滑块的值模型"),
            DocApiRow("NativeSliderStep.Fixed / Mark", "sealed interface", "-", "固定步进 / 仅允许 marks"),
            DocApiRow("NativeSliderMark", "data class", "-", "文本或自定义刻度"),
            DocApiRow("NativeSliderTooltipPlacement", "enum", "-", "Top / Right / Bottom / Left"),
        ),
    )
}

@Composable
private fun SliderTempMark(
    label: String,
    color: Color,
) {
    Row(
        modifier = Modifier.width(120.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemoXIcon(
            key = "fluent:Temperature16Regular",
            size = 24.dp,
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

private fun sliderBasicMarks(): Map<Float, NativeSliderMark> = mapOf(
    34f to NativeSliderMark.text("太棒了"),
    75f to NativeSliderMark.text("不错"),
)

private fun sliderTemperatureMarks(): Map<Float, NativeSliderMark> = mapOf(
    0f to NativeSliderMark.text("0°C"),
    20f to NativeSliderMark.text("20°C"),
    37f to NativeSliderMark.text("37°C"),
    100f to NativeSliderMark.text("100°C"),
)

private fun sliderCustomBaseMarks(): Map<Float, NativeSliderMark> = mapOf(
    0f to NativeSliderMark.text("0°C"),
    20f to NativeSliderMark.text("20°C"),
    60f to NativeSliderMark.text("60°C"),
    100f to NativeSliderMark.text("100°C"),
)

private fun sliderCustomMarks(): Map<Float, NativeSliderMark> = mapOf(
    0f to NativeSliderMark.custom { SliderTempMark("0°C", Color(0xFF0048BA)) },
    20f to NativeSliderMark.custom { SliderTempMark("20°C", Color(0xFF00BFFF)) },
    60f to NativeSliderMark.custom { SliderTempMark("60°C", Color(0xFFFFA500)) },
    100f to NativeSliderMark.custom { SliderTempMark("100°C", Color(0xFFFF4500)) },
)

private fun basicSliderCode(): String = """
    var value by remember { mutableStateOf(50f) }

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
    var value by remember { mutableStateOf(NativeSliderRangeValue(50f, 70f)) }

    NativeSlider(
        value = value,
        onValueChange = { value = it as NativeSliderRangeValue },
        range = true,
    )
""".trimIndent()

private fun markSliderCode(): String = """
    var value by remember { mutableStateOf(NativeSliderRangeValue(50f, 70f)) }

    NativeSlider(
        value = value,
        onValueChange = { value = it as NativeSliderRangeValue },
        range = true,
        step = NativeSliderStep.Fixed(10f),
        marks = mapOf(
            34f to NativeSliderMark.text("太棒了"),
            75f to NativeSliderMark.text("不错"),
        ),
    )
""".trimIndent()

private fun restrictSliderCode(): String = """
    NativeSlider(
        marks = mapOf(
            0f to NativeSliderMark.text("0°C"),
            20f to NativeSliderMark.text("20°C"),
            37f to NativeSliderMark.text("37°C"),
            100f to NativeSliderMark.text("100°C"),
        ),
        step = NativeSliderStep.Mark,
    )
""".trimIndent()

private fun disabledSliderCode(): String = """
    NativeSlider(
        defaultValue = NativeSliderSingleValue(50f),
        disabled = true,
    )
""".trimIndent()

private fun disableTooltipCode(): String = """
    NativeSlider(
        step = NativeSliderStep.Fixed(10f),
        tooltip = false,
    )
""".trimIndent()

private fun formatSliderCode(): String = """
    NativeSlider(
        defaultValue = NativeSliderSingleValue(50f),
        step = NativeSliderStep.Fixed(10f),
        formatTooltip = { "${'$'}{it.toInt()}%" },
    )
""".trimIndent()

private fun reverseSliderCode(): String = """
    var value by remember { mutableStateOf(0f) }

    NativeSlider(
        value = NativeSliderSingleValue(value),
        onValueChange = { value = (it as NativeSliderSingleValue).value },
        step = NativeSliderStep.Fixed(10f),
        reverse = true,
    )
""".trimIndent()

private fun verticalSliderCode(): String = """
    NativeSlider(
        defaultValue = NativeSliderSingleValue(77f),
        vertical = true,
    )
""".trimIndent()

private fun showTooltipCode(): String = """
    NativeSlider(showTooltip = true)
""".trimIndent()

private fun multipleSliderCode(): String = """
    var value by remember { mutableStateOf(listOf(50f, 70f, 80f, 90f)) }

    NativeSlider(
        value = NativeSliderMultiValue(value),
        onValueChange = { value = (it as NativeSliderMultiValue).values },
        range = true,
    )
""".trimIndent()

private fun customThumbCode(): String = """
    NativeSlider(step = NativeSliderStep.Fixed(10f)) {
        NativeIconWrapper(size = 24.dp, borderRadius = 12.dp) {
            NativeIcon(size = 18.dp) {
                DemoXIcon("fluent:AnimalCat24Regular", size = 18.dp)
            }
        }
    }
""".trimIndent()

private fun customMarksCode(): String = """
    var value by remember { mutableStateOf(NativeSliderRangeValue(20f, 70f)) }

    NativeSlider(
        value = value,
        onValueChange = { value = it as NativeSliderRangeValue },
        marks = customMarks,
        vertical = true,
        range = true,
    )
""".trimIndent()

private fun keyboardCode(): String = """
    var value by remember { mutableStateOf(50f) }
    var keyboard by remember { mutableStateOf(false) }

    NativeSwitch(
        value = keyboard,
        onUpdateValue = { keyboard = it as Boolean },
    )
    NativeSlider(
        value = NativeSliderSingleValue(value),
        onValueChange = { value = (it as NativeSliderSingleValue).value },
        step = NativeSliderStep.Fixed(10f),
        keyboard = keyboard,
    )
""".trimIndent()
