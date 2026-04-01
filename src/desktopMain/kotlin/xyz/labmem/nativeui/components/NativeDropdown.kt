@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import java.awt.MouseInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeDropdownEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

sealed interface NativeDropdownNode

data class NativeDropdownOption(
    val key: Any,
    val label: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val show: Boolean = true,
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
    val itemPaddingHorizontal: Dp,
    val itemPaddingVertical: Dp,
    val groupPaddingHorizontal: Dp,
    val textSize: Int,
    val iconSize: Dp,
    val panelPadding: Dp,
)

private fun dropdownSizeSpec(size: NativeDropdownSize): NativeDropdownSizeSpec {
    return when (size) {
        NativeDropdownSize.Small -> NativeDropdownSizeSpec(
            itemMinHeight = 30.dp,
            itemPaddingHorizontal = 9.dp,
            itemPaddingVertical = 6.dp,
            groupPaddingHorizontal = 10.dp,
            textSize = 12,
            iconSize = 14.dp,
            panelPadding = 6.dp,
        )

        NativeDropdownSize.Medium -> NativeDropdownSizeSpec(
            itemMinHeight = 34.dp,
            itemPaddingHorizontal = 10.dp,
            itemPaddingVertical = 8.dp,
            groupPaddingHorizontal = 10.dp,
            textSize = 13,
            iconSize = 16.dp,
            panelPadding = 6.dp,
        )

        NativeDropdownSize.Large -> NativeDropdownSizeSpec(
            itemMinHeight = 40.dp,
            itemPaddingHorizontal = 12.dp,
            itemPaddingVertical = 10.dp,
            groupPaddingHorizontal = 12.dp,
            textSize = 14,
            iconSize = 18.dp,
            panelPadding = 8.dp,
        )

        NativeDropdownSize.Huge -> NativeDropdownSizeSpec(
            itemMinHeight = 46.dp,
            itemPaddingHorizontal = 14.dp,
            itemPaddingVertical = 12.dp,
            groupPaddingHorizontal = 14.dp,
            textSize = 15,
            iconSize = 19.dp,
            panelPadding = 8.dp,
        )
    }
}

