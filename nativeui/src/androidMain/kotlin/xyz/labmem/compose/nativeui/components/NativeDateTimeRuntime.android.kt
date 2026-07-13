package xyz.labmem.compose.nativeui.components

import java.util.*

internal fun nativeAndroidDateFields(
    millis: Long,
    timeZone: String?,
): NativeDateFields {
    val calendar = Calendar.getInstance(nativeAndroidTimeZone(timeZone)).apply {
        timeInMillis = millis
    }
    return NativeDateFields(
        year = calendar.get(Calendar.YEAR),
        month = calendar.get(Calendar.MONTH) + 1,
        day = calendar.get(Calendar.DAY_OF_MONTH),
        hour = calendar.get(Calendar.HOUR_OF_DAY),
        minute = calendar.get(Calendar.MINUTE),
        second = calendar.get(Calendar.SECOND),
    )
}

internal fun nativeAndroidTimestampFromFields(
    fields: NativeDateFields,
    timeZone: String?,
): Long {
    return Calendar.getInstance(nativeAndroidTimeZone(timeZone)).apply {
        clear()
        set(
            fields.year,
            fields.month.coerceIn(1, 12) - 1,
            fields.day.coerceIn(1, 31),
            fields.hour.coerceIn(0, 23),
            fields.minute.coerceIn(0, 59),
            fields.second.coerceIn(0, 59),
        )
    }.timeInMillis
}

internal fun nativeAndroidSystemTimeZoneId(): String = TimeZone.getDefault().id

private fun nativeAndroidTimeZone(id: String?): TimeZone {
    if (id.isNullOrBlank()) return TimeZone.getDefault()
    val resolved = TimeZone.getTimeZone(id)
    val explicitGmt = id.equals("GMT", ignoreCase = true) ||
        id.equals("UTC", ignoreCase = true) ||
        id.startsWith("GMT+", ignoreCase = true) ||
        id.startsWith("GMT-", ignoreCase = true)
    return if (resolved.id == "GMT" && !explicitGmt) TimeZone.getDefault() else resolved
}
