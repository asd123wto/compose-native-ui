package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeProgressTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * @author ltty
 */
enum class NativeProgressType {
    Line,
    Circle,
    MultipleCircle,
    Dashboard,
}

/**
 * @author ltty
 */
enum class NativeProgressStatus {
    Default,
    Success,
    Error,
    Warning,
    Info,
}

/**
 * @author ltty
 */
enum class NativeProgressIndicatorPlacement {
    Outside,
    Inside,
}

/**
 * @author ltty
 */
@Immutable
data class NativeProgressGradient(
    val from: Color,
    val to: Color,
)

private sealed interface NativeProgressPaint {
    data class Solid(val color: Color) : NativeProgressPaint
    data class Gradient(val from: Color, val to: Color) : NativeProgressPaint
}

private val NativeProgressEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val LocalNativeProgressCustomization = compositionLocalOf<NativeFixedCustomizationScope<NativeProgressPartScope, NativeProgressPartState>?> { null }

@Composable
private fun Modifier.nativeProgressPart(part: NativeProgressPart, index: Int? = null): Modifier {
    val scope = NativeProgressPartScope(part, index)
    return LocalNativeProgressCustomization.current
        ?.partModifier(scope, stableKey = index)
        ?.then(this)
        ?: this
}

@Composable
fun NativeProgress(
    percentage: Float = 0f,
    percentages: List<Float> = emptyList(),
    modifier: Modifier = Modifier,
    type: NativeProgressType = NativeProgressType.Line,
    status: NativeProgressStatus = NativeProgressStatus.Default,
    processing: Boolean = false,
    showIndicator: Boolean = true,
    indicatorPlacement: NativeProgressIndicatorPlacement = NativeProgressIndicatorPlacement.Outside,
    indicatorTextColor: Color? = null,
    unit: String = "%",
    color: Color? = null,
    colors: List<Color> = emptyList(),
    gradient: NativeProgressGradient? = null,
    gradients: List<NativeProgressGradient> = emptyList(),
    railColor: Color? = null,
    railColors: List<Color> = emptyList(),
    height: Dp? = null,
    borderRadius: Dp? = null,
    fillBorderRadius: Dp? = null,
    borderShape: Shape? = null,
    fillShape: Shape? = null,
    strokeWidth: Float = 7f,
    viewBoxWidth: Float = 100f,
    offsetDegree: Float = 0f,
    gapDegree: Float? = null,
    gapOffsetDegree: Float = 0f,
    circleGap: Float = 1f,
    indicator: (@Composable () -> Unit)? = null,
    style: NativeProgressStyle = NativeProgressStyle(),
    interactions: NativeProgressInteractions = NativeProgressInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.progress
    val fill = nativeProgressPaint(color, gradient, nativeProgressFillColor(tokens, status))
    val safePercentage = nativeProgressClampPercentage(percentage)

    val resolvedPercentages = percentages.ifEmpty { listOf(percentage) }
        .map(::nativeProgressClampPercentage)
    val rootScope = NativeProgressPartScope(NativeProgressPart.Root)
    val hasCustomization = style != NativeProgressStyle() || interactions != NativeProgressInteractions()
    NativeFixedCustomizationHost(
      component = "NativeProgress",
      rootPart = rootScope,
      modifier = modifier,
      enabled = hasCustomization,
      resolveInteractions = interactions::resolve,
      stateFactory = { scope, hovered, pressed ->
        val currentPercentage = scope.index?.let { resolvedPercentages.getOrNull(it) } ?: safePercentage
        NativeProgressPartState(
            scope = scope,
            state = nativeR6PartState(hovered, pressed, loading = processing),
            type = type,
            status = status,
            percentage = currentPercentage,
            processing = processing,
        )
      },
      commonState = NativeProgressPartState::state,
      resolveStyle = { scope, state -> style.resolve(scope.part)?.resolve(state) },
      partName = { nativeInspectionPartName(it.part) },
      properties = {
        nativeInspectionProperties(
            "type" to nativeInspectionChoice(it.type),
            "status" to nativeInspectionChoice(it.status),
            "percentage" to nativeInspectionNumber(it.percentage, "%"),
            "processing" to nativeInspectionBoolean(it.processing),
            "index" to it.index?.let(::nativeInspectionNumber),
        )
      },
    ) { rootModifier ->
     CompositionLocalProvider(LocalNativeProgressCustomization provides this) {
      when (type) {
        NativeProgressType.Line -> {
            NativeProgressLine(
                percentage = safePercentage,
                modifier = rootModifier,
                status = status,
                processing = processing,
                showIndicator = showIndicator,
                indicatorPlacement = indicatorPlacement,
                indicatorTextColor = indicatorTextColor,
                unit = unit,
                fill = fill,
                railColor = railColor ?: tokens.railColor,
                height = height,
                borderRadius = borderRadius,
                fillBorderRadius = fillBorderRadius,
                borderShape = borderShape,
                fillShape = fillShape,
                indicator = indicator,
                tokens = tokens,
            )
        }

        NativeProgressType.Circle,
        NativeProgressType.Dashboard -> {
            NativeProgressCircle(
                percentage = safePercentage,
                modifier = rootModifier,
                type = type,
                status = status,
                showIndicator = showIndicator,
                indicatorTextColor = indicatorTextColor,
                unit = unit,
                fill = fill,
                railColor = railColor ?: tokens.railColor,
                strokeWidth = strokeWidth,
                viewBoxWidth = viewBoxWidth,
                offsetDegree = offsetDegree,
                gapDegree = gapDegree ?: if (type == NativeProgressType.Dashboard) 75f else 0f,
                gapOffsetDegree = gapOffsetDegree,
                indicator = indicator,
                tokens = tokens,
            )
        }

        NativeProgressType.MultipleCircle -> {
            NativeProgressMultipleCircle(
                percentages = resolvedPercentages,
                modifier = rootModifier,
                showIndicator = showIndicator,
                indicatorTextColor = indicatorTextColor,
                color = color,
                colors = colors,
                gradient = gradient,
                gradients = gradients,
                railColor = railColor,
                railColors = railColors,
                strokeWidth = strokeWidth,
                viewBoxWidth = viewBoxWidth,
                circleGap = circleGap,
                indicator = indicator,
                tokens = tokens,
            )
        }
      }
     }
    }
}

