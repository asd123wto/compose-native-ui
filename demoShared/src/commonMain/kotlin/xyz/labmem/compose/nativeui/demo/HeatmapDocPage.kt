package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.LocalNativeAdaptiveInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*
import kotlin.math.abs

private fun heatmapDemoTitleKey(id: String): String = "demo.heatmap.demos.$id.title"

private fun heatmapDemoDescriptionKey(id: String): String = "demo.heatmap.demos.$id.description"

private fun heatmapApiSectionKey(id: String): String = "demo.heatmap.apiSections.$id"

@Composable
private fun heatmapMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.heatmap.$key", fallback = fallback)
}

private fun heatmapApiRow(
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
    descriptionKey = "demo.heatmap.api.$section.$key",
)

@Composable
fun HeatmapPageAdvanced() {
    DocPageHeader(
        title = heatmapMessage("page.title", "热力图 Heatmap"),
        subtitle = heatmapMessage("page.subtitle", "数字民工有属于自己的墙要刷。"),
    )

    DocSection(title = heatmapMessage("section.demos", "演示")) {
        DocCardColumn {
            listOf(
                heatmapCard("basic", "基础用法", "每个方块都是一份坚持，空白也是生活的节拍。", heatmapBasicCode()) {
                    HeatmapBasicDemo()
                },
                heatmapCard("themes", "颜色主题", "内置 green、blue、orange、purple、red 五种主题。", heatmapThemesCode()) {
                    HeatmapThemesDemo()
                },
                heatmapCard("colors", "自定义颜色", "activeColors 和 minimumColor 优先级高于 colorTheme。", heatmapColorsCode()) {
                    HeatmapColorsDemo()
                },
                heatmapCard("slots", "插槽", "自定义 footer、indicator 文案和 tooltip 内容。", heatmapSlotsCode()) {
                    HeatmapSlotsDemo()
                },
                heatmapCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.heatmap 覆盖默认尺寸和颜色。", heatmapThemeCode()) {
                    HeatmapThemeDemo()
                },
            )
        }
    }

    HeatmapApiSections()
}

