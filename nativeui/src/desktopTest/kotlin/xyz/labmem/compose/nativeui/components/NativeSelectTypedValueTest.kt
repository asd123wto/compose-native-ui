package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertEquals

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
    fun typedSelectKeysAcceptNaiveUiValueTypesOnly() {
        assertEquals("s:5:value", nativeTypedSelectKey("value"))
        assertEquals("n:42", nativeTypedSelectKey(42))
        assertFailsWith<IllegalArgumentException> {
            nativeTypedSelectKey(listOf("not", "a", "select", "value"))
        }
    }
}
