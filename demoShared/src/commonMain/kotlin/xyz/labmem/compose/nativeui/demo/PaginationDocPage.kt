package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun paginationDemoTitleKey(id: String): String = "demo.pages.pagination.demos.$id.title"

private fun paginationDemoDescriptionKey(id: String): String = "demo.pages.pagination.demos.$id.description"

private fun paginationApiSectionKey(id: String): String = "demo.pages.pagination.apiSections.$id"

@Composable
private fun paginationMessage(
    key: String,
    fallback: String,
): String = NativeThemeDefaults.locale.demoMessage(
    key = "demo.pages.pagination.$key",
    fallback = fallback,
)

private fun paginationApiRow(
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
    descriptionKey = "demo.pages.pagination.api.$section.$key",
)

@Composable
fun PaginationPageAdvanced() {
    DocPageHeader(
        title = "分页 Pagination",
        subtitle = "长数据之友。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                paginationCard("basic", "基础用法", "受控 page 配合 pageCount 渲染分页。", paginationBasicCode()) {
                    PaginationBasicDemo()
                },
                paginationCard("simple", "简单分页", "simple=true 时只显示前后按钮、页码输入和总页数。", paginationSimpleCode()) {
                    PaginationSimpleDemo()
                },
                paginationCard("slot", "页面槽位", "pageSlot 控制页码显示数量，减少长度变化导致的误点击。", paginationSlotCode()) {
                    PaginationSlotDemo()
                },
                paginationCard("quickJumper", "快速跳跃", "showQuickJumper 显示快速跳转输入；按 Enter 或提交变更后跳转。", paginationQuickJumperCode()) {
                    PaginationQuickJumperDemo()
                },
                paginationCard("size", "尺寸", "small、medium、large 控制分页按钮、输入和选择器尺寸。", paginationSizeCode()) {
                    PaginationSizeDemo()
                },
                paginationCard("sizePicker", "每页条数", "showSizePicker 配合 pageSizes 调整 pageSize。", paginationSizePickerCode()) {
                    PaginationSizePickerDemo()
                },
                paginationCard("disabled", "禁用", "disabled 会禁用页码、输入与 page size 选择。", paginationDisabledCode()) {
                    PaginationDisabledDemo()
                },
                paginationCard("itemCount", "使用元素个数控制分页", "itemCount 优先于 pageCount，根据 pageSize 计算总页数。", paginationItemCountCode()) {
                    PaginationItemCountDemo()
                },
                paginationCard("prev", "自定义上一步和下一步", "prev 和 next slot 可替换默认箭头内容。", paginationPrevCode()) {
                    PaginationPrevDemo()
                },
                paginationCard("prefix", "前后缀", "prefix 和 suffix 接收 PaginationInfo，可显示总数与当前范围。", paginationPrefixCode()) {
                    PaginationPrefixDemo()
                },
                paginationCard("pageSizeOption", "自定义 PageSizes 选项", "pageSizes 可传 label/value 形式的选项。", paginationPageSizeOptionCode()) {
                    PaginationPageSizeOptionDemo()
                },
                paginationCard("displayOrder", "展示顺序", "displayOrder 可调整 pages、size-picker、quick-jumper 的排列顺序。", paginationDisplayOrderCode()) {
                    PaginationDisplayOrderDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Pagination Props",
        titleKey = paginationApiSectionKey("props"),
        rows = listOf(
            paginationApiRow("props", "page", "page", "Int?", "null", "受控模式下的当前页。"),
            paginationApiRow("props", "defaultPage", "defaultPage", "Int", "1", "非受控模式下的初始页。"),
            paginationApiRow("props", "pageCount", "pageCount", "Int?", "null", "总页数；未设置 itemCount 时生效。"),
            paginationApiRow("props", "defaultPageCount", "defaultPageCount", "Int", "1", "未传 pageCount/itemCount 时的默认总页数。"),
            paginationApiRow("props", "itemCount", "itemCount", "Int?", "null", "总条数；优先于 pageCount，用于计算 pageCount 与 PaginationInfo。"),
            paginationApiRow("props", "pageSize", "pageSize", "Int?", "null", "受控模式下的分页大小。"),
            paginationApiRow("props", "defaultPageSize", "defaultPageSize", "Int?", "null", "非受控模式下的分页大小；未设置时使用 pageSizes 第一项或 10。"),
            paginationApiRow("props", "showSizePicker", "showSizePicker", "Boolean", "false", "是否显示分页大小选择器。"),
            paginationApiRow("props", "pageSizes", "pageSizes", "List<NativePaginationSizeOption>", "[10]", "每页条数选项，支持自定义 label。"),
            paginationApiRow("props", "showQuickJumper", "showQuickJumper", "Boolean", "false", "是否显示快速跳转输入。"),
            paginationApiRow("props", "simple", "simple", "Boolean", "false", "是否显示为简单分页。"),
            paginationApiRow("props", "size", "size", "NativeSize", "Medium", "分页按钮尺寸；Tiny 作为 NativeUI 尺寸兼容。"),
            paginationApiRow("props", "disabled", "disabled", "Boolean", "false", "是否禁用。"),
            paginationApiRow("props", "pageSlot", "pageSlot", "Int", "9", "页码显示个数，算法对齐 Naive createPageItemsInfo。"),
            paginationApiRow("props", "responsive", "responsive", "NativeResponsiveMode", "Auto", "自适应模式；Auto 下中窄宽会隐藏 size picker / quick jumper，compact 宽度进入 simple。"),
            paginationApiRow("props", "displayOrder", "displayOrder", "List<NativePaginationDisplaySection>", "[Pages, SizePicker, QuickJumper]", "不同部分的展示顺序。"),
            paginationApiRow("props", "showQuickJumpDropdown", "showQuickJumpDropdown", "Boolean", "true", "是否在页码省略项 hover 时显示可跳转页下拉菜单。"),
            paginationApiRow("props", "itemSpacing", "itemSpacing", "Dp?", "null", "分页前缀、页码、size picker、quick jumper 与后缀之间的间距；null 使用主题 token。"),
            paginationApiRow("props", "style", "style", "NativePaginationStyle", "NativePaginationStyle()", "按 root、prefix、item、sizePicker、quickJumper、suffix 公开 part 和页码状态解析局部 Modifier。"),
            paginationApiRow("props", "interactions", "interactions", "NativePaginationInteractions", "NativePaginationInteractions()", "按分页 item type/page 解析语义交互；页码与 pageSize 更新先执行。"),
        ),
        eventRows = listOf(
            paginationApiRow("props", "onUpdatePage", "onUpdatePage", "(Int) -> Unit", "null", "当前页变化时触发。"),
            paginationApiRow("props", "onUpdatePageSize", "onUpdatePageSize", "(Int) -> Unit", "null", "分页大小变化时触发。"),
        ),
    )

    DocApiSection(
        title = "Slots / Types / Differences",
        titleKey = paginationApiSectionKey("usage"),
        rows = listOf(
            paginationApiRow("usage", "prefix", "prefix", "@Composable (NativePaginationInfo) -> Unit", "null", "分页前缀 slot。"),
            paginationApiRow("usage", "suffix", "suffix", "@Composable (NativePaginationInfo) -> Unit", "null", "分页后缀 slot。"),
            paginationApiRow("usage", "prev", "prev", "@Composable (NativePaginationInfo) -> Unit", "null", "上一页按钮内容 slot。"),
            paginationApiRow("usage", "next", "next", "@Composable (NativePaginationInfo) -> Unit", "null", "下一页按钮内容 slot。"),
            paginationApiRow("usage", "goto", "goto", "@Composable () -> Unit", "null", "快速跳转输入前的文本 slot。"),
            paginationApiRow("usage", "label", "label", "@Composable (NativePaginationLabelInfo) -> Unit", "null", "页码、快进、快退项内容 slot。"),
            paginationApiRow("usage", "info", "NativePaginationInfo", "page/pageSize/pageCount/startIndex/endIndex/itemCount", "-", "prefix、suffix、prev、next 的 slot scope。"),
            paginationApiRow("usage", "sizeOption", "NativePaginationSizeOption", "label/value/disabled", "-", "pageSizes 选项类型。"),
            paginationApiRow("usage", "theme", "NativeComponentThemeOverrides.pagination", "((NativePaginationTokens) -> NativePaginationTokens)?", "null", "可覆盖文字、边框、活动态、尺寸、输入宽度和每页条数选择宽度等 token。"),
            paginationApiRow("usage", "differences", "Compose differences", "-", "-", "Naive 的 selectProps、scrollbarProps 和 to 是浏览器/浮层扩展 props；Compose 侧复用既有 Select/Input/Popup 底座表达。"),
        ),
    )
}

