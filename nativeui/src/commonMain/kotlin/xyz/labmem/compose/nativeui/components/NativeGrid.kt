package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * @author ltty
 */
data class NativeResponsiveInt(
    val xs: Int? = null,
    val s: Int? = null,
    val m: Int? = null,
    val l: Int? = null,
    val xl: Int? = null,
    val xxl: Int? = null,
    val breakpoints: Map<Int, Int> = emptyMap(),
)

/**
 * @author ltty
 */
data class NativeResponsiveDp(
    val xs: Dp? = null,
    val s: Dp? = null,
    val m: Dp? = null,
    val l: Dp? = null,
    val xl: Dp? = null,
    val xxl: Dp? = null,
    val breakpoints: Map<Int, Dp> = emptyMap(),
)

/**
 * @author ltty
 */
enum class NativeGridResponsiveMode {
    Self,
    /** Uses the current host window viewport, matching Naive UI's screen breakpoint semantics. */
    Screen,
}

internal fun nativeGridResponsiveWidthDp(
    mode: NativeGridResponsiveMode,
    selfWidthDp: Float,
    windowWidthDp: Float,
): Float {
    return when (mode) {
        NativeGridResponsiveMode.Self -> selfWidthDp
        NativeGridResponsiveMode.Screen -> windowWidthDp.takeIf { it > 0f } ?: selfWidthDp
    }
}

private fun NativeResponsiveInt.resolve(widthDp: Float, fallback: Int): Int {
    return listOfNotNull(
        xs?.let { 0 to it },
        s?.let { 640 to it },
        m?.let { 1024 to it },
        l?.let { 1280 to it },
        xl?.let { 1536 to it },
        xxl?.let { 1920 to it },
        *breakpoints.map { it.key to it.value }.toTypedArray(),
    ).filter { (breakpoint, _) ->
        widthDp >= breakpoint
    }.maxByOrNull { (breakpoint, _) ->
        breakpoint
    }?.second ?: fallback
}

private fun NativeResponsiveDp.resolve(widthDp: Float, fallback: Dp): Dp {
    return listOfNotNull(
        xs?.let { 0 to it },
        s?.let { 640 to it },
        m?.let { 1024 to it },
        l?.let { 1280 to it },
        xl?.let { 1536 to it },
        xxl?.let { 1920 to it },
        *breakpoints.map { it.key to it.value }.toTypedArray(),
    ).filter { (breakpoint, _) ->
        widthDp >= breakpoint
    }.maxByOrNull { (breakpoint, _) ->
        breakpoint
    }?.second ?: fallback
}

private data class NativeGridItemData(
    val span: Int,
    val offset: Int,
    val suffix: Boolean,
    val spanResponsive: NativeResponsiveInt?,
    val offsetResponsive: NativeResponsiveInt?,
    val overflowState: MutableState<Boolean>,
)

private class NativeGridItemParentDataModifier(
    private val span: Int,
    private val offset: Int,
    private val suffix: Boolean,
    private val spanResponsive: NativeResponsiveInt?,
    private val offsetResponsive: NativeResponsiveInt?,
    private val overflowState: MutableState<Boolean>,
) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any {
        return NativeGridItemData(
            span = span,
            offset = offset,
            suffix = suffix,
            spanResponsive = spanResponsive,
            offsetResponsive = offsetResponsive,
            overflowState = overflowState,
        )
    }
}

/**
 * @author ltty
 */
class NativeGridItemScope internal constructor(
    val overflow: Boolean,
)

private val LocalNativeGridItemModifier = compositionLocalOf<Modifier> { Modifier }