private fun heatmapCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = heatmapDemoTitleKey(id),
    descriptionKey = heatmapDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun HeatmapBasicDemo() {
    val now = remember { demoToday() }
    var showWeekLabels by remember { mutableStateOf(true) }
    var showMonthLabels by remember { mutableStateOf(true) }
    var showColorIndicator by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var firstDayOfWeek by remember { mutableStateOf("0") }
    var size by remember { mutableStateOf(NativeHeatmapSize.Medium) }
    var range by remember { mutableStateOf("recent") }
    val data = remember(range, now) { nativeHeatmapDemoData(range, now) }
    val stats = remember(data) { nativeHeatmapDemoStats(data) }
    val compact = LocalNativeAdaptiveInfo.current.isCompact
    val yearOptions = remember {
        listOf("recent" to "最近一年", "2025" to "2025", "2024" to "2024", "2023" to "2023", "2022" to "2022")
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            HeatmapSwitchControl(
                checkedLabel = heatmapMessage("controls.showWeekLabels", "显示周标签"),
                uncheckedLabel = heatmapMessage("controls.hideWeekLabels", "隐藏周标签"),
                checked = showWeekLabels,
            ) { showWeekLabels = it }
            HeatmapSwitchControl(
                checkedLabel = heatmapMessage("controls.showMonthLabels", "显示月份标签"),
                uncheckedLabel = heatmapMessage("controls.hideMonthLabels", "隐藏月份标签"),
                checked = showMonthLabels,
            ) { showMonthLabels = it }
            HeatmapSwitchControl(
                checkedLabel = heatmapMessage("controls.showIndicator", "显示颜色指示器"),
                uncheckedLabel = heatmapMessage("controls.hideIndicator", "隐藏颜色指示器"),
                checked = showColorIndicator,
            ) { showColorIndicator = it }
            HeatmapSwitchControl(
                checkedLabel = heatmapMessage("controls.loading", "加载中"),
                uncheckedLabel = heatmapMessage("controls.normal", "正常显示"),
                checked = loading,
            ) { loading = it }
            NativeDivider(modifier = Modifier.height(20.dp), vertical = true)
            Text(heatmapMessage("controls.weekStart", "周开始日："))
            NativeSelect(
                modifier = Modifier.width(120.dp),
                options = heatmapWeekStartOptions(),
                value = firstDayOfWeek,
                onValueChange = { firstDayOfWeek = it ?: "0" },
            )
            NativeDivider(modifier = Modifier.height(20.dp), vertical = true)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HeatmapSizeRadioGroup(
                value = size,
                onValueChange = { size = it },
            )
            if (!compact) {
                NativeDivider(modifier = Modifier.height(20.dp), vertical = true)
                HeatmapYearRadioGroup(
                    value = range,
                    options = yearOptions,
                    onValueChange = { range = it },
                )
            }
        }
        if (compact) {
            NativeSelect(
                modifier = Modifier.fillMaxWidth(),
                options = yearOptions.map { (value, label) ->
                    NativeSelectOption(
                        label = if (value == "recent") heatmapMessage("controls.recent", label) else label,
                        value = value,
                    )
                },
                value = range,
                onValueChange = { range = it ?: "recent" },
            )
        }
        NativeAlert(
            title = heatmapMessage("samples.statsTitle", "数据统计"),
            type = NativeAlertType.Success,
            showIcon = true,
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NativeTag(round = true, type = NativeTagType.Info) {
                    Text("${heatmapMessage("samples.totalDays", "总天数")}: ${stats.total}")
                }
                NativeTag(round = true, type = NativeTagType.Warning) {
                    Text("${heatmapMessage("samples.emptyDays", "空白天")}: ${stats.zeros} (${stats.zeroPercent}%)")
                }
                NativeTag(round = true, type = NativeTagType.Success) {
                    Text("${heatmapMessage("samples.maxValue", "最大值")}: ${stats.maxValue}")
                }
                NativeTag(round = true, type = NativeTagType.Primary) {
                    Text("${heatmapMessage("samples.avgValue", "平均值")}: ${stats.avgValue}")
                }
            }
        }
        HeatmapHorizontalArea {
            NativeHeatmap(
                data = data,
                loadingData = data,
                loading = loading,
                fillCalendarLeading = range == "recent",
                firstDayOfWeek = firstDayOfWeek.toIntOrNull() ?: 0,
                showWeekLabels = showWeekLabels,
                showMonthLabels = showMonthLabels,
                showColorIndicator = showColorIndicator,
                size = size,
            )
        }
    }
}

@Composable
private fun HeatmapSizeRadioGroup(
    value: NativeHeatmapSize,
    onValueChange: (NativeHeatmapSize) -> Unit,
) {
    NativeRadioGroup(value = value, onUpdateValue = { onValueChange(it as NativeHeatmapSize) }) {
        // NativeRadioGroup 只提供状态，按钮组视觉需要显式用 Row 保持连续边框。
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeRadioButton(value = NativeHeatmapSize.Small, label = heatmapMessage("controls.small", "小"))
            NativeRadioButton(value = NativeHeatmapSize.Medium, label = heatmapMessage("controls.medium", "中"))
            NativeRadioButton(value = NativeHeatmapSize.Large, label = heatmapMessage("controls.large", "大"))
        }
    }
}

@Composable
private fun HeatmapYearRadioGroup(
    value: String,
    options: List<Pair<String, String>>,
    onValueChange: (String) -> Unit,
) {
    NativeRadioGroup(value = value, onUpdateValue = { onValueChange(it as String) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            options.forEach { (optionValue, label) ->
                NativeRadioButton(
                    value = optionValue,
                    label = if (optionValue == "recent") heatmapMessage("controls.recent", label) else label,
                )
            }
        }
    }
}