private fun paginationCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = paginationDemoTitleKey(id),
    descriptionKey = paginationDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun PaginationBasicDemo() {
    var page by remember { mutableIntStateOf(2) }
    NativePagination(page = page, pageCount = 100, onUpdatePage = { page = it })
}

@Composable
private fun PaginationSimpleDemo() {
    var page by remember { mutableIntStateOf(2) }
    NativePagination(page = page, pageCount = 100, simple = true, onUpdatePage = { page = it })
}

@Composable
private fun PaginationSlotDemo() {
    var page by remember { mutableIntStateOf(2) }
    NativeSpace(vertical = true) {
        NativePagination(page = page, pageCount = 100, onUpdatePage = { page = it })
        NativePagination(page = page, pageCount = 100, pageSlot = 8, onUpdatePage = { page = it })
        NativePagination(page = page, pageCount = 100, pageSlot = 7, onUpdatePage = { page = it })
    }
}

@Composable
private fun PaginationQuickJumperDemo() {
    var page by remember { mutableIntStateOf(2) }
    NativeSpace(vertical = true) {
        NativePagination(
            page = page,
            pageCount = 100,
            showQuickJumper = true,
            onUpdatePage = { page = it },
            goto = { Text(paginationMessage("samples.answer", "请回答")) },
        )
        NativePagination(
            page = page,
            pageCount = 100,
            showQuickJumper = true,
            onUpdatePage = { page = it },
            goto = { Text(paginationMessage("samples.answer", "请回答")) },
        )
    }
}

