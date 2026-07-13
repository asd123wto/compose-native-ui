package xyz.labmem.compose.nativeui.components

import kotlin.test.*

class NativeTimePickerTest {
    @Test
    fun controlledModeIncludesExplicitEmptyState() {
        assertFalse(nativeTimePickerIsControlled(null, null, controlled = false))
        assertTrue(nativeTimePickerIsControlled(0L, null, controlled = false))
        assertTrue(nativeTimePickerIsControlled(null, "00:00:00", controlled = false))
        assertTrue(nativeTimePickerIsControlled(null, null, controlled = true))
    }

    @Test
    fun formattedValueTakesPriorityWithoutRawFallback() {
        assertEquals(
            20L,
            nativeTimePickerResolveValue(value = 10L, formattedValue = "valid") { 20L },
        )
        assertNull(
            nativeTimePickerResolveValue(value = 10L, formattedValue = "invalid") { null },
        )
        assertEquals(
            10L,
            nativeTimePickerResolveValue(value = 10L, formattedValue = null) { error("unused") },
        )
    }

    @Test
    fun twelveHourLabelsUseTwelveForMidnightAndNoon() {
        assertEquals("12", nativeDisplayHourLabel(0, use12Hours = true))
        assertEquals("01", nativeDisplayHourLabel(1, use12Hours = true))
        assertEquals("11", nativeDisplayHourLabel(11, use12Hours = true))
        assertEquals("12", nativeDisplayHourLabel(12, use12Hours = true))
        assertEquals("01", nativeDisplayHourLabel(13, use12Hours = true))
        assertEquals("23", nativeDisplayHourLabel(23, use12Hours = false))
    }

    @Test
    fun controllerUsesLatestDisabledState() {
        val binding = NativeTimePickerControllerBinding()
        var focuses = 0
        binding.focusTarget = { focuses += 1 }

        binding.disabled = true
        binding.focus()
        binding.disabled = false
        binding.focus()

        assertEquals(1, focuses)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeTimePickerController()
        var firstFocuses = 0
        var secondFocuses = 0
        val first = NativeTimePickerControllerActions(
            focus = { firstFocuses += 1 },
            blur = {},
            open = {},
            close = {},
        )
        val second = NativeTimePickerControllerActions(
            focus = { secondFocuses += 1 },
            blur = {},
            open = {},
            close = {},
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
