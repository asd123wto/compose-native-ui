package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeDescriptionsTest {
    @Test
    fun textPropsTakePrecedenceOverComposableSlots() {
        assertTrue(nativeDescriptionsTitleUsesText("Service details"))
        assertFalse(nativeDescriptionsTitleUsesText(""))
        assertFalse(nativeDescriptionsTitleUsesText(null))
        assertTrue(nativeDescriptionLabelUsesText("Status"))
        assertTrue(nativeDescriptionLabelUsesText(""))
        assertFalse(nativeDescriptionLabelUsesText(null))
    }

    @Test
    fun cellWidthsUseEveryPixelWithoutRoundingGaps() {
        val widths = nativeDescriptionsCellWidths(
            availableWidth = 101,
            totalUnits = 6,
            spans = listOf(2, 2, 2),
        )

        assertEquals(listOf(33, 34, 34), widths)
        assertEquals(101, widths.sum())
    }

    @Test
    fun naturalWidthFitsTheWidestSpanInAnUnboundedParent() {
        assertEquals(
            302,
            nativeDescriptionsNaturalWidth(
                totalUnits = 6,
                spans = listOf(2, 4),
                measuredWidths = listOf(75, 201),
            ),
        )
    }
}
