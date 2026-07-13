package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeAutoCompleteTest {
    @Test
    fun selectionUsesValueForEventButLabelForInput() {
        val option = NativeAutoCompleteOption(label = "Visible label", value = "stable-id")

        assertEquals(
            "Visible label",
            nativeAutoCompleteSelectionValue("query", option, append = false, clearAfterSelect = false),
        )
        assertEquals(
            "queryVisible label",
            nativeAutoCompleteSelectionValue("query", option, append = true, clearAfterSelect = false),
        )
        assertEquals(
            null,
            nativeAutoCompleteSelectionValue("query", option, append = true, clearAfterSelect = true),
        )
    }

    @Test
    fun keyboardPendingIndexWrapsAndRecoversMissingSelection() {
        assertEquals(0, nativeAutoCompleteNextPendingIndex(currentIndex = -1, offset = 1, targetCount = 3))
        assertEquals(2, nativeAutoCompleteNextPendingIndex(currentIndex = -1, offset = -1, targetCount = 3))
        assertEquals(0, nativeAutoCompleteNextPendingIndex(currentIndex = 2, offset = 1, targetCount = 3))
        assertEquals(2, nativeAutoCompleteNextPendingIndex(currentIndex = 0, offset = -1, targetCount = 3))
        assertEquals(-1, nativeAutoCompleteNextPendingIndex(currentIndex = 0, offset = 1, targetCount = 0))
    }

    @Test
    fun menuHeightRejectsNegativeInputAndKeepsThemeCap() {
        assertEquals(0.dp, nativeAutoCompleteResolvedMenuMaxHeight((-20).dp, 240.dp))
        assertEquals(120.dp, nativeAutoCompleteResolvedMenuMaxHeight(120.dp, 240.dp))
        assertEquals(240.dp, nativeAutoCompleteResolvedMenuMaxHeight(400.dp, 240.dp))
        assertEquals(0.dp, nativeAutoCompleteResolvedMenuMaxHeight(120.dp, (-1).dp))
    }

    @Test
    fun touchPressAndActiveScrollingRemainVisibleWithoutHover() {
        assertTrue(
            nativeInternalSelectOptionShowsFeedback(
                disabled = false,
                pressed = true,
                hovered = false,
                pending = false,
            ),
        )
        assertFalse(
            nativeInternalSelectOptionShowsFeedback(
                disabled = true,
                pressed = true,
                hovered = true,
                pending = true,
            ),
        )
        assertTrue(nativeAutoCompleteScrollbarVisible(hovered = false, scrollInProgress = true))
        assertTrue(nativeAutoCompleteScrollbarVisible(hovered = true, scrollInProgress = false))
        assertFalse(nativeAutoCompleteScrollbarVisible(hovered = false, scrollInProgress = false))
    }

    @Test
    fun controllerBindingHonorsDisabledState() {
        var focusCount = 0
        var blurCount = 0
        val inputController = NativeInputController().apply {
            focusAction = { focusCount += 1 }
            blurAction = { blurCount += 1 }
        }
        val binding = NativeAutoCompleteControllerBinding().apply {
            this.inputController = inputController
            disabled = true
        }

        binding.focus()
        binding.blur()
        assertEquals(0, focusCount)
        assertEquals(1, blurCount)

        binding.disabled = false
        binding.focus()
        assertEquals(1, focusCount)
    }

    @Test
    fun staleOwnerCannotClearNewControllerActions() {
        val controller = NativeAutoCompleteController()
        var ownerOneFocusCount = 0
        var ownerTwoFocusCount = 0
        val ownerOne = NativeAutoCompleteControllerActions(
            focus = { ownerOneFocusCount += 1 },
            blur = {},
        )
        val ownerTwo = NativeAutoCompleteControllerActions(
            focus = { ownerTwoFocusCount += 1 },
            blur = {},
        )

        controller.install(ownerOne)
        controller.install(ownerTwo)
        controller.uninstall(ownerOne)
        controller.focus()

        assertEquals(0, ownerOneFocusCount)
        assertEquals(1, ownerTwoFocusCount)

        controller.uninstall(ownerTwo)
        controller.focus()
        assertEquals(1, ownerTwoFocusCount)
    }
}
