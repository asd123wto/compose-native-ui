package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import org.jetbrains.skia.*
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.awt.Cursor
import kotlin.math.roundToInt
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceAtMost
import kotlin.ranges.coerceIn

private val NativeModalEnterEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeModalLeaveEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeModalDurationMillis = 250
private const val NativeModalMouseOriginTtlMillis = 64L
private const val NativeModalMouseOriginMeasureWaitFrames = 4
private val NativeModalDefaultMaxWidth = 600.dp
private val NativeModalViewportInset = 16.dp
private val NativeModalPopupShadowInset = 56.dp
private val NativeModalShadowLayers = listOf(
    NativeModalShadowLayer(offsetY = 6.dp, blurRadius = 16.dp, spread = (-9).dp, alphaFactor = 0.78f),
    NativeModalShadowLayer(offsetY = 9.dp, blurRadius = 28.dp, spread = 0.dp, alphaFactor = 0.49f),
    NativeModalShadowLayer(offsetY = 12.dp, blurRadius = 30.dp, spread = 10.dp, alphaFactor = 0.29f),
)

/**
 * @author ltty
 */
enum class NativeModalPreset {
    None,
    Card,
    Dialog,
    Confirm,
}

/**
 * @author ltty
 */
enum class NativeModalDisplayDirective {
    If,
    Show,
}

/**
 * @author ltty
 */
enum class NativeModalTransformOrigin {
    Mouse,
    Center,
}

/**
 * @author ltty
 */
enum class NativeModalDragBounds {
    Window,
    None,
}

/**
 * @author ltty
 */
@Immutable
data class NativeModalPosition(
    val left: Dp? = null,
    val top: Dp? = null,
    val right: Dp? = null,
    val bottom: Dp? = null,
)

/**
 * @author ltty
 */
class NativeModalScope internal constructor(
    val draggableModifier: Modifier,
)

private data class NativeModalPointerRecord(
    val positionInWindow: Offset,
    val timestampMillis: Long,
)

/**
 * @author ltty
 */
@Stable
class NativeModalPointerState {
    private var latestRecord by mutableStateOf<NativeModalPointerRecord?>(null)

    internal fun recordPress(positionInWindow: Offset) {
        latestRecord = NativeModalPointerRecord(
            positionInWindow = positionInWindow,
            timestampMillis = System.currentTimeMillis(),
        )
    }

    internal fun recentPressPositionInWindow(): Offset? {
        val record = latestRecord ?: return null
        val age = System.currentTimeMillis() - record.timestampMillis
        return record.positionInWindow.takeIf { age in 0L..NativeModalMouseOriginTtlMillis }
    }
}

@Composable
fun rememberNativeModalPointerState(): NativeModalPointerState = remember { NativeModalPointerState() }

@Composable
fun NativeModalPointerTracker(
    modifier: Modifier = Modifier,
    state: NativeModalPointerState = rememberNativeModalPointerState(),
    content: @Composable BoxScope.() -> Unit,
) {
    var rootPositionInWindow by remember { mutableStateOf(Offset.Zero) }
    CompositionLocalProvider(LocalNativeModalPointerState provides state) {
        Box(
            modifier = modifier
                .onGloballyPositioned { rootPositionInWindow = it.positionInWindow() }
                .pointerInput(state, rootPositionInWindow) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        state.recordPress(rootPositionInWindow + down.position)
                        val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        if (up != null) {
                            state.recordPress(rootPositionInWindow + up.position)
                        }
                    }
                },
            content = content,
        )
    }
}

/**
 * @author ltty
 */
