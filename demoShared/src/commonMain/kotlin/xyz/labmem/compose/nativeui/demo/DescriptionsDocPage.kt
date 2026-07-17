package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeDescriptions
import xyz.labmem.compose.nativeui.components.NativeDescriptionsLabelPlacement
import xyz.labmem.compose.nativeui.components.NativeDescriptionsScope
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeComponentThemeOverrides
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeConfigProvider
import xyz.labmem.compose.nativeui.theme.NativeThemeOverrides

private fun descriptionsDemoTitleKey(id: String): String = "demo.descriptions.demos.$id.title"

private fun descriptionsDemoDescriptionKey(id: String): String = "demo.descriptions.demos.$id.description"

private fun descriptionsApiSectionKey(id: String): String = "demo.descriptions.apiSections.$id"

private fun descriptionsApiRow(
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
    descriptionKey = "demo.descriptions.api.$section.$key",
)

@Composable
fun DescriptionsPageAdvanced() {
    DocPageHeader(
        title = "描述 Descriptions",
        subtitle = "简单地列出信息。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                descriptionsCard("basic", "基础用法", "最基础的信息描述列表。", descriptionsBasicCode()) {
                    NativeDescriptions(title = "描述", labelPlacement = NativeDescriptionsLabelPlacement.Top) {
                        demoDescriptionsItems(includeSpan = true)
                    }
                },
                descriptionsCard("columns", "列数", "可以通过列数控制每行显示的内容数量。", descriptionsColumnsCode()) {
                    NativeDescriptions(columns = 4, labelPlacement = NativeDescriptionsLabelPlacement.Top) {
                        demoDescriptionsItems(includeSpan = false)
                    }
                },
                descriptionsCard("span", "跨度", "每个描述项都可以设定跨度。", descriptionsSpanCode()) {
                    NativeDescriptions(columns = 6, bordered = true) {
                        spanDemoItems()
                    }
                },
                descriptionsCard("placement", "标签位置", "标签位置可以在 top 或 left。", descriptionsPlacementCode()) {
                    NativeDescriptions(
                        modifier = Modifier.widthIn(max = 760.dp),
                        title = "描述",
                        labelPlacement = NativeDescriptionsLabelPlacement.Left,
                    ) {
                        demoDescriptionsItems(includeSpan = false)
                    }
                },
                descriptionsCard("bordered", "边框", "信息较多或者存在多行内容时，可以启用 bordered。", descriptionsBorderedCode()) {
                    NativeSpace(vertical = true, size = 12.dp, stretchCrossAxis = true) {
                        NativeDescriptions(bordered = true) {
                            longDemoItems(firstLabel = "早餐")
                        }
                        NativeDescriptions(labelPlacement = NativeDescriptionsLabelPlacement.Left, bordered = true) {
                            longDemoItems(firstLabel = "Breakfast")
                        }
                    }
                },
                descriptionsCard("size", "尺寸", "支持 small、medium、large 三种尺寸。", descriptionsSizeCode()) {
                    NativeSpace(vertical = true, size = 12.dp, stretchCrossAxis = true) {
                        listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
                            NativeDescriptions(title = "描述", size = size, labelPlacement = NativeDescriptionsLabelPlacement.Left) {
                                demoDescriptionsItems(includeSpan = true)
                            }
                        }
                        listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
                            NativeDescriptions(title = "描述", size = size, labelPlacement = NativeDescriptionsLabelPlacement.Top) {
                                demoDescriptionsItems(includeSpan = true)
                            }
                        }
                        listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
                            NativeDescriptions(title = "描述", size = size, labelPlacement = NativeDescriptionsLabelPlacement.Top, bordered = true) {
                                demoDescriptionsItems(includeSpan = true)
                            }
                        }
                    }
                },
                descriptionsCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.descriptions 覆盖表头、内容、边框和间距。", descriptionsThemeCode()) {
                    DescriptionsThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Descriptions Props",
        titleKey = descriptionsApiSectionKey("props"),
        rows = listOf(
            descriptionsApiRow("props", "bordered", "bordered", "Boolean", "false", "是否显示边框。"),
            descriptionsApiRow("props", "columns", "columns", "Int", "3", "总列数；对应 Naive 的 column。"),
            descriptionsApiRow("props", "column", "column", "Int?", "null", "兼容 Naive columns / column 过渡语义；传入后优先于 columns。"),
            descriptionsApiRow("props", "labelPlacement", "labelPlacement", "NativeDescriptionsLabelPlacement", "Top", "标签显示位置，支持 Top 与 Left。"),
            descriptionsApiRow("props", "labelAlign", "labelAlign", "NativeDescriptionsLabelAlign", "Left", "表头标签对齐方式，支持 Left、Center、Right。"),
            descriptionsApiRow("props", "separator", "separator", "String", "\":\"", "分隔符；仅在 labelPlacement = Left 且 bordered = false 时显示。"),
            descriptionsApiRow("props", "size", "size", "NativeSize?", "null", "尺寸优先级为显式 size、NativeConfigProvider 默认值、Medium；Tiny 会按 Small 处理。"),
            descriptionsApiRow("props", "title", "title", "String?", "null", "标题文本；非空 title 优先于 header slot，空字符串会使用 header。"),
            descriptionsApiRow("props", "style", "style", "NativeDescriptionsStyle", "NativeDescriptionsStyle()", "按 root、header、title、table、row、label、content 公开 part 和布局状态解析局部 Modifier。"),
            descriptionsApiRow("props", "interactions", "interactions", "NativeDescriptionsInteractions", "NativeDescriptionsInteractions()", "按 rowIndex/itemIndex 为描述项标签和内容解析语义交互。"),
            descriptionsApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
            descriptionsApiRow("props", "labelModifier", "labelModifier", "Modifier", "Modifier", "所有 label 的修饰符，对应 label-style / label-class 的 Compose 表达。"),
            descriptionsApiRow("props", "contentModifier", "contentModifier", "Modifier", "Modifier", "所有内容单元格的修饰符，对应 content-style / content-class 的 Compose 表达。"),
            descriptionsApiRow("props", "items", "items", "List<NativeDescriptionItem>", "-", "受控数据入口；也可以使用 DSL item(...) 写法。"),
        ),
    )

    DocApiSection(
        title = "DescriptionItem Props / Slots",
        titleKey = descriptionsApiSectionKey("item"),
        rows = listOf(
            descriptionsApiRow("item", "label", "label", "String?", "null", "描述项标签文本；非 null label 优先于 labelContent slot，空字符串也会显示为空标签。"),
            descriptionsApiRow("item", "span", "span", "Int", "1", "描述项所占列数。"),
            descriptionsApiRow("item", "labelModifier", "labelModifier", "Modifier", "Modifier", "当前描述项 label 修饰符。"),
            descriptionsApiRow("item", "contentModifier", "contentModifier", "Modifier", "Modifier", "当前描述项内容修饰符。"),
            descriptionsApiRow("item", "labelContent", "labelContent", "@Composable BoxScope.() -> Unit", "null", "自定义 label slot；只在 label 为 null 时使用。"),
            descriptionsApiRow("item", "content", "content", "@Composable BoxScope.() -> Unit", "-", "描述项内容 slot。"),
        ),
    )

    DocApiSection(
        title = "Theme / Differences",
        titleKey = descriptionsApiSectionKey("usage"),
        rows = listOf(
            descriptionsApiRow("usage", "tokens", "NativeComponentThemeOverrides.descriptions", "((NativeDescriptionsTokens) -> NativeDescriptionsTokens)?", "null", "可覆盖标题色、表头色、内容色、边框、字号、padding 和圆角。"),
            descriptionsApiRow("usage", "dom", "labelClass / labelStyle / contentClass / contentStyle", "-", "-", "这些是 Naive 的 DOM class/style 能力；Compose 侧使用 Modifier、slot 和主题 token 表达。"),
            descriptionsApiRow("usage", "slots", "header / labelContent / content", "@Composable", "null", "分别对应 Descriptions header、DescriptionItem label 和 default slots。"),
            descriptionsApiRow("usage", "layout", "Unbounded width", "-", "-", "在 horizontalScroll 等无边界父布局中会先按内容测量自然宽度；受限宽度下按单元格累计像素分配，避免舍入缝隙。"),
            descriptionsApiRow("usage", "methods", "Methods", "-", "-", "Descriptions 没有 controller 或命令式方法。"),
        ),
    )
}

