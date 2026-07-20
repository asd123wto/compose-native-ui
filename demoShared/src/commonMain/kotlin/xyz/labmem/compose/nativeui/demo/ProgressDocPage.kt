package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun progressDemoTitleKey(id: String): String = "demo.progress.demos.$id.title"

private fun progressDemoDescriptionKey(id: String): String = "demo.progress.demos.$id.description"

private fun progressApiSectionKey(id: String): String = "demo.progress.apiSections.$id"

@Composable
private fun progressMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun progressApiRow(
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
    descriptionKey = "demo.progress.api.$section.$key",
)

@Composable
fun ProgressPageAdvanced() {
    DocPageHeader(
        title = "进度 Progress",
        subtitle = "展示操作当前进度。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                progressCard("circle", "圆形", "进度可以是圆形，也可以处于不同状态。", progressCircleCode()) {
                    ProgressCircleDemo()
                },
                progressCard("line", "线形", "线形进度条支持外部、内部和隐藏指示标。", progressLineCode()) {
                    ProgressLineDemo()
                },
                progressCard("circleOffset", "圆形偏移", "offsetDegree 可以调整圆形进度的起点。", progressCircleOffsetCode()) {
                    ProgressCircleOffsetDemo()
                },
                progressCard("multipleCircle", "多个圆形", "multiple-circle 使用同心圆展示多组百分比。", progressMultipleCircleCode()) {
                    ProgressMultipleCircleDemo()
                },
                progressCard("dashboard", "仪表盘", "dashboard 默认带 75 度缺口，也可以调整缺口角度和位置。", progressDashboardCode()) {
                    ProgressDashboardDemo()
                },
                progressCard("customIndicator", "自定义指示标", "默认 slot 会替换百分比或状态图标。", progressCustomIndicatorCode()) {
                    ProgressCustomIndicatorDemo()
                },
                progressCard("color", "颜色", "可以自定义填充色、轨道色和指示标文字颜色。", progressColorCode()) {
                    ProgressColorDemo()
                },
                progressCard("noIndicator", "没有指示标", "showIndicator = false 隐藏指示标。", progressNoIndicatorCode()) {
                    ProgressNoIndicatorDemo()
                },
                progressCard("height", "高度", "线形进度条可以设置高度和圆角。", progressHeightCode()) {
                    ProgressHeightDemo()
                },
                progressCard("processing", "处理中", "processing 会在线形进度条上显示扫光动画。", progressProcessingCode()) {
                    ProgressProcessingDemo()
                },
                progressCard("gradient", "渐变", "线形、圆形和多环都支持两端渐变。", progressGradientCode()) {
                    ProgressGradientDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeProgress Props",
        titleKey = progressApiSectionKey("props"),
        rows = listOf(
            progressApiRow("props", "type", "type", "NativeProgressType", "Line", "Line / Circle / MultipleCircle / Dashboard。"),
            progressApiRow("props", "percentage", "percentage", "Float", "0f", "单进度百分比；渲染时会限制在 0 到 100。"),
            progressApiRow("props", "percentages", "percentages", "List<Float>", "emptyList()", "MultipleCircle 的多组百分比；为空时使用 percentage。"),
            progressApiRow("props", "status", "status", "NativeProgressStatus", "Default", "Default / Info / Success / Warning / Error。非 Default 且无自定义 indicator 时显示状态图标。"),
            progressApiRow("props", "processing", "processing", "Boolean", "false", "Line 类型处理中动画。"),
            progressApiRow("props", "showIndicator", "showIndicator", "Boolean", "true", "是否显示指示标。MultipleCircle 只有提供 indicator slot 时才显示中心内容。"),
            progressApiRow("props", "indicatorPlacement", "indicatorPlacement", "NativeProgressIndicatorPlacement", "Outside", "Line 类型指示标位置：Outside / Inside。"),
            progressApiRow("props", "indicatorTextColor", "indicatorTextColor", "Color?", "null", "指示标文本颜色。"),
            progressApiRow("props", "unit", "unit", "String", "\"%\"", "默认百分比单位。"),
            progressApiRow("props", "color", "color", "Color?", "null", "单进度填充色；Compose 使用 Color 而不是 CSS 字符串。"),
            progressApiRow("props", "colors", "colors", "List<Color>", "emptyList()", "MultipleCircle 每一圈的填充色；优先级高于 color。"),
            progressApiRow("props", "gradient", "gradient", "NativeProgressGradient?", "null", "两端渐变，等价于 Naive 的 { stops: [...] } 主要语义。"),
            progressApiRow("props", "gradients", "gradients", "List<NativeProgressGradient>", "emptyList()", "MultipleCircle 每一圈的渐变；优先级高于 colors、gradient 和 color。"),
            progressApiRow("props", "railColor", "railColor", "Color?", "null", "单进度轨道颜色。"),
            progressApiRow("props", "railColors", "railColors", "List<Color>", "emptyList()", "MultipleCircle 每一圈轨道颜色；未提供时回退 railColor 或主题轨道色。"),
            progressApiRow("props", "height", "height", "Dp?", "null", "Line 类型高度；未设置时按 Naive 默认外部 8dp、内部 16dp。"),
            progressApiRow("props", "radius", "borderRadius / fillBorderRadius", "Dp?", "null", "Line 类型轨道圆角和填充圆角；未设置时根据高度推导。"),
            progressApiRow("props", "shape", "borderShape / fillShape", "Shape?", "null", "Line 类型复杂圆角；用于表达 Naive 的多值 border-radius。"),
            progressApiRow("props", "strokeWidth", "strokeWidth", "Float", "7f", "Circle / Dashboard / MultipleCircle 线宽，按 viewBoxWidth 比例换算到实际像素。"),
            progressApiRow("props", "viewBoxWidth", "viewBoxWidth", "Float", "100f", "圆形绘制的虚拟 viewBox 宽度。"),
            progressApiRow("props", "offsetDegree", "offsetDegree", "Float", "0f", "Circle 类型填充起点偏移。"),
            progressApiRow("props", "gap", "gapDegree / gapOffsetDegree", "Float?", "null / 0f", "Dashboard 缺口角度和位置；gapDegree 为空时 Dashboard 默认 75 度，其他类型默认 0。"),
            progressApiRow("props", "circleGap", "circleGap", "Float", "1f", "MultipleCircle 圈与圈之间的距离，按 viewBoxWidth 语义换算。"),
            progressApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ) + customizationApiRows("style", "NativeProgressStyle", "NativeProgressInteractions"),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = progressApiSectionKey("usage"),
        rows = listOf(
            progressApiRow("usage", "indicator", "indicator", "@Composable () -> Unit", "null", "默认指示标 slot；会替代百分比文本或状态图标。"),
            progressApiRow("usage", "tokens", "NativeComponentThemeOverrides.progress", "((NativeProgressTokens) -> NativeProgressTokens)?", "null", "可覆盖字号、轨道、状态色、圆形尺寸、线形高度和 processing 渐变。"),
            progressApiRow("usage", "indicatorPosition", "indicatorPosition", "-", "-", "Naive 的 indicator-position 是 indicator-placement 旧别名；Compose 侧只暴露 indicatorPlacement。"),
            progressApiRow("usage", "railStyle", "railStyle", "-", "-", "Naive 的 rail-style 是 CSS/DOM 语义；Compose 侧使用 railColor / railColors、modifier 和主题 token 表达。"),
            progressApiRow("usage", "cssValues", "CSS strings", "-", "-", "Naive 的 color、rail-color、border-radius 支持 CSS 字符串；Compose 侧对应 Color、NativeProgressGradient 和 Dp。"),
            progressApiRow("usage", "events", "Events", "-", "-", "Progress 没有事件回调；进度值由调用方状态控制。"),
            progressApiRow("usage", "methods", "Methods", "-", "-", "Progress 没有命令式方法，进度由外部状态驱动。"),
            progressApiRow("usage", "semantics", "Accessibility", "-", "-", "Line / Circle / Dashboard 暴露 progressbar 语义；MultipleCircle 与 Naive 一样不伪造成单一进度条。"),
        ),
    )
}

