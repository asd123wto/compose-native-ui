@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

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
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    delayMillis: Int = NativeTooltipDefaultDelayMillis,
    durationMillis: Int = NativeTooltipDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    onShowChange: ((Boolean) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.slider
    NativeTooltip(
        modifier = modifier,
        disabled = disabled,
        show = show,
        trigger = trigger,
        placement = placement,
        arrow = arrow,
        maxWidth = maxWidth,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        onShowChange = onShowChange,
        tooltip = {
            Text(
                text = tooltip,
                color = tokens.tooltipText,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        },
        content = content,
    )
}

@Composable
fun NativeTooltip(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    delayMillis: Int = NativeTooltipDefaultDelayMillis,
    durationMillis: Int = NativeTooltipDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    onShowChange: ((Boolean) -> Unit)? = null,
    tooltip: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var innerShow by remember { mutableStateOf(false) }
    var triggerHovered by remember { mutableStateOf(false) }
    var panelHovered by remember { mutableStateOf(false) }
    var showJob by remember { mutableStateOf<Job?>(null) }
    var hideJob by remember { mutableStateOf<Job?>(null) }
    val requestedPopupPlacement = placement.toNativePopupPlacement()
    var resolvedPopupPlacement by remember(requestedPopupPlacement) { mutableStateOf(requestedPopupPlacement) }
    val mergedShow = show ?: innerShow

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

    LaunchedEffect(disabled) {
        if (disabled) {
            clearPendingJobs()
            if (show == null) innerShow = false
            if (mergedShow) onShowChange?.invoke(false)
        }
    }

    LaunchedEffect(trigger) {
        triggerHovered = false
        panelHovered = false
        clearPendingJobs()
    }

    DisposableEffect(Unit) {
        onDispose { clearPendingJobs() }
    }

    val triggerModifier = when (trigger) {
        NativeTooltipTrigger.Hover -> modifier
            .onPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                requestHoverShow()
            }
            .onPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                requestHoverHide()
            }
        NativeTooltipTrigger.Click -> modifier
            .onPointerEvent(PointerEventType.Release) { setShow(!mergedShow) }
        NativeTooltipTrigger.Focus -> modifier
            .onFocusChanged { focusState ->
                setShow(focusState.isFocused || focusState.hasFocus)
            }
            .focusable()
        NativeTooltipTrigger.Manual -> modifier
    }
    val panelHoverModifier = if (trigger == NativeTooltipTrigger.Hover && keepAliveOnHover) {
        Modifier
            .onPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                hideJob?.cancel()
                hideJob = null
            }
            .onPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (!triggerHovered) requestHoverHide()
            }
    } else {
        Modifier
    }
    val popupPositionProvider = remember(requestedPopupPlacement, arrow) {
        NativeTooltipPositionProvider(
            placement = placement,
            gap = if (arrow) 8 else 4,
            onResolvedPlacement = { resolvedPopupPlacement = it },
        )
    }

    Box(
        modifier = triggerModifier,
    ) {
        content()
        NativePopupLayer(
            visible = !disabled && mergedShow,
            popupPositionProvider = popupPositionProvider,
            focusable = trigger == NativeTooltipTrigger.Click,
            dismissOnBackPress = false,
            dismissOnClickOutside = trigger == NativeTooltipTrigger.Click,
            onDismissRequest = { setShow(false) },
            exitDurationMillis = NativeTooltipTransitionMillis,
            hiddenScale = NativeTooltipHiddenScale,
        ) { motion ->
            NativeTooltipPanel(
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
    placement: NativeTooltipPlacement,
    arrow: Boolean,
    maxWidth: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.slider
    val panelColor = tokens.tooltipBackground
    val shape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall)
    val side = placement.side()
    val body: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .background(panelColor, shape)
                .border(1.dp, tokens.tooltipBorder, shape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            content()
        }
    }
    val arrowView: @Composable () -> Unit = {
        if (arrow) NativeTooltipArrow(placement = placement, color = panelColor)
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
) {
    val side = placement.side()
    val modifier = when (side) {
        NativeTooltipSide.Top,
        NativeTooltipSide.Bottom -> Modifier.size(10.dp, 5.dp)
        NativeTooltipSide.Left,
        NativeTooltipSide.Right -> Modifier.size(5.dp, 10.dp)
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
    val onResolvedPlacement: (NativePopupPlacement) -> Unit,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gap,
        marginPx = margin,
        onResolvedPlacement = onResolvedPlacement,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}
