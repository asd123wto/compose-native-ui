package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.nativeThemeColorAnimationSpec

private val NativeMenuEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private const val NativeMenuSubmenuTransitionMillis = 300
private const val NativeMenuDropdownOptionTextSize = 14
private val NativeMenuDropdownOptionIconSize = 18.dp

/**
 * @author ltty
 */
sealed interface NativeMenuNode {
    val key: Any
    val show: Boolean
}

/**
 * @author ltty
 */
data class NativeMenuOption(
    override val key: Any,
    val label: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val extra: (@Composable () -> Unit)? = null,
    override val show: Boolean = true,
    val children: List<NativeMenuNode> = emptyList(),
) : NativeMenuNode

/**
 * @author ltty
 */
data class NativeMenuGroupOption(
    override val key: Any,
    val label: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val extra: (@Composable () -> Unit)? = null,
    override val show: Boolean = true,
    val children: List<NativeMenuOption>,
) : NativeMenuNode

/**
 * @author ltty
 */
data class NativeMenuDividerOption(
    override val key: Any,
    override val show: Boolean = true,
) : NativeMenuNode

/**
 * @author ltty
 */
enum class NativeMenuMode {
    Vertical,
    Horizontal,
}

/**
 * @author ltty
 */
enum class NativeMenuWatchProp {
    DefaultValue,
    DefaultExpandedKeys,
}

/**
 * @author ltty
 */
@Stable
class NativeMenuController {
    internal var showOptionAction: ((Any?) -> Unit)? = null
    internal var deriveResponsiveAction: (() -> Unit)? = null

    fun showOption(key: Any? = null) = showOptionAction?.invoke(key)
    fun deriveResponsiveState() = deriveResponsiveAction?.invoke()
}

