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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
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
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.roundToInt
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceAtMost
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private val NativeModalEnterEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeModalLeaveEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeModalDurationMillis = 250
private const val NativeModalMouseOriginTtlMillis = 64L
private const val NativeModalMouseOriginMeasureWaitFrames = 4
private val NativeModalDefaultMaxWidth = 600.dp
private val NativeModalViewportInset = 16.dp
private val NativeModalPopupShadowInset = 56.dp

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
 * Modal 的挂载边界。
 *
 * [Window] 使用独立 Popup 覆盖当前 Compose Window；[Parent] 直接在父级有界容器内渲染，
 * 调用方应将页面内容和 Modal 放在同一个 Box 中。
 *
 * @author ltty
 */
enum class NativeModalMountTarget {
    Window,
    Parent,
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
    val mark: TimeMark,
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
            mark = TimeSource.Monotonic.markNow(),
        )
    }

    internal fun recentPressPositionInWindow(): Offset? {
        val record = latestRecord ?: return null
        val age = record.mark.elapsedNow().inWholeMilliseconds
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
                .onGloballyPositioned { coordinates ->
                    rootPositionInWindow = runCatching {
                        coordinates.positionInWindow()
                    }.getOrNull() ?: rootPositionInWindow
                }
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
    val mountTarget: NativeModalMountTarget = NativeModalMountTarget.Window,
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
    val style: NativeModalStyle = NativeModalStyle(),
    val interactions: NativeModalInteractions = NativeModalInteractions(),
    val body: (@Composable NativeModalScope.() -> Unit)? = null,
    val footer: (@Composable BoxScope.() -> Unit)? = null,
    val action: (@Composable RowScope.() -> Unit)? = null,
) {
    internal fun toItem(id: Long): NativeModalItem {
        return NativeModalItem(
            id = id,
            show = true,
            preset = preset,
            mountTarget = mountTarget,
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
            style = style,
            interactions = interactions,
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
    val mountTarget: NativeModalMountTarget = NativeModalMountTarget.Window,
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
    val style: NativeModalStyle = NativeModalStyle(),
    val interactions: NativeModalInteractions = NativeModalInteractions(),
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

@Stable
private class NativeModalCustomizationContext(
    val dispatcher: NativePartInteractionDispatcher<NativeModalPart>,
    val hovered: MutableMap<NativeModalPart, Boolean>,
    val style: NativeModalStyle,
    val modalId: Long?,
    val preset: NativeModalPreset,
    val draggable: Boolean,
    val closable: Boolean,
    val visible: Boolean,
)

private val LocalNativeModalCustomization =
    staticCompositionLocalOf<NativeModalCustomizationContext?> { null }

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
            mountTarget = item.mountTarget,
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
            modalId = item.id,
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
            style = item.style,
            interactions = item.interactions,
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
    modalId: Long? = null,
    preset: NativeModalPreset = NativeModalPreset.None,
    mountTarget: NativeModalMountTarget = NativeModalMountTarget.Window,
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
    style: NativeModalStyle = NativeModalStyle(),
    interactions: NativeModalInteractions = NativeModalInteractions(),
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
    val dispatcher = remember(modalId) { NativePartInteractionDispatcher(NativeModalPart.Root) }
    val hovered = remember(modalId) { mutableStateMapOf<NativeModalPart, Boolean>() }
    SideEffect {
        dispatcher.enabled = panelVisible
        dispatcher.resolveInteractions = { part ->
            interactions.resolve(NativeModalPartScope(part = part, modalId = modalId))
        }
    }
    val customization = NativeModalCustomizationContext(
        dispatcher = dispatcher,
        hovered = hovered,
        style = style,
        modalId = modalId,
        preset = preset,
        draggable = draggable,
        closable = closable,
        visible = panelVisible,
    )

    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val windowSize = with(density) {
        IntSize(containerSize.width, containerSize.height)
    }

    CompositionLocalProvider(LocalNativeModalCustomization provides customization) {
    if (mountTarget == NativeModalMountTarget.Parent) {
        var viewportPositionInWindow by remember { mutableStateOf(IntOffset.Zero) }
        NativeModalInspection(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    viewportPositionInWindow = coordinates.positionInWindow().round()
                },
            showMask = showMask,
            transformOrigin = transformOrigin,
        ) { inspectedModifier ->
            NativeModalOverlay(
                modifier = inspectedModifier,
                panelModifier = modifier,
                preset = preset,
                showMask = showMask,
                maskAlpha = maskAlpha,
                panelAlpha = alpha,
                panelScale = scale,
                transformOrigin = transformOrigin,
                mouseOriginInWindow = mouseOriginInWindow,
                viewportPositionInWindow = viewportPositionInWindow,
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
    } else if (showMask) {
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
            NativeIndependentInspectionRoot(kind = "modal") {
            NativeModalInspection(
                modifier = Modifier.requiredSize(
                    with(density) { windowSize.width.toDp() },
                    with(density) { windowSize.height.toDp() },
                ),
                showMask = showMask,
                transformOrigin = transformOrigin,
            ) { inspectedModifier ->
            NativeModalOverlay(
                modifier = inspectedModifier,
                panelModifier = modifier,
                preset = preset,
                showMask = true,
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
            }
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
            NativeIndependentInspectionRoot(kind = "modal") {
            NativeModalInspection(
                modifier = modifier,
                showMask = showMask,
                transformOrigin = transformOrigin,
            ) { inspectedModifier ->
            NativeModalPanel(
                modifier = inspectedModifier,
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
        }
    }
    }

    blockScroll
    zIndex
}

@Composable
private fun NativeModalInspection(
    modifier: Modifier,
    showMask: Boolean,
    transformOrigin: NativeModalTransformOrigin,
    content: @Composable (Modifier) -> Unit,
) {
    val customization = LocalNativeModalCustomization.current ?: return content(modifier)
    val dispatcher = customization.dispatcher
    val rootState = nativeModalPartState(
        scope = NativeModalPartScope(NativeModalPart.Root, customization.modalId),
        preset = customization.preset,
        draggable = customization.draggable,
        closable = customization.closable,
        visible = customization.visible,
        hovered = customization.hovered[NativeModalPart.Root] == true,
        pressed = dispatcher.pressedPart == NativeModalPart.Root,
    )
    val scope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    NativeComponentInspection(
        component = "NativeModal",
        modifier = modifier,
        stableKey = customization.modalId,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "preset" to nativeInspectionChoice(customization.preset),
            "draggable" to nativeInspectionBoolean(customization.draggable),
            "closable" to nativeInspectionBoolean(customization.closable),
            "showMask" to nativeInspectionBoolean(showMask),
            "transformOrigin" to nativeInspectionChoice(transformOrigin),
        ),
    ) { inspectedModifier ->
        content(
            inspectedModifier
                .then(customization.style.root?.resolve(rootState) ?: Modifier)
                .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                .nativeFixedInteractionTarget(
                    part = NativeModalPart.Root,
                    dispatcher = dispatcher,
                    hovered = customization.hovered[NativeModalPart.Root] == true,
                    onHoverChange = { customization.hovered[NativeModalPart.Root] = it },
                )
                .nativePartInteractionRoot(dispatcher, scope, touchSlop)
                .nativeOnPointerEvent(PointerEventType.Release) {
                    dispatcher.performPointerClickUnless(
                        setOf(
                            NativeModalPart.Mask,
                            NativeModalPart.Close,
                            NativeModalPart.PositiveButton,
                            NativeModalPart.NegativeButton,
                        ),
                    )
                },
        )
    }
}

@Composable
private fun NativeModalOverlay(
    modifier: Modifier,
    panelModifier: Modifier,
    preset: NativeModalPreset,
    showMask: Boolean,
    maskAlpha: Float,
    panelAlpha: Float,
    panelScale: Float,
    transformOrigin: NativeModalTransformOrigin,
    mouseOriginInWindow: Offset?,
    viewportPositionInWindow: IntOffset = IntOffset.Zero,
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
    val customization = LocalNativeModalCustomization.current
    BoxWithConstraints(
        modifier = modifier
            .then(
                if (showMask) {
                    Modifier.background(tokens.maskColor.copy(alpha = tokens.maskColor.alpha * maskAlpha))
                } else {
                    Modifier
                },
            )
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    onEsc()
                    true
                } else {
                    false
                }
            }
    ) {
        if (showMask) {
            Box(
                modifier = nativeModalPartModifier(NativeModalPart.Mask, customization)
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            customization?.dispatcher?.performClick(NativeModalPart.Mask, onMaskClick)
                                ?: onMaskClick()
                        },
                    ),
            )
        }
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
            panelWindowOffset = viewportPositionInWindow + panelBase + dragState.offset.round(),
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
    val customization = LocalNativeModalCustomization.current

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
                modifier = nativeModalPartModifier(NativeModalPart.Panel, customization)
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
                        customization = customization,
                        action = action,
                    )

                    NativeModalPreset.Dialog,
                    NativeModalPreset.Confirm -> CompositionLocalProvider(
                        LocalNativeDialogInspectionEnabled provides false,
                    ) {
                    NativeDialogCard(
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
                        headerModifier = nativeModalPartModifier(NativeModalPart.Header, customization)
                            .then(draggableModifier),
                        onPositiveClick = {
                            customization?.dispatcher?.performClick(
                                NativeModalPart.PositiveButton,
                                onPositiveClick,
                            ) ?: onPositiveClick()
                        },
                        onNegativeClick = {
                            customization?.dispatcher?.performClick(
                                NativeModalPart.NegativeButton,
                                onNegativeClick,
                            ) ?: onNegativeClick()
                        },
                        onClose = {
                            customization?.dispatcher?.performClick(NativeModalPart.Close, onClose)
                                ?: onClose()
                        },
                        style = nativeModalDialogStyle(customization),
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
                    }

                    NativeModalPreset.None -> Box(
                        modifier = nativeModalPartModifier(NativeModalPart.Content, customization)
                            .graphicsLayer(clip = false)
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
    customization: NativeModalCustomizationContext?,
    action: (@Composable RowScope.() -> Unit)?,
) {
    CompositionLocalProvider(
        LocalNativeCardCloseModifier provides nativeModalPartModifier(NativeModalPart.Close, customization),
        LocalNativeCardInspectionEnabled provides false,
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
        headerModifier = nativeModalPartModifier(NativeModalPart.Header, customization)
            .then(draggableModifier),
        onClose = {
            customization?.dispatcher?.performClick(NativeModalPart.Close, onClose)
                ?: onClose()
        },
        header = header,
        headerExtra = headerExtra,
        footer = footer,
        action = action?.let { actionSlot ->
            { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actionSlot) }
        },
        style = NativeCardStyle(
            content = NativePartStyle { nativeModalPartModifier(NativeModalPart.Content, customization) },
            footer = NativePartStyle { nativeModalPartModifier(NativeModalPart.Footer, customization) },
            action = NativePartStyle { nativeModalPartModifier(NativeModalPart.Action, customization) },
        ),
    ) {
        if (body != null) {
            scope.body()
        } else if (text != null) {
            Text(text = text, fontSize = 14.sp, color = NativeThemeDefaults.semantic.modal.textColor)
        }
    }
    }
}

@Composable
private fun nativeModalPartModifier(
    part: NativeModalPart,
    customization: NativeModalCustomizationContext?,
): Modifier {
    if (customization == null) return Modifier
    val scope = NativeModalPartScope(part = part, modalId = customization.modalId)
    val state = nativeModalPartState(
        scope = scope,
        preset = customization.preset,
        draggable = customization.draggable,
        closable = customization.closable,
        visible = customization.visible,
        hovered = customization.hovered[part] == true,
        pressed = customization.dispatcher.pressedPart == part,
    )
    return (customization.style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeModal",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = customization.dispatcher,
        state = state.state,
        hovered = customization.hovered[part] == true,
        onHoverChange = { customization.hovered[part] = it },
        stableKey = customization.modalId,
    )
}

@Composable
private fun nativeModalDialogStyle(
    customization: NativeModalCustomizationContext?,
): NativeDialogStyle = NativeDialogStyle(
    content = NativeDialogPartStyle {
        nativeModalPartModifier(NativeModalPart.Content, customization)
    },
    action = NativeDialogPartStyle {
        nativeModalPartModifier(NativeModalPart.Action, customization)
    },
    positiveButton = NativeDialogPartStyle {
        nativeModalPartModifier(NativeModalPart.PositiveButton, customization)
    },
    negativeButton = NativeDialogPartStyle {
        nativeModalPartModifier(NativeModalPart.NegativeButton, customization)
    },
    close = NativeDialogPartStyle {
        nativeModalPartModifier(NativeModalPart.Close, customization)
    },
)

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
        .pointerHoverIcon(NativePointerIcons.Move)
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
