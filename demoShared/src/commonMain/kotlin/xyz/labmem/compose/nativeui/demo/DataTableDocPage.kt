package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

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
private fun mergeRowColumns(
    includeActions: Boolean = false,
): List<NativeDataTableColumn<DataTableMergeRow>> {
    val base = listOf(
        NativeDataTableColumn<DataTableMergeRow>(
            key = "name",
            title = "Name",
            minWidth = 150.dp,
            value = { it.name },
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
        ),
        NativeDataTableColumn(
            key = "tags",
            title = "Tags",
            minWidth = 170.dp,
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
    )
    return if (!includeActions) {
        base
    } else {
        base + NativeDataTableColumn(
            key = "actions",
            title = "Action",
            width = 118.dp,
            align = NativeDataTableAlign.Center,
            render = {
                NativeButton(
                    text = dataTableMessage("samples.sendEmail", "发送邮件"),
                    size = NativeSize.Small,
                    onClick = {},
                )
            },
        )
    }
}

@Composable
fun DataTablePageAdvanced(onPushMessage: (NativeMessageItem) -> Unit) {
    val demoCards = listOf(
        dataTableCard("basic", "基础用法", "使用列定义和数据直接渲染表格。", dataTableBasicCode()) {
            DataTableBasicDemo()
        },
        dataTableCard("empty", "空表格", "空数据使用 Empty，loading 会在表格内容上方显示遮罩。", dataTableEmptyCode()) {
            DataTableEmptyDemo()
        },
        dataTableCard("border", "边框与分隔线", "展示外框、列线、行线，以及固定高度表体的末行边框。", dataTableBorderCode()) {
            DataTableBorderDemo()
        },
        dataTableCard("size", "尺寸", "Small、Medium、Large 三种尺寸对齐 Naive UI。", dataTableSizeCode()) {
            DataTableSizeDemo()
        },
        dataTableCard("rowProps", "自定义行属性", "rowProps 在 Compose 中映射为行 Modifier、整行短点击和右键回调；默认文本仍可拖动选择。", dataTableRowPropsCode()) {
            DataTableRowPropsDemo(onPushMessage)
        },
        dataTableCard("rowActivation", "行激活与子控件仲裁", "对比普通行点击、selection 与子按钮的 onRowClick / onRowActivation；子控件消费会显式报告 consumedByChild。", dataTableRowActivationCode()) {
            DataTableRowActivationDemo()
        },
        dataTableCard("mergeCell", "合并单元格", "通过 titleColSpan、colSpan 和 rowSpan 控制表头与单元格合并。", dataTableMergeCellCode()) {
            DataTableMergeCellDemo()
        },
        dataTableCard("filterSorter", "筛选与排序", "本地数据默认在组件内部完成筛选和排序；remote=true 时只发出状态。", dataTableFilterSorterCode()) {
            DataTableFilterSorterDemo()
        },
        dataTableCard("pagination", "完整 Pagination 委托", "Data Table 透传 prefix、suffix、prev、next、goto、label、响应式、展示顺序和强类型 page-size 选项。", dataTablePaginationCode()) {
            DataTablePaginationDemo()
        },
        dataTableCard("paginationBehavior", "过滤后页面状态", "paginationBehaviorOnFilter 可控制筛选后回首页或保留当前页并夹到最后一页。", dataTablePaginationBehaviorCode()) {
            DataTablePaginationBehaviorDemo()
        },
        dataTableCard("multipleSorter", "多列排序", "sorterPriority 支持多列排序，优先级越高越先比较。", dataTableMultipleSorterCode()) {
            DataTableMultipleSorterDemo()
        },
        dataTableCard("customSorter", "自定义排序", "customNextSortOrder 可以定制排序状态切换顺序。", dataTableCustomSorterCode()) {
            DataTableCustomSorterDemo()
        },
        dataTableCard("columnDraggable", "列宽拖拽", "resizable 列可以在表头拖动，minWidth 和 maxWidth 会限制宽度。", dataTableColumnDraggableCode()) {
            DataTableColumnDraggableDemo(onPushMessage)
        },
        dataTableCard("selection", "选中行", "支持多选和受控 checkedRowKeys，禁用行不参与全选。", dataTableSelectionCode()) {
            DataTableSelectionDemo(onPushMessage)
        },
        dataTableCard("selectSingle", "选中行（单选）", "selectionMode=Single 时选择列渲染单选按钮。", dataTableSelectSingleCode()) {
            DataTableSelectSingleDemo()
        },
        dataTableCard("customSelect", "自定义选择项菜单", "选择列可以配置头部下拉菜单，快速选中当前页特定行。", dataTableCustomSelectCode()) {
            DataTableCustomSelectDemo()
        },
        dataTableCard("groupHeader", "表头分组", "children 列会渲染为多层表头，父级表头按叶子列宽度跨列。", dataTableGroupHeaderCode()) {
            DataTableGroupHeaderDemo()
        },
        dataTableCard("controlledPage", "受控的分页", "分页 page 和 pageSize 可以由外部状态接管。", dataTableControlledPageCode()) {
            DataTableControlledPageDemo()
        },
        dataTableCard("controlledFilter", "受控的过滤器", "列 filterValues 与 onUpdateFilters 可以组合成受控过滤器。", dataTableControlledFilterCode()) {
            DataTableControlledFilterDemo()
        },
        dataTableCard("controlledSorter", "受控排序", "sortOrderControlled 与 onUpdateSorter 组成受控排序，外部状态负责切换和清空。", dataTableControlledSorterCode()) {
            DataTableControlledSorterDemo()
        },
        dataTableCard("controlledMultipleSorter", "受控多列排序", "多个受控排序列可以通过 onUpdateSorters 同步外部状态。", dataTableControlledMultipleSorterCode()) {
            DataTableControlledMultipleSorterDemo()
        },
        dataTableCard("fixedHeader", "固定头部", "设置 maxHeight 后表头固定，表体独立滚动。", dataTableFixedHeaderCode()) {
            DataTableFixedHeaderDemo()
        },
        dataTableCard("fixedHeaderColumn", "固定头部和列", "固定列和分组表头按表体有效 viewport 贴边；纵向滚动条会自动避让，Left/Right 始终表示物理方向。", dataTableFixedHeaderColumnCode()) {
            DataTableFixedHeaderColumnDemo()
        },
        dataTableCard("summary", "总结栏", "summary 根据当前展示数据生成汇总行。", dataTableSummaryCode()) {
            DataTableSummaryDemo()
        },
        dataTableCard("ellipsis", "省略", "column.ellipsis 会在单元格内使用 NativePerformantEllipsis，降低大表首屏的测量与状态开销。", dataTableEllipsisCode()) {
            DataTableEllipsisDemo()
        },
        dataTableCard("ellipsisTooltip", "带提示的省略", "ellipsisTooltip 会在内容溢出时显示 tooltip。", dataTableEllipsisTooltipCode()) {
            DataTableEllipsisTooltipDemo()
        },
        dataTableCard("expand", "可展开", "使用 expand 列渲染展开内容。", dataTableExpandCode()) {
            DataTableExpandDemo()
        },
        dataTableCard("renderHeader", "自定义表头", "renderHeader 可组合 Tooltip、图标或自定义标题内容。", dataTableRenderHeaderCode()) {
            DataTableRenderHeaderDemo()
        },
        dataTableCard("customStyle", "自定义样式", "rowProps 与 cellStyle 可以表达行背景和单元格文本样式。", dataTableCustomStyleCode()) {
            DataTableCustomStyleDemo()
        },
        dataTableCard("ajaxUsage", "异步", "remote=true 时分页、筛选、排序由外部数据请求驱动。", dataTableAjaxUsageCode()) {
            DataTableAjaxUsageDemo()
        },
        dataTableCard("virtual", "大量数据", "virtualScroll 用于大量行；与 Naive 一样，开启后 rowSpan 不生效。", dataTableVirtualCode()) {
            DataTableVirtualDemo()
        },
        dataTableCard("virtualX", "大量数据（行和列）", "virtualScrollX 只组合可视区与 overscan 内的普通列，并始终保留左右 fixed 列；virtualScrollHeader 可进一步虚拟化表头。", dataTableVirtualXCode()) {
            DataTableVirtualXDemo()
        },
        dataTableCard("customFilterMenu", "自定义图标", "可自定义筛选图标、筛选菜单、排序图标和展开图标。", dataTableCustomFilterMenuCode()) {
            DataTableCustomFilterMenuDemo()
        },
        dataTableCard("tree", "树型数据", "children 函数和 tree 列可以展示层级数据，defaultExpandAll 默认展开。", dataTableTreeCode()) {
            DataTableTreeDemo()
        },
        dataTableCard("flexHeight", "弹性高度", "Compose 侧用 Modifier.weight 与 maxHeight 表达弹性区域中的固定头列表格。", dataTableFlexHeightCode()) {
            DataTableFlexHeightDemo()
        },
        dataTableCard("striped", "条纹", "striped=true 时表体使用斑马纹。", dataTableStripedCode()) {
            DataTableStripedDemo()
        },
        dataTableCard("simpleEditable", "简单的可编辑表格", "render 中组合 NativeTextField 即可构建可编辑单元格。", dataTableEditableCode()) {
            DataTableEditableDemo()
        },
        dataTableCard("switchableEditable", "可切换的可编辑表格", "在展示和编辑状态间切换，编辑完成后写回行数据。", dataTableSwitchableEditableCode()) {
            DataTableSwitchableEditableDemo()
        },
        dataTableCard("contextMenu", "右键菜单", "rowProps 的 onContextMenu 可与 NativeDropdown 手动定位模式组合；触屏端应另提供操作列或普通点击入口。", dataTableContextMenuCode()) {
            DataTableContextMenuDemo(onPushMessage)
        },
        dataTableCard("asyncExpand", "异步展开树形数据", "onLoad 可以在展开时填充子节点数据。", dataTableAsyncExpandCode()) {
            DataTableAsyncExpandDemo()
        },
        dataTableCard("renderCell", "自定义单元格", "renderCell 可统一处理没有列级 render 的空值展示。", dataTableRenderCellCode()) {
            DataTableRenderCellDemo()
        },
        dataTableCard("exportCsv", "导出 CSV", "controller.downloadCsv() 在三端返回 CSV 字符串，由调用方决定保存、分享或上传。", dataTableExportCsvCode()) {
            DataTableExportCsvDemo(onPushMessage)
        },
        dataTableCard("controller", "命令式控制", "controller 暴露 filter、sort、page、scrollTo 和 downloadCsv，适合工具栏控制。", dataTableControllerCode()) {
            DataTableControllerDemo(onPushMessage)
        },
        dataTableCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.dataTable 覆盖表头、边框、hover 与加载色。", dataTableThemeCode()) {
            DataTableThemeDemo()
        },
    )

    DocLazyPage(
        estimatedItemSize = 620.dp,
        estimatedItemSizeForContentType = { contentType ->
            when (contentType) {
                "page-header" -> 104.dp
                "demo-card-section-header" -> 56.dp
                "demo-card" -> 660.dp
                "api-section-large" -> 2800.dp
                "api-section-medium" -> 1600.dp
                else -> Dp.Unspecified
            }
        },
        lazyCacheAhead = 1800.dp,
        lazyCacheBehind = 900.dp,
        rightNavigation = true,
    ) {
        item(key = "data-table.header", contentType = "page-header") {
            DocPageHeader(
                title = "数据表格 Data Table",
                subtitle = "表格不只是把内容排成行列，还要能排序、筛选、选择和分页。",
            )
        }

        demoCardsSection(
            key = "data-table.demos",
            title = "演示",
            cards = demoCards,
        )

        item(
            key = "data-table.props",
            contentType = "api-section-large",
            anchor = DocLazyPageAnchorSpec(
                id = "api-data-table-props",
                title = "DataTable Props",
                titleKey = dataTableApiSectionKey("props"),
                kind = DocPageAnchorKind.Api,
            ),
        ) {
            DataTablePropsApiSection()
        }

        item(
            key = "data-table.usage",
            contentType = "api-section-medium",
            anchor = DocLazyPageAnchorSpec(
                id = "api-data-table-usage",
                title = "Column / Pagination / Methods / Differences",
                titleKey = dataTableApiSectionKey("usage"),
                kind = DocPageAnchorKind.Api,
            ),
        ) {
            DataTableUsageApiSection()
        }
    }
}

