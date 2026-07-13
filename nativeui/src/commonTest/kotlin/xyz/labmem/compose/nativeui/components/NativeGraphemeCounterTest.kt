package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeGraphemeCounterTest {
    @Test
    fun countsBasicAndCombiningText() {
        assertEquals(0, countNativeGraphemes(""))
        assertEquals(3, countNativeGraphemes("abc"))
        assertEquals(1, countNativeGraphemes("e\u0301"))
        assertEquals(1, countNativeGraphemes("\r\n"))
    }

    @Test
    fun countsEmojiClustersAsUserPerceivedCharacters() {
        assertEquals(1, countNativeGraphemes("\uD83C\uDDE8\uD83C\uDDF3"))
        assertEquals(1, countNativeGraphemes("\uD83D\uDC4D\uD83C\uDFFD"))
        assertEquals(
            1,
            countNativeGraphemes(
                "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66",
            ),
        )
        assertEquals(1, countNativeGraphemes("1\uFE0F\u20E3"))
    }

    @Test
    fun countsHangulAndIndicClusters() {
        assertEquals(1, countNativeGraphemes("\u1100\u1161"))
        assertEquals(1, countNativeGraphemes("\u0915\u094D\u0937"))
    }
}
