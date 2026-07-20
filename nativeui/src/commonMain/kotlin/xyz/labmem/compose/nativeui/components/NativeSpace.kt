package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import kotlin.math.max
import kotlin.math.roundToInt

internal val LocalNativeSpaceInspectionEnabled = staticCompositionLocalOf { true }

/**
 * @author ltty
 */
enum class NativeSpacePreset {
    Small,
    Medium,
    Large,
}

/**
 * @author ltty
 */
enum class NativeSpaceAlign {
    Start,
    Center,
    End,
    Baseline,
    Stretch,
}

/**
 * @author ltty
 */
enum class NativeSpaceJustify {
    Start,
    Center,
    End,
    SpaceBetween,
    SpaceAround,
    SpaceEvenly,
}

private data class NativeSpaceGap(
    val horizontal: Dp,
    val vertical: Dp,
)

private data class NativeSpaceItem(
    val index: Int,
    val width: Int,
    val height: Int,
)

private data class NativeSpaceLine(
    val items: List<NativeSpaceItem>,
    val width: Int,
    val height: Int,
)

private fun nativeSpacePresetGap(preset: NativeSpacePreset): NativeSpaceGap {
    return when (preset) {
        NativeSpacePreset.Small -> NativeSpaceGap(horizontal = 8.dp, vertical = 4.dp)
        NativeSpacePreset.Medium -> NativeSpaceGap(horizontal = 12.dp, vertical = 8.dp)
        NativeSpacePreset.Large -> NativeSpaceGap(horizontal = 16.dp, vertical = 12.dp)
    }
}

private fun nativeSpaceLines(
    items: List<NativeSpaceItem>,
    maxWidth: Int,
    horizontalGap: Int,
    wrap: Boolean,
): List<NativeSpaceLine> {
    if (!wrap || maxWidth == Int.MAX_VALUE) {
        val width = items.sumOf { it.width } + horizontalGap * (items.size - 1).coerceAtLeast(0)
        return listOf(NativeSpaceLine(items = items, width = width, height = items.maxOfOrNull { it.height } ?: 0))
    }

    val lines = mutableListOf<NativeSpaceLine>()
    var lineItems = mutableListOf<NativeSpaceItem>()
    var lineWidth = 0
    var lineHeight = 0

    items.forEach { item ->
        val nextWidth = if (lineItems.isEmpty()) item.width else lineWidth + horizontalGap + item.width
        if (lineItems.isNotEmpty() && nextWidth > maxWidth) {
            lines += NativeSpaceLine(items = lineItems, width = lineWidth, height = lineHeight)
            lineItems = mutableListOf()
            lineWidth = 0
            lineHeight = 0
        }
        lineWidth = if (lineItems.isEmpty()) item.width else lineWidth + horizontalGap + item.width
        lineHeight = max(lineHeight, item.height)
        lineItems += item
    }

    if (lineItems.isNotEmpty()) {
        lines += NativeSpaceLine(items = lineItems, width = lineWidth, height = lineHeight)
    }
    return lines
}

private fun nativeSpaceMainPositions(
    itemSizes: List<Int>,
    containerSize: Int,
    contentSize: Int,
    gap: Int,
    justify: NativeSpaceJustify,
): List<Int> {
    if (itemSizes.isEmpty()) return emptyList()
    val free = (containerSize - contentSize).coerceAtLeast(0)
    val count = itemSizes.size
    val start: Int
    val actualGap: Float
    when (justify) {
        NativeSpaceJustify.Start -> {
            start = 0
            actualGap = gap.toFloat()
        }

        NativeSpaceJustify.End -> {
            start = free
            actualGap = gap.toFloat()
        }

        NativeSpaceJustify.Center -> {
            start = free / 2
            actualGap = gap.toFloat()
        }

        NativeSpaceJustify.SpaceBetween -> {
            start = 0
            actualGap = if (count > 1) {
                (containerSize - itemSizes.sum()).coerceAtLeast(0).toFloat() / (count - 1)
            } else {
                0f
            }
        }

        NativeSpaceJustify.SpaceAround -> {
            val distributedSpace = free.toFloat() / count
            actualGap = gap + distributedSpace
            start = (distributedSpace / 2f).roundToInt()
        }

        NativeSpaceJustify.SpaceEvenly -> {
            val distributedSpace = free.toFloat() / (count + 1)
            actualGap = gap + distributedSpace
            start = distributedSpace.roundToInt()
        }
    }

    val positions = mutableListOf<Int>()
    var cursor = start.toFloat()
    itemSizes.forEachIndexed { index, size ->
        positions += cursor.toInt()
        cursor += size
        if (index != itemSizes.lastIndex) cursor += actualGap
    }
    return positions
}

private fun nativeSpaceCrossOffset(align: NativeSpaceAlign?, available: Int): Int {
    return when (align) {
        NativeSpaceAlign.Center -> available / 2
        NativeSpaceAlign.End -> available
        NativeSpaceAlign.Start,
        NativeSpaceAlign.Baseline,
        NativeSpaceAlign.Stretch,
        null -> 0
    }
}

