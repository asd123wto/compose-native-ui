package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.*
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.*

private fun dataTableDemoTitleKey(id: String): String = "demo.pages.dataTable.demos.$id.title"

private fun dataTableDemoDescriptionKey(id: String): String = "demo.pages.dataTable.demos.$id.description"

private fun dataTableApiSectionKey(id: String): String = "demo.pages.dataTable.apiSections.$id"

@Composable
private fun dataTableMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = "demo.pages.dataTable.$key", fallback = fallback)

private fun dataTableApiRow(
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
    descriptionKey = "demo.pages.dataTable.api.$section.$key",
)

private data class DataTableSong(
    val id: Int,
    val title: String,
    val album: String,
    val year: Int,
    val duration: Int,
    val tone: String,
    val status: String,
    val description: String,
)

private data class DataTableMergeRow(
    val key: Int,
    val name: String,
    val age: Int,
    val address: String,
    val tags: List<String>,
)

private data class DataTableContextMenuState(
    val x: Int,
    val y: Int,
    val row: DataTableSong,
    val requestId: Int,
)

private val DataTableSongs = listOf(
    DataTableSong(1, "相见恨晚", "生命因你而火热", 2016, 248, "晚春", "published", "奋勇呀然后休息呀，完成你伟大的人生。"),
    DataTableSong(2, "他在时间门外", "环形公路", 2017, 276, "暑夜", "draft", "最新的打印机复制着彩色傀儡。"),
    DataTableSong(3, "泥河", "冬泳", 2018, 322, "冬泳", "published", "泥河里有我们淘不尽的夜晚。"),
    DataTableSong(4, "火车驶向云外，梦安魂于九霄", "万能青年旅店", 2010, 386, "荒野", "archived", "河北师大附中乒乓少年背向我。"),
    DataTableSong(5, "杀死那个石家庄人", "万能青年旅店", 2010, 344, "城市", "published", "如此生活三十年，直到大厦崩塌。"),
    DataTableSong(6, "秦皇岛", "万能青年旅店", 2010, 281, "海岸", "draft", "站在能分割世界的桥，还是看不清。"),
    DataTableSong(7, "山雀", "冀西南林路行", 2020, 295, "林路", "published", "雀跃枝头，山风穿过坡地。"),
    DataTableSong(8, "采石", "冀西南林路行", 2020, 358, "林路", "archived", "风化的岩层沉默地记录时间。"),
    DataTableSong(9, "郊眠寺", "冀西南林路行", 2020, 402, "夜航", "published", "夜色中寺院和城市一起后退。"),
    DataTableSong(10, "十万嬉皮", "世界", 2014, 236, "公路", "published", "把所有问题都丢进风里。"),
    DataTableSong(11, "理想三旬", "浓烟下的诗歌电台", 2015, 252, "民谣", "draft", "青春又醉倒在籍籍无名的怀。"),
    DataTableSong(12, "南山南", "孤岛", 2014, 333, "民谣", "archived", "你在南方的艳阳里，大雪纷飞。"),
)

@Composable
private fun songColumns(
    includeActions: Boolean = false,
): List<NativeDataTableColumn<DataTableSong>> {
    val publishedText = dataTableMessage("samples.published", "已发布")
    val draftText = dataTableMessage("samples.draft", "草稿")
    val archivedText = dataTableMessage("samples.archived", "归档")
    val base = listOf(
        NativeDataTableColumn<DataTableSong>(
            key = "title",
            title = "歌曲",
            minWidth = 180.dp,
            ellipsis = true,
            value = { it.title },
            sorter = compareBy { it.title },
        ),
        NativeDataTableColumn<DataTableSong>(
            key = "album",
            title = "专辑",
            minWidth = 160.dp,
            ellipsis = true,
            value = { it.album },
        ),
        NativeDataTableColumn<DataTableSong>(
            key = "year",
            title = "年份",
            width = 92.dp,
            align = NativeDataTableAlign.Right,
            value = { it.year },
            sorter = compareBy { it.year },
        ),
        NativeDataTableColumn<DataTableSong>(
            key = "duration",
            title = "时长",
            width = 96.dp,
            align = NativeDataTableAlign.Right,
            value = { "${it.duration / 60}:${(it.duration % 60).toString().padStart(2, '0')}" },
            sorter = compareBy { it.duration },
        ),
        NativeDataTableColumn<DataTableSong>(
            key = "status",
            title = "状态",
            width = 118.dp,
            value = { it.status },
            sorter = compareBy { it.status },
            filterOptions = listOf(
                NativeDataTableFilterOption(publishedText, "published"),
                NativeDataTableFilterOption(draftText, "draft"),
                NativeDataTableFilterOption(archivedText, "archived"),
            ),
            filter = { value, row -> row.status == value },
            render = {
                NativeTag(
                    type = when (row.status) {
                        "published" -> NativeTagType.Success
                        "draft" -> NativeTagType.Warning
                        else -> NativeTagType.Default
                    },
                    size = NativeSize.Small,
                    bordered = false,
                ) {
                    NativeTagText(
                        when (row.status) {
                            "published" -> publishedText
                            "draft" -> draftText
                            else -> archivedText
                        },
                    )
                }
            },
        ),
    )
    return if (!includeActions) {
        base
    } else {
        base + NativeDataTableColumn(
            key = "actions",
            title = "操作",
            width = 112.dp,
            align = NativeDataTableAlign.Center,
            render = {
                NativeButton(
                    text = dataTableMessage("samples.play", "播放"),
                    size = NativeSize.Small,
                    level = NativeButtonLevel.Tertiary,
                    type = NativeButtonType.Primary,
                    onClick = {},
                )
            },
        )
    }
}

private val DataTableMergeRows = listOf(
    DataTableMergeRow(
        key = 0,
        name = "John Brown",
        age = 32,
        address = "New York No. 1 Lake Park",
        tags = listOf("nice", "developer"),
    ),
    DataTableMergeRow(
        key = 1,
        name = "Jim Green",
        age = 42,
        address = "London No. 1 Lake Park",
        tags = listOf("wow"),
    ),
    DataTableMergeRow(
        key = 2,
        name = "Joe Black",
        age = 32,
        address = "Sidney No. 1 Lake Park",
        tags = listOf("cool", "teacher"),
    ),
)

