package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Regression tests for NativeLoadingBar progress state transitions.
 *
 * @author ltty
 */
class NativeLoadingBarTest {
    @Test
    fun startBeginsFromZeroAndTargetsEightyPercentLikeNaive() {
        val state = NativeLoadingBarState()

        state.start()

        assertTrue(state.active)
        assertFalse(state.erroring)
        assertEquals(0f, state.progress)
        assertEquals(0.8f, state.targetProgress)
        assertEquals(NativeLoadingBarStatus.Starting, state.status)
    }

    @Test
    fun updateClampsManualProgressBeforeCompletion() {
        val state = NativeLoadingBarState()

        state.update(2f)

        assertTrue(state.active)
        assertEquals(0.95f, state.targetProgress)
        assertEquals(NativeLoadingBarStatus.Starting, state.status)

        state.update(-1f)

        assertEquals(0f, state.targetProgress)
    }

    @Test
    fun finishIsNoopWhenIdleAndCompletesWhenStarted() {
        val state = NativeLoadingBarState()

        state.finish()

        assertEquals(NativeLoadingBarStatus.Idle, state.status)
        assertEquals(0f, state.targetProgress)

        state.start()
        state.finish()

        assertFalse(state.active)
        assertFalse(state.erroring)
        assertEquals(1f, state.targetProgress)
        assertEquals(NativeLoadingBarStatus.Finishing, state.status)
    }

    @Test
    fun errorCanBeTriggeredWithoutStart() {
        val state = NativeLoadingBarState()

        state.error()

        assertFalse(state.active)
        assertTrue(state.erroring)
        assertEquals(1f, state.targetProgress)
        assertEquals(NativeLoadingBarStatus.Error, state.status)
    }

    @Test
    fun destroyResetsVisibleState() {
        val state = NativeLoadingBarState()

        state.start()
        state.setProgress(0.6f)
        state.destroy()

        assertFalse(state.active)
        assertFalse(state.erroring)
        assertEquals(0f, state.progress)
        assertEquals(0f, state.targetProgress)
        assertEquals(NativeLoadingBarStatus.Idle, state.status)
    }
}
