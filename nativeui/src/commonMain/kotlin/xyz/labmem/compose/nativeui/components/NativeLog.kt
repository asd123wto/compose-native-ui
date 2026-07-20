@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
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

internal fun nativeLogResolveLines(
    log: String?,
    lines: List<String>,
): List<String> = if (!log.isNullOrEmpty()) log.split('\n') else lines

internal fun nativeLogPlainText(
    lines: List<String>,
    trim: Boolean,
): String {
    val text = lines.joinToString("\n") { line -> if (trim) line.trim() else line }
    return if (text.isEmpty() && lines.isNotEmpty()) " " else text
}

internal fun nativeLogViewportHeightPx(
    rows: Int,
    fontSizePx: Float,
    lineHeight: Float,
): Int {
    val safeRows = rows.coerceAtLeast(1)
    val safeFontSizePx = fontSizePx.takeIf(Float::isFinite)?.coerceAtLeast(1f) ?: 1f
    val safeLineHeight = lineHeight.takeIf(Float::isFinite)?.coerceAtLeast(0.1f) ?: 0.1f
    return (safeRows * safeFontSizePx * safeLineHeight).roundToInt().coerceAtLeast(1)
}

internal fun nativeLogResolveScrollTop(
    options: NativeLogScrollOptions,
    maxValue: Int,
): Int? {
    val safeMaxValue = maxValue.coerceAtLeast(0)
    return when {
        options.top != null -> options.top.coerceIn(0, safeMaxValue)
        options.position == NativeLogScrollPosition.Top -> 0
        options.position == NativeLogScrollPosition.Bottom -> safeMaxValue
        else -> null
    }
}

private class NativeLogScrollJobHolder {
    var job: Job? = null
}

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
    onScroll: ((top: Int, maxValue: Int) -> Unit)? = null,
    style: NativeLogStyle = NativeLogStyle(),
    interactions: NativeLogInteractions = NativeLogInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.log
    val motion = NativeThemeDefaults.motion
    val scope = rememberCoroutineScope()
    val scrollbarState = rememberNativeScrollbarState()
    val mergedLines = remember(log, lines) { nativeLogResolveLines(log, lines) }
    val plainText = remember(mergedLines, trim) { nativeLogPlainText(mergedLines, trim) }
    val safeFontSize = fontSize.coerceAtLeast(1)
    val safeLineHeight = lineHeight.coerceAtLeast(0.1f)
    val density = LocalDensity.current
    val height = remember(rows, safeFontSize, safeLineHeight, density) {
        with(density) {
            nativeLogViewportHeightPx(
                rows = rows,
                fontSizePx = safeFontSize.sp.toPx(),
                lineHeight = safeLineHeight,
            ).toDp()
        }
    }
    val lineHeightTextUnit = (safeFontSize * safeLineHeight).sp
    val scrollJobHolder = remember { NativeLogScrollJobHolder() }
    val boundaryWheelClockStart = remember { TimeSource.Monotonic.markNow() }
    var previousScrollValue by remember { mutableStateOf<Int?>(null) }
    var silentPending by remember { mutableStateOf(false) }
    var lastBoundaryRequireMoreMillis by remember { mutableLongStateOf(-BoundaryWheelThrottleMillis) }
    val latestOnReachTop by rememberUpdatedState(onReachTop)
    val latestOnReachBottom by rememberUpdatedState(onReachBottom)
    val latestOnRequireMore by rememberUpdatedState(onRequireMore)
    val latestOnScroll by rememberUpdatedState(onScroll)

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
        latestOnScroll?.invoke(top, maxValue)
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
        val scrollAction: (NativeLogScrollOptions) -> Unit = { options ->
            scrollJobHolder.job?.cancel()
            scrollJobHolder.job = scope.launch {
                withFrameNanos { }
                val targetTop = nativeLogResolveScrollTop(
                    options = options,
                    maxValue = scrollbarState.verticalScrollState.maxValue,
                )
                if (targetTop != null && targetTop != scrollbarState.verticalScrollState.value) {
                    if (options.silent) {
                        silentPending = true
                    }
                    scrollbarState.scrollTo(top = targetTop)
                }
            }
        }
        controller.scrollAction = scrollAction
        onDispose {
            scrollJobHolder.job?.cancel()
            scrollJobHolder.job = null
            if (controller.scrollAction === scrollAction) {
                controller.scrollAction = null
            }
        }
    }

    val hasCustomization = style != NativeLogStyle() || interactions != NativeLogInteractions()
    NativeFixedCustomizationHost(
      component = "NativeLog",
      rootPart = NativeLogPart.Root,
      modifier = modifier,
      enabled = hasCustomization,
      resolveInteractions = interactions::resolve,
      stateFactory = { part, hovered, pressed ->
        NativeLogPartState(
            part = part,
            state = nativeR6PartState(hovered, pressed, loading = loading),
            rows = rows.coerceAtLeast(1),
            lineCount = mergedLines.size,
            scrollable = scrollbarState.verticalScrollState.maxValue > 0,
        )
      },
      commonState = NativeLogPartState::state,
      resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
      partName = ::nativeInspectionPartName,
      properties = {
        nativeInspectionProperties(
            "rows" to nativeInspectionNumber(it.rows),
            "lineCount" to nativeInspectionNumber(it.lineCount),
            "scrollable" to nativeInspectionBoolean(it.scrollable),
            "loading" to nativeInspectionBoolean(it.loading),
        )
      },
    ) { rootModifier ->
      Box(
        modifier = rootModifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .nativeOnPointerEvent(PointerEventType.Scroll) { event ->
                if (consumeSilentPending()) return@nativeOnPointerEvent
                val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                if (deltaY < 0f && scrollbarState.verticalScrollState.value <= 0) {
                    emitBoundaryRequireMore(NativeLogScrollPosition.Top)
                }
                if (deltaY > 0f && scrollbarState.verticalScrollState.value >= scrollbarState.verticalScrollState.maxValue) {
                    emitBoundaryRequireMore(NativeLogScrollPosition.Bottom)
                }
            },
    ) {
        CompositionLocalProvider(
          LocalNativeScrollbarInspectionEnabled provides false,
          LocalNativeCodeInspectionEnabled provides false,
        ) {
          NativeScrollbar(
            modifier = partModifier(NativeLogPart.Viewport).fillMaxSize(),
            state = scrollbarState,
            trigger = NativeScrollbarTrigger.Hover,
            onScroll = { top, _ -> handleScrollPosition(top) },
        ) {
            if (language == null) {
                Box(modifier = partModifier(NativeLogPart.Content).fillMaxWidth()) {
                    NativeLogPlainContent(
                        text = plainText,
                        fontSize = safeFontSize,
                        lineHeight = lineHeightTextUnit,
                    )
                }
            } else {
                Column(
                    modifier = partModifier(NativeLogPart.Content).fillMaxWidth(),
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
                .then(partModifier(NativeLogPart.Loader))
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 16.dp),
        ) {
            NativeLogLoader(spinProps = spinProps)
        }
      }
    }
}

@Composable
private fun NativeLogPlainContent(
    text: String,
    fontSize: Int,
    lineHeight: TextUnit,
) {
    NativeCode(
        code = text,
        trim = false,
        internalFontSize = fontSize,
        internalNoHighlight = true,
        wordWrap = true,
        fontSize = fontSize.sp,
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            lineHeight = lineHeight,
        ),
    )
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
