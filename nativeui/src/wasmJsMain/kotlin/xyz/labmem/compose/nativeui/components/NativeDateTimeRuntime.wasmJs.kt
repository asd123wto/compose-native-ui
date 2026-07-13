@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

internal fun nativeWasmDateFields(
    millis: Long,
    timeZone: String?,
): NativeDateFields? {
    val values = nativeWasmDateFieldsCsv(millis.toDouble(), timeZone)
        .split(',')
        .mapNotNull(String::toIntOrNull)
    if (values.size != 6) return null
    return NativeDateFields(
        year = values[0],
        month = values[1],
        day = values[2],
        hour = values[3],
        minute = values[4],
        second = values[5],
    )
}

internal fun nativeWasmTimestampFromFields(
    fields: NativeDateFields,
    timeZone: String?,
): Long {
    return nativeWasmTimestampFromDateFields(
        year = fields.year,
        month = fields.month.coerceIn(1, 12),
        day = fields.day.coerceIn(1, 31),
        hour = fields.hour.coerceIn(0, 23),
        minute = fields.minute.coerceIn(0, 59),
        second = fields.second.coerceIn(0, 59),
        timeZone = timeZone,
    ).toLong()
}

internal fun nativeWasmSystemTimeZoneId(): String = nativeWasmResolvedTimeZone()

@JsFun("(millis, timeZone) => { const options = { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit', hourCycle: 'h23', timeZone: timeZone || undefined }; let formatter; try { formatter = new Intl.DateTimeFormat('en-US-u-ca-gregory-nu-latn', options); } catch (_) { delete options.timeZone; formatter = new Intl.DateTimeFormat('en-US-u-ca-gregory-nu-latn', options); } const parts = {}; for (const part of formatter.formatToParts(new Date(millis))) { if (part.type !== 'literal') parts[part.type] = part.value; } return [parts.year, parts.month, parts.day, parts.hour, parts.minute, parts.second].join(','); }")
private external fun nativeWasmDateFieldsCsv(
    millis: Double,
    timeZone: String?,
): String

@JsFun("(year, month, day, hour, minute, second, timeZone) => { const zone = timeZone || undefined; const target = Date.UTC(year, month - 1, day, hour, minute, second); const read = (millis) => { const options = { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit', hourCycle: 'h23', timeZone: zone }; let formatter; try { formatter = new Intl.DateTimeFormat('en-US-u-ca-gregory-nu-latn', options); } catch (_) { delete options.timeZone; formatter = new Intl.DateTimeFormat('en-US-u-ca-gregory-nu-latn', options); } const parts = {}; for (const part of formatter.formatToParts(new Date(millis))) { if (part.type !== 'literal') parts[part.type] = Number(part.value); } return parts; }; let guess = target; let bestGuess = guess; let bestDistance = Number.POSITIVE_INFINITY; for (let index = 0; index < 6; index += 1) { const parts = read(guess); const observed = Date.UTC(parts.year, parts.month - 1, parts.day, parts.hour, parts.minute, parts.second); const delta = target - observed; const distance = Math.abs(delta); if (distance < bestDistance) { bestDistance = distance; bestGuess = guess; } if (delta === 0) return guess; guess += delta; } return bestGuess; }")
private external fun nativeWasmTimestampFromDateFields(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: Int,
    timeZone: String?,
): Double

@JsFun("() => Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC'")
private external fun nativeWasmResolvedTimeZone(): String
