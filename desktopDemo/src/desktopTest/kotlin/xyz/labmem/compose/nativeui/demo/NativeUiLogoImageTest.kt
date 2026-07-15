package xyz.labmem.compose.nativeui.demo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NativeUiLogoImageTest {
    @Test
    fun packagedNativeUiLogoCanBeRasterizedForAwtIntegrations() {
        val image = requireNotNull(nativeUiLogoImage(64))

        assertEquals(64, image.width)
        assertEquals(64, image.height)
        assertTrue(image.getRGB(32, 32).ushr(24) > 0)
    }
}
