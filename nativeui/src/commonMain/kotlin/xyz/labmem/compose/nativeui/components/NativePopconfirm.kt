package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * Compose mapping of Naive UI's positive-button-props / negative-button-props.
 * For uncommon Button props, replace the whole action area with the action slot.
 * @author ltty
 */
data class NativePopconfirmButtonProps(
    val type: NativeButtonType? = null,
    val tone: NativeButtonTone = NativeButtonTone.Default,
    val level: NativeButtonLevel = NativeButtonLevel.Solid,
    val secondary: Boolean = false,
    val tertiary: Boolean = false,
    val quaternary: Boolean = false,
    val ghost: Boolean = false,
    val textMode: Boolean = false,
    val disabled: Boolean = false,
    val loading: Boolean = false,
    val bordered: Boolean? = null,
    val strong: Boolean? = null,
)

/** Stable public anatomy exposed by [NativePopconfirm]. */
enum class NativePopconfirmPart {
    Trigger,
    Panel,
    Icon,
    Content,
    Action,
    PositiveButton,
    NegativeButton,
}

/** Popconfirm part state including the currently running default action. */
@Stable
data class NativePopconfirmPartState(
    val part: NativePopconfirmPart,
    val state: NativePartState,
    val activeAction: NativePopconfirmPart? = null,
) {
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Popconfirm part's visual modifier. */
@Stable
fun interface NativePopconfirmPartStyle {
    @Composable
    fun resolve(state: NativePopconfirmPartState): Modifier
}

/** Per-instance visual overrides for Popconfirm's public anatomy. */
@Immutable
data class NativePopconfirmStyle(
    val trigger: NativePopconfirmPartStyle? = null,
    val panel: NativePopconfirmPartStyle? = null,
    val icon: NativePopconfirmPartStyle? = null,
    val content: NativePopconfirmPartStyle? = null,
    val action: NativePopconfirmPartStyle? = null,
    val positiveButton: NativePopconfirmPartStyle? = null,
    val negativeButton: NativePopconfirmPartStyle? = null,
)

/** Semantic handlers for Popconfirm trigger, panel and action parts. */
@Immutable
data class NativePopconfirmInteractions(
    val trigger: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val action: NativeInteractions? = null,
    val positiveButton: NativeInteractions? = null,
    val negativeButton: NativeInteractions? = null,
)

internal fun NativePopconfirmStyle.resolve(part: NativePopconfirmPart): NativePopconfirmPartStyle? = when (part) {
    NativePopconfirmPart.Trigger -> trigger
    NativePopconfirmPart.Panel -> panel
    NativePopconfirmPart.Icon -> icon
    NativePopconfirmPart.Content -> content
    NativePopconfirmPart.Action -> action
    NativePopconfirmPart.PositiveButton -> positiveButton
    NativePopconfirmPart.NegativeButton -> negativeButton
}

internal fun NativePopconfirmInteractions.resolve(part: NativePopconfirmPart): NativeInteractions? = when (part) {
    NativePopconfirmPart.Trigger -> trigger
    NativePopconfirmPart.Panel -> panel
    NativePopconfirmPart.Icon -> icon
    NativePopconfirmPart.Content -> content
    NativePopconfirmPart.Action -> action
    NativePopconfirmPart.PositiveButton -> positiveButton
    NativePopconfirmPart.NegativeButton -> negativeButton
}

internal fun nativePopconfirmPartState(
    part: NativePopconfirmPart,
    disabled: Boolean,
    expanded: Boolean,
    activeAction: NativePopconfirmPart? = null,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
): NativePopconfirmPartState = NativePopconfirmPartState(
    part = part,
    activeAction = activeAction,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        loading = activeAction == part,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        expanded = expanded,
    ),
)

// Naive UI closes for every callback result except the literal false value.
internal fun nativePopconfirmShouldClose(result: Any?): Boolean = result != false

internal fun nativePopconfirmResolveActionText(value: String?, fallback: String): String? {
    return when (value) {
        null -> null
        "" -> fallback
        else -> value
    }
}

internal enum class NativePopconfirmAction {
    Positive,
    Negative,
}