data class NativeModalOptions(
    val id: Long = 0L,
    val preset: NativeModalPreset = NativeModalPreset.Card,
    val title: String? = null,
    val content: String? = null,
    val positiveText: String? = null,
    val negativeText: String? = null,
    val width: Dp = NativeModalDefaultMaxWidth,
    val position: NativeModalPosition? = null,
    val showMask: Boolean = true,
    val maskClosable: Boolean = true,
    val closeOnEsc: Boolean = true,
    val closable: Boolean = true,
    val draggable: Boolean = false,
    val dragBounds: NativeModalDragBounds = NativeModalDragBounds.Window,
    val transformOrigin: NativeModalTransformOrigin = NativeModalTransformOrigin.Mouse,
    val onClose: (() -> Boolean)? = null,
    val onPositiveClick: (() -> Boolean)? = null,
    val onNegativeClick: (() -> Boolean)? = null,
    val onMaskClick: (() -> Unit)? = null,
    val onEsc: (() -> Unit)? = null,
    val onAfterEnter: (() -> Unit)? = null,
    val onBeforeLeave: (() -> Unit)? = null,
    val onAfterLeave: (() -> Unit)? = null,
    val body: (@Composable NativeModalScope.() -> Unit)? = null,
    val footer: (@Composable BoxScope.() -> Unit)? = null,
    val action: (@Composable RowScope.() -> Unit)? = null,
) {
    internal fun toItem(id: Long): NativeModalItem {
        return NativeModalItem(
            id = id,
            show = true,
            preset = preset,
            title = title,
            content = content,
            positiveText = positiveText,
            negativeText = negativeText,
            width = width,
            position = position,
            showMask = showMask,
            maskClosable = maskClosable,
            closeOnEsc = closeOnEsc,
            closable = closable,
            draggable = draggable,
            dragBounds = dragBounds,
            transformOrigin = transformOrigin,
            onClose = onClose,
            onPositiveClick = onPositiveClick,
            onNegativeClick = onNegativeClick,
            onMaskClick = onMaskClick,
            onEsc = onEsc,
            onAfterEnter = onAfterEnter,
            onBeforeLeave = onBeforeLeave,
            onAfterLeave = onAfterLeave,
            body = body,
            footer = footer,
            action = action,
        )
    }
}

/**
 * @author ltty
 */
data class NativeModalItem(
    val id: Long,
    val show: Boolean = true,
    val preset: NativeModalPreset = NativeModalPreset.Card,
    val title: String? = null,
    val content: String? = null,
    val positiveText: String? = null,
    val negativeText: String? = null,
    val width: Dp = NativeModalDefaultMaxWidth,
    val position: NativeModalPosition? = null,
    val showMask: Boolean = true,
    val maskClosable: Boolean = true,
    val closeOnEsc: Boolean = true,
    val closable: Boolean = true,
    val draggable: Boolean = false,
    val dragBounds: NativeModalDragBounds = NativeModalDragBounds.Window,
    val transformOrigin: NativeModalTransformOrigin = NativeModalTransformOrigin.Mouse,
    val onClose: (() -> Boolean)? = null,
    val onPositiveClick: (() -> Boolean)? = null,
    val onNegativeClick: (() -> Boolean)? = null,
    val onMaskClick: (() -> Unit)? = null,
    val onEsc: (() -> Unit)? = null,
    val onAfterEnter: (() -> Unit)? = null,
    val onBeforeLeave: (() -> Unit)? = null,
    val onAfterLeave: (() -> Unit)? = null,
    val body: (@Composable NativeModalScope.() -> Unit)? = null,
    val footer: (@Composable BoxScope.() -> Unit)? = null,
    val action: (@Composable RowScope.() -> Unit)? = null,
)

/**
 * @author ltty
 */
@Stable
class NativeModalReactive internal constructor(
    private val host: NativeModalHostState,
    val id: Long,
) {
    private fun current(): NativeModalItem? = host.items.firstOrNull { it.id == id }

    var title: String?
        get() = current()?.title
        set(value) {
            host.update(id) { it.copy(title = value) }
        }

    var content: String?
        get() = current()?.content
        set(value) {
            host.update(id) { it.copy(content = value) }
        }

    var positiveText: String?
        get() = current()?.positiveText
        set(value) {
            host.update(id) { it.copy(positiveText = value) }
        }

    var negativeText: String?
        get() = current()?.negativeText
        set(value) {
            host.update(id) { it.copy(negativeText = value) }
        }

    var preset: NativeModalPreset
        get() = current()?.preset ?: NativeModalPreset.Card
        set(value) {
            host.update(id) { it.copy(preset = value) }
        }

    fun destroy() {
        host.destroy(id)
    }
}

/**
 * @author ltty
 */
@Stable
class NativeModalHostState {
    private var idSeed by mutableLongStateOf(0L)
    var items by mutableStateOf(listOf<NativeModalItem>())
        private set

    private fun nextId(): Long {
        idSeed += 1L
        return idSeed
    }

    private fun normalizeId(id: Long): Long {
        if (id <= 0L || items.any { it.id == id }) return nextId()
        if (id > idSeed) idSeed = id
        return id
    }

    fun create(options: NativeModalOptions = NativeModalOptions()): NativeModalReactive {
        val id = normalizeId(options.id)
        items = items + options.toItem(id)
        return NativeModalReactive(this, id)
    }

