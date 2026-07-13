@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

internal actual fun nativeCountGraphemes(value: String): Int {
    if (value.isEmpty()) return 0
    val segmentedCount = nativeWasmCountGraphemes(value)
    if (segmentedCount >= 0) return segmentedCount
    return nativeCountGraphemesFallback(value)
}

@JsFun("(value) => { if (typeof Intl.Segmenter !== 'function') return -1; const root = globalThis; const key = '__nativeUiGraphemeSegmenter'; const segmenter = root[key] || (root[key] = new Intl.Segmenter(undefined, { granularity: 'grapheme' })); let count = 0; for (const _ of segmenter.segment(value)) count += 1; return count; }")
private external fun nativeWasmCountGraphemes(value: String): Int
