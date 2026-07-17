package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeTableTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max

private val NativeTableEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
enum class NativeTableAlign {
    Left,
    Center,
    Right,
}

/**
 * @author ltty
 */
@Immutable
data class NativeTableCell(
    val text: String? = null,
    val align: NativeTableAlign = NativeTableAlign.Left,
    val width: Dp? = null,
    val content: (@Composable BoxScope.() -> Unit)? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTableRow(
    val cells: List<NativeTableCell>,
)

/**
 * @author ltty
 */
class NativeTableScope internal constructor() {
    internal val headerRows = mutableListOf<NativeTableRow>()
    internal val bodyRows = mutableListOf<NativeTableRow>()

    fun thead(content: NativeTableSectionScope.() -> Unit) {
        headerRows += NativeTableSectionScope(defaultHeader = true).apply(content).rows
    }

    fun tbody(content: NativeTableSectionScope.() -> Unit) {
        bodyRows += NativeTableSectionScope(defaultHeader = false).apply(content).rows
    }

    fun tr(content: NativeTableRowScope.() -> Unit) {
        bodyRows += NativeTableRowScope(defaultHeader = false).apply(content).toRow()
    }
}

/**
 * @author ltty
 */
class NativeTableSectionScope internal constructor(
    private val defaultHeader: Boolean,
) {
    internal val rows = mutableListOf<NativeTableRow>()

    fun tr(content: NativeTableRowScope.() -> Unit) {
        rows += NativeTableRowScope(defaultHeader = defaultHeader).apply(content).toRow()
    }
}

/**
 * @author ltty
 */
class NativeTableRowScope internal constructor(
    private val defaultHeader: Boolean,
) {
    private val cells = mutableListOf<NativeTableCell>()

    fun th(
        text: String,
        align: NativeTableAlign = NativeTableAlign.Left,
        width: Dp? = null,
    ) {
        cells += NativeTableCell(text = text, align = align, width = width)
    }

    fun th(
        align: NativeTableAlign = NativeTableAlign.Left,
        width: Dp? = null,
        content: @Composable BoxScope.() -> Unit,
    ) {
        cells += NativeTableCell(align = align, width = width, content = content)
    }

    fun td(
        text: String,
        align: NativeTableAlign = NativeTableAlign.Left,
        width: Dp? = null,
    ) {
        cells += NativeTableCell(text = text, align = align, width = width)
    }

    fun td(
        align: NativeTableAlign = NativeTableAlign.Left,
        width: Dp? = null,
        content: @Composable BoxScope.() -> Unit,
    ) {
        cells += NativeTableCell(align = align, width = width, content = content)
    }

    fun cell(
        text: String,
        align: NativeTableAlign = NativeTableAlign.Left,
        width: Dp? = null,
    ) {
        if (defaultHeader) th(text = text, align = align, width = width) else td(text = text, align = align, width = width)
    }

    fun cell(
        align: NativeTableAlign = NativeTableAlign.Left,
        width: Dp? = null,
        content: @Composable BoxScope.() -> Unit,
    ) {
        if (defaultHeader) th(align = align, width = width, content = content) else td(align = align, width = width, content = content)
    }

    internal fun toRow(): NativeTableRow = NativeTableRow(cells.toList())
}

@Composable
fun NativeSimpleTable(
    header: List<NativeTableCell>,
    rows: List<List<NativeTableCell>>,
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = true,
    bottomBordered: Boolean = true,
    singleLine: Boolean = true,
    singleColumn: Boolean = false,
    striped: Boolean = false,
    style: NativeTableStyle = NativeTableStyle(),
    interactions: NativeTableInteractions = NativeTableInteractions(),
) {
    NativeTable(
        headerRows = if (header.isEmpty()) emptyList() else listOf(NativeTableRow(header)),
        bodyRows = rows.map { NativeTableRow(it) },
        modifier = modifier,
        size = size,
        bordered = bordered,
        bottomBordered = bottomBordered,
        singleLine = singleLine,
        singleColumn = singleColumn,
        striped = striped,
        style = style,
        interactions = interactions,
    )
}

@Composable
fun NativeTable(
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = true,
    bottomBordered: Boolean = true,
    singleLine: Boolean = true,
    singleColumn: Boolean = false,
    striped: Boolean = false,
    style: NativeTableStyle = NativeTableStyle(),
    interactions: NativeTableInteractions = NativeTableInteractions(),
    content: NativeTableScope.() -> Unit,
) {
    val scope = NativeTableScope().apply(content)
    NativeTable(
        headerRows = scope.headerRows,
        bodyRows = scope.bodyRows,
        modifier = modifier,
        size = size,
        bordered = bordered,
        bottomBordered = bottomBordered,
        singleLine = singleLine,
        singleColumn = singleColumn,
        striped = striped,
        style = style,
        interactions = interactions,
    )
}

@Composable
fun NativeTable(
    headerRows: List<NativeTableRow>,
    bodyRows: List<NativeTableRow>,
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = true,
    bottomBordered: Boolean = true,
    singleLine: Boolean = true,
    singleColumn: Boolean = false,
    striped: Boolean = false,
    style: NativeTableStyle = NativeTableStyle(),
    interactions: NativeTableInteractions = NativeTableInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.table
    val shape = RoundedCornerShape(tokens.borderRadius)
    val columnCount = remember(headerRows, bodyRows) { nativeTableColumnCount(headerRows, bodyRows) }
    val columnWidths = remember(headerRows, bodyRows, columnCount) {
        nativeTableColumnWidths(headerRows, bodyRows, columnCount)
    }
    val normalizedHeaderRows = remember(headerRows, columnCount) { nativeTableNormalizeRows(headerRows, columnCount) }
    val normalizedBodyRows = remember(bodyRows, columnCount) { nativeTableNormalizeRows(bodyRows, columnCount) }
    val rootScope = remember { NativeTablePartScope(NativeTablePart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeTablePartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeTableStyle() || interactions != NativeTableInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativeTablePartState(rootScope, size, bordered, striped)

    NativeComponentInspection(
        component = "NativeTable",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "size" to nativeInspectionChoice(size),
            "bordered" to nativeInspectionBoolean(bordered),
            "striped" to nativeInspectionBoolean(striped),
            "columnCount" to nativeInspectionNumber(columnCount),
        ),
    ) { inspectedModifier ->
        Box(
            modifier = inspectedModifier
                .fillMaxWidth()
                .background(tokens.tdColor, shape)
                .then(if (bordered) Modifier.border(1.dp, tokens.borderColor, shape) else Modifier)
                .clip(shape)
                .then(
                    if (hasCustomization) Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = rootScope,
                            dispatcher = dispatcher,
                            hovered = hoveredParts[rootScope] == true,
                            onHoverChange = { hoveredParts[rootScope] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClickUnless(emptySet())
                        }
                    else Modifier,
                ),
        ) {
            SelectionContainer {
                NativeTableLayout(
                    headerRows = normalizedHeaderRows,
                    bodyRows = normalizedBodyRows,
                    columnWidths = columnWidths,
                    size = size,
                    tokens = tokens,
                    bordered = bordered,
                    bottomBordered = bottomBordered,
                    singleLine = singleLine,
                    singleColumn = singleColumn,
                    striped = striped,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
}

private data class NativeTableLayoutRow(
    val row: NativeTableRow,
    val rowIndex: Int,
    val rowCount: Int,
    val header: Boolean,
    val striped: Boolean,
)

private data class NativeTableCellPosition(
    val rowIndex: Int,
    val columnIndex: Int,
)

private data class NativeTableOverlay(
    val scope: NativeTablePartScope,
    val firstRow: Int,
    val rowCount: Int,
    val striped: Boolean = false,
)

@Composable
private fun NativeTableLayout(
    headerRows: List<NativeTableRow>,
    bodyRows: List<NativeTableRow>,
    columnWidths: List<Dp?>,
    size: NativeSize,
    tokens: NativeTableTokens,
    bordered: Boolean,
    bottomBordered: Boolean,
    singleLine: Boolean,
    singleColumn: Boolean,
    striped: Boolean,
    style: NativeTableStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTablePartScope>,
    hoveredParts: MutableMap<NativeTablePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val rows = remember(headerRows, bodyRows, striped) {
        headerRows.mapIndexed { index, row ->
            NativeTableLayoutRow(
                row = row,
                rowIndex = index,
                rowCount = headerRows.size,
                header = true,
                striped = false,
            )
        } + bodyRows.mapIndexed { index, row ->
            NativeTableLayoutRow(
                row = row,
                rowIndex = index,
                rowCount = bodyRows.size,
                header = false,
                striped = striped && index % 2 == 1,
            )
        }
    }
    val overlays = remember(rows, headerRows.size, bodyRows.size) {
        buildList {
            if (headerRows.isNotEmpty()) {
                add(NativeTableOverlay(NativeTablePartScope(NativeTablePart.Head, header = true), 0, headerRows.size))
            }
            if (bodyRows.isNotEmpty()) {
                add(NativeTableOverlay(NativeTablePartScope(NativeTablePart.Body), headerRows.size, bodyRows.size))
            }
            rows.forEachIndexed { absoluteIndex, row ->
                add(
                    NativeTableOverlay(
                        scope = NativeTablePartScope(
                            part = NativeTablePart.Row,
                            header = row.header,
                            rowIndex = row.rowIndex,
                        ),
                        firstRow = absoluteIndex,
                        rowCount = 1,
                        striped = row.striped,
                    ),
                )
            }
        }
    }

    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            overlays.forEach { overlay ->
                Box(
                    modifier = nativeTablePartModifier(
                        scope = overlay.scope,
                        size = size,
                        bordered = bordered,
                        striped = overlay.striped,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    ),
                )
            }
            rows.forEach { layoutRow ->
                layoutRow.row.cells.forEachIndexed { columnIndex, cell ->
                    val isLastColumn = columnIndex == layoutRow.row.cells.lastIndex
                    val isLastRow = layoutRow.rowIndex == layoutRow.rowCount - 1
                    val drawRight = !singleLine && !isLastColumn
                    val drawBottom = when {
                        layoutRow.header -> true
                        singleColumn && isLastRow -> bottomBordered && !bordered
                        singleColumn -> false
                        bordered && isLastRow -> false
                        !bottomBordered && isLastRow -> false
                        else -> true
                    }
                    NativeTableCellView(
                        cell = cell,
                        size = size,
                        tokens = tokens,
                        header = layoutRow.header,
                        striped = layoutRow.striped,
                        drawBottom = drawBottom,
                        drawRight = drawRight,
                        scope = NativeTablePartScope(
                            part = if (layoutRow.header) NativeTablePart.HeaderCell else NativeTablePart.DataCell,
                            header = layoutRow.header,
                            rowIndex = layoutRow.rowIndex,
                            columnIndex = columnIndex,
                        ),
                        bordered = bordered,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val columnCount = columnWidths.size
        val overlayCount = overlays.size
        val cellMeasurables = measurables.drop(overlayCount)
        val cellPositions = rows.flatMapIndexed { rowIndex, layoutRow ->
            layoutRow.row.cells.indices.map { columnIndex ->
                NativeTableCellPosition(rowIndex = rowIndex, columnIndex = columnIndex)
            }
        }

        if (columnCount == 0 || rows.isEmpty()) {
            return@Layout layout(
                width = constraints.minWidth,
                height = constraints.minHeight,
            ) {}
        }

        val explicitWidths = columnWidths.map { it?.roundToPx() }
        val intrinsicWidths = MutableList(columnCount) { 0 }
        cellMeasurables.forEachIndexed { index, measurable ->
            val columnIndex = cellPositions[index].columnIndex
            if (explicitWidths.getOrNull(columnIndex) == null) {
                intrinsicWidths[columnIndex] = max(
                    intrinsicWidths[columnIndex],
                    measurable.maxIntrinsicWidth(Constraints.Infinity).coerceAtLeast(0),
                )
            }
        }

        val availableWidth = when {
            constraints.hasBoundedWidth -> constraints.maxWidth
            constraints.minWidth > 0 -> constraints.minWidth
            else -> null
        }
        val resolvedColumnWidths = nativeTableResolveColumnWidths(
            explicitWidthsPx = explicitWidths,
            intrinsicWidthsPx = intrinsicWidths,
            availableWidthPx = availableWidth,
        )
        val rowHeights = MutableList(rows.size) { 0 }
        cellMeasurables.forEachIndexed { index, measurable ->
            val position = cellPositions[index]
            val columnWidth = resolvedColumnWidths.getOrElse(position.columnIndex) { 0 }
            rowHeights[position.rowIndex] = max(
                rowHeights[position.rowIndex],
                measurable.maxIntrinsicHeight(columnWidth).coerceAtLeast(0),
            )
        }

        val cellPlaceables = cellMeasurables.mapIndexed { index, measurable ->
            val position = cellPositions[index]
            measurable.measure(
                Constraints.fixed(
                    width = resolvedColumnWidths.getOrElse(position.columnIndex) { 0 },
                    height = rowHeights.getOrElse(position.rowIndex) { 0 },
                ),
            )
        }
        val contentWidth = resolvedColumnWidths.sum()
        val contentHeight = rowHeights.sum()
        val overlayPlaceables = measurables.take(overlayCount).mapIndexed { index, measurable ->
            val overlay = overlays[index]
            val height = rowHeights
                .drop(overlay.firstRow)
                .take(overlay.rowCount)
                .sum()
            measurable.measure(Constraints.fixed(contentWidth, height))
        }

        layout(
            width = contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth),
            height = contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight),
        ) {
            val columnOffsets = resolvedColumnWidths.runningFold(0, Int::plus)
            val rowOffsets = rowHeights.runningFold(0, Int::plus)
            overlayPlaceables.forEachIndexed { index, placeable ->
                val overlay = overlays[index]
                placeable.placeRelative(x = 0, y = rowOffsets[overlay.firstRow])
            }
            cellPlaceables.forEachIndexed { index, placeable ->
                val position = cellPositions[index]
                placeable.placeRelative(
                    x = columnOffsets[position.columnIndex],
                    y = rowOffsets[position.rowIndex],
                )
            }
        }
    }
}

@Composable
private fun NativeTableCellView(
    cell: NativeTableCell,
    size: NativeSize,
    tokens: NativeTableTokens,
    header: Boolean,
    striped: Boolean,
    drawBottom: Boolean,
    drawRight: Boolean,
    scope: NativeTablePartScope,
    bordered: Boolean,
    style: NativeTableStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTablePartScope>,
    hoveredParts: MutableMap<NativeTablePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val background by animateColorAsState(
        targetValue = when {
            header -> tokens.thColor
            striped -> tokens.tdColorStriped
            else -> tokens.tdColor
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeTableEasing),
        label = "nativeTableCellBackground",
    )
    val padding = if (header) tokens.thPadding(size) else tokens.tdPadding(size)
    val textColor = if (header) tokens.thTextColor else tokens.tdTextColor
    val textStyle = TextStyle(
        color = textColor,
        fontSize = tokens.fontSize(size),
        lineHeight = tokens.lineHeight,
        fontWeight = if (header) FontWeight(tokens.thFontWeight.coerceIn(100, 900)) else FontWeight.Normal,
        textAlign = cell.align.toTextAlign(),
        fontFeatureSettings = "tnum",
    )
    Box(
        modifier = nativeTablePartModifier(
            scope = scope,
            size = size,
            bordered = bordered,
            striped = striped,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
            .background(background)
            .heightIn(min = 0.dp)
            .drawNativeTableCellBorder(
                color = tokens.borderColor,
                drawBottom = drawBottom,
                drawRight = drawRight,
            )
            .padding(padding),
        contentAlignment = cell.align.toAlignment(),
    ) {
        CompositionLocalProvider(LocalContentColor provides textColor) {
            ProvideTextStyle(textStyle) {
                when {
                    cell.content != null -> cell.content.invoke(this)
                    cell.text != null -> Text(
                        text = cell.text,
                        maxLines = if (header) 1 else Int.MAX_VALUE,
                        overflow = if (header) TextOverflow.Ellipsis else TextOverflow.Clip,
                    )
                }
            }
        }
    }
}

@Composable
private fun nativeTablePartModifier(
    scope: NativeTablePartScope,
    size: NativeSize,
    bordered: Boolean,
    striped: Boolean,
    style: NativeTableStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTablePartScope>,
    hoveredParts: MutableMap<NativeTablePartScope, Boolean>,
    hasCustomization: Boolean,
): Modifier {
    val state = nativeTablePartState(
        scope = scope,
        size = size,
        bordered = bordered,
        striped = striped,
        hovered = hoveredParts[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeTable",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[scope] == true,
        onHoverChange = { hoveredParts[scope] = it },
        enabled = hasCustomization,
        stableKey = nativeInspectionCompositeKey(scope.header, scope.rowIndex, scope.columnIndex),
        properties = nativeInspectionProperties(
            "header" to nativeInspectionBoolean(scope.header),
            "rowIndex" to scope.rowIndex?.let(::nativeInspectionNumber),
            "columnIndex" to scope.columnIndex?.let(::nativeInspectionNumber),
            "size" to nativeInspectionChoice(size),
            "striped" to nativeInspectionBoolean(striped),
        ),
    )
}

internal fun nativeTableColumnCount(
    headerRows: List<NativeTableRow>,
    bodyRows: List<NativeTableRow>,
): Int {
    return (headerRows + bodyRows).maxOfOrNull { it.cells.size } ?: 0
}

internal fun nativeTableNormalizeRows(
    rows: List<NativeTableRow>,
    columnCount: Int,
): List<NativeTableRow> {
    if (columnCount <= 0) return rows
    return rows.map { row ->
        if (row.cells.size >= columnCount) {
            row
        } else {
            row.copy(cells = row.cells + List(columnCount - row.cells.size) { NativeTableCell() })
        }
    }
}

internal fun nativeTableColumnWidths(
    headerRows: List<NativeTableRow>,
    bodyRows: List<NativeTableRow>,
    columnCount: Int,
): List<Dp?> {
    if (columnCount <= 0) return emptyList()
    val rows = headerRows + bodyRows
    return List(columnCount) { columnIndex ->
        rows.firstNotNullOfOrNull { row -> row.cells.getOrNull(columnIndex)?.width }
    }
}

internal fun nativeTableResolveColumnWidths(
    explicitWidthsPx: List<Int?>,
    intrinsicWidthsPx: List<Int>,
    availableWidthPx: Int?,
): List<Int> {
    val columnCount = max(explicitWidthsPx.size, intrinsicWidthsPx.size)
    if (columnCount <= 0) return emptyList()

    val baseWidths = List(columnCount) { index ->
        explicitWidthsPx.getOrNull(index)?.coerceAtLeast(0)
            ?: intrinsicWidthsPx.getOrElse(index) { 0 }.coerceAtLeast(0)
    }
    val availableWidth = availableWidthPx?.coerceAtLeast(0) ?: return baseWidths
    val baseWidthSum = baseWidths.sum()
    if (baseWidthSum == availableWidth) return baseWidths

    val flexibleColumns = explicitWidthsPx.withIndex()
        .filter { it.index < columnCount && it.value == null }
        .map { it.index }
    val expansionColumns = flexibleColumns.ifEmpty { baseWidths.indices.toList() }

    if (baseWidthSum < availableWidth) {
        return distributeNativeTableWidth(
            widths = baseWidths,
            columns = expansionColumns,
            delta = availableWidth - baseWidthSum,
            proportional = true,
        )
    }

    if (flexibleColumns.isEmpty()) return baseWidths

    val explicitWidthSum = explicitWidthsPx.mapNotNull { it?.coerceAtLeast(0) }.sum()
    val remainingFlexibleWidth = availableWidth - explicitWidthSum
    if (remainingFlexibleWidth <= 0) {
        return baseWidths.mapIndexed { index, width ->
            if (index in flexibleColumns) 0 else width
        }
    }

    val flexibleBaseWidthSum = flexibleColumns.sumOf { baseWidths[it] }
    if (flexibleBaseWidthSum <= 0) {
        return distributeNativeTableWidth(
            widths = baseWidths.mapIndexed { index, width ->
                if (index in flexibleColumns) 0 else width
            },
            columns = flexibleColumns,
            delta = remainingFlexibleWidth,
            proportional = false,
        )
    }

    var assignedFlexibleWidth = 0
    val resolvedWidths = baseWidths.toMutableList()
    flexibleColumns.forEachIndexed { flexibleIndex, columnIndex ->
        val resolvedWidth = if (flexibleIndex == flexibleColumns.lastIndex) {
            remainingFlexibleWidth - assignedFlexibleWidth
        } else {
            (remainingFlexibleWidth.toLong() * baseWidths[columnIndex] / flexibleBaseWidthSum).toInt()
        }.coerceAtLeast(0)
        resolvedWidths[columnIndex] = resolvedWidth
        assignedFlexibleWidth += resolvedWidth
    }
    return resolvedWidths
}

internal fun nativeTableResolveColumnWidths(
    explicitWidths: List<Dp?>,
    intrinsicWidths: List<Dp>,
    availableWidth: Dp?,
    density: Density,
): List<Dp> {
    val explicitWidthsPx = with(density) { explicitWidths.map { it?.roundToPx() } }
    val intrinsicWidthsPx = with(density) { intrinsicWidths.map { it.roundToPx() } }
    val availableWidthPx = availableWidth?.takeIf { it.value.isFinite() && it > 0.dp }?.let {
        with(density) { it.roundToPx() }
    }
    return nativeTableResolveColumnWidths(
        explicitWidthsPx = explicitWidthsPx,
        intrinsicWidthsPx = intrinsicWidthsPx,
        availableWidthPx = availableWidthPx,
    ).map { widthPx ->
        with(density) { widthPx.toDp() }
    }
}

private fun distributeNativeTableWidth(
    widths: List<Int>,
    columns: List<Int>,
    delta: Int,
    proportional: Boolean,
): List<Int> {
    if (delta <= 0 || columns.isEmpty()) return widths
    val resolvedWidths = widths.toMutableList()
    if (proportional) {
        val weightSum = columns.sumOf { widths.getOrElse(it) { 0 }.coerceAtLeast(0) }
        if (weightSum > 0) {
            var assigned = 0
            columns.forEachIndexed { index, columnIndex ->
                val extra = if (index == columns.lastIndex) {
                    delta - assigned
                } else {
                    (delta.toLong() * widths[columnIndex].coerceAtLeast(0) / weightSum).toInt()
                }
                resolvedWidths[columnIndex] = resolvedWidths[columnIndex] + extra
                assigned += extra
            }
            return resolvedWidths
        }
    }
    val step = delta / columns.size
    var remainder = delta % columns.size
    columns.forEach { columnIndex ->
        val extra = step + if (remainder > 0) 1 else 0
        resolvedWidths[columnIndex] = resolvedWidths[columnIndex] + extra
        if (remainder > 0) remainder--
    }
    return resolvedWidths
}

internal fun Modifier.drawNativeTableCellBorder(
    color: Color,
    drawBottom: Boolean,
    drawRight: Boolean,
): Modifier = drawBehind {
    val stroke = 1.dp.toPx()
    if (drawBottom) {
        drawLine(
            color = color,
            start = Offset(0f, size.height - stroke / 2f),
            end = Offset(size.width, size.height - stroke / 2f),
            strokeWidth = stroke,
        )
    }
    if (drawRight) {
        drawLine(
            color = color,
            start = Offset(size.width - stroke / 2f, 0f),
            end = Offset(size.width - stroke / 2f, size.height),
            strokeWidth = stroke,
        )
    }
}

private fun NativeTableTokens.fontSize(size: NativeSize): TextUnit {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> fontSizeSmall
        NativeSize.Medium -> fontSizeMedium
        NativeSize.Large -> fontSizeLarge
    }
}

private fun NativeTableTokens.thPadding(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> thPaddingSmall
        NativeSize.Medium -> thPaddingMedium
        NativeSize.Large -> thPaddingLarge
    }
}

private fun NativeTableTokens.tdPadding(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> tdPaddingSmall
        NativeSize.Medium -> tdPaddingMedium
        NativeSize.Large -> tdPaddingLarge
    }
}

private fun NativeTableAlign.toAlignment(): Alignment {
    return when (this) {
        NativeTableAlign.Left -> Alignment.CenterStart
        NativeTableAlign.Center -> Alignment.Center
        NativeTableAlign.Right -> Alignment.CenterEnd
    }
}

private fun NativeTableAlign.toTextAlign(): TextAlign {
    return when (this) {
        NativeTableAlign.Left -> TextAlign.Start
        NativeTableAlign.Center -> TextAlign.Center
        NativeTableAlign.Right -> TextAlign.End
    }
}
