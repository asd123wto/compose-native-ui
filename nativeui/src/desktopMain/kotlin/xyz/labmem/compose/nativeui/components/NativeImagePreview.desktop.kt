@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.generated.resources.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.min

private val NativeImagePreviewEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeImagePreviewEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeImagePreviewEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private const val NativeImagePreviewTransitionMillis = 300

@Composable
actual fun NativeImagePreview(
    src: String?,
    modifier: Modifier,
    show: Boolean?,
    defaultShow: Boolean,
    showToolbar: Boolean,
    showToolbarTooltip: Boolean,
    previewModifier: Modifier,
    toolbarStyle: NativeImageToolbarStyle,
    onUpdateShow: ((Boolean) -> Unit)?,
    onClose: (() -> Unit)?,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)?,
    style: NativeImageStyle,
    interactions: NativeImageInteractions,
) {
    NativeImagePreview(
        srcList = listOfNotNull(src),
        current = 0,
        modifier = modifier,
        show = show,
        defaultShow = defaultShow,
        showToolbar = showToolbar,
        showToolbarTooltip = showToolbarTooltip,
        previewModifier = previewModifier,
        toolbarStyle = toolbarStyle,
        onUpdateShow = onUpdateShow,
        onClose = onClose,
        renderToolbar = renderToolbar,
        style = style,
        interactions = interactions,
    )
}