/**
 * Keeps asynchronous default actions bound to one visible Popconfirm session.
 * A completed action from a closed session must never affect a later reopen.
 */
internal class NativePopconfirmActionSession {
    var activeAction: NativePopconfirmAction? by mutableStateOf(null)
        private set

    private var sessionOpen = false
    private var nextToken = 0L
    private var activeToken: Long? = null

    fun open() {
        if (!sessionOpen) {
            sessionOpen = true
            activeAction = null
            activeToken = null
        }
    }

    fun invalidate() {
        sessionOpen = false
        activeAction = null
        activeToken = null
    }

    fun begin(action: NativePopconfirmAction): Long? {
        if (!sessionOpen || activeAction != null) return null
        val token = ++nextToken
        activeAction = action
        activeToken = token
        return token
    }

    fun isCurrent(token: Long): Boolean {
        return sessionOpen && activeToken == token
    }

    fun finish(token: Long) {
        if (activeToken == token) {
            activeAction = null
            activeToken = null
        }
    }
}

@Composable
fun NativePopconfirm(
    text: String,
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Click,
    placement: NativePopoverPlacement = NativePopoverPlacement.Top,
    positiveText: String? = NativeThemeDefaults.locale.t("popconfirm.positiveText", fallback = "确认"),
    negativeText: String? = NativeThemeDefaults.locale.t("popconfirm.negativeText", fallback = "取消"),
    showIcon: Boolean = true,
    positiveButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(type = NativeButtonType.Primary),
    negativeButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(),
    showArrow: Boolean = true,
    overlap: Boolean = false,
    arrowPointToCenter: Boolean = false,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    width: Dp? = null,
    widthMode: NativePopoverWidthMode = NativePopoverWidthMode.Content,
    minWidth: Dp? = null,
    maxWidth: Dp? = 480.dp,
    maxHeight: Dp? = null,
    contentPadding: PaddingValues? = null,
    scrollable: Boolean = false,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onPositiveClick: (() -> Any?)? = null,
    onNegativeClick: (() -> Any?)? = null,
    onPositiveClickAsync: (suspend () -> Any?)? = null,
    onNegativeClickAsync: (suspend () -> Any?)? = null,
    icon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    style: NativePopconfirmStyle = NativePopconfirmStyle(),
    interactions: NativePopconfirmInteractions = NativePopconfirmInteractions(),
    content: @Composable () -> Unit,
) {
    NativePopconfirm(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        positiveText = positiveText,
        negativeText = negativeText,
        showIcon = showIcon,
        positiveButtonProps = positiveButtonProps,
        negativeButtonProps = negativeButtonProps,
        showArrow = showArrow,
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
        scrollable = scrollable,
        x = x,
        y = y,
        controller = controller,
        onUpdateShow = onUpdateShow,
        onClickOutside = onClickOutside,
        onPositiveClick = onPositiveClick,
        onNegativeClick = onNegativeClick,
        onPositiveClickAsync = onPositiveClickAsync,
        onNegativeClickAsync = onNegativeClickAsync,
        icon = icon,
        action = action,
        style = style,
        interactions = interactions,
        popconfirm = { Text(text) },
        content = content,
    )
}

