package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeNumberAnimationFormatTest {
    @Test
    fun precisionUsesTheSharedDecimalHalfUpImplementation() {
        assertEquals("1.01", formatNativeNumberAnimation(1.005, precision = 2, locale = "en-US"))
        assertEquals("-1.01", formatNativeNumberAnimation(-1.005, precision = 2, locale = "en-US"))
        assertEquals("10.00", formatNativeNumberAnimation(9.995, precision = 2, locale = "en-US"))
        assertEquals("0.00", formatNativeNumberAnimation(-0.0, precision = 2, locale = "en-US"))
    }

    @Test
    fun localeControlsGroupingAndDecimalSeparators() {
        assertEquals(
            "1,234,567.90",
            formatNativeNumberAnimation(1_234_567.895, precision = 2, showSeparator = true, locale = "en-US"),
        )
        assertEquals(
            "1.234.567,90",
            formatNativeNumberAnimation(1_234_567.895, precision = 2, showSeparator = true, locale = "de-DE"),
        )
    }

    @Test
    fun largeValuesRemainPlainAndGroupable() {
        assertEquals(
            "100,000,000,000,000,000,000.00",
            formatNativeNumberAnimation(1e20, precision = 2, showSeparator = true, locale = "en-US"),
        )
    }

    @Test
    fun localeDigitAndMinusSymbolsArePreserved() {
        assertEquals(
            "\u2212\u2460,\u2461\u2462\u2463.\u2464\u24EA",
            nativeFormatNumberAnimationValueWithSeparators(
                value = -1_234.5,
                precision = 2,
                showSeparator = true,
                groupSeparator = ",",
                decimalSeparator = ".",
                minusSign = "\u2212",
                digitSymbols = listOf(
                    "\u24EA",
                    "\u2460",
                    "\u2461",
                    "\u2462",
                    "\u2463",
                    "\u2464",
                    "\u2465",
                    "\u2466",
                    "\u2467",
                    "\u2468",
                ),
            ),
        )
    }

    @Test
    fun precisionIsLimitedToTheToFixedRange() {
        val formatted = formatNativeNumberAnimation(
            value = 1.0,
            precision = NATIVE_FIXED_DECIMAL_MAX_PRECISION + 1,
            locale = "en-US",
        )
        assertEquals("1." + "0".repeat(NATIVE_FIXED_DECIMAL_MAX_PRECISION), formatted)
    }
}