@Composable
private fun DataTablePropsApiSection() {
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
            dataTableApiRow("props", "lastRowBordered", "lastRowBordered", "Boolean", "false", "是否绘制最后一条数据行的底部分割线；固定高度表体可用它标记数据区边界。"),
            dataTableApiRow("props", "singleLine", "singleLine", "Boolean", "true", "是否隐藏列之间的竖线。"),
            dataTableApiRow("props", "singleColumn", "singleColumn", "Boolean", "false", "是否隐藏行之间的横线。"),
            dataTableApiRow("props", "striped", "striped", "Boolean", "false", "是否显示斑马纹。"),
            dataTableApiRow("props", "remote", "remote", "Boolean", "false", "远程模式下不做本地排序、筛选和分页切片，只更新状态并触发回调。"),
            dataTableApiRow("props", "loading", "loading", "Boolean", "false", "是否显示加载遮罩。"),
            dataTableApiRow("props", "minHeight", "minHeight", "Dp?", "null", "设置表体最小高度。"),
            dataTableApiRow("props", "maxHeight", "maxHeight", "Dp?", "null", "限制表体最大高度，超出后垂直滚动。"),
            dataTableApiRow("props", "scrollX", "scrollX", "Dp?", "null", "横向滚动内容宽度；固定列或很多列时建议设置。"),
            dataTableApiRow("props", "virtualScroll", "virtualScroll", "Boolean", "false", "使用 LazyColumn 渲染大量行；与 Naive 一样不建议和 rowSpan 同时使用。"),
            dataTableApiRow("props", "virtualScrollX", "virtualScrollX", "Boolean", "false", "按横向 viewport 裁剪普通表体列，并保留半屏 overscan 与所有 fixed 列；需为列提供稳定宽度并设置 scrollX。"),
            dataTableApiRow("props", "virtualScrollHeader", "virtualScrollHeader", "Boolean", "false", "仅在 virtualScrollX=true 时虚拟化表头；开启后按单层叶子列渲染，分组 colSpan/rowSpan 不生效；关闭时仍完整渲染分组表头。"),
            dataTableApiRow("props", "headerHeight", "headerHeight", "Dp?", "null", "自定义表头行高；未设置时跟随当前 size 的行高。"),
            dataTableApiRow("props", "minRowHeight", "minRowHeight", "Dp?", "null", "设置数据行最小高度；未设置时跟随当前 size 的行高。"),
            dataTableApiRow("props", "heightForRow", "heightForRow", "((T, Int) -> Dp)?", "null", "按行返回高度；最终高度不会低于 minRowHeight 或默认行高。"),
            dataTableApiRow("props", "pagination", "pagination", "NativeDataTablePagination?", "null", "分页配置；null 表示不分页。"),
            dataTableApiRow("props", "paginateSinglePage", "paginateSinglePage", "Boolean", "true", "只有一页时是否仍显示分页条。"),
            dataTableApiRow("props", "children", "children", "(T) -> List<T>", "emptyList", "树型数据的子节点读取函数。"),
            dataTableApiRow("props", "indent", "indent", "Dp", "16.dp", "树型数据每一层缩进。"),
            dataTableApiRow("props", "cascade", "cascade", "Boolean", "true", "树型选择时是否级联子节点。"),
            dataTableApiRow("props", "paginationBehaviorOnFilter", "paginationBehaviorOnFilter", "NativeDataTablePaginationBehaviorOnFilter", "Current", "筛选后分页停留策略：保留当前页并夹到最后一页，或回到第一页。"),
            dataTableApiRow("props", "checkedRowKeys", "checkedRowKeys", "Set<Any>?", "null", "受控选中行 key。"),
            dataTableApiRow("props", "defaultCheckedRowKeys", "defaultCheckedRowKeys", "Set<Any>", "emptySet", "非受控模式下默认选中的行 key。"),
            dataTableApiRow("props", "selectionMode", "selectionMode", "NativeDataTableSelectionMode", "Multiple", "选择列模式；Multiple 渲染复选框，Single 渲染单选按钮。"),
            dataTableApiRow("props", "expandedRowKeys", "expandedRowKeys", "Set<Any>?", "null", "受控展开行 key。"),
            dataTableApiRow("props", "defaultExpandedRowKeys", "defaultExpandedRowKeys", "Set<Any>", "emptySet", "非受控模式下默认展开的行 key。"),
            dataTableApiRow("props", "defaultExpandAll", "defaultExpandAll", "Boolean", "false", "是否默认展开全部已有树节点；异步展开时建议受控管理。"),
            dataTableApiRow("props", "stickyExpandedRows", "stickyExpandedRows", "Boolean", "false", "展开行内容是否在横向滚动时保持独立层级。"),
            dataTableApiRow("props", "summary", "summary", "(List<T>) -> List<NativeDataTableSummaryCell>", "null", "根据当前展示数据生成汇总行。"),
            dataTableApiRow("props", "summaryPlacement", "summaryPlacement", "NativeDataTableSummaryPlacement", "Bottom", "汇总行显示在表头下方或表体下方。"),
            dataTableApiRow("props", "empty", "empty", "@Composable () -> Unit", "null", "自定义空状态内容；默认使用 NativeEmpty。"),
            dataTableApiRow("props", "renderCell", "renderCell", "@Composable NativeDataTableCellScope<T>.() -> Unit", "null", "全局单元格渲染；列级 render 优先。"),
            dataTableApiRow("props", "loadingContent", "loadingContent", "@Composable () -> Unit", "null", "自定义加载遮罩内容。"),
            dataTableApiRow("props", "renderExpandIcon", "renderExpandIcon", "@Composable NativeDataTableExpandIconScope<T>.() -> Unit", "null", "自定义展开按钮图标。"),
            dataTableApiRow("props", "rowProps", "rowProps", "(T, Int) -> NativeDataTableRowProps<T>", "null", "Compose 版 row-props，提供行 Modifier、背景、整行短点击和右键菜单回调；默认文本可拖选，触屏/触控笔短点击带按压反馈。"),
            dataTableApiRow("props", "rowModifier", "rowModifier", "(T, Int) -> Modifier", "null", "按行追加 Modifier，适合补充测试 tag、语义或布局修饰。"),
            dataTableApiRow("props", "controller", "controller", "NativeDataTableController?", "null", "命令式控制器，支持清理筛选/排序、跳页、排序、滚动、替换筛选和生成 CSV。"),
            dataTableApiRow("props", "getCsvCell", "getCsvCell / getCsvHeader", "lambda", "null", "自定义 controller.downloadCsv() 生成的 CSV 单元格和表头文本。"),
            dataTableApiRow("props", "style", "style", "NativeDataTableStyle", "NativeDataTableStyle()", "为 root/table/header/headerCell/body/row/cell/selection/expand/expandedRow/summary/loading/empty/pagination 提供单实例状态样式。"),
            dataTableApiRow("props", "interactions", "interactions", "NativeDataTableInteractions", "NativeDataTableInteractions()", "为固定或重复 part 绑定 click、double click、context、long press、hover 与 focus；row/cell 使用稳定 key 身份。"),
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
            dataTableApiRow("props", "onLoad", "onLoad", "(T) -> Unit", "null", "异步展开树节点时触发；Compose 侧通过外部状态写回子节点。"),
            dataTableApiRow("props", "onRowClick", "onRowClick", "(T) -> Unit", "null", "短点击数据行任意非独占子控件区域时触发；拖选文本以及 selection/expand 控件不会触发行点击。"),
            dataTableApiRow("props", "onRowActivation", "onRowActivation", "(NativeDataTableRowActivation<T>) -> Unit", "null", "观察普通行激活和子控件消费，包含稳定 rowKey、rowIndex、sourceColumnKey、consumedByChild 与指针事件。"),
        ),
    )
}