@Composable
fun rememberNativeMenuController(): NativeMenuController = remember { NativeMenuController() }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeMenu(
    options: List<NativeMenuNode>,
    modifier: Modifier = Modifier,
    mode: NativeMenuMode = NativeMenuMode.Vertical,
    value: Any? = null,
    defaultValue: Any? = null,
    expandedKeys: List<Any>? = null,
    defaultExpandedKeys: List<Any> = emptyList(),
    defaultExpandAll: Boolean = false,
    disabled: Boolean = false,
    show: Boolean = true,
    collapsed: Boolean? = null,
    collapsedWidth: Dp = 48.dp,
    iconSize: Dp = 20.dp,
    collapsedIconSize: Dp = 24.dp,
    accordion: Boolean = false,
    inverted: Boolean? = null,
    responsive: Boolean = false,
    indent: Dp = 32.dp,
    rootIndent: Dp? = null,
    dropdownPlacement: NativeDropdownPlacement = NativeDropdownPlacement.Bottom,
    dropdownSize: NativeDropdownSize = NativeDropdownSize.Large,
    verticalScrollState: ScrollState? = null,
    onVerticalOptionPositioned: ((key: Any, top: Int, bottom: Int) -> Unit)? = null,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)? = null,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)? = null,
    renderExtra: (@Composable (NativeMenuNode) -> Unit)? = null,
    expandIcon: (@Composable (NativeMenuOption, Boolean) -> Unit)? = null,
    controller: NativeMenuController? = null,
    onUpdateValue: ((key: Any, item: NativeMenuOption) -> Unit)? = null,
    onSelect: ((key: Any, item: NativeMenuOption) -> Unit)? = null,
    onUpdateExpandedKeys: ((List<Any>) -> Unit)? = null,
    watchProps: Set<NativeMenuWatchProp> = emptySet(),
) {
    if (!show) return

    val optionMap = remember(options) { collectMenuOptions(options).associateBy { it.key } }
    val parentMap = remember(options) { buildMenuParentMap(options) }
    val descendantsMap = remember(options) { buildMenuDescendantsMap(options) }
    val topLevelExpandableKeys = remember(options) {
        options.mapNotNull { node ->
            (node as? NativeMenuOption)
                ?.takeIf { option -> option.children.any { it.show } }
                ?.key
        }.toSet()
    }
    fun defaultExpandedState(selectedKey: Any?): List<Any> {
        val expandAllDefault = if (defaultExpandAll) collectExpandableKeys(options) else emptyList()
        val defaultKeys = when {
            expandAllDefault.isNotEmpty() -> expandAllDefault
            defaultExpandedKeys.isNotEmpty() -> defaultExpandedKeys
            else -> buildMenuAncestorKeys(parentMap, selectedKey)
        }
        return defaultKeys.distinct()
    }

    var innerValue by remember { mutableStateOf(defaultValue) }
    var innerExpanded by remember { mutableStateOf(defaultExpandedState(value ?: defaultValue)) }
    var responsiveMeasureRevision by remember { mutableStateOf(0) }

    val mergedValue = value ?: innerValue
    val mergedExpanded = (expandedKeys ?: innerExpanded).distinct()
    val resolvedInverted = inverted ?: NativeThemeDefaults.componentDefaults.menu?.inverted ?: false
    val resolvedCollapsed = collapsed ?: LocalNativeLayoutSiderCollapsed.current ?: false
    val resolvedRootIndent = rootIndent ?: indent

    fun currentExpandedKeys(): List<Any> {
        return (expandedKeys ?: innerExpanded).distinct()
    }

    fun setExpanded(next: List<Any>) {
        val normalized = next.distinct()
        if (expandedKeys == null) innerExpanded = normalized
        onUpdateExpandedKeys?.invoke(normalized)
    }

    fun setValue(nextKey: Any, item: NativeMenuOption) {
        if (value == null) innerValue = nextKey
        onUpdateValue?.invoke(nextKey, item)
        onSelect?.invoke(nextKey, item)
    }

    fun collapseBranch(targetKey: Any, expandedSet: MutableSet<Any>) {
        expandedSet.remove(targetKey)
    }

    fun toggleExpand(targetKey: Any) {
        val expandedSet = currentExpandedKeys().toMutableSet()
        if (targetKey in expandedSet) {
            collapseBranch(targetKey, expandedSet)
            setExpanded(expandedSet.toList())
            return
        }
        if (accordion && targetKey in topLevelExpandableKeys) {
            topLevelExpandableKeys.forEach { sibling ->
                if (sibling != targetKey) {
                    collapseBranch(sibling, expandedSet)
                }
            }
        }
        expandedSet.add(targetKey)
        setExpanded(expandedSet.toList())
    }

    fun showOptionInternal(key: Any?): Any? {
        val target = key ?: mergedValue ?: return null
        val expandedSet = currentExpandedKeys().toMutableSet()
        val ancestors = mutableListOf<Any>()
        var cursor = parentMap[target]
        while (cursor != null) {
            ancestors += cursor
            cursor = parentMap[cursor]
        }
        if (accordion) {
            val topLevelAncestor = ancestors.lastOrNull { it in topLevelExpandableKeys }
            if (topLevelAncestor != null) {
                topLevelExpandableKeys.forEach { sibling ->
                    if (sibling != topLevelAncestor) {
                        collapseBranch(sibling, expandedSet)
                    }
                }
            }
            expandedSet.addAll(ancestors)
            setExpanded(expandedSet.toList())
        } else if (ancestors.isNotEmpty()) {
            setExpanded((expandedSet + ancestors).toList())
        }
        return target
    }

    LaunchedEffect(defaultValue, watchProps) {
        if (NativeMenuWatchProp.DefaultValue in watchProps) {
            innerValue = defaultValue
        }
    }

    LaunchedEffect(defaultExpandedKeys, defaultExpandAll, options, mergedValue, watchProps) {
        if (NativeMenuWatchProp.DefaultExpandedKeys in watchProps && expandedKeys == null) {
            innerExpanded = defaultExpandedState(mergedValue)
        }
    }

    DisposableEffect(controller) {
        onDispose {
            controller?.showOptionAction = null
            controller?.deriveResponsiveAction = null
        }
    }

    val containerModifier = modifier

    if (mode == NativeMenuMode.Horizontal) {
        SideEffect {
            controller?.showOptionAction = { key -> showOptionInternal(key) }
            controller?.deriveResponsiveAction = { responsiveMeasureRevision += 1 }
        }

        NativeHorizontalMenu(
            options = options,
            modifier = containerModifier,
            selectedKey = mergedValue,
            descendantsMap = descendantsMap,
            optionMap = optionMap,
            disabled = disabled,
            responsive = responsive,
            responsiveMeasureRevision = responsiveMeasureRevision,
            dropdownPlacement = dropdownPlacement,
            dropdownSize = dropdownSize,
            inverted = resolvedInverted,
            iconSize = iconSize,
            renderLabel = renderLabel,
            renderIcon = renderIcon,
            renderExtra = renderExtra,
            onSelect = { key, item -> setValue(key, item) },
        )
    } else {
        val internalScrollState = rememberScrollState()
        val scrollState = verticalScrollState ?: internalScrollState
        var menuHovered by remember { mutableStateOf(false) }
        var menuContentCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
        BoxWithConstraints(
            modifier = containerModifier
                .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            val menuCanScroll = constraints.hasBoundedHeight
            val menuContentModifier = Modifier
                .fillMaxWidth()
                .then(if (menuCanScroll) Modifier.verticalScroll(scrollState) else Modifier)
                .padding(end = if (menuCanScroll) 8.dp else 0.dp, bottom = 6.dp)

            SideEffect {
                controller?.showOptionAction = { key -> showOptionInternal(key) }
                controller?.deriveResponsiveAction = { responsiveMeasureRevision += 1 }
            }

            Column(
                modifier = menuContentModifier
                    .onGloballyPositioned { menuContentCoordinates = it },
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                options.forEach { node ->
                    NativeVerticalMenuNode(
                        node = node,
                        parentPaddingStart = null,
                        insideGroup = false,
                        selectedKey = mergedValue,
                        expandedKeys = mergedExpanded.toSet(),
                        descendantsMap = descendantsMap,
                        disabled = disabled,
                        collapsed = resolvedCollapsed,
                        collapsedWidth = collapsedWidth,
                        iconSize = iconSize,
                        collapsedIconSize = collapsedIconSize,
                        inverted = resolvedInverted,
                        indent = indent,
                        rootIndent = resolvedRootIndent,
                        dropdownSize = dropdownSize,
                        renderLabel = renderLabel,
                        renderIcon = renderIcon,
                        renderExtra = renderExtra,
                        expandIcon = expandIcon,
                        optionMap = optionMap,
                        menuContentCoordinates = menuContentCoordinates,
                        onOptionPositioned = onVerticalOptionPositioned,
                        onToggleExpand = ::toggleExpand,
                        onSelect = { key, item -> setValue(key, item) },
                    )
                }
            }

            if (menuCanScroll) {
                NativeScrollStateVerticalScrollbar(
                    state = scrollState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 6.dp),
                    visible = menuHovered,
                    inverted = resolvedInverted,
                )
            }
        }
    }
}