data class NativeDropdownRenderScope(
    val option: NativeDropdownOption,
    val onSelect: () -> Unit,
)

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
        val x = when (placement) {
            NativeDropdownPlacement.TopStart,
            NativeDropdownPlacement.BottomStart -> anchorBounds.left
            NativeDropdownPlacement.Top,
            NativeDropdownPlacement.Bottom -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            NativeDropdownPlacement.TopEnd,
            NativeDropdownPlacement.BottomEnd -> anchorBounds.right - popupContentSize.width
            NativeDropdownPlacement.RightStart,
            NativeDropdownPlacement.Right,
            NativeDropdownPlacement.RightEnd -> anchorBounds.right + gapPx
            NativeDropdownPlacement.LeftStart,
            NativeDropdownPlacement.Left,
            NativeDropdownPlacement.LeftEnd -> anchorBounds.left - popupContentSize.width - gapPx
        } + offsetXPx

        val y = when (placement) {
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
fun NativeDropdown(
    options: List<NativeDropdownNode>,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    trigger: NativeDropdownTrigger = NativeDropdownTrigger.Hover,
    placement: NativeDropdownPlacement = NativeDropdownPlacement.BottomStart,
    size: NativeDropdownSize = NativeDropdownSize.Medium,
    show: Boolean? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    animated: Boolean = true,
    keyboard: Boolean = true,
    inverted: Boolean = false,
    arrow: Boolean = false,
    xOffset: Dp = 0.dp,
    yOffset: Dp = 0.dp,
    maxHeight: Dp = 320.dp,
    menuWidth: Dp? = null,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)? = null,
    renderLabel: (@Composable (NativeDropdownOption) -> Unit)? = null,
    renderOption: (@Composable (NativeDropdownRenderScope) -> Unit)? = null,
    controller: NativeDropdownController? = null,
    onClickOutside: (() -> Unit)? = null,
    onSelect: ((key: Any, option: NativeDropdownOption) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    var innerShow by remember { mutableStateOf(false) }
    var triggerHovered by remember { mutableStateOf(false) }
    var menuPanelHovered by remember { mutableStateOf(false) }
    var menuHoverCount by remember { mutableStateOf(0) }
    var triggerBoundsOnScreen by remember { mutableStateOf<Rect?>(null) }
    var menuBoundsOnScreen by remember { mutableStateOf<Rect?>(null) }
    var nestedMenuHoverCount by remember { mutableStateOf(0) }
    var hoverKeepAliveUntilMs by remember { mutableStateOf(0L) }
    val scope = rememberCoroutineScope()
    var closeJob by remember { mutableStateOf<Job?>(null) }
    val mergedShow = show ?: innerShow
    val menuHovered = menuPanelHovered || menuHoverCount > 0

    fun currentPointerOnScreen(): Offset? {
        val point = MouseInfo.getPointerInfo()?.location ?: return null
        return Offset(point.x.toFloat(), point.y.toFloat())
    }

    fun containsPoint(bounds: Rect?, point: Offset?): Boolean {
        if (bounds == null || point == null) return false
        return point.x >= bounds.left - 1f &&
            point.x <= bounds.right + 1f &&
            point.y >= bounds.top - 1f &&
            point.y <= bounds.bottom + 1f
    }

    fun syncHoverStateFromGeometry() {
        val pointer = currentPointerOnScreen()
        triggerHovered = containsPoint(triggerBoundsOnScreen, pointer)
        menuPanelHovered = containsPoint(menuBoundsOnScreen, pointer)
    }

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
            menuBoundsOnScreen = null
            nestedMenuHoverCount = 0
            hoverKeepAliveUntilMs = 0L
        }
    }

    fun scheduleHide() {
        closeJob?.cancel()
        closeJob = scope.launch {
            delay(180)
            syncHoverStateFromGeometry()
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

    LaunchedEffect(mergedShow, trigger) {
        if (!mergedShow || trigger != NativeDropdownTrigger.Hover) return@LaunchedEffect
        while (isActive) {
            syncHoverStateFromGeometry()
            delay(48)
        }
    }

    val provider = remember(placement, trigger, xOffset, yOffset, density) {
        NativeDropdownPopupPositionProvider(
            placement = placement,
            gapPx = with(density) { (if (trigger == NativeDropdownTrigger.Hover) 0.dp else 6.dp).roundToPx() },
            marginPx = with(density) { 8.dp.roundToPx() },
            offsetXPx = with(density) { xOffset.roundToPx() },
            offsetYPx = with(density) { yOffset.roundToPx() },
        )
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                val topLeft = coordinates.positionOnScreen()
                if (topLeft != Offset.Unspecified) {
                    triggerBoundsOnScreen = Rect(
                        left = topLeft.x,
                        top = topLeft.y,
                        right = topLeft.x + coordinates.size.width,
                        bottom = topLeft.y + coordinates.size.height,
                    )
                }
            }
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

        if (mergedShow) {
            Popup(
                popupPositionProvider = provider,
                properties = PopupProperties(
                    focusable = trigger != NativeDropdownTrigger.Hover,
                    dismissOnBackPress = keyboard && trigger != NativeDropdownTrigger.Hover,
                    dismissOnClickOutside = true,
                ),
                onDismissRequest = {
                    onClickOutside?.invoke()
                    setShow(false)
                },
            ) {
                NativeDropdownPopupMenu(
                    options = options,
                    menuSize = size,
                    inverted = inverted,
                    animated = animated,
                    arrow = arrow,
                    maxHeight = maxHeight,
                    menuWidth = menuWidth,
                    renderIcon = renderIcon,
                    renderLabel = renderLabel,
                    renderOption = renderOption,
                    onBoundsChange = { bounds -> menuBoundsOnScreen = bounds },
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
                )
            }
        }
    }
}