@Composable
fun DataTablePageAdvanced(onPushMessage: (NativeMessageItem) -> Unit) {
    DocPageHeader(
        title = "数据表格 Data Table",
        subtitle = "表格不只是把内容排成行列，还要能排序、筛选、选择和分页。",
    )

    DocSection(title = "演示") {
        DocCardColumn(initial = 2, chunkSize = 1, frameDelay = 4) {
            listOf(
                dataTableCard("basic", "基础用法", "使用列定义和数据直接渲染表格。", dataTableBasicCode()) {
                    DataTableBasicDemo()
                },
                dataTableCard("empty", "空与加载", "空数据使用 Empty，loading 会在表格内容上方显示遮罩。", dataTableEmptyCode()) {
                    DataTableEmptyDemo()
                },
                dataTableCard("borderSize", "边框、尺寸与斑马纹", "对齐 Naive 的 bordered、singleLine、singleColumn、striped 和 size。", dataTableBorderSizeCode()) {
                    DataTableBorderSizeDemo()
                },
                dataTableCard("rowProps", "自定义行属性", "rowProps 在 Compose 中映射为行 Modifier、点击和右键回调。", dataTableRowPropsCode()) {
                    DataTableRowPropsDemo(onPushMessage)
                },
                dataTableCard("mergeCell", "合并单元格", "通过 titleColSpan、colSpan 和 rowSpan 控制表头与单元格合并。", dataTableMergeCellCode()) {
                    DataTableMergeCellDemo()
                },
                dataTableCard("filterSorter", "筛选与排序", "本地数据默认在组件内部完成筛选和排序；remote=true 时只发出状态。", dataTableFilterSorterCode()) {
                    DataTableFilterSorterDemo()
                },
                dataTableCard("multipleSorter", "多列排序", "sorterPriority 支持多列排序，优先级越高越先比较。", dataTableMultipleSorterCode()) {
                    DataTableMultipleSorterDemo()
                },
                dataTableCard("customSorter", "自定义排序", "customNextSortOrder 可以定制排序状态切换顺序。", dataTableCustomSorterCode()) {
                    DataTableCustomSorterDemo()
                },
                dataTableCard("controlledSorter", "受控排序", "sortOrderControlled 与 onUpdateSorter 组成受控排序，外部状态负责切换和清空。", dataTableControlledSorterCode()) {
                    DataTableControlledSorterDemo()
                },
                dataTableCard("controlledMultipleSorter", "受控多列排序", "多个受控排序列可以通过 onUpdateSorters 同步外部状态。", dataTableControlledMultipleSorterCode()) {
                    DataTableControlledMultipleSorterDemo()
                },
                dataTableCard("controller", "命令式控制", "controller 暴露 filter、sort、page 和 downloadCsv，适合工具栏控制。", dataTableControllerCode()) {
                    DataTableControllerDemo(onPushMessage)
                },
                dataTableCard("groupHeader", "表头分组", "children 列会渲染为多层表头，父级表头按叶子列宽度跨列。", dataTableGroupHeaderCode()) {
                    DataTableGroupHeaderDemo()
                },
                dataTableCard("selection", "选择", "支持多选、单选和受控 checkedRowKeys。", dataTableSelectionCode()) {
                    DataTableSelectionDemo(onPushMessage)
                },
                dataTableCard("customSelect", "自定义选择项", "选择列可以配置头部下拉菜单，快速选中当前页特定行。", dataTableCustomSelectCode()) {
                    DataTableCustomSelectDemo()
                },
                dataTableCard("expand", "展开行", "使用 expand 列渲染展开内容。", dataTableExpandCode()) {
                    DataTableExpandDemo()
                },
                dataTableCard("fixedVirtual", "固定头、固定列与大量数据", "maxHeight 固定表头，scrollX 与 fixed 列配合横向滚动；virtualScroll 处理大量行。", dataTableFixedVirtualCode()) {
                    DataTableFixedVirtualDemo()
                },
                dataTableCard("columnDraggable", "列宽拖拽", "resizable 列可以在表头拖动，minWidth 和 maxWidth 会限制宽度。", dataTableColumnDraggableCode()) {
                    DataTableColumnDraggableDemo()
                },
                dataTableCard("pagination", "分页", "Data Table 的分页条复用 NativePagination，分页状态仍通过 NativeDataTablePagination 配置。", dataTablePaginationCode()) {
                    DataTablePaginationDemo()
                },
                dataTableCard("paginationBehavior", "过滤后页面状态", "paginationBehaviorOnFilter 可控制筛选后回首页或保留当前页并夹到最后一页。", dataTablePaginationBehaviorCode()) {
                    DataTablePaginationBehaviorDemo()
                },
                dataTableCard("controlledPageFilter", "受控分页与筛选", "分页 page 和列 filterValues 都可以由外部状态接管。", dataTableControlledPageFilterCode()) {
                    DataTableControlledPageFilterDemo()
                },
                dataTableCard("summary", "合计行", "summary 根据当前展示数据生成底部汇总行。", dataTableSummaryCode()) {
                    DataTableSummaryDemo()
                },
                dataTableCard("renderCell", "自定义单元格", "renderCell 可统一处理没有列级 render 的空值展示。", dataTableRenderCellCode()) {
                    DataTableRenderCellDemo()
                },
                dataTableCard("renderHeaderStyle", "自定义表头与样式", "renderHeader、cellStyle 和 rowProps 可以组合表达列头与行列样式。", dataTableRenderHeaderStyleCode()) {
                    DataTableRenderHeaderStyleDemo()
                },
                dataTableCard("tree", "树型数据", "children 函数和 tree 列可以展示层级数据，defaultExpandAll 默认展开。", dataTableTreeCode()) {
                    DataTableTreeDemo()
                },
                dataTableCard("editable", "可编辑表格", "render 中组合 NativeTextField 即可构建可编辑单元格。", dataTableEditableCode()) {
                    DataTableEditableDemo()
                },
                dataTableCard("contextMenu", "右键菜单", "rowProps 的 onContextMenu 可与 NativeDropdown 手动定位模式组合。", dataTableContextMenuCode()) {
                    DataTableContextMenuDemo(onPushMessage)
                },
                dataTableCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.dataTable 覆盖表头、边框、hover 与加载色。", dataTableThemeCode()) {
                    DataTableThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "DataTable Props",
        titleKey = dataTableApiSectionKey("props"),
        rows = listOf(
            dataTableApiRow("props", "columns", "columns", "List<NativeDataTableColumn<T>>", "[]", "列定义，支持普通列、选择列、展开列、render、排序和筛选。"),
            dataTableApiRow("props", "data", "data", "List<T>", "[]", "表格数据源。"),
            dataTableApiRow("props", "rowKey", "rowKey", "(T) -> Any", "row itself", "行 key 生成函数；真实业务建议提供稳定 id。"),
            dataTableApiRow("props", "size", "size", "NativeSize", "Medium", "表格尺寸；Small/Medium/Large 对齐 Naive，Tiny 作为 NativeUI 统一尺寸兼容。"),
            dataTableApiRow("props", "bordered", "bordered", "Boolean", "true", "是否显示外边框。"),
            dataTableApiRow("props", "bottomBordered", "bottomBordered", "Boolean", "!bordered", "无外边框时是否保留底部分割线。"),
            dataTableApiRow("props", "singleLine", "singleLine", "Boolean", "true", "是否隐藏列之间的竖线。"),
            dataTableApiRow("props", "singleColumn", "singleColumn", "Boolean", "false", "是否隐藏行之间的横线。"),
            dataTableApiRow("props", "striped", "striped", "Boolean", "false", "是否显示斑马纹。"),
            dataTableApiRow("props", "remote", "remote", "Boolean", "false", "远程模式下不做本地排序、筛选和分页切片，只更新状态并触发回调。"),
            dataTableApiRow("props", "loading", "loading", "Boolean", "false", "是否显示加载遮罩。"),
            dataTableApiRow("props", "minHeight", "minHeight", "Dp?", "null", "设置表体最小高度。"),
            dataTableApiRow("props", "maxHeight", "maxHeight", "Dp?", "null", "限制表体最大高度，超出后垂直滚动。"),
            dataTableApiRow("props", "scrollX", "scrollX", "Dp?", "null", "横向滚动内容宽度；固定列或很多列时建议设置。"),
            dataTableApiRow("props", "virtualScroll", "virtualScroll", "Boolean", "false", "使用 LazyColumn 渲染大量行；与 Naive 一样不建议和 rowSpan 同时使用。"),
            dataTableApiRow("props", "pagination", "pagination", "NativeDataTablePagination?", "null", "分页配置；null 表示不分页。"),
            dataTableApiRow("props", "children", "children", "(T) -> List<T>", "emptyList", "树型数据的子节点读取函数。"),
            dataTableApiRow("props", "indent", "indent", "Dp", "16.dp", "树型数据每一层缩进。"),
            dataTableApiRow("props", "cascade", "cascade", "Boolean", "true", "树型选择时是否级联子节点。"),
            dataTableApiRow("props", "paginationBehaviorOnFilter", "paginationBehaviorOnFilter", "NativeDataTablePaginationBehaviorOnFilter", "Current", "筛选后分页停留策略：保留当前页并夹到最后一页，或回到第一页。"),
            dataTableApiRow("props", "checkedRowKeys", "checkedRowKeys", "Set<Any>?", "null", "受控选中行 key。"),
            dataTableApiRow("props", "expandedRowKeys", "expandedRowKeys", "Set<Any>?", "null", "受控展开行 key。"),
            dataTableApiRow("props", "summary", "summary", "(List<T>) -> List<NativeDataTableSummaryCell>", "null", "根据当前展示数据生成汇总行。"),
            dataTableApiRow("props", "summaryPlacement", "summaryPlacement", "NativeDataTableSummaryPlacement", "Bottom", "汇总行显示在表头下方或表体下方。"),
            dataTableApiRow("props", "renderCell", "renderCell", "@Composable NativeDataTableCellScope<T>.() -> Unit", "null", "全局单元格渲染；列级 render 优先。"),
            dataTableApiRow("props", "rowProps", "rowProps", "(T, Int) -> NativeDataTableRowProps<T>", "null", "Compose 版 row-props，提供行 Modifier、点击和右键菜单回调。"),
            dataTableApiRow("props", "controller", "controller", "NativeDataTableController?", "null", "命令式控制器，支持清理筛选/排序、跳页、排序、滚动、替换筛选和生成 CSV。"),
            dataTableApiRow("props", "getCsvCell", "getCsvCell / getCsvHeader", "lambda", "null", "自定义 controller.downloadCsv() 生成的 CSV 单元格和表头文本。"),
        ),
        eventRows = listOf(
            dataTableApiRow("props", "onUpdateSorter", "onUpdateSorter", "(NativeDataTableSortState?) -> Unit", "null", "排序状态变化时触发。"),
            dataTableApiRow("props", "onUpdateSorters", "onUpdateSorters", "(List<NativeDataTableSortState>) -> Unit", "null", "多列排序状态变化时触发。"),
            dataTableApiRow("props", "onUpdateFilters", "onUpdateFilters", "(Map<Any, List<Any>>) -> Unit", "null", "筛选状态变化时触发。"),
            dataTableApiRow("props", "onUpdateCheckedRowKeys", "onUpdateCheckedRowKeys", "(Set<Any>, List<T>) -> Unit", "null", "选择变化时触发。"),
            dataTableApiRow("props", "onUpdateCheckedRowKeysWithMeta", "onUpdateCheckedRowKeysWithMeta", "(Set<Any>, List<T>, Meta<T>) -> Unit", "null", "选择变化时触发，并提供 check/uncheck/checkAll/uncheckAll 动作信息。"),
            dataTableApiRow("props", "onUpdateExpandedRowKeys", "onUpdateExpandedRowKeys", "(Set<Any>, List<T>) -> Unit", "null", "展开变化时触发。"),
            dataTableApiRow("props", "onScroll", "onScroll", "(horizontal: Int, vertical: Int) -> Unit", "null", "表体滚动时触发。"),
            dataTableApiRow("props", "onUnstableColumnResize", "onUnstableColumnResize", "(column, width) -> Unit", "null", "拖拽列宽结束时触发。"),
            dataTableApiRow("props", "onRowClick", "onRowClick", "(T) -> Unit", "null", "点击数据行时触发。"),
        ),
    )

    DocApiSection(
        title = "Column / Pagination / Methods / Differences",
        titleKey = dataTableApiSectionKey("usage"),
        rows = listOf(
            dataTableApiRow("usage", "columnType", "NativeDataTableColumn.type", "Default / Selection / Expand", "Default", "列类型；选择列渲染复选框/单选框，展开列渲染展开按钮。"),
            dataTableApiRow("usage", "columnValue", "NativeDataTableColumn.value", "(T) -> Any?", "{ null }", "默认文本值，也用于内置筛选的等值判断。"),
            dataTableApiRow("usage", "columnRender", "render / renderHeader / renderExpand", "@Composable scope.() -> Unit", "null", "对应 Naive 的 render、render-header 和 render-expand。"),
            dataTableApiRow("usage", "columnChildren", "children", "List<NativeDataTableColumn<T>>", "empty", "用于表头分组；叶子列参与数据渲染。"),
            dataTableApiRow("usage", "columnLayout", "width / minWidth / maxWidth / fixed / resizable", "Dp / Boolean", "-", "列宽、固定列和可拖拽宽度配置；固定列需要配合 scrollX。"),
            dataTableApiRow("usage", "columnMerge", "titleColSpan / colSpan / rowSpan", "Int / lambda", "1", "表头和单元格合并；virtualScroll 下 rowSpan 不生效。"),
            dataTableApiRow("usage", "columnStyle", "cellModifier / cellStyle", "lambda", "null", "Compose 版 className/cellProps，用 Modifier 和 NativeDataTableCellStyle 表达。"),
            dataTableApiRow("usage", "columnDisabled", "disabled", "(T) -> Boolean", "null", "选择列禁用单行选择，禁用行不参与当前页全选。"),
            dataTableApiRow("usage", "selectionOptions", "selectionOptions", "List<NativeDataTableSelectionOption<T>>", "empty", "选择列头部下拉菜单；内置 All/None 作用于整张表，自定义 onSelect 接收当前页数据。"),
            dataTableApiRow("usage", "sorter", "sorter / defaultSortOrder / sorterPriority", "Comparator<T>? / order / Int?", "null", "本地排序比较器、默认排序和多列排序优先级；priority 大于 0 时参与多列排序。"),
            dataTableApiRow("usage", "customNextSortOrder", "customNextSortOrder", "(NativeDataTableSortOrder?) -> NativeDataTableSortOrder?", "null", "自定义点击表头时排序状态的切换顺序。"),
            dataTableApiRow("usage", "sortOrderControlled", "sortOrderControlled", "Boolean", "false", "把列标记为受控排序列，用来表达 Naive sortOrder=false 的清空但受控状态。"),
            dataTableApiRow("usage", "filter", "filterOptions / filter / filterMode", "List / ((Any, T) -> Boolean)? / Or|And", "empty / null / Or", "筛选菜单选项与本地筛选函数；filterMultiple 控制单选或多选，filterMode 控制同列多选为或/与。"),
            dataTableApiRow("usage", "pagination", "NativeDataTablePagination", "page/pageSize/defaultPageSize/showSizePicker", "-", "Data Table 内部复用 NativePagination；DataTable 只保留与数据切片有关的轻量配置。"),
            dataTableApiRow("usage", "controller", "NativeDataTableController", "clearFilters / filters / clearSorter / page / sort / scrollTo / downloadCsv", "-", "命令式控制器，同时可读取 filters、sorter、sorters 和 page，可滚动表体并返回 CSV 字符串。"),
            dataTableApiRow("usage", "slots", "empty / loadingContent", "@Composable () -> Unit", "null", "对应 Naive 的 empty 和 loading slots。"),
            dataTableApiRow("usage", "theme", "NativeComponentThemeOverrides.dataTable", "((NativeDataTableTokens) -> NativeDataTableTokens)?", "null", "可覆盖表头、单元格、边框、字体、padding、hover、loading 和分页间距 token。"),
            dataTableApiRow("usage", "differences", "Compose differences", "-", "-", "DOM class/style、真实浏览器文件下载和 PopoverProps 不保留；使用 rowProps/cellModifier/cellStyle、controller.downloadCsv() 和 Compose 弹层组合替代。"),
        ),
    )
}

private fun dataTableCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = dataTableDemoTitleKey(id),
    descriptionKey = dataTableDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun DataTableBasicDemo() {
    NativeDataTable(
        columns = songColumns(includeActions = true),
        data = DataTableSongs.take(5),
        rowKey = { it.id },
    )
}

@Composable
private fun DataTableEmptyDemo() {
    var loading by remember { mutableStateOf(false) }
    NativeButton(
        text = if (loading) dataTableMessage("samples.stopLoading", "停止加载") else dataTableMessage("samples.startLoading", "开始加载"),
        size = NativeSize.Small,
        onClick = { loading = !loading },
    )
    NativeDataTable(
        columns = songColumns(),
        data = emptyList(),
        rowKey = { it.id },
        loading = loading,
    )
}

@Composable
private fun DataTableBorderSizeDemo() {
    var size by remember { mutableStateOf(NativeSize.Medium) }
    var striped by remember { mutableStateOf(false) }
    NativeSpace {
        NativeButtonGroup(size = NativeSize.Small) {
            listOf(NativeSize.Small, NativeSize.Medium, NativeSize.Large).forEach { option ->
                NativeButton(
                    text = option.name,
                    type = if (option == size) NativeButtonType.Primary else NativeButtonType.Default,
                    onClick = { size = option },
                )
            }
        }
        NativeButton(
            text = if (striped) dataTableMessage("samples.closeStriped", "关闭斑马纹") else dataTableMessage("samples.openStriped", "开启斑马纹"),
            size = NativeSize.Small,
            onClick = { striped = !striped },
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeDataTable(
            columns = songColumns(includeActions = true),
            data = DataTableSongs.take(4),
            rowKey = { it.id },
            size = size,
            striped = striped,
            bordered = false,
            singleLine = false,
            scrollX = 720.dp,
        )
        NativeDataTable(
            columns = songColumns(includeActions = true),
            data = DataTableSongs.drop(4).take(4),
            rowKey = { it.id },
            size = size,
            striped = striped,
            bordered = false,
            scrollX = 720.dp,
        )
        NativeDataTable(
            columns = songColumns(includeActions = true),
            data = DataTableSongs.drop(8).take(4),
            rowKey = { it.id },
            size = size,
            striped = striped,
            bordered = false,
            singleLine = false,
            singleColumn = true,
            scrollX = 720.dp,
        )
    }
}

@Composable
private fun DataTableRowPropsDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    val palette = NativeThemeDefaults.palette
    val clickedText = dataTableMessage("samples.clicked", "点击")
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                minWidth = 180.dp,
                value = { it.title },
            ),
            NativeDataTableColumn(
                key = "album",
                title = dataTableMessage("samples.album", "专辑"),
                minWidth = 160.dp,
                value = { it.album },
            ),
            NativeDataTableColumn(
                key = "description",
                title = dataTableMessage("samples.note", "记录"),
                minWidth = 260.dp,
                value = { it.description },
            ),
        ),
        data = DataTableSongs.take(5),
        rowKey = { it.id },
        scrollX = 640.dp,
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                backgroundColor = if (row.status == "draft") palette.warning.copy(alpha = 0.08f) else null,
                onClick = {
                    onPushMessage(
                        NativeMessageItem(
                            content = "$clickedText ${row.title}",
                            type = NativeMessageType.Info,
                        ),
                    )
                },
            )
        },
    )
}

