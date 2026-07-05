@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.skia.*
import xyz.labmem.compose.nativeui.theme.NativePopoverTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.roundToInt
import kotlin.ranges.coerceAtLeast

/**
 * @author ltty
 */
enum class NativePopoverPlacement {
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
enum class NativePopoverTrigger {
    Hover,
    Click,
    Focus,
    Manual,
}

/**
 * @author ltty
 */
enum class NativePopoverWidthMode {
    Content,
    Trigger,
}

private enum class NativePopoverSide {
    Top,
    Right,
    Bottom,
    Left,
}

/**
 * @author ltty
 */
@Stable
class NativePopoverController internal constructor() {
    internal var setShowHandler: ((Boolean) -> Unit)? = null
    internal var syncPositionHandler: (() -> Unit)? = null

    fun setShow(show: Boolean) {
        setShowHandler?.invoke(show)
    }

    fun syncPosition() {
        syncPositionHandler?.invoke()
    }
}

@Composable
fun rememberNativePopoverController(): NativePopoverController {
    return remember { NativePopoverController() }
}

private const val NativePopoverDefaultDelayMillis = 100
private const val NativePopoverDefaultDurationMillis = 100
private const val NativePopoverTransitionMillis = 150
private const val NativePopoverHiddenScale = 0.85f
private const val NativePopoverArrowSquareFactor = 1.4142135f
private val NativePopoverDefaultMaxWidth = 480.dp
private val NativePopoverDefaultScrollableMaxHeight = 240.dp
private val NativePopoverShadowInset = 42.dp
private val NativePopoverShadowLayers = listOf(
    NativePopoverShadowLayer(offsetY = 3.dp, blurRadius = 6.dp, spread = (-4).dp, alphaFactor = 0.16f),
    NativePopoverShadowLayer(offsetY = 6.dp, blurRadius = 16.dp, spread = 0.dp, alphaFactor = 0.10f),
    NativePopoverShadowLayer(offsetY = 9.dp, blurRadius = 28.dp, spread = 8.dp, alphaFactor = 0.07f),
)

@Composable
fun NativePopover(
    text: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Hover,
    placement: NativePopoverPlacement = NativePopoverPlacement.Top,
    showArrow: Boolean = true,
    raw: Boolean = false,
    overlap: Boolean = false,
    arrowPointToCenter: Boolean = false,
    delayMillis: Int = NativePopoverDefaultDelayMillis,
    durationMillis: Int = NativePopoverDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    width: Dp? = null,
    widthMode: NativePopoverWidthMode = NativePopoverWidthMode.Content,
    minWidth: Dp? = null,
    maxWidth: Dp? = NativePopoverDefaultMaxWidth,
    maxHeight: Dp? = null,
    contentPadding: PaddingValues? = null,
    headerPadding: PaddingValues? = null,
    footerPadding: PaddingValues? = null,
    scrollable: Boolean = false,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    NativePopover(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        showArrow = showArrow,
        raw = raw,
        overlap = overlap,
        arrowPointToCenter = arrowPointToCenter,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        width = width,
        widthMode = widthMode,
        minWidth = minWidth,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        contentPadding = contentPadding,
        headerPadding = headerPadding,
        footerPadding = footerPadding,
        scrollable = scrollable,
        x = x,
        y = y,
        controller = controller,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        popover = {
            Text(text)
        },
        content = content,
    )
}

@Composable
fun NativePopover(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Hover,
    placement: NativePopoverPlacement = NativePopoverPlacement.Top,
    showArrow: Boolean = true,
    raw: Boolean = false,
    overlap: Boolean = false,
    arrowPointToCenter: Boolean = false,
    delayMillis: Int = NativePopoverDefaultDelayMillis,
    durationMillis: Int = NativePopoverDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    width: Dp? = null,
    widthMode: NativePopoverWidthMode = NativePopoverWidthMode.Content,
    minWidth: Dp? = null,
    maxWidth: Dp? = NativePopoverDefaultMaxWidth,
    maxHeight: Dp? = null,
    contentPadding: PaddingValues? = null,
    headerPadding: PaddingValues? = null,
    footerPadding: PaddingValues? = null,
    scrollable: Boolean = false,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    popover: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.popover
    var innerShow by remember { mutableStateOf(defaultShow) }
    var triggerHovered by remember { mutableStateOf(false) }
    var panelHovered by remember { mutableStateOf(false) }
    var showJob by remember { mutableStateOf<Job?>(null) }
    var hideJob by remember { mutableStateOf<Job?>(null) }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var positionVersion by remember { mutableIntStateOf(0) }
    val requestedPopupPlacement = placement.toNativePopupPlacement()
    var resolvedPopupPlacement by remember(requestedPopupPlacement) { mutableStateOf(requestedPopupPlacement) }
    val mergedShow = show ?: innerShow
    val positionManually = x != null && y != null
    val mergedShowArrow = showArrow && !overlap

    fun setShow(next: Boolean, notify: Boolean = true) {
        if (disabled || next == mergedShow) return
        if (show == null) innerShow = next
        if (notify) onUpdateShow?.invoke(next)
    }

    fun setInternalShow(next: Boolean) {
        if (show == null) innerShow = next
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

    DisposableEffect(controller) {
        controller?.setShowHandler = { next -> setInternalShow(next) }
        controller?.syncPositionHandler = { positionVersion++ }
        onDispose {
            if (controller?.setShowHandler != null) controller.setShowHandler = null
            if (controller?.syncPositionHandler != null) controller.syncPositionHandler = null
        }
    }

    DisposableEffect(Unit) {
        onDispose { clearPendingJobs() }
    }

    LaunchedEffect(disabled) {
        if (disabled) {
            clearPendingJobs()
            if (show == null) innerShow = false
            if (mergedShow) onUpdateShow?.invoke(false)
        }
    }

    LaunchedEffect(trigger) {
        triggerHovered = false
        panelHovered = false
        clearPendingJobs()
    }

    val triggerModifier = when {
        positionManually -> modifier
        trigger == NativePopoverTrigger.Hover -> modifier
            .onPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                requestHoverShow()
            }
            .onPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                requestHoverHide()
            }
        trigger == NativePopoverTrigger.Click -> modifier
            .onPointerEvent(PointerEventType.Release) { setShow(!mergedShow) }
        trigger == NativePopoverTrigger.Focus -> modifier
            .onFocusChanged { focusState ->
                setShow(focusState.isFocused || focusState.hasFocus)
            }
            .focusable()
        else -> modifier
    }.onSizeChanged { triggerWidthPx = it.width }

