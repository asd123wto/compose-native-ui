package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeA
import xyz.labmem.compose.nativeui.components.NativeBlockquote
import xyz.labmem.compose.nativeui.components.NativeH
import xyz.labmem.compose.nativeui.components.NativeH1
import xyz.labmem.compose.nativeui.components.NativeH2
import xyz.labmem.compose.nativeui.components.NativeH3
import xyz.labmem.compose.nativeui.components.NativeH4
import xyz.labmem.compose.nativeui.components.NativeH5
import xyz.labmem.compose.nativeui.components.NativeH6
import xyz.labmem.compose.nativeui.components.NativeHr
import xyz.labmem.compose.nativeui.components.NativeLi
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeOl
import xyz.labmem.compose.nativeui.components.NativeP
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeText
import xyz.labmem.compose.nativeui.components.NativeTypographyDepth
import xyz.labmem.compose.nativeui.components.NativeTypographyHeadingPrefix
import xyz.labmem.compose.nativeui.components.NativeTypographyType
import xyz.labmem.compose.nativeui.components.NativeUl
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun typographyDemoTitleKey(id: String): String = "demo.typography.demos.$id.title"

private fun typographyDemoDescriptionKey(id: String): String = "demo.typography.demos.$id.description"

private fun typographyApiSectionKey(id: String): String = "demo.typography.apiSections.$id"

private fun typographyApiRow(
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
    descriptionKey = "demo.typography.api.$section.$key",
)

@Composable
private fun typographyMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)
}

