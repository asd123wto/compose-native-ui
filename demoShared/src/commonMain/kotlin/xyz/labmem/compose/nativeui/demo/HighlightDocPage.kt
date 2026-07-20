package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeHighlight
import xyz.labmem.compose.nativeui.theme.*

private fun highlightDemoTitleKey(id: String): String = "demo.highlight.demos.$id.title"

private fun highlightDemoDescriptionKey(id: String): String = "demo.highlight.demos.$id.description"

private fun highlightApiSectionKey(id: String): String = "demo.highlight.apiSections.$id"

@Composable
private fun highlightMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.highlight.$key", fallback = fallback)
}

private fun highlightApiRow(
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
    descriptionKey = "demo.highlight.api.$section.$key",
)

@Composable
fun HighlightPageAdvanced() {
    DocPageHeader(
        title = "高亮文本 Highlight",
        subtitle = "用过搜索引擎的都知道这个是做什么的。",
    )

    DocSection(title = highlightMessage("section.demos", "演示")) {
        DocCardGrid {
            listOf(
                highlightCard("basic", "基础", "", highlightBasicCode()) {
                    HighlightBasicDemo()
                },
                highlightCard("style", "样式", "换个样式，让高亮更加醒目。", highlightStyleCode()) {
                    HighlightStyleDemo()
                },
                highlightCard("caseSensitive", "区分大小写", "默认不区分大小写，可以通过 caseSensitive 开启区分大小写模式。", highlightCaseSensitiveCode()) {
                    HighlightCaseSensitiveDemo()
                },
                highlightCard("component", "高亮标签", "highlightTag 保留 Naive 的标签语义；Compose 中视觉由 highlightStyle 控制。", highlightComponentCode()) {
                    HighlightComponentDemo()
                },
                highlightCard("regex", "正则匹配", "autoEscape = false 时 patterns 会按正则表达式处理。", highlightRegexCode()) {
                    HighlightRegexDemo()
                },
                highlightCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.highlight 覆盖默认 mark 色。", highlightThemeCode()) {
                    HighlightThemeDemo()
                },
            )
        }
    }

    HighlightApiSections()
}

private fun highlightCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = highlightDemoTitleKey(id),
    descriptionKey = highlightDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun HighlightBasicDemo() {
    val text = highlightMessage(
        "samples.basicText",
        "Naive UI 是一个 Vue3 的组件库，它比较完整，主题可调，用 TypeScript 写的，快。",
    )
    NativeHighlight(
        text = text,
        patterns = listOf("Naive UI", "Vue3", "TypeScript", highlightMessage("samples.fastPattern", "快")),
    )
}

@Composable
private fun HighlightStyleDemo() {
    val palette = NativeThemeDefaults.palette
    val text = highlightMessage(
        "samples.typescriptText",
        "Naive UI 全量使用 TypeScript 编写，和你的 TypeScript 项目无缝衔接",
    )
    NativeHighlight(
        text = text,
        patterns = listOf("Naive UI", "TypeScript"),
        highlightStyle = SpanStyle(
            color = Color.White,
            background = palette.primary,
            fontWeight = FontWeight.Medium,
        ),
    )
}

@Composable
private fun HighlightCaseSensitiveDemo() {
    val text = highlightMessage(
        "samples.typescriptText",
        "Naive UI 全量使用 TypeScript 编写，和你的 TypeScript 项目无缝衔接",
    )
    NativeHighlight(
        text = text,
        patterns = listOf("Naive UI", "typeScript"),
        caseSensitive = true,
    )
}

@Composable
private fun HighlightComponentDemo() {
    val palette = NativeThemeDefaults.palette
    val text = highlightMessage(
        "samples.basicText",
        "Naive UI 是一个 Vue3 的组件库，它比较完整，主题可调，用 TypeScript 写的，快。",
    )
    NativeHighlight(
        text = text,
        highlightTag = "span",
        patterns = listOf("Naive UI", "Vue3", "TypeScript", highlightMessage("samples.fastPattern", "快")),
        highlightStyle = SpanStyle(
            color = palette.primary,
            background = Color.Transparent,
            textDecoration = TextDecoration.Underline,
        ),
    )
}

