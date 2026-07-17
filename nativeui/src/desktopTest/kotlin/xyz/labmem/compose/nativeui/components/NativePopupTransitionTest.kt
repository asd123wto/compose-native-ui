package xyz.labmem.compose.nativeui.components

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class NativePopupTransitionTest {
    @Test
    fun exitUnmountWaitsForTargetFrameDurationAndFinalFrame() = runBlocking {
        val events = mutableListOf<String>()

        nativePopupAwaitExitAnimation(
            durationMillis = 150,
            awaitFrame = { events += "frame" },
            awaitDuration = { events += "delay:$it" },
        )

        assertEquals(listOf("frame", "delay:150", "frame"), events)
    }

    @Test
    fun zeroDurationExitUnmountsImmediately() = runBlocking {
        val events = mutableListOf<String>()

        nativePopupAwaitExitAnimation(
            durationMillis = 0,
            awaitFrame = { events += "frame" },
            awaitDuration = { events += "delay:$it" },
        )

        assertEquals(emptyList(), events)
    }
}