private fun progressCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = progressDemoTitleKey(id),
    descriptionKey = progressDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun ProgressCircleDemo() {
    var percentage by remember { mutableFloatStateOf(0f) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NativeSpace(size = 16.dp, align = NativeSpaceAlign.Center) {
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Info)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Success)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Warning)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Error)
        }
        ProgressValueButtons(value = percentage, onChange = { percentage = it })
    }
}

@Composable
private fun ProgressLineDemo() {
    var percentage by remember { mutableFloatStateOf(0f) }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeProgress(percentage = percentage, showIndicator = false)
        NativeProgress(percentage = percentage)
        NativeProgress(percentage = percentage, indicatorPlacement = NativeProgressIndicatorPlacement.Inside)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Info, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Info)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Info,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        )
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Success, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Success)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Success,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        )
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Warning, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Warning)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Warning,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        )
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Error, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Error)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Error,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        )
        ProgressValueButtons(value = percentage, onChange = { percentage = it })
    }
}

@Composable
private fun ProgressCircleOffsetDemo() {
    NativeProgress(
        type = NativeProgressType.Circle,
        percentage = 80f,
        offsetDegree = 120f,
    )
}

@Composable
private fun ProgressMultipleCircleDemo() {
    val palette = NativeThemeDefaults.palette
    var percentage by remember { mutableFloatStateOf(0f) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.Start) {
        NativeProgress(
            type = NativeProgressType.MultipleCircle,
            percentages = listOf(
                percentage,
                (percentage + 10f) % 100f,
                (percentage + 20f) % 100f,
                (percentage + 30f) % 100f,
            ),
            colors = listOf(palette.info, palette.success, palette.warning, palette.error),
            railColors = listOf(
                palette.info.copy(alpha = 0.30f),
                palette.success.copy(alpha = 0.30f),
                palette.warning.copy(alpha = 0.30f),
                palette.error.copy(alpha = 0.30f),
            ),
            strokeWidth = 6f,
            circleGap = 0.5f,
            indicator = {
                Text(
                    text = progressMessage("demo.progress.samples.multipleCenter", "圈圈赛跑！"),
                    color = NativeThemeDefaults.semantic.progress.textColorCircle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
            },
        )
        ProgressValueButtons(value = percentage, onChange = { percentage = it })
    }
}

@Composable
private fun ProgressDashboardDemo() {
    NativeSpace(size = 18.dp, align = NativeSpaceAlign.Center) {
        NativeProgress(type = NativeProgressType.Dashboard, percentage = 80f)
        NativeProgress(
            type = NativeProgressType.Dashboard,
            percentage = 80f,
            gapDegree = 120f,
            gapOffsetDegree = 120f,
        )
    }
}

@Composable
private fun ProgressCustomIndicatorDemo() {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        NativeProgress(
            type = NativeProgressType.Circle,
            percentage = 20f,
            indicator = {
                Text(
                    text = progressMessage("demo.progress.samples.small", "20% 很小"),
                    color = NativeThemeDefaults.semantic.progress.textColorCircle,
                    fontWeight = FontWeight.Medium,
                )
            },
        )
        NativeProgress(
            percentage = 20f,
            status = NativeProgressStatus.Success,
            indicator = {
                Text(
                    text = progressMessage("demo.progress.samples.longContent", "别在这里写太长的内容，不然线会很短"),
                    color = NativeThemeDefaults.palette.textMuted,
                    fontSize = 13.sp,
                )
            },
        )
    }
}