@Composable
private fun HighlightRegexDemo() {
    NativeHighlight(
        text = highlightMessage(
            "samples.regexText",
            "Native UI 2.40.0: issue #1234, PR #5678",
        ),
        patterns = listOf("""\d+\.\d+\.\d+""", """#\d+"""),
        autoEscape = false,
        highlightStyle = SpanStyle(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun HighlightThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    highlight = { tokens ->
                        tokens.copy(
                            markColor = Color(0xFF0EA5E9),
                            markTextColor = Color.White,
                        )
                    },
                ),
            ),
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NativeHighlight(
                text = highlightMessage(
                    "samples.themeText",
                    "Highlight 可以在文档、搜索结果和筛选摘要里保持同一套主题。",
                ),
                patterns = listOf("Highlight", highlightMessage("samples.themePattern", "主题")),
            )
            NativeHighlight(
                text = highlightMessage(
                    "samples.selectionText",
                    "这段文本默认可以选择；嵌入复杂交互时可设置 selectable = false。",
                ),
                patterns = listOf(highlightMessage("samples.selectablePattern", "选择"), "selectable"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HighlightApiSections() {
    DocApiSection(
        title = "NativeHighlight Props",
        titleKey = highlightApiSectionKey("props"),
        rows = listOf(
            highlightApiRow("props", "text", "text", "String?", "null", "需要渲染的文本；null 会按空字符串处理。"),
            highlightApiRow("props", "patterns", "patterns", "List<String>", "emptyList()", "需要高亮的内容；默认会按字面量转义后组合成全局正则。"),
            highlightApiRow("props", "autoEscape", "autoEscape", "Boolean", "true", "是否自动转义 patterns。设为 false 时按正则表达式匹配；非法正则会降级为普通文本。"),
            highlightApiRow("props", "caseSensitive", "caseSensitive", "Boolean", "false", "是否区分大小写；默认和 Naive UI 一样不区分大小写。"),
            highlightApiRow("props", "highlightStyle", "highlightStyle", "SpanStyle", "SpanStyle()", "高亮片段样式；background 会绘制为连续矩形，文字色、字重、下划线等字段按 SpanStyle 应用。"),
            highlightApiRow("props", "highlightTag", "highlightTag", "String", "\"mark\"", "Naive highlight-tag 兼容语义；Compose 没有 DOM 标签，视觉请使用 highlightStyle。"),
            highlightApiRow("props", "highlightClass", "highlightClass", "String?", "null", "Naive highlight-class 兼容语义；Compose 没有 CSS class，视觉请使用 highlightStyle 或主题覆盖。"),
            highlightApiRow("props", "selectable", "selectable", "Boolean", "true", "是否在组件内部启用文本选择；外层 SelectionContainer 仍可统一控制文档选中能力。"),
            highlightApiRow("props", "style", "style", "TextStyle", "LocalTextStyle.current", "传给底层 Text 的文本样式。"),
            highlightApiRow("props", "softWrap", "softWrap", "Boolean", "true", "是否自动换行。"),
            highlightApiRow("props", "overflow", "overflow", "TextOverflow", "Clip", "文本溢出策略。"),
            highlightApiRow("props", "maxLines", "maxLines", "Int", "Int.MAX_VALUE", "最大行数。"),
            highlightApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ) + customizationApiRows("partStyle", "NativeHighlightStyle", "NativeHighlightInteractions"),
    )

    DocApiSection(
        title = "Matching / Theme / Differences",
        titleKey = highlightApiSectionKey("usage"),
        rows = listOf(
            highlightApiRow("usage", "matching", "matching", "split + Regex", "-", "对齐 Naive splitAndMarkByRegex：按匹配顺序切片，命中片段应用 mark 样式。"),
            highlightApiRow("usage", "regex", "autoEscape = false", "Regex", "-", "用于正则匹配；捕获组只影响正则本身，渲染时使用完整 match。"),
            highlightApiRow("usage", "emptyPattern", "empty pattern", "-", "-", "空 pattern 无可见高亮意义，Compose 侧会忽略，避免零宽匹配产生大量空片段。"),
            highlightApiRow("usage", "tokens", "NativeComponentThemeOverrides.highlight", "((NativeHighlightTokens) -> NativeHighlightTokens)?", "null", "覆盖默认 mark 背景色和文字色。"),
            highlightApiRow("usage", "selection", "SelectionContainer", "-", "-", "Compose 文本选择是容器能力；文档页可统一开启，组件内 selectable 适合单独使用 Highlight。"),
            highlightApiRow("usage", "dom", "highlightTag / highlightClass", "-", "-", "Naive 的 HTML 标签和 CSS class 没有 Compose 等价物；参数仅保留语义和迁移便利。"),
            highlightApiRow("usage", "cssStyle", "CSSProperties / string", "-", "-", "Naive 支持任意 CSS；Compose 侧用 SpanStyle 和连续背景矩形表达，无法逐字复刻 padding、border-radius、display 等盒模型样式。"),
            highlightApiRow("usage", "events", "Events", "-", "-", "Highlight 没有事件回调。"),
            highlightApiRow("usage", "methods", "Methods", "-", "-", "Highlight 没有命令式方法或 controller。"),
        ),
    )
}

private fun highlightBasicCode(): String = """
val text = "Naive UI 是一个 Vue3 的组件库，它比较完整，主题可调，用 TypeScript 写的，快。"

NativeHighlight(
    text = text,
    patterns = listOf("Naive UI", "Vue3", "TypeScript", "快"),
)
""".trimIndent()

private fun highlightStyleCode(): String = """
val palette = NativeThemeDefaults.palette

NativeHighlight(
    text = "Naive UI 全量使用 TypeScript 编写，和你的 TypeScript 项目无缝衔接",
    patterns = listOf("Naive UI", "TypeScript"),
    highlightStyle = SpanStyle(
        color = Color.White,
        background = palette.primary,
        fontWeight = FontWeight.Medium,
    ),
)
""".trimIndent()

private fun highlightCaseSensitiveCode(): String = """
NativeHighlight(
    text = "Naive UI 全量使用 TypeScript 编写，和你的 TypeScript 项目无缝衔接",
    patterns = listOf("Naive UI", "typeScript"),
    caseSensitive = true,
)
""".trimIndent()

private fun highlightComponentCode(): String = """
NativeHighlight(
    text = "Naive UI 是一个 Vue3 的组件库，它比较完整，主题可调，用 TypeScript 写的，快。",
    highlightTag = "span",
    patterns = listOf("Naive UI", "Vue3", "TypeScript", "快"),
    highlightStyle = SpanStyle(
        color = NativeThemeDefaults.palette.primary,
        background = Color.Transparent,
        textDecoration = TextDecoration.Underline,
    ),
)
""".trimIndent()

private fun highlightRegexCode(): String = """
NativeHighlight(
    text = "Native UI 2.40.0: issue #1234, PR #5678",
    patterns = listOf("\\d+\\.\\d+\\.\\d+", "#\\d+"),
    autoEscape = false,
    highlightStyle = SpanStyle(fontWeight = FontWeight.SemiBold),
)
""".trimIndent()

private fun highlightThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                highlight = { tokens ->
                    tokens.copy(
                        markColor = Color(0xFF0EA5E9),
                        markTextColor = Color.White,
                    )
                },
            ),
        ),
    ),
) {
    NativeHighlight(
        text = "Highlight 可以在文档、搜索结果和筛选摘要里保持同一套主题。",
        patterns = listOf("Highlight", "主题"),
    )
}
""".trimIndent()
