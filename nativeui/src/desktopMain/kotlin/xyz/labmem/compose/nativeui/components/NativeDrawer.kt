package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import org.jetbrains.skia.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.awt.Cursor
import kotlin.math.roundToInt

private val NativeDrawerEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeDrawerEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeDrawerEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private const val NativeDrawerEnterDurationMillis = 300
private const val NativeDrawerLeaveDurationMillis = 200
private const val NativeDrawerMaskDurationMillis = 200
private val NativeDrawerDefaultSize = 251.dp
private val NativeDrawerResizeTriggerSize = 3.dp
private val NativeDrawerResizeTriggerOffset = 1.5.dp
private val NativeDrawerPopupShadowInset = 0.dp
private val NativeDrawerShadowLayers = listOf(
    NativeDrawerShadowLayer(offsetY = 6.dp, blurRadius = 16.dp, spread = (-9).dp, alphaFactor = 0.78f),
    NativeDrawerShadowLayer(offsetY = 9.dp, blurRadius = 28.dp, spread = 0.dp, alphaFactor = 0.49f),
    NativeDrawerShadowLayer(offsetY = 12.dp, blurRadius = 30.dp, spread = 10.dp, alphaFactor = 0.29f),
)

/**
 * @author ltty
 */
enum class NativeDrawerPlacement {
    Top,
    Right,
    Bottom,
    Left,
}

/**
 * @author ltty
 */
enum class NativeDrawerMask {
    Visible,
    Transparent,
    Hidden,
}

/**
 * @author ltty
 */
enum class NativeDrawerDisplayDirective {
    If,
    Show,
}

/**
 * @author ltty
 */
enum class NativeDrawerMount {
    Window,
    Parent,
}

private val LocalNativeDrawerClose = staticCompositionLocalOf<(() -> Unit)?> { null }