@Composable
private fun ProgressColorDemo() {
    val palette = NativeThemeDefaults.palette
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        NativeProgress(
            type = NativeProgressType.Circle,
            percentage = 20f,
            color = palette.success,
            railColor = palette.success.copy(alpha = 0.20f),
            indicatorTextColor = palette.success,
        )
        NativeProgress(
            type = NativeProgressType.MultipleCircle,
            modifier = Modifier.size(120.dp),
            percentages = listOf(50f, 25f),
            strokeWidth = 10f,
            circleGap = 10f,
            colors = listOf(palette.info, palette.info),
            railColors = listOf(palette.info.copy(alpha = 0.20f), palette.info.copy(alpha = 0.20f)),
        )
        NativeProgress(
            percentage = 20f,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
            color = palette.error,
            railColor = palette.error.copy(alpha = 0.20f),
        )
        NativeProgress(
            percentage = 20f,
            color = palette.warning,
            railColor = palette.warning.copy(alpha = 0.20f),
            indicatorTextColor = palette.warning,
        )
    }
}

@Composable
private fun ProgressNoIndicatorDemo() {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        NativeSpace(size = 18.dp, align = NativeSpaceAlign.Center) {
            NativeProgress(
                type = NativeProgressType.Circle,
                percentage = 20f,
                status = NativeProgressStatus.Success,
                showIndicator = false,
            )
            NativeProgress(
                type = NativeProgressType.MultipleCircle,
                modifier = Modifier.size(120.dp),
                percentages = listOf(50f, 25f),
                showIndicator = false,
            )
        }
        NativeProgress(
            percentage = 20f,
            status = NativeProgressStatus.Success,
            showIndicator = false,
        )
    }
}

