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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeIcon
import xyz.labmem.compose.nativeui.components.NativeIconWrapper
import xyz.labmem.compose.nativeui.components.NativeInputNumber
import xyz.labmem.compose.nativeui.components.NativeSlider
import xyz.labmem.compose.nativeui.components.NativeSliderMark
import xyz.labmem.compose.nativeui.components.NativeSliderMultiValue
import xyz.labmem.compose.nativeui.components.NativeSliderRangeValue
import xyz.labmem.compose.nativeui.components.NativeSliderSingleValue
import xyz.labmem.compose.nativeui.components.NativeSliderStep
import xyz.labmem.compose.nativeui.components.NativeSliderValue
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun SliderPageAdvanced() {
    val locale = NativeThemeDefaults.locale
    DocPageHeader(
        title = locale.demoMessage("demo.pages.slider.title", fallback = "滑动选择 Slider"),
        subtitle = locale.demoMessage("demo.pages.slider.subtitle", fallback = "通过拖动、点击或键盘在连续区间或标记值中选择。"),
    )

    DocSection(title = locale.demoMessage("demo.pages.slider.examples", fallback = "组件示例")) {
        DocCardGrid {
            listOf(
                sliderCard("basic", basicSliderCode()) {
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
                sliderCard("range", rangeSliderCode()) {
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
                sliderCard("marks", markSliderCode()) {
                    var value by remember { mutableStateOf(NativeSliderRangeValue(50f, 70f)) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = value,
                            onValueChange = { value = it as NativeSliderRangeValue },
                            range = true,
                            step = NativeSliderStep.Fixed(10f),
                            marks = sliderBasicMarks(locale),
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
                sliderCard("restrict", restrictSliderCode()) {
                    var value by remember { mutableStateOf(0f) }
                    NativeSlider(
                        value = NativeSliderSingleValue(value),
                        onValueChange = { value = (it as NativeSliderSingleValue).value },
                        marks = sliderTemperatureMarks(),
                        step = NativeSliderStep.Mark,
                    )
                },
                sliderCard("disabled", disabledSliderCode()) {
                    NativeSlider(defaultValue = NativeSliderSingleValue(50f), disabled = true)
                },
                sliderCard("disableTooltip", disableTooltipCode()) {
                    NativeSlider(
                        defaultValue = NativeSliderSingleValue(50f),
                        tooltip = false,
                        step = NativeSliderStep.Fixed(10f),
                    )
                },
                sliderCard("format", formatSliderCode()) {
                    NativeSlider(
                        defaultValue = NativeSliderSingleValue(50f),
                        step = NativeSliderStep.Fixed(10f),
                        formatTooltip = { "${it.toInt()}%" },
                    )
                },
                sliderCard("reverse", reverseSliderCode()) {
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
                sliderCard("rtl", rtlSliderCode()) {
                    var rtl by remember { mutableStateOf(true) }
                    var value by remember { mutableStateOf(25f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSwitch(value = rtl, onUpdateValue = { rtl = it == true })
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                        ) {
                            NativeSlider(
                                value = NativeSliderSingleValue(value),
                                onValueChange = { value = (it as NativeSliderSingleValue).value },
                                marks = sliderTemperatureMarks(),
                                step = NativeSliderStep.Fixed(10f),
                            )
                        }
                    }
                },
                sliderCard("vertical", verticalSliderCode()) {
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
                sliderCard("showTooltip", showTooltipCode()) {
                    NativeSlider(showTooltip = true)
                },
                sliderCard("multiple", multipleSliderCode()) {
                    var value by remember { mutableStateOf(listOf(50f, 70f, 80f, 90f)) }
                    NativeSlider(
                        value = NativeSliderMultiValue(value),
                        onValueChange = { value = (it as NativeSliderMultiValue).values },
                        range = true,
                    )
                },
                sliderCard("customThumb", customThumbCode()) {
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
                sliderCard("customMarks", customMarksCode()) {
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
                sliderCard("keyboard", keyboardCode()) {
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
                sliderCard("controlled", controlledSliderCode()) {
                    var value by remember { mutableStateOf<NativeSliderValue?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSlider(
                            value = value,
                            controlled = true,
                            onValueChange = { value = it },
                            step = NativeSliderStep.Fixed(10f),
                        )
                        NativeSpace(size = 8.dp) {
                            NativeButton(
                                text = locale.demoMessage("demo.pages.slider.samples.clear", fallback = "清空"),
                                onClick = { value = null },
                            )
                            NativeButton(
                                text = locale.demoMessage("demo.pages.slider.samples.setFifty", fallback = "设为 50"),
                                onClick = { value = NativeSliderSingleValue(50f) },
                            )
                        }
                    }
                },
            )
        }
    }

    DocApiSection(
        title = locale.demoMessage("demo.pages.slider.api.propsTitle", fallback = "NativeSlider Props"),
        rows = listOf(
            sliderApiRow(locale, "value", "NativeSliderValue?", "null"),
            sliderApiRow(locale, "defaultValue", "NativeSliderValue", "NativeSliderSingleValue(0f)"),
            sliderApiRow(locale, "controlled", "Boolean", "false"),
            sliderApiRow(locale, "marks", "Map<Float, NativeSliderMark>", "emptyMap()"),
            sliderApiRow(locale, "disabled", "Boolean?", "null"),
            sliderApiRow(locale, "formatTooltip", "((Float) -> String)?", "null"),
            sliderApiRow(locale, "keyboard", "Boolean", "true"),
            sliderApiRow(locale, "minMax", "Float", "0f / 100f", name = "min / max"),
            sliderApiRow(locale, "placement", "NativeSliderTooltipPlacement?", "null"),
            sliderApiRow(locale, "range", "Boolean", "false"),
            sliderApiRow(locale, "reverse", "Boolean", "false"),
            sliderApiRow(locale, "showTooltip", "Boolean", "false"),
            sliderApiRow(locale, "step", "NativeSliderStep", "Fixed(1f)"),
            sliderApiRow(locale, "tooltip", "Boolean", "true"),
            sliderApiRow(locale, "vertical", "Boolean", "false"),
            sliderApiRow(locale, "size", "NativeSize?", "null"),
            sliderApiRow(locale, "thumb", "@Composable (Boolean) -> Unit", "null"),
            sliderApiRow(locale, "modifier", "Modifier", "Modifier"),
        ),
        eventRows = listOf(
            sliderEventRow(locale, "onValueChange", "((NativeSliderValue) -> Unit)?"),
            sliderEventRow(locale, "onUpdateValue", "((NativeSliderValue) -> Unit)?"),
            sliderEventRow(locale, "onDragStart", "(() -> Unit)?"),
            sliderEventRow(locale, "onDragEnd", "(() -> Unit)?"),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.slider.api.typesTitle", fallback = "Value And Slot Types"),
        rows = listOf(
            sliderTypeRow(locale, "singleValue", "NativeSliderSingleValue", "data class"),
            sliderTypeRow(locale, "rangeValue", "NativeSliderRangeValue", "data class"),
            sliderTypeRow(locale, "multiValue", "NativeSliderMultiValue", "data class"),
            sliderTypeRow(locale, "stepType", "NativeSliderStep.Fixed / Mark", "sealed interface"),
            sliderTypeRow(locale, "mark", "NativeSliderMark", "data class"),
            sliderTypeRow(locale, "placement", "NativeSliderTooltipPlacement", "enum"),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.slider.api.usageTitle", fallback = "State, Interaction, And Platforms"),
        rows = listOf(
            sliderUsageRow(locale, "stateOwnership"),
            sliderUsageRow(locale, "normalization"),
            sliderUsageRow(locale, "dragCallbacks"),
            sliderUsageRow(locale, "keyboard"),
            sliderUsageRow(locale, "semantics"),
            sliderUsageRow(locale, "rtl"),
            sliderUsageRow(locale, "touch"),
            sliderUsageRow(locale, "platform"),
            sliderUsageRow(locale, "performance"),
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

@Composable
private fun sliderCard(
    id: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    return DocDemoCardSpec(
        title = locale.demoMessage(
            "demo.pages.slider.demos.$id.title",
            fallback = sliderDemoTitleFallback(id),
        ),
        description = locale.demoMessage(
            "demo.pages.slider.demos.$id.description",
            fallback = sliderDemoDescriptionFallback(id),
        ),
        code = code,
        content = content,
    )
}

private fun sliderDemoTitleFallback(id: String): String = when (id) {
    "basic" -> "基础用法"
    "range" -> "范围"
    "marks" -> "标记"
    "restrict" -> "限制可选值"
    "disabled" -> "禁用"
    "disableTooltip" -> "禁用 Tooltip"
    "format" -> "格式化弹出提示"
    "reverse" -> "倒转"
    "rtl" -> "RTL"
    "vertical" -> "垂直"
    "showTooltip" -> "始终显示 Tooltip"
    "multiple" -> "多滑块"
    "customThumb" -> "自定义滑块"
    "customMarks" -> "自定义标记"
    "keyboard" -> "键盘控制"
    "controlled" -> "受控空值"
    else -> id
}

private fun sliderDemoDescriptionFallback(id: String): String = when (id) {
    "basic" -> "受控单值 Slider 与 InputNumber 联动。"
    "range" -> "range=true 使用双滑块范围值。"
    "marks" -> "marks 同时绘制刻度点和标签，并参与步进候选。"
    "restrict" -> "NativeSliderStep.Mark 将可选值限制为有效 marks。"
    "disabled" -> "禁用状态保留范围语义，但不响应指针、键盘或 setProgress。"
    "disableTooltip" -> "tooltip=false 完全关闭提示。"
    "format" -> "formatTooltip 同时格式化可见 Tooltip 和无障碍状态描述。"
    "reverse" -> "reverse 反转物理轨道、指针换算和方向键方向。"
    "rtl" -> "水平 RTL 将最小值放在物理右侧，轨道、指针、刻度、Tooltip 和方向键使用同一方向模型。"
    "vertical" -> "垂直 Slider 需要有界高度，默认 Tooltip 位于右侧。"
    "showTooltip" -> "showTooltip 仅让非 range Slider 始终显示提示。"
    "multiple" -> "range=true 可接受三个以上滑块；此时不绘制单一填充区间。"
    "customThumb" -> "thumb slot 接收当前滑块是否活动。"
    "customMarks" -> "NativeSliderMark.custom 可组合任意轻量刻度内容。"
    "keyboard" -> "四个方向键按方向、reverse 与 RTL 调整当前焦点滑块。"
    "controlled" -> "controlled=true 可将 value=null 表达为受控空值，显示在最小值且不会写入内部状态。"
    else -> ""
}

private fun sliderApiRow(
    locale: NativeLocale,
    key: String,
    type: String,
    defaultValue: String,
    name: String = key,
): DocApiRow = DocApiRow(
    name,
    type,
    defaultValue,
    locale.demoMessage("demo.pages.slider.api.props.$key", fallback = sliderApiFallback(key)),
)

private fun sliderEventRow(locale: NativeLocale, key: String, type: String): DocApiRow = DocApiRow(
    key,
    type,
    "null",
    locale.demoMessage("demo.pages.slider.api.events.$key", fallback = sliderEventFallback(key)),
)

private fun sliderTypeRow(locale: NativeLocale, key: String, name: String, type: String): DocApiRow = DocApiRow(
    name,
    type,
    "-",
    locale.demoMessage("demo.pages.slider.api.types.$key", fallback = sliderTypeFallback(key)),
)

private fun sliderUsageRow(locale: NativeLocale, key: String): DocApiRow = DocApiRow(
    key,
    "-",
    "-",
    locale.demoMessage("demo.pages.slider.api.usage.$key", fallback = sliderUsageFallback(key)),
)

private fun sliderApiFallback(key: String): String = when (key) {
    "value" -> "非 null 时自动受控；受控空值需配合 controlled=true。"
    "defaultValue" -> "仅初始化非受控状态一次，后续参数变化不会重置用户选择。"
    "controlled" -> "显式受控开关；value=null 时显示最小值，更新只通过回调提议。"
    "marks" -> "有限且位于有效 min..max 内的刻度；文本或自定义内容。"
    "disabled" -> "与 FormItem disabled 按 OR 合并。"
    "formatTooltip" -> "格式化 Tooltip 与 semantics stateDescription。"
    "keyboard" -> "是否响应四个方向键。"
    "minMax" -> "有限边界；非有限值回退 0/100，min > max 时按升序交换。"
    "placement" -> "null 时水平为 Top，垂直为 Right。"
    "range" -> "false 使用单值；true 接受 RangeValue 或 MultiValue。"
    "reverse" -> "反转物理轨道，并同步指针与键盘方向。"
    "showTooltip" -> "始终显示 Tooltip，仅对单滑块生效。"
    "step" -> "Fixed 使用固定步长并允许更近的 mark；Mark 只允许有效 marks。"
    "tooltip" -> "是否渲染 Tooltip。"
    "vertical" -> "切换垂直方向；应由父容器提供有界高度。"
    "size" -> "继承 FormItem 或 Slider 全局默认，最终为 Medium；Tiny 是 Compose 扩展。"
    "thumb" -> "自定义滑块内容，Boolean 表示当前滑块是否活动。"
    "modifier" -> "应用到完整 Slider 布局。"
    else -> key
}

private fun sliderEventFallback(key: String): String = when (key) {
    "onValueChange" -> "值实际变化后回调；与 onUpdateValue 同步派发。"
    "onUpdateValue" -> "Naive 风格值更新回调；受控模式必须由外部回写。"
    "onDragStart" -> "轨道点击或轴向拖动开始时回调一次。"
    "onDragEnd" -> "轨道点击完成、拖动结束或取消时回调一次。"
    else -> key
}

private fun sliderTypeFallback(key: String): String = when (key) {
    "singleValue" -> "单滑块值模型。"
    "rangeValue" -> "两个滑块的范围值模型；滑块允许交叉。"
    "multiValue" -> "三个以上滑块的值模型。"
    "stepType" -> "固定步进或仅允许 marks。"
    "mark" -> "文本标签或 @Composable 自定义刻度。"
    "placement" -> "Top、Right、Bottom、Left。"
    else -> key
}

private fun sliderUsageFallback(key: String): String = when (key) {
    "stateOwnership" -> "value 非 null 自动受控；controlled=true + value=null 是受控空值；否则 defaultValue 只初始化一次。"
    "normalization" -> "值、边界、step 和 marks 会过滤非有限数；配置变化会归一化当前非受控值而不是重放 defaultValue。"
    "dragCallbacks" -> "轨道点击也产生一对 drag start/end；归一化后未变化不会重复回调或触发表单。"
    "keyboard" -> "四个方向键控制焦点滑块；Fixed 与 marks 共同决定最近候选，Mark 在有效刻度间移动。"
    "semantics" -> "每个滑块暴露 ProgressBarRangeInfo、setProgress、禁用状态、方向元数据和格式化状态描述。"
    "rtl" -> "水平 RTL 将 min 放在物理右侧；reverse 再次反转，指针、填充、刻度、Tooltip 与左右方向键保持一致。"
    "touch" -> "水平/垂直使用轴向拖动检测，减少嵌套滚动抢占；纯触屏平台不收集 hover。"
    "platform" -> "Desktop、Android、Web/Wasm 共享状态、键盘和 semantics；外接鼠标可 hover，触屏使用按压和拖动。"
    "performance" -> "轨道颜色动画隔离在轨道子树；焦点、指针回调和请求器保持稳定，避免动画重组全部 marks 与 Tooltip。"
    else -> key
}

private fun sliderBasicMarks(locale: NativeLocale): Map<Float, NativeSliderMark> = mapOf(
    34f to NativeSliderMark.text(locale.demoMessage("demo.pages.slider.samples.amazing", fallback = "太棒了")),
    75f to NativeSliderMark.text(locale.demoMessage("demo.pages.slider.samples.good", fallback = "不错")),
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

private fun rtlSliderCode(): String = """
    var rtl by remember { mutableStateOf(true) }
    var value by remember { mutableStateOf(25f) }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        NativeSlider(
            value = NativeSliderSingleValue(value),
            onValueChange = { value = (it as NativeSliderSingleValue).value },
            marks = temperatureMarks,
            step = NativeSliderStep.Fixed(10f),
        )
    }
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

private fun controlledSliderCode(): String = """
    var value by remember { mutableStateOf<NativeSliderValue?>(null) }

    NativeSlider(
        value = value,
        controlled = true,
        onValueChange = { value = it },
        step = NativeSliderStep.Fixed(10f),
    )

    NativeButton(text = "Clear", onClick = { value = null })
    NativeButton(
        text = "Set 50",
        onClick = { value = NativeSliderSingleValue(50f) },
    )
""".trimIndent()
