@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.time.TimeSource

private val NativeDropdownEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeDropdownEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeDropdownEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeDropdownTransitionMillis = 150
private const val NativeDropdownUnmountDelayMillis = 190
private const val NativeDropdownPanelHiddenScale = 0.85f

/**
 * @author ltty
 */
sealed interface NativeDropdownNode

/**
 * @author ltty
 */
data class NativeDropdownOption(
    val key: Any,
    val label: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val show: Boolean = true,
    val props: NativeDropdownNodeProps? = null,
    val children: List<NativeDropdownNode> = emptyList(),
) : NativeDropdownNode

/**
 * @author ltty
 */
data class NativeDropdownGroupOption(
    val key: Any,
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val show: Boolean = true,
    val children: List<NativeDropdownOption>,
) : NativeDropdownNode

/**
 * @author ltty
 */
data class NativeDropdownDividerOption(
    val key: Any,
    val show: Boolean = true,
) : NativeDropdownNode

/**
 * @author ltty
 */
data class NativeDropdownRenderOption(
    val key: Any,
    val show: Boolean = true,
    val render: @Composable () -> Unit,
) : NativeDropdownNode

/**
 * @author ltty
 */
@Immutable
data class NativeDropdownNodeProps(
    val modifier: Modifier = Modifier,
    val onClick: (() -> Unit)? = null,
    val onPress: (() -> Unit)? = null,
    val onSecondaryClick: ((Offset) -> Unit)? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDropdownMenuProps(
    val modifier: Modifier = Modifier,
    val width: Dp? = null,
    val maxHeight: Dp? = null,
)

/**
 * @author ltty
 */
enum class NativeDropdownTrigger {
    Hover,
    Click,
    Manual,
}

/** Stable public anatomy exposed by [NativeDropdown]. */
enum class NativeDropdownPart {
    Trigger,
    Menu,
    Option,
    Group,
    Divider,
    Icon,
    Label,
    Arrow,
}

/** Identifies the keyed Dropdown node associated with a public part. */
enum class NativeDropdownNodeType {
    Trigger,
    Menu,
    Option,
    Group,
    Divider,
}

/** Stable identity supplied to Dropdown style and interaction resolvers. */
@Stable
data class NativeDropdownPartScope(
    val part: NativeDropdownPart,
    val nodeKey: Any?,
    val nodeType: NativeDropdownNodeType,
    val level: Int,
)

/** Common part state plus Dropdown selection and pending context. */
@Stable
data class NativeDropdownPartState(
    val scope: NativeDropdownPartScope,
    val state: NativePartState,
    val active: Boolean = false,
    val childActive: Boolean = false,
    val pending: Boolean = false,
    val inverted: Boolean = false,
) {
    val part: NativeDropdownPart get() = scope.part
    val nodeKey: Any? get() = scope.nodeKey
    val nodeType: NativeDropdownNodeType get() = scope.nodeType
    val level: Int get() = scope.level
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Dropdown part's visual modifier from its keyed state. */
@Stable
fun interface NativeDropdownPartStyle {
    @Composable
    fun resolve(state: NativeDropdownPartState): Modifier
}

/** Resolves semantic handlers for one keyed Dropdown part. */
@Stable
fun interface NativeDropdownPartInteractions {
    fun resolve(scope: NativeDropdownPartScope): NativeInteractions?
}

/** Per-instance visual overrides for Dropdown's public anatomy. */
@Immutable
data class NativeDropdownStyle(
    val trigger: NativeDropdownPartStyle? = null,
    val menu: NativeDropdownPartStyle? = null,
    val option: NativeDropdownPartStyle? = null,
    val group: NativeDropdownPartStyle? = null,
    val divider: NativeDropdownPartStyle? = null,
    val icon: NativeDropdownPartStyle? = null,
    val label: NativeDropdownPartStyle? = null,
    val arrow: NativeDropdownPartStyle? = null,
)

/** Semantic handlers for fixed and keyed Dropdown parts. */
@Immutable
data class NativeDropdownInteractions(
    val trigger: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
    val option: NativeDropdownPartInteractions? = null,
    val group: NativeDropdownPartInteractions? = null,
    val divider: NativeDropdownPartInteractions? = null,
    val icon: NativeDropdownPartInteractions? = null,
    val label: NativeDropdownPartInteractions? = null,
    val arrow: NativeDropdownPartInteractions? = null,
)

internal val NativeDropdownTriggerScope = NativeDropdownPartScope(
    part = NativeDropdownPart.Trigger,
    nodeKey = null,
    nodeType = NativeDropdownNodeType.Trigger,
    level = 0,
)

internal fun NativeDropdownPartScope.withPart(part: NativeDropdownPart): NativeDropdownPartScope = copy(part = part)

internal fun NativeDropdownStyle.resolve(part: NativeDropdownPart): NativeDropdownPartStyle? = when (part) {
    NativeDropdownPart.Trigger -> trigger
    NativeDropdownPart.Menu -> menu
    NativeDropdownPart.Option -> option
    NativeDropdownPart.Group -> group
    NativeDropdownPart.Divider -> divider
    NativeDropdownPart.Icon -> icon
    NativeDropdownPart.Label -> label
    NativeDropdownPart.Arrow -> arrow
}

internal fun NativeDropdownInteractions.resolve(scope: NativeDropdownPartScope): NativeInteractions? = when (scope.part) {
    NativeDropdownPart.Trigger -> trigger
    NativeDropdownPart.Menu -> menu
    NativeDropdownPart.Option -> option?.resolve(scope)
    NativeDropdownPart.Group -> group?.resolve(scope)
    NativeDropdownPart.Divider -> divider?.resolve(scope)
    NativeDropdownPart.Icon -> icon?.resolve(scope)
    NativeDropdownPart.Label -> label?.resolve(scope)
    NativeDropdownPart.Arrow -> arrow?.resolve(scope)
}

internal fun nativeDropdownPartState(
    scope: NativeDropdownPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    active: Boolean = false,
    childActive: Boolean = false,
    pending: Boolean = false,
    inverted: Boolean = false,
): NativeDropdownPartState = NativeDropdownPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
    ),
    active = active,
    childActive = childActive,
    pending = pending,
    inverted = inverted,
)

internal fun nativeDropdownTriggerForCapabilities(
    trigger: NativeDropdownTrigger,
    supportsMouseHover: Boolean,
): NativeDropdownTrigger {
    return if (trigger == NativeDropdownTrigger.Hover && !supportsMouseHover) {
        NativeDropdownTrigger.Click
    } else {
        trigger
    }
}

internal fun nativeDropdownIsVisible(disabled: Boolean, mergedShow: Boolean): Boolean {
    return !disabled && mergedShow
}

internal fun nativeDropdownSupportsKeyboardTrigger(
    trigger: NativeDropdownTrigger,
    disabled: Boolean,
    keyboard: Boolean,
): Boolean {
    return trigger == NativeDropdownTrigger.Click && !disabled && keyboard
}

internal fun nativeDropdownDismissesOnOutsideClick(trigger: NativeDropdownTrigger): Boolean {
    return trigger == NativeDropdownTrigger.Click
}

/**
 * @author ltty
 */
enum class NativeDropdownPlacement {
    TopStart,
    Top,
    TopEnd,
    RightStart,
    Right,
    RightEnd,
    BottomStart,
    Bottom,
    BottomEnd,
    LeftStart,
    Left,
    LeftEnd,
}

private fun NativeDropdownPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeDropdownPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeDropdownPlacement.Top -> NativePopupPlacement.Top
    NativeDropdownPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeDropdownPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeDropdownPlacement.Right -> NativePopupPlacement.Right
    NativeDropdownPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeDropdownPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeDropdownPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeDropdownPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeDropdownPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeDropdownPlacement.Left -> NativePopupPlacement.Left
    NativeDropdownPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

/**
 * @author ltty
 */
enum class NativeDropdownSize {
    Small,
    Medium,
    Large,
    Huge,
}

private data class NativeDropdownSizeSpec(
    val itemMinHeight: Dp,
    val textSize: Int,
    val iconSize: Dp,
    val panelPaddingHorizontal: Dp,
    val panelPaddingVertical: Dp,
    val optionPrefixWidth: Dp,
    val optionIconPrefixWidth: Dp,
    val optionSuffixWidth: Dp,
    val optionIconSuffixWidth: Dp,
)

private fun dropdownSizeSpec(
    size: NativeDropdownSize,
    optionTextSizeOverride: Int? = null,
    optionIconSizeOverride: Dp? = null,
): NativeDropdownSizeSpec {
    val spec = when (size) {
        NativeDropdownSize.Small -> NativeDropdownSizeSpec(
            itemMinHeight = 28.dp,
            textSize = 14,
            iconSize = 14.dp,
            panelPaddingHorizontal = 0.dp,
            panelPaddingVertical = 4.dp,
            optionPrefixWidth = 14.dp,
            optionIconPrefixWidth = 36.dp,
            optionSuffixWidth = 14.dp,
            optionIconSuffixWidth = 32.dp,
        )

        NativeDropdownSize.Medium -> NativeDropdownSizeSpec(
            itemMinHeight = 34.dp,
            textSize = 14,
            iconSize = 16.dp,
            panelPaddingHorizontal = 0.dp,
            panelPaddingVertical = 4.dp,
            optionPrefixWidth = 14.dp,
            optionIconPrefixWidth = 36.dp,
            optionSuffixWidth = 14.dp,
            optionIconSuffixWidth = 32.dp,
        )

        NativeDropdownSize.Large -> NativeDropdownSizeSpec(
            itemMinHeight = 40.dp,
            textSize = 15,
            iconSize = 16.dp,
            panelPaddingHorizontal = 0.dp,
            panelPaddingVertical = 4.dp,
            optionPrefixWidth = 16.dp,
            optionIconPrefixWidth = 40.dp,
            optionSuffixWidth = 16.dp,
            optionIconSuffixWidth = 36.dp,
        )

        NativeDropdownSize.Huge -> NativeDropdownSizeSpec(
            itemMinHeight = 46.dp,
            textSize = 16,
            iconSize = 18.dp,
            panelPaddingHorizontal = 0.dp,
            panelPaddingVertical = 4.dp,
            optionPrefixWidth = 16.dp,
            optionIconPrefixWidth = 40.dp,
            optionSuffixWidth = 16.dp,
            optionIconSuffixWidth = 36.dp,
        )
    }
    return spec.copy(
        textSize = optionTextSizeOverride ?: spec.textSize,
        iconSize = optionIconSizeOverride ?: spec.iconSize,
    )
}

