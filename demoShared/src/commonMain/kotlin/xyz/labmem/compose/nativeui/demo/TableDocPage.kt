package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeTable
import xyz.labmem.compose.nativeui.components.NativeTableAlign
import xyz.labmem.compose.nativeui.core.NativeSize

private fun tableDemoTitleKey(id: String): String = "demo.pages.table.demos.$id.title"

private fun tableDemoDescriptionKey(id: String): String = "demo.pages.table.demos.$id.description"

private fun tableApiSectionKey(id: String): String = "demo.pages.table.apiSections.$id"

private fun tableApiRow(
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
    descriptionKey = "demo.pages.table.api.$section.$key",
)

@Composable
fun TablePageAdvanced() {
    DocPageHeader(
        title = "表格 Table",
        subtitle = "如果你只想画点简单的表格，用它。需要渲染数据请看 Data Table。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                tableCard("basic", "基础用法", "无外边框、显示列分割线的基础表格。", tableBasicCode()) {
                    TableBasicDemo()
                },
                tableCard("bordered", "边框", "默认显示外边框，适合完整表格区域。", tableBorderedCode()) {
                    TableBorderedDemo()
                },
                tableCard("size", "尺寸", "small、medium、large 控制单元格 padding 与字号。", tableSizeCode()) {
                    TableSizeDemo()
                },
                tableCard("singleColumn", "单列", "singleColumn=true 时隐藏数据行之间的横线。", tableSingleColumnCode()) {
                    TableSingleColumnDemo()
                },
                tableCard("singleLine", "单行", "singleLine=true 时隐藏列之间的竖线。", tableSingleLineCode()) {
                    TableSingleLineDemo()
                },
                tableCard("striped", "斑马纹", "striped=true 时偶数数据行使用条纹背景。", tableStripedCode()) {
                    TableStripedDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Table Props",
        titleKey = tableApiSectionKey("props"),
        rows = listOf(
            tableApiRow("props", "headerRows", "headerRows", "List<NativeTableRow>", "[]", "表头行定义；DSL 入口中通过 thead/tr/th 声明。"),
            tableApiRow("props", "bodyRows", "bodyRows", "List<NativeTableRow>", "[]", "表体行定义；DSL 入口中通过 tbody/tr/td 声明。"),
            tableApiRow("props", "bordered", "bordered", "Boolean", "true", "是否显示外边框。"),
            tableApiRow("props", "bottomBordered", "bottomBordered", "Boolean", "true", "表格底部是否有边框；bordered=true 时最后一行底边由外边框承担。"),
            tableApiRow("props", "singleColumn", "singleColumn", "Boolean", "false", "是否隐藏数据行之间的横线。"),
            tableApiRow("props", "singleLine", "singleLine", "Boolean", "true", "是否隐藏列之间的竖线。"),
            tableApiRow("props", "size", "size", "NativeSize", "Medium", "表格尺寸；Small/Medium/Large 对齐 Naive，Tiny 作为 NativeUI 尺寸兼容。"),
            tableApiRow("props", "striped", "striped", "Boolean", "false", "是否显示斑马纹。"),
            tableApiRow("props", "style", "style", "NativeTableStyle", "NativeTableStyle()", "按 root、head、body、row、headerCell、dataCell 公开 part 和表格状态解析局部 Modifier。"),
            tableApiRow("props", "interactions", "interactions", "NativeTableInteractions", "NativeTableInteractions()", "按 rowIndex/columnIndex 为行和单元格解析语义交互。"),
            tableApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Components / Slots / Differences",
        titleKey = tableApiSectionKey("usage"),
        rows = listOf(
            tableApiRow("usage", "dsl", "NativeTable { thead { tr { th(...) } } }", "DSL", "-", "对应 Naive 的 n-table、n-thead、n-tbody、n-tr、n-th、n-td 心智模型。"),
            tableApiRow("usage", "cell", "NativeTableCell", "text/content/align/width", "-", "单元格可传字符串，也可传 content slot；align 支持 Left、Center、Right；未显式 width 的列按内容固有宽度参与自动布局，普通文本可选中并使用等宽数字特性。"),
            tableApiRow("usage", "simple", "NativeSimpleTable", "header + rows", "-", "数据驱动便利用法，适合纯文本或少量自定义内容。"),
            tableApiRow("usage", "theme", "NativeComponentThemeOverrides.table", "((NativeTableTokens) -> NativeTableTokens)?", "null", "可覆盖边框、表头、表体、斑马纹、字体和 padding token。"),
            tableApiRow("usage", "methods", "Methods", "-", "-", "Table 没有命令式方法；复杂数据交互请使用 Data Table。"),
            tableApiRow("usage", "dom", "DOM props", "-", "-", "Naive 的 class/style、HTML table section 组件实例粒度不作为 Compose DOM API 暴露；使用 DSL、modifier 与主题 token 表达。"),
        ),
    )
}

private fun tableCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = tableDemoTitleKey(id),
    descriptionKey = tableDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun TableSample(
    bordered: Boolean = false,
    singleLine: Boolean = false,
    singleColumn: Boolean = false,
    striped: Boolean = false,
    size: NativeSize = NativeSize.Medium,
) {
    NativeTable(
        bordered = bordered,
        singleLine = singleLine,
        singleColumn = singleColumn,
        striped = striped,
        size = size,
    ) {
        thead {
            tr {
                th("Abandon")
                th("Abnormal")
                th("Abolish")
                th("...")
                th("万事开头难")
            }
        }
        tbody {
            tr {
                td("放弃")
                td("反常的")
                td("彻底废除")
                td("...")
                td("干！我刚才背的是啥")
            }
            tr {
                td("...")
                td("...")
                td("...")
                td("...")
                td("...")
            }
        }
    }
}

@Composable
private fun TableBasicDemo() {
    TableSample()
}

@Composable
private fun TableBorderedDemo() {
    TableSample(bordered = true)
}

@Composable
private fun TableSizeDemo() {
    NativeSpace(vertical = true) {
        TableSample(size = NativeSize.Small)
        TableSample(size = NativeSize.Large)
    }
}

@Composable
private fun TableSingleColumnDemo() {
    TableSample(bordered = true, singleColumn = true)
}

@Composable
private fun TableSingleLineDemo() {
    TableSample(bordered = true, singleLine = true)
}

@Composable
private fun TableStripedDemo() {
    TableSample(striped = true)
}

@Suppress("unused")
@Composable
private fun TableCustomCellDemo() {
    NativeTable {
        thead {
            tr {
                th("Name")
                th("Score", align = NativeTableAlign.Right)
            }
        }
        tbody {
            tr {
                td { Text("NativeUI") }
                td("98", align = NativeTableAlign.Right)
            }
        }
    }
}

private fun tableBasicCode(): String = """
    NativeTable(bordered = false, singleLine = false) {
        thead {
            tr {
                th("Abandon")
                th("Abnormal")
                th("Abolish")
                th("...")
                th("万事开头难")
            }
        }
        tbody {
            tr {
                td("放弃")
                td("反常的")
                td("彻底废除")
                td("...")
                td("干！我刚才背的是啥")
            }
            tr {
                td("...")
                td("...")
                td("...")
                td("...")
                td("...")
            }
        }
    }
""".trimIndent()

private fun tableBorderedCode(): String = """
    NativeTable(singleLine = false) {
        thead { tr { th("Abandon"); th("Abnormal"); th("Abolish"); th("..."); th("万事开头难") } }
        tbody {
            tr { td("放弃"); td("反常的"); td("彻底废除"); td("..."); td("干！我刚才背的是啥") }
            tr { td("..."); td("..."); td("..."); td("..."); td("...") }
        }
    }
""".trimIndent()

private fun tableSizeCode(): String = """
    NativeSpace(vertical = true) {
        NativeTable(bordered = false, singleLine = false, size = NativeSize.Small) { /* rows */ }
        NativeTable(bordered = false, singleLine = false, size = NativeSize.Large) { /* rows */ }
    }
""".trimIndent()

private fun tableSingleColumnCode(): String = """
    NativeTable(singleColumn = true, singleLine = false) {
        // rows
    }
""".trimIndent()

private fun tableSingleLineCode(): String = """
    NativeTable(singleLine = true) {
        // rows
    }
""".trimIndent()

private fun tableStripedCode(): String = """
    NativeTable(bordered = false, singleLine = false, striped = true) {
        // rows
    }
""".trimIndent()
