package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.*

class NativeRadioTest {
    @Test
    fun controlledNullIsDistinctFromUncontrolledDefault() {
        assertFalse(nativeRadioGroupIsControlled(value = null, controlled = false))
        assertEquals(
            "default",
            nativeRadioGroupResolvedValue(value = null, uncontrolledValue = "default", controlled = false),
        )
        assertTrue(nativeRadioGroupIsControlled(value = null, controlled = true))
        assertNull(nativeRadioGroupResolvedValue(value = null, uncontrolledValue = "default", controlled = true))
        assertTrue(nativeRadioGroupIsControlled(value = "external", controlled = false))
        assertEquals(
            "external",
            nativeRadioGroupResolvedValue(value = "external", uncontrolledValue = "default", controlled = false),
        )
        assertEquals("item", nativeRadioResolvedName(name = "item", groupName = "group"))
        assertEquals("group", nativeRadioResolvedName(name = null, groupName = "group"))
        assertNull(nativeRadioResolvedName(name = null, groupName = null))
    }

    @Test
    fun keyboardNavigationSkipsDisabledAndWraps() {
        val enabled = listOf(true, false, true, false)
        assertEquals(2, nativeRadioNextEnabledPosition(currentPosition = 0, offset = 1, enabled = enabled))
        assertEquals(0, nativeRadioNextEnabledPosition(currentPosition = 2, offset = 1, enabled = enabled))
        assertEquals(2, nativeRadioNextEnabledPosition(currentPosition = 0, offset = -1, enabled = enabled))
        assertEquals(0, nativeRadioNextEnabledPosition(currentPosition = -1, offset = 1, enabled = enabled))
        assertEquals(2, nativeRadioNextEnabledPosition(currentPosition = -1, offset = -1, enabled = enabled))
        assertEquals(-1, nativeRadioNextEnabledPosition(currentPosition = 0, offset = 1, enabled = emptyList()))
        assertEquals(-1, nativeRadioNextEnabledPosition(currentPosition = 0, offset = 1, enabled = listOf(false)))

        assertEquals(1, nativeRadioKeyboardOffset(Key.DirectionRight))
        assertEquals(1, nativeRadioKeyboardOffset(Key.DirectionDown))
        assertEquals(-1, nativeRadioKeyboardOffset(Key.DirectionLeft))
        assertEquals(-1, nativeRadioKeyboardOffset(Key.DirectionUp))
        assertNull(nativeRadioKeyboardOffset(Key.Spacebar))
    }

    @Test
    fun keyboardRegistryMovesFocusAndSelectionTogether() {
        val registry = NativeRadioKeyboardRegistry()
        val first = NativeRadioKeyboardItemBinding("first").apply { enabled = true }
        val disabled = NativeRadioKeyboardItemBinding("disabled").apply { enabled = false }
        var focusCount = 0
        var selectCount = 0
        val last = NativeRadioKeyboardItemBinding("last").apply {
            enabled = true
            focusAction = { focusCount += 1 }
            selectAction = { selectCount += 1 }
        }
        registry.register(first)
        registry.register(disabled)
        registry.register(last)

        assertTrue(registry.moveFrom("first", 1))
        assertEquals(1, focusCount)
        assertEquals(1, selectCount)
        registry.unregister("last")
        assertTrue(registry.moveFrom("first", 1))
        assertFalse(registry.moveFrom("missing", 1))
    }

    @Test
    fun buttonTrackEdgesMirrorInRtl() {
        assertEquals(0.5f, nativeRadioButtonEdgeX(100f, LayoutDirection.Ltr, start = true, inset = 0.5f))
        assertEquals(99.5f, nativeRadioButtonEdgeX(100f, LayoutDirection.Ltr, start = false, inset = 0.5f))
        assertEquals(99.5f, nativeRadioButtonEdgeX(100f, LayoutDirection.Rtl, start = true, inset = 0.5f))
        assertEquals(0.5f, nativeRadioButtonEdgeX(100f, LayoutDirection.Rtl, start = false, inset = 0.5f))
    }

    @Test
    fun staleOwnerCannotClearNewControllerActions() {
        val controller = NativeRadioController()
        var firstFocusCount = 0
        var secondFocusCount = 0
        val first = NativeRadioControllerActions(focus = { firstFocusCount += 1 }, blur = {})
        val second = NativeRadioControllerActions(focus = { secondFocusCount += 1 }, blur = {})

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.focus()
        assertEquals(0, firstFocusCount)
        assertEquals(1, secondFocusCount)

        controller.uninstall(second)
        controller.focus()
        assertEquals(1, secondFocusCount)
    }
}