@Composable
private fun DataTableUsageApiSection() {
    DocApiSection(
        title = "Column / Pagination / Methods / Differences",
        titleKey = dataTableApiSectionKey("usage"),
        rows = listOf(
            dataTableApiRow("usage", "columnType", "NativeDataTableColumn.type", "Default / Selection / Expand", "Default", "列类型；选择列渲染复选框/单选框，展开列渲染展开按钮。"),
            dataTableApiRow("usage", "columnValue", "NativeDataTableColumn.value", "(T) -> Any?", "{ null }", "默认文本值，也用于内置筛选的等值判断。"),
            dataTableApiRow("usage", "columnAlign", "align / titleAlign", "Left / Center / Right", "Left / null", "正文默认左对齐；表头默认继承 align，也可用 titleAlign 单独设置。"),
            dataTableApiRow("usage", "columnRender", "render / renderHeader / renderExpand", "@Composable scope.() -> Unit", "null", "对应 Naive 的 render、render-header 和 render-expand。"),
            dataTableApiRow("usage", "ellipsisTooltip", "ellipsis / ellipsisTooltip", "Boolean", "false", "单元格文本省略和溢出 tooltip；内部使用 NativePerformantEllipsis，指针平台首次 hover 后才启用完整测量。"),
            dataTableApiRow("usage", "columnChildren", "children", "List<NativeDataTableColumn<T>>", "empty", "用于表头分组；叶子列参与数据渲染。"),
            dataTableApiRow("usage", "columnLayout", "width / minWidth / maxWidth / fixed / resizable", "Dp / Boolean", "-", "列宽、固定列和可拖拽宽度配置；固定列需要配合 scrollX，分组父列与叶子列使用相同 fixed，Left/Right 始终表示物理方向。"),
            dataTableApiRow("usage", "columnMerge", "titleColSpan / colSpan / rowSpan", "Int / lambda", "1", "表头和单元格合并；virtualScroll 或 virtualScrollX 下 rowSpan 不生效，虚拟表头也不保留分组 span。"),
            dataTableApiRow("usage", "columnStyle", "cellModifier / cellStyle", "lambda", "null", "Compose 版 className/cellProps，用 Modifier 和 NativeDataTableCellStyle 表达。"),
            dataTableApiRow("usage", "columnDisabled", "disabled", "(T) -> Boolean", "null", "选择列禁用单行选择，禁用行不参与当前页全选。"),
            dataTableApiRow("usage", "selectionOptions", "selectionOptions", "List<NativeDataTableSelectionOption<T>>", "empty", "选择列头部下拉菜单；内置 All/None 作用于筛选后的完整树并包含折叠子节点，自定义 onSelect 接收当前页数据。"),
            dataTableApiRow("usage", "treeStateRows", "checked/expanded callback rows", "List<T>", "-", "回调 rows 会按原始树顺序包含匹配的折叠子节点，不只返回顶层 data。"),
            dataTableApiRow("usage", "loadingGuard", "loading", "Boolean", "false", "对齐 Naive，loading 时选择、全选、选择菜单和展开操作不更新状态，只显示加载遮罩。"),
            dataTableApiRow("usage", "sorter", "sorter / defaultSortOrder / sorterPriority", "Comparator<T>? / order / Int?", "null", "本地排序比较器、默认排序和多列排序优先级；priority 大于 0 时参与多列排序。"),
            dataTableApiRow("usage", "customNextSortOrder", "customNextSortOrder", "(NativeDataTableSortOrder?) -> NativeDataTableSortOrder?", "null", "自定义点击表头时排序状态的切换顺序。"),
            dataTableApiRow("usage", "sortOrderControlled", "sortOrderControlled", "Boolean", "false", "把列标记为受控排序列，用来表达 Naive sortOrder=false 的清空但受控状态。"),
            dataTableApiRow("usage", "filter", "filterOptions / filter / filterMode", "List / ((Any, T) -> Boolean)? / Or|And", "empty / null / Or", "筛选菜单选项与本地筛选函数；filterMultiple 控制单选或多选，filterMode 控制同列多选为或/与。"),
            dataTableApiRow("usage", "customFilterHooks", "renderFilterIcon / renderFilterMenu / renderSorterIcon", "@Composable lambda", "null", "自定义筛选图标、筛选菜单和排序图标，对应 Naive 的自定义图标 demo。"),
            dataTableApiRow("usage", "renderScopes", "header/filter/sorter scopes", "typed scope", "-", "表头 scope 提供列、排序和筛选值；筛选图标提供 active/show；菜单提供 values/setValues/hide；排序图标提供 order。"),
            dataTableApiRow("usage", "pagination", "NativeDataTablePagination", "NativePagination 全部公开配置 + layout", "-", "Data Table 完整透传 Pagination 的 slots、响应式、展示顺序、size options、样式与交互；额外提供分页栏对齐、间距、上边距和宽度配置。"),
            dataTableApiRow("usage", "controller", "NativeDataTableController", "clearFilters / filters / clearSorter / page / sort / scrollTo / downloadCsv", "-", "命令式控制器，同时可读取 filters、sorter、sorters 和 page，可滚动表体并返回 CSV 字符串。"),
            dataTableApiRow("usage", "controllerSort", "controller.sort", "(columnKey, order = Ascend)", "-", "只接受普通且声明 sortable 或 sorter 的列；未知、选择、展开和不可排序列为 no-op，null 清除该列排序。"),
            dataTableApiRow("usage", "controllerOwnership", "controller ownership", "one active table", "-", "一个 controller 只绑定一个活动表格；状态变化不会反复拆装 action，释放旧表格只清理自己安装的回调。"),
            dataTableApiRow("usage", "scrollUnits", "scrollTo / onScroll", "Int physical pixels", "-", "left/top 和 onScroll 的横纵坐标都是物理像素；虚拟模式按真实逐行高度换算 Lazy index/offset，null 轴保持当前位置，负值夹到 0。"),
            dataTableApiRow("usage", "remote", "remote", "Boolean", "false", "开启后分页、排序和筛选都由调用方处理，组件只同步状态和渲染传入数据。"),
            dataTableApiRow("usage", "virtualXDifference", "virtualScrollX", "Boolean", "false", "与 Naive 一致裁剪横向表体列；Compose 首帧 viewport 未测量时先渲染全部列，之后按窗口收敛。虚拟表头退化为单层叶子列。"),
            dataTableApiRow("usage", "flexHeightDifference", "flexHeight", "Compose layout", "-", "Naive 的 flex-height 用 CSS 高度；Compose 侧用外层固定高度、Modifier.weight 和 maxHeight 组合表达。"),
            dataTableApiRow("usage", "csvDownload", "downloadCsv", "String", "-", "三端都返回 RFC 4180 风格 CSV 字符串，不直接创建文件；keepOriginalData=false 导出当前展示页，true 导出原始输入数据。"),
            dataTableApiRow("usage", "csvOptions", "NativeDataTableCsvOptions", "fileName / keepOriginalData", "data.csv / false", "fileName 为 Naive 兼容元数据，返回字符串时不参与内容；调用方保存时自行使用该名称。"),
            dataTableApiRow("usage", "rowInteraction", "row click / feedback", "pointer", "-", "短距离主键释放触发行点击，拖动交给文本选择或滚动；Touch、Stylus、Eraser 不依赖鼠标 button state，Mouse 只接受主键。"),
            dataTableApiRow("usage", "customization", "NativeDataTablePartScope", "part / rowKey / columnKey / rowIndex", "-", "公开 anatomy 共 14 个 part；row 以 rowKey 标识，cell/selection/expand 以 rowKey + columnKey 标识，虚拟行列不会改变 identity。"),
            dataTableApiRow("usage", "customizationOrder", "interaction order", "built-in -> rowProps/onRowClick -> part -> root", "-", "consume() 只停止 part 到 root，不撤销已经完成的选择、展开、排序、筛选或兼容回调；selection/expand 不额外触发行点击。"),
            dataTableApiRow("usage", "customizationLoading", "loading interaction", "disabled", "-", "loading 时不派发操作类 part/root 事件；hover/focus 只作为状态观察，加载遮罩拥有独立 loading part。"),
            dataTableApiRow("usage", "contextMenu", "onContextMenu", "secondary pointer", "-", "只由鼠标/外接指针右键触发，x/y 是窗口物理像素；Android 触摸长按不会隐式映射，需提供操作列或普通点击菜单。"),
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
private fun DataTableBorderDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeDataTable(
            columns = mergeRowColumns(includeActions = true),
            data = DataTableMergeRows,
            rowKey = { it.key },
            bordered = false,
            singleLine = false,
            pagination = NativeDataTablePagination(defaultPageSize = 10),
        )
        NativeDataTable(
            columns = mergeRowColumns(includeActions = true),
            data = DataTableMergeRows,
            rowKey = { it.key },
            bordered = false,
            pagination = NativeDataTablePagination(defaultPageSize = 10),
        )
        NativeDataTable(
            columns = mergeRowColumns(includeActions = true),
            data = DataTableMergeRows,
            rowKey = { it.key },
            bordered = false,
            singleLine = false,
            singleColumn = true,
            pagination = NativeDataTablePagination(defaultPageSize = 10),
        )
        NativeDataTable(
            columns = mergeRowColumns(includeActions = true),
            data = DataTableMergeRows.take(1),
            rowKey = { it.key },
            lastRowBordered = true,
            singleLine = false,
            minHeight = 140.dp,
            maxHeight = 140.dp,
        )
    }
}

@Composable
private fun DataTableSizeDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeDataTable(
            columns = mergeRowColumns(includeActions = true),
            data = DataTableMergeRows,
            rowKey = { it.key },
            size = NativeSize.Small,
            pagination = NativeDataTablePagination(defaultPageSize = 10),
        )
        NativeDataTable(
            columns = mergeRowColumns(includeActions = true),
            data = DataTableMergeRows,
            rowKey = { it.key },
            size = NativeSize.Large,
            pagination = NativeDataTablePagination(defaultPageSize = 10),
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
private fun DataTableRowActivationDemo() {
    val readyText = dataTableMessage("samples.notTriggered", "尚未触发")
    val rowClickLabel = dataTableMessage("samples.rowClick", "onRowClick")
    val rowActivationLabel = dataTableMessage("samples.rowActivation", "onRowActivation")
    val childActionLabel = dataTableMessage("samples.childAction", "子按钮")
    var checkedKeys by remember { mutableStateOf(emptySet<Any>()) }
    var rowClickText by remember(readyText) { mutableStateOf(readyText) }
    var rowActivationText by remember(readyText) { mutableStateOf(readyText) }
    var childActionText by remember(readyText) { mutableStateOf(readyText) }
    val columns = listOf(
        NativeDataTableColumn<DataTableSong>(
            key = "selection",
            type = NativeDataTableColumnType.Selection,
            width = 48.dp,
        ),
    ) + songColumns() + NativeDataTableColumn(
        key = "actions",
        title = dataTableMessage("samples.action", "操作"),
        width = 96.dp,
        align = NativeDataTableAlign.Center,
        render = {
            NativeButton(
                text = dataTableMessage("samples.play", "播放"),
                size = NativeSize.Small,
                onClick = { childActionText = row.title },
            )
        },
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$rowClickLabel: $rowClickText", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        Text("$rowActivationLabel: $rowActivationText", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        Text("$childActionLabel: $childActionText", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        NativeDataTable(
            columns = columns,
            data = DataTableSongs.take(4),
            rowKey = { it.id },
            scrollX = 790.dp,
            checkedRowKeys = checkedKeys,
            onUpdateCheckedRowKeys = { keys, _ -> checkedKeys = keys },
            onRowClick = { row -> rowClickText = "key=${row.id}, ${row.title}" },
            onRowActivation = { activation ->
                val window = activation.pointer.positionInWindow
                rowActivationText = buildString {
                    append("key=${activation.rowKey}, index=${activation.rowIndex}, column=${activation.sourceColumnKey}")
                    append(", consumed=${activation.consumedByChild}")
                    append(", window=")
                    if (window == null) append("-") else append("${window.x.toInt()},${window.y.toInt()}")
                }
            },
        )
    }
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
    }
}

