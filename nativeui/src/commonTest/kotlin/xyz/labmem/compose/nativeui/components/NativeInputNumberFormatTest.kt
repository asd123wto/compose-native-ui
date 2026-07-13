package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeInputNumberFormatTest {
    @Test
    fun fixedPrecisionUsesDecimalHalfUpRounding() {
        assertEquals("1.01", nativeFormatInputNumberValue(1.005, 2))
        assertEquals("-1.01", nativeFormatInputNumberValue(-1.005, 2))
        assertEquals("2.68", nativeFormatInputNumberValue(2.675, 2))
        assertEquals("-2.68", nativeFormatInputNumberValue(-2.675, 2))
        assertEquals("1", nativeFormatInputNumberValue(0.5, 0))
        assertEquals("-1", nativeFormatInputNumberValue(-0.5, 0))
    }

    @Test
    fun fixedPrecisionHandlesCarryPaddingAndScientificValues() {
        assertEquals("1.000", nativeFormatInputNumberValue(0.9999, 3))
        assertEquals("10.00", nativeFormatInputNumberValue(9.995, 2))
        assertEquals("1.200", nativeFormatInputNumberValue(1.2, 3))
        assertEquals("0.00000010", nativeFormatInputNumberValue(1e-7, 8))
        assertEquals("100000000000000000000.00", nativeFormatInputNumberValue(1e20, 2))
        assertEquals("0.00", nativeFormatInputNumberValue(-0.0, 2))
    }

    @Test
    fun unspecifiedPrecisionProducesPlainTrimmedValues() {
        assertEquals("0.0000001", nativeFormatInputNumberValue(1e-7, null))
        assertEquals("100000000000000000000", nativeFormatInputNumberValue(1e20, null))
        assertEquals("1.23", nativeFormatInputNumberValue(1.2300, null))
        assertEquals("0", nativeFormatInputNumberValue(-0.0, null))
    }

    @Test
    fun numericRoundingMatchesFormattedValue() {
        assertEquals(1.01, nativeRoundInputNumberValue(1.005, 2))
        assertEquals(-1.01, nativeRoundInputNumberValue(-1.005, 2))
        assertEquals(1.0, nativeRoundInputNumberValue(0.5, 0))
        assertEquals(-1.0, nativeRoundInputNumberValue(-0.5, 0))
    }

    @Test
    fun precisionIsSafelyLimitedToToFixedRange() {
        assertEquals("2", nativeFormatInputNumberValue(1.5, -1))
        val maximumPrecision = nativeFormatInputNumberValue(1.0, NATIVE_FIXED_DECIMAL_MAX_PRECISION + 1)
        assertEquals("1." + "0".repeat(NATIVE_FIXED_DECIMAL_MAX_PRECISION), maximumPrecision)
    }
}