@Composable
private fun DataTableMergeCellDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                titleColSpan = 2,
                minWidth = 160.dp,
                value = { it.name },
                colSpan = { _, index -> if (index == 0) 2 else 1 },
                rowSpan = { _, index -> if (index == 0) 2 else 1 },
                cellStyle = { _, index -> if (index == 0) NativeDataTableCellStyle(fontWeight = FontWeight.SemiBold) else NativeDataTableCellStyle() },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 80.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 220.dp,
                value = { it.address },
                colSpan = { _, index -> if (index == 2) 2 else 1 },
            ),
            NativeDataTableColumn(
                key = "tags",
                title = "Tags",
                titleColSpan = 2,
                minWidth = 180.dp,
                value = { it.tags.joinToString(", ") },
                render = {
                    NativeSpace {
                        row.tags.forEach { tag ->
                            NativeTag(type = NativeTagType.Info, bordered = false, size = NativeSize.Small) {
                                NativeTagText(tag)
                            }
                        }
                    }
                },
            ),
            NativeDataTableColumn(
                key = "actions",
                title = "Action",
                width = 118.dp,
                align = NativeDataTableAlign.Center,
                rowSpan = { _, index -> if (index == 0) 2 else 1 },
                render = {
                    NativeButton(
                        text = dataTableMessage("samples.sendEmail", "发送邮件"),
                        size = NativeSize.Small,
                        level = NativeButtonLevel.Tertiary,
                        type = NativeButtonType.Primary,
                        onClick = {},
                    )
                },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        singleLine = false,
    )
}

