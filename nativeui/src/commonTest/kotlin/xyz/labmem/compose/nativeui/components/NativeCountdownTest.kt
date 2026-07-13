package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeCountdownTest {
    @Test
    fun displayPrecisionRoundsUpAtTheDisplayedUnit() {
        assertEquals(NativeCountdownTimeInfo(0, 0, 2, 0, 2_000), nativeCountdownDisplayInfo(1_001, 0))
        assertEquals(NativeCountdownTimeInfo(0, 0, 1, 100, 1_100), nativeCountdownDisplayInfo(1_001, 1))
        assertEquals(NativeCountdownTimeInfo(0, 0, 1, 10, 1_010), nativeCountdownDisplayInfo(1_001, 2))
        assertEquals(NativeCountdownTimeInfo(0, 0, 1, 1, 1_001), nativeCountdownDisplayInfo(1_001, 3))
    }

    @Test
    fun timerDelayAlignsToTheNextRenderedValueWithoutBusyLooping() {
        assertEquals(1L, nativeCountdownNextDelayMillis(2_000, 0))
        assertEquals(34L, nativeCountdownNextDelayMillis(1_234, 1))
        assertEquals(32L, nativeCountdownNextDelayMillis(100, 2))
        assertEquals(1L, nativeCountdownNextDelayMillis(34, 3))
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeCountdownController()
        var firstResets = 0
        var secondResets = 0
        val first = NativeCountdownControllerActions(reset = { firstResets += 1 })
        val second = NativeCountdownControllerActions(reset = { secondResets += 1 })

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.reset()

        assertEquals(0, firstResets)
        assertEquals(1, secondResets)
        controller.uninstall(second)
        controller.reset()
        assertEquals(1, secondResets)
    }
}
