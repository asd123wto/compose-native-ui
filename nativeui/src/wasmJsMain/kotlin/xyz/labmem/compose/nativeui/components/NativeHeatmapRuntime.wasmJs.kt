package xyz.labmem.compose.nativeui.components

actual class NativeHeatmapDate internal constructor(
    private val date: NativeCalendarDate,
) {
    val year: Int get() = date.year
    val monthValue: Int get() = date.month
    val dayOfMonth: Int get() = date.dayOfMonth

    fun plusDays(days: Long): NativeHeatmapDate = NativeHeatmapDate(date.plusDays(days))

    fun minusDays(days: Long): NativeHeatmapDate = NativeHeatmapDate(date.minusDays(days))

    fun isBefore(other: NativeHeatmapDate): Boolean = date < other.date

    fun isAfter(other: NativeHeatmapDate): Boolean = date > other.date

    internal fun toEpochDay(): Long = date.toEpochDay()

    override fun equals(other: Any?): Boolean {
        return other is NativeHeatmapDate && date == other.date
    }

    override fun hashCode(): Int = date.hashCode()

    override fun toString(): String = "${year.toString().padStart(4, '0')}-${monthValue.toString().padStart(2, '0')}-${dayOfMonth.toString().padStart(2, '0')}"
}

@androidx.compose.runtime.Immutable
actual class NativeHeatmapZoneId internal constructor(val id: String) {
    override fun equals(other: Any?): Boolean {
        return other is NativeHeatmapZoneId && id == other.id
    }

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = id
}

internal actual fun nativeHeatmapSystemZoneId(): NativeHeatmapZoneId = NativeHeatmapZoneId(nativeWasmSystemTimeZoneId())

internal actual fun nativeHeatmapPlatformZoneId(id: String): NativeHeatmapZoneId = NativeHeatmapZoneId(id)

internal actual fun nativeHeatmapDateNow(zoneId: NativeHeatmapZoneId): NativeHeatmapDate {
    return nativeHeatmapDateFromTimestamp(nativeCurrentTimeMillis(), zoneId)
}

internal actual fun nativeHeatmapDateOf(year: Int, month: Int, day: Int): NativeHeatmapDate {
    return NativeHeatmapDate(NativeCalendarDate(year, month, day))
}

internal actual fun nativeHeatmapDateYear(date: NativeHeatmapDate): Int = date.year

internal actual fun nativeHeatmapDateMonthValue(date: NativeHeatmapDate): Int = date.monthValue

internal actual fun nativeHeatmapDateDayOfMonth(date: NativeHeatmapDate): Int = date.dayOfMonth

internal actual fun nativeHeatmapDatePlusDays(date: NativeHeatmapDate, days: Long): NativeHeatmapDate = date.plusDays(days)

internal actual fun nativeHeatmapDateMinusDays(date: NativeHeatmapDate, days: Long): NativeHeatmapDate = date.minusDays(days)

internal actual fun nativeHeatmapDateIsBefore(date: NativeHeatmapDate, other: NativeHeatmapDate): Boolean = date.isBefore(other)

internal actual fun nativeHeatmapDateIsAfter(date: NativeHeatmapDate, other: NativeHeatmapDate): Boolean = date.isAfter(other)

internal actual fun nativeHeatmapDateFromTimestamp(
    timestamp: Long,
    zoneId: NativeHeatmapZoneId,
): NativeHeatmapDate {
    val fields = nativeWasmDateFields(timestamp, zoneId.id)
        ?: return NativeHeatmapDate(nativeCalendarDateFromTimestampFallback(timestamp))
    return NativeHeatmapDate(NativeCalendarDate(fields.year, fields.month, fields.day))
}

internal actual fun nativeHeatmapStartOfDayTimestamp(
    date: NativeHeatmapDate,
    zoneId: NativeHeatmapZoneId,
): Long = nativeWasmTimestampFromFields(
    NativeDateFields(date.year, date.monthValue, date.dayOfMonth, 0, 0, 0),
    zoneId.id,
)

internal actual fun nativeHeatmapDaysBetween(
    start: NativeHeatmapDate,
    end: NativeHeatmapDate,
): Long = end.toEpochDay() - start.toEpochDay()

internal actual fun nativeHeatmapJsDayOfWeek(date: NativeHeatmapDate): Int {
    val iso = NativeCalendarDate(date.year, date.monthValue, date.dayOfMonth).dayOfWeek
    return if (iso == 7) 0 else iso
}

internal actual fun nativeHeatmapMonthLabel(
    date: NativeHeatmapDate,
    localeTag: String,
): String = nativeHeatmapFallbackMonthLabel(date.monthValue, localeTag)

internal actual fun nativeHeatmapWeekdayNarrowLabel(
    jsDay: Int,
    localeTag: String,
): String = nativeHeatmapFallbackWeekdayNarrowLabel(jsDay, localeTag)

private fun nativeHeatmapFallbackMonthLabel(monthValue: Int, localeTag: String): String {
    val labels = if (localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
    } else {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    }
    return labels[(monthValue - 1).coerceIn(0, 11)]
}

private fun nativeHeatmapFallbackWeekdayNarrowLabel(jsDay: Int, localeTag: String): String {
    val labels = if (localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("日", "一", "二", "三", "四", "五", "六")
    } else {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }
    return labels[jsDay.coerceIn(0, 6)]
}