@Composable
private fun ProgressHeightDemo() {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NativeProgress(
            percentage = 50f,
            height = 24.dp,
            borderRadius = 4.dp,
            fillBorderRadius = 0.dp,
        )
        NativeProgress(
            percentage = 50f,
            status = NativeProgressStatus.Error,
            height = 24.dp,
            borderShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            fillShape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp),
            indicator = {
                Text(
                    text = progressMessage("demo.progress.samples.art", "一种艺术"),
                    color = NativeThemeDefaults.palette.error,
                    fontSize = 13.sp,
                )
            },
        )
    }
}

@Composable
private fun ProgressProcessingDemo() {
    NativeProgress(
        percentage = 60f,
        indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        processing = true,
    )
}

@Composable
private fun ProgressGradientDemo() {
    val palette = NativeThemeDefaults.palette
    val lineGradient = NativeProgressGradient(Color.White, Color(0xFFFFC0CB))
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        NativeProgress(
            percentage = 80f,
            gradient = lineGradient,
            showIndicator = false,
        )
        NativeProgress(
            type = NativeProgressType.Circle,
            percentage = 80f,
            gradient = NativeProgressGradient(Color(0xFFE3F2FD), Color(0xFF2080F0)),
        )
        NativeProgress(
            type = NativeProgressType.MultipleCircle,
            modifier = Modifier.size(120.dp),
            percentages = listOf(80f, 70f),
            strokeWidth = 10f,
            circleGap = 10f,
            gradients = listOf(
                NativeProgressGradient(Color.White, Color(0xFF18A058)),
                NativeProgressGradient(Color(0xFFE3F2FD), Color(0xFF2080F0)),
            ),
            railColors = listOf(palette.info.copy(alpha = 0.20f), palette.info.copy(alpha = 0.20f)),
            showIndicator = false,
        )
    }
}

@Composable
private fun ProgressValueButtons(
    value: Float,
    onChange: (Float) -> Unit,
) {
    val minusLabel = progressMessage("demo.progress.samples.minus10", "减 10%")
    val addLabel = progressMessage("demo.progress.samples.add10", "加 10%")
    NativeButtonGroup {
        NativeButton(
            text = minusLabel,
            onClick = { onChange(progressStepDown(value)) },
        )
        NativeButton(
            text = addLabel,
            onClick = { onChange(progressStepUp(value)) },
        )
    }
}