private fun descriptionsCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = descriptionsDemoTitleKey(id),
    descriptionKey = descriptionsDemoDescriptionKey(id),
    content = content,
)

private fun NativeDescriptionsScope.demoDescriptionsItems(includeSpan: Boolean) {
    item(labelContent = { Text("早餐") }) {
        Text("苹果")
    }
    item(label = "早午餐") {
        Text("苹果")
    }
    item(label = "午餐") {
        Text("苹果")
    }
    item(label = "晚餐", span = if (includeSpan) 2 else 1) {
        Text("两个\n苹果")
    }
    item(label = "夜宵") {
        Text("苹果")
    }
}

private fun NativeDescriptionsScope.spanDemoItems() {
    item(labelContent = { Text("早餐") }) { Text("苹果") }
    listOf("早午餐", "午餐", "晚餐", "正餐", "夜宵", "苹果").forEach { label ->
        item(label = label) { Text("苹果") }
    }
    item(label = "苹果", span = 2) { Text("苹果") }
    item(label = "苹果", span = 3) { Text("苹果") }
}

private fun NativeDescriptionsScope.longDemoItems(firstLabel: String) {
    item(labelContent = { Text(firstLabel) }) { Text("苹果") }
    item(label = "午餐") { Text("苹果") }
    item(label = "晚餐") { Text("苹果") }
    repeat(3) {
        item(label = "为什么长") { Text("为什么\n长\n长\n长\n长\n长") }
    }
}