@Composable
fun NativeDrawer(
    show: Boolean,
    modifier: Modifier = Modifier,
    placement: NativeDrawerPlacement = NativeDrawerPlacement.Right,
    width: Dp? = null,
    height: Dp? = null,
    defaultWidth: Dp = NativeDrawerDefaultSize,
    defaultHeight: Dp = NativeDrawerDefaultSize,
    minWidth: Dp? = null,
    maxWidth: Dp? = null,
    minHeight: Dp? = null,
    maxHeight: Dp? = null,
    resizable: Boolean = false,
    maskClosable: Boolean = true,
    showMask: NativeDrawerMask = NativeDrawerMask.Visible,
    displayDirective: NativeDrawerDisplayDirective = NativeDrawerDisplayDirective.If,
    nativeScrollbar: Boolean = true,
    mount: NativeDrawerMount = NativeDrawerMount.Window,
    closeOnEsc: Boolean = true,
    autoFocus: Boolean = true,
    trapFocus: Boolean = true,
    blockScroll: Boolean = true,
    zIndex: Float? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateWidth: ((Dp) -> Unit)? = null,
    onUpdateHeight: ((Dp) -> Unit)? = null,
    onMaskClick: (() -> Unit)? = null,
    onEsc: (() -> Unit)? = null,
    onAfterEnter: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var mounted by remember { mutableStateOf(show) }
    var entered by remember { mutableStateOf(false) }
    var internalWidth by remember(defaultWidth) { mutableStateOf(defaultWidth) }
    var internalHeight by remember(defaultHeight) { mutableStateOf(defaultHeight) }

    LaunchedEffect(show) {
        if (show) {
            mounted = true
            entered = false
            withFrameNanos { }
            entered = true
            delay(NativeDrawerEnterDurationMillis.toLong())
            onAfterEnter?.invoke()
        } else if (mounted) {
            entered = false
            delay(NativeDrawerLeaveDurationMillis.toLong())
            // Compose 没有 v-show 式保留节点又不拦截交互的 Popup；关闭后统一卸载，优先保证页面可点击。
            mounted = false
            onAfterLeave?.invoke()
        }
    }

    if (!mounted) return

    val panelVisible = show && entered
    val panelProgress by animateFloatAsState(
        targetValue = if (panelVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (panelVisible) NativeDrawerEnterDurationMillis else NativeDrawerLeaveDurationMillis,
            easing = if (panelVisible) NativeDrawerEaseOut else NativeDrawerEaseIn,
        ),
        label = "nativeDrawerPanelProgress",
    )
    val maskAlpha by animateFloatAsState(
        targetValue = if (panelVisible && showMask != NativeDrawerMask.Hidden) 1f else 0f,
        animationSpec = tween(
            durationMillis = NativeDrawerMaskDurationMillis,
            easing = if (panelVisible) NativeDrawerEaseIn else NativeDrawerEaseOut,
        ),
        label = "nativeDrawerMaskAlpha",
    )

    val resolvedWidth = width ?: internalWidth
    val resolvedHeight = height ?: internalHeight
    val updateWidth: (Dp) -> Dp = { next ->
        val regulated = nativeDrawerRegulateSize(next, minWidth, maxWidth)
        if (width == null) internalWidth = regulated
        onUpdateWidth?.invoke(regulated)
        regulated
    }
    val updateHeight: (Dp) -> Dp = { next ->
        val regulated = nativeDrawerRegulateSize(next, minHeight, maxHeight)
        if (height == null) internalHeight = regulated
        onUpdateHeight?.invoke(regulated)
        regulated
    }
    val close: () -> Unit = {
        onUpdateShow?.invoke(false)
    }
    val requestMask: () -> Unit = {
        onMaskClick?.invoke()
        if (maskClosable) close()
    }
    val requestEsc: () -> Unit = {
        onEsc?.invoke()
        if (closeOnEsc) close()
    }

    if (mount == NativeDrawerMount.Parent) {
        NativeDrawerOverlay(
            modifier = modifier,
            placement = placement,
            width = resolvedWidth,
            height = resolvedHeight,
            resizable = resizable,
            showMask = showMask,
            nativeScrollbar = nativeScrollbar,
            panelProgress = panelProgress,
            maskAlpha = maskAlpha,
            closeOnEsc = closeOnEsc,
            zIndex = zIndex,
            onClose = close,
            onMaskClick = requestMask,
            onEsc = requestEsc,
            onUpdateWidth = updateWidth,
            onUpdateHeight = updateHeight,
            content = content,
        )
    } else {
        val density = LocalDensity.current
        val windowSize = LocalWindowInfo.current.containerSize
        val panelSizePx = with(density) {
            nativeDrawerPanelSize(
                placement = placement,
                width = resolvedWidth,
                height = resolvedHeight,
                viewportSize = IntSize(windowSize.width, windowSize.height),
            )
        }
        val shadowInsetPx = with(density) { NativeDrawerPopupShadowInset.roundToPx() }

        if (showMask == NativeDrawerMask.Hidden) {
            Popup(
                popupPositionProvider = NativeDrawerFloatingPositionProvider(
                    placement = placement,
                    panelSize = panelSizePx,
                    progress = panelProgress,
                    shadowInsetPx = shadowInsetPx,
                ),
                onDismissRequest = {
                    if (closeOnEsc) requestEsc()
                },
                properties = PopupProperties(
                    focusable = closeOnEsc || autoFocus || trapFocus,
                    dismissOnBackPress = closeOnEsc,
                    dismissOnClickOutside = false,
                ),
            ) {
                NativeDrawerPanel(
                    modifier = modifier.onPreviewKeyEvent { event ->
                        if (closeOnEsc && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                            requestEsc()
                            true
                        } else {
                            false
                        }
                    },
                    placement = placement,
                    panelWidth = with(density) { panelSizePx.width.toDp() },
                    panelHeight = with(density) { panelSizePx.height.toDp() },
                    resizable = resizable,
                    nativeScrollbar = nativeScrollbar,
                    onClose = close,
                    onUpdateWidth = updateWidth,
                    onUpdateHeight = updateHeight,
                    content = content,
                )
            }
        } else {
            Popup(
                popupPositionProvider = NativeDrawerWindowOriginPositionProvider,
                onDismissRequest = {
                    if (closeOnEsc) requestEsc()
                },
                properties = PopupProperties(
                    focusable = trapFocus || closeOnEsc || autoFocus,
                    dismissOnBackPress = closeOnEsc,
                    dismissOnClickOutside = false,
                ),
            ) {
                NativeDrawerOverlay(
                    modifier = Modifier.requiredSize(
                        with(density) { windowSize.width.toDp() },
                        with(density) { windowSize.height.toDp() },
                    ),
                    placement = placement,
                    width = resolvedWidth,
                    height = resolvedHeight,
                    resizable = resizable,
                    showMask = showMask,
                    nativeScrollbar = nativeScrollbar,
                    panelProgress = panelProgress,
                    maskAlpha = maskAlpha,
                    closeOnEsc = closeOnEsc,
                    zIndex = zIndex,
                    onClose = close,
                    onMaskClick = requestMask,
                    onEsc = requestEsc,
                    onUpdateWidth = updateWidth,
                    onUpdateHeight = updateHeight,
                    content = content,
                )
            }
        }
    }

    displayDirective
    blockScroll
}

