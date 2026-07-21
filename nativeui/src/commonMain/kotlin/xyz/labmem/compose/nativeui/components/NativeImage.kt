@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import androidx.compose.ui.geometry.Rect as ComposeRect

private var NativeImageIdCounter = 0L

private fun nativeImageNextId(): Long {
    NativeImageIdCounter += 1
    return NativeImageIdCounter
}

/**
 * @author ltty
 */
enum class NativeImageObjectFit {
    Fill,
    Contain,
    Cover,
    None,
    ScaleDown,
}

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Stable
class NativeImageController {
    internal var showPreviewAction: (() -> Unit)? = null

    fun click() = showPreview()

    fun showPreview() = showPreviewAction?.invoke()
}

@Composable
fun rememberNativeImageController(): NativeImageController = remember { NativeImageController() }

/**
 * @author ltty
 */
data class NativeImageToolbarScope(
    val renderAction: @Composable (NativeImageToolbarAction) -> Unit,
)

/**
 * @author ltty
 */
data class NativeImageToolbarStyle(
    val color: Color? = null,
    val iconColor: Color? = null,
    val borderRadius: Dp? = null,
    val shadowElevation: Dp? = null,
    val shadowColor: Color? = null,
)

/**
 * @author ltty
 */
data class NativeImageLoadResult(
    val bitmap: ImageBitmap?,
    val failed: Boolean = false,
    val sourceFailed: Boolean = false,
    val cause: Throwable? = null,
)

/** State returned by [rememberNativeImagePainter]. */
@Immutable
sealed interface NativePainterLoadResult {
    /** The primary source, or its fallback, is still loading. */
    data object Loading : NativePainterLoadResult

    /** A source was decoded and is ready to draw. */
    @Immutable
    data class Success(val painter: Painter) : NativePainterLoadResult

    /** Neither the primary source nor its fallback could be decoded. */
    @Immutable
    data class Error(val cause: Throwable? = null) : NativePainterLoadResult
}

private data class NativeImageGroupEntry(
    val id: String,
    val src: String,
)

private data class NativeImageGroupContext(
    val register: (String, String) -> (() -> Unit),
    val open: (String) -> Unit,
)

private val LocalNativeImageGroupContext = staticCompositionLocalOf<NativeImageGroupContext?> { null }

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
    style: NativeImageStyle = NativeImageStyle(),
    interactions: NativeImageInteractions = NativeImageInteractions(),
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
        style = style,
        interactions = interactions,
        ownsInspection = true,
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
        ownsInspection = false,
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
    style: NativeImageStyle = NativeImageStyle(),
    interactions: NativeImageInteractions = NativeImageInteractions(),
    ownsInspection: Boolean = true,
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
    val lazyScrollSignal = LocalNativeLazyScrollSignal.current.value
    val imageId = remember { "native-image-${nativeImageNextId()}" }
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
    val rootScope = remember { NativeImagePartScope(NativeImagePart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeImagePartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeImageStyle() || interactions != NativeImageInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { scope -> scope.part != NativeImagePart.Root || clickable }
    }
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
                    groupContext.open(imageId)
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

    val rootState = nativeImagePartState(
        rootScope, objectFit, result.bitmap != null, result.failed, clickable, showPreview,
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )
    val imageBody: @Composable (Modifier) -> Unit = { rootModifier ->
    Box(
        modifier = rootModifier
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
                    val open = {
                        if (usesGroupPreview) groupContext.open(imageId) else showPreview = true
                    }
                    if (hasCustomization) dispatcher.performClick(rootScope, open) else open()
                },
            )
            .then(
                if (hasCustomization) Modifier
                    .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                    .nativeFixedInteractionTarget(
                        part = rootScope,
                        dispatcher = dispatcher,
                        hovered = hoveredParts[rootScope] == true,
                        onHoverChange = { hoveredParts[rootScope] = it },
                    )
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release) {
                        dispatcher.performPointerClickUnless(emptySet())
                    }
                else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            result.bitmap != null -> {
                val scope = remember { NativeImagePartScope(NativeImagePart.Image) }
                Box(
                    modifier = nativeImagePartModifier(
                        scope, objectFit, true, false, clickable, showPreview,
                        style, dispatcher, hoveredParts, hasCustomization, ownsInspection,
                    ).fillMaxSize(),
                ) {
                    Image(
                        bitmap = result.bitmap,
                        contentDescription = alt,
                        contentScale = objectFit.toContentScale(),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            result.failed -> {
                val scope = remember { NativeImagePartScope(NativeImagePart.Error) }
                Box(
                    modifier = nativeImagePartModifier(
                        scope, objectFit, false, true, false, showPreview,
                        style, dispatcher, hoveredParts, hasCustomization, ownsInspection,
                    ).fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (error != null) error() else NativeImageErrorPlaceholder()
                }
            }
            placeholder != null -> {
                val scope = remember { NativeImagePartScope(NativeImagePart.Placeholder) }
                Box(
                    modifier = nativeImagePartModifier(
                        scope, objectFit, false, false, false, showPreview,
                        style, dispatcher, hoveredParts, hasCustomization, ownsInspection,
                    ).fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { placeholder() }
            }
        }
    }
    }
    if (ownsInspection) {
        NativeComponentInspection(
            component = "NativeImage",
            modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
            state = rootState.state,
            properties = nativeInspectionProperties(
                "objectFit" to nativeInspectionChoice(objectFit),
                "loaded" to nativeInspectionBoolean(result.bitmap != null),
                "failed" to nativeInspectionBoolean(result.failed),
                "previewable" to nativeInspectionBoolean(clickable),
            ),
            content = imageBody,
        )
    } else {
        imageBody(modifier.then(style.root?.resolve(rootState) ?: Modifier))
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
                style = style,
                interactions = interactions,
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
            style = NativeImageStyle(),
            interactions = NativeImageInteractions(),
        )
    }
}