@Composable
private fun DataTableSelectSingleDemo() {
    var checkedKeys by remember { mutableStateOf(setOf<Any>(4)) }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
                disabled = { it.name == "Edward King 3" },
            ),
            NativeDataTableColumn(
                key = "name",
                title = "Name",
                minWidth = 180.dp,
                value = { it.name },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 90.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 220.dp,
                value = { it.address },
            ),
        ),
        data = DataTableFixedRows,
        rowKey = { it.key },
        checkedRowKeys = checkedKeys,
        selectionMode = NativeDataTableSelectionMode.Single,
        onUpdateCheckedRowKeys = { keys, _ -> checkedKeys = keys },
        pagination = NativeDataTablePagination(defaultPageSize = 6),
    )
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

private data class DataTableFixedRow(
    val key: Int,
    val name: String,
    val age: Int,
    val address: String,
)

private data class DataTableResizeSong(
    val no: Int,
    val title: String,
    val length: String,
)

private val DataTableFixedRows = List(46) { index ->
    DataTableFixedRow(
        key = index,
        name = "Edward King $index",
        age = 32,
        address = "London, Park Lane no. $index",
    )
}

private val DataTableResizeSongs = listOf(
    DataTableResizeSong(3, "Wonderwall", "4:18"),
    DataTableResizeSong(4, "Don't Look Back in Anger", "4:48"),
    DataTableResizeSong(12, "Champagne Supernova", "7:27"),
)

@Composable
private fun dataTableFixedColumns(): List<NativeDataTableColumn<DataTableFixedRow>> {
    return buildList {
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
                fixed = NativeDataTableFixed.Left,
            ),
        )
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "name",
                title = "Name",
                width = 200.dp,
                fixed = NativeDataTableFixed.Left,
                value = { it.name },
            ),
        )
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "age",
                title = "Age",
                width = 100.dp,
                fixed = NativeDataTableFixed.Left,
                align = NativeDataTableAlign.Right,
                value = { it.age },
            ),
        )
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "row",
                title = "Row",
                minWidth = 220.dp,
                value = { "row ${it.key}" },
            ),
        )
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "row1",
                title = "Row1",
                minWidth = 220.dp,
                value = { "row ${it.key}" },
            ),
        )
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "row2",
                title = "Row2",
                width = 100.dp,
                fixed = NativeDataTableFixed.Right,
                value = { "row ${it.key}" },
            ),
        )
        add(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "address",
                title = "Address",
                width = 200.dp,
                fixed = NativeDataTableFixed.Right,
                value = { it.address },
            ),
        )
    }
}

@Composable
private fun DataTableFixedHeaderColumnDemo() {
    NativeDataTable(
        columns = dataTableFixedColumns().let { columns ->
            columns.dropLast(2) + NativeDataTableColumn(
                key = "right-fixed-group",
                title = "Details",
                fixed = NativeDataTableFixed.Right,
                children = columns.takeLast(2),
            )
        },
        data = DataTableFixedRows,
        rowKey = { it.key },
        maxHeight = 250.dp,
        scrollX = 1800.dp,
        pagination = NativeDataTablePagination(defaultPageSize = 10),
    )
}

@Composable
private fun DataTableFixedHeaderDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "name",
                title = "Name",
                minWidth = 180.dp,
                value = { it.name },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 90.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 240.dp,
                value = { it.address },
            ),
        ),
        data = DataTableFixedRows,
        rowKey = { it.key },
        maxHeight = 250.dp,
        pagination = NativeDataTablePagination(defaultPageSize = 15),
    )
}

@Composable
private fun DataTableVirtualDemo() {
    NativeDataTable(
        columns = dataTableFixedColumns(),
        data = List(5000) { index ->
            DataTableFixedRow(
                key = index,
                name = "Edward King $index",
                age = 32,
                address = "London, Park Lane no. $index",
            )
        },
        rowKey = { it.key },
        maxHeight = 250.dp,
        scrollX = 1800.dp,
        virtualScroll = true,
    )
}

private data class DataTableRemoteRow(
    val column1: Int,
    val column2: Int,
    val column3: String,
)

