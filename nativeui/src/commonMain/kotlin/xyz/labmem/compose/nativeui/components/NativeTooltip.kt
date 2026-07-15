@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.NativeTooltipTokens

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

/** Stable public anatomy exposed by [NativeTooltip]. */
enum class NativeTooltipPart {
    Trigger,
    Panel,
    Arrow,
    Content,
}

/** Tooltip part state including the currently resolved popup placement. */
@Stable
data class NativeTooltipPartState(
    val part: NativeTooltipPart,
    val state: NativePartState,
    val placement: NativeTooltipPlacement,
) {
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Tooltip part's visual modifier. */
@Stable
fun interface NativeTooltipPartStyle {
    @Composable
    fun resolve(state: NativeTooltipPartState): Modifier
}

/** Per-instance visual overrides for Tooltip's public anatomy. */
@Immutable
data class NativeTooltipStyle(
    val trigger: NativeTooltipPartStyle? = null,
    val panel: NativeTooltipPartStyle? = null,
    val arrow: NativeTooltipPartStyle? = null,
    val content: NativeTooltipPartStyle? = null,
)

/** Semantic handlers for Tooltip trigger and popup parts. */
@Immutable
data class NativeTooltipInteractions(
    val trigger: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val arrow: NativeInteractions? = null,
    val content: NativeInteractions? = null,
)

internal fun NativeTooltipStyle.resolve(part: NativeTooltipPart): NativeTooltipPartStyle? = when (part) {
    NativeTooltipPart.Trigger -> trigger
    NativeTooltipPart.Panel -> panel
    NativeTooltipPart.Arrow -> arrow
    NativeTooltipPart.Content -> content
}

internal fun NativeTooltipInteractions.resolve(part: NativeTooltipPart): NativeInteractions? = when (part) {
    NativeTooltipPart.Trigger -> trigger
    NativeTooltipPart.Panel -> panel
    NativeTooltipPart.Arrow -> arrow
    NativeTooltipPart.Content -> content
}

internal fun nativeTooltipPartState(
    part: NativeTooltipPart,
    placement: NativeTooltipPlacement,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    expanded: Boolean = false,
): NativeTooltipPartState = NativeTooltipPartState(
    part = part,
    placement = placement,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        expanded = expanded,
    ),
)

internal fun nativeTooltipTriggerForCapabilities(
    trigger: NativeTooltipTrigger,
    supportsMouseHover: Boolean,
): NativeTooltipTrigger {
    return if (trigger == NativeTooltipTrigger.Hover && !supportsMouseHover) {
        NativeTooltipTrigger.Click
    } else {
        trigger
    }
}

internal fun nativeTooltipDismissesOnOutsideClick(trigger: NativeTooltipTrigger): Boolean {
    return trigger == NativeTooltipTrigger.Click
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
    defaultShow: Boolean = false,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    delayMillis: Int = NativeTooltipDefaultDelayMillis,
    durationMillis: Int = NativeTooltipDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    style: NativeTooltipStyle = NativeTooltipStyle(),
    interactions: NativeTooltipInteractions = NativeTooltipInteractions(),
    content: @Composable () -> Unit,
) {
    NativeTooltip(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        arrow = arrow,
        maxWidth = maxWidth,
        delayMillis = delayMillis,
        durationMillis = durationMillis,
        keepAliveOnHover = keepAliveOnHover,
        flip = flip,
        animated = animated,
        x = x,
        y = y,
        controller = controller,
        onShowChange = onShowChange,
        onClickOutside = onClickOutside,
        style = style,
        interactions = interactions,
        tooltip = {
            Text(text = tooltip)
        },
        content = content,
    )
}