private fun progressStepUp(value: Float): Float {
    val next = value + 10f
    return if (next > 100f) 0f else next
}

private fun progressStepDown(value: Float): Float {
    val next = value - 10f
    return if (next < 0f) 100f else next
}

private fun progressCircleCode(): String = """
    var percentage by remember { mutableFloatStateOf(0f) }

    fun add() {
        percentage += 10f
        if (percentage > 100f) percentage = 0f
    }

    fun minus() {
        percentage -= 10f
        if (percentage < 0f) percentage = 100f
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NativeSpace(size = 16.dp, align = NativeSpaceAlign.Center) {
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Info)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Success)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Warning)
            NativeProgress(type = NativeProgressType.Circle, percentage = percentage, status = NativeProgressStatus.Error)
        }
        NativeButtonGroup {
            NativeButton(text = "减 10%", onClick = ::minus)
            NativeButton(text = "加 10%", onClick = ::add)
        }
    }
""".trimIndent()

private fun progressLineCode(): String = """
    var percentage by remember { mutableFloatStateOf(0f) }

    fun add() {
        percentage += 10f
        if (percentage > 100f) percentage = 0f
    }

    fun minus() {
        percentage -= 10f
        if (percentage < 0f) percentage = 100f
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeProgress(percentage = percentage, showIndicator = false)
        NativeProgress(percentage = percentage)
        NativeProgress(percentage = percentage, indicatorPlacement = NativeProgressIndicatorPlacement.Inside)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Info, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Info)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Info,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside
        )
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Success, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Success)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Success,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside
        )
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Warning, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Warning)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Warning,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside
        )
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Error, showIndicator = false)
        NativeProgress(percentage = percentage, status = NativeProgressStatus.Error)
        NativeProgress(
            percentage = percentage,
            status = NativeProgressStatus.Error,
            indicatorPlacement = NativeProgressIndicatorPlacement.Inside
        )
        NativeButtonGroup {
            NativeButton(text = "减 10%", onClick = ::minus)
            NativeButton(text = "加 10%", onClick = ::add)
        }
    }
""".trimIndent()

private fun progressCircleOffsetCode(): String = """
    NativeProgress(
        type = NativeProgressType.Circle,
        percentage = 80f,
        offsetDegree = 120f
    )
""".trimIndent()

private fun progressMultipleCircleCode(): String = """
    val palette = NativeThemeDefaults.palette
    var percentage by remember { mutableFloatStateOf(0f) }

    fun add() {
        percentage += 10f
        if (percentage > 100f) percentage = 0f
    }

    fun minus() {
        percentage -= 10f
        if (percentage < 0f) percentage = 100f
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NativeProgress(
            type = NativeProgressType.MultipleCircle,
            percentages = listOf(
                percentage,
                (percentage + 10f) % 100f,
                (percentage + 20f) % 100f,
                (percentage + 30f) % 100f
            ),
            colors = listOf(palette.info, palette.success, palette.warning, palette.error),
            railColors = listOf(
                palette.info.copy(alpha = 0.30f),
                palette.success.copy(alpha = 0.30f),
                palette.warning.copy(alpha = 0.30f),
                palette.error.copy(alpha = 0.30f)
            ),
            strokeWidth = 6f,
            circleGap = 0.5f,
            indicator = { Text("圈圈赛跑！") }
        )
        NativeButtonGroup {
            NativeButton(text = "减 10%", onClick = ::minus)
            NativeButton(text = "加 10%", onClick = ::add)
        }
    }
""".trimIndent()

private fun progressDashboardCode(): String = """
    NativeSpace(size = 18.dp, align = NativeSpaceAlign.Center) {
        NativeProgress(type = NativeProgressType.Dashboard, percentage = 80f)
        NativeProgress(
            type = NativeProgressType.Dashboard,
            percentage = 80f,
            gapDegree = 120f,
            gapOffsetDegree = 120f
        )
    }
""".trimIndent()