@Composable
expect fun NativeImagePreview(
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
    style: NativeImageStyle = NativeImageStyle(),
    interactions: NativeImageInteractions = NativeImageInteractions(),
)

@Composable
expect fun NativeImagePreview(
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
    style: NativeImageStyle = NativeImageStyle(),
    interactions: NativeImageInteractions = NativeImageInteractions(),
)

@Composable
private fun nativeImagePartModifier(
    scope: NativeImagePartScope,
    objectFit: NativeImageObjectFit,
    loaded: Boolean,
    failed: Boolean,
    previewable: Boolean,
    previewVisible: Boolean,
    style: NativeImageStyle,
    dispatcher: NativePartInteractionDispatcher<NativeImagePartScope>,
    hoveredParts: MutableMap<NativeImagePartScope, Boolean>,
    hasCustomization: Boolean,
    ownsInspection: Boolean,
): Modifier {
    val state = nativeImagePartState(
        scope, objectFit, loaded, failed, previewable, previewVisible,
        hovered = hoveredParts[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    val modifier = style.resolve(scope.part)?.resolve(state) ?: Modifier
    if (!ownsInspection) return modifier
    return modifier.nativeFixedPart(
        component = "NativeImage",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[scope] == true,
        onHoverChange = { hoveredParts[scope] = it },
        enabled = hasCustomization,
        properties = nativeInspectionProperties(
            "objectFit" to nativeInspectionChoice(objectFit),
            "loaded" to nativeInspectionBoolean(loaded),
            "failed" to nativeInspectionBoolean(failed),
            "previewable" to nativeInspectionBoolean(previewable),
        ),
    )
}

private fun nativeImageBoundsIntersect(bounds: ComposeRect, viewport: ComposeRect): Boolean {
    if (bounds.width <= 0f || bounds.height <= 0f || viewport.width <= 0f || viewport.height <= 0f) return false
    return bounds.right > viewport.left &&
        bounds.left < viewport.right &&
        bounds.bottom > viewport.top &&
        bounds.top < viewport.bottom
}

@Composable
internal fun rememberNativeImage(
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
            result = NativeImageLoadResult(
                bitmap = null,
                failed = true,
                cause = IllegalArgumentException("Image source is blank"),
            )
            latestOnError.value?.invoke()
            return@LaunchedEffect
        }
        val primaryResult = nativeImageLoadBitmapResult(src, rasterSize)
        val bitmap = primaryResult.getOrNull()
        if (bitmap != null) {
            result = NativeImageLoadResult(bitmap = bitmap)
            latestOnLoad.value?.invoke()
            return@LaunchedEffect
        }
        val fallbackResult = fallbackSrc?.let { nativeImageLoadBitmapResult(it, rasterSize) }
        val fallbackBitmap = fallbackResult?.getOrNull()
        if (fallbackBitmap != null) {
            result = NativeImageLoadResult(
                bitmap = fallbackBitmap,
                sourceFailed = true,
                cause = primaryResult.exceptionOrNull(),
            )
            latestOnError.value?.invoke()
            latestOnLoad.value?.invoke()
            return@LaunchedEffect
        }
        result = NativeImageLoadResult(
            bitmap = null,
            failed = true,
            cause = fallbackResult?.exceptionOrNull() ?: primaryResult.exceptionOrNull(),
        )
        latestOnError.value?.invoke()
    }
    return result
}

/**
 * Loads an image as a [Painter] using the same bounded cache, SVG rasterizer,
 * fallback order, and platform backends as [NativeImage].
 */
@Composable
fun rememberNativeImagePainter(
    src: String?,
    fallbackSrc: String? = null,
    rasterSize: IntSize? = null,
): NativePainterLoadResult {
    val result = rememberNativeImage(
        src = src,
        fallbackSrc = fallbackSrc,
        onLoad = null,
        onError = null,
        rasterSize = rasterSize,
    )
    val bitmap = result.bitmap
    return when {
        bitmap != null -> NativePainterLoadResult.Success(remember(bitmap) { BitmapPainter(bitmap) })
        result.failed -> NativePainterLoadResult.Error(result.cause)
        else -> NativePainterLoadResult.Loading
    }
}

