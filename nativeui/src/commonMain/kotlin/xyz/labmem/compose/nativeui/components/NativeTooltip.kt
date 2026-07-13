@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.NativeTooltipTokens

/**
 * @author ltty
 */
enum class NativeTooltipPlacement {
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

/**
 * @author ltty
 */
enum class NativeTooltipTrigger {
    Hover,
    Click,
    Focus,
    Manual,
}

internal fun nativeTooltipTriggerForCapabilities(
    trigger: NativeTooltipTrigger,
    supportsMouseHover: Boolean,
): NativeTooltipTrigger {
    return if (trigger == NativeTooltipTrigger.Hover && !supportsMouseHover) {
        NativeTooltipTrigger.Click
    } else {
        trigger
    }
}

internal fun nativeTooltipDismissesOnOutsideClick(trigger: NativeTooltipTrigger): Boolean {
    return trigger == NativeTooltipTrigger.Click
}

private const val NativeTooltipDefaultDelayMillis = 100
private const val NativeTooltipDefaultDurationMillis = 100
private const val NativeTooltipTransitionMillis = 150
private const val NativeTooltipHiddenScale = 0.85f

private fun NativeTooltipPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeTooltipPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeTooltipPlacement.Top -> NativePopupPlacement.Top
    NativeTooltipPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeTooltipPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeTooltipPlacement.Right -> NativePopupPlacement.Right
    NativeTooltipPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeTooltipPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeTooltipPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeTooltipPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeTooltipPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeTooltipPlacement.Left -> NativePopupPlacement.Left
    NativeTooltipPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

private fun NativePopupPlacement.toNativeTooltipPlacement(): NativeTooltipPlacement = when (this) {
    NativePopupPlacement.TopStart -> NativeTooltipPlacement.TopStart
    NativePopupPlacement.Top -> NativeTooltipPlacement.Top
    NativePopupPlacement.TopEnd -> NativeTooltipPlacement.TopEnd
    NativePopupPlacement.RightStart -> NativeTooltipPlacement.RightStart
    NativePopupPlacement.Right -> NativeTooltipPlacement.Right
    NativePopupPlacement.RightEnd -> NativeTooltipPlacement.RightEnd
    NativePopupPlacement.BottomStart -> NativeTooltipPlacement.BottomStart
    NativePopupPlacement.Bottom -> NativeTooltipPlacement.Bottom
    NativePopupPlacement.BottomEnd -> NativeTooltipPlacement.BottomEnd
    NativePopupPlacement.LeftStart -> NativeTooltipPlacement.LeftStart
    NativePopupPlacement.Left -> NativeTooltipPlacement.Left
    NativePopupPlacement.LeftEnd -> NativeTooltipPlacement.LeftEnd
}

private fun NativeTooltipPlacement.side(): NativeTooltipSide = when (this) {
    NativeTooltipPlacement.TopStart,
    NativeTooltipPlacement.Top,
    NativeTooltipPlacement.TopEnd -> NativeTooltipSide.Top
    NativeTooltipPlacement.RightStart,
    NativeTooltipPlacement.Right,
    NativeTooltipPlacement.RightEnd -> NativeTooltipSide.Right
    NativeTooltipPlacement.BottomStart,
    NativeTooltipPlacement.Bottom,
    NativeTooltipPlacement.BottomEnd -> NativeTooltipSide.Bottom
    NativeTooltipPlacement.LeftStart,
    NativeTooltipPlacement.Left,
    NativeTooltipPlacement.LeftEnd -> NativeTooltipSide.Left
}

private enum class NativeTooltipSide {
    Top,
    Right,
    Bottom,
    Left,
}

@Composable
fun NativeTooltip(
    tooltip: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    delayMillis: Int = NativeTooltipDefaultDelayMillis,
    durationMillis: Int = NativeTooltipDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    NativeTooltip(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        arrow = arrow,
        maxWidth = maxWidth,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        x = x,
        y = y,
        controller = controller,
        onShowChange = onShowChange,
        onClickOutside = onClickOutside,
        tooltip = {
            Text(text = tooltip)
        },
        content = content,
    )
}

@Composable
fun NativeTooltip(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    delayMillis: Int = NativeTooltipDefaultDelayMillis,
    durationMillis: Int = NativeTooltipDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    tooltip: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.tooltip
    val density = LocalDensity.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val resolvedTrigger = nativeTooltipTriggerForCapabilities(trigger, supportsMouseHover)
    val scope = rememberCoroutineScope()
    var innerShow by remember { mutableStateOf(defaultShow) }
    var triggerHovered by remember { mutableStateOf(false) }
    var panelHovered by remember { mutableStateOf(false) }
    var showJob by remember { mutableStateOf<Job?>(null) }
    var hideJob by remember { mutableStateOf<Job?>(null) }
    var positionVersion by remember { mutableIntStateOf(0) }
    val requestedPopupPlacement = placement.toNativePopupPlacement()
    var resolvedPopupPlacement by remember(requestedPopupPlacement) { mutableStateOf(requestedPopupPlacement) }
    val mergedShow = show ?: innerShow
    val positionManually = x != null && y != null

    fun setShow(next: Boolean) {
        if (disabled || next == mergedShow) return
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
    }

    fun clearPendingJobs() {
        showJob?.cancel()
        showJob = null
        hideJob?.cancel()
        hideJob = null
    }

    fun requestHoverShow() {
        if (disabled) return
        hideJob?.cancel()
        hideJob = null
        showJob?.cancel()
        val resolvedDelay = delayMillis.coerceAtLeast(0)
        if (resolvedDelay == 0) {
            setShow(true)
        } else {
            showJob = scope.launch {
                delay(resolvedDelay.toLong())
                setShow(true)
            }
        }
    }

    fun requestHoverHide() {
        showJob?.cancel()
        showJob = null
        hideJob?.cancel()
        val resolvedDuration = durationMillis.coerceAtLeast(0)
        fun hideIfAllowed() {
            if (!keepAliveOnHover || (!triggerHovered && !panelHovered)) {
                setShow(false)
            }
        }
        if (resolvedDuration == 0) {
            hideIfAllowed()
        } else {
            hideJob = scope.launch {
                delay(resolvedDuration.toLong())
                hideIfAllowed()
            }
        }
    }

    fun setInternalShow(next: Boolean) {
        if (show == null) innerShow = next
    }

    val controllerBinding = remember { NativePopoverControllerBinding() }
    controllerBinding.setShowTarget = ::setInternalShow
    controllerBinding.syncPositionTarget = { positionVersion++ }
    val controllerActions = remember(controllerBinding) {
        NativePopoverControllerActions(
            setShow = controllerBinding::setShow,
            syncPosition = controllerBinding::syncPosition,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose { controller?.uninstall(controllerActions) }
    }

    LaunchedEffect(disabled) {
        if (disabled) {
            clearPendingJobs()
            if (show == null) innerShow = false
            if (mergedShow) onShowChange?.invoke(false)
        }
    }

    LaunchedEffect(resolvedTrigger) {
        triggerHovered = false
        panelHovered = false
        clearPendingJobs()
    }

    DisposableEffect(Unit) {
        onDispose { clearPendingJobs() }
    }

    fun toggleFromClickTrigger() {
        setShow(!mergedShow)
    }

    val clickTrigger = resolvedTrigger == NativeTooltipTrigger.Click && !positionManually
    val triggerModifier = when {
        positionManually -> modifier
        resolvedTrigger == NativeTooltipTrigger.Hover -> modifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                requestHoverShow()
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                requestHoverHide()
            }
        resolvedTrigger == NativeTooltipTrigger.Click -> modifier
            .nativeOnPointerEvent(PointerEventType.Release) { toggleFromClickTrigger() }
            .then(
                rememberNativeClickTriggerModifier(
                    enabled = !disabled,
                    onActivate = ::toggleFromClickTrigger,
                ),
            )
        resolvedTrigger == NativeTooltipTrigger.Focus -> modifier
            .onFocusChanged { focusState ->
                setShow(focusState.isFocused || focusState.hasFocus)
            }
            .focusable()
        else -> modifier
    }
    val panelHoverModifier = if (
        resolvedTrigger == NativeTooltipTrigger.Hover && keepAliveOnHover && !positionManually
    ) {
        Modifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                hideJob?.cancel()
                hideJob = null
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (!triggerHovered) requestHoverHide()
            }
    } else {
        Modifier
    }
    val popupGapPx = with(density) {
        (if (arrow) tokens.spaceArrow else tokens.space).roundToPx()
    }
    val absoluteAnchorBounds = if (positionManually) {
        IntRect(x, y, x + 1, y + 1)
    } else {
        null
    }
    val popupPositionProvider = remember(
        requestedPopupPlacement,
        popupGapPx,
        flip,
        absoluteAnchorBounds,
        positionVersion,
    ) {
        NativeTooltipPositionProvider(
            placement = placement,
            gap = popupGapPx,
            flip = flip,
            absoluteAnchorBounds = absoluteAnchorBounds,
            onResolvedPlacement = { resolvedPopupPlacement = it },
        )
    }
    val dismissesOnOutsideClick = nativeTooltipDismissesOnOutsideClick(resolvedTrigger)

