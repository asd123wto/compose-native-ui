package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeStatistic
import xyz.labmem.compose.nativeui.theme.*

@Composable
@ReadOnlyComposable
private fun statisticMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun statisticDemoTitleKey(id: String): String = "demo.statistic.demos.$id.title"

private fun statisticDemoDescriptionKey(id: String): String = "demo.statistic.demos.$id.description"

private fun statisticApiSectionKey(id: String): String = "demo.statistic.apiSections.$id"

private fun statisticApiRow(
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
    descriptionKey = "demo.statistic.api.$section.$key",
)

@Composable
fun StatisticPageAdvanced() {
    DocPageHeader(
        title = "统计数据 Statistic",
        subtitle = "和它看起来一样简单。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                statisticCard("basic", "基础用法", "展示 label、value、prefix、suffix 和默认值 slot。", statisticBasicCode()) {
                    StatisticBasicDemo()
                },
                statisticCard("tabular", "等宽数字", "开启 tabularNums 后，数字会使用等宽特性，适合仪表盘或实时数值。", statisticTabularCode()) {
                    StatisticTabularDemo()
                },
                statisticCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.statistic 覆盖标签和值的颜色、字号和间距。", statisticThemeCode()) {
                    StatisticThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Statistic Props",
        titleKey = statisticApiSectionKey("props"),
        rows = listOf(
            statisticApiRow("props", "label", "label", "String?", "null", "展示的 label 信息；非 null label 优先于 labelContent slot，空字符串也会保留标签区域。"),
            statisticApiRow("props", "value", "value", "String | Number", "null", "统计数据的值；Compose 参数类型为 Any? 是为了兼容 Kotlin 数字类型，推荐传 String 或 Number。设置后优先于 content slot。"),
            statisticApiRow("props", "tabularNums", "tabularNums", "Boolean", "false", "是否让数字等宽；Compose 侧通过 fontFeatureSettings = \"tnum\" 表达。"),
            statisticApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ) + customizationApiRows("style", "NativeStatisticStyle", "NativeStatisticInteractions"),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = statisticApiSectionKey("usage"),
        rows = listOf(
            statisticApiRow("usage", "labelContent", "labelContent", "@Composable BoxScope.() -> Unit", "null", "自定义 label slot；仅在 label 为 null 时使用。"),
            statisticApiRow("usage", "content", "content", "@Composable BoxScope.() -> Unit", "null", "值的默认 slot；仅在 value == null 时渲染。"),
            statisticApiRow("usage", "prefix", "prefix", "@Composable RowScope.() -> Unit", "null", "值的前缀 slot，通常放图标或单位。"),
            statisticApiRow("usage", "suffix", "suffix", "@Composable RowScope.() -> Unit", "null", "值的后缀 slot。"),
            statisticApiRow("usage", "tokens", "NativeComponentThemeOverrides.statistic", "((NativeStatisticTokens) -> NativeStatisticTokens)?", "null", "可覆盖 label/value/prefix/suffix 的颜色、字号、字重和间距。"),
            statisticApiRow("usage", "methods", "Methods / RTL", "-", "-", "Statistic 没有事件、controller 或命令式方法；Compose Row 会跟随当前 LayoutDirection 排列 prefix、value、suffix。"),
        ),
    )
}

private fun statisticCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = statisticDemoTitleKey(id),
    descriptionKey = statisticDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun StatisticBasicDemo() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        NativeStatistic(
            modifier = Modifier.weight(1f),
            label = statisticMessage("demo.statistic.samples.statistic", "统计数据"),
            value = 99,
            prefix = { DemoXIcon("ionicons5:SaveOutline", size = 24.dp) },
            suffix = { Text("/ 100") },
        )
        NativeStatistic(
            modifier = Modifier.weight(1f),
            label = statisticMessage("demo.statistic.samples.activeUsers", "活跃用户"),
        ) {
            Text("1,234,123")
        }
    }
}

@Composable
private fun StatisticTabularDemo() {
    NativeSpace(vertical = true, size = 12.dp, stretchCrossAxis = true) {
        NativeStatistic(label = statisticMessage("demo.statistic.samples.notEnabled", "未开启"), value = "98,765.43", tabularNums = false)
        NativeStatistic(label = statisticMessage("demo.statistic.samples.tabularEnabled", "开启等宽数字"), value = "98,765.43", tabularNums = true)
    }
}

@Composable
private fun StatisticThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    statistic = { tokens ->
                        tokens.copy(
                            labelTextColor = Color(0xFF667085),
                            valueTextColor = Color(0xFF16794A),
                            valuePrefixTextColor = Color(0xFF16794A),
                            valueSuffixTextColor = Color(0xFF667085),
                            valueMarginTop = 6.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            NativeStatistic(
                modifier = Modifier.weight(1f),
                label = statisticMessage("demo.statistic.samples.completionRate", "完成率"),
                value = 83.6,
                suffix = { Text("%") },
            )
            NativeStatistic(
                modifier = Modifier.weight(1f),
                label = statisticMessage("demo.statistic.samples.saved", "已保存"),
                value = 128,
                prefix = { DemoXIcon("ionicons5:SaveOutline", size = 24.dp) },
            )
        }
    }
}

private fun statisticBasicCode(): String = """
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        NativeStatistic(
            modifier = Modifier.weight(1f),
            label = "统计数据",
            value = 99,
            prefix = { DemoXIcon("ionicons5:SaveOutline", size = 24.dp) },
            suffix = { Text("/ 100") }
        )
        NativeStatistic(
            modifier = Modifier.weight(1f),
            label = "活跃用户"
        ) {
            Text("1,234,123")
        }
    }
""".trimIndent()

private fun statisticTabularCode(): String = """
    NativeSpace(vertical = true, size = 12.dp, stretchCrossAxis = true) {
        NativeStatistic(label = "未开启", value = "98,765.43")
        NativeStatistic(
            label = "开启等宽数字",
            value = "98,765.43",
            tabularNums = true
        )
    }
""".trimIndent()

private fun statisticThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    statistic = { tokens ->
                        tokens.copy(
                            labelTextColor = Color(0xFF667085),
                            valueTextColor = Color(0xFF16794A),
                            valuePrefixTextColor = Color(0xFF16794A),
                            valueSuffixTextColor = Color(0xFF667085),
                            valueMarginTop = 6.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeStatistic(
            label = "完成率",
            value = 83.6,
            suffix = { Text("%") }
        )
    }
""".trimIndent()