@Composable
private fun PaginationSizeDemo() {
    var page by remember { mutableIntStateOf(2) }
    var pageSize by remember { mutableIntStateOf(10) }
    NativeSpace(vertical = true) {
        listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { size ->
            NativePagination(
                page = page,
                pageCount = 100,
                pageSize = pageSize,
                pageSizes = nativePaginationSizeOptions(10, 20, 30, 40),
                size = size,
                showQuickJumper = true,
                showSizePicker = true,
                onUpdatePage = { page = it },
                onUpdatePageSize = { pageSize = it },
            )
        }
    }
}

@Composable
private fun PaginationSizePickerDemo() {
    var page by remember { mutableIntStateOf(2) }
    var pageSize by remember { mutableIntStateOf(20) }
    NativePagination(
        page = page,
        pageSize = pageSize,
        pageCount = 100,
        showSizePicker = true,
        pageSizes = nativePaginationSizeOptions(10, 20, 30, 40),
        onUpdatePage = { page = it },
        onUpdatePageSize = { pageSize = it },
    )
}

@Composable
private fun PaginationDisabledDemo() {
    var page by remember { mutableIntStateOf(2) }
    var pageSize by remember { mutableIntStateOf(20) }
    var disabled by remember { mutableStateOf(true) }
    NativeSpace(vertical = true) {
        NativePagination(
            page = page,
            pageSize = pageSize,
            pageCount = 100,
            showSizePicker = true,
            pageSizes = nativePaginationSizeOptions(10, 20, 30, 40),
            showQuickJumper = true,
            disabled = disabled,
            onUpdatePage = { page = it },
            onUpdatePageSize = { pageSize = it },
        )
        NativeSwitch(value = disabled, onValueChange = { disabled = it == true })
    }
}

@Composable
private fun PaginationItemCountDemo() {
    var pageSize by remember { mutableIntStateOf(10) }
    NativePagination(
        itemCount = 201,
        pageSize = pageSize,
        pageSizes = nativePaginationSizeOptions(10, 20, 30, 40),
        showSizePicker = true,
        onUpdatePageSize = { pageSize = it },
    )
}

@Composable
private fun PaginationPrevDemo() {
    NativePagination(
        pageCount = 101,
        prev = { Text(paginationMessage("samples.prev", "往回走")) },
        next = { Text(paginationMessage("samples.next", "继续走")) },
    )
}

@Composable
private fun PaginationPrefixDemo() {
    NativePagination(
        itemCount = 101,
        prefix = { info ->
            Text(
                NativeThemeDefaults.locale.demoMessage(
                    key = "demo.pages.pagination.samples.prefix",
                    fallback = "从第 {startIndex} 项开始, 共 {itemCount} 项",
                    args = mapOf("startIndex" to info.startIndex + 1, "itemCount" to info.itemCount),
                ),
            )
        },
        suffix = { info ->
            Text(
                NativeThemeDefaults.locale.demoMessage(
                    key = "demo.pages.pagination.samples.suffix",
                    fallback = "从第 {endIndex} 项结束",
                    args = mapOf("endIndex" to info.endIndex + 1),
                ),
            )
        },
    )
}

@Composable
private fun PaginationPageSizeOptionDemo() {
    var page by remember { mutableIntStateOf(2) }
    var pageSize by remember { mutableIntStateOf(20) }
    val suffix = paginationMessage("samples.perPage", "每页")
    NativePagination(
        page = page,
        pageSize = pageSize,
        pageCount = 100,
        showSizePicker = true,
        pageSizes = listOf(10, 20, 30, 40).map { NativePaginationSizeOption(label = "$it $suffix", value = it) },
        onUpdatePage = { page = it },
        onUpdatePageSize = { pageSize = it },
    )
}