@Composable
actual fun NativeImagePreview(
    srcList: List<String>,
    current: Int,
    modifier: Modifier,
    show: Boolean?,
    defaultShow: Boolean,
    showToolbar: Boolean,
    showToolbarTooltip: Boolean,
    previewModifier: Modifier,
    toolbarStyle: NativeImageToolbarStyle,
    onUpdateShow: ((Boolean) -> Unit)?,
    onUpdateCurrent: ((Int) -> Unit)?,
    onClose: (() -> Unit)?,
    onPreviewPrev: (() -> Unit)?,
    onPreviewNext: (() -> Unit)?,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)?,
    style: NativeImageStyle,
    interactions: NativeImageInteractions,
) {
    var innerShow by remember { mutableStateOf(defaultShow) }
    val mergedShow = show ?: innerShow
    val normalizedCurrent = current.coerceIn(0, (srcList.size - 1).coerceAtLeast(0))
    val src = srcList.getOrNull(normalizedCurrent)

    fun updateShow(next: Boolean) {
        if (show == null) innerShow = next
        onUpdateShow?.invoke(next)
    }

    fun close() {
        if (!mergedShow) return
        onClose?.invoke()
        updateShow(false)
    }

    if (srcList.isEmpty()) return

    NativeImagePreviewOverlay(
        src = src,
        srcList = srcList,
        current = normalizedCurrent,
        show = mergedShow,
        modifier = modifier,
        showToolbar = showToolbar,
        showToolbarTooltip = showToolbarTooltip,
        previewModifier = previewModifier,
        toolbarStyle = toolbarStyle,
        onClose = ::close,
        onUpdateCurrent = { next ->
            onUpdateCurrent?.invoke(next)
        },
        onPreviewPrev = onPreviewPrev,
        onPreviewNext = onPreviewNext,
        renderToolbar = renderToolbar,
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeImagePreviewOverlay(
    src: String?,
    srcList: List<String>,
    current: Int,
    show: Boolean,
    modifier: Modifier,
    showToolbar: Boolean,
    showToolbarTooltip: Boolean,
    previewModifier: Modifier,
    toolbarStyle: NativeImageToolbarStyle,
    onClose: () -> Unit,
    onUpdateCurrent: (Int) -> Unit,
    onPreviewPrev: (() -> Unit)?,
    onPreviewNext: (() -> Unit)?,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)?,
    style: NativeImageStyle,
    interactions: NativeImageInteractions,
) {
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val containerWidth = with(density) { containerSize.width.toDp() }
    val containerHeight = with(density) { containerSize.height.toDp() }
    var displayedCurrent by remember(srcList) { mutableIntStateOf(current) }
    LaunchedEffect(current, srcList) {
        displayedCurrent = current.coerceIn(0, (srcList.size - 1).coerceAtLeast(0))
    }
    val displayedSrc = srcList.getOrNull(displayedCurrent) ?: src
    val result = rememberNativeImage(src = displayedSrc, fallbackSrc = null, onLoad = null, onError = null)
    var scale by remember { mutableFloatStateOf(1f) }
    var rotate by remember { mutableFloatStateOf(0f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val transformSpec = tween<Float>(
        durationMillis = if (dragging) 0 else NativeImagePreviewTransitionMillis,
        easing = NativeImagePreviewEaseInOut,
    )
    val animatedScale by animateFloatAsState(scale, animationSpec = transformSpec, label = "nativeImageScale")
    val animatedRotate by animateFloatAsState(rotate, animationSpec = transformSpec, label = "nativeImageRotate")
    val animatedOffsetX by animateFloatAsState(offsetX, animationSpec = transformSpec, label = "nativeImageOffsetX")
    val animatedOffsetY by animateFloatAsState(offsetY, animationSpec = transformSpec, label = "nativeImageOffsetY")
    val scope = rememberCoroutineScope()
    val previewFocusRequester = remember { FocusRequester() }

    fun resetTransform() {
        scale = 1f
        rotate = 0f
        offsetX = 0f
        offsetY = 0f
        dragging = false
    }

    LaunchedEffect(displayedSrc) {
        resetTransform()
    }

    // 预览图先按视口适配展示，这里反算 Naive UI 原始尺寸按钮需要的缩放倍数。
    fun originalSizeScale(): Float {
        val bitmap = result.bitmap ?: return 1f
        val bleeding = with(density) { 32.dp.toPx() }
        val maxWidth = (containerSize.width.toFloat() - bleeding).coerceAtLeast(1f)
        val maxHeight = (containerSize.height.toFloat() - bleeding).coerceAtLeast(1f)
        val fitScale = min(1f, min(maxWidth / bitmap.width.toFloat(), maxHeight / bitmap.height.toFloat()))
        return if (fitScale > 0f) 1f / fitScale else 1f
    }

    fun normalizeOffsetForScale(targetScale: Float): Pair<Float, Float> {
        val bitmap = result.bitmap ?: return 0f to 0f
        val bleeding = with(density) { 32.dp.toPx() }
        val maxWidth = (containerSize.width.toFloat() - bleeding).coerceAtLeast(1f)
        val maxHeight = (containerSize.height.toFloat() - bleeding).coerceAtLeast(1f)
        val fitScale = min(1f, min(maxWidth / bitmap.width.toFloat(), maxHeight / bitmap.height.toFloat()))
        val visibleWidth = bitmap.width.toFloat() * fitScale * targetScale
        val visibleHeight = bitmap.height.toFloat() * fitScale * targetScale
        val limitX = ((visibleWidth - containerSize.width.toFloat()) / 2f).coerceAtLeast(0f)
        val limitY = ((visibleHeight - containerSize.height.toFloat()) / 2f).coerceAtLeast(0f)
        return offsetX.coerceIn(-limitX, limitX) to offsetY.coerceIn(-limitY, limitY)
    }

    fun maxScale(): Float {
        return maxOf(3f, originalSizeScale() * 2f)
    }

    fun updateCurrent(next: Int) {
        if (srcList.isEmpty()) return
        val size = srcList.size
        val normalized = ((next % size) + size) % size
        resetTransform()
        displayedCurrent = normalized
        onUpdateCurrent(normalized)
    }

    fun action(action: NativeImageToolbarAction) {
        when (action) {
            NativeImageToolbarAction.Prev -> {
                updateCurrent(displayedCurrent - 1)
                onPreviewPrev?.invoke()
            }
            NativeImageToolbarAction.Next -> {
                updateCurrent(displayedCurrent + 1)
                onPreviewNext?.invoke()
            }
            NativeImageToolbarAction.RotateCounterclockwise -> rotate -= 90f
            NativeImageToolbarAction.RotateClockwise -> rotate += 90f
            NativeImageToolbarAction.ResizeToOriginalSize -> {
                scale = originalSizeScale()
                offsetX = 0f
                offsetY = 0f
            }
            NativeImageToolbarAction.ZoomOut -> {
                val nextScale = (scale / 1.5f).coerceAtLeast(0.5f)
                val (nextOffsetX, nextOffsetY) = normalizeOffsetForScale(nextScale)
                scale = nextScale
                offsetX = nextOffsetX
                offsetY = nextOffsetY
            }
            NativeImageToolbarAction.ZoomIn -> scale = (scale * 1.5f).coerceAtMost(maxScale())
            NativeImageToolbarAction.Download -> {
                displayedSrc?.let { source ->
                    scope.launch { nativeImageDownload(source) }
                }
            }
            NativeImageToolbarAction.Close -> onClose()
        }
    }

    NativePopupTransitionHost(
        visible = show,
        popupPositionProvider = NativeImageWindowOriginPositionProvider,
        focusable = true,
        dismissOnBackPress = true,
        dismissOnClickOutside = false,
        clippingEnabled = false,
        exitDurationMillis = NativeImagePreviewTransitionMillis,
        onDismissRequest = onClose,
    ) { targetVisible ->
        LaunchedEffect(targetVisible) {
            if (targetVisible) {
                runCatching { previewFocusRequester.requestFocus() }
            }
        }
        NativeImagePopupInspection(
            loaded = result.bitmap != null,
            failed = result.failed,
            visible = targetVisible,
            style = style,
            interactions = interactions,
        ) { inspectionModifier, dispatcher, hoveredParts, hasCustomization ->
        Box(
            modifier = inspectionModifier
                .requiredSize(containerWidth, containerHeight)
                .focusRequester(previewFocusRequester)
                .focusable()
                .onPointerEvent(PointerEventType.Scroll) { event ->
                    val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    if (deltaY < 0f) {
                        action(NativeImageToolbarAction.ZoomIn)
                    } else if (deltaY > 0f) {
                        action(NativeImageToolbarAction.ZoomOut)
                    }
                    event.changes.forEach { it.consume() }
                }
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.Escape -> {
                            onClose()
                            true
                        }
                        Key.Spacebar -> true
                        Key.DirectionLeft -> {
                            if (srcList.size > 1) action(NativeImageToolbarAction.Prev)
                            true
                        }
                        Key.DirectionRight -> {
                            if (srcList.size > 1) action(NativeImageToolbarAction.Next)
                            true
                        }
                        Key.DirectionUp -> {
                            action(NativeImageToolbarAction.ZoomIn)
                            true
                        }
                        Key.DirectionDown -> {
                            action(NativeImageToolbarAction.ZoomOut)
                            true
                        }
                        else -> false
                    }
                }
                .then(modifier),
        ) {
            AnimatedVisibility(
                visible = targetVisible,
                enter = fadeIn(tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseIn)),
                exit = fadeOut(tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseOut)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.30f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClose,
                        ),
                )
            }

            AnimatedVisibility(
                visible = targetVisible,
                enter = fadeIn(tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseIn)) +
                    scaleIn(
                        animationSpec = tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseInOut),
                        initialScale = 0.85f,
                        transformOrigin = TransformOrigin.Center,
                    ),
                exit = fadeOut(tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseOut)) +
                    scaleOut(
                        animationSpec = tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseInOut),
                        targetScale = 0.85f,
                        transformOrigin = TransformOrigin.Center,
                    ),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (result.bitmap != null) {
                        val bitmap = result.bitmap
                        val bleeding = with(density) { 32.dp.toPx() }
                        val maxWidth = (containerSize.width.toFloat() - bleeding).coerceAtLeast(1f)
                        val maxHeight = (containerSize.height.toFloat() - bleeding).coerceAtLeast(1f)
                        val fitScale = min(1f, min(maxWidth / bitmap.width.toFloat(), maxHeight / bitmap.height.toFloat()))
                        val previewWidth = with(density) { (bitmap.width * fitScale).toDp() }
                        val previewHeight = with(density) { (bitmap.height * fitScale).toDp() }
                        val scaledPreviewWidth = previewWidth * animatedScale
                        val scaledPreviewHeight = previewHeight * animatedScale
                        Box(
                            modifier = Modifier
                                .requiredSize(scaledPreviewWidth, scaledPreviewHeight)
                                .pointerHoverIcon(NativePointerIcons.Move)
                                .pointerInput(displayedSrc, scale) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            val originalScale = originalSizeScale()
                                            scale = if (scale == originalScale) 1f else originalScale
                                            offsetX = 0f
                                            offsetY = 0f
                                        },
                                    )
                                }
                                .pointerInput(displayedSrc) {
                                    detectDragGestures(
                                        onDragStart = {
                                            dragging = true
                                        },
                                        onDragEnd = {
                                            dragging = false
                                            val (nextOffsetX, nextOffsetY) = normalizeOffsetForScale(scale)
                                            offsetX = nextOffsetX
                                            offsetY = nextOffsetY
                                        },
                                        onDragCancel = {
                                            dragging = false
                                            val (nextOffsetX, nextOffsetY) = normalizeOffsetForScale(scale)
                                            offsetX = nextOffsetX
                                            offsetY = nextOffsetY
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            offsetX += dragAmount.x
                                            offsetY += dragAmount.y
                                        },
                                    )
                                }
                                .graphicsLayer {
                                    translationX = animatedOffsetX
                                    translationY = animatedOffsetY
                                    rotationZ = animatedRotate
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .requiredSize(previewWidth, previewHeight)
                                    .then(previewModifier)
                                    .graphicsLayer {
                                        scaleX = animatedScale
                                        scaleY = animatedScale
                                    },
                            ) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    } else if (result.failed) {
                        NativeImagePreviewError()
                    }
                }
            }

            if (showToolbar) {
                NativeImagePreviewToolbar(
                    visible = targetVisible,
                    showGroupActions = srcList.size > 1,
                    showToolbarTooltip = showToolbarTooltip,
                    toolbarStyle = toolbarStyle,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp),
                    onAction = ::action,
                    renderToolbar = renderToolbar,
                    loaded = result.bitmap != null,
                    failed = result.failed,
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
private fun NativeImagePreviewToolbar(
    visible: Boolean,
    showGroupActions: Boolean,
    showToolbarTooltip: Boolean,
    toolbarStyle: NativeImageToolbarStyle,
    modifier: Modifier,
    onAction: (NativeImageToolbarAction) -> Unit,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)?,
    loaded: Boolean,
    failed: Boolean,
    style: NativeImageStyle,
    dispatcher: NativePartInteractionDispatcher<NativeImagePartScope>,
    hoveredParts: MutableMap<NativeImagePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val toolbarColor = toolbarStyle.color ?: Color.Black.copy(alpha = 0.35f)
    val toolbarIconColor = toolbarStyle.iconColor ?: Color.White.copy(alpha = 0.90f)
    val toolbarBorderRadius = toolbarStyle.borderRadius ?: 24.dp
    val toolbarShape = RoundedCornerShape(toolbarBorderRadius)
    val toolbarShadowElevation = toolbarStyle.shadowElevation ?: 0.dp
    val toolbarShadowColor = toolbarStyle.shadowColor ?: Color.Black.copy(alpha = 0.18f)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseIn)),
        exit = fadeOut(tween(NativeImagePreviewTransitionMillis, easing = NativeImagePreviewEaseOut)),
        modifier = modifier,
    ) {
        Row(
            modifier = nativeImagePopupPartModifier(
                remember { NativeImagePartScope(NativeImagePart.Toolbar) },
                loaded,
                failed,
                visible,
                style,
                dispatcher,
                hoveredParts,
                hasCustomization,
            )
                .height(48.dp)
                .shadow(
                    elevation = toolbarShadowElevation,
                    shape = toolbarShape,
                    ambientColor = toolbarShadowColor,
                    spotColor = toolbarShadowColor,
                )
                .clip(toolbarShape)
                .background(toolbarColor)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            val scope = NativeImageToolbarScope(
                renderAction = { action ->
                    NativeImageToolbarButton(
                        action = action,
                        showTooltip = showToolbarTooltip,
                        iconColor = toolbarIconColor,
                        onClick = {
                            if (hasCustomization) {
                                dispatcher.performClick(
                                    NativeImagePartScope(NativeImagePart.Action, action),
                                ) { onAction(action) }
                            } else onAction(action)
                        },
                        loaded = loaded,
                        failed = failed,
                        visible = visible,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    )
                },
            )
            if (renderToolbar != null) {
                scope.renderToolbar()
            } else {
                if (showGroupActions) {
                    scope.renderAction(NativeImageToolbarAction.Prev)
                    scope.renderAction(NativeImageToolbarAction.Next)
                }
                scope.renderAction(NativeImageToolbarAction.RotateCounterclockwise)
                scope.renderAction(NativeImageToolbarAction.RotateClockwise)
                scope.renderAction(NativeImageToolbarAction.ResizeToOriginalSize)
                scope.renderAction(NativeImageToolbarAction.ZoomOut)
                scope.renderAction(NativeImageToolbarAction.ZoomIn)
                scope.renderAction(NativeImageToolbarAction.Download)
                scope.renderAction(NativeImageToolbarAction.Close)
            }
        }
    }
}

