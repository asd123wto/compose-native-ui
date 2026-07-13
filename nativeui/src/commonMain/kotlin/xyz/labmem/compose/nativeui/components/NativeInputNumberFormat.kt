package xyz.labmem.compose.nativeui.components

internal expect fun nativeFormatInputNumberValue(value: Double, precision: Int?): String

internal expect fun nativeRoundInputNumberValue(value: Double, precision: Int): Double

internal const val NATIVE_FIXED_DECIMAL_MAX_PRECISION = 100

internal fun nativeFormatInputNumberValueFallback(value: Double, precision: Int?): String {
    if (!value.isFinite()) return value.toString()
    if (precision != null) {
        return nativeFormatFixedInputNumberFallback(value, precision)
    }
    return nativeTrimInputNumberZeros(nativePlainInputNumberString(value))
}

internal fun nativeRoundInputNumberValueFallback(value: Double, precision: Int): Double {
    if (!value.isFinite()) return value
    return nativeFormatFixedInputNumberFallback(value, precision).toDoubleOrNull() ?: value
}

private fun nativeFormatFixedInputNumberFallback(value: Double, precision: Int): String {
    return nativeFormatFixedDecimalValue(value, precision)
}

internal fun nativeFormatFixedDecimalValue(value: Double, precision: Int): String {
    if (!value.isFinite()) return value.toString()
    val safePrecision = precision.coerceIn(0, NATIVE_FIXED_DECIMAL_MAX_PRECISION)
    val plain = nativePlainInputNumberString(value)
    val negative = plain.startsWith('-') && value != 0.0
    val unsigned = plain.removePrefix("-")
    val integer = unsigned.substringBefore('.').ifEmpty { "0" }
    val fraction = unsigned.substringAfter('.', missingDelimiterValue = "")
    val keptFraction = fraction.take(safePrecision).padEnd(safePrecision, '0')
    val shouldRoundUp = fraction.getOrNull(safePrecision)?.let { it >= '5' } == true
    val minimumDigitCount = integer.length + safePrecision
    val roundedDigits = if (shouldRoundUp) {
        nativeIncrementInputNumberDigits(integer + keptFraction)
    } else {
        integer + keptFraction
    }.padStart(minimumDigitCount, '0')
    val roundedInteger = if (safePrecision == 0) {
        roundedDigits
    } else {
        roundedDigits.dropLast(safePrecision).ifEmpty { "0" }
    }
    val roundedFraction = if (safePrecision == 0) "" else roundedDigits.takeLast(safePrecision)
    val roundedIsZero = roundedInteger.all { it == '0' } && roundedFraction.all { it == '0' }
    val sign = if (negative && !roundedIsZero) "-" else ""
    return if (safePrecision == 0) {
        sign + roundedInteger
    } else {
        "$sign$roundedInteger.$roundedFraction"
    }
}

private fun nativeIncrementInputNumberDigits(value: String): String {
    val digits = value.toCharArray()
    for (index in digits.lastIndex downTo 0) {
        if (digits[index] != '9') {
            digits[index] = digits[index] + 1
            return digits.concatToString()
        }
        digits[index] = '0'
    }
    return "1${digits.concatToString()}"
}

private fun nativePlainInputNumberString(value: Double): String {
    val raw = value.toString()
    if (!raw.contains('E', ignoreCase = true)) return raw
    val parts = raw.lowercase().split('e')
    val coefficient = parts.getOrNull(0) ?: return raw
    val exponent = parts.getOrNull(1)?.toIntOrNull() ?: return raw
    val negative = coefficient.startsWith('-')
    val digits = coefficient.removePrefix("-").replace(".", "")
    val decimalIndex = coefficient.removePrefix("-").indexOf('.').let { if (it < 0) digits.length else it }
    val shiftedIndex = decimalIndex + exponent
    val plain = when {
        shiftedIndex <= 0 -> "0." + "0".repeat(-shiftedIndex) + digits
        shiftedIndex >= digits.length -> digits + "0".repeat(shiftedIndex - digits.length)
        else -> digits.substring(0, shiftedIndex) + "." + digits.substring(shiftedIndex)
    }
    return if (negative) "-$plain" else plain
}

private fun nativeTrimInputNumberZeros(value: String): String {
    val trimmed = if (value.contains('.')) {
        value.trimEnd('0').trimEnd('.').ifEmpty { "0" }
    } else {
        value
    }
    return if (trimmed == "-0") "0" else trimmed
}
