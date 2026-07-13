package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.Immutable

private const val DemoMillisPerDay = 86_400_000L

@Immutable
internal data class DemoDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
) : Comparable<DemoDate> {
    val dayOfYear: Int
        get() {
            var total = dayOfMonth
            for (candidate in 1 until month) {
                total += demoDaysInMonth(year, candidate)
            }
            return total
        }

    /** ISO weekday: Monday is 1 and Sunday is 7. */
    val dayOfWeek: Int
        get() = demoFloorMod(toEpochDay() + 3L, 7L).toInt() + 1

    fun plusDays(days: Long): DemoDate = demoDateFromEpochDay(toEpochDay() + days)

    fun minusDays(days: Long): DemoDate = plusDays(-days)

    fun plusYears(years: Int): DemoDate {
        val nextYear = year + years
        return DemoDate(
            year = nextYear,
            month = month,
            dayOfMonth = dayOfMonth.coerceAtMost(demoDaysInMonth(nextYear, month)),
        )
    }

    fun minusYears(years: Int): DemoDate = plusYears(-years)

    fun isAfter(other: DemoDate): Boolean = compareTo(other) > 0

    fun toStartOfDayTimestamp(): Long = demoDateStartOfDayTimestamp(this)

    override fun compareTo(other: DemoDate): Int = toEpochDay().compareTo(other.toEpochDay())

    private fun toEpochDay(): Long = demoDateEpochDay(year, month, dayOfMonth)
}

internal fun demoDateOf(year: Int, month: Int, dayOfMonth: Int): DemoDate {
    val normalizedMonth = month.coerceIn(1, 12)
    return DemoDate(
        year = year,
        month = normalizedMonth,
        dayOfMonth = dayOfMonth.coerceIn(1, demoDaysInMonth(year, normalizedMonth)),
    )
}

internal expect fun demoCurrentTimeMillis(): Long

internal expect fun demoToday(): DemoDate

internal expect fun demoDateFromTimestamp(timestamp: Long): DemoDate

internal expect fun demoDateStartOfDayTimestamp(date: DemoDate): Long

internal expect suspend fun demoCopyImageToClipboard(source: String): Boolean

internal expect suspend fun demoSaveQrCodePng(value: String): Boolean

internal expect fun demoShowBlockingAlert(message: String): Boolean

/** 让出一次 UI 更新机会；Wasm 不依赖 Compose frame clock，避免后台 Canvas 永久等待。 */
internal expect suspend fun demoAwaitUiFrame()

internal fun demoUtcDateFromTimestamp(timestamp: Long): DemoDate {
    return demoDateFromEpochDay(demoFloorDiv(timestamp, DemoMillisPerDay))
}

internal fun demoUtcStartOfDayTimestamp(date: DemoDate): Long {
    return demoDateEpochDay(date.year, date.month, date.dayOfMonth) * DemoMillisPerDay
}

private fun demoDaysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (demoIsLeapYear(year)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

private fun demoIsLeapYear(year: Int): Boolean {
    return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
}

private fun demoDateFromEpochDay(epochDay: Long): DemoDate {
    var z = epochDay + 719_468L
    val era = if (z >= 0) z / 146_097L else (z - 146_096L) / 146_097L
    val dayOfEra = z - era * 146_097L
    val yearOfEra = (dayOfEra - dayOfEra / 1_460L + dayOfEra / 36_524L - dayOfEra / 146_096L) / 365L
    var year = yearOfEra + era * 400L
    val dayOfYear = dayOfEra - (365L * yearOfEra + yearOfEra / 4L - yearOfEra / 100L)
    val monthPrime = (5L * dayOfYear + 2L) / 153L
    val day = dayOfYear - (153L * monthPrime + 2L) / 5L + 1L
    val month = monthPrime + if (monthPrime < 10L) 3L else -9L
    year += if (month <= 2L) 1L else 0L
    return DemoDate(year.toInt(), month.toInt(), day.toInt())
}

private fun demoDateEpochDay(year: Int, month: Int, dayOfMonth: Int): Long {
    var adjustedYear = year.toLong()
    val adjustedMonth = month.toLong()
    adjustedYear -= if (adjustedMonth <= 2L) 1L else 0L
    val era = if (adjustedYear >= 0L) adjustedYear / 400L else (adjustedYear - 399L) / 400L
    val yearOfEra = adjustedYear - era * 400L
    val monthPrime = adjustedMonth + if (adjustedMonth > 2L) -3L else 9L
    val dayOfYear = (153L * monthPrime + 2L) / 5L + dayOfMonth.toLong() - 1L
    val dayOfEra = yearOfEra * 365L + yearOfEra / 4L - yearOfEra / 100L + dayOfYear
    return era * 146_097L + dayOfEra - 719_468L
}

private fun demoFloorDiv(value: Long, divisor: Long): Long {
    var result = value / divisor
    if ((value xor divisor) < 0L && result * divisor != value) result -= 1L
    return result
}

private fun demoFloorMod(value: Long, divisor: Long): Long {
    return value - demoFloorDiv(value, divisor) * divisor
}