@Composable
fun NativePopconfirm(
    modifier: Modifier = Modifier,
    disabled: Boolean = false,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    trigger: NativePopoverTrigger = NativePopoverTrigger.Click,
    placement: NativePopoverPlacement = NativePopoverPlacement.Top,
    positiveText: String? = NativeThemeDefaults.locale.t("popconfirm.positiveText", fallback = "确认"),
    negativeText: String? = NativeThemeDefaults.locale.t("popconfirm.negativeText", fallback = "取消"),
    showIcon: Boolean = true,
    positiveButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(type = NativeButtonType.Primary),
    negativeButtonProps: NativePopconfirmButtonProps = NativePopconfirmButtonProps(),
    showArrow: Boolean = true,
    overlap: Boolean = false,
    arrowPointToCenter: Boolean = false,
    delayMillis: Int = 100,
    durationMillis: Int = 100,
    keepAliveOnHover: Boolean = true,
    flip: Boolean = true,
    animated: Boolean = true,
    width: Dp? = null,
    widthMode: NativePopoverWidthMode = NativePopoverWidthMode.Content,
    minWidth: Dp? = null,
    maxWidth: Dp? = 480.dp,
    maxHeight: Dp? = null,
    contentPadding: PaddingValues? = null,
    scrollable: Boolean = false,
    x: Int? = null,
    y: Int? = null,
    controller: NativePopoverController? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClickOutside: (() -> Unit)? = null,
    onPositiveClick: (() -> Any?)? = null,
    onNegativeClick: (() -> Any?)? = null,
    onPositiveClickAsync: (suspend () -> Any?)? = null,
    onNegativeClickAsync: (suspend () -> Any?)? = null,
    icon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    style: NativePopconfirmStyle = NativePopconfirmStyle(),
    interactions: NativePopconfirmInteractions = NativePopconfirmInteractions(),
    popconfirm: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val popoverController = rememberNativePopoverController()
    val actionSession = remember { NativePopconfirmActionSession() }
    val locale = NativeThemeDefaults.locale
    val resolvedPositiveText = nativePopconfirmResolveActionText(
        value = positiveText,
        fallback = locale.t("popconfirm.positiveText", fallback = "确认"),
    )
    val resolvedNegativeText = nativePopconfirmResolveActionText(
        value = negativeText,
        fallback = locale.t("popconfirm.negativeText", fallback = "取消"),
    )
    var observedShow by remember { mutableStateOf(show ?: defaultShow) }
    val activeActionPart = when (actionSession.activeAction) {
        NativePopconfirmAction.Positive -> NativePopconfirmPart.PositiveButton
        NativePopconfirmAction.Negative -> NativePopconfirmPart.NegativeButton
        null -> null
    }

    fun updateSessionForShow(next: Boolean) {
        observedShow = next
        if (next && !disabled) {
            actionSession.open()
        } else {
            actionSession.invalidate()
        }
    }

    fun close(token: Long) {
        if (!actionSession.isCurrent(token)) return
        actionSession.invalidate()
        popoverController.setShow(false)
        onUpdateShow?.invoke(false)
    }

    fun runAction(action: NativePopconfirmAction) {
        val token = actionSession.begin(action) ?: return
        scope.launch {
            try {
                val result = when (action) {
                    NativePopconfirmAction.Positive -> when {
                        onPositiveClickAsync != null -> onPositiveClickAsync.invoke()
                        onPositiveClick != null -> onPositiveClick.invoke()
                        else -> true
                    }
                    NativePopconfirmAction.Negative -> when {
                        onNegativeClickAsync != null -> onNegativeClickAsync.invoke()
                        onNegativeClick != null -> onNegativeClick.invoke()
                        else -> true
                    }
                }
                if (nativePopconfirmShouldClose(result)) close(token)
            } finally {
                actionSession.finish(token)
            }
        }
    }

    val externalControllerActions = remember(popoverController, actionSession) {
        NativePopoverControllerActions(
            setShow = { next ->
                updateSessionForShow(next)
                popoverController.setShow(next)
            },
            syncPosition = popoverController::syncPosition,
        )
    }
    DisposableEffect(controller, externalControllerActions) {
        controller?.install(externalControllerActions)
        onDispose { controller?.uninstall(externalControllerActions) }
    }

    LaunchedEffect(Unit) {
        if (!disabled && (show == true || (show == null && defaultShow))) {
            actionSession.open()
        }
    }
    LaunchedEffect(show, disabled) {
        when {
            disabled || show == false -> actionSession.invalidate()
            show == true -> actionSession.open()
        }
        if (show != null) observedShow = show && !disabled
    }

    fun handlePopoverShowChange(next: Boolean) {
        updateSessionForShow(next)
        onUpdateShow?.invoke(next)
    }

    val popoverOwner = NativePopoverCustomizationOwner(
        component = "NativePopconfirm",
        resolveStyle = { popoverState ->
            val part = when (popoverState.part) {
                NativePopoverPart.Trigger -> NativePopconfirmPart.Trigger
                NativePopoverPart.Panel -> NativePopconfirmPart.Panel
                else -> null
            }
            if (part == null) {
                Modifier
            } else {
                style.resolve(part)?.resolve(
                    NativePopconfirmPartState(
                        part = part,
                        state = popoverState.state.copy(
                            loading = activeActionPart != null,
                        ),
                        activeAction = activeActionPart,
                    ),
                ) ?: Modifier
            }
        },
        resolveInteractions = { popoverPart ->
            when (popoverPart) {
                NativePopoverPart.Trigger -> interactions.trigger
                else -> null
            }
        },
        inspectionPart = { popoverPart ->
            when (popoverPart) {
                NativePopoverPart.Trigger -> "trigger"
                NativePopoverPart.Panel -> "panel"
                else -> null
            }
        },
        triggerProperties = {
            nativeInspectionProperties(
                "expanded" to nativeInspectionBoolean(observedShow),
                "showIcon" to nativeInspectionBoolean(showIcon),
                "activeAction" to activeActionPart?.let(::nativeInspectionChoice),
            )
        },
    )

    CompositionLocalProvider(LocalNativePopoverCustomizationOwner provides popoverOwner) {
    NativePopover(
        modifier = modifier,
        disabled = disabled,
        show = show,
        defaultShow = defaultShow,
        trigger = trigger,
        placement = placement,
        showArrow = showArrow,
        raw = false,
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
        scrollable = scrollable,
        x = x,
        y = y,
        controller = popoverController,
        onUpdateShow = ::handlePopoverShowChange,
        onClickOutside = onClickOutside,
        popover = {
            NativePopconfirmPanel(
                positiveText = resolvedPositiveText,
                negativeText = resolvedNegativeText,
                showIcon = showIcon,
                positiveButtonProps = positiveButtonProps,
                negativeButtonProps = negativeButtonProps,
                activeAction = actionSession.activeAction,
                expanded = observedShow,
                disabled = disabled,
                style = style,
                interactions = interactions,
                icon = icon,
                action = action,
                onPositiveClick = { runAction(NativePopconfirmAction.Positive) },
                onNegativeClick = { runAction(NativePopconfirmAction.Negative) },
                content = popconfirm,
            )
        },
        content = content,
    )
    }
}

