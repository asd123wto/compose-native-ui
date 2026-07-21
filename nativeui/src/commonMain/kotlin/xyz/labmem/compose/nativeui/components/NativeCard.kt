package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.nativeThemeColorAnimationSpec

private val NativeCardEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
enum class NativeCardSegment {
    None, Line, Soft
}

/**
 * @author ltty
 */
data class NativeCardSegmented(
    val content: NativeCardSegment = NativeCardSegment.None,
    val footer: NativeCardSegment = NativeCardSegment.None,
    val action: Boolean = false,
) {
    companion object {
        val All = NativeCardSegmented(
            content = NativeCardSegment.Line,
            footer = NativeCardSegment.Line,
            action = true,
        )
    }
}

/** Per-instance visual overrides for the Card's stable public parts. */
@Immutable
data class NativeCardStyle(
    val root: NativePartStyle? = null,
    val header: NativePartStyle? = null,
    val content: NativePartStyle? = null,
    val footer: NativePartStyle? = null,
    val action: NativePartStyle? = null,
)

/**
 * Semantic handlers for the Card's public parts.
 *
 * Only [root] can own focus in P1. Child parts receive pointer interactions
 * without becoming independent keyboard focus targets.
 */
@Immutable
data class NativeCardInteractions(
    val root: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val content: NativeInteractions? = null,
    val footer: NativeInteractions? = null,
    val action: NativeInteractions? = null,
)

/** State and resolved visual modifier supplied to a custom Card header. */
@Stable
class NativeCardHeaderScope internal constructor(
    val state: NativePartState,
    val modifier: Modifier,
)

private enum class NativeCardPartTarget {
    Root,
    Header,
    Content,
    Footer,
    Action,
}

internal val LocalNativeCardCloseModifier = staticCompositionLocalOf<Modifier> { Modifier }
internal val LocalNativeCardInspectionEnabled = staticCompositionLocalOf { true }

