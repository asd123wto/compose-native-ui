package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeDivider
import xyz.labmem.nativeui.components.NativeDividerTitlePlacement
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSpaceAlign
import xyz.labmem.nativeui.components.NativeText
import xyz.labmem.nativeui.theme.NativeComponentThemeOverrides
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeConfigProvider
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativeui.theme.NativeThemeOverrides

private fun dividerDemoTitleKey(id: String): String = "demo.divider.demos.$id.title"

private fun dividerDemoDescriptionKey(id: String): String = "demo.divider.demos.$id.description"

private fun dividerApiSectionKey(id: String): String = "demo.divider.apiSections.$id"

private fun dividerApiRow(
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
    descriptionKey = "demo.divider.api.$section.$key",
)

@Composable
fun DividerPageAdvanced() {
    DocPageHeader(
        title = "分割线 Divider",
        subtitle = "分割一些内容。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                dividerCard("basic", "基础", "最基础的水平分割线。", dividerBasicCode()) {
                    DividerBasicDemo()
                },
                dividerCard("content", "标题", "可以在分割线上展示标题，支持左、中、右和虚线。", dividerContentCode()) {
                    DividerContentDemo()
                },
                dividerCard("vertical", "垂直", "垂直分割线用于行内文字或按钮之间的轻量分隔。", dividerVerticalCode()) {
                    DividerVerticalDemo()
                },
                dividerCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.divider 覆盖线条、文字和间距 token。", dividerThemeCode()) {
                    DividerThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Divider Props",
        titleKey = dividerApiSectionKey("props"),
        rows = listOf(
            dividerApiRow("props", "text", "text", "String", "-", "字符串标题便利用法；需要自定义标题内容时使用 content slot。"),
            dividerApiRow("props", "dashed", "dashed", "Boolean", "false", "是否使用虚线分割。"),
            dividerApiRow("props", "titlePlacement", "titlePlacement", "NativeDividerTitlePlacement", "Center", "标题位置：Left / Center / Right，对应 Naive 的 title-placement。"),
            dividerApiRow("props", "vertical", "vertical", "Boolean", "false", "是否垂直分隔；垂直模式会忽略标题内容。"),
            dividerApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = dividerApiSectionKey("usage"),
        rows = listOf(
            dividerApiRow("usage", "defaultSlot", "content", "(@Composable () -> Unit)?", "null", "默认 slot 是分割线标题；垂直分割线不渲染标题。"),
            dividerApiRow("usage", "tokens", "NativeComponentThemeOverrides.divider", "((NativeDividerTokens) -> NativeDividerTokens)?", "null", "可覆盖颜色、标题文字、水平 margin、标题间距、垂直高度等 token。"),
            dividerApiRow("usage", "methods", "Methods", "-", "-", "Divider 没有交互事件或命令式方法。"),
            dividerApiRow("usage", "compose", "Compose difference", "-", "-", "Compose 没有 DOM role/class/style；语义通过组件参数和主题 token 表达。"),
        ),
    )
}

private fun dividerCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = dividerDemoTitleKey(id),
    descriptionKey = dividerDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun DividerBasicDemo() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(demoDividerSample("a"))
        NativeDivider()
        Text(demoDividerSample("a"))
    }
}

@Composable
private fun DividerContentDemo() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(demoDividerSample("a"))
        NativeDivider(
            text = demoDividerSample("left"),
            titlePlacement = NativeDividerTitlePlacement.Left,
        )
        Text(demoDividerSample("a"))
        NativeDivider(
            text = demoDividerSample("right"),
            titlePlacement = NativeDividerTitlePlacement.Right,
        )
        Text(demoDividerSample("a"))
        NativeDivider(
            text = demoDividerSample("dashed"),
            dashed = true,
        )
        Text(demoDividerSample("a"))
    }
}

@Composable
private fun DividerVerticalDemo() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(demoDividerSample("verticalStart"))
        NativeDivider(vertical = true)
        Text(demoDividerSample("verticalMiddle"))
        NativeDivider(vertical = true)
        Text(demoDividerSample("verticalEnd"))
    }
}

@Composable
private fun DividerThemeDemo() {
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    divider = { tokens ->
                        tokens.copy(
                            color = palette.primary.copy(alpha = 0.72f),
                            textColor = palette.primary,
                            titleSideLineWidth = 44.dp,
                            horizontalMarginTop = 18.dp,
                            horizontalMarginBottom = 18.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            NativeDivider(text = demoDividerSample("scoped"), titlePlacement = NativeDividerTitlePlacement.Left)
            NativeSpace(align = NativeSpaceAlign.Center) {
                NativeText(demoDividerSample("before"))
                NativeButton(text = demoDividerSample("action"), level = NativeButtonLevel.Secondary) {}
                NativeText(demoDividerSample("after"))
            }
            NativeDivider(text = demoDividerSample("dashed"), dashed = true)
        }
    }
}

@Composable
private fun demoDividerSample(id: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.divider.samples.$id", fallback = id)
}

private fun dividerBasicCode(): String = """
    Column {
        Text("啊")
        NativeDivider()
        Text("啊")
    }
""".trimIndent()

private fun dividerContentCode(): String = """
    Column {
        Text("啊")
        NativeDivider(
            text = "左",
            titlePlacement = NativeDividerTitlePlacement.Left
        )
        Text("啊")
        NativeDivider(
            text = "右",
            titlePlacement = NativeDividerTitlePlacement.Right
        )
        Text("啊")
        NativeDivider(text = "虚线", dashed = true)
        Text("啊")
    }
""".trimIndent()

private fun dividerVerticalCode(): String = """
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("这个")
        NativeDivider(vertical = true)
        Text("看起来")
        NativeDivider(vertical = true)
        Text("好像不是很显眼，额...")
    }
""".trimIndent()

private fun dividerThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    divider = { tokens ->
                        tokens.copy(
                            color = palette.primary.copy(alpha = 0.72f),
                            textColor = palette.primary,
                            titleSideLineWidth = 44.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeDivider("Scoped", titlePlacement = NativeDividerTitlePlacement.Left)
    }
""".trimIndent()
