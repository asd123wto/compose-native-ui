package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.NativeTimelineTokens
import xyz.labmem.compose.nativeui.theme.NativeTimelineToneTokens
import kotlin.math.max
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceAtMost

/**
 * @author ltty
 */
enum class NativeTimelineItemPlacement {
    Left,
    Right,
}

/**
 * @author ltty
 */
enum class NativeTimelineLineType {
    Default,
    Dashed,
}

/**
 * @author ltty
 */
enum class NativeTimelineItemType {
    Default,
    Success,
    Error,
    Warning,
    Info,
}

/**
 * @author ltty
 */
class NativeTimelineScope internal constructor() {
    internal val items = mutableListOf<NativeTimelineItemSpec>()

    fun item(
        title: String? = null,
        content: String? = null,
        time: Any? = null,
        color: Color? = null,
        lineType: NativeTimelineLineType = NativeTimelineLineType.Default,
        type: NativeTimelineItemType = NativeTimelineItemType.Default,
        header: (@Composable () -> Unit)? = null,
        icon: (@Composable () -> Unit)? = null,
        footer: (@Composable () -> Unit)? = null,
        defaultContent: (@Composable () -> Unit)? = null,
        key: Any? = null,
    ) {
        items += NativeTimelineItemSpec(
            title = title,
            content = content,
            time = time,
            color = color,
            lineType = lineType,
            type = type,
            header = header,
            icon = icon,
            footer = footer,
            defaultContent = defaultContent,
            key = key,
        )
    }
}

@Composable
fun NativeTimeline(
    modifier: Modifier = Modifier,
    horizontal: Boolean = false,
    itemPlacement: NativeTimelineItemPlacement = NativeTimelineItemPlacement.Left,
    size: NativeSize = NativeSize.Medium,
    iconSize: Dp? = null,
    items: List<NativeTimelineItemSpec>,
) {
    val tokens = NativeThemeDefaults.semantic.timeline
    val resolvedIconSize = iconSize ?: when (size) {
        NativeSize.Large -> tokens.iconSizeLarge
        else -> tokens.iconSizeMedium
    }
    val titleFontSize = when (size) {
        NativeSize.Large -> tokens.titleFontSizeLarge
        else -> tokens.titleFontSizeMedium
    }
    val titleMarginTop = when (size) {
        NativeSize.Large -> tokens.titleMarginTopLarge
        else -> tokens.titleMarginTopMedium
    }
    val titleLineHeight = with(LocalDensity.current) { titleFontSize.toDp() * 1.25f }
    if (horizontal) {
        Row(
            modifier = modifier.wrapContentWidth(align = Alignment.Start, unbounded = true),
            verticalAlignment = Alignment.Top,
        ) {
            items.forEachIndexed { index, item ->
                key(nativeTimelineCompositionKey(item.key, index)) {
                    NativeTimelineItemHorizontal(
                        item = item,
                        isLast = index == items.lastIndex,
                        tokens = tokens,
                        iconSize = resolvedIconSize,
                        titleFontSize = titleFontSize,
                        titleMarginTop = titleMarginTop,
                    )
                }
            }
        }
    } else {
        Column(modifier = modifier) {
            items.forEachIndexed { index, item ->
                key(nativeTimelineCompositionKey(item.key, index)) {
                    NativeTimelineItemVertical(
                        item = item,
                        isLast = index == items.lastIndex,
                        placement = itemPlacement,
                        tokens = tokens,
                        iconSize = resolvedIconSize,
                        titleFontSize = titleFontSize,
                        titleMarginTop = titleMarginTop,
                        titleLineHeight = titleLineHeight,
                    )
                }
            }
        }
    }
}