@Composable
private fun DataTableFilterSorterDemo() {
    NativeDataTable(
        columns = songColumns(),
        data = DataTableSongs,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(defaultPageSize = 6),
        striped = true,
    )
}

@Composable
private fun DataTableMultipleSorterDemo() {
    val controller = rememberNativeDataTableController()
    NativeSpace {
        NativeButton(
            text = dataTableMessage("samples.sortSongAsc", "歌曲升序"),
            size = NativeSize.Small,
            onClick = { controller.sort("title", NativeDataTableSortOrder.Ascend) },
        )
        NativeButton(
            text = dataTableMessage("samples.filterPublished", "筛选已发布"),
            size = NativeSize.Small,
            onClick = { controller.filters(mapOf("status" to listOf("published"))) },
        )
        NativeButton(
            text = dataTableMessage("samples.clearFilters", "清空筛选"),
            size = NativeSize.Small,
            onClick = { controller.clearFilters() },
        )
        NativeButton(
            text = dataTableMessage("samples.clearSorter", "清空排序"),
            size = NativeSize.Small,
            onClick = { controller.clearSorter() },
        )
    }
    NativeDataTable(
        columns = songColumns().map { column ->
            when (column.key) {
                "year" -> column.copy(defaultSortOrder = NativeDataTableSortOrder.Ascend, sorterPriority = 2)
                "duration" -> column.copy(defaultSortOrder = NativeDataTableSortOrder.Ascend, sorterPriority = 1)
                else -> column
            }
        },
        data = DataTableSongs,
        rowKey = { it.id },
        controller = controller,
        pagination = NativeDataTablePagination(defaultPageSize = 6),
    )
}

@Composable
private fun DataTableCustomSorterDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                minWidth = 180.dp,
                value = { it.title },
            ),
            NativeDataTableColumn(
                key = "year",
                title = dataTableMessage("samples.yearTwoState", "年份（仅升/降）"),
                width = 140.dp,
                align = NativeDataTableAlign.Right,
                value = { it.year },
                sorter = compareBy { it.year },
                defaultSortOrder = NativeDataTableSortOrder.Ascend,
                customNextSortOrder = { order ->
                    if (order == NativeDataTableSortOrder.Ascend) {
                        NativeDataTableSortOrder.Descend
                    } else {
                        NativeDataTableSortOrder.Ascend
                    }
                },
            ),
            NativeDataTableColumn(
                key = "duration",
                title = dataTableMessage("samples.durationThreeState", "时长（三态）"),
                width = 140.dp,
                align = NativeDataTableAlign.Right,
                value = { it.duration },
                sorter = compareBy { it.duration },
            ),
            NativeDataTableColumn(
                key = "album",
                title = dataTableMessage("samples.album", "专辑"),
                minWidth = 180.dp,
                value = { it.album },
            ),
        ),
        data = DataTableSongs.take(6),
        rowKey = { it.id },
        pagination = NativeDataTablePagination(defaultPageSize = 6),
    )
}

@Composable
private fun DataTableControlledSorterDemo() {
    var yearOrder by remember { mutableStateOf<NativeDataTableSortOrder?>(null) }
    var durationOrder by remember { mutableStateOf<NativeDataTableSortOrder?>(null) }
    fun setSorter(columnKey: Any?, order: NativeDataTableSortOrder?) {
        yearOrder = if (columnKey == "year") order else null
        durationOrder = if (columnKey == "duration") order else null
    }
    NativeSpace {
        NativeButton(
            text = dataTableMessage("samples.sortYearAsc", "年份升序"),
            size = NativeSize.Small,
            type = if (yearOrder == NativeDataTableSortOrder.Ascend) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { setSorter("year", NativeDataTableSortOrder.Ascend) },
        )
        NativeButton(
            text = dataTableMessage("samples.sortYearDesc", "年份降序"),
            size = NativeSize.Small,
            type = if (yearOrder == NativeDataTableSortOrder.Descend) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { setSorter("year", NativeDataTableSortOrder.Descend) },
        )
        NativeButton(
            text = dataTableMessage("samples.clearSorter", "清空排序"),
            size = NativeSize.Small,
            onClick = { setSorter(null, null) },
        )
    }
    NativeDataTable(
        columns = songColumns().map { column ->
            when (column.key) {
                "year" -> column.copy(sortOrder = yearOrder, sortOrderControlled = true)
                "duration" -> column.copy(sortOrder = durationOrder, sortOrderControlled = true)
                else -> column.copy(sorter = null, sortable = false)
            }
        },
        data = DataTableSongs,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(defaultPageSize = 6),
        onUpdateSorter = { sorter ->
            if (sorter == null) {
                setSorter(null, null)
            } else {
                setSorter(sorter.columnKey, sorter.order)
            }
        },
    )
}

@Composable
private fun DataTableControlledMultipleSorterDemo() {
    var sortStates by remember { mutableStateOf(emptyList<NativeDataTableSortState>()) }
    fun orderOf(columnKey: Any): NativeDataTableSortOrder? {
        return sortStates.firstOrNull { it.columnKey == columnKey }?.order
    }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                minWidth = 180.dp,
                value = { it.title },
            ),
            NativeDataTableColumn(
                key = "year",
                title = dataTableMessage("samples.year", "年份"),
                width = 92.dp,
                align = NativeDataTableAlign.Right,
                value = { it.year },
                sorter = compareBy { it.year },
                sorterPriority = 3,
                sortOrder = orderOf("year"),
                sortOrderControlled = true,
            ),
            NativeDataTableColumn(
                key = "duration",
                title = dataTableMessage("samples.duration", "时长"),
                width = 96.dp,
                align = NativeDataTableAlign.Right,
                value = { it.duration },
                sorter = compareBy { it.duration },
                sorterPriority = 2,
                sortOrder = orderOf("duration"),
                sortOrderControlled = true,
            ),
            NativeDataTableColumn(
                key = "status",
                title = dataTableMessage("samples.status", "状态"),
                width = 118.dp,
                value = { it.status },
                sorter = compareBy { it.status },
                sorterPriority = 1,
                sortOrder = orderOf("status"),
                sortOrderControlled = true,
            ),
        ),
        data = DataTableSongs,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(defaultPageSize = 6),
        onUpdateSorters = { sortStates = it },
    )
}

