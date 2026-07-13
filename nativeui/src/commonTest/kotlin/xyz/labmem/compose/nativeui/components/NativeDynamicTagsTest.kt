package xyz.labmem.compose.nativeui.components

import kotlin.test.*

class NativeDynamicTagsTest {
    @Test
    fun controlledModeDistinguishesOmittedAndExplicitEmptyValue() {
        assertFalse(nativeDynamicTagsIsControlled(value = null, controlled = false))
        assertTrue(nativeDynamicTagsIsControlled(value = emptyList(), controlled = false))
        assertTrue(nativeDynamicTagsIsControlled(value = null, controlled = true))
    }

    @Test
    fun maxNormalizesNegativeValuesToZero() {
        assertNull(nativeDynamicTagsMax(null))
        assertEquals(0, nativeDynamicTagsMax(-1))
        assertEquals(3, nativeDynamicTagsMax(3))
    }

    @Test
    fun controllerBlocksActivationButAllowsDeactivationWhileDisabled() {
        val binding = NativeDynamicTagsControllerBinding()
        var activations = 0
        var deactivations = 0
        binding.activateTarget = { activations += 1 }
        binding.deactivateTarget = { deactivations += 1 }

        binding.disabled = true
        binding.activate()
        binding.deactivate()
        binding.disabled = false
        binding.activate()

        assertEquals(1, activations)
        assertEquals(1, deactivations)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeDynamicTagsController()
        var firstActivations = 0
        var secondActivations = 0
        val first = NativeDynamicTagsControllerActions(
            activate = { firstActivations += 1 },
            deactivate = {},
        )
        val second = NativeDynamicTagsControllerActions(
            activate = { secondActivations += 1 },
            deactivate = {},
        )

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.activate()

        assertEquals(0, firstActivations)
        assertEquals(1, secondActivations)
        controller.uninstall(second)
        controller.activate()
        assertEquals(1, secondActivations)
    }
}
