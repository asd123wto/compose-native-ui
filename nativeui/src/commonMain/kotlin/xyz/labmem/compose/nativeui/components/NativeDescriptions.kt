package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeDescriptionsTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.ceil
import kotlin.math.max

/**
 * @author ltty
 */
enum class NativeDescriptionsLabelPlacement {
    Top,
    Left,
}

/**
 * @author ltty
 */
enum class NativeDescriptionsLabelAlign {
    Left,
    Center,
    Right,
}

internal fun nativeDescriptionsTitleUsesText(title: String?): Boolean = !title.isNullOrEmpty()

internal fun nativeDescriptionLabelUsesText(label: String?): Boolean = label != null

/**
 * @author ltty
 */
data class NativeDescriptionItem(
    val label: String? = null,
    val span: Int = 1,
    val labelModifier: Modifier = Modifier,
    val contentModifier: Modifier = Modifier,
    val labelContent: (@Composable BoxScope.() -> Unit)? = null,
    val content: @Composable BoxScope.() -> Unit,
)

/**
 * @author ltty
 */
class NativeDescriptionsScope internal constructor() {
    internal val items = mutableListOf<NativeDescriptionItem>()

    fun item(
        label: String? = null,
        span: Int = 1,
        labelModifier: Modifier = Modifier,
        contentModifier: Modifier = Modifier,
        labelContent: (@Composable BoxScope.() -> Unit)? = null,
        content: @Composable BoxScope.() -> Unit,
    ) {
        items += NativeDescriptionItem(
            label = label,
            span = span,
            labelModifier = labelModifier,
            contentModifier = contentModifier,
            labelContent = labelContent,
            content = content,
        )
    }
}

