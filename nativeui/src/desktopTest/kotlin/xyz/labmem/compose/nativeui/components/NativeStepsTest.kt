package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.EncodedImageFormat
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeTheme
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Regression tests for NativeSteps status derivation and compact indicator layout.
 *
 * @author ltty
 */
class NativeStepsTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun smallStepIndexesAreOpticallyCenteredInsideIndicators() {
        val scene = ImageComposeScene(
            width = 400,
            height = 32,
            density = Density(1f),
        ) {
            NativeTheme(darkTheme = false) {
                NativeSteps(
                    modifier = Modifier,
                    size = NativeSize.Small,
                    responsive = NativeResponsiveMode.Off,
                    steps = List(4) { NativeStepSpec() },
                )
            }
        }

        try {
            val png = assertNotNull(scene.render().encodeToData(EncodedImageFormat.PNG))
            val image = assertNotNull(ImageIO.read(ByteArrayInputStream(png.bytes)))
            repeat(4) { index ->
                val indicatorLeft = index * 100
                val glyphRows = buildList {
                    for (y in 0 until 22) {
                        for (x in indicatorLeft until indicatorLeft + 22) {
                            val color = image.getRGB(x, y)
                            val alpha = color ushr 24 and 0xff
                            val red = color ushr 16 and 0xff
                            val green = color ushr 8 and 0xff
                            val blue = color and 0xff
                            if (alpha > 64 && red > 180 && green > 180 && blue > 180) add(y)
                        }
                    }
                }
                assertTrue(glyphRows.isNotEmpty(), "Expected small step index ${index + 1} to render")
                val glyphCenterY = (glyphRows.min() + glyphRows.max()) / 2f
                val indicatorCenterY = (22 - 1) / 2f
                assertTrue(
                    kotlin.math.abs(glyphCenterY - indicatorCenterY) <= 0.75f,
                    "Expected small step index ${index + 1} center at $indicatorCenterY, got $glyphCenterY",
                )
            }
        } finally {
            scene.close()
        }
    }

    @Test
    fun stepStatusOverridesCurrentResolution() {
        assertEquals(
            NativeStepStatus.Error,
            nativeStepsResolveStatus(
                stepStatus = NativeStepStatus.Error,
                current = 3,
                stepsStatus = NativeStepStatus.Process,
                index = 1,
            ),
        )
        assertEquals(
            NativeStepStatus.Wait,
            nativeStepsResolveStatus(
                stepStatus = NativeStepStatus.Wait,
                current = 1,
                stepsStatus = NativeStepStatus.Error,
                index = 1,
            ),
        )
    }

    @Test
    fun unsetCurrentKeepsEveryStepInProcessLikeNaiveUndefined() {
        assertEquals(
            NativeStepStatus.Process,
            nativeStepsResolveStatus(
                stepStatus = null,
                current = null,
                stepsStatus = NativeStepStatus.Error,
                index = 4,
            ),
        )
    }

    @Test
    fun zeroCurrentMakesEveryStepWaitLikeNaiveDemoAllGrayState() {
        assertEquals(
            NativeStepStatus.Wait,
            nativeStepsResolveStatus(
                stepStatus = null,
                current = 0,
                stepsStatus = NativeStepStatus.Process,
                index = 1,
            ),
        )
        assertEquals(
            NativeStepStatus.Wait,
            nativeStepsResolveStatus(
                stepStatus = null,
                current = 0,
                stepsStatus = NativeStepStatus.Error,
                index = 4,
            ),
        )
    }

    @Test
    fun currentResolutionUsesOneBasedIndex() {
        assertEquals(
            NativeStepStatus.Process,
            nativeStepsResolveStatus(null, current = 1, stepsStatus = NativeStepStatus.Process, index = 1),
        )
        assertEquals(
            NativeStepStatus.Wait,
            nativeStepsResolveStatus(null, current = 1, stepsStatus = NativeStepStatus.Process, index = 2),
        )
        assertEquals(
            NativeStepStatus.Finish,
            nativeStepsResolveStatus(null, current = 3, stepsStatus = NativeStepStatus.Error, index = 2),
        )
        assertEquals(
            NativeStepStatus.Error,
            nativeStepsResolveStatus(null, current = 3, stepsStatus = NativeStepStatus.Error, index = 3),
        )
        assertEquals(
            NativeStepStatus.Wait,
            nativeStepsResolveStatus(null, current = 3, stepsStatus = NativeStepStatus.Error, index = 4),
        )
        assertEquals(
            NativeStepStatus.Finish,
            nativeStepsResolveStatus(null, current = 5, stepsStatus = NativeStepStatus.Process, index = 4),
        )
    }

    @Test
    fun responsiveStepsSwitchToVerticalUnderCompactWidth() {
        assertEquals(false, nativeStepsResolveVertical(false, NativeResponsiveMode.Auto, 520.dp))
        assertEquals(true, nativeStepsResolveVertical(false, NativeResponsiveMode.Auto, 519.dp))
        assertEquals(false, nativeStepsResolveVertical(false, NativeResponsiveMode.Off, 360.dp))
        assertEquals(true, nativeStepsResolveVertical(true, NativeResponsiveMode.Off, 960.dp))
    }
}
