@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.Rect as SkiaRect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.image_toolbar_close
import try_compose_desktop.generated.resources.image_toolbar_download
import try_compose_desktop.generated.resources.image_toolbar_next
import try_compose_desktop.generated.resources.image_toolbar_prev
import try_compose_desktop.generated.resources.image_toolbar_resize_small
import try_compose_desktop.generated.resources.image_toolbar_rotate_clockwise
import try_compose_desktop.generated.resources.image_toolbar_rotate_counterclockwise
import try_compose_desktop.generated.resources.image_toolbar_zoom_in
import try_compose_desktop.generated.resources.image_toolbar_zoom_out
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.awt.Cursor
import java.awt.FileDialog
import java.awt.Frame
import java.io.ByteArrayInputStream
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.atomic.AtomicLong
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.min
import kotlin.math.roundToInt

private val NativeImageEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeImageEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeImageEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private const val NativeImageTransitionMillis = 300
private val NativeImageIdCounter = AtomicLong()

enum class NativeImageObjectFit {
    Fill,
    Contain,
    Cover,
    None,
    ScaleDown,
}

enum class NativeImageToolbarAction {
    Prev,
    Next,
    RotateCounterclockwise,
    RotateClockwise,
    ResizeToOriginalSize,
    ZoomOut,
    ZoomIn,
    Download,
    Close,
}

@Stable
class NativeImageController {
    internal var showPreviewAction: (() -> Unit)? = null

    fun click() = showPreview()

    fun showPreview() = showPreviewAction?.invoke()
}

@Composable
fun rememberNativeImageController(): NativeImageController = remember { NativeImageController() }

data class NativeImageToolbarScope(
    val renderAction: @Composable (NativeImageToolbarAction) -> Unit,
)

data class NativeImageToolbarStyle(
    val color: Color? = null,
    val iconColor: Color? = null,
    val borderRadius: Dp? = null,
    val shadowElevation: Dp? = null,
    val shadowColor: Color? = null,
)

data class NativeImageLoadResult(
    val bitmap: ImageBitmap?,
    val failed: Boolean = false,
    val sourceFailed: Boolean = false,
)

private data class NativeImageGroupEntry(
    val id: String,
    val src: String,
)

private data class NativeImageGroupContext(
    val register: (String, String) -> (() -> Unit),
    val open: (String) -> Unit,
)

private val LocalNativeImageGroupContext = staticCompositionLocalOf<NativeImageGroupContext?> { null }

internal val LocalNativeLazyViewportBounds = staticCompositionLocalOf<ComposeRect?> { null }
internal val LocalNativeLazyScrollSignal = staticCompositionLocalOf { 0 }

@Composable
fun NativeImage(
    src: String?,
    modifier: Modifier = Modifier,
    alt: String? = null,
    width: Dp? = null,
    height: Dp? = null,
    previewSrc: String? = null,
    fallbackSrc: String? = null,
    objectFit: NativeImageObjectFit = NativeImageObjectFit.Fill,
    previewDisabled: Boolean = false,
    lazy: Boolean = false,
    previewModifier: Modifier = Modifier,
    showToolbar: Boolean = true,
    showToolbarTooltip: Boolean = false,
    toolbarStyle: NativeImageToolbarStyle = NativeImageToolbarStyle(),
    controller: NativeImageController? = null,
    onLoad: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    error: (@Composable () -> Unit)? = null,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)? = null,
) {
    NativeImageImpl(
        src = src,
        modifier = modifier,
        alt = alt,
        width = width,
        height = height,
        previewSrc = previewSrc,
        fallbackSrc = fallbackSrc,
        objectFit = objectFit,
        previewDisabled = previewDisabled,
        lazy = lazy,
        previewModifier = previewModifier,
        showToolbar = showToolbar,
        showToolbarTooltip = showToolbarTooltip,
        toolbarStyle = toolbarStyle,
        rasterSize = null,
        controller = controller,
        onLoad = onLoad,
        onError = onError,
        placeholder = placeholder,
        error = error,
        renderToolbar = renderToolbar,
    )
}