@Composable
private fun DataTableControllerDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    val controller = rememberNativeDataTableController()
    val scope = rememberCoroutineScope()
    val csvRowsText = dataTableMessage("samples.csvRows", "CSV 行数")
    val readyText = dataTableMessage("samples.controllerReady", "等待命令")
    val filterAppliedText = dataTableMessage("samples.controllerFilterApplied", "已筛选草稿并回到第一页")
    val durationSortedText = dataTableMessage("samples.controllerDurationSorted", "已按时长降序排序")
    val page2Text = dataTableMessage("samples.controllerPage2", "已跳到第 2 页")
    val scrolledEndText = dataTableMessage("samples.controllerScrolledEnd", "已滚动到右下区域")
    val scrolledStartText = dataTableMessage("samples.controllerScrolledStart", "已回到左上")
    val clearedText = dataTableMessage("samples.controllerCleared", "已清空筛选、排序并回到第一页")
    var statusText by remember(readyText) { mutableStateOf(readyText) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeSpace {
            NativeButton(
                text = dataTableMessage("samples.filterDraft", "筛选草稿"),
                size = NativeSize.Small,
                onClick = {
                    controller.filters(mapOf("status" to listOf("draft")))
                    controller.page(1)
                    statusText = filterAppliedText
                },
            )
            NativeButton(
                text = dataTableMessage("samples.sortDuration", "时长降序"),
                size = NativeSize.Small,
                onClick = {
                    controller.sort("duration", NativeDataTableSortOrder.Descend)
                    statusText = durationSortedText
                },
            )
            NativeButton(
                text = dataTableMessage("samples.gotoPage2", "跳到第 2 页"),
                size = NativeSize.Small,
                onClick = {
                    controller.page(2)
                    statusText = page2Text
                },
            )
            NativeButton(
                text = dataTableMessage("samples.scrollRightBottom", "滚到右下"),
                size = NativeSize.Small,
                onClick = {
                    scope.launch { controller.scrollTo(left = 600, top = 400) }
                    statusText = scrolledEndText
                },
            )
            NativeButton(
                text = dataTableMessage("samples.scrollOrigin", "回到左上"),
                size = NativeSize.Small,
                onClick = {
                    scope.launch { controller.scrollTo(left = 0, top = 0) }
                    statusText = scrolledStartText
                },
            )
            NativeButton(
                text = dataTableMessage("samples.exportCsv", "生成 CSV"),
                size = NativeSize.Small,
                onClick = {
                    val csv = controller.downloadCsv(NativeDataTableCsvOptions(fileName = "songs.csv"))
                    val csvText = "$csvRowsText: ${csv.lines().size}"
                    statusText = csvText
                    onPushMessage(
                        NativeMessageItem(
                            content = csvText,
                            type = NativeMessageType.Success,
                        ),
                    )
                },
            )
            NativeButton(
                text = dataTableMessage("samples.clear", "清空"),
                size = NativeSize.Small,
                onClick = {
                    controller.clearFilters()
                    controller.clearSorter()
                    controller.page(1)
                    scope.launch { controller.scrollTo(left = 0, top = 0) }
                    statusText = clearedText
                },
            )
        }
        Text(
            text = statusText,
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
    NativeDataTable(
        columns = songColumns(includeActions = true),
        data = DataTableSongs + DataTableSongs.map { it.copy(id = it.id + 100) },
        rowKey = { it.id },
        controller = controller,
        maxHeight = 220.dp,
        scrollX = 720.dp,
        pagination = NativeDataTablePagination(defaultPageSize = 6),
        getCsvCell = { value, _, column ->
            if (column.key == "duration") "${value} min" else value?.toString().orEmpty()
        },
    )
}

@Composable
private fun DataTableGroupHeaderDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                value = { it.title },
                minWidth = 180.dp,
            ),
            NativeDataTableColumn<DataTableSong>(
                key = "meta",
                title = dataTableMessage("samples.metadata", "作品信息"),
                children = listOf(
                    NativeDataTableColumn(
                        key = "release",
                        title = dataTableMessage("samples.release", "发行"),
                        children = listOf(
                            NativeDataTableColumn(
                                key = "album",
                                title = dataTableMessage("samples.album", "专辑"),
                                value = { it.album },
                                minWidth = 160.dp,
                                ellipsis = true,
                            ),
                            NativeDataTableColumn(
                                key = "year",
                                title = dataTableMessage("samples.year", "年份"),
                                value = { it.year },
                                align = NativeDataTableAlign.Right,
                                titleAlign = NativeDataTableAlign.Left,
                                minWidth = 96.dp,
                            ),
                        ),
                    ),
                    NativeDataTableColumn(
                        key = "duration",
                        title = dataTableMessage("samples.duration", "时长"),
                        value = { "${it.duration / 60}:${(it.duration % 60).toString().padStart(2, '0')}" },
                        align = NativeDataTableAlign.Right,
                        titleAlign = NativeDataTableAlign.Left,
                        minWidth = 96.dp,
                    ),
                ),
            ),
        ),
        data = DataTableSongs.take(6),
        rowKey = { it.id },
        singleLine = false,
    )
}

@Composable
private fun DataTableSelectionDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    var checkedKeys by remember { mutableStateOf(setOf<Any>(2)) }
    val selectedPrefix = dataTableMessage("samples.selected", "已选择")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$selectedPrefix ${checkedKeys.size}", color = NativeThemeDefaults.palette.textMuted, fontSize = 13.sp)
        NativeDataTable(
            columns = listOf(
                NativeDataTableColumn<DataTableSong>(
                    key = "selection",
                    type = NativeDataTableColumnType.Selection,
                    width = 48.dp,
                    disabled = { it.status == "archived" },
                ),
            ) + songColumns(),
            data = DataTableSongs.take(6),
            rowKey = { it.id },
            checkedRowKeys = checkedKeys,
            onUpdateCheckedRowKeys = { keys, rows ->
                checkedKeys = keys
                onPushMessage(
                    NativeMessageItem(
                        content = "$selectedPrefix ${rows.joinToString { it.title }}",
                        type = NativeMessageType.Info,
                    ),
                )
            },
        )
        NativeDivider()
        NativeDataTable(
            columns = listOf(
                NativeDataTableColumn<DataTableSong>(
                    key = "selection",
                    type = NativeDataTableColumnType.Selection,
                    width = 48.dp,
                ),
            ) + songColumns(),
            data = DataTableSongs.take(4),
            rowKey = { it.id },
            selectionMode = NativeDataTableSelectionMode.Single,
        )
    }
}

@Composable
private fun DataTableCustomSelectDemo() {
    var checkedKeys by remember { mutableStateOf(emptySet<Any>()) }
    val selectedText = dataTableMessage("samples.selected", "已选择")
    val columns = listOf(
        NativeDataTableColumn<DataTableSong>(
            key = "selection",
            type = NativeDataTableColumnType.Selection,
            selectionOptions = listOf(
                NativeDataTableSelectionOption(
                    label = dataTableMessage("samples.selectAllTable", "选择全部表格数据"),
                    key = "all",
                    action = NativeDataTableSelectionAction.All,
                ),
                NativeDataTableSelectionOption(
                    label = dataTableMessage("samples.unselectAllTable", "取消选择全部表格数据"),
                    key = "none",
                    action = NativeDataTableSelectionAction.None,
                ),
                NativeDataTableSelectionOption(
                    label = dataTableMessage("samples.selectTop2", "选中前 2 行"),
                    key = "top-2",
                    onSelect = { pageData -> pageData.map { it.id }.take(2).toSet() },
                ),
            ),
        ),
    ) + songColumns()
    Text("$selectedText ${checkedKeys.size}", color = NativeThemeDefaults.palette.textMuted, fontSize = 13.sp)
    NativeDataTable(
        columns = columns,
        data = DataTableSongs.take(8),
        rowKey = { it.id },
        checkedRowKeys = checkedKeys,
        onUpdateCheckedRowKeys = { keys, _ -> checkedKeys = keys },
        pagination = NativeDataTablePagination(defaultPageSize = 4),
    )
}

@Composable
private fun DataTableFixedVirtualDemo() {
    data class FixedRow(
        val key: Int,
        val name: String,
        val age: Int,
        val address: String,
    )
    val data = List(46) { index ->
        FixedRow(
            key = index,
            name = "Edward King $index",
            age = 32,
            address = "London, Park Lane no. $index",
        )
    }
    val wideColumns = buildList {
        add(
            NativeDataTableColumn<FixedRow>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
                fixed = NativeDataTableFixed.Left,
            ),
        )
        add(
            NativeDataTableColumn<FixedRow>(
                key = "name",
                title = "Name",
                width = 200.dp,
                fixed = NativeDataTableFixed.Left,
                value = { it.name },
            ),
        )
        add(
            NativeDataTableColumn<FixedRow>(
                key = "age",
                title = "Age",
                width = 100.dp,
                fixed = NativeDataTableFixed.Left,
                align = NativeDataTableAlign.Right,
                value = { it.age },
            ),
        )
        add(
            NativeDataTableColumn<FixedRow>(
                key = "row",
                title = "Row",
                minWidth = 220.dp,
                value = { "row ${it.key}" },
            ),
        )
        add(
            NativeDataTableColumn<FixedRow>(
                key = "row1",
                title = "Row1",
                minWidth = 220.dp,
                value = { "row ${it.key}" },
            ),
        )
        add(
            NativeDataTableColumn<FixedRow>(
                key = "row2",
                title = "Row2",
                width = 100.dp,
                fixed = NativeDataTableFixed.Right,
                value = { "row ${it.key}" },
            ),
        )
        add(
            NativeDataTableColumn<FixedRow>(
                key = "address",
                title = "Address",
                width = 200.dp,
                fixed = NativeDataTableFixed.Right,
                value = { it.address },
            ),
        )
    }
    NativeDataTable(
        columns = wideColumns,
        data = data,
        rowKey = { it.key },
        maxHeight = 260.dp,
        scrollX = 1800.dp,
        virtualScroll = true,
    )
}

