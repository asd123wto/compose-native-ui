package xyz.labmem.compose.nativeui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import kotlin.math.max

/**
 * @author ltty
 */
@Stable
class NativeNumberAnimationController internal constructor() {
    internal var playAction: (() -> Unit)? = null

    fun play() = playAction?.invoke()
}

internal data class NativeNumberAnimationControllerActions(
    val play: () -> Unit,
)

internal class NativeNumberAnimationControllerBinding {
    var animating: Boolean = false
    var playTarget: () -> Unit = {}

    fun play() {
        if (!animating) playTarget()
    }
}

internal fun NativeNumberAnimationController.install(actions: NativeNumberAnimationControllerActions) {
    playAction = actions.play
}

internal fun NativeNumberAnimationController.uninstall(actions: NativeNumberAnimationControllerActions) {
    if (playAction === actions.play) playAction = null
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
    style: NativeNumberAnimationStyle = NativeNumberAnimationStyle(),
    interactions: NativeNumberAnimationInteractions = NativeNumberAnimationInteractions(),
) {
    val safeDuration = max(0, duration)
    val safePrecision = precision.coerceIn(0, NATIVE_FIXED_DECIMAL_MAX_PRECISION)
    val latestOnFinish by rememberUpdatedState(onFinish)
    val latestFrom by rememberUpdatedState(from)
    val latestTo by rememberUpdatedState(to)
    val latestDuration by rememberUpdatedState(safeDuration)
    var displayedValue by remember { mutableDoubleStateOf(from) }
    var animating by remember { mutableStateOf(false) }
    var animationRequest by remember { mutableLongStateOf(0L) }

    val controllerBinding = remember { NativeNumberAnimationControllerBinding() }
    controllerBinding.animating = animating
    controllerBinding.playTarget = { animationRequest += 1L }
    val controllerActions = remember(controllerBinding) {
        NativeNumberAnimationControllerActions(play = controllerBinding::play)
    }
    DisposableEffect(controller, controllerActions) {
        controller.install(controllerActions)
        onDispose { controller.uninstall(controllerActions) }
    }

    LaunchedEffect(from, active) {
        if (!active && !animating) {
            displayedValue = from
        }
    }

    LaunchedEffect(active, from, to, safeDuration) {
        if (!active) return@LaunchedEffect
        animationRequest += 1L
    }

    LaunchedEffect(animationRequest) {
        if (animationRequest == 0L) return@LaunchedEffect
        runNativeNumberAnimation(
            from = latestFrom,
            to = latestTo,
            duration = latestDuration,
            onUpdate = { displayedValue = it },
            onFinish = {
                latestOnFinish?.invoke()
            },
            onAnimatingChange = {
                animating = it
                controllerBinding.animating = it
            },
        )
    }

    val textStyle = if (tabularNums) {
        LocalTextStyle.current.merge(TextStyle(fontFeatureSettings = "tnum"))
    } else {
        LocalTextStyle.current
    }
    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeNumberAnimation",
        enabled = style != NativeNumberAnimationStyle() || interactions != NativeNumberAnimationInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeNumberAnimationPartState(
                state = nativeR6PartState(hovered, pressed, selected = animating),
                active = active,
                showSeparator = showSeparator,
                precision = safePrecision,
            )
        },
        commonState = NativeNumberAnimationPartState::state,
        style = { style.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "active" to nativeInspectionBoolean(it.active),
                "showSeparator" to nativeInspectionBoolean(it.showSeparator),
                "precision" to nativeInspectionNumber(it.precision),
            )
        },
    )
    Text(
        modifier = rootModifier,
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
    return nativeFormatNumberAnimationValue(
        value = value,
        precision = precision.coerceIn(0, NATIVE_FIXED_DECIMAL_MAX_PRECISION),
        showSeparator = showSeparator,
        locale = locale,
    )
}

private fun nativeNumberAnimationEaseOut(t: Double): Double {
    val inverse = 1.0 - t.coerceIn(0.0, 1.0)
    return 1.0 - inverse * inverse * inverse * inverse * inverse
}