@Composable
internal fun NativeImageRasterized(
    src: String?,
    modifier: Modifier = Modifier,
    fallbackSrc: String? = null,
    objectFit: NativeImageObjectFit = NativeImageObjectFit.Fill,
    lazy: Boolean = false,
    previewDisabled: Boolean = false,
    rasterSize: IntSize? = null,
    onLoad: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    error: (@Composable () -> Unit)? = null,
) {
    NativeImageImpl(
        src = src,
        modifier = modifier,
        fallbackSrc = fallbackSrc,
        objectFit = objectFit,
        previewDisabled = previewDisabled,
        lazy = lazy,
        rasterSize = rasterSize,
        onLoad = onLoad,
        onError = onError,
        placeholder = placeholder,
        error = error,
    )
}

@Composable
private fun NativeImageImpl(
    src: String?,
    modifier: Modifier = Modifier,
    alt: String? = null,
    width: Dp? = null,
    height: Dp? = null,
    previewSrc: String? = null,
    fallbackSrc: String? = null,
    objectFit: NativeImageObjectFit = NativeImageObjectFit.Fill,
    previewDisabled: Boolean = false,
    lazy: Boolean = false,
    previewModifier: Modifier = Modifier,
    showToolbar: Boolean = true,
    showToolbarTooltip: Boolean = false,
    toolbarStyle: NativeImageToolbarStyle = NativeImageToolbarStyle(),
    rasterSize: IntSize? = null,
    controller: NativeImageController? = null,
    onLoad: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    error: (@Composable () -> Unit)? = null,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)? = null,
) {
    val groupContext = LocalNativeImageGroupContext.current
    val windowSize = LocalWindowInfo.current.containerSize
    val windowBounds = remember(windowSize) {
        ComposeRect(
            left = 0f,
            top = 0f,
            right = windowSize.width.toFloat(),
            bottom = windowSize.height.toFloat(),
        )
    }
    val lazyViewportBounds = LocalNativeLazyViewportBounds.current ?: windowBounds
    val lazyScrollSignal = LocalNativeLazyScrollSignal.current
    val imageId = remember { "native-image-${NativeImageIdCounter.incrementAndGet()}" }
    var showPreview by remember { mutableStateOf(false) }
    var lazyReady by remember(src, lazy) { mutableStateOf(!lazy) }
    var lazyBounds by remember(src, lazy) { mutableStateOf<ComposeRect?>(null) }
    var lazyCoordinates by remember(src, lazy) { mutableStateOf<LayoutCoordinates?>(null) }
    val previewSource = previewSrc ?: src
    val result = rememberNativeImage(
        src = src,
        fallbackSrc = if (error == null) fallbackSrc else null,
        onLoad = onLoad,
        onError = onError,
        enabled = lazyReady,
        rasterSize = rasterSize,
    )
    val clickable = !previewDisabled && !result.failed && !result.sourceFailed && !previewSource.isNullOrBlank()
    val usesGroupPreview = groupContext != null
    val intrinsicRatio = result.bitmap?.let { bitmap ->
        bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
    }
    val sizeModifier = when {
        width != null && height != null -> Modifier.requiredWidth(width).requiredHeight(height)
        width != null -> Modifier
            .requiredWidth(width)
            .then(if (intrinsicRatio != null) Modifier.requiredHeight(width / intrinsicRatio) else Modifier.requiredHeight(width))
        height != null -> Modifier
            .requiredHeight(height)
            .then(if (intrinsicRatio != null) Modifier.requiredWidth(height * intrinsicRatio) else Modifier.requiredWidth(height))
        else -> Modifier
    }

    DisposableEffect(controller, clickable) {
        controller?.showPreviewAction = if (clickable) {
            {
                if (usesGroupPreview) {
                    groupContext?.open(imageId)
                } else {
                    showPreview = true
                }
            }
        } else {
            null
        }
        onDispose {
            controller?.showPreviewAction = null
        }
    }

    DisposableEffect(groupContext, imageId, previewSource) {
        val unregister = if (groupContext != null && !previewSource.isNullOrBlank()) {
            groupContext.register(imageId, previewSource)
        } else {
            null
        }
        onDispose { unregister?.invoke() }
    }

    LaunchedEffect(lazy, lazyReady, lazyBounds, lazyViewportBounds, lazyScrollSignal) {
        val bounds = lazyCoordinates
            ?.takeIf { it.isAttached }
            ?.boundsInWindow()
            ?.also { lazyBounds = it }
            ?: lazyBounds
        if (lazy && !lazyReady && bounds != null && nativeImageBoundsIntersect(bounds, lazyViewportBounds)) {
            lazyReady = true
        }
    }

    Box(
        modifier = modifier
            .then(sizeModifier)
            .then(
                if (lazy) {
                    Modifier.onGloballyPositioned {
                        lazyCoordinates = it
                        val bounds = it.boundsInWindow()
                        lazyBounds = bounds
                        if (!lazyReady && nativeImageBoundsIntersect(bounds, lazyViewportBounds)) {
                            lazyReady = true
                        }
                    }
                } else {
                    Modifier
                },
            )
            .then(if (clickable) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
            .clickable(
                enabled = clickable,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (usesGroupPreview) {
                        groupContext?.open(imageId)
                    } else {
                        showPreview = true
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            result.bitmap != null -> Image(
                bitmap = result.bitmap,
                contentDescription = alt,
                contentScale = objectFit.toContentScale(),
                modifier = Modifier.fillMaxSize(),
            )
            result.failed && error != null -> error()
            result.failed -> NativeImageErrorPlaceholder()
            placeholder != null -> placeholder()
        }
    }

    if (!usesGroupPreview) {
        Box(modifier = Modifier.requiredSize(0.dp)) {
            NativeImagePreview(
                src = previewSource,
                show = showPreview,
                onUpdateShow = { showPreview = it },
                showToolbar = showToolbar,
                showToolbarTooltip = showToolbarTooltip,
                previewModifier = previewModifier,
                toolbarStyle = toolbarStyle,
                renderToolbar = renderToolbar,
            )
        }
    }
}

@Composable
fun NativeImageGroup(
    srcList: List<String> = emptyList(),
    modifier: Modifier = Modifier,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    current: Int? = null,
    defaultCurrent: Int = 0,
    showToolbar: Boolean = true,
    showToolbarTooltip: Boolean = false,
    toolbarStyle: NativeImageToolbarStyle = NativeImageToolbarStyle(),
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateCurrent: ((Int) -> Unit)? = null,
    onPreviewPrev: (() -> Unit)? = null,
    onPreviewNext: (() -> Unit)? = null,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)? = null,
    content: @Composable ((open: (Int) -> Unit) -> Unit)? = null,
) {
    var innerShow by remember { mutableStateOf(defaultShow) }
    var innerCurrent by remember { mutableIntStateOf(defaultCurrent.coerceAtLeast(0)) }
    val registeredEntries = remember { mutableStateListOf<NativeImageGroupEntry>() }
    val previewEntries = if (srcList.isNotEmpty()) {
        srcList.mapIndexed { index, source -> NativeImageGroupEntry(id = "p$index", src = source) }
    } else {
        registeredEntries.toList()
    }
    val previewSources = previewEntries.map { it.src }
    val mergedShow = show ?: innerShow
    val mergedCurrent = (current ?: innerCurrent).coerceIn(0, (previewSources.size - 1).coerceAtLeast(0))
    val latestOnUpdateShow = rememberUpdatedState(onUpdateShow)
    val latestOnUpdateCurrent = rememberUpdatedState(onUpdateCurrent)
    val showControlled = show != null
    val currentControlled = current != null

    fun updateShow(next: Boolean) {
        if (!showControlled) innerShow = next
        latestOnUpdateShow.value?.invoke(next)
    }

    fun updateCurrent(next: Int) {
        val normalized = next.coerceIn(0, (previewSources.size - 1).coerceAtLeast(0))
        if (!currentControlled) innerCurrent = normalized
        latestOnUpdateCurrent.value?.invoke(normalized)
    }

    // 对齐 Naive UI：不传 srcList 时，组内 NativeImage 会注册自己的 previewSrc；
    // 传入 srcList 时，ImageGroup 作为独立多图预览组件使用。
    val groupContext = remember(srcList, showControlled, currentControlled) {
        NativeImageGroupContext(
            register = { id, source ->
                if (srcList.isEmpty()) {
                    val entry = NativeImageGroupEntry(id = id, src = source)
                    val index = registeredEntries.indexOfFirst { it.id == id }
                    if (index >= 0) {
                        registeredEntries[index] = entry
                    } else {
                        registeredEntries.add(entry)
                    }
                    {
                        registeredEntries.removeAll { it.id == id }
                    }
                } else {
                    {}
                }
            },
            open = { id ->
                val index = registeredEntries.indexOfFirst { it.id == id }
                if (index >= 0) {
                    if (!currentControlled) innerCurrent = index
                    latestOnUpdateCurrent.value?.invoke(index)
                    if (!showControlled) innerShow = true
                    latestOnUpdateShow.value?.invoke(true)
                }
            },
        )
    }

    Box(modifier = modifier) {
        if (srcList.isEmpty()) {
            CompositionLocalProvider(LocalNativeImageGroupContext provides groupContext) {
                content?.invoke { index ->
                    updateCurrent(index)
                    updateShow(true)
                }
            }
        } else {
            content?.invoke { index ->
                updateCurrent(index)
                updateShow(true)
            }
        }
    }

    Box(modifier = Modifier.requiredSize(0.dp)) {
        NativeImagePreview(
            srcList = previewSources,
            current = mergedCurrent,
            show = mergedShow,
            onUpdateShow = ::updateShow,
            onUpdateCurrent = ::updateCurrent,
            onPreviewPrev = onPreviewPrev,
            onPreviewNext = onPreviewNext,
            showToolbar = showToolbar,
            showToolbarTooltip = showToolbarTooltip,
            previewModifier = Modifier,
            toolbarStyle = toolbarStyle,
            renderToolbar = renderToolbar,
        )
    }
}

@Composable
fun NativeImagePreview(
    src: String?,
    modifier: Modifier = Modifier,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    showToolbar: Boolean = true,
    showToolbarTooltip: Boolean = false,
    previewModifier: Modifier = Modifier,
    toolbarStyle: NativeImageToolbarStyle = NativeImageToolbarStyle(),
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)? = null,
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
    )
}

