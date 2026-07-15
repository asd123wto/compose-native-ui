package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
            kind = NativeInteractionKind.Click,
            event = event,
        )

        assertEquals(listOf("part", "root"), calls)
        assertFalse(event.isConsumed)
    }

    @Test
    fun rootTargetRunsOnlyOnce() {
        var calls = 0
        val root = NativeInteractions(onDoubleClick = { calls += 1 })

        dispatchNativeInteraction(
            part = root,
            root = root,
            kind = NativeInteractionKind.DoubleClick,
            event = NativePointerEvent(Offset.Zero, NativePointerButton.Primary, NativeKeyModifiers()),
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
}