private fun progressCustomIndicatorCode(): String = """
    NativeProgress(
        type = NativeProgressType.Circle,
        percentage = 20f,
        indicator = { Text("20% 很小") }
    )

    NativeProgress(
        percentage = 20f,
        status = NativeProgressStatus.Success,
        indicator = { Text("别在这里写太长的内容，不然线会很短") }
    )
""".trimIndent()

private fun progressColorCode(): String = """
    val palette = NativeThemeDefaults.palette

    NativeProgress(
        type = NativeProgressType.Circle,
        percentage = 20f,
        color = palette.success,
        railColor = palette.success.copy(alpha = 0.20f),
        indicatorTextColor = palette.success
    )

    NativeProgress(
        type = NativeProgressType.MultipleCircle,
        modifier = Modifier.size(120.dp),
        percentages = listOf(50f, 25f),
        strokeWidth = 10f,
        circleGap = 10f,
        colors = listOf(palette.info, palette.info),
        railColors = listOf(
            palette.info.copy(alpha = 0.20f),
            palette.info.copy(alpha = 0.20f)
        )
    )

    NativeProgress(
        percentage = 20f,
        indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        color = palette.error,
        railColor = palette.error.copy(alpha = 0.20f)
    )

    NativeProgress(
        percentage = 20f,
        color = palette.warning,
        railColor = palette.warning.copy(alpha = 0.20f),
        indicatorTextColor = palette.warning
    )
""".trimIndent()

private fun progressNoIndicatorCode(): String = """
    NativeProgress(
        type = NativeProgressType.Circle,
        percentage = 20f,
        status = NativeProgressStatus.Success,
        showIndicator = false
    )
    NativeProgress(
        type = NativeProgressType.MultipleCircle,
        modifier = Modifier.size(120.dp),
        percentages = listOf(50f, 25f),
        showIndicator = false
    )
    NativeProgress(
        percentage = 20f,
        status = NativeProgressStatus.Success,
        showIndicator = false
    )
""".trimIndent()

private fun progressHeightCode(): String = """
    NativeProgress(
        percentage = 50f,
        height = 24.dp,
        borderRadius = 4.dp,
        fillBorderRadius = 0.dp
    )

    NativeProgress(
        percentage = 50f,
        status = NativeProgressStatus.Error,
        height = 24.dp,
        borderShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        fillShape = RoundedCornerShape(
            topStart = 12.dp,
            bottomEnd = 12.dp,
            bottomStart = 12.dp
        ),
        indicator = { Text("一种艺术") }
    )
""".trimIndent()

private fun progressProcessingCode(): String = """
    NativeProgress(
        percentage = 60f,
        indicatorPlacement = NativeProgressIndicatorPlacement.Inside,
        processing = true
    )
""".trimIndent()

private fun progressGradientCode(): String = """
    val palette = NativeThemeDefaults.palette

    NativeProgress(
        percentage = 80f,
        gradient = NativeProgressGradient(Color.White, Color(0xFFFFC0CB)),
        showIndicator = false
    )

    NativeProgress(
        type = NativeProgressType.Circle,
        percentage = 80f,
        gradient = NativeProgressGradient(Color(0xFFE3F2FD), Color(0xFF2080F0))
    )

    NativeProgress(
        type = NativeProgressType.MultipleCircle,
        modifier = Modifier.size(120.dp),
        percentages = listOf(80f, 70f),
        strokeWidth = 10f,
        circleGap = 10f,
        gradients = listOf(
            NativeProgressGradient(Color.White, Color(0xFF18A058)),
            NativeProgressGradient(Color(0xFFE3F2FD), Color(0xFF2080F0))
        ),
        railColors = listOf(
            palette.info.copy(alpha = 0.20f),
            palette.info.copy(alpha = 0.20f)
        ),
        showIndicator = false
    )
""".trimIndent()
