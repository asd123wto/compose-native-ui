package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent

internal fun nativeButtonBehaviorState(
    enabled: Boolean,
    loading: Boolean,
    hovered: Boolean,
    pressed: Boolean,
    keyPressed: Boolean,
    focused: Boolean,
): NativePartState {
    return NativePartState(
        enabled = enabled,
        disabled = !enabled,
        loading = loading,
        hovered = enabled && hovered,
        pressed = enabled && (pressed || keyPressed),
        focused = focused,
    )
}

/**
 * Headless button behavior for applications that need complete visual control.
 * The supplied [modifier] owns semantics, focus and pointer input; [content]
 * only renders the caller's visual tree. Loading blocks activation without
 * changing the enabled, hover or focus state exposed to custom visuals.
 */
@Composable
fun NativeButtonBehavior(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    focusable: Boolean = true,
    keyboard: Boolean = true,
    interactions: NativeInteractions = NativeInteractions(),
    onClick: () -> Unit,
    content: @Composable BoxScope.(NativePartState) -> Unit,
) {
    val interactive = enabled && !loading
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    var keyPressed by remember { mutableStateOf(false) }
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressFired by remember { mutableStateOf(false) }
    var pendingPressPosition by remember { mutableStateOf<Offset?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val tracker = remember { NativePartInteractionTracker(Unit) }
    val touchSlop = LocalViewConfiguration.current.touchSlop

    fun dispatch(snapshot: NativePartPointerSnapshot<Unit>, kind: NativeInteractionKind): NativePointerEvent {
        val event = snapshot.toEvent()
        dispatchNativeInteraction(
            part = interactions,
            root = interactions,
            partIsRoot = true,
            kind = kind,
            event = event,
        )
        return event
    }

    fun performClick() {
        if (longPressFired) {
            longPressFired = false
            tracker.takePrimaryOrKeyboard()
            return
        }
        onClick()
        val snapshot = tracker.takePrimaryOrKeyboard()
        dispatch(snapshot, NativeInteractionKind.Click)
        if (tracker.isDoubleClick(snapshot)) {
            dispatch(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        longPressJob?.cancel()
        longPressJob = null
        tracker.cancelPending()
        pendingPressPosition = null
        if (resetLongPress) longPressFired = false
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
    }
    LaunchedEffect(enabled, loading, interactions) {
        keyPressed = false
        cancelPendingGesture(resetLongPress = true)
    }

    var hoverInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(enabled, hovered) {
        if (hoverInitialized) {
            interactions.onHoverChange?.invoke(enabled && hovered)
        } else {
            hoverInitialized = true
        }
    }

    val state = nativeButtonBehaviorState(
        enabled = enabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        keyPressed = keyPressed,
        focused = focused,
    )

    Box(
        modifier = Modifier
            .onFocusChanged { focusState ->
                if (focused != focusState.isFocused) {
                    focused = focusState.isFocused
                    interactions.onFocusChange?.invoke(focusState.isFocused)
                }
                if (!focusState.isFocused) keyPressed = false
            }
            .onPreviewKeyEvent { event ->
                if (!keyboard || !focusable || !interactive) return@onPreviewKeyEvent false
                val trigger = event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar
                if (!trigger) return@onPreviewKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        keyPressed = true
                        true
                    }
                    KeyEventType.KeyUp -> {
                        val shouldClick = keyPressed
                        keyPressed = false
                        if (shouldClick) performClick()
                        true
                    }
                    else -> false
                }
            }
            .focusable(enabled = focusable && enabled)
            .hoverable(interactionSource = interactionSource, enabled = true)
            .clickable(
                enabled = interactive,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = ::performClick,
            )
            .onGloballyPositioned(tracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press) { pointerEvent ->
                if (!interactive) return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull() ?: return@nativeOnPointerEvent
                if (
                    shouldCancelNativePointerGesture(
                        pressPosition = change.position,
                        currentPosition = change.position,
                        consumed = change.isConsumed,
                        touchSlop = touchSlop,
                    )
                ) return@nativeOnPointerEvent
                val snapshot = tracker.snapshot(pointerEvent)
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        tracker.rememberContext(snapshot)
                        pendingPressPosition = snapshot.position
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        tracker.rememberPrimary(snapshot)
                        pendingPressPosition = snapshot.position
                        longPressFired = false
                        longPressJob?.cancel()
                        if (interactions.onLongPress != null) {
                            longPressJob = coroutineScope.launch {
                                delay(500L)
                                longPressFired = true
                                dispatch(snapshot, NativeInteractionKind.LongPress)
                            }
                        }
                    }
                    else -> Unit
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                if (
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelPendingGesture(resetLongPress = false)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release) { pointerEvent ->
                longPressJob?.cancel()
                longPressJob = null
                pendingPressPosition = null
                val releaseConsumed = pointerEvent.changes.any { it.isConsumed }
                if (releaseConsumed) {
                    tracker.cancelPrimary()
                    longPressFired = false
                }
                val snapshot = tracker.takeContext()
                if (snapshot != null && !releaseConsumed && interactive) {
                    val event = dispatch(snapshot, NativeInteractionKind.ContextClick)
                    if (event.isConsumed || interactions.suppressesDefaultContextMenu()) {
                        pointerEvent.changes.forEach { it.consume() }
                    }
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
            }
            .then(modifier),
    ) {
        content(state)
    }
}
