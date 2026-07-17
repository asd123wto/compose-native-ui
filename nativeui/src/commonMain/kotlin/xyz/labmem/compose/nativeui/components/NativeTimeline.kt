package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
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
    style: NativeTimelineStyle = NativeTimelineStyle(),
    interactions: NativeTimelineInteractions = NativeTimelineInteractions(),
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
    val rootScope = remember { NativeTimelinePartScope(NativeTimelinePart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeTimelinePartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeTimelineStyle() || interactions != NativeTimelineInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativeTimelinePartState(
        scope = rootScope,
        type = NativeTimelineItemType.Default,
        horizontal = horizontal,
        placement = itemPlacement,
        last = items.isEmpty(),
    )
    NativeComponentInspection(
        component = "NativeTimeline",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "horizontal" to nativeInspectionBoolean(horizontal),
            "itemCount" to nativeInspectionNumber(items.size),
        ),
    ) { inspectedModifier ->
        val rootModifier = inspectedModifier.then(
            if (hasCustomization) {
                Modifier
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
            } else Modifier,
        )
        if (horizontal) Row(
            modifier = rootModifier.wrapContentWidth(align = Alignment.Start, unbounded = true),
            verticalAlignment = Alignment.Top,
        ) {
            items.forEachIndexed { index, item ->
                key(nativeTimelineCompositionKey(item.key, index)) {
                    NativeTimelineItemHorizontal(
                        item = item,
                        index = index,
                        isLast = index == items.lastIndex,
                        placement = itemPlacement,
                        tokens = tokens,
                        iconSize = resolvedIconSize,
                        titleFontSize = titleFontSize,
                        titleMarginTop = titleMarginTop,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    )
                }
            }
        } else Column(modifier = rootModifier) {
            items.forEachIndexed { index, item ->
                key(nativeTimelineCompositionKey(item.key, index)) {
                    NativeTimelineItemVertical(
                        item = item,
                        index = index,
                        isLast = index == items.lastIndex,
                        placement = itemPlacement,
                        tokens = tokens,
                        iconSize = resolvedIconSize,
                        titleFontSize = titleFontSize,
                        titleMarginTop = titleMarginTop,
                        titleLineHeight = titleLineHeight,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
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
    style: NativeTimelineStyle = NativeTimelineStyle(),
    interactions: NativeTimelineInteractions = NativeTimelineInteractions(),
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
        style = style,
        interactions = interactions,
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
    index: Int,
    isLast: Boolean,
    placement: NativeTimelineItemPlacement,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
    titleLineHeight: Dp,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val itemScope = remember(item.key, index) { NativeTimelinePartScope(NativeTimelinePart.Item, item.key, index) }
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
        modifier = nativeTimelinePartModifier(
            scope = itemScope,
            item = item,
            horizontal = false,
            placement = placement,
            last = isLast,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
            .fillMaxWidth()
            .defaultMinSize(minHeight = iconSize + tokens.itemMarginBottom),
    ) {
        if (!isLast) {
            val lineScope = remember(item.key, index) {
                NativeTimelinePartScope(NativeTimelinePart.Line, item.key, index)
            }
            Box(
                modifier = nativeTimelinePartModifier(
                    lineScope, item, false, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
                )
                    .align(
                        when (placement) {
                            NativeTimelineItemPlacement.Left -> AbsoluteAlignment.TopLeft
                            NativeTimelineItemPlacement.Right -> AbsoluteAlignment.TopRight
                        },
                    )
                    .padding(top = iconTop + iconSize)
                    .width(iconSize)
                    .fillMaxHeight()
                    .drawBehind {
                        val centerX = size.width / 2f
                        drawLine(
                            color = tokens.lineColor,
                            start = Offset(centerX, 0f),
                            end = Offset(centerX, size.height),
                            strokeWidth = tokens.lineWidth.toPx(),
                            cap = StrokeCap.Butt,
                            pathEffect = nativeTimelinePathEffect(item, tokens),
                        )
                    },
            )
        }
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
            scopeKey = item.key,
            index = index,
            isLast = isLast,
            horizontal = false,
            placement = placement,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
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
            scopeKey = item.key,
            index = index,
            isLast = isLast,
            horizontal = false,
            placement = placement,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
    }
}

@Composable
private fun NativeTimelineItemHorizontal(
    item: NativeTimelineItemSpec,
    index: Int,
    isLast: Boolean,
    placement: NativeTimelineItemPlacement,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    NativeTimelineHorizontalLayout(
        item = item,
        index = index,
        isLast = isLast,
        placement = placement,
        tokens = tokens,
        iconSize = iconSize,
        titleFontSize = titleFontSize,
        titleMarginTop = titleMarginTop,
        style = style,
        dispatcher = dispatcher,
        hoveredParts = hoveredParts,
        hasCustomization = hasCustomization,
    )
}

@Composable
private fun NativeTimelineHorizontalLayout(
    item: NativeTimelineItemSpec,
    index: Int,
    isLast: Boolean,
    placement: NativeTimelineItemPlacement,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    titleFontSize: TextUnit,
    titleMarginTop: Dp,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val itemScope = remember(item.key, index) { NativeTimelinePartScope(NativeTimelinePart.Item, item.key, index) }
    SubcomposeLayout(
        modifier = nativeTimelinePartModifier(
            itemScope,
            item,
            horizontal = true,
            placement = placement,
            last = isLast,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        ),
    ) { constraints ->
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
                scopeKey = item.key,
                index = index,
                isLast = isLast,
                horizontal = true,
                placement = placement,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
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
                scopeKey = item.key,
                index = index,
                placement = placement,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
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
    scopeKey: Any?,
    index: Int,
    isLast: Boolean,
    horizontal: Boolean,
    placement: NativeTimelineItemPlacement,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val iconPaddingTop = iconTop.coerceAtLeast(0.dp)
    val iconOffsetY = iconTop.coerceAtMost(0.dp)
    val axisScope = remember(scopeKey, index) { NativeTimelinePartScope(NativeTimelinePart.Axis, scopeKey, index) }
    Box(
        modifier = nativeTimelinePartModifier(
            axisScope, item, horizontal, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
        ).then(modifier).height(iconSize + tokens.itemMarginBottom),
    ) {
        NativeTimelineMarker(
            item = item,
            tokens = tokens,
            iconSize = iconSize,
            modifier = Modifier
                .padding(top = iconPaddingTop)
                .offset(y = iconOffsetY)
                .align(AbsoluteAlignment.TopLeft),
            scopeKey = scopeKey,
            index = index,
            isLast = isLast,
            horizontal = horizontal,
            placement = placement,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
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
    scopeKey: Any?,
    index: Int,
    placement: NativeTimelineItemPlacement,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val axisScope = remember(scopeKey, index) { NativeTimelinePartScope(NativeTimelinePart.Axis, scopeKey, index) }
    Box(
        modifier = nativeTimelinePartModifier(
            axisScope, item, true, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
        ).then(modifier)
            .height(iconSize + tokens.horizontalContentGap),
    ) {
        if (!isLast) {
            val lineScope = remember(scopeKey, index) {
                NativeTimelinePartScope(NativeTimelinePart.Line, scopeKey, index)
            }
            Box(
                modifier = nativeTimelinePartModifier(
                    lineScope, item, true, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
                )
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(start = iconSize)
                    .height(iconSize)
                    .drawBehind {
                        val centerY = size.height / 2f
                        drawLine(
                            color = tokens.lineColor,
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = tokens.lineWidth.toPx(),
                            cap = StrokeCap.Butt,
                            pathEffect = nativeTimelinePathEffect(item, tokens),
                        )
                    },
            )
        }
        NativeTimelineMarker(
            item = item,
            tokens = tokens,
            iconSize = iconSize,
            modifier = Modifier.align(Alignment.TopStart),
            scopeKey = scopeKey,
            index = index,
            isLast = isLast,
            horizontal = true,
            placement = placement,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
    }
}

@Composable
private fun NativeTimelineMarker(
    item: NativeTimelineItemSpec,
    tokens: NativeTimelineTokens,
    iconSize: Dp,
    modifier: Modifier,
    scopeKey: Any?,
    index: Int,
    isLast: Boolean,
    horizontal: Boolean,
    placement: NativeTimelineItemPlacement,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val tone = timelineTone(tokens, item.type)
    val markerScope = remember(scopeKey, index) { NativeTimelinePartScope(NativeTimelinePart.Marker, scopeKey, index) }
    val markerModifier = nativeTimelinePartModifier(
        markerScope, item, horizontal, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
    ).then(modifier)
    if (item.icon != null) {
        CompositionLocalProvider(LocalContentColor provides (item.color ?: tone.iconColor)) {
            Box(
                modifier = markerModifier.size(iconSize),
                contentAlignment = Alignment.Center,
            ) {
                item.icon.invoke()
            }
        }
    } else {
        Box(
            modifier = markerModifier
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
    scopeKey: Any?,
    index: Int,
    isLast: Boolean,
    horizontal: Boolean,
    placement: NativeTimelineItemPlacement,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    Column(
        modifier = modifier.padding(bottom = if (includeBottomMargin) tokens.itemMarginBottom else 0.dp),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.Top,
    ) {
        val titleContent = item.header
        if (titleContent != null || item.title != null) {
            val titleScope = remember(scopeKey, index) { NativeTimelinePartScope(NativeTimelinePart.Title, scopeKey, index) }
            val titlePaddingTop = titleMarginTop.coerceAtLeast(0.dp)
            val titleOffsetY = titleMarginTop.coerceAtMost(0.dp)
            NativeTimelineTextProvider(
                color = tokens.titleTextColor,
                fontSize = titleFontSize,
                fontWeight = tokens.titleFontWeight,
                modifier = nativeTimelinePartModifier(
                    titleScope, item, horizontal, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
                )
                    .padding(top = titlePaddingTop, bottom = tokens.titleMarginBottom)
                    .offset(y = titleOffsetY),
                content = titleContent ?: { Text(item.title.orEmpty()) },
            )
        }
        val mainScope = remember(scopeKey, index) { NativeTimelinePartScope(NativeTimelinePart.Content, scopeKey, index) }
        NativeTimelineTextProvider(
            color = tokens.contentTextColor,
            fontSize = tokens.contentFontSize,
            fontWeight = 400,
            modifier = nativeTimelinePartModifier(
                mainScope, item, horizontal, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
            ),
        ) {
            item.defaultContent?.invoke() ?: Text(item.content.orEmpty())
        }
        Spacer(modifier = Modifier.height(tokens.metaMarginTop))
        val metaScope = remember(scopeKey, index) { NativeTimelinePartScope(NativeTimelinePart.Meta, scopeKey, index) }
        NativeTimelineTextProvider(
            color = tokens.metaTextColor,
            fontSize = 12.sp,
            fontWeight = 400,
            modifier = nativeTimelinePartModifier(
                metaScope, item, horizontal, placement, isLast, style, dispatcher, hoveredParts, hasCustomization,
            ),
        ) {
            item.footer?.invoke() ?: Text(item.time?.toString().orEmpty())
        }
    }
}

@Composable
private fun nativeTimelinePartModifier(
    scope: NativeTimelinePartScope,
    item: NativeTimelineItemSpec,
    horizontal: Boolean,
    placement: NativeTimelineItemPlacement,
    last: Boolean,
    style: NativeTimelineStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTimelinePartScope>,
    hoveredParts: MutableMap<NativeTimelinePartScope, Boolean>,
    hasCustomization: Boolean,
): Modifier {
    val state = nativeTimelinePartState(
        scope = scope,
        type = item.type,
        horizontal = horizontal,
        placement = placement,
        last = last,
        hovered = hoveredParts[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeTimeline",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[scope] == true,
        onHoverChange = { hoveredParts[scope] = it },
        enabled = hasCustomization,
        stableKey = scope.key ?: scope.index,
        properties = nativeInspectionProperties(
            "index" to scope.index?.let(::nativeInspectionNumber),
            "type" to nativeInspectionChoice(item.type),
            "horizontal" to nativeInspectionBoolean(horizontal),
            "last" to nativeInspectionBoolean(last),
        ),
    )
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
