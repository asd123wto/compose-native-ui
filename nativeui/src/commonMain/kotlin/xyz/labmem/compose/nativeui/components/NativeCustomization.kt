package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * Shared interaction snapshot exposed to component part styles.
 *
 * Components may provide a more specific state alongside this common model,
 * but these fields keep the basic customization contract consistent.
 */
@Immutable
data class NativePartState(
    val enabled: Boolean = true,
    val disabled: Boolean = false,
    val loading: Boolean = false,
    val readonly: Boolean = false,
    val hovered: Boolean = false,
    val pressed: Boolean = false,
    val focused: Boolean = false,
    val selected: Boolean = false,
    val expanded: Boolean = false,
)

/** Resolves a modifier from the current state of one public component part. */
@Stable
fun interface NativePartStyle {
    @Composable
    fun resolve(state: NativePartState): Modifier
}

/** Platform-neutral origin used by semantic pointer interactions. */
enum class NativePointerButton {
    Primary,
    Secondary,
    Tertiary,
    Back,
    Forward,
    Touch,
    Keyboard,
    Unknown,
}

/** Keyboard modifiers captured when a semantic pointer interaction starts. */
@Immutable
data class NativeKeyModifiers(
    val alt: Boolean = false,
    val ctrl: Boolean = false,
    val meta: Boolean = false,
    val shift: Boolean = false,
)

/** Controls NativeUI's attempt to preserve or suppress the platform context menu. */
enum class NativeContextMenuBehavior {
    /**
     * Does not explicitly consume the context-click event.
     *
     * Compose Web currently suppresses the canvas browser menu globally, so a
     * browser menu cannot be restored by NativeUI even with this value.
     */
    KeepDefault,

    /** Consumes the context-click event after NativeUI callbacks run. */
    SuppressDefault,
}

/** Window-relative anchor for a popup opened from a semantic context action. */
@Immutable
data class NativeContextMenuAnchor(
    val positionInWindow: Offset,
    val targetBoundsInWindow: Rect? = null,
)

/**
 * Platform-neutral pointer event delivered by NativeUI customization hooks.
 * [position] is relative to the customized component root. Window geometry is
 * null when no attached layout coordinates exist, such as keyboard activation.
 */
@Stable
class NativePointerEvent internal constructor(
    val position: Offset,
    val button: NativePointerButton,
    val modifiers: NativeKeyModifiers,
    val positionInWindow: Offset? = null,
    val targetBoundsInWindow: Rect? = null,
) {
    var isConsumed: Boolean = false
        private set

    /** Stops NativeUI's part-to-root propagation for this semantic event. */
    fun consume() {
        isConsumed = true
    }

    /** Anchor suitable for [NativeContextMenu], or null without window coordinates. */
    val contextMenuAnchor: NativeContextMenuAnchor?
        get() = positionInWindow?.let { NativeContextMenuAnchor(it, targetBoundsInWindow) }
}

/**
 * Semantic interactions that can be attached to a public component part.
 *
 * Operation callbacks are skipped when the owning control is disabled or
 * blocks input while loading. A targeted part runs before the component root;
 * calling [NativePointerEvent.consume] prevents that root callback.
 */
@Immutable
data class NativeInteractions(
    val onClick: ((NativePointerEvent) -> Unit)? = null,
    val onDoubleClick: ((NativePointerEvent) -> Unit)? = null,
    val onContextClick: ((NativePointerEvent) -> Unit)? = null,
    val onLongPress: ((NativePointerEvent) -> Unit)? = null,
    val onHoverChange: ((Boolean) -> Unit)? = null,
    val onFocusChange: ((Boolean) -> Unit)? = null,
    val contextMenuBehavior: NativeContextMenuBehavior = NativeContextMenuBehavior.KeepDefault,
)

internal enum class NativeInteractionKind {
    Click,
    DoubleClick,
    ContextClick,
    LongPress,
}

internal fun dispatchNativeInteraction(
    part: NativeInteractions?,
    root: NativeInteractions?,
    partIsRoot: Boolean,
    kind: NativeInteractionKind,
    event: NativePointerEvent,
) {
    part.callback(kind)?.invoke(event)
    if (!event.isConsumed && !partIsRoot) {
        root.callback(kind)?.invoke(event)
    }
}

