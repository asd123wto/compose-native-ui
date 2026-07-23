@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeDataTableTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.ranges.coerceAtLeast

private val NativeDataTableEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeDataTableDefaultColumnWidth = 120.dp
private val NativeDataTableDefaultActionColumnWidth = 48.dp
private val NativeDataTableSelectionMenuWidth = 148.dp

/**
 * @author ltty
 */
enum class NativeDataTableColumnType {
    Default,
    Selection,
    Expand,
}

/** Stable public anatomy exposed by [NativeDataTable]. */
enum class NativeDataTablePart {
    Root,
    Table,
    Header,
    HeaderCell,
    Body,
    Row,
    Cell,
    Selection,
    Expand,
    ExpandedRow,
    Summary,
    Loading,
    Empty,
    Pagination,
}

/** Stable identity for fixed DataTable parts and repeated row/cell parts. */
@Stable
data class NativeDataTablePartScope(
    val part: NativeDataTablePart,
    val rowKey: Any? = null,
    val columnKey: Any? = null,
    val rowIndex: Int = -1,
)

/** Common part state plus DataTable-specific row and column state. */
@Stable
data class NativeDataTablePartState(
    val scope: NativeDataTablePartScope,
    val state: NativePartState,
    val checked: Boolean = false,
    val sorting: Boolean = false,
    val filtered: Boolean = false,
    val striped: Boolean = false,
    val fixed: NativeDataTableFixed? = null,
    val columnType: NativeDataTableColumnType? = null,
) {
    val part: NativeDataTablePart get() = scope.part
    val rowKey: Any? get() = scope.rowKey
    val columnKey: Any? get() = scope.columnKey
    val rowIndex: Int get() = scope.rowIndex
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves a DataTable part modifier from stable row/column identity and state. */
@Stable
fun interface NativeDataTablePartStyle {
    @Composable
    fun resolve(state: NativeDataTablePartState): Modifier
}

/** Resolves semantic handlers for a fixed or repeated DataTable part. */
@Stable
fun interface NativeDataTablePartInteractions {
    fun resolve(scope: NativeDataTablePartScope): NativeInteractions?
}

/** Per-instance visual overrides for DataTable's public anatomy. */
@Immutable
data class NativeDataTableStyle(
    val root: NativeDataTablePartStyle? = null,
    val table: NativeDataTablePartStyle? = null,
    val header: NativeDataTablePartStyle? = null,
    val headerCell: NativeDataTablePartStyle? = null,
    val body: NativeDataTablePartStyle? = null,
    val row: NativeDataTablePartStyle? = null,
    val cell: NativeDataTablePartStyle? = null,
    val selection: NativeDataTablePartStyle? = null,
    val expand: NativeDataTablePartStyle? = null,
    val expandedRow: NativeDataTablePartStyle? = null,
    val summary: NativeDataTablePartStyle? = null,
    val loading: NativeDataTablePartStyle? = null,
    val empty: NativeDataTablePartStyle? = null,
    val pagination: NativeDataTablePartStyle? = null,
)

/** Semantic handlers for DataTable's fixed and repeated parts. */
@Immutable
data class NativeDataTableInteractions(
    val root: NativeInteractions? = null,
    val table: NativeDataTablePartInteractions? = null,
    val header: NativeDataTablePartInteractions? = null,
    val headerCell: NativeDataTablePartInteractions? = null,
    val body: NativeDataTablePartInteractions? = null,
    val row: NativeDataTablePartInteractions? = null,
    val cell: NativeDataTablePartInteractions? = null,
    val selection: NativeDataTablePartInteractions? = null,
    val expand: NativeDataTablePartInteractions? = null,
    val expandedRow: NativeDataTablePartInteractions? = null,
    val summary: NativeDataTablePartInteractions? = null,
    val loading: NativeDataTablePartInteractions? = null,
    val empty: NativeDataTablePartInteractions? = null,
    val pagination: NativeDataTablePartInteractions? = null,
)

internal fun NativeDataTableStyle.resolve(part: NativeDataTablePart): NativeDataTablePartStyle? = when (part) {
    NativeDataTablePart.Root -> root
    NativeDataTablePart.Table -> table
    NativeDataTablePart.Header -> header
    NativeDataTablePart.HeaderCell -> headerCell
    NativeDataTablePart.Body -> body
    NativeDataTablePart.Row -> row
    NativeDataTablePart.Cell -> cell
    NativeDataTablePart.Selection -> selection
    NativeDataTablePart.Expand -> expand
    NativeDataTablePart.ExpandedRow -> expandedRow
    NativeDataTablePart.Summary -> summary
    NativeDataTablePart.Loading -> loading
    NativeDataTablePart.Empty -> empty
    NativeDataTablePart.Pagination -> pagination
}

internal fun NativeDataTableInteractions.resolve(scope: NativeDataTablePartScope): NativeInteractions? = when (scope.part) {
    NativeDataTablePart.Root -> root
    NativeDataTablePart.Table -> table?.resolve(scope)
    NativeDataTablePart.Header -> header?.resolve(scope)
    NativeDataTablePart.HeaderCell -> headerCell?.resolve(scope)
    NativeDataTablePart.Body -> body?.resolve(scope)
    NativeDataTablePart.Row -> row?.resolve(scope)
    NativeDataTablePart.Cell -> cell?.resolve(scope)
    NativeDataTablePart.Selection -> selection?.resolve(scope)
    NativeDataTablePart.Expand -> expand?.resolve(scope)
    NativeDataTablePart.ExpandedRow -> expandedRow?.resolve(scope)
    NativeDataTablePart.Summary -> summary?.resolve(scope)
    NativeDataTablePart.Loading -> loading?.resolve(scope)
    NativeDataTablePart.Empty -> empty?.resolve(scope)
    NativeDataTablePart.Pagination -> pagination?.resolve(scope)
}

internal fun nativeDataTablePartState(
    scope: NativeDataTablePartScope,
    disabled: Boolean = false,
    loading: Boolean = false,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    checked: Boolean = false,
    sorting: Boolean = false,
    filtered: Boolean = false,
    striped: Boolean = false,
    fixed: NativeDataTableFixed? = null,
    columnType: NativeDataTableColumnType? = null,
): NativeDataTablePartState = NativeDataTablePartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
    ),
    checked = checked,
    sorting = sorting,
    filtered = filtered,
    striped = striped,
    fixed = fixed,
    columnType = columnType,
)

internal fun dispatchNativeDataTableOperation(
    enabled: Boolean,
    builtIn: (() -> Unit)? = null,
    compatibility: (() -> Unit)? = null,
    part: NativeInteractions?,
    root: NativeInteractions?,
    partIsRoot: Boolean = false,
    kind: NativeInteractionKind,
    event: NativePointerEvent,
): Boolean {
    if (!enabled) return false
    builtIn?.invoke()
    compatibility?.invoke()
    dispatchNativeInteraction(part, root, partIsRoot, kind, event)
    return true
}

/**
 * @author ltty
 */
enum class NativeDataTableAlign {
    Left,
    Center,
    Right,
}

/**
 * @author ltty
 */
enum class NativeDataTableSortOrder {
    Ascend,
    Descend,
}

/**
 * @author ltty
 */
enum class NativeDataTableSelectionMode {
    Multiple,
    Single,
}

/**
 * @author ltty
 */
enum class NativeDataTableSelectionAction {
    Custom,
    All,
    None,
}

/**
 * @author ltty
 */
enum class NativeDataTableFilterMode {
    Or,
    And,
}

/**
 * @author ltty
 */
enum class NativeDataTablePaginationBehaviorOnFilter {
    Current,
    First,
}

/**
 * @author ltty
 */
enum class NativeDataTableSummaryPlacement {
    Top,
    Bottom,
}

/**
 * @author ltty
 */
enum class NativeDataTableFixed {
    Left,
    Right,
}

/**
 * @author ltty
 */
