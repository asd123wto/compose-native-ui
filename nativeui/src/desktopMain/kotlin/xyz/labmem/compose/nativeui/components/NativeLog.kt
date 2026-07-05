@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.roundToInt
import kotlin.time.TimeSource

/**
 * @author ltty
 */
enum class NativeLogScrollPosition {
    Top,
    Bottom,
}

/**
 * @author ltty
 */
data class NativeLogScrollOptions(
    val top: Int? = null,
    val position: NativeLogScrollPosition? = null,
    val silent: Boolean = false,
)

/**
 * @author ltty
 */
data class NativeLogSpinProps(
    val stroke: androidx.compose.ui.graphics.Color? = null,
    val strokeWidth: Float? = null,
    val scale: Float = 0.85f,
    val radius: Float = 100f,
)

/**
 * @author ltty
 */
@Stable
class NativeLogController internal constructor() {
    internal var scrollAction: ((NativeLogScrollOptions) -> Unit)? = null

    fun scrollTo(options: NativeLogScrollOptions) {
        scrollAction?.invoke(options)
    }

    fun scrollTo(top: Int, silent: Boolean = false) {
        scrollTo(NativeLogScrollOptions(top = top, silent = silent))
    }

    fun scrollTo(position: NativeLogScrollPosition, silent: Boolean = false) {
        scrollTo(NativeLogScrollOptions(position = position, silent = silent))
    }
}

@Composable
fun rememberNativeLogController(): NativeLogController = remember {
    NativeLogController()
}