@Composable
fun NativeTooltip(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativeTooltipTrigger = NativeTooltipTrigger.Hover,
    placement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    arrow: Boolean = true,
    maxWidth: Dp = 480.dp,
    delayMillis: Int = NativeTooltipDefaultDelayMillis,
    durationMillis: Int = NativeTooltipDefaultDurationMillis,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    style: NativeTooltipStyle = NativeTooltipStyle(),
    interactions: NativeTooltipInteractions = NativeTooltipInteractions(),
    tooltip: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.tooltip
    val density = LocalDensity.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val resolvedTrigger = nativeTooltipTriggerForCapabilities(trigger, supportsMouseHover)
    val scope = rememberCoroutineScope()
    var innerShow by remember { mutableStateOf(defaultShow) }
    var triggerHovered by remember { mutableStateOf(false) }
    var panelHovered by remember { mutableStateOf(false) }
    var triggerFocused by remember { mutableStateOf(false) }
    var triggerFocusInitialized by remember { mutableStateOf(false) }
    var arrowHovered by remember { mutableStateOf(false) }
    var contentHovered by remember { mutableStateOf(false) }
    var showJob by remember { mutableStateOf<Job?>(null) }
    var hideJob by remember { mutableStateOf<Job?>(null) }
    var positionVersion by remember { mutableIntStateOf(0) }
    val requestedPopupPlacement = placement.toNativePopupPlacement()
    var resolvedPopupPlacement by remember(requestedPopupPlacement) { mutableStateOf(requestedPopupPlacement) }
    val mergedShow = show ?: innerShow
    val positionManually = x != null && y != null
    val hasCustomization = style != NativeTooltipStyle() || interactions != NativeTooltipInteractions()
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeTooltipPart.Trigger) }
    val panelDispatcher = remember { NativePartInteractionDispatcher(NativeTooltipPart.Panel) }
    triggerDispatcher.enabled = hasCustomization && !disabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    panelDispatcher.enabled = hasCustomization && !disabled
    panelDispatcher.resolveInteractions = currentInteractions::resolve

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

    fun setInternalShow(next: Boolean) {
        if (show == null) innerShow = next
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

    LaunchedEffect(disabled) {
        if (disabled) {
            clearPendingJobs()
            if (show == null) innerShow = false
            if (mergedShow) onShowChange?.invoke(false)
        }
    }

    LaunchedEffect(resolvedTrigger) {
        triggerHovered = false
        panelHovered = false
        clearPendingJobs()
    }

    LaunchedEffect(triggerFocused, hasCustomization) {
        if (triggerFocusInitialized) {
            if (hasCustomization) currentInteractions.trigger?.onFocusChange?.invoke(triggerFocused)
        } else {
            triggerFocusInitialized = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { clearPendingJobs() }
    }

    fun toggleFromPointerTrigger() {
        val builtIn = {
            if (resolvedTrigger == NativeTooltipTrigger.Click && !positionManually) {
                setShow(!mergedShow)
            }
        }
        if (hasCustomization) {
            triggerDispatcher.performPointerClick(NativeTooltipPart.Trigger, builtIn)
        } else {
            builtIn()
        }
    }

    fun toggleFromKeyboardTrigger() {
        val builtIn = {
            if (resolvedTrigger == NativeTooltipTrigger.Click && !positionManually) {
                setShow(!mergedShow)
            }
        }
        if (hasCustomization) {
            triggerDispatcher.performClick(NativeTooltipPart.Trigger, builtIn)
        } else {
            builtIn()
        }
    }

    val clickTrigger = resolvedTrigger == NativeTooltipTrigger.Click && !positionManually
    val triggerModifier = when {
        positionManually -> Modifier
        resolvedTrigger == NativeTooltipTrigger.Hover -> Modifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                requestHoverShow()
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                requestHoverHide()
            }
        resolvedTrigger == NativeTooltipTrigger.Click -> Modifier
            .then(
                rememberNativeClickTriggerModifier(
                    enabled = !disabled,
                    onActivate = ::toggleFromKeyboardTrigger,
                ),
            )
        resolvedTrigger == NativeTooltipTrigger.Focus -> Modifier
            .onFocusChanged { focusState ->
                setShow(focusState.isFocused || focusState.hasFocus)
            }
            .focusable()
        else -> Modifier
    }
        .onFocusChanged { triggerFocused = it.isFocused || it.hasFocus }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            triggerHovered = true
            if (hasCustomization) currentInteractions.trigger?.onHoverChange?.invoke(true)
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            triggerHovered = false
            if (hasCustomization) currentInteractions.trigger?.onHoverChange?.invoke(false)
        }
        .nativeOnPointerEvent(PointerEventType.Release) { toggleFromPointerTrigger() }
    val panelHoverModifier = if (
        resolvedTrigger == NativeTooltipTrigger.Hover && keepAliveOnHover && !positionManually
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
    val popupGapPx = with(density) {
        (if (arrow) tokens.spaceArrow else tokens.space).roundToPx()
    }
    val absoluteAnchorBounds = if (positionManually) {
        IntRect(x, y, x + 1, y + 1)
    } else {
        null
    }
    val popupPositionProvider = remember(
        requestedPopupPlacement,
        popupGapPx,
        flip,
        absoluteAnchorBounds,
        positionVersion,
    ) {
        NativeTooltipPositionProvider(
            placement = placement,
            gap = popupGapPx,
            flip = flip,
            absoluteAnchorBounds = absoluteAnchorBounds,
            onResolvedPlacement = { resolvedPopupPlacement = it },
        )
    }
    val dismissesOnOutsideClick = nativeTooltipDismissesOnOutsideClick(resolvedTrigger)

    val resolvedPlacement = resolvedPopupPlacement.toNativeTooltipPlacement()
    val triggerState = nativeTooltipPartState(
        part = NativeTooltipPart.Trigger,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = triggerHovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = triggerFocused,
        expanded = mergedShow,
    )
    val panelState = nativeTooltipPartState(
        part = NativeTooltipPart.Panel,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = panelHovered,
        pressed = panelDispatcher.pressedPart != null,
        expanded = mergedShow,
    )
    val arrowState = nativeTooltipPartState(
        part = NativeTooltipPart.Arrow,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = arrowHovered,
        pressed = panelDispatcher.pressedPart == NativeTooltipPart.Arrow,
        expanded = mergedShow,
    )
    val contentState = nativeTooltipPartState(
        part = NativeTooltipPart.Content,
        placement = resolvedPlacement,
        disabled = disabled,
        hovered = contentHovered,
        pressed = panelDispatcher.pressedPart == NativeTooltipPart.Content,
        expanded = mergedShow,
    )
    val triggerStyleModifier = style.trigger?.resolve(triggerState) ?: Modifier
    val panelStyleModifier = style.panel?.resolve(panelState) ?: Modifier
    val arrowStyleModifier = style.arrow?.resolve(arrowState) ?: Modifier
    val contentStyleModifier = style.content?.resolve(contentState) ?: Modifier

    NativeComponentInspection(
        component = "NativeTooltip",
        modifier = modifier,
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "trigger" to nativeInspectionChoice(trigger),
            "placement" to nativeInspectionChoice(placement),
            "resolvedPlacement" to nativeInspectionChoice(resolvedPlacement),
            "expanded" to nativeInspectionBoolean(mergedShow),
            "arrow" to nativeInspectionBoolean(arrow),
        ),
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
            onDismissRequest = {
                onClickOutside?.invoke()
                if (dismissesOnOutsideClick) setShow(false)
            },
            exitDurationMillis = if (animated) NativeTooltipTransitionMillis else 0,
            hiddenScale = NativeTooltipHiddenScale,
        ) { motion ->
            NativeTooltipPanel(
                tokens = tokens,
                placement = resolvedPlacement,
                arrow = arrow,
                maxWidth = maxWidth,
                panelState = panelState,
                arrowState = arrowState,
                contentState = contentState,
                panelDispatcher = panelDispatcher,
                hasCustomization = hasCustomization,
                customizationScope = customizationScope,
                touchSlop = touchSlop,
                interactions = interactions,
                onPanelHoverChange = { panelHovered = it },
                onArrowHoverChange = { arrowHovered = it },
                onContentHoverChange = { contentHovered = it },
                panelStyleModifier = panelStyleModifier,
                arrowStyleModifier = arrowStyleModifier,
                contentStyleModifier = contentStyleModifier,
                modifier = panelHoverModifier
                    .nativeOverlayScaleLayer(
                        motion = motion,
                        transformOrigin = nativePopupTransformOrigin(resolvedPopupPlacement),
                        fadeSurface = true,
                    ),
                content = tooltip,
            )
        }
    }
    }
}

