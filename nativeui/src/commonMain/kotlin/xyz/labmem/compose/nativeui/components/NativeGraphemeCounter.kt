package xyz.labmem.compose.nativeui.components

/**
 * 统计用户感知字符数量，用于 Input `maxlength` 的 grapheme 语义。
 *
 * @author ltty
 */
fun countNativeGraphemes(value: String): Int = nativeCountGraphemes(value)

internal expect fun nativeCountGraphemes(value: String): Int

/**
 * Portable fallback for environments without an ICU or Intl segmenter.
 *
 * It intentionally handles the user-facing clusters that matter to input
 * limits: CRLF, combining marks, Indic virama conjuncts, Hangul Jamo, emoji
 * modifiers/tags/ZWJ sequences, regional-indicator flags, and keycaps. Native
 * ICU/Intl implementations remain the preferred path when available.
 */
internal fun nativeCountGraphemesFallback(value: String): Int {
    if (value.isEmpty()) return 0
    var count = 0
    var index = 0
    var joinNext = false
    var regionalIndicatorRun = 0
    var previousCodePoint = -1
    var previousWasVirama = false
    var previousWasHangulJamo = false

    while (index < value.length) {
        val codePoint = value.nativeCodePointAt(index)
        val charCount = nativeCharCount(codePoint)
        val combining = nativeIsCombiningMark(codePoint) ||
            nativeIsVariationSelector(codePoint) ||
            nativeIsEmojiModifier(codePoint) ||
            nativeIsEmojiTag(codePoint) ||
            nativeIsIndicVirama(codePoint)
        val joinsPrevious = joinNext || previousWasVirama ||
            (previousWasHangulJamo && nativeIsHangulJamo(codePoint))

        when {
            previousCodePoint == 0x000D && codePoint == 0x000A -> Unit
            codePoint == 0x200D -> joinNext = true
            combining -> Unit
            joinsPrevious -> joinNext = false
            nativeIsRegionalIndicator(codePoint) -> {
                if (regionalIndicatorRun % 2 == 0) count += 1
                regionalIndicatorRun += 1
            }
            else -> count += 1
        }

        if (codePoint != 0x200D && !joinsPrevious) {
            joinNext = false
        }
        if (!nativeIsRegionalIndicator(codePoint)) {
            regionalIndicatorRun = 0
        }
        previousWasVirama = nativeIsIndicVirama(codePoint)
        previousWasHangulJamo = nativeIsHangulJamo(codePoint)
        previousCodePoint = codePoint
        index += charCount
    }
    return count.coerceAtLeast(1)
}

private fun String.nativeCodePointAt(index: Int): Int {
    val first = this[index]
    if (first.isHighSurrogate() && index + 1 < length) {
        val second = this[index + 1]
        if (second.isLowSurrogate()) {
            return ((first.code - 0xD800) shl 10) + (second.code - 0xDC00) + 0x10000
        }
    }
    return first.code
}

private fun nativeCharCount(codePoint: Int): Int = if (codePoint >= 0x10000) 2 else 1

private fun nativeIsCombiningMark(codePoint: Int): Boolean {
    return codePoint in 0x0300..0x036F ||
        codePoint in 0x1AB0..0x1AFF ||
        codePoint in 0x1DC0..0x1DFF ||
        codePoint in 0x20D0..0x20FF ||
        codePoint in 0xFE20..0xFE2F
}

private fun nativeIsVariationSelector(codePoint: Int): Boolean {
    return codePoint in 0xFE00..0xFE0F || codePoint in 0xE0100..0xE01EF
}

private fun nativeIsEmojiModifier(codePoint: Int): Boolean = codePoint in 0x1F3FB..0x1F3FF

private fun nativeIsEmojiTag(codePoint: Int): Boolean = codePoint in 0xE0020..0xE007F

private fun nativeIsRegionalIndicator(codePoint: Int): Boolean = codePoint in 0x1F1E6..0x1F1FF

private fun nativeIsIndicVirama(codePoint: Int): Boolean {
    return when (codePoint) {
        0x094D, // Devanagari
        0x09CD, // Bengali
        0x0A4D, // Gurmukhi
        0x0ACD, // Gujarati
        0x0B4D, // Oriya
        0x0BCD, // Tamil
        0x0C4D, // Telugu
        0x0CCD, // Kannada
        0x0D4D, // Malayalam
        0x0DCA, // Sinhala
        0x0E3A, // Thai phinthu
        0x0F84, // Tibetan halanta
        -> true

        else -> false
    }
}

private fun nativeIsHangulJamo(codePoint: Int): Boolean {
    return codePoint in 0x1100..0x11FF ||
        codePoint in 0xA960..0xA97C ||
        codePoint in 0xD7B0..0xD7FB
}