@Composable
fun NativeImagePreview(
    srcList: List<String>,
    current: Int,
    modifier: Modifier = Modifier,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    showToolbar: Boolean = true,
    showToolbarTooltip: Boolean = false,
    previewModifier: Modifier = Modifier,
    toolbarStyle: NativeImageToolbarStyle = NativeImageToolbarStyle(),
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateCurrent: ((Int) -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    onPreviewPrev: (() -> Unit)? = null,
    onPreviewNext: (() -> Unit)? = null,
    renderToolbar: (@Composable NativeImageToolbarScope.() -> Unit)? = null,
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
        durationMillis = if (dragging) 0 else NativeImageTransitionMillis,
        easing = NativeImageEaseInOut,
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
        exitDurationMillis = NativeImageTransitionMillis,
        onDismissRequest = onClose,
    ) { targetVisible ->
        LaunchedEffect(targetVisible) {
            if (targetVisible) {
                runCatching { previewFocusRequester.requestFocus() }
            }
        }
        Box(
            modifier = Modifier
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
                enter = fadeIn(tween(NativeImageTransitionMillis, easing = NativeImageEaseIn)),
                exit = fadeOut(tween(NativeImageTransitionMillis, easing = NativeImageEaseOut)),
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
                enter = fadeIn(tween(NativeImageTransitionMillis, easing = NativeImageEaseIn)) +
                    scaleIn(
                        animationSpec = tween(NativeImageTransitionMillis, easing = NativeImageEaseInOut),
                        initialScale = 0.85f,
                        transformOrigin = TransformOrigin.Center,
                    ),
                exit = fadeOut(tween(NativeImageTransitionMillis, easing = NativeImageEaseOut)) +
                    scaleOut(
                        animationSpec = tween(NativeImageTransitionMillis, easing = NativeImageEaseInOut),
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
                                .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR)))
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
                )
            }
        }
    }
}

