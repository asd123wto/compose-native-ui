package xyz.labmem.compose.nativeui.components

import android.icu.text.BreakIterator
import java.util.*

private val NativeAndroidGraphemeIterator = object : ThreadLocal<BreakIterator>() {
    override fun initialValue(): BreakIterator = BreakIterator.getCharacterInstance(Locale.ROOT)
}

internal actual fun nativeCountGraphemes(value: String): Int {
    if (value.isEmpty()) return 0
    return runCatching {
        val iterator = NativeAndroidGraphemeIterator.get() ?: BreakIterator.getCharacterInstance(Locale.ROOT)
        iterator.setText(value)
        var count = 0
        var boundary = iterator.first()
        while (boundary != BreakIterator.DONE) {
            val next = iterator.next()
            if (next == BreakIterator.DONE) break
            count += 1
            boundary = next
        }
        count
    }.getOrElse {
        // Android host tests expose API stubs without ICU data. Devices still use ICU above.
        nativeCountGraphemesFallback(value)
    }
}
