package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.*

class NativeSliderTest {
    @Test
    fun controlledNullUsesAnExplicitMinimumValue() {
        val uncontrolled = NativeSliderSingleValue(42f)

        assertFalse(nativeSliderIsControlled(value = null, controlled = false))
        assertEquals(
            uncontrolled,
            nativeSliderResolvedValue(
                value = null,
                uncontrolledValue = uncontrolled,
                controlled = false,
                range = false,
                min = 0f,
                max = 100f,
                step = NativeSliderStep.Fixed(1f),
                markValues = emptyList(),
            ),
        )
        assertTrue(nativeSliderIsControlled(value = null, controlled = true))
        assertEquals(
            NativeSliderSingleValue(0f),
            nativeSliderResolvedValue(
                value = null,
                uncontrolledValue = uncontrolled,
                controlled = true,
                range = false,
                min = 0f,
                max = 100f,
                step = NativeSliderStep.Fixed(1f),
                markValues = emptyList(),
            ),
        )
        assertEquals(
            NativeSliderRangeValue(10f, 10f),
            nativeSliderResolvedValue(
                value = null,
                uncontrolledValue = NativeSliderRangeValue(20f, 30f),
                controlled = true,
                range = true,
                min = 10f,
                max = 90f,
                step = NativeSliderStep.Fixed(1f),
                markValues = emptyList(),
            ),
        )
    }

    @Test
    fun invalidBoundsValuesAndStepsAreNormalizedSafely() {
        assertEquals(NativeSliderBounds(0f, 100f), nativeSliderResolveBounds(Float.NaN, Float.POSITIVE_INFINITY))
        assertEquals(NativeSliderBounds(10f, 90f), nativeSliderResolveBounds(90f, 10f))
        assertEquals(
            NativeSliderSingleValue(0f),
            nativeSliderNormalizeValue(
                value = NativeSliderSingleValue(Float.NaN),
                range = false,
                min = 0f,
                max = 100f,
                step = NativeSliderStep.Fixed(1f),
                markValues = emptyList(),
            ),
        )
        assertEquals(
            25f,
            nativeSliderSanitizeValue(
                candidate = Float.POSITIVE_INFINITY,
                current = 25f,
                direction = null,
                min = 0f,
                max = 100f,
                step = NativeSliderStep.Fixed(Float.NaN),
                markValues = listOf(Float.NaN, 50f),
            ),
        )
    }

    @Test
    fun decimalPrecisionSupportsScientificNotation() {
        assertEquals(7, nativeSliderPrecision(1e-7f))
        assertEquals(6, nativeSliderPrecision(1.25e-4f))
        assertEquals(0, nativeSliderPrecision(1e3f))
        assertEquals(0.0000003f, nativeSliderRound(0.00000025f, 7))
    }

    @Test
    fun unchangedSanitizedValuesDoNotDispatchAgain() {
        val current = NativeSliderSingleValue(50f)
        assertFalse(nativeSliderShouldEmitValue(current, current.copy()))
        assertTrue(nativeSliderShouldEmitValue(current, NativeSliderSingleValue(51f)))
    }

    @Test
    fun rtlAndReverseShareOnePhysicalDirectionModel() {
        assertFalse(nativeSliderPhysicalReverse(false, false, LayoutDirection.Ltr))
        assertTrue(nativeSliderPhysicalReverse(false, false, LayoutDirection.Rtl))
        assertFalse(nativeSliderPhysicalReverse(false, true, LayoutDirection.Rtl))
        assertTrue(nativeSliderPhysicalReverse(true, true, LayoutDirection.Rtl))

        assertEquals(
            0f,
            nativeSliderPositionToValue(10f, 100f, false, false, 0f, 100f, 20f),
        )
        assertEquals(
            100f,
            nativeSliderPositionToValue(10f, 100f, false, true, 0f, 100f, 20f),
        )
        assertEquals(-1, nativeSliderKeyboardDirection(Key.DirectionRight, false, physicalReverse = true))
        assertEquals(1, nativeSliderKeyboardDirection(Key.DirectionLeft, false, physicalReverse = true))
        assertEquals(-1, nativeSliderKeyboardDirection(Key.DirectionUp, true, physicalReverse = true))
        assertEquals(1, nativeSliderKeyboardDirection(Key.DirectionDown, true, physicalReverse = true))
        assertNull(nativeSliderKeyboardDirection(Key.Enter, false, physicalReverse = false))
    }

    @Test
    fun focusShowsTooltipAndSemanticsReportOnlyEvenSteps() {
        assertTrue(
            nativeSliderShouldShowTooltip(
                index = 1,
                range = true,
                showTooltip = false,
                hoverIndex = -1,
                focusIndex = 1,
                activeIndex = 1,
                dragging = false,
            ),
        )
        assertFalse(
            nativeSliderShouldShowTooltip(
                index = 0,
                range = true,
                showTooltip = true,
                hoverIndex = -1,
                focusIndex = -1,
                activeIndex = -1,
                dragging = false,
            ),
        )
        assertEquals(9, nativeSliderSemanticsSteps(0f, 100f, NativeSliderStep.Fixed(10f)))
        assertEquals(0, nativeSliderSemanticsSteps(0f, 95f, NativeSliderStep.Fixed(10f)))
        assertEquals(0, nativeSliderSemanticsSteps(0f, 100f, NativeSliderStep.Mark))
    }
}
