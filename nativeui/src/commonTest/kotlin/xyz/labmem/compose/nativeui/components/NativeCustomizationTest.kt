package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.*

class NativeCustomizationTest {
    @Test
    fun consumedPartEventDoesNotBubbleToRoot() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(
            position = Offset(12f, 8f),
            button = NativePointerButton.Secondary,
            modifiers = NativeKeyModifiers(ctrl = true),
        )

        dispatchNativeInteraction(
            part = NativeInteractions(
                onContextClick = {
                    calls += "part"
                    it.consume()
                },
            ),
            root = NativeInteractions(onContextClick = { calls += "root" }),
            partIsRoot = false,
            kind = NativeInteractionKind.ContextClick,
            event = event,
        )

        assertEquals(listOf("part"), calls)
        assertTrue(event.isConsumed)
        assertEquals(Offset(12f, 8f), event.position)
        assertTrue(event.modifiers.ctrl)
    }

    @Test
    fun unconsumedPartEventBubblesToRoot() {
        val calls = mutableListOf<String>()
        val event = NativePointerEvent(
            position = Offset.Zero,
            button = NativePointerButton.Primary,
            modifiers = NativeKeyModifiers(),
        )

        dispatchNativeInteraction(
            part = NativeInteractions(onClick = { calls += "part" }),
            root = NativeInteractions(onClick = { calls += "root" }),
            partIsRoot = false,
            kind = NativeInteractionKind.Click,
            event = event,
        )

        assertEquals(listOf("part", "root"), calls)
        assertFalse(event.isConsumed)
    }

    @Test
    fun logicalRootTargetRunsOnlyOnceEvenWhenResolversReturnDifferentObjects() {
        var calls = 0

        dispatchNativeInteraction(
            part = NativeInteractions(onDoubleClick = { calls += 1 }),
            root = NativeInteractions(onDoubleClick = { calls += 1 }),
            partIsRoot = true,
            kind = NativeInteractionKind.DoubleClick,
            event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers()),
        )

        assertEquals(1, calls)
    }

    @Test
    fun distinctPartAndRootTargetsMayReuseTheSameInteractionObject() {
        val calls = mutableListOf<String>()
        val shared = NativeInteractions(onClick = { calls += "callback" })

        dispatchNativeInteraction(
            part = shared,
            root = shared,
            partIsRoot = false,
            kind = NativeInteractionKind.Click,
            event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers()),
        )

        assertEquals(listOf("callback", "callback"), calls)
    }

    @Test
    fun distinctFocusTargetsMayReuseTheSameInteractionObject() {
        val focusStates = mutableListOf<Boolean>()
        val shared = NativeInteractions(onFocusChange = { focusStates += it })

        dispatchNativeFocusChange(
            part = shared,
            root = shared,
            partIsRoot = false,
            focused = true,
        )

        assertEquals(listOf(true, true), focusStates)
    }

    @Test
    fun dispatcherUsesTheLogicalRootPartInsteadOfResolvedObjectIdentity() {
        var calls = 0
        val dispatcher = NativePartInteractionDispatcher(rootPart = "root").apply {
            resolveInteractions = { NativeInteractions(onClick = { calls += 1 }) }
        }

        dispatcher.dispatch(
            snapshot = NativePartPointerSnapshot(
                part = "root",
                position = Offset.Zero,
                button = NativePointerButton.Keyboard,
                modifiers = NativeKeyModifiers(),
            ),
            kind = NativeInteractionKind.Click,
        )

        assertEquals(1, calls)
    }

    @Test
    fun doubleClickTrackerRequiresSamePartButtonAndNearbyPosition() {
        val tracker = NativePartInteractionTracker("root")
        fun snapshot(
            part: String,
            position: Offset,
            button: NativePointerButton = NativePointerButton.Primary,
        ) = NativePartPointerSnapshot(
            part = part,
            position = position,
            button = button,
            modifiers = NativeKeyModifiers(),
        )

        assertFalse(tracker.isDoubleClick(snapshot("label", Offset(10f, 10f))))
        assertTrue(tracker.isDoubleClick(snapshot("label", Offset(12f, 11f))))
        assertFalse(tracker.isDoubleClick(snapshot("label", Offset(10f, 10f))))
        assertFalse(tracker.isDoubleClick(snapshot("label", Offset(100f, 100f))))
        assertFalse(tracker.isDoubleClick(snapshot("icon", Offset(100f, 100f))))
        assertFalse(
            tracker.isDoubleClick(
                snapshot("icon", Offset(100f, 100f), button = NativePointerButton.Keyboard),
            ),
        )
    }

    @Test
    fun pendingPointerTargetsCanBeReleasedOrCancelled() {
        val tracker = NativePartInteractionTracker("root")
        val primary = NativePartPointerSnapshot(
            part = "label",
            position = Offset(4f, 8f),
            button = NativePointerButton.Primary,
            modifiers = NativeKeyModifiers(),
        )
        val context = primary.copy(button = NativePointerButton.Secondary)

        tracker.rememberPrimary(primary)
        tracker.rememberContext(context)
        assertEquals(context, tracker.takeContext())
        assertEquals(primary, tracker.takePrimaryOrKeyboard())

        tracker.rememberPrimary(primary)
        tracker.rememberContext(context)
        tracker.cancelPending()
        assertEquals(null, tracker.takeContext())
        assertEquals(NativePointerButton.Keyboard, tracker.takePrimaryOrKeyboard().button)
    }

    @Test
    fun disablingOrRemovingDispatcherTargetsClearsPendingPointers() {
        fun snapshot(part: String) = NativePartPointerSnapshot(
            part = part,
            position = Offset.Zero,
            button = NativePointerButton.Primary,
            modifiers = NativeKeyModifiers(),
        )

        val disabledDispatcher = NativePartInteractionDispatcher(rootPart = "root")
        disabledDispatcher.tracker.rememberPrimary(snapshot("part"))
        disabledDispatcher.enabled = false
        assertEquals(NativePointerButton.Keyboard, disabledDispatcher.tracker.takePrimaryOrKeyboard().button)

        val removedDispatcher = NativePartInteractionDispatcher(rootPart = "root")
        removedDispatcher.tracker.rememberPrimary(snapshot("part"))
        removedDispatcher.removePart("part")
        assertEquals(NativePointerButton.Keyboard, removedDispatcher.tracker.takePrimaryOrKeyboard().button)
    }

    @Test
    fun trackerDropsBoundsForPartsThatAreNoLongerMounted() {
        val tracker = NativePartInteractionTracker("root")
        tracker.updatePartBounds("label", Rect(0f, 0f, 50f, 50f))
        tracker.updatePartBounds("icon", Rect(50f, 0f, 100f, 50f))

        assertEquals("label", tracker.targetPartAt(Offset(20f, 20f)))
        assertEquals("icon", tracker.targetPartAt(Offset(70f, 20f)))

        tracker.retainParts(setOf("icon"))

        assertEquals("root", tracker.targetPartAt(Offset(20f, 20f)))
        assertEquals("icon", tracker.targetPartAt(Offset(70f, 20f)))
    }

    @Test
    fun trackerDropsPendingAndDoubleClickStateForUnmountedParts() {
        val tracker = NativePartInteractionTracker("root")
        val primary = NativePartPointerSnapshot(
            part = "label",
            position = Offset.Zero,
            button = NativePointerButton.Primary,
            modifiers = NativeKeyModifiers(),
        )
        tracker.rememberPrimary(primary)
        tracker.rememberContext(primary.copy(button = NativePointerButton.Secondary))
        assertFalse(tracker.isDoubleClick(primary))

        tracker.retainParts(setOf("icon"))

        assertEquals(NativePointerButton.Keyboard, tracker.takePrimaryOrKeyboard().button)
        assertEquals(null, tracker.takeContext())
        assertFalse(tracker.isDoubleClick(primary))
    }

    @Test
    fun pointerGestureCancelsForConsumptionMissingChangeOrTouchSlop() {
        val origin = Offset(10f, 10f)

        assertFalse(shouldCancelNativePointerGesture(null, null, consumed = true, touchSlop = 8f))
        assertFalse(shouldCancelNativePointerGesture(origin, Offset(16f, 10f), consumed = false, touchSlop = 8f))
        assertTrue(shouldCancelNativePointerGesture(origin, Offset(19f, 10f), consumed = false, touchSlop = 8f))
        assertTrue(shouldCancelNativePointerGesture(origin, origin, consumed = true, touchSlop = 8f))
        assertTrue(shouldCancelNativePointerGesture(origin, null, consumed = false, touchSlop = 8f))
    }

    @Test
    fun loadingBehaviorRemainsEnabledHoveredAndFocused() {
        val state = nativeButtonBehaviorState(
            enabled = true,
            loading = true,
            hovered = true,
            pressed = false,
            keyPressed = false,
            focused = true,
        )

        assertTrue(state.enabled)
        assertFalse(state.disabled)
        assertTrue(state.loading)
        assertTrue(state.hovered)
        assertTrue(state.focused)
    }

    @Test
    fun contextMenuSuppressionIsExplicit() {
        assertFalse(NativeInteractions().suppressesDefaultContextMenu())
        assertTrue(
            NativeInteractions(
                contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
            ).suppressesDefaultContextMenu(),
        )
    }

    @Test
    fun pointerEventExposesWindowContextMenuAnchor() {
        val bounds = Rect(40f, 60f, 180f, 104f)
        val event = NativePointerEvent(
            position = Offset(12f, 8f),
            button = NativePointerButton.Secondary,
            modifiers = NativeKeyModifiers(shift = true),
            positionInWindow = Offset(92f, 84f),
            targetBoundsInWindow = bounds,
        )

        assertEquals(
            NativeContextMenuAnchor(
                positionInWindow = Offset(92f, 84f),
                targetBoundsInWindow = bounds,
            ),
            event.contextMenuAnchor,
        )
        assertTrue(event.modifiers.shift)
    }

    @Test
    fun pointerSnapshotPreservesWindowGeometry() {
        val bounds = Rect(10f, 20f, 110f, 70f)
        val event = NativePartPointerSnapshot(
            part = "label",
            position = Offset(8f, 6f),
            button = NativePointerButton.Primary,
            modifiers = NativeKeyModifiers(ctrl = true),
            positionInWindow = Offset(48f, 36f),
            targetBoundsInWindow = bounds,
        ).toEvent()

        assertEquals(Offset(48f, 36f), event.positionInWindow)
        assertEquals(bounds, event.targetBoundsInWindow)
        assertEquals(bounds, event.contextMenuAnchor?.targetBoundsInWindow)
    }

    @Test
    fun keyboardEventHasNoWindowAnchor() {
        val event = NativePointerEvent(
            position = Offset.Zero,
            button = NativePointerButton.Keyboard,
            modifiers = NativeKeyModifiers(),
        )

        assertEquals(null, event.positionInWindow)
        assertEquals(null, event.contextMenuAnchor)
    }

    @Test
    fun manualDropdownPositionFlipsAtWindowEdge() {
        var resolved = NativePopupPlacement.BottomStart
        val provider = NativeDropdownManualPositionProvider(
            placement = NativeDropdownPlacement.BottomStart,
            xPx = 90,
            yPx = 90,
            gapPx = 6,
            marginPx = 8,
            flip = true,
            onResolvedPlacement = { resolved = it },
        )

        val position = provider.calculatePosition(
            anchorBounds = IntRect.Zero,
            windowSize = IntSize(100, 100),
            layoutDirection = LayoutDirection.Ltr,
            popupContentSize = IntSize(30, 30),
        )

        assertEquals(IntOffset(62, 54), position)
        assertEquals(NativePopupPlacement.TopStart, resolved)
    }

    @Test
    fun inspectionCompositeKeysAcceptOnlyControlledScalars() {
        assertEquals(
            "Source:option-1:12",
            nativeInspectionCompositeKey(NativeTransferListSide.Source, "option-1", 12),
        )
        assertNull(nativeInspectionCompositeKey(null, null))
        assertNull(
            nativeInspectionCompositeKey(
                "row",
                object {
                    override fun toString(): String = error("Inspector must not stringify arbitrary values")
                },
            ),
        )
    }

    @Test
    fun treeSelectTagScopeKeepsSelectedKeyAndState() {
        val scope = NativeTreeSelectPartScope(
            part = NativeTreeSelectPart.Tag,
            nodeKey = "desktop",
            nodeType = NativeTreeSelectNodeType.Tag,
        )
        val state = NativeTreeSelectPartState(
            scope = scope,
            state = NativePartState(enabled = true, selected = true, expanded = true),
            pending = false,
        )

        assertEquals("desktop", state.nodeKey)
        assertEquals(NativeTreeSelectPart.Tag, state.part)
        assertEquals(NativeTreeSelectNodeType.Tag, state.nodeType)
        assertTrue(state.selected)
        assertTrue(state.expanded)
    }

    @Test
    fun mentionOptionScopeKeepsValuePendingAndActivePrefix() {
        val scope = NativeMentionPartScope(
            part = NativeMentionPart.Option,
            nodeKey = "alice",
            nodeType = NativeMentionNodeType.Option,
        )
        val state = NativeMentionPartState(
            scope = scope,
            state = NativePartState(enabled = true, focused = true),
            pending = true,
            activePrefix = "@",
        )

        assertEquals("alice", state.nodeKey)
        assertEquals(NativeMentionPart.Option, state.part)
        assertEquals(NativeMentionNodeType.Option, state.nodeType)
        assertTrue(state.pending)
        assertTrue(state.focused)
        assertEquals("@", state.activePrefix)
    }

    @Test
    fun disabledDispatcherSkipsBuiltInAndOperationEvents() {
        val calls = mutableListOf<String>()
        val dispatcher = NativePartInteractionDispatcher(rootPart = "root").apply {
            isPartEnabled = { it != "disabled" }
            resolveInteractions = { part ->
                NativeInteractions(onClick = { calls += part })
            }
        }
        dispatcher.tracker.rememberPrimary(
            NativePartPointerSnapshot(
                part = "disabled",
                position = Offset.Zero,
                button = NativePointerButton.Primary,
                modifiers = NativeKeyModifiers(),
            ),
        )

        dispatcher.performClick(ownerPart = "disabled") { calls += "built-in" }

        assertTrue(calls.isEmpty())
    }
}