@Composable
private fun NativeDropdownPopupMenu(
    options: List<NativeDropdownNode>,
    menuSize: NativeDropdownSize,
    inverted: Boolean,
    animated: Boolean,
    arrow: Boolean,
    maxHeight: Dp,
    menuWidth: Dp?,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)?,
    renderLabel: (@Composable (NativeDropdownOption) -> Unit)?,
    renderOption: (@Composable (NativeDropdownRenderScope) -> Unit)?,
    onBoundsChange: (Rect?) -> Unit = {},
    onPointerEnter: () -> Unit,
    onPointerExit: () -> Unit,
    onHoverDelta: (Int) -> Unit = {},
    onNestedPopupHoverDelta: (Int) -> Unit = {},
    onSelect: (Any, NativeDropdownOption) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    val motion = NativeThemeDefaults.motion
    val metrics = NativeThemeDefaults.metrics
    val spec = remember(menuSize) { dropdownSizeSpec(menuSize) }
    var expandedChildKey by remember(options) { mutableStateOf<Any?>(null) }
    val panelAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(if (animated) motion.durationMid else 0, easing = NativeDropdownEasing),
        label = "nativeDropdownPanelAlpha",
    )
    val panelScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(if (animated) motion.durationMid else 0, easing = NativeDropdownEasing),
        label = "nativeDropdownPanelScale",
    )

    val bgColor = if (inverted) tokens.invertedMenuBackground else tokens.menuBackground
    val borderColor = if (inverted) tokens.invertedMenuBorder else tokens.menuBorder
    val widthModifier = if (menuWidth != null) {
        Modifier.width(menuWidth)
    } else {
        Modifier.widthIn(min = 160.dp, max = 320.dp)
    }

    Column(
        modifier = widthModifier
            .graphicsLayer {
                alpha = panelAlpha
                scaleX = panelScale
                scaleY = panelScale
            }
            .onGloballyPositioned { coordinates ->
                val topLeft = coordinates.positionOnScreen()
                if (topLeft != Offset.Unspecified) {
                    onBoundsChange(
                        Rect(
                        left = topLeft.x,
                        top = topLeft.y,
                        right = topLeft.x + coordinates.size.width,
                        bottom = topLeft.y + coordinates.size.height,
                        )
                    )
                }
            }
            .onPointerEvent(PointerEventType.Move) { onPointerEnter() }
            .onPointerEvent(PointerEventType.Exit) { onPointerExit() }
            .background(bgColor, RoundedCornerShape(metrics.radiusLarge))
            .border(1.dp, borderColor, RoundedCornerShape(metrics.radiusLarge))
            .padding(spec.panelPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (arrow) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(12.dp, 6.dp)) {
                    val path = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path = path, color = bgColor)
                    drawLine(
                        color = borderColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width / 2f, 0f),
                        strokeWidth = 1f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = borderColor,
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            options.forEach { node ->
                when (node) {
                    is NativeDropdownOption -> {
                        if (node.show) {
                            NativeDropdownOptionRow(
                                option = node,
                                optionSize = menuSize,
                                inverted = inverted,
                                expanded = expandedChildKey == node.key,
                                onExpandedChange = { next ->
                                    expandedChildKey = when {
                                        next -> node.key
                                        expandedChildKey == node.key -> null
                                        else -> expandedChildKey
                                    }
                                },
                                renderIcon = renderIcon,
                                renderLabel = renderLabel,
                                renderOption = renderOption,
                                onHoverDelta = onHoverDelta,
                                onNestedPopupHoverDelta = onNestedPopupHoverDelta,
                                onSelect = onSelect,
                            )
                        }
                    }

                    is NativeDropdownGroupOption -> {
                        if (node.show) {
                            var groupHoverReported by remember(node.key) { mutableStateOf(false) }

                            fun reportGroupHover(hovered: Boolean) {
                                if (hovered) {
                                    if (!groupHoverReported) {
                                        groupHoverReported = true
                                        onHoverDelta(1)
                                    }
                                } else {
                                    if (groupHoverReported) {
                                        groupHoverReported = false
                                        onHoverDelta(-1)
                                    }
                                }
                            }

                            DisposableEffect(node.key) {
                                onDispose { reportGroupHover(false) }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onPointerEvent(PointerEventType.Enter) { reportGroupHover(true) }
                                    .onPointerEvent(PointerEventType.Exit) { reportGroupHover(false) }
                                    .padding(
                                        horizontal = spec.groupPaddingHorizontal,
                                        vertical = 4.dp,
                                    ),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                node.icon?.let { icon ->
                                    Box(
                                        modifier = Modifier.size(spec.iconSize),
                                        contentAlignment = Alignment.Center,
                                    ) { icon() }
                                }
                                Text(
                                    text = node.label,
                                    color = if (inverted) tokens.invertedGroupText else tokens.groupText,
                                    fontSize = (spec.textSize - 1).sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            node.children.forEach { child ->
                                if (child.show) {
                                    NativeDropdownOptionRow(
                                        option = child,
                                        optionSize = menuSize,
                                        inverted = inverted,
                                        expanded = expandedChildKey == child.key,
                                        onExpandedChange = { next ->
                                            expandedChildKey = when {
                                                next -> child.key
                                                expandedChildKey == child.key -> null
                                                else -> expandedChildKey
                                            }
                                        },
                                        renderIcon = renderIcon,
                                        renderLabel = renderLabel,
                                        renderOption = renderOption,
                                        onHoverDelta = onHoverDelta,
                                        onNestedPopupHoverDelta = onNestedPopupHoverDelta,
                                        onSelect = onSelect,
                                    )
                                }
                            }
                        }
                    }

                    is NativeDropdownDividerOption -> {
                        if (node.show) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .heightIn(min = 1.dp)
                                    .background(if (inverted) tokens.invertedDivider else tokens.divider),
                            )
                        }
                    }

                    is NativeDropdownRenderOption -> {
                        if (node.show) {
                            var renderHoverReported by remember(node.key) { mutableStateOf(false) }

                            fun reportRenderHover(hovered: Boolean) {
                                if (hovered) {
                                    if (!renderHoverReported) {
                                        renderHoverReported = true
                                        onHoverDelta(1)
                                    }
                                } else {
                                    if (renderHoverReported) {
                                        renderHoverReported = false
                                        onHoverDelta(-1)
                                    }
                                }
                            }

                            DisposableEffect(node.key) {
                                onDispose { reportRenderHover(false) }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onPointerEvent(PointerEventType.Enter) { reportRenderHover(true) }
                                    .onPointerEvent(PointerEventType.Exit) { reportRenderHover(false) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                node.render()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeDropdownOptionRow(
    option: NativeDropdownOption,
    optionSize: NativeDropdownSize,
    inverted: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    renderIcon: (@Composable (NativeDropdownOption) -> Unit)?,
    renderLabel: (@Composable (NativeDropdownOption) -> Unit)?,
    renderOption: (@Composable (NativeDropdownRenderScope) -> Unit)?,
    onHoverDelta: (Int) -> Unit,
    onNestedPopupHoverDelta: (Int) -> Unit,
    onSelect: (Any, NativeDropdownOption) -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.dropdown
    val motion = NativeThemeDefaults.motion
    val spec = remember(optionSize) { dropdownSizeSpec(optionSize) }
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
            rowHoverVisible || (hasChildren && (subMenuExpanded || subMenuHovered)) ->
                hoverBackgroundColor
            else -> idleBackgroundColor
        },
        animationSpec = tween((motion.durationFast * 0.65f).toInt(), easing = NativeDropdownEasing),
        label = "nativeDropdownOptionBackground",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            option.disabled -> if (inverted) tokens.invertedOptionTextDisabled else tokens.optionTextDisabled
            else -> if (inverted) tokens.invertedOptionText else tokens.optionText
        },
        animationSpec = tween(motion.durationFast, easing = NativeDropdownEasing),
        label = "nativeDropdownOptionText",
    )

    val rowModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = spec.itemMinHeight)
        .background(background, RoundedCornerShape(6.dp))
        .pointerHoverIcon(nativeClickablePointerIcon(!option.disabled))
        .onPointerEvent(PointerEventType.Enter) {
            rowHovered = true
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
        .padding(
            horizontal = spec.itemPaddingHorizontal,
            vertical = spec.itemPaddingVertical,
        )

    Box {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (renderIcon != null) {
                Box(
                    modifier = Modifier.size(spec.iconSize),
                    contentAlignment = Alignment.Center,
                ) { renderIcon(option) }
            } else if (option.icon != null) {
                Box(
                    modifier = Modifier.size(spec.iconSize),
                    contentAlignment = Alignment.Center,
                ) { option.icon.invoke() }
            }
            if (renderOption != null) {
                Box(modifier = Modifier.weight(1f)) {
                    renderOption(
                        NativeDropdownRenderScope(
                            option = option,
                            onSelect = { onSelect(option.key, option) },
                        ),
                    )
                }
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    if (renderLabel != null) {
                        renderLabel(option)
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
            }
            if (hasChildren) {
                DropdownChevron(
                    color = if (inverted) tokens.invertedChevron else tokens.chevron,
                    expanded = subMenuExpanded,
                )
            }
        }

        if (hasChildren && subMenuExpanded) {
            Popup(
                popupPositionProvider = NativeDropdownSubMenuPositionProvider(
                    gapPx = -1,
                    marginPx = 8,
                ),
                onDismissRequest = {
                    onExpandedChange(false)
                    subTreeHoverCount = 0
                    reportSubMenuHover(false)
                },
            ) {
                NativeDropdownPopupMenu(
                    options = option.children,
                    menuSize = optionSize,
                    inverted = inverted,
                    animated = true,
                    arrow = false,
                    maxHeight = 280.dp,
                    menuWidth = null,
                    renderIcon = renderIcon,
                    renderLabel = renderLabel,
                    renderOption = renderOption,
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
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.86f,
        animationSpec = tween(120, easing = NativeDropdownEasing),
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