@Composable
private fun NativeImageToolbarButton(
    action: NativeImageToolbarAction,
    showTooltip: Boolean,
    iconColor: Color,
    onClick: () -> Unit,
    loaded: Boolean,
    failed: Boolean,
    visible: Boolean,
    style: NativeImageStyle,
    dispatcher: NativePartInteractionDispatcher<NativeImagePartScope>,
    hoveredParts: MutableMap<NativeImagePartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val actionScope = remember(action) { NativeImagePartScope(NativeImagePart.Action, action) }
    val button: @Composable () -> Unit = {
        Box(
            modifier = nativeImagePopupPartModifier(
                actionScope, loaded, failed, visible, style, dispatcher, hoveredParts, hasCustomization,
            )
                .padding(horizontal = 8.dp)
                .requiredSize(28.dp)
                .pointerHoverIcon(nativeClickablePointerIcon(true))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            NativeImageToolbarIcon(action = action, color = iconColor)
        }
    }
    if (showTooltip) {
        NativeTooltip(tooltip = NativeThemeDefaults.locale.t(action.tooltipKey(), fallback = action.fallbackTooltip())) {
            button()
        }
    } else {
        button()
    }
}

@Composable
private fun NativeImageToolbarIcon(action: NativeImageToolbarAction, color: Color) {
    Icon(
        painter = painterResource(action.iconResource()),
        contentDescription = null,
        tint = color,
        modifier = Modifier.fillMaxSize(),
    )
}