enum class NativeDataTableCheckAction {
    Check,
    Uncheck,
    CheckAll,
    UncheckAll,
}

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableSortState(
    val columnKey: Any,
    val order: NativeDataTableSortOrder,
    val priority: Int = 0,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableFilterOption(
    val label: String,
    val value: Any,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTablePagination(
    val simple: Boolean = false,
    val page: Int? = null,
    val defaultPage: Int = 1,
    val pageSize: Int? = null,
    val defaultPageSize: Int = 10,
    val pageCount: Int? = null,
    val itemCount: Int? = null,
    val defaultPageCount: Int = 1,
    val showSizePicker: Boolean = false,
    val pageSizes: List<NativePaginationSizeOption> = listOf(NativePaginationSizeOption(value = 10)),
    val showQuickJumper: Boolean = false,
    val size: NativeSize = NativeSize.Small,
    val disabled: Boolean = false,
    val pageSlot: Int = 9,
    val responsive: NativeResponsiveMode = NativeResponsiveMode.Auto,
    val displayOrder: List<NativePaginationDisplaySection> = listOf(
        NativePaginationDisplaySection.Pages,
        NativePaginationDisplaySection.SizePicker,
        NativePaginationDisplaySection.QuickJumper,
    ),
    val showQuickJumpDropdown: Boolean = true,
    val onUpdatePage: ((Int) -> Unit)? = null,
    val onUpdatePageSize: ((Int) -> Unit)? = null,
    val prefix: (@Composable (NativePaginationInfo) -> Unit)? = null,
    val suffix: (@Composable (NativePaginationInfo) -> Unit)? = null,
    val prev: (@Composable (NativePaginationInfo) -> Unit)? = null,
    val next: (@Composable (NativePaginationInfo) -> Unit)? = null,
    val goto: (@Composable () -> Unit)? = null,
    val label: (@Composable (NativePaginationLabelInfo) -> Unit)? = null,
    val style: NativePaginationStyle = NativePaginationStyle(),
    val interactions: NativePaginationInteractions = NativePaginationInteractions(),
    val alignment: Alignment.Horizontal = Alignment.End,
    val spacing: Dp? = null,
    val marginTop: Dp? = null,
    val fillMaxWidth: Boolean = true,
)

/**
 * 稳定的行激活事件。只有 selection、expand 或调用方子控件消费主按键释放时，
 * [consumedByChild] 才为 true，且兼容的 `onRowClick` 不会执行。
 *
 * @author ltty
 */
@Immutable
data class NativeDataTableRowActivation<T>(
    val row: T,
    val rowKey: Any,
    val rowIndex: Int,
    val sourceColumnKey: Any?,
    val consumedByChild: Boolean,
    val pointer: NativePointerEvent,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableCsvOptions(
    /** Naive-compatible metadata. NativeUI returns CSV text and does not create a platform file. */
    val fileName: String = "data.csv",
    /** true exports original input data; false exports the current filtered/sorted page. */
    val keepOriginalData: Boolean = false,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableCellStyle(
    val backgroundColor: Color? = null,
    val textColor: Color? = null,
    val fontWeight: FontWeight? = null,
)

/**
 * @author ltty
 */
data class NativeDataTableContextMenuScope<T>(
    val row: T,
    val rowIndex: Int,
    /** Window-relative physical pixel coordinate. */
    val x: Int,
    /** Window-relative physical pixel coordinate. */
    val y: Int,
)

/**
 * @author ltty
 */
data class NativeDataTableRowProps<T>(
    val modifier: Modifier = Modifier,
    val onClick: ((T) -> Unit)? = null,
    val onContextMenu: ((NativeDataTableContextMenuScope<T>) -> Unit)? = null,
    val backgroundColor: Color? = null,
)

/**
 * @author ltty
 */
data class NativeDataTableSelectionOption<T>(
    val label: String,
    val key: Any,
    val action: NativeDataTableSelectionAction = NativeDataTableSelectionAction.Custom,
    val onSelect: (pageData: List<T>) -> Set<Any> = { emptySet() },
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableCheckMeta<T>(
    val row: T?,
    val action: NativeDataTableCheckAction,
)

/**
 * @author ltty
 */
data class NativeDataTableColumn<T>(
    val key: Any,
    val title: String = "",
    val type: NativeDataTableColumnType = NativeDataTableColumnType.Default,
    val value: (T) -> Any? = { null },
    val width: Dp? = null,
    val minWidth: Dp = Dp.Unspecified,
    val maxWidth: Dp? = null,
    val fixed: NativeDataTableFixed? = null,
    val resizable: Boolean = false,
    val tree: Boolean = false,
    val allowExport: Boolean = true,
    val align: NativeDataTableAlign = NativeDataTableAlign.Left,
    val titleAlign: NativeDataTableAlign? = null,
    val titleColSpan: Int = 1,
    val ellipsis: Boolean = false,
    val ellipsisTooltip: Boolean = false,
    val sortable: Boolean = false,
    val sorter: Comparator<T>? = null,
    val sorterPriority: Int? = null,
    val customNextSortOrder: ((NativeDataTableSortOrder?) -> NativeDataTableSortOrder?)? = null,
    val sortOrder: NativeDataTableSortOrder? = null,
    val sortOrderControlled: Boolean = false,
    val defaultSortOrder: NativeDataTableSortOrder? = null,
    val filterOptions: List<NativeDataTableFilterOption> = emptyList(),
    val filter: ((value: Any, row: T) -> Boolean)? = null,
    val filterMode: NativeDataTableFilterMode = NativeDataTableFilterMode.Or,
    val filterMultiple: Boolean = true,
    val filterValues: List<Any>? = null,
    val defaultFilterValues: List<Any> = emptyList(),
    val disabled: ((T) -> Boolean)? = null,
    val selectionOptions: List<NativeDataTableSelectionOption<T>> = emptyList(),
    val expandable: ((T) -> Boolean)? = null,
    val colSpan: ((row: T, rowIndex: Int) -> Int)? = null,
    val rowSpan: ((row: T, rowIndex: Int) -> Int)? = null,
    val cellModifier: ((row: T, rowIndex: Int) -> Modifier)? = null,
    val cellStyle: ((row: T, rowIndex: Int) -> NativeDataTableCellStyle)? = null,
    val children: List<NativeDataTableColumn<T>> = emptyList(),
    val renderHeader: (@Composable NativeDataTableHeaderScope<T>.() -> Unit)? = null,
    val renderFilterIcon: (@Composable NativeDataTableFilterIconScope<T>.() -> Unit)? = null,
    val renderFilterMenu: (@Composable NativeDataTableFilterMenuScope<T>.() -> Unit)? = null,
    val renderSorterIcon: (@Composable NativeDataTableSorterIconScope<T>.() -> Unit)? = null,
    val render: (@Composable NativeDataTableCellScope<T>.() -> Unit)? = null,
    val renderExpand: (@Composable NativeDataTableExpandScope<T>.() -> Unit)? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableSummaryCell(
    val key: Any,
    val text: String? = null,
    val align: NativeDataTableAlign? = null,
    val content: (@Composable () -> Unit)? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableHeaderScope<T>(
    val column: NativeDataTableColumn<T>,
    val sortOrder: NativeDataTableSortOrder?,
    val filterValues: List<Any>,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableFilterIconScope<T>(
    val column: NativeDataTableColumn<T>,
    val active: Boolean,
    val show: Boolean,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableFilterMenuScope<T>(
    val column: NativeDataTableColumn<T>,
    val values: List<Any>,
    val setValues: (List<Any>) -> Unit,
    val hide: () -> Unit,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableSorterIconScope<T>(
    val column: NativeDataTableColumn<T>,
    val order: NativeDataTableSortOrder?,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableCellScope<T>(
    val row: T,
    val rowIndex: Int,
    val column: NativeDataTableColumn<T>,
    val value: Any?,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableExpandScope<T>(
    val row: T,
    val rowIndex: Int,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableExpandIconScope<T>(
    val row: T,
    val rowIndex: Int,
    val expanded: Boolean,
)

internal data class NativeDataTableDisplayRow<T>(
    val row: T,
    val key: Any,
    val depth: Int,
    val rowIndex: Int,
    val hasChildren: Boolean,
)

internal data class NativeDataTableCellSpan(
    val columnIndex: Int,
    val colSpan: Int,
    val rowSpan: Int,
)

internal data class NativeDataTableFixedMetrics(
    val leftOffsetsPx: Map<Any, Int> = emptyMap(),
    val rightOffsetsPx: Map<Any, Int> = emptyMap(),
    val contentWidthPx: Int = Int.MAX_VALUE,
)

private data class NativeDataTableHeaderPlacement(
    val columnKey: Any,
    val x: Int,
    val y: Int,
    val width: Int,
    val fixed: NativeDataTableFixed?,
)

private data class NativeDataTableCellPlacement(
    val columnKey: Any,
    val x: Int,
    val width: Int,
    val fixed: NativeDataTableFixed?,
)

internal enum class NativeDataTableFixedShadow {
    LeftEnd,
    RightStart,
}

/**
 * @author ltty
 */
@Stable
class NativeDataTableController {
    internal var clearFiltersAction: (() -> Unit)? = null
    internal var clearSorterAction: (() -> Unit)? = null
    internal var pageAction: ((Int) -> Unit)? = null
    internal var scrollToAction: (suspend (left: Int?, top: Int?) -> Unit)? = null
    internal var sortAction: ((Any, NativeDataTableSortOrder?) -> Unit)? = null
    internal var filtersAction: ((Map<Any, List<Any>>?) -> Unit)? = null
    internal var filtersProvider: (() -> Map<Any, List<Any>>)? = null
    internal var sortProvider: (() -> NativeDataTableSortState?)? = null
    internal var sortersProvider: (() -> List<NativeDataTableSortState>)? = null
    internal var pageProvider: (() -> Int)? = null
    internal var downloadCsvAction: ((NativeDataTableCsvOptions) -> String)? = null

    val filters: Map<Any, List<Any>>
        get() = filtersProvider?.invoke().orEmpty()

    val sorter: NativeDataTableSortState?
        get() = sortProvider?.invoke()

    val sorters: List<NativeDataTableSortState>
        get() = sortersProvider?.invoke().orEmpty()

    val page: Int
        get() = pageProvider?.invoke() ?: 1

    fun clearFilters() = clearFiltersAction?.invoke()
    fun clearSorter() = clearSorterAction?.invoke()
    fun page(page: Int) = pageAction?.invoke(page)
    suspend fun scrollTo(left: Int? = null, top: Int? = null) = scrollToAction?.invoke(left, top)
    /** Unknown, selection, expand, and non-sortable columns are ignored. */
    fun sort(
        columnKey: Any,
        order: NativeDataTableSortOrder? = NativeDataTableSortOrder.Ascend,
    ) = sortAction?.invoke(columnKey, order)
    fun filters(filters: Map<Any, List<Any>>?) = filtersAction?.invoke(filters)
    fun downloadCsv(options: NativeDataTableCsvOptions = NativeDataTableCsvOptions()): String {
        return downloadCsvAction?.invoke(options).orEmpty()
    }
}

@Composable
fun rememberNativeDataTableController(): NativeDataTableController = remember { NativeDataTableController() }

private class NativeDataTableControllerBinding {
    var clearFilters: () -> Unit = {}
    var clearSorter: () -> Unit = {}
    var page: (Int) -> Unit = {}
    var scrollTo: suspend (left: Int?, top: Int?) -> Unit = { _, _ -> }
    var sort: (Any, NativeDataTableSortOrder?) -> Unit = { _, _ -> }
    var filters: (Map<Any, List<Any>>?) -> Unit = {}
    var filtersProvider: () -> Map<Any, List<Any>> = { emptyMap() }
    var sortProvider: () -> NativeDataTableSortState? = { null }
    var sortersProvider: () -> List<NativeDataTableSortState> = { emptyList() }
    var pageProvider: () -> Int = { 1 }
    var downloadCsv: (NativeDataTableCsvOptions) -> String = { "" }
}

internal data class NativeDataTableResolvedSortCommand(
    val columnKey: Any,
    val state: NativeDataTableSortState?,
)

internal data class NativeDataTableVirtualScrollTarget(
    val index: Int,
    val offsetPx: Int,
)

internal fun nativeDataTableVirtualScrollTarget(
    rowOffsetsPx: List<Int>,
    requestedTopPx: Int,
): NativeDataTableVirtualScrollTarget {
    if (rowOffsetsPx.size <= 1) return NativeDataTableVirtualScrollTarget(index = 0, offsetPx = 0)
    val target = requestedTopPx.coerceIn(0, rowOffsetsPx.last().coerceAtLeast(0))
    var low = 0
    var high = rowOffsetsPx.lastIndex - 1
    while (low < high) {
        val middle = (low + high + 1) ushr 1
        if (rowOffsetsPx[middle] <= target) {
            low = middle
        } else {
            high = middle - 1
        }
    }
    return NativeDataTableVirtualScrollTarget(
        index = low,
        offsetPx = (target - rowOffsetsPx[low]).coerceAtLeast(0),
    )
}

internal fun <T> nativeDataTableResolveControllerSortCommand(
    columns: List<NativeDataTableColumn<T>>,
    columnKey: Any,
    order: NativeDataTableSortOrder?,
): NativeDataTableResolvedSortCommand? {
    val column = nativeDataTableLeafColumns(columns).firstOrNull { candidate ->
        candidate.key == columnKey &&
            candidate.type == NativeDataTableColumnType.Default &&
            (candidate.sortable || candidate.sorter != null)
    } ?: return null
    return NativeDataTableResolvedSortCommand(
        columnKey = column.key,
        state = order?.let { NativeDataTableSortState(column.key, it, column.sorterPriority ?: 0) },
    )
}

private val NativeDataTableRootPartScope = NativeDataTablePartScope(NativeDataTablePart.Root)
private val NativeDataTableTablePartScope = NativeDataTablePartScope(NativeDataTablePart.Table)
private val NativeDataTableHeaderPartScope = NativeDataTablePartScope(NativeDataTablePart.Header)
private val NativeDataTableBodyPartScope = NativeDataTablePartScope(NativeDataTablePart.Body)
private val NativeDataTableSummaryPartScope = NativeDataTablePartScope(NativeDataTablePart.Summary)
private val NativeDataTableLoadingPartScope = NativeDataTablePartScope(NativeDataTablePart.Loading)
private val NativeDataTableEmptyPartScope = NativeDataTablePartScope(NativeDataTablePart.Empty)
private val NativeDataTablePaginationPartScope = NativeDataTablePartScope(NativeDataTablePart.Pagination)

private class NativeDataTableCustomizationRuntime {
    val tracker = NativePartInteractionTracker(NativeDataTableRootPartScope)
    val focusedScopes = mutableStateMapOf<NativeDataTablePartScope, Unit>()
    private val mountedScopes = linkedSetOf<NativeDataTablePartScope>()
    private val clickableScopes = linkedSetOf<NativeDataTablePartScope>()
    private val disabledScopes = linkedSetOf<NativeDataTablePartScope>()
    private val rowContextHandlers = mutableMapOf<Any, (Offset) -> Unit>()
    private var rootOriginInWindow: Offset = Offset.Zero

    fun updateRootCoordinates(coordinates: LayoutCoordinates) {
        tracker.updateRootCoordinates(coordinates)
        rootOriginInWindow = coordinates.localToWindow(Offset.Zero)
    }

    fun mount(scope: NativeDataTablePartScope) {
        mountedScopes += scope
    }

    fun unmount(scope: NativeDataTablePartScope) {
        mountedScopes -= scope
        clickableScopes -= scope
        disabledScopes -= scope
        focusedScopes.remove(scope)
        tracker.retainParts(mountedScopes)
    }

    fun setClickable(scope: NativeDataTablePartScope, clickable: Boolean) {
        if (clickable) clickableScopes += scope else clickableScopes -= scope
    }

    fun setDisabled(scope: NativeDataTablePartScope, disabled: Boolean) {
        if (disabled) disabledScopes += scope else disabledScopes -= scope
    }

    fun isDisabled(scope: NativeDataTablePartScope): Boolean = scope in disabledScopes

    fun setFocused(scope: NativeDataTablePartScope, focused: Boolean) {
        if (focused) focusedScopes[scope] = Unit else focusedScopes.remove(scope)
    }

    fun setRowContextHandler(rowKey: Any, handler: ((Offset) -> Unit)?) {
        if (handler == null) rowContextHandlers.remove(rowKey) else rowContextHandlers[rowKey] = handler
    }

    fun dispatchRowContext(scope: NativeDataTablePartScope, position: Offset) {
        scope.rowKey?.let { rowContextHandlers[it]?.invoke(rootOriginInWindow + position) }
    }

    fun isHandledByClickable(scope: NativeDataTablePartScope): Boolean {
        if (scope in clickableScopes) return true
        val rowKey = scope.rowKey ?: return false
        return NativeDataTablePartScope(
            part = NativeDataTablePart.Row,
            rowKey = rowKey,
            rowIndex = scope.rowIndex,
        ) in clickableScopes
    }
}

private class NativeDataTableGestureState {
    var pressedScope by mutableStateOf<NativeDataTablePartScope?>(null)
    var pendingPrimaryScope by mutableStateOf<NativeDataTablePartScope?>(null)
    var pendingPressPosition by mutableStateOf<Offset?>(null)
    var primaryGestureActive by mutableStateOf(false)
    var longPressJob by mutableStateOf<Job?>(null)
    var longPressFired by mutableStateOf(false)
}

private class NativeDataTableCustomizationContext(
    val style: NativeDataTableStyle,
    val interactions: NativeDataTableInteractions,
    val runtime: NativeDataTableCustomizationRuntime,
    val enabled: Boolean,
    val loading: Boolean,
    val pressedScope: NativeDataTablePartScope?,
    val onActivate: (NativeDataTablePartScope, (() -> Unit)?, (() -> Unit)?) -> Unit,
    val onActivateWithEvent: (NativeDataTablePartScope, (() -> Unit)?, (() -> Unit)?, (NativePointerEvent) -> Unit) -> Unit,
    val onFocusChange: (NativeDataTablePartScope, Boolean) -> Unit,
) {
    fun isFocused(scope: NativeDataTablePartScope): Boolean = scope in runtime.focusedScopes
}

@Composable
private fun nativeDataTablePartTargetModifier(
    modifier: Modifier,
    customization: NativeDataTableCustomizationContext,
    scope: NativeDataTablePartScope,
    inspectionState: NativePartState? = null,
    hovered: Boolean,
    observeFocus: Boolean = true,
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val inspected = if (inspectionState != null) {
        modifier.nativePartInspection(
            component = "NativeDataTable",
            part = nativeInspectionPartName(scope.part),
            stableKey = nativeInspectionCompositeKey(scope.rowKey, scope.columnKey),
            state = inspectionState,
            properties = nativeInspectionProperties(
                "rowIndex" to scope.rowIndex.takeIf { it >= 0 }?.let { nativeInspectionNumber(it) },
            ),
        )
    } else {
        modifier
    }
    val style = customization.style.resolve(scope.part)
    val interactions = customization.interactions.resolve(scope)
    if (!customization.enabled || (style == null && interactions == null)) return inspected
    val currentHovered by rememberUpdatedState(hovered)
    val currentInteractions by rememberUpdatedState(customization.interactions)
    DisposableEffect(customization.runtime, scope) {
        customization.runtime.mount(scope)
        onDispose {
            if (currentHovered) currentInteractions.resolve(scope)?.onHoverChange?.invoke(false)
            customization.runtime.unmount(scope)
        }
    }
    val focusModifier = if (observeFocus) {
        Modifier.onFocusChanged { customization.onFocusChange(scope, it.isFocused) }
    } else {
        Modifier
    }
    return Modifier
        .onGloballyPositioned { customization.runtime.tracker.updatePartBounds(scope, it) }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            onHoverChange(true)
            currentInteractions.resolve(scope)?.onHoverChange?.invoke(true)
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            onHoverChange(false)
            currentInteractions.resolve(scope)?.onHoverChange?.invoke(false)
        }
        .then(focusModifier)
        .then(inspected)
}

@Composable
private fun nativeDataTableCustomizedModifier(
    modifier: Modifier,
    customization: NativeDataTableCustomizationContext,
    scope: NativeDataTablePartScope,
    disabled: Boolean = false,
    hovered: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    checked: Boolean = false,
    sorting: Boolean = false,
    filtered: Boolean = false,
    striped: Boolean = false,
    fixed: NativeDataTableFixed? = null,
    columnType: NativeDataTableColumnType? = null,
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val state = nativeDataTablePartState(
        scope = scope,
        disabled = disabled || customization.loading,
        loading = customization.loading,
        hovered = hovered,
        pressed = customization.pressedScope == scope,
        focused = customization.isFocused(scope),
        selected = selected,
        expanded = expanded,
        checked = checked,
        sorting = sorting,
        filtered = filtered,
        striped = striped,
        fixed = fixed,
        columnType = columnType,
    )
    val styleModifier = customization.style.resolve(scope.part)?.resolve(state) ?: Modifier
    SideEffect {
        customization.runtime.setDisabled(scope, disabled || customization.loading)
    }
    return nativeDataTablePartTargetModifier(
        modifier = modifier.then(styleModifier),
        customization = customization,
        scope = scope,
        inspectionState = state.state,
        hovered = hovered,
        onHoverChange = onHoverChange,
    )
}

@Composable
fun <T> NativeDataTable(
    columns: List<NativeDataTableColumn<T>>,
    data: List<T>,
    modifier: Modifier = Modifier,
    rowKey: (T) -> Any = { it as Any },
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = true,
    bottomBordered: Boolean = !bordered,
    lastRowBordered: Boolean = false,
    singleLine: Boolean = true,
    singleColumn: Boolean = false,
    striped: Boolean = false,
    remote: Boolean = false,
    loading: Boolean = false,
    minHeight: Dp? = null,
    maxHeight: Dp? = null,
    scrollX: Dp? = null,
    virtualScroll: Boolean = false,
    virtualScrollX: Boolean = false,
    virtualScrollHeader: Boolean = false,
    headerHeight: Dp? = null,
    minRowHeight: Dp? = null,
    heightForRow: ((row: T, rowIndex: Int) -> Dp)? = null,
    pagination: NativeDataTablePagination? = null,
    paginateSinglePage: Boolean = true,
    paginationBehaviorOnFilter: NativeDataTablePaginationBehaviorOnFilter = NativeDataTablePaginationBehaviorOnFilter.Current,
    children: (T) -> List<T> = { emptyList() },
    indent: Dp = 16.dp,
    cascade: Boolean = true,
    allowCheckingNotLoaded: Boolean = false,
    checkedRowKeys: Set<Any>? = null,
    defaultCheckedRowKeys: Set<Any> = emptySet(),
    selectionMode: NativeDataTableSelectionMode = NativeDataTableSelectionMode.Multiple,
    expandedRowKeys: Set<Any>? = null,
    defaultExpandedRowKeys: Set<Any> = emptySet(),
    defaultExpandAll: Boolean = false,
    stickyExpandedRows: Boolean = false,
    controller: NativeDataTableController? = null,
    summary: ((List<T>) -> List<NativeDataTableSummaryCell>)? = null,
    summaryPlacement: NativeDataTableSummaryPlacement = NativeDataTableSummaryPlacement.Bottom,
    empty: (@Composable () -> Unit)? = null,
    loadingContent: (@Composable () -> Unit)? = null,
    renderCell: (@Composable NativeDataTableCellScope<T>.() -> Unit)? = null,
    renderExpandIcon: (@Composable NativeDataTableExpandIconScope<T>.() -> Unit)? = null,
    rowProps: ((row: T, rowIndex: Int) -> NativeDataTableRowProps<T>)? = null,
    rowModifier: ((row: T, rowIndex: Int) -> Modifier)? = null,
    getCsvCell: ((value: Any?, row: T, column: NativeDataTableColumn<T>) -> String)? = null,
    getCsvHeader: ((column: NativeDataTableColumn<T>) -> String)? = null,
    onLoad: ((T) -> Unit)? = null,
    onScroll: ((horizontal: Int, vertical: Int) -> Unit)? = null,
    onUnstableColumnResize: ((column: NativeDataTableColumn<T>, width: Dp) -> Unit)? = null,
    onUpdateSorter: ((NativeDataTableSortState?) -> Unit)? = null,
    onUpdateSorters: ((List<NativeDataTableSortState>) -> Unit)? = null,
    onUpdateFilters: ((Map<Any, List<Any>>) -> Unit)? = null,
    onUpdateCheckedRowKeys: ((Set<Any>, List<T>) -> Unit)? = null,
    onUpdateCheckedRowKeysWithMeta: ((Set<Any>, List<T>, NativeDataTableCheckMeta<T>) -> Unit)? = null,
    onUpdateExpandedRowKeys: ((Set<Any>, List<T>) -> Unit)? = null,
    onRowClick: ((T) -> Unit)? = null,
    onRowActivation: ((NativeDataTableRowActivation<T>) -> Unit)? = null,
    style: NativeDataTableStyle = NativeDataTableStyle(),
    interactions: NativeDataTableInteractions = NativeDataTableInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.dataTable
    val shape = RoundedCornerShape(tokens.borderRadius)
    val leafColumns = remember(columns) { nativeDataTableLeafColumns(columns) }
    val headerRows = remember(columns) { nativeDataTableHeaderRows(columns) }
    var innerSortStates by remember(columns) {
        mutableStateOf(
            leafColumns.mapNotNull { column ->
                column.defaultSortOrder?.let {
                    NativeDataTableSortState(
                        columnKey = column.key,
                        order = it,
                        priority = column.sorterPriority ?: 0,
                    )
                }
            },
        )
    }
    val innerFilters = remember(columns) {
        mutableStateMapOf<Any, List<Any>>().apply {
            leafColumns.forEach { column ->
                if (column.defaultFilterValues.isNotEmpty()) {
                    put(column.key, column.defaultFilterValues)
                }
            }
        }
    }
    var innerPage by remember(pagination?.defaultPage) { mutableStateOf(pagination?.defaultPage ?: 1) }
    var innerPageSize by remember(pagination?.defaultPageSize) {
        mutableStateOf((pagination?.defaultPageSize ?: 10).coerceAtLeast(1))
    }
    var innerCheckedKeys by remember(defaultCheckedRowKeys) { mutableStateOf(defaultCheckedRowKeys) }
    var innerExpandedKeys by remember(data, defaultExpandedRowKeys, defaultExpandAll, children) {
        mutableStateOf(
            if (defaultExpandAll) nativeDataTableAllKeys(data, rowKey, children).toSet() else defaultExpandedRowKeys,
        )
    }
    val resizableWidths = remember(columns) { mutableStateMapOf<Any, Dp>() }
    val controllerBinding = remember { NativeDataTableControllerBinding() }
    val hasCustomization = style != NativeDataTableStyle() || interactions != NativeDataTableInteractions()
    val customizationRuntime = remember { NativeDataTableCustomizationRuntime() }
    val gestureState = remember { NativeDataTableGestureState() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    var rootHovered by remember { mutableStateOf(false) }
    var rootFocused by remember { mutableStateOf(false) }

    val controlledSortColumns = leafColumns.filter { it.sortOrderControlled || it.sortOrder != null }
    val controlledSortStates = controlledSortColumns.mapNotNull { column ->
        column.sortOrder?.let {
            NativeDataTableSortState(
                columnKey = column.key,
                order = it,
                priority = column.sorterPriority ?: 0,
            )
        }
    }
    val sortStates = if (controlledSortColumns.isNotEmpty()) controlledSortStates else innerSortStates
    val sortState = sortStates.firstOrNull()
    val filterState = remember(leafColumns, innerFilters.toMap()) {
        leafColumns.mapNotNull { column ->
            val values = column.filterValues ?: innerFilters[column.key].orEmpty()
            if (values.isEmpty()) null else column.key to values
        }.toMap()
    }
    val filteredData = remember(data, leafColumns, filterState, remote) {
        if (remote) data else nativeDataTableApplyFilters(data, leafColumns, filterState)
    }
    val sortedData = remember(filteredData, leafColumns, sortStates, remote) {
        if (remote) filteredData else nativeDataTableApplySorters(filteredData, leafColumns, sortStates)
    }
    val allInputRows = remember(data, children) { nativeDataTableAllRows(data, children) }
    val allFilteredTreeRows = remember(sortedData, children, rowKey) {
        nativeDataTableDisplayRows(
            data = sortedData,
            rowKey = rowKey,
            children = children,
            expandedKeys = nativeDataTableAllKeys(sortedData, rowKey, children).toSet(),
        )
    }
    val treeDisplayRows = remember(sortedData, expandedRowKeys, innerExpandedKeys, children, rowKey) {
        nativeDataTableDisplayRows(
            data = sortedData,
            rowKey = rowKey,
            children = children,
            expandedKeys = expandedRowKeys ?: innerExpandedKeys,
        )
    }
    val pageSize = (pagination?.pageSize ?: innerPageSize).coerceAtLeast(1)
    val paginationItemCount = if (remote) pagination?.itemCount else treeDisplayRows.size
    val pageCount = nativeDataTableResolvedPageCount(
        remote = remote,
        paginationItemCount = pagination?.itemCount,
        paginationPageCount = pagination?.pageCount,
        localItemCount = treeDisplayRows.size,
        pageSize = pageSize,
    )
    val currentPage = (pagination?.page ?: innerPage).coerceIn(1, pageCount)
    val displayRows = remember(treeDisplayRows, pagination, pageSize, currentPage, remote) {
        if (pagination == null || remote) {
            treeDisplayRows
        } else {
            nativeDataTablePaginate(treeDisplayRows, currentPage, pageSize)
        }
    }
    val checkedKeys = checkedRowKeys ?: innerCheckedKeys
    val expandedKeys = expandedRowKeys ?: innerExpandedKeys

    fun updateSort(columnKey: Any?, next: NativeDataTableSortState?) {
        val nextSortStates = nativeDataTableNextSortStates(sortStates, columnKey, next)
        if (controlledSortColumns.isEmpty()) {
            innerSortStates = nextSortStates
        }
        onUpdateSorter?.invoke(nextSortStates.firstOrNull())
        onUpdateSorters?.invoke(nextSortStates)
    }

    fun updatePage(next: Int) {
        val safePage = next.coerceIn(1, pageCount)
        if (pagination?.page == null) innerPage = safePage
        pagination?.onUpdatePage?.invoke(safePage)
    }

    fun updatePageSize(next: Int) {
        val safeSize = next.coerceAtLeast(1)
        if (pagination?.pageSize == null) innerPageSize = safeSize
        pagination?.onUpdatePageSize?.invoke(safeSize)
        val nextItemCount = if (remote) pagination?.itemCount ?: treeDisplayRows.size else treeDisplayRows.size
        val nextPageCount = nativeDataTablePageCount(
            itemCount = nextItemCount,
            pageSize = safeSize,
        )
        if (currentPage > nextPageCount) {
            updatePage(nextPageCount)
        }
    }

    fun updatePageAfterFilter(nextFilters: Map<Any, List<Any>>) {
        if (pagination == null || remote) return
        val nextItemCount = nativeDataTableDisplayRows(
            data = nativeDataTableApplyFilters(data, leafColumns, nextFilters),
            rowKey = rowKey,
            children = children,
            expandedKeys = expandedKeys,
        ).size
        val nextPage = nativeDataTablePageAfterFilter(currentPage, nextItemCount, pageSize, paginationBehaviorOnFilter)
        if (nextPage != currentPage) updatePage(nextPage)
    }

    fun updateFilter(columnKey: Any, values: List<Any>) {
        if (leafColumns.firstOrNull { it.key == columnKey }?.filterValues == null) {
            if (values.isEmpty()) {
                innerFilters.remove(columnKey)
            } else {
                innerFilters[columnKey] = values
            }
        }
        val next = leafColumns.mapNotNull { column ->
            val resolved = if (column.key == columnKey) {
                values
            } else {
                column.filterValues ?: innerFilters[column.key].orEmpty()
            }
            if (resolved.isEmpty()) null else column.key to resolved
        }.toMap()
        onUpdateFilters?.invoke(next)
        updatePageAfterFilter(next)
    }

    fun clearFilters() {
        innerFilters.clear()
        onUpdateFilters?.invoke(emptyMap())
        updatePageAfterFilter(emptyMap())
    }

    fun replaceFilters(nextFilters: Map<Any, List<Any>>?) {
        innerFilters.clear()
        nextFilters.orEmpty().forEach { (key, values) ->
            if (values.isNotEmpty() && leafColumns.firstOrNull { it.key == key }?.filterValues == null) {
                innerFilters[key] = values
            }
        }
        val resolved = leafColumns.mapNotNull { column ->
            val values = column.filterValues ?: innerFilters[column.key].orEmpty()
            if (values.isEmpty()) null else column.key to values
        }.toMap()
        onUpdateFilters?.invoke(resolved)
        updatePageAfterFilter(resolved)
    }

    fun updateChecked(
        next: Set<Any>,
        row: T?,
        action: NativeDataTableCheckAction,
    ) {
        if (checkedRowKeys == null) innerCheckedKeys = next
        val selectedRows = allInputRows.filter { rowKey(it) in next }
        onUpdateCheckedRowKeys?.invoke(next, selectedRows)
        onUpdateCheckedRowKeysWithMeta?.invoke(
            next,
            selectedRows,
            NativeDataTableCheckMeta(row = row, action = action),
        )
    }

    fun updateExpanded(next: Set<Any>) {
        if (expandedRowKeys == null) innerExpandedKeys = next
        onUpdateExpandedRowKeys?.invoke(next, allInputRows.filter { rowKey(it) in next })
    }

    fun dispatchPartInteraction(
        snapshot: NativePartPointerSnapshot<NativeDataTablePartScope>,
        kind: NativeInteractionKind,
        builtIn: (() -> Unit)? = null,
        compatibility: (() -> Unit)? = null,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        val resolvedCompatibility = when {
            compatibility != null -> compatibility
            kind == NativeInteractionKind.ContextClick && snapshot.part.rowKey != null -> {
                { customizationRuntime.dispatchRowContext(snapshot.part, snapshot.position) }
            }
            else -> null
        }
        dispatchNativeDataTableOperation(
            enabled = !loading && !customizationRuntime.isDisabled(snapshot.part),
            builtIn = builtIn,
            compatibility = resolvedCompatibility,
            part = currentInteractions.resolve(snapshot.part),
            root = currentInteractions.root,
            partIsRoot = snapshot.part == NativeDataTableRootPartScope,
            kind = kind,
            event = event,
        )
        return event
    }

    fun performPrimaryClick(
        ownerScope: NativeDataTablePartScope,
        builtIn: (() -> Unit)?,
        compatibility: (() -> Unit)?,
        onEvent: ((NativePointerEvent) -> Unit)? = null,
    ) {
        if (!hasCustomization) {
            builtIn?.invoke()
            compatibility?.invoke()
            return
        }
        val captured = customizationRuntime.tracker.takePrimaryOrKeyboard()
        val snapshot = if (
            captured.button == NativePointerButton.Keyboard &&
            captured.part == NativeDataTableRootPartScope
        ) {
            captured.copy(part = ownerScope)
        } else {
            captured
        }
        gestureState.pendingPrimaryScope = null
        gestureState.pendingPressPosition = null
        gestureState.primaryGestureActive = false
        gestureState.pressedScope = null
        if (gestureState.longPressFired) {
            gestureState.longPressFired = false
            return
        }
        val event = dispatchPartInteraction(
            snapshot = snapshot,
            kind = NativeInteractionKind.Click,
            builtIn = builtIn,
            compatibility = compatibility,
        )
        onEvent?.invoke(event)
        if (!customizationRuntime.isDisabled(snapshot.part) && customizationRuntime.tracker.isDoubleClick(snapshot)) {
            dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

    fun updateFocusedScope(scope: NativeDataTablePartScope, focused: Boolean) {
        if (!hasCustomization) return
        val changed = (scope in customizationRuntime.focusedScopes) != focused
        if (!changed) return
        customizationRuntime.setFocused(scope, focused)
        currentInteractions.resolve(scope)?.onFocusChange?.invoke(focused)
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        gestureState.longPressJob?.cancel()
        gestureState.longPressJob = null
        customizationRuntime.tracker.cancelPending()
        gestureState.pressedScope = null
        gestureState.pendingPrimaryScope = null
        gestureState.pendingPressPosition = null
        gestureState.primaryGestureActive = false
        if (resetLongPress) gestureState.longPressFired = false
    }

    LaunchedEffect(hasCustomization, loading, data, interactions) {
        cancelPendingGesture(resetLongPress = true)
        if (!hasCustomization) {
            rootHovered = false
            customizationRuntime.focusedScopes.clear()
        }
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
    }

    val rootGestureModifier = if (hasCustomization) {
        Modifier
            .onGloballyPositioned(customizationRuntime::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed || loading) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                cancelPendingGesture(resetLongPress = true)
                val snapshot = customizationRuntime.tracker.snapshot(pointerEvent)
                if (customizationRuntime.isDisabled(snapshot.part)) return@nativeOnPointerEvent
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        customizationRuntime.tracker.rememberContext(snapshot)
                        gestureState.pressedScope = snapshot.part
                        gestureState.pendingPressPosition = snapshot.position
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        customizationRuntime.tracker.rememberPrimary(snapshot)
                        gestureState.pressedScope = snapshot.part
                        gestureState.pendingPrimaryScope = snapshot.part
                        gestureState.pendingPressPosition = snapshot.position
                        gestureState.primaryGestureActive = true
                        gestureState.longPressFired = false
                        if (
                            currentInteractions.resolve(snapshot.part)?.onLongPress != null ||
                            currentInteractions.root?.onLongPress != null
                        ) {
                            gestureState.longPressJob = customizationScope.launch {
                                delay(500L)
                                if (
                                    gestureState.primaryGestureActive &&
                                    customizationRuntime.tracker.isPartTracked(snapshot.part) &&
                                    !loading &&
                                    !customizationRuntime.isDisabled(snapshot.part)
                                ) {
                                    gestureState.longPressFired = true
                                    dispatchPartInteraction(snapshot, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = gestureState.pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                val currentScope = gestureState.pendingPrimaryScope ?: gestureState.pressedScope
                if (
                    currentScope?.let(customizationRuntime::isDisabled) == true ||
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || loading) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                if (change.isConsumed) {
                    val pendingScope = gestureState.pendingPrimaryScope
                    if (pendingScope == null || !customizationRuntime.isHandledByClickable(pendingScope)) {
                        cancelPendingGesture(resetLongPress = true)
                    }
                    return@nativeOnPointerEvent
                }
                gestureState.longPressJob?.cancel()
                gestureState.longPressJob = null
                val contextSnapshot = customizationRuntime.tracker.takeContext()
                if (contextSnapshot != null) {
                    val event = dispatchPartInteraction(contextSnapshot, NativeInteractionKind.ContextClick)
                    val suppressDefault = event.isConsumed ||
                        currentInteractions.resolve(contextSnapshot.part).suppressesDefaultContextMenu() ||
                        currentInteractions.root.suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                    customizationRuntime.tracker.cancelPrimary()
                    gestureState.pendingPrimaryScope = null
                    gestureState.longPressFired = false
                } else {
                    val primaryScope = gestureState.pendingPrimaryScope
                    if (primaryScope != null && !customizationRuntime.isHandledByClickable(primaryScope)) {
                        val snapshot = customizationRuntime.tracker.takePrimary()
                        if (snapshot != null && !gestureState.longPressFired) {
                            dispatchPartInteraction(snapshot, NativeInteractionKind.Click)
                            if (!customizationRuntime.isDisabled(snapshot.part) && customizationRuntime.tracker.isDoubleClick(snapshot)) {
                                dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
                            }
                        }
                        gestureState.pendingPrimaryScope = null
                        gestureState.longPressFired = false
                    }
                }
                gestureState.pressedScope = null
                gestureState.pendingPressPosition = null
                gestureState.primaryGestureActive = false
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
            }
    } else {
        Modifier
    }

    val rootState = nativeDataTablePartState(
        scope = NativeDataTableRootPartScope,
        disabled = loading,
        loading = loading,
        hovered = rootHovered,
        pressed = gestureState.pressedScope != null,
        focused = rootFocused,
        selected = checkedKeys.isNotEmpty(),
        expanded = expandedKeys.isNotEmpty(),
        checked = checkedKeys.isNotEmpty(),
        sorting = sortStates.isNotEmpty(),
        filtered = filterState.isNotEmpty(),
        striped = striped,
    )
    val rootStyleModifier = style.root?.resolve(rootState) ?: Modifier
    val customization = NativeDataTableCustomizationContext(
        style = style,
        interactions = interactions,
        runtime = customizationRuntime,
        enabled = hasCustomization,
        loading = loading,
        pressedScope = gestureState.pressedScope,
        onActivate = ::performPrimaryClick,
        onActivateWithEvent = { ownerScope, builtIn, compatibility, onEvent ->
            performPrimaryClick(ownerScope, builtIn, compatibility, onEvent)
        },
        onFocusChange = ::updateFocusedScope,
    )
    val rootTargetModifier = nativeDataTablePartTargetModifier(
        modifier = Modifier,
        customization = customization,
        scope = NativeDataTableRootPartScope,
        hovered = rootHovered,
        observeFocus = false,
        onHoverChange = { rootHovered = it },
    )

    fun downloadCsv(options: NativeDataTableCsvOptions): String {
        val exportRows = if (options.keepOriginalData) data else displayRows.map { it.row }
        return nativeDataTableGenerateCsv(
            columns = leafColumns,
            data = exportRows,
            getCsvHeader = getCsvHeader,
            getCsvCell = getCsvCell,
        )
    }

    NativeComponentInspection(
        component = "NativeDataTable",
        modifier = modifier,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "size" to nativeInspectionChoice(size),
            "rowCount" to nativeInspectionNumber(data.size),
            "columnCount" to nativeInspectionNumber(leafColumns.size),
            "loading" to nativeInspectionBoolean(loading),
            "virtualScroll" to nativeInspectionBoolean(virtualScroll),
            "virtualScrollX" to nativeInspectionBoolean(virtualScrollX),
        ),
    ) { inspectedModifier ->
    Column(
        modifier = inspectedModifier
            .fillMaxWidth()
            .then(rootStyleModifier)
            .then(rootTargetModifier)
            .then(rootGestureModifier)
            .onFocusChanged {
                if (rootFocused != it.hasFocus) {
                    rootFocused = it.hasFocus
                    updateFocusedScope(NativeDataTableRootPartScope, it.hasFocus)
                }
            },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val resolvedColumns = remember(leafColumns, maxWidth, scrollX, density, resizableWidths.toMap()) {
                nativeDataTableResolveColumns(
                    columns = leafColumns,
                    availableWidth = scrollX,
                    minAvailableWidth = maxWidth,
                    density = density,
                    resizedWidths = resizableWidths.toMap(),
                )
            }
            val totalWidth = resolvedColumns.fold(0.dp) { acc, column -> acc + column.width }
            val fixedMetrics = remember(resolvedColumns, density) {
                nativeDataTableFixedMetrics(resolvedColumns, density)
            }
            val viewportWidthPx = with(density) { maxWidth.roundToPx() }
            val horizontalScrollState = rememberScrollState()
            val verticalScrollState = rememberScrollState()
            val virtualLazyListState = rememberLazyListState()
            var virtualScrollTop by remember { mutableStateOf(0) }
            val resolvedRowHeight = minRowHeight ?: tokens.rowHeight(size)
            val virtualRowOffsets = remember(displayRows, resolvedRowHeight, heightForRow, density) {
                val offsets = mutableListOf(0)
                var current = 0
                displayRows.forEach { displayRow ->
                    val rowHeightPx = with(density) {
                        nativeDataTableResolvedRowHeight(
                            heightForRow?.invoke(displayRow.row, displayRow.rowIndex),
                            resolvedRowHeight,
                        ).roundToPx()
                    }
                    current = (current.toLong() + rowHeightPx.coerceAtLeast(0))
                        .coerceAtMost(Int.MAX_VALUE.toLong())
                        .toInt()
                    offsets += current
                }
                offsets
            }
            val horizontalScrollbarInset = if (horizontalScrollState.maxValue > 0) {
                NativeThemeDefaults.semantic.scrollbar.height + 4.dp
            } else {
                0.dp
            }
            var tableHovered by remember { mutableStateOf(false) }
            var loadingHovered by remember { mutableStateOf(false) }
            val tableCustomizationModifier = nativeDataTableCustomizedModifier(
                modifier = Modifier,
                customization = customization,
                scope = NativeDataTableTablePartScope,
                disabled = loading,
                hovered = tableHovered,
                selected = checkedKeys.isNotEmpty(),
                expanded = expandedKeys.isNotEmpty(),
                checked = checkedKeys.isNotEmpty(),
                sorting = sortStates.isNotEmpty(),
                filtered = filterState.isNotEmpty(),
                striped = striped,
                onHoverChange = { tableHovered = it },
            )

            controllerBinding.clearFilters = ::clearFilters
            controllerBinding.clearSorter = { updateSort(null, null) }
            controllerBinding.page = ::updatePage
            controllerBinding.scrollTo = { left, top ->
                left?.let { horizontalScrollState.scrollTo(it.coerceAtLeast(0)) }
                top?.let { requestedTop ->
                    if (virtualScroll) {
                        val target = nativeDataTableVirtualScrollTarget(virtualRowOffsets, requestedTop)
                        virtualLazyListState.scrollToItem(target.index, target.offsetPx)
                    } else {
                        verticalScrollState.scrollTo(requestedTop.coerceAtLeast(0))
                    }
                }
            }
            controllerBinding.sort = { key, order ->
                nativeDataTableResolveControllerSortCommand(leafColumns, key, order)?.let { command ->
                    updateSort(command.columnKey, command.state)
                }
            }
            controllerBinding.filters = ::replaceFilters
            controllerBinding.filtersProvider = { filterState }
            controllerBinding.sortProvider = { sortState }
            controllerBinding.sortersProvider = { sortStates }
            controllerBinding.pageProvider = { currentPage }
            controllerBinding.downloadCsv = ::downloadCsv

            val installedClearFilters = remember(controller, controllerBinding) { { controllerBinding.clearFilters() } }
            val installedClearSorter = remember(controller, controllerBinding) { { controllerBinding.clearSorter() } }
            val installedPage = remember(controller, controllerBinding) { { page: Int -> controllerBinding.page(page) } }
            val installedScrollTo = remember(controller, controllerBinding) {
                suspend { left: Int?, top: Int? -> controllerBinding.scrollTo(left, top) }
            }
            val installedSort = remember(controller, controllerBinding) {
                { key: Any, order: NativeDataTableSortOrder? -> controllerBinding.sort(key, order) }
            }
            val installedFilters = remember(controller, controllerBinding) {
                { filters: Map<Any, List<Any>>? -> controllerBinding.filters(filters) }
            }
            val installedFiltersProvider = remember(controller, controllerBinding) { { controllerBinding.filtersProvider() } }
            val installedSortProvider = remember(controller, controllerBinding) { { controllerBinding.sortProvider() } }
            val installedSortersProvider = remember(controller, controllerBinding) { { controllerBinding.sortersProvider() } }
            val installedPageProvider = remember(controller, controllerBinding) { { controllerBinding.pageProvider() } }
            val installedDownloadCsv = remember(controller, controllerBinding) {
                { options: NativeDataTableCsvOptions -> controllerBinding.downloadCsv(options) }
            }

            controller?.clearFiltersAction = installedClearFilters
            controller?.clearSorterAction = installedClearSorter
            controller?.pageAction = installedPage
            controller?.scrollToAction = installedScrollTo
            controller?.sortAction = installedSort
            controller?.filtersAction = installedFilters
            controller?.filtersProvider = installedFiltersProvider
            controller?.sortProvider = installedSortProvider
            controller?.sortersProvider = installedSortersProvider
            controller?.pageProvider = installedPageProvider
            controller?.downloadCsvAction = installedDownloadCsv

            DisposableEffect(controller) {
                onDispose {
                    if (controller?.clearFiltersAction === installedClearFilters) controller.clearFiltersAction = null
                    if (controller?.clearSorterAction === installedClearSorter) controller.clearSorterAction = null
                    if (controller?.pageAction === installedPage) controller.pageAction = null
                    if (controller?.scrollToAction === installedScrollTo) controller.scrollToAction = null
                    if (controller?.sortAction === installedSort) controller.sortAction = null
                    if (controller?.filtersAction === installedFilters) controller.filtersAction = null
                    if (controller?.filtersProvider === installedFiltersProvider) controller.filtersProvider = null
                    if (controller?.sortProvider === installedSortProvider) controller.sortProvider = null
                    if (controller?.sortersProvider === installedSortersProvider) controller.sortersProvider = null
                    if (controller?.pageProvider === installedPageProvider) controller.pageProvider = null
                    if (controller?.downloadCsvAction === installedDownloadCsv) controller.downloadCsvAction = null
                }
            }

            LaunchedEffect(onScroll, horizontalScrollState, verticalScrollState, virtualScroll, virtualScrollTop) {
                if (onScroll == null) return@LaunchedEffect
                snapshotFlow {
                    horizontalScrollState.value to if (virtualScroll) virtualScrollTop else verticalScrollState.value
                }
                    .distinctUntilChanged()
                    .collect { (horizontal, vertical) -> onScroll(horizontal, vertical) }
            }

            val tableModifier = Modifier
                .fillMaxWidth()
                .then(if (bordered) Modifier.clip(shape).border(1.dp, tokens.borderColor, shape) else Modifier)
                .then(tableCustomizationModifier)

            Box(modifier = tableModifier) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = horizontalScrollbarInset)
                        .horizontalScroll(horizontalScrollState),
                ) {
                    Box(
                        modifier = Modifier
                            .width(totalWidth)
                            .then(if (!bordered) Modifier else Modifier.background(tokens.tdColor)),
                    ) {
                        NativeDataTableSurface(
                            columns = resolvedColumns,
                            headerRows = headerRows,
                            rows = displayRows,
                            allRows = allFilteredTreeRows,
                            rowKey = rowKey,
                            size = size,
                            tokens = tokens,
                            bordered = bordered,
                            bottomBordered = bottomBordered,
                            lastRowBordered = lastRowBordered,
                            singleLine = singleLine,
                            singleColumn = singleColumn,
                            striped = striped,
                            sortStates = sortStates,
                            filterState = filterState,
                            checkedKeys = checkedKeys,
                            selectionMode = selectionMode,
                            expandedKeys = expandedKeys,
                            children = children,
                            indent = indent,
                            cascade = cascade,
                            allowCheckingNotLoaded = allowCheckingNotLoaded,
                            minHeight = minHeight,
                            maxHeight = maxHeight,
                            virtualScroll = virtualScroll,
                            virtualScrollX = virtualScrollX,
                            virtualScrollHeader = virtualScrollHeader,
                            headerHeight = headerHeight,
                            minRowHeight = minRowHeight,
                            heightForRow = heightForRow,
                            verticalScrollState = verticalScrollState,
                            virtualLazyListState = virtualLazyListState,
                            virtualRowOffsets = virtualRowOffsets,
                            summaryCells = summary?.invoke(displayRows.map { it.row }).orEmpty(),
                            summaryPlacement = summaryPlacement,
                            empty = empty,
                            renderCell = renderCell,
                            renderExpandIcon = renderExpandIcon,
                            rowProps = rowProps,
                            rowModifier = rowModifier,
                            loading = loading,
                            stickyExpandedRows = stickyExpandedRows,
                            horizontalScrollPx = horizontalScrollState.value,
                            viewportWidthPx = viewportWidthPx,
                            fixedMetrics = fixedMetrics,
                            onVirtualScrollChange = { virtualScrollTop = it },
                            onSortChange = ::updateSort,
                            onFilterChange = ::updateFilter,
                            onCheckedChange = ::updateChecked,
                            onExpandedChange = ::updateExpanded,
                            onLoad = onLoad,
                            onColumnResize = { column, width, finished ->
                                resizableWidths[column.key] = width
                                if (finished) onUnstableColumnResize?.invoke(column, width)
                            },
                            onRowClick = onRowClick,
                            onRowActivation = onRowActivation,
                            customization = customization,
                        )
                        if (loading) {
                            val loadingCustomizationModifier = nativeDataTableCustomizedModifier(
                                modifier = Modifier,
                                customization = customization,
                                scope = NativeDataTableLoadingPartScope,
                                disabled = true,
                                hovered = loadingHovered,
                                selected = checkedKeys.isNotEmpty(),
                                expanded = expandedKeys.isNotEmpty(),
                                checked = checkedKeys.isNotEmpty(),
                                sorting = sortStates.isNotEmpty(),
                                filtered = filterState.isNotEmpty(),
                                striped = striped,
                                onHoverChange = { loadingHovered = it },
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(tokens.tdColor.copy(alpha = tokens.opacityLoading))
                                    .then(loadingCustomizationModifier),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (loadingContent != null) {
                                    loadingContent()
                                } else {
                                    NativeSpin(
                                        size = tokens.loadingSize,
                                        color = tokens.loadingColor,
                                    )
                                }
                            }
                        }
                    }
                }
                NativeScrollStateHorizontalScrollbar(
                    state = horizontalScrollState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                )
            }
        }

        if (pagination != null) {
            if (paginateSinglePage || pageCount > 1) {
                NativeDataTablePaginationBar(
                    pagination = pagination,
                    currentPage = currentPage,
                    pageCount = pageCount,
                    pageSize = pageSize,
                    itemCount = paginationItemCount,
                    tokens = tokens,
                    onUpdatePage = ::updatePage,
                    onUpdatePageSize = ::updatePageSize,
                    customization = customization,
                )
            }
        }
    }
    }
}

@Composable
private fun <T> NativeDataTableSurface(
    columns: List<NativeDataTableResolvedColumn<T>>,
    headerRows: List<List<NativeDataTableHeaderCellInfo<T>>>,
    rows: List<NativeDataTableDisplayRow<T>>,
    allRows: List<NativeDataTableDisplayRow<T>>,
    rowKey: (T) -> Any,
    size: NativeSize,
    tokens: NativeDataTableTokens,
    bordered: Boolean,
    bottomBordered: Boolean,
    lastRowBordered: Boolean,
    singleLine: Boolean,
    singleColumn: Boolean,
    striped: Boolean,
    sortStates: List<NativeDataTableSortState>,
    filterState: Map<Any, List<Any>>,
    checkedKeys: Set<Any>,
    selectionMode: NativeDataTableSelectionMode,
    expandedKeys: Set<Any>,
    children: (T) -> List<T>,
    indent: Dp,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
    minHeight: Dp?,
    maxHeight: Dp?,
    virtualScroll: Boolean,
    virtualScrollX: Boolean,
    virtualScrollHeader: Boolean,
    headerHeight: Dp?,
    minRowHeight: Dp?,
    heightForRow: ((row: T, rowIndex: Int) -> Dp)?,
    verticalScrollState: ScrollState,
    virtualLazyListState: LazyListState,
    virtualRowOffsets: List<Int>,
    summaryCells: List<NativeDataTableSummaryCell>,
    summaryPlacement: NativeDataTableSummaryPlacement,
    empty: (@Composable () -> Unit)?,
    renderCell: (@Composable NativeDataTableCellScope<T>.() -> Unit)?,
    renderExpandIcon: (@Composable NativeDataTableExpandIconScope<T>.() -> Unit)?,
    rowProps: ((row: T, rowIndex: Int) -> NativeDataTableRowProps<T>)?,
    rowModifier: ((row: T, rowIndex: Int) -> Modifier)?,
    loading: Boolean,
    stickyExpandedRows: Boolean,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
    onVirtualScrollChange: (Int) -> Unit,
    onSortChange: (Any, NativeDataTableSortState?) -> Unit,
    onFilterChange: (Any, List<Any>) -> Unit,
    onCheckedChange: (Set<Any>, T?, NativeDataTableCheckAction) -> Unit,
    onExpandedChange: (Set<Any>) -> Unit,
    onLoad: ((T) -> Unit)?,
    onColumnResize: (NativeDataTableColumn<T>, Dp, Boolean) -> Unit,
    onRowClick: ((T) -> Unit)?,
    onRowActivation: ((NativeDataTableRowActivation<T>) -> Unit)?,
    customization: NativeDataTableCustomizationContext,
) {
    val rowHeight = minRowHeight ?: tokens.rowHeight(size)
    val headerRowHeight = headerHeight ?: rowHeight
    val density = LocalDensity.current
    val columnWidthsPx = remember(columns, density) {
        columns.map { resolved -> with(density) { resolved.width.roundToPx() } }
    }
    val fixedColumnIndices = remember(columns) {
        columns.mapIndexedNotNull { index, resolved -> index.takeIf { resolved.column.fixed != null } }.toSet()
    }
    val virtualColumnIndices = remember(
        virtualScrollX,
        columnWidthsPx,
        fixedColumnIndices,
        horizontalScrollPx,
        viewportWidthPx,
    ) {
        if (virtualScrollX) {
            nativeDataTableVirtualColumnIndices(
                columnWidthsPx = columnWidthsPx,
                fixedColumnIndices = fixedColumnIndices,
                horizontalScrollPx = horizontalScrollPx,
                viewportWidthPx = viewportWidthPx,
            )
        } else {
            null
        }
    }
    val virtualHeaderColumnIndices = virtualColumnIndices.takeIf { virtualScrollHeader }
    val selectionColumn = remember(columns) { columns.firstOrNull { it.column.type == NativeDataTableColumnType.Selection }?.column }
    val pageSelectableRows = remember(rows, selectionColumn) { rows.filter { displayRow -> selectionColumn?.disabled?.invoke(displayRow.row) != true } }
    val allSelectableRows = remember(allRows, selectionColumn) { allRows.filter { displayRow -> selectionColumn?.disabled?.invoke(displayRow.row) != true } }
    val pageKeys = remember(pageSelectableRows) { pageSelectableRows.map { it.key }.toSet() }
    val allKeys = remember(allSelectableRows) { allSelectableRows.map { it.key }.toSet() }
    val selectedPageKeys = remember(pageKeys, checkedKeys) { pageKeys.intersect(checkedKeys) }
    val allPageSelected = pageKeys.isNotEmpty() && selectedPageKeys.size == pageKeys.size
    val somePageSelected = selectedPageKeys.isNotEmpty() && !allPageSelected
    val totalWidth = columns.fold(0.dp) { acc, column -> acc + column.width }
    val verticalScrollbarOffset = with(density) {
        horizontalScrollPx + viewportWidthPx - totalWidth.roundToPx()
    }
    val verticalScrollbarVisible = if (virtualScroll) {
        virtualLazyListState.canScrollBackward || virtualLazyListState.canScrollForward
    } else {
        maxHeight != null && verticalScrollState.maxValue > 0
    }
    val fixedViewportWidthPx = with(density) {
        val verticalScrollbarWidthPx = (NativeThemeDefaults.semantic.scrollbar.width + 4.dp).roundToPx()
        // 右固定列贴的是表体可视宽度；出现纵向滚动条时要扣掉轨道，阴影判断仍使用真实横向 viewport。
        nativeDataTableFixedViewportWidthPx(
            viewportWidthPx = viewportWidthPx,
            contentWidthPx = fixedMetrics.contentWidthPx,
            verticalScrollbarVisible = verticalScrollbarVisible,
            verticalScrollbarWidthPx = verticalScrollbarWidthPx,
        )
    }
    val summaryContent: @Composable () -> Unit = {
        if (summaryCells.isNotEmpty()) {
            NativeDataTableSummaryRow(
                columns = columns,
                summaryCells = summaryCells,
                height = rowHeight,
                tokens = tokens,
                size = size,
                singleLine = singleLine,
                drawBottom = bordered || bottomBordered,
                horizontalScrollPx = horizontalScrollPx,
                viewportWidthPx = fixedViewportWidthPx,
                shadowViewportWidthPx = viewportWidthPx,
                fixedMetrics = fixedMetrics,
                visibleColumnIndices = virtualColumnIndices,
                customization = customization,
            )
        }
    }

    var bodyHovered by remember { mutableStateOf(false) }
    val bodyCustomizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = NativeDataTableBodyPartScope,
        disabled = loading,
        hovered = bodyHovered,
        selected = checkedKeys.isNotEmpty(),
        expanded = expandedKeys.isNotEmpty(),
        checked = checkedKeys.isNotEmpty(),
        sorting = sortStates.isNotEmpty(),
        filtered = filterState.isNotEmpty(),
        striped = striped,
        onHoverChange = { bodyHovered = it },
    )

    Column(modifier = Modifier.width(columns.fold(0.dp) { acc, column -> acc + column.width })) {
        NativeDataTableHeaderRows(
            columns = columns,
            headerRows = headerRows,
            rowHeight = rowHeight,
            headerRowHeight = headerRowHeight,
            tokens = tokens,
            size = size,
            singleLine = singleLine,
            sortStates = sortStates,
            filterState = filterState,
            horizontalScrollPx = horizontalScrollPx,
            viewportWidthPx = fixedViewportWidthPx,
            shadowViewportWidthPx = viewportWidthPx,
            fixedMetrics = fixedMetrics,
            visibleColumnIndices = virtualHeaderColumnIndices,
            allPageSelected = allPageSelected,
            somePageSelected = somePageSelected,
            selectionMode = selectionMode,
            loading = loading,
            onSortChange = onSortChange,
            onFilterChange = onFilterChange,
            onColumnResize = onColumnResize,
            onToggleAll = {
                if (loading) return@NativeDataTableHeaderRows
                if (allPageSelected) {
                    onCheckedChange(checkedKeys - pageKeys, null, NativeDataTableCheckAction.UncheckAll)
                } else {
                    onCheckedChange(checkedKeys + pageKeys, null, NativeDataTableCheckAction.CheckAll)
                }
            },
            onSelectionOption = { option ->
                if (loading) return@NativeDataTableHeaderRows
                when (option.action) {
                    NativeDataTableSelectionAction.All -> {
                        onCheckedChange(checkedKeys + allKeys, null, NativeDataTableCheckAction.CheckAll)
                    }
                    NativeDataTableSelectionAction.None -> {
                        onCheckedChange(checkedKeys - allKeys, null, NativeDataTableCheckAction.UncheckAll)
                    }
                    NativeDataTableSelectionAction.Custom -> {
                        onCheckedChange(option.onSelect(pageSelectableRows.map { it.row }), null, NativeDataTableCheckAction.CheckAll)
                    }
                }
            },
            customization = customization,
        )

        if (summaryPlacement == NativeDataTableSummaryPlacement.Top) {
            summaryContent()
        }

        val body: @Composable () -> Unit = {
            if (rows.isEmpty()) {
                NativeDataTableEmptyBody(
                    totalWidth = totalWidth,
                    tokens = tokens,
                    bordered = bordered,
                    bottomBordered = bottomBordered,
                    empty = empty,
                    customization = customization,
                )
            } else if (virtualScroll) {
                LaunchedEffect(virtualLazyListState, virtualRowOffsets) {
                    snapshotFlow {
                        virtualLazyListState.firstVisibleItemIndex to virtualLazyListState.firstVisibleItemScrollOffset
                    }
                        .distinctUntilChanged()
                        .collect { (index, offset) ->
                            onVirtualScrollChange(virtualRowOffsets.getOrElse(index) { virtualRowOffsets.lastOrNull() ?: 0 } + offset)
                        }
                }
                Box(
                    modifier = Modifier.heightIn(min = minHeight ?: 0.dp, max = maxHeight ?: 320.dp),
                ) {
                    LazyColumn(
                        state = virtualLazyListState,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        itemsIndexed(rows, key = { _, displayRow -> displayRow.key }) { index, displayRow ->
                            NativeDataTableBodyBlock(
                                columns = columns,
                                displayRow = displayRow,
                                rowHeight = nativeDataTableResolvedRowHeight(heightForRow?.invoke(displayRow.row, displayRow.rowIndex), rowHeight),
                                tokens = tokens,
                                size = size,
                                striped = striped,
                                singleLine = singleLine,
                                singleColumn = singleColumn,
                                bordered = bordered,
                                bottomBordered = bottomBordered,
                                lastRowBordered = lastRowBordered,
                                sortStates = sortStates,
                                checkedKeys = checkedKeys,
                                selectionMode = selectionMode,
                                expandedKeys = expandedKeys,
                                rowKey = rowKey,
                                children = children,
                                indent = indent,
                                cascade = cascade,
                                allowCheckingNotLoaded = allowCheckingNotLoaded,
                                renderCell = renderCell,
                                renderExpandIcon = renderExpandIcon,
                                rowProps = rowProps,
                                rowModifier = rowModifier,
                                stickyExpandedRows = stickyExpandedRows,
                                horizontalScrollPx = horizontalScrollPx,
                                viewportWidthPx = fixedViewportWidthPx,
                                shadowViewportWidthPx = viewportWidthPx,
                                fixedMetrics = fixedMetrics,
                                visibleColumnIndices = virtualColumnIndices,
                                allRows = rows,
                                allowRowSpan = false,
                                rowOrdinal = index,
                                rowCount = rows.size,
                                loading = loading,
                                onCheckedChange = onCheckedChange,
                                onExpandedChange = onExpandedChange,
                                onLoad = onLoad,
                                onRowClick = onRowClick,
                                onRowActivation = onRowActivation,
                                customization = customization,
                            )
                        }
                    }
                    NativeLazyVerticalScrollbar(
                        state = virtualLazyListState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset { IntOffset(verticalScrollbarOffset, 0) }
                            .fillMaxHeight(),
                        itemSize = rowHeight,
                    )
                }
            } else {
                Column {
                    rows.forEachIndexed { index, displayRow ->
                        NativeDataTableBodyBlock(
                            columns = columns,
                            displayRow = displayRow,
                            rowHeight = nativeDataTableResolvedRowHeight(heightForRow?.invoke(displayRow.row, displayRow.rowIndex), rowHeight),
                            tokens = tokens,
                            size = size,
                            striped = striped,
                            singleLine = singleLine,
                            singleColumn = singleColumn,
                            bordered = bordered,
                            bottomBordered = bottomBordered,
                            lastRowBordered = lastRowBordered,
                            sortStates = sortStates,
                            checkedKeys = checkedKeys,
                            selectionMode = selectionMode,
                            expandedKeys = expandedKeys,
                            rowKey = rowKey,
                            children = children,
                            indent = indent,
                            cascade = cascade,
                            allowCheckingNotLoaded = allowCheckingNotLoaded,
                            renderCell = renderCell,
                            renderExpandIcon = renderExpandIcon,
                            rowProps = rowProps,
                            rowModifier = rowModifier,
                            stickyExpandedRows = stickyExpandedRows,
                            horizontalScrollPx = horizontalScrollPx,
                            viewportWidthPx = fixedViewportWidthPx,
                            shadowViewportWidthPx = viewportWidthPx,
                            fixedMetrics = fixedMetrics,
                            visibleColumnIndices = virtualColumnIndices,
                            allRows = rows,
                            allowRowSpan = !virtualScrollX,
                            rowOrdinal = index,
                            rowCount = rows.size,
                            loading = loading,
                            onCheckedChange = onCheckedChange,
                            onExpandedChange = onExpandedChange,
                            onLoad = onLoad,
                            onRowClick = onRowClick,
                            onRowActivation = onRowActivation,
                            customization = customization,
                        )
                    }
                }
            }
        }

        if (maxHeight != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = minHeight ?: 0.dp, max = maxHeight)
                    .then(bodyCustomizationModifier)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (virtualScroll) Modifier else Modifier.verticalScroll(verticalScrollState)),
                ) {
                    body()
                }
                if (!virtualScroll) {
                    NativeScrollStateVerticalScrollbar(
                        state = verticalScrollState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset { IntOffset(verticalScrollbarOffset, 0) }
                            .fillMaxHeight(),
                    )
                }
            }
        } else if (minHeight != null) {
            Box(modifier = Modifier.heightIn(min = minHeight).then(bodyCustomizationModifier)) {
                body()
            }
        } else {
            Box(modifier = bodyCustomizationModifier) {
                body()
            }
        }

        if (summaryPlacement == NativeDataTableSummaryPlacement.Bottom) {
            summaryContent()
        }
    }
}

@Composable
private fun <T> NativeDataTableHeaderRows(
    columns: List<NativeDataTableResolvedColumn<T>>,
    headerRows: List<List<NativeDataTableHeaderCellInfo<T>>>,
    rowHeight: Dp,
    headerRowHeight: Dp,
    tokens: NativeDataTableTokens,
    size: NativeSize,
    singleLine: Boolean,
    sortStates: List<NativeDataTableSortState>,
    filterState: Map<Any, List<Any>>,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    shadowViewportWidthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
    visibleColumnIndices: Set<Int>?,
    allPageSelected: Boolean,
    somePageSelected: Boolean,
    selectionMode: NativeDataTableSelectionMode,
    loading: Boolean,
    onSortChange: (Any, NativeDataTableSortState?) -> Unit,
    onFilterChange: (Any, List<Any>) -> Unit,
    onColumnResize: (NativeDataTableColumn<T>, Dp, Boolean) -> Unit,
    onToggleAll: () -> Unit,
    onSelectionOption: (NativeDataTableSelectionOption<T>) -> Unit,
    customization: NativeDataTableCustomizationContext,
) {
    val widthByKey = remember(columns) { columns.associate { it.column.key to it.width } }
    val totalWidth = columns.fold(0.dp) { acc, column -> acc + column.width }
    val startByLeafIndex = remember(columns) {
        buildList {
            var current = 0.dp
            columns.forEach { column ->
                add(current)
                current += column.width
            }
        }
    }
    val effectiveRows = remember(headerRows, columns, visibleColumnIndices) {
        if (visibleColumnIndices != null) {
            listOf(
                columns.mapIndexedNotNull { index, resolved ->
                    if (index !in visibleColumnIndices) return@mapIndexedNotNull null
                    NativeDataTableHeaderCellInfo(
                        column = resolved.column,
                        leafStart = index,
                        leafSpan = 1,
                        rowSpan = 1,
                        isLeaf = true,
                        isLast = index == columns.lastIndex,
                    )
                },
            )
        } else if (headerRows.isEmpty()) {
            listOf(
                columns.mapIndexed { index, resolved ->
                    NativeDataTableHeaderCellInfo(
                        column = resolved.column,
                        leafStart = index,
                        leafSpan = 1,
                        rowSpan = 1,
                        isLeaf = true,
                        isLast = index == columns.lastIndex,
                    )
                },
            )
        } else {
            headerRows
        }
    }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val rowHeightPx = with(density) { headerRowHeight.roundToPx() }
    val totalHeight = headerRowHeight * effectiveRows.size
    var headerHovered by remember { mutableStateOf(false) }
    val headerCustomizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = NativeDataTableHeaderPartScope,
        disabled = loading,
        hovered = headerHovered,
        selected = allPageSelected,
        checked = allPageSelected,
        sorting = sortStates.isNotEmpty(),
        filtered = filterState.isNotEmpty(),
        onHoverChange = { headerHovered = it },
    )

    Layout(
        modifier = Modifier
            .width(totalWidth)
            .height(totalHeight)
            .background(tokens.thColor)
            .then(headerCustomizationModifier),
        content = {
            effectiveRows.forEach { row ->
                row.forEach { info ->
                    val column = info.column
                    val sortOrder = if (info.isLeaf) sortStates.firstOrNull { it.columnKey == column.key }?.order else null
                    val filterValues = if (info.isLeaf) filterState[column.key].orEmpty() else emptyList()
                    val cellWidth = if (info.isLeaf && info.leafSpan == 1) {
                        widthByKey[column.key] ?: column.resolvedBaseWidth()
                    } else {
                        columns.drop(info.leafStart).take(info.leafSpan).fold(0.dp) { acc, resolved -> acc + resolved.width }
                    }
                    NativeDataTableHeaderCell(
                        column = column,
                        columnType = column.type,
                        width = cellWidth,
                        height = headerRowHeight * info.rowSpan,
                        tokens = tokens,
                        size = size,
                        isLast = info.isLast,
                        singleLine = singleLine,
                        fixedShadow = nativeDataTableFixedShadow(
                            columns = columns,
                            index = nativeDataTableHeaderFixedBoundaryIndex(
                                fixed = info.column.fixed,
                                leafStart = info.leafStart,
                                leafSpan = info.leafSpan,
                            ),
                            horizontalScrollPx = horizontalScrollPx,
                            viewportWidthPx = shadowViewportWidthPx,
                            fixedMetrics = fixedMetrics,
                        ),
                        sortOrder = sortOrder,
                        filterValues = filterValues,
                        allPageSelected = allPageSelected,
                        somePageSelected = somePageSelected,
                        selectionMode = selectionMode,
                        disabled = loading,
                        enableActions = info.isLeaf,
                        onSortChange = onSortChange,
                        onFilterChange = onFilterChange,
                        onColumnResize = onColumnResize,
                        onToggleAll = onToggleAll,
                        onSelectionOption = onSelectionOption,
                        customization = customization,
                    )
                }
            }
        },
    ) { measurables, _ ->
        val placeables = mutableListOf<Placeable>()
        val positions = mutableListOf<NativeDataTableHeaderPlacement>()
        var measurableIndex = 0
        effectiveRows.forEachIndexed { rowIndex, row ->
            row.forEach { info ->
                val cellWidth = if (info.isLeaf && info.leafSpan == 1) {
                    widthByKey[info.column.key] ?: info.column.resolvedBaseWidth()
                } else {
                    columns.drop(info.leafStart).take(info.leafSpan).fold(0.dp) { acc, resolved -> acc + resolved.width }
                }
                val start = startByLeafIndex.getOrElse(info.leafStart) { 0.dp }
                val widthPx = with(density) { cellWidth.roundToPx() }
                val heightPx = rowHeightPx * info.rowSpan
                val measurable = measurables[measurableIndex++]
                val placeable = measurable.measure(
                    Constraints.fixed(
                        width = widthPx.coerceAtLeast(0),
                        height = heightPx.coerceAtLeast(0),
                    ),
                )
                placeables += placeable
                positions += NativeDataTableHeaderPlacement(
                    columnKey = columns.getOrNull(
                        nativeDataTableHeaderFixedAnchorIndex(
                            fixed = info.column.fixed,
                            leafStart = info.leafStart,
                            leafSpan = info.leafSpan,
                        ),
                    )?.column?.key ?: info.column.key,
                    x = with(density) { start.roundToPx() },
                    y = rowIndex * rowHeightPx,
                    width = widthPx,
                    fixed = info.column.fixed,
                )
            }
        }
        layout(
            width = with(density) { totalWidth.roundToPx() },
            height = rowHeightPx * effectiveRows.size,
        ) {
            placeables.indices
                .sortedBy { index -> nativeDataTableFixedZIndex(positions[index].fixed) }
                .forEach { index ->
                    val position = positions[index]
                    placeables[index].placeRelative(
                        nativeDataTableFixedPlacedX(
                            fixed = position.fixed,
                            columnKey = position.columnKey,
                            originalX = position.x,
                            horizontalScrollPx = horizontalScrollPx,
                            viewportWidthPx = viewportWidthPx,
                            scrollViewportWidthPx = shadowViewportWidthPx,
                            widthPx = position.width,
                            fixedMetrics = fixedMetrics,
                            layoutDirection = layoutDirection,
                        ),
                        position.y,
                        zIndex = nativeDataTableFixedZIndex(position.fixed),
                    )
                }
        }
    }
}

@Composable
private fun <T> NativeDataTableHeaderCell(
    column: NativeDataTableColumn<T>,
    columnType: NativeDataTableColumnType,
    width: Dp,
    height: Dp,
    tokens: NativeDataTableTokens,
    size: NativeSize,
    isLast: Boolean,
    singleLine: Boolean,
    fixedShadow: NativeDataTableFixedShadow?,
    sortOrder: NativeDataTableSortOrder?,
    filterValues: List<Any>,
    allPageSelected: Boolean,
    somePageSelected: Boolean,
    selectionMode: NativeDataTableSelectionMode,
    disabled: Boolean,
    enableActions: Boolean,
    onSortChange: (Any, NativeDataTableSortState?) -> Unit,
    onFilterChange: (Any, List<Any>) -> Unit,
    onColumnResize: (NativeDataTableColumn<T>, Dp, Boolean) -> Unit,
    onToggleAll: () -> Unit,
    onSelectionOption: (NativeDataTableSelectionOption<T>) -> Unit,
    customization: NativeDataTableCustomizationContext,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val canSort = enableActions && (column.sorter != null || column.sortable)
    val canFilter = enableActions && (column.filterOptions.isNotEmpty() || column.renderFilterMenu != null)
    val partScope = remember(column.key) {
        NativeDataTablePartScope(
            part = NativeDataTablePart.HeaderCell,
            columnKey = column.key,
        )
    }
    var resizeDraft by remember(width) { mutableStateOf(width) }
    var resizing by remember { mutableStateOf(false) }
    var measuredWidthPx by remember { mutableStateOf(0) }
    val latestMeasuredWidthPx = rememberUpdatedState(measuredWidthPx)
    val latestWidth = rememberUpdatedState(width)
    val resizeInteractionSource = remember { MutableInteractionSource() }
    val resizeHovered by resizeInteractionSource.collectIsHoveredAsState()
    val density = LocalDensity.current
    DisposableEffect(customization.runtime, partScope, customization.enabled, canSort, disabled) {
        customization.runtime.setClickable(partScope, customization.enabled && canSort && !disabled)
        onDispose { customization.runtime.setClickable(partScope, false) }
    }
    val background by animateColorAsState(
        targetValue = when {
            sortOrder != null -> tokens.thColorSorting
            hovered -> tokens.thColorHover
            else -> tokens.thColor
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeDataTableEasing),
        label = "nativeDataTableHeaderBackground",
    )
    val clickableModifier = if (canSort) {
        Modifier
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                customization.onActivate(
                    partScope,
                    { onSortChange(column.key, nativeDataTableNextSortState(column, sortOrder)) },
                    null,
                )
            }
    } else {
        Modifier.hoverable(interactionSource)
    }
    val headerCellCustomizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = partScope,
        disabled = disabled,
        hovered = hovered,
        selected = sortOrder != null || filterValues.isNotEmpty(),
        checked = columnType == NativeDataTableColumnType.Selection && allPageSelected,
        sorting = sortOrder != null,
        filtered = filterValues.isNotEmpty(),
        fixed = column.fixed,
        columnType = columnType,
        onHoverChange = {},
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .onSizeChanged { measuredWidthPx = it.width }
            .background(background)
            .drawNativeTableCellBorder(
                color = tokens.borderColor,
                drawBottom = true,
                drawRight = !singleLine && !isLast,
            )
            .drawNativeDataTableFixedShadow(fixedShadow, tokens.fixedColumnShadow)
            .then(headerCellCustomizationModifier)
            .then(clickableModifier)
            .padding(
                horizontal = if (columnType == NativeDataTableColumnType.Selection || columnType == NativeDataTableColumnType.Expand) 0.dp else tokens.thPadding(size),
                vertical = 0.dp,
            ),
        contentAlignment = if (columnType == NativeDataTableColumnType.Selection || columnType == NativeDataTableColumnType.Expand) {
            Alignment.Center
        } else {
            column.titleAlign?.toAlignment() ?: column.align.toAlignment()
        },
    ) {
        when (column.type) {
            NativeDataTableColumnType.Selection -> {
                if (enableActions && selectionMode == NativeDataTableSelectionMode.Multiple) {
                    NativeDataTableSelectionHeader(
                        column = column,
                        checked = allPageSelected,
                        indeterminate = somePageSelected,
                        disabled = disabled,
                        onToggleAll = onToggleAll,
                        onSelectionOption = onSelectionOption,
                        columnKey = column.key,
                        customization = customization,
                    )
                }
            }

            else -> {
                val headerAlign = column.titleAlign ?: column.align
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f, fill = true),
                        contentAlignment = headerAlign.toAlignment(),
                    ) {
                        if (column.renderHeader != null) {
                            column.renderHeader(
                                NativeDataTableHeaderScope(
                                    column = column,
                                    sortOrder = sortOrder,
                                    filterValues = filterValues,
                                ),
                            )
                        } else {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = column.title,
                                color = tokens.thTextColor,
                                fontSize = tokens.fontSize(size),
                                lineHeight = tokens.lineHeight,
                                fontWeight = FontWeight(tokens.thFontWeight),
                                textAlign = headerAlign.toTextAlign(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (canSort) {
                        Box(modifier = Modifier.padding(start = 4.dp)) {
                            if (column.renderSorterIcon != null) {
                                column.renderSorterIcon(
                                    NativeDataTableSorterIconScope(
                                        column = column,
                                        order = sortOrder,
                                    ),
                                )
                            } else {
                                NativeDataTableSorterIcon(
                                    order = sortOrder,
                                    size = tokens.sorterSize,
                                    color = if (sortOrder == null) tokens.thIconColor else tokens.thIconColorActive,
                                )
                            }
                        }
                    }
                    if (canFilter) {
                        NativeDataTableFilterTrigger(
                            column = column,
                            values = filterValues,
                            tokens = tokens,
                            onFilterChange = { key, values ->
                                customization.onActivate(
                                    partScope,
                                    { onFilterChange(key, values) },
                                    null,
                                )
                            },
                        )
                    }
                }
            }
        }
        if (enableActions && column.resizable) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(18.dp)
                    .fillMaxHeight()
                    .zIndex(4f)
                    .hoverable(resizeInteractionSource)
                    .pointerHoverIcon(NativePointerIcons.HorizontalResize)
                    .pointerInput(column.key, column.minWidth, column.maxWidth) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                            down.consume()
                            val startWidth = latestMeasuredWidthPx.value
                                .takeIf { it > 0 }
                                ?.let { with(density) { it.toDp() } }
                                ?: latestWidth.value
                            var totalDragPx = 0f
                            var moved = false
                            resizeDraft = startWidth
                            resizing = true
                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                if (change == null || change.changedToUpIgnoreConsumed() || !event.buttons.isPrimaryPressed) {
                                    break
                                }
                                val deltaPx = change.position.x - change.previousPosition.x
                                if (deltaPx != 0f) {
                                    totalDragPx += deltaPx
                                    moved = true
                                    val next = nativeDataTableLimitColumnWidth(
                                        startWidth + with(density) { totalDragPx.toDp() },
                                        column.minWidth,
                                        column.maxWidth,
                                    )
                                    resizeDraft = next
                                    onColumnResize(column, next, false)
                                }
                                change.consume()
                            }
                            resizing = false
                            if (moved) {
                                onColumnResize(column, resizeDraft, true)
                            } else {
                                resizeDraft = latestWidth.value
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.width(2.dp).fillMaxHeight(0.5f)) {
                    drawLine(
                        color = if (resizeHovered || resizing) tokens.thIconColorActive else tokens.borderColor,
                        start = Offset(this.size.width / 2f, 0f),
                        end = Offset(this.size.width / 2f, this.size.height),
                        strokeWidth = this.size.width.coerceAtLeast(1f),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> NativeDataTableSelectionHeader(
    column: NativeDataTableColumn<T>,
    columnKey: Any,
    checked: Boolean,
    indeterminate: Boolean,
    disabled: Boolean,
    onToggleAll: () -> Unit,
    onSelectionOption: (NativeDataTableSelectionOption<T>) -> Unit,
    customization: NativeDataTableCustomizationContext,
) {
    val partScope = remember(columnKey) {
        NativeDataTablePartScope(
            part = NativeDataTablePart.Selection,
            columnKey = columnKey,
        )
    }
    var hovered by remember { mutableStateOf(false) }
    DisposableEffect(customization.runtime, partScope, customization.enabled, disabled) {
        customization.runtime.setClickable(partScope, customization.enabled && !disabled)
        onDispose { customization.runtime.setClickable(partScope, false) }
    }
    val customizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = partScope,
        disabled = disabled,
        hovered = hovered,
        selected = checked,
        checked = checked,
        columnType = NativeDataTableColumnType.Selection,
        onHoverChange = { hovered = it },
    )
    Box(
        modifier = Modifier.fillMaxSize().then(customizationModifier),
        contentAlignment = Alignment.Center,
    ) {
        NativeCheckbox(
            checked = checked,
            indeterminate = indeterminate,
            disabled = disabled,
            size = NativeSize.Small,
            onCheckedChange = {
                customization.onActivate(partScope, onToggleAll, null)
            },
        )
        if (column.selectionOptions.isNotEmpty()) {
            var open by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 4.dp)
                    .size(18.dp)
                    .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                    .pointerInput(disabled) {
                        if (disabled) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                            val wasOpen = open
                            down.consume()
                            val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                            if (up != null) {
                                up.consume()
                                open = !wasOpen
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                NativeDataTableChevronIcon(
                    expanded = open,
                    color = if (disabled) NativeThemeDefaults.palette.textDisabled else NativeThemeDefaults.semantic.dataTable.thIconColor,
                )
                if (open) {
                    NativePopupLayer(
                        visible = true,
                        popupPositionProvider = NativeFollowerPositionProvider(
                            placement = NativePopupPlacement.BottomStart,
                            gapPx = 4,
                            marginPx = 8,
                        ),
                        hiddenScale = 0.85f,
                        onDismissRequest = { open = false },
                    ) { motion ->
                        Column(
                            modifier = Modifier
                                .nativeOverlayScaleLayer(
                                    motion = motion,
                                    transformOrigin = TransformOrigin(0f, 0f),
                                    shadowElevation = 6.dp,
                                    shape = RoundedCornerShape(3.dp),
                                    clip = true,
                                    fadeSurface = true,
                                )
                                .background(NativeThemeDefaults.semantic.dropdown.menuBackground)
                                .border(1.dp, NativeThemeDefaults.semantic.dropdown.menuBorder, RoundedCornerShape(3.dp))
                                .padding(vertical = 4.dp),
                        ) {
                            column.selectionOptions.forEach { option ->
                                Box(
                                    modifier = Modifier
                                        .width(NativeDataTableSelectionMenuWidth)
                                        .pointerHoverIcon(nativeClickablePointerIcon(true))
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            customization.onActivate(partScope, { onSelectionOption(option) }, null)
                                            open = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                ) {
                                    Text(
                                        text = option.label,
                                        color = NativeThemeDefaults.palette.text,
                                        fontSize = 13.sp,
                                        lineHeight = 1.4.em,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeDataTableEmptyBody(
    totalWidth: Dp,
    tokens: NativeDataTableTokens,
    bordered: Boolean,
    bottomBordered: Boolean,
    empty: (@Composable () -> Unit)?,
    customization: NativeDataTableCustomizationContext,
) {
    var hovered by remember { mutableStateOf(false) }
    val customizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = NativeDataTableEmptyPartScope,
        disabled = customization.loading,
        hovered = hovered,
        onHoverChange = { hovered = it },
    )
    Box(
        modifier = Modifier
            .width(totalWidth)
            .drawNativeTableCellBorder(
                color = tokens.borderColor,
                drawBottom = bordered || bottomBordered,
                drawRight = false,
            )
            .background(tokens.tdColor)
            .then(customizationModifier),
    ) {
        if (empty != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = tokens.emptyPadding),
                contentAlignment = Alignment.Center,
            ) {
                empty()
            }
        } else {
            NativeEmpty(verticalPadding = tokens.emptyPadding)
        }
    }
}

@Composable
private fun <T> NativeDataTableBodyBlock(
    columns: List<NativeDataTableResolvedColumn<T>>,
    displayRow: NativeDataTableDisplayRow<T>,
    rowHeight: Dp,
    tokens: NativeDataTableTokens,
    size: NativeSize,
    striped: Boolean,
    singleLine: Boolean,
    singleColumn: Boolean,
    bordered: Boolean,
    bottomBordered: Boolean,
    lastRowBordered: Boolean,
    sortStates: List<NativeDataTableSortState>,
    checkedKeys: Set<Any>,
    selectionMode: NativeDataTableSelectionMode,
    expandedKeys: Set<Any>,
    rowKey: (T) -> Any,
    children: (T) -> List<T>,
    indent: Dp,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
    renderCell: (@Composable NativeDataTableCellScope<T>.() -> Unit)?,
    renderExpandIcon: (@Composable NativeDataTableExpandIconScope<T>.() -> Unit)?,
    rowProps: ((row: T, rowIndex: Int) -> NativeDataTableRowProps<T>)?,
    rowModifier: ((row: T, rowIndex: Int) -> Modifier)?,
    stickyExpandedRows: Boolean,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    shadowViewportWidthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
    visibleColumnIndices: Set<Int>?,
    allRows: List<NativeDataTableDisplayRow<T>>,
    allowRowSpan: Boolean,
    rowOrdinal: Int,
    rowCount: Int,
    loading: Boolean,
    onCheckedChange: (Set<Any>, T?, NativeDataTableCheckAction) -> Unit,
    onExpandedChange: (Set<Any>) -> Unit,
    onLoad: ((T) -> Unit)?,
    onRowClick: ((T) -> Unit)?,
    onRowActivation: ((NativeDataTableRowActivation<T>) -> Unit)?,
    customization: NativeDataTableCustomizationContext,
) {
    val row = displayRow.row
    val key = displayRow.key
    val rowDisabled = columns.firstOrNull { it.column.type == NativeDataTableColumnType.Selection }?.column?.disabled?.invoke(row) == true
    val isLastRow = rowOrdinal == rowCount - 1
    val drawBottom = nativeDataTableShouldDrawRowBottom(
        isLastRow = isLastRow,
        singleColumn = singleColumn,
        bordered = bordered,
        bottomBordered = bottomBordered,
        lastRowBordered = lastRowBordered,
    )
    NativeDataTableBodyRow(
        columns = columns,
        displayRow = displayRow,
        rowHeight = rowHeight,
        tokens = tokens,
        size = size,
        striped = striped,
        singleLine = singleLine,
        singleColumn = singleColumn,
        drawBottom = drawBottom,
        sortStates = sortStates,
        checked = key in checkedKeys,
        checkedKeys = checkedKeys,
        disabled = rowDisabled,
        selectionMode = selectionMode,
        expanded = key in expandedKeys,
        expandedKeys = expandedKeys,
        rowKeyOf = rowKey,
        children = children,
        indent = indent,
        cascade = cascade,
        allowCheckingNotLoaded = allowCheckingNotLoaded,
        renderCell = renderCell,
        renderExpandIcon = renderExpandIcon,
        rowProps = rowProps,
        rowModifier = rowModifier,
        horizontalScrollPx = horizontalScrollPx,
        viewportWidthPx = viewportWidthPx,
        shadowViewportWidthPx = shadowViewportWidthPx,
        fixedMetrics = fixedMetrics,
        visibleColumnIndices = visibleColumnIndices,
        allRows = allRows,
        allowRowSpan = allowRowSpan,
        rowOrdinal = rowOrdinal,
        loading = loading,
        onCheckedChange = onCheckedChange,
        onExpandedChange = onExpandedChange,
        onLoad = onLoad,
        onRowClick = onRowClick,
        onRowActivation = onRowActivation,
        customization = customization,
    )
    val expandColumn = columns.firstOrNull { it.column.type == NativeDataTableColumnType.Expand }?.column
    if (key in expandedKeys && expandColumn?.renderExpand != null) {
        NativeDataTableExpandedRow(
            columns = columns,
            row = row,
            rowIndex = displayRow.rowIndex,
            tokens = tokens,
            drawBottom = drawBottom,
            stickyExpandedRows = stickyExpandedRows,
            rowKey = key,
            customization = customization,
        )
    }
}

@Composable
private fun <T> NativeDataTableBodyRow(
    columns: List<NativeDataTableResolvedColumn<T>>,
    displayRow: NativeDataTableDisplayRow<T>,
    rowHeight: Dp,
    tokens: NativeDataTableTokens,
    size: NativeSize,
    striped: Boolean,
    singleLine: Boolean,
    singleColumn: Boolean,
    drawBottom: Boolean,
    sortStates: List<NativeDataTableSortState>,
    checked: Boolean,
    checkedKeys: Set<Any>,
    disabled: Boolean,
    selectionMode: NativeDataTableSelectionMode,
    expanded: Boolean,
    expandedKeys: Set<Any>,
    rowKeyOf: (T) -> Any,
    children: (T) -> List<T>,
    indent: Dp,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
    renderCell: (@Composable NativeDataTableCellScope<T>.() -> Unit)?,
    renderExpandIcon: (@Composable NativeDataTableExpandIconScope<T>.() -> Unit)?,
    rowProps: ((row: T, rowIndex: Int) -> NativeDataTableRowProps<T>)?,
    rowModifier: ((row: T, rowIndex: Int) -> Modifier)?,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    shadowViewportWidthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
    visibleColumnIndices: Set<Int>?,
    allRows: List<NativeDataTableDisplayRow<T>>,
    allowRowSpan: Boolean,
    rowOrdinal: Int,
    loading: Boolean,
    onCheckedChange: (Set<Any>, T?, NativeDataTableCheckAction) -> Unit,
    onExpandedChange: (Set<Any>) -> Unit,
    onLoad: ((T) -> Unit)?,
    onRowClick: ((T) -> Unit)?,
    onRowActivation: ((NativeDataTableRowActivation<T>) -> Unit)?,
    customization: NativeDataTableCustomizationContext,
) {
    val row = displayRow.row
    val rowIndex = displayRow.rowIndex
    val rowKey = displayRow.key
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val interactionSource = remember { MutableInteractionSource() }
    val props = rowProps?.invoke(row, rowIndex)
    val rowClick = props?.onClick ?: onRowClick
    val clickable = rowClick != null || onRowActivation != null
    var rowBounds by remember { mutableStateOf(IntRect.Zero) }
    val rowPartScope = remember(rowKey, rowIndex) {
        NativeDataTablePartScope(
            part = NativeDataTablePart.Row,
            rowKey = rowKey,
            rowIndex = rowIndex,
        )
    }
    fun sourceColumnKeyAt(position: Offset): Any? {
        var x = 0f
        columns.forEach { column ->
            val width = with(density) { column.width.toPx() }
            if (position.x >= x && position.x < x + width) return column.column.key
            x += width
        }
        return null
    }

    fun pointerEventAt(position: Offset, button: NativePointerButton = NativePointerButton.Primary): NativePointerEvent {
        val windowPosition = if (rowBounds != IntRect.Zero) {
            Offset(rowBounds.left + position.x, rowBounds.top + position.y)
        } else {
            null
        }
        val targetBounds = if (rowBounds != IntRect.Zero) {
            Rect(rowBounds.left.toFloat(), rowBounds.top.toFloat(), rowBounds.right.toFloat(), rowBounds.bottom.toFloat())
        } else {
            null
        }
        return NativePointerEvent(
            position = position,
            button = button,
            modifiers = NativeKeyModifiers(),
            positionInWindow = windowPosition,
            targetBoundsInWindow = targetBounds,
        )
    }

    fun emitRowActivation(position: Offset, consumedByChild: Boolean, pointer: NativePointerEvent? = null) {
        onRowActivation?.invoke(
            NativeDataTableRowActivation(
                row = row,
                rowKey = rowKey,
                rowIndex = rowIndex,
                sourceColumnKey = sourceColumnKeyAt(position),
                consumedByChild = consumedByChild,
                pointer = pointer ?: pointerEventAt(position),
            ),
        )
    }

    val rowActivation = rememberUpdatedState<(Offset) -> Unit> { position ->
        if (!customization.enabled) {
            rowClick?.invoke(row)
            emitRowActivation(position, consumedByChild = false)
        } else {
            customization.onActivateWithEvent(
                rowPartScope,
                null,
                { rowClick?.invoke(row) },
            ) { event ->
                emitRowActivation(position, consumedByChild = event.isConsumed, pointer = event)
            }
        }
    }
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val hovered = if (supportsMouseHover) interactionSource.collectIsHoveredAsState().value else false
    val pressed = if (clickable) interactionSource.collectIsPressedAsState().value else false
    val rowBackground by animateColorAsState(
        targetValue = when {
            nativeDataTableRowShowsInteractionFeedback(hovered, pressed) -> tokens.tdColorHover
            striped && rowOrdinal % 2 == 1 -> tokens.tdColorStriped
            else -> tokens.tdColor
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeDataTableEasing),
        label = "nativeDataTableRowBackground",
    )
    val spans = remember(columns, allRows, rowOrdinal, allowRowSpan) {
        nativeDataTableCellSpans(
            columns = columns,
            rows = allRows,
            rowOrdinal = rowOrdinal,
            allowRowSpan = allowRowSpan,
        )
    }
    val renderedSpans = remember(spans, visibleColumnIndices) {
        if (visibleColumnIndices == null) spans else spans.filter { span -> span.columnIndex in visibleColumnIndices }
    }
    DisposableEffect(
        customization.runtime,
        rowPartScope,
        customization.enabled,
        clickable,
        props?.onContextMenu,
        loading,
        disabled,
    ) {
        customization.runtime.setClickable(rowPartScope, customization.enabled && clickable && !loading && !disabled)
        customization.runtime.setRowContextHandler(
            rowKey,
            props?.onContextMenu?.let { callback ->
                { windowPosition ->
                    callback(
                        NativeDataTableContextMenuScope(
                            row = row,
                            rowIndex = rowIndex,
                            x = windowPosition.x.toInt(),
                            y = windowPosition.y.toInt(),
                        ),
                    )
                }
            },
        )
        onDispose {
            customization.runtime.setClickable(rowPartScope, false)
            customization.runtime.setRowContextHandler(rowKey, null)
        }
    }
    val rowCustomizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = rowPartScope,
        disabled = disabled,
        hovered = hovered,
        selected = checked,
        expanded = expanded,
        checked = checked,
        striped = striped && rowOrdinal % 2 == 1,
        onHoverChange = {},
    )
    val totalWidth = columns.fold(0.dp) { acc, column -> acc + column.width }
    Layout(
        modifier = Modifier
            .width(totalWidth)
            .height(rowHeight)
            .onGloballyPositioned { coordinates -> rowBounds = coordinates.boundsInWindow().nativeDataTableToIntRect() }
            .then(if (supportsMouseHover) Modifier.hoverable(interactionSource) else Modifier)
            .then(rowModifier?.invoke(row, rowIndex) ?: Modifier)
            .then(props?.modifier ?: Modifier)
            .then(rowCustomizationModifier)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) { event ->
                if (!customization.enabled && event.buttons.isSecondaryPressed) {
                    val onContextMenu = props?.onContextMenu ?: return@nativeOnPointerEvent
                    val position = event.changes.firstOrNull()?.position ?: return@nativeOnPointerEvent
                    event.changes.forEach { it.consume() }
                    onContextMenu(
                        NativeDataTableContextMenuScope(
                            row = row,
                            rowIndex = rowIndex,
                            x = rowBounds.left + position.x.toInt(),
                            y = rowBounds.top + position.y.toInt(),
                        ),
                    )
                }
            }
            .then(
                if (clickable) {
                    Modifier
                        .pointerHoverIcon(nativeClickablePointerIcon(true))
                        .nativeDataTableRowClick(
                            interactionSource = interactionSource,
                            onClick = { position -> rowActivation.value(position) },
                            onChildConsumed = { position -> emitRowActivation(position, consumedByChild = true) },
                        )
                        .semantics {
                            onClick {
                                rowActivation.value(Offset.Zero)
                                true
                            }
                        }
                } else {
                    Modifier
                },
            ),
        content = {
            renderedSpans.forEach { span ->
                val index = span.columnIndex
                val resolved = columns[index]
                val column = resolved.column
                val cellSorting = sortStates.any { it.columnKey == column.key }
                val part = when (column.type) {
                    NativeDataTableColumnType.Selection -> NativeDataTablePart.Selection
                    NativeDataTableColumnType.Expand -> NativeDataTablePart.Expand
                    NativeDataTableColumnType.Default -> NativeDataTablePart.Cell
                }
                val cellPartScope = remember(rowKey, rowIndex, column.key, part) {
                    NativeDataTablePartScope(
                        part = part,
                        rowKey = rowKey,
                        columnKey = column.key,
                        rowIndex = rowIndex,
                    )
                }
                val cellOwnsClick = when (column.type) {
                    NativeDataTableColumnType.Selection -> !disabled && !loading
                    NativeDataTableColumnType.Expand -> {
                        !loading && column.renderExpand != null && (column.expandable?.invoke(row) ?: true)
                    }
                    NativeDataTableColumnType.Default -> false
                }
                DisposableEffect(
                    customization.runtime,
                    cellPartScope,
                    customization.enabled,
                    cellOwnsClick,
                ) {
                    customization.runtime.setClickable(
                        cellPartScope,
                        customization.enabled && cellOwnsClick,
                    )
                    onDispose { customization.runtime.setClickable(cellPartScope, false) }
                }
                var cellHovered by remember(rowKey, column.key, part) { mutableStateOf(false) }
                val spanWidth = columns.drop(index).take(span.colSpan).fold(0.dp) { acc, item -> acc + item.width }
                val style = column.cellStyle?.invoke(row, rowIndex)
                val cellBackground = style?.backgroundColor
                    ?: if (cellSorting) tokens.tdColorSorting else rowBackground
                val resolvedCellBackground = props?.backgroundColor ?: cellBackground
                val cellCustomizationModifier = nativeDataTableCustomizedModifier(
                    modifier = column.cellModifier?.invoke(row, rowIndex) ?: Modifier,
                    customization = customization,
                    scope = cellPartScope,
                    disabled = disabled,
                    hovered = cellHovered,
                    selected = checked,
                    expanded = expanded,
                    checked = checked,
                    sorting = cellSorting,
                    striped = striped && rowOrdinal % 2 == 1,
                    fixed = column.fixed,
                    columnType = column.type,
                    onHoverChange = { cellHovered = it },
                )
                NativeDataTableCell(
                    columnType = column.type,
                    width = spanWidth,
                    height = rowHeight * span.rowSpan,
                    tokens = tokens,
                    size = size,
                    align = column.align,
                    background = resolvedCellBackground,
                    fixedShadow = nativeDataTableFixedShadow(
                        columns = columns,
                        index = index,
                        horizontalScrollPx = horizontalScrollPx,
                        viewportWidthPx = shadowViewportWidthPx,
                        fixedMetrics = fixedMetrics,
                    ),
                    isLast = index + span.colSpan > columns.lastIndex,
                    singleLine = singleLine,
                    drawBottom = drawBottom && !singleColumn,
                    modifier = cellCustomizationModifier,
                ) {
                    when (column.type) {
                        NativeDataTableColumnType.Selection -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                when (selectionMode) {
                                    NativeDataTableSelectionMode.Multiple -> {
                                        NativeCheckbox(
                                            checked = checked,
                                            disabled = disabled || loading,
                                            size = NativeSize.Small,
                                            onCheckedChange = { next ->
                                                customization.onActivate(cellPartScope, {
                                                    val nextKeys = nativeDataTableSelectionKeysAfterToggle(
                                                        row = row,
                                                        rowKey = rowKey,
                                                        rowKeyOf = rowKeyOf,
                                                        checkedKeys = checkedKeys,
                                                        checked = next,
                                                        selectionMode = selectionMode,
                                                        children = children,
                                                        cascade = cascade,
                                                        allowCheckingNotLoaded = allowCheckingNotLoaded,
                                                        loading = loading,
                                                    )
                                                    onCheckedChange(
                                                        nextKeys,
                                                        row,
                                                        if (next) NativeDataTableCheckAction.Check else NativeDataTableCheckAction.Uncheck,
                                                    )
                                                }, null)
                                            },
                                        )
                                    }

                                    NativeDataTableSelectionMode.Single -> {
                                        NativeRadio(
                                            checked = checked,
                                            disabled = disabled || loading,
                                            size = NativeSize.Small,
                                            onCheckedChange = { next ->
                                                if (next) customization.onActivate(
                                                    cellPartScope,
                                                    { onCheckedChange(setOf(rowKey), row, NativeDataTableCheckAction.Check) },
                                                    null,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        NativeDataTableColumnType.Expand -> {
                            val expandable = !loading && column.renderExpand != null && (column.expandable?.invoke(row) ?: true)
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                NativeDataTableExpandControl(
                                    row = row,
                                    rowIndex = rowIndex,
                                    expanded = expanded,
                                    expandable = expandable,
                                    renderExpandIcon = renderExpandIcon,
                                    color = tokens.thIconColor,
                                    activeColor = tokens.thIconColorActive,
                                    onClick = {
                                        customization.onActivate(cellPartScope, {
                                            if (!expanded && onLoad != null) onLoad(row)
                                            if (expanded) onExpandedChange(expandedKeys - rowKey) else onExpandedChange(expandedKeys + rowKey)
                                        }, null)
                                    },
                                )
                            }
                        }

                        NativeDataTableColumnType.Default -> {
                            val value = column.value(row)
                            val scope = NativeDataTableCellScope(
                                row = row,
                                rowIndex = rowIndex,
                                column = column,
                                value = value,
                            )
                            if (column.render != null) {
                                column.render(scope)
                            } else if (renderCell != null) {
                                renderCell(scope)
                            } else {
                                if (column.tree) {
                                    val treeExpandable = !loading &&
                                        (displayRow.hasChildren || column.expandable?.invoke(row) == true)
                                    val treeExpandScope = remember(rowKey, rowIndex, column.key) {
                                        NativeDataTablePartScope(
                                            part = NativeDataTablePart.Expand,
                                            rowKey = rowKey,
                                            columnKey = column.key,
                                            rowIndex = rowIndex,
                                        )
                                    }
                                    var treeExpandHovered by remember(rowKey, column.key) { mutableStateOf(false) }
                                    DisposableEffect(
                                        customization.runtime,
                                        treeExpandScope,
                                        customization.enabled,
                                        treeExpandable,
                                    ) {
                                        customization.runtime.setClickable(
                                            treeExpandScope,
                                            customization.enabled && treeExpandable,
                                        )
                                        onDispose { customization.runtime.setClickable(treeExpandScope, false) }
                                    }
                                    val treeExpandModifier = if (treeExpandable) {
                                        nativeDataTableCustomizedModifier(
                                            modifier = Modifier,
                                            customization = customization,
                                            scope = treeExpandScope,
                                            disabled = false,
                                            hovered = treeExpandHovered,
                                            expanded = expanded,
                                            fixed = column.fixed,
                                            columnType = NativeDataTableColumnType.Expand,
                                            onHoverChange = { treeExpandHovered = it },
                                        )
                                    } else {
                                        Modifier
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        NativeDataTableTreeIndent(
                                            depth = displayRow.depth,
                                            indent = indent,
                                            expanded = expanded,
                                            expandable = treeExpandable,
                                            tokens = tokens,
                                            expandModifier = treeExpandModifier,
                                            onToggle = {
                                                customization.onActivate(treeExpandScope, {
                                                    if (!expanded && onLoad != null) onLoad(row)
                                                    if (expanded) onExpandedChange(expandedKeys - rowKey) else onExpandedChange(expandedKeys + rowKey)
                                                }, null)
                                            },
                                        )
                                        NativeDataTableText(
                                            modifier = Modifier.weight(1f),
                                            text = value?.toString().orEmpty(),
                                            color = style?.textColor ?: tokens.tdTextColor,
                                            fontSize = tokens.fontSize(size),
                                            lineHeight = tokens.lineHeight,
                                            align = column.align,
                                            ellipsis = column.ellipsis,
                                            ellipsisTooltip = column.ellipsisTooltip,
                                            // 固定列被父 Layout 单独 place；跨 fixed/normal 层级注册 SelectionContainer 可能触发 common-ancestor 崩溃。
                                            selectable = column.fixed == null,
                                            fontWeight = style?.fontWeight,
                                        )
                                    }
                                } else {
                                    NativeDataTableText(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = value?.toString().orEmpty(),
                                        color = style?.textColor ?: tokens.tdTextColor,
                                        fontSize = tokens.fontSize(size),
                                        lineHeight = tokens.lineHeight,
                                        align = column.align,
                                        ellipsis = column.ellipsis,
                                        ellipsisTooltip = column.ellipsisTooltip,
                                        // 固定列被父 Layout 单独 place；跨 fixed/normal 层级注册 SelectionContainer 可能触发 common-ancestor 崩溃。
                                        selectable = column.fixed == null,
                                        fontWeight = style?.fontWeight,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { measurables, _ ->
        val placements = mutableListOf<NativeDataTableCellPlacement>()
        val placeables = measurables.mapIndexed { measurableIndex, measurable ->
            val span = renderedSpans[measurableIndex]
            val column = columns[span.columnIndex].column
            val widthPx = with(density) {
                columns.drop(span.columnIndex).take(span.colSpan).fold(0.dp) { acc, item -> acc + item.width }.roundToPx()
            }
            val x = with(density) {
                columns.take(span.columnIndex).fold(0.dp) { acc, item -> acc + item.width }.roundToPx()
            }
            placements += NativeDataTableCellPlacement(
                columnKey = column.key,
                x = x,
                width = widthPx,
                fixed = column.fixed,
            )
            val heightPx = with(density) { (rowHeight * span.rowSpan).roundToPx() }
            measurable.measure(
                Constraints.fixed(
                    width = widthPx.coerceAtLeast(0),
                    height = heightPx.coerceAtLeast(0),
                ),
            )
        }
        layout(
            width = with(density) { totalWidth.roundToPx() },
            height = with(density) { rowHeight.roundToPx() },
        ) {
            placeables.indices
                .sortedBy { index -> nativeDataTableFixedZIndex(placements[index].fixed) }
                .forEach { placeableIndex ->
                    val placement = placements[placeableIndex]
                    val placeable = placeables[placeableIndex]
                    placeable.placeRelative(
                        nativeDataTableFixedPlacedX(
                            fixed = placement.fixed,
                            columnKey = placement.columnKey,
                            originalX = placement.x,
                            horizontalScrollPx = horizontalScrollPx,
                            viewportWidthPx = viewportWidthPx,
                            scrollViewportWidthPx = shadowViewportWidthPx,
                            widthPx = placement.width,
                            fixedMetrics = fixedMetrics,
                            layoutDirection = layoutDirection,
                        ),
                        0,
                        zIndex = nativeDataTableFixedZIndex(placement.fixed),
                    )
                }
        }
    }
}

@Composable
private fun <T> NativeDataTableExpandedRow(
    columns: List<NativeDataTableResolvedColumn<T>>,
    row: T,
    rowIndex: Int,
    tokens: NativeDataTableTokens,
    drawBottom: Boolean,
    stickyExpandedRows: Boolean,
    rowKey: Any,
    customization: NativeDataTableCustomizationContext,
) {
    val expandColumn = columns.firstOrNull { it.column.type == NativeDataTableColumnType.Expand }?.column
    val renderExpand = expandColumn?.renderExpand ?: return
    val partScope = remember(rowKey, rowIndex, expandColumn.key) {
        NativeDataTablePartScope(
            part = NativeDataTablePart.ExpandedRow,
            rowKey = rowKey,
            columnKey = expandColumn.key,
            rowIndex = rowIndex,
        )
    }
    var hovered by remember(rowKey) { mutableStateOf(false) }
    val customizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = partScope,
        disabled = customization.loading,
        hovered = hovered,
        expanded = true,
        fixed = expandColumn.fixed,
        columnType = NativeDataTableColumnType.Expand,
        onHoverChange = { hovered = it },
    )
    Box(
        modifier = Modifier
            .width(columns.fold(0.dp) { acc, column -> acc + column.width })
            .background(tokens.tdColor)
            .then(if (stickyExpandedRows) Modifier.zIndex(1f) else Modifier)
            .then(customizationModifier)
            .drawNativeTableCellBorder(
                color = tokens.borderColor,
                drawBottom = drawBottom,
                drawRight = false,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        renderExpand(NativeDataTableExpandScope(row = row, rowIndex = rowIndex))
    }
}

@Composable
private fun <T> NativeDataTableSummaryRow(
    columns: List<NativeDataTableResolvedColumn<T>>,
    summaryCells: List<NativeDataTableSummaryCell>,
    height: Dp,
    tokens: NativeDataTableTokens,
    size: NativeSize,
    singleLine: Boolean,
    drawBottom: Boolean,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    shadowViewportWidthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
    visibleColumnIndices: Set<Int>?,
    customization: NativeDataTableCustomizationContext,
) {
    val cellMap = remember(summaryCells) { summaryCells.associateBy { it.key } }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val totalWidth = columns.fold(0.dp) { acc, column -> acc + column.width }
    val renderedColumns = remember(columns, visibleColumnIndices) {
        columns.mapIndexedNotNull { index, resolved ->
            if (visibleColumnIndices == null || index in visibleColumnIndices) index to resolved else null
        }
    }
    var summaryHovered by remember { mutableStateOf(false) }
    val summaryCustomizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = NativeDataTableSummaryPartScope,
        disabled = customization.loading,
        hovered = summaryHovered,
        onHoverChange = { summaryHovered = it },
    )
    Layout(
        modifier = Modifier
            .width(totalWidth)
            .height(height)
            .background(tokens.summaryColor)
            .then(summaryCustomizationModifier),
        content = {
            renderedColumns.forEach { (index, resolved) ->
                val column = resolved.column
                val cell = cellMap[column.key]
                val cellScope = remember(column.key) {
                    NativeDataTablePartScope(
                        part = NativeDataTablePart.Summary,
                        columnKey = column.key,
                    )
                }
                var cellHovered by remember(column.key) { mutableStateOf(false) }
                val cellCustomizationModifier = nativeDataTableCustomizedModifier(
                    modifier = Modifier,
                    customization = customization,
                    scope = cellScope,
                    disabled = customization.loading,
                    hovered = cellHovered,
                    fixed = column.fixed,
                    columnType = column.type,
                    onHoverChange = { cellHovered = it },
                )
                NativeDataTableCell(
                    columnType = column.type,
                    width = resolved.width,
                    height = height,
                    tokens = tokens,
                    size = size,
                    align = cell?.align ?: column.align,
                    background = tokens.summaryColor,
                    fixedShadow = nativeDataTableFixedShadow(
                        columns = columns,
                        index = index,
                        horizontalScrollPx = horizontalScrollPx,
                        viewportWidthPx = shadowViewportWidthPx,
                        fixedMetrics = fixedMetrics,
                    ),
                    isLast = index == columns.lastIndex,
                    singleLine = singleLine,
                    drawBottom = drawBottom,
                    modifier = cellCustomizationModifier,
                ) {
                    if (cell?.content != null) {
                        cell.content.invoke()
                    } else {
                        NativeDataTableText(
                            modifier = Modifier.fillMaxWidth(),
                            text = cell?.text.orEmpty(),
                            color = tokens.thTextColor,
                            fontSize = tokens.fontSize(size),
                            lineHeight = tokens.lineHeight,
                            align = cell?.align ?: column.align,
                            ellipsis = column.ellipsis,
                            ellipsisTooltip = column.ellipsisTooltip,
                            // 固定列被父 Layout 单独 place；跨 fixed/normal 层级注册 SelectionContainer 可能触发 common-ancestor 崩溃。
                            selectable = column.fixed == null,
                            fontWeight = FontWeight(tokens.thFontWeight),
                        )
                    }
                }
            }
        },
    ) { measurables, _ ->
        val placements = mutableListOf<NativeDataTableCellPlacement>()
        val placeables = measurables.mapIndexed { index, measurable ->
            val (columnIndex, resolved) = renderedColumns[index]
            val column = resolved.column
            val widthPx = with(density) { resolved.width.roundToPx() }
            val x = with(density) {
                columns.take(columnIndex).fold(0.dp) { acc, item -> acc + item.width }.roundToPx()
            }
            placements += NativeDataTableCellPlacement(
                columnKey = column.key,
                x = x,
                width = widthPx,
                fixed = column.fixed,
            )
            measurable.measure(
                Constraints.fixed(
                    width = widthPx.coerceAtLeast(0),
                    height = with(density) { height.roundToPx() }.coerceAtLeast(0),
                ),
            )
        }
        layout(
            width = with(density) { totalWidth.roundToPx() },
            height = with(density) { height.roundToPx() },
        ) {
            placeables.indices
                .sortedBy { index -> nativeDataTableFixedZIndex(placements[index].fixed) }
                .forEach { index ->
                    val placement = placements[index]
                    placeables[index].placeRelative(
                        nativeDataTableFixedPlacedX(
                            fixed = placement.fixed,
                            columnKey = placement.columnKey,
                            originalX = placement.x,
                            horizontalScrollPx = horizontalScrollPx,
                            viewportWidthPx = viewportWidthPx,
                            scrollViewportWidthPx = shadowViewportWidthPx,
                            widthPx = placement.width,
                            fixedMetrics = fixedMetrics,
                            layoutDirection = layoutDirection,
                        ),
                        0,
                        zIndex = nativeDataTableFixedZIndex(placement.fixed),
                    )
                }
        }
    }
}

@Composable
private fun NativeDataTableCell(
    columnType: NativeDataTableColumnType,
    width: Dp,
    height: Dp,
    tokens: NativeDataTableTokens,
    size: NativeSize,
    align: NativeDataTableAlign,
    background: Color,
    fixedShadow: NativeDataTableFixedShadow?,
    isLast: Boolean,
    singleLine: Boolean,
    drawBottom: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .background(background)
            .drawNativeTableCellBorder(
                color = tokens.borderColor,
                drawBottom = drawBottom,
                drawRight = !singleLine && !isLast,
            )
            .drawNativeDataTableFixedShadow(fixedShadow, tokens.fixedColumnShadow)
            .padding(horizontal = if (columnType == NativeDataTableColumnType.Selection || columnType == NativeDataTableColumnType.Expand) 0.dp else tokens.tdPadding(size)),
        contentAlignment = if (columnType == NativeDataTableColumnType.Selection || columnType == NativeDataTableColumnType.Expand) {
            Alignment.Center
        } else {
            align.toAlignment()
        },
        content = content,
    )
}

@Composable
private fun <T> NativeDataTableExpandControl(
    row: T,
    rowIndex: Int,
    expanded: Boolean,
    expandable: Boolean,
    renderExpandIcon: (@Composable NativeDataTableExpandIconScope<T>.() -> Unit)?,
    color: Color,
    activeColor: Color,
    onClick: () -> Unit,
) {
    if (renderExpandIcon != null) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .pointerHoverIcon(nativeClickablePointerIcon(expandable))
                .clickable(
                    enabled = expandable,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            renderExpandIcon(
                NativeDataTableExpandIconScope(
                    row = row,
                    rowIndex = rowIndex,
                    expanded = expanded,
                ),
            )
        }
    } else {
        NativeDataTableExpandButton(
            expanded = expanded,
            enabled = expandable,
            color = color,
            activeColor = activeColor,
            onClick = onClick,
        )
    }
}

@Composable
private fun NativeDataTableTreeIndent(
    depth: Int,
    indent: Dp,
    expanded: Boolean,
    expandable: Boolean,
    tokens: NativeDataTableTokens,
    expandModifier: Modifier,
    onToggle: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (depth > 0) {
            Box(Modifier.width(indent * depth))
        }
        if (expandable) {
            NativeDataTableExpandButton(
                modifier = expandModifier,
                expanded = expanded,
                enabled = true,
                color = tokens.thIconColor,
                activeColor = tokens.thIconColorActive,
                onClick = onToggle,
            )
        } else {
            Box(Modifier.width(24.dp))
        }
    }
}

@Composable
private fun NativeDataTableChevronIcon(
    expanded: Boolean,
    color: Color,
) {
    Canvas(modifier = Modifier.size(10.dp)) {
        val path = Path().apply {
            if (expanded) {
                moveTo(size.width * 0.2f, size.height * 0.38f)
                lineTo(size.width * 0.5f, size.height * 0.68f)
                lineTo(size.width * 0.8f, size.height * 0.38f)
            } else {
                moveTo(size.width * 0.36f, size.height * 0.2f)
                lineTo(size.width * 0.66f, size.height * 0.5f)
                lineTo(size.width * 0.36f, size.height * 0.8f)
            }
        }
        drawPath(path = path, color = color, style = Stroke(width = 1.6f, cap = StrokeCap.Round))
    }
}

@Composable
private fun NativeDataTableText(
    modifier: Modifier = Modifier,
    text: String,
    color: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    align: NativeDataTableAlign,
    ellipsis: Boolean,
    ellipsisTooltip: Boolean,
    selectable: Boolean,
    fontWeight: FontWeight? = null,
) {
    Box(
        modifier = modifier,
        contentAlignment = align.toAlignment(),
    ) {
        val content: @Composable () -> Unit = {
            NativeDataTableTextContent(
                text = text,
                color = color,
                fontSize = fontSize,
                lineHeight = lineHeight,
                align = align,
                ellipsis = ellipsis,
                ellipsisTooltip = ellipsisTooltip,
                fontWeight = fontWeight,
            )
        }
        if (selectable) {
            SelectionContainer(content = content)
        } else {
            content()
        }
    }
}

@Composable
private fun NativeDataTableTextContent(
    text: String,
    color: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    align: NativeDataTableAlign,
    ellipsis: Boolean,
    ellipsisTooltip: Boolean,
    fontWeight: FontWeight?,
) {
    if (ellipsis) {
        NativePerformantEllipsis(
            text = text,
            color = color,
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontWeight = fontWeight,
            style = TextStyle(textAlign = align.toTextAlign()),
            tooltip = ellipsisTooltip,
        )
    } else {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontWeight = fontWeight,
            textAlign = align.toTextAlign(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun <T> NativeDataTableFilterTrigger(
    column: NativeDataTableColumn<T>,
    values: List<Any>,
    tokens: NativeDataTableTokens,
    onFilterChange: (Any, List<Any>) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(22.dp)
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .nativeOnPointerEvent(PointerEventType.Press) { event ->
                event.changes.forEach { it.consume() }
            }
            .nativeOnPointerEvent(PointerEventType.Release) { event ->
                event.changes.forEach { it.consume() }
            }
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                open = !open
            },
        contentAlignment = Alignment.Center,
    ) {
        if (column.renderFilterIcon != null) {
            column.renderFilterIcon(
                NativeDataTableFilterIconScope(
                    column = column,
                    active = values.isNotEmpty(),
                    show = open,
                ),
            )
        } else {
            NativeDataTableFilterIcon(
                active = values.isNotEmpty(),
                size = tokens.filterSize,
                color = if (values.isEmpty()) tokens.thIconColor else tokens.thIconColorActive,
            )
        }
        if (open) {
            val positionProvider: PopupPositionProvider = remember {
                NativeFollowerPositionProvider(
                    placement = NativePopupPlacement.BottomEnd,
                    gapPx = 4,
                    marginPx = 8,
                )
            }
            NativePopupLayer(
                visible = true,
                popupPositionProvider = positionProvider,
                hiddenScale = 0.85f,
                onDismissRequest = { open = false },
            ) { motion ->
                val panelModifier = Modifier.nativeOverlayScaleLayer(
                    motion = motion,
                    transformOrigin = TransformOrigin(1f, 0f),
                    shadowElevation = 6.dp,
                    shape = RoundedCornerShape(3.dp),
                    clip = true,
                    fadeSurface = true,
                )
                if (column.renderFilterMenu != null) {
                    Box(
                        modifier = panelModifier
                            .background(NativeThemeDefaults.semantic.dropdown.menuBackground)
                            .border(1.dp, NativeThemeDefaults.semantic.dropdown.menuBorder, RoundedCornerShape(3.dp)),
                    ) {
                        column.renderFilterMenu(
                            NativeDataTableFilterMenuScope(
                                column = column,
                                values = values,
                                setValues = { next -> onFilterChange(column.key, next) },
                                hide = { open = false },
                            ),
                        )
                    }
                } else {
                    NativeDataTableFilterPanel(
                        column = column,
                        initialValues = values,
                        tokens = tokens,
                        modifier = panelModifier,
                        onCancel = { open = false },
                        onSubmit = { next ->
                            onFilterChange(column.key, next)
                            open = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> NativeDataTableFilterPanel(
    column: NativeDataTableColumn<T>,
    initialValues: List<Any>,
    tokens: NativeDataTableTokens,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit,
    onSubmit: (List<Any>) -> Unit,
) {
    var draft by remember(column.key, initialValues) { mutableStateOf(initialValues) }
    val locale = NativeThemeDefaults.locale
    Column(
        modifier = modifier
            .width(196.dp)
            .background(NativeThemeDefaults.semantic.dropdown.menuBackground)
            .border(1.dp, NativeThemeDefaults.semantic.dropdown.menuBorder, RoundedCornerShape(3.dp))
            .padding(vertical = 6.dp),
    ) {
        column.filterOptions.forEach { option ->
            val selected = option.value in draft
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerHoverIcon(nativeClickablePointerIcon(true))
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        draft = if (column.filterMultiple) {
                            if (selected) draft - option.value else draft + option.value
                        } else {
                            if (selected) emptyList() else listOf(option.value)
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (column.filterMultiple) {
                    NativeCheckbox(
                        checked = selected,
                        size = NativeSize.Small,
                        onCheckedChange = { checked ->
                            draft = if (checked) draft + option.value else draft - option.value
                        },
                    )
                } else {
                    NativeRadio(
                        checked = selected,
                        size = NativeSize.Small,
                        onCheckedChange = { checked ->
                            draft = if (checked) listOf(option.value) else emptyList()
                        },
                    )
                }
                Text(
                    text = option.label,
                    color = tokens.tdTextColor,
                    fontSize = 14.sp,
                    lineHeight = 1.6.em,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.actionPaddingHorizontal, vertical = tokens.actionPaddingVertical),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            NativeButton(
                text = locale.dataTableFilterResetText,
                size = NativeSize.Small,
                onClick = {
                    draft = emptyList()
                    onSubmit(emptyList())
                },
            )
            NativeButton(
                text = locale.dataTableFilterConfirmText,
                size = NativeSize.Small,
                type = NativeButtonType.Primary,
                onClick = { onSubmit(draft) },
            )
        }
    }
}

@Composable
private fun NativeDataTablePaginationBar(
    pagination: NativeDataTablePagination,
    currentPage: Int,
    pageCount: Int,
    pageSize: Int,
    itemCount: Int?,
    tokens: NativeDataTableTokens,
    onUpdatePage: (Int) -> Unit,
    onUpdatePageSize: (Int) -> Unit,
    customization: NativeDataTableCustomizationContext,
) {
    var hovered by remember { mutableStateOf(false) }
    val customizationModifier = nativeDataTableCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = NativeDataTablePaginationPartScope,
        disabled = customization.loading || pagination.disabled,
        hovered = hovered,
        onHoverChange = { hovered = it },
    )
    Row(
        modifier = Modifier
            .then(if (pagination.fillMaxWidth) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
            .padding(top = pagination.marginTop ?: tokens.paginationMarginTop)
            .then(customizationModifier),
        horizontalArrangement = Arrangement.spacedBy(0.dp, pagination.alignment),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativePagination(
            simple = pagination.simple,
            page = currentPage,
            defaultPage = pagination.defaultPage,
            itemCount = itemCount,
            pageCount = pageCount,
            defaultPageCount = pagination.defaultPageCount,
            pageSize = pageSize,
            defaultPageSize = pagination.defaultPageSize,
            showSizePicker = pagination.showSizePicker,
            pageSizes = pagination.pageSizes,
            showQuickJumper = pagination.showQuickJumper,
            size = pagination.size,
            disabled = customization.loading || pagination.disabled,
            pageSlot = pagination.pageSlot,
            responsive = pagination.responsive,
            displayOrder = pagination.displayOrder,
            showQuickJumpDropdown = pagination.showQuickJumpDropdown,
            onUpdatePage = onUpdatePage,
            onUpdatePageSize = onUpdatePageSize,
            prefix = pagination.prefix,
            suffix = pagination.suffix,
            prev = pagination.prev,
            next = pagination.next,
            goto = pagination.goto,
            label = pagination.label,
            itemSpacing = pagination.spacing,
            style = pagination.style,
            interactions = pagination.interactions,
        )
    }
}

@Composable
private fun NativeDataTableSorterIcon(
    order: NativeDataTableSortOrder?,
    size: Dp,
    color: Color,
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val up = Path().apply {
            moveTo(w * 0.5f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.42f)
            lineTo(w * 0.18f, h * 0.42f)
            close()
        }
        val down = Path().apply {
            moveTo(w * 0.18f, h * 0.58f)
            lineTo(w * 0.82f, h * 0.58f)
            lineTo(w * 0.5f, h * 0.82f)
            close()
        }
        drawPath(up, color = color.copy(alpha = if (order == NativeDataTableSortOrder.Descend) 0.36f else 1f))
        drawPath(down, color = color.copy(alpha = if (order == NativeDataTableSortOrder.Ascend) 0.36f else 1f))
    }
}

@Composable
private fun NativeDataTableFilterIcon(
    active: Boolean,
    size: Dp,
    color: Color,
) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = if (active) 1.8f else 1.5f
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.18f, this@Canvas.size.height * 0.24f)
            lineTo(this@Canvas.size.width * 0.82f, this@Canvas.size.height * 0.24f)
            lineTo(this@Canvas.size.width * 0.58f, this@Canvas.size.height * 0.52f)
            lineTo(this@Canvas.size.width * 0.58f, this@Canvas.size.height * 0.78f)
            lineTo(this@Canvas.size.width * 0.42f, this@Canvas.size.height * 0.86f)
            lineTo(this@Canvas.size.width * 0.42f, this@Canvas.size.height * 0.52f)
            close()
        }
        drawPath(path, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}

@Composable
private fun NativeDataTableExpandButton(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    enabled: Boolean,
    color: Color,
    activeColor: Color,
    onClick: () -> Unit,
) {
    val resolvedColor = if (expanded) activeColor else color
    Box(
        modifier = modifier
            .size(24.dp)
            .pointerHoverIcon(nativeClickablePointerIcon(enabled))
            .clickable(
                enabled = enabled,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val path = Path().apply {
                if (expanded) {
                    moveTo(size.width * 0.2f, size.height * 0.38f)
                    lineTo(size.width * 0.5f, size.height * 0.68f)
                    lineTo(size.width * 0.8f, size.height * 0.38f)
                } else {
                    moveTo(size.width * 0.36f, size.height * 0.2f)
                    lineTo(size.width * 0.66f, size.height * 0.5f)
                    lineTo(size.width * 0.36f, size.height * 0.8f)
                }
            }
            drawPath(
                path = path,
                color = if (enabled) resolvedColor else color.copy(alpha = 0.38f),
                style = Stroke(width = 1.8f, cap = StrokeCap.Round),
            )
        }
    }
}

internal data class NativeDataTableResolvedColumn<T>(
    val column: NativeDataTableColumn<T>,
    val width: Dp,
)

internal data class NativeDataTableHeaderCellInfo<T>(
    val column: NativeDataTableColumn<T>,
    val leafStart: Int,
    val leafSpan: Int,
    val rowSpan: Int,
    val isLeaf: Boolean,
    val isLast: Boolean,
)

internal fun nativeDataTableVirtualColumnIndices(
    columnWidthsPx: List<Int>,
    fixedColumnIndices: Set<Int>,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    overscanPx: Int = viewportWidthPx / 2,
): Set<Int> {
    if (columnWidthsPx.isEmpty()) return emptySet()
    if (viewportWidthPx <= 0) return columnWidthsPx.indices.toSet()

    val scrollStart = horizontalScrollPx.coerceAtLeast(0).toLong()
    val overscan = overscanPx.coerceAtLeast(0).toLong()
    val visibleStart = (scrollStart - overscan).coerceAtLeast(0L)
    val visibleEnd = scrollStart + viewportWidthPx.toLong() + overscan
    val visibleIndices = linkedSetOf<Int>()
    var columnStart = 0L

    columnWidthsPx.forEachIndexed { index, rawWidth ->
        val columnEnd = columnStart + rawWidth.coerceAtLeast(0).toLong()
        if (index in fixedColumnIndices || (columnEnd > visibleStart && columnStart < visibleEnd)) {
            visibleIndices += index
        }
        columnStart = columnEnd
    }
    return visibleIndices
}

internal fun <T> nativeDataTableResolveColumns(
    columns: List<NativeDataTableColumn<T>>,
    availableWidth: Dp?,
    minAvailableWidth: Dp? = null,
    density: Density,
    resizedWidths: Map<Any, Dp> = emptyMap(),
): List<NativeDataTableResolvedColumn<T>> {
    if (columns.isEmpty()) return emptyList()
    val resizedWidthByKey = columns.associate { column ->
        val resizedWidth = resizedWidths[column.key].nativeDataTableSpecifiedWidthOrNull()
        column.key to resizedWidth?.let {
            nativeDataTableLimitColumnWidth(
                width = it,
                minWidth = column.minWidth,
                maxWidth = column.maxWidth,
            )
        }
    }
    val explicitWidths = columns.map { column ->
        resizedWidthByKey[column.key]
            ?: column.width.nativeDataTableSpecifiedWidthOrNull()
            ?: if (column.type == NativeDataTableColumnType.Default) null else column.resolvedActionColumnWidth()
    }
    val baseWidths = columns.map { it.resolvedBaseWidth() }
    val minWidths = columns.map { column ->
        resizedWidthByKey[column.key] ?: column.resolvedMinWidthConstraint()
    }
    val maxWidths = columns.map { column ->
        resizedWidthByKey[column.key] ?: column.maxWidth.nativeDataTableSpecifiedWidthOrNull()
    }
    val explicitAvailableWidth = availableWidth?.takeIf { it.value.isFinite() && it > 0.dp }
    val minimumViewportWidth = minAvailableWidth?.takeIf { it.value.isFinite() && it > 0.dp }
    val resizedIndices = columns.indices.filter { index -> resizedWidthByKey[columns[index].key] != null }
    val constrainedWidths = if (resizedIndices.isEmpty()) {
        val targetWidth = nativeDataTableTargetWidth(
            explicitWidths = explicitWidths,
            baseWidths = baseWidths,
            explicitAvailableWidth = explicitAvailableWidth,
            minimumViewportWidth = minimumViewportWidth,
        )
        val resolvedWidths = nativeTableResolveColumnWidths(
            explicitWidths = explicitWidths,
            intrinsicWidths = baseWidths,
            availableWidth = targetWidth,
            density = density,
        )
        nativeDataTableConstrainAndFillColumnWidths(
            widths = resolvedWidths,
            minWidths = minWidths,
            maxWidths = maxWidths,
            explicitWidths = explicitWidths,
            targetWidth = targetWidth,
        )
    } else {
        val originalExplicitWidths = columns.map { column ->
            column.width.nativeDataTableSpecifiedWidthOrNull()
                ?: if (column.type == NativeDataTableColumnType.Default) null else column.resolvedActionColumnWidth()
        }
        val originalMinWidths = columns.map { column -> column.resolvedMinWidthConstraint() }
        val originalMaxWidths = columns.map { column -> column.maxWidth.nativeDataTableSpecifiedWidthOrNull() }
        val originalTargetWidth = nativeDataTableTargetWidth(
            explicitWidths = originalExplicitWidths,
            baseWidths = baseWidths,
            explicitAvailableWidth = explicitAvailableWidth,
            minimumViewportWidth = minimumViewportWidth,
        )
        val originalWidths = nativeDataTableConstrainAndFillColumnWidths(
            widths = nativeTableResolveColumnWidths(
                explicitWidths = originalExplicitWidths,
                intrinsicWidths = baseWidths,
                availableWidth = originalTargetWidth,
                density = density,
            ),
            minWidths = originalMinWidths,
            maxWidths = originalMaxWidths,
            explicitWidths = originalExplicitWidths,
            targetWidth = originalTargetWidth,
        )
        // 拖拽列宽时只写回被拖拽列；不做隐藏补宽，避免相邻列在拖动后跟着变化。
        val widthsWithResized = originalWidths.mapIndexed { index, width ->
            resizedWidthByKey[columns[index].key] ?: width
        }
        widthsWithResized
    }
    return columns.mapIndexed { index, column ->
        val resizedWidth = resizedWidthByKey[column.key]
        val minWidth = resizedWidth ?: column.resolvedMinWidthConstraint()
        val maxWidth = resizedWidth ?: column.maxWidth
        NativeDataTableResolvedColumn(
            column = column,
            width = nativeDataTableLimitColumnWidth(
                constrainedWidths.getOrElse(index) { column.width.nativeDataTableSpecifiedWidthOrNull() ?: column.resolvedBaseWidth() },
                minWidth,
                maxWidth,
            ),
        )
    }
}

private fun nativeDataTableTargetWidth(
    explicitWidths: List<Dp?>,
    baseWidths: List<Dp>,
    explicitAvailableWidth: Dp?,
    minimumViewportWidth: Dp?,
): Dp {
    val minimumWidth = baseWidths.indices.fold(0.dp) { acc, index ->
        acc + (explicitWidths.getOrNull(index) ?: baseWidths[index])
    }
    return when {
        explicitAvailableWidth != null -> maxOf(explicitAvailableWidth, minimumViewportWidth ?: 0.dp, minimumWidth)
        minimumViewportWidth != null -> maxOf(minimumViewportWidth, minimumWidth)
        else -> minimumWidth
    }
}

internal fun nativeDataTableConstrainAndFillColumnWidths(
    widths: List<Dp>,
    minWidths: List<Dp?>,
    maxWidths: List<Dp?>,
    explicitWidths: List<Dp?>,
    targetWidth: Dp,
): List<Dp> {
    if (widths.isEmpty()) return emptyList()
    val constrained = widths.mapIndexed { index, width ->
        nativeDataTableLimitColumnWidth(
            width = width,
            minWidth = minWidths.getOrNull(index),
            maxWidth = maxWidths.getOrNull(index),
        )
    }.toMutableList()

    fun totalWidth(): Dp = constrained.fold(0.dp) { acc, width -> acc + width }
    var remaining = targetWidth - totalWidth()
    if (remaining <= 0.dp) return constrained

    fun expandableColumns(preferFlexible: Boolean): List<Int> {
        return constrained.indices.filter { index ->
            (!preferFlexible || explicitWidths.getOrNull(index) == null) &&
                maxWidths.getOrNull(index)?.let { constrained[index] < it } != false
        }
    }

    var columns = expandableColumns(preferFlexible = true).ifEmpty {
        expandableColumns(preferFlexible = false)
    }
    while (remaining > 0.01.dp && columns.isNotEmpty()) {
        val weightSum = columns.sumOf { constrained[it].value.coerceAtLeast(1f).toDouble() }
        var assigned = 0.dp
        val nextColumns = mutableListOf<Int>()
        columns.forEachIndexed { position, index ->
            val share = if (position == columns.lastIndex) {
                remaining - assigned
            } else {
                (remaining.value * (constrained[index].value.coerceAtLeast(1f) / weightSum.toFloat())).dp
            }
            val maxWidth = maxWidths.getOrNull(index)
            val allowed = maxWidth?.let { maxOf(0.dp, it - constrained[index]) } ?: share
            val addition = minOf(share, allowed)
            if (addition > 0.dp) {
                constrained[index] += addition
                assigned += addition
            }
            if (maxWidth == null || constrained[index] < maxWidth) {
                nextColumns += index
            }
        }
        if (assigned <= 0.dp) break
        remaining -= assigned
        columns = nextColumns
    }
    return constrained
}

private fun <T> NativeDataTableColumn<T>.resolvedBaseWidth(): Dp {
    return minWidth.nativeDataTableSpecifiedWidthOrNull()
        ?: width.nativeDataTableSpecifiedWidthOrNull()
        ?: when (type) {
            NativeDataTableColumnType.Selection,
            NativeDataTableColumnType.Expand -> resolvedActionColumnWidth()
            NativeDataTableColumnType.Default -> NativeDataTableDefaultColumnWidth
        }
}

private fun <T> NativeDataTableColumn<T>.resolvedMinWidthConstraint(): Dp? {
    val explicitMinWidth = minWidth.nativeDataTableSpecifiedWidthOrNull()
    if (explicitMinWidth != null) return explicitMinWidth
    return when (type) {
        NativeDataTableColumnType.Selection,
        NativeDataTableColumnType.Expand -> width.nativeDataTableSpecifiedWidthOrNull() ?: resolvedActionColumnWidth()
        NativeDataTableColumnType.Default -> width.nativeDataTableSpecifiedWidthOrNull()
    }
}

private fun <T> NativeDataTableColumn<T>.resolvedActionColumnWidth(): Dp {
    return if (type == NativeDataTableColumnType.Selection && selectionOptions.isNotEmpty()) {
        56.dp
    } else {
        NativeDataTableDefaultActionColumnWidth
    }
}

private fun Dp?.nativeDataTableSpecifiedWidthOrNull(): Dp? {
    val width = this ?: return null
    return width.takeIf { it.isSpecified && it.value.isFinite() && it > 0.dp }
}

internal fun nativeDataTableResolvedRowHeight(
    requested: Dp?,
    minimum: Dp,
): Dp {
    return requested?.coerceAtLeast(minimum) ?: minimum
}

internal fun nativeDataTableShouldDrawRowBottom(
    isLastRow: Boolean,
    singleColumn: Boolean,
    bordered: Boolean,
    bottomBordered: Boolean,
    lastRowBordered: Boolean,
): Boolean = !singleColumn && when {
    isLastRow -> lastRowBordered || (!bordered && bottomBordered)
    else -> true
}

internal fun <T> nativeDataTableFixedMetrics(
    columns: List<NativeDataTableResolvedColumn<T>>,
    density: Density,
): NativeDataTableFixedMetrics {
    var left = 0
    val leftOffsets = mutableMapOf<Any, Int>()
    columns.forEach { resolved ->
        if (resolved.column.fixed == NativeDataTableFixed.Left) {
            leftOffsets[resolved.column.key] = left
            left += with(density) { resolved.width.roundToPx() }
        }
    }

    var right = 0
    val rightOffsets = mutableMapOf<Any, Int>()
    columns.asReversed().forEach { resolved ->
        if (resolved.column.fixed == NativeDataTableFixed.Right) {
            rightOffsets[resolved.column.key] = right
            right += with(density) { resolved.width.roundToPx() }
        }
    }

    return NativeDataTableFixedMetrics(
        leftOffsetsPx = leftOffsets,
        rightOffsetsPx = rightOffsets,
        contentWidthPx = columns.sumOf { with(density) { it.width.roundToPx() } },
    )
}

internal fun <T> nativeDataTableLeafColumns(
    columns: List<NativeDataTableColumn<T>>,
): List<NativeDataTableColumn<T>> {
    return columns.flatMap { column ->
        if (column.children.isEmpty()) listOf(column) else nativeDataTableLeafColumns(column.children)
    }
}

internal fun <T> nativeDataTableHeaderRows(
    columns: List<NativeDataTableColumn<T>>,
): List<List<NativeDataTableHeaderCellInfo<T>>> {
    if (columns.isEmpty()) return emptyList()
    val maxDepth = nativeDataTableHeaderDepth(columns)
    val totalLeafCount = nativeDataTableLeafColumns(columns).size
    val rows = MutableList(maxDepth) { mutableListOf<NativeDataTableHeaderCellInfo<T>>() }

    fun visit(column: NativeDataTableColumn<T>, depth: Int, leafStart: Int): Int {
        val leafSpan = if (column.children.isEmpty()) {
            1
        } else {
            var childStart = leafStart
            column.children.sumOf { child ->
                val childSpan = visit(child, depth + 1, childStart)
                childStart += childSpan
                childSpan
            }
        }
        val isLeaf = column.children.isEmpty()
        val resolvedLeafSpan = if (isLeaf) column.titleColSpan.coerceAtLeast(1) else leafSpan
        rows[depth] += NativeDataTableHeaderCellInfo(
            column = column,
            leafStart = leafStart,
            leafSpan = resolvedLeafSpan,
            rowSpan = if (isLeaf) maxDepth - depth else 1,
            isLeaf = isLeaf,
            isLast = leafStart + resolvedLeafSpan >= totalLeafCount,
        )
        return leafSpan
    }

    var leafStart = 0
    columns.forEach { column ->
        val span = visit(column, 0, leafStart)
        leafStart += span
    }
    return rows.map { row ->
        val visible = mutableListOf<NativeDataTableHeaderCellInfo<T>>()
        var hiddenUntil = 0
        row.forEach { info ->
            if (info.leafStart < hiddenUntil) return@forEach
            visible += info
            if (info.isLeaf && info.leafSpan > 1) {
                hiddenUntil = info.leafStart + info.leafSpan
            }
        }
        visible
    }
}

private fun <T> nativeDataTableHeaderDepth(columns: List<NativeDataTableColumn<T>>): Int {
    return columns.maxOfOrNull { column ->
        if (column.children.isEmpty()) 1 else 1 + nativeDataTableHeaderDepth(column.children)
    } ?: 0
}

internal fun <T> nativeDataTableApplyFilters(
    data: List<T>,
    columns: List<NativeDataTableColumn<T>>,
    filters: Map<Any, List<Any>>,
): List<T> {
    if (filters.isEmpty()) return data
    val leafColumns = nativeDataTableLeafColumns(columns)
    return data.filter { row ->
        filters.all { (columnKey, values) ->
            if (values.isEmpty()) return@all true
            val column = leafColumns.firstOrNull { it.key == columnKey } ?: return@all true
            val matches: (Any) -> Boolean = { value ->
                column.filter?.invoke(value, row)
                    ?: if (column.filterOptions.isEmpty() && column.filter == null) {
                        column.value(row)?.toString() == value.toString()
                    } else {
                        column.value(row) == value || column.value(row)?.toString()?.contains(value.toString()) == true
                    }
            }
            when (column.filterMode) {
                NativeDataTableFilterMode.Or -> values.any(matches)
                NativeDataTableFilterMode.And -> values.all(matches)
            }
        }
    }
}

internal fun <T> nativeDataTableApplySorter(
    data: List<T>,
    columns: List<NativeDataTableColumn<T>>,
    sortState: NativeDataTableSortState?,
): List<T> {
    if (sortState == null) return data
    val column = nativeDataTableLeafColumns(columns).firstOrNull { it.key == sortState.columnKey } ?: return data
    val comparator = column.sorter ?: return data
    val sorted = data.sortedWith(comparator)
    return if (sortState.order == NativeDataTableSortOrder.Descend) sorted.asReversed() else sorted
}

internal fun <T> nativeDataTableApplySorters(
    data: List<T>,
    columns: List<NativeDataTableColumn<T>>,
    sortStates: List<NativeDataTableSortState>,
): List<T> {
    if (sortStates.isEmpty()) return data
    val leafColumns = nativeDataTableLeafColumns(columns)
    val sortPairs = sortStates.mapNotNull { state ->
        val column = leafColumns.firstOrNull { it.key == state.columnKey } ?: return@mapNotNull null
        val comparator = column.sorter ?: nativeDataTableDefaultComparator(column)
        state to comparator
    }.sortedByDescending { it.first.priority }
    if (sortPairs.isEmpty()) return data
    return data.sortedWith { left, right ->
        for ((state, comparator) in sortPairs) {
            val result = comparator.compare(left, right)
            if (result != 0) {
                return@sortedWith if (state.order == NativeDataTableSortOrder.Descend) -result else result
            }
        }
        0
    }
}

private fun <T> nativeDataTableDefaultComparator(
    column: NativeDataTableColumn<T>,
): Comparator<T> = Comparator { left, right ->
    compareValuesBy(left, right) { row -> column.value(row)?.toString().orEmpty() }
}

internal fun <T> nativeDataTableDisplayRows(
    data: List<T>,
    rowKey: (T) -> Any,
    children: (T) -> List<T>,
    expandedKeys: Set<Any>,
): List<NativeDataTableDisplayRow<T>> {
    val result = mutableListOf<NativeDataTableDisplayRow<T>>()
    fun visit(items: List<T>, depth: Int) {
        items.forEach { row ->
            val key = rowKey(row)
            val rowChildren = children(row)
            result += NativeDataTableDisplayRow(
                row = row,
                key = key,
                depth = depth,
                rowIndex = result.size,
                hasChildren = rowChildren.isNotEmpty(),
            )
            if (key in expandedKeys && rowChildren.isNotEmpty()) {
                visit(rowChildren, depth + 1)
            }
        }
    }
    visit(data, 0)
    return result
}

internal fun <T> nativeDataTableAllKeys(
    data: List<T>,
    rowKey: (T) -> Any,
    children: (T) -> List<T>,
): List<Any> {
    val keys = mutableListOf<Any>()
    fun visit(items: List<T>) {
        items.forEach { row ->
            keys += rowKey(row)
            visit(children(row))
        }
    }
    visit(data)
    return keys
}

internal fun <T> nativeDataTableAllRows(
    data: List<T>,
    children: (T) -> List<T>,
): List<T> {
    val rows = mutableListOf<T>()
    fun visit(items: List<T>) {
        items.forEach { row ->
            rows += row
            visit(children(row))
        }
    }
    visit(data)
    return rows
}

internal fun <T> nativeDataTableSelectionKeysAfterToggle(
    row: T,
    rowKey: Any,
    rowKeyOf: (T) -> Any,
    checkedKeys: Set<Any>,
    checked: Boolean,
    selectionMode: NativeDataTableSelectionMode,
    children: (T) -> List<T>,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
    loading: Boolean = false,
): Set<Any> {
    @Suppress("UNUSED_VARIABLE")
    val composeHasNoUnloadedMarker = allowCheckingNotLoaded
    if (loading) return checkedKeys
    if (selectionMode == NativeDataTableSelectionMode.Single) {
        return if (checked) setOf(rowKey) else emptySet()
    }
    if (!cascade) {
        return if (checked) checkedKeys + rowKey else checkedKeys - rowKey
    }
    val affected = nativeDataTableAllKeys(listOf(row), rowKeyOf, children).toSet()
    val safeAffected = affected.ifEmpty { setOf(rowKey) }
    return if (checked) checkedKeys + safeAffected else checkedKeys - safeAffected
}

internal fun <T> nativeDataTableCellSpans(
    columns: List<NativeDataTableResolvedColumn<T>>,
    rows: List<NativeDataTableDisplayRow<T>>,
    rowOrdinal: Int,
    allowRowSpan: Boolean,
): List<NativeDataTableCellSpan> {
    val occupancy = nativeDataTableSpanOccupancy(columns, rows, allowRowSpan)
    return occupancy.getOrNull(rowOrdinal).orEmpty().filter { it.rowOrdinal == rowOrdinal }.map { span ->
        NativeDataTableCellSpan(
            columnIndex = span.columnIndex,
            colSpan = span.colSpan,
            rowSpan = span.rowSpan,
        )
    }
}

private data class NativeDataTableSpanPlacement(
    val rowOrdinal: Int,
    val columnIndex: Int,
    val colSpan: Int,
    val rowSpan: Int,
)

private fun <T> nativeDataTableSpanOccupancy(
    columns: List<NativeDataTableResolvedColumn<T>>,
    rows: List<NativeDataTableDisplayRow<T>>,
    allowRowSpan: Boolean,
): List<List<NativeDataTableSpanPlacement>> {
    // Row/Column 排版无法表达 table span；这里先占用坐标网格，再由父 Layout 按列坐标放置。
    val occupancy = MutableList(rows.size) { MutableList<NativeDataTableSpanPlacement?>(columns.size) { null } }
    rows.forEachIndexed { rowOrdinal, displayRow ->
        val row = displayRow.row
        val rowIndex = displayRow.rowIndex
        var columnIndex = 0
        while (columnIndex < columns.size) {
            if (occupancy[rowOrdinal][columnIndex] != null) {
                columnIndex += 1
                continue
            }
            val column = columns[columnIndex].column
            val rawColSpan = column.colSpan?.invoke(row, rowIndex) ?: 1
            val rawRowSpan = if (allowRowSpan) column.rowSpan?.invoke(row, rowIndex) ?: 1 else 1
            val colSpan = rawColSpan.coerceAtLeast(0).coerceAtMost(columns.size - columnIndex)
            val rowSpan = rawRowSpan.coerceAtLeast(0).coerceAtMost(rows.size - rowOrdinal)
            if (colSpan > 0 && rowSpan > 0) {
                val placement = NativeDataTableSpanPlacement(
                    rowOrdinal = rowOrdinal,
                    columnIndex = columnIndex,
                    colSpan = colSpan,
                    rowSpan = rowSpan,
                )
                for (rowOffset in 0 until rowSpan) {
                    for (columnOffset in 0 until colSpan) {
                        occupancy[rowOrdinal + rowOffset][columnIndex + columnOffset] = placement
                    }
                }
            }
            columnIndex += rawColSpan.coerceAtLeast(1)
        }
    }
    return occupancy.map { row -> row.mapNotNull { it }.distinctBy { it.rowOrdinal to it.columnIndex } }
}

internal fun nativeDataTableNextSortStates(
    current: List<NativeDataTableSortState>,
    columnKey: Any?,
    next: NativeDataTableSortState?,
): List<NativeDataTableSortState> {
    if (next == null) {
        return if (columnKey == null) emptyList() else current.filterNot { it.columnKey == columnKey }
    }
    return if (next.priority > 0) {
        (current.filter { it.priority > 0 && it.columnKey != next.columnKey } + next)
            .sortedByDescending { it.priority }
    } else {
        listOf(next)
    }
}

internal fun nativeDataTableLimitColumnWidth(
    width: Dp,
    minWidth: Dp?,
    maxWidth: Dp?,
): Dp {
    val min = minWidth.nativeDataTableSpecifiedWidthOrNull()
    val max = maxWidth.nativeDataTableSpecifiedWidthOrNull()?.takeIf { min == null || it >= min }
    return when {
        min != null && width < min -> min
        max != null && width > max -> max
        else -> width
    }
}

internal fun nativeDataTableFixedPlacedX(
    fixed: NativeDataTableFixed?,
    columnKey: Any,
    originalX: Int,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    scrollViewportWidthPx: Int,
    widthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
    layoutDirection: LayoutDirection,
): Int {
    if (fixed == null) return originalX
    if (scrollViewportWidthPx >= fixedMetrics.contentWidthPx) return originalX
    return when (fixed) {
        NativeDataTableFixed.Left -> {
            val leftOffset = fixedMetrics.leftOffsetsPx[columnKey] ?: 0
            when (layoutDirection) {
                LayoutDirection.Ltr -> horizontalScrollPx + leftOffset
                LayoutDirection.Rtl -> scrollViewportWidthPx + horizontalScrollPx - widthPx - leftOffset
            }
        }
        NativeDataTableFixed.Right -> {
            val rightOffset = fixedMetrics.rightOffsetsPx[columnKey] ?: 0
            when (layoutDirection) {
                LayoutDirection.Ltr -> horizontalScrollPx + viewportWidthPx - widthPx - rightOffset
                LayoutDirection.Rtl -> scrollViewportWidthPx + horizontalScrollPx - viewportWidthPx + rightOffset
            }
        }
    }
}

internal fun nativeDataTableHeaderFixedAnchorIndex(
    fixed: NativeDataTableFixed?,
    leafStart: Int,
    leafSpan: Int,
): Int = when (fixed) {
    NativeDataTableFixed.Right -> leafStart + leafSpan.coerceAtLeast(1) - 1
    NativeDataTableFixed.Left,
    null -> leafStart
}

internal fun nativeDataTableHeaderFixedBoundaryIndex(
    fixed: NativeDataTableFixed?,
    leafStart: Int,
    leafSpan: Int,
): Int = when (fixed) {
    NativeDataTableFixed.Left -> leafStart + leafSpan.coerceAtLeast(1) - 1
    NativeDataTableFixed.Right,
    null -> leafStart
}

internal fun nativeDataTableFixedZIndex(fixed: NativeDataTableFixed?): Float {
    return when (fixed) {
        NativeDataTableFixed.Left -> 2f
        NativeDataTableFixed.Right -> 1f
        null -> 0f
    }
}

internal fun <T> nativeDataTableFixedShadow(
    columns: List<NativeDataTableResolvedColumn<T>>,
    index: Int,
    horizontalScrollPx: Int,
    viewportWidthPx: Int,
    fixedMetrics: NativeDataTableFixedMetrics,
): NativeDataTableFixedShadow? {
    val fixed = columns.getOrNull(index)?.column?.fixed ?: return null
    return when (fixed) {
        NativeDataTableFixed.Left -> {
            if (horizontalScrollPx <= 0 || columns.getOrNull(index + 1)?.column?.fixed == NativeDataTableFixed.Left) {
                null
            } else {
                NativeDataTableFixedShadow.LeftEnd
            }
        }
        NativeDataTableFixed.Right -> {
            val maxScrollPx = (fixedMetrics.contentWidthPx - viewportWidthPx).coerceAtLeast(0)
            if (horizontalScrollPx >= maxScrollPx || columns.getOrNull(index - 1)?.column?.fixed == NativeDataTableFixed.Right) {
                null
            } else {
                NativeDataTableFixedShadow.RightStart
            }
        }
    }
}

private fun Modifier.drawNativeDataTableFixedShadow(
    fixedShadow: NativeDataTableFixedShadow?,
    color: Color,
): Modifier {
    if (fixedShadow == null) return this
    return drawWithContent {
        drawContent()
        val widthPx = 36.dp.toPx()
        val shadowPx = 12.dp.toPx()
        when (fixedShadow) {
            NativeDataTableFixedShadow.LeftEnd -> {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to color,
                            (shadowPx / widthPx).coerceIn(0f, 1f) to Color.Transparent,
                        ),
                        startX = size.width,
                        endX = size.width + widthPx,
                    ),
                    topLeft = Offset(size.width, 0f),
                    size = Size(widthPx, size.height),
                )
            }
            NativeDataTableFixedShadow.RightStart -> {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            ((widthPx - shadowPx) / widthPx).coerceIn(0f, 1f) to Color.Transparent,
                            1f to color,
                        ),
                        startX = -widthPx,
                        endX = 0f,
                    ),
                    topLeft = Offset(-widthPx, 0f),
                    size = Size(widthPx, size.height),
                )
            }
        }
    }
}

internal fun nativeDataTableFixedViewportWidthPx(
    viewportWidthPx: Int,
    contentWidthPx: Int,
    verticalScrollbarVisible: Boolean,
    verticalScrollbarWidthPx: Int,
): Int {
    return if (contentWidthPx > viewportWidthPx && verticalScrollbarVisible) {
        (viewportWidthPx - verticalScrollbarWidthPx).coerceAtLeast(0)
    } else {
        viewportWidthPx
    }
}

internal fun <T> nativeDataTableGenerateCsv(
    columns: List<NativeDataTableColumn<T>>,
    data: List<T>,
    getCsvHeader: ((NativeDataTableColumn<T>) -> String)? = null,
    getCsvCell: ((value: Any?, row: T, column: NativeDataTableColumn<T>) -> String)? = null,
): String {
    val exportColumns = nativeDataTableLeafColumns(columns).filter { it.type == NativeDataTableColumnType.Default && it.allowExport }
    val rows = mutableListOf<String>()
    rows += exportColumns.joinToString(",") { column ->
        nativeDataTableEscapeCsv(getCsvHeader?.invoke(column) ?: column.title.ifEmpty { column.key.toString() })
    }
    data.forEach { row ->
        rows += exportColumns.joinToString(",") { column ->
            val value = column.value(row)
            nativeDataTableEscapeCsv(getCsvCell?.invoke(value, row, column) ?: value?.toString().orEmpty())
        }
    }
    return rows.joinToString("\n")
}

private fun nativeDataTableEscapeCsv(value: String): String {
    val escaped = value.replace("\"", "\"\"")
    return if (escaped.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
        "\"$escaped\""
    } else {
        escaped
    }
}

internal fun <T> nativeDataTablePaginate(
    data: List<T>,
    page: Int,
    pageSize: Int,
): List<T> {
    val safePageSize = pageSize.coerceAtLeast(1)
    val safePage = page.coerceAtLeast(1)
    return data.drop((safePage - 1) * safePageSize).take(safePageSize)
}

internal fun nativeDataTablePageCount(itemCount: Int, pageSize: Int): Int {
    val safeSize = pageSize.coerceAtLeast(1)
    return max(1, ceil(itemCount.coerceAtLeast(0).toDouble() / safeSize).toInt())
}

internal fun nativeDataTableResolvedPageCount(
    remote: Boolean,
    paginationItemCount: Int?,
    paginationPageCount: Int?,
    localItemCount: Int,
    pageSize: Int,
): Int {
    return when {
        remote && paginationItemCount != null -> nativeDataTablePageCount(paginationItemCount, pageSize)
        remote && paginationPageCount != null -> paginationPageCount.coerceAtLeast(1)
        else -> nativeDataTablePageCount(localItemCount, pageSize)
    }
}

internal fun nativeDataTablePageAfterFilter(
    currentPage: Int,
    nextItemCount: Int,
    pageSize: Int,
    behavior: NativeDataTablePaginationBehaviorOnFilter,
): Int {
    val nextPageCount = nativeDataTablePageCount(nextItemCount, pageSize)
    return when (behavior) {
        NativeDataTablePaginationBehaviorOnFilter.First -> 1
        NativeDataTablePaginationBehaviorOnFilter.Current -> currentPage.coerceIn(1, nextPageCount)
    }
}

private fun <T> nativeDataTableNextSortState(
    column: NativeDataTableColumn<T>,
    current: NativeDataTableSortOrder?,
): NativeDataTableSortState? {
    val nextOrder = column.customNextSortOrder?.invoke(current) ?: when (current) {
        null -> NativeDataTableSortOrder.Ascend
        NativeDataTableSortOrder.Ascend -> NativeDataTableSortOrder.Descend
        NativeDataTableSortOrder.Descend -> null
    }
    return nextOrder?.let {
        NativeDataTableSortState(
            columnKey = column.key,
            order = it,
            priority = column.sorterPriority ?: 0,
        )
    }
}

internal fun nativeDataTableRowShowsInteractionFeedback(
    hovered: Boolean,
    pressed: Boolean,
): Boolean = hovered || pressed

internal fun nativeDataTableAcceptsRowPress(
    pointerType: PointerType,
    primaryButtonPressed: Boolean,
): Boolean = pointerType != PointerType.Mouse || primaryButtonPressed

private fun Modifier.nativeDataTableRowClick(
    interactionSource: MutableInteractionSource,
    onClick: (Offset) -> Unit,
    onChildConsumed: (Offset) -> Unit,
): Modifier = pointerInput(interactionSource) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (!nativeDataTableAcceptsRowPress(down.type, currentEvent.buttons.isPrimaryPressed)) return@awaitEachGesture

        val pointerId = down.id
        val downPosition = down.position
        val downAfterChildren = awaitPointerEvent(PointerEventPass.Final)
            .changes
            .firstOrNull { it.id == pointerId }
            ?: return@awaitEachGesture
        val downConsumedByChild = downAfterChildren.isConsumed

        val press = PressInteraction.Press(downPosition)
        if (!downConsumedByChild) interactionSource.tryEmit(press)
        var pressFinished = downConsumedByChild
        var gestureCanceled = downConsumedByChild
        var childConsumedByChild = downConsumedByChild
        var movedBeyondSlop = false

        try {
            while (true) {
                val initialEvent = awaitPointerEvent(PointerEventPass.Initial)
                val initialChange = initialEvent.changes.firstOrNull { it.id == pointerId }
                if (initialChange == null) {
                    gestureCanceled = true
                    break
                }

                val released = initialChange.changedToUpIgnoreConsumed() || !initialChange.pressed
                val movedPastSlop = downPosition.nativeDataTableDistanceTo(initialChange.position) > viewConfiguration.touchSlop
                movedBeyondSlop = movedBeyondSlop || movedPastSlop
                val finalEvent = awaitPointerEvent(PointerEventPass.Final)
                val finalChange = finalEvent.changes.firstOrNull { it.id == pointerId }
                val childConsumedEvent = finalChange?.isConsumed == true
                childConsumedByChild = childConsumedByChild || childConsumedEvent

                if (!gestureCanceled && (movedPastSlop || (!released && childConsumedEvent))) {
                    interactionSource.tryEmit(PressInteraction.Cancel(press))
                    pressFinished = true
                    gestureCanceled = true
                }

                if (released) {
                    if (!gestureCanceled && !childConsumedEvent) {
                        interactionSource.tryEmit(PressInteraction.Release(press))
                        pressFinished = true
                        onClick(initialChange.position)
                    } else if (childConsumedByChild && !movedBeyondSlop) {
                        onChildConsumed(initialChange.position)
                    }
                    break
                }
            }
        } finally {
            if (!pressFinished) interactionSource.tryEmit(PressInteraction.Cancel(press))
        }
    }
}

private fun Offset.nativeDataTableDistanceTo(other: Offset): Float {
    return hypot((x - other.x).toDouble(), (y - other.y).toDouble()).toFloat()
}

private fun NativeDataTableTokens.fontSize(size: NativeSize): TextUnit {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> fontSizeSmall
        NativeSize.Medium -> fontSizeMedium
        NativeSize.Large -> fontSizeLarge
    }
}

private fun NativeDataTableTokens.thPadding(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> thPaddingSmall
        NativeSize.Medium -> thPaddingMedium
        NativeSize.Large -> thPaddingLarge
    }
}

private fun NativeDataTableTokens.tdPadding(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> tdPaddingSmall
        NativeSize.Medium -> tdPaddingMedium
        NativeSize.Large -> tdPaddingLarge
    }
}

private fun NativeDataTableTokens.rowHeight(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> rowHeightSmall
        NativeSize.Medium -> rowHeightMedium
        NativeSize.Large -> rowHeightLarge
    }
}

private fun NativeDataTableAlign.toAlignment(): Alignment {
    return when (this) {
        NativeDataTableAlign.Left -> Alignment.CenterStart
        NativeDataTableAlign.Center -> Alignment.Center
        NativeDataTableAlign.Right -> Alignment.CenterEnd
    }
}

private fun NativeDataTableAlign.toHorizontalAlignment(): Alignment.Horizontal {
    return when (this) {
        NativeDataTableAlign.Left -> Alignment.Start
        NativeDataTableAlign.Center -> Alignment.CenterHorizontally
        NativeDataTableAlign.Right -> Alignment.End
    }
}

private fun NativeDataTableAlign.toTextAlign(): TextAlign {
    return when (this) {
        NativeDataTableAlign.Left -> TextAlign.Start
        NativeDataTableAlign.Center -> TextAlign.Center
        NativeDataTableAlign.Right -> TextAlign.End
    }
}

private fun Rect.nativeDataTableToIntRect(): IntRect = IntRect(
    left = left.toInt(),
    top = top.toInt(),
    right = right.toInt(),
    bottom = bottom.toInt(),
)
