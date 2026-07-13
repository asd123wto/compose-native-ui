package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeLazyScrollbarEstimateIndexTest {
    @Test
    fun largeUniformListsUseTheBaselineWithoutEnumeratingItems() {
        val estimates = NativeLazyScrollbarEstimateIndex(
            totalItemsCount = 100_000,
            baselineItemSizePx = 32.0,
        )

        assertEquals(3_200_000.0, estimates.estimatedItemsSize())
        assertEquals(1_600_000.0, estimates.estimatedItemsSizeBefore(50_000))
        assertEquals(3_200_000.0, estimates.estimatedItemsSizeBefore(Int.MAX_VALUE))
    }

    @Test
    fun measuredItemsContributeSparsePrefixCorrections() {
        val estimates = NativeLazyScrollbarEstimateIndex(
            totalItemsCount = 10,
            baselineItemSizePx = 20.0,
        )

        assertTrue(estimates.updateMeasuredSize(index = 2, sizePx = 35.0))
        assertTrue(estimates.updateMeasuredSize(index = 7, sizePx = 10.0))

        assertEquals(40.0, estimates.estimatedItemsSizeBefore(2))
        assertEquals(75.0, estimates.estimatedItemsSizeBefore(3))
        assertEquals(205.0, estimates.estimatedItemsSize())

        assertTrue(estimates.updateMeasuredSize(index = 2, sizePx = 20.0))
        assertFalse(estimates.updateMeasuredSize(index = -1, sizePx = 40.0))
        assertFalse(estimates.updateMeasuredSize(index = 10, sizePx = 40.0))
        assertEquals(190.0, estimates.estimatedItemsSize())
    }

    @Test
    fun outOfOrderMeasurementsAndRemovalsKeepEveryPrefixAccurate() {
        val itemCount = 257
        val baseline = 24.0
        val estimates = NativeLazyScrollbarEstimateIndex(
            totalItemsCount = itemCount,
            baselineItemSizePx = baseline,
        )
        val expected = DoubleArray(itemCount) { baseline }

        for (index in itemCount - 1 downTo 0 step 7) {
            val size = 12.0 + (index % 43)
            expected[index] = size
            assertTrue(estimates.updateMeasuredSize(index, size))
        }
        for (index in 0 until itemCount step 11) {
            expected[index] = baseline
            estimates.updateMeasuredSize(index, baseline)
        }

        var prefix = 0.0
        for (index in 0..itemCount) {
            assertEquals(prefix, estimates.estimatedItemsSizeBefore(index), absoluteTolerance = 0.0001)
            if (index < itemCount) prefix += expected[index]
        }
        assertEquals(prefix, estimates.estimatedItemsSize(), absoluteTolerance = 0.0001)
    }

    @Test
    fun contentTypeBaselineSamplesTheWholeListWithBoundedWork() {
        var contentTypeReads = 0
        val baseline = nativeLazyScrollbarSampledBaselineItemSize(
            totalItemsCount = 10_000,
            fallbackItemSizePx = 24.0,
            itemContentType = { index ->
                contentTypeReads += 1
                if (index < 5_000) "compact" else "expanded"
            },
            estimatedItemSizeForContentType = { contentType ->
                when (contentType) {
                    "compact" -> 24.0
                    "expanded" -> 72.0
                    else -> null
                }
            },
        )

        assertEquals(48.0, baseline)
        assertEquals(64, contentTypeReads)
    }
}
