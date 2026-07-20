package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class NativeImagePainterTest {
    @Test
    fun loadingAndErrorStatesRemainExplicit() {
        assertSame(NativePainterLoadResult.Loading, NativePainterLoadResult.Loading)
        assertNull(NativePainterLoadResult.Error().cause)
    }

    @Test
    fun rasterSizeRequiresTwoPositiveDimensions() {
        assertNull(nativeImageNormalizedRasterSize(null))
        assertNull(nativeImageNormalizedRasterSize(IntSize.Zero))
        assertNull(nativeImageNormalizedRasterSize(IntSize(64, 0)))
        assertNull(nativeImageNormalizedRasterSize(IntSize(-1, 64)))
        assertEquals(IntSize(64, 48), nativeImageNormalizedRasterSize(IntSize(64, 48)))
    }
}
