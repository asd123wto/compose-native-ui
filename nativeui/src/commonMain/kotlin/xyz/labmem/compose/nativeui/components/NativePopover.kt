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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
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
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativePopoverTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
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

internal fun nativePopoverTriggerForCapabilities(
    trigger: NativePopoverTrigger,
    supportsMouseHover: Boolean,
): NativePopoverTrigger {
    return if (trigger == NativePopoverTrigger.Hover && !supportsMouseHover) {
        NativePopoverTrigger.Click
    } else {
        trigger
    }
}

internal fun nativePopoverDismissesOnOutsideClick(trigger: NativePopoverTrigger): Boolean {
    return trigger == NativePopoverTrigger.Click
}

/**
 * @author ltty
 */
enum class NativePopoverWidthMode {
    Content,
    Trigger,
}

/** Stable public anatomy exposed by [NativePopover]. */
enum class NativePopoverPart {
    Trigger,
    Panel,
    Arrow,
    Header,
    Content,
    Footer,
}

/** Popover part state including the resolved follower placement. */
@Stable
data class NativePopoverPartState(
    val part: NativePopoverPart,
    val state: NativePartState,
    val placement: NativePopoverPlacement,
    val raw: Boolean = false,
) {
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Popover part's visual modifier. */
@Stable
fun interface NativePopoverPartStyle {
    @Composable
    fun resolve(state: NativePopoverPartState): Modifier
}

/** Per-instance visual overrides for Popover's stable public anatomy. */
@Immutable
data class NativePopoverStyle(
    val trigger: NativePopoverPartStyle? = null,
    val panel: NativePopoverPartStyle? = null,
    val arrow: NativePopoverPartStyle? = null,
    val header: NativePopoverPartStyle? = null,
    val content: NativePopoverPartStyle? = null,
    val footer: NativePopoverPartStyle? = null,
)

/** Semantic handlers for Popover trigger and popup parts. */
@Immutable
data class NativePopoverInteractions(
    val trigger: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val arrow: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
)

internal fun NativePopoverStyle.resolve(part: NativePopoverPart): NativePopoverPartStyle? = when (part) {
    NativePopoverPart.Trigger -> trigger
    NativePopoverPart.Panel -> panel
    NativePopoverPart.Arrow -> arrow
    NativePopoverPart.Header -> header
    NativePopoverPart.Content -> content
    NativePopoverPart.Footer -> footer
}

internal fun NativePopoverInteractions.resolve(part: NativePopoverPart): NativeInteractions? = when (part) {
    NativePopoverPart.Trigger -> trigger
    NativePopoverPart.Panel -> panel
    NativePopoverPart.Arrow -> arrow
    NativePopoverPart.Header -> header
    NativePopoverPart.Content -> content
    NativePopoverPart.Footer -> footer
}

internal fun nativePopoverPartState(
    part: NativePopoverPart,
    placement: NativePopoverPlacement,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    expanded: Boolean = false,
    raw: Boolean = false,
): NativePopoverPartState = NativePopoverPartState(
    part = part,
    placement = placement,
    raw = raw,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        expanded = expanded,
    ),
)

internal class NativePopoverCustomizationOwner(
    val component: String,
    val resolveStyle: @Composable (NativePopoverPartState) -> Modifier,
    val resolveInteractions: (NativePopoverPart) -> NativeInteractions?,
    val inspectionPart: (NativePopoverPart) -> String?,
    val triggerProperties: () -> Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = { emptyMap() },
)

internal val LocalNativePopoverCustomizationOwner =
    staticCompositionLocalOf<NativePopoverCustomizationOwner?> { null }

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
    internal var setShowAction: ((Boolean) -> Unit)? = null
    internal var syncPositionAction: (() -> Unit)? = null

    fun setShow(show: Boolean) {
        setShowAction?.invoke(show)
    }

    fun syncPosition() {
        syncPositionAction?.invoke()
    }
}

