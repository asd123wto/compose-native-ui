package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeFormCommitGateTest {
    @Test
    fun onlyLatestRequestCanCommitAndRestoreInvalidatesIt() {
        val gate = NativeFormValidationCommitGate()
        val first = gate.begin()
        val second = gate.begin()

        assertFalse(gate.isCurrent(first))
        assertTrue(gate.isCurrent(second))

        gate.invalidate()

        assertFalse(gate.isCurrent(second))
    }
}
