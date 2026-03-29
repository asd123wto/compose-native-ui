package xyz.labmme.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.awt.Toolkit
import kotlin.math.max

data class NativeResponsiveInt(
    val xs: Int? = null,
    val s: Int? = null,
    val m: Int? = null,
    val l: Int? = null,
    val xl: Int? = null,
    val xxl: Int? = null,
)

data class NativeResponsiveDp(
    val xs: Dp? = null,
    val s: Dp? = null,
    val m: Dp? = null,
    val l: Dp? = null,
    val xl: Dp? = null,
    val xxl: Dp? = null,
)

enum class NativeGridResponsiveMode {
    Self,
    Screen,
}

private fun NativeResponsiveInt.resolve(widthDp: Float, fallback: Int): Int {
    return when {
        widthDp >= 1536f -> xxl ?: xl ?: l ?: m ?: s ?: xs ?: fallback
        widthDp >= 1280f -> xl ?: l ?: m ?: s ?: xs ?: fallback
        widthDp >= 1024f -> l ?: m ?: s ?: xs ?: fallback
        widthDp >= 768f -> m ?: s ?: xs ?: fallback
        widthDp >= 640f -> s ?: xs ?: fallback
        else -> xs ?: fallback
    }
}

private fun NativeResponsiveDp.resolve(widthDp: Float, fallback: Dp): Dp {
    return when {
        widthDp >= 1536f -> xxl ?: xl ?: l ?: m ?: s ?: xs ?: fallback
        widthDp >= 1280f -> xl ?: l ?: m ?: s ?: xs ?: fallback
        widthDp >= 1024f -> l ?: m ?: s ?: xs ?: fallback
        widthDp >= 768f -> m ?: s ?: xs ?: fallback
        widthDp >= 640f -> s ?: xs ?: fallback
        else -> xs ?: fallback
    }
}

private data class NativeGridItemData(
    val span: Int,
    val offset: Int,
    val suffix: Boolean,
    val spanResponsive: NativeResponsiveInt?,
    val offsetResponsive: NativeResponsiveInt?,
)

private class NativeGridItemParentDataModifier(
    private val span: Int,
    private val offset: Int,
    private val suffix: Boolean,
    private val spanResponsive: NativeResponsiveInt?,
    private val offsetResponsive: NativeResponsiveInt?,
) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any {
        return NativeGridItemData(
            span = span,
            offset = offset,
            suffix = suffix,
            spanResponsive = spanResponsive,
            offsetResponsive = offsetResponsive,
        )
    }
}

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
    content: @Composable () -> Unit,
) {
    val localDensity = LocalDensity.current
    val screenWidthDp = remember(localDensity) {
        runCatching {
            with(localDensity) {
                Toolkit.getDefaultToolkit().screenSize.width.toDp().value
            }
        }.getOrDefault(0f)
    }

    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        if (measurables.isEmpty() || width <= 0) {
            return@Layout layout(constraints.minWidth, 0) {}
        }

        val selfWidthDp = width / density
        val responsiveWidthDp = when (responsive) {
            NativeGridResponsiveMode.Self -> selfWidthDp
            NativeGridResponsiveMode.Screen -> if (screenWidthDp > 0f) screenWidthDp else selfWidthDp
        }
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

        data class Placement(
            val placeable: androidx.compose.ui.layout.Placeable,
            val x: Int,
            val y: Int,
        )

        val placements = mutableListOf<Placement>()
        var cursorCol = 0
        var rowY = 0
        var rowHeight = 0
        var rowIndex = 0
        var hasAny = false
        val safeCollapsedRows = collapsedRows.coerceAtLeast(1)

        fun nextRow() {
            rowY += rowHeight + yGapPx
            rowHeight = 0
            cursorCol = 0
            rowIndex += 1
        }

        for (measurable in measurables) {
            if (collapsed && rowIndex >= safeCollapsedRows) break
            val pd = (measurable.parentData as? NativeGridItemData)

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
                if (layoutShiftDisabled) 0 else baseOffset
            }
            val suffix = if (layoutShiftDisabled) false else (pd?.suffix == true)

            val span = resolvedSpan.coerceIn(0, resolvedCols)
            if (span == 0) continue
            val offset = resolvedOffset.coerceIn(0, resolvedCols - 1)

            if (suffix) {
                if (cursorCol != 0) nextRow()
                cursorCol = (resolvedCols - span).coerceAtLeast(0)
            } else {
                if (cursorCol > 0 && cursorCol + offset + span > resolvedCols) {
                    nextRow()
                    if (collapsed && rowIndex >= safeCollapsedRows) break
                }
                val effectiveOffset = if (cursorCol == 0) {
                    offset
                } else {
                    offset.coerceAtMost((resolvedCols - cursorCol - span).coerceAtLeast(0))
                }
                cursorCol += effectiveOffset
            }

            val itemWidth = (span * colWidth + (span - 1) * xGapPx).coerceAtLeast(0)
            val placeable = measurable.measure(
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

@Composable
fun NativeGridItem(
    modifier: Modifier = Modifier,
    span: Int = 1,
    offset: Int = 0,
    suffix: Boolean = false,
    spanResponsive: NativeResponsiveInt? = null,
    offsetResponsive: NativeResponsiveInt? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.then(
            NativeGridItemParentDataModifier(
                span = span,
                offset = offset,
                suffix = suffix,
                spanResponsive = spanResponsive,
                offsetResponsive = offsetResponsive,
            ),
        ),
        content = { content() },
    )
}
