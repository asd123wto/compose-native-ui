package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeMenuEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

sealed interface NativeMenuNode {
    val key: Any
    val show: Boolean
}

data class NativeMenuOption(
    override val key: Any,
    val label: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val extra: (@Composable () -> Unit)? = null,
    override val show: Boolean = true,
    val children: List<NativeMenuNode> = emptyList(),
) : NativeMenuNode

data class NativeMenuGroupOption(
    override val key: Any,
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    override val show: Boolean = true,
    val children: List<NativeMenuOption>,
) : NativeMenuNode

data class NativeMenuDividerOption(
    override val key: Any,
    override val show: Boolean = true,
) : NativeMenuNode

enum class NativeMenuMode {
    Vertical,
    Horizontal,
}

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
    collapsed: Boolean = false,
    collapsedWidth: Dp = 48.dp,
    iconSize: Dp = 20.dp,
    collapsedIconSize: Dp = 24.dp,
    accordion: Boolean = false,
    inverted: Boolean? = null,
    responsive: Boolean = false,
    indent: Dp = 32.dp,
    rootIndent: Dp = 32.dp,
    dropdownPlacement: NativeDropdownPlacement = NativeDropdownPlacement.Bottom,
    dropdownSize: NativeDropdownSize = NativeDropdownSize.Medium,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)? = null,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)? = null,
    renderExtra: (@Composable (NativeMenuOption) -> Unit)? = null,
    expandIcon: (@Composable (NativeMenuOption, Boolean) -> Unit)? = null,
    controller: NativeMenuController? = null,
    onUpdateValue: ((key: Any, item: NativeMenuOption) -> Unit)? = null,
    onUpdateExpandedKeys: ((List<Any>) -> Unit)? = null,
) {
    val optionMap = remember(options) { collectMenuOptions(options).associateBy { it.key } }
    val parentMap = remember(options) { buildMenuParentMap(options) }
    val descendantsMap = remember(options) { buildMenuDescendantsMap(options) }
    val expandableByParent = remember(options) { buildExpandableByParent(options) }
    val expandAllDefault = remember(options, defaultExpandAll) {
        if (defaultExpandAll) collectExpandableKeys(options) else emptyList()
    }

    var innerValue by remember(defaultValue) { mutableStateOf(defaultValue) }
    var innerExpanded by remember(defaultExpandedKeys, expandAllDefault) {
        mutableStateOf((if (expandAllDefault.isNotEmpty()) expandAllDefault else defaultExpandedKeys).distinct())
    }

    val mergedValue = value ?: innerValue
    val mergedExpanded = (expandedKeys ?: innerExpanded).distinct()
    val resolvedInverted = inverted ?: NativeThemeDefaults.componentDefaults.menu?.inverted ?: false

    fun setExpanded(next: List<Any>) {
        val normalized = next.distinct()
        if (expandedKeys == null) innerExpanded = normalized
        onUpdateExpandedKeys?.invoke(normalized)
    }

    fun setValue(nextKey: Any, item: NativeMenuOption) {
        if (value == null) innerValue = nextKey
        onUpdateValue?.invoke(nextKey, item)
    }

    fun collapseBranch(targetKey: Any, expandedSet: MutableSet<Any>) {
        expandedSet.remove(targetKey)
        descendantsMap[targetKey].orEmpty().forEach { expandedSet.remove(it) }
    }

    fun toggleExpand(targetKey: Any) {
        val expandedSet = mergedExpanded.toMutableSet()
        if (targetKey in expandedSet) {
            collapseBranch(targetKey, expandedSet)
            setExpanded(expandedSet.toList())
            return
        }
        if (accordion) {
            val parent = parentMap[targetKey]
            expandableByParent[parent].orEmpty().forEach { sibling ->
                if (sibling != targetKey) collapseBranch(sibling, expandedSet)
            }
        }
        expandedSet.add(targetKey)
        setExpanded(expandedSet.toList())
    }

    fun showOptionInternal(key: Any?) {
        val target = key ?: mergedValue ?: return
        val expandedSet = mergedExpanded.toMutableSet()
        val ancestors = mutableListOf<Any>()
        var cursor = parentMap[target]
        while (cursor != null) {
            ancestors += cursor
            cursor = parentMap[cursor]
        }
        if (accordion) {
            ancestors.asReversed().forEach { ancestor ->
                val parent = parentMap[ancestor]
                expandableByParent[parent].orEmpty().forEach { sibling ->
                    if (sibling != ancestor) collapseBranch(sibling, expandedSet)
                }
                expandedSet.add(ancestor)
            }
            setExpanded(expandedSet.toList())
        } else if (ancestors.isNotEmpty()) {
            setExpanded((expandedSet + ancestors).toList())
        }
    }

    LaunchedEffect(controller, mergedValue, mergedExpanded, options) {
        controller?.showOptionAction = { key -> showOptionInternal(key) }
        controller?.deriveResponsiveAction = { setExpanded(mergedExpanded) }
    }

    DisposableEffect(controller) {
        onDispose {
            controller?.showOptionAction = null
            controller?.deriveResponsiveAction = null
        }
    }

    val containerModifier = modifier.then(
        if (collapsed && mode == NativeMenuMode.Vertical) Modifier.width(collapsedWidth) else Modifier,
    )

    if (mode == NativeMenuMode.Horizontal) {
        NativeHorizontalMenu(
            options = options,
            modifier = containerModifier,
            selectedKey = mergedValue,
            descendantsMap = descendantsMap,
            optionMap = optionMap,
            disabled = disabled,
            responsive = responsive,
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
        val scrollState = rememberScrollState()
        var menuHovered by remember { mutableStateOf(false) }
        Box(
            modifier = containerModifier
                .onPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .onPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(end = 8.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                options.forEach { node ->
                    NativeVerticalMenuNode(
                        node = node,
                        depth = 0,
                        selectedKey = mergedValue,
                        expandedKeys = mergedExpanded.toSet(),
                        descendantsMap = descendantsMap,
                        disabled = disabled,
                        collapsed = collapsed,
                        collapsedWidth = collapsedWidth,
                        iconSize = iconSize,
                        collapsedIconSize = collapsedIconSize,
                        inverted = resolvedInverted,
                        indent = indent,
                        rootIndent = rootIndent,
                        dropdownSize = dropdownSize,
                        renderLabel = renderLabel,
                        renderIcon = renderIcon,
                        renderExtra = renderExtra,
                        expandIcon = expandIcon,
                        optionMap = optionMap,
                        onToggleExpand = ::toggleExpand,
                        onSelect = { key, item -> setValue(key, item) },
                    )
                }
            }

            NativeScrollStateVerticalScrollbar(
                state = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp),
                visible = menuHovered,
            )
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
    dropdownPlacement: NativeDropdownPlacement,
    dropdownSize: NativeDropdownSize,
    inverted: Boolean,
    iconSize: Dp,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    renderExtra: (@Composable (NativeMenuOption) -> Unit)?,
    onSelect: (Any, NativeMenuOption) -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .then(if (responsive) Modifier.horizontalScroll(scrollState) else Modifier)
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { node ->
            if (!node.show) return@forEach
            when (node) {
                is NativeMenuDividerOption -> {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .size(width = 1.dp, height = 18.dp)
                            .background(menuTokens(inverted).divider),
                    )
                }

                is NativeMenuGroupOption -> {
                    NativeDropdown(
                        options = node.children.map { menuOptionToDropdown(it) },
                        trigger = NativeDropdownTrigger.Hover,
                        placement = dropdownPlacement,
                        size = dropdownSize,
                        inverted = inverted,
                        disabled = disabled,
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
                            disabled = disabled,
                            inverted = inverted,
                            iconSize = iconSize,
                            renderLabel = renderLabel,
                            leading = node.icon?.let { icon -> { icon() } },
                            trailing = null,
                            onClick = {},
                        )
                    }
                }

                is NativeMenuOption -> {
                    val hasChildren = node.children.any { it.show }
                    val active = selectedKey == node.key || selectedKey in descendantsMap[node.key].orEmpty()
                    if (hasChildren) {
                        NativeDropdown(
                            options = menuNodesToDropdown(node.children),
                            trigger = NativeDropdownTrigger.Hover,
                            placement = dropdownPlacement,
                            size = dropdownSize,
                            inverted = inverted,
                            disabled = disabled || node.disabled,
                            onSelect = { key, _ ->
                                optionMap[key]?.let { onSelect(key, it) }
                            },
                        ) {
                            NativeHorizontalMenuItem(
                                node = node,
                                text = node.label,
                                selected = active,
                                disabled = disabled || node.disabled,
                                inverted = inverted,
                                iconSize = iconSize,
                                renderLabel = renderLabel,
                                leading = when {
                                    renderIcon != null -> ({ renderIcon(node) })
                                    node.icon != null -> ({ node.icon.invoke() })
                                    else -> null
                                },
                                trailing = renderExtra?.let { { it(node) } } ?: node.extra,
                                onClick = {},
                            )
                        }
                    } else {
                        NativeHorizontalMenuItem(
                            node = node,
                            text = node.label,
                            selected = active,
                            disabled = disabled || node.disabled,
                            inverted = inverted,
                            iconSize = iconSize,
                            renderLabel = renderLabel,
                            leading = when {
                                renderIcon != null -> ({ renderIcon(node) })
                                node.icon != null -> ({ node.icon.invoke() })
                                else -> null
                            },
                            trailing = renderExtra?.let { { it(node) } } ?: node.extra,
                            onClick = {
                                if (!disabled && !node.disabled) onSelect(node.key, node)
                            },
                        )
                    }
                }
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
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    leading: (@Composable (() -> Unit))?,
    trailing: (@Composable (() -> Unit))?,
    onClick: () -> Unit,
) {
    val tokens = menuTokens(inverted)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.textDisabled
            selected -> tokens.horizontalTextActive
            hovered -> tokens.horizontalTextHover
            else -> tokens.horizontalText
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuHorizontalIconColor",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.textDisabled
            selected -> tokens.horizontalTextActive
            hovered -> tokens.horizontalTextHover
            else -> tokens.horizontalText
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuHorizontalTextColor",
    )
    val indicatorColor by animateColorAsState(
        targetValue = when {
            selected -> tokens.horizontalIndicator
            hovered && !disabled -> tokens.horizontalIndicator
            else -> tokens.horizontalIndicator.copy(alpha = 0f)
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuHorizontalIndicatorColor",
    )

    Box(modifier = Modifier.heightIn(min = 42.dp)) {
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
                renderLabel(node)
            } else {
                Text(
                    text = text,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            trailing?.invoke()
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(2.dp)
                .background(indicatorColor, RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun NativeVerticalMenuNode(
    node: NativeMenuNode,
    depth: Int,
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
    renderExtra: (@Composable (NativeMenuOption) -> Unit)?,
    expandIcon: (@Composable (NativeMenuOption, Boolean) -> Unit)?,
    optionMap: Map<Any, NativeMenuOption>,
    onToggleExpand: (Any) -> Unit,
    onSelect: (Any, NativeMenuOption) -> Unit,
) {
    if (!node.show) return
    val tokens = menuTokens(inverted)
    val paddingStart = (rootIndent + indent * depth).coerceAtLeast(12.dp)

    when (node) {
        is NativeMenuDividerOption -> {
            if (!collapsed || depth > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (depth == 0) 18.dp else paddingStart,
                            end = 18.dp,
                            top = 6.dp,
                        )
                        .heightIn(min = 1.dp)
                        .background(tokens.divider),
                )
            }
        }

        is NativeMenuGroupOption -> {
            if (!collapsed) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 36.dp)
                        .padding(start = paddingStart, end = 18.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    node.icon?.let { icon ->
                        Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) { icon() }
                    }
                    if (renderLabel != null) {
                        renderLabel(node)
                    } else {
                        Text(
                            text = node.label,
                            color = tokens.groupText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            node.children.forEach { child ->
                NativeVerticalMenuNode(
                    node = child,
                    depth = depth + 1,
                    selectedKey = selectedKey,
                    expandedKeys = expandedKeys,
                    descendantsMap = descendantsMap,
                    disabled = disabled,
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

            if (collapsed && depth == 0) {
                val collapsedItem = @Composable {
                    NativeCollapsedMenuItem(
                        option = node,
                        selected = selectedLeaf || selectedDescendant,
                        disabled = disabled || node.disabled,
                        inverted = inverted,
                        width = collapsedWidth - 8.dp,
                        iconSize = iconSize,
                        collapsedIconSize = collapsedIconSize,
                        renderIcon = renderIcon,
                        onClick = {
                            if (!hasChildren && !disabled && !node.disabled) onSelect(node.key, node)
                        },
                    )
                }
                if (hasChildren) {
                    NativeDropdown(
                        options = menuNodesToDropdown(node.children),
                        trigger = NativeDropdownTrigger.Hover,
                        placement = NativeDropdownPlacement.RightStart,
                        size = dropdownSize,
                        inverted = inverted,
                        disabled = disabled || node.disabled,
                        onSelect = { key, _ ->
                            optionMap[key]?.let { onSelect(key, it) }
                        },
                    ) {
                        collapsedItem()
                    }
                } else {
                    collapsedItem()
                }
                return
            }

            NativeVerticalMenuItem(
                option = node,
                selectedLeaf = selectedLeaf,
                selectedDescendant = selectedDescendant,
                expanded = expanded,
                disabled = disabled || node.disabled,
                inverted = inverted,
                paddingStart = paddingStart,
                iconSize = iconSize,
                renderLabel = renderLabel,
                renderIcon = renderIcon,
                renderExtra = renderExtra,
                expandIcon = expandIcon,
                onClick = {
                    if (hasChildren) onToggleExpand(node.key)
                    else if (!disabled && !node.disabled) onSelect(node.key, node)
                },
            )

            if (hasChildren) {
                NativeCollapseTransition(
                    show = expanded,
                    durationMillis = NativeThemeDefaults.motion.durationFast,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        node.children.forEach { child ->
                            NativeVerticalMenuNode(
                                node = child,
                                depth = depth + 1,
                                selectedKey = selectedKey,
                                expandedKeys = expandedKeys,
                                descendantsMap = descendantsMap,
                                disabled = disabled,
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
    iconSize: Dp,
    renderLabel: (@Composable (NativeMenuNode) -> Unit)?,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    renderExtra: (@Composable (NativeMenuOption) -> Unit)?,
    expandIcon: (@Composable (NativeMenuOption, Boolean) -> Unit)?,
    onClick: () -> Unit,
) {
    val tokens = menuTokens(inverted)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val hasChildren = option.children.any { it.show }
    val overlayColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.hoverBackground.copy(alpha = 0f)
            selectedLeaf -> tokens.activeBackground
            hovered -> tokens.hoverBackground
            else -> tokens.hoverBackground.copy(alpha = 0f)
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuVerticalOverlayColor",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.textDisabled
            selectedLeaf -> tokens.textActive
            selectedDescendant -> tokens.textChildActive
            hovered -> tokens.textHover
            else -> tokens.text
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuVerticalTextColor",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.textDisabled
            selectedLeaf -> tokens.iconActive
            selectedDescendant -> tokens.iconChildActive
            hovered -> tokens.iconHover
            else -> tokens.icon
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuVerticalIconColor",
    )
    val arrowColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.textDisabled
            selectedLeaf -> tokens.arrowActive
            selectedDescendant -> tokens.arrowChildActive
            hovered -> tokens.arrowHover
            else -> tokens.arrow
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuVerticalArrowColor",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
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
                .heightIn(min = 42.dp)
                .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                .clickable(
                    enabled = !disabled,
                    interactionSource = interactionSource,
                    indication = null,
                ) { onClick() }
                .padding(start = paddingStart, end = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                renderIcon != null -> Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides iconColor) {
                        renderIcon(option)
                    }
                }
                option.icon != null -> Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides iconColor) {
                        option.icon.invoke()
                    }
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                if (renderLabel != null) {
                    renderLabel(option)
                } else {
                    Text(
                        text = option.label,
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = if (selectedLeaf || selectedDescendant) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            renderExtra?.invoke(option) ?: option.extra?.invoke()
            if (hasChildren) {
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

@Composable
private fun NativeCollapsedMenuItem(
    option: NativeMenuOption,
    selected: Boolean,
    disabled: Boolean,
    inverted: Boolean,
    width: Dp,
    iconSize: Dp,
    collapsedIconSize: Dp,
    renderIcon: (@Composable (NativeMenuOption) -> Unit)?,
    onClick: () -> Unit,
) {
    val tokens = menuTokens(inverted)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconVisualSize = collapsedIconSize.coerceAtLeast(iconSize)
    val background by animateColorAsState(
        targetValue = when {
            disabled -> tokens.hoverBackground.copy(alpha = 0f)
            selected -> tokens.collapsedActiveBackground
            hovered -> tokens.hoverBackground
            else -> tokens.hoverBackground.copy(alpha = 0f)
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuCollapsedBackground",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            disabled -> tokens.textDisabled
            selected -> tokens.iconActive
            hovered -> tokens.iconHover
            else -> tokens.collapsedIcon
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationFast, easing = NativeMenuEasing),
        label = "nativeMenuCollapsedIconColor",
    )
    Box(
        modifier = Modifier
            .width(width.coerceAtLeast(34.dp))
            .heightIn(min = 42.dp)
            .padding(top = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 8.dp)
                .background(background, RoundedCornerShape(6.dp)),
        )
        Box(
            modifier = Modifier
                .width(width.coerceAtLeast(34.dp))
                .heightIn(min = 42.dp)
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                enabled = !disabled,
                interactionSource = interactionSource,
                indication = null,
                ) { onClick() },
            contentAlignment = Alignment.Center,
        ) {
        when {
            renderIcon != null -> Box(modifier = Modifier.size(iconVisualSize), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides iconColor) {
                    renderIcon(option)
                }
            }
            option.icon != null -> Box(modifier = Modifier.size(iconVisualSize), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides iconColor) {
                    option.icon.invoke()
                }
            }
            else -> Text(
                text = option.label.take(1),
                color = iconColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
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

private fun buildExpandableByParent(nodes: List<NativeMenuNode>): Map<Any?, List<Any>> {
    val parentMap = buildMenuParentMap(nodes)
    return collectMenuOptions(nodes)
        .filter { option -> option.children.any { it.show } }
        .groupBy { parentMap[it.key] }
        .mapValues { (_, list) -> list.map { it.key } }
}

private fun collectExpandableKeys(nodes: List<NativeMenuNode>): List<Any> {
    return collectMenuOptions(nodes).mapNotNull { option ->
        if (option.children.any { it.show }) option.key else null
    }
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