private fun NativeImageToolbarAction.iconResource(): DrawableResource {
    return when (this) {
        NativeImageToolbarAction.Prev -> Res.drawable.image_toolbar_prev
        NativeImageToolbarAction.Next -> Res.drawable.image_toolbar_next
        NativeImageToolbarAction.RotateCounterclockwise -> Res.drawable.image_toolbar_rotate_counterclockwise
        NativeImageToolbarAction.RotateClockwise -> Res.drawable.image_toolbar_rotate_clockwise
        NativeImageToolbarAction.ResizeToOriginalSize -> Res.drawable.image_toolbar_resize_small
        NativeImageToolbarAction.ZoomOut -> Res.drawable.image_toolbar_zoom_out
        NativeImageToolbarAction.ZoomIn -> Res.drawable.image_toolbar_zoom_in
        NativeImageToolbarAction.Download -> Res.drawable.image_toolbar_download
        NativeImageToolbarAction.Close -> Res.drawable.image_toolbar_close
    }
}

private fun NativeImageToolbarAction.tooltipKey(): String {
    return when (this) {
        NativeImageToolbarAction.Prev -> "image.tipPrevious"
        NativeImageToolbarAction.Next -> "image.tipNext"
        NativeImageToolbarAction.RotateCounterclockwise -> "image.tipCounterclockwise"
        NativeImageToolbarAction.RotateClockwise -> "image.tipClockwise"
        NativeImageToolbarAction.ResizeToOriginalSize -> "image.tipOriginalSize"
        NativeImageToolbarAction.ZoomOut -> "image.tipZoomOut"
        NativeImageToolbarAction.ZoomIn -> "image.tipZoomIn"
        NativeImageToolbarAction.Download -> "image.tipDownload"
        NativeImageToolbarAction.Close -> "image.tipClose"
    }
}

private fun NativeImageToolbarAction.fallbackTooltip(): String {
    return when (this) {
        NativeImageToolbarAction.Prev -> "上一张（←）"
        NativeImageToolbarAction.Next -> "下一张（→）"
        NativeImageToolbarAction.RotateCounterclockwise -> "向左旋转"
        NativeImageToolbarAction.RotateClockwise -> "向右旋转"
        NativeImageToolbarAction.ResizeToOriginalSize -> "缩放到原始尺寸"
        NativeImageToolbarAction.ZoomOut -> "缩小"
        NativeImageToolbarAction.ZoomIn -> "放大"
        NativeImageToolbarAction.Download -> "下载"
        NativeImageToolbarAction.Close -> "关闭"
    }
}

@Composable
private fun NativeImagePreviewError() {
    Box(
        modifier = Modifier
            .widthIn(min = 180.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.30f))
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeImageErrorIcon(color = Color.White.copy(alpha = 0.80f), size = 24.dp)
            Text(
                text = NativeThemeDefaults.locale.t("image.loadError", fallback = "图片加载失败"),
                color = Color.White.copy(alpha = 0.90f),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private object NativeImageWindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}