@Composable
private fun DataTableAjaxUsageDemo() {
    val allData = remember {
        List(987) { index ->
            DataTableRemoteRow(
                column1 = index,
                column2 = (index % 2) + 1,
                column3 = "a$index",
            )
        }
    }
    var page by remember { mutableStateOf(1) }
    var pageSize by remember { mutableStateOf(10) }
    var order by remember { mutableStateOf<NativeDataTableSortOrder?>(NativeDataTableSortOrder.Ascend) }
    var filterValues by remember { mutableStateOf<List<Any>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var rows by remember { mutableStateOf(emptyList<DataTableRemoteRow>()) }
    var itemCount by remember { mutableStateOf(0) }
    LaunchedEffect(page, pageSize, order, filterValues, allData) {
        loading = true
        delay(300)
        val ordered = when (order) {
            NativeDataTableSortOrder.Descend -> allData.asReversed()
            else -> allData
        }
        val filtered = if (filterValues.isEmpty()) {
            ordered
        } else {
            ordered.filter { row -> row.column2 in filterValues }
        }
        itemCount = filtered.size
        rows = filtered.drop((page - 1) * pageSize).take(pageSize)
        loading = false
    }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableRemoteRow>(
                key = "column1",
                title = "column1",
                width = 120.dp,
                value = { it.column1 },
                sortable = true,
                sortOrder = order,
                sortOrderControlled = true,
            ),
            NativeDataTableColumn(
                key = "column2",
                title = "column2",
                width = 120.dp,
                value = { it.column2 },
                filterValues = filterValues,
                filterOptions = listOf(
                    NativeDataTableFilterOption(dataTableMessage("samples.value1", "Value1"), 1),
                    NativeDataTableFilterOption(dataTableMessage("samples.value2", "Value2"), 2),
                ),
            ),
            NativeDataTableColumn(
                key = "column3",
                title = "Column3",
                minWidth = 160.dp,
                value = { it.column3 },
            ),
        ),
        data = rows,
        rowKey = { it.column1 },
        remote = true,
        loading = loading,
        pagination = NativeDataTablePagination(
            page = page,
            pageSize = pageSize,
            itemCount = itemCount,
            showSizePicker = true,
            pageSizes = nativePaginationSizeOptions(10, 20, 30),
            onUpdatePage = { page = it },
            onUpdatePageSize = { next ->
                pageSize = next
                page = 1
            },
        ),
        onUpdateSorter = { sorter ->
            order = sorter?.order
        },
        onUpdateFilters = { filters ->
            filterValues = filters["column2"].orEmpty()
            page = 1
        },
    )
}

@Composable
private fun DataTableVirtualXDemo() {
    val columns = remember {
        List(48) { index ->
            NativeDataTableColumn<DataTableFixedRow>(
                key = "col-$index",
                title = "Col $index",
                width = 100.dp,
                fixed = when {
                    index <= 1 -> NativeDataTableFixed.Left
                    index >= 46 -> NativeDataTableFixed.Right
                    else -> null
                },
                value = { row -> "$index-${row.key}" },
            )
        }
    }
    NativeDataTable(
        columns = columns,
        data = DataTableFixedRows.take(120),
        rowKey = { it.key },
        maxHeight = 250.dp,
        virtualScroll = true,
        virtualScrollX = true,
        virtualScrollHeader = true,
        scrollX = 4800.dp,
        minRowHeight = 48.dp,
        heightForRow = { _, _ -> 48.dp },
        headerHeight = 48.dp,
    )
}

@Composable
private fun DataTableCustomFilterMenuDemo() {
    var filterValues by remember { mutableStateOf<List<Any>>(emptyList()) }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "expand",
                type = NativeDataTableColumnType.Expand,
                width = 48.dp,
                renderExpand = {
                    Text(dataTableMessage("samples.expandContent", "展开内容"), color = NativeThemeDefaults.palette.textMuted)
                },
            ),
            NativeDataTableColumn(
                key = "left",
                title = "Left",
                width = 120.dp,
                value = { it.key + 1 },
                sorter = compareBy { it.key },
                renderSorterIcon = {
                    val key = when (order) {
                        NativeDataTableSortOrder.Ascend -> "ionicons5:ArrowDownOutline"
                        NativeDataTableSortOrder.Descend -> "ionicons5:ArrowUpOutline"
                        null -> "ionicons5:SwapVerticalOutline"
                    }
                    DemoXIcon(key, size = 14.dp, tint = NativeThemeDefaults.semantic.dataTable.thIconColorActive)
                },
            ),
            NativeDataTableColumn(
                key = "right",
                title = "Right",
                width = 120.dp,
                value = { it.key + 1 },
                filterValues = filterValues,
                renderFilterIcon = {
                    DemoXIcon(
                        key = "ionicons5:SearchOutline",
                        size = 14.dp,
                        tint = if (active) NativeThemeDefaults.semantic.dataTable.thIconColorActive else NativeThemeDefaults.semantic.dataTable.thIconColor,
                    )
                },
                renderFilterMenu = {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NativeButton(
                            text = dataTableMessage("samples.filterBy1", "Filter by 1"),
                            size = NativeSize.Small,
                            type = if (values == listOf(1)) NativeButtonType.Primary else NativeButtonType.Default,
                            onClick = { setValues(listOf(1)) },
                        )
                        NativeButton(
                            text = dataTableMessage("samples.filterBy2", "Filter by 2"),
                            size = NativeSize.Small,
                            type = if (values == listOf(2)) NativeButtonType.Primary else NativeButtonType.Default,
                            onClick = { setValues(listOf(2)) },
                        )
                        NativeButton(
                            text = dataTableMessage("samples.clear", "清空"),
                            size = NativeSize.Small,
                            onClick = {
                                setValues(emptyList())
                                hide()
                            },
                        )
                    }
                },
            ),
        ),
        data = DataTableMergeRows.take(2),
        rowKey = { it.key },
        renderExpandIcon = {
            DemoXIcon(
                key = "ionicons5:PawOutline",
                size = 16.dp,
                tint = if (expanded) NativeThemeDefaults.palette.primary else NativeThemeDefaults.semantic.dataTable.thIconColor,
            )
        },
        onUpdateFilters = { filters -> filterValues = filters["right"].orEmpty() },
    )
}

@Composable
private fun DataTableFlexHeightDemo() {
    var height by remember { mutableStateOf(300f) }
    Column(
        modifier = Modifier.height(height.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NativeSlider(
            value = NativeSliderSingleValue(height),
            onUpdateValue = { next -> height = (next as NativeSliderSingleValue).value },
            min = 200f,
            max = 500f,
            step = NativeSliderStep.Fixed(100f),
            modifier = Modifier.width(180.dp),
        )
        NativeDataTable(
            modifier = Modifier.weight(1f),
            columns = dataTableFixedColumns(),
            data = DataTableFixedRows,
            rowKey = { it.key },
            scrollX = 1800.dp,
            maxHeight = height.dp - 72.dp,
            pagination = NativeDataTablePagination(defaultPageSize = 10),
        )
    }
}

@Composable
private fun DataTableColumnDraggableDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    val playText = dataTableMessage("samples.play", "播放")
    val columns = listOf(
        NativeDataTableColumn<DataTableResizeSong>(
            key = "no",
            title = "No",
            width = 50.dp,
            value = { it.no },
        ),
        NativeDataTableColumn<DataTableResizeSong>(
            key = "title",
            title = "Title",
            resizable = true,
            value = { it.title },
        ),
        NativeDataTableColumn<DataTableResizeSong>(
            key = "length",
            title = "Length (minWidth: 100, maxWidth: 500)",
            minWidth = 100.dp,
            maxWidth = 500.dp,
            resizable = true,
            value = { it.length },
        ),
        NativeDataTableColumn<DataTableResizeSong>(
            key = "actions",
            title = "Action",
            render = {
                NativeButton(
                    text = playText,
                    strong = true,
                    tertiary = true,
                    size = NativeSize.Small,
                    onClick = {
                        onPushMessage(
                            NativeMessageItem(
                                content = "Play ${row.title}",
                                type = NativeMessageType.Info,
                            ),
                        )
                    },
                )
            },
        ),
    )
    NativeDataTable(
        columns = columns,
        data = DataTableResizeSongs,
        rowKey = { it.no },
        bordered = false,
    )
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
private fun DataTableStripedDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
            ),
        ) + mergeRowColumns(),
        data = DataTableMergeRows,
        rowKey = { it.key },
        striped = true,
    )
}

@Composable
private fun DataTableSwitchableEditableDemo() {
    var data by remember {
        mutableStateOf(
            List(12) { index ->
                DataTableMergeRow(
                    key = index,
                    name = "John Brown $index",
                    age = 24 + index,
                    address = "New York No. $index Lake Park",
                    tags = emptyList(),
                )
            },
        )
    }
    var editingCell by remember { mutableStateOf<Pair<Int, String>?>(null) }

    @Composable
    fun EditableCell(
        row: DataTableMergeRow,
        columnKey: String,
        value: String,
        onCommit: (String) -> Unit,
    ) {
        if (editingCell == (row.key to columnKey)) {
            var draft by remember(row.key, columnKey, value) { mutableStateOf(value) }
            val inputController = rememberNativeInputController()
            var committed by remember(row.key, columnKey) { mutableStateOf(false) }
            fun commit() {
                if (committed) return
                committed = true
                onCommit(draft)
                editingCell = null
            }
            LaunchedEffect(row.key, columnKey) {
                inputController.focus()
            }
            NativeTextField(
                value = draft,
                onValueChange = { draft = it },
                controller = inputController,
                onBlur = { commit() },
                onChange = { commit() },
                onEnter = { commit() },
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingCell = row.key to columnKey }
                    .padding(vertical = 3.dp),
            ) {
                Text(value, color = NativeThemeDefaults.palette.text)
            }
        }
    }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                width = 150.dp,
                render = {
                    EditableCell(row, "name", row.name) { next ->
                        data = data.map { if (it.key == row.key) it.copy(name = next) else it }
                    }
                },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 100.dp,
                render = {
                    EditableCell(row, "age", row.age.toString()) { next ->
                        data = data.map { if (it.key == row.key) it.copy(age = next.toIntOrNull() ?: row.age) else it }
                    }
                },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 240.dp,
                render = {
                    EditableCell(row, "address", row.address) { next ->
                        data = data.map { if (it.key == row.key) it.copy(address = next) else it }
                    }
                },
            ),
        ),
        data = data,
        rowKey = { it.key },
        pagination = NativeDataTablePagination(defaultPageSize = 6),
    )
}