@Composable
fun NativeTimeline(
    modifier: Modifier = Modifier,
    horizontal: Boolean = false,
    itemPlacement: NativeTimelineItemPlacement = NativeTimelineItemPlacement.Left,
    size: NativeSize = NativeSize.Medium,
    iconSize: Dp? = null,
    content: NativeTimelineScope.() -> Unit,
) {
    val scope = NativeTimelineScope().apply(content)
    NativeTimeline(
        modifier = modifier,
        horizontal = horizontal,
        itemPlacement = itemPlacement,
        size = size,
        iconSize = iconSize,
        items = scope.items,
    )
}

/**
 * @author ltty
 */
data class NativeTimelineItemSpec(
    val title: String? = null,
    val content: String? = null,
    val time: Any? = null,
    val color: Color? = null,
    val lineType: NativeTimelineLineType = NativeTimelineLineType.Default,
    val type: NativeTimelineItemType = NativeTimelineItemType.Default,
    val header: (@Composable () -> Unit)? = null,
    val icon: (@Composable () -> Unit)? = null,
    val footer: (@Composable () -> Unit)? = null,
    val defaultContent: (@Composable () -> Unit)? = null,
    val key: Any? = null,
)

private sealed interface NativeTimelineCompositionKey {
    data class Explicit(val value: Any) : NativeTimelineCompositionKey
    data class Positional(val index: Int) : NativeTimelineCompositionKey
}

private fun nativeTimelineCompositionKey(key: Any?, index: Int): NativeTimelineCompositionKey {
    return if (key != null) {
        NativeTimelineCompositionKey.Explicit(key)
    } else {
        NativeTimelineCompositionKey.Positional(index)
    }
}

@Composable
private fun NativeTimelineItemVertical(
    item: NativeTimelineItemSpec,
    isLast: Boolean,
    placement: NativeTimelineItemPlacement,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
    titleLineHeight: Dp,
) {
    val axisWidth = iconSize + tokens.timelineGap
    val timelineAxisWidth = when (placement) {
        NativeTimelineItemPlacement.Left -> axisWidth
        NativeTimelineItemPlacement.Right -> iconSize
    }
    val contentModifier = when (placement) {
        NativeTimelineItemPlacement.Left -> Modifier.fillMaxWidth().absolutePadding(left = axisWidth)
        NativeTimelineItemPlacement.Right -> Modifier.fillMaxWidth().absolutePadding(right = axisWidth)
    }
    val iconTop = nativeTimelineIconTop(titleMarginTop, titleLineHeight, iconSize)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = iconSize + tokens.itemMarginBottom)
            .drawBehind {
                val startY = iconTop.toPx() + iconSize.toPx()
                val centerX = when (placement) {
                    NativeTimelineItemPlacement.Left -> iconSize.toPx() / 2f
                    NativeTimelineItemPlacement.Right -> size.width - iconSize.toPx() / 2f
                }
                if (!isLast && size.height > startY) {
                    drawLine(
                        color = tokens.lineColor,
                        start = Offset(centerX, startY),
                        end = Offset(centerX, size.height),
                        strokeWidth = tokens.lineWidth.toPx(),
                        cap = StrokeCap.Butt,
                        pathEffect = nativeTimelinePathEffect(item, tokens),
                    )
                }
            },
    ) {
        NativeTimelineAxis(
            modifier = Modifier
                .align(
                    when (placement) {
                        NativeTimelineItemPlacement.Left -> AbsoluteAlignment.TopLeft
                        NativeTimelineItemPlacement.Right -> AbsoluteAlignment.TopRight
                    },
                )
                .width(timelineAxisWidth),
            item = item,
            tokens = tokens,
            iconSize = iconSize,
            iconTop = iconTop,
        )
        NativeTimelineContent(
            item = item,
            tokens = tokens,
            titleFontSize = titleFontSize,
            titleMarginTop = titleMarginTop,
            modifier = contentModifier,
            horizontalAlignment = when (placement) {
                NativeTimelineItemPlacement.Left -> AbsoluteAlignment.Left
                NativeTimelineItemPlacement.Right -> AbsoluteAlignment.Right
            },
        )
    }
}