    fun open(
        title: String? = null,
        content: String? = null,
        preset: NativeModalPreset = NativeModalPreset.Card,
        width: Dp = NativeModalDefaultMaxWidth,
        closable: Boolean = true,
        closeOnEsc: Boolean = true,
        maskClosable: Boolean = true,
        onClose: (() -> Boolean)? = null,
        body: (@Composable NativeModalScope.() -> Unit)? = null,
    ): NativeModalReactive {
        return create(
            NativeModalOptions(
                title = title,
                content = content,
                preset = preset,
                width = width,
                closable = closable,
                closeOnEsc = closeOnEsc,
                maskClosable = maskClosable,
                onClose = onClose,
                body = body,
            ),
        )
    }

    fun update(id: Long, transform: (NativeModalItem) -> NativeModalItem): Boolean {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return false
        val next = items.toMutableList()
        next[index] = transform(next[index]).copy(id = id)
        items = next
        return true
    }

    fun destroy(id: Long) {
        update(id) { it.copy(show = false) }
    }

    fun remove(id: Long) {
        items = items.filterNot { it.id == id }
    }

    fun destroyAll() {
        items = items.map { it.copy(show = false) }
    }

    fun removeAllHidden() {
        items = items.filter { it.show }
    }
}

typealias NativeDiscreteModalHostState = NativeModalHostState

@Composable
fun rememberNativeModalState(): NativeModalHostState = remember { NativeModalHostState() }

private val LocalNativeModalState = staticCompositionLocalOf<NativeModalHostState?> { null }
private val LocalNativeModalPointerState = staticCompositionLocalOf<NativeModalPointerState?> { null }

@Composable
fun useNativeModal(): NativeModalHostState {
    return LocalNativeModalState.current
        ?: error("NativeModalProvider is required before useNativeModal().")
}

@Composable
fun NativeModalProvider(
    modifier: Modifier = Modifier,
    state: NativeModalHostState = rememberNativeModalState(),
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalNativeModalState provides state) {
        NativeModalPointerTracker(modifier = modifier) {
            content()
            NativeModalHost(state = state)
        }
    }
}

@Composable
fun NativeModalHost(state: NativeModalHostState) {
    state.items.forEach { item ->
        NativeModal(
            show = item.show,
            preset = item.preset,
            title = item.title,
            text = item.content,
            positiveText = item.positiveText,
            negativeText = item.negativeText,
            width = item.width,
            position = item.position,
            showMask = item.showMask,
            maskClosable = item.maskClosable,
            closeOnEsc = item.closeOnEsc,
            closable = item.closable,
            draggable = item.draggable,
            dragBounds = item.dragBounds,
            transformOrigin = item.transformOrigin,
            onUpdateShow = { visible ->
                if (!visible) state.destroy(item.id)
            },
            onClose = item.onClose,
            onPositiveClick = item.onPositiveClick,
            onNegativeClick = item.onNegativeClick,
            onMaskClick = item.onMaskClick,
            onEsc = item.onEsc,
            onAfterEnter = item.onAfterEnter,
            onBeforeLeave = item.onBeforeLeave,
            onAfterLeave = {
                item.onAfterLeave?.invoke()
                if (!state.items.any { it.id == item.id && it.show }) {
                    state.remove(item.id)
                }
            },
            body = item.body,
            footer = item.footer,
            action = item.action,
        )
    }
}

