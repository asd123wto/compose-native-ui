@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

private data class NativeWasmNumberSymbols(
    val groupSeparator: String,
    val decimalSeparator: String,
    val minusSign: String,
    val digitSymbols: List<String>,
)

private val nativeWasmNumberSymbolsCache = mutableMapOf<String, NativeWasmNumberSymbols>()

internal actual fun nativeFormatNumberAnimationValue(
    value: Double,
    precision: Int,
    showSeparator: Boolean,
    locale: String?,
): String {
    val symbols = nativeWasmNumberSymbols(locale)
    return nativeFormatNumberAnimationValueWithSeparators(
        value = value,
        precision = precision,
        showSeparator = showSeparator,
        groupSeparator = symbols.groupSeparator,
        decimalSeparator = symbols.decimalSeparator,
        minusSign = symbols.minusSign,
        digitSymbols = symbols.digitSymbols,
    )
}

private fun nativeWasmNumberSymbols(locale: String?): NativeWasmNumberSymbols {
    return nativeWasmNumberSymbolsCache.getOrPut(locale.orEmpty()) {
        val fields = nativeWasmNumberSymbolsText(locale).split('\u001F')
        val digits = fields.getOrNull(3)?.split('\u001E').orEmpty()
        NativeWasmNumberSymbols(
            groupSeparator = fields.getOrNull(0).orEmpty().ifEmpty { "," },
            decimalSeparator = fields.getOrNull(1).orEmpty().ifEmpty { "." },
            minusSign = fields.getOrNull(2).orEmpty().ifEmpty { "-" },
            digitSymbols = digits.takeIf { it.size == 10 } ?: List(10) { it.toString() },
        )
    }
}

@JsFun("(locale) => { let formatter; try { formatter = new Intl.NumberFormat(locale || undefined); } catch (_) { formatter = new Intl.NumberFormat(); } const parts = formatter.formatToParts(-12345.6); const read = (type, fallback) => parts.find((part) => part.type === type)?.value || fallback; const digits = Array.from({ length: 10 }, (_, digit) => formatter.format(digit)); return [read('group', ','), read('decimal', '.'), read('minusSign', '-'), digits.join('\\u001E')].join('\\u001F'); }")
private external fun nativeWasmNumberSymbolsText(locale: String?): String