/**
 * @author ltty
 */
data class NativeDropdownRenderScope(
    val option: NativeDropdownOption,
    val node: @Composable () -> Unit,
    val onSelect: () -> Unit,
)

private sealed interface NativeDropdownListItem {
    val key: Any

    data class OptionEntry(
        val option: NativeDropdownOption,
    ) : NativeDropdownListItem {
        override val key: Any = option.key
    }

    data class GroupHeaderEntry(
        val group: NativeDropdownGroupOption,
    ) : NativeDropdownListItem {
        override val key: Any = group.key
    }

    data class DividerEntry(
        val divider: NativeDropdownDividerOption,
    ) : NativeDropdownListItem {
        override val key: Any = divider.key
    }

    data class RenderEntry(
        val render: NativeDropdownRenderOption,
    ) : NativeDropdownListItem {
        override val key: Any = render.key
    }
}

private fun dropdownMaxLabelChars(size: NativeDropdownSize): Int {
    return when (size) {
        NativeDropdownSize.Small -> 12
        NativeDropdownSize.Medium -> 13
        NativeDropdownSize.Large -> 14
        NativeDropdownSize.Huge -> 15
    }
}

private fun flattenDropdownItems(options: List<NativeDropdownNode>): List<NativeDropdownListItem> {
    return buildList {
        options.forEach { node ->
            when (node) {
                is NativeDropdownOption -> {
                    if (node.show) add(NativeDropdownListItem.OptionEntry(node))
                }

                is NativeDropdownGroupOption -> {
                    if (!node.show) return@forEach
                    add(NativeDropdownListItem.GroupHeaderEntry(node))
                    node.children.forEach { child ->
                        if (child.show) add(NativeDropdownListItem.OptionEntry(child))
                    }
                }

                is NativeDropdownDividerOption -> {
                    if (node.show) add(NativeDropdownListItem.DividerEntry(node))
                }

                is NativeDropdownRenderOption -> {
                    if (node.show) add(NativeDropdownListItem.RenderEntry(node))
                }
            }
        }
    }
}

private fun dropdownListItemKey(item: NativeDropdownListItem): String {
    return when (item) {
        is NativeDropdownListItem.OptionEntry -> "option-${item.option.key}"
        is NativeDropdownListItem.GroupHeaderEntry -> "group-${item.group.key}"
        is NativeDropdownListItem.DividerEntry -> "divider-${item.divider.key}"
        is NativeDropdownListItem.RenderEntry -> "render-${item.render.key}"
    }
}

private fun estimateDropdownLabelWidthPx(
    options: List<NativeDropdownNode>,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    textStyle: TextStyle,
): Int {
    var maxWidth = 0
    flattenDropdownItems(options).forEach { item ->
        when (item) {
            is NativeDropdownListItem.OptionEntry -> {
                maxWidth = max(
                    maxWidth,
                    textMeasurer.measure(AnnotatedString(item.option.label), style = textStyle).size.width,
                )
            }

            is NativeDropdownListItem.GroupHeaderEntry -> {
                maxWidth = max(
                    maxWidth,
                    textMeasurer.measure(
                        AnnotatedString(item.group.label),
                        style = textStyle.copy(fontWeight = FontWeight.Medium),
                    ).size.width,
                )
            }

            is NativeDropdownListItem.DividerEntry,
            is NativeDropdownListItem.RenderEntry -> Unit
        }
    }
    return maxWidth
}

private fun estimateDropdownLabelMaxChars(
    options: List<NativeDropdownNode>,
): Int {
    var maxChars = 0
    flattenDropdownItems(options).forEach { item ->
        when (item) {
            is NativeDropdownListItem.OptionEntry -> {
                maxChars = max(maxChars, item.option.label.length)
            }

            is NativeDropdownListItem.GroupHeaderEntry -> {
                maxChars = max(maxChars, item.group.label.length)
            }

            is NativeDropdownListItem.DividerEntry,
            is NativeDropdownListItem.RenderEntry -> Unit
        }
    }
    return maxChars
}

private fun menuShowsIcon(
    options: List<NativeDropdownNode>,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)?,
): Boolean {
    return options.any { node ->
        when (node) {
            is NativeDropdownOption -> renderIcon != null || node.icon != null
            is NativeDropdownGroupOption -> node.children.any { renderIcon != null || it.icon != null }
            is NativeDropdownDividerOption,
            is NativeDropdownRenderOption -> false
        }
    }
}

private fun menuHasSubmenu(options: List<NativeDropdownNode>): Boolean {
    return options.any { node ->
        when (node) {
            is NativeDropdownOption -> node.children.any {
                when (it) {
                    is NativeDropdownOption -> it.show
                    is NativeDropdownGroupOption -> it.show
                    is NativeDropdownDividerOption -> it.show
                    is NativeDropdownRenderOption -> it.show
                }
            }
            is NativeDropdownGroupOption -> node.children.any { it.children.isNotEmpty() }
            is NativeDropdownDividerOption,
            is NativeDropdownRenderOption -> false
        }
    }
}

private fun findDropdownActivePath(
    options: List<NativeDropdownNode>,
    value: Any?,
): List<Any> {
    if (value == null) return emptyList()
    options.forEach { node ->
        when (node) {
            is NativeDropdownOption -> {
                if (node.key == value) return listOf(node.key)
                val childPath = findDropdownActivePath(node.children, value)
                if (childPath.isNotEmpty()) {
                    return listOf(node.key) + childPath
                }
            }

            is NativeDropdownGroupOption -> {
                val childPath = findDropdownActivePath(node.children, value)
                if (childPath.isNotEmpty()) return childPath
            }

            is NativeDropdownDividerOption,
            is NativeDropdownRenderOption -> Unit
        }
    }
    return emptyList()
}

private fun findDropdownOption(
    options: List<NativeDropdownNode>,
    key: Any?,
): NativeDropdownOption? {
    if (key == null) return null
    options.forEach { node ->
        when (node) {
            is NativeDropdownOption -> {
                if (node.key == key) return node
                findDropdownOption(node.children, key)?.let { return it }
            }
            is NativeDropdownGroupOption -> {
                node.children.firstOrNull { it.key == key }?.let { return it }
                node.children.forEach { child ->
                    findDropdownOption(child.children, key)?.let { return it }
                }
            }
            is NativeDropdownDividerOption,
            is NativeDropdownRenderOption -> Unit
        }
    }
    return null
}

internal enum class NativeDropdownKeyboardDirection {
    Up,
    Down,
    Left,
    Right,
}

internal data class NativeDropdownKeyboardTarget(
    val key: Any,
    val option: NativeDropdownOption,
    val path: List<Any>,
    val parentKey: Any?,
    val siblingKeys: List<Any>,
    val childKeys: List<Any>,
    val hasVisibleChildren: Boolean,
)

/**
 * Dropdown groups are visual-only. Their visible options participate in the
 * surrounding menu level, which matches Naive UI's TreeMate traversal.
 */
internal class NativeDropdownKeyboardTree(options: List<NativeDropdownNode>) {
    private val targets = mutableMapOf<Any, NativeDropdownKeyboardTarget>()
    private var rootKeys: List<Any> = emptyList()

    init {
        rootKeys = buildLevel(nodes = options, parentPath = emptyList(), parentKey = null)
    }

    fun targetFor(key: Any?): NativeDropdownKeyboardTarget? = key?.let(targets::get)

    fun firstAvailable(): NativeDropdownKeyboardTarget? = firstAvailable(rootKeys)

    fun move(
        currentKey: Any?,
        direction: NativeDropdownKeyboardDirection,
    ): NativeDropdownKeyboardTarget? {
        val current = targetFor(currentKey) ?: return firstAvailable()
        return when (direction) {
            NativeDropdownKeyboardDirection.Up -> adjacentAvailable(current, -1)
            NativeDropdownKeyboardDirection.Down -> adjacentAvailable(current, 1)
            NativeDropdownKeyboardDirection.Left -> targetFor(current.parentKey)
            NativeDropdownKeyboardDirection.Right -> firstAvailable(current.childKeys)
        }
    }

    fun isLeaf(key: Any?): Boolean = targetFor(key)?.hasVisibleChildren == false

    private fun buildLevel(
        nodes: List<NativeDropdownNode>,
        parentPath: List<Any>,
        parentKey: Any?,
    ): List<Any> {
        val options = nodes.flatMap { node ->
            when (node) {
                is NativeDropdownOption -> if (node.show) listOf(node) else emptyList()
                is NativeDropdownGroupOption -> if (node.show) {
                    node.children.filter { it.show }
                } else {
                    emptyList()
                }
                is NativeDropdownDividerOption,
                is NativeDropdownRenderOption -> emptyList()
            }
        }
        val siblingKeys = options.map(NativeDropdownOption::key)
        options.forEach { option ->
            val path = parentPath + option.key
            val childKeys = buildLevel(
                nodes = option.children,
                parentPath = path,
                parentKey = option.key,
            )
            targets[option.key] = NativeDropdownKeyboardTarget(
                key = option.key,
                option = option,
                path = path,
                parentKey = parentKey,
                siblingKeys = siblingKeys,
                childKeys = childKeys,
                hasVisibleChildren = option.children.any { it.isVisible() },
            )
        }
        return siblingKeys
    }

    private fun adjacentAvailable(
        current: NativeDropdownKeyboardTarget,
        step: Int,
    ): NativeDropdownKeyboardTarget? {
        val available = current.siblingKeys.mapNotNull(targets::get).filterNot { it.option.disabled }
        val index = available.indexOfFirst { it.key == current.key }
        return available.getOrNull(index + step)
    }

    private fun firstAvailable(keys: List<Any>): NativeDropdownKeyboardTarget? {
        return keys.asSequence().mapNotNull(targets::get).firstOrNull { !it.option.disabled }
    }
}

private fun NativeDropdownNode.isVisible(): Boolean = when (this) {
    is NativeDropdownOption -> show
    is NativeDropdownGroupOption -> show
    is NativeDropdownDividerOption -> show
    is NativeDropdownRenderOption -> show
}

