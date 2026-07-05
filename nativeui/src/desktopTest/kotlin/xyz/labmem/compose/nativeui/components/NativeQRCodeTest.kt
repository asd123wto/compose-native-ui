package xyz.labmem.compose.nativeui.components

import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Regression tests for NativeQRCode matrix generation and icon placement.
 *
 * @author ltty
 */
class NativeQRCodeTest {
    @Test
    fun pngExportProducesScannableQRCode() {
        val text = "https://www.naiveui.com/"
        val bytes = nativeQRCodeToPngBytes(
            value = text,
            size = 160,
            padding = 16,
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H,
        )
        val image = assertNotNull(ImageIO.read(ByteArrayInputStream(bytes)))

        assertTrue(bytes.isNotEmpty())
        assertEquals(192, image.width)
        assertEquals(192, image.height)
        assertEquals(text, decodeNativeQRCodeImage(image.width, image.height) { pixels ->
            image.getRGB(0, 0, image.width, image.height, pixels, 0, image.width)
        })
    }

    @Test
    fun emptyValueUsesDashFallback() {
        val image = nativeQRCodeToBufferedImage(value = "", size = 140, padding = 16)

        assertEquals("-", decodeNativeQRCodeImage(image.width, image.height) { pixels ->
            image.getRGB(0, 0, image.width, image.height, pixels, 0, image.width)
        })
    }

    private fun decodeNativeQRCodeImage(
        width: Int,
        height: Int,
        fillPixels: (IntArray) -> Unit,
    ): String {
        val pixels = IntArray(width * height)
        fillPixels(pixels)
        val source = RGBLuminanceSource(width, height, pixels)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        return QRCodeReader().decode(bitmap).text
    }
}