@Composable
private fun DataTableColumnDraggableDemo() {
    var lastResizeText by remember { mutableStateOf("") }
    val columns = listOf(
        NativeDataTableColumn<DataTableSong>(
            key = "title",
            title = dataTableMessage("samples.song", "歌曲"),
            minWidth = 150.dp,
            resizable = true,
            value = { it.title },
        ),
        NativeDataTableColumn<DataTableSong>(
            key = "album",
            title = dataTableMessage("samples.album", "专辑"),
            minWidth = 150.dp,
            maxWidth = 280.dp,
            resizable = true,
            value = { it.album },
        ),
        NativeDataTableColumn<DataTableSong>(
            key = "year",
            title = dataTableMessage("samples.year", "年份"),
            width = 96.dp,
            align = NativeDataTableAlign.Right,
            value = { it.year },
        ),
    )
    NativeDataTable(
        columns = columns,
        data = DataTableSongs.take(5),
        rowKey = { it.id },
        singleLine = false,
        onUnstableColumnResize = { column, width ->
            lastResizeText = "${column.title}: ${width.value.toInt()}dp"
        },
    )
    if (lastResizeText.isNotEmpty()) {
        Text(
            text = lastResizeText,
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun DataTableTreeDemo() {
    data class TreeRow(val id: Int, val label: String, val status: String, val children: List<TreeRow> = emptyList())
    val tree = listOf(
        TreeRow(1, "根节点 A", "published", listOf(TreeRow(11, "子节点 A1", "draft"), TreeRow(12, "子节点 A2", "published"))),
        TreeRow(2, "根节点 B", "archived", listOf(TreeRow(21, "子节点 B1", "draft"))),
    )
    val columns = listOf(
        NativeDataTableColumn<TreeRow>(key = "name", title = "名称", tree = true, value = { it.label }),
        NativeDataTableColumn<TreeRow>(key = "status", title = "状态", value = { it.status }),
    )
    NativeDataTable(
        columns = columns,
        data = tree,
        rowKey = { it.id },
        children = { it.children },
        defaultExpandAll = true,
        singleLine = false,
    )
}

@Composable
private fun DataTableEditableDemo() {
    var data by remember { mutableStateOf(DataTableSongs.take(4)) }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                render = {
                    NativeTextField(
                        value = row.title,
                        onValueChange = { next -> data = data.toMutableList().also { it[rowIndex] = row.copy(title = next) } },
                        placeholder = dataTableMessage("samples.song", "歌曲"),
                    )
                },
            ),
            NativeDataTableColumn<DataTableSong>(
                key = "year",
                title = dataTableMessage("samples.year", "年份"),
                width = 96.dp,
                align = NativeDataTableAlign.Right,
                render = {
                    NativeTextField(
                        value = row.year.toString(),
                        onValueChange = { next ->
                            data = data.toMutableList().also { it[rowIndex] = row.copy(year = next.toIntOrNull() ?: row.year) }
                        },
                    )
                },
            ),
        ),
        data = data,
        rowKey = { it.id },
    )
}

@Composable
private fun DataTableContextMenuDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    var menuState by remember { mutableStateOf<DataTableContextMenuState?>(null) }
    var pendingMenuState by remember { mutableStateOf<DataTableContextMenuState?>(null) }
    var requestId by remember { mutableStateOf(0) }
    val options = listOf(
        NativeDropdownOption(key = "copy", label = dataTableMessage("samples.copy", "复制")),
        NativeDropdownOption(key = "delete", label = dataTableMessage("samples.delete", "删除")),
    )
    LaunchedEffect(pendingMenuState) {
        val next = pendingMenuState ?: return@LaunchedEffect
        menuState = null
        withFrameNanos { }
        menuState = next
        pendingMenuState = null
    }
    NativeDataTable(
        columns = songColumns(),
        data = DataTableSongs.take(6),
        rowKey = { it.id },
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                modifier = Modifier,
                onContextMenu = { scope ->
                    requestId += 1
                    pendingMenuState = DataTableContextMenuState(
                        x = scope.x,
                        y = scope.y,
                        row = row,
                        requestId = requestId,
                    )
                },
            )
        },
    )
    val state = menuState ?: return
    NativeDropdown(
        options = options,
        trigger = NativeDropdownTrigger.Manual,
        placement = NativeDropdownPlacement.BottomStart,
        x = state.x,
        y = state.y,
        show = true,
        onSelect = { key, _ ->
            onPushMessage(
                NativeMessageItem(
                    content = "${state.row.title} -> $key",
                    type = NativeMessageType.Info,
                ),
            )
            menuState = null
        },
        onShowChange = { if (!it) menuState = null },
    )
}

@Composable
private fun DataTableExpandDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "expand",
                type = NativeDataTableColumnType.Expand,
                width = 48.dp,
                renderExpand = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(row.description, color = NativeThemeDefaults.palette.text)
                        Text(
                            "${row.album} · ${row.tone}",
                            color = NativeThemeDefaults.palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
            ),
        ) + songColumns(),
        data = DataTableSongs.take(5),
        rowKey = { it.id },
        defaultExpandedRowKeys = setOf(1),
    )
}

@Composable
private fun DataTablePaginationDemo() {
    NativeDataTable(
        columns = songColumns(),
        data = DataTableSongs,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(
            defaultPageSize = 4,
            showSizePicker = true,
            pageSizes = listOf(4, 6, 8),
        ),
    )
}

@Composable
private fun DataTablePaginationBehaviorDemo() {
    var behavior by remember { mutableStateOf(NativeDataTablePaginationBehaviorOnFilter.First) }
    NativeSpace {
        NativeButton(
            text = dataTableMessage("samples.firstPage", "过滤后回首页"),
            size = NativeSize.Small,
            type = if (behavior == NativeDataTablePaginationBehaviorOnFilter.First) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { behavior = NativeDataTablePaginationBehaviorOnFilter.First },
        )
        NativeButton(
            text = dataTableMessage("samples.currentPage", "保留当前页"),
            size = NativeSize.Small,
            type = if (behavior == NativeDataTablePaginationBehaviorOnFilter.Current) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { behavior = NativeDataTablePaginationBehaviorOnFilter.Current },
        )
    }
    NativeDataTable(
        columns = songColumns(),
        data = DataTableSongs,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(defaultPage = 3, defaultPageSize = 4),
        paginationBehaviorOnFilter = behavior,
    )
}

@Composable
private fun DataTableControlledPageFilterDemo() {
    var page by remember { mutableStateOf(2) }
    var statusFilter by remember { mutableStateOf<List<Any>>(listOf("published")) }
    NativeSpace {
        NativeButton(
            text = dataTableMessage("samples.filterPublished", "筛选已发布"),
            size = NativeSize.Small,
            type = if ("published" in statusFilter) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { statusFilter = listOf("published") },
        )
        NativeButton(
            text = dataTableMessage("samples.filterDraft", "筛选草稿"),
            size = NativeSize.Small,
            type = if ("draft" in statusFilter) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { statusFilter = listOf("draft") },
        )
        NativeButton(
            text = dataTableMessage("samples.clearFilters", "清空筛选"),
            size = NativeSize.Small,
            onClick = { statusFilter = emptyList() },
        )
    }
    NativeDataTable(
        columns = songColumns().map { column ->
            if (column.key == "status") column.copy(filterValues = statusFilter) else column
        },
        data = DataTableSongs,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(
            page = page,
            defaultPageSize = 4,
            onUpdatePage = { page = it },
        ),
        onUpdateFilters = { filters ->
            statusFilter = filters["status"].orEmpty()
            page = 1
        },
    )
}

@Composable
private fun DataTableSummaryDemo() {
    val totalText = dataTableMessage("samples.total", "合计")
    var placement by remember { mutableStateOf(NativeDataTableSummaryPlacement.Bottom) }
    NativeSpace {
        NativeButton(
            text = dataTableMessage("samples.summaryTop", "合计在上"),
            size = NativeSize.Small,
            type = if (placement == NativeDataTableSummaryPlacement.Top) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { placement = NativeDataTableSummaryPlacement.Top },
        )
        NativeButton(
            text = dataTableMessage("samples.summaryBottom", "合计在下"),
            size = NativeSize.Small,
            type = if (placement == NativeDataTableSummaryPlacement.Bottom) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { placement = NativeDataTableSummaryPlacement.Bottom },
        )
    }
    NativeDataTable(
        columns = songColumns(),
        data = DataTableSongs.take(8),
        rowKey = { it.id },
        summaryPlacement = placement,
        summary = { rows ->
            val totalDuration = rows.sumOf { it.duration }
            listOf(
                NativeDataTableSummaryCell(key = "title", text = totalText),
                NativeDataTableSummaryCell(key = "year", text = "${rows.minOf { it.year }}-${rows.maxOf { it.year }}", align = NativeDataTableAlign.Right),
                NativeDataTableSummaryCell(key = "duration", text = "${totalDuration / 60}:${(totalDuration % 60).toString().padStart(2, '0')}", align = NativeDataTableAlign.Right),
            )
        },
    )
}

