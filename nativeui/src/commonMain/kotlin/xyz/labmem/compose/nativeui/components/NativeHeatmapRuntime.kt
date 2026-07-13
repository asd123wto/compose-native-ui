package xyz.labmem.compose.nativeui.components

/**
 * Heatmap 跨平台日期类型。
 *
 * Desktop actual typealias 到 `java.time.LocalDate`，Android/Web actual 使用轻量日期模型。
 */
expect class NativeHeatmapDate

/**
 * Heatmap 跨平台时区类型。
 *
 * Desktop actual 包装 `java.time.ZoneId`；Android/Web 使用平台 IANA 时区实现同等日期边界语义。
 */
@androidx.compose.runtime.Immutable
expect class NativeHeatmapZoneId

fun nativeHeatmapZoneId(id: String): NativeHeatmapZoneId = nativeHeatmapPlatformZoneId(id)

internal expect fun nativeHeatmapSystemZoneId(): NativeHeatmapZoneId

internal expect fun nativeHeatmapPlatformZoneId(id: String): NativeHeatmapZoneId

internal expect fun nativeHeatmapDateNow(zoneId: NativeHeatmapZoneId): NativeHeatmapDate

internal expect fun nativeHeatmapDateOf(year: Int, month: Int, day: Int): NativeHeatmapDate

internal expect fun nativeHeatmapDateYear(date: NativeHeatmapDate): Int

internal expect fun nativeHeatmapDateMonthValue(date: NativeHeatmapDate): Int

internal expect fun nativeHeatmapDateDayOfMonth(date: NativeHeatmapDate): Int

internal expect fun nativeHeatmapDatePlusDays(date: NativeHeatmapDate, days: Long): NativeHeatmapDate

internal expect fun nativeHeatmapDateMinusDays(date: NativeHeatmapDate, days: Long): NativeHeatmapDate

internal expect fun nativeHeatmapDateIsBefore(date: NativeHeatmapDate, other: NativeHeatmapDate): Boolean

internal expect fun nativeHeatmapDateIsAfter(date: NativeHeatmapDate, other: NativeHeatmapDate): Boolean

internal expect fun nativeHeatmapDateFromTimestamp(
    timestamp: Long,
    zoneId: NativeHeatmapZoneId,
): NativeHeatmapDate

internal expect fun nativeHeatmapStartOfDayTimestamp(
    date: NativeHeatmapDate,
    zoneId: NativeHeatmapZoneId,
): Long

internal expect fun nativeHeatmapDaysBetween(
    start: NativeHeatmapDate,
    end: NativeHeatmapDate,
): Long

internal expect fun nativeHeatmapJsDayOfWeek(date: NativeHeatmapDate): Int

internal expect fun nativeHeatmapMonthLabel(
    date: NativeHeatmapDate,
    localeTag: String,
): String

internal expect fun nativeHeatmapWeekdayNarrowLabel(
    jsDay: Int,
    localeTag: String,
): String