internal fun dispatchNativeFocusChange(
    part: NativeInteractions?,
    root: NativeInteractions?,
    partIsRoot: Boolean,
    focused: Boolean,
) {
    part?.onFocusChange?.invoke(focused)
    if (!partIsRoot) root?.onFocusChange?.invoke(focused)
}

internal fun NativeInteractions?.suppressesDefaultContextMenu(): Boolean {
    return this?.contextMenuBehavior == NativeContextMenuBehavior.SuppressDefault
}

private fun NativeInteractions?.callback(kind: NativeInteractionKind): ((NativePointerEvent) -> Unit)? {
    return when (kind) {
        NativeInteractionKind.Click -> this?.onClick
        NativeInteractionKind.DoubleClick -> this?.onDoubleClick
        NativeInteractionKind.ContextClick -> this?.onContextClick
        NativeInteractionKind.LongPress -> this?.onLongPress
    }
}

internal data class NativePartPointerSnapshot<P : Any>(
    val part: P,
    val position: Offset,
    val button: NativePointerButton,
    val modifiers: NativeKeyModifiers,
    val positionInWindow: Offset? = null,
    val targetBoundsInWindow: Rect? = null,
) {
    fun toEvent(): NativePointerEvent {
        return NativePointerEvent(
            position = position,
            button = button,
            modifiers = modifiers,
            positionInWindow = positionInWindow,
            targetBoundsInWindow = targetBoundsInWindow,
        )
    }
}

internal fun shouldCancelNativePointerGesture(
    pressPosition: Offset?,
    currentPosition: Offset?,
    consumed: Boolean,
    touchSlop: Float,
): Boolean {
    if (pressPosition == null) return false
    return currentPosition == null ||
        consumed ||
        (currentPosition - pressPosition).getDistance() > touchSlop
}

internal class NativePartInteractionTracker<P : Any>(
    private val rootPart: P,
) {
    private val partBounds = mutableMapOf<P, Rect>()
    private var rootCoordinates: LayoutCoordinates? = null
    private var pendingPrimary: NativePartPointerSnapshot<P>? = null
    private var pendingContext: NativePartPointerSnapshot<P>? = null
    private var lastClick: NativePartPointerSnapshot<P>? = null
    private var lastClickMark: TimeMark? = null

    fun updateRootCoordinates(coordinates: LayoutCoordinates) {
        rootCoordinates = coordinates
    }

    fun updatePartBounds(part: P, coordinates: LayoutCoordinates) {
        updatePartBounds(part, coordinates.boundsInWindow())
    }

    internal fun updatePartBounds(part: P, bounds: Rect) {
        partBounds[part] = bounds
    }

    fun removePart(part: P) {
        partBounds.remove(part)
        if (pendingPrimary?.part == part) pendingPrimary = null
        if (pendingContext?.part == part) pendingContext = null
        if (lastClick?.part == part) {
            lastClick = null
            lastClickMark = null
        }
    }

    fun retainParts(parts: Set<P>) {
        partBounds.keys.retainAll(parts)
        fun isRetained(part: P): Boolean = part == rootPart || part in parts
        if (pendingPrimary?.part?.let(::isRetained) == false) pendingPrimary = null
        if (pendingContext?.part?.let(::isRetained) == false) pendingContext = null
        if (lastClick?.part?.let(::isRetained) == false) {
            lastClick = null
            lastClickMark = null
        }
    }

    fun isPartTracked(part: P): Boolean = part == rootPart || part in partBounds

    fun snapshot(event: PointerEvent): NativePartPointerSnapshot<P> {
        val change = event.changes.firstOrNull()
        val localPosition = change?.position ?: Offset.Zero
        val windowPosition = rootCoordinates?.localToWindow(localPosition)
        val targetPart = windowPosition?.let(::targetPartAt) ?: rootPart
        val targetBounds = partBounds[targetPart]
            ?: if (targetPart == rootPart) rootCoordinates?.boundsInWindow() else null
        return NativePartPointerSnapshot(
            part = targetPart,
            position = localPosition,
            button = event.nativePointerButton(),
            modifiers = NativeKeyModifiers(
                alt = event.keyboardModifiers.isAltPressed,
                ctrl = event.keyboardModifiers.isCtrlPressed,
                meta = event.keyboardModifiers.isMetaPressed,
                shift = event.keyboardModifiers.isShiftPressed,
            ),
            positionInWindow = windowPosition,
            targetBoundsInWindow = targetBounds,
        )
    }

    internal fun targetPartAt(windowPosition: Offset): P {
        return partBounds.entries.lastOrNull { (_, bounds) -> bounds.contains(windowPosition) }?.key ?: rootPart
    }

    fun rememberPrimary(snapshot: NativePartPointerSnapshot<P>) {
        pendingPrimary = snapshot
    }

    fun cancelPrimary() {
        pendingPrimary = null
    }

    fun rememberContext(snapshot: NativePartPointerSnapshot<P>) {
        pendingContext = snapshot
    }

    fun takeContext(): NativePartPointerSnapshot<P>? {
        return pendingContext.also { pendingContext = null }
    }

    fun cancelContext() {
        pendingContext = null
    }

    fun cancelPending() {
        cancelPrimary()
        cancelContext()
    }

    fun takePrimaryOrKeyboard(): NativePartPointerSnapshot<P> {
        return pendingPrimary.also { pendingPrimary = null }
            ?: NativePartPointerSnapshot(
                part = rootPart,
                position = Offset.Zero,
                button = NativePointerButton.Keyboard,
                modifiers = NativeKeyModifiers(),
            )
    }

    fun takePrimary(): NativePartPointerSnapshot<P>? {
        return pendingPrimary.also { pendingPrimary = null }
    }

    fun isDoubleClick(
        snapshot: NativePartPointerSnapshot<P>,
        thresholdMillis: Long = 350L,
        maxDistance: Float = 24f,
    ): Boolean {
        if (snapshot.button != NativePointerButton.Primary && snapshot.button != NativePointerButton.Touch) {
            lastClick = null
            lastClickMark = null
            return false
        }
        val previous = lastClick
        val previousMark = lastClickMark
        val doubleClick = previous != null &&
            previous.part == snapshot.part &&
            previous.button == snapshot.button &&
            (previous.position - snapshot.position).getDistance() <= maxDistance &&
            previousMark != null &&
            previousMark.elapsedNow().inWholeMilliseconds <= thresholdMillis
        if (doubleClick) {
            lastClick = null
            lastClickMark = null
        } else {
            lastClick = snapshot
            lastClickMark = TimeSource.Monotonic.markNow()
        }
        return doubleClick
    }
}