@Composable
private fun DataTableRenderCellDemo() {
    val missingText = dataTableMessage("samples.missing", "未填写")
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                value = { it.title },
            ),
            NativeDataTableColumn(
                key = "description",
                title = dataTableMessage("samples.note", "记录"),
                value = { if (it.id % 2 == 0) "" else it.description },
                minWidth = 240.dp,
            ),
        ),
        data = DataTableSongs.take(6),
        rowKey = { it.id },
        renderCell = {
            val text = value?.toString().orEmpty()
            Text(
                text = text.ifEmpty { missingText },
                color = if (text.isEmpty()) NativeThemeDefaults.palette.textDisabled else NativeThemeDefaults.palette.textMuted,
                fontSize = 14.sp,
            )
        },
    )
}

@Composable
private fun DataTableRenderHeaderStyleDemo() {
    val palette = NativeThemeDefaults.palette
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableSong>(
                key = "title",
                title = dataTableMessage("samples.song", "歌曲"),
                minWidth = 180.dp,
                value = { it.title },
                renderHeader = {
                    NativeTooltip(tooltip = dataTableMessage("samples.headerTooltip", "这列使用 renderHeader 自定义列头")) {
                        Text(
                            text = dataTableMessage("samples.song", "歌曲"),
                            color = palette.error,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            ),
            NativeDataTableColumn(
                key = "year",
                title = dataTableMessage("samples.year", "年份"),
                width = 92.dp,
                align = NativeDataTableAlign.Right,
                value = { it.year },
                cellStyle = { row, _ ->
                    NativeDataTableCellStyle(
                        textColor = if (row.year >= 2020) palette.success else palette.textMuted,
                        fontWeight = if (row.year >= 2020) FontWeight.SemiBold else null,
                    )
                },
            ),
            NativeDataTableColumn(
                key = "album",
                title = dataTableMessage("samples.album", "专辑"),
                minWidth = 180.dp,
                value = { it.album },
            ),
        ),
        data = DataTableSongs.take(6),
        rowKey = { it.id },
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                backgroundColor = if (row.status == "archived") palette.error.copy(alpha = 0.06f) else null,
            )
        },
    )
}

@Composable
private fun DataTableThemeDemo() {
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    dataTable = { tokens ->
                        tokens.copy(
                            borderRadius = 7.dp,
                            borderColor = palette.primary.copy(alpha = 0.42f),
                            thColor = if (palette.isDark) Color(0xFF20352E) else Color(0xFFEFF8F2),
                            thColorHover = if (palette.isDark) Color(0xFF28443A) else Color(0xFFE4F3E9),
                            tdColorStriped = if (palette.isDark) Color(0xFF1E2423) else Color(0xFFFAFEFB),
                            tdColorHover = if (palette.isDark) Color(0xFF26322F) else Color(0xFFF1FAF4),
                            loadingColor = palette.success,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeDataTable(
            columns = songColumns(),
            data = DataTableSongs.take(5),
            rowKey = { it.id },
            striped = true,
        )
    }
}

private fun dataTableBasicCode(): String = """
    data class Song(val id: Int, val title: String, val year: Int)

    val columns = listOf(
        NativeDataTableColumn<Song>(
            key = "title",
            title = "歌曲",
            value = { it.title }
        ),
        NativeDataTableColumn<Song>(
            key = "year",
            title = "年份",
            align = NativeDataTableAlign.Right,
            value = { it.year },
            sorter = compareBy { it.year }
        )
    )

    NativeDataTable(
        columns = columns,
        data = songs,
        rowKey = { it.id }
    )
""".trimIndent()

private fun dataTableEmptyCode(): String = """
    var loading by remember { mutableStateOf(false) }

    NativeButton(
        text = if (loading) "停止加载" else "开始加载",
        onClick = { loading = !loading }
    )

    NativeDataTable(
        columns = columns,
        data = emptyList(),
        loading = loading
    )
""".trimIndent()

private fun dataTableBorderSizeCode(): String = """
    NativeDataTable(columns = columns, data = data, bordered = false, singleLine = false)
    NativeDataTable(columns = columns, data = data, bordered = false)
    NativeDataTable(columns = columns, data = data, bordered = false, singleLine = false, singleColumn = true)
""".trimIndent()

private fun dataTableRowPropsCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                backgroundColor = if (row.status == "draft") Color.Yellow.copy(alpha = 0.08f) else null,
                onClick = { println(row.title) }
            )
        }
    )
""".trimIndent()

private fun dataTableMergeCellCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "name",
                title = "Name",
                titleColSpan = 2,
                value = { it.name },
                colSpan = { _, index -> if (index == 0) 2 else 1 },
                rowSpan = { _, index -> if (index == 0) 2 else 1 }
            ),
            NativeDataTableColumn(key = "age", title = "Age", value = { it.age }),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                value = { it.address },
                colSpan = { _, index -> if (index == 2) 2 else 1 }
            ),
            NativeDataTableColumn(
                key = "tags",
                title = "Tags",
                titleColSpan = 2,
                value = { it.tags.joinToString(", ") }
            ),
            NativeDataTableColumn(
                key = "actions",
                title = "Action",
                rowSpan = { _, index -> if (index == 0) 2 else 1 },
                render = { NativeButton(text = "Send Email", size = NativeSize.Small, onClick = {}) }
            )
        ),
        data = data,
        singleLine = false
    )
""".trimIndent()

private fun dataTableFilterSorterCode(): String = """
    val columns = listOf(
        NativeDataTableColumn<Song>(
            key = "year",
            title = "年份",
            value = { it.year },
            sorter = compareBy { it.year }
        ),
        NativeDataTableColumn<Song>(
            key = "status",
            title = "状态",
            value = { it.status },
            sorter = compareBy { it.status },
            filterOptions = listOf(
                NativeDataTableFilterOption("已发布", "published"),
                NativeDataTableFilterOption("草稿", "draft")
            ),
            filter = { value, row -> row.status == value }
        )
    )

    NativeDataTable(
        columns = columns,
        data = data,
        pagination = NativeDataTablePagination(defaultPageSize = 6)
    )
""".trimIndent()

private fun dataTableMultipleSorterCode(): String = """
    val controller = rememberNativeDataTableController()

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn(
                key = "year",
                title = "年份",
                value = { it.year },
                sorter = compareBy { it.year },
                sorterPriority = 2
            ),
            NativeDataTableColumn(
                key = "duration",
                title = "时长",
                value = { it.duration },
                sorter = compareBy { it.duration },
                sorterPriority = 1
            )
        ),
        data = data,
        controller = controller
    )

    NativeButton(text = "年份升序") {
        controller.sort("year", NativeDataTableSortOrder.Ascend)
    }
    NativeButton(text = "清空排序") {
        controller.clearSorter()
    }
""".trimIndent()

private fun dataTableCustomSorterCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn(
                key = "year",
                title = "年份（仅升/降）",
                value = { it.year },
                sorter = compareBy { it.year },
                defaultSortOrder = NativeDataTableSortOrder.Ascend,
                customNextSortOrder = { order ->
                    if (order == NativeDataTableSortOrder.Ascend) NativeDataTableSortOrder.Descend
                    else NativeDataTableSortOrder.Ascend
                }
            ),
            NativeDataTableColumn(
                key = "duration",
                title = "时长（三态）",
                value = { it.duration },
                sorter = compareBy { it.duration }
            )
        ),
        data = data
    )
""".trimIndent()

private fun dataTableControlledSorterCode(): String = """
    var yearOrder by remember { mutableStateOf<NativeDataTableSortOrder?>(null) }
    var durationOrder by remember { mutableStateOf<NativeDataTableSortOrder?>(null) }

    fun setSorter(columnKey: Any?, order: NativeDataTableSortOrder?) {
        yearOrder = if (columnKey == "year") order else null
        durationOrder = if (columnKey == "duration") order else null
    }

    NativeDataTable(
        columns = columns.map { column ->
            when (column.key) {
                "year" -> column.copy(
                    sortOrder = yearOrder,
                    sortOrderControlled = true
                )
                "duration" -> column.copy(
                    sortOrder = durationOrder,
                    sortOrderControlled = true
                )
                else -> column.copy(sorter = null, sortable = false)
            }
        },
        data = data,
        onUpdateSorter = { sorter ->
            if (sorter == null) setSorter(null, null)
            else setSorter(sorter.columnKey, sorter.order)
        }
    )
""".trimIndent()

private fun dataTableControlledMultipleSorterCode(): String = """
    var sortStates by remember { mutableStateOf(emptyList<NativeDataTableSortState>()) }
    fun orderOf(columnKey: Any) = sortStates.firstOrNull { it.columnKey == columnKey }?.order

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn(
                key = "year",
                title = "年份",
                value = { it.year },
                sorter = compareBy { it.year },
                sorterPriority = 3,
                sortOrder = orderOf("year"),
                sortOrderControlled = true
            ),
            NativeDataTableColumn(
                key = "duration",
                title = "时长",
                value = { it.duration },
                sorter = compareBy { it.duration },
                sorterPriority = 2,
                sortOrder = orderOf("duration"),
                sortOrderControlled = true
            )
        ),
        data = data,
        onUpdateSorters = { sortStates = it }
    )
