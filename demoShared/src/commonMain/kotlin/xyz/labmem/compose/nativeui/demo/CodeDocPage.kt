package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeAlert
import xyz.labmem.compose.nativeui.components.NativeAlertType
import xyz.labmem.compose.nativeui.components.NativeCode
import xyz.labmem.compose.nativeui.components.NativeCodeHighlighter
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
@ReadOnlyComposable
private fun codeMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun codeDemoTitleKey(id: String): String = "demo.code.demos.$id.title"
private fun codeDemoDescriptionKey(id: String): String = "demo.code.demos.$id.description"
private fun codeApiSectionKey(id: String): String = "demo.code.apiSections.$id"

private fun codeApiRow(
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
    descriptionKey = "demo.code.api.$section.$key",
)

@Composable
fun CodePageAdvanced() {
    DocPageHeader(
        title = "代码 Code",
        subtitle = "先把字放出来，再谈高亮。",
    )

    DocSection(title = "预备条件") {
        NativeAlert(
            modifier = Modifier.fillMaxWidth(),
            title = "注意",
            type = NativeAlertType.Warning,
            bordered = false,
            text = codeMessage(
                "demo.code.precondition",
                "Naive UI 不内置 highlight.js；Compose 侧不接收 JS 的 highlight.js 对象，而是使用 NativeCodeHighlighter。默认轻量高亮覆盖常见示例语言，项目可用 highlighter 或 NativeConfig.codeHighlighter 替换。",
            ),
        )
    }

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                codeCard("basic", "基础用法", "JavaScript、Python、C++ 的例子。", codeBasic()) {
                    CodeBasicDemo()
                },
                codeCard("inline", "行内", "小段代码可以作为行内片段展示。", codeInline()) {
                    CodeInlineDemo()
                },
                codeCard("softwrap", "自动换行", "超长代码在 wordWrap 模式下可以自动换行。", codeSoftWrap()) {
                    CodeSoftWrapDemo()
                },
                codeCard("lineNumbers", "行号", "显示行号时，便于比对片段内容。", codeLineNumbers()) {
                    CodeLineNumbersDemo()
                },
                codeCard("languages", "主流语言", "默认轻量高亮覆盖常见桌面与 Web 项目语言。", codeLanguages()) {
                    CodeLanguagesDemo()
                },
                codeCard("highlighter", "自定义高亮", "高亮器可以由 highlighter 或 NativeConfig.codeHighlighter 提供。", codeHighlighterCode()) {
                    CodeHighlighterDemo()
                },
                codeCard("decodeAndRaw", "URI 与纯文本", "展示 uri / trim / internalNoHighlight 的差异。", codeDecodeAndRawCode()) {
                    CodeDecodeAndRawDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Code Props",
        titleKey = codeApiSectionKey("props"),
        rows = listOf(
            codeApiRow("props", "code", "code", "String", "''", "传入的 code 字符串。"),
            codeApiRow("props", "language", "language", "String?", "null", "Code 传给高亮器的语言标识。"),
            codeApiRow("props", "trim", "trim", "Boolean", "true", "是否对高亮输入 trim。"),
            codeApiRow("props", "highlighter", "highlighter", "NativeCodeHighlighter?", "null", "局部高亮器；优先级高于全局配置。"),
            codeApiRow("props", "hljs", "hljs", "NativeCodeHighlighter?", "null", "Naive 风格兼容别名；Compose 侧建议使用 highlighter。"),
            codeApiRow("props", "uri", "uri", "Boolean", "false", "是否把 code 当作 URI 解码。"),
            codeApiRow("props", "inline", "inline", "Boolean", "false", "是否作为行内代码展示。"),
            codeApiRow("props", "wordWrap", "wordWrap", "Boolean", "false", "代码过长时是否自动换行。"),
            codeApiRow("props", "showLineNumbers", "showLineNumbers", "Boolean", "false", "是否显示行号；inline 或 wordWrap 时不生效。"),
            codeApiRow("props", "internalFontSize", "internalFontSize", "Int?", "null", "内部字体大小；主要给 n-log 之类的场景复用。"),
            codeApiRow("props", "internalNoHighlight", "internalNoHighlight", "Boolean", "false", "仅挂载样式，不做高亮。"),
        ) + customizationApiRows("partStyle", "NativeCodeStyle", "NativeCodeInteractions"),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = codeApiSectionKey("usage"),
        rows = listOf(
            codeApiRow("usage", "highlighter", "NativeConfig.codeHighlighter", "NativeCodeHighlighter?", "null", "通过 NativeConfigProvider 提供全局高亮器。"),
            codeApiRow("usage", "theme", "NativeComponentThemeOverrides.code", "((NativeCodeTokens) -> NativeCodeTokens)?", "null", "可覆盖文本色、行号色和语法高亮色。"),
            codeApiRow("usage", "languages", "默认高亮语言", "JS/TS/Kotlin/Java/Python/C/C++/C#/Go/Rust/Swift/Dart/PHP/Ruby/Scala/SQL/Shell/JSON/YAML/HTML/XML/CSS/Markdown", "-", "轻量默认高亮覆盖常见桌面与 Web 项目语言；未识别语言会退回通用词法，plaintext/text/txt 保持纯文本。"),
            codeApiRow("usage", "inline", "inline", "-", "-", "行内代码不显示行号，也不依赖外部滚动条。"),
            codeApiRow("usage", "wordWrap", "wordWrap", "-", "-", "换行模式下不显示行号，并使用自然宽度文本流。"),
            codeApiRow("usage", "trim", "trim", "-", "-", "只会影响高亮输入，不会篡改纯文本 fallback。"),
            codeApiRow("usage", "methods", "Methods", "-", "-", "Code 没有事件、controller 或命令式方法。"),
        ),
    )
}