@Composable
private fun NativePopconfirmPanel(
    positiveText: String?,
    negativeText: String?,
    showIcon: Boolean,
    positiveButtonProps: NativePopconfirmButtonProps,
    negativeButtonProps: NativePopconfirmButtonProps,
    activeAction: NativePopconfirmAction?,
    expanded: Boolean,
    disabled: Boolean,
    style: NativePopconfirmStyle,
    interactions: NativePopconfirmInteractions,
    icon: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.popconfirm
    val scope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val dispatcher = remember { NativePartInteractionDispatcher(NativePopconfirmPart.Panel) }
    val activeActionPart = when (activeAction) {
        NativePopconfirmAction.Positive -> NativePopconfirmPart.PositiveButton
        NativePopconfirmAction.Negative -> NativePopconfirmPart.NegativeButton
        null -> null
    }
    val hasCustomization = style != NativePopconfirmStyle() || interactions != NativePopconfirmInteractions()
    dispatcher.enabled = hasCustomization && !disabled
    dispatcher.resolveInteractions = currentInteractions::resolve
    dispatcher.isPartEnabled = { part ->
        when (part) {
            NativePopconfirmPart.PositiveButton -> !positiveButtonProps.disabled && activeAction == null
            NativePopconfirmPart.NegativeButton -> !negativeButtonProps.disabled && activeAction == null
            else -> true
        }
    }
    var panelHovered by remember { mutableStateOf(false) }
    var iconHovered by remember { mutableStateOf(false) }
    var contentHovered by remember { mutableStateOf(false) }
    var actionHovered by remember { mutableStateOf(false) }
    var positiveHovered by remember { mutableStateOf(false) }
    var negativeHovered by remember { mutableStateOf(false) }
    var positiveFocused by remember { mutableStateOf(false) }
    var negativeFocused by remember { mutableStateOf(false) }
    val panelState = nativePopconfirmPartState(
        part = NativePopconfirmPart.Panel,
        disabled = disabled,
        expanded = expanded,
        activeAction = activeActionPart,
        hovered = panelHovered,
        pressed = dispatcher.pressedPart != null,
    ).let { it.copy(state = it.state.copy(loading = activeAction != null)) }
    val iconState = nativePopconfirmPartState(
        part = NativePopconfirmPart.Icon,
        disabled = disabled,
        expanded = expanded,
        activeAction = activeActionPart,
        hovered = iconHovered,
        pressed = dispatcher.pressedPart == NativePopconfirmPart.Icon,
    )
    val contentState = nativePopconfirmPartState(
        part = NativePopconfirmPart.Content,
        disabled = disabled,
        expanded = expanded,
        activeAction = activeActionPart,
        hovered = contentHovered,
        pressed = dispatcher.pressedPart == NativePopconfirmPart.Content,
    )
    val actionState = nativePopconfirmPartState(
        part = NativePopconfirmPart.Action,
        disabled = disabled,
        expanded = expanded,
        activeAction = activeActionPart,
        hovered = actionHovered,
        pressed = dispatcher.pressedPart == NativePopconfirmPart.Action,
    ).let { it.copy(state = it.state.copy(loading = activeAction != null)) }
    val positiveState = nativePopconfirmPartState(
        part = NativePopconfirmPart.PositiveButton,
        disabled = disabled || positiveButtonProps.disabled || activeAction != null,
        expanded = expanded,
        activeAction = activeActionPart,
        hovered = positiveHovered,
        pressed = dispatcher.pressedPart == NativePopconfirmPart.PositiveButton,
        focused = positiveFocused,
    )
    val negativeState = nativePopconfirmPartState(
        part = NativePopconfirmPart.NegativeButton,
        disabled = disabled || negativeButtonProps.disabled || activeAction != null,
        expanded = expanded,
        activeAction = activeActionPart,
        hovered = negativeHovered,
        pressed = dispatcher.pressedPart == NativePopconfirmPart.NegativeButton,
        focused = negativeFocused,
    )
    val iconModifier = nativeTrackedPartModifier(
        modifier = (style.icon?.resolve(iconState) ?: Modifier).nativePartInspection(
            component = "NativePopconfirm",
            part = "icon",
            state = iconState.state,
        ),
        dispatcher = dispatcher,
        part = NativePopconfirmPart.Icon,
        enabled = hasCustomization,
        hovered = iconHovered,
        onHoverChange = { iconHovered = it },
    )
    val contentModifier = nativeTrackedPartModifier(
        modifier = (style.content?.resolve(contentState) ?: Modifier).nativePartInspection(
            component = "NativePopconfirm",
            part = "content",
            state = contentState.state,
        ),
        dispatcher = dispatcher,
        part = NativePopconfirmPart.Content,
        enabled = hasCustomization,
        hovered = contentHovered,
        onHoverChange = { contentHovered = it },
    )
    val actionModifier = nativeTrackedPartModifier(
        modifier = (style.action?.resolve(actionState) ?: Modifier).nativePartInspection(
            component = "NativePopconfirm",
            part = "action",
            state = actionState.state,
        ),
        dispatcher = dispatcher,
        part = NativePopconfirmPart.Action,
        enabled = hasCustomization,
        hovered = actionHovered,
        onHoverChange = { actionHovered = it },
    )

    Column(
        modifier = Modifier
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, scope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClick(NativePopconfirmPart.Panel) {}
                        }
                } else {
                    Modifier
                },
            )
            .nativeOnPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                if (hasCustomization) currentInteractions.panel?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (hasCustomization) currentInteractions.panel?.onHoverChange?.invoke(false)
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.wrapContentWidth(),
        ) {
            if (showIcon) {
                Box(
                    modifier = iconModifier
                        .padding(end = tokens.iconMarginEnd)
                        .size(tokens.iconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides tokens.iconColor) {
                        icon?.invoke() ?: NativePopconfirmWarningIcon(
                            color = tokens.iconColor,
                            modifier = Modifier.size(tokens.iconSize),
                        )
                    }
                }
            }
            Box(modifier = contentModifier) {
                ProvideTextStyle(LocalTextStyle.current.merge(TextStyle(fontSize = tokens.fontSize))) {
                    content()
                }
            }
        }
        val hasDefaultAction = negativeText != null || positiveText != null
        if (action != null || hasDefaultAction) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.actionButtonGap, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = tokens.actionMarginTop)
                    .align(Alignment.End)
                    .then(actionModifier),
            ) {
                if (action != null) {
                    action()
                } else {
                    if (negativeText != null) {
                        NativePopconfirmButton(
                            text = negativeText,
                            props = negativeButtonProps,
                            action = NativePopconfirmAction.Negative,
                            activeAction = activeAction,
                            modifier = nativeTrackedPartModifier(
                                modifier = (style.negativeButton?.resolve(negativeState) ?: Modifier)
                                    .onFocusChanged {
                                        val next = it.isFocused || it.hasFocus
                                        if (next != negativeFocused) {
                                            negativeFocused = next
                                            if (hasCustomization) {
                                                currentInteractions.negativeButton?.onFocusChange?.invoke(next)
                                            }
                                        }
                                    }
                                    .nativePartInspection(
                                        component = "NativePopconfirm",
                                        part = "negativeButton",
                                        state = negativeState.state,
                                    ),
                                dispatcher = dispatcher,
                                part = NativePopconfirmPart.NegativeButton,
                                enabled = hasCustomization,
                                hovered = negativeHovered,
                                onHoverChange = { negativeHovered = it },
                            ),
                            onClick = {
                                if (hasCustomization) {
                                    dispatcher.performClick(NativePopconfirmPart.NegativeButton, onNegativeClick)
                                } else {
                                    onNegativeClick()
                                }
                            },
                        )
                    }
                    if (positiveText != null) {
                        NativePopconfirmButton(
                            text = positiveText,
                            props = positiveButtonProps,
                            action = NativePopconfirmAction.Positive,
                            activeAction = activeAction,
                            modifier = nativeTrackedPartModifier(
                                modifier = (style.positiveButton?.resolve(positiveState) ?: Modifier)
                                    .onFocusChanged {
                                        val next = it.isFocused || it.hasFocus
                                        if (next != positiveFocused) {
                                            positiveFocused = next
                                            if (hasCustomization) {
                                                currentInteractions.positiveButton?.onFocusChange?.invoke(next)
                                            }
                                        }
                                    }
                                    .nativePartInspection(
                                        component = "NativePopconfirm",
                                        part = "positiveButton",
                                        state = positiveState.state,
                                    ),
                                dispatcher = dispatcher,
                                part = NativePopconfirmPart.PositiveButton,
                                enabled = hasCustomization,
                                hovered = positiveHovered,
                                onHoverChange = { positiveHovered = it },
                            ),
                            onClick = {
                                if (hasCustomization) {
                                    dispatcher.performClick(NativePopconfirmPart.PositiveButton, onPositiveClick)
                                } else {
                                    onPositiveClick()
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativePopconfirmButton(
    text: String,
    props: NativePopconfirmButtonProps,
    action: NativePopconfirmAction,
    activeAction: NativePopconfirmAction?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    NativeButton(
        text = text,
        modifier = modifier,
        type = props.type,
        tone = props.tone,
        level = props.level,
        secondary = props.secondary,
        tertiary = props.tertiary,
        quaternary = props.quaternary,
        ghost = props.ghost,
        textMode = props.textMode,
        disabled = props.disabled || activeAction != null,
        loading = props.loading || activeAction == action,
        bordered = props.bordered,
        strong = props.strong,
        size = NativeSize.Small,
        onClick = onClick,
    )
}

@Composable
private fun NativePopconfirmWarningIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = (size.minDimension * 0.09f).coerceAtLeast(1.4f)
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.1f)
            lineTo(size.width * 0.93f, size.height * 0.86f)
            lineTo(size.width * 0.07f, size.height * 0.86f)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = stroke, cap = StrokeCap.Round))
        drawLine(
            color = color,
            start = Offset(size.width * 0.5f, size.height * 0.36f),
            end = Offset(size.width * 0.5f, size.height * 0.62f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawCircle(color = color, radius = stroke * 0.62f, center = Offset(size.width * 0.5f, size.height * 0.73f))
    }
}