    Box(
        modifier = triggerModifier,
    ) {
        if (clickTrigger && !disabled) {
            NativeClickTriggerActivationScope(onActivate = ::toggleFromClickTrigger) {
                content()
            }
        } else {
            content()
        }
        NativePopupLayer(
            visible = !disabled && mergedShow,
            popupPositionProvider = popupPositionProvider,
            focusable = dismissesOnOutsideClick || onClickOutside != null,
            dismissOnBackPress = false,
            dismissOnClickOutside = dismissesOnOutsideClick || onClickOutside != null,
            onDismissRequest = {
                onClickOutside?.invoke()
                if (dismissesOnOutsideClick) setShow(false)
            },
            exitDurationMillis = if (animated) NativeTooltipTransitionMillis else 0,
            hiddenScale = NativeTooltipHiddenScale,
        ) { motion ->
            NativeTooltipPanel(
                tokens = tokens,
                placement = resolvedPopupPlacement.toNativeTooltipPlacement(),
                arrow = arrow,
                maxWidth = maxWidth,
                modifier = panelHoverModifier.nativeOverlayScaleLayer(
                    motion = motion,
                    transformOrigin = nativePopupTransformOrigin(resolvedPopupPlacement),
                    fadeSurface = true,
                ),
                content = tooltip,
            )
        }
    }
}