@Composable
fun NativeModal(
    show: Boolean,
    modifier: Modifier = Modifier,
    preset: NativeModalPreset = NativeModalPreset.None,
    displayDirective: NativeModalDisplayDirective = NativeModalDisplayDirective.If,
    showMask: Boolean = true,
    maskClosable: Boolean = true,
    closeOnEsc: Boolean = true,
    transformOrigin: NativeModalTransformOrigin = NativeModalTransformOrigin.Mouse,
    width: Dp = Dp.Unspecified,
    position: NativeModalPosition? = null,
    autoFocus: Boolean = true,
    trapFocus: Boolean = true,
    blockScroll: Boolean = true,
    zIndex: Float? = null,
    closable: Boolean = true,
    draggable: Boolean = false,
    dragBounds: NativeModalDragBounds = NativeModalDragBounds.Window,
    title: String? = null,
    text: String? = null,
    positiveText: String? = null,
    negativeText: String? = null,
    dialogType: NativeDialogType = NativeDialogType.Default,
    showIcon: Boolean = true,
    cardSize: NativeCardSize = NativeCardSize.Huge,
    bordered: Boolean = false,
    segmented: NativeCardSegmented = NativeCardSegmented(),
    contentScrollable: Boolean = false,
    contentHeight: Dp? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onAfterEnter: (() -> Unit)? = null,
    onBeforeLeave: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
    onClose: (() -> Boolean)? = null,
    onPositiveClick: (() -> Boolean)? = null,
    onNegativeClick: (() -> Boolean)? = null,
    onMaskClick: (() -> Unit)? = null,
    onEsc: (() -> Unit)? = null,
    header: (@Composable RowScope.() -> Unit)? = null,
    headerExtra: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    action: (@Composable RowScope.() -> Unit)? = null,
    body: (@Composable NativeModalScope.() -> Unit)? = null,
) {
    val pointerState = LocalNativeModalPointerState.current
    val dragState = remember { NativeModalDragState() }
    var mounted by remember { mutableStateOf(show) }
    var entered by remember { mutableStateOf(false) }
    var mouseOriginInWindow by remember {
        mutableStateOf(if (show) pointerState?.recentPressPositionInWindow() else null)
    }

    LaunchedEffect(show) {
        if (show) {
            val mouseOrigin = pointerState?.recentPressPositionInWindow()
            mouseOriginInWindow = mouseOrigin
            mounted = true
            entered = false
            withFrameNanos { }
            if (transformOrigin == NativeModalTransformOrigin.Mouse && mouseOrigin != null) {
                // Naive 在 enter 前同步真实元素的 transform-origin；Compose 侧等首次测量后再开动画，避免首帧中心点跳到点击点。
                var frameCount = 0
                while (dragState.panelSize == IntSize.Zero && frameCount < NativeModalMouseOriginMeasureWaitFrames) {
                    frameCount += 1
                    withFrameNanos { }
                }
            }
            entered = true
            delay(NativeModalDurationMillis.toLong())
            onAfterEnter?.invoke()
        } else if (mounted) {
            onBeforeLeave?.invoke()
            entered = false
            delay(NativeModalDurationMillis.toLong())
            // Compose Popup 关闭后若继续保留透明层会拦截底层交互；因此 Show 语义只保留 API 兼容说明。
            mounted = false
            mouseOriginInWindow = null
            onAfterLeave?.invoke()
        }
    }

    if (!mounted) return

    val panelVisible = show && entered
    val panelAnimationSpec = tween<Float>(
        durationMillis = NativeModalDurationMillis,
        easing = if (panelVisible) NativeModalEnterEasing else NativeModalLeaveEasing,
    )
    val maskAnimationSpec = tween<Float>(
        durationMillis = NativeModalDurationMillis,
        easing = NativeModalEnterEasing,
    )
    val alpha by animateFloatAsState(
        targetValue = if (panelVisible) 1f else 0f,
        animationSpec = panelAnimationSpec,
        label = "nativeModalAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (panelVisible) 1f else 0.5f,
        animationSpec = panelAnimationSpec,
        label = "nativeModalScale",
    )
    val maskAlpha by animateFloatAsState(
        targetValue = if (panelVisible && showMask) 1f else 0f,
        animationSpec = maskAnimationSpec,
        label = "nativeModalMaskAlpha",
    )

    val requestShow = { value: Boolean -> onUpdateShow?.invoke(value) }
    val requestClose = {
        if (onClose?.invoke() != false) requestShow(false)
    }
    val requestPositive = {
        if (onPositiveClick?.invoke() != false) requestShow(false)
    }
    val requestNegative = {
        if (onNegativeClick?.invoke() != false) requestShow(false)
    }
    val requestMask = {
        onMaskClick?.invoke()
        if (showMask && maskClosable) requestShow(false)
    }
    val requestEsc = {
        onEsc?.invoke()
        if (closeOnEsc) requestShow(false)
    }

    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val windowSize = with(density) {
        IntSize(containerSize.width, containerSize.height)
    }

    if (showMask) {
        Popup(
            popupPositionProvider = NativeModalWindowOriginPositionProvider,
            onDismissRequest = {
                if (closeOnEsc) requestEsc()
            },
            properties = PopupProperties(
                focusable = trapFocus || closeOnEsc || autoFocus,
                dismissOnBackPress = closeOnEsc,
                dismissOnClickOutside = false,
            ),
        ) {
            NativeModalOverlay(
                modifier = Modifier.requiredSize(
                    with(density) { windowSize.width.toDp() },
                    with(density) { windowSize.height.toDp() },
                ),
                panelModifier = modifier,
                preset = preset,
                maskAlpha = maskAlpha,
                panelAlpha = alpha,
                panelScale = scale,
                transformOrigin = transformOrigin,
                mouseOriginInWindow = mouseOriginInWindow,
                width = width,
                position = position,
                closable = closable,
                draggable = draggable,
                dragBounds = dragBounds,
                dragState = dragState,
                title = title,
                text = text,
                positiveText = positiveText,
                negativeText = negativeText,
                dialogType = dialogType,
                showIcon = showIcon,
                cardSize = cardSize,
                bordered = bordered,
                segmented = segmented,
                contentScrollable = contentScrollable,
                contentHeight = contentHeight,
                onMaskClick = requestMask,
                onClose = requestClose,
                onPositiveClick = requestPositive,
                onNegativeClick = requestNegative,
                onEsc = requestEsc,
                header = header,
                headerExtra = headerExtra,
                footer = footer,
                action = action,
                body = body,
            )
        }
    } else {
        val panelBase = resolveNativeModalBaseOffset(windowSize, dragState.panelSize, position, density = density)
        val popupShadowInsetPx = with(density) { NativeModalPopupShadowInset.roundToPx() }
        Popup(
            popupPositionProvider = NativeModalFloatingPositionProvider(
                panelBase = panelBase,
                dragOffset = dragState.offset,
                contentInsetPx = popupShadowInsetPx,
            ),
            properties = PopupProperties(
                focusable = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
        ) {
            NativeModalPanel(
                modifier = modifier,
                preset = preset,
                panelAlpha = alpha,
                panelScale = scale,
                transformOrigin = transformOrigin,
                mouseOriginInWindow = mouseOriginInWindow,
                panelWindowOffset = panelBase + dragState.offset.round(),
                width = width,
                maxPanelWidth = with(density) { (windowSize.width - 2 * NativeModalViewportInset.roundToPx()).coerceAtLeast(0).toDp() },
                maxPanelHeight = with(density) { (windowSize.height - 2 * NativeModalViewportInset.roundToPx()).coerceAtLeast(0).toDp() },
                draggable = draggable,
                dragBounds = dragBounds,
                dragState = dragState,
                panelBase = panelBase,
                windowSize = windowSize,
                closable = closable,
                title = title,
                text = text,
                positiveText = positiveText,
                negativeText = negativeText,
                dialogType = dialogType,
                showIcon = showIcon,
                cardSize = cardSize,
                bordered = bordered,
                segmented = segmented,
                contentScrollable = contentScrollable,
                contentHeight = contentHeight,
                onClose = requestClose,
                onPositiveClick = requestPositive,
                onNegativeClick = requestNegative,
                header = header,
                headerExtra = headerExtra,
                footer = footer,
                action = action,
                body = body,
            )
        }
    }

    blockScroll
    zIndex
}

@Composable
private fun NativeModalOverlay(
    modifier: Modifier,
    panelModifier: Modifier,
    preset: NativeModalPreset,
    maskAlpha: Float,
    panelAlpha: Float,
    panelScale: Float,
    transformOrigin: NativeModalTransformOrigin,
    mouseOriginInWindow: Offset?,
    width: Dp,
    position: NativeModalPosition?,
    closable: Boolean,
    draggable: Boolean,
    dragBounds: NativeModalDragBounds,
    dragState: NativeModalDragState,
    title: String?,
    text: String?,
    positiveText: String?,
    negativeText: String?,
    dialogType: NativeDialogType,
    showIcon: Boolean,
    cardSize: NativeCardSize,
    bordered: Boolean,
    segmented: NativeCardSegmented,
    contentScrollable: Boolean,
    contentHeight: Dp?,
    onMaskClick: () -> Unit,
    onClose: () -> Unit,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    onEsc: () -> Unit,
    header: (@Composable RowScope.() -> Unit)?,
    headerExtra: (@Composable RowScope.() -> Unit)?,
    footer: (@Composable BoxScope.() -> Unit)?,
    action: (@Composable RowScope.() -> Unit)?,
    body: (@Composable NativeModalScope.() -> Unit)?,
) {
    val tokens = NativeThemeDefaults.semantic.modal
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier
            .background(tokens.maskColor.copy(alpha = tokens.maskColor.alpha * maskAlpha))
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    onEsc()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onMaskClick,
            ),
    ) {
        val panelSize = dragState.panelSize
        val windowSize = IntSize(
            with(density) { maxWidth.roundToPx() },
            with(density) { maxHeight.roundToPx() },
        )
        val panelBase = resolveNativeModalBaseOffset(
            windowSize = windowSize,
            panelSize = panelSize,
            position = position,
            density = density,
        )
        val shadowInsetPx = with(density) { NativeModalPopupShadowInset.roundToPx() }
        NativeModalPanel(
            modifier = panelModifier.offset {
                panelBase + dragState.offset.round() - IntOffset(shadowInsetPx, shadowInsetPx)
            },
            preset = preset,
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            transformOrigin = transformOrigin,
            mouseOriginInWindow = mouseOriginInWindow,
            panelWindowOffset = panelBase + dragState.offset.round(),
            width = width,
            maxPanelWidth = (maxWidth - NativeModalViewportInset * 2).coerceAtLeast(0.dp),
            maxPanelHeight = (maxHeight - NativeModalViewportInset * 2).coerceAtLeast(0.dp),
            draggable = draggable,
            dragBounds = dragBounds,
            dragState = dragState,
            panelBase = panelBase,
            windowSize = windowSize,
            closable = closable,
            title = title,
            text = text,
            positiveText = positiveText,
            negativeText = negativeText,
            dialogType = dialogType,
            showIcon = showIcon,
            cardSize = cardSize,
            bordered = bordered,
            segmented = segmented,
            contentScrollable = contentScrollable,
            contentHeight = contentHeight,
            onClose = onClose,
            onPositiveClick = onPositiveClick,
            onNegativeClick = onNegativeClick,
            header = header,
            headerExtra = headerExtra,
            footer = footer,
            action = action,
            body = body,
        )
    }
}