@Composable
fun rememberNativePopoverController(): NativePopoverController {
    return remember { NativePopoverController() }
}

internal data class NativePopoverControllerActions(
    val setShow: (Boolean) -> Unit,
    val syncPosition: () -> Unit,
)

internal class NativePopoverControllerBinding {
    var setShowTarget: (Boolean) -> Unit = {}
    var syncPositionTarget: () -> Unit = {}

    fun setShow(show: Boolean) = setShowTarget(show)

    fun syncPosition() = syncPositionTarget()
}

internal fun NativePopoverController.install(actions: NativePopoverControllerActions) {
    setShowAction = actions.setShow
    syncPositionAction = actions.syncPosition
}

internal fun NativePopoverController.uninstall(actions: NativePopoverControllerActions) {
    if (setShowAction === actions.setShow) setShowAction = null
    if (syncPositionAction === actions.syncPosition) syncPositionAction = null
}

private const val NativePopoverDefaultDelayMillis = 100
private const val NativePopoverDefaultDurationMillis = 100
private const val NativePopoverTransitionMillis = 150
private const val NativePopoverHiddenScale = 0.85f
private const val NativePopoverArrowSquareFactor = 1.4142135f
private val NativePopoverDefaultMaxWidth = 480.dp
private val NativePopoverDefaultScrollableMaxHeight = 240.dp
private val NativePopoverShadowInset = 42.dp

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
    style: NativePopoverStyle = NativePopoverStyle(),
    interactions: NativePopoverInteractions = NativePopoverInteractions(),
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
        style = style,
        interactions = interactions,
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
    style: NativePopoverStyle = NativePopoverStyle(),
    interactions: NativePopoverInteractions = NativePopoverInteractions(),
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    popover: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.popover
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val resolvedTrigger = nativePopoverTriggerForCapabilities(trigger, supportsMouseHover)
    var innerShow by remember { mutableStateOf(defaultShow) }
    var triggerHovered by remember { mutableStateOf(false) }
    var panelHovered by remember { mutableStateOf(false) }
    var triggerFocused by remember { mutableStateOf(false) }
    var triggerFocusInitialized by remember { mutableStateOf(false) }
    var arrowHovered by remember { mutableStateOf(false) }
    var headerHovered by remember { mutableStateOf(false) }
    var contentHovered by remember { mutableStateOf(false) }
    var footerHovered by remember { mutableStateOf(false) }
    var showJob by remember { mutableStateOf<Job?>(null) }
    var hideJob by remember { mutableStateOf<Job?>(null) }
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    var positionVersion by remember { mutableIntStateOf(0) }
    val requestedPopupPlacement = placement.toNativePopupPlacement()
    var resolvedPopupPlacement by remember(requestedPopupPlacement) { mutableStateOf(requestedPopupPlacement) }
    val mergedShow = show ?: innerShow
    val positionManually = x != null && y != null
    val mergedShowArrow = showArrow && !overlap
    val customizationOwner = LocalNativePopoverCustomizationOwner.current
    val componentName = customizationOwner?.component ?: "NativePopover"
    val hasCustomization = customizationOwner != null ||
        style != NativePopoverStyle() || interactions != NativePopoverInteractions()
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    fun resolveInteractions(part: NativePopoverPart): NativeInteractions? {
        return if (customizationOwner != null) {
            customizationOwner.resolveInteractions(part)
        } else {
            currentInteractions.resolve(part)
        }
    }
    @Composable
    fun resolveStyle(state: NativePopoverPartState): Modifier {
        return customizationOwner?.resolveStyle?.invoke(state)
            ?: style.resolve(state.part)?.resolve(state)
            ?: Modifier
    }
    fun inspectionPart(part: NativePopoverPart): String? {
        return if (customizationOwner != null) {
            customizationOwner.inspectionPart(part)
        } else {
            nativeInspectionPartName(part)
        }
    }
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativePopoverPart.Trigger) }
    val panelDispatcher = remember { NativePartInteractionDispatcher(NativePopoverPart.Panel) }
    triggerDispatcher.enabled = hasCustomization && !disabled
    triggerDispatcher.resolveInteractions = ::resolveInteractions
    panelDispatcher.enabled = hasCustomization && !disabled
    panelDispatcher.resolveInteractions = ::resolveInteractions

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

    LaunchedEffect(resolvedTrigger) {
        triggerHovered = false
        panelHovered = false
        clearPendingJobs()
    }

    LaunchedEffect(triggerFocused, hasCustomization) {
        if (triggerFocusInitialized) {
            if (hasCustomization) resolveInteractions(NativePopoverPart.Trigger)?.onFocusChange?.invoke(triggerFocused)
        } else {
            triggerFocusInitialized = true
        }
    }

    fun toggleFromPointerTrigger() {
        val builtIn = {
            if (resolvedTrigger == NativePopoverTrigger.Click && !positionManually) {
                setShow(!mergedShow)
            }
        }
        if (hasCustomization) {
            triggerDispatcher.performPointerClick(NativePopoverPart.Trigger, builtIn)
        } else {
            builtIn()
        }
    }

    fun toggleFromKeyboardTrigger() {
        val builtIn = {
            if (resolvedTrigger == NativePopoverTrigger.Click && !positionManually) {
                setShow(!mergedShow)
            }
        }
        if (hasCustomization) {
            triggerDispatcher.performClick(NativePopoverPart.Trigger, builtIn)
        } else {
            builtIn()
        }
    }

    val clickTrigger = resolvedTrigger == NativePopoverTrigger.Click && !positionManually
    val triggerModifier = when {
        positionManually -> Modifier
        resolvedTrigger == NativePopoverTrigger.Hover -> Modifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                requestHoverShow()
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                requestHoverHide()
            }
        resolvedTrigger == NativePopoverTrigger.Click -> Modifier
            .then(
                rememberNativeClickTriggerModifier(
                    enabled = !disabled,
                    onActivate = ::toggleFromKeyboardTrigger,
                ),
            )
        resolvedTrigger == NativePopoverTrigger.Focus -> Modifier
            .onFocusChanged { focusState ->
                setShow(focusState.isFocused || focusState.hasFocus)
            }
            .focusable()
        else -> Modifier
    }
        .onSizeChanged { triggerWidthPx = it.width }
        .onFocusChanged { triggerFocused = it.isFocused || it.hasFocus }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            triggerHovered = true
            if (hasCustomization) resolveInteractions(NativePopoverPart.Trigger)?.onHoverChange?.invoke(true)
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            triggerHovered = false
            if (hasCustomization) resolveInteractions(NativePopoverPart.Trigger)?.onHoverChange?.invoke(false)
        }
        .nativeOnPointerEvent(PointerEventType.Release) { toggleFromPointerTrigger() }

    val panelHoverModifier = if (
        resolvedTrigger == NativePopoverTrigger.Hover && keepAliveOnHover && !positionManually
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
        IntRect(x, y, x + 1, y + 1)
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

    val dismissesOnOutsideClick = nativePopoverDismissesOnOutsideClick(resolvedTrigger)
    fun dismissFromOutside() {
        onClickOutside?.invoke()
        if (dismissesOnOutsideClick) setShow(false)
    }
    val resolvedPlacement = resolvedPopupPlacement.toNativePopoverPlacement()
    val triggerState = nativePopoverPartState(
        part = NativePopoverPart.Trigger,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = triggerHovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = triggerFocused,
        expanded = mergedShow,
        raw = raw,
    )
    val panelState = nativePopoverPartState(
        part = NativePopoverPart.Panel,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = panelHovered,
        pressed = panelDispatcher.pressedPart != null,
        expanded = mergedShow,
        raw = raw,
    )
    val arrowState = nativePopoverPartState(
        part = NativePopoverPart.Arrow,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = arrowHovered,
        pressed = panelDispatcher.pressedPart == NativePopoverPart.Arrow,
        expanded = mergedShow,
        raw = raw,
    )
    val headerState = nativePopoverPartState(
        part = NativePopoverPart.Header,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = headerHovered,
        pressed = panelDispatcher.pressedPart == NativePopoverPart.Header,
        expanded = mergedShow,
        raw = raw,
    )
    val contentState = nativePopoverPartState(
        part = NativePopoverPart.Content,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = contentHovered,
        pressed = panelDispatcher.pressedPart == NativePopoverPart.Content,
        expanded = mergedShow,
        raw = raw,
    )
    val footerState = nativePopoverPartState(
        part = NativePopoverPart.Footer,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = footerHovered,
        pressed = panelDispatcher.pressedPart == NativePopoverPart.Footer,
        expanded = mergedShow,
        raw = raw,
    )
    val triggerStyleModifier = resolveStyle(triggerState)
    val panelStyleModifier = resolveStyle(panelState)
    val arrowStyleModifier = resolveStyle(arrowState)
    val headerStyleModifier = resolveStyle(headerState)
    val contentStyleModifier = resolveStyle(contentState)
    val footerStyleModifier = resolveStyle(footerState)
    val triggerInspectionPart = inspectionPart(NativePopoverPart.Trigger) ?: "trigger"
    val triggerInspectionProperties = buildMap {
        put("trigger", nativeInspectionChoice(trigger))
        put("placement", nativeInspectionChoice(placement))
        put("resolvedPlacement", nativeInspectionChoice(resolvedPlacement))
        put("expanded", nativeInspectionBoolean(mergedShow))
        put("raw", nativeInspectionBoolean(raw))
        putAll(customizationOwner?.triggerProperties?.invoke().orEmpty())
    }

    NativeComponentInspection(
        component = componentName,
        modifier = modifier,
        part = triggerInspectionPart,
        state = triggerState.state,
        properties = triggerInspectionProperties,
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .then(triggerModifier)
            .then(triggerStyleModifier)
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(triggerDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(triggerDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            ),
    ) {
        if (clickTrigger && !disabled) {
            NativeClickTriggerActivationScope(onActivate = ::toggleFromKeyboardTrigger) {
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
            onDismissRequest = ::dismissFromOutside,
            exitDurationMillis = if (animated) NativePopoverTransitionMillis else 0,
            hiddenScale = NativePopoverHiddenScale,
        ) { motion ->
            NativePopoverPanel(
                componentName = componentName,
                inspectionPart = ::inspectionPart,
                placement = resolvedPlacement,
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
                panelState = panelState,
                arrowState = arrowState,
                headerState = headerState,
                contentState = contentState,
                footerState = footerState,
                panelDispatcher = panelDispatcher,
                hasCustomization = hasCustomization,
                customizationScope = customizationScope,
                touchSlop = touchSlop,
                resolveInteractions = ::resolveInteractions,
                onShadowInsetClick = if (dismissesOnOutsideClick || onClickOutside != null) {
                    ::dismissFromOutside
                } else {
                    null
                },
                onPanelHoverChange = { panelHovered = it },
                onArrowHoverChange = { arrowHovered = it },
                onHeaderHoverChange = { headerHovered = it },
                onContentHoverChange = { contentHovered = it },
                onFooterHoverChange = { footerHovered = it },
                panelStyleModifier = panelStyleModifier,
                arrowStyleModifier = arrowStyleModifier,
                headerStyleModifier = headerStyleModifier,
                contentStyleModifier = contentStyleModifier,
                footerStyleModifier = footerStyleModifier,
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
}

@Composable
private fun NativePopoverPanel(
    componentName: String,
    inspectionPart: (NativePopoverPart) -> String?,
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
    panelState: NativePopoverPartState,
    arrowState: NativePopoverPartState,
    headerState: NativePopoverPartState,
    contentState: NativePopoverPartState,
    footerState: NativePopoverPartState,
    panelDispatcher: NativePartInteractionDispatcher<NativePopoverPart>,
    hasCustomization: Boolean,
    customizationScope: kotlinx.coroutines.CoroutineScope,
    touchSlop: Float,
    resolveInteractions: (NativePopoverPart) -> NativeInteractions?,
    onShadowInsetClick: (() -> Unit)?,
    onPanelHoverChange: (Boolean) -> Unit,
    onArrowHoverChange: (Boolean) -> Unit,
    onHeaderHoverChange: (Boolean) -> Unit,
    onContentHoverChange: (Boolean) -> Unit,
    onFooterHoverChange: (Boolean) -> Unit,
    panelStyleModifier: Modifier,
    arrowStyleModifier: Modifier,
    headerStyleModifier: Modifier,
    contentStyleModifier: Modifier,
    footerStyleModifier: Modifier,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val side = placement.side()
    val density = LocalDensity.current
    val shadowInsetPx = with(density) { NativePopoverShadowInset.toPx() }
    var popupSize by remember { mutableStateOf(IntSize.Zero) }
    val body: @Composable () -> Unit = {
        NativePopoverBody(
            componentName = componentName,
            inspectionPart = inspectionPart,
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
            headerState = headerState,
            contentState = contentState,
            footerState = footerState,
            panelDispatcher = panelDispatcher,
            hasCustomization = hasCustomization,
            headerStyleModifier = headerStyleModifier,
            contentStyleModifier = contentStyleModifier,
            footerStyleModifier = footerStyleModifier,
            onHeaderHoverChange = onHeaderHoverChange,
            onContentHoverChange = onContentHoverChange,
            onFooterHoverChange = onFooterHoverChange,
            content = content,
        )
    }
    val arrow: @Composable () -> Unit = {
        if (showArrow) {
            NativePopoverArrow(
                placement = placement,
                tokens = tokens,
                modifier = nativeTrackedPartModifier(
                    modifier = placement.arrowModifier(tokens, arrowPointToCenter)
                        .then(arrowStyleModifier)
                        .then(
                            inspectionPart(NativePopoverPart.Arrow)?.let { partName ->
                                Modifier.nativePartInspection(
                                    component = componentName,
                                    part = partName,
                                    state = arrowState.state,
                                )
                            } ?: Modifier,
                        ),
                    dispatcher = panelDispatcher,
                    part = NativePopoverPart.Arrow,
                    enabled = hasCustomization,
                    hovered = arrowState.hovered,
                    onHoverChange = onArrowHoverChange,
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { popupSize = it }
            .then(
                if (onShadowInsetClick != null) {
                    Modifier.nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Initial) { event ->
                        val position = event.changes.firstOrNull()?.position ?: return@nativeOnPointerEvent
                        if (nativePopoverPointerHitsShadowInset(position, popupSize, shadowInsetPx)) {
                            onShadowInsetClick()
                        }
                    }
                } else {
                    Modifier
                },
            )
            .padding(NativePopoverShadowInset)
            .then(panelStyleModifier)
            .then(
                inspectionPart(NativePopoverPart.Panel)?.let { partName ->
                    Modifier.nativePartInspection(
                        component = componentName,
                        part = partName,
                        state = panelState.state,
                        properties = nativeInspectionProperties(
                            "placement" to nativeInspectionChoice(panelState.placement),
                        ),
                    )
                } ?: Modifier,
            )
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(panelDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(panelDispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            panelDispatcher.performPointerClick(NativePopoverPart.Panel) {}
                        }
                } else {
                    Modifier
                },
            )
            .nativeOnPointerEvent(PointerEventType.Enter) {
                onPanelHoverChange(true)
                if (hasCustomization) resolveInteractions(NativePopoverPart.Panel)?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                onPanelHoverChange(false)
                if (hasCustomization) resolveInteractions(NativePopoverPart.Panel)?.onHoverChange?.invoke(false)
            },
    ) {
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

internal fun nativePopoverPointerHitsShadowInset(
    position: Offset,
    popupSize: IntSize,
    shadowInsetPx: Float,
): Boolean {
    if (popupSize == IntSize.Zero || shadowInsetPx <= 0f) return false
    return position.x < shadowInsetPx ||
        position.y < shadowInsetPx ||
        position.x >= popupSize.width - shadowInsetPx ||
        position.y >= popupSize.height - shadowInsetPx
}

@Composable
private fun NativePopoverBody(
    componentName: String,
    inspectionPart: (NativePopoverPart) -> String?,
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
    headerState: NativePopoverPartState,
    contentState: NativePopoverPartState,
    footerState: NativePopoverPartState,
    panelDispatcher: NativePartInteractionDispatcher<NativePopoverPart>,
    hasCustomization: Boolean,
    headerStyleModifier: Modifier,
    contentStyleModifier: Modifier,
    footerStyleModifier: Modifier,
    onHeaderHoverChange: (Boolean) -> Unit,
    onContentHoverChange: (Boolean) -> Unit,
    onFooterHoverChange: (Boolean) -> Unit,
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
        val rawContentModifier = sizeModifier
            .then(shadowModifier)
            .then(contentStyleModifier)
            .then(
                inspectionPart(NativePopoverPart.Content)?.let { partName ->
                    Modifier.nativePartInspection(
                        component = componentName,
                        part = partName,
                        state = contentState.state,
                    )
                } ?: Modifier,
            )
        Box(
            modifier = nativeTrackedPartModifier(
                modifier = rawContentModifier,
                dispatcher = panelDispatcher,
                part = NativePopoverPart.Content,
                enabled = hasCustomization,
                hovered = contentState.hovered,
                onHoverChange = onContentHoverChange,
            ),
        ) {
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
                        modifier = nativeTrackedPartModifier(
                            modifier = headerStyleModifier.then(
                                inspectionPart(NativePopoverPart.Header)?.let { partName ->
                                    Modifier.nativePartInspection(
                                        component = componentName,
                                        part = partName,
                                        state = headerState.state,
                                    )
                                } ?: Modifier,
                            ),
                            dispatcher = panelDispatcher,
                            part = NativePopoverPart.Header,
                            enabled = hasCustomization,
                            hovered = headerState.hovered,
                            onHoverChange = onHeaderHoverChange,
                        ),
                        content = header,
                    )
                }
                val contentBlock: @Composable ColumnScope.() -> Unit = {
                    NativePopoverContent(
                        padding = contentPadding ?: tokens.defaultPadding(),
                        fillWidth = fillSlotWidth,
                        modifier = nativeTrackedPartModifier(
                            modifier = contentStyleModifier.then(
                                inspectionPart(NativePopoverPart.Content)?.let { partName ->
                                    Modifier.nativePartInspection(
                                        component = componentName,
                                        part = partName,
                                        state = contentState.state,
                                    )
                                } ?: Modifier,
                            ),
                            dispatcher = panelDispatcher,
                            part = NativePopoverPart.Content,
                            enabled = hasCustomization,
                            hovered = contentState.hovered,
                            onHoverChange = onContentHoverChange,
                        ),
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
                        modifier = nativeTrackedPartModifier(
                            modifier = footerStyleModifier.then(
                                inspectionPart(NativePopoverPart.Footer)?.let { partName ->
                                    Modifier.nativePartInspection(
                                        component = componentName,
                                        part = partName,
                                        state = footerState.state,
                                    )
                                } ?: Modifier,
                            ),
                            dispatcher = panelDispatcher,
                            part = NativePopoverPart.Footer,
                            enabled = hasCustomization,
                            hovered = footerState.hovered,
                            onHoverChange = onFooterHoverChange,
                        ),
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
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