@Composable
fun NativeDrawerContent(
    modifier: Modifier = Modifier,
    title: String? = null,
    closable: Boolean = false,
    nativeScrollbar: Boolean = true,
    header: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.drawer
    val close = LocalNativeDrawerClose.current
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        color = tokens.textColor,
        fontSize = 14.sp,
        lineHeight = 14.sp * tokens.lineHeight,
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.color),
    ) {
        if (header != null || title != null || closable) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.color)
                    .padding(
                        horizontal = tokens.headerPaddingHorizontal,
                        vertical = tokens.headerPaddingVertical,
                    ),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (header != null) {
                        header()
                    } else if (title != null) {
                        Text(
                            text = title,
                            color = tokens.titleTextColor,
                            fontSize = tokens.titleFontSize,
                            lineHeight = tokens.titleFontSize,
                            fontWeight = FontWeight(tokens.titleFontWeight),
                        )
                    }
                }
                if (closable) {
                    NativeDrawerCloseButton(onClick = { close?.invoke() })
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(tokens.dividerColor),
            )
        }

        val bodyContent: @Composable BoxScope.() -> Unit = {
            ProvideTextStyle(textStyle) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = tokens.bodyPaddingHorizontal,
                            vertical = tokens.bodyPaddingVertical,
                        ),
                    content = content,
                )
            }
        }
        if (nativeScrollbar) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                content = bodyContent,
            )
        } else {
            NativeScrollbar(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                bodyContent()
            }
        }

        if (footer != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(tokens.dividerColor),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.color)
                    .padding(
                        horizontal = tokens.footerPaddingHorizontal,
                        vertical = tokens.footerPaddingVertical,
                    ),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = footer,
            )
        }
    }
}

@Composable
private fun NativeDrawerOverlay(
    modifier: Modifier,
    placement: NativeDrawerPlacement,
    width: Dp,
    height: Dp,
    resizable: Boolean,
    showMask: NativeDrawerMask,
    nativeScrollbar: Boolean,
    panelProgress: Float,
    maskAlpha: Float,
    closeOnEsc: Boolean,
    zIndex: Float?,
    onClose: () -> Unit,
    onMaskClick: () -> Unit,
    onEsc: () -> Unit,
    onUpdateWidth: (Dp) -> Dp,
    onUpdateHeight: (Dp) -> Dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.drawer
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier
            .then(if (zIndex != null) Modifier.zIndex(zIndex) else Modifier)
            .onPreviewKeyEvent { event ->
                if (closeOnEsc && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    onEsc()
                    true
                } else {
                    false
                }
            },
    ) {
        if (showMask != NativeDrawerMask.Hidden) {
            val maskColor = if (showMask == NativeDrawerMask.Transparent) {
                Color.Transparent
            } else {
                tokens.maskColor.copy(alpha = tokens.maskColor.alpha * maskAlpha)
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(maskColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onMaskClick,
                    ),
            )
        }

        val viewportWidth = maxWidth
        val viewportHeight = maxHeight
        val panelWidth = if (placement.isHorizontal) width else viewportWidth
        val panelHeight = if (placement.isHorizontal) viewportHeight else height
        val shadowInset = NativeDrawerPopupShadowInset
        val panelOffset = with(density) {
            nativeDrawerPanelOffset(
                placement = placement,
                viewportSize = IntSize(viewportWidth.roundToPx(), viewportHeight.roundToPx()),
                panelSize = IntSize(panelWidth.roundToPx(), panelHeight.roundToPx()),
                progress = panelProgress,
                shadowInsetPx = shadowInset.roundToPx(),
            )
        }

        NativeDrawerPanel(
            modifier = Modifier.offset { panelOffset },
            placement = placement,
            panelWidth = panelWidth,
            panelHeight = panelHeight,
            resizable = resizable,
            nativeScrollbar = nativeScrollbar,
            onClose = onClose,
            onUpdateWidth = onUpdateWidth,
            onUpdateHeight = onUpdateHeight,
            content = content,
        )
    }
}

