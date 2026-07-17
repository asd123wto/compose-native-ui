package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.min

private val NativeImagePreviewBasicEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeImagePreviewBasicEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeImagePreviewBasicEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private const val NativeImagePreviewBasicTransitionMillis = 220

@Composable
internal fun NativeImagePreviewBasic(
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

    NativeImagePreviewBasicOverlay(
        srcList = srcList,
        current = normalizedCurrent,
        show = mergedShow,
        modifier = modifier,
        showToolbar = showToolbar,
        showToolbarTooltip = showToolbarTooltip,
        previewModifier = previewModifier,
        toolbarStyle = toolbarStyle,
        onClose = ::close,
        onUpdateCurrent = { next -> onUpdateCurrent?.invoke(next) },
        onPreviewPrev = onPreviewPrev,
        onPreviewNext = onPreviewNext,
        renderToolbar = renderToolbar,
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeImagePreviewBasicOverlay(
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
    val containerWidth = with(density) { containerSize.width.coerceAtLeast(1).toDp() }
    val containerHeight = with(density) { containerSize.height.coerceAtLeast(1).toDp() }
    var displayedCurrent by remember(srcList) { mutableIntStateOf(current) }
    LaunchedEffect(current, srcList) {
        displayedCurrent = current.coerceIn(0, (srcList.size - 1).coerceAtLeast(0))
    }
    val displayedSrc = srcList.getOrNull(displayedCurrent)
    val result = rememberNativeImage(src = displayedSrc, fallbackSrc = null, onLoad = null, onError = null)
    val scope = rememberCoroutineScope()
    var scale by remember(displayedSrc) { mutableFloatStateOf(1f) }
    var rotate by remember(displayedSrc) { mutableFloatStateOf(0f) }

    fun fittedOriginalScale(): Float {
        val bitmap = result.bitmap ?: return 1f
        val bleeding = with(density) { 32.dp.toPx() }
        val maxWidth = (containerSize.width.toFloat() - bleeding).coerceAtLeast(1f)
        val maxHeight = (containerSize.height.toFloat() - bleeding).coerceAtLeast(1f)
        val fitScale = min(1f, min(maxWidth / bitmap.width.toFloat(), maxHeight / bitmap.height.toFloat()))
        return if (fitScale > 0f) 1f / fitScale else 1f
    }

    fun updateCurrent(next: Int) {
        if (srcList.isEmpty()) return
        val normalized = ((next % srcList.size) + srcList.size) % srcList.size
        scale = 1f
        rotate = 0f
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
            NativeImageToolbarAction.ResizeToOriginalSize -> scale = fittedOriginalScale()
            NativeImageToolbarAction.ZoomOut -> scale = (scale / 1.5f).coerceAtLeast(0.5f)
            NativeImageToolbarAction.ZoomIn -> scale = (scale * 1.5f).coerceAtMost(maxOf(3f, fittedOriginalScale() * 2f))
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
        popupPositionProvider = NativeImagePreviewBasicWindowOriginPositionProvider,
        focusable = true,
        dismissOnBackPress = true,
        dismissOnClickOutside = false,
        clippingEnabled = false,
        exitDurationMillis = NativeImagePreviewBasicTransitionMillis,
        onDismissRequest = onClose,
    ) { targetVisible ->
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
                .then(modifier),
        ) {
            AnimatedVisibility(
                visible = targetVisible,
                enter = fadeIn(tween(NativeImagePreviewBasicTransitionMillis, easing = NativeImagePreviewBasicEaseIn)),
                exit = fadeOut(tween(NativeImagePreviewBasicTransitionMillis, easing = NativeImagePreviewBasicEaseOut)),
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
                enter = fadeIn(tween(NativeImagePreviewBasicTransitionMillis, easing = NativeImagePreviewBasicEaseIn)) +
                    scaleIn(
                        animationSpec = tween(
                            NativeImagePreviewBasicTransitionMillis,
                            easing = NativeImagePreviewBasicEaseInOut,
                        ),
                        initialScale = 0.90f,
                        transformOrigin = TransformOrigin.Center,
                    ),
                exit = fadeOut(tween(NativeImagePreviewBasicTransitionMillis, easing = NativeImagePreviewBasicEaseOut)) +
                    scaleOut(
                        animationSpec = tween(
                            NativeImagePreviewBasicTransitionMillis,
                            easing = NativeImagePreviewBasicEaseInOut,
                        ),
                        targetScale = 0.90f,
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
                        Box(
                            modifier = Modifier
                                .requiredSize(previewWidth, previewHeight)
                                .then(previewModifier)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    rotationZ = rotate
                                },
                        ) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    } else if (result.failed) {
                        NativeImagePreviewBasicError()
                    }
                }
            }

            if (showToolbar) {
                NativeImagePreviewBasicToolbar(
                    visible = targetVisible,
                    showGroupActions = srcList.size > 1,
                    showToolbarTooltip = showToolbarTooltip,
                    toolbarStyle = toolbarStyle,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp),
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
private fun NativeImagePreviewBasicToolbar(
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
        enter = fadeIn(tween(NativeImagePreviewBasicTransitionMillis, easing = NativeImagePreviewBasicEaseIn)),
        exit = fadeOut(tween(NativeImagePreviewBasicTransitionMillis, easing = NativeImagePreviewBasicEaseOut)),
        modifier = modifier,
    ) {
        Row(
            modifier = nativeImagePopupPartModifier(
                scope = remember { NativeImagePartScope(NativeImagePart.Toolbar) },
                loaded = loaded,
                failed = failed,
                previewVisible = visible,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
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
                    NativeImagePreviewBasicToolbarButton(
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
private fun NativeImagePreviewBasicToolbarButton(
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
    val button = @Composable {
        Box(
            modifier = nativeImagePopupPartModifier(
                actionScope, loaded, failed, visible, style, dispatcher, hoveredParts, hasCustomization,
            )
                .size(34.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                )
                .padding(7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = rememberNativeResourcePainter(action.basicIconResourcePath()) ?: return@Box,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    if (showTooltip) {
        NativeTooltip(tooltip = NativeThemeDefaults.locale.t(action.basicTooltipKey(), fallback = action.basicFallbackTooltip())) {
            button()
        }
    } else {
        button()
    }
}

@Composable
private fun NativeImagePreviewBasicError() {
    Box(
        modifier = Modifier
            .widthIn(min = 180.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.30f))
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = NativeThemeDefaults.locale.t("image.error", fallback = "图片加载失败"),
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
    }
}

private object NativeImagePreviewBasicWindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

private fun NativeImageToolbarAction.basicIconResourcePath(): String {
    return when (this) {
        NativeImageToolbarAction.Prev -> "drawable/image_toolbar_prev.svg"
        NativeImageToolbarAction.Next -> "drawable/image_toolbar_next.svg"
        NativeImageToolbarAction.RotateCounterclockwise -> "drawable/image_toolbar_rotate_counterclockwise.svg"
        NativeImageToolbarAction.RotateClockwise -> "drawable/image_toolbar_rotate_clockwise.svg"
        NativeImageToolbarAction.ResizeToOriginalSize -> "drawable/image_toolbar_resize_small.svg"
        NativeImageToolbarAction.ZoomOut -> "drawable/image_toolbar_zoom_out.svg"
        NativeImageToolbarAction.ZoomIn -> "drawable/image_toolbar_zoom_in.svg"
        NativeImageToolbarAction.Download -> "drawable/image_toolbar_download.svg"
        NativeImageToolbarAction.Close -> "drawable/image_toolbar_close.svg"
    }
}

private fun NativeImageToolbarAction.basicTooltipKey(): String {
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

private fun NativeImageToolbarAction.basicFallbackTooltip(): String {
    return when (this) {
        NativeImageToolbarAction.Prev -> "上一张"
        NativeImageToolbarAction.Next -> "下一张"
        NativeImageToolbarAction.RotateCounterclockwise -> "向左旋转"
        NativeImageToolbarAction.RotateClockwise -> "向右旋转"
        NativeImageToolbarAction.ResizeToOriginalSize -> "缩放到原始尺寸"
        NativeImageToolbarAction.ZoomOut -> "缩小"
        NativeImageToolbarAction.ZoomIn -> "放大"
        NativeImageToolbarAction.Download -> "下载"
        NativeImageToolbarAction.Close -> "关闭"
    }
}
