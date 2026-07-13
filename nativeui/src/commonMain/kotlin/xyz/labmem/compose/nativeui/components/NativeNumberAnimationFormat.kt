package xyz.labmem.compose.nativeui.components

internal expect fun nativeFormatNumberAnimationValue(
    value: Double,
    precision: Int,
    showSeparator: Boolean,
    locale: String?,
): String

internal fun nativeFormatNumberAnimationValueFallback(
    value: Double,
    precision: Int,
    showSeparator: Boolean,
    locale: String?,
): String {
    return nativeFormatNumberAnimationValueWithSeparators(
        value = value,
        precision = precision,
        showSeparator = showSeparator,
        groupSeparator = nativeNumberAnimationGroupSeparator(locale),
        decimalSeparator = nativeNumberAnimationDecimalSeparator(locale),
    )
}

internal fun nativeFormatNumberAnimationValueWithSeparators(
    value: Double,
    precision: Int,
    showSeparator: Boolean,
    groupSeparator: String,
    decimalSeparator: String,
    minusSign: String = "-",
    digitSymbols: List<String> = NATIVE_ASCII_NUMBER_SYMBOLS,
): String {
    if (!value.isFinite()) return value.toString()
    val fixed = nativeFormatFixedDecimalValue(value, precision)
    val parts = fixed.split('.', limit = 2)
    val integer = parts.firstOrNull().orEmpty()
    val decimal = parts.getOrNull(1)
    val formattedInteger = if (showSeparator) {
        nativeNumberAnimationGroupInteger(integer, groupSeparator)
    } else {
        integer
    }
    val formatted = if (decimal.isNullOrEmpty()) {
        formattedInteger
    } else {
        "$formattedInteger$decimalSeparator$decimal"
    }
    return nativeNumberAnimationLocalize(formatted, minusSign, digitSymbols)
}

private fun nativeNumberAnimationLocalize(
    value: String,
    minusSign: String,
    digitSymbols: List<String>,
): String {
    if (minusSign == "-" && digitSymbols == NATIVE_ASCII_NUMBER_SYMBOLS) return value
    return buildString {
        value.forEach { character ->
            when (character) {
                '-' -> append(minusSign)
                in '0'..'9' -> append(digitSymbols.getOrElse(character - '0') { character.toString() })
                else -> append(character)
            }
        }
    }
}

private fun nativeNumberAnimationGroupInteger(integer: String, separator: String): String {
    val sign = if (integer.startsWith("-")) "-" else ""
    val digits = integer.removePrefix("-")
    if (digits.length <= 3) return integer
    val firstGroupSize = digits.length % 3
    val firstGroupLength = if (firstGroupSize == 0) 3 else firstGroupSize
    val groups = buildList {
        add(digits.take(firstGroupLength))
        digits.drop(firstGroupLength).chunked(3).forEach(::add)
    }
    return sign + groups.joinToString(separator)
}

private fun nativeNumberAnimationDecimalSeparator(locale: String?): String {
    val tag = locale.orEmpty().lowercase()
    return if (
        tag.startsWith("de") ||
        tag.startsWith("fr") ||
        tag.startsWith("es") ||
        tag.startsWith("it") ||
        tag.startsWith("pt") ||
        tag.startsWith("ru")
    ) {
        ","
    } else {
        "."
    }
}

private fun nativeNumberAnimationGroupSeparator(locale: String?): String {
    val tag = locale.orEmpty().lowercase()
    return when {
        tag.startsWith("fr") || tag.startsWith("ru") -> " "
        tag.startsWith("de") ||
            tag.startsWith("es") ||
            tag.startsWith("it") ||
            tag.startsWith("pt") -> "."
        else -> ","
    }
}

private val NATIVE_ASCII_NUMBER_SYMBOLS = List(10) { it.toString() }