private fun nativeImageBoundsIntersect(bounds: ComposeRect, viewport: ComposeRect): Boolean {
    if (bounds.width <= 0f || bounds.height <= 0f || viewport.width <= 0f || viewport.height <= 0f) return false
    return bounds.right > viewport.left &&
        bounds.left < viewport.right &&
        bounds.bottom > viewport.top &&
        bounds.top < viewport.bottom
}

@Composable
private fun rememberNativeImage(
    src: String?,
    fallbackSrc: String?,
    onLoad: (() -> Unit)?,
    onError: (() -> Unit)?,
    enabled: Boolean = true,
    rasterSize: IntSize? = null,
): NativeImageLoadResult {
    var result by remember(src, fallbackSrc, rasterSize) { mutableStateOf(NativeImageLoadResult(bitmap = null, failed = false)) }
    val latestOnLoad = rememberUpdatedState(onLoad)
    val latestOnError = rememberUpdatedState(onError)

    LaunchedEffect(src, fallbackSrc, enabled, rasterSize) {
        if (!enabled) {
            result = NativeImageLoadResult(bitmap = null, failed = false)
            return@LaunchedEffect
        }
        if (src.isNullOrBlank()) {
            result = NativeImageLoadResult(bitmap = null, failed = true)
            latestOnError.value?.invoke()
            return@LaunchedEffect
        }
        val bitmap = withContext(Dispatchers.IO) { nativeImageLoadBitmap(src, rasterSize) }
        if (bitmap != null) {
            result = NativeImageLoadResult(bitmap = bitmap)
            latestOnLoad.value?.invoke()
            return@LaunchedEffect
        }
        val fallbackBitmap = fallbackSrc?.let { withContext(Dispatchers.IO) { nativeImageLoadBitmap(it, rasterSize) } }
        if (fallbackBitmap != null) {
            result = NativeImageLoadResult(bitmap = fallbackBitmap, sourceFailed = true)
            latestOnError.value?.invoke()
            latestOnLoad.value?.invoke()
            return@LaunchedEffect
        }
        result = NativeImageLoadResult(bitmap = null, failed = true)
        latestOnError.value?.invoke()
    }
    return result
}