private fun codeCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = codeDemoTitleKey(id),
    descriptionKey = codeDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun CodeBasicDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        NativeCode(
            code = "function sleep (ms = 1000) {\n  return new Promise(resolve => setTimeout(resolve, ms))\n}",
            language = "javascript",
        )
        NativeCode(
            code = "def say_hello():\n    print('Hello NativeUI')",
            language = "python",
        )
        NativeCode(
            code = "int main () {\n  std::cout << \"Hello Native UI\";\n  return 0;\n}",
            language = "cpp",
        )
    }
}

@Composable
private fun CodeInlineDemo() {
    NativeCode(
        code = "const answer = 42",
        language = "javascript",
        inline = true,
    )
}

@Composable
private fun CodeSoftWrapDemo() {
    NativeCode(
        code = """
            const veryLongCode = "A quite long line that should wrap instead of forcing a horizontal scroll bar in this mode.";
        """.trimIndent(),
        language = "javascript",
        wordWrap = true,
    )
}

@Composable
private fun CodeLineNumbersDemo() {
    NativeCode(
        code = "console.log('line 1')\nconsole.log('line 2')\nconsole.log('line 3')",
        language = "javascript",
        showLineNumbers = true,
    )
}

@Composable
private fun CodeLanguagesDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        NativeCode(
            code = """
                data class User(val name: String, val enabled: Boolean)

                fun greet(user: User): String = "Hello ${'$'}{user.name}"
            """.trimIndent(),
            language = "kotlin",
        )
        NativeCode(
            code = """
                #[derive(Debug)]
                struct Job {
                    id: u64,
                    active: bool,
                }
            """.trimIndent(),
            language = "rust",
        )
        NativeCode(
            code = """
                SELECT id, name
                FROM users
                WHERE active = true
                ORDER BY created_at DESC;
            """.trimIndent(),
            language = "sql",
        )
        NativeCode(
            code = """
                {
                  "name": "NativeUI",
                  "languages": ["kotlin", "rust", "sql"],
                  "enabled": true
                }
            """.trimIndent(),
            language = "json",
        )
    }
}

@Composable
private fun CodeHighlighterDemo() {
    val highlighter = remember {
        NativeCodeHighlighter { code, language, colors ->
            buildAnnotatedString {
                append(code)
                if (language == "json") {
                    addStyle(SpanStyle(color = Color(0xFFD03050), fontWeight = FontWeight.Bold), 0, minOf(5, code.length))
                }
            }
        }
    }
    NativeCode(
        code = """{"name":"NativeUI","version":1}""",
        language = "json",
        highlighter = highlighter,
    )
}

@Composable
private fun CodeDecodeAndRawDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        NativeCode(
            code = "function%20greet()%20%7B%0A%20%20return%20'hello'%0A%7D",
            language = "javascript",
            uri = true,
        )
        NativeCode(
            code = "    console.log('trim only affects highlight input')",
            language = "javascript",
            trim = true,
        )
        NativeCode(
            code = "console.log('styles only, no highlight')",
            language = "javascript",
            internalNoHighlight = true,
        )
    }
}

private fun codeBasic(): String = """
    NativeCode(code = "function sleep (ms = 1000) {\n  return new Promise(resolve => setTimeout(resolve, ms))\n}", language = "javascript")
    NativeCode(code = "def say_hello():\n    print('Hello NativeUI')", language = "python")
    NativeCode(code = "int main () {\n  std::cout << \"Hello Native UI\";\n  return 0;\n}", language = "cpp")
""".trimIndent()

private fun codeInline(): String = """
    NativeCode(code = "const answer = 42", language = "javascript", inline = true)
""".trimIndent()

private fun codeSoftWrap(): String = """
    NativeCode(
        code = "const veryLongCode = \"A quite long line that should wrap instead of forcing a horizontal scroll bar in this mode.\";",
        language = "javascript",
        wordWrap = true,
    )
""".trimIndent()

private fun codeLineNumbers(): String = """
    NativeCode(
        code = "console.log('line 1')\nconsole.log('line 2')\nconsole.log('line 3')",
        language = "javascript",
        showLineNumbers = true,
    )
""".trimIndent()

private fun codeLanguages(): String = """
    NativeCode(code = "data class User(val name: String, val enabled: Boolean)\nfun greet(user: User): String = \"Hello ${'$'}{user.name}\"", language = "kotlin")
    NativeCode(code = "#[derive(Debug)]\nstruct Job {\n  id: u64,\n  active: bool,\n}", language = "rust")
    NativeCode(code = "SELECT id, name\nFROM users\nWHERE active = true\nORDER BY created_at DESC;", language = "sql")
    NativeCode(code = "{\"name\":\"NativeUI\",\"languages\":[\"kotlin\",\"rust\",\"sql\"],\"enabled\":true}", language = "json")
""".trimIndent()

private fun codeHighlighterCode(): String = """
    NativeCode(
        code = "{\"name\":\"NativeUI\",\"version\":1}",
        language = "json",
        highlighter = NativeCodeHighlighter { code, language, colors ->
            buildAnnotatedString {
                append(code)
                if (language == "json") {
                    addStyle(SpanStyle(color = NativeThemeDefaults.palette.error, fontWeight = FontWeight.Bold), 0, 5)
                }
            }
        },
    )
""".trimIndent()

private fun codeDecodeAndRawCode(): String = """
    NativeCode(code = "function%20greet()%20%7B%0A%20%20return%20'hello'%0A%7D", language = "javascript", uri = true)
    NativeCode(code = "    console.log('trim only affects highlight input')", language = "javascript", trim = true)
    NativeCode(code = "console.log('styles only, no highlight')", language = "javascript", internalNoHighlight = true)
""".trimIndent()