@Composable
fun NativeDescriptions(
    items: List<NativeDescriptionItem>,
    modifier: Modifier = Modifier,
    title: String? = null,
    columns: Int = 3,
    column: Int? = null,
    labelPlacement: NativeDescriptionsLabelPlacement = NativeDescriptionsLabelPlacement.Top,
    labelAlign: NativeDescriptionsLabelAlign = NativeDescriptionsLabelAlign.Left,
    separator: String = ":",
    size: NativeSize? = null,
    bordered: Boolean = false,
    labelModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    header: (@Composable BoxScope.() -> Unit)? = null,
    style: NativeDescriptionsStyle = NativeDescriptionsStyle(),
    interactions: NativeDescriptionsInteractions = NativeDescriptionsInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.descriptions
    val resolvedColumns = (column ?: columns).coerceAtLeast(1)
    val configuredSize = size ?: NativeThemeDefaults.componentDefaults.descriptions?.size ?: NativeSize.Medium
    val resolvedSize = if (configuredSize == NativeSize.Tiny) NativeSize.Small else configuredSize
    val rows = nativeDescriptionsRows(
        items = items,
        columns = resolvedColumns,
        labelPlacement = labelPlacement,
        bordered = bordered,
    )
    val rootScope = remember { NativeDescriptionsPartScope(NativeDescriptionsPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeDescriptionsPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeDescriptionsStyle() || interactions != NativeDescriptionsInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativeDescriptionsPartState(rootScope, labelPlacement, bordered)
    NativeDescriptionsTextProvider(tokens = tokens, size = resolvedSize) {
        NativeComponentInspection(
            component = "NativeDescriptions",
            modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
            state = rootState.state,
            properties = nativeInspectionProperties(
                "columns" to nativeInspectionNumber(resolvedColumns),
                "bordered" to nativeInspectionBoolean(bordered),
                "labelPlacement" to nativeInspectionChoice(labelPlacement),
            ),
        ) { inspectedModifier ->
            Column(
                modifier = inspectedModifier
                    .fillMaxWidth()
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
                if (nativeDescriptionsTitleUsesText(title) || header != null) {
                    NativeDescriptionsHeader(
                        tokens = tokens,
                        header = header,
                        title = title,
                        labelPlacement = labelPlacement,
                        bordered = bordered,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    )
                }
                NativeDescriptionsTable(
                    rows = rows,
                    totalUnits = resolvedColumns * 2,
                    tokens = tokens,
                    size = resolvedSize,
                    bordered = bordered,
                    labelPlacement = labelPlacement,
                    labelAlign = labelAlign,
                    separator = separator,
                    labelModifier = labelModifier,
                    contentModifier = contentModifier,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
}

@Composable
fun NativeDescriptions(
    modifier: Modifier = Modifier,
    title: String? = null,
    columns: Int = 3,
    column: Int? = null,
    labelPlacement: NativeDescriptionsLabelPlacement = NativeDescriptionsLabelPlacement.Top,
    labelAlign: NativeDescriptionsLabelAlign = NativeDescriptionsLabelAlign.Left,
    separator: String = ":",
    size: NativeSize? = null,
    bordered: Boolean = false,
    labelModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    header: (@Composable BoxScope.() -> Unit)? = null,
    style: NativeDescriptionsStyle = NativeDescriptionsStyle(),
    interactions: NativeDescriptionsInteractions = NativeDescriptionsInteractions(),
    content: NativeDescriptionsScope.() -> Unit,
) {
    val scope = NativeDescriptionsScope().apply(content)
    NativeDescriptions(
        items = scope.items,
        modifier = modifier,
        title = title,
        columns = columns,
        column = column,
        labelPlacement = labelPlacement,
        labelAlign = labelAlign,
        separator = separator,
        size = size,
        bordered = bordered,
        labelModifier = labelModifier,
        contentModifier = contentModifier,
        header = header,
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeDescriptionsHeader(
    tokens: NativeDescriptionsTokens,
    header: (@Composable BoxScope.() -> Unit)?,
    title: String?,
    labelPlacement: NativeDescriptionsLabelPlacement,
    bordered: Boolean,
    style: NativeDescriptionsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDescriptionsPartScope>,
    hoveredParts: MutableMap<NativeDescriptionsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val headerScope = remember { NativeDescriptionsPartScope(NativeDescriptionsPart.Header) }
    val titleScope = remember { NativeDescriptionsPartScope(NativeDescriptionsPart.Title) }
    CompositionLocalProvider(LocalContentColor provides tokens.titleTextColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.titleTextColor,
                    fontSize = tokens.titleFontSize,
                    lineHeight = tokens.lineHeight,
                    fontWeight = FontWeight(tokens.thFontWeight),
                ),
            ),
        ) {
            Box(
                modifier = nativeDescriptionsPartModifier(
                    headerScope,
                    labelPlacement,
                    bordered,
                    null,
                    style,
                    dispatcher,
                    hoveredParts,
                    hasCustomization,
                )
                    .fillMaxWidth()
                    .padding(bottom = tokens.headerMarginBottom),
            ) {
                Box(
                    modifier = nativeDescriptionsPartModifier(
                        titleScope,
                        labelPlacement,
                        bordered,
                        null,
                        style,
                        dispatcher,
                        hoveredParts,
                        hasCustomization,
                    ),
                ) {
                    if (nativeDescriptionsTitleUsesText(title)) Text(title.orEmpty()) else header?.invoke(this)
                }
            }
        }
    }
}

@Composable
private fun NativeDescriptionsTextProvider(
    tokens: NativeDescriptionsTokens,
    size: NativeSize,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.tdTextColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.tdTextColor,
                    fontSize = tokens.fontSize(size),
                    lineHeight = tokens.lineHeight,
                ),
            ),
            content = content,
        )
    }
}

@Composable
private fun NativeDescriptionsTable(
    rows: List<NativeDescriptionsRow>,
    totalUnits: Int,
    tokens: NativeDescriptionsTokens,
    size: NativeSize,
    bordered: Boolean,
    labelPlacement: NativeDescriptionsLabelPlacement,
    labelAlign: NativeDescriptionsLabelAlign,
    separator: String,
    labelModifier: Modifier,
    contentModifier: Modifier,
    style: NativeDescriptionsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDescriptionsPartScope>,
    hoveredParts: MutableMap<NativeDescriptionsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    val tableScope = remember { NativeDescriptionsPartScope(NativeDescriptionsPart.Table) }
    Column(
        modifier = nativeDescriptionsPartModifier(
            tableScope, labelPlacement, bordered, null, style, dispatcher, hoveredParts, hasCustomization,
        )
            .fillMaxWidth()
            .then(if (bordered) Modifier.background(tokens.tdColor, shape) else Modifier)
            .then(if (bordered) Modifier.border(tokens.borderWidth, tokens.borderColor, shape) else Modifier)
            .then(if (bordered) Modifier.clip(shape) else Modifier),
    ) {
        rows.forEachIndexed { rowIndex, row ->
            NativeDescriptionsRowLayout(
                row = row,
                totalUnits = totalUnits,
                tokens = tokens,
                size = size,
                bordered = bordered,
                labelAlign = labelAlign,
                separator = separator,
                labelModifier = labelModifier,
                contentModifier = contentModifier,
                rowIndex = rowIndex,
                labelPlacement = labelPlacement,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                isLastRow = rowIndex == rows.lastIndex,
            )
        }
    }
}

@Composable
private fun NativeDescriptionsRowLayout(
    row: NativeDescriptionsRow,
    totalUnits: Int,
    tokens: NativeDescriptionsTokens,
    size: NativeSize,
    bordered: Boolean,
    labelAlign: NativeDescriptionsLabelAlign,
    separator: String,
    labelModifier: Modifier,
    contentModifier: Modifier,
    isLastRow: Boolean,
    rowIndex: Int,
    labelPlacement: NativeDescriptionsLabelPlacement,
    style: NativeDescriptionsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDescriptionsPartScope>,
    hoveredParts: MutableMap<NativeDescriptionsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val rowScope = remember(rowIndex) { NativeDescriptionsPartScope(NativeDescriptionsPart.Row, rowIndex = rowIndex) }
    Layout(
        modifier = nativeDescriptionsPartModifier(
            rowScope, labelPlacement, bordered, null, style, dispatcher, hoveredParts, hasCustomization,
        )
            .fillMaxWidth()
            .nativeDescriptionsRowChrome(
                row = row,
                totalUnits = totalUnits,
                tokens = tokens,
                bordered = bordered,
                isLastRow = isLastRow,
            ),
        content = {
            row.cells.forEach { cell ->
                NativeDescriptionsCell(
                    cell = cell,
                    tokens = tokens,
                    size = size,
                    bordered = bordered,
                    labelAlign = labelAlign,
                    separator = separator,
                    labelModifier = labelModifier,
                    contentModifier = contentModifier,
                    isLastRow = isLastRow,
                    rowIndex = rowIndex,
                    labelPlacement = labelPlacement,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        },
    ) { measurables, constraints ->
        val naturalWidths = if (constraints.maxWidth == Constraints.Infinity) {
            measurables.map { measurable ->
                measurable.measure(
                    constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity, minHeight = 0),
                ).width
            }
        } else {
            emptyList()
        }
        val availableWidth = if (constraints.maxWidth == Constraints.Infinity) {
            max(
                constraints.minWidth,
                nativeDescriptionsNaturalWidth(
                    totalUnits = totalUnits,
                    spans = row.cells.map { it.span },
                    measuredWidths = naturalWidths,
                ),
            )
        } else {
            constraints.maxWidth
        }
        val cellWidths = nativeDescriptionsCellWidths(
            availableWidth = availableWidth,
            totalUnits = totalUnits,
            spans = row.cells.map { it.span },
        )
        val placeables = measurables.mapIndexed { index, measurable ->
            val spanWidth = cellWidths[index]
            measurable.measure(
                constraints.copy(
                    minWidth = spanWidth,
                    maxWidth = spanWidth,
                    minHeight = 0,
                ),
            )
        }
        val height = placeables.maxOfOrNull { it.height } ?: 0
        layout(availableWidth, height) {
            var x = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x, 0)
                x += placeable.width
            }
        }
    }
}