private fun nativeImageLoadBitmap(src: String, rasterSize: IntSize? = null): ImageBitmap? {
    val bytes = nativeImageReadBytes(src) ?: return null
    if (nativeImageLooksSvg(src, bytes)) {
        return nativeImageRenderSvg(bytes, rasterSize)
    }
    return runCatching {
        SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}

private data class NativeImageSvgSize(
    val width: Int,
    val height: Int,
)

private fun nativeImageLooksSvg(src: String, bytes: ByteArray): Boolean {
    val path = src.substringBefore('?').substringBefore('#').lowercase()
    if (path.endsWith(".svg")) return true
    val header = bytes.decodeToString(endIndex = minOf(bytes.size, 256)).trimStart()
    return header.startsWith("<svg", ignoreCase = true) || header.contains("<svg", ignoreCase = true)
}

private fun nativeImageRenderSvg(bytes: ByteArray, rasterSize: IntSize? = null): ImageBitmap? = runCatching {
    val intrinsicSize = nativeImageReadSvgSize(bytes)
    val svgSize = nativeImageResolveSvgRasterSize(intrinsicSize, rasterSize)
    val surface = Surface.makeRasterN32Premul(svgSize.width, svgSize.height)
    val dom = SVGDOM(Data.makeFromBytes(bytes))
    dom.root?.apply {
        width = SVGLength(svgSize.width.toFloat(), SVGLengthUnit.PX)
        height = SVGLength(svgSize.height.toFloat(), SVGLengthUnit.PX)
        if (viewBox == null) {
            viewBox = SkiaRect.makeXYWH(0f, 0f, svgSize.width.toFloat(), svgSize.height.toFloat())
        }
    }
    dom.render(surface.canvas)
    surface.makeImageSnapshot().toComposeImageBitmap()
}.getOrNull()

private fun nativeImageResolveSvgRasterSize(
    intrinsicSize: NativeImageSvgSize,
    rasterSize: IntSize?,
): NativeImageSvgSize {
    val requestedWidth = rasterSize?.width?.takeIf { it > 0 }
    val requestedHeight = rasterSize?.height?.takeIf { it > 0 }
    if (requestedWidth == null || requestedHeight == null) return intrinsicSize
    return NativeImageSvgSize(
        width = requestedWidth.coerceIn(1, 4096),
        height = requestedHeight.coerceIn(1, 4096),
    )
}

private fun nativeImageReadSvgSize(bytes: ByteArray): NativeImageSvgSize {
    val fallback = NativeImageSvgSize(256, 256)
    return runCatching {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        }
        val root = factory.newDocumentBuilder()
            .parse(ByteArrayInputStream(bytes))
            .documentElement
        val width = nativeImageParseSvgLength(root.getAttribute("width"))
        val height = nativeImageParseSvgLength(root.getAttribute("height"))
        val viewBoxValues = root.getAttribute("viewBox")
            .trim()
            .split(Regex("[,\\s]+"))
            .mapNotNull { it.toFloatOrNull() }
        val viewBoxWidth = viewBoxValues.getOrNull(2)?.takeIf { it > 0f }
        val viewBoxHeight = viewBoxValues.getOrNull(3)?.takeIf { it > 0f }
        val viewBoxRatio = if (viewBoxWidth != null && viewBoxHeight != null) {
            viewBoxWidth / viewBoxHeight
        } else {
            null
        }

        val resolvedWidth = when {
            width != null -> width
            height != null && viewBoxRatio != null -> height * viewBoxRatio
            viewBoxWidth != null -> viewBoxWidth
            else -> fallback.width.toFloat()
        }
        val resolvedHeight = when {
            height != null -> height
            width != null && viewBoxRatio != null -> width / viewBoxRatio
            viewBoxHeight != null -> viewBoxHeight
            else -> fallback.height.toFloat()
        }
        NativeImageSvgSize(
            width = resolvedWidth.roundToInt().coerceIn(1, 4096),
            height = resolvedHeight.roundToInt().coerceIn(1, 4096),
        )
    }.getOrDefault(fallback)
}

