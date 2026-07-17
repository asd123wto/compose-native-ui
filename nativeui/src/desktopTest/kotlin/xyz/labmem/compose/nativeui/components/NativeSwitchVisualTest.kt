package xyz.labmem.compose.nativeui.components

import androidx.compose.material3.Text
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import xyz.labmem.compose.nativeui.theme.NativeTheme
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NativeSwitchVisualTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun mediumSwitchTextContentsAreOpticallyCenteredInRail() {
        assertMediumSwitchTextContentCentered(checked = false)
        assertMediumSwitchTextContentCentered(checked = true)
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun assertMediumSwitchTextContentCentered(checked: Boolean) {
        val scene = ImageComposeScene(
            width = 240,
            height = 22,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeSwitch(
                    value = checked,
                    controlled = true,
                    railStyle = {
                        NativeSwitchRailStyle(
                            background = Color.Black,
                            border = Color.Transparent,
                            checkedTextColor = Color.Magenta,
                            uncheckedTextColor = Color.Magenta,
                        )
                    },
                    checkedContent = if (checked) {
                        { Text("自然赠予你，树冠 微风 肩头的暴雨") }
                    } else {
                        null
                    },
                    uncheckedContent = if (checked) {
                        null
                    } else {
                        { Text("片刻后生成，平衡 忠诚 不息的身体") }
                    },
                )
            }
        }

        try {
            val png = assertNotNull(scene.render().encodeToData(EncodedImageFormat.PNG))
            val image = assertNotNull(ImageIO.read(ByteArrayInputStream(png.bytes)))
            val glyphRows = buildList {
                for (y in 0 until image.height) {
                    for (x in 0 until image.width) {
                        val color = image.getRGB(x, y)
                        val alpha = color ushr 24 and 0xff
                        val red = color ushr 16 and 0xff
                        val green = color ushr 8 and 0xff
                        val blue = color and 0xff
                        if (alpha > 64 && red > 150 && green < 110 && blue > 150) add(y)
                    }
                }
            }
            assertTrue(glyphRows.isNotEmpty(), "Expected checked=$checked Switch content text to render")
            val glyphCenterY = (glyphRows.min() + glyphRows.max()) / 2f
            val railCenterY = (22 - 1) / 2f
            assertTrue(
                abs(glyphCenterY - railCenterY) <= 0.75f,
                "Expected checked=$checked Switch content center at $railCenterY, got $glyphCenterY",
            )
        } finally {
            scene.close()
        }
    }
}