private fun mergeDropdownNodeProps(
    base: NativeDropdownNodeProps?,
    override: NativeDropdownNodeProps?,
): NativeDropdownNodeProps? {
    if (base == null && override == null) return null
    return NativeDropdownNodeProps(
        modifier = (base?.modifier ?: Modifier).then(override?.modifier ?: Modifier),
        onClick = when {
            base?.onClick != null && override?.onClick != null -> ({
                base.onClick.invoke()
                override.onClick.invoke()
            })
            override?.onClick != null -> override.onClick
            else -> base?.onClick
        },
        onPress = when {
            base?.onPress != null && override?.onPress != null -> ({
                base.onPress.invoke()
                override.onPress.invoke()
            })
            override?.onPress != null -> override.onPress
            else -> base?.onPress
        },
        onSecondaryClick = when {
            base?.onSecondaryClick != null && override?.onSecondaryClick != null -> ({ offset ->
                base.onSecondaryClick.invoke(offset)
                override.onSecondaryClick.invoke(offset)
            })
            override?.onSecondaryClick != null -> override.onSecondaryClick
            else -> base?.onSecondaryClick
        },
    )
}

private data class NativeDropdownPopupPositionProvider(
    val placement: NativeDropdownPlacement,
    val gapPx: Int,
    val marginPx: Int,
    val offsetXPx: Int,
    val offsetYPx: Int,
    val flip: Boolean,
    val onResolvedPlacement: (NativePopupPlacement) -> Unit,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gapPx,
        marginPx = marginPx,
        offset = NativeFollowerOffset(offsetXPx, offsetYPx),
        visualStartOffsetPx = 2,
        flip = flip,
        onResolvedPlacement = onResolvedPlacement,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}

private data class NativeDropdownSubMenuPositionProvider(
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = NativePopupPlacement.RightStart,
        gapPx = gapPx,
        marginPx = marginPx,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}

/**
 * @author ltty
 */
@Stable
class NativeDropdownController {
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null
    internal var toggleAction: (() -> Unit)? = null

    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
    fun toggle() = toggleAction?.invoke()
}

@Composable
fun rememberNativeDropdownController(): NativeDropdownController = remember { NativeDropdownController() }

internal data class NativeDropdownControllerActions(
    val open: () -> Unit,
    val close: () -> Unit,
    val toggle: () -> Unit,
)

internal class NativeDropdownControllerBinding {
    var disabled: Boolean = false
    var shown: Boolean = false
    var setShowTarget: (Boolean) -> Unit = {}

    fun open() {
        if (!disabled) setShowTarget(true)
    }

    fun close() = setShowTarget(false)

    fun toggle() {
        if (!disabled) setShowTarget(!shown)
    }
}

internal fun NativeDropdownController.install(actions: NativeDropdownControllerActions) {
    openAction = actions.open
    closeAction = actions.close
    toggleAction = actions.toggle
}

internal fun NativeDropdownController.uninstall(actions: NativeDropdownControllerActions) {
    if (openAction === actions.open) openAction = null
    if (closeAction === actions.close) closeAction = null
    if (toggleAction === actions.toggle) toggleAction = null
}

@Composable
private fun NativeDropdownPopupHost(
    show: Boolean,
    animated: Boolean,
    popupPositionProvider: PopupPositionProvider,
    properties: PopupProperties = PopupProperties(),
    onDismissRequest: () -> Unit,
    content: @Composable (visible: Boolean) -> Unit,
) {
    val exitDurationMs = if (animated) NativeDropdownUnmountDelayMillis else 0
    NativePopupTransitionHost(
        visible = show,
        popupPositionProvider = popupPositionProvider,
        focusable = properties.focusable,
        dismissOnBackPress = properties.dismissOnBackPress,
        dismissOnClickOutside = properties.dismissOnClickOutside,
        clippingEnabled = properties.clippingEnabled,
        exitDurationMillis = exitDurationMs,
        onDismissRequest = onDismissRequest,
        content = content,
    )
}

internal data class NativeDropdownManualPositionProvider(
    val placement: NativeDropdownPlacement,
    val xPx: Int,
    val yPx: Int,
    val gapPx: Int,
    val marginPx: Int,
    val flip: Boolean,
    val onResolvedPlacement: (NativePopupPlacement) -> Unit,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gapPx,
        marginPx = marginPx,
        absoluteAnchorBounds = IntRect(xPx, yPx, xPx, yPx),
        flip = flip,
        onResolvedPlacement = onResolvedPlacement,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}