@Composable
private fun NativeDrawerPanel(
    modifier: Modifier,
    placement: NativeDrawerPlacement,
    panelWidth: Dp,
    panelHeight: Dp,
    resizable: Boolean,
    nativeScrollbar: Boolean,
    onClose: () -> Unit,
    onUpdateWidth: (Dp) -> Dp,
    onUpdateHeight: (Dp) -> Dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.drawer
    val shape = nativeDrawerShape(placement, tokens.borderRadius)
    val shadowInset = NativeDrawerPopupShadowInset
    CompositionLocalProvider(LocalNativeDrawerClose provides onClose) {
        Box(
            modifier = modifier
                .requiredSize(panelWidth + shadowInset * 2, panelHeight + shadowInset * 2)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = shadowInset, y = shadowInset)
                    .requiredSize(panelWidth, panelHeight)
                    .nativeDrawerBoxShadow(radius = tokens.borderRadius, color = tokens.boxShadow)
                    .nativeDrawerPanelPointerBarrier(),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(shape)
                        .background(tokens.color, shape),
                ) {
                    if (nativeScrollbar) {
                        Box(Modifier.fillMaxSize(), content = content)
                    } else {
                        NativeScrollbar(modifier = Modifier.fillMaxSize()) {
                            content()
                        }
                    }
                }
                if (resizable) {
                    NativeDrawerResizeTrigger(
                        placement = placement,
                        currentWidth = panelWidth,
                        currentHeight = panelHeight,
                        onUpdateWidth = onUpdateWidth,
                        onUpdateHeight = onUpdateHeight,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.NativeDrawerResizeTrigger(
    placement: NativeDrawerPlacement,
    currentWidth: Dp,
    currentHeight: Dp,
    onUpdateWidth: (Dp) -> Dp,
    onUpdateHeight: (Dp) -> Dp,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.drawer
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var delayedHover by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragWidth by remember { mutableStateOf(currentWidth) }
    var dragHeight by remember { mutableStateOf(currentHeight) }
    val latestWidth by rememberUpdatedState(currentWidth)
    val latestHeight by rememberUpdatedState(currentHeight)

    LaunchedEffect(currentWidth, currentHeight, dragging) {
        if (!dragging) {
            dragWidth = currentWidth
            dragHeight = currentHeight
        }
    }

    LaunchedEffect(hovered, dragging) {
        if (hovered || dragging) {
            if (!dragging) delay(300)
            delayedHover = true
        } else {
            delayedHover = false
        }
    }

    val active = dragging || delayedHover
    val background by animateColorAsState(
        targetValue = if (active) tokens.resizableTriggerColorHover else Color.Transparent,
        animationSpec = tween(300, easing = NativeDrawerEasing),
        label = "nativeDrawerResizeTriggerColor",
    )
    val cursor = if (placement.isHorizontal) {
        PointerIcon(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR))
    } else {
        PointerIcon(Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR))
    }
    val resizeModifier = Modifier
        .hoverable(interaction)
        .pointerHoverIcon(cursor)
        .pointerInput(placement) {
            detectDragGestures(
                onDragStart = {
                    dragging = true
                    dragWidth = latestWidth
                    dragHeight = latestHeight
                },
                onDragEnd = { dragging = false },
                onDragCancel = { dragging = false },
            ) { change, dragAmount ->
                change.consume()
                if (placement.isHorizontal) {
                    val delta = with(density) { dragAmount.x.toDp() }
                    val next = when (placement) {
                        NativeDrawerPlacement.Right -> dragWidth - delta
                        NativeDrawerPlacement.Left -> dragWidth + delta
                        else -> dragWidth
                    }
                    dragWidth = onUpdateWidth(next)
                } else {
                    val delta = with(density) { dragAmount.y.toDp() }
                    val next = when (placement) {
                        NativeDrawerPlacement.Bottom -> dragHeight - delta
                        NativeDrawerPlacement.Top -> dragHeight + delta
                        else -> dragHeight
                    }
                    dragHeight = onUpdateHeight(next)
                }
            }
        }
        .background(background)

    when (placement) {
        NativeDrawerPlacement.Right -> Box(
            modifier = resizeModifier
                .align(Alignment.CenterStart)
                .offset(x = -NativeDrawerResizeTriggerOffset)
                .width(NativeDrawerResizeTriggerSize)
                .fillMaxHeight(),
        )

        NativeDrawerPlacement.Left -> Box(
            modifier = resizeModifier
                .align(Alignment.CenterEnd)
                .offset(x = NativeDrawerResizeTriggerOffset)
                .width(NativeDrawerResizeTriggerSize)
                .fillMaxHeight(),
        )

        NativeDrawerPlacement.Top -> Box(
            modifier = resizeModifier
                .align(Alignment.BottomCenter)
                .offset(y = NativeDrawerResizeTriggerOffset)
                .fillMaxWidth()
                .height(NativeDrawerResizeTriggerSize),
        )

        NativeDrawerPlacement.Bottom -> Box(
            modifier = resizeModifier
                .align(Alignment.TopCenter)
                .offset(y = -NativeDrawerResizeTriggerOffset)
                .fillMaxWidth()
                .height(NativeDrawerResizeTriggerSize),
        )
    }
}

@Composable
private fun NativeDrawerCloseButton(onClick: () -> Unit) {
    val tokens = NativeThemeDefaults.semantic.drawer
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when {
            pressed -> tokens.closeColorPressed
            hovered -> tokens.closeColorHover
            else -> Color.Transparent
        },
        animationSpec = tween(300, easing = NativeDrawerEasing),
        label = "nativeDrawerCloseBackground",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.closeIconColorPressed
            hovered -> tokens.closeIconColorHover
            else -> tokens.closeIconColor
        },
        animationSpec = tween(300, easing = NativeDrawerEasing),
        label = "nativeDrawerCloseIcon",
    )
    Box(
        modifier = Modifier
            .size(tokens.closeSize)
            .clip(RoundedCornerShape(tokens.closeBorderRadius))
            .background(background, RoundedCornerShape(tokens.closeBorderRadius))
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(tokens.closeIconSize)) {
            val inset = 4.5f
            drawLine(
                color = iconColor,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = iconColor,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
        }
    }
}

