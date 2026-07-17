package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeCollapseTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeCollapseEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private val LocalNativeCollapseDepth = compositionLocalOf { 0 }

/**
 * @author ltty
 */
enum class NativeCollapseArrowPlacement {
    Left,
    Right,
}

/**
 * @author ltty
 */
enum class NativeCollapseDisplayDirective {
    If,
    Show,
}

/**
 * @author ltty
 */
enum class NativeCollapseTriggerArea {
    Main,
    Extra,
    Arrow,
}

/**
 * @author ltty
 */
data class NativeCollapseHeaderClickInfo(
    val name: Any,
    val expanded: Boolean,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCollapseItem(
    val name: Any,
    val title: String? = null,
    val disabled: Boolean = false,
    val displayDirective: NativeCollapseDisplayDirective? = null,
    val header: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    val headerExtra: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    val arrow: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    val content: @Composable NativeCollapseItemScope.() -> Unit,
)

/**
 * @author ltty
 */
@Stable
class NativeCollapseItemScope internal constructor(
    val name: Any,
    val expanded: Boolean,
    val disabled: Boolean,
) {
    val collapsed: Boolean
        get() = !expanded
}

@Composable
fun NativeCollapse(
    items: List<NativeCollapseItem>,
    modifier: Modifier = Modifier,
    expandedNames: List<Any>? = null,
    defaultExpandedNames: List<Any> = emptyList(),
    accordion: Boolean = false,
    arrowPlacement: NativeCollapseArrowPlacement = NativeCollapseArrowPlacement.Left,
    displayDirective: NativeCollapseDisplayDirective = NativeCollapseDisplayDirective.If,
    triggerAreas: Set<NativeCollapseTriggerArea> = setOf(
        NativeCollapseTriggerArea.Main,
        NativeCollapseTriggerArea.Extra,
        NativeCollapseTriggerArea.Arrow,
    ),
    arrow: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    header: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    headerExtra: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    onItemHeaderClick: ((NativeCollapseHeaderClickInfo) -> Unit)? = null,
    onUpdateExpandedNames: ((List<Any>) -> Unit)? = null,
    style: NativeCollapseStyle = NativeCollapseStyle(),
    interactions: NativeCollapseInteractions = NativeCollapseInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.collapse
    val depth = LocalNativeCollapseDepth.current
    var innerExpandedNames by remember(defaultExpandedNames) {
        mutableStateOf(defaultExpandedNames)
    }
    val resolvedExpandedNames = expandedNames ?: innerExpandedNames
    val rootScope = remember { NativeCollapsePartScope(NativeCollapsePart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeCollapsePartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeCollapseStyle() || interactions != NativeCollapseInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { scope ->
            scope.part == NativeCollapsePart.Root || items.firstOrNull { it.name == scope.name }?.disabled != true
        }
    }

    fun updateExpandedNames(next: List<Any>) {
        if (expandedNames == null) {
            innerExpandedNames = next
        }
        onUpdateExpandedNames?.invoke(next)
    }

    fun toggleItem(name: Any, disabled: Boolean) {
        if (disabled) return
        val expanded = name in resolvedExpandedNames
        val nextExpanded = !expanded
        val next = when {
            accordion && nextExpanded -> listOf(name)
            accordion -> emptyList()
            nextExpanded -> resolvedExpandedNames + name
            else -> resolvedExpandedNames.filterNot { it == name }
        }
        updateExpandedNames(next)
        onItemHeaderClick?.invoke(
            NativeCollapseHeaderClickInfo(
                name = name,
                expanded = nextExpanded,
            ),
        )
    }

    val rootState = nativeCollapsePartState(
        scope = rootScope,
        accordion = accordion,
        disabled = false,
        expanded = resolvedExpandedNames.isNotEmpty(),
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )
    NativeComponentInspection(
        component = "NativeCollapse",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "accordion" to nativeInspectionBoolean(accordion),
        ),
    ) { inspectedModifier ->
    CompositionLocalProvider(LocalNativeCollapseDepth provides depth + 1) {
        Column(
            modifier = inspectedModifier
                .fillMaxWidth()
                .then(if (depth == 0) Modifier else Modifier.padding(start = tokens.nestedIndent))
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
                                dispatcher.performPointerClickUnless(
                                    setOf(
                                        NativeCollapsePart.Header,
                                        NativeCollapsePart.Arrow,
                                        NativeCollapsePart.HeaderExtra,
                                    ).map { NativeCollapsePartScope(it, null) }.toSet(),
                                )
                            }
                    } else {
                        Modifier
                    },
                ),
        ) {
            items.forEachIndexed { index, item ->
                NativeCollapseItemView(
                    item = item,
                    index = index,
                    expanded = item.name in resolvedExpandedNames,
                    arrowPlacement = arrowPlacement,
                    displayDirective = item.displayDirective ?: displayDirective,
                    triggerAreas = triggerAreas,
                    tokens = tokens,
                    globalArrow = arrow,
                    globalHeader = header,
                    globalHeaderExtra = headerExtra,
                    onToggle = { toggleItem(item.name, item.disabled) },
                    accordion = accordion,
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
fun NativeCollapse(
    modifier: Modifier = Modifier,
    expandedNames: List<Any>? = null,
    defaultExpandedNames: List<Any> = emptyList(),
    accordion: Boolean = false,
    arrowPlacement: NativeCollapseArrowPlacement = NativeCollapseArrowPlacement.Left,
    displayDirective: NativeCollapseDisplayDirective = NativeCollapseDisplayDirective.If,
    triggerAreas: Set<NativeCollapseTriggerArea> = setOf(
        NativeCollapseTriggerArea.Main,
        NativeCollapseTriggerArea.Extra,
        NativeCollapseTriggerArea.Arrow,
    ),
    arrow: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    header: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    headerExtra: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
    onItemHeaderClick: ((NativeCollapseHeaderClickInfo) -> Unit)? = null,
    onUpdateExpandedNames: ((List<Any>) -> Unit)? = null,
    style: NativeCollapseStyle = NativeCollapseStyle(),
    interactions: NativeCollapseInteractions = NativeCollapseInteractions(),
    content: NativeCollapseScope.() -> Unit,
) {
    val scope = NativeCollapseScope().apply(content)
    NativeCollapse(
        items = scope.items,
        modifier = modifier,
        expandedNames = expandedNames,
        defaultExpandedNames = defaultExpandedNames,
        accordion = accordion,
        arrowPlacement = arrowPlacement,
        displayDirective = displayDirective,
        triggerAreas = triggerAreas,
        arrow = arrow,
        header = header,
        headerExtra = headerExtra,
        onItemHeaderClick = onItemHeaderClick,
        onUpdateExpandedNames = onUpdateExpandedNames,
        style = style,
        interactions = interactions,
    )
}

/**
 * @author ltty
 */
class NativeCollapseScope {
    internal val items = mutableListOf<NativeCollapseItem>()

    fun item(
        name: Any,
        title: String? = null,
        disabled: Boolean = false,
        displayDirective: NativeCollapseDisplayDirective? = null,
        header: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
        headerExtra: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
        arrow: (@Composable NativeCollapseItemScope.() -> Unit)? = null,
        content: @Composable NativeCollapseItemScope.() -> Unit,
    ) {
        items += NativeCollapseItem(
            name = name,
            title = title,
            disabled = disabled,
            displayDirective = displayDirective,
            header = header,
            headerExtra = headerExtra,
            arrow = arrow,
            content = content,
        )
    }
}

@Composable
private fun NativeCollapseItemView(
    item: NativeCollapseItem,
    index: Int,
    expanded: Boolean,
    arrowPlacement: NativeCollapseArrowPlacement,
    displayDirective: NativeCollapseDisplayDirective,
    triggerAreas: Set<NativeCollapseTriggerArea>,
    tokens: NativeCollapseTokens,
    globalArrow: (@Composable NativeCollapseItemScope.() -> Unit)?,
    globalHeader: (@Composable NativeCollapseItemScope.() -> Unit)?,
    globalHeaderExtra: (@Composable NativeCollapseItemScope.() -> Unit)?,
    onToggle: () -> Unit,
    accordion: Boolean,
    style: NativeCollapseStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCollapsePartScope>,
    hoveredParts: MutableMap<NativeCollapsePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val scope = remember(item.name, expanded, item.disabled) {
        NativeCollapseItemScope(
            name = item.name,
            expanded = expanded,
            disabled = item.disabled,
        )
    }
    val titleColor by animateColorAsState(
        targetValue = if (item.disabled) tokens.titleTextColorDisabled else tokens.titleTextColor,
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeCollapseEasing),
        label = "nativeCollapseTitleColor",
    )
    val arrowColor by animateColorAsState(
        targetValue = if (item.disabled) tokens.arrowColorDisabled else tokens.arrowColor,
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeCollapseEasing),
        label = "nativeCollapseArrowColor",
    )

    val itemScope = remember(item.name) { NativeCollapsePartScope(NativeCollapsePart.Item, item.name) }
    Column(
        modifier = nativeCollapsePartModifier(
            scope = itemScope,
            style = style,
            dispatcher = dispatcher,
            hovered = hoveredParts,
            accordion = accordion,
            disabled = item.disabled,
            expanded = expanded,
            enabled = hasCustomization,
        )
            .fillMaxWidth()
            .then(if (index == 0) Modifier else Modifier.padding(top = tokens.itemMarginTop)),
    ) {
        if (index > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                    drawLine(
                        color = tokens.dividerColor,
                        start = androidx.compose.ui.geometry.Offset(0f, 0.5f),
                        end = androidx.compose.ui.geometry.Offset(size.width, 0.5f),
                        strokeWidth = 1f,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (index == 0) 0.dp else tokens.titlePaddingTop),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NativeCollapseHeaderMain(
                item = item,
                scope = scope,
                expanded = expanded,
                disabled = item.disabled,
                arrowPlacement = arrowPlacement,
                triggerAreas = triggerAreas,
                tokens = tokens,
                titleColor = titleColor,
                arrowColor = arrowColor,
                globalArrow = globalArrow,
                globalHeader = globalHeader,
                onToggle = onToggle,
                modifier = Modifier.weight(1f),
                accordion = accordion,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
            )
            val extra = item.headerExtra ?: globalHeaderExtra
            if (extra != null) {
                NativeCollapseClickableArea(
                    enabled = !item.disabled && NativeCollapseTriggerArea.Extra in triggerAreas,
                    onClick = {
                        dispatcher.performClick(NativeCollapsePartScope(NativeCollapsePart.HeaderExtra, item.name), onToggle)
                    },
                    modifier = nativeCollapsePartModifier(
                        scope = NativeCollapsePartScope(NativeCollapsePart.HeaderExtra, item.name),
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        accordion = accordion,
                        disabled = item.disabled,
                        expanded = expanded,
                        enabled = hasCustomization,
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CompositionLocalProvider(LocalContentColor provides titleColor) {
                            extra(scope)
                        }
                    }
                }
            }
        }

        NativeCollapseTransition(
            show = expanded,
            keepMounted = displayDirective == NativeCollapseDisplayDirective.Show,
            durationMillis = 150,
        ) {
            Column(
                modifier = nativeCollapsePartModifier(
                    scope = NativeCollapsePartScope(NativeCollapsePart.Content, item.name),
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    accordion = accordion,
                    disabled = item.disabled,
                    expanded = expanded,
                    enabled = hasCustomization,
                )
                    .fillMaxWidth()
                    .padding(top = tokens.contentPaddingTop),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
                    ProvideTextStyle(LocalTextStyle.current.copy(fontSize = tokens.fontSize)) {
                        item.content(scope)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.NativeCollapseHeaderMain(
    item: NativeCollapseItem,
    scope: NativeCollapseItemScope,
    expanded: Boolean,
    disabled: Boolean,
    arrowPlacement: NativeCollapseArrowPlacement,
    triggerAreas: Set<NativeCollapseTriggerArea>,
    tokens: NativeCollapseTokens,
    titleColor: Color,
    arrowColor: Color,
    globalArrow: (@Composable NativeCollapseItemScope.() -> Unit)?,
    globalHeader: (@Composable NativeCollapseItemScope.() -> Unit)?,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    accordion: Boolean,
    style: NativeCollapseStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCollapsePartScope>,
    hoveredParts: MutableMap<NativeCollapsePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val headerContent: @Composable () -> Unit = {
        val header = item.header ?: globalHeader
        if (header != null) {
            CompositionLocalProvider(LocalContentColor provides titleColor) {
                ProvideTextStyle(
                    LocalTextStyle.current.copy(
                        fontSize = tokens.titleFontSize,
                        fontWeight = FontWeight(tokens.titleFontWeight),
                    ),
                ) {
                    header(scope)
                }
            }
        } else {
            Text(
                text = item.title.orEmpty(),
                color = titleColor,
                fontSize = tokens.titleFontSize,
                fontWeight = FontWeight(tokens.titleFontWeight),
            )
        }
    }
    val arrowContent: @Composable () -> Unit = {
        val rotation by animateFloatAsState(
            targetValue = if (expanded) 90f else 0f,
            animationSpec = tween(150, easing = NativeCollapseEasing),
            label = "nativeCollapseArrowRotation",
        )
        NativeCollapseClickableArea(
            enabled = !disabled && NativeCollapseTriggerArea.Arrow in triggerAreas,
            onClick = {
                dispatcher.performClick(NativeCollapsePartScope(NativeCollapsePart.Arrow, item.name), onToggle)
            },
            modifier = nativeCollapsePartModifier(
                scope = NativeCollapsePartScope(NativeCollapsePart.Arrow, item.name),
                style = style,
                dispatcher = dispatcher,
                hovered = hoveredParts,
                accordion = accordion,
                disabled = disabled,
                expanded = expanded,
                enabled = hasCustomization,
            ),
        ) {
            Box(
                modifier = Modifier
                    .size(tokens.arrowSize)
                    .graphicsLayer(rotationZ = rotation),
                contentAlignment = Alignment.Center,
            ) {
                val arrow = item.arrow ?: globalArrow
                if (arrow != null) {
                    CompositionLocalProvider(LocalContentColor provides arrowColor) {
                        arrow(scope)
                    }
                } else {
                    NativeCollapseDefaultArrow(
                        color = arrowColor,
                        arrowSize = tokens.arrowSize,
                    )
                }
            }
        }
    }

    NativeCollapseClickableArea(
        enabled = !disabled && NativeCollapseTriggerArea.Main in triggerAreas,
        onClick = {
            dispatcher.performClick(NativeCollapsePartScope(NativeCollapsePart.Header, item.name), onToggle)
        },
        modifier = modifier.then(nativeCollapsePartModifier(
            scope = NativeCollapsePartScope(NativeCollapsePart.Header, item.name),
            style = style,
            dispatcher = dispatcher,
            hovered = hoveredParts,
            accordion = accordion,
            disabled = disabled,
            expanded = expanded,
            enabled = hasCustomization,
        )),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(tokens.arrowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (arrowPlacement == NativeCollapseArrowPlacement.Right) {
                headerContent()
                arrowContent()
            } else {
                arrowContent()
                headerContent()
            }
        }
    }
}

@Composable
private fun nativeCollapsePartModifier(
    scope: NativeCollapsePartScope,
    style: NativeCollapseStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCollapsePartScope>,
    hovered: MutableMap<NativeCollapsePartScope, Boolean>,
    accordion: Boolean,
    disabled: Boolean,
    expanded: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeCollapsePartState(
        scope = scope,
        accordion = accordion,
        disabled = disabled,
        expanded = expanded,
        hovered = hovered[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeCollapse",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[scope] == true,
        onHoverChange = { hovered[scope] = it },
        enabled = enabled,
        stableKey = scope.name,
        properties = nativeInspectionProperties(
            "accordion" to nativeInspectionBoolean(accordion),
        ),
    )
}

@Composable
private fun NativeCollapseClickableArea(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pointerHoverIcon(nativeClickablePointerIcon(enabled))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
            ) { onClick() },
        contentAlignment = Alignment.CenterStart,
    ) {
        content()
    }
}

@Composable
private fun NativeCollapseDefaultArrow(
    color: Color,
    arrowSize: Dp,
) {
    Canvas(
        modifier = Modifier
            .size(arrowSize),
    ) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.36f, size.height * 0.26f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.5f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.5f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.36f, size.height * 0.74f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
    }
}