@Composable
private fun NativeTooltipPanel(
    tokens: NativeTooltipTokens,
    placement: NativeTooltipPlacement,
    arrow: Boolean,
    maxWidth: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val panelColor = tokens.color
    val shape = RoundedCornerShape(tokens.borderRadius)
    val side = placement.side()
    val body: @Composable () -> Unit = {
        CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
            ProvideTextStyle(
                value = TextStyle(
                    color = tokens.textColor,
                    fontSize = tokens.fontSize,
                    lineHeight = tokens.lineHeight,
                ),
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = maxWidth)
                        .nativePopoverBoxShadow(
                            radius = tokens.borderRadius,
                            color = tokens.boxShadow,
                        )
                        .background(panelColor, shape)
                        .padding(
                            horizontal = tokens.paddingHorizontal,
                            vertical = tokens.paddingVertical,
                        ),
                ) {
                    content()
                }
            }
        }
    }
    val arrowView: @Composable () -> Unit = {
        if (arrow) {
            NativeTooltipArrow(
                placement = placement,
                color = panelColor,
                height = tokens.arrowHeight,
            )
        }
    }

    Box(modifier = modifier) {
        when (side) {
            NativeTooltipSide.Top -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                body()
                arrowView()
            }
            NativeTooltipSide.Bottom -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                arrowView()
                body()
            }
            NativeTooltipSide.Left -> Row(verticalAlignment = Alignment.CenterVertically) {
                body()
                arrowView()
            }
            NativeTooltipSide.Right -> Row(verticalAlignment = Alignment.CenterVertically) {
                arrowView()
                body()
            }
        }
    }
}

@Composable
private fun NativeTooltipArrow(
    placement: NativeTooltipPlacement,
    color: Color,
    height: Dp,
) {
    val side = placement.side()
    val modifier = when (side) {
        NativeTooltipSide.Top,
        NativeTooltipSide.Bottom -> Modifier.size(height * 2, height)
        NativeTooltipSide.Left,
        NativeTooltipSide.Right -> Modifier.size(height, height * 2)
    }
    Canvas(modifier = modifier) {
        val path = Path().apply {
            when (side) {
                NativeTooltipSide.Top -> {
                    moveTo(0f, 0f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(size.width, 0f)
                }
                NativeTooltipSide.Bottom -> {
                    moveTo(0f, size.height)
                    lineTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                }
                NativeTooltipSide.Left -> {
                    moveTo(0f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(0f, size.height)
                }
                NativeTooltipSide.Right -> {
                    moveTo(size.width, 0f)
                    lineTo(0f, size.height / 2f)
                    lineTo(size.width, size.height)
                }
            }
            close()
        }
        drawPath(path = path, color = color)
    }
}

private data class NativeTooltipPositionProvider(
    val placement: NativeTooltipPlacement,
    val gap: Int,
    val margin: Int = 8,
    val flip: Boolean = true,
    val absoluteAnchorBounds: IntRect? = null,
    val onResolvedPlacement: (NativePopupPlacement) -> Unit,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gap,
        marginPx = margin,
        absoluteAnchorBounds = absoluteAnchorBounds,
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
