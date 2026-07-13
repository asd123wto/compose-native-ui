package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.key.Key
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeOverlayTriggerTest {
    @Test
    fun hoverFallsBackToClickWithoutMouseHover() {
        assertEquals(
            NativeTooltipTrigger.Click,
            nativeTooltipTriggerForCapabilities(NativeTooltipTrigger.Hover, supportsMouseHover = false),
        )
        assertEquals(
            NativePopoverTrigger.Click,
            nativePopoverTriggerForCapabilities(NativePopoverTrigger.Hover, supportsMouseHover = false),
        )
        assertEquals(
            NativeDropdownTrigger.Click,
            nativeDropdownTriggerForCapabilities(NativeDropdownTrigger.Hover, supportsMouseHover = false),
        )
    }

    @Test
    fun supportedHoverAndExplicitTriggersStayUnchanged() {
        assertEquals(
            NativeTooltipTrigger.Hover,
            nativeTooltipTriggerForCapabilities(NativeTooltipTrigger.Hover, supportsMouseHover = true),
        )
        assertEquals(
            NativePopoverTrigger.Focus,
            nativePopoverTriggerForCapabilities(NativePopoverTrigger.Focus, supportsMouseHover = false),
        )
        assertEquals(
            NativeDropdownTrigger.Manual,
            nativeDropdownTriggerForCapabilities(NativeDropdownTrigger.Manual, supportsMouseHover = false),
        )
    }

    @Test
    fun onlyClickTriggerDismissesAfterAnOutsideClick() {
        assertTrue(nativePopoverDismissesOnOutsideClick(NativePopoverTrigger.Click))
        assertFalse(nativePopoverDismissesOnOutsideClick(NativePopoverTrigger.Hover))
        assertFalse(nativePopoverDismissesOnOutsideClick(NativePopoverTrigger.Focus))
        assertFalse(nativePopoverDismissesOnOutsideClick(NativePopoverTrigger.Manual))
        assertTrue(nativeTooltipDismissesOnOutsideClick(NativeTooltipTrigger.Click))
        assertFalse(nativeTooltipDismissesOnOutsideClick(NativeTooltipTrigger.Hover))
        assertFalse(nativeTooltipDismissesOnOutsideClick(NativeTooltipTrigger.Focus))
        assertFalse(nativeTooltipDismissesOnOutsideClick(NativeTooltipTrigger.Manual))
    }

    @Test
    fun keyboardClickTriggerKeysMatchComposeButtonActivation() {
        assertTrue(nativeClickTriggerActivates(Key.Enter))
        assertTrue(nativeClickTriggerActivates(Key.NumPadEnter))
        assertTrue(nativeClickTriggerActivates(Key.Spacebar))
        assertFalse(nativeClickTriggerActivates(Key.Escape))
        assertFalse(nativeClickTriggerActivates(Key.DirectionDown))
    }

    @Test
    fun disabledDropdownNeverDisplaysOrInstallsKeyboardTrigger() {
        assertTrue(nativeDropdownIsVisible(disabled = false, mergedShow = true))
        assertFalse(nativeDropdownIsVisible(disabled = true, mergedShow = true))
        assertTrue(
            nativeDropdownSupportsKeyboardTrigger(
                trigger = NativeDropdownTrigger.Click,
                disabled = false,
                keyboard = true,
            ),
        )
        assertFalse(
            nativeDropdownSupportsKeyboardTrigger(
                trigger = NativeDropdownTrigger.Hover,
                disabled = false,
                keyboard = true,
            ),
        )
        assertFalse(
            nativeDropdownSupportsKeyboardTrigger(
                trigger = NativeDropdownTrigger.Click,
                disabled = true,
                keyboard = true,
            ),
        )
        assertFalse(
            nativeDropdownSupportsKeyboardTrigger(
                trigger = NativeDropdownTrigger.Click,
                disabled = false,
                keyboard = false,
            ),
        )
    }

    @Test
    fun popoverControllerStaleOwnerCannotClearLatestOwner() {
        val controller = NativePopoverController()
        var firstShow = 0
        var secondShow = 0
        var positionSyncs = 0
        val first = NativePopoverControllerActions(
            setShow = { firstShow += 1 },
            syncPosition = {},
        )
        val second = NativePopoverControllerActions(
            setShow = { secondShow += 1 },
            syncPosition = { positionSyncs += 1 },
        )

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.setShow(true)
        controller.syncPosition()

        assertEquals(0, firstShow)
        assertEquals(1, secondShow)
        assertEquals(1, positionSyncs)
        controller.uninstall(second)
        controller.setShow(false)
        assertEquals(1, secondShow)
    }

    @Test
    fun dropdownControllerReadsLatestDisabledAndVisibleState() {
        val binding = NativeDropdownControllerBinding()
        var opened = 0
        var closed = 0
        binding.setShowTarget = { next -> if (next) opened += 1 else closed += 1 }

        binding.disabled = true
        binding.open()
        binding.toggle()
        binding.close()
        binding.disabled = false
        binding.shown = false
        binding.open()
        binding.toggle()
        binding.shown = true
        binding.toggle()

        assertEquals(2, opened)
        assertEquals(2, closed)
    }

    @Test
    fun dropdownControllerStaleOwnerCannotClearLatestOwner() {
        val controller = NativeDropdownController()
        var firstOpens = 0
        var secondOpens = 0
        val first = NativeDropdownControllerActions(
            open = { firstOpens += 1 },
            close = {},
            toggle = {},
        )
        val second = NativeDropdownControllerActions(
            open = { secondOpens += 1 },
            close = {},
            toggle = {},
        )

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
