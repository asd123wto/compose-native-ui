package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

/**
 * Regression tests for NativeSelect typed value mapping.
 *
 * @author ltty
 */
class NativeSelectTypedValueTest {
    @Test
    fun typedSelectKeysKeepStringAndNumberValuesDistinct() {
        assertNotEquals(nativeTypedSelectKey("1"), nativeTypedSelectKey(1))
        assertNotEquals(nativeTypedSelectKey("1.0"), nativeTypedSelectKey(1.0))
    }

    @Test
    fun typedSelectKeysKeepNumericTypesAndNaNVariantsDistinct() {
        val options = listOf<NativeTypedSelectEntry<Number>>(
            NativeTypedSelectOption("Int", 1),
            NativeTypedSelectOption("Long", 1L),
            NativeTypedSelectOption("Float", 1f),
            NativeTypedSelectOption("Double", 1.0),
            NativeTypedSelectOption("Float NaN", Float.NaN),
            NativeTypedSelectOption("Double NaN", Double.NaN),
        )
        val optionMap = typedSelectOptionMap(options)

        assertEquals(options.size, optionMap.size)
        assertEquals(1, optionMap.getValue(nativeTypedSelectKey(1)).value)
        assertEquals(1L, optionMap.getValue(nativeTypedSelectKey(1L)).value)
        assertEquals(1f, optionMap.getValue(nativeTypedSelectKey(1f)).value)
        assertEquals(1.0, optionMap.getValue(nativeTypedSelectKey(1.0)).value)
        assertEquals(Float.NaN, optionMap.getValue(nativeTypedSelectKey(Float.NaN)).value)
        assertEquals(Double.NaN, optionMap.getValue(nativeTypedSelectKey(Double.NaN)).value)
        assertEquals(nativeTypedSelectKey(Float.NaN), nativeTypedSelectKey(Float.NaN))
        assertEquals(nativeTypedSelectKey(Double.NaN), nativeTypedSelectKey(Double.NaN))
    }

    @Test
    fun typedSelectKeysAcceptNaiveUiValueTypesOnly() {
        assertEquals("s:5:value", nativeTypedSelectKey("value"))
        assertEquals("n:int:42", nativeTypedSelectKey(42))
        assertFailsWith<IllegalArgumentException> {
            nativeTypedSelectKey(listOf("not", "a", "select", "value"))
        }
    }
}