@Composable
fun NativeGrid(
    modifier: Modifier = Modifier,
    cols: Int = 24,
    colsResponsive: NativeResponsiveInt? = null,
    xGap: Dp = 0.dp,
    yGap: Dp = 0.dp,
    xGapResponsive: NativeResponsiveDp? = null,
    yGapResponsive: NativeResponsiveDp? = null,
    responsive: NativeGridResponsiveMode = NativeGridResponsiveMode.Self,
    itemResponsive: Boolean = false,
    collapsed: Boolean = false,
    collapsedRows: Int = 1,
    layoutShiftDisabled: Boolean = false,
    itemModifier: Modifier = Modifier,
    style: NativeGridStyle = NativeGridStyle(),
    interactions: NativeGridInteractions = NativeGridInteractions(),
    content: @Composable () -> Unit,
) {
    val localDensity = LocalDensity.current
    val windowWidthDp = with(localDensity) {
        LocalWindowInfo.current.containerSize.width.toDp().value
    }

    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeGrid",
        enabled = style != NativeGridStyle() || interactions != NativeGridInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeGridPartState(
                state = nativeR6PartState(hovered, pressed, selected = collapsed),
                columns = cols.coerceAtLeast(1),
                responsive = responsive,
                itemResponsive = itemResponsive,
            )
        },
        commonState = NativeGridPartState::state,
        style = { style.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "columns" to nativeInspectionNumber(it.columns),
                "responsive" to nativeInspectionChoice(it.responsive),
                "itemResponsive" to nativeInspectionBoolean(it.itemResponsive),
            )
        },
    )
    CompositionLocalProvider(LocalNativeGridItemModifier provides itemModifier) {
        Layout(
            modifier = rootModifier,
            content = content,
        ) { measurables, constraints ->
        val width = constraints.maxWidth
        if (measurables.isEmpty() || width <= 0) {
            return@Layout layout(constraints.minWidth, 0) {}
        }

        val selfWidthDp = width / density
        val responsiveWidthDp = nativeGridResponsiveWidthDp(
            mode = responsive,
            selfWidthDp = selfWidthDp,
            windowWidthDp = windowWidthDp,
        )
        val responsiveEnabled = !layoutShiftDisabled
        val resolvedCols = if (responsiveEnabled) {
            colsResponsive?.resolve(responsiveWidthDp, cols) ?: cols
        } else {
            cols
        }.coerceAtLeast(1)
        val resolvedXGap = if (responsiveEnabled) {
            xGapResponsive?.resolve(responsiveWidthDp, xGap) ?: xGap
        } else {
            xGap
        }
        val resolvedYGap = if (responsiveEnabled) {
            yGapResponsive?.resolve(responsiveWidthDp, yGap) ?: yGap
        } else {
            yGap
        }

        val xGapPx = resolvedXGap.roundToPx()
        val yGapPx = resolvedYGap.roundToPx()
        val totalGap = xGapPx * (resolvedCols - 1)
        val colWidth = ((width - totalGap).coerceAtLeast(0)) / resolvedCols
        val colUnit = colWidth + xGapPx

        data class ResolvedItem(
            val measurable: androidx.compose.ui.layout.Measurable,
            val data: NativeGridItemData?,
            val index: Int,
            val span: Int,
            val offset: Int,
            val suffix: Boolean,
        )

        data class Placement(
            val placeable: androidx.compose.ui.layout.Placeable,
            val x: Int,
            val y: Int,
        )

        val resolvedItems = measurables.mapIndexed { index, measurable ->
            val pd = measurable.parentData as? NativeGridItemData
            val baseSpan = pd?.span ?: 1
            val baseOffset = pd?.offset ?: 0
            val resolvedSpan = if (!layoutShiftDisabled && itemResponsive) {
                pd?.spanResponsive?.resolve(responsiveWidthDp, baseSpan) ?: baseSpan
            } else {
                baseSpan
            }
            val resolvedOffset = if (!layoutShiftDisabled && itemResponsive) {
                pd?.offsetResponsive?.resolve(responsiveWidthDp, baseOffset) ?: baseOffset
            } else {
                baseOffset
            }
            ResolvedItem(
                measurable = measurable,
                data = pd,
                index = index,
                span = resolvedSpan,
                offset = resolvedOffset,
                suffix = !layoutShiftDisabled && pd?.suffix == true,
            )
        }.filter { it.span > 0 }

        val suffixItem = if (!layoutShiftDisabled) {
            resolvedItems.lastOrNull()?.takeIf { it.suffix }
        } else {
            null
        }
        val suffixSpan = suffixItem?.span?.coerceIn(1, resolvedCols) ?: 0
        val visibleItemIndexes = linkedSetOf<Int>()

        if (layoutShiftDisabled || !collapsed) {
            resolvedItems.forEach { visibleItemIndexes += it.index }
        } else {
            var spanCounter = 0
            var done = false
            val maxCollapsedSpan = collapsedRows.coerceAtLeast(1) * resolvedCols
            resolvedItems.forEach { item ->
                if (!done) {
                    val childSpan = (item.span + item.offset).coerceAtMost(resolvedCols).coerceAtLeast(0)
                    val remainder = spanCounter % resolvedCols
                    if (childSpan + remainder > resolvedCols) {
                        spanCounter += resolvedCols - remainder
                    }
                    if (childSpan + spanCounter + suffixSpan > maxCollapsedSpan) {
                        done = true
                    } else {
                        spanCounter += childSpan
                    }
                }
                if (!done || item.index == suffixItem?.index) {
                    visibleItemIndexes += item.index
                }
            }
        }

        val overflow = resolvedItems.any { it.index !in visibleItemIndexes && it.index != suffixItem?.index }
        resolvedItems.forEach { item ->
            val state = item.data?.overflowState
            if (state != null && state.value != overflow) {
                state.value = overflow
            }
        }

        val placements = mutableListOf<Placement>()
        var cursorCol = 0
        var rowY = 0
        var rowHeight = 0
        var hasAny = false

        fun nextRow() {
            rowY += rowHeight + yGapPx
            rowHeight = 0
            cursorCol = 0
        }

        for (item in resolvedItems) {
            if (item.index !in visibleItemIndexes) continue
            val span = item.span.coerceIn(1, resolvedCols)
            val offset = item.offset.coerceIn(0, resolvedCols - 1)

            if (item.index == suffixItem?.index) {
                if (cursorCol > (resolvedCols - span).coerceAtLeast(0)) {
                    nextRow()
                }
                cursorCol = (resolvedCols - span).coerceAtLeast(0)
            } else {
                if (cursorCol > 0 && cursorCol + offset + span > resolvedCols) {
                    nextRow()
                }
                val effectiveOffset = offset.coerceAtMost((resolvedCols - cursorCol - span).coerceAtLeast(0))
                cursorCol += effectiveOffset
            }

            val itemWidth = (span * colWidth + (span - 1) * xGapPx).coerceAtLeast(0)
            val placeable = item.measurable.measure(
                Constraints(
                    minWidth = itemWidth,
                    maxWidth = itemWidth,
                    minHeight = 0,
                    maxHeight = constraints.maxHeight,
                ),
            )

            val x = cursorCol * colUnit
            placements += Placement(placeable = placeable, x = x, y = rowY)
            rowHeight = max(rowHeight, placeable.height)
            cursorCol += span
            hasAny = true

            if (cursorCol >= resolvedCols) {
                nextRow()
            }
        }

        val finalHeight = when {
            !hasAny -> 0
            cursorCol == 0 -> (rowY - yGapPx).coerceAtLeast(0)
            else -> rowY + rowHeight
        }.coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(width.coerceAtLeast(constraints.minWidth), finalHeight) {
            placements.forEach { placement ->
                placement.placeable.place(placement.x, placement.y)
            }
        }
        }
    }
}

@Composable
fun NativeGridItem(
    modifier: Modifier = Modifier,
    span: Int = 1,
    offset: Int = 0,
    suffix: Boolean = false,
    spanResponsive: NativeResponsiveInt? = null,
    offsetResponsive: NativeResponsiveInt? = null,
    content: @Composable NativeGridItemScope.() -> Unit,
) {
    val overflowState = remember { mutableStateOf(false) }
    val scope = remember(overflowState.value) { NativeGridItemScope(overflowState.value) }
    val itemModifier = LocalNativeGridItemModifier.current
    Box(
        modifier = itemModifier
            .then(modifier)
            .then(
                NativeGridItemParentDataModifier(
                    span = span,
                    offset = offset,
                    suffix = suffix,
                    spanResponsive = spanResponsive,
                    offsetResponsive = offsetResponsive,
                    overflowState = overflowState,
                ),
            ),
        content = { with(scope) { content() } },
    )
}