@Composable
private fun NativeHorizontalMenu(
    options: List<NativeMenuNode>,
    modifier: Modifier,
    selectedKey: Any?,
    descendantsMap: Map<Any, Set<Any>>,
    optionMap: Map<Any, NativeMenuOption>,
    disabled: Boolean,
    responsive: Boolean,
    responsiveMeasureRevision: Int,
    dropdownPlacement: NativeDropdownPlacement,
    dropdownSize: NativeDropdownSize,
    inverted: Boolean,
    iconSize: Dp,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    renderExtra: (@Composable (NativeMenuNode) -> Unit)?,
    onSelect: (Any, NativeMenuOption) -> Unit,
) {
    val density = LocalDensity.current
    val visibleNodes = remember(options) {
        options.filter { node -> node.show && node !is NativeMenuDividerOption }
    }
    val itemWidths = remember(options, responsiveMeasureRevision) { mutableStateMapOf<Any, Int>() }
    var containerWidthPx by remember { mutableStateOf(0) }
    val overflowWidthPx = with(density) { 46.dp.roundToPx() }
    val estimatedItemWidthPx = with(density) { 104.dp.roundToPx() }
    val measuredAllItems = visibleNodes.all { node -> itemWidths.containsKey(node.key) }
    var visibleCount = visibleNodes.size
    if (responsive && containerWidthPx > 0 && visibleNodes.isNotEmpty() && measuredAllItems) {
        var used = 0
        visibleCount = 0
        for (index in visibleNodes.indices) {
            val node = visibleNodes[index]
            val width = itemWidths[node.key] ?: estimatedItemWidthPx
            val remaining = visibleNodes.lastIndex - index
            val reserveOverflow = if (remaining > 0) overflowWidthPx else 0
            if (used + width + reserveOverflow <= containerWidthPx) {
                used += width
                visibleCount += 1
            } else {
                break
            }
        }
    }
    val mainNodes = if (responsive && measuredAllItems) visibleNodes.take(visibleCount) else visibleNodes
    val overflowNodes = if (responsive && measuredAllItems) visibleNodes.drop(visibleCount) else emptyList()
    val overflowActive = overflowNodes.any { node ->
        when (node) {
            is NativeMenuOption -> selectedKey == node.key || selectedKey in descendantsMap[node.key].orEmpty()
            is NativeMenuGroupOption -> node.children.any { child ->
                child.key == selectedKey || selectedKey in descendantsMap[child.key].orEmpty()
            }
            is NativeMenuDividerOption -> false
        }
    }
    val overflowNode = remember { NativeMenuOption(key = "__native-menu-overflow", label = "...") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { containerWidthPx = it.width }
            .padding(horizontal = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        mainNodes.forEach { node ->
            NativeHorizontalMenuNode(
                node = node,
                selectedKey = selectedKey,
                descendantsMap = descendantsMap,
                optionMap = optionMap,
                disabled = disabled,
                dropdownPlacement = dropdownPlacement,
                dropdownSize = dropdownSize,
                inverted = inverted,
                iconSize = iconSize,
                renderLabel = renderLabel,
                renderIcon = renderIcon,
                renderExtra = renderExtra,
                onMeasured = { width -> itemWidths[node.key] = width },
                onSelect = onSelect,
            )
        }
        if (overflowNodes.isNotEmpty()) {
            var dropdownShow by remember { mutableStateOf(false) }
            NativeDropdown(
                options = menuNodesToDropdown(overflowNodes),
                value = selectedKey,
                trigger = NativeDropdownTrigger.Hover,
                placement = dropdownPlacement,
                size = dropdownSize,
                inverted = inverted,
                disabled = disabled,
                onShowChange = { dropdownShow = it },
                optionTextSizeOverride = NativeMenuDropdownOptionTextSize,
                optionIconSizeOverride = NativeMenuDropdownOptionIconSize,
                onSelect = { key, _ ->
                    optionMap[key]?.let { onSelect(key, it) }
                },
            ) {
                NativeHorizontalMenuItem(
                    node = overflowNode,
                    text = overflowNode.label,
                    selected = overflowActive,
                    disabled = disabled,
                    inverted = inverted,
                    iconSize = iconSize,
                    forceHighlighted = dropdownShow,
                    renderLabel = null,
                    leading = null,
                    trailing = null,
                    modifier = Modifier.onSizeChanged { itemWidths[overflowNode.key] = it.width },
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun NativeHorizontalMenuNode(
    node: NativeMenuNode,
    selectedKey: Any?,
    descendantsMap: Map<Any, Set<Any>>,
    optionMap: Map<Any, NativeMenuOption>,
    disabled: Boolean,
    dropdownPlacement: NativeDropdownPlacement,
    dropdownSize: NativeDropdownSize,
    inverted: Boolean,
    iconSize: Dp,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    renderExtra: (@Composable (NativeMenuNode) -> Unit)?,
    onMeasured: (Int) -> Unit,
    onSelect: (Any, NativeMenuOption) -> Unit,
) {
    when (node) {
        is NativeMenuDividerOption -> Unit
        is NativeMenuGroupOption -> {
            var dropdownShow by remember { mutableStateOf(false) }
            NativeDropdown(
                options = node.children.map { menuOptionToDropdown(it) },
                value = selectedKey,
                trigger = NativeDropdownTrigger.Hover,
                placement = dropdownPlacement,
                size = dropdownSize,
                inverted = inverted,
                disabled = disabled,
                onShowChange = { dropdownShow = it },
                optionTextSizeOverride = NativeMenuDropdownOptionTextSize,
                optionIconSizeOverride = NativeMenuDropdownOptionIconSize,
                onSelect = { key, _ ->
                    optionMap[key]?.let { onSelect(key, it) }
                },
            ) {
                NativeHorizontalMenuItem(
                    node = node,
                    text = node.label,
                    selected = node.children.any { child ->
                        child.key == selectedKey || selectedKey in descendantsMap[child.key].orEmpty()
                    },
                    disabled = disabled || node.disabled,
                    inverted = inverted,
                    iconSize = iconSize,
                    forceHighlighted = dropdownShow,
                    renderLabel = renderLabel,
                    leading = node.icon?.let { icon -> { icon() } },
                    trailing = node.extra,
                    modifier = Modifier.onSizeChanged { onMeasured(it.width) },
                    onClick = {},
                )
            }
        }
        is NativeMenuOption -> {
            val hasChildren = node.children.any { it.show }
            val active = selectedKey == node.key || selectedKey in descendantsMap[node.key].orEmpty()
            val leading: (@Composable () -> Unit)? = when {
                renderIcon != null -> ({ renderIcon(node) })
                node.icon != null -> ({ node.icon.invoke() })
                else -> null
            }
            val trailing: (@Composable () -> Unit)? = renderExtra?.let { { it(node) } } ?: node.extra
            val item = @Composable {
                NativeHorizontalMenuItem(
                    node = node,
                    text = node.label,
                    selected = active,
                    disabled = disabled || node.disabled,
                    inverted = inverted,
                    iconSize = iconSize,
                    renderLabel = renderLabel,
                    leading = leading,
                    trailing = trailing,
                    modifier = Modifier.onSizeChanged { onMeasured(it.width) },
                    onClick = {
                        if (!hasChildren && !disabled && !node.disabled) onSelect(node.key, node)
                    },
                )
            }
            if (hasChildren) {
                var dropdownShow by remember { mutableStateOf(false) }
                NativeDropdown(
                    options = menuNodesToDropdown(node.children),
                    value = selectedKey,
                    trigger = NativeDropdownTrigger.Hover,
                    placement = dropdownPlacement,
                    size = dropdownSize,
                    inverted = inverted,
                    disabled = disabled || node.disabled,
                    onShowChange = { dropdownShow = it },
                    optionTextSizeOverride = NativeMenuDropdownOptionTextSize,
                    optionIconSizeOverride = NativeMenuDropdownOptionIconSize,
                    onSelect = { key, _ ->
                        optionMap[key]?.let { onSelect(key, it) }
                    },
                    content = {
                        NativeHorizontalMenuItem(
                            node = node,
                            text = node.label,
                            selected = active,
                            disabled = disabled || node.disabled,
                            inverted = inverted,
                            iconSize = iconSize,
                            forceHighlighted = dropdownShow,
                            renderLabel = renderLabel,
                            leading = leading,
                            trailing = trailing,
                            modifier = Modifier.onSizeChanged { onMeasured(it.width) },
                            onClick = {
                                if (!hasChildren && !disabled && !node.disabled) onSelect(node.key, node)
                            },
                        )
                    },
                )
            } else {
                item()
            }
        }
    }
}

@Composable
private fun NativeHorizontalMenuItem(
    node: NativeMenuNode,
    text: String,
    selected: Boolean,
    disabled: Boolean,
    inverted: Boolean,
    iconSize: Dp,
    forceHighlighted: Boolean = false,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    leading: (@Composable (() -> Unit))?,
    trailing: (@Composable (() -> Unit))?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tokens = menuTokens(inverted)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val highlighted = forceHighlighted || hovered || focused
    val iconColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.horizontalText.copy(alpha = 0.45f)
            selected -> tokens.horizontalTextActive
            highlighted -> tokens.horizontalTextHover
            else -> tokens.horizontalText
        },
        animationSpec = nativeThemeColorAnimationSpec(NativeThemeDefaults.motion.durationFast, NativeMenuEasing),
        label = "nativeMenuHorizontalIconColor",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.horizontalText.copy(alpha = 0.45f)
            selected -> tokens.horizontalTextActive
            highlighted -> tokens.horizontalTextHover
            else -> tokens.horizontalText
        },
        animationSpec = nativeThemeColorAnimationSpec(NativeThemeDefaults.motion.durationFast, NativeMenuEasing),
        label = "nativeMenuHorizontalTextColor",
    )
    Box(modifier = modifier.heightIn(min = 42.dp)) {
        Row(
            modifier = Modifier
                .heightIn(min = 42.dp)
                .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                .clickable(
                    enabled = !disabled,
                    interactionSource = interactionSource,
                    indication = null,
                ) { onClick() }
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides iconColor) {
                        leading()
                    }
                }
            }
            if (renderLabel != null) {
                NativeMenuNoWrapLabel {
                    CompositionLocalProvider(LocalContentColor provides textColor) {
                        renderLabel(node)
                    }
                }
            } else {
                NativeEllipsis(
                    text = text,
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
            trailing?.invoke()
        }
    }
}

@Composable
private fun NativeVerticalMenuNode(
    node: NativeMenuNode,
    parentPaddingStart: Dp?,
    insideGroup: Boolean,
    selectedKey: Any?,
    expandedKeys: Set<Any>,
    descendantsMap: Map<Any, Set<Any>>,
    disabled: Boolean,
    collapsed: Boolean,
    collapsedWidth: Dp,
    iconSize: Dp,
    collapsedIconSize: Dp,
    inverted: Boolean,
    indent: Dp,
    rootIndent: Dp,
    dropdownSize: NativeDropdownSize,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    renderExtra: (@Composable (NativeMenuNode) -> Unit)?,
    expandIcon: (@Composable (NativeMenuOption, Boolean) -> Unit)?,
    optionMap: Map<Any, NativeMenuOption>,
    menuContentCoordinates: LayoutCoordinates?,
    onOptionPositioned: ((key: Any, top: Int, bottom: Int) -> Unit)?,
    onToggleExpand: (Any) -> Unit,
    onSelect: (Any, NativeMenuOption) -> Unit,
) {
    if (!node.show) return
    val tokens = menuTokens(inverted)
    val isRoot = parentPaddingStart == null
    val parentPadding = parentPaddingStart ?: 0.dp
    val paddingStart = when {
        isRoot -> rootIndent
        node is NativeMenuGroupOption -> parentPadding + indent / 2
        insideGroup -> parentPadding + indent / 2
        else -> parentPadding + indent
    }.coerceAtLeast(0.dp)

    when (node) {
        is NativeMenuDividerOption -> {
            if (!collapsed || !isRoot) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                        .height(1.dp)
                        .background(tokens.divider),
                )
            }
        }

        is NativeMenuGroupOption -> {
            val mergedGroupDisabled = disabled || node.disabled
            if (!collapsed) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 36.dp)
                        .graphicsLayer(alpha = if (mergedGroupDisabled) 0.45f else 1f)
                        .padding(start = paddingStart, end = 18.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    node.icon?.let { icon ->
                        Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) { icon() }
                    }
                    if (renderLabel != null) {
                        NativeMenuNoWrapLabel(modifier = Modifier.weight(1f)) {
                            CompositionLocalProvider(LocalContentColor provides tokens.groupText) {
                                renderLabel(node)
                            }
                        }
                    } else {
                        NativeEllipsis(
                            text = node.label,
                            color = tokens.groupText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                        )
                    }
                    renderExtra?.invoke(node) ?: node.extra?.invoke()
                }
            }
            node.children.forEach { child ->
                NativeVerticalMenuNode(
                    node = child,
                    parentPaddingStart = paddingStart,
                    insideGroup = true,
                    selectedKey = selectedKey,
                    expandedKeys = expandedKeys,
                    descendantsMap = descendantsMap,
                    disabled = mergedGroupDisabled,
                    collapsed = collapsed,
                    collapsedWidth = collapsedWidth,
                    iconSize = iconSize,
                    collapsedIconSize = collapsedIconSize,
                    inverted = inverted,
                    indent = indent,
                    rootIndent = rootIndent,
                    dropdownSize = dropdownSize,
                    renderLabel = renderLabel,
                    renderIcon = renderIcon,
                    renderExtra = renderExtra,
                    expandIcon = expandIcon,
                    optionMap = optionMap,
                    menuContentCoordinates = menuContentCoordinates,
                    onOptionPositioned = onOptionPositioned,
                    onToggleExpand = onToggleExpand,
                    onSelect = onSelect,
                )
            }
        }

        is NativeMenuOption -> {
            val hasChildren = node.children.any { it.show }
            val expanded = node.key in expandedKeys
            val selectedLeaf = !hasChildren && selectedKey == node.key
            val selectedDescendant = selectedKey in descendantsMap[node.key].orEmpty()
            val dropdownWrappedRoot = collapsed && isRoot && hasChildren
            var dropdownShow by remember { mutableStateOf(false) }
            val menuItem = @Composable {
                NativeVerticalMenuItem(
                    option = node,
                    selectedLeaf = selectedLeaf,
                    selectedDescendant = selectedDescendant,
                    expanded = expanded,
                    disabled = disabled || node.disabled,
                    inverted = inverted,
                    paddingStart = paddingStart,
                    collapsed = collapsed && isRoot,
                    collapsedWidth = collapsedWidth,
                    iconSize = iconSize,
                    collapsedIconSize = collapsedIconSize,
                    forceHighlighted = dropdownShow,
                    renderLabel = renderLabel,
                    renderIcon = renderIcon,
                    renderExtra = renderExtra,
                    expandIcon = expandIcon,
                    menuContentCoordinates = menuContentCoordinates,
                    onPositioned = { top, bottom -> onOptionPositioned?.invoke(node.key, top, bottom) },
                    onClick = {
                        if (hasChildren && !(collapsed && isRoot)) onToggleExpand(node.key)
                        else if (!hasChildren && !disabled && !node.disabled) onSelect(node.key, node)
                    },
                )
            }

            if (dropdownWrappedRoot) {
                NativeDropdown(
                    options = menuNodesToDropdown(node.children),
                    value = selectedKey,
                    trigger = NativeDropdownTrigger.Hover,
                    placement = NativeDropdownPlacement.RightStart,
                    size = dropdownSize,
                    inverted = inverted,
                    disabled = disabled || node.disabled,
                    onShowChange = { dropdownShow = it },
                    optionTextSizeOverride = NativeMenuDropdownOptionTextSize,
                    optionIconSizeOverride = NativeMenuDropdownOptionIconSize,
                    onSelect = { key, _ ->
                        optionMap[key]?.let { onSelect(key, it) }
                    },
                    content = menuItem,
                )
            } else {
                menuItem()
            }

            if (hasChildren) {
                NativeCollapseTransition(
                    show = expanded && !dropdownWrappedRoot,
                    durationMillis = NativeMenuSubmenuTransitionMillis,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        node.children.forEach { child ->
                            NativeVerticalMenuNode(
                                node = child,
                                parentPaddingStart = paddingStart,
                                insideGroup = false,
                                selectedKey = selectedKey,
                                expandedKeys = expandedKeys,
                                descendantsMap = descendantsMap,
                                disabled = disabled || node.disabled,
                                collapsed = false,
                                collapsedWidth = collapsedWidth,
                                iconSize = iconSize,
                                collapsedIconSize = collapsedIconSize,
                                inverted = inverted,
                                indent = indent,
                                rootIndent = rootIndent,
                                dropdownSize = dropdownSize,
                                renderLabel = renderLabel,
                                renderIcon = renderIcon,
                                renderExtra = renderExtra,
                                expandIcon = expandIcon,
                                optionMap = optionMap,
                                menuContentCoordinates = menuContentCoordinates,
                                onOptionPositioned = onOptionPositioned,
                                onToggleExpand = onToggleExpand,
                                onSelect = onSelect,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeVerticalMenuItem(
    option: NativeMenuOption,
    selectedLeaf: Boolean,
    selectedDescendant: Boolean,
    expanded: Boolean,
    disabled: Boolean,
    inverted: Boolean,
    paddingStart: Dp,
    collapsed: Boolean,
    collapsedWidth: Dp,
    iconSize: Dp,
    collapsedIconSize: Dp,
    forceHighlighted: Boolean = false,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    renderExtra: (@Composable (NativeMenuNode) -> Unit)?,
    expandIcon: (@Composable (NativeMenuOption, Boolean) -> Unit)?,
    menuContentCoordinates: LayoutCoordinates?,
    onPositioned: ((top: Int, bottom: Int) -> Unit)?,
    onClick: () -> Unit,
) {
    val tokens = menuTokens(inverted)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val highlighted = forceHighlighted || hovered || focused
    val hasChildren = option.children.any { it.show }
    val maxIconSize = collapsedIconSize.coerceAtLeast(iconSize)
    val iconSlotPresent = renderIcon != null || option.icon != null
    val targetPaddingStart = if (collapsed) {
        (collapsedWidth / 2 - maxIconSize / 2).coerceAtLeast(0.dp)
    } else {
        paddingStart
    }
    val targetIconSize = if (collapsed) maxIconSize else iconSize
    val targetIconMarginRight = if (collapsed) {
        (paddingStart + maxIconSize + 8.dp - (collapsedWidth + maxIconSize) / 2).coerceAtLeast(0.dp)
    } else {
        8.dp
    }
    val rowMinHeight = 42.dp
    val rowTopPadding = 6.dp
    val animatedPaddingStart by animateDpAsState(
        targetValue = targetPaddingStart,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeMenuEasing),
        label = "nativeMenuVerticalPaddingStart",
    )
    val animatedIconSize by animateDpAsState(
        targetValue = targetIconSize,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeMenuEasing),
        label = "nativeMenuVerticalIconSize",
    )
    val animatedIconMarginRight by animateDpAsState(
        targetValue = targetIconMarginRight,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeMenuEasing),
        label = "nativeMenuVerticalIconMarginRight",
    )
    val labelAlpha by animateFloatAsState(
        targetValue = if (collapsed) 0f else 1f,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeMenuEasing),
        label = "nativeMenuVerticalLabelAlpha",
    )
    val overlayColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.hoverBackground.copy(alpha = 0f)
            selectedLeaf -> tokens.activeBackground
            highlighted -> tokens.hoverBackground
            else -> tokens.hoverBackground.copy(alpha = 0f)
        },
        animationSpec = nativeThemeColorAnimationSpec(NativeThemeDefaults.motion.durationFast, NativeMenuEasing),
        label = "nativeMenuVerticalOverlayColor",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.text
            selectedLeaf -> tokens.textActive
            selectedDescendant -> tokens.textChildActive
            highlighted -> tokens.textHover
            else -> tokens.text
        },
        animationSpec = nativeThemeColorAnimationSpec(NativeThemeDefaults.motion.durationFast, NativeMenuEasing),
        label = "nativeMenuVerticalTextColor",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.icon
            selectedLeaf -> tokens.iconActive
            selectedDescendant -> tokens.iconChildActive
            highlighted -> tokens.iconHover
            else -> tokens.icon
        },
        animationSpec = nativeThemeColorAnimationSpec(NativeThemeDefaults.motion.durationFast, NativeMenuEasing),
        label = "nativeMenuVerticalIconColor",
    )
    val arrowColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.arrow
            selectedLeaf -> tokens.arrowActive
            selectedDescendant -> tokens.arrowChildActive
            highlighted -> tokens.arrowHover
            else -> tokens.arrow
        },
        animationSpec = nativeThemeColorAnimationSpec(NativeThemeDefaults.motion.durationFast, NativeMenuEasing),
        label = "nativeMenuVerticalArrowColor",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                val content = menuContentCoordinates ?: return@onGloballyPositioned
                val top = runCatching {
                    content.localPositionOf(coordinates, Offset.Zero).y.toInt()
                }.getOrNull() ?: return@onGloballyPositioned
                onPositioned?.invoke(top, top + coordinates.size.height)
            }
            .padding(top = rowTopPadding),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 8.dp)
                .background(overlayColor, RoundedCornerShape(6.dp)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = rowMinHeight)
                .graphicsLayer(alpha = if (disabled) 0.45f else 1f)
                .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                .clickable(
                    enabled = !disabled,
                    interactionSource = interactionSource,
                    indication = null,
                ) { onClick() }
                .padding(start = animatedPaddingStart, end = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                renderIcon != null -> Box(modifier = Modifier.size(animatedIconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides iconColor) {
                        renderIcon(option)
                    }
                }
                option.icon != null -> Box(modifier = Modifier.size(animatedIconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides iconColor) {
                        option.icon.invoke()
                    }
                }
            }
            if (iconSlotPresent) {
                Box(modifier = Modifier.width(animatedIconMarginRight))
            }
            if (renderLabel != null) {
                NativeMenuNoWrapLabel(
                    modifier = Modifier
                        .weight(1f)
                        .height(rowMinHeight)
                        .graphicsLayer(alpha = labelAlpha),
                ) {
                    CompositionLocalProvider(LocalContentColor provides textColor) {
                        renderLabel(option)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(rowMinHeight)
                        .clipToBounds()
                        .graphicsLayer(alpha = labelAlpha),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    CompositionLocalProvider(LocalContentColor provides textColor) {
                        NativeEllipsis(
                            text = option.label,
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                        )
                    }
                }
            }
            Box(modifier = Modifier.graphicsLayer(alpha = labelAlpha)) {
                renderExtra?.invoke(option) ?: option.extra?.invoke()
            }
            if (hasChildren) {
                Box(modifier = Modifier.graphicsLayer(alpha = labelAlpha)) {
                    if (expandIcon != null) {
                        expandIcon(option, expanded)
                    } else {
                        NativeMenuChevron(
                            color = arrowColor,
                            expanded = expanded,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeMenuNoWrapLabel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier.clipToBounds(),
        content = content,
    ) { measurables, constraints ->
        val placeables = measurables.map { measurable ->
            measurable.measure(
                Constraints(
                    minWidth = 0,
                    maxWidth = Constraints.Infinity,
                    minHeight = 0,
                    maxHeight = constraints.maxHeight,
                ),
            )
        }
        val contentWidth = placeables.maxOfOrNull { it.width } ?: 0
        val contentHeight = placeables.maxOfOrNull { it.height } ?: 0
        val widthBase = if (constraints.maxWidth == Constraints.Infinity) {
            contentWidth
        } else {
            constraints.maxWidth
        }
        val width = widthBase.coerceAtLeast(constraints.minWidth)
        val heightMax = if (constraints.maxHeight == Constraints.Infinity) {
            contentHeight
        } else {
            constraints.maxHeight
        }
        val height = contentHeight.coerceIn(constraints.minHeight, heightMax)

        layout(width, height) {
            placeables.forEach { placeable ->
                val y = ((height - placeable.height) / 2).coerceAtLeast(0)
                placeable.placeRelative(0, y)
            }
        }
    }
}

@Composable
private fun NativeMenuChevron(
    color: Color,
    expanded: Boolean,
    rotate: Float = 0f,
) {
    val motion = NativeThemeDefaults.motion
    val rotation by animateFloatAsState(
        targetValue = if (rotate == 90f) 90f else if (expanded) 180f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuChevronRotation",
    )
    Canvas(
        modifier = Modifier
            .size(16.dp)
            .graphicsLayer(rotationZ = rotation),
    ) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.28f, size.height * 0.38f),
            end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.64f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.64f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.38f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
    }
}

private data class ResolvedMenuTokens(
    val hoverBackground: Color,
    val activeBackground: Color,
    val collapsedActiveBackground: Color,
    val text: Color,
    val textHover: Color,
    val textActive: Color,
    val textChildActive: Color,
    val textDisabled: Color,
    val icon: Color,
    val iconHover: Color,
    val iconActive: Color,
    val iconChildActive: Color,
    val collapsedIcon: Color,
    val arrow: Color,
    val arrowHover: Color,
    val arrowActive: Color,
    val arrowChildActive: Color,
    val groupText: Color,
    val divider: Color,
    val horizontalText: Color,
    val horizontalTextHover: Color,
    val horizontalTextActive: Color,
    val horizontalIndicator: Color,
)

@Composable
private fun menuTokens(inverted: Boolean): ResolvedMenuTokens {
    val tokens = NativeThemeDefaults.semantic.menu
    val palette = NativeThemeDefaults.palette
    return if (inverted) {
        ResolvedMenuTokens(
            hoverBackground = Color.Transparent,
            activeBackground = tokens.invertedItemActive,
            collapsedActiveBackground = tokens.invertedItemActive,
            text = tokens.invertedItemText,
            textHover = tokens.invertedItemTextActive,
            textActive = tokens.invertedItemTextActive,
            textChildActive = tokens.invertedItemTextActive,
            textDisabled = tokens.invertedItemTextDisabled,
            icon = tokens.invertedItemText,
            iconHover = tokens.invertedItemTextActive,
            iconActive = tokens.invertedItemTextActive,
            iconChildActive = tokens.invertedItemTextActive,
            collapsedIcon = tokens.invertedItemText,
            arrow = tokens.invertedExpandIcon,
            arrowHover = tokens.invertedItemTextActive,
            arrowActive = tokens.invertedItemTextActive,
            arrowChildActive = tokens.invertedItemTextActive,
            groupText = tokens.invertedGroupText,
            divider = tokens.invertedDivider,
            horizontalText = tokens.invertedItemText,
            horizontalTextHover = tokens.invertedItemTextActive,
            horizontalTextActive = tokens.invertedItemTextActive,
            horizontalIndicator = palette.primarySuppl,
        )
    } else {
        ResolvedMenuTokens(
            hoverBackground = tokens.itemHover,
            activeBackground = tokens.itemActive,
            collapsedActiveBackground = tokens.itemActive,
            text = tokens.itemText,
            textHover = tokens.itemText,
            textActive = tokens.itemTextActive,
            textChildActive = tokens.itemTextActive,
            textDisabled = tokens.itemTextDisabled,
            icon = palette.text,
            iconHover = palette.text,
            iconActive = tokens.itemTextActive,
            iconChildActive = tokens.itemTextActive,
            collapsedIcon = palette.text,
            arrow = tokens.expandIcon,
            arrowHover = tokens.expandIcon,
            arrowActive = tokens.itemTextActive,
            arrowChildActive = tokens.itemTextActive,
            groupText = tokens.groupText,
            divider = tokens.divider,
            horizontalText = tokens.itemText,
            horizontalTextHover = palette.primaryHover,
            horizontalTextActive = tokens.itemTextActive,
            horizontalIndicator = tokens.itemTextActive,
        )
    }
}

private fun collectMenuOptions(nodes: List<NativeMenuNode>): List<NativeMenuOption> {
    val result = mutableListOf<NativeMenuOption>()
    fun visit(nodeList: List<NativeMenuNode>) {
        nodeList.forEach { node ->
            when (node) {
                is NativeMenuOption -> {
                    result += node
                    visit(node.children)
                }
                is NativeMenuGroupOption -> node.children.forEach { child ->
                    result += child
                    visit(child.children)
                }
                is NativeMenuDividerOption -> Unit
            }
        }
    }
    visit(nodes)
    return result
}

private fun buildMenuParentMap(nodes: List<NativeMenuNode>): Map<Any, Any?> {
    val result = linkedMapOf<Any, Any?>()
    fun visit(nodeList: List<NativeMenuNode>, parent: Any?) {
        nodeList.forEach { node ->
            when (node) {
                is NativeMenuOption -> {
                    result[node.key] = parent
                    visit(node.children, node.key)
                }
                is NativeMenuGroupOption -> node.children.forEach { child ->
                    result[child.key] = parent
                    visit(child.children, child.key)
                }
                is NativeMenuDividerOption -> Unit
            }
        }
    }
    visit(nodes, null)
    return result
}

private fun buildMenuDescendantsMap(nodes: List<NativeMenuNode>): Map<Any, Set<Any>> {
    val result = linkedMapOf<Any, MutableSet<Any>>()
    fun visit(option: NativeMenuOption) {
        val descendants = linkedSetOf<Any>()
        option.children.forEach { child ->
            when (child) {
                is NativeMenuOption -> {
                    descendants += child.key
                    visit(child)
                    descendants.addAll(result[child.key].orEmpty())
                }
                is NativeMenuGroupOption -> child.children.forEach { groupChild ->
                    descendants += groupChild.key
                    visit(groupChild)
                    descendants.addAll(result[groupChild.key].orEmpty())
                }
                is NativeMenuDividerOption -> Unit
            }
        }
        result[option.key] = descendants
    }
    nodes.forEach { node ->
        when (node) {
            is NativeMenuOption -> visit(node)
            is NativeMenuGroupOption -> node.children.forEach { visit(it) }
            is NativeMenuDividerOption -> Unit
        }
    }
    return result
}

private fun collectExpandableKeys(nodes: List<NativeMenuNode>): List<Any> {
    return collectMenuOptions(nodes).mapNotNull { option ->
        if (option.children.any { it.show }) option.key else null
    }
}

private fun buildMenuAncestorKeys(parentMap: Map<Any, Any?>, key: Any?): List<Any> {
    if (key == null) return emptyList()
    val ancestors = mutableListOf<Any>()
    var cursor = parentMap[key]
    while (cursor != null) {
        ancestors += cursor
        cursor = parentMap[cursor]
    }
    return ancestors.asReversed()
}

private fun menuNodesToDropdown(nodes: List<NativeMenuNode>): List<NativeDropdownNode> {
    return nodes.mapNotNull { node ->
        if (!node.show) return@mapNotNull null
        when (node) {
            is NativeMenuDividerOption -> NativeDropdownDividerOption(key = node.key, show = node.show)
            is NativeMenuGroupOption -> NativeDropdownGroupOption(
                key = node.key,
                label = node.label,
                icon = node.icon,
                show = node.show,
                children = node.children.map { menuOptionToDropdown(it) },
            )
            is NativeMenuOption -> menuOptionToDropdown(node)
        }
    }
}

private fun menuOptionToDropdown(option: NativeMenuOption): NativeDropdownOption {
    return NativeDropdownOption(
        key = option.key,
        label = option.label,
        disabled = option.disabled,
        icon = option.icon,
        show = option.show,
        children = menuNodesToDropdown(option.children),
    )
}