/** Shared pointer dispatcher for components with a small, fixed public anatomy. */
internal class NativePartInteractionDispatcher<P : Any>(
    private val rootPart: P,
) {
    val tracker = NativePartInteractionTracker(rootPart)
    var enabled: Boolean = true
        set(value) {
            val shouldCancel = field && !value
            field = value
            if (shouldCancel) cancel(resetLongPress = true)
        }
    var isPartEnabled: (P) -> Boolean = { true }
        set(value) {
            field = value
            val pressed = pressedPart
            if (pressed != null && !value(pressed)) cancel(resetLongPress = true)
        }
    var resolveInteractions: (P) -> NativeInteractions? = { null }
    var pressedPart by mutableStateOf<P?>(null)
        private set

    private var longPressJob: Job? = null
    private var longPressFired = false
    private var pendingPressPosition: Offset? = null

    fun dispatch(
        snapshot: NativePartPointerSnapshot<P>,
        kind: NativeInteractionKind,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        if (!enabled || !isPartEnabled(snapshot.part)) return event
        dispatchNativeInteraction(
            part = resolveInteractions(snapshot.part),
            root = resolveInteractions(rootPart),
            partIsRoot = snapshot.part == rootPart,
            kind = kind,
            event = event,
        )
        return event
    }

    fun performClick(
        ownerPart: P,
        builtIn: () -> Unit,
    ) {
        if (!enabled) return
        performCapturedClick(
            captured = tracker.takePrimaryOrKeyboard(),
            ownerPart = ownerPart,
            builtIn = builtIn,
        )
    }

    fun performPointerClick(
        ownerPart: P,
        builtIn: () -> Unit,
    ) {
        if (!enabled) return
        val captured = tracker.takePrimary() ?: return
        performCapturedClick(captured, ownerPart, builtIn)
    }

    fun performPointerClickUnless(excludedParts: Set<P>) {
        if (!enabled) return
        val captured = tracker.takePrimary() ?: return
        if (captured.part in excludedParts) {
            tracker.rememberPrimary(captured)
            return
        }
        performCapturedClick(captured, rootPart) {}
    }

    fun performSuspendingClick(
        ownerPart: P,
        scope: CoroutineScope,
        builtIn: suspend () -> Unit,
    ) {
        if (!enabled) return
        val captured = tracker.takePrimaryOrKeyboard()
        val snapshot = if (captured.button == NativePointerButton.Keyboard && captured.part == rootPart) {
            captured.copy(part = ownerPart)
        } else {
            captured
        }
        pressedPart = null
        pendingPressPosition = null
        longPressJob?.cancel()
        longPressJob = null
        if (longPressFired) {
            longPressFired = false
            return
        }
        if (!isPartEnabled(snapshot.part)) return
        scope.launch {
            builtIn()
            dispatch(snapshot, NativeInteractionKind.Click)
            if (tracker.isDoubleClick(snapshot)) {
                dispatch(snapshot, NativeInteractionKind.DoubleClick)
            }
        }
    }

    private fun performCapturedClick(
        captured: NativePartPointerSnapshot<P>,
        ownerPart: P,
        builtIn: () -> Unit,
    ) {
        val snapshot = if (captured.button == NativePointerButton.Keyboard && captured.part == rootPart) {
            captured.copy(part = ownerPart)
        } else {
            captured
        }
        pressedPart = null
        pendingPressPosition = null
        longPressJob?.cancel()
        longPressJob = null
        if (longPressFired) {
            longPressFired = false
            return
        }
        if (!isPartEnabled(snapshot.part)) return
        builtIn()
        dispatch(snapshot, NativeInteractionKind.Click)
        if (tracker.isDoubleClick(snapshot)) {
            dispatch(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

    fun onPress(
        pointerEvent: PointerEvent,
        scope: CoroutineScope,
    ) {
        if (!enabled) return
        val change = pointerEvent.changes.firstOrNull() ?: return
        if (change.isConsumed) return
        cancel(resetLongPress = true)
        val snapshot = tracker.snapshot(pointerEvent)
        if (!isPartEnabled(snapshot.part)) return
        when (snapshot.button) {
            NativePointerButton.Secondary -> {
                tracker.rememberContext(snapshot)
                pressedPart = snapshot.part
                pendingPressPosition = snapshot.position
            }
            NativePointerButton.Primary,
            NativePointerButton.Touch -> {
                tracker.rememberPrimary(snapshot)
                pressedPart = snapshot.part
                pendingPressPosition = snapshot.position
                val partLongPress = resolveInteractions(snapshot.part)?.onLongPress
                val rootLongPress = resolveInteractions(rootPart)?.onLongPress
                if (partLongPress != null || rootLongPress != null) {
                    longPressJob = scope.launch {
                        delay(500L)
                        val stillHandlesLongPress =
                            resolveInteractions(snapshot.part)?.onLongPress != null ||
                                resolveInteractions(rootPart)?.onLongPress != null
                        if (enabled && isPartEnabled(snapshot.part) && stillHandlesLongPress) {
                            longPressFired = true
                            dispatch(snapshot, NativeInteractionKind.LongPress)
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    fun onMove(pointerEvent: PointerEvent, touchSlop: Float) {
        val origin = pendingPressPosition ?: return
        val change = pointerEvent.changes.firstOrNull()
        if (
            shouldCancelNativePointerGesture(
                pressPosition = origin,
                currentPosition = change?.position,
                consumed = change?.isConsumed ?: true,
                touchSlop = touchSlop,
            )
        ) {
            cancel(resetLongPress = true)
        }
    }

    fun onRelease(pointerEvent: PointerEvent) {
        longPressJob?.cancel()
        longPressJob = null
        pendingPressPosition = null
        val contextSnapshot = tracker.takeContext()
        if (contextSnapshot != null && enabled) {
            val event = dispatch(contextSnapshot, NativeInteractionKind.ContextClick)
            val suppressDefault = event.isConsumed ||
                resolveInteractions(contextSnapshot.part).suppressesDefaultContextMenu() ||
                resolveInteractions(rootPart).suppressesDefaultContextMenu()
            if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
            tracker.cancelPrimary()
        }
        pressedPart = null
    }

    fun cancel(resetLongPress: Boolean) {
        longPressJob?.cancel()
        longPressJob = null
        tracker.cancelPending()
        pressedPart = null
        pendingPressPosition = null
        if (resetLongPress) longPressFired = false
    }

    fun removePart(part: P) {
        val wasPressed = pressedPart == part
        tracker.removePart(part)
        if (wasPressed) cancel(resetLongPress = true)
    }
}

internal fun <P : Any> Modifier.nativePartInteractionRoot(
    dispatcher: NativePartInteractionDispatcher<P>,
    scope: CoroutineScope,
    touchSlop: Float,
): Modifier = this
    .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) {
        dispatcher.onPress(it, scope)
    }
    .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) {
        dispatcher.onMove(it, touchSlop)
    }
    .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) {
        dispatcher.onRelease(it)
    }
    .nativeOnPointerEvent(PointerEventType.Scroll, pass = PointerEventPass.Initial) {
        dispatcher.cancel(resetLongPress = true)
    }
    .nativeOnPointerEvent(PointerEventType.Exit) {
        dispatcher.cancel(resetLongPress = true)
    }

internal fun <P : Any> Modifier.nativePartInteractionTarget(
    dispatcher: NativePartInteractionDispatcher<P>,
    part: P,
    onHoverChange: (Boolean) -> Unit,
): Modifier = Modifier
    .onGloballyPositioned { dispatcher.tracker.updatePartBounds(part, it) }
    .nativeOnPointerEvent(PointerEventType.Enter) {
        onHoverChange(true)
        dispatcher.resolveInteractions(part)?.onHoverChange?.invoke(true)
    }
    .nativeOnPointerEvent(PointerEventType.Exit) {
        onHoverChange(false)
        dispatcher.resolveInteractions(part)?.onHoverChange?.invoke(false)
    }
    .then(this)

@Composable
internal fun <P : Any> nativeTrackedPartModifier(
    modifier: Modifier,
    dispatcher: NativePartInteractionDispatcher<P>,
    part: P,
    enabled: Boolean,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    return nativeTrackedInteractionTarget(
        modifier = modifier,
        tracker = dispatcher.tracker,
        part = part,
        enabled = enabled,
        hovered = hovered,
        onHoverChange = onHoverChange,
        resolveInteractions = { dispatcher.resolveInteractions(it) },
        onRemovePart = dispatcher::removePart,
    )
}

@Composable
internal fun <P : Any> nativeTrackedInteractionTarget(
    modifier: Modifier,
    tracker: NativePartInteractionTracker<P>,
    part: P,
    enabled: Boolean,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
    resolveInteractions: (P) -> NativeInteractions?,
    onRemovePart: (P) -> Unit = tracker::removePart,
): Modifier {
    val currentHovered by rememberUpdatedState(hovered)
    val currentOnHoverChange by rememberUpdatedState(onHoverChange)
    val currentResolveInteractions by rememberUpdatedState(resolveInteractions)
    var activeHoverInteraction by remember(tracker, part) { mutableStateOf<NativeInteractions?>(null) }
    DisposableEffect(tracker, part, enabled) {
        onDispose {
            if (enabled && currentHovered) {
                currentOnHoverChange(false)
                activeHoverInteraction?.onHoverChange?.invoke(false)
            }
            activeHoverInteraction = null
            onRemovePart(part)
        }
    }
    if (!enabled) return modifier
    return Modifier
        .onGloballyPositioned { tracker.updatePartBounds(part, it) }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            onHoverChange(true)
            currentResolveInteractions(part)?.also { interactions ->
                activeHoverInteraction = interactions
                interactions.onHoverChange?.invoke(true)
            }
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            onHoverChange(false)
            (activeHoverInteraction ?: currentResolveInteractions(part))?.onHoverChange?.invoke(false)
            activeHoverInteraction = null
        }
        .then(modifier)
}

private fun PointerEvent.nativePointerButton(): NativePointerButton {
    if (changes.firstOrNull()?.type?.let { it != PointerType.Mouse } == true) {
        return NativePointerButton.Touch
    }
    return when {
        buttons.isSecondaryPressed -> NativePointerButton.Secondary
        buttons.isTertiaryPressed -> NativePointerButton.Tertiary
        buttons.isBackPressed -> NativePointerButton.Back
        buttons.isForwardPressed -> NativePointerButton.Forward
        buttons.isPrimaryPressed -> NativePointerButton.Primary
        else -> NativePointerButton.Touch
    }
}