""".trimIndent()

private fun dataTableControllerCode(): String = """
    val controller = rememberNativeDataTableController()
    val scope = rememberCoroutineScope()
    var statusText by remember { mutableStateOf("等待命令") }

    NativeSpace {
        NativeButton(text = "筛选草稿") {
            controller.filters(mapOf("status" to listOf("draft")))
            controller.page(1)
            statusText = "已筛选草稿并回到第一页"
        }
        NativeButton(text = "时长降序") {
            controller.sort("duration", NativeDataTableSortOrder.Descend)
            statusText = "已按时长降序排序"
        }
        NativeButton(text = "跳到第 2 页") {
            controller.page(2)
            statusText = "已跳到第 2 页"
        }
        NativeButton(text = "滚到右下") {
            scope.launch { controller.scrollTo(left = 600, top = 400) }
            statusText = "已滚动到右下区域"
        }
        NativeButton(text = "生成 CSV") {
            val csv = controller.downloadCsv(NativeDataTableCsvOptions(fileName = "songs.csv"))
            statusText = "CSV 行数: ${'$'}{csv.lines().size}"
        }
        NativeButton(text = "清空") {
            controller.clearFilters()
            controller.clearSorter()
            controller.page(1)
            scope.launch { controller.scrollTo(left = 0, top = 0) }
            statusText = "已清空筛选、排序并回到第一页"
        }
    }
    Text(statusText)

    NativeDataTable(
        columns = columns,
        data = data,
        controller = controller,
        maxHeight = 220.dp,
        scrollX = 720.dp,
        pagination = NativeDataTablePagination(defaultPageSize = 6)
    )
""".trimIndent()

private fun dataTableGroupHeaderCode(): String = """
    val columns = listOf(
        NativeDataTableColumn<Song>(
            key = "title",
            title = "歌曲",
            value = { it.title }
        ),
        NativeDataTableColumn<Song>(
            key = "meta",
            title = "作品信息",
            children = listOf(
                NativeDataTableColumn(
                    key = "release",
                    title = "发行",
                    children = listOf(
                        NativeDataTableColumn(key = "album", title = "专辑", value = { it.album }),
                        NativeDataTableColumn(key = "year", title = "年份", value = { it.year })
                    )
                ),
                NativeDataTableColumn(key = "duration", title = "时长", value = { it.duration })
            )
        )
    )

    NativeDataTable(columns = columns, data = data, singleLine = false)
""".trimIndent()

private fun dataTableSelectionCode(): String = """
    var checkedKeys by remember { mutableStateOf(setOf<Any>()) }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Song>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
                disabled = { it.status == "archived" }
            )
        ) + columns,
        data = data,
        rowKey = { it.id },
        checkedRowKeys = checkedKeys,
        onUpdateCheckedRowKeys = { keys, rows ->
            checkedKeys = keys
        }
    )
""".trimIndent()

private fun dataTableCustomSelectCode(): String = """
    var checkedKeys by remember { mutableStateOf(emptySet<Any>()) }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Song>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                selectionOptions = listOf(
                    NativeDataTableSelectionOption(
                        label = "选择全部表格数据",
                        key = "all",
                        action = NativeDataTableSelectionAction.All
                    ),
                    NativeDataTableSelectionOption(
                        label = "取消选择全部表格数据",
                        key = "none",
                        action = NativeDataTableSelectionAction.None
                    ),
                    NativeDataTableSelectionOption(
                        label = "选中前 2 行",
                        key = "top-2",
                        onSelect = { pageData -> pageData.map { it.id }.take(2).toSet() }
                    )
                )
            )
        ) + columns,
        data = data,
        rowKey = { it.id },
        checkedRowKeys = checkedKeys,
        onUpdateCheckedRowKeys = { keys, _ -> checkedKeys = keys },
        pagination = NativeDataTablePagination(defaultPageSize = 4)
    )
""".trimIndent()

private fun dataTableExpandCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Song>(
                key = "expand",
                type = NativeDataTableColumnType.Expand,
                width = 48.dp,
                renderExpand = {
                    Text(row.description)
                }
            )
        ) + columns,
        data = data,
        rowKey = { it.id }
    )
""".trimIndent()

private fun dataTableFixedVirtualCode(): String = """
    NativeDataTable(
        columns = columnsWithFixedColumns,
        data = hugeData,
        rowKey = { it.id },
        maxHeight = 260.dp,
        scrollX = 1800.dp,
        virtualScroll = true,
        singleLine = false
    )
""".trimIndent()

private fun dataTableColumnDraggableCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Song>(
                key = "title",
                title = "歌曲",
                minWidth = 150.dp,
                resizable = true,
                value = { it.title }
            ),
            NativeDataTableColumn<Song>(
                key = "album",
                title = "专辑",
                minWidth = 150.dp,
                maxWidth = 280.dp,
                resizable = true,
                value = { it.album }
            )
        ),
        data = data,
        singleLine = false,
        onUnstableColumnResize = { column, width ->
            println("${'$'}{column.title}: ${'$'}width")
        }
    )
""".trimIndent()

private fun dataTablePaginationCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(
            defaultPageSize = 4,
            showSizePicker = true,
            pageSizes = listOf(4, 6, 8)
        )
    )
""".trimIndent()

private fun dataTablePaginationBehaviorCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        pagination = NativeDataTablePagination(defaultPage = 3, defaultPageSize = 4),
        paginationBehaviorOnFilter = NativeDataTablePaginationBehaviorOnFilter.First
    )
""".trimIndent()

private fun dataTableControlledPageFilterCode(): String = """
    var page by remember { mutableStateOf(2) }
    var statusFilter by remember { mutableStateOf<List<Any>>(listOf("published")) }

    NativeDataTable(
        columns = columns.map { column ->
            if (column.key == "status") column.copy(filterValues = statusFilter) else column
        },
        data = data,
        pagination = NativeDataTablePagination(
            page = page,
            defaultPageSize = 4,
            onUpdatePage = { page = it }
        ),
        onUpdateFilters = { filters ->
            statusFilter = filters["status"].orEmpty()
            page = 1
        }
    )
""".trimIndent()

private fun dataTableSummaryCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        summaryPlacement = NativeDataTableSummaryPlacement.Top,
        summary = { rows ->
            listOf(
                NativeDataTableSummaryCell(key = "title", text = "合计"),
                NativeDataTableSummaryCell(
                    key = "duration",
                    text = rows.sumOf { it.duration }.toString(),
                    align = NativeDataTableAlign.Right
                )
            )
        }
    )
""".trimIndent()

private fun dataTableRenderCellCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        renderCell = {
            val text = value?.toString().orEmpty()
            Text(if (text.isEmpty()) "未填写" else text)
        }
    )
""".trimIndent()

private fun dataTableRenderHeaderStyleCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn(
                key = "title",
                title = "歌曲",
                value = { it.title },
                renderHeader = {
                    NativeTooltip(tooltip = "自定义列头") {
                        Text("歌曲", fontWeight = FontWeight.SemiBold)
                    }
                }
            ),
            NativeDataTableColumn(
                key = "year",
                title = "年份",
                value = { it.year },
                cellStyle = { row, _ ->
                    NativeDataTableCellStyle(
                        textColor = if (row.year >= 2020) palette.success else palette.textMuted
                    )
                }
            )
        ),
        data = data,
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                backgroundColor = if (row.status == "archived") palette.error.copy(alpha = 0.06f) else null
            )
        }
    )
""".trimIndent()

private fun dataTableTreeCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<TreeRow>(
                key = "name",
                title = "名称",
                tree = true,
                value = { it.label }
            )
        ),
        data = tree,
        rowKey = { it.id },
        children = { it.children },
        defaultExpandAll = true
    )
""".trimIndent()

private fun dataTableEditableCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Song>(
                key = "title",
                title = "歌曲",
                render = {
                    NativeTextField(
                        value = row.title,
                        onValueChange = { next ->
                            data = data.toMutableList().also { it[rowIndex] = row.copy(title = next) }
                        }
                    )
                }
            )
        ),
        data = data
    )
""".trimIndent()

private fun dataTableContextMenuCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                onContextMenu = { scope ->
                    menuState = scope.x to scope.y
                    contextRow = row
                }
            )
        }
    )

    NativeDropdown(trigger = NativeDropdownTrigger.Manual, x = x, y = y, show = true, options = options)
""".trimIndent()

private fun dataTableThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    dataTable = { tokens ->
                        tokens.copy(
                            borderRadius = 7.dp,
                            thColor = Color(0xFFEFF8F2),
                            tdColorHover = Color(0xFFF1FAF4)
                        )
                    }
                )
            )
        )
    ) {
        NativeDataTable(columns = columns, data = data)
    }
""".trimIndent()
