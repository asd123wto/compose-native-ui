@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeDropdownEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeDropdownEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeDropdownEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeDropdownTransitionMillis = 150
private const val NativeDropdownUnmountDelayMillis = 190
private const val NativeDropdownPanelHiddenScale = 0.85f

sealed interface NativeDropdownNode

data class NativeDropdownOption(
    val key: Any,
    val label: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val show: Boolean = true,
    val props: NativeDropdownNodeProps? = null,
    val children: List<NativeDropdownNode> = emptyList(),
) : NativeDropdownNode

data class NativeDropdownGroupOption(
    val key: Any,
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val show: Boolean = true,
    val children: List<NativeDropdownOption>,
) : NativeDropdownNode

data class NativeDropdownDividerOption(
    val key: Any,
    val show: Boolean = true,
) : NativeDropdownNode

data class NativeDropdownRenderOption(
    val key: Any,
    val show: Boolean = true,
    val render: @Composable () -> Unit,
) : NativeDropdownNode

@Immutable
data class NativeDropdownNodeProps(
    val modifier: Modifier = Modifier,
    val onClick: (() -> Unit)? = null,
    val onPress: (() -> Unit)? = null,
    val onSecondaryClick: ((Offset) -> Unit)? = null,
)

@Immutable
data class NativeDropdownMenuProps(
    val modifier: Modifier = Modifier,
    val width: Dp? = null,
    val maxHeight: Dp? = null,
)

enum class NativeDropdownTrigger {
    Hover,
    Click,
    Manual,
}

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