@Composable
fun NativeCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    size: NativeCardSize? = null,
    bordered: Boolean? = null,
    embedded: Boolean = false,
    segmented: NativeCardSegmented = NativeCardSegmented(),
    hoverable: Boolean = false,
    closable: Boolean = false,
    contentScrollable: Boolean = false,
    contentHeight: Dp? = null,
    headerModifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
    cover: (@Composable BoxScope.() -> Unit)? = null,
    header: (@Composable RowScope.() -> Unit)? = null,
    headerExtra: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    action: (@Composable BoxScope.() -> Unit)? = null,
    targeted: Boolean = false,
    headerScoped: (@Composable NativeCardHeaderScope.() -> Unit)? = null,
    style: NativeCardStyle = NativeCardStyle(),
    interactions: NativeCardInteractions = NativeCardInteractions(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val inspectionEnabled = LocalNativeCardInspectionEnabled.current
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.card
    val defaults = NativeThemeDefaults.componentDefaults.card
    val resolvedSize = size ?: defaults?.size ?: NativeCardSize.Medium
    val resolvedBordered = bordered ?: defaults?.bordered ?: true
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    var keyPressed by remember { mutableStateOf(false) }
    var rootPointerPressed by remember { mutableStateOf(false) }
    var pressedPart by remember { mutableStateOf<NativeCardPartTarget?>(null) }
    var headerHovered by remember { mutableStateOf(false) }
    var contentHovered by remember { mutableStateOf(false) }
    var footerHovered by remember { mutableStateOf(false) }
    var actionHovered by remember { mutableStateOf(false) }
    val interactionTracker = remember { NativePartInteractionTracker(NativeCardPartTarget.Root) }
    val coroutineScope = rememberCoroutineScope()
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressFired by remember { mutableStateOf(false) }
    var pendingPressPosition by remember { mutableStateOf<Offset?>(null) }
    var primaryGestureActive by remember { mutableStateOf(false) }
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)

    fun partInteractions(part: NativeCardPartTarget): NativeInteractions? {
        return when (part) {
            NativeCardPartTarget.Root -> currentInteractions.root
            NativeCardPartTarget.Header -> currentInteractions.header
            NativeCardPartTarget.Content -> currentInteractions.content
            NativeCardPartTarget.Footer -> currentInteractions.footer
            NativeCardPartTarget.Action -> currentInteractions.action
        }
    }

    fun dispatchPartInteraction(
        snapshot: NativePartPointerSnapshot<NativeCardPartTarget>,
        kind: NativeInteractionKind,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        dispatchNativeInteraction(
            part = partInteractions(snapshot.part),
            root = currentInteractions.root,
            partIsRoot = snapshot.part == NativeCardPartTarget.Root,
            kind = kind,
            event = event,
        )
        return event
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        longPressJob?.cancel()
        longPressJob = null
        interactionTracker.cancelPending()
        pendingPressPosition = null
        primaryGestureActive = false
        rootPointerPressed = false
        pressedPart = null
        if (resetLongPress) longPressFired = false
    }

    fun performPrimaryClick(snapshot: NativePartPointerSnapshot<NativeCardPartTarget>) {
        dispatchPartInteraction(snapshot, NativeInteractionKind.Click)
        if (interactionTracker.isDoubleClick(snapshot)) {
            dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

    fun performRootKeyboardClick() {
        cancelPendingGesture(resetLongPress = true)
        performPrimaryClick(interactionTracker.takePrimaryOrKeyboard())
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
    }
    val backgroundColor by animateColorAsState(
        targetValue = if (embedded) tokens.colorEmbedded else tokens.color,
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NativeCardEasing),
        label = "nativeCardBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !resolvedBordered -> Color.Transparent
            targeted -> tokens.colorTarget
            else -> tokens.borderColor
        },
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NativeCardEasing),
        label = "nativeCardBorder",
    )
    val elevation by animateDpAsState(
        targetValue = if (hoverable && hovered) 9.dp else 0.dp,
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardShadow",
    )
    val padding = nativeCardPadding(resolvedSize)
    val hasHeader = title != null || header != null || headerScoped != null || headerExtra != null || closable
    val partInteractionValues = listOf(
        interactions.root,
        interactions.header,
        interactions.content,
        interactions.footer,
        interactions.action,
    )
    val hasPrimaryInteractionCallbacks = partInteractionValues.any {
        it?.onClick != null || it?.onDoubleClick != null
    }
    val rootHasClickSemantics = interactions.root?.onClick != null
    val rootFocusable = rootHasClickSemantics || interactions.root?.onFocusChange != null
    val hasCustomization = style != NativeCardStyle() ||
        interactions != NativeCardInteractions() ||
        headerScoped != null
    val activePartTargets = buildSet {
        if (hasHeader && (style.header != null || interactions.header != null || headerScoped != null)) {
            add(NativeCardPartTarget.Header)
        }
        if (style.content != null || interactions.content != null) {
            add(NativeCardPartTarget.Content)
        }
        if (footer != null && (style.footer != null || interactions.footer != null)) {
            add(NativeCardPartTarget.Footer)
        }
        if (action != null && (style.action != null || interactions.action != null)) {
            add(NativeCardPartTarget.Action)
        }
    }
    val interactionGestureSignature = partInteractionValues.flatMap { value ->
        listOf(
            value?.onClick != null,
            value?.onDoubleClick != null,
            value?.onContextClick != null,
            value?.onLongPress != null,
        )
    } + rootFocusable
    SideEffect {
        interactionTracker.retainParts(activePartTargets)
    }
    LaunchedEffect(hasCustomization, activePartTargets, interactionGestureSignature) {
        cancelPendingGesture(resetLongPress = true)
        if (NativeCardPartTarget.Header !in activePartTargets) headerHovered = false
        if (NativeCardPartTarget.Content !in activePartTargets) contentHovered = false
        if (NativeCardPartTarget.Footer !in activePartTargets) footerHovered = false
        if (NativeCardPartTarget.Action !in activePartTargets) actionHovered = false
        if (!rootFocusable) {
            focused = false
            keyPressed = false
        }
    }
    val rootPartState = NativePartState(
        hovered = hovered,
        pressed = rootPointerPressed || keyPressed,
        focused = focused,
    )
    val headerPartState = rootPartState.copy(
        hovered = headerHovered,
        pressed = pressedPart == NativeCardPartTarget.Header,
        focused = false,
    )
    val contentPartState = rootPartState.copy(
        hovered = contentHovered,
        pressed = pressedPart == NativeCardPartTarget.Content,
        focused = false,
    )
    val footerPartState = rootPartState.copy(
        hovered = footerHovered,
        pressed = pressedPart == NativeCardPartTarget.Footer,
        focused = false,
    )
    val actionPartState = rootPartState.copy(
        hovered = actionHovered,
        pressed = pressedPart == NativeCardPartTarget.Action,
        focused = false,
    )
    val rootStyleModifier = style.root?.resolve(rootPartState) ?: Modifier
    val headerStyleModifier = style.header?.resolve(headerPartState) ?: Modifier
    val contentStyleModifier = style.content?.resolve(contentPartState) ?: Modifier
    val footerStyleModifier = style.footer?.resolve(footerPartState) ?: Modifier
    val actionStyleModifier = style.action?.resolve(actionPartState) ?: Modifier

    fun Modifier.cardPartTarget(
        part: NativeCardPartTarget,
        onHoverChange: (Boolean) -> Unit,
    ): Modifier {
        val inspectionModifier = if (inspectionEnabled) {
            Modifier.nativePartInspection(
                component = "NativeCard",
                part = when (part) {
                    NativeCardPartTarget.Root -> "root"
                    NativeCardPartTarget.Header -> "header"
                    NativeCardPartTarget.Content -> "content"
                    NativeCardPartTarget.Footer -> "footer"
                    NativeCardPartTarget.Action -> "action"
                },
                state = when (part) {
                    NativeCardPartTarget.Root -> rootPartState
                    NativeCardPartTarget.Header -> headerPartState
                    NativeCardPartTarget.Content -> contentPartState
                    NativeCardPartTarget.Footer -> footerPartState
                    NativeCardPartTarget.Action -> actionPartState
                },
            )
        } else {
            Modifier
        }
        if (part !in activePartTargets) return this.then(inspectionModifier)
        return this
            .then(
                Modifier
                    .onGloballyPositioned { interactionTracker.updatePartBounds(part, it) }
                    .nativeOnPointerEvent(PointerEventType.Enter) {
                        onHoverChange(true)
                        partInteractions(part)?.onHoverChange?.invoke(true)
                    }
                    .nativeOnPointerEvent(PointerEventType.Exit) {
                        onHoverChange(false)
                        partInteractions(part)?.onHoverChange?.invoke(false)
                    },
            )
            .then(inspectionModifier)
    }

    var rootHoverInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(hovered) {
        if (rootHoverInitialized) {
            currentInteractions.root?.onHoverChange?.invoke(hovered)
        } else {
            rootHoverInitialized = true
        }
    }
    val rootCustomizationModifier = if (hasCustomization) {
        Modifier
            .then(
                if (rootFocusable) {
                    Modifier
                        .onFocusChanged { state ->
                            if (focused != state.isFocused) {
                                focused = state.isFocused
                                currentInteractions.root?.onFocusChange?.invoke(state.isFocused)
                            }
                            if (!state.isFocused) keyPressed = false
                        }
                        .onPreviewKeyEvent { event ->
                            if (!rootHasClickSemantics) return@onPreviewKeyEvent false
                            val trigger = event.key == Key.Enter ||
                                event.key == Key.NumPadEnter ||
                                event.key == Key.Spacebar
                            if (!trigger) return@onPreviewKeyEvent false
                            when (event.type) {
                                KeyEventType.KeyDown -> {
                                    keyPressed = true
                                    true
                                }
                                KeyEventType.KeyUp -> {
                                    val shouldClick = keyPressed
                                    keyPressed = false
                                    if (shouldClick) performRootKeyboardClick()
                                    true
                                }
                                else -> false
                            }
                        }
                        .then(
                            if (rootHasClickSemantics) {
                                Modifier.semantics {
                                    role = Role.Button
                                    onClick {
                                        performRootKeyboardClick()
                                        true
                                    }
                                }
                            } else {
                                Modifier
                            },
                        )
                        .focusable()
                } else {
                    Modifier
                }
            )
            .onGloballyPositioned(interactionTracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Final) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                cancelPendingGesture(resetLongPress = true)
                val snapshot = interactionTracker.snapshot(pointerEvent)
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        interactionTracker.rememberContext(snapshot)
                        pendingPressPosition = snapshot.position
                        rootPointerPressed = true
                        pressedPart = snapshot.part
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        interactionTracker.rememberPrimary(snapshot)
                        pendingPressPosition = snapshot.position
                        primaryGestureActive = true
                        rootPointerPressed = true
                        pressedPart = snapshot.part
                        longPressFired = false
                        if (
                            partInteractions(snapshot.part)?.onLongPress != null ||
                            currentInteractions.root?.onLongPress != null
                        ) {
                            longPressJob = coroutineScope.launch {
                                delay(500L)
                                if (
                                    primaryGestureActive &&
                                    interactionTracker.isPartTracked(snapshot.part)
                                ) {
                                    longPressFired = true
                                    dispatchPartInteraction(snapshot, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                if (shouldCancelNativePointerGesture(origin, change?.position, change?.isConsumed ?: true, touchSlop)) {
                    cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                longPressJob?.cancel()
                longPressJob = null
                val contextSnapshot = interactionTracker.takeContext()
                val primarySnapshot = if (primaryGestureActive) {
                    interactionTracker.takePrimary()
                } else {
                    null
                }
                val suppressPrimaryClick = longPressFired
                interactionTracker.cancelPending()
                pendingPressPosition = null
                primaryGestureActive = false
                rootPointerPressed = false
                pressedPart = null
                longPressFired = false

                if (contextSnapshot != null) {
                    val event = dispatchPartInteraction(contextSnapshot, NativeInteractionKind.ContextClick)
                    val suppressDefault = event.isConsumed ||
                        partInteractions(contextSnapshot.part).suppressesDefaultContextMenu() ||
                        currentInteractions.root.suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                } else if (primarySnapshot != null && !suppressPrimaryClick && hasPrimaryInteractionCallbacks) {
                    performPrimaryClick(primarySnapshot)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
            }
    } else {
        Modifier
    }

    val cardContent: @Composable (Modifier) -> Unit = { inspectedModifier ->
    Column(
        modifier = inspectedModifier
            .fillMaxWidth()
            .hoverable(interactionSource = interactionSource, enabled = hoverable || hasCustomization)
            .shadow(elevation = elevation, shape = shape, ambientColor = tokens.boxShadow, spotColor = tokens.boxShadow)
            .background(backgroundColor, shape)
            .border(1.dp, borderColor, shape)
            .then(rootStyleModifier)
            .clip(shape)
            .then(rootCustomizationModifier),
    ) {
        if (cover != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = metrics.radiusMedium,
                            topEnd = metrics.radiusMedium,
                            bottomStart = 0.dp,
                            bottomEnd = 0.dp,
                        ),
                    ),
                content = cover,
            )
        }

        if (hasHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (headerScoped == null) headerStyleModifier else Modifier)
                    .then(headerModifier)
                    .cardPartTarget(NativeCardPartTarget.Header) { headerHovered = it }
                    .padding(
                        start = padding.left,
                        top = padding.top,
                        end = padding.left,
                        bottom = padding.bottom,
                    ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (headerScoped != null) {
                        val headerScope = NativeCardHeaderScope(
                            state = headerPartState,
                            modifier = headerStyleModifier,
                        )
                        headerScoped.invoke(headerScope)
                    } else if (header != null) {
                        header()
                    } else if (title != null) {
                        Text(
                            text = title,
                            color = tokens.titleTextColor,
                            fontSize = nativeCardTitleFontSize(resolvedSize).sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                headerExtra?.invoke(this)
                if (closable) {
                    NativeCardClose(
                        onClick = onClose,
                        iconColor = tokens.closeIconColor,
                        iconHoverColor = tokens.closeIconColorHover,
                        iconPressedColor = tokens.closeIconColorPressed,
                        hoverColor = tokens.closeColorHover,
                        pressedColor = tokens.closeColorPressed,
                    )
                }
            }
        }

        NativeCardContent(
            modifier = contentStyleModifier
                .then(if (contentScrollable) Modifier.weight(1f, fill = false) else Modifier)
                .cardPartTarget(NativeCardPartTarget.Content) { contentHovered = it },
            textColor = tokens.textColor,
            hasHeader = hasHeader,
            segmented = segmented.content,
            padding = padding,
            contentScrollable = contentScrollable,
            contentHeight = contentHeight,
            borderColor = tokens.borderColor,
            content = content,
        )

        if (footer != null) {
            NativeCardArea(
                modifier = footerStyleModifier.cardPartTarget(NativeCardPartTarget.Footer) { footerHovered = it },
                segmented = segmented.footer,
                padding = padding,
                borderColor = tokens.borderColor,
                hasPrevious = true,
            ) {
                footer()
            }
        }

        if (action != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .cardPartTarget(NativeCardPartTarget.Action) { actionHovered = it }
                    .then(
                        if (segmented.action) {
                            Modifier.border(top = 1.dp, color = tokens.borderColor)
                        } else {
                            Modifier
                        },
                    )
                    .background(tokens.actionColor)
                    .then(actionStyleModifier)
                    .padding(start = padding.left, end = padding.left, top = padding.bottom, bottom = padding.bottom),
                content = action,
            )
        }
    }
    }
    if (!inspectionEnabled) {
        cardContent(modifier)
        return
    }
    NativeComponentInspection(
        component = "NativeCard",
        modifier = modifier,
        state = rootPartState,
        properties = nativeInspectionProperties(
            "size" to nativeInspectionChoice(resolvedSize),
            "bordered" to nativeInspectionBoolean(resolvedBordered),
            "hoverable" to nativeInspectionBoolean(hoverable),
            "closable" to nativeInspectionBoolean(closable),
        ),
    ) { inspectedModifier -> cardContent(inspectedModifier) }
}

@Composable
private fun NativeCardContent(
    modifier: Modifier = Modifier,
    textColor: Color,
    hasHeader: Boolean,
    segmented: NativeCardSegment,
    padding: NativeCardPadding,
    contentScrollable: Boolean,
    contentHeight: Dp?,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    val topPadding = when {
        segmented == NativeCardSegment.None && hasHeader -> 0.dp
        else -> padding.bottom
    }
    val areaModifier = modifier
        .fillMaxWidth()
        .then(if (contentScrollable) Modifier.heightIn(max = contentHeight ?: 220.dp) else Modifier)
        .then(
            if (segmented != NativeCardSegment.None && hasHeader) {
                Modifier.border(top = 1.dp, color = borderColor)
            } else {
                Modifier
            },
        )

    if (contentScrollable) {
        NativeScrollbar(modifier = areaModifier) {
            NativeCardContentColumn(
                textColor = textColor,
                segmented = segmented,
                padding = padding,
                topPadding = topPadding,
                content = content,
            )
        }
    } else {
        NativeCardContentColumn(
            modifier = areaModifier,
            textColor = textColor,
            segmented = segmented,
            padding = padding,
            topPadding = topPadding,
            content = content,
        )
    }
}

@Composable
private fun NativeCardContentColumn(
    modifier: Modifier = Modifier,
    textColor: Color,
    segmented: NativeCardSegment,
    padding: NativeCardPadding,
    topPadding: Dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val horizontalPadding = if (segmented == NativeCardSegment.Soft) 0.dp else padding.left
    val marginModifier = if (segmented == NativeCardSegment.Soft) {
        Modifier.padding(horizontal = padding.left)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(marginModifier)
            .padding(
                start = horizontalPadding,
                top = topPadding,
                end = horizontalPadding,
                bottom = padding.bottom,
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProvideNativeTextColor(textColor) {
            content()
        }
    }
}

@Composable
private fun NativeCardArea(
    modifier: Modifier = Modifier,
    segmented: NativeCardSegment,
    padding: NativeCardPadding,
    borderColor: Color,
    hasPrevious: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    val horizontalPadding = if (segmented == NativeCardSegment.Soft) 0.dp else padding.left
    val marginModifier = if (segmented == NativeCardSegment.Soft) {
        Modifier.padding(horizontal = padding.left)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (segmented != NativeCardSegment.None && hasPrevious) {
                    Modifier.border(top = 1.dp, color = borderColor)
                } else {
                    Modifier
                },
            )
            .then(marginModifier)
            .padding(
                start = horizontalPadding,
                top = if (segmented == NativeCardSegment.None) 0.dp else padding.bottom,
                end = horizontalPadding,
                bottom = padding.bottom,
            ),
        content = content,
    )
}

@Composable
private fun NativeCardClose(
    onClick: (() -> Unit)?,
    iconColor: Color,
    iconHoverColor: Color,
    iconPressedColor: Color,
    hoverColor: Color,
    pressedColor: Color,
) {
    val externalModifier = LocalNativeCardCloseModifier.current
    val motion = NativeThemeDefaults.motion
    val metrics = NativeThemeDefaults.metrics
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = when {
            pressed -> pressedColor
            hovered -> hoverColor
            else -> Color.Transparent
        },
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardCloseBackground",
    )
    val icon by animateColorAsState(
        targetValue = when {
            pressed -> iconPressedColor
            hovered -> iconHoverColor
            else -> iconColor
        },
        animationSpec = tween(motion.durationMid, easing = NativeCardEasing),
        label = "nativeCardCloseIcon",
    )
    Box(
        modifier = externalModifier
            .size(22.dp)
            .background(background, RoundedCornerShape(metrics.radiusSmall))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onClick?.invoke() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val inset = 5.5f
            drawLine(
                color = icon,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = icon,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun ProvideNativeTextColor(
    color: Color,
    content: @Composable () -> Unit,
) {
    androidx.compose.material3.ProvideTextStyle(
        value = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(color = color),
        content = content,
    )
}

private data class NativeCardPadding(
    val top: Dp,
    val left: Dp,
    val bottom: Dp,
)

private fun nativeCardPadding(size: NativeCardSize): NativeCardPadding {
    return when (size) {
        NativeCardSize.Small -> NativeCardPadding(top = 12.dp, left = 16.dp, bottom = 12.dp)
        NativeCardSize.Medium -> NativeCardPadding(top = 19.dp, left = 24.dp, bottom = 20.dp)
        NativeCardSize.Large -> NativeCardPadding(top = 23.dp, left = 32.dp, bottom = 24.dp)
        NativeCardSize.Huge -> NativeCardPadding(top = 27.dp, left = 40.dp, bottom = 28.dp)
    }
}

private fun nativeCardTitleFontSize(size: NativeCardSize): Int {
    return when (size) {
        NativeCardSize.Small -> 16
        NativeCardSize.Medium,
        NativeCardSize.Large,
        NativeCardSize.Huge -> 18
    }
}

private fun Modifier.border(top: Dp, color: Color): Modifier = then(
    Modifier.drawTopBorder(width = top, color = color),
)

private fun Modifier.drawTopBorder(width: Dp, color: Color): Modifier {
    return drawWithContent {
        drawContent()
        val stroke = width.toPx()
        drawLine(
            color = color,
            start = Offset(0f, stroke / 2f),
            end = Offset(size.width, stroke / 2f),
            strokeWidth = stroke,
        )
    }
}
