package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for NativeSteps status derivation.
 *
 * @author ltty
 */
class NativeStepsTest {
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