private fun dropdownTransformOrigin(placement: NativeDropdownPlacement): TransformOrigin {
    return when (placement) {
        NativeDropdownPlacement.TopStart,
        NativeDropdownPlacement.Top,
        NativeDropdownPlacement.TopEnd -> TransformOrigin(0.5f, 1f)
        NativeDropdownPlacement.RightStart,
        NativeDropdownPlacement.Right,
        NativeDropdownPlacement.RightEnd -> TransformOrigin(0f, 0.5f)
        NativeDropdownPlacement.BottomStart,
        NativeDropdownPlacement.Bottom,
        NativeDropdownPlacement.BottomEnd -> TransformOrigin(0.5f, 0f)
        NativeDropdownPlacement.LeftStart,
        NativeDropdownPlacement.Left,
        NativeDropdownPlacement.LeftEnd -> TransformOrigin(1f, 0.5f)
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
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val visualStartOffset = 2
        val preferredX = when (placement) {
            NativeDropdownPlacement.TopStart,
            NativeDropdownPlacement.BottomStart -> anchorBounds.left + visualStartOffset
            NativeDropdownPlacement.Top,
            NativeDropdownPlacement.Bottom -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            NativeDropdownPlacement.TopEnd,
            NativeDropdownPlacement.BottomEnd -> anchorBounds.right - popupContentSize.width - visualStartOffset
            NativeDropdownPlacement.RightStart,
            NativeDropdownPlacement.Right,
            NativeDropdownPlacement.RightEnd -> anchorBounds.right + gapPx
            NativeDropdownPlacement.LeftStart,
            NativeDropdownPlacement.Left,
            NativeDropdownPlacement.LeftEnd -> anchorBounds.left - popupContentSize.width - gapPx
        } + offsetXPx

        val preferredY = when (placement) {
            NativeDropdownPlacement.TopStart,
            NativeDropdownPlacement.Top,
            NativeDropdownPlacement.TopEnd -> anchorBounds.top - popupContentSize.height - gapPx
            NativeDropdownPlacement.BottomStart,
            NativeDropdownPlacement.Bottom,
            NativeDropdownPlacement.BottomEnd -> anchorBounds.bottom + gapPx
            NativeDropdownPlacement.LeftStart,
            NativeDropdownPlacement.RightStart -> anchorBounds.top
            NativeDropdownPlacement.Left,
            NativeDropdownPlacement.Right -> anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2
            NativeDropdownPlacement.LeftEnd,
            NativeDropdownPlacement.RightEnd -> anchorBounds.bottom - popupContentSize.height
        } + offsetYPx

        val flippedY = when (placement) {
            NativeDropdownPlacement.TopStart,
            NativeDropdownPlacement.Top,
            NativeDropdownPlacement.TopEnd -> anchorBounds.bottom + gapPx + offsetYPx
            NativeDropdownPlacement.BottomStart,
            NativeDropdownPlacement.Bottom,
            NativeDropdownPlacement.BottomEnd -> anchorBounds.top - popupContentSize.height - gapPx + offsetYPx
            else -> preferredY
        }
        val flippedX = when (placement) {
            NativeDropdownPlacement.LeftStart,
            NativeDropdownPlacement.Left,
            NativeDropdownPlacement.LeftEnd -> anchorBounds.right + gapPx + offsetXPx
            NativeDropdownPlacement.RightStart,
            NativeDropdownPlacement.Right,
            NativeDropdownPlacement.RightEnd -> anchorBounds.left - popupContentSize.width - gapPx + offsetXPx
            else -> preferredX
        }

        val horizontalFits = preferredX >= marginPx &&
            preferredX + popupContentSize.width <= windowSize.width - marginPx
        val verticalFits = preferredY >= marginPx &&
            preferredY + popupContentSize.height <= windowSize.height - marginPx
        val x = if (horizontalFits) preferredX else flippedX
        val y = if (verticalFits) preferredY else flippedY

        val clampedX = x.coerceIn(
            marginPx,
            (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
        )
        val clampedY = y.coerceIn(
            marginPx,
            (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
        )
        return IntOffset(clampedX, clampedY)
    }
}

private data class NativeDropdownSubMenuPositionProvider(
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val rightX = anchorBounds.right + gapPx
        val leftX = anchorBounds.left - popupContentSize.width - gapPx
        val preferRight = rightX + popupContentSize.width <= windowSize.width - marginPx
        val x = when {
            preferRight -> rightX
            leftX >= marginPx -> leftX
            else -> rightX.coerceIn(
                marginPx,
                (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
            )
        }
        val y = anchorBounds.top.coerceIn(
            marginPx,
            (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
        )
        return IntOffset(x, y)
    }
}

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
    var mounted by remember { mutableStateOf(show) }
    var panelVisible by remember { mutableStateOf(show && !animated) }

    LaunchedEffect(show, animated, exitDurationMs) {
        if (show) {
            mounted = true
            if (!animated) {
                panelVisible = true
            } else {
                panelVisible = false
                withFrameNanos { }
                panelVisible = true
            }
        } else if (mounted) {
            panelVisible = false
            if (exitDurationMs > 0) {
                delay(exitDurationMs.toLong())
            }
            mounted = false
        }
    }

    if (!mounted) return

    Popup(
        popupPositionProvider = popupPositionProvider,
        properties = properties,
        onDismissRequest = onDismissRequest,
    ) {
        content(panelVisible)
    }
}

private data class NativeDropdownManualPositionProvider(
    val placement: NativeDropdownPlacement,
    val xPx: Int,
    val yPx: Int,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val preferredX = when (placement) {
            NativeDropdownPlacement.TopStart,
            NativeDropdownPlacement.BottomStart,
            NativeDropdownPlacement.RightStart -> xPx
            NativeDropdownPlacement.Top,
            NativeDropdownPlacement.Bottom,
            NativeDropdownPlacement.Right,
            NativeDropdownPlacement.Left -> xPx - popupContentSize.width / 2
            NativeDropdownPlacement.TopEnd,
            NativeDropdownPlacement.BottomEnd,
            NativeDropdownPlacement.LeftStart -> xPx - popupContentSize.width
            NativeDropdownPlacement.RightEnd -> xPx
            NativeDropdownPlacement.LeftEnd -> xPx - popupContentSize.width
        }
        val preferredY = when (placement) {
            NativeDropdownPlacement.TopStart,
            NativeDropdownPlacement.Top,
            NativeDropdownPlacement.TopEnd -> yPx - popupContentSize.height - gapPx
            NativeDropdownPlacement.BottomStart,
            NativeDropdownPlacement.Bottom,
            NativeDropdownPlacement.BottomEnd -> yPx + gapPx
            NativeDropdownPlacement.LeftStart,
            NativeDropdownPlacement.RightStart -> yPx
            NativeDropdownPlacement.Left,
            NativeDropdownPlacement.Right -> yPx - popupContentSize.height / 2
            NativeDropdownPlacement.LeftEnd,
            NativeDropdownPlacement.RightEnd -> yPx - popupContentSize.height
        }
        val clampedX = preferredX.coerceIn(
            marginPx,
            (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
        )
        val clampedY = preferredY.coerceIn(
            marginPx,
            (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
        )
        return IntOffset(clampedX, clampedY)
    }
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
    controller: NativeDropdownController? = null,
    dismissOnClickOutside: Boolean = true,
    onClickOutside: (() -> Unit)? = null,
    onSelect: ((key: Any, option: NativeDropdownOption) -> Unit)? = null,
    content: @Composable () -> Unit = {},
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    var innerShow by remember { mutableStateOf(false) }
    var triggerHovered by remember { mutableStateOf(false) }
    var menuPanelHovered by remember { mutableStateOf(false) }
    var menuHoverCount by remember { mutableStateOf(0) }
    var nestedMenuHoverCount by remember { mutableStateOf(0) }
    var hoverKeepAliveUntilMs by remember { mutableStateOf(0L) }
    val scope = rememberCoroutineScope()
    var closeJob by remember { mutableStateOf<Job?>(null) }
    val mergedShow = show ?: innerShow
    val menuHovered = menuPanelHovered || menuHoverCount > 0
    val activeKeyPath = remember(options, value) { findDropdownActivePath(options, value) }
    val resolvedInverted = inverted ?: NativeThemeDefaults.componentDefaults.dropdown?.inverted ?: false

    fun armHoverKeepAlive(extraMs: Long = 220L) {
        if (trigger == NativeDropdownTrigger.Hover) {
            hoverKeepAliveUntilMs = System.currentTimeMillis() + extraMs
        }
    }

    fun setShow(next: Boolean) {
        if (next == mergedShow) return
        if (show == null) {
            innerShow = next
        }
        onShowChange?.invoke(next)
        if (next) armHoverKeepAlive()
        if (!next) {
            closeJob?.cancel()
            triggerHovered = false
            menuPanelHovered = false
            menuHoverCount = 0
            nestedMenuHoverCount = 0
            hoverKeepAliveUntilMs = 0L
        }
    }

    fun scheduleHide() {
        closeJob?.cancel()
        closeJob = scope.launch {
            delay(180)
            val now = System.currentTimeMillis()
            if (!triggerHovered && !menuHovered && nestedMenuHoverCount <= 0 && now >= hoverKeepAliveUntilMs) {
                setShow(false)
            }
        }
    }

    LaunchedEffect(controller, disabled, trigger, mergedShow) {
        controller?.openAction = { if (!disabled) setShow(true) }
        controller?.closeAction = { setShow(false) }
        controller?.toggleAction = { if (!disabled) setShow(!mergedShow) }
    }

    DisposableEffect(controller) {
        onDispose {
            controller?.openAction = null
            controller?.closeAction = null
            controller?.toggleAction = null
        }
    }

    LaunchedEffect(mergedShow, trigger, triggerHovered, menuHovered, nestedMenuHoverCount) {
        if (!mergedShow || trigger != NativeDropdownTrigger.Hover) return@LaunchedEffect
        if (triggerHovered || menuHovered || nestedMenuHoverCount > 0) {
            closeJob?.cancel()
        } else {
            scheduleHide()
        }
    }

    val provider = remember(placement, trigger, x, y, xOffset, yOffset, density) {
        val gapPx = with(density) {
            when {
                arrow -> 2.dp.roundToPx()
                trigger == NativeDropdownTrigger.Hover -> 0.dp.roundToPx()
                else -> 6.dp.roundToPx()
            }
        }
        val marginPx = with(density) { 8.dp.roundToPx() }
        if (trigger == NativeDropdownTrigger.Manual && x != null && y != null) {
            NativeDropdownManualPositionProvider(
                placement = placement,
                xPx = x,
                yPx = y,
                gapPx = gapPx,
                marginPx = marginPx,
            )
        } else {
            NativeDropdownPopupPositionProvider(
                placement = placement,
                gapPx = gapPx,
                marginPx = marginPx,
                offsetXPx = with(density) { xOffset.roundToPx() },
                offsetYPx = with(density) { yOffset.roundToPx() },
            )
        }
    }

    Box(
        modifier = modifier
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .onPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                armHoverKeepAlive()
                if (!disabled && trigger == NativeDropdownTrigger.Hover) {
                    closeJob?.cancel()
                    setShow(true)
                }
            }
            .onPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                if (trigger == NativeDropdownTrigger.Hover) {
                    scheduleHide()
                }
            }
            .pointerInput(trigger, disabled, mergedShow) {
                if (trigger != NativeDropdownTrigger.Click || disabled) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (up != null) {
                        setShow(!mergedShow)
                    }
                }
            },
    ) {
        content()

        NativeDropdownPopupHost(
            show = mergedShow,
            animated = animated,
            popupPositionProvider = provider,
            properties = PopupProperties(
                focusable = keyboard && (trigger == NativeDropdownTrigger.Click || trigger == NativeDropdownTrigger.Manual),
                dismissOnBackPress = keyboard && (trigger == NativeDropdownTrigger.Click || trigger == NativeDropdownTrigger.Manual),
                dismissOnClickOutside = dismissOnClickOutside,
            ),
            onDismissRequest = {
                onClickOutside?.invoke()
                setShow(false)
            },
        ) { popupVisible ->
            NativeDropdownPopupMenu(
                options = options,
                menuSize = size,
                inverted = resolvedInverted,
                animated = animated,
                visible = popupVisible,
                placement = placement,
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
                    if (trigger == NativeDropdownTrigger.Hover) {
                        scheduleHide()
                    }
                },
                onHoverDelta = { delta ->
                    menuHoverCount = (menuHoverCount + delta).coerceAtLeast(0)
                    if (delta > 0) {
                        armHoverKeepAlive()
                        closeJob?.cancel()
                    } else if (trigger == NativeDropdownTrigger.Hover) {
                        scheduleHide()
                    }
                },
                onNestedPopupHoverDelta = { delta ->
                    nestedMenuHoverCount = (nestedMenuHoverCount + delta).coerceAtLeast(0)
                    if (delta > 0) {
                        armHoverKeepAlive()
                        closeJob?.cancel()
                    } else if (trigger == NativeDropdownTrigger.Hover) {
                        scheduleHide()
                    }
                },
                onSelect = { key, option ->
                    onSelect?.invoke(key, option)
                    setShow(false)
                },
                parentOption = null,
            )
        }
    }
}