    val panelHoverModifier = if (trigger == NativePopoverTrigger.Hover && keepAliveOnHover && !positionManually) {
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

    val widthFromTrigger = widthMode == NativePopoverWidthMode.Trigger && triggerWidthPx > 0
    val resolvedWidth = when {
        width != null -> width
        widthFromTrigger -> with(density) { triggerWidthPx.toDp() }
        else -> null
    }
    val gapPx = with(density) {
        when {
            overlap -> 0.dp
            mergedShowArrow -> (tokens.spaceArrow - tokens.arrowHeight).coerceAtLeast(0.dp)
            else -> tokens.space
        }.roundToPx()
    }
    val shadowInsetPx = with(density) { NativePopoverShadowInset.roundToPx() }
    val absoluteAnchorBounds = if (positionManually) {
        IntRect(x!!, y!!, x + 1, y + 1)
    } else {
        null
    }
    val popupPositionProvider = remember(
        requestedPopupPlacement,
        gapPx,
        shadowInsetPx,
        overlap,
        flip,
        absoluteAnchorBounds,
        arrowPointToCenter,
        positionVersion,
    ) {
        NativePopoverPositionProvider(
            placement = placement,
            gap = gapPx,
            contentInsetPx = shadowInsetPx,
            overlap = overlap,
            flip = flip,
            absoluteAnchorBounds = absoluteAnchorBounds,
            onResolvedPlacement = { resolvedPopupPlacement = it },
        )
    }

    Box(modifier = triggerModifier) {
        content()
        NativePopupLayer(
            visible = !disabled && mergedShow,
            popupPositionProvider = popupPositionProvider,
            focusable = trigger == NativePopoverTrigger.Click || onClickOutside != null,
            dismissOnBackPress = false,
            dismissOnClickOutside = trigger == NativePopoverTrigger.Click || onClickOutside != null,
            onDismissRequest = {
                onClickOutside?.invoke()
                setShow(false)
            },
            exitDurationMillis = if (animated) NativePopoverTransitionMillis else 0,
            hiddenScale = NativePopoverHiddenScale,
        ) { motion ->
            NativePopoverPanel(
                placement = resolvedPopupPlacement.toNativePopoverPlacement(),
                tokens = tokens,
                showArrow = mergedShowArrow,
                raw = raw,
                arrowPointToCenter = arrowPointToCenter,
                scrollable = scrollable,
                width = resolvedWidth,
                minWidth = minWidth,
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                contentPadding = contentPadding,
                headerPadding = headerPadding,
                footerPadding = footerPadding,
                header = header,
                footer = footer,
                modifier = panelHoverModifier.nativeOverlayScaleLayer(
                    motion = motion,
                    transformOrigin = if (overlap) {
                        nativePopupOverlapTransformOrigin(resolvedPopupPlacement)
                    } else {
                        nativePopupTransformOrigin(resolvedPopupPlacement)
                    },
                    fadeSurface = true,
                ),
                content = popover,
            )
        }
    }
}

@Composable
private fun NativePopoverPanel(
    placement: NativePopoverPlacement,
    tokens: NativePopoverTokens,
    showArrow: Boolean,
    raw: Boolean,
    arrowPointToCenter: Boolean,
    scrollable: Boolean,
    width: Dp?,
    minWidth: Dp?,
    maxWidth: Dp?,
    maxHeight: Dp?,
    contentPadding: PaddingValues?,
    headerPadding: PaddingValues?,
    footerPadding: PaddingValues?,
    header: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val side = placement.side()
    val body: @Composable () -> Unit = {
        NativePopoverBody(
            tokens = tokens,
            raw = raw,
            scrollable = scrollable,
            width = width,
            minWidth = minWidth,
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            contentPadding = contentPadding,
            headerPadding = headerPadding,
            footerPadding = footerPadding,
            header = header,
            footer = footer,
            content = content,
        )
    }
    val arrow: @Composable () -> Unit = {
        if (showArrow) {
            NativePopoverArrow(
                placement = placement,
                tokens = tokens,
                modifier = placement.arrowModifier(tokens, arrowPointToCenter),
            )
        }
    }

    Box(modifier = modifier.padding(NativePopoverShadowInset)) {
        when (side) {
            NativePopoverSide.Top -> Column(horizontalAlignment = placement.horizontalArrowAlignment(arrowPointToCenter)) {
                body()
                arrow()
            }
            NativePopoverSide.Bottom -> Column(horizontalAlignment = placement.horizontalArrowAlignment(arrowPointToCenter)) {
                arrow()
                body()
            }
            NativePopoverSide.Left -> Row(verticalAlignment = placement.verticalArrowAlignment(arrowPointToCenter)) {
                body()
                arrow()
            }
            NativePopoverSide.Right -> Row(verticalAlignment = placement.verticalArrowAlignment(arrowPointToCenter)) {
                arrow()
                body()
            }
        }
    }
}

@Composable
private fun NativePopoverBody(
    tokens: NativePopoverTokens,
    raw: Boolean,
    scrollable: Boolean,
    width: Dp?,
    minWidth: Dp?,
    maxWidth: Dp?,
    maxHeight: Dp?,
    contentPadding: PaddingValues?,
    headerPadding: PaddingValues?,
    footerPadding: PaddingValues?,
    header: (@Composable () -> Unit)?,
    footer: (@Composable () -> Unit)?,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    val shadowModifier = Modifier.nativePopoverBoxShadow(
        radius = if (raw) 0.dp else tokens.borderRadius,
        color = tokens.boxShadow,
    )
    val hasHeaderOrFooter = header != null || footer != null
    val fillSlotWidth = width != null || minWidth != null
    val resolvedMaxHeight = if (scrollable) maxHeight ?: NativePopoverDefaultScrollableMaxHeight else maxHeight
    val sizeModifier = Modifier
        .then(if (width != null) Modifier.width(width) else Modifier)
        .then(
            when {
                minWidth != null && maxWidth != null -> Modifier.widthIn(min = minWidth, max = maxWidth)
                minWidth != null -> Modifier.widthIn(min = minWidth)
                maxWidth != null -> Modifier.widthIn(max = maxWidth)
                else -> Modifier
            },
        )
        .then(if (resolvedMaxHeight != null) Modifier.heightIn(max = resolvedMaxHeight) else Modifier)

    if (raw) {
        Box(modifier = sizeModifier.then(shadowModifier)) {
            content()
        }
        return
    }

    CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.textColor,
                    fontSize = tokens.fontSize,
                ),
            ),
        ) {
            Column(
                modifier = sizeModifier
                    .then(shadowModifier)
                    .clip(shape)
                    .background(tokens.color, shape),
            ) {
                if (header != null) {
                    NativePopoverSection(
                        tokens = tokens,
                        padding = headerPadding ?: tokens.defaultPadding(),
                        fillWidth = fillSlotWidth,
                        dividerAtBottom = true,
                        content = header,
                    )
                }
                val contentBlock: @Composable ColumnScope.() -> Unit = {
                    NativePopoverContent(
                        padding = contentPadding ?: tokens.defaultPadding(),
                        fillWidth = fillSlotWidth,
                        content = content,
                    )
                }
                if (scrollable) {
                    NativeScrollbar(
                        modifier = if (fillSlotWidth) Modifier.fillMaxWidth() else Modifier,
                        trigger = NativeScrollbarTrigger.Hover,
                    ) {
                        Column(content = contentBlock)
                    }
                } else {
                    contentBlock()
                }
                if (footer != null) {
                    NativePopoverSection(
                        tokens = tokens,
                        padding = footerPadding ?: tokens.defaultPadding(),
                        fillWidth = fillSlotWidth,
                        dividerAtTop = true,
                        content = footer,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.NativePopoverContent(
    padding: PaddingValues,
    fillWidth: Boolean,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .padding(padding),
    ) {
        content()
    }
}

@Composable
private fun NativePopoverSection(
    tokens: NativePopoverTokens,
    padding: PaddingValues,
    fillWidth: Boolean,
    dividerAtTop: Boolean = false,
    dividerAtBottom: Boolean = false,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .drawBehind {
                val stroke = 1.dp.toPx()
                if (dividerAtTop) {
                    drawLine(tokens.dividerColor, Offset.Zero, Offset(size.width, 0f), strokeWidth = stroke)
                }
                if (dividerAtBottom) {
                    drawLine(tokens.dividerColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = stroke)
                }
            }
            .padding(padding),
    ) {
        content()
    }
}

private fun NativePopoverTokens.defaultPadding(): PaddingValues {
    return PaddingValues(horizontal = paddingHorizontal, vertical = paddingVertical)
}

private data class NativePopoverShadowLayer(
    val offsetY: Dp,
    val blurRadius: Dp,
    val spread: Dp,
    val alphaFactor: Float,
)

private data class NativePopoverCachedShadowLayer(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val radius: Float,
    val color: Int,
    val maskFilter: MaskFilter,
)

private fun Modifier.nativePopoverBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = drawWithCache {
    val radiusPx = radius.toPx()
    val cachedLayers = if (color.alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        emptyList()
    } else {
        NativePopoverShadowLayers.mapNotNull { layer ->
            val spreadPx = layer.spread.toPx()
            val shadowWidth = size.width + spreadPx * 2f
            val shadowHeight = size.height + spreadPx * 2f
            if (shadowWidth <= 0f || shadowHeight <= 0f) {
                null
            } else {
                NativePopoverCachedShadowLayer(
                    left = -spreadPx,
                    top = layer.offsetY.toPx() - spreadPx,
                    width = shadowWidth,
                    height = shadowHeight,
                    radius = (radiusPx + spreadPx).coerceAtLeast(0f),
                    color = color
                        .copy(alpha = color.alpha * layer.alphaFactor)
                        .toNativePopoverSkiaColor(),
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

private fun Color.toNativePopoverSkiaColor(): Int {
    fun Float.channelToByte(): Int = (coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    return org.jetbrains.skia.Color.makeARGB(
        alpha.channelToByte(),
        red.channelToByte(),
        green.channelToByte(),
        blue.channelToByte(),
    )
}

@Composable
private fun NativePopoverArrow(
    placement: NativePopoverPlacement,
    tokens: NativePopoverTokens,
    modifier: Modifier = Modifier,
) {
    val side = placement.side()
    val arrowHeight = tokens.arrowHeight
    val arrowSquareSize = arrowHeight * NativePopoverArrowSquareFactor
    val sizeModifier = when (side) {
        NativePopoverSide.Top,
        NativePopoverSide.Bottom -> Modifier.size(arrowHeight * 2f, arrowHeight)
        NativePopoverSide.Left,
        NativePopoverSide.Right -> Modifier.size(arrowHeight, arrowHeight * 2f)
    }

    Box(modifier = modifier.then(sizeModifier).clipToBounds()) {
        val squareOffset = when (side) {
            NativePopoverSide.Top -> Modifier.offset(
                x = arrowHeight - arrowSquareSize / 2f,
                y = -arrowSquareSize / 2f,
            )
            NativePopoverSide.Bottom -> Modifier.offset(
                x = arrowHeight - arrowSquareSize / 2f,
                y = arrowHeight - arrowSquareSize / 2f,
            )
            NativePopoverSide.Left -> Modifier.offset(
                x = -arrowSquareSize / 2f,
                y = arrowHeight - arrowSquareSize / 2f,
            )
            NativePopoverSide.Right -> Modifier.offset(
                x = arrowHeight - arrowSquareSize / 2f,
                y = arrowHeight - arrowSquareSize / 2f,
            )
        }
        Box(
            modifier = squareOffset
                .size(arrowSquareSize)
                .graphicsLayer { rotationZ = 45f }
                .background(tokens.color),
        )
    }
}

private fun NativePopoverPlacement.horizontalArrowAlignment(arrowPointToCenter: Boolean): Alignment.Horizontal {
    if (arrowPointToCenter) return Alignment.CenterHorizontally
    return when (this) {
        NativePopoverPlacement.TopStart,
        NativePopoverPlacement.BottomStart -> Alignment.Start
        NativePopoverPlacement.TopEnd,
        NativePopoverPlacement.BottomEnd -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
}

private fun NativePopoverPlacement.verticalArrowAlignment(arrowPointToCenter: Boolean): Alignment.Vertical {
    if (arrowPointToCenter) return Alignment.CenterVertically
    return when (this) {
        NativePopoverPlacement.LeftStart,
        NativePopoverPlacement.RightStart -> Alignment.Top
        NativePopoverPlacement.LeftEnd,
        NativePopoverPlacement.RightEnd -> Alignment.Bottom
        else -> Alignment.CenterVertically
    }
}

private fun NativePopoverPlacement.arrowModifier(
    tokens: NativePopoverTokens,
    arrowPointToCenter: Boolean,
): Modifier {
    if (arrowPointToCenter) return Modifier
    return when (this) {
        NativePopoverPlacement.TopStart,
        NativePopoverPlacement.BottomStart -> Modifier.padding(start = tokens.arrowOffset)
        NativePopoverPlacement.TopEnd,
        NativePopoverPlacement.BottomEnd -> Modifier.padding(end = tokens.arrowOffset)
        NativePopoverPlacement.LeftStart,
        NativePopoverPlacement.RightStart -> Modifier.padding(top = tokens.arrowOffsetVertical)
        NativePopoverPlacement.LeftEnd,
        NativePopoverPlacement.RightEnd -> Modifier.padding(bottom = tokens.arrowOffsetVertical)
        else -> Modifier
    }
}

private fun NativePopoverPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativePopoverPlacement.TopStart -> NativePopupPlacement.TopStart
    NativePopoverPlacement.Top -> NativePopupPlacement.Top
    NativePopoverPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativePopoverPlacement.RightStart -> NativePopupPlacement.RightStart
    NativePopoverPlacement.Right -> NativePopupPlacement.Right
    NativePopoverPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativePopoverPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativePopoverPlacement.Bottom -> NativePopupPlacement.Bottom
    NativePopoverPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativePopoverPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativePopoverPlacement.Left -> NativePopupPlacement.Left
    NativePopoverPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

private fun NativePopupPlacement.toNativePopoverPlacement(): NativePopoverPlacement = when (this) {
    NativePopupPlacement.TopStart -> NativePopoverPlacement.TopStart
    NativePopupPlacement.Top -> NativePopoverPlacement.Top
    NativePopupPlacement.TopEnd -> NativePopoverPlacement.TopEnd
    NativePopupPlacement.RightStart -> NativePopoverPlacement.RightStart
    NativePopupPlacement.Right -> NativePopoverPlacement.Right
    NativePopupPlacement.RightEnd -> NativePopoverPlacement.RightEnd
    NativePopupPlacement.BottomStart -> NativePopoverPlacement.BottomStart
    NativePopupPlacement.Bottom -> NativePopoverPlacement.Bottom
    NativePopupPlacement.BottomEnd -> NativePopoverPlacement.BottomEnd
    NativePopupPlacement.LeftStart -> NativePopoverPlacement.LeftStart
    NativePopupPlacement.Left -> NativePopoverPlacement.Left
    NativePopupPlacement.LeftEnd -> NativePopoverPlacement.LeftEnd
}

private fun NativePopoverPlacement.side(): NativePopoverSide = when (this) {
    NativePopoverPlacement.TopStart,
    NativePopoverPlacement.Top,
    NativePopoverPlacement.TopEnd -> NativePopoverSide.Top
    NativePopoverPlacement.RightStart,
    NativePopoverPlacement.Right,
    NativePopoverPlacement.RightEnd -> NativePopoverSide.Right
    NativePopoverPlacement.BottomStart,
    NativePopoverPlacement.Bottom,
    NativePopoverPlacement.BottomEnd -> NativePopoverSide.Bottom
    NativePopoverPlacement.LeftStart,
    NativePopoverPlacement.Left,
    NativePopoverPlacement.LeftEnd -> NativePopoverSide.Left
}

private data class NativePopoverPositionProvider(
    val placement: NativePopoverPlacement,
    val gap: Int,
    val contentInsetPx: Int,
    val overlap: Boolean,
    val margin: Int = 8,
    val flip: Boolean,
    val absoluteAnchorBounds: IntRect?,
    val onResolvedPlacement: (NativePopupPlacement) -> Unit,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gap,
        marginPx = margin,
        absoluteAnchorBounds = absoluteAnchorBounds,
        contentInsetPx = contentInsetPx,
        overlap = overlap,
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