private fun nativeImageParseSvgLength(raw: String?): Float? {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty() || value.endsWith("%")) return null
    return Regex("[-+]?\\d*\\.?\\d+")
        .find(value)
        ?.value
        ?.toFloatOrNull()
        ?.takeIf { it > 0f }
}

private fun nativeImageReadBytes(src: String): ByteArray? {
    return runCatching {
        when {
            src.startsWith("http://", ignoreCase = true) ||
                src.startsWith("https://", ignoreCase = true) -> URI(src).toURL().readBytes()
            src.startsWith("file:", ignoreCase = true) -> File(URI(src)).readBytes()
            else -> File(src).takeIf { it.exists() && it.isFile }?.readBytes()
        }
    }.getOrNull()
}

private suspend fun nativeImageDownload(src: String): Boolean = withContext(Dispatchers.IO) {
    val target = nativeImageChooseSaveFile(nativeImageSuggestedName(src)) ?: return@withContext false
    val local = nativeImageFileFromSource(src)
    return@withContext runCatching {
        target.parentFile?.mkdirs()
        if (local != null && local.exists()) {
            Files.copy(local.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } else {
            val bytes = nativeImageReadBytes(src) ?: return@runCatching false
            target.writeBytes(bytes)
        }
        true
    }.getOrDefault(false)
}

private fun nativeImageChooseSaveFile(suggestedFileName: String): File? {
    val dialog = FileDialog(null as Frame?, "Save Image", FileDialog.SAVE).apply {
        file = suggestedFileName
    }
    dialog.isVisible = true
    val result = dialog.file?.let { File(dialog.directory, it) }
    dialog.dispose()
    return result
}

private fun nativeImageSuggestedName(src: String): String {
    val parsed = runCatching { URI(src).path.substringAfterLast('/') }.getOrNull()
    return parsed?.takeIf { it.isNotBlank() } ?: File(src).name.takeIf { it.isNotBlank() } ?: "image"
}

private fun nativeImageFileFromSource(src: String): File? {
    return runCatching {
        when {
            src.startsWith("file:", ignoreCase = true) -> File(URI(src))
            else -> File(src).takeIf { it.exists() && it.isFile }
        }
    }.getOrNull()
}

private fun NativeImageObjectFit.toContentScale(): ContentScale {
    return when (this) {
        NativeImageObjectFit.Fill -> ContentScale.FillBounds
        NativeImageObjectFit.Contain -> ContentScale.Fit
        NativeImageObjectFit.Cover -> ContentScale.Crop
        NativeImageObjectFit.None -> ContentScale.None
        NativeImageObjectFit.ScaleDown -> ContentScale.Inside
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
) {
    val toolbarColor = toolbarStyle.color ?: Color.Black.copy(alpha = 0.35f)
    val toolbarIconColor = toolbarStyle.iconColor ?: Color.White.copy(alpha = 0.90f)
    val toolbarBorderRadius = toolbarStyle.borderRadius ?: 24.dp
    val toolbarShape = RoundedCornerShape(toolbarBorderRadius)
    val toolbarShadowElevation = toolbarStyle.shadowElevation ?: 0.dp
    val toolbarShadowColor = toolbarStyle.shadowColor ?: Color.Black.copy(alpha = 0.18f)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(NativeImageTransitionMillis, easing = NativeImageEaseIn)),
        exit = fadeOut(tween(NativeImageTransitionMillis, easing = NativeImageEaseOut)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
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
                        onClick = { onAction(action) },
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
) {
    val button: @Composable () -> Unit = {
        Box(
            modifier = Modifier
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
private fun NativeImageErrorPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NativeImageErrorIcon(color = NativeThemeDefaults.palette.textDisabled)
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

@Composable
private fun NativeImageErrorIcon(color: Color, size: Dp = 40.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = (size.toPx() / 18f).coerceAtLeast(1.6f)
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(color, Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), CornerRadius(w * 0.06f, w * 0.06f), style = Stroke(width = stroke))
        drawCircle(color, radius = w * 0.055f, center = Offset(w * 0.62f, h * 0.38f), style = Stroke(width = stroke))
        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.70f)
            lineTo(w * 0.42f, h * 0.52f)
            lineTo(w * 0.52f, h * 0.62f)
            lineTo(w * 0.62f, h * 0.50f)
            lineTo(w * 0.78f, h * 0.70f)
        }
        drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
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