internal data class NativeImageCacheKey(
    val src: String,
    val rasterWidth: Int?,
    val rasterHeight: Int?,
)

@OptIn(ExperimentalAtomicApi::class)
internal class NativeCostLruCache<K : Any, V : Any>(
    private val maxEntries: Int,
    private val maxCost: Long,
    private val costOf: (V) -> Long,
) {
    private data class Entry<V>(val value: V, val cost: Long)
    private data class State<K, V>(
        val entries: Map<K, Entry<V>> = emptyMap(),
        val order: List<K> = emptyList(),
        val totalCost: Long = 0L,
    )

    private val state = AtomicReference(State<K, V>())

    init {
        require(maxEntries > 0)
        require(maxCost > 0L)
    }

    fun get(key: K): V? {
        while (true) {
            val current = state.load()
            val entry = current.entries[key] ?: return null
            if (current.order.lastOrNull() == key) return entry.value
            val nextOrder = ArrayDeque(current.order)
            nextOrder.remove(key)
            nextOrder.addLast(key)
            if (state.compareAndSet(current, current.copy(order = nextOrder.toList()))) {
                return entry.value
            }
        }
    }

    fun put(key: K, value: V) {
        val cost = costOf(value).coerceAtLeast(0L)
        while (true) {
            val current = state.load()
            val nextEntries = current.entries.toMutableMap()
            val nextOrder = ArrayDeque(current.order)
            var nextCost = current.totalCost
            nextEntries.remove(key)?.let { removed -> nextCost -= removed.cost }
            nextOrder.remove(key)
            if (cost <= maxCost) {
                nextEntries[key] = Entry(value, cost)
                nextOrder.addLast(key)
                nextCost += cost
            }
            while (nextOrder.size > maxEntries || nextCost > maxCost) {
                val removedKey = nextOrder.removeFirst()
                nextEntries.remove(removedKey)?.let { removed -> nextCost -= removed.cost }
            }
            val next = State(
                entries = nextEntries.toMap(),
                order = nextOrder.toList(),
                totalCost = nextCost,
            )
            if (state.compareAndSet(current, next)) return
        }
    }

    fun clear() {
        state.store(State())
    }

    internal val totalCost: Long
        get() = state.load().totalCost

    internal val size: Int
        get() = state.load().entries.size
}

private object NativeImageBitmapCache {
    private const val MaxEntries = 96
    private const val MaxBytes = 64L * 1024L * 1024L
    private val bitmaps = NativeCostLruCache<NativeImageCacheKey, ImageBitmap>(
        maxEntries = MaxEntries,
        maxCost = MaxBytes,
        costOf = { bitmap -> bitmap.width.toLong() * bitmap.height.toLong() * 4L },
    )

    fun get(key: NativeImageCacheKey): ImageBitmap? = bitmaps.get(key)

    fun put(key: NativeImageCacheKey, bitmap: ImageBitmap) = bitmaps.put(key, bitmap)

    fun clear() = bitmaps.clear()
}

/** Clears decoded bitmaps retained by the process-wide NativeImage memory cache. */
fun clearNativeImageMemoryCache() {
    NativeImageBitmapCache.clear()
}

internal suspend fun nativeImageLoadBitmapResult(
    src: String,
    rasterSize: IntSize? = null,
): Result<ImageBitmap> {
    val normalizedSize = nativeImageNormalizedRasterSize(rasterSize)
    val key = NativeImageCacheKey(src, normalizedSize?.width, normalizedSize?.height)
    NativeImageBitmapCache.get(key)?.let { return Result.success(it) }
    return try {
        val bitmap = nativeImageDecodeBitmap(src, normalizedSize).getOrElse { failure ->
            if (failure is CancellationException) throw failure
            return Result.failure(failure)
        }
        NativeImageBitmapCache.put(key, bitmap)
        Result.success(bitmap)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (failure: Throwable) {
        Result.failure(failure)
    }
}

internal suspend fun nativeImageLoadBitmap(src: String, rasterSize: IntSize? = null): ImageBitmap? =
    nativeImageLoadBitmapResult(src, rasterSize).getOrNull()

internal fun nativeImageNormalizedRasterSize(rasterSize: IntSize?): IntSize? =
    rasterSize
        ?.takeIf { it.width > 0 && it.height > 0 }
        ?.let { IntSize(it.width.coerceAtMost(4096), it.height.coerceAtMost(4096)) }

internal expect suspend fun nativeImageDecodeBitmap(
    src: String,
    rasterSize: IntSize? = null,
): Result<ImageBitmap>

internal expect suspend fun nativeImageDownload(src: String): Boolean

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
private fun NativeImageErrorPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NativeImageErrorIcon(color = NativeThemeDefaults.palette.textDisabled)
    }
}

@Composable
internal fun NativeImageErrorIcon(color: Color, size: Dp = 40.dp) {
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
