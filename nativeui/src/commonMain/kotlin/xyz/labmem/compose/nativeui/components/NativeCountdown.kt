package xyz.labmem.compose.nativeui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.max
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/**
 * @author ltty
 */
@Stable
class NativeCountdownController internal constructor() {
    internal var resetAction: (() -> Unit)? = null

    fun reset() = resetAction?.invoke()
}

internal data class NativeCountdownControllerActions(
    val reset: () -> Unit,
)

internal fun NativeCountdownController.install(actions: NativeCountdownControllerActions) {
    resetAction = actions.reset
}

internal fun NativeCountdownController.uninstall(actions: NativeCountdownControllerActions) {
    if (resetAction === actions.reset) resetAction = null
}

/**
 * @author ltty
 */
@Stable
data class NativeCountdownTimeInfo(
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val milliseconds: Long,
    val totalMilliseconds: Long,
)

@Composable
fun rememberNativeCountdownController(): NativeCountdownController = remember {
    NativeCountdownController()
}

@Composable
fun NativeCountdown(
    modifier: Modifier = Modifier,
    duration: Long = 0L,
    active: Boolean = true,
    precision: Int = 0,
    controller: NativeCountdownController = rememberNativeCountdownController(),
    tabularNums: Boolean = true,
    onFinish: (() -> Unit)? = null,
    render: ((NativeCountdownTimeInfo) -> String)? = null,
    content: (@Composable (NativeCountdownTimeInfo) -> Unit)? = null,
) {
    NativeCountdown(
        modifier = modifier,
        duration = duration,
        active = active,
        precision = precision,
        controller = controller,
        tabularNums = tabularNums,
        onFinish = onFinish,
        render = render,
        style = NativeCountdownStyle(),
        interactions = NativeCountdownInteractions(),
        content = content,
    )
}

@Composable
fun NativeCountdown(
    modifier: Modifier = Modifier,
    duration: Long = 0L,
    active: Boolean = true,
    precision: Int = 0,
    controller: NativeCountdownController = rememberNativeCountdownController(),
    tabularNums: Boolean = true,
    onFinish: (() -> Unit)? = null,
    render: ((NativeCountdownTimeInfo) -> String)? = null,
    interactions: NativeCountdownInteractions,
    content: (@Composable (NativeCountdownTimeInfo) -> Unit)? = null,
) {
    NativeCountdown(
        modifier = modifier,
        duration = duration,
        active = active,
        precision = precision,
        controller = controller,
        tabularNums = tabularNums,
        onFinish = onFinish,
        render = render,
        style = NativeCountdownStyle(),
        interactions = interactions,
        content = content,
    )
}

