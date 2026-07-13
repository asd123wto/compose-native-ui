package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeColorPickerTest {
    @Test
    fun initialDefaultUsesOnlyTheInitialModeAndAlphaConfiguration() {
        val initial = nativeColorPickerInitialValue(
            defaultValue = null,
            modes = listOf(NativeColorPickerMode.Hex),
            showAlpha = false,
        )

        assertEquals("#000000", initial)
        assertEquals(
            "rgba(0, 0, 0, 1)",
            nativeColorPickerInitialValue(
                defaultValue = null,
                modes = listOf(NativeColorPickerMode.Rgb),
                showAlpha = true,
            ),
        )
        assertEquals(
            "custom",
            nativeColorPickerInitialValue(
                defaultValue = "custom",
                modes = listOf(NativeColorPickerMode.Rgb),
                showAlpha = true,
            ),
        )
    }

    @Test
    fun controllerBindingUsesLatestDisabledState() {
        val binding = NativeColorPickerControllerBinding()
        var focuses = 0
        var blurs = 0
        var opens = 0
        var closes = 0
        var clears = 0
        binding.focusTarget = { focuses += 1 }
        binding.blurTarget = { blurs += 1 }
        binding.openTarget = { opens += 1 }
        binding.closeTarget = { closes += 1 }
        binding.clearTarget = { clears += 1 }

        binding.disabled = true
        binding.focus()
        binding.open()
        binding.clear()
        binding.blur()
        binding.close()
        binding.disabled = false
        binding.focus()
        binding.open()
        binding.clear()

        assertEquals(1, focuses)
        assertEquals(1, blurs)
        assertEquals(1, opens)
        assertEquals(1, closes)
        assertEquals(1, clears)
    }

    @Test
    fun staleControllerOwnerCannotClearLatestOwner() {
        val controller = NativeColorPickerController()
        var firstOpens = 0
        var secondOpens = 0
        fun actions(open: () -> Unit) = NativeColorPickerControllerActions(
            focus = {},
            blur = {},
            open = open,
            close = {},
            clear = {},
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