@Composable
private fun NativeDescriptionsCell(
    cell: NativeDescriptionsCell,
    tokens: NativeDescriptionsTokens,
    size: NativeSize,
    bordered: Boolean,
    labelAlign: NativeDescriptionsLabelAlign,
    separator: String,
    labelModifier: Modifier,
    contentModifier: Modifier,
    isLastRow: Boolean,
    rowIndex: Int,
    labelPlacement: NativeDescriptionsLabelPlacement,
    style: NativeDescriptionsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDescriptionsPartScope>,
    hoveredParts: MutableMap<NativeDescriptionsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val padding = tokens.cellPadding(size = size, bordered = bordered, kind = cell.kind, lastRow = isLastRow)
    val part = when (cell.kind) {
        NativeDescriptionsCellKind.Header -> NativeDescriptionsPart.Label
        NativeDescriptionsCellKind.Content -> NativeDescriptionsPart.Content
        NativeDescriptionsCellKind.Inline -> null
    }
    val scope = part?.let {
        remember(it, rowIndex, cell.itemIndex) {
            NativeDescriptionsPartScope(it, rowIndex = rowIndex, itemIndex = cell.itemIndex)
        }
    }
    Box(
        modifier = (scope?.let {
            nativeDescriptionsPartModifier(
                it, labelPlacement, bordered, cell.span, style, dispatcher, hoveredParts, hasCustomization,
            )
        } ?: Modifier)
            .fillMaxWidth()
            .padding(padding),
        contentAlignment = cell.contentAlignment(labelAlign),
    ) {
        when (cell.kind) {
            NativeDescriptionsCellKind.Header -> NativeDescriptionsLabel(
                item = cell.item,
                tokens = tokens,
                bordered = bordered,
                modifier = labelModifier.then(cell.item.labelModifier),
            )

            NativeDescriptionsCellKind.Content -> NativeDescriptionsContent(
                item = cell.item,
                tokens = tokens,
                modifier = contentModifier.then(cell.item.contentModifier),
            )

            NativeDescriptionsCellKind.Inline -> NativeDescriptionsInlineContent(
                item = cell.item,
                tokens = tokens,
                separator = separator,
                labelModifier = labelModifier.then(cell.item.labelModifier),
                contentModifier = contentModifier.then(cell.item.contentModifier),
                rowIndex = rowIndex,
                itemIndex = cell.itemIndex,
                span = cell.span,
                labelPlacement = labelPlacement,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
            )
        }
    }
}