@Composable
fun NativeCountdown(
    modifier: Modifier = Modifier,
    duration: Long = 0L,
    active: Boolean = true,
    precision: Int = 0,
    controller: NativeCountdownController = rememberNativeCountdownController(),
    tabularNums: Boolean = true,
    onFinish: (() -> Unit)? = null,
    render: ((NativeCountdownTimeInfo) -> String)? = null,
    style: NativeCountdownStyle,
    interactions: NativeCountdownInteractions = NativeCountdownInteractions(),
    content: (@Composable (NativeCountdownTimeInfo) -> Unit)? = null,
) {
    val safePrecision = precision.coerceIn(0, 3)
    val safeDuration = max(0L, duration)
    val latestOnFinish by rememberUpdatedState(onFinish)
    var remaining by remember(safeDuration) { mutableLongStateOf(safeDuration) }
    var elapsed by remember(safeDuration) { mutableLongStateOf(0L) }
    var previousTick by remember { mutableStateOf<TimeSource.Monotonic.ValueTimeMark?>(null) }
    var finished by remember(safeDuration) { mutableStateOf(false) }
    var resetRequest by remember { mutableLongStateOf(0L) }
    val controllerActions = remember {
        NativeCountdownControllerActions(reset = { resetRequest += 1L })
    }
    DisposableEffect(controller, controllerActions) {
        controller.install(controllerActions)
        onDispose { controller.uninstall(controllerActions) }
    }

    LaunchedEffect(safeDuration, resetRequest) {
        remaining = safeDuration
        elapsed = 0L
        previousTick = TimeSource.Monotonic.markNow()
        finished = false
    }

    LaunchedEffect(active, safeDuration, safePrecision, resetRequest) {
        if (!active) {
            previousTick?.let { mark ->
                elapsed += mark.elapsedNow().inWholeMilliseconds
                previousTick = null
            }
            return@LaunchedEffect
        }

        previousTick = TimeSource.Monotonic.markNow()
        while (active) {
            val mark = previousTick ?: TimeSource.Monotonic.markNow().also { previousTick = it }
            val distance = max(0L, safeDuration - elapsed - mark.elapsedNow().inWholeMilliseconds)
            remaining = distance
            if (distance <= 0L) {
                previousTick = null
                if (!finished) {
                    finished = true
                    latestOnFinish?.invoke()
                }
                break
            }
            delay(nativeCountdownNextDelayMillis(distance, safePrecision).milliseconds)
        }
    }

    val displayInfo = nativeCountdownDisplayInfo(remaining, safePrecision)
    val textStyle = if (tabularNums) {
        LocalTextStyle.current.merge(TextStyle(fontFeatureSettings = "tnum"))
    } else {
        LocalTextStyle.current
    }
    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeCountdown",
        enabled = style != NativeCountdownStyle() || interactions != NativeCountdownInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeCountdownPartState(
                state = nativeR6PartState(hovered, pressed, selected = active && !finished),
                active = active,
                finished = finished,
            )
        },
        commonState = NativeCountdownPartState::state,
        style = { style.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "active" to nativeInspectionBoolean(it.active),
                "finished" to nativeInspectionBoolean(it.finished),
                "precision" to nativeInspectionNumber(safePrecision),
            )
        },
    )
    if (content != null) {
        CompositionLocalProvider(LocalTextStyle provides textStyle) {
            androidx.compose.foundation.layout.Box(modifier = rootModifier) {
                content(displayInfo)
            }
        }
    } else {
        val value = render?.invoke(displayInfo) ?: formatNativeCountdown(displayInfo, safePrecision)
        Text(modifier = rootModifier, text = value, style = textStyle)
    }
}

internal fun nativeCountdownDisplayInfo(
    remaining: Long,
    precision: Int,
): NativeCountdownTimeInfo {
    val adjusted = when (precision) {
        0 -> remaining + 999L
        1 -> remaining + 99L
        2 -> remaining + 9L
        else -> remaining
    }
    val raw = getNativeCountdownTimeInfo(adjusted)
    return when (precision) {
        0 -> raw.copy(milliseconds = 0L)
        1 -> raw.copy(milliseconds = floor(raw.milliseconds / 100.0).toLong() * 100L)
        2 -> raw.copy(milliseconds = floor(raw.milliseconds / 10.0).toLong() * 10L)
        else -> raw
    }
}

fun getNativeCountdownTimeInfo(distance: Long): NativeCountdownTimeInfo {
    val safeDistance = max(0L, distance)
    val hours = safeDistance / 3_600_000L
    val minutes = (safeDistance % 3_600_000L) / 60_000L
    val seconds = (safeDistance % 60_000L) / 1_000L
    val milliseconds = safeDistance % 1_000L
    return NativeCountdownTimeInfo(
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        milliseconds = milliseconds,
        totalMilliseconds = safeDistance,
    )
}

fun formatNativeCountdown(
    info: NativeCountdownTimeInfo,
    precision: Int = 0,
): String {
    val clampedPrecision = precision.coerceIn(0, 3)
    val base = "${info.hours.twoDigits()}:${info.minutes.twoDigits()}:${info.seconds.twoDigits()}"
    if (clampedPrecision == 0) return base
    val unit = when (clampedPrecision) {
        1 -> 100L
        2 -> 10L
        else -> 1L
    }
    val milliseconds = (info.milliseconds / unit).toString().padStart(clampedPrecision, '0')
    return "$base.$milliseconds"
}

private fun Long.twoDigits(): String = toString().padStart(2, '0')

internal fun nativeCountdownNextDelayMillis(distance: Long, precision: Int): Long {
    val modulo = when (precision) {
        3, 2 -> distance % 34L
        1 -> distance % 100L
        else -> distance % 1000L
    }
    return if (modulo <= 0L) 1L else modulo
}