private data class DataTableAsyncRow(
    val key: String,
    val example: String,
    val children: List<DataTableAsyncRow> = emptyList(),
)

@Composable
private fun DataTableAsyncExpandDemo() {
    val scope = rememberCoroutineScope()
    var expandedKeys by remember { mutableStateOf(emptySet<Any>()) }
    var loadingKeys by remember { mutableStateOf(emptySet<String>()) }
    val loadingText = dataTableMessage("samples.loading", "加载中")
    var rows by remember {
        mutableStateOf(
            listOf(
                DataTableAsyncRow("p1", "p1"),
                DataTableAsyncRow("p2", "p2"),
                DataTableAsyncRow("p3", "p3"),
            ),
        )
    }
    fun load(row: DataTableAsyncRow) {
        if (row.children.isNotEmpty() || row.key in loadingKeys) return
        loadingKeys += row.key
        scope.launch {
            delay(400)
            rows = rows.map {
                if (it.key == row.key) {
                    it.copy(children = listOf(DataTableAsyncRow("${row.key}-1", "${row.key}-1")))
                } else {
                    it
                }
            }
            loadingKeys -= row.key
        }
    }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableAsyncRow>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                width = 48.dp,
            ),
            NativeDataTableColumn(
                key = "example",
                title = "Example",
                tree = true,
                minWidth = 180.dp,
                value = {
                    if (it.key in loadingKeys) {
                        "${it.example} ($loadingText)"
                    } else {
                        it.example
                    }
                },
                expandable = { true },
            ),
        ),
        data = rows,
        rowKey = { it.key },
        children = { it.children },
        cascade = false,
        allowCheckingNotLoaded = true,
        expandedRowKeys = expandedKeys,
        onUpdateExpandedRowKeys = { keys, _ -> expandedKeys = keys },
        onLoad = ::load,
    )
}

@Composable
private fun DataTableExportCsvDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    val controller = rememberNativeDataTableController()
    val originalLabel = dataTableMessage("samples.exportOriginalCsv", "导出 CSV（原始数据）")
    val displayLabel = dataTableMessage("samples.exportDisplayCsv", "导出 CSV（展示的数据）")
    val csvRowsText = dataTableMessage("samples.csvRows", "CSV 行数")
    val csvReadyText = dataTableMessage("samples.csvReady", "等待导出")
    var csvPreview by remember(csvReadyText) { mutableStateOf(csvReadyText) }
    fun publish(csv: String) {
        csvPreview = csv.lineSequence().take(3).joinToString("\n")
        onPushMessage(
            NativeMessageItem(
                content = "$csvRowsText: ${csv.lines().size}",
                type = NativeMessageType.Success,
            ),
        )
    }
    NativeSpace {
        NativeButton(
            text = originalLabel,
            size = NativeSize.Small,
            icon = { DemoXIcon("ionicons5:DownloadOutline", size = 16.dp) },
            onClick = {
                publish(controller.downloadCsv(NativeDataTableCsvOptions(fileName = "data-table", keepOriginalData = true)))
            },
        )
        NativeButton(
            text = displayLabel,
            size = NativeSize.Small,
            icon = { DemoXIcon("ionicons5:SaveOutline", size = 16.dp) },
            onClick = {
                publish(controller.downloadCsv(NativeDataTableCsvOptions(fileName = "sorter-filter", keepOriginalData = false)))
            },
        )
    }
    Text(
        text = csvPreview,
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    )
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                minWidth = 150.dp,
                value = { it.name },
                sorter = compareBy { it.name },
                render = {
                    Text(row.name, color = NativeThemeDefaults.palette.primary)
                },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 90.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
                sorter = compareBy { it.age },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 220.dp,
                value = { it.address },
                filterOptions = listOf(
                    NativeDataTableFilterOption("London", "London"),
                    NativeDataTableFilterOption("New York", "New York"),
                ),
                filter = { value, row -> row.address.contains(value.toString()) },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        controller = controller,
        bordered = false,
        getCsvCell = { value, _, column ->
            if (column.key == "age") "$value years old" else value?.toString().orEmpty()
        },
        getCsvHeader = { column ->
            when (column.key) {
                "age" -> "Age"
                else -> column.title.ifEmpty { column.key.toString() }
            }
        },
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
        demoAwaitUiFrame()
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
    val rows = remember {
        List(48) { index ->
            val source = DataTableSongs[index % DataTableSongs.size]
            source.copy(id = index + 1, title = "${source.title} ${index + 1}")
        }
    }
    val perPageText = dataTableMessage("samples.perPage", "条/页")
    val disabledText = dataTableMessage("samples.disabledOption", "禁用")
    val rangeText = dataTableMessage("samples.range", "范围")
    val rowsText = dataTableMessage("samples.rows", "条")
    val gotoText = dataTableMessage("samples.goto", "跳至")
    val eventText = dataTableMessage("samples.paginationEvent", "分页事件")
    var page by remember { mutableIntStateOf(1) }
    var pageSize by remember { mutableIntStateOf(4) }
    var pageUpdates by remember { mutableIntStateOf(0) }
    var pageSizeUpdates by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "$eventText: page=$page ($pageUpdates), pageSize=$pageSize ($pageSizeUpdates)",
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 12.sp,
        )
        NativeDataTable(
            columns = songColumns(),
            data = rows,
            rowKey = { it.id },
            pagination = NativeDataTablePagination(
                page = page,
                pageSize = pageSize,
                showSizePicker = true,
                pageSizes = listOf(
                    NativePaginationSizeOption(label = "4 $perPageText", value = 4),
                    NativePaginationSizeOption(label = "6 $perPageText ($disabledText)", value = 6, disabled = true),
                    NativePaginationSizeOption(label = "8 $perPageText", value = 8),
                ),
                showQuickJumper = true,
                pageSlot = 5,
                responsive = NativeResponsiveMode.Auto,
                displayOrder = listOf(
                    NativePaginationDisplaySection.SizePicker,
                    NativePaginationDisplaySection.Pages,
                    NativePaginationDisplaySection.QuickJumper,
                ),
                showQuickJumpDropdown = true,
                onUpdatePage = {
                    page = it
                    pageUpdates += 1
                },
                onUpdatePageSize = {
                    pageSize = it
                    pageSizeUpdates += 1
                },
                prefix = { info -> Text("$rangeText ${info.startIndex + 1}-${info.endIndex + 1}") },
                suffix = { info -> Text("${info.itemCount} $rowsText") },
                prev = { Text("<") },
                next = { Text(">") },
                goto = { Text(gotoText) },
                label = { info ->
                    val label = info.page?.toString() ?: "..."
                    Text(if (info.active) "[$label]" else label)
                },
                alignment = Alignment.CenterHorizontally,
                spacing = 8.dp,
                marginTop = 12.dp,
                fillMaxWidth = true,
            ),
        )
    }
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
private fun DataTableEllipsisDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                minWidth = 140.dp,
                value = { it.name },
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
                width = 110.dp,
                ellipsis = true,
                value = { it.address },
            ),
            NativeDataTableColumn(
                key = "anotherAddress",
                title = "Another Address",
                width = 120.dp,
                ellipsis = true,
                value = { "${it.address}, another room" },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        pagination = NativeDataTablePagination(defaultPageSize = 10),
    )
}

@Composable
private fun DataTableEllipsisTooltipDemo() {
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                minWidth = 140.dp,
                value = { it.name },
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
                width = 110.dp,
                ellipsis = true,
                ellipsisTooltip = true,
                value = { it.address },
            ),
            NativeDataTableColumn(
                key = "anotherAddress",
                title = "Another Address",
                width = 120.dp,
                ellipsis = true,
                ellipsisTooltip = true,
                value = { "${it.address}, another room" },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        pagination = NativeDataTablePagination(defaultPageSize = 10),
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
private fun DataTableControlledPageDemo() {
    var page by remember { mutableStateOf(2) }
    var pageSize by remember { mutableStateOf(5) }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableFixedRow>(
                key = "name",
                title = "Name",
                minWidth = 180.dp,
                value = { it.name },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 90.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 220.dp,
                value = { it.address },
            ),
        ),
        data = DataTableFixedRows,
        rowKey = { it.key },
        pagination = NativeDataTablePagination(
            page = page,
            pageSize = pageSize,
            showSizePicker = true,
            pageSizes = nativePaginationSizeOptions(3, 5, 7),
            onUpdatePage = { page = it },
            onUpdatePageSize = { next ->
                pageSize = next
                page = 1
            },
        ),
    )
}

