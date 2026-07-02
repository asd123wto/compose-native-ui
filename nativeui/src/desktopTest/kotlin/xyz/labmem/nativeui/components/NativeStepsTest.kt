package xyz.labmem.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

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
    }
}