@Composable
private fun PaginationDisplayOrderDemo() {
    NativePagination(
        pageCount = 100,
        showQuickJumper = true,
        showSizePicker = true,
        displayOrder = listOf(
            NativePaginationDisplaySection.QuickJumper,
            NativePaginationDisplaySection.Pages,
            NativePaginationDisplaySection.SizePicker,
        ),
    )
}

@Suppress("unused")
@Composable
private fun PaginationLabelDemo() {
    NativePagination(
        pageCount = 12,
        label = { info ->
            Text(
                when (info.type) {
                    NativePaginationItemType.Page -> info.page?.toString().orEmpty()
                    NativePaginationItemType.FastBackward -> "<<"
                    NativePaginationItemType.FastForward -> ">>"
                    NativePaginationItemType.Previous -> "<"
                    NativePaginationItemType.Next -> ">"
                },
            )
        },
    )
}

private fun paginationBasicCode(): String = """
    var page by remember { mutableIntStateOf(2) }
    NativePagination(page = page, pageCount = 100, onUpdatePage = { page = it })
""".trimIndent()

private fun paginationSimpleCode(): String = """
    var page by remember { mutableIntStateOf(2) }
    NativePagination(page = page, pageCount = 100, simple = true, onUpdatePage = { page = it })
""".trimIndent()

private fun paginationSlotCode(): String = """
    NativeSpace(vertical = true) {
        NativePagination(page = page, pageCount = 100)
        NativePagination(page = page, pageCount = 100, pageSlot = 8)
        NativePagination(page = page, pageCount = 100, pageSlot = 7)
    }
""".trimIndent()

private fun paginationQuickJumperCode(): String = """
    NativePagination(
        page = page,
        pageCount = 100,
        showQuickJumper = true,
        goto = { Text("请回答") },
        onUpdatePage = { page = it }
    )
""".trimIndent()

private fun paginationSizeCode(): String = """
    NativeSpace(vertical = true) {
        NativePagination(page = page, pageCount = 100, size = NativeSize.Small, showQuickJumper = true, showSizePicker = true)
        NativePagination(page = page, pageCount = 100, size = NativeSize.Medium, showQuickJumper = true, showSizePicker = true)
        NativePagination(page = page, pageCount = 100, size = NativeSize.Large, showQuickJumper = true, showSizePicker = true)
    }
""".trimIndent()

private fun paginationSizePickerCode(): String = """
    NativePagination(
        page = page,
        pageSize = pageSize,
        pageCount = 100,
        showSizePicker = true,
        pageSizes = nativePaginationSizeOptions(10, 20, 30, 40)
    )
""".trimIndent()

private fun paginationDisabledCode(): String = """
    NativePagination(
        page = page,
        pageSize = pageSize,
        pageCount = 100,
        showSizePicker = true,
        showQuickJumper = true,
        disabled = disabled
    )
    NativeSwitch(value = disabled, onValueChange = { disabled = it })
""".trimIndent()

private fun paginationItemCountCode(): String = """
    NativePagination(
        itemCount = 201,
        pageSizes = nativePaginationSizeOptions(10, 20, 30, 40),
        showSizePicker = true
    )
""".trimIndent()

private fun paginationPrevCode(): String = """
    NativePagination(
        pageCount = 101,
        prev = { Text("往回走") },
        next = { Text("继续走") }
    )
""".trimIndent()

private fun paginationPrefixCode(): String = """
    NativePagination(
        itemCount = 101,
        prefix = { info -> Text("从第 ${'$'}{info.startIndex} 项开始, 共 ${'$'}{info.itemCount} 项") },
        suffix = { info -> Text("从第 ${'$'}{info.endIndex} 项结束") }
    )
""".trimIndent()

private fun paginationPageSizeOptionCode(): String = """
    val pageSizes = listOf(10, 20, 30, 40).map {
        NativePaginationSizeOption(label = "${'$'}it 每页", value = it)
    }
    NativePagination(page = page, pageSize = pageSize, pageCount = 100, showSizePicker = true, pageSizes = pageSizes)
""".trimIndent()

private fun paginationDisplayOrderCode(): String = """
    NativePagination(
        pageCount = 100,
        showQuickJumper = true,
        showSizePicker = true,
        displayOrder = listOf(
            NativePaginationDisplaySection.QuickJumper,
            NativePaginationDisplaySection.Pages,
            NativePaginationDisplaySection.SizePicker
        )
    )
""".trimIndent()