@Composable
private fun NativeDescriptionsLabel(
    item: NativeDescriptionItem,
    tokens: NativeDescriptionsTokens,
    bordered: Boolean,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.thTextColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.thTextColor,
                    fontWeight = FontWeight(if (bordered) tokens.borderedThFontWeight else tokens.thFontWeight),
                    lineHeight = tokens.lineHeight,
                ),
            ),
        ) {
            Box(modifier = modifier) {
                if (nativeDescriptionLabelUsesText(item.label)) {
                    Text(item.label.orEmpty())
                } else {
                    item.labelContent?.invoke(this)
                }
            }
        }
    }
}

@Composable
private fun NativeDescriptionsContent(
    item: NativeDescriptionItem,
    tokens: NativeDescriptionsTokens,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.tdTextColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.tdTextColor,
                    lineHeight = tokens.lineHeight,
                ),
            ),
        ) {
            Box(modifier = modifier, content = item.content)
        }
    }
}

@Composable
private fun NativeDescriptionsInlineContent(
    item: NativeDescriptionItem,
    tokens: NativeDescriptionsTokens,
    separator: String,
    labelModifier: Modifier,
    contentModifier: Modifier,
    rowIndex: Int,
    itemIndex: Int,
    span: Int,
    labelPlacement: NativeDescriptionsLabelPlacement,
    style: NativeDescriptionsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDescriptionsPartScope>,
    hoveredParts: MutableMap<NativeDescriptionsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val labelScope = remember(rowIndex, itemIndex) {
        NativeDescriptionsPartScope(NativeDescriptionsPart.Label, rowIndex = rowIndex, itemIndex = itemIndex)
    }
    val contentScope = remember(rowIndex, itemIndex) {
        NativeDescriptionsPartScope(NativeDescriptionsPart.Content, rowIndex = rowIndex, itemIndex = itemIndex)
    }
    Row(verticalAlignment = Alignment.Top) {
        Row(
            modifier = nativeDescriptionsPartModifier(
                labelScope, labelPlacement, bordered = false, span, style, dispatcher, hoveredParts, hasCustomization,
            ).padding(end = tokens.inlineLabelMarginEnd),
        ) {
            NativeDescriptionsLabel(item = item, tokens = tokens, bordered = false, modifier = labelModifier)
            if (separator.isNotEmpty()) {
                Text(
                    text = separator,
                    modifier = Modifier.padding(start = tokens.separatorMarginStart, end = tokens.separatorMarginEnd),
                    color = tokens.thTextColor,
                    fontWeight = FontWeight(tokens.thFontWeight),
                )
            }
        }
        NativeDescriptionsContent(
            item = item,
            tokens = tokens,
            modifier = nativeDescriptionsPartModifier(
                contentScope, labelPlacement, bordered = false, span, style, dispatcher, hoveredParts, hasCustomization,
            ).then(contentModifier),
        )
    }
}

