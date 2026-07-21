package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class NativeImagePainterTest {
    @Test
    fun loadingAndErrorStatesRemainExplicit() {
        assertSame(NativePainterLoadResult.Loading, NativePainterLoadResult.Loading)
        val cause = IllegalStateException("decode failed")
        assertSame(cause, NativePainterLoadResult.Error(cause).cause)
    }

    @Test
    fun rasterSizeRequiresTwoPositiveDimensions() {
        assertNull(nativeImageNormalizedRasterSize(null))
        assertNull(nativeImageNormalizedRasterSize(IntSize.Zero))
        assertNull(nativeImageNormalizedRasterSize(IntSize(64, 0)))
        assertNull(nativeImageNormalizedRasterSize(IntSize(-1, 64)))
        assertEquals(IntSize(64, 48), nativeImageNormalizedRasterSize(IntSize(64, 48)))
        assertEquals(IntSize(4096, 4096), nativeImageNormalizedRasterSize(IntSize(8192, 5000)))
    }

    @Test
    fun decodeFailureKeepsAConcreteCause() = runTest {
        val result = nativeImageLoadBitmapResult("unsupported-scheme://missing-image")

        val cause = assertNotNull(result.exceptionOrNull())
        assertTrue(cause.message?.contains("unsupported-scheme", ignoreCase = true) == true)
    }

    @Test
    fun costAwareCacheEvictsLeastRecentlyUsedEntries() {
        val cache = NativeCostLruCache<String, String>(
            maxEntries = 2,
            maxCost = 10,
            costOf = { it.length.toLong() },
        )

        cache.put("first", "1234")
        cache.put("second", "12")
        assertNotNull(cache.get("first"))
        cache.put("third", "123")

        assertNull(cache.get("second"))
        assertEquals("1234", cache.get("first"))
        assertEquals("123", cache.get("third"))
        assertEquals(7L, cache.totalCost)
    }

    @Test
    fun costAwareCacheRejectsAnEntryLargerThanItsBudget() {
        val cache = NativeCostLruCache<String, String>(
            maxEntries = 4,
            maxCost = 4,
            costOf = { it.length.toLong() },
        )

        cache.put("small", "1234")
        cache.put("oversized", "12345")

        assertEquals(1, cache.size)
        assertNull(cache.get("oversized"))
        assertEquals(4L, cache.totalCost)
    }

    @Test
    fun costAwareCacheSerializesConcurrentReadsWritesAndClears() = runTest {
        val cache = NativeCostLruCache<Int, String>(
            maxEntries = 16,
            maxCost = 64,
            costOf = { it.length.toLong() },
        )

        coroutineScope {
            repeat(8) { worker ->
                launch(Dispatchers.Default) {
                    repeat(500) { index ->
                        val key = (worker * 500 + index) % 32
                        cache.put(key, "value-$key")
                        cache.get((key + 7) % 32)
                        if (index % 137 == 0) cache.clear()
                    }
                }
            }
        }

        assertTrue(cache.size <= 16)
        assertTrue(cache.totalCost in 0L..64L)
    }
}