@Composable
private fun NativeProgressLine(
    percentage: Float,
    modifier: Modifier,
    status: NativeProgressStatus,
    processing: Boolean,
    showIndicator: Boolean,
    indicatorPlacement: NativeProgressIndicatorPlacement,
    indicatorTextColor: Color?,
    unit: String,
    fill: NativeProgressPaint,
    railColor: Color,
    height: Dp?,
    borderRadius: Dp?,
    fillBorderRadius: Dp?,
    borderShape: Shape?,
    fillShape: Shape?,
    indicator: (@Composable () -> Unit)?,
    tokens: NativeProgressTokens,
) {
    val motion = NativeThemeDefaults.motion
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(motion.durationFast, easing = NativeProgressEasing),
        label = "nativeProgressLinePercentage",
    )
    val inside = indicatorPlacement == NativeProgressIndicatorPlacement.Inside
    val resolvedHeight = height?.coerceAtLeast(1.dp) ?: if (inside) tokens.lineInsideHeight else tokens.railHeight
    val defaultRadius = if (height != null) resolvedHeight / 2f else if (inside) tokens.lineInsideBorderRadius else tokens.lineBorderRadius
    val railRadius = borderRadius?.coerceAtLeast(0.dp) ?: defaultRadius
    val fillRadius = fillBorderRadius?.coerceAtLeast(0.dp) ?: borderRadius?.coerceAtLeast(0.dp) ?: defaultRadius
    val railShape = borderShape ?: RoundedCornerShape(railRadius)
    val resolvedFillShape = fillShape ?: RoundedCornerShape(fillRadius)
    val indicatorText = "${nativeProgressFormatPercentage(percentage)}$unit"
    val processingPhase = if (processing) nativeProgressProcessingPhase() else 0f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(percentage, 0f..100f)
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.nativeProgressPart(NativeProgressPart.Rail)
                .weight(1f)
                .height(resolvedHeight)
                .clip(railShape)
                .background(railColor, railShape),
        ) {
            Box(
                modifier = Modifier.nativeProgressPart(NativeProgressPart.Fill)
                    .fillMaxHeight()
                    .fillMaxWidth((animatedPercentage / 100f).coerceIn(0f, 1f))
                    .clip(resolvedFillShape)
                    .nativeProgressBackground(fill, resolvedFillShape)
                    .then(
                        if (processing) {
                            Modifier.nativeProgressProcessing(tokens, fillRadius, processingPhase)
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (showIndicator && inside) {
                    Box(
                        modifier = Modifier.nativeProgressPart(NativeProgressPart.Indicator)
                            .padding(horizontal = tokens.lineInsideIndicatorPaddingHorizontal),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides (indicatorTextColor ?: tokens.textColorLineInner)) {
                            if (indicator != null) {
                                indicator()
                            } else {
                                Text(
                                    text = indicatorText,
                                    color = indicatorTextColor ?: tokens.textColorLineInner,
                                    fontSize = tokens.lineInsideFontSize,
                                    lineHeight = tokens.lineInsideFontSize,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showIndicator && !inside) {
            NativeProgressLineOutsideIndicator(
                modifier = Modifier.nativeProgressPart(NativeProgressPart.Indicator),
                status = status,
                text = indicatorText,
                indicatorTextColor = indicatorTextColor,
                indicator = indicator,
                tokens = tokens,
            )
        }
    }
}

@Composable
private fun NativeProgressLineOutsideIndicator(
    modifier: Modifier,
    status: NativeProgressStatus,
    text: String,
    indicatorTextColor: Color?,
    indicator: (@Composable () -> Unit)?,
    tokens: NativeProgressTokens,
) {
    when {
        indicator != null -> {
            Box(
                modifier = modifier.padding(start = tokens.lineIndicatorGap),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides (indicatorTextColor ?: tokens.textColorLineOuter)) {
                    indicator()
                }
            }
        }

        status == NativeProgressStatus.Default -> {
            Text(
                text = text,
                modifier = Modifier
                    .then(modifier)
                    .padding(start = tokens.lineOuterTextPaddingStart)
                    .width(tokens.lineOuterTextWidth),
                color = indicatorTextColor ?: tokens.textColorLineOuter,
                fontSize = tokens.fontSize,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }

        else -> {
            Box(
                modifier = modifier
                    .padding(start = tokens.lineIndicatorGap)
                    .width(tokens.lineOuterIconWidth)
                    .height(tokens.iconSizeLine),
                contentAlignment = Alignment.Center,
            ) {
                NativeProgressStatusIcon(
                    status = status,
                    color = nativeProgressIconColor(tokens, status),
                    size = tokens.iconSizeLine,
                )
            }
        }
    }
}

@Composable
private fun NativeProgressCircle(
    percentage: Float,
    modifier: Modifier,
    type: NativeProgressType,
    status: NativeProgressStatus,
    showIndicator: Boolean,
    indicatorTextColor: Color?,
    unit: String,
    fill: NativeProgressPaint,
    railColor: Color,
    strokeWidth: Float,
    viewBoxWidth: Float,
    offsetDegree: Float,
    gapDegree: Float,
    gapOffsetDegree: Float,
    indicator: (@Composable () -> Unit)?,
    tokens: NativeProgressTokens,
) {
    val motion = NativeThemeDefaults.motion
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(motion.durationMid, easing = NativeProgressEasing),
        label = "nativeProgressCirclePercentage",
    )
    Box(
        modifier = modifier
            .size(tokens.circleSize)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(percentage, 0f..100f)
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.nativeProgressPart(NativeProgressPart.Rail).fillMaxSize()) {
            val safeViewBox = viewBoxWidth.takeIf { it > 0f } ?: 100f
            val safeStroke = strokeWidth.coerceAtLeast(0.1f)
            val strokePx = (size.minDimension * safeStroke / (safeViewBox + safeStroke)).coerceAtLeast(0.5f)
            val inset = strokePx / 2f
            val arcSize = Size(
                width = (size.width - strokePx).coerceAtLeast(0.1f),
                height = (size.height - strokePx).coerceAtLeast(0.1f),
            )
            val safeGap = gapDegree.coerceIn(0f, 360f)
            val availableSweep = (360f - safeGap).coerceAtLeast(0f)
            val railStart = 90f + safeGap / 2f + gapOffsetDegree
            val fillStart = railStart + if (type == NativeProgressType.Circle) offsetDegree else 0f
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)

            // Naive 使用 SVG path + stroke-dasharray；Compose 侧用同一 viewBox 比例换算成 Canvas 圆弧。
            if (availableSweep > 0f) {
                drawArc(
                    color = railColor,
                    startAngle = railStart,
                    sweepAngle = availableSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = stroke,
                )
            }
            if (animatedPercentage > 0f && availableSweep > 0f) {
                drawArc(
                    brush = fill.circleBrush(size),
                    startAngle = fillStart,
                    sweepAngle = availableSweep * (animatedPercentage / 100f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = stroke,
                )
            }
        }

        if (showIndicator) {
            Box(modifier = Modifier.nativeProgressPart(NativeProgressPart.Indicator)) {
                NativeProgressCircleIndicator(
                    percentage = percentage,
                    unit = unit,
                    status = status,
                    indicatorTextColor = indicatorTextColor,
                    indicator = indicator,
                    tokens = tokens,
                )
            }
        }
    }
}

@Composable
private fun NativeProgressCircleIndicator(
    percentage: Float,
    unit: String,
    status: NativeProgressStatus,
    indicatorTextColor: Color?,
    indicator: (@Composable () -> Unit)?,
    tokens: NativeProgressTokens,
) {
    when {
        indicator != null -> {
            CompositionLocalProvider(LocalContentColor provides (indicatorTextColor ?: tokens.textColorCircle)) {
                indicator()
            }
        }

        status != NativeProgressStatus.Default -> {
            NativeProgressStatusIcon(
                status = status,
                color = nativeProgressIconColor(tokens, status),
                size = tokens.iconSizeCircle,
            )
        }

        else -> {
            Text(
                text = "${nativeProgressFormatPercentage(percentage)}$unit",
                color = indicatorTextColor ?: tokens.textColorCircle,
                style = TextStyle(
                    fontSize = tokens.fontSizeCircle,
                    fontWeight = FontWeight(tokens.fontWeightCircle),
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NativeProgressMultipleCircle(
    percentages: List<Float>,
    modifier: Modifier,
    showIndicator: Boolean,
    indicatorTextColor: Color?,
    color: Color?,
    colors: List<Color>,
    gradient: NativeProgressGradient?,
    gradients: List<NativeProgressGradient>,
    railColor: Color?,
    railColors: List<Color>,
    strokeWidth: Float,
    viewBoxWidth: Float,
    circleGap: Float,
    indicator: (@Composable () -> Unit)?,
    tokens: NativeProgressTokens,
) {
    val motion = NativeThemeDefaults.motion
    val animatedPercentages = percentages.mapIndexed { index, value ->
        val animated by animateFloatAsState(
            targetValue = value,
            animationSpec = tween(motion.durationMid, easing = NativeProgressEasing),
            label = "nativeProgressMultipleCirclePercentage$index",
        )
        animated
    }

    Box(
        modifier = modifier.size(tokens.multipleCircleSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.nativeProgressPart(NativeProgressPart.Rail).fillMaxSize()) {
            val safeViewBox = viewBoxWidth.takeIf { it > 0f } ?: 100f
            val safeStroke = strokeWidth.coerceAtLeast(0.1f)
            val strokePx = (size.minDimension * safeStroke / safeViewBox).coerceAtLeast(0.5f)
            val gapPx = (size.minDimension * circleGap.coerceAtLeast(0f) / safeViewBox).coerceAtLeast(0f)
            val baseRailColor = railColor ?: tokens.railColor
            animatedPercentages.forEachIndexed { index, value ->
                // 多环半径按 Naive 的 viewBox、strokeWidth、circleGap 公式逐圈向内收缩。
                val radius = size.minDimension / 2f - strokePx / 2f - index * (strokePx + gapPx)
                if (radius <= 0f) return@forEachIndexed
                val topLeft = Offset(size.width / 2f - radius, size.height / 2f - radius)
                val arcSize = Size(radius * 2f, radius * 2f)
                val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                drawArc(
                    color = railColors.getOrNull(index) ?: baseRailColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
                if (value > 0f) {
                    val fill = nativeProgressPaintAt(
                        index = index,
                        color = color,
                        colors = colors,
                        gradient = gradient,
                        gradients = gradients,
                        defaultColor = nativeProgressFillColor(tokens, NativeProgressStatus.Default),
                    )
                    drawArc(
                        brush = fill.multipleCircleBrush(size),
                        startAngle = -90f,
                        sweepAngle = 360f * (value / 100f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke,
                    )
                }
            }
        }

        if (showIndicator && indicator != null) {
            Box(modifier = Modifier.nativeProgressPart(NativeProgressPart.Indicator)) {
                CompositionLocalProvider(LocalContentColor provides (indicatorTextColor ?: tokens.textColorCircle)) {
                    indicator()
                }
            }
        }
    }
}

@Composable
private fun NativeProgressStatusIcon(
    status: NativeProgressStatus,
    color: Color,
    size: Dp,
) {
    if (status == NativeProgressStatus.Default) return
    Canvas(modifier = Modifier.size(size)) {
        val minDimension = this.size.minDimension.coerceAtLeast(1f)
        val strokeWidth = (minDimension * 0.09f).coerceIn(1.4f, 3.4f)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        when (status) {
            NativeProgressStatus.Success -> {
                drawCircle(color = color, radius = minDimension * 0.41f, style = stroke)
                drawLine(color, Offset(this.size.width * 0.30f, this.size.height * 0.52f), Offset(this.size.width * 0.45f, this.size.height * 0.67f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(this.size.width * 0.45f, this.size.height * 0.67f), Offset(this.size.width * 0.72f, this.size.height * 0.36f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
            }

            NativeProgressStatus.Info -> {
                drawCircle(color = color, radius = minDimension * 0.41f, style = stroke)
                drawCircle(color = color, radius = strokeWidth * 0.62f, center = Offset(this.size.width / 2f, this.size.height * 0.34f))
                drawLine(color, Offset(this.size.width / 2f, this.size.height * 0.47f), Offset(this.size.width / 2f, this.size.height * 0.70f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
            }

            NativeProgressStatus.Warning -> {
                val top = Offset(this.size.width / 2f, this.size.height * 0.17f)
                val left = Offset(this.size.width * 0.18f, this.size.height * 0.78f)
                val right = Offset(this.size.width * 0.82f, this.size.height * 0.78f)
                drawLine(color, top, left, strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, left, right, strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, right, top, strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(this.size.width / 2f, this.size.height * 0.38f), Offset(this.size.width / 2f, this.size.height * 0.58f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawCircle(color = color, radius = strokeWidth * 0.54f, center = Offset(this.size.width / 2f, this.size.height * 0.69f))
            }

            NativeProgressStatus.Error -> {
                drawCircle(color = color, radius = minDimension * 0.41f, style = stroke)
                drawLine(color, Offset(this.size.width * 0.36f, this.size.height * 0.36f), Offset(this.size.width * 0.64f, this.size.height * 0.64f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(this.size.width * 0.64f, this.size.height * 0.36f), Offset(this.size.width * 0.36f, this.size.height * 0.64f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
            }

            NativeProgressStatus.Default -> Unit
        }
    }
}

private fun Modifier.nativeProgressBackground(
    paint: NativeProgressPaint,
    shape: Shape,
): Modifier {
    return when (paint) {
        is NativeProgressPaint.Solid -> background(paint.color, shape)
        is NativeProgressPaint.Gradient -> background(Brush.horizontalGradient(listOf(paint.from, paint.to)), shape)
    }
}

private fun Modifier.nativeProgressProcessing(
    tokens: NativeProgressTokens,
    radius: Dp,
    phase: Float,
): Modifier {
    return drawWithContent {
        drawContent()
        val transitionWidth = size.width
        if (transitionWidth <= 0f) return@drawWithContent
        if (phase >= 0.66f) return@drawWithContent
        val local = phase / 0.66f
        val alpha = (1f - local).coerceIn(0f, 1f)
        val width = transitionWidth * local
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    tokens.lineProcessingFrom.copy(alpha = tokens.lineProcessingFrom.alpha * alpha),
                    tokens.lineProcessingTo.copy(alpha = tokens.lineProcessingTo.alpha * alpha),
                ),
                startX = 0f,
                endX = width.coerceAtLeast(1f),
            ),
            size = Size(width, size.height),
            cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
        )
    }
}

@Composable
private fun nativeProgressProcessingPhase(): Float {
    val transition = rememberInfiniteTransition(label = "nativeProgressProcessing")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "nativeProgressProcessingPhase",
    )
    return phase
}

private fun NativeProgressPaint.circleBrush(size: Size): Brush {
    return when (this) {
        is NativeProgressPaint.Solid -> SolidColor(color)
        is NativeProgressPaint.Gradient -> Brush.linearGradient(
            colors = listOf(from, to),
            start = Offset(0f, size.height),
            end = Offset(size.width, 0f),
        )
    }
}

private fun NativeProgressPaint.multipleCircleBrush(size: Size): Brush {
    return when (this) {
        is NativeProgressPaint.Solid -> SolidColor(color)
        is NativeProgressPaint.Gradient -> Brush.linearGradient(
            colors = listOf(from, to),
            start = Offset(size.width, 0f),
            end = Offset(0f, size.height),
        )
    }
}

private fun nativeProgressPaint(
    color: Color?,
    gradient: NativeProgressGradient?,
    defaultColor: Color,
): NativeProgressPaint {
    return when {
        gradient != null -> NativeProgressPaint.Gradient(gradient.from, gradient.to)
        color != null -> NativeProgressPaint.Solid(color)
        else -> NativeProgressPaint.Solid(defaultColor)
    }
}

private fun nativeProgressPaintAt(
    index: Int,
    color: Color?,
    colors: List<Color>,
    gradient: NativeProgressGradient?,
    gradients: List<NativeProgressGradient>,
    defaultColor: Color,
): NativeProgressPaint {
    val itemGradient = gradients.getOrNull(index)
    val itemColor = colors.getOrNull(index)
    return when {
        itemGradient != null -> NativeProgressPaint.Gradient(itemGradient.from, itemGradient.to)
        itemColor != null -> NativeProgressPaint.Solid(itemColor)
        gradient != null -> NativeProgressPaint.Gradient(gradient.from, gradient.to)
        color != null -> NativeProgressPaint.Solid(color)
        else -> NativeProgressPaint.Solid(defaultColor)
    }
}

private fun nativeProgressFillColor(tokens: NativeProgressTokens, status: NativeProgressStatus): Color {
    return when (status) {
        NativeProgressStatus.Default -> tokens.fillColor
        NativeProgressStatus.Info -> tokens.fillColorInfo
        NativeProgressStatus.Success -> tokens.fillColorSuccess
        NativeProgressStatus.Warning -> tokens.fillColorWarning
        NativeProgressStatus.Error -> tokens.fillColorError
    }
}

private fun nativeProgressIconColor(tokens: NativeProgressTokens, status: NativeProgressStatus): Color {
    return when (status) {
        NativeProgressStatus.Default -> tokens.iconColor
        NativeProgressStatus.Info -> tokens.iconColorInfo
        NativeProgressStatus.Success -> tokens.iconColorSuccess
        NativeProgressStatus.Warning -> tokens.iconColorWarning
        NativeProgressStatus.Error -> tokens.iconColorError
    }
}

private fun nativeProgressClampPercentage(value: Float): Float {
    return if (value.isFinite()) value.coerceIn(0f, 100f) else 0f
}

private fun nativeProgressFormatPercentage(value: Float): String {
    val safe = nativeProgressClampPercentage(value)
    val rounded = safe.roundToInt()
    if (abs(safe - rounded) < 0.005f) return rounded.toString()
    val scaled = floor(safe * 100f + 0.5f).toInt()
    val integerPart = scaled / 100
    val fractionalPart = scaled % 100
    return "$integerPart.${fractionalPart.toString().padStart(2, '0')}"
        .trimEnd('0')
        .trimEnd('.')
}