@Composable
fun NativeSpace(
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    size: Dp = Dp.Unspecified,
    horizontalSize: Dp = 12.dp,
    verticalSize: Dp = 8.dp,
    preset: NativeSpacePreset? = null,
    wrap: Boolean = true,
    inline: Boolean = false,
    reverse: Boolean = false,
    rtl: Boolean = false,
    align: NativeSpaceAlign? = null,
    justify: NativeSpaceJustify = NativeSpaceJustify.Start,
    stretchCrossAxis: Boolean = false,
    style: NativeSpaceStyle = NativeSpaceStyle(),
    interactions: NativeSpaceInteractions = NativeSpaceInteractions(),
    content: @Composable () -> Unit,
) {
    val gap = when {
        preset != null -> nativeSpacePresetGap(preset)
        size.isSpecified -> NativeSpaceGap(horizontal = size, vertical = size)
        else -> NativeSpaceGap(horizontal = horizontalSize, vertical = verticalSize)
    }
    val density = LocalDensity.current
    val horizontalGap = with(density) { gap.horizontal.roundToPx() }
    val verticalGap = with(density) { gap.vertical.roundToPx() }

    val rootModifier = if (!LocalNativeSpaceInspectionEnabled.current) {
        modifier
    } else {
        modifier.nativeSingleRootCustomizationModifier(
            component = "NativeSpace",
            enabled = style != NativeSpaceStyle() || interactions != NativeSpaceInteractions(),
            interactions = interactions.root,
            stateFactory = { hovered, pressed ->
                NativeSpacePartState(
                    state = nativeR6PartState(hovered, pressed),
                    vertical = vertical,
                    wrap = wrap,
                    inline = inline,
                )
            },
            commonState = NativeSpacePartState::state,
            style = { style.root?.resolve(it) },
            properties = {
                nativeInspectionProperties(
                    "vertical" to nativeInspectionBoolean(it.vertical),
                    "wrap" to nativeInspectionBoolean(it.wrap),
                    "inline" to nativeInspectionBoolean(it.inline),
                )
            },
        )
    }
    Layout(
        modifier = rootModifier,
        content = content,
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        }

        // Decide stretch constraints up front; Compose forbids measuring the same child twice.
        val stretchVerticalChildren = vertical && stretchCrossAxis && !inline && constraints.hasBoundedWidth
        val childConstraints = if (stretchVerticalChildren) {
            constraints.copy(
                minWidth = constraints.maxWidth,
                maxWidth = constraints.maxWidth,
                minHeight = 0,
            )
        } else {
            constraints.copy(minWidth = 0, minHeight = 0)
        }
        val placeables = measurables.map { it.measure(childConstraints) }
        val items = placeables.mapIndexed { index, placeable ->
            NativeSpaceItem(index = index, width = placeable.width, height = placeable.height)
        }

        if (vertical) {
            val contentWidth = items.maxOfOrNull { it.width } ?: 0
            val contentHeight = items.sumOf { it.height } + verticalGap * (items.size - 1).coerceAtLeast(0)
            val layoutWidth = if (inline || !constraints.hasBoundedWidth) {
                contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
            } else {
                constraints.maxWidth
            }
            val layoutHeight = if (constraints.hasBoundedHeight && constraints.minHeight == constraints.maxHeight) {
                constraints.maxHeight
            } else {
                contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
            }
            val mainPositions = nativeSpaceMainPositions(
                itemSizes = items.map { it.height },
                containerSize = layoutHeight,
                contentSize = contentHeight,
                gap = verticalGap,
                justify = justify,
            )
            val bottomToTop = reverse

            return@Layout layout(layoutWidth, layoutHeight) {
                items.forEachIndexed { visualIndex, item ->
                    val placeable = placeables[item.index]
                    val logicalY = mainPositions[visualIndex]
                    val y = if (bottomToTop) layoutHeight - logicalY - item.height else logicalY
                    val x = nativeSpaceCrossOffset(align, (layoutWidth - item.width).coerceAtLeast(0))
                    placeable.place(x, y)
                }
            }
        }

        val maxLineWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
        val lines = nativeSpaceLines(
            items = items,
            maxWidth = maxLineWidth,
            horizontalGap = horizontalGap,
            wrap = wrap,
        )
        val contentWidth = lines.maxOfOrNull { it.width } ?: 0
        val contentHeight = lines.sumOf { it.height } + verticalGap * (lines.size - 1).coerceAtLeast(0)
        val layoutWidth = if (inline || !constraints.hasBoundedWidth) {
            contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        } else {
            constraints.maxWidth
        }
        val layoutHeight = if (constraints.hasBoundedHeight && constraints.minHeight == constraints.maxHeight) {
            constraints.maxHeight
        } else {
            contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        }
        val rightToLeft = rtl xor reverse

        layout(layoutWidth, layoutHeight) {
            var lineY = 0
            lines.forEach { line ->
                val positions = nativeSpaceMainPositions(
                    itemSizes = line.items.map { it.width },
                    containerSize = layoutWidth,
                    contentSize = line.width,
                    gap = horizontalGap,
                    justify = justify,
                )
                line.items.forEachIndexed { visualIndex, item ->
                    val placeable = placeables[item.index]
                    val logicalX = positions[visualIndex]
                    val x = if (rightToLeft) layoutWidth - logicalX - item.width else logicalX
                    val y = lineY + nativeSpaceCrossOffset(align, (line.height - item.height).coerceAtLeast(0))
                    placeable.place(x, y)
                }
                lineY += line.height + verticalGap
            }
        }
    }
}
