package xyz.labmem.compose.nativeui.components

import java.text.DecimalFormatSymbols
import java.util.*
import java.util.concurrent.ConcurrentHashMap

private data class NativeAndroidNumberSymbols(
    val groupSeparator: String,
    val decimalSeparator: String,
    val minusSign: String,
    val digitSymbols: List<String>,
)

private val nativeAndroidNumberSymbols = ConcurrentHashMap<Locale, NativeAndroidNumberSymbols>()

internal actual fun nativeFormatNumberAnimationValue(
    value: Double,
    precision: Int,
    showSeparator: Boolean,
    locale: String?,
): String {
    val resolvedLocale = locale?.takeIf { it.isNotBlank() }?.let(Locale::forLanguageTag) ?: Locale.getDefault()
    val symbols = nativeAndroidNumberSymbols.computeIfAbsent(resolvedLocale) { currentLocale ->
        DecimalFormatSymbols.getInstance(currentLocale).let { decimalSymbols ->
            NativeAndroidNumberSymbols(
                groupSeparator = decimalSymbols.groupingSeparator.toString(),
                decimalSeparator = decimalSymbols.decimalSeparator.toString(),
                minusSign = decimalSymbols.minusSign.toString(),
                digitSymbols = List(10) { offset -> (decimalSymbols.zeroDigit.code + offset).toChar().toString() },
            )
        }
    }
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
