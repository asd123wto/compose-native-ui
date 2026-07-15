package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeCodeTest {
    @Test
    fun shellVariablesRequireBalancedBraces() {
        assertTrue(nativeCodeShellVariablePattern.matches("\$HOME"))
        assertTrue(nativeCodeShellVariablePattern.matches("\${HOME}"))
        assertFalse(nativeCodeShellVariablePattern.matches("\$HOME}"))
        assertFalse(nativeCodeShellVariablePattern.matches("\${HOME"))
    }
}