@Composable
private fun heatmapWeekStartOptions(): List<NativeSelectOption> {
    return listOf(
        NativeSelectOption(heatmapMessage("controls.monday", "周一"), "0"),
        NativeSelectOption(heatmapMessage("controls.tuesday", "周二"), "1"),
        NativeSelectOption(heatmapMessage("controls.wednesday", "周三"), "2"),
        NativeSelectOption(heatmapMessage("controls.thursday", "周四"), "3"),
        NativeSelectOption(heatmapMessage("controls.friday", "周五"), "4"),
        NativeSelectOption(heatmapMessage("controls.saturday", "周六"), "5"),
        NativeSelectOption(heatmapMessage("controls.sunday", "周日"), "6"),
    )
}

@Composable
private fun HeatmapHorizontalArea(content: @Composable () -> Unit) {
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(bottom = 4.dp),
    ) {
        Box(modifier = Modifier.padding(end = 18.dp)) {
            content()
        }
    }
}

@Composable
private fun HeatmapSwitchControl(
    checkedLabel: String,
    uncheckedLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    NativeSwitch(
        value = checked,
        onValueChange = { onCheckedChange(it as Boolean) },
        checkedContent = { Text(checkedLabel, fontSize = 12.sp) },
        uncheckedContent = { Text(uncheckedLabel, fontSize = 12.sp) },
    )
}

private data class HeatmapDemoStats(
    val total: Int,
    val zeros: Int,
    val maxValue: Int,
    val avgValue: Double,
    val zeroPercent: Int,
)

private fun nativeHeatmapDemoStats(data: List<NativeHeatmapDataItem>): HeatmapDemoStats {
    val total = data.size.coerceAtLeast(1)
    val zeros = data.count { (it.value ?: 0.0) == 0.0 }
    val maxValue = data.maxOfOrNull { (it.value ?: 0.0).toInt() } ?: 0
    val avgValue = kotlin.math.round(data.sumOf { it.value ?: 0.0 } / total * 100) / 100
    return HeatmapDemoStats(
        total = data.size,
        zeros = zeros,
        maxValue = maxValue,
        avgValue = avgValue,
        zeroPercent = kotlin.math.round(zeros * 100.0 / total).toInt(),
    )
}