@Composable
private fun NativeModalPanel(
    modifier: Modifier,
    preset: NativeModalPreset,
    panelAlpha: Float,
    panelScale: Float,
    transformOrigin: NativeModalTransformOrigin,
    mouseOriginInWindow: Offset?,
    panelWindowOffset: IntOffset,
    width: Dp,
    maxPanelWidth: Dp,
    maxPanelHeight: Dp,
    draggable: Boolean,
    dragBounds: NativeModalDragBounds,
    dragState: NativeModalDragState,
    panelBase: IntOffset,
    windowSize: IntSize,
    closable: Boolean,
    title: String?,
    text: String?,
    positiveText: String?,
    negativeText: String?,
    dialogType: NativeDialogType,
    showIcon: Boolean,
    cardSize: NativeCardSize,
    bordered: Boolean,
    segmented: NativeCardSegmented,
    contentScrollable: Boolean,
    contentHeight: Dp?,
    onClose: () -> Unit,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    header: (@Composable RowScope.() -> Unit)?,
    headerExtra: (@Composable RowScope.() -> Unit)?,
    footer: (@Composable BoxScope.() -> Unit)?,
    action: (@Composable RowScope.() -> Unit)?,
    body: (@Composable NativeModalScope.() -> Unit)?,
) {
    val metrics = NativeThemeDefaults.metrics
    val tokens = NativeThemeDefaults.semantic.modal
    val density = LocalDensity.current
    val shadowInsetPx = with(density) { NativeModalPopupShadowInset.roundToPx() }
    val resolvedWidth = when {
        width.isSpecified -> width
        preset == NativeModalPreset.Dialog || preset == NativeModalPreset.Confirm -> 446.dp
        else -> NativeModalDefaultMaxWidth
    }
    val draggableModifier = Modifier.nativeModalDraggable(
        enabled = draggable,
        dragBounds = dragBounds,
        dragState = dragState,
        panelBase = panelBase,
        windowSize = windowSize,
    )
    val scope = remember(draggableModifier) { NativeModalScope(draggableModifier) }
    val animatedLayerWindowOffset = panelWindowOffset - IntOffset(shadowInsetPx, shadowInsetPx)
    val animatedLayerSize = IntSize(
        width = dragState.panelSize.width + shadowInsetPx * 2,
        height = dragState.panelSize.height + shadowInsetPx * 2,
    )
    val panelTransformOrigin = resolveNativeModalTransformOrigin(
        transformOrigin = transformOrigin,
        mouseOriginInWindow = mouseOriginInWindow,
        panelWindowOffset = animatedLayerWindowOffset,
        panelSize = animatedLayerSize,
    )

    // alpha < 1 的 graphicsLayer 会离屏合成并裁剪到自身 bounds；动画层必须把 shadow inset 算进尺寸。
    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = panelAlpha
                scaleX = panelScale
                scaleY = panelScale
                this.transformOrigin = panelTransformOrigin
            }
    ) {
        Box(
            modifier = Modifier.padding(NativeModalPopupShadowInset)
        ) {
            Box(
                modifier = Modifier
                    .width(resolvedWidth.coerceAtMost(maxPanelWidth))
                    .widthIn(max = maxPanelWidth)
                    .heightIn(max = maxPanelHeight)
                    .onSizeChanged { dragState.panelSize = it }
                    .nativeModalBoxShadow(
                        radius = metrics.radiusMedium,
                        color = tokens.boxShadow,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
            ) {
                when (preset) {
                    NativeModalPreset.Card -> NativeModalCardPreset(
                        modifier = Modifier.fillMaxWidth(),
                        title = title,
                        text = text,
                        size = cardSize,
                        bordered = bordered,
                        segmented = segmented,
                        contentScrollable = contentScrollable,
                        contentHeight = contentHeight,
                        closable = closable,
                        draggableModifier = draggableModifier,
                        onClose = onClose,
                        header = header,
                        headerExtra = headerExtra,
                        footer = footer,
                        body = body,
                        scope = scope,
                    )

                    NativeModalPreset.Dialog,
                    NativeModalPreset.Confirm -> NativeDialogCard(
                        modifier = Modifier.fillMaxWidth(),
                        type = dialogType,
                        title = title,
                        content = text,
                        positiveText = positiveText,
                        negativeText = negativeText,
                        closable = closable,
                        bordered = bordered,
                        elevated = false,
                        showIcon = showIcon,
                        headerModifier = draggableModifier,
                        onPositiveClick = onPositiveClick,
                        onNegativeClick = onNegativeClick,
                        onClose = onClose,
                        header = header?.let { headerSlot ->
                            { Row(content = headerSlot) }
                        },
                        action = action?.let { actionSlot ->
                            { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actionSlot) }
                        },
                        body = body?.let { bodySlot ->
                            { scope.bodySlot() }
                        },
                    )

                    NativeModalPreset.None -> Box(
                        modifier = Modifier.graphicsLayer(clip = false)
                    ) {
                        ProvideTextStyle(MaterialTheme.typography.bodyMedium.copy(color = tokens.textColor)) {
                            body?.invoke(scope)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeModalCardPreset(
    modifier: Modifier,
    title: String?,
    text: String?,
    size: NativeCardSize,
    bordered: Boolean,
    segmented: NativeCardSegmented,
    contentScrollable: Boolean,
    contentHeight: Dp?,
    closable: Boolean,
    draggableModifier: Modifier,
    onClose: () -> Unit,
    header: (@Composable RowScope.() -> Unit)?,
    headerExtra: (@Composable RowScope.() -> Unit)?,
    footer: (@Composable BoxScope.() -> Unit)?,
    body: (@Composable NativeModalScope.() -> Unit)?,
    scope: NativeModalScope,
) {
    NativeCard(
        modifier = modifier,
        title = title,
        size = size,
        bordered = bordered,
        segmented = segmented,
        closable = closable,
        contentScrollable = contentScrollable,
        contentHeight = contentHeight,
        headerModifier = draggableModifier,
        onClose = onClose,
        header = header,
        headerExtra = headerExtra,
        footer = footer,
    ) {
        if (body != null) {
            scope.body()
        } else if (text != null) {
            Text(text = text, fontSize = 14.sp, color = NativeThemeDefaults.semantic.modal.textColor)
        }
    }
}

private data class NativeModalShadowLayer(
    val offsetY: Dp,
    val blurRadius: Dp,
    val spread: Dp,
    val alphaFactor: Float,
)

private data class NativeModalCachedShadowLayer(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val radius: Float,
    val color: Int,
    val maskFilter: MaskFilter,
)

private fun Modifier.nativeModalBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = drawWithCache {
    val radiusPx = radius.toPx()
    val cachedLayers = if (color.alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        emptyList()
    } else {
        NativeModalShadowLayers.mapNotNull { layer ->
            val spreadPx = layer.spread.toPx()
            val shadowWidth = size.width + spreadPx * 2f
            val shadowHeight = size.height + spreadPx * 2f
            if (shadowWidth <= 0f || shadowHeight <= 0f) {
                null
            } else {
                NativeModalCachedShadowLayer(
                    left = -spreadPx,
                    top = layer.offsetY.toPx() - spreadPx,
                    width = shadowWidth,
                    height = shadowHeight,
                    radius = (radiusPx + spreadPx).coerceAtLeast(0f),
                    color = color
                        .copy(alpha = color.alpha * layer.alphaFactor)
                        .toNativeModalSkiaColor(),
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

private fun Color.toNativeModalSkiaColor(): Int {
    fun Float.channelToByte(): Int = (coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    return org.jetbrains.skia.Color.makeARGB(
        alpha.channelToByte(),
        red.channelToByte(),
        green.channelToByte(),
        blue.channelToByte(),
    )
}

private object NativeModalWindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

private data class NativeModalFloatingPositionProvider(
    val panelBase: IntOffset,
    val dragOffset: Offset,
    val contentInsetPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        return panelBase + dragOffset.round() - IntOffset(contentInsetPx, contentInsetPx)
    }
}

private fun resolveNativeModalTransformOrigin(
    transformOrigin: NativeModalTransformOrigin,
    mouseOriginInWindow: Offset?,
    panelWindowOffset: IntOffset,
    panelSize: IntSize,
): TransformOrigin {
    if (transformOrigin == NativeModalTransformOrigin.Center || mouseOriginInWindow == null) {
        return TransformOrigin.Center
    }
    if (panelSize.width <= 0 || panelSize.height <= 0) return TransformOrigin.Center
    return TransformOrigin(
        pivotFractionX = (mouseOriginInWindow.x - panelWindowOffset.x) / panelSize.width,
        pivotFractionY = (mouseOriginInWindow.y - panelWindowOffset.y) / panelSize.height,
    )
}

private class NativeModalDragState {
    var offset by mutableStateOf(Offset.Zero)
    var panelSize by mutableStateOf(IntSize.Zero)
}

private fun Modifier.nativeModalDraggable(
    enabled: Boolean,
    dragBounds: NativeModalDragBounds,
    dragState: NativeModalDragState,
    panelBase: IntOffset,
    windowSize: IntSize,
): Modifier {
    if (!enabled) return this
    return this
        .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR)))
        .pointerInput(dragBounds, panelBase, windowSize, dragState.panelSize) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                val next = dragState.offset + dragAmount
                dragState.offset = if (dragBounds == NativeModalDragBounds.None) {
                    next
                } else {
                    clampNativeModalDragOffset(next, panelBase, dragState.panelSize, windowSize)
                }
            }
        }
}

private fun clampNativeModalDragOffset(
    offset: Offset,
    panelBase: IntOffset,
    panelSize: IntSize,
    windowSize: IntSize,
): Offset {
    if (panelSize.width == 0 || panelSize.height == 0 || windowSize.width == 0 || windowSize.height == 0) return offset
    val minX = -panelBase.x.toFloat()
    val minY = -panelBase.y.toFloat()
    val maxX = (windowSize.width - panelBase.x - panelSize.width).toFloat()
    val maxY = (windowSize.height - panelBase.y - panelSize.height).toFloat()
    return Offset(
        x = offset.x.coerceIn(minX, maxX),
        y = offset.y.coerceIn(minY, maxY),
    )
}

private fun resolveNativeModalBaseOffset(
    windowSize: IntSize,
    panelSize: IntSize,
    position: NativeModalPosition?,
    density: Density?,
): IntOffset {
    fun Dp.toPxInt(): Int = if (density == null) {
        value.roundToInt()
    } else {
        with(density) { roundToPx() }
    }
    val x = when {
        position?.left != null -> position.left.toPxInt()
        position?.right != null -> windowSize.width - panelSize.width - position.right.toPxInt()
        else -> (windowSize.width - panelSize.width) / 2
    }
    val y = when {
        position?.top != null -> position.top.toPxInt()
        position?.bottom != null -> windowSize.height - panelSize.height - position.bottom.toPxInt()
        else -> (windowSize.height - panelSize.height) / 2
    }
    return IntOffset(
        x = x.coerceAtLeast(0),
        y = y.coerceAtLeast(0),
    )
}

private fun Offset.round(): IntOffset = IntOffset(x.roundToInt(), y.roundToInt())