@Composable
fun TypographyPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "排印 Typography",
        subtitle = "常用文本语义、标题、段落、列表和链接。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                typographyCard("header", "标题", "标题支持前缀竖条、文本对齐和类型色。", typographyHeaderCode()) {
                    TypographyHeaderDemo()
                },
                typographyCard("tags", "标签", "提供常用排印标签，包括链接、标题、段落、列表、分割线和引用。", typographyTagsCode()) {
                    TypographyTagsDemo()
                },
                typographyCard("text", "文本", "用不同类型、深度和文本装饰展示信息。", typographyTextCode()) {
                    TypographyTextDemo()
                },
                typographyCard("routerLink", "配合 Router Link", "在 Compose 中可以把 NativeA 与路由或普通回调组合使用。", typographyRouterLinkCode()) {
                    TypographyRouterLinkDemo(onPushMessage)
                },
            )
        }
    }

    DocApiSection(
        title = "NativeText Props",
        titleKey = typographyApiSectionKey("text"),
        rows = listOf(
            typographyApiRow("text", "text", "text", "String", "-", "字符串便利用法；需要嵌套内容时使用 content slot。"),
            typographyApiRow("text", "type", "type", "NativeTypographyType", "Default", "排印类型：Default / Primary / Info / Success / Warning / Error。"),
            typographyApiRow("text", "strong", "strong", "Boolean", "false", "粗体，对应 Naive Text 的 strong。"),
            typographyApiRow("text", "italic", "italic", "Boolean", "false", "斜体。"),
            typographyApiRow("text", "underline", "underline", "Boolean", "false", "文字下划线。"),
            typographyApiRow("text", "delete", "delete", "Boolean", "false", "文字删除线；可与 code 同时使用。"),
            typographyApiRow("text", "code", "code", "Boolean", "false", "代码模式，使用等宽字体、代码背景和圆角。"),
            typographyApiRow("text", "depth", "depth", "NativeTypographyDepth?", "null", "文字深度：One / Two / Three，对应 Naive 的 1 / 2 / 3。"),
            typographyApiRow("text", "tag", "tag", "String?", "null", "Compose 兼容参数，仅保留语义记录，不创建 DOM 标签。"),
        ),
    )

    DocApiSection(
        title = "NativeA Props",
        titleKey = typographyApiSectionKey("link"),
        rows = listOf(
            typographyApiRow("link", "text", "text", "String", "-", "链接文本便利用法；也可以使用 content slot。"),
            typographyApiRow("link", "onClick", "onClick", "(() -> Unit)?", "null", "点击回调；Compose 侧用它组合路由、打开链接或消息提示。"),
            typographyApiRow("link", "modifier", "modifier", "Modifier", "Modifier", "布局与交互修饰符。"),
        ),
    )

    DocApiSection(
        title = "Paragraph / Heading Props",
        titleKey = typographyApiSectionKey("paragraphHeading"),
        rows = listOf(
            typographyApiRow("paragraphHeading", "pDepth", "NativeP.depth", "NativeTypographyDepth?", "null", "段落文字深度，颜色来自 Typography token。"),
            typographyApiRow("paragraphHeading", "hLevel", "NativeH.level", "Int", "-", "标题级别，范围会限制在 1 到 6；也可直接使用 NativeH1-H6。"),
            typographyApiRow("paragraphHeading", "hType", "NativeH.type", "NativeTypographyType", "Default", "标题前缀条颜色类型；标题文字仍继承 Typography 标题文字色或 slot 内文本色。"),
            typographyApiRow("paragraphHeading", "hPrefix", "NativeH.prefix", "NativeTypographyHeadingPrefix?", "null", "标题前缀；当前支持 Bar，与 Naive prefix=\"bar\" 对齐。"),
            typographyApiRow("paragraphHeading", "hAlignText", "NativeH.alignText", "Boolean", "false", "文本对齐；开启后文字不缩进，前缀条向左移动一个 prefixWidth。"),
        ),
    )

    DocApiSection(
        title = "List / Blockquote / Hr Props",
        titleKey = typographyApiSectionKey("blocks"),
        rows = listOf(
            typographyApiRow("blocks", "ulAlign", "NativeUl.alignText", "Boolean", "false", "无序列表文本对齐；开启后去掉列表容器左缩进。"),
            typographyApiRow("blocks", "olAlign", "NativeOl.alignText", "Boolean", "false", "有序列表文本对齐；开启后去掉列表容器左缩进。"),
            typographyApiRow("blocks", "olStart", "NativeOl.start", "Int", "1", "有序列表起始序号；NativeLi 在 NativeOl 内自动递增编号。"),
            typographyApiRow("blocks", "liContent", "NativeLi.content", "@Composable () -> Unit", "-", "列表项内容；在 NativeOl 内显示数字标记，否则显示圆点标记。"),
            typographyApiRow("blocks", "blockquoteAlign", "NativeBlockquote.alignText", "Boolean", "false", "引用块文本对齐；开启后左线向左移动 16dp，文本与普通段落对齐。"),
            typographyApiRow("blocks", "hrModifier", "NativeHr.modifier", "Modifier", "Modifier", "排印内分割线，颜色来自 Typography token。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = typographyApiSectionKey("usage"),
        rows = listOf(
            typographyApiRow("usage", "defaultSlot", "content", "@Composable () -> Unit", "-", "所有 Typography 子组件都提供默认 slot，适合嵌套 NativeText 或自定义 Compose 内容。"),
            typographyApiRow("usage", "tokens", "NativeComponentThemeOverrides.typography", "((NativeTypographyTokens) -> NativeTypographyTokens)?", "null", "可覆盖字号、margin、标题前缀、代码背景、列表、引用和分割线 token。"),
            typographyApiRow("usage", "dom", "DOM-only props", "-", "-", "Naive 的 href、target、真实标签渲染等浏览器语义在 Compose Desktop 中用 onClick / tag 兼容说明替代。"),
            typographyApiRow("usage", "methods", "Methods", "-", "-", "Typography 没有 controller 或命令式方法；交互集中在 NativeA.onClick。"),
        ),
    )
}

@Composable
private fun TypographyHeaderDemo() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(
                    color = Color.Gray.copy(alpha = 0.18f),
                    size = Size(24.dp.toPx(), size.height),
                )
            }
            .padding(start = 24.dp),
    ) {
        Column {
            NativeH1 {
                NativeText("sin(x)", type = NativeTypographyType.Primary)
            }
            NativeH1(prefix = NativeTypographyHeadingPrefix.Bar) {
                NativeText("sin(x)", type = NativeTypographyType.Primary)
            }
            NativeH1(prefix = NativeTypographyHeadingPrefix.Bar, alignText = true) {
                NativeText("sin(x)", type = NativeTypographyType.Primary)
            }
            NativeH1(prefix = NativeTypographyHeadingPrefix.Bar, alignText = true, type = NativeTypographyType.Success) {
                NativeText("sin(x)", type = NativeTypographyType.Success)
            }
            NativeH1(prefix = NativeTypographyHeadingPrefix.Bar, alignText = true, type = NativeTypographyType.Info) {
                NativeText("sin(x)", type = NativeTypographyType.Info)
            }
            NativeH1(prefix = NativeTypographyHeadingPrefix.Bar, alignText = true, type = NativeTypographyType.Warning) {
                NativeText("sin(x)", type = NativeTypographyType.Warning)
            }
            NativeH1(prefix = NativeTypographyHeadingPrefix.Bar, alignText = true, type = NativeTypographyType.Error) {
                NativeText("sin(x)", type = NativeTypographyType.Error)
            }
            NativeH2("cos(x)")
            NativeH2("cos(x)", prefix = NativeTypographyHeadingPrefix.Bar)
            NativeH2("cos(x)", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
            NativeH3("-sin(x)")
            NativeH3("-sin(x)", prefix = NativeTypographyHeadingPrefix.Bar)
            NativeH3("-sin(x)", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
            NativeH4("-cos(x)")
            NativeH4("-cos(x)", prefix = NativeTypographyHeadingPrefix.Bar)
            NativeH4("-cos(x)", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
            NativeH5("sin(x)")
            NativeH5("sin(x)", prefix = NativeTypographyHeadingPrefix.Bar)
            NativeH5("sin(x)", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
            NativeH6("循环啊！")
            NativeH6("循环啊！", prefix = NativeTypographyHeadingPrefix.Bar)
            NativeH6("循环啊！", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
        }
    }
}

@Composable
private fun TypographyTagsDemo() {
    val paragraph = typographyMessage(
        key = "demo.typography.samples.wind",
        fallback = "《且听风吟》是日本作家村上春树的第一本小说。它首次出现在 1979 年 6 月的《群像》（日本最有影响力的文学杂志之一），并于次月出版成书。这部小说被日本导演 Kazuki Omori 改编成电影，并于 1981 年由艺术剧院协会发行。1987 年被阿尔弗雷德伯恩鲍姆译成英文。",
    )
    Column {
        NativeA(typographyMessage("demo.typography.samples.windTitle", "且听风吟"))
        for (level in 1..6) {
            NativeH(level = level) { Text(typographyMessage("demo.typography.samples.h$level", "h$level 标签")) }
            NativeP(paragraph)
        }
        NativeUl {
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
        }
        NativeHr()
        NativeOl {
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
        }
        NativeUl(alignText = true) {
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
        }
        NativeHr()
        NativeOl(alignText = true) {
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
            NativeLi(typographyMessage("demo.typography.samples.li", "li 标签"))
        }
        NativeBlockquote(paragraph)
        NativeBlockquote(paragraph, alignText = true)
    }
}

@Composable
private fun TypographyTextDemo() {
    NativeSpace(vertical = true, verticalSize = 8.dp) {
        NativeSpace(horizontalSize = 8.dp, verticalSize = 8.dp) {
            NativeText("Info", type = NativeTypographyType.Info)
            NativeText("Success", type = NativeTypographyType.Success)
            NativeText("Warning", type = NativeTypographyType.Warning)
            NativeText("Error", type = NativeTypographyType.Error)
        }
        NativeSpace(horizontalSize = 8.dp, verticalSize = 8.dp) {
            NativeText("Strong", strong = true)
            NativeText("Italic", italic = true)
            NativeText("Underline", underline = true)
            NativeText("Delete", delete = true)
            NativeText("Code", code = true)
            NativeText("Code", code = true, delete = true)
        }
        NativeSpace(horizontalSize = 8.dp, verticalSize = 8.dp) {
            NativeText("Primary Depth", depth = NativeTypographyDepth.One)
            NativeText("Secondary Depth", depth = NativeTypographyDepth.Two)
            NativeText("Tertiary Depth", depth = NativeTypographyDepth.Three)
            NativeText(typographyMessage("demo.typography.samples.asDiv", "作为 Div"), tag = "div")
        }
    }
}

@Composable
private fun TypographyRouterLinkDemo(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
) {
    val message = typographyMessage("demo.typography.samples.goHomeMessage", "模拟跳转到主页")
    NativeA(
        text = typographyMessage("demo.typography.samples.goHome", "回到主页"),
        onClick = {
            onPushMessage?.invoke(
                NativeMessageItem(
                    type = NativeMessageType.Info,
                    content = message,
                ),
            )
        },
    )
}

private fun typographyCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = typographyDemoTitleKey(id),
    descriptionKey = typographyDemoDescriptionKey(id),
    content = content,
)

private fun typographyHeaderCode(): String = """
// alignText 会让文字列和无前缀标题保持对齐。
NativeH1 {
    NativeText("sin(x)", type = NativeTypographyType.Primary)
}
NativeH1(prefix = NativeTypographyHeadingPrefix.Bar) {
    NativeText("sin(x)", type = NativeTypographyType.Primary)
}
NativeH1(prefix = NativeTypographyHeadingPrefix.Bar, alignText = true) {
    NativeText("sin(x)", type = NativeTypographyType.Primary)
}
NativeH2("cos(x)", prefix = NativeTypographyHeadingPrefix.Bar)
NativeH3("-sin(x)", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
NativeH6("循环啊！", prefix = NativeTypographyHeadingPrefix.Bar, alignText = true)
""".trimIndent()

private fun typographyTagsCode(): String = """
val paragraph = "《且听风吟》是日本作家村上春树的第一本小说。"

NativeA("且听风吟", onClick = { /* 打开链接或执行路由跳转 */ })
NativeH1("h1 标签")
NativeP(paragraph)
NativeUl {
    NativeLi("li 标签")
    NativeLi("li 标签")
}
NativeHr()
NativeOl(start = 1) {
    NativeLi("li 标签")
    NativeLi("li 标签")
}
NativeOl(alignText = true) {
    NativeLi("li 标签")
    NativeLi("li 标签")
}
NativeBlockquote(paragraph, alignText = true)
""".trimIndent()

private fun typographyTextCode(): String = """
NativeText("Info", type = NativeTypographyType.Info)
NativeText("Success", type = NativeTypographyType.Success)
NativeText("Warning", type = NativeTypographyType.Warning)
NativeText("Error", type = NativeTypographyType.Error)

NativeText("Strong", strong = true)
NativeText("Italic", italic = true)
NativeText("Underline", underline = true)
NativeText("Delete", delete = true)
NativeText("Code", code = true)
NativeText("Code", code = true, delete = true)

NativeText("Primary Depth", depth = NativeTypographyDepth.One)
NativeText("Secondary Depth", depth = NativeTypographyDepth.Two)
NativeText("Tertiary Depth", depth = NativeTypographyDepth.Three)

// tag 在 Compose 中只是兼容语义，不会渲染真实 DOM 元素。
NativeText("作为 Div", tag = "div")
""".trimIndent()

private fun typographyRouterLinkCode(): String = """
NativeA(
    text = "回到主页",
    onClick = {
        // 在这里接入应用路由、打开链接或消息 API。
        navigate("/")
    },
)
""".trimIndent()