@Composable
private fun NativeDropdownPopupMenu(
    options: List<NativeDropdownNode>,
    menuSize: NativeDropdownSize,
    inverted: Boolean,
    animated: Boolean,
    visible: Boolean,
    placement: NativeDropdownPlacement,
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
    onSelect: (Any, NativeDropdownOption) -> Unit,
    parentOption: NativeDropdownOption?,
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    val motion = NativeThemeDefaults.motion
    val metrics = NativeThemeDefaults.metrics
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
    val panelTransformOrigin = remember(placement) { dropdownTransformOrigin(placement) }
    val bgColor = if (inverted) tokens.invertedMenuBackground else tokens.menuBackground
    val borderColor = if (inverted) tokens.invertedMenuBorder else tokens.menuBorder
    var renderEntryMaxWidthPx by remember(options) { mutableStateOf(0) }
    var pendingKey by remember(options) { mutableStateOf<Any?>(null) }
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
    val selectableOptions = remember(visibleItems) {
        visibleItems
            .filterIsInstance<NativeDropdownListItem.OptionEntry>()
            .map { it.option }
            .filter { !it.disabled }
    }

    fun setPendingByStep(step: Int): Boolean {
        if (selectableOptions.isEmpty()) return false
        val currentIndex = selectableOptions.indexOfFirst { it.key == pendingKey }
        val nextIndex = when {
            currentIndex < 0 && step > 0 -> 0
            currentIndex < 0 -> selectableOptions.lastIndex
            else -> (currentIndex + step).coerceIn(0, selectableOptions.lastIndex)
        }
        pendingKey = selectableOptions[nextIndex].key
        return true
    }

    fun pendingOption(): NativeDropdownOption? {
        return selectableOptions.firstOrNull { it.key == pendingKey }
    }

    val panelShape = RoundedCornerShape(3.dp)

    Column(
        modifier = widthModifier
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionDown -> setPendingByStep(1)
                    Key.DirectionUp -> setPendingByStep(-1)
                    Key.DirectionRight -> {
                        val option = pendingOption()
                        if (option != null && option.children.isNotEmpty()) {
                            expandedChildKey = option.key
                            true
                        } else {
                            false
                        }
                    }
                    Key.DirectionLeft -> {
                        if (expandedChildKey != null) {
                            expandedChildKey = null
                            true
                        } else {
                            false
                        }
                    }
                    Key.Enter -> {
                        val option = pendingOption()
                        if (option != null && option.children.isEmpty()) {
                            onSelect(option.key, option)
                            true
                        } else if (option != null) {
                            expandedChildKey = option.key
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
            .graphicsLayer {
                alpha = panelAlpha
                scaleX = panelScale
                scaleY = panelScale
                transformOrigin = panelTransformOrigin
                shadowElevation = 4.dp.toPx()
                shape = panelShape
                clip = false
            }
            .onPointerEvent(PointerEventType.Enter) { onPointerEnter() }
            .onPointerEvent(PointerEventType.Move) { onPointerEnter() }
            .onPointerEvent(PointerEventType.Exit) { onPointerExit() }
            .then(resolvedMenuProps.modifier),
    ) {
        if (arrow) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(12.dp, 6.dp),
                ) {
                    val path = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path = path, color = bgColor)
                    drawLine(
                        color = borderColor,
                        start = Offset(1f, size.height),
                        end = Offset(size.width / 2f, 1f),
                        strokeWidth = 1f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = borderColor,
                        start = Offset(size.width / 2f, 1f),
                        end = Offset(size.width - 1f, size.height),
                        strokeWidth = 1f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .background(bgColor, panelShape)
                .padding(
                    horizontal = spec.panelPaddingHorizontal,
                    vertical = spec.panelPaddingVertical,
                )
                .onPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .onPointerEvent(PointerEventType.Exit) { menuHovered = false },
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
                                pending = pendingKey == option.key,
                                expanded = expandedChildKey == option.key,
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
                                onPendingChange = { pendingKey = it },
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
                            )
                        }

                        is NativeDropdownListItem.DividerEntry -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .heightIn(min = 1.dp)
                                    .background(if (inverted) tokens.invertedDivider else tokens.divider),
                            )
                        }

                        is NativeDropdownListItem.RenderEntry -> {
                            NativeDropdownRenderRow(
                                node = item.render,
                                onHoverDelta = onHoverDelta,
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
                    visible = menuHovered,
                    itemSize = spec.itemMinHeight,
                )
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
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    var groupHoverReported by remember(group.key) { mutableStateOf(false) }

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
        modifier = Modifier
            .fillMaxWidth()
            .height(spec.itemMinHeight)
            .onPointerEvent(PointerEventType.Enter) { reportGroupHover(true) }
            .onPointerEvent(PointerEventType.Exit) { reportGroupHover(false) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.width(if (siblingHasIcon) spec.optionIconPrefixWidth / 2 else spec.optionPrefixWidth / 2),
            contentAlignment = Alignment.Center,
        ) {
            group.icon?.invoke()
        }
        Box(modifier = Modifier.weight(1f)) {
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
            .onPointerEvent(PointerEventType.Enter) { reportRenderHover(true) }
            .onPointerEvent(PointerEventType.Exit) { reportRenderHover(false) }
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

    val rowModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = spec.itemMinHeight)
        .pointerHoverIcon(nativeClickablePointerIcon(!option.disabled))
        .onPointerEvent(PointerEventType.Press) { event ->
            if (!option.disabled) {
                if (event.buttons.isSecondaryPressed) {
                    mergedNodeProps?.onSecondaryClick?.invoke(event.changes.firstOrNull()?.position ?: Offset.Zero)
                } else {
                    mergedNodeProps?.onPress?.invoke()
                }
            }
        }
        .onPointerEvent(PointerEventType.Enter) {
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
        .onPointerEvent(PointerEventType.Exit) {
            rowHovered = false
            reportRowHover(false)
            if (hasChildren) {
                scheduleSubMenuHide()
            }
        }
        .clickable(
            enabled = !option.disabled,
            interactionSource = interactionSource,
            indication = null,
        ) {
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

    val optionShape = RoundedCornerShape(3.dp)

    Box {
        Box(
            modifier = rowModifier
                .padding(horizontal = 4.dp)
                .then(mergedNodeProps?.modifier ?: Modifier),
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
                        modifier = Modifier.width(
                            if (siblingHasIcon) spec.optionIconPrefixWidth else spec.optionPrefixWidth,
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides textColor) {
                            when {
                                siblingHasIcon && renderIcon != null -> renderIcon(option)
                                siblingHasIcon && option.icon != null -> option.icon.invoke()
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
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
                        modifier = Modifier
                            .width(
                                if (siblingHasSubmenu) {
                                    spec.optionIconSuffixWidth
                                } else {
                                    spec.optionSuffixWidth
                                },
                            )
                            .padding(horizontal = 8.dp),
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
                        onSelect = { onSelect(option.key, option) },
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
                    placement = NativeDropdownPlacement.RightStart,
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
                    onSelect = onSelect,
                    parentOption = option,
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

