package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeListTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeListEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
@Immutable
data class NativeListItem(
    val key: Any? = null,
    val onClick: (() -> Unit)? = null,
    val prefix: (@Composable RowScope.() -> Unit)? = null,
    val suffix: (@Composable RowScope.() -> Unit)? = null,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * @author ltty
 */
class NativeListScope internal constructor() {
    internal val items = mutableListOf<NativeListItem>()

    fun item(
        key: Any? = null,
        onClick: (() -> Unit)? = null,
        prefix: (@Composable RowScope.() -> Unit)? = null,
        suffix: (@Composable RowScope.() -> Unit)? = null,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        items += NativeListItem(
            key = key,
            onClick = onClick,
            prefix = prefix,
            suffix = suffix,
            content = content,
        )
    }
}

@Composable
fun NativeList(
    items: List<NativeListItem>,
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = false,
    clickable: Boolean = false,
    hoverable: Boolean = false,
    showDivider: Boolean = true,
    header: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    style: NativeListStyle = NativeListStyle(),
    interactions: NativeListInteractions = NativeListInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.list
    val rootScope = remember { NativeListPartScope(NativeListPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeListPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeListStyle() || interactions != NativeListInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativeListPartState(rootScope, size, bordered, clickable, hoverable)
    NativeListContainer(
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        tokens = tokens,
        size = size,
        bordered = bordered,
        hoverable = hoverable,
        hasDefaultContent = items.isNotEmpty(),
        header = header,
        footer = footer,
        style = style,
        dispatcher = dispatcher,
        hoveredParts = hoveredParts,
        hasCustomization = hasCustomization,
        rootState = rootState,
        customizationScope = customizationScope,
        touchSlop = touchSlop,
    ) {
        items.forEachIndexed { index, item ->
            NativeListItemView(
                item = item,
                index = index,
                isLastChild = index == items.lastIndex && footer == null,
                tokens = tokens,
                size = size,
                bordered = bordered,
                clickable = clickable,
                hoverable = hoverable,
                showDivider = showDivider,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
            )
        }
    }
}

@Composable
fun NativeList(
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = false,
    clickable: Boolean = false,
    hoverable: Boolean = false,
    showDivider: Boolean = true,
    header: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    style: NativeListStyle = NativeListStyle(),
    interactions: NativeListInteractions = NativeListInteractions(),
    content: NativeListScope.() -> Unit,
) {
    val scope = NativeListScope().apply(content)
    NativeList(
        items = scope.items,
        modifier = modifier,
        size = size,
        bordered = bordered,
        clickable = clickable,
        hoverable = hoverable,
        showDivider = showDivider,
        header = header,
        footer = footer,
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeListContainer(
    modifier: Modifier,
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
    hoverable: Boolean,
    hasDefaultContent: Boolean,
    header: (@Composable BoxScope.() -> Unit)?,
    footer: (@Composable BoxScope.() -> Unit)?,
    style: NativeListStyle,
    dispatcher: NativePartInteractionDispatcher<NativeListPartScope>,
    hoveredParts: MutableMap<NativeListPartScope, Boolean>,
    hasCustomization: Boolean,
    rootState: NativeListPartState,
    customizationScope: kotlinx.coroutines.CoroutineScope,
    touchSlop: Float,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    val rootScope = rootState.scope
    NativeComponentInspection(
        component = "NativeList",
        modifier = modifier,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "size" to nativeInspectionChoice(size),
            "bordered" to nativeInspectionBoolean(bordered),
            "hoverable" to nativeInspectionBoolean(hoverable),
        ),
    ) { inspectedModifier ->
        Column(
            modifier = inspectedModifier
                .fillMaxWidth()
                .background(tokens.color, shape)
                .then(if (bordered) Modifier.border(tokens.dividerWidth, tokens.borderColor, shape) else Modifier)
                .clip(shape)
                .then(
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
                ),
        ) {
            NativeListTextProvider(tokens) {
                if (header != null) {
                    NativeListHeaderFooter(
                        part = NativeListPart.Header,
                        tokens = tokens,
                        size = size,
                        bordered = bordered,
                        hoverable = hoverable,
                        padded = bordered || hoverable,
                        hasBottomDivider = hasDefaultContent || footer != null,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                        content = header,
                    )
                }
                content()
                if (footer != null) {
                    NativeListHeaderFooter(
                        part = NativeListPart.Footer,
                        tokens = tokens,
                        size = size,
                        bordered = bordered,
                        hoverable = hoverable,
                        padded = bordered || hoverable,
                        hasBottomDivider = false,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                        content = footer,
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeListHeaderFooter(
    part: NativeListPart,
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
    hoverable: Boolean,
    padded: Boolean,
    hasBottomDivider: Boolean,
    style: NativeListStyle,
    dispatcher: NativePartInteractionDispatcher<NativeListPartScope>,
    hoveredParts: MutableMap<NativeListPartScope, Boolean>,
    hasCustomization: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = remember(part) { NativeListPartScope(part) }
    val state = nativeListPartState(scope, size, bordered, clickable = false, hoverable = hoverable)
    Box(
        modifier = nativeListPartModifier(scope, state, style, dispatcher, hoveredParts, hasCustomization)
            .fillMaxWidth()
            .then(if (hasBottomDivider) Modifier.nativeListBottomBorder(tokens.dividerWidth, tokens.borderColor) else Modifier)
            .padding(nativeListHeaderFooterPadding(tokens, size, padded)),
        content = content,
    )
}

@Composable
private fun NativeListItemView(
    item: NativeListItem,
    index: Int,
    isLastChild: Boolean,
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
    clickable: Boolean,
    hoverable: Boolean,
    showDivider: Boolean,
    style: NativeListStyle,
    dispatcher: NativePartInteractionDispatcher<NativeListPartScope>,
    hoveredParts: MutableMap<NativeListPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val interactionSource = remember(item.key, index) { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val rowShape = RoundedCornerShape(if (hoverable) tokens.borderRadius else 0.dp)
    val backgroundColor by animateColorAsState(
        targetValue = if (hoverable && hovered) tokens.colorHover else tokens.color,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeListEasing),
        label = "nativeListItemBackground",
    )
    val dividerColor by animateColorAsState(
        targetValue = if (showDivider && !isLastChild && !(hoverable && hovered)) tokens.borderColor else Color.Transparent,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeListEasing),
        label = "nativeListItemDivider",
    )
    val hasClickAction = item.onClick != null
    val showClickablePointer = clickable || hasClickAction
    val itemScope = remember(item.key, index) { NativeListPartScope(NativeListPart.Item, item.key, index) }
    val itemState = nativeListPartState(
        scope = itemScope,
        size = size,
        bordered = bordered,
        clickable = showClickablePointer,
        hoverable = hoverable,
        hovered = hoveredParts[itemScope] == true || hovered,
        pressed = dispatcher.pressedPart == itemScope,
    )

    Box(
        modifier = nativeListPartModifier(itemScope, itemState, style, dispatcher, hoveredParts, hasCustomization)
            .fillMaxWidth()
            .background(backgroundColor, rowShape)
            .hoverable(interactionSource = interactionSource, enabled = hoverable || showClickablePointer)
            .pointerHoverIcon(nativeClickablePointerIcon(showClickablePointer))
            .then(
                if (hasClickAction) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) {
                        if (hasCustomization) dispatcher.performClick(itemScope, item.onClick) else item.onClick.invoke()
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(nativeListItemPadding(tokens, size, bordered || hoverable)),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.prefix != null) {
                val prefixScope = remember(item.key, index) { NativeListPartScope(NativeListPart.Prefix, item.key, index) }
                Row(
                    modifier = nativeListPartModifier(
                        prefixScope,
                        nativeListPartState(prefixScope, size, bordered, showClickablePointer, hoverable),
                        style,
                        dispatcher,
                        hoveredParts,
                        hasCustomization,
                    ).padding(end = tokens.prefixMarginEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    content = item.prefix,
                )
            }
            val mainScope = remember(item.key, index) { NativeListPartScope(NativeListPart.Main, item.key, index) }
            Column(
                modifier = nativeListPartModifier(
                    mainScope,
                    nativeListPartState(mainScope, size, bordered, showClickablePointer, hoverable),
                    style,
                    dispatcher,
                    hoveredParts,
                    hasCustomization,
                ).weight(1f),
                content = item.content,
            )
            if (item.suffix != null) {
                val suffixScope = remember(item.key, index) { NativeListPartScope(NativeListPart.Suffix, item.key, index) }
                Row(
                    modifier = nativeListPartModifier(
                        suffixScope,
                        nativeListPartState(suffixScope, size, bordered, showClickablePointer, hoverable),
                        style,
                        dispatcher,
                        hoveredParts,
                        hasCustomization,
                    ).padding(start = tokens.suffixMarginStart),
                    verticalAlignment = Alignment.CenterVertically,
                    content = item.suffix,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(tokens.dividerWidth)
                .background(dividerColor),
        )
    }
}

@Composable
private fun nativeListPartModifier(
    scope: NativeListPartScope,
    state: NativeListPartState,
    style: NativeListStyle,
    dispatcher: NativePartInteractionDispatcher<NativeListPartScope>,
    hoveredParts: MutableMap<NativeListPartScope, Boolean>,
    hasCustomization: Boolean,
): Modifier = (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
    component = "NativeList",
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
        "size" to nativeInspectionChoice(state.size),
        "bordered" to nativeInspectionBoolean(state.bordered),
        "clickable" to nativeInspectionBoolean(state.clickable),
    ),
)

@Composable
private fun NativeListTextProvider(
    tokens: NativeListTokens,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.textColor,
                    fontSize = tokens.fontSize,
                ),
            ),
            content = content,
        )
    }
}

private fun nativeListItemPadding(
    tokens: NativeListTokens,
    size: NativeSize,
    padded: Boolean,
): PaddingValues {
    val vertical = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> tokens.itemPaddingVertical
        NativeSize.Large -> 14.dp
    }
    return PaddingValues(
        horizontal = if (padded) tokens.itemPaddingHorizontal else 0.dp,
        vertical = vertical,
    )
}

private fun nativeListHeaderFooterPadding(
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
): PaddingValues {
    val vertical = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> tokens.headerFooterPaddingVertical
        NativeSize.Large -> 14.dp
    }
    return PaddingValues(
        horizontal = if (bordered) tokens.itemPaddingHorizontal else 0.dp,
        vertical = vertical,
    )
}

private fun Modifier.nativeListBottomBorder(width: androidx.compose.ui.unit.Dp, color: Color): Modifier {
    return drawWithContent {
        drawContent()
        val stroke = width.toPx()
        drawLine(
            color = color,
            start = Offset(0f, size.height - stroke / 2f),
            end = Offset(size.width, size.height - stroke / 2f),
            strokeWidth = stroke,
        )
    }
}