@Composable
private fun NativeTimelineItemHorizontal(
    item: NativeTimelineItemSpec,
    isLast: Boolean,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
) {
    NativeTimelineHorizontalLayout(
        item = item,
        isLast = isLast,
        tokens = tokens,
        iconSize = iconSize,
        titleFontSize = titleFontSize,
        titleMarginTop = titleMarginTop,
    )
}

@Composable
private fun NativeTimelineHorizontalLayout(
    item: NativeTimelineItemSpec,
    isLast: Boolean,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
) {
    SubcomposeLayout { constraints ->
        val contentConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val contentPlaceable = subcompose("content") {
            NativeTimelineContent(
                item = item,
                tokens = tokens,
                titleFontSize = titleFontSize,
                titleMarginTop = titleMarginTop,
                modifier = Modifier.padding(top = tokens.horizontalContentGap),
                horizontalAlignment = Alignment.Start,
                includeBottomMargin = false,
            )
        }.first().measure(contentConstraints)
        val minAxisWidth = (iconSize + tokens.timelineGap).roundToPx()
        val itemWidth = max(contentPlaceable.width, minAxisWidth)
        val paddingEnd = tokens.horizontalItemPaddingEnd.roundToPx()
        val axisWidth = itemWidth + paddingEnd
        val axisPlaceable = subcompose("axis") {
            NativeTimelineAxisHorizontal(
                item = item,
                isLast = isLast,
                tokens = tokens,
                iconSize = iconSize,
                modifier = Modifier.width(with(this) { axisWidth.toDp() }),
            )
        }.first().measure(Constraints.fixedWidth(axisWidth))
        layout(axisWidth, axisPlaceable.height + contentPlaceable.height) {
            axisPlaceable.place(0, 0)
            contentPlaceable.place(0, axisPlaceable.height)
        }
    }
}

@Composable
private fun NativeTimelineAxis(
    modifier: Modifier,
    item: NativeTimelineItemSpec,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    iconTop: Dp,
) {
    val iconPaddingTop = iconTop.coerceAtLeast(0.dp)
    val iconOffsetY = iconTop.coerceAtMost(0.dp)
    Box(
        modifier = modifier.height(iconSize + tokens.itemMarginBottom),
    ) {
        NativeTimelineMarker(
            item = item,
            tokens = tokens,
            iconSize = iconSize,
            modifier = Modifier
                .padding(top = iconPaddingTop)
                .offset(y = iconOffsetY)
                .align(AbsoluteAlignment.TopLeft),
        )
    }
}

@Composable
private fun NativeTimelineAxisHorizontal(
    item: NativeTimelineItemSpec,
    isLast: Boolean,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .height(iconSize + tokens.horizontalContentGap)
            .drawBehind {
                val centerY = iconSize.toPx() / 2f
                val (startX, endX) = nativeTimelineHorizontalLineBounds(
                    width = size.width,
                    iconWidth = iconSize.toPx(),
                    layoutDirection = layoutDirection,
                )
                if (!isLast && size.width > iconSize.toPx()) {
                    drawLine(
                        color = tokens.lineColor,
                        start = Offset(startX, centerY),
                        end = Offset(endX, centerY),
                        strokeWidth = tokens.lineWidth.toPx(),
                        cap = StrokeCap.Butt,
                        pathEffect = nativeTimelinePathEffect(item, tokens),
                    )
                }
            },
    ) {
        NativeTimelineMarker(
            item = item,
            tokens = tokens,
            iconSize = iconSize,
            modifier = Modifier.align(Alignment.TopStart),
        )
    }
}

@Composable
private fun NativeTimelineMarker(
    item: NativeTimelineItemSpec,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    modifier: Modifier,
) {
    val tone = timelineTone(tokens, item.type)
    if (item.icon != null) {
        CompositionLocalProvider(LocalContentColor provides (item.color ?: tone.iconColor)) {
            Box(
                modifier = modifier.size(iconSize),
                contentAlignment = Alignment.Center,
            ) {
                item.icon.invoke()
            }
        }
    } else {
        Box(
            modifier = modifier
                .size(iconSize)
                .border(
                    width = 2.dp,
                    color = item.color ?: tone.circleBorder,
                    shape = CircleShape,
                ),
        )
    }
}

