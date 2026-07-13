@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

internal actual fun nativeCurrentTimeMillis(): Long = nativeWasmCurrentTimeMillis().toLong()

internal actual fun nativeFormatInstant(
    millis: Long,
    format: String,
    timeZone: String?,
    localeTag: String,
): String {
    val fields = nativeWasmDateFields(millis, timeZone)
        ?: return nativeFormatInstantFallback(millis, format, timeZone, localeTag)
    return nativeFormatDateFields(fields, format, localeTag)
}

@JsFun("() => Date.now()")
private external fun nativeWasmCurrentTimeMillis(): Double