private data class NativeDescriptionsRow(
    val cells: List<NativeDescriptionsCell>,
)

private data class NativeDescriptionsCell(
    val item: NativeDescriptionItem,
    val itemIndex: Int,
    val kind: NativeDescriptionsCellKind,
    val span: Int,
)

private enum class NativeDescriptionsCellKind {
    Header,
    Content,
    Inline,
}

private fun nativeDescriptionsRows(
    items: List<NativeDescriptionItem>,
    columns: Int,
    labelPlacement: NativeDescriptionsLabelPlacement,
    bordered: Boolean,
): List<NativeDescriptionsRow> {
    val rows = mutableListOf<NativeDescriptionsRow>()
    var row = mutableListOf<NativeDescriptionsCell>()
    var secondRow = mutableListOf<NativeDescriptionsCell>()
    var occupied = 0
    fun flushRow() {
        occupied = 0
        if (row.isNotEmpty()) {
            rows += NativeDescriptionsRow(row)
            row = mutableListOf()
        }
        if (labelPlacement == NativeDescriptionsLabelPlacement.Top && secondRow.isNotEmpty()) {
            rows += NativeDescriptionsRow(secondRow)
            secondRow = mutableListOf()
        }
    }
    items.forEachIndexed { index, item ->
        val span = item.span.coerceAtLeast(1).coerceAtMost(columns)
        val isLast = index == items.lastIndex
        if (occupied > 0 && occupied + span > columns) {
            flushRow()
        }
        val memorized = occupied
        occupied += span
        if (labelPlacement == NativeDescriptionsLabelPlacement.Left) {
            if (bordered) {
                val contentSpan = if (isLast) {
                    ((columns - memorized).coerceAtLeast(1) * 2 + 1)
                } else {
                    span * 2 - 1
                }
                row += NativeDescriptionsCell(item = item, itemIndex = index, kind = NativeDescriptionsCellKind.Header, span = 1)
                row += NativeDescriptionsCell(item = item, itemIndex = index, kind = NativeDescriptionsCellKind.Content, span = contentSpan)
            } else {
                val cellSpan = if (isLast) {
                    (columns - memorized).coerceAtLeast(1) * 2
                } else {
                    span * 2
                }
                row += NativeDescriptionsCell(item = item, itemIndex = index, kind = NativeDescriptionsCellKind.Inline, span = cellSpan)
            }
        } else {
            val cellSpan = if (isLast) {
                (columns - memorized).coerceAtLeast(1) * 2
            } else {
                span * 2
            }
            row += NativeDescriptionsCell(item = item, itemIndex = index, kind = NativeDescriptionsCellKind.Header, span = cellSpan)
            secondRow += NativeDescriptionsCell(item = item, itemIndex = index, kind = NativeDescriptionsCellKind.Content, span = cellSpan)
        }
        if (occupied >= columns || isLast) {
            flushRow()
        }
    }
    return rows
}