@Composable
private fun DescriptionsThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    descriptions = { tokens ->
                        tokens.copy(
                            thColor = Color(0xFFE9F7EF),
                            thTextColor = Color(0xFF16794A),
                            borderColor = Color(0xFF8CD3A8),
                            borderedPaddingHorizontalMedium = 18.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeDescriptions(title = "服务信息", bordered = true, labelPlacement = NativeDescriptionsLabelPlacement.Left) {
            item(label = "状态") { Text("运行中") }
            item(label = "版本") { Text("2.44.1") }
            item(label = "区域") { Text("华东") }
            item(label = "备注", span = 2) { Text("主题覆盖会跟随组件 token，不需要手写每个单元格。") }
        }
    }
}

private fun descriptionsBasicCode(): String = """
    NativeDescriptions(title = "描述", labelPlacement = NativeDescriptionsLabelPlacement.Top) {
        item(labelContent = { Text("早餐") }) {
            Text("苹果")
        }
        item(label = "早午餐") {
            Text("苹果")
        }
        item(label = "午餐") {
            Text("苹果")
        }
        item(label = "晚餐", span = 2) {
            Text("两个\n苹果")
        }
        item(label = "夜宵") {
            Text("苹果")
        }
    }
""".trimIndent()

private fun descriptionsColumnsCode(): String = """
    NativeDescriptions(columns = 4, labelPlacement = NativeDescriptionsLabelPlacement.Top) {
        item(labelContent = { Text("早餐") }) { Text("苹果") }
        item(label = "早午餐") { Text("苹果") }
        item(label = "午餐") { Text("苹果") }
        item(label = "晚餐") { Text("苹果") }
        item(label = "夜宵") { Text("苹果") }
    }
""".trimIndent()

private fun descriptionsSpanCode(): String = """
    NativeDescriptions(columns = 6, bordered = true) {
        item(labelContent = { Text("早餐") }) { Text("苹果") }
        item(label = "早午餐") { Text("苹果") }
        item(label = "午餐") { Text("苹果") }
        item(label = "晚餐") { Text("苹果") }
        item(label = "正餐") { Text("苹果") }
        item(label = "夜宵") { Text("苹果") }
        item(label = "苹果") { Text("苹果") }
        item(label = "苹果", span = 2) { Text("苹果") }
        item(label = "苹果", span = 3) { Text("苹果") }
    }
""".trimIndent()

private fun descriptionsPlacementCode(): String = """
    NativeDescriptions(
        modifier = Modifier.widthIn(max = 760.dp),
        title = "描述",
        labelPlacement = NativeDescriptionsLabelPlacement.Left
    ) {
        item(labelContent = { Text("早餐") }) { Text("苹果") }
        item(label = "早午餐") { Text("苹果") }
        item(label = "午餐") { Text("苹果") }
        item(label = "晚餐") { Text("苹果") }
        item(label = "夜宵") { Text("苹果") }
    }
""".trimIndent()

private fun descriptionsBorderedCode(): String = """
    NativeSpace(vertical = true, size = 12.dp, stretchCrossAxis = true) {
        NativeDescriptions(bordered = true) {
            item(labelContent = { Text("早餐") }) { Text("苹果") }
            item(label = "午餐") { Text("苹果") }
            item(label = "晚餐") { Text("苹果") }
            repeat(3) {
                item(label = "为什么长") {
                    Text("为什么\n长\n长\n长\n长\n长")
                }
            }
        }
        NativeDescriptions(
            labelPlacement = NativeDescriptionsLabelPlacement.Left,
            bordered = true
        ) {
            item(labelContent = { Text("Breakfast") }) { Text("苹果") }
            item(label = "午餐") { Text("苹果") }
            item(label = "晚餐") { Text("苹果") }
            repeat(3) {
                item(label = "为什么长") {
                    Text("为什么\n长\n长\n长\n长\n长")
                }
            }
        }
    }
""".trimIndent()

private fun descriptionsSizeCode(): String = """
    NativeSpace(vertical = true, size = 12.dp, stretchCrossAxis = true) {
        listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
            NativeDescriptions(
                title = "描述",
                size = size,
                labelPlacement = NativeDescriptionsLabelPlacement.Left
            ) {
                item(labelContent = { Text("早餐") }) { Text("苹果") }
                item(label = "早午餐") { Text("苹果") }
                item(label = "午餐") { Text("苹果") }
                item(label = "晚餐", span = 2) { Text("两个\n苹果") }
                item(label = "宵夜") { Text("苹果") }
            }
        }
    }
""".trimIndent()

private fun descriptionsThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    descriptions = { tokens ->
                        tokens.copy(
                            thColor = Color(0xFFE9F7EF),
                            thTextColor = Color(0xFF16794A),
                            borderColor = Color(0xFF8CD3A8),
                            borderedPaddingHorizontalMedium = 18.dp
                        )
                    }
                )
            )
        )
    ) {
        NativeDescriptions(
            title = "服务信息",
            bordered = true,
            labelPlacement = NativeDescriptionsLabelPlacement.Left
        ) {
            item(label = "状态") { Text("运行中") }
            item(label = "版本") { Text("2.44.1") }
            item(label = "区域") { Text("华东") }
            item(label = "备注", span = 2) {
                Text("主题覆盖会跟随组件 token，不需要手写每个单元格。")
            }
        }
    }
""".trimIndent()
