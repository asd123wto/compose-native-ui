package xyz.labmem.compose.nativeui.components

internal actual fun nativeFormatInputNumberValue(value: Double, precision: Int?): String {
    return nativeFormatInputNumberValueFallback(value, precision)
}

internal actual fun nativeRoundInputNumberValue(value: Double, precision: Int): Double {
    return nativeRoundInputNumberValueFallback(value, precision)
}