internal fun nativeDrawerRegulateSize(size: Dp, minSize: Dp?, maxSize: Dp?): Dp {
    val minApplied = minSize?.let { if (size < it) it else size } ?: size
    return maxSize?.let { if (minApplied > it) it else minApplied } ?: minApplied
}

internal fun nativeDrawerPlacementOffsetForTest(
    placement: NativeDrawerPlacement,
    viewportSize: IntSize,
    panelSize: IntSize,
    progress: Float,
    shadowInsetPx: Int,
): IntOffset = NativeDrawerPlacementOffsetCalculator.calculate(
    placement = placement,
    viewportSize = viewportSize,
    panelSize = panelSize,
    progress = progress,
    shadowInsetPx = shadowInsetPx,
)

private val NativeDrawerPlacement.isHorizontal: Boolean
    get() = this == NativeDrawerPlacement.Left || this == NativeDrawerPlacement.Right

private fun nativeDrawerShape(placement: NativeDrawerPlacement, radius: Dp): Shape {
    return when (placement) {
        NativeDrawerPlacement.Right -> RoundedCornerShape(topStart = radius, bottomStart = radius)
        NativeDrawerPlacement.Left -> RoundedCornerShape(topEnd = radius, bottomEnd = radius)
        NativeDrawerPlacement.Top -> RoundedCornerShape(bottomStart = radius, bottomEnd = radius)
        NativeDrawerPlacement.Bottom -> RoundedCornerShape(topStart = radius, topEnd = radius)
    }
}

private fun Density.nativeDrawerPanelSize(
    placement: NativeDrawerPlacement,
    width: Dp,
    height: Dp,
    viewportSize: IntSize,
): IntSize {
    return if (placement.isHorizontal) {
        IntSize(width.roundToPx(), viewportSize.height)
    } else {
        IntSize(viewportSize.width, height.roundToPx())
    }
}

private fun Density.nativeDrawerPanelOffset(
    placement: NativeDrawerPlacement,
    viewportSize: IntSize,
    panelSize: IntSize,
    progress: Float,
    shadowInsetPx: Int,
): IntOffset {
    val hidden = 1f - progress.coerceIn(0f, 1f)
    val x = when (placement) {
        NativeDrawerPlacement.Left -> -(panelSize.width * hidden).roundToInt()
        NativeDrawerPlacement.Right -> viewportSize.width - panelSize.width + (panelSize.width * hidden).roundToInt()
        else -> 0
    }
    val y = when (placement) {
        NativeDrawerPlacement.Top -> -(panelSize.height * hidden).roundToInt()
        NativeDrawerPlacement.Bottom -> viewportSize.height - panelSize.height + (panelSize.height * hidden).roundToInt()
        else -> 0
    }
    return IntOffset(x - shadowInsetPx, y - shadowInsetPx)
}