@Composable
private fun NativeTooltipPanel(
    tokens: NativeTooltipTokens,
    placement: NativeTooltipPlacement,
    arrow: Boolean,
    maxWidth: Dp,
    panelState: NativeTooltipPartState,
    arrowState: NativeTooltipPartState,
    contentState: NativeTooltipPartState,
    panelDispatcher: NativePartInteractionDispatcher<NativeTooltipPart>,
    hasCustomization: Boolean,
    customizationScope: kotlinx.coroutines.CoroutineScope,
    touchSlop: Float,
    interactions: NativeTooltipInteractions,
    onPanelHoverChange: (Boolean) -> Unit,
    onArrowHoverChange: (Boolean) -> Unit,
    onContentHoverChange: (Boolean) -> Unit,
    panelStyleModifier: Modifier,
    arrowStyleModifier: Modifier,
    contentStyleModifier: Modifier,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val panelColor = tokens.color
    val shape = RoundedCornerShape(tokens.borderRadius)
    val side = placement.side()
    val body: @Composable () -> Unit = {
        CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
            ProvideTextStyle(
                value = TextStyle(
                    color = tokens.textColor,
                    fontSize = tokens.fontSize,
                    lineHeight = tokens.lineHeight,
                ),
            ) {
                Box(
                    modifier = nativeTrackedPartModifier(
                        modifier = Modifier
                        .widthIn(max = maxWidth)
                        .nativePopoverBoxShadow(
                            radius = tokens.borderRadius,
                            color = tokens.boxShadow,
                        )
                        .background(panelColor, shape)
                        .padding(
                            horizontal = tokens.paddingHorizontal,
                            vertical = tokens.paddingVertical,
                        )
                        .then(contentStyleModifier)
                        .nativePartInspection(
                            component = "NativeTooltip",
                            part = "content",
                            state = contentState.state,
                        ),
                        dispatcher = panelDispatcher,
                        part = NativeTooltipPart.Content,
                        enabled = hasCustomization,
                        hovered = contentState.hovered,
                        onHoverChange = onContentHoverChange,
                    ),
                ) {
                    content()
                }
            }
        }
    }
    val arrowView: @Composable () -> Unit = {
        if (arrow) {
            NativeTooltipArrow(
                placement = placement,
                color = panelColor,
                height = tokens.arrowHeight,
                modifier = nativeTrackedPartModifier(
                    modifier = arrowStyleModifier.nativePartInspection(
                        component = "NativeTooltip",
                        part = "arrow",
                        state = arrowState.state,
                    ),
                    dispatcher = panelDispatcher,
                    part = NativeTooltipPart.Arrow,
                    enabled = hasCustomization,
                    hovered = arrowState.hovered,
                    onHoverChange = onArrowHoverChange,
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .then(panelStyleModifier)
            .nativePartInspection(
                component = "NativeTooltip",
                part = "panel",
                state = panelState.state,
                properties = nativeInspectionProperties(
                    "placement" to nativeInspectionChoice(panelState.placement),
                ),
            )
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(panelDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(panelDispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            panelDispatcher.performPointerClick(NativeTooltipPart.Panel) {}
                        }
                } else {
                    Modifier
                },
            )
            .nativeOnPointerEvent(PointerEventType.Enter) {
                onPanelHoverChange(true)
                if (hasCustomization) interactions.panel?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                onPanelHoverChange(false)
                if (hasCustomization) interactions.panel?.onHoverChange?.invoke(false)
            },
    ) {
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
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val side = placement.side()
    val sizeModifier = when (side) {
        NativeTooltipSide.Top,
        NativeTooltipSide.Bottom -> Modifier.size(height * 2, height)
        NativeTooltipSide.Left,
        NativeTooltipSide.Right -> Modifier.size(height, height * 2)
    }
    Canvas(modifier = modifier.then(sizeModifier)) {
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
    val flip: Boolean = true,
    val absoluteAnchorBounds: IntRect? = null,
    val onResolvedPlacement: (NativePopupPlacement) -> Unit,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gap,
        marginPx = margin,
        absoluteAnchorBounds = absoluteAnchorBounds,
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
