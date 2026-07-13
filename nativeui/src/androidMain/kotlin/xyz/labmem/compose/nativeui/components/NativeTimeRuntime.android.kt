package xyz.labmem.compose.nativeui.components

internal actual fun nativeCurrentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun nativeFormatInstant(
    millis: Long,
    format: String,
    timeZone: String?,
    localeTag: String,
): String {
    return nativeFormatDateFields(nativeAndroidDateFields(millis, timeZone), format, localeTag)
}