@Composable
fun NativeDropdown(
    options: List<NativeDropdownNode>,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    trigger: NativeDropdownTrigger = NativeDropdownTrigger.Hover,
    placement: NativeDropdownPlacement = NativeDropdownPlacement.Bottom,
    size: NativeDropdownSize = NativeDropdownSize.Medium,
    value: Any? = null,
    show: Boolean? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    animated: Boolean = true,
    keyboard: Boolean = true,
    inverted: Boolean? = null,
    arrow: Boolean = false,
    flip: Boolean = true,
    x: Int? = null,
    y: Int? = null,
    xOffset: Dp = 0.dp,
    yOffset: Dp = 0.dp,
    maxHeight: Dp = 320.dp,
    menuWidth: Dp? = null,
    minMenuWidth: Dp? = null,
    maxMenuWidth: Dp? = null,
    scrollable: Boolean = false,
    optionTextSizeOverride: Int? = null,
    optionIconSizeOverride: Dp? = null,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)? = null,
    renderLabel: (@Composable (NativeDropdownNode) -> Unit)? = null,
    renderOption: (@Composable (NativeDropdownRenderScope) -> Unit)? = null,
    nodeProps: ((NativeDropdownOption) -> NativeDropdownNodeProps)? = null,
    menuProps: ((option: NativeDropdownOption?, options: List<NativeDropdownNode>) -> NativeDropdownMenuProps)? = null,
    style: NativeDropdownStyle = NativeDropdownStyle(),
    interactions: NativeDropdownInteractions = NativeDropdownInteractions(),
    controller: NativeDropdownController? = null,
    dismissOnClickOutside: Boolean = true,
    onClickOutside: (() -> Unit)? = null,
    onSelect: ((key: Any, option: NativeDropdownOption) -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val resolvedTrigger = nativeDropdownTriggerForCapabilities(trigger, supportsMouseHover)
    var innerShow by remember { mutableStateOf(false) }
    var triggerHovered by remember { mutableStateOf(false) }
    var menuPanelHovered by remember { mutableStateOf(false) }
    var menuHoverCount by remember { mutableStateOf(0) }
    var nestedMenuHoverCount by remember { mutableStateOf(0) }
    val hoverClockStart = remember { TimeSource.Monotonic.markNow() }
    var hoverKeepAliveUntilMs by remember { mutableStateOf(0L) }
    val scope = rememberCoroutineScope()
    var closeJob by remember { mutableStateOf<Job?>(null) }
    val mergedShow = show ?: innerShow
    val requestedPopupPlacement = placement.toNativePopupPlacement()
    var resolvedPopupPlacement by remember(requestedPopupPlacement) {
        mutableStateOf(requestedPopupPlacement)
    }
    val keyboardTree = remember(options) { NativeDropdownKeyboardTree(options) }
    var keyboardPendingPath by remember(keyboardTree) { mutableStateOf<List<Any>>(emptyList()) }
    val menuHovered = menuPanelHovered || menuHoverCount > 0
    val activeKeyPath = remember(options, value) { findDropdownActivePath(options, value) }
    val resolvedInverted = inverted ?: NativeThemeDefaults.componentDefaults.dropdown?.inverted ?: false
    val hasTriggerCustomization = style.trigger != null || interactions.trigger != null
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeDropdownTriggerScope) }
    triggerDispatcher.enabled = hasTriggerCustomization && !disabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    var triggerFocused by remember { mutableStateOf(false) }
    var triggerFocusInitialized by remember { mutableStateOf(false) }

    fun armHoverKeepAlive(extraMs: Long = 220L) {
        if (resolvedTrigger == NativeDropdownTrigger.Hover) {
            hoverKeepAliveUntilMs = hoverClockStart.elapsedNow().inWholeMilliseconds + extraMs
        }
    }

    fun clearHoverState() {
        closeJob?.cancel()
        closeJob = null
        triggerHovered = false
        menuPanelHovered = false
        menuHoverCount = 0
        nestedMenuHoverCount = 0
        hoverKeepAliveUntilMs = 0L
    }

    fun clearKeyboardPending() {
        keyboardPendingPath = emptyList()
    }

    fun setShow(next: Boolean) {
        if (next && disabled) return
        if (next == mergedShow) return
        if (show == null) {
            innerShow = next
        }
        onShowChange?.invoke(next)
        if (next) armHoverKeepAlive()
        if (!next) {
            clearHoverState()
            clearKeyboardPending()
        }
    }

    fun scheduleHide() {
        closeJob?.cancel()
        closeJob = scope.launch {
            delay(180)
            val now = hoverClockStart.elapsedNow().inWholeMilliseconds
            if (!triggerHovered && !menuHovered && nestedMenuHoverCount <= 0 && now >= hoverKeepAliveUntilMs) {
                setShow(false)
            }
        }
    }

    val controllerBinding = remember { NativeDropdownControllerBinding() }
    controllerBinding.disabled = disabled
    controllerBinding.shown = nativeDropdownIsVisible(disabled, mergedShow)
    controllerBinding.setShowTarget = ::setShow
    val controllerActions = remember(controllerBinding) {
        NativeDropdownControllerActions(
            open = controllerBinding::open,
            close = controllerBinding::close,
            toggle = controllerBinding::toggle,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose { controller?.uninstall(controllerActions) }
    }

    LaunchedEffect(disabled) {
        if (disabled) {
            clearHoverState()
            clearKeyboardPending()
            if (show == null) innerShow = false
            if (mergedShow) onShowChange?.invoke(false)
        }
    }

    LaunchedEffect(triggerFocused, hasTriggerCustomization) {
        if (triggerFocusInitialized) {
            if (hasTriggerCustomization) currentInteractions.trigger?.onFocusChange?.invoke(triggerFocused)
        } else {
            triggerFocusInitialized = true
        }
    }

    LaunchedEffect(mergedShow, resolvedTrigger, triggerHovered, menuHovered, nestedMenuHoverCount) {
        if (!nativeDropdownIsVisible(disabled, mergedShow) || resolvedTrigger != NativeDropdownTrigger.Hover) {
            return@LaunchedEffect
        }
        if (triggerHovered || menuHovered || nestedMenuHoverCount > 0) {
            closeJob?.cancel()
        } else {
            scheduleHide()
        }
    }

    val provider = remember(placement, resolvedTrigger, x, y, xOffset, yOffset, density, arrow, flip) {
        val gapPx = with(density) {
            when {
                arrow -> 2.dp.roundToPx()
                resolvedTrigger == NativeDropdownTrigger.Hover -> 0.dp.roundToPx()
                else -> 6.dp.roundToPx()
            }
        }
        val marginPx = with(density) { 8.dp.roundToPx() }
        if (resolvedTrigger == NativeDropdownTrigger.Manual && x != null && y != null) {
            NativeDropdownManualPositionProvider(
                placement = placement,
                xPx = x,
                yPx = y,
                gapPx = gapPx,
                marginPx = marginPx,
                flip = flip,
                onResolvedPlacement = { resolvedPopupPlacement = it },
            )
        } else {
            NativeDropdownPopupPositionProvider(
                placement = placement,
                gapPx = gapPx,
                marginPx = marginPx,
                offsetXPx = with(density) { xOffset.roundToPx() },
                offsetYPx = with(density) { yOffset.roundToPx() },
                flip = flip,
                onResolvedPlacement = { resolvedPopupPlacement = it },
            )
        }
    }

    fun toggleFromClickTrigger() {
        setShow(!mergedShow)
    }

    fun activateTriggerFromPointer() {
        val builtIn = {
            if (resolvedTrigger == NativeDropdownTrigger.Click) toggleFromClickTrigger()
        }
        if (hasTriggerCustomization) {
            triggerDispatcher.performPointerClick(NativeDropdownTriggerScope, builtIn)
        } else {
            builtIn()
        }
    }

    fun activateTriggerFromKeyboard() {
        val builtIn = { toggleFromClickTrigger() }
        if (hasTriggerCustomization) {
            triggerDispatcher.performClick(NativeDropdownTriggerScope, builtIn)
        } else {
            builtIn()
        }
    }

    fun moveKeyboard(direction: NativeDropdownKeyboardDirection): Boolean {
        val target = keyboardTree.move(keyboardPendingPath.lastOrNull(), direction) ?: return false
        keyboardPendingPath = target.path
        return true
    }

    fun handlePopupKeyEvent(event: KeyEvent): Boolean {
        if (!keyboard || event.type != KeyEventType.KeyDown) return false
        return when (event.key) {
            Key.DirectionDown -> {
                moveKeyboard(NativeDropdownKeyboardDirection.Down)
                true
            }
            Key.DirectionUp -> {
                moveKeyboard(NativeDropdownKeyboardDirection.Up)
                true
            }
            Key.DirectionRight -> {
                moveKeyboard(NativeDropdownKeyboardDirection.Right)
                true
            }
            Key.DirectionLeft -> {
                moveKeyboard(NativeDropdownKeyboardDirection.Left)
                true
            }
            Key.Enter,
            Key.NumPadEnter -> {
                val target = keyboardTree.targetFor(keyboardPendingPath.lastOrNull())
                if (target != null && !target.option.disabled && keyboardTree.isLeaf(target.key)) {
                    onSelect?.invoke(target.key, target.option)
                    setShow(false)
                    val optionScope = NativeDropdownPartScope(
                        part = NativeDropdownPart.Option,
                        nodeKey = target.key,
                        nodeType = NativeDropdownNodeType.Option,
                        level = target.path.lastIndex.coerceAtLeast(0),
                    )
                    val menuScope = NativeDropdownPartScope(
                        part = NativeDropdownPart.Menu,
                        nodeKey = target.path.dropLast(1).lastOrNull(),
                        nodeType = NativeDropdownNodeType.Menu,
                        level = target.path.lastIndex.coerceAtLeast(0),
                    )
                    dispatchNativeInteraction(
                        part = currentInteractions.resolve(optionScope),
                        root = currentInteractions.resolve(menuScope),
                        partIsRoot = false,
                        kind = NativeInteractionKind.Click,
                        event = NativePointerEvent(
                            position = Offset.Zero,
                            button = NativePointerButton.Keyboard,
                            modifiers = NativeKeyModifiers(),
                        ),
                    )
                }
                target != null
            }
            Key.Escape -> {
                if (nativeDropdownIsVisible(disabled, mergedShow)) setShow(false)
                true
            }
            else -> false
        }
    }

    val clickTrigger = resolvedTrigger == NativeDropdownTrigger.Click
    val keyboardClickTrigger = nativeDropdownSupportsKeyboardTrigger(
        trigger = resolvedTrigger,
        disabled = disabled,
        keyboard = keyboard,
    )
    val clickTriggerModifier = if (clickTrigger) {
        rememberNativeClickTriggerModifier(
            enabled = keyboardClickTrigger,
            onActivate = ::activateTriggerFromKeyboard,
        )
    } else {
        Modifier
    }
    val triggerState = nativeDropdownPartState(
        scope = NativeDropdownTriggerScope,
        disabled = disabled,
        hovered = triggerHovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = triggerFocused,
        expanded = mergedShow,
        inverted = resolvedInverted,
    )
    val triggerStyleModifier = style.trigger?.resolve(triggerState) ?: Modifier

    NativeComponentInspection(
        component = "NativeDropdown",
        modifier = modifier.then(triggerStyleModifier),
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "trigger" to nativeInspectionChoice(trigger),
            "placement" to nativeInspectionChoice(placement),
            "size" to nativeInspectionChoice(size),
            "expanded" to nativeInspectionBoolean(mergedShow),
            "arrow" to nativeInspectionBoolean(arrow),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .onFocusChanged { triggerFocused = it.isFocused || it.hasFocus }
            .nativeOnPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(true)
                armHoverKeepAlive()
                if (!disabled && resolvedTrigger == NativeDropdownTrigger.Hover) {
                    closeJob?.cancel()
                    setShow(true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(false)
                if (resolvedTrigger == NativeDropdownTrigger.Hover) {
                    scheduleHide()
                }
            }
            .pointerInput(resolvedTrigger, disabled, mergedShow, hasTriggerCustomization) {
                if (disabled || (!hasTriggerCustomization && resolvedTrigger != NativeDropdownTrigger.Click)) {
                    return@pointerInput
                }
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (up != null) {
                        activateTriggerFromPointer()
                    }
                }
            }
            .then(clickTriggerModifier)
            .then(
                if (hasTriggerCustomization) {
                    Modifier
                        .onGloballyPositioned(triggerDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(triggerDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            ),
    ) {
        if (keyboardClickTrigger) {
            NativeClickTriggerActivationScope(onActivate = ::activateTriggerFromKeyboard) {
                content()
            }
        } else {
            content()
        }

        NativeDropdownPopupHost(
            show = nativeDropdownIsVisible(disabled, mergedShow),
            animated = animated,
            popupPositionProvider = provider,
            properties = PopupProperties(
                focusable = keyboard,
                dismissOnBackPress = keyboard,
                dismissOnClickOutside = dismissOnClickOutside,
            ),
            onDismissRequest = {
                onClickOutside?.invoke()
                if (nativeDropdownDismissesOnOutsideClick(resolvedTrigger)) setShow(false)
            },
        ) { popupVisible ->
            NativeDropdownPopupMenu(
                options = options,
                menuSize = size,
                inverted = resolvedInverted,
                animated = animated,
                visible = popupVisible,
                interactive = popupVisible && !disabled,
                keyboard = keyboard,
                keyboardPendingPath = keyboardPendingPath,
                placement = resolvedPopupPlacement,
                arrow = arrow,
                maxHeight = maxHeight,
                menuWidth = menuWidth,
                minMenuWidth = minMenuWidth,
                maxMenuWidth = maxMenuWidth,
                scrollable = scrollable,
                optionTextSizeOverride = optionTextSizeOverride,
                optionIconSizeOverride = optionIconSizeOverride,
                activeKeyPath = activeKeyPath,
                renderIcon = renderIcon,
                renderLabel = renderLabel,
                renderOption = renderOption,
                nodeProps = nodeProps,
                menuProps = menuProps,
                onPointerEnter = {
                    menuPanelHovered = true
                    armHoverKeepAlive()
                    closeJob?.cancel()
                },
                onPointerExit = {
                    menuPanelHovered = false
                    if (resolvedTrigger == NativeDropdownTrigger.Hover) {
                        scheduleHide()
                    }
                },
                onHoverDelta = { delta ->
                    menuHoverCount = (menuHoverCount + delta).coerceAtLeast(0)
                    if (delta > 0) {
                        armHoverKeepAlive()
                        closeJob?.cancel()
                    } else if (resolvedTrigger == NativeDropdownTrigger.Hover) {
                        scheduleHide()
                    }
                },
                onNestedPopupHoverDelta = { delta ->
                    nestedMenuHoverCount = (nestedMenuHoverCount + delta).coerceAtLeast(0)
                    if (delta > 0) {
                        armHoverKeepAlive()
                        closeJob?.cancel()
                    } else if (resolvedTrigger == NativeDropdownTrigger.Hover) {
                        scheduleHide()
                    }
                },
                onKeyboardEvent = ::handlePopupKeyEvent,
                onPointerInteraction = ::clearKeyboardPending,
                onSelect = { key, option ->
                    onSelect?.invoke(key, option)
                    setShow(false)
                },
                parentOption = null,
                level = 0,
                style = style,
                interactions = interactions,
            )
        }
    }
    }
}

private fun NativePopupPlacement.dropdownArrowHorizontalAlignment(): Alignment {
    return when (this) {
        NativePopupPlacement.TopStart,
        NativePopupPlacement.BottomStart -> Alignment.BottomStart
        NativePopupPlacement.TopEnd,
        NativePopupPlacement.BottomEnd -> Alignment.BottomEnd
        else -> Alignment.BottomCenter
    }
}

private fun NativePopupPlacement.dropdownArrowVerticalAlignment(): Alignment {
    return when (this) {
        NativePopupPlacement.LeftStart,
        NativePopupPlacement.RightStart -> Alignment.TopCenter
        NativePopupPlacement.LeftEnd,
        NativePopupPlacement.RightEnd -> Alignment.BottomCenter
        else -> Alignment.Center
    }
}

private fun NativePopupPlacement.isVerticalDropdownArrow(): Boolean {
    return this == NativePopupPlacement.LeftStart ||
        this == NativePopupPlacement.Left ||
        this == NativePopupPlacement.LeftEnd ||
        this == NativePopupPlacement.RightStart ||
        this == NativePopupPlacement.Right ||
        this == NativePopupPlacement.RightEnd
}

internal enum class NativeDropdownArrowDirection {
    Up,
    Right,
    Down,
    Left,
}

internal fun nativeDropdownArrowDirectionForPlacement(
    placement: NativePopupPlacement,
): NativeDropdownArrowDirection {
    return when (placement) {
        NativePopupPlacement.BottomStart,
        NativePopupPlacement.Bottom,
        NativePopupPlacement.BottomEnd -> NativeDropdownArrowDirection.Up
        NativePopupPlacement.TopStart,
        NativePopupPlacement.Top,
        NativePopupPlacement.TopEnd -> NativeDropdownArrowDirection.Down
        NativePopupPlacement.RightStart,
        NativePopupPlacement.Right,
        NativePopupPlacement.RightEnd -> NativeDropdownArrowDirection.Left
        NativePopupPlacement.LeftStart,
        NativePopupPlacement.Left,
        NativePopupPlacement.LeftEnd -> NativeDropdownArrowDirection.Right
    }
}

@Composable
private fun NativeDropdownArrow(
    placement: NativePopupPlacement,
    color: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    val vertical = placement.isVerticalDropdownArrow()
    Canvas(modifier = modifier.size(if (vertical) 6.dp else 12.dp, if (vertical) 12.dp else 6.dp)) {
        val path = Path().apply {
            when (nativeDropdownArrowDirectionForPlacement(placement)) {
                NativeDropdownArrowDirection.Up -> {
                    moveTo(0f, size.height)
                    lineTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                }
                NativeDropdownArrowDirection.Down -> {
                    moveTo(0f, 0f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(size.width, 0f)
                }
                NativeDropdownArrowDirection.Left -> {
                    moveTo(size.width, 0f)
                    lineTo(0f, size.height / 2f)
                    lineTo(size.width, size.height)
                }
                NativeDropdownArrowDirection.Right -> {
                    moveTo(0f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(0f, size.height)
                }
            }
            close()
        }
        drawPath(path = path, color = color)
        drawPath(path = path, color = borderColor, style = Stroke(width = 1f, cap = StrokeCap.Round))
    }
}

@Composable
private fun NativeDropdownPopupMenu(
    options: List<NativeDropdownNode>,
    menuSize: NativeDropdownSize,
    inverted: Boolean,
    animated: Boolean,
    visible: Boolean,
    interactive: Boolean,
    keyboard: Boolean,
    keyboardPendingPath: List<Any>,
    placement: NativePopupPlacement,
    arrow: Boolean,
    maxHeight: Dp,
    menuWidth: Dp?,
    minMenuWidth: Dp?,
    maxMenuWidth: Dp?,
    scrollable: Boolean,
    optionTextSizeOverride: Int?,
    optionIconSizeOverride: Dp?,
    activeKeyPath: List<Any>,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)?,
    renderLabel: (@Composable (NativeDropdownNode) -> Unit)?,
    renderOption: (@Composable (NativeDropdownRenderScope) -> Unit)?,
    nodeProps: ((NativeDropdownOption) -> NativeDropdownNodeProps)?,
    menuProps: ((option: NativeDropdownOption?, options: List<NativeDropdownNode>) -> NativeDropdownMenuProps)?,
    onPointerEnter: () -> Unit,
    onPointerExit: () -> Unit,
    onHoverDelta: (Int) -> Unit = {},
    onNestedPopupHoverDelta: (Int) -> Unit = {},
    onKeyboardEvent: (KeyEvent) -> Boolean,
    onPointerInteraction: () -> Unit,
    onSelect: (Any, NativeDropdownOption) -> Unit,
    parentOption: NativeDropdownOption?,
    level: Int,
    style: NativeDropdownStyle,
    interactions: NativeDropdownInteractions,
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    val motion = NativeThemeDefaults.motion
    val density = androidx.compose.ui.platform.LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val spec = remember(menuSize, optionTextSizeOverride, optionIconSizeOverride) {
        dropdownSizeSpec(
            size = menuSize,
            optionTextSizeOverride = optionTextSizeOverride,
            optionIconSizeOverride = optionIconSizeOverride,
        )
    }
    val visibleItems = remember(options) { flattenDropdownItems(options) }
    val resolvedMenuProps = remember(menuProps, parentOption, options) {
        menuProps?.invoke(parentOption, options) ?: NativeDropdownMenuProps()
    }
    val textMeasurer = rememberTextMeasurer()
    val showIcon = remember(options, renderIcon) { menuShowsIcon(options, renderIcon) }
    val hasSubmenu = remember(options) { menuHasSubmenu(options) }
    var expandedChildKey by remember(options) { mutableStateOf<Any?>(null) }
    val panelEasing = if (visible) NativeDropdownEaseOut else NativeDropdownEaseIn
    val panelAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(if (animated) NativeDropdownTransitionMillis else 0, easing = panelEasing),
        label = "nativeDropdownPanelAlpha",
    )
    val panelScale by animateFloatAsState(
        targetValue = if (visible) 1f else NativeDropdownPanelHiddenScale,
        animationSpec = tween(if (animated) NativeDropdownTransitionMillis else 0, easing = panelEasing),
        label = "nativeDropdownPanelScale",
    )
    val panelTransformOrigin = remember(placement) { nativePopupTransformOrigin(placement) }
    val bgColor = if (inverted) tokens.invertedMenuBackground else tokens.menuBackground
    val borderColor = if (inverted) tokens.invertedMenuBorder else tokens.menuBorder
    var renderEntryMaxWidthPx by remember(options) { mutableStateOf(0) }
    var pendingKey by remember(options) { mutableStateOf<Any?>(null) }
    val keyboardExpandedPath = if (keyboardPendingPath.isEmpty()) {
        emptyList()
    } else {
        keyboardPendingPath.dropLast(1)
    }
    val measuredMenuWidth = with(density) {
        val measuredLabelWidth = estimateDropdownLabelWidthPx(
            options = options,
            textMeasurer = textMeasurer,
            textStyle = TextStyle(fontSize = spec.textSize.sp),
        )
        val oneCharWidth = textMeasurer.measure(
            AnnotatedString("字"),
            style = TextStyle(fontSize = spec.textSize.sp),
        ).size.width
        val charBasedWidth = estimateDropdownLabelMaxChars(options) * oneCharWidth
        val labelWidth = max(measuredLabelWidth, charBasedWidth)
        val prefixWidth = if (showIcon) spec.optionIconPrefixWidth.roundToPx() else spec.optionPrefixWidth.roundToPx()
        val suffixWidth = if (hasSubmenu) {
            spec.optionIconSuffixWidth.roundToPx()
        } else {
            spec.optionSuffixWidth.roundToPx()
        }
        val horizontalPadding = (spec.panelPaddingHorizontal * 2).roundToPx()
        val optionOuterInset = with(density) { 6.dp.roundToPx() }
        val minWidth = minMenuWidth ?: (oneCharWidth + prefixWidth + suffixWidth + horizontalPadding + optionOuterInset).toDp()
        val maxWidth = maxMenuWidth ?: with(density) { (windowInfo.containerSize.width * 0.8f).toDp() }
        val optionContentWidth = labelWidth + prefixWidth + suffixWidth + horizontalPadding + optionOuterInset + 8.dp.roundToPx()
        max(optionContentWidth, renderEntryMaxWidthPx).toDp().coerceIn(minWidth, maxWidth)
    }
    val resolvedMenuWidth = resolvedMenuProps.width ?: menuWidth ?: measuredMenuWidth
    val resolvedMaxHeight = resolvedMenuProps.maxHeight ?: maxHeight
    val widthModifier = Modifier.width(resolvedMenuWidth)
    val listState = rememberLazyListState()
    var menuHovered by remember { mutableStateOf(false) }
    var menuArrowHovered by remember { mutableStateOf(false) }
    val panelShape = RoundedCornerShape(3.dp)
    val menuScope = remember(parentOption?.key, level) {
        NativeDropdownPartScope(
            part = NativeDropdownPart.Menu,
            nodeKey = parentOption?.key,
            nodeType = NativeDropdownNodeType.Menu,
            level = level,
        )
    }
    val menuArrowScope = remember(menuScope) { menuScope.withPart(NativeDropdownPart.Arrow) }
    val hasCustomization = style != NativeDropdownStyle() || interactions != NativeDropdownInteractions()
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val dispatcher = remember(menuScope) { NativePartInteractionDispatcher(menuScope) }
    dispatcher.enabled = hasCustomization && interactive
    dispatcher.resolveInteractions = currentInteractions::resolve
    dispatcher.isPartEnabled = { scope ->
        when (scope.nodeType) {
            NativeDropdownNodeType.Option -> findDropdownOption(options, scope.nodeKey)?.disabled != true
            else -> true
        }
    }
    val menuState = nativeDropdownPartState(
        scope = menuScope,
        disabled = !interactive,
        hovered = menuHovered,
        pressed = dispatcher.pressedPart != null,
        expanded = visible,
        inverted = inverted,
    )
    val menuArrowState = nativeDropdownPartState(
        scope = menuArrowScope,
        disabled = !interactive,
        hovered = menuArrowHovered,
        pressed = dispatcher.pressedPart == menuArrowScope,
        expanded = visible,
        inverted = inverted,
    )

    NativeComponentInspection(
        component = "NativeDropdown",
        modifier = widthModifier.then(style.menu?.resolve(menuState) ?: Modifier),
        part = "menu",
        state = menuState.state,
        properties = nativeInspectionProperties(
            "level" to nativeInspectionNumber(level),
            "placement" to nativeInspectionChoice(placement),
            "inverted" to nativeInspectionBoolean(inverted),
            "expanded" to nativeInspectionBoolean(visible),
        ),
    ) { inspectedModifier ->
    Column(
        modifier = inspectedModifier
            .onPreviewKeyEvent { event -> if (interactive && keyboard) onKeyboardEvent(event) else false }
            .graphicsLayer {
                alpha = if (panelAlpha <= 0.001f) 0f else 1f
                scaleX = panelScale
                scaleY = panelScale
                transformOrigin = panelTransformOrigin
                shadowElevation = 4.dp.toPx()
                shape = panelShape
                clip = false
            }
            .nativeOnPointerEvent(PointerEventType.Enter) {
                if (interactive) {
                    menuHovered = true
                    onPointerEnter()
                    if (hasCustomization) currentInteractions.menu?.onHoverChange?.invoke(true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move) { if (interactive) onPointerEnter() }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                if (interactive) {
                    menuHovered = false
                    onPointerExit()
                    if (hasCustomization) currentInteractions.menu?.onHoverChange?.invoke(false)
                }
            }
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClick(menuScope) {}
                        }
                } else {
                    Modifier
                },
            )
            .then(resolvedMenuProps.modifier),
    ) {
        val menuBody: @Composable (Modifier) -> Unit = { bodyModifier ->
            Box(
                modifier = bodyModifier
                    .background(bgColor, panelShape)
                    .padding(
                        horizontal = spec.panelPaddingHorizontal,
                        vertical = spec.panelPaddingVertical,
                    ),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = resolvedMaxHeight),
                ) {
                    items(
                        items = visibleItems,
                        key = ::dropdownListItemKey,
                    ) { item ->
                        when (item) {
                            is NativeDropdownListItem.OptionEntry -> {
                                val option = item.option
                                val activeIndex = activeKeyPath.indexOf(option.key)
                                NativeDropdownOptionRow(
                                    option = option,
                                    optionSize = menuSize,
                                    inverted = inverted,
                                    active = activeIndex == activeKeyPath.lastIndex && activeIndex != -1,
                                    childActive = activeIndex != -1 && activeIndex < activeKeyPath.lastIndex,
                                    pending = pendingKey == option.key || keyboardPendingPath.contains(option.key),
                                    expanded = expandedChildKey == option.key || keyboardExpandedPath.contains(option.key),
                                    onExpandedChange = { next ->
                                        expandedChildKey = when {
                                            next -> option.key
                                            expandedChildKey == option.key -> null
                                            else -> expandedChildKey
                                        }
                                    },
                                    renderIcon = renderIcon,
                                    renderLabel = renderLabel,
                                    renderOption = renderOption,
                                    nodeProps = nodeProps,
                                    onHoverDelta = onHoverDelta,
                                    onNestedPopupHoverDelta = onNestedPopupHoverDelta,
                                    onPendingChange = {
                                        pendingKey = it
                                        onPointerInteraction()
                                    },
                                    onSelect = onSelect,
                                    scrollable = scrollable,
                                    optionTextSizeOverride = optionTextSizeOverride,
                                    optionIconSizeOverride = optionIconSizeOverride,
                                    minMenuWidth = minMenuWidth,
                                    maxMenuWidth = maxMenuWidth,
                                    activeKeyPath = activeKeyPath,
                                    menuProps = menuProps,
                                    siblingHasIcon = showIcon,
                                    siblingHasSubmenu = hasSubmenu,
                                    interactive = interactive,
                                    keyboard = keyboard,
                                    keyboardPendingPath = keyboardPendingPath,
                                    onKeyboardEvent = onKeyboardEvent,
                                    onPointerInteraction = onPointerInteraction,
                                    level = level,
                                    style = style,
                                    interactions = interactions,
                                    dispatcher = dispatcher,
                                    hasCustomization = hasCustomization,
                                )
                            }

                            is NativeDropdownListItem.GroupHeaderEntry -> {
                                NativeDropdownGroupHeaderRow(
                                    group = item.group,
                                    spec = spec,
                                    inverted = inverted,
                                    renderLabel = renderLabel,
                                    onHoverDelta = onHoverDelta,
                                    siblingHasIcon = showIcon,
                                    siblingHasSubmenu = hasSubmenu,
                                    interactive = interactive,
                                    level = level,
                                    style = style,
                                    dispatcher = dispatcher,
                                    hasCustomization = hasCustomization,
                                )
                            }

                            is NativeDropdownListItem.DividerEntry -> {
                                val dividerScope = remember(item.divider.key, level) {
                                    NativeDropdownPartScope(
                                        part = NativeDropdownPart.Divider,
                                        nodeKey = item.divider.key,
                                        nodeType = NativeDropdownNodeType.Divider,
                                        level = level,
                                    )
                                }
                                var dividerHovered by remember(item.divider.key, level) { mutableStateOf(false) }
                                val dividerState = nativeDropdownPartState(
                                    scope = dividerScope,
                                    disabled = !interactive,
                                    hovered = dividerHovered,
                                    pressed = dispatcher.pressedPart == dividerScope,
                                    expanded = visible,
                                    inverted = inverted,
                                )
                                Box(
                                    modifier = nativeTrackedPartModifier(
                                        modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .heightIn(min = 1.dp)
                                        .background(if (inverted) tokens.invertedDivider else tokens.divider)
                                        .then(style.divider?.resolve(dividerState) ?: Modifier)
                                        .nativePartInspection(
                                            component = "NativeDropdown",
                                            part = "divider",
                                            stableKey = nativeInspectionCompositeKey(item.divider.key, level),
                                            state = dividerState.state,
                                            properties = nativeInspectionProperties(
                                                "level" to nativeInspectionNumber(level),
                                            ),
                                        ),
                                        dispatcher = dispatcher,
                                        part = dividerScope,
                                        enabled = hasCustomization,
                                        hovered = dividerHovered,
                                        onHoverChange = { dividerHovered = it },
                                    ),
                                )
                            }

                            is NativeDropdownListItem.RenderEntry -> {
                                NativeDropdownRenderRow(
                                    node = item.render,
                                    onHoverDelta = onHoverDelta,
                                    interactive = interactive,
                                    onMeasuredWidth = { width ->
                                        if (width > renderEntryMaxWidthPx) {
                                            renderEntryMaxWidthPx = width
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
                if (scrollable) {
                    NativeLazyVerticalScrollbar(
                        state = listState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .heightIn(max = resolvedMaxHeight)
                            .fillMaxHeight(),
                        visible = menuHovered || listState.isScrollInProgress,
                        itemSize = spec.itemMinHeight,
                    )
                }
            }
        }
        val horizontalArrow: @Composable () -> Unit = {
            Box(
                modifier = Modifier.fillMaxWidth().height(6.dp),
                contentAlignment = placement.dropdownArrowHorizontalAlignment(),
            ) {
                NativeDropdownArrow(
                    placement = placement,
                    color = bgColor,
                    borderColor = borderColor,
                    modifier = nativeTrackedPartModifier(
                        modifier = (style.arrow?.resolve(menuArrowState) ?: Modifier).nativePartInspection(
                            component = "NativeDropdown",
                            part = "arrow",
                            stableKey = nativeInspectionCompositeKey(parentOption?.key, level, "popup"),
                            state = menuArrowState.state,
                            properties = nativeInspectionProperties(
                                "level" to nativeInspectionNumber(level),
                            ),
                        ),
                        dispatcher = dispatcher,
                        part = menuArrowScope,
                        enabled = hasCustomization,
                        hovered = menuArrowHovered,
                        onHoverChange = { menuArrowHovered = it },
                    ),
                )
            }
        }
        val verticalArrow: @Composable () -> Unit = {
            Box(
                modifier = Modifier.width(6.dp),
                contentAlignment = placement.dropdownArrowVerticalAlignment(),
            ) {
                NativeDropdownArrow(
                    placement = placement,
                    color = bgColor,
                    borderColor = borderColor,
                    modifier = nativeTrackedPartModifier(
                        modifier = (style.arrow?.resolve(menuArrowState) ?: Modifier).nativePartInspection(
                            component = "NativeDropdown",
                            part = "arrow",
                            stableKey = nativeInspectionCompositeKey(parentOption?.key, level, "popup"),
                            state = menuArrowState.state,
                            properties = nativeInspectionProperties(
                                "level" to nativeInspectionNumber(level),
                            ),
                        ),
                        dispatcher = dispatcher,
                        part = menuArrowScope,
                        enabled = hasCustomization,
                        hovered = menuArrowHovered,
                        onHoverChange = { menuArrowHovered = it },
                    ),
                )
            }
        }

        if (!arrow) {
            menuBody(Modifier.fillMaxWidth())
        } else {
            when (placement) {
                NativePopupPlacement.BottomStart,
                NativePopupPlacement.Bottom,
                NativePopupPlacement.BottomEnd -> Column(Modifier.fillMaxWidth()) {
                    horizontalArrow()
                    menuBody(Modifier.fillMaxWidth())
                }
                NativePopupPlacement.TopStart,
                NativePopupPlacement.Top,
                NativePopupPlacement.TopEnd -> Column(Modifier.fillMaxWidth()) {
                    menuBody(Modifier.fillMaxWidth())
                    horizontalArrow()
                }
                NativePopupPlacement.RightStart,
                NativePopupPlacement.Right,
                NativePopupPlacement.RightEnd -> Row(Modifier.fillMaxWidth()) {
                    verticalArrow()
                    menuBody(Modifier.weight(1f))
                }
                NativePopupPlacement.LeftStart,
                NativePopupPlacement.Left,
                NativePopupPlacement.LeftEnd -> Row(Modifier.fillMaxWidth()) {
                    menuBody(Modifier.weight(1f))
                    verticalArrow()
                }
            }
        }
    }
    }
}

@Composable
private fun NativeDropdownGroupHeaderRow(
    group: NativeDropdownGroupOption,
    spec: NativeDropdownSizeSpec,
    inverted: Boolean,
    renderLabel: (@Composable (NativeDropdownNode) -> Unit)?,
    onHoverDelta: (Int) -> Unit,
    siblingHasIcon: Boolean,
    siblingHasSubmenu: Boolean,
    interactive: Boolean,
    level: Int,
    style: NativeDropdownStyle,
    dispatcher: NativePartInteractionDispatcher<NativeDropdownPartScope>,
    hasCustomization: Boolean,
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    var groupHoverReported by remember(group.key) { mutableStateOf(false) }
    var groupHovered by remember(group.key, level) { mutableStateOf(false) }
    var iconHovered by remember(group.key, level) { mutableStateOf(false) }
    var labelHovered by remember(group.key, level) { mutableStateOf(false) }
    val groupScope = remember(group.key, level) {
        NativeDropdownPartScope(
            part = NativeDropdownPart.Group,
            nodeKey = group.key,
            nodeType = NativeDropdownNodeType.Group,
            level = level,
        )
    }
    val iconScope = remember(groupScope) { groupScope.withPart(NativeDropdownPart.Icon) }
    val labelScope = remember(groupScope) { groupScope.withPart(NativeDropdownPart.Label) }

    fun partState(scope: NativeDropdownPartScope, hovered: Boolean): NativeDropdownPartState {
        return nativeDropdownPartState(
            scope = scope,
            disabled = !interactive,
            hovered = hovered,
            pressed = dispatcher.pressedPart == scope,
            inverted = inverted,
        )
    }
    val groupState = partState(groupScope, groupHovered)
    val iconState = partState(iconScope, iconHovered)
    val labelState = partState(labelScope, labelHovered)

    fun reportGroupHover(hovered: Boolean) {
        if (hovered) {
            if (!groupHoverReported) {
                groupHoverReported = true
                onHoverDelta(1)
            }
        } else if (groupHoverReported) {
            groupHoverReported = false
            onHoverDelta(-1)
        }
    }

    DisposableEffect(group.key) {
        onDispose { reportGroupHover(false) }
    }

    Row(
        modifier = nativeTrackedPartModifier(
            modifier = Modifier
            .fillMaxWidth()
            .height(spec.itemMinHeight)
            .then(style.group?.resolve(groupState) ?: Modifier)
            .nativePartInspection(
                component = "NativeDropdown",
                part = "group",
                stableKey = nativeInspectionCompositeKey(group.key, level),
                state = groupState.state,
                properties = nativeInspectionProperties(
                    "level" to nativeInspectionNumber(level),
                ),
            )
            .nativeOnPointerEvent(PointerEventType.Enter) { if (interactive) reportGroupHover(true) }
            .nativeOnPointerEvent(PointerEventType.Exit) { if (interactive) reportGroupHover(false) },
            dispatcher = dispatcher,
            part = groupScope,
            enabled = hasCustomization,
            hovered = groupHovered,
            onHoverChange = { groupHovered = it },
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = if (group.icon != null) {
                nativeTrackedPartModifier(
                    modifier = Modifier
                        .width(if (siblingHasIcon) spec.optionIconPrefixWidth / 2 else spec.optionPrefixWidth / 2)
                        .then(style.icon?.resolve(iconState) ?: Modifier)
                        .nativePartInspection(
                            component = "NativeDropdown",
                            part = "icon",
                            stableKey = nativeInspectionCompositeKey(group.key, level),
                            state = iconState.state,
                        ),
                    dispatcher = dispatcher,
                    part = iconScope,
                    enabled = hasCustomization,
                    hovered = iconHovered,
                    onHoverChange = { iconHovered = it },
                )
            } else {
                Modifier.width(if (siblingHasIcon) spec.optionIconPrefixWidth / 2 else spec.optionPrefixWidth / 2)
            },
            contentAlignment = Alignment.Center,
        ) {
            group.icon?.invoke()
        }
        Box(
            modifier = nativeTrackedPartModifier(
                modifier = Modifier
                    .weight(1f)
                    .then(style.label?.resolve(labelState) ?: Modifier)
                    .nativePartInspection(
                        component = "NativeDropdown",
                        part = "label",
                        stableKey = nativeInspectionCompositeKey(group.key, level),
                        state = labelState.state,
                    ),
                dispatcher = dispatcher,
                part = labelScope,
                enabled = hasCustomization,
                hovered = labelHovered,
                onHoverChange = { labelHovered = it },
            ),
        ) {
            if (renderLabel != null) {
                renderLabel(group)
            } else {
                Text(
                    text = group.label,
                    color = if (inverted) tokens.invertedGroupText else tokens.groupText,
                    fontSize = (spec.textSize - 1).sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(if (siblingHasSubmenu) spec.optionIconSuffixWidth else spec.optionSuffixWidth))
    }
}

@Composable
private fun NativeDropdownRenderRow(
    node: NativeDropdownRenderOption,
    onHoverDelta: (Int) -> Unit,
    interactive: Boolean,
    onMeasuredWidth: (Int) -> Unit,
) {
    var renderHoverReported by remember(node.key) { mutableStateOf(false) }

    fun reportRenderHover(hovered: Boolean) {
        if (hovered) {
            if (!renderHoverReported) {
                renderHoverReported = true
                onHoverDelta(1)
            }
        } else if (renderHoverReported) {
            renderHoverReported = false
            onHoverDelta(-1)
        }
    }

    DisposableEffect(node.key) {
        onDispose { reportRenderHover(false) }
    }

    Box(
        modifier = Modifier
            .widthIn(min = 0.dp)
            .wrapContentWidth(unbounded = true, align = Alignment.Start)
            .nativeOnPointerEvent(PointerEventType.Enter) { if (interactive) reportRenderHover(true) }
            .nativeOnPointerEvent(PointerEventType.Exit) { if (interactive) reportRenderHover(false) }
            .onSizeChanged { onMeasuredWidth(it.width) }
            .padding(vertical = 0.dp),
    ) {
        SelectionContainer {
            node.render()
        }
    }
}

@Composable
private fun NativeDropdownOptionRow(
    option: NativeDropdownOption,
    optionSize: NativeDropdownSize,
    inverted: Boolean,
    active: Boolean,
    childActive: Boolean,
    pending: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)?,
    renderLabel: (@Composable (NativeDropdownNode) -> Unit)?,
    renderOption: (@Composable (NativeDropdownRenderScope) -> Unit)?,
    nodeProps: ((NativeDropdownOption) -> NativeDropdownNodeProps)?,
    onHoverDelta: (Int) -> Unit,
    onNestedPopupHoverDelta: (Int) -> Unit,
    onPendingChange: (Any?) -> Unit,
    onSelect: (Any, NativeDropdownOption) -> Unit,
    scrollable: Boolean,
    optionTextSizeOverride: Int?,
    optionIconSizeOverride: Dp?,
    minMenuWidth: Dp?,
    maxMenuWidth: Dp?,
    activeKeyPath: List<Any>,
    menuProps: ((option: NativeDropdownOption?, options: List<NativeDropdownNode>) -> NativeDropdownMenuProps)?,
    siblingHasIcon: Boolean,
    siblingHasSubmenu: Boolean,
    interactive: Boolean,
    keyboard: Boolean,
    keyboardPendingPath: List<Any>,
    onKeyboardEvent: (KeyEvent) -> Boolean,
    onPointerInteraction: () -> Unit,
    level: Int,
    style: NativeDropdownStyle,
    interactions: NativeDropdownInteractions,
    dispatcher: NativePartInteractionDispatcher<NativeDropdownPartScope>,
    hasCustomization: Boolean,
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    val motion = NativeThemeDefaults.motion
    val spec = remember(optionSize, optionTextSizeOverride, optionIconSizeOverride) {
        dropdownSizeSpec(
            size = optionSize,
            optionTextSizeOverride = optionTextSizeOverride,
            optionIconSizeOverride = optionIconSizeOverride,
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    var rowHovered by remember(option.key) { mutableStateOf(false) }
    var rowHoverReported by remember(option.key) { mutableStateOf(false) }
    var rowHoverVisible by remember(option.key) { mutableStateOf(false) }
    var rowHoverHideJob by remember(option.key) { mutableStateOf<Job?>(null) }
    val hasChildren = option.children.any {
        when (it) {
            is NativeDropdownOption -> it.show
            is NativeDropdownGroupOption -> it.show
            is NativeDropdownDividerOption -> it.show
            is NativeDropdownRenderOption -> it.show
        }
    }
    var subMenuHovered by remember(option.key) { mutableStateOf(false) }
    var subMenuHoverReported by remember(option.key) { mutableStateOf(false) }
    var subTreeHoverCount by remember(option.key) { mutableStateOf(0) }
    var subMenuCloseJob by remember(option.key) { mutableStateOf<Job?>(null) }
    val subScope = rememberCoroutineScope()
    val subMenuExpanded = hasChildren && expanded
    val mergedNodeProps = remember(option, nodeProps) {
        mergeDropdownNodeProps(nodeProps?.invoke(option), option.props)
    }
    val optionScope = remember(option.key, level) {
        NativeDropdownPartScope(
            part = NativeDropdownPart.Option,
            nodeKey = option.key,
            nodeType = NativeDropdownNodeType.Option,
            level = level,
        )
    }
    val iconScope = remember(optionScope) { optionScope.withPart(NativeDropdownPart.Icon) }
    val labelScope = remember(optionScope) { optionScope.withPart(NativeDropdownPart.Label) }
    val arrowScope = remember(optionScope) { optionScope.withPart(NativeDropdownPart.Arrow) }
    var optionHovered by remember(option.key, level) { mutableStateOf(false) }
    var iconHovered by remember(option.key, level) { mutableStateOf(false) }
    var labelHovered by remember(option.key, level) { mutableStateOf(false) }
    var arrowHovered by remember(option.key, level) { mutableStateOf(false) }

    fun partState(scope: NativeDropdownPartScope, hovered: Boolean): NativeDropdownPartState {
        return nativeDropdownPartState(
            scope = scope,
            disabled = !interactive || option.disabled,
            hovered = hovered,
            pressed = dispatcher.pressedPart == scope,
            selected = active,
            expanded = expanded,
            active = active,
            childActive = childActive,
            pending = pending,
            inverted = inverted,
        )
    }
    val optionState = partState(optionScope, optionHovered)
    val iconState = partState(iconScope, iconHovered)
    val labelState = partState(labelScope, labelHovered)
    val arrowState = partState(arrowScope, arrowHovered)

    fun reportSubMenuHover(hovered: Boolean) {
        if (hovered) {
            if (!subMenuHoverReported) {
                subMenuHoverReported = true
                onNestedPopupHoverDelta(1)
            }
        } else {
            if (subMenuHoverReported) {
                subMenuHoverReported = false
                onNestedPopupHoverDelta(-1)
            }
        }
    }

    fun reportRowHover(hovered: Boolean) {
        if (hovered) {
            if (!rowHoverReported) {
                rowHoverReported = true
                onHoverDelta(1)
            }
        } else {
            if (rowHoverReported) {
                rowHoverReported = false
                onHoverDelta(-1)
            }
        }
    }

    fun scheduleSubMenuHide() {
        subMenuCloseJob?.cancel()
        subMenuCloseJob = subScope.launch {
            delay(360)
            if (!rowHovered && !subMenuHovered && subTreeHoverCount <= 0) {
                onExpandedChange(false)
                reportSubMenuHover(false)
            }
        }
    }
    DisposableEffect(option.key) {
        onDispose {
            reportRowHover(false)
            reportSubMenuHover(false)
        }
    }

    LaunchedEffect(hasChildren, rowHovered, option.disabled) {
        if (!hasChildren || option.disabled) return@LaunchedEffect
        if (rowHovered) {
            subMenuCloseJob?.cancel()
            onExpandedChange(true)
        } else {
            scheduleSubMenuHide()
        }
    }
    LaunchedEffect(subMenuExpanded) {
        if (!subMenuExpanded) {
            subMenuCloseJob?.cancel()
            subMenuHovered = false
            subTreeHoverCount = 0
            reportSubMenuHover(false)
        }
    }
    LaunchedEffect(rowHovered) {
        if (rowHovered) {
            rowHoverHideJob?.cancel()
            rowHoverVisible = true
        } else {
            rowHoverHideJob?.cancel()
            rowHoverHideJob = subScope.launch {
                delay(70)
                if (!rowHovered && !subMenuHovered) {
                    rowHoverVisible = false
                }
            }
        }
    }
    val hoverBackgroundColor = if (inverted) tokens.invertedOptionHover else tokens.optionHover
    val idleBackgroundColor = hoverBackgroundColor.copy(alpha = 0f)

    val background by animateColorAsState(
        targetValue = when {
            option.disabled -> idleBackgroundColor
            active -> if (inverted) tokens.invertedOptionActive else tokens.optionActive
            pending || rowHoverVisible || (hasChildren && (subMenuExpanded || subMenuHovered)) ->
                hoverBackgroundColor
            else -> idleBackgroundColor
        },
        animationSpec = tween((motion.durationFast * 0.65f).toInt(), easing = NativeDropdownEaseInOut),
        label = "nativeDropdownOptionBackground",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            option.disabled -> if (inverted) tokens.invertedOptionTextDisabled else tokens.optionTextDisabled
            active -> if (inverted) tokens.invertedOptionTextActive else tokens.optionTextActive
            childActive -> if (inverted) tokens.invertedOptionTextChildActive else tokens.optionTextChildActive
            else -> if (inverted) tokens.invertedOptionText else tokens.optionText
        },
        animationSpec = tween(motion.durationFast, easing = NativeDropdownEaseInOut),
        label = "nativeDropdownOptionText",
    )

    val rowModifier = nativeTrackedPartModifier(
        modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = spec.itemMinHeight)
        .pointerHoverIcon(nativeClickablePointerIcon(interactive && !option.disabled))
        .nativeOnPointerEvent(PointerEventType.Press) { event ->
            if (interactive && !option.disabled) {
                if (event.buttons.isSecondaryPressed) {
                    mergedNodeProps?.onSecondaryClick?.invoke(event.changes.firstOrNull()?.position ?: Offset.Zero)
                } else {
                    mergedNodeProps?.onPress?.invoke()
                }
            }
        }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            if (!interactive) return@nativeOnPointerEvent
            onPointerInteraction()
            rowHovered = true
            onPendingChange(option.key)
            reportRowHover(true)
            if (!option.disabled) {
                subMenuCloseJob?.cancel()
                if (hasChildren) {
                    onExpandedChange(true)
                } else {
                    onExpandedChange(false)
                }
            }
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            if (!interactive) return@nativeOnPointerEvent
            rowHovered = false
            reportRowHover(false)
            if (hasChildren) {
                scheduleSubMenuHide()
            }
        }
        .clickable(
            enabled = interactive && !option.disabled,
            interactionSource = interactionSource,
            indication = null,
        ) {
            val builtIn = {
                onPointerInteraction()
                onPendingChange(option.key)
                mergedNodeProps?.onClick?.invoke()
                if (hasChildren) {
                    if (subMenuExpanded) {
                        scheduleSubMenuHide()
                    } else {
                        subMenuCloseJob?.cancel()
                        onExpandedChange(true)
                    }
                } else {
                    onSelect(option.key, option)
                }
            }
            if (hasCustomization) {
                dispatcher.performClick(optionScope, builtIn)
            } else {
                builtIn()
            }
        }
        .padding(horizontal = 4.dp)
        .then(mergedNodeProps?.modifier ?: Modifier)
        .then(style.option?.resolve(optionState) ?: Modifier)
        .nativePartInspection(
            component = "NativeDropdown",
            part = "option",
            stableKey = nativeInspectionCompositeKey(option.key, level),
            state = optionState.state,
            properties = nativeInspectionProperties(
                "level" to nativeInspectionNumber(level),
                "active" to nativeInspectionBoolean(active),
                "childActive" to nativeInspectionBoolean(childActive),
                "pending" to nativeInspectionBoolean(pending),
            ),
        ),
        dispatcher = dispatcher,
        part = optionScope,
        enabled = hasCustomization,
        hovered = optionHovered,
        onHoverChange = { optionHovered = it },
    )

    val optionShape = RoundedCornerShape(3.dp)

    Box {
        Box(
            modifier = rowModifier,
        ) {
            val defaultNode: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spec.itemMinHeight)
                        .background(background, optionShape),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = if (renderIcon != null || option.icon != null) {
                            nativeTrackedPartModifier(
                                modifier = Modifier
                                    .width(
                                        if (siblingHasIcon) spec.optionIconPrefixWidth else spec.optionPrefixWidth,
                                    )
                                    .then(style.icon?.resolve(iconState) ?: Modifier)
                                    .nativePartInspection(
                                        component = "NativeDropdown",
                                        part = "icon",
                                        stableKey = nativeInspectionCompositeKey(option.key, level),
                                        state = iconState.state,
                                    ),
                                dispatcher = dispatcher,
                                part = iconScope,
                                enabled = hasCustomization,
                                hovered = iconHovered,
                                onHoverChange = { iconHovered = it },
                            )
                        } else {
                            Modifier.width(
                                if (siblingHasIcon) spec.optionIconPrefixWidth else spec.optionPrefixWidth,
                            )
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides textColor) {
                            when {
                                siblingHasIcon && renderIcon != null -> renderIcon(option)
                                siblingHasIcon && option.icon != null -> option.icon.invoke()
                            }
                        }
                    }
                    Box(
                        modifier = nativeTrackedPartModifier(
                            modifier = Modifier
                                .weight(1f)
                                .then(style.label?.resolve(labelState) ?: Modifier)
                                .nativePartInspection(
                                    component = "NativeDropdown",
                                    part = "label",
                                    stableKey = nativeInspectionCompositeKey(option.key, level),
                                    state = labelState.state,
                                ),
                            dispatcher = dispatcher,
                            part = labelScope,
                            enabled = hasCustomization,
                            hovered = labelHovered,
                            onHoverChange = { labelHovered = it },
                        ),
                    ) {
                        if (renderLabel != null) {
                            CompositionLocalProvider(LocalContentColor provides textColor) {
                                renderLabel(option)
                            }
                        } else {
                            Text(
                                text = option.label,
                                color = textColor,
                                fontSize = spec.textSize.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Box(
                        modifier = if (hasChildren) {
                            nativeTrackedPartModifier(
                                modifier = Modifier
                            .width(
                                if (siblingHasSubmenu) {
                                    spec.optionIconSuffixWidth
                                } else {
                                    spec.optionSuffixWidth
                                },
                            )
                            .padding(horizontal = 8.dp),
                                dispatcher = dispatcher,
                                part = arrowScope,
                                enabled = hasCustomization,
                                hovered = arrowHovered,
                                onHoverChange = { arrowHovered = it },
                            )
                                .then(style.arrow?.resolve(arrowState) ?: Modifier)
                                .nativePartInspection(
                                    component = "NativeDropdown",
                                    part = "arrow",
                                    stableKey = nativeInspectionCompositeKey(option.key, level),
                                    state = arrowState.state,
                                )
                        } else {
                            Modifier
                                .width(
                                    if (siblingHasSubmenu) {
                                        spec.optionIconSuffixWidth
                                    } else {
                                        spec.optionSuffixWidth
                                    },
                                )
                                .padding(horizontal = 8.dp)
                        },
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        if (hasChildren) {
                            DropdownChevron(
                                color = if (active || childActive) {
                                    if (inverted) tokens.invertedOptionTextActive else tokens.optionTextActive
                                } else if (inverted) {
                                    tokens.invertedChevron
                                } else {
                                    tokens.chevron
                                },
                                expanded = subMenuExpanded,
                            )
                        }
                    }
                }
            }

            if (renderOption != null) {
                renderOption(
                    NativeDropdownRenderScope(
                        option = option,
                        node = defaultNode,
                        onSelect = {
                            val builtIn = { onSelect(option.key, option) }
                            if (hasCustomization) {
                                dispatcher.performClick(optionScope, builtIn)
                            } else {
                                builtIn()
                            }
                        },
                    ),
                )
            } else {
                defaultNode()
            }
        }

        NativeDropdownPopupHost(
            show = hasChildren && subMenuExpanded,
            animated = true,
            popupPositionProvider = NativeDropdownSubMenuPositionProvider(
                gapPx = -1,
                marginPx = 8,
            ),
            onDismissRequest = {
                onExpandedChange(false)
                subTreeHoverCount = 0
                reportSubMenuHover(false)
            },
        ) { popupVisible ->
            if (hasChildren) {
                NativeDropdownPopupMenu(
                    options = option.children,
                    menuSize = optionSize,
                    inverted = inverted,
                    animated = true,
                    visible = popupVisible,
                    interactive = interactive && popupVisible,
                    keyboard = keyboard,
                    keyboardPendingPath = keyboardPendingPath,
                    placement = NativePopupPlacement.RightStart,
                    arrow = false,
                    maxHeight = 280.dp,
                    menuWidth = null,
                    minMenuWidth = minMenuWidth,
                    maxMenuWidth = maxMenuWidth,
                    scrollable = scrollable,
                    optionTextSizeOverride = optionTextSizeOverride,
                    optionIconSizeOverride = optionIconSizeOverride,
                    activeKeyPath = activeKeyPath,
                    renderIcon = renderIcon,
                    renderLabel = renderLabel,
                    renderOption = renderOption,
                    nodeProps = nodeProps,
                    menuProps = menuProps,
                    onHoverDelta = onHoverDelta,
                    onNestedPopupHoverDelta = { delta ->
                        subTreeHoverCount = (subTreeHoverCount + delta).coerceAtLeast(0)
                        onNestedPopupHoverDelta(delta)
                    },
                    onPointerEnter = {
                        subMenuCloseJob?.cancel()
                        subMenuHovered = true
                        onExpandedChange(true)
                        reportSubMenuHover(true)
                    },
                    onPointerExit = {
                        subMenuHovered = false
                        reportSubMenuHover(false)
                        scheduleSubMenuHide()
                    },
                    onKeyboardEvent = onKeyboardEvent,
                    onPointerInteraction = onPointerInteraction,
                    onSelect = onSelect,
                    parentOption = option,
                    level = level + 1,
                    style = style,
                    interactions = interactions,
                )
            }
        }
    }
}

@Composable
private fun DropdownChevron(
    color: Color,
    expanded: Boolean,
) {
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.86f,
        animationSpec = tween(motion.durationFast, easing = NativeDropdownEaseInOut),
        label = "nativeDropdownChevronAlpha",
    )
    Canvas(modifier = Modifier.size(12.dp).graphicsLayer(alpha = alpha)) {
        drawLine(
            color = color,
            start = Offset(size.width * 0.35f, 2f),
            end = Offset(size.width * 0.72f, size.height / 2f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.72f, size.height / 2f),
            end = Offset(size.width * 0.35f, size.height - 2f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round,
        )
    }
}
