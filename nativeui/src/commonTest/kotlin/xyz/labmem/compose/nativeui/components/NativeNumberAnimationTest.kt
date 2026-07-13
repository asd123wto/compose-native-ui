package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeNumberAnimationTest {
    @Test
    fun controllerBindingBlocksReplayWhileAnimationIsRunning() {
        val binding = NativeNumberAnimationControllerBinding()
        var plays = 0
        binding.playTarget = { plays += 1 }

        binding.animating = true
        binding.play()
        binding.animating = false
        binding.play()

        assertEquals(1, plays)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeNumberAnimationController()
        var firstPlays = 0
        var secondPlays = 0
        val first = NativeNumberAnimationControllerActions(play = { firstPlays += 1 })
        val second = NativeNumberAnimationControllerActions(play = { secondPlays += 1 })

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.play()

        assertEquals(0, firstPlays)
        assertEquals(1, secondPlays)
        controller.uninstall(second)
        controller.play()
        assertEquals(1, secondPlays)
    }
}
