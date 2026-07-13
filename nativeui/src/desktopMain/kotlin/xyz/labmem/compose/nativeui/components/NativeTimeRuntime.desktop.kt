package xyz.labmem.compose.nativeui.components

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

internal actual fun nativeCurrentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun nativeFormatInstant(
    millis: Long,
    format: String,
    timeZone: String?,
    localeTag: String,
): String {
    val zone = runCatching { timeZone?.let(ZoneId::of) }.getOrNull() ?: ZoneId.systemDefault()
    val locale = Locale.forLanguageTag(localeTag)
    return DateTimeFormatter
        .ofPattern(nativeDateFnsToPlatformPattern(format), locale)
        .withZone(zone)
        .format(Instant.ofEpochMilli(millis))
}