@Composable
fun NativeLog(
    modifier: Modifier = Modifier,
    log: String? = null,
    lines: List<String> = emptyList(),
    loading: Boolean = false,
    trim: Boolean = false,
    language: String? = null,
    rows: Int = 15,
    fontSize: Int = 14,
    lineHeight: Float = 1.25f,
    offsetTop: Int = 0,
    offsetBottom: Int = 0,
    highlighter: NativeCodeHighlighter? = null,
    hljs: NativeCodeHighlighter? = null,
    spinProps: NativeLogSpinProps? = null,
    controller: NativeLogController = rememberNativeLogController(),
    onReachTop: (() -> Unit)? = null,
    onReachBottom: (() -> Unit)? = null,
    onRequireMore: ((from: NativeLogScrollPosition) -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.log
    val motion = NativeThemeDefaults.motion
    val scope = rememberCoroutineScope()
    val scrollbarState = rememberNativeScrollbarState()
    val mergedLines by remember(log, lines) {
        derivedStateOf {
            if (!log.isNullOrEmpty()) log.split('\n') else lines
        }
    }
    val safeFontSize = fontSize.coerceAtLeast(1)
    val safeLineHeight = lineHeight.coerceAtLeast(0.1f)
    val height = remember(rows, safeFontSize, safeLineHeight) {
        (rows.coerceAtLeast(1) * safeFontSize * safeLineHeight).roundToInt().dp
    }
    val lineHeightTextUnit = (safeFontSize * safeLineHeight).sp
    val boundaryWheelClockStart = remember { TimeSource.Monotonic.markNow() }
    var previousScrollValue by remember { mutableStateOf<Int?>(null) }
    var silentPending by remember { mutableStateOf(false) }
    var lastBoundaryRequireMoreMillis by remember { mutableLongStateOf(-BoundaryWheelThrottleMillis) }
    val latestOnReachTop by rememberUpdatedState(onReachTop)
    val latestOnReachBottom by rememberUpdatedState(onReachBottom)
    val latestOnRequireMore by rememberUpdatedState(onRequireMore)

    fun consumeSilentPending(): Boolean {
        if (!silentPending) return false
        silentPending = false
        return true
    }

    fun emitBoundaryRequireMore(position: NativeLogScrollPosition) {
        val now = boundaryWheelClockStart.elapsedNow().inWholeMilliseconds
        if (now - lastBoundaryRequireMoreMillis >= BoundaryWheelThrottleMillis) {
            lastBoundaryRequireMoreMillis = now
            latestOnRequireMore?.invoke(position)
        }
    }

    fun handleScrollPosition(top: Int) {
        val previous = previousScrollValue
        previousScrollValue = top
        if (consumeSilentPending()) return
        if (previous == null || top == previous) return

        val maxValue = scrollbarState.verticalScrollState.maxValue
        if (top <= offsetTop.coerceAtLeast(0)) {
            latestOnRequireMore?.invoke(NativeLogScrollPosition.Top)
            latestOnReachTop?.invoke()
        }
        if (maxValue - top <= offsetBottom.coerceAtLeast(0)) {
            latestOnRequireMore?.invoke(NativeLogScrollPosition.Bottom)
            latestOnReachBottom?.invoke()
        }
    }

    DisposableEffect(controller, scrollbarState) {
        controller.scrollAction = { options ->
            val targetTop = when {
                options.top != null -> options.top.coerceIn(0, scrollbarState.verticalScrollState.maxValue)
                options.position == NativeLogScrollPosition.Top -> 0
                options.position == NativeLogScrollPosition.Bottom -> scrollbarState.verticalScrollState.maxValue
                else -> null
            }
            if (targetTop != null && targetTop != scrollbarState.verticalScrollState.value) {
                if (options.silent) {
                    silentPending = true
                }
                scope.launch {
                    scrollbarState.scrollTo(top = targetTop)
                }
            }
        }
        onDispose {
            if (controller.scrollAction != null) {
                controller.scrollAction = null
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .onPointerEvent(PointerEventType.Scroll) { event ->
                if (consumeSilentPending()) return@onPointerEvent
                val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                if (deltaY < 0f && scrollbarState.verticalScrollState.value <= 0) {
                    emitBoundaryRequireMore(NativeLogScrollPosition.Top)
                }
                if (deltaY > 0f && scrollbarState.verticalScrollState.value >= scrollbarState.verticalScrollState.maxValue) {
                    emitBoundaryRequireMore(NativeLogScrollPosition.Bottom)
                }
            },
    ) {
        NativeScrollbar(
            modifier = Modifier.fillMaxSize(),
            state = scrollbarState,
            trigger = NativeScrollbarTrigger.Hover,
            onScroll = { top, _ -> handleScrollPosition(top) },
        ) {
            SelectionContainer {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    mergedLines.forEach { line ->
                        NativeLogLine(
                            line = line,
                            trim = trim,
                            language = language,
                            highlighter = highlighter,
                            hljs = hljs,
                            fontSize = safeFontSize,
                            lineHeight = lineHeightTextUnit,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = loading,
            enter = fadeIn(tween(motion.durationMid, easing = FastOutSlowInEasing)) +
                scaleIn(
                    animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing),
                    initialScale = 0.85f,
                    transformOrigin = TransformOrigin(1f, 0f),
                ),
            exit = fadeOut(tween(motion.durationFast, easing = FastOutSlowInEasing)) +
                scaleOut(
                    animationSpec = tween(motion.durationFast, easing = FastOutSlowInEasing),
                    targetScale = 0.85f,
                    transformOrigin = TransformOrigin(1f, 0f),
                ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 16.dp),
        ) {
            NativeLogLoader(spinProps = spinProps)
        }
    }
}

@Composable
private fun NativeLogLine(
    line: String,
    trim: Boolean,
    language: String?,
    highlighter: NativeCodeHighlighter?,
    hljs: NativeCodeHighlighter?,
    fontSize: Int,
    lineHeight: TextUnit,
) {
    val text = if (trim) line.trim() else line
    NativeCode(
        code = text.ifEmpty { " " },
        language = language,
        trim = false,
        highlighter = highlighter,
        hljs = hljs,
        internalFontSize = fontSize,
        internalNoHighlight = language == null,
        wordWrap = true,
        fontSize = fontSize.sp,
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            lineHeight = lineHeight,
        ),
    )
}

@Composable
private fun NativeLogLoader(
    spinProps: NativeLogSpinProps?,
) {
    val tokens = NativeThemeDefaults.semantic.log
    val shape = RoundedCornerShape(17.dp)
    val textColor = tokens.loaderTextColor.takeOrElse { LocalContentColor.current }
    Row(
        modifier = Modifier
            .height(tokens.loaderHeight)
            .background(tokens.loaderColor, shape)
            .border(tokens.loaderBorderWidth, tokens.loaderBorderColor, shape)
            .padding(start = 12.dp, end = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeSpin(
            size = 20.dp,
            color = spinProps?.stroke ?: tokens.loadingColor,
            stroke = spinProps?.stroke,
            strokeWidth = spinProps?.strokeWidth,
            scale = spinProps?.scale ?: 0.85f,
            radius = spinProps?.radius ?: 100f,
        )
        Text(
            text = NativeThemeDefaults.locale.loadingText,
            color = textColor,
            fontSize = if (tokens.loaderFontSize.isUnspecified) 14.sp else tokens.loaderFontSize,
        )
    }
}

private const val BoundaryWheelThrottleMillis = 300L