private data class NativeDrawerShadowLayer(
    val offsetY: Dp,
    val blurRadius: Dp,
    val spread: Dp,
    val alphaFactor: Float,
)

private data class NativeDrawerCachedShadowLayer(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val radius: Float,
    val color: Int,
    val maskFilter: MaskFilter,
)

private fun Modifier.nativeDrawerBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = drawWithCache {
    val radiusPx = radius.toPx()
    val cachedLayers = if (color.alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        emptyList()
    } else {
        NativeDrawerShadowLayers.mapNotNull { layer ->
            val spreadPx = layer.spread.toPx()
            val shadowWidth = size.width + spreadPx * 2f
            val shadowHeight = size.height + spreadPx * 2f
            if (shadowWidth <= 0f || shadowHeight <= 0f) {
                null
            } else {
                NativeDrawerCachedShadowLayer(
                    left = -spreadPx,
                    top = layer.offsetY.toPx() - spreadPx,
                    width = shadowWidth,
                    height = shadowHeight,
                    radius = (radiusPx + spreadPx).coerceAtLeast(0f),
                    color = color
                        .copy(alpha = color.alpha * layer.alphaFactor)
                        .toNativeDrawerSkiaColor(),
                    maskFilter = MaskFilter.makeBlur(
                        FilterBlurMode.NORMAL,
                        MaskFilter.convertRadiusToSigma(layer.blurRadius.toPx().coerceAtLeast(0.5f)),
                    ),
                )
            }
        }
    }
    onDrawBehind {
        if (cachedLayers.isEmpty()) return@onDrawBehind
        drawIntoCanvas { canvas ->
            Paint().use { paint ->
                paint.mode = PaintMode.FILL
                paint.isAntiAlias = true
                cachedLayers.forEach { layer ->
                    paint.color = layer.color
                    paint.maskFilter = layer.maskFilter
                    canvas.skiaCanvas.drawRRect(
                        RRect.makeXYWH(
                            layer.left,
                            layer.top,
                            layer.width,
                            layer.height,
                            layer.radius,
                        ),
                        paint,
                    )
                }
                paint.maskFilter = null
            }
        }
    }
}

private fun Modifier.nativeDrawerPanelPointerBarrier(): Modifier = pointerInput(Unit) {
    // 只让 panel 成为 hit target，阻止事件落到后方 mask；不 consume，保留正文选择和子控件交互。
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent()
        }
    }
}

private fun Color.toNativeDrawerSkiaColor(): Int {
    fun Float.channelToByte(): Int = (coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    return org.jetbrains.skia.Color.makeARGB(
        alpha.channelToByte(),
        red.channelToByte(),
        green.channelToByte(),
        blue.channelToByte(),
    )
}

private object NativeDrawerWindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

private data class NativeDrawerFloatingPositionProvider(
    val placement: NativeDrawerPlacement,
    val panelSize: IntSize,
    val progress: Float,
    val shadowInsetPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        return NativeDrawerPlacementOffsetCalculator.calculate(
            placement = placement,
            viewportSize = windowSize,
            panelSize = panelSize,
            progress = progress,
            shadowInsetPx = shadowInsetPx,
        )
    }
}

private object NativeDrawerPlacementOffsetCalculator {
    fun calculate(
        placement: NativeDrawerPlacement,
        viewportSize: IntSize,
        panelSize: IntSize,
        progress: Float,
        shadowInsetPx: Int,
    ): IntOffset {
        val hidden = 1f - progress.coerceIn(0f, 1f)
        val x = when (placement) {
            NativeDrawerPlacement.Left -> -(panelSize.width * hidden).roundToInt()
            NativeDrawerPlacement.Right -> viewportSize.width - panelSize.width + (panelSize.width * hidden).roundToInt()
            else -> 0
        }
        val y = when (placement) {
            NativeDrawerPlacement.Top -> -(panelSize.height * hidden).roundToInt()
            NativeDrawerPlacement.Bottom -> viewportSize.height - panelSize.height + (panelSize.height * hidden).roundToInt()
            else -> 0
        }
        return IntOffset(x - shadowInsetPx, y - shadowInsetPx)
    }
}