@Composable
private fun DataTableControlledFilterDemo() {
    var addressFilter by remember { mutableStateOf<List<Any>>(emptyList()) }
    NativeSpace {
        NativeButton(
            text = dataTableMessage("samples.filterLondon", "筛选 London"),
            size = NativeSize.Small,
            type = if ("London" in addressFilter) NativeButtonType.Primary else NativeButtonType.Default,
            onClick = { addressFilter = listOf("London") },
        )
        NativeButton(
            text = dataTableMessage("samples.clearAddressFilters", "清空地址筛选"),
            size = NativeSize.Small,
            onClick = { addressFilter = emptyList() },
        )
    }
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                minWidth = 150.dp,
                value = { it.name },
                sorter = compareBy { it.name.length },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 80.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
                sorter = compareBy { it.age },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 240.dp,
                value = { it.address },
                filterMultiple = false,
                filterValues = addressFilter,
                filterOptions = listOf(
                    NativeDataTableFilterOption("London", "London"),
                    NativeDataTableFilterOption("New York", "New York"),
                ),
                filter = { value, row -> row.address.contains(value.toString()) },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        pagination = NativeDataTablePagination(defaultPageSize = 5),
        onUpdateFilters = { filters ->
            addressFilter = filters["address"].orEmpty()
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
private fun DataTableRenderHeaderDemo() {
    val palette = NativeThemeDefaults.palette
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                minWidth = 150.dp,
                value = { it.name },
                renderHeader = {
                    NativeTooltip(tooltip = dataTableMessage("samples.tooltipContent", "Tooltip Content")) {
                        Text(
                            text = "Name",
                            color = palette.error,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 90.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
                renderHeader = {
                    Text(
                        text = "Age",
                        color = palette.info,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 220.dp,
                value = { it.address },
                renderHeader = {
                    Text(
                        text = "Address",
                        color = palette.warning,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        pagination = NativeDataTablePagination(defaultPageSize = 10),
    )
}

@Composable
private fun DataTableCustomStyleDemo() {
    val palette = NativeThemeDefaults.palette
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<DataTableMergeRow>(
                key = "name",
                title = "Name",
                minWidth = 150.dp,
                value = { it.name },
            ),
            NativeDataTableColumn(
                key = "age",
                title = "Age",
                width = 90.dp,
                align = NativeDataTableAlign.Right,
                value = { it.age },
                cellStyle = { row, _ ->
                    NativeDataTableCellStyle(
                        textColor = if (row.age > 32) palette.info else palette.success,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
            ),
            NativeDataTableColumn(
                key = "address",
                title = "Address",
                minWidth = 220.dp,
                value = { it.address },
            ),
        ),
        data = DataTableMergeRows,
        rowKey = { it.key },
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                backgroundColor = if (row.age > 32) palette.error.copy(alpha = 0.06f) else null,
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

private fun dataTableBorderCode(): String = """
    NativeDataTable(columns = columns, data = data, bordered = false, singleLine = false)
    NativeDataTable(columns = columns, data = data, bordered = false)
    NativeDataTable(columns = columns, data = data, bordered = false, singleLine = false, singleColumn = true)
    NativeDataTable(
        columns = columns,
        data = data.take(1),
        lastRowBordered = true,
        minHeight = 140.dp,
        maxHeight = 140.dp
    )
""".trimIndent()

private fun dataTableSizeCode(): String = """
    NativeDataTable(columns = columns, data = data, size = NativeSize.Small)
    NativeDataTable(columns = columns, data = data, size = NativeSize.Large)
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

private fun dataTableRowActivationCode(): String = """
    var checkedKeys by remember { mutableStateOf(emptySet<Any>()) }

    NativeDataTable(
        columns = listOf(selectionColumn, titleColumn, actionColumn),
        data = data,
        rowKey = { it.id },
        checkedRowKeys = checkedKeys,
        onUpdateCheckedRowKeys = { keys, _ -> checkedKeys = keys },
        onRowClick = { row -> println("row click: ${'$'}{row.id}") },
        onRowActivation = { activation ->
            println(
                "key=${'$'}{activation.rowKey}, index=${'$'}{activation.rowIndex}, " +
                    "column=${'$'}{activation.sourceColumnKey}, consumed=${'$'}{activation.consumedByChild}"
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

private fun dataTableSelectSingleCode(): String = """
    var checkedKeys by remember { mutableStateOf(setOf<Any>(4)) }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "selection",
                type = NativeDataTableColumnType.Selection,
                disabled = { it.name == "Edward King 3" }
            )
        ) + columns,
        data = data,
        rowKey = { it.key },
        checkedRowKeys = checkedKeys,
        selectionMode = NativeDataTableSelectionMode.Single,
        onUpdateCheckedRowKeys = { keys, _ -> checkedKeys = keys },
        pagination = NativeDataTablePagination(defaultPageSize = 6)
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

private fun dataTableFixedHeaderColumnCode(): String = """
    val columnsWithFixedColumns = listOf(
        NativeDataTableColumn<Row>(key = "selection", type = NativeDataTableColumnType.Selection, fixed = NativeDataTableFixed.Left, width = 48.dp),
        NativeDataTableColumn<Row>(key = "name", title = "Name", fixed = NativeDataTableFixed.Left, width = 200.dp, value = { it.name }),
        NativeDataTableColumn<Row>(key = "age", title = "Age", fixed = NativeDataTableFixed.Left, width = 100.dp, value = { it.age }),
        NativeDataTableColumn<Row>(key = "row", title = "Row", minWidth = 220.dp, value = { "row ${'$'}{it.key}" }),
        NativeDataTableColumn<Row>(key = "row1", title = "Row1", minWidth = 220.dp, value = { "row ${'$'}{it.key}" }),
        NativeDataTableColumn<Row>(
            key = "right-fixed-group",
            title = "Details",
            fixed = NativeDataTableFixed.Right,
            children = listOf(
                NativeDataTableColumn<Row>(key = "row2", title = "Row2", fixed = NativeDataTableFixed.Right, width = 100.dp, value = { "row ${'$'}{it.key}" }),
                NativeDataTableColumn<Row>(key = "address", title = "Address", fixed = NativeDataTableFixed.Right, width = 200.dp, value = { it.address })
            )
        )
    )

    NativeDataTable(
        columns = columnsWithFixedColumns,
        data = hugeData,
        rowKey = { it.key },
        maxHeight = 250.dp,
        scrollX = 1800.dp,
        pagination = NativeDataTablePagination(defaultPageSize = 10)
    )
""".trimIndent()

private fun dataTableFixedHeaderCode(): String = """
    NativeDataTable(
        columns = columns,
        data = data,
        rowKey = { it.key },
        maxHeight = 250.dp,
        pagination = NativeDataTablePagination(defaultPageSize = 15)
    )
""".trimIndent()

private fun dataTableVirtualCode(): String = """
    NativeDataTable(
        columns = columnsWithFixedColumns,
        data = hugeData,
        rowKey = { it.key },
        maxHeight = 250.dp,
        scrollX = 1800.dp,
        virtualScroll = true
    )
""".trimIndent()

private fun dataTableVirtualXCode(): String = """
    val columns = List(48) { index ->
        NativeDataTableColumn<Row>(
            key = "col-${'$'}index",
            title = "Col ${'$'}index",
            width = 100.dp,
            fixed = when {
                index <= 1 -> NativeDataTableFixed.Left
                index >= 46 -> NativeDataTableFixed.Right
                else -> null
            },
            value = { row -> "${'$'}index-${'$'}{row.key}" }
        )
    }

    NativeDataTable(
        columns = columns,
        data = data,
        maxHeight = 250.dp,
        virtualScroll = true,
        virtualScrollX = true,
        virtualScrollHeader = true,
        scrollX = 4800.dp,
        minRowHeight = 48.dp,
        heightForRow = { _, _ -> 48.dp },
        headerHeight = 48.dp
    )
""".trimIndent()

private fun dataTableColumnDraggableCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Song>(
                key = "no",
                title = "No",
                width = 50.dp,
                value = { it.no }
            ),
            NativeDataTableColumn<Song>(
                key = "title",
                title = "Title",
                resizable = true,
                value = { it.title }
            ),
            NativeDataTableColumn<Song>(
                key = "length",
                title = "Length (minWidth: 100, maxWidth: 500)",
                minWidth = 100.dp,
                maxWidth = 500.dp,
                resizable = true,
                value = { it.length }
            ),
            NativeDataTableColumn<Song>(
                key = "actions",
                title = "Action",
                render = {
                    NativeButton(text = "Play", strong = true, tertiary = true, size = NativeSize.Small, onClick = {})
                }
            )
        ),
        data = data,
        bordered = false
    )
""".trimIndent()

private fun dataTablePaginationCode(): String = """
    var page by remember { mutableStateOf(1) }
    var pageSize by remember { mutableStateOf(4) }

    NativeDataTable(
        columns = columns,
        data = data,
        rowKey = { it.id },
        pagination = NativeDataTablePagination(
            page = page,
            pageSize = pageSize,
            showSizePicker = true,
            pageSizes = listOf(
                NativePaginationSizeOption("4 / page", 4),
                NativePaginationSizeOption("6 / page (disabled)", 6, disabled = true),
                NativePaginationSizeOption("8 / page", 8)
            ),
            showQuickJumper = true,
            pageSlot = 5,
            responsive = NativeResponsiveMode.Auto,
            displayOrder = listOf(
                NativePaginationDisplaySection.SizePicker,
                NativePaginationDisplaySection.Pages,
                NativePaginationDisplaySection.QuickJumper
            ),
            onUpdatePage = { page = it },
            onUpdatePageSize = { pageSize = it },
            prefix = { info -> Text("${'$'}{info.startIndex + 1}-${'$'}{info.endIndex + 1}") },
            suffix = { info -> Text("${'$'}{info.itemCount} rows") },
            prev = { Text("<") },
            next = { Text(">") },
            goto = { Text("Go to") },
            label = { info -> Text(info.page?.toString() ?: "...") },
            alignment = Alignment.CenterHorizontally,
            spacing = 8.dp,
            marginTop = 12.dp,
            fillMaxWidth = true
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

private fun dataTableControlledPageCode(): String = """
    var page by remember { mutableStateOf(2) }
    var pageSize by remember { mutableStateOf(5) }

    NativeDataTable(
        columns = columns,
        data = data,
        pagination = NativeDataTablePagination(
            page = page,
            pageSize = pageSize,
            showSizePicker = true,
            pageSizes = nativePaginationSizeOptions(3, 5, 7),
            onUpdatePage = { page = it },
            onUpdatePageSize = {
                pageSize = it
                page = 1
            }
        )
    )
""".trimIndent()

private fun dataTableControlledFilterCode(): String = """
    var addressFilter by remember { mutableStateOf<List<Any>>(emptyList()) }

    NativeButton(text = "Filter Address(Use Value 'London')") {
        addressFilter = listOf("London")
    }

    NativeDataTable(
        columns = columns.map { column ->
            if (column.key == "address") column.copy(filterValues = addressFilter)
            else column
        },
        data = data,
        onUpdateFilters = { filters ->
            addressFilter = filters["address"].orEmpty()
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

private fun dataTableEllipsisCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(key = "address", title = "Address", width = 110.dp, ellipsis = true, value = { it.address }),
            NativeDataTableColumn<Row>(key = "anotherAddress", title = "Another Address", width = 120.dp, ellipsis = true, value = { it.anotherAddress })
        ),
        data = data
    )
""".trimIndent()

private fun dataTableEllipsisTooltipCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "address",
                title = "Address",
                width = 110.dp,
                ellipsis = true,
                ellipsisTooltip = true,
                value = { it.address }
            )
        ),
        data = data
    )
""".trimIndent()

private fun dataTableRenderHeaderCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "name",
                title = "Name",
                renderHeader = {
                    NativeTooltip(tooltip = "Tooltip Content") {
                        Text("Name", fontWeight = FontWeight.SemiBold)
                    }
                },
                value = { it.name }
            )
        ),
        data = data
    )
""".trimIndent()

private fun dataTableCustomStyleCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "age",
                title = "Age",
                value = { it.age },
                cellStyle = { row, _ ->
                    NativeDataTableCellStyle(
                        textColor = if (row.age > 32) palette.info else palette.success
                    )
                }
            )
        ),
        data = data,
        rowProps = { row, _ ->
            NativeDataTableRowProps(
                backgroundColor = if (row.age > 32) palette.error.copy(alpha = 0.06f) else null
            )
        }
    )
""".trimIndent()

private fun dataTableAjaxUsageCode(): String = """
    var page by remember { mutableStateOf(1) }
    var pageSize by remember { mutableStateOf(10) }
    var order by remember { mutableStateOf<NativeDataTableSortOrder?>(NativeDataTableSortOrder.Ascend) }
    var filters by remember { mutableStateOf<List<Any>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var rows by remember { mutableStateOf(emptyList<Row>()) }
    var itemCount by remember { mutableStateOf(0) }

    LaunchedEffect(page, pageSize, order, filters) {
        loading = true
        rows = query(page, pageSize, order, filters)
        itemCount = queryTotal(filters)
        loading = false
    }

    NativeDataTable(
        columns = columns,
        data = rows,
        remote = true,
        loading = loading,
        pagination = NativeDataTablePagination(
            page = page,
            pageSize = pageSize,
            itemCount = itemCount,
            onUpdatePage = { page = it },
            onUpdatePageSize = { pageSize = it; page = 1 }
        ),
        onUpdateSorter = { order = it?.order },
        onUpdateFilters = { filters = it["column2"].orEmpty(); page = 1 }
    )
""".trimIndent()

private fun dataTableCustomFilterMenuCode(): String = """
    var filterValues by remember { mutableStateOf<List<Any>>(emptyList()) }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "left",
                title = "Left",
                sorter = compareBy { it.left },
                renderSorterIcon = {
                    DemoXIcon(if (order == NativeDataTableSortOrder.Ascend) "ionicons5:ArrowDownOutline" else "ionicons5:SwapVerticalOutline")
                }
            ),
            NativeDataTableColumn<Row>(
                key = "right",
                title = "Right",
                filterValues = filterValues,
                renderFilterIcon = { DemoXIcon("ionicons5:SearchOutline") },
                renderFilterMenu = {
                    Column(Modifier.padding(12.dp)) {
                        NativeButton(text = "Filter by 1") { setValues(listOf(1)) }
                        NativeButton(text = "Filter by 2") { setValues(listOf(2)) }
                        NativeButton(text = "clear") { setValues(emptyList()); hide() }
                    }
                }
            )
        ),
        data = data,
        renderExpandIcon = { DemoXIcon("ionicons5:PawOutline") },
        onUpdateFilters = { filterValues = it["right"].orEmpty() }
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

private fun dataTableFlexHeightCode(): String = """
    var height by remember { mutableStateOf(300f) }

    Column(Modifier.height(height.dp)) {
        NativeSlider(
            value = NativeSliderSingleValue(height),
            onUpdateValue = { height = (it as NativeSliderSingleValue).value },
            min = 200f,
            max = 500f,
            step = NativeSliderStep.Fixed(100f)
        )
        NativeDataTable(
            modifier = Modifier.weight(1f),
            columns = columns,
            data = data,
            scrollX = 1800.dp,
            // Compose 用外层高度和 weight 表达 Naive flex-height 的使用场景。
            maxHeight = height.dp - 72.dp
        )
    }
""".trimIndent()

private fun dataTableStripedCode(): String = """
    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(key = "selection", type = NativeDataTableColumnType.Selection)
        ) + columns,
        data = data,
        striped = true
    )
""".trimIndent()

private fun dataTableSwitchableEditableCode(): String = """
    var editingCell by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var data by remember { mutableStateOf(createData()) }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(
                key = "name",
                title = "Name",
                render = {
                    if (editingCell == (row.key to "name")) {
                        var draft by remember(row.key) { mutableStateOf(row.name) }
                        val controller = rememberNativeInputController()
                        var committed by remember(row.key) { mutableStateOf(false) }
                        fun commit() {
                            if (committed) return
                            committed = true
                            data = data.map { if (it.key == row.key) it.copy(name = draft) else it }
                            editingCell = null
                        }
                        LaunchedEffect(row.key) { controller.focus() }
                        NativeTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            controller = controller,
                            onBlur = { commit() },
                            onChange = { commit() },
                            onEnter = { commit() }
                        )
                    } else {
                        Text(row.name, modifier = Modifier.clickable { editingCell = row.key to "name" })
                    }
                }
            )
        ),
        data = data
    )
""".trimIndent()

private fun dataTableAsyncExpandCode(): String = """
    var rows by remember { mutableStateOf(listOf(Row("p1"), Row("p2"), Row("p3"))) }

    NativeDataTable(
        columns = listOf(
            NativeDataTableColumn<Row>(key = "selection", type = NativeDataTableColumnType.Selection),
            NativeDataTableColumn<Row>(key = "example", title = "Example", tree = true, value = { it.example }, expandable = { true })
        ),
        data = rows,
        children = { it.children },
        cascade = false,
        allowCheckingNotLoaded = true,
        onLoad = { row ->
            rows = rows.map {
                if (it.key == row.key) it.copy(children = listOf(Row("${'$'}{row.key}-1")))
                else it
            }
        }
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

private fun dataTableExportCsvCode(): String = """
    val controller = rememberNativeDataTableController()

    NativeSpace {
        NativeButton(text = "导出 CSV（原始数据）") {
            // Compose Desktop 返回 CSV 字符串，保存文件交给调用方决定。
            val csv = controller.downloadCsv(
                NativeDataTableCsvOptions(fileName = "data-table", keepOriginalData = true)
            )
        }
        NativeButton(text = "导出 CSV（展示的数据）") {
            // keepOriginalData=false 时导出当前排序、筛选后的展示数据。
            val csv = controller.downloadCsv(
                NativeDataTableCsvOptions(fileName = "sorter-filter", keepOriginalData = false)
            )
        }
    }

    NativeDataTable(
        columns = columns,
        data = data,
        controller = controller,
        bordered = false,
        getCsvCell = { value, _, column ->
            if (column.key == "age") "${'$'}value years old" else value?.toString().orEmpty()
        },
        getCsvHeader = { column -> column.title.ifEmpty { column.key.toString() } }
    )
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
