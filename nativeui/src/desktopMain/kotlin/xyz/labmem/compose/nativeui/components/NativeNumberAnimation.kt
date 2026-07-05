package xyz.labmem.compose.nativeui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.*
import kotlin.math.max

/**
 * @author ltty
 */
@Stable
class NativeNumberAnimationController internal constructor() {
    internal var onPlay: (() -> Unit)? = null

    fun play() {
        onPlay?.invoke()
    }
}

@Composable
fun rememberNativeNumberAnimationController(): NativeNumberAnimationController = remember {
    NativeNumberAnimationController()
}

@Composable
fun NativeNumberAnimation(
    modifier: Modifier = Modifier,
    from: Double = 0.0,
    to: Double = 0.0,
    active: Boolean = true,
    duration: Int = 2_000,
    precision: Int = 0,
    showSeparator: Boolean = false,
    locale: String? = null,
    controller: NativeNumberAnimationController = rememberNativeNumberAnimationController(),
    tabularNums: Boolean = true,
    onFinish: (() -> Unit)? = null,
) {
    val safeDuration = max(0, duration)
    val safePrecision = max(0, precision)
    val latestOnFinish by rememberUpdatedState(onFinish)
    var displayedValue by remember(from) { mutableDoubleStateOf(from) }
    var animating by remember { mutableStateOf(false) }
    var playRequest by remember { mutableLongStateOf(0L) }

    DisposableEffect(controller) {
        controller.onPlay = {
            if (!animating) {
                playRequest += 1L
            }
        }
        onDispose {
            if (controller.onPlay != null) {
                controller.onPlay = null
            }
        }
    }

    LaunchedEffect(from, active) {
        if (!active && !animating) {
            displayedValue = from
        }
    }

    LaunchedEffect(active, from, to, safeDuration) {
        if (!active) return@LaunchedEffect
        runNativeNumberAnimation(
            from = from,
            to = to,
            duration = safeDuration,
            onUpdate = { displayedValue = it },
            onFinish = {
                latestOnFinish?.invoke()
            },
            onAnimatingChange = { animating = it },
        )
    }

    LaunchedEffect(playRequest, from, to, safeDuration) {
        if (playRequest == 0L) return@LaunchedEffect
        runNativeNumberAnimation(
            from = from,
            to = to,
            duration = safeDuration,
            onUpdate = { displayedValue = it },
            onFinish = {
                latestOnFinish?.invoke()
            },
            onAnimatingChange = { animating = it },
        )
    }

    val textStyle = if (tabularNums) {
        LocalTextStyle.current.merge(TextStyle(fontFeatureSettings = "tnum"))
    } else {
        LocalTextStyle.current
    }
    Text(
        modifier = modifier,
        text = formatNativeNumberAnimation(
            value = displayedValue,
            precision = safePrecision,
            showSeparator = showSeparator,
            locale = locale,
        ),
        style = textStyle,
    )
}

private suspend fun runNativeNumberAnimation(
    from: Double,
    to: Double,
    duration: Int,
    onUpdate: (Double) -> Unit,
    onFinish: () -> Unit,
    onAnimatingChange: (Boolean) -> Unit,
) {
    onAnimatingChange(true)
    try {
        onUpdate(from)
        if (from == to || duration == 0) {
            onUpdate(to)
            onFinish()
            return
        }

        val startNanos = withFrameNanos { it }
        while (true) {
            val frameNanos = withFrameNanos { it }
            val elapsedMillis = ((frameNanos - startNanos) / 1_000_000L).coerceAtMost(duration.toLong())
            val progress = elapsedMillis.toDouble() / duration.toDouble()
            if (elapsedMillis >= duration) {
                onUpdate(to)
                onFinish()
                break
            }
            onUpdate(from + (to - from) * nativeNumberAnimationEaseOut(progress))
        }
    } finally {
        onAnimatingChange(false)
    }
}

fun formatNativeNumberAnimation(
    value: Double,
    precision: Int = 0,
    showSeparator: Boolean = false,
    locale: String? = null,
): String {
    val safePrecision = max(0, precision)
    val resolvedLocale = locale?.takeIf { it.isNotBlank() }?.let(Locale::forLanguageTag) ?: Locale.getDefault()
    val rounded = BigDecimal.valueOf(value).setScale(safePrecision, RoundingMode.HALF_UP)
    val fixed = rounded.toPlainString()
    val parts = fixed.split('.', limit = 2)
    val integer = parts.firstOrNull().orEmpty()
    val decimal = parts.getOrNull(1)
    val formattedInteger = if (showSeparator) {
        NumberFormat.getIntegerInstance(resolvedLocale).apply {
            isGroupingUsed = true
        }.format(BigDecimal(integer.ifBlank { "0" }))
    } else {
        integer
    }
    if (decimal.isNullOrEmpty()) return formattedInteger
    val decimalSeparator = DecimalFormatSymbols.getInstance(resolvedLocale).decimalSeparator
    return "$formattedInteger$decimalSeparator$decimal"
}

private fun nativeNumberAnimationEaseOut(t: Double): Double {
    val inverse = 1.0 - t.coerceIn(0.0, 1.0)
    return 1.0 - inverse * inverse * inverse * inverse * inverse
}