@Composable
private fun HeatmapThemesDemo() {
    val data = remember { nativeHeatmapDemoData("recent", demoToday()) }
    val themeLabels = listOf(
        NativeHeatmapColorTheme.Green to heatmapMessage("themes.green", "绿色"),
        NativeHeatmapColorTheme.Blue to heatmapMessage("themes.blue", "蓝色"),
        NativeHeatmapColorTheme.Orange to heatmapMessage("themes.orange", "橙色"),
        NativeHeatmapColorTheme.Purple to heatmapMessage("themes.purple", "紫色"),
        NativeHeatmapColorTheme.Red to heatmapMessage("themes.red", "红色"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        themeLabels.forEach { (theme, label) ->
            NativeDivider(text = label, titlePlacement = NativeDividerTitlePlacement.Left)
            HeatmapHorizontalArea {
                NativeHeatmap(
                    data = data,
                    colorTheme = theme,
                )
            }
        }
    }
}

@Composable
private fun HeatmapColorsDemo() {
    val today = remember { demoToday() }
    val data = remember(today) { nativeHeatmapDemoData(today.year.toString(), today) }
    var minimum by remember { mutableStateOf("#ebedf0") }
    var level1 by remember { mutableStateOf("#9be9a8") }
    var level2 by remember { mutableStateOf("#40c463") }
    var level3 by remember { mutableStateOf("#30a14e") }
    var level4 by remember { mutableStateOf("#216e39") }
    val colors = listOf(level1, level2, level3, level4).map { nativeHeatmapParseHexColor(it) }
    val colorLabels = listOf(
        heatmapMessage("samples.minimumColor", "最小颜色"),
        heatmapMessage("samples.lowActivity", "低活跃"),
        heatmapMessage("samples.mediumActivity", "中活跃"),
        heatmapMessage("samples.highActivity", "高活跃"),
        heatmapMessage("samples.veryHighActivity", "极高活跃"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HeatmapColorPicker(colorLabels[0], minimum) { minimum = it }
            HeatmapColorPicker(colorLabels[1], level1) { level1 = it }
            HeatmapColorPicker(colorLabels[2], level2) { level2 = it }
            HeatmapColorPicker(colorLabels[3], level3) { level3 = it }
            HeatmapColorPicker(colorLabels[4], level4) { level4 = it }
        }
        NativeDivider()
        HeatmapHorizontalArea {
            NativeHeatmap(
                data = data,
                minimumColor = nativeHeatmapParseHexColor(minimum),
                activeColors = colors,
            )
        }
    }
}

@Composable
private fun HeatmapColorPicker(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(
        modifier = Modifier.width(100.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = label, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp, maxLines = 1)
        NativeColorPicker(
            modifier = Modifier.width(100.dp),
            value = value,
            onValueChange = { next -> next?.takeIf { it.startsWith("#") }?.let(onValueChange) },
            showAlpha = false,
            modes = listOf(NativeColorPickerMode.Hex),
            size = NativeSize.Small,
        )
    }
}

@Composable
private fun HeatmapSlotsDemo() {
    val data = remember { nativeHeatmapDemoData("recent", demoToday()) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HeatmapHorizontalArea {
            NativeHeatmap(
                data = data,
                showColorIndicator = false,
                tooltip = true,
                footer = {
                    Text(
                        text = heatmapMessage("samples.footer", "过去一年的提交活动"),
                        color = NativeThemeDefaults.palette.textMuted,
                    )
                },
                indicator = {
                    NativeTag(type = NativeTagType.Info) {
                        Text(heatmapMessage("samples.customIndicator", "自定义指示器"))
                    }
                },
                tooltipContent = { scope ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(scope.date.toString(), fontWeight = FontWeight.SemiBold)
                        Text("${heatmapMessage("samples.activities", "活动")} ${scope.value?.toInt() ?: 0}")
                    }
                },
            )
        }
        NativeDivider()
        Text(
            text = heatmapMessage("samples.customIndicatorTextTitle", "自定义指示器文本"),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        HeatmapHorizontalArea {
            NativeHeatmap(
                data = data,
                indicatorLeadingText = {
                    Text(
                        heatmapMessage("samples.less", "较少"),
                        color = NativeThemeDefaults.palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                indicatorTrailingText = {
                    Text(
                        heatmapMessage("samples.more", "较多"),
                        color = NativeThemeDefaults.palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
            )
        }
        NativeDivider()
        Text(
            text = heatmapMessage("samples.tooltipConfigTitle", "自定义 Tooltip 配置"),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        HeatmapHorizontalArea {
            NativeHeatmap(
                data = data,
                tooltip = true,
                tooltipPlacement = NativeTooltipPlacement.Bottom,
                tooltipDelayMillis = 500,
                footer = {
                    Text(
                        text = heatmapMessage("samples.tooltipFooter", "底部显示 tooltip，延迟 500ms"),
                        color = NativeThemeDefaults.palette.textMuted,
                    )
                },
                tooltipContent = { scope ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(heatmapMessage("samples.activityDetail", "活动详情"), fontWeight = FontWeight.SemiBold)
                        Text(scope.date.toString())
                        Text("${scope.value?.toInt() ?: 0}")
                    }
                },
            )
        }
    }
}

@Composable
private fun HeatmapThemeDemo() {
    val today = remember { demoToday() }
    val data = remember(today) { nativeHeatmapDemoData(today.year.toString(), today) }
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    heatmap = { tokens ->
                        tokens.copy(
                            minimumColor = Color(0xFFEFF6FF),
                            activeColors = listOf(
                                Color(0xFFBFDBFE),
                                Color(0xFF60A5FA),
                                Color(0xFF2563EB),
                                Color(0xFF1E3A8A),
                            ),
                            rectSizeMedium = 12.dp,
                            xGapMedium = 4.dp,
                            yGapMedium = 4.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        HeatmapHorizontalArea {
            NativeHeatmap(data = data)
        }
    }
}

@Composable
private fun HeatmapApiSections() {
    DocApiSection(
        title = "NativeHeatmap Props",
        titleKey = heatmapApiSectionKey("props"),
        rows = listOf(
            heatmapApiRow("props", "data", "data", "List<NativeHeatmapDataItem>", "emptyList()", "热力图数据，timestamp 为毫秒时间戳，value 可为 null。"),
            heatmapApiRow("props", "loadingData", "loadingData", "List<NativeHeatmapDataItem>", "emptyList()", "loading 时使用的数据；为空时显示 7 x 53 的骨架矩阵。"),
            heatmapApiRow("props", "activeColors", "activeColors", "List<Color>?", "null", "活跃色阶；优先级高于 colorTheme 和主题默认 activeColors。"),
            heatmapApiRow("props", "colorTheme", "colorTheme", "NativeHeatmapColorTheme?", "null", "内置颜色主题：Green / Blue / Orange / Purple / Red。"),
            heatmapApiRow("props", "minimumColor", "minimumColor", "Color?", "null", "最低值颜色；优先级高于主题默认 minimumColor。"),
            heatmapApiRow("props", "fillCalendarLeading", "fillCalendarLeading", "Boolean", "false", "是否把起始周中数据开始前的日期也补为 0；默认补为 null 空格。"),
            heatmapApiRow("props", "firstDayOfWeek", "firstDayOfWeek", "Int", "0", "星期首日，Naive 语义：0 表示周一，6 表示周日。"),
            heatmapApiRow("props", "loading", "loading", "Boolean", "false", "是否显示加载态；加载态禁用单元格 tooltip。"),
            heatmapApiRow("props", "labels", "showWeekLabels / showMonthLabels / showColorIndicator", "Boolean", "true", "是否显示星期标签、月份标签和颜色指示器。"),
            heatmapApiRow("props", "size", "size", "NativeHeatmapSize", "Medium", "Small / Medium / Large，对齐 Naive 的 10/11/12px 单元格尺寸。"),
            heatmapApiRow("props", "tooltip", "tooltip", "Boolean", "false", "是否启用单元格 tooltip；默认和 Naive 一样关闭。"),
            heatmapApiRow("props", "tooltipPlacement", "tooltipPlacement", "NativeTooltipPlacement", "Top", "tooltip 弹出位置。"),
            heatmapApiRow("props", "tooltipDelayMillis", "tooltipDelayMillis", "Int", "100", "tooltip hover 延迟。"),
            heatmapApiRow("props", "xGap", "xGap", "Dp?", "null", "单元格横向间距；为空时使用尺寸 token。"),
            heatmapApiRow("props", "yGap", "yGap", "Dp?", "null", "单元格纵向间距；为空时使用尺寸 token。"),
            heatmapApiRow("props", "textStyle", "textStyle", "TextStyle", "LocalTextStyle.current", "月份、星期和默认指示器文案的基础文本样式。"),
            heatmapApiRow("props", "zoneId", "zoneId", "NativeHeatmapZoneId", "nativeHeatmapSystemZoneId()", "时间戳转换日期与日边界时使用的跨平台 IANA 时区；三端 common 代码可用 nativeHeatmapZoneId(id) 创建。"),
            heatmapApiRow("props", "style", "style", "NativeHeatmapStyle", "NativeHeatmapStyle()", "按 root、content、table、labels、cell、footer、indicator 公开 part 和数据状态解析局部 Modifier。"),
            heatmapApiRow("props", "interactions", "interactions", "NativeHeatmapInteractions", "NativeHeatmapInteractions()", "按 cell timestamp/index 为热力格、标签和指示器解析语义交互。"),
            heatmapApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "NativeHeatmap Slots",
        titleKey = heatmapApiSectionKey("slots"),
        rows = listOf(
            heatmapApiRow("slots", "footer", "footer", "@Composable () -> Unit", "null", "底部左侧内容 slot。"),
            heatmapApiRow("slots", "indicator", "indicator", "@Composable () -> Unit", "null", "完整替换默认颜色指示器。"),
            heatmapApiRow("slots", "indicatorLeadingText", "indicatorLeadingText", "@Composable () -> Unit", "null", "颜色指示器前置文案。"),
            heatmapApiRow("slots", "indicatorTrailingText", "indicatorTrailingText", "@Composable () -> Unit", "null", "颜色指示器后置文案。"),
            heatmapApiRow("slots", "tooltipContent", "tooltipContent", "@Composable (NativeHeatmapTooltipScope) -> Unit", "null", "自定义单元格 tooltip 内容；scope 提供 timestamp、value 和 NativeHeatmapDate。"),
        ),
    )

    DocApiSection(
        title = "Types / Theme",
        titleKey = heatmapApiSectionKey("types"),
        rows = listOf(
            heatmapApiRow("types", "dataItem", "NativeHeatmapDataItem", "data class", "-", "单个日期数据项：timestamp 为毫秒时间戳，value 为数值或 null。"),
            heatmapApiRow("types", "tooltipScope", "NativeHeatmapTooltipScope", "data class", "-", "tooltip slot 参数，包含 timestamp、value 和按 zoneId 转换后的 date。"),
            heatmapApiRow("types", "date", "NativeHeatmapDate", "expect class", "-", "跨平台日期类型；Desktop actual 为 java.time.LocalDate，Android/Web 使用轻量日期模型。"),
            heatmapApiRow("types", "zone", "NativeHeatmapZoneId", "expect class", "system", "跨平台 IANA 时区类型；Desktop、Android、Web 都按该时区计算日期，使用 nativeHeatmapZoneId(id) 创建。"),
            heatmapApiRow("types", "size", "NativeHeatmapSize", "enum", "Medium", "Small / Medium / Large，映射 Naive 的 small / medium / large。"),
            heatmapApiRow("types", "colorTheme", "NativeHeatmapColorTheme", "enum", "-", "Green / Blue / Orange / Purple / Red 五个内置色系。"),
            heatmapApiRow("types", "tokens", "NativeComponentThemeOverrides.heatmap", "((NativeHeatmapTokens) -> NativeHeatmapTokens)?", "null", "可覆盖颜色、字号、单元格尺寸、圆角、gap 和 footer/indicator 间距。"),
        ),
    )

    DocApiSection(
        title = "Events / Methods / Differences",
        titleKey = heatmapApiSectionKey("differences"),
        rows = listOf(
            heatmapApiRow("differences", "colorPriority", "Color priority", "-", "-", "minimumColor / activeColors 优先于 colorTheme；colorTheme 优先于主题默认色。"),
            heatmapApiRow("differences", "calendar", "Calendar completion", "-", "-", "数据会按周补齐缺失日期，区间内缺失为 0，区间外补齐格为 null；null 只占位不显示 cell。"),
            heatmapApiRow("differences", "loadingPerformance", "Loading performance", "-", "-", "loading 渐变共享一份动画状态，并在单元格绘制阶段读取，不会让整张日期矩阵每帧重新组合。"),
            heatmapApiRow("differences", "zoneStability", "Zone stability", "-", "-", "NativeHeatmapZoneId 是不可变值对象；相同 IANA id 的新实例不会使日期补齐与矩阵 remember 失效。"),
            heatmapApiRow("differences", "touchTooltip", "Touch tooltip", "-", "-", "Desktop 和支持 hover 的 Web 使用悬浮；Android 与触屏 Web 会沿用 NativeTooltip 的 Click fallback。"),
            heatmapApiRow("differences", "rangePerformance", "Range performance", "-", "-", "日期补齐和单元格数量与首尾日期跨度成正比；年度视图适合直接渲染，更长历史应分段或按年份切换。"),
            heatmapApiRow("differences", "tooltipObject", "tooltip object", "-", "-", "Naive 的 tooltip 可传 TooltipProps 对象；Compose 拆成 tooltip、tooltipPlacement、tooltipDelayMillis 和 tooltipContent。"),
            heatmapApiRow("differences", "events", "Events", "-", "-", "Heatmap 没有事件回调。"),
            heatmapApiRow("differences", "methods", "Methods", "-", "-", "Heatmap 没有命令式方法或 controller；数据、loading 和 tooltip 都由状态驱动。"),
            heatmapApiRow("differences", "dom", "DOM props", "-", "-", "Naive 的 class/style/theme-class/to 等 DOM 能力不作为 Compose API 暴露；使用 modifier、slot 和主题覆盖表达。"),
        ),
    )
}

private fun nativeHeatmapDemoData(range: String, now: DemoDate): List<NativeHeatmapDataItem> {
    val selectedYear = range.toIntOrNull() ?: now.year
    val start = if (range == "recent") now.minusYears(1) else demoDateOf(selectedYear, 1, 1)
    val end = if (range == "recent") now else demoDateOf(selectedYear, 12, 31)
    val result = mutableListOf<NativeHeatmapDataItem>()
    var current = start
    while (!current.isAfter(end)) {
        val seed = abs((current.dayOfYear * 37 + current.month * 17 + current.year) % 43)
        val weekend = current.dayOfWeek >= 6
        val value = when {
            weekend && seed % 4 != 0 -> 0.0
            seed % 7 == 0 -> 0.0
            else -> (seed % 18 + 1).toDouble()
        }
        result += NativeHeatmapDataItem(
            timestamp = current.toStartOfDayTimestamp(),
            value = value,
        )
        current = current.plusDays(1)
    }
    return result
}

internal fun nativeHeatmapParseHexColor(value: String): Color {
    val hex = value.removePrefix("#")
    return runCatching {
        when (hex.length) {
            6 -> nativeHeatmapColorFromArgbHex("FF$hex")
            8 -> nativeHeatmapColorFromArgbHex(hex)
            else -> Color(0xFF9BE9A8)
        }
    }.getOrElse { Color(0xFF9BE9A8) }
}

internal fun nativeHeatmapColorFromArgbHex(hex: String): Color {
    val argb = hex.toLong(16)
    val alpha = ((argb shr 24) and 0xFF) / 255f
    val red = ((argb shr 16) and 0xFF) / 255f
    val green = ((argb shr 8) and 0xFF) / 255f
    val blue = (argb and 0xFF) / 255f
    return Color(red = red, green = green, blue = blue, alpha = alpha)
}

private fun heatmapBasicCode(): String = """
    val now = remember { LocalDate.now() }
    var range by remember { mutableStateOf("recent") }
    var showWeekLabels by remember { mutableStateOf(true) }
    var showMonthLabels by remember { mutableStateOf(true) }
    var showColorIndicator by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var firstDayOfWeek by remember { mutableStateOf(0) }
    var size by remember { mutableStateOf(NativeHeatmapSize.Medium) }
    val data = remember(range, now) { sampleHeatmapData(range, now) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeSwitch(value = showWeekLabels, onValueChange = { showWeekLabels = it as Boolean })
            NativeSwitch(value = showMonthLabels, onValueChange = { showMonthLabels = it as Boolean })
            NativeSwitch(value = showColorIndicator, onValueChange = { showColorIndicator = it as Boolean })
            NativeSwitch(value = loading, onValueChange = { loading = it as Boolean })
            NativeSelect(
                modifier = Modifier.width(120.dp),
                value = firstDayOfWeek.toString(),
                options = (0..6).map { NativeSelectOption("Day ${'$'}it", it.toString()) },
                onValueChange = { firstDayOfWeek = it?.toIntOrNull() ?: 0 }
            )
        }

        NativeRadioGroup(value = size, onUpdateValue = { size = it as NativeHeatmapSize }) {
            // NativeRadioGroup 只提供状态，按钮组视觉需要显式 Row。
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                NativeRadioButton(value = NativeHeatmapSize.Small, label = "小")
                NativeRadioButton(value = NativeHeatmapSize.Medium, label = "中")
                NativeRadioButton(value = NativeHeatmapSize.Large, label = "大")
            }
        }

        Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            NativeHeatmap(
                data = data,
                loadingData = data,
                loading = loading,
                fillCalendarLeading = range == "recent",
                firstDayOfWeek = firstDayOfWeek,
                size = size,
                showWeekLabels = showWeekLabels,
                showMonthLabels = showMonthLabels,
                showColorIndicator = showColorIndicator
            )
        }
    }
""".trimIndent() + "\n\n" + heatmapSampleDataCode()

private fun heatmapThemesCode(): String = """
    val data = remember { sampleHeatmapData() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeHeatmapColorTheme.entries.forEach { theme ->
            NativeDivider(text = theme.name, titlePlacement = NativeDividerTitlePlacement.Left)
            Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                NativeHeatmap(
                    data = data,
                    colorTheme = theme
                )
            }
        }
    }
""".trimIndent() + "\n\n" + heatmapSampleDataCode()

private fun heatmapColorsCode(): String = """
    val data = remember { sampleHeatmapData() }
    val activeColors = listOf(
        Color(0xFF9BE9A8),
        Color(0xFF40C463),
        Color(0xFF30A14E),
        Color(0xFF216E39)
    )

    NativeHeatmap(
        data = data,
        minimumColor = Color(0xFFEBEDF0),
        activeColors = activeColors
    )
""".trimIndent() + "\n\n" + heatmapSampleDataCode()

private fun heatmapSlotsCode(): String = """
    val data = remember { sampleHeatmapData() }

    NativeHeatmap(
        data = data,
        showColorIndicator = false,
        tooltip = true,
        footer = { Text("过去一年的提交活动") },
        indicator = { NativeTag { Text("自定义指示器") } },
        tooltipContent = { scope ->
            Column {
                Text(scope.date.toString(), fontWeight = FontWeight.SemiBold)
                Text("活动 ${'$'}{scope.value?.toInt() ?: 0}")
            }
        }
    )

    NativeHeatmap(
        data = data,
        indicatorLeadingText = { Text("较少") },
        indicatorTrailingText = { Text("较多") }
    )
""".trimIndent() + "\n\n" + heatmapSampleDataCode()

private fun heatmapThemeCode(): String = """
    val data = remember { sampleHeatmapData() }

    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    heatmap = { tokens ->
                        tokens.copy(
                            minimumColor = Color(0xFFEFF6FF),
                            activeColors = listOf(
                                Color(0xFFBFDBFE),
                                Color(0xFF60A5FA),
                                Color(0xFF2563EB),
                                Color(0xFF1E3A8A)
                            ),
                            rectSizeMedium = 12.dp,
                            xGapMedium = 4.dp,
                            yGapMedium = 4.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeHeatmap(data = data)
    }
""".trimIndent() + "\n\n" + heatmapSampleDataCode()

private fun heatmapSampleDataCode(): String = """
    private fun sampleHeatmapData(
        range: String = "recent",
        now: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<NativeHeatmapDataItem> {
        val start = if (range == "recent") now.minusYears(1) else LocalDate.of(range.toInt(), 1, 1)
        val end = if (range == "recent") now else LocalDate.of(range.toInt(), 12, 31)
        val result = mutableListOf<NativeHeatmapDataItem>()
        var current = start
        while (!current.isAfter(end)) {
            val seed = kotlin.math.abs((current.dayOfYear * 37 + current.monthValue * 17 + current.year) % 43)
            val value = when {
                current.dayOfWeek.value >= 6 && seed % 4 != 0 -> 0.0
                seed % 7 == 0 -> 0.0
                else -> (seed % 18 + 1).toDouble()
            }
            result += NativeHeatmapDataItem(
                timestamp = current.atStartOfDay(zoneId).toInstant().toEpochMilli(),
                value = value
            )
            current = current.plusDays(1)
        }
        return result
    }
""".trimIndent()
