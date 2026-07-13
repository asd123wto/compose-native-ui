package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeTreeSelectTest {
    @Test
    fun controlledModeDistinguishesOmittedAndExplicitEmptyMultipleValues() {
        assertFalse(nativeTreeSelectIsControlled(false, null, null, controlled = false))
        assertTrue(nativeTreeSelectIsControlled(false, "leaf", null, controlled = false))
        assertFalse(nativeTreeSelectIsControlled(true, null, null, controlled = false))
        assertTrue(nativeTreeSelectIsControlled(true, null, emptyList(), controlled = false))
        assertTrue(nativeTreeSelectIsControlled(true, null, null, controlled = true))
    }

    @Test
    fun controllerUsesLatestDisabledAndSnapshotState() {
        val binding = NativeTreeSelectControllerBinding()
        var opens = 0
        binding.openTarget = { opens += 1 }
        binding.getCheckedDataTarget = {
            NativeTreeSelectDataSnapshot(keys = listOf("first"), options = listOf(null))
        }

        binding.disabled = true
        binding.open()
        binding.disabled = false
        binding.open()
        assertEquals(1, opens)
        assertEquals(listOf("first"), binding.getCheckedData().keys)

        binding.getCheckedDataTarget = {
            NativeTreeSelectDataSnapshot(keys = listOf("latest"), options = listOf(null))
        }
        assertEquals(listOf("latest"), binding.getCheckedData().keys)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeTreeSelectController()
        var firstOpens = 0
        var secondOpens = 0
        fun actions(open: () -> Unit) = NativeTreeSelectControllerActions(
            clear = {},
            focus = {},
            blur = {},
            focusInput = {},
            blurInput = {},
            open = open,
            close = {},
            getCheckedData = { NativeTreeSelectDataSnapshot(emptyList(), emptyList()) },
            getIndeterminateData = { NativeTreeSelectDataSnapshot(emptyList(), emptyList()) },
        )
        val first = actions { firstOpens += 1 }
        val second = actions { secondOpens += 1 }

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.open()

        assertEquals(0, firstOpens)
        assertEquals(1, secondOpens)
        controller.uninstall(second)
        controller.open()
        assertEquals(1, secondOpens)
    }
}
