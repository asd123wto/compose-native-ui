package xyz.labmem.compose.nativeui.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.abs

/**
 * @author ltty
 */
enum class NativeTimeType {
    Relative,
    Date,
    Datetime,
}

@Composable
fun NativeTime(
    modifier: Modifier = Modifier,
    time: Long? = null,
    to: Long? = null,
    type: NativeTimeType = NativeTimeType.Datetime,
    unix: Boolean = false,
    format: String? = null,
    timeZone: String? = null,
    text: Boolean = false,
    localeTag: String? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val dateLocale = NativeThemeDefaults.locale.date
    // Compose 没有 <time> DOM 包裹；保留 text 只用于兼容 Naive API。
    @Suppress("UNUSED_VARIABLE")
    val textCompatibilityNoop = text
    val resolvedLocaleTag = localeTag ?: dateLocale.localeTag
    val now = System.currentTimeMillis()
    val rendered = formatNativeTime(
        time = time,
        to = to,
        type = type,
        unix = unix,
        format = format,
        timeZone = timeZone,
        now = now,
        localeTag = resolvedLocaleTag,
        dateFormat = dateLocale.dateFormat,
        dateTimeFormat = "${dateLocale.dateFormat} HH:mm:ss",
    )
    Text(
        modifier = modifier,
        text = rendered,
        style = style.copy(color = style.color.takeOrElse { LocalContentColor.current }),
    )
}

fun formatNativeTime(
    time: Long? = null,
    to: Long? = null,
    type: NativeTimeType = NativeTimeType.Datetime,
    unix: Boolean = false,
    format: String? = null,
    timeZone: String? = null,
    now: Long = System.currentTimeMillis(),
    localeTag: String = Locale.getDefault().toLanguageTag(),
    dateFormat: String = "yyyy-MM-dd",
    dateTimeFormat: String = "yyyy-MM-dd HH:mm:ss",
): String {
    val mergedTime = nativeTimeMillis(time, unix, now)
    val mergedTo = nativeTimeMillis(to, unix, now)
    return if (!format.isNullOrBlank()) {
        nativeFormatInstant(mergedTime, format, timeZone, localeTag)
    } else {
        when (type) {
            NativeTimeType.Date -> nativeFormatInstant(mergedTime, dateFormat, timeZone, localeTag)
            NativeTimeType.Datetime -> nativeFormatInstant(mergedTime, dateTimeFormat, timeZone, localeTag)
            NativeTimeType.Relative -> nativeFormatRelativeTime(mergedTime, mergedTo, localeTag)
        }
    }
}

private fun nativeTimeMillis(value: Long?, unix: Boolean, now: Long): Long {
    return when {
        value == null -> now
        unix -> value * 1_000L
        else -> value
    }
}

private fun nativeFormatInstant(
    millis: Long,
    format: String,
    timeZone: String?,
    localeTag: String,
): String {
    val zone = runCatching { timeZone?.let(ZoneId::of) }.getOrNull() ?: ZoneId.systemDefault()
    val locale = Locale.forLanguageTag(localeTag)
    val javaFormat = nativeDateFnsToJavaPattern(format)
    return DateTimeFormatter
        .ofPattern(javaFormat, locale)
        .withZone(zone)
        .format(Instant.ofEpochMilli(millis))
}

private fun nativeDateFnsToJavaPattern(format: String): String {
    return format
        .replace("yyyy", "uuuu")
        .replace("eeeeee", "E")
}

private fun nativeFormatRelativeTime(
    time: Long,
    to: Long,
    localeTag: String,
): String {
    val diffMillis = to - time
    val future = diffMillis > 0
    val absMillis = abs(diffMillis)
    val minute = 60_000L
    val hour = 60L * minute
    val day = 24L * hour
    val month = 30L * day
    val year = 365L * day
    val (value, zhUnit, enUnit) = when {
        absMillis >= year -> Triple((absMillis / year).coerceAtLeast(1L), "年", "year")
        absMillis >= month -> Triple((absMillis / month).coerceAtLeast(1L), "个月", "month")
        absMillis >= day -> Triple((absMillis / day).coerceAtLeast(1L), "天", "day")
        absMillis >= hour -> Triple((absMillis / hour).coerceAtLeast(1L), "小时", "hour")
        absMillis >= minute -> Triple((absMillis / minute).coerceAtLeast(1L), "分钟", "minute")
        else -> Triple((absMillis / 1_000L).coerceAtLeast(1L), "秒", "second")
    }
    return if (localeTag.startsWith("zh")) {
        if (future) "$value${zhUnit}后" else "$value${zhUnit}前"
    } else {
        val unit = if (value == 1L) enUnit else "${enUnit}s"
        if (future) "in $value $unit" else "$value $unit ago"
    }
}