@Composable
private fun NativeTimelineContent(
    item: NativeTimelineItemSpec,
    tokens: NativeTimelineTokens,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
    modifier: Modifier,
    horizontalAlignment: Alignment.Horizontal,
    includeBottomMargin: Boolean = true,
) {
    Column(
        modifier = modifier.padding(bottom = if (includeBottomMargin) tokens.itemMarginBottom else 0.dp),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.Top,
    ) {
        val titleContent = item.header
        if (titleContent != null || item.title != null) {
            val titlePaddingTop = titleMarginTop.coerceAtLeast(0.dp)
            val titleOffsetY = titleMarginTop.coerceAtMost(0.dp)
            NativeTimelineTextProvider(
                color = tokens.titleTextColor,
                fontSize = titleFontSize,
                fontWeight = tokens.titleFontWeight,
                modifier = Modifier
                    .padding(top = titlePaddingTop, bottom = tokens.titleMarginBottom)
                    .offset(y = titleOffsetY),
                content = titleContent ?: { Text(item.title.orEmpty()) },
            )
        }
        NativeTimelineTextProvider(
            color = tokens.contentTextColor,
            fontSize = tokens.contentFontSize,
            fontWeight = 400,
        ) {
            item.defaultContent?.invoke() ?: Text(item.content.orEmpty())
        }
        Spacer(modifier = Modifier.height(tokens.metaMarginTop))
        NativeTimelineTextProvider(
            color = tokens.metaTextColor,
            fontSize = 12.sp,
            fontWeight = 400,
        ) {
            item.footer?.invoke() ?: Text(item.time?.toString().orEmpty())
        }
    }
}

@Composable
private fun NativeTimelineTextProvider(
    color: Color,
    fontSize: TextUnit,
    fontWeight: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val parentColor = LocalContentColor.current
    val resolvedColor = color.takeOrElse { parentColor }
    Box(modifier = modifier) {
        CompositionLocalProvider(LocalContentColor provides resolvedColor) {
            ProvideTextStyle(
                LocalTextStyle.current.merge(
                    TextStyle(
                        color = resolvedColor,
                        fontSize = fontSize,
                        fontWeight = FontWeight(fontWeight),
                    ),
                ),
                content = content,
            )
        }
    }
}

private fun timelineTone(tokens: NativeTimelineTokens, type: NativeTimelineItemType): NativeTimelineToneTokens {
    return when (type) {
        NativeTimelineItemType.Default -> tokens.defaultTone
        NativeTimelineItemType.Success -> tokens.successTone
        NativeTimelineItemType.Error -> tokens.errorTone
        NativeTimelineItemType.Warning -> tokens.warningTone
        NativeTimelineItemType.Info -> tokens.infoTone
    }
}

internal fun nativeTimelineIconTop(
    titleMarginTop: Dp,
    titleLineHeight: Dp,
    iconSize: Dp,
): Dp = titleMarginTop + titleLineHeight / 2f - iconSize / 2f

internal fun nativeTimelineHorizontalLineBounds(
    width: Float,
    iconWidth: Float,
    layoutDirection: LayoutDirection,
): Pair<Float, Float> {
    return if (layoutDirection == LayoutDirection.Rtl) {
        (width - iconWidth).coerceAtLeast(0f) to 0f
    } else {
        iconWidth.coerceAtMost(width) to width
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.nativeTimelinePathEffect(
    item: NativeTimelineItemSpec,
    tokens: NativeTimelineTokens,
): PathEffect? {
    return if (item.lineType == NativeTimelineLineType.Dashed) {
        val half = tokens.dashedInterval.toPx() / 2f
        PathEffect.dashPathEffect(floatArrayOf(half, half))
    } else {
        null
    }
}
