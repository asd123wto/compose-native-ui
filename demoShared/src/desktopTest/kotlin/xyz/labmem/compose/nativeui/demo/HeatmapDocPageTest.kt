package xyz.labmem.compose.nativeui.demo

import kotlin.test.Test
import kotlin.test.assertEquals

class HeatmapDocPageTest {
    @Test
    fun hexColorsAreParsedAsSrgbChannels() {
        val color = nativeHeatmapParseHexColor("#9be9a8")

        assertEquals(0x9B / 255f, color.red)
        assertEquals(0xE9 / 255f, color.green)
        assertEquals(0xA8 / 255f, color.blue)
        assertEquals(1f, color.alpha)
        color.colorSpace
    }

    @Test
    fun alphaHexColorsKeepAlphaChannel() {
        val color = nativeHeatmapParseHexColor("#809be9a8")

        assertEquals(0x80 / 255f, color.alpha)
        assertEquals(0x9B / 255f, color.red)
        color.colorSpace
    }
}