@Composable
private fun nativeDescriptionsPartModifier(
    scope: NativeDescriptionsPartScope,
    labelPlacement: NativeDescriptionsLabelPlacement,
    bordered: Boolean,
    span: Int?,
    style: NativeDescriptionsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDescriptionsPartScope>,
    hoveredParts: MutableMap<NativeDescriptionsPartScope, Boolean>,
    hasCustomization: Boolean,
): Modifier {
    val state = nativeDescriptionsPartState(
        scope = scope,
        labelPlacement = labelPlacement,
        bordered = bordered,
        span = span,
        hovered = hoveredParts[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeDescriptions",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[scope] == true,
        onHoverChange = { hoveredParts[scope] = it },
        enabled = hasCustomization,
        stableKey = nativeInspectionCompositeKey(scope.rowIndex, scope.itemIndex),
        properties = nativeInspectionProperties(
            "rowIndex" to scope.rowIndex?.let(::nativeInspectionNumber),
            "itemIndex" to scope.itemIndex?.let(::nativeInspectionNumber),
            "span" to span?.let(::nativeInspectionNumber),
            "labelPlacement" to nativeInspectionChoice(labelPlacement),
            "bordered" to nativeInspectionBoolean(bordered),
        ),
    )
}

private fun NativeDescriptionsCell.contentAlignment(labelAlign: NativeDescriptionsLabelAlign): Alignment {
    return if (kind == NativeDescriptionsCellKind.Header) {
        when (labelAlign) {
            NativeDescriptionsLabelAlign.Left -> Alignment.TopStart
            NativeDescriptionsLabelAlign.Center -> Alignment.TopCenter
            NativeDescriptionsLabelAlign.Right -> Alignment.TopEnd
        }
    } else {
        Alignment.TopStart
    }
}

internal fun nativeDescriptionsCellWidths(
    availableWidth: Int,
    totalUnits: Int,
    spans: List<Int>,
): List<Int> {
    if (spans.isEmpty()) return emptyList()
    val safeWidth = availableWidth.coerceAtLeast(0)
    val safeUnits = totalUnits.coerceAtLeast(1)
    var consumedUnits = 0
    var consumedWidth = 0
    return spans.mapIndexed { index, span ->
        consumedUnits = (consumedUnits + span.coerceAtLeast(0)).coerceAtMost(safeUnits)
        val boundary = if (index == spans.lastIndex || consumedUnits >= safeUnits) {
            safeWidth
        } else {
            ((safeWidth.toLong() * consumedUnits) / safeUnits).toInt()
        }
        (boundary - consumedWidth).coerceAtLeast(0).also { consumedWidth = boundary }
    }
}

internal fun nativeDescriptionsNaturalWidth(
    totalUnits: Int,
    spans: List<Int>,
    measuredWidths: List<Int>,
): Int {
    val safeUnits = totalUnits.coerceAtLeast(1)
    val maxWidth = spans.zip(measuredWidths).maxOfOrNull { (span, measuredWidth) ->
        val safeSpan = span.coerceAtLeast(1)
        ceil(measuredWidth.coerceAtLeast(0).toDouble() * safeUnits / safeSpan).toLong()
    } ?: 0L
    return maxWidth.coerceAtMost((Constraints.Infinity - 1).toLong()).toInt()
}

private fun NativeDescriptionsTokens.fontSize(size: NativeSize) = when (size) {
    NativeSize.Tiny,
    NativeSize.Small -> fontSizeSmall
    NativeSize.Medium -> fontSizeMedium
    NativeSize.Large -> fontSizeLarge
}

private fun NativeDescriptionsTokens.cellPadding(
    size: NativeSize,
    bordered: Boolean,
    kind: NativeDescriptionsCellKind,
    lastRow: Boolean,
): PaddingValues {
    if (bordered) {
        val vertical: Dp
        val horizontal: Dp
        when (size) {
            NativeSize.Tiny,
            NativeSize.Small -> {
                vertical = borderedPaddingVerticalSmall
                horizontal = borderedPaddingHorizontalSmall
            }

            NativeSize.Medium -> {
                vertical = borderedPaddingVerticalMedium
                horizontal = borderedPaddingHorizontalMedium
            }

            NativeSize.Large -> {
                vertical = borderedPaddingVerticalLarge
                horizontal = borderedPaddingHorizontalLarge
            }
        }
        return PaddingValues(horizontal = horizontal, vertical = vertical)
    }
    val bottom = if (kind == NativeDescriptionsCellKind.Content || kind == NativeDescriptionsCellKind.Inline) {
        if (lastRow) 0.dp else contentPaddingBottom(size)
    } else {
        0.dp
    }
    return PaddingValues(start = padding(size), top = 0.dp, end = padding(size), bottom = bottom)
}

private fun NativeDescriptionsTokens.padding(size: NativeSize): Dp = when (size) {
    NativeSize.Tiny,
    NativeSize.Small -> paddingSmall
    NativeSize.Medium -> paddingMedium
    NativeSize.Large -> paddingLarge
}

private fun NativeDescriptionsTokens.contentPaddingBottom(size: NativeSize): Dp = when (size) {
    NativeSize.Tiny,
    NativeSize.Small -> contentPaddingBottomSmall
    NativeSize.Medium -> contentPaddingBottomMedium
    NativeSize.Large -> contentPaddingBottomLarge
}

private fun Modifier.nativeDescriptionsRowChrome(
    row: NativeDescriptionsRow,
    totalUnits: Int,
    tokens: NativeDescriptionsTokens,
    bordered: Boolean,
    isLastRow: Boolean,
): Modifier {
    if (!bordered) return this
    return drawWithContent {
        val unitWidth = size.width / totalUnits.toFloat()
        var left = 0f
        row.cells.forEachIndexed { index, cell ->
            val right = if (index == row.cells.lastIndex) {
                size.width
            } else {
                left + unitWidth * cell.span
            }
            drawRect(
                color = if (cell.kind == NativeDescriptionsCellKind.Header) tokens.thColor else tokens.tdColor,
                topLeft = androidx.compose.ui.geometry.Offset(left, 0f),
                size = androidx.compose.ui.geometry.Size(
                    width = (right - left).coerceAtLeast(0f),
                    height = size.height,
                ),
            )
            left = right
        }
        drawContent()
        val stroke = tokens.borderWidth.toPx()
        left = 0f
        row.cells.forEachIndexed { index, cell ->
            left += unitWidth * cell.span
            if (index != row.cells.lastIndex) {
                val x = left.coerceIn(0f, size.width)
                drawLine(
                    color = tokens.borderColor,
                    start = androidx.compose.ui.geometry.Offset(x - stroke / 2f, 0f),
                    end = androidx.compose.ui.geometry.Offset(x - stroke / 2f, size.height),
                    strokeWidth = stroke,
                )
            }
        }
        if (!isLastRow) {
            drawLine(
                color = tokens.borderColor,
                start = androidx.compose.ui.geometry.Offset(0f, size.height - stroke / 2f),
                end = androidx.compose.ui.geometry.Offset(size.width, size.height - stroke / 2f),
                strokeWidth = stroke,
            )
        }
    }
}
