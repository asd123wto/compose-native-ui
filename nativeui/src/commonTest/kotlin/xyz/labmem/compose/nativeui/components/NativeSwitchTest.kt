package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeSwitchTest {
    @Test
    fun controlledModeDistinguishesOmittedAndExplicitNullValue() {
        assertFalse(nativeSwitchIsControlled(value = null, controlled = false))
        assertTrue(nativeSwitchIsControlled(value = false, controlled = false))
        assertTrue(nativeSwitchIsControlled(value = null, controlled = true))
    }

    @Test
    fun nextValueUsesConfiguredCheckedAndUncheckedValues() {
        assertEquals("enabled", nativeSwitchNextValue(false, "enabled", "disabled"))
        assertEquals("disabled", nativeSwitchNextValue(true, "enabled", "disabled"))
    }
}
