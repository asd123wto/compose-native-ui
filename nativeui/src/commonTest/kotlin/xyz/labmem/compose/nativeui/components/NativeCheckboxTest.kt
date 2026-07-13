package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.state.ToggleableState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeCheckboxTest {
    @Test
    fun groupControlledModeIncludesExplicitEmptyState() {
        assertFalse(nativeCheckboxGroupIsControlled(value = null, controlled = false))
        assertTrue(nativeCheckboxGroupIsControlled(value = emptyList(), controlled = false))
        assertTrue(nativeCheckboxGroupIsControlled(value = null, controlled = true))
    }

    @Test
    fun groupTogglePreservesOrderAndRemovesOneMatchingValue() {
        assertEquals(
            listOf<Any>("a", "b", "c"),
            nativeCheckboxGroupToggle(listOf("a", "b"), value = "c", checked = false),
        )
        assertEquals(
            listOf<Any>("a", "b"),
            nativeCheckboxGroupToggle(listOf("a", "b"), value = "b", checked = false),
        )
        assertEquals(
            listOf<Any>("a", "b"),
            nativeCheckboxGroupToggle(listOf("a", "b", "b"), value = "b", checked = true),
        )
    }

    @Test
    fun groupLimitsBlockOnlyTheDirectionThatWouldViolateThem() {
        assertFalse(nativeCheckboxGroupCanToggle(count = 1, checked = true, min = 1, max = 3))
        assertTrue(nativeCheckboxGroupCanToggle(count = 2, checked = true, min = 1, max = 3))
        assertFalse(nativeCheckboxGroupCanToggle(count = 3, checked = false, min = 1, max = 3))
        assertTrue(nativeCheckboxGroupCanToggle(count = 2, checked = false, min = 1, max = 3))
    }

    @Test
    fun indeterminateStateTakesSemanticPriority() {
        assertEquals(ToggleableState.Off, nativeCheckboxToggleableState(false, false))
        assertEquals(ToggleableState.On, nativeCheckboxToggleableState(true, false))
        assertEquals(ToggleableState.Indeterminate, nativeCheckboxToggleableState(false, true))
        assertEquals(ToggleableState.Indeterminate, nativeCheckboxToggleableState(true, true))
    }

    @Test
    fun controllerUsesLatestEnabledState() {
        val binding = NativeCheckboxControllerBinding()
        var focuses = 0
        binding.focusTarget = { focuses += 1 }

        binding.enabled = false
        binding.focus()
        binding.enabled = true
        binding.focus()

        assertEquals(1, focuses)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeCheckboxController()
        var firstFocuses = 0
        var secondFocuses = 0
        val first = NativeCheckboxControllerActions(
            focus = { firstFocuses += 1 },
            blur = {},
        )
        val second = NativeCheckboxControllerActions(
            focus = { secondFocuses += 1 },
            blur = {},
        )

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.focus()

        assertEquals(0, firstFocuses)
        assertEquals(1, secondFocuses)
        controller.uninstall(second)
        controller.focus()
        assertEquals(1, secondFocuses)
    }
}
