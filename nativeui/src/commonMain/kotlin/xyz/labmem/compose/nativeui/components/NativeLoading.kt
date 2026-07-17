package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.PI

/**
 * 基础加载圆环，供 Spin、Button、Message 等组件复用。
 *
 * strokeWidth 使用绘制像素；Spin 自身会先把 Naive UI 的相对线宽换算成这个值。
 */
@Composable
fun NativeLoadingSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    color: Color,
    strokeWidth: Float = 1.8f,
    sweepAngle: Float = 300f,
    durationMillis: Int? = null,
    scale: Float = 1f,
    trackAlpha: Float = 0f,
) {
    val resolvedDurationMillis = (durationMillis ?: NativeThemeDefaults.motion.durationSlow).coerceAtLeast(1)
    val safeScale = scale.coerceAtLeast(0.01f)
    val safeStroke = strokeWidth.coerceAtLeast(0.6f)
    val safeSweep = sweepAngle.coerceIn(20f, 340f)
    val safeTrackAlpha = trackAlpha.coerceIn(0f, 1f)

    val transition = rememberInfiniteTransition(label = "nativeLoadingSpinner")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(resolvedDurationMillis, easing = LinearEasing)),
        label = "nativeLoadingSpinnerPhase",
    )
    val containerPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(NativeBaseLoadingContainerDurationMillis, easing = LinearEasing)),
        label = "nativeLoadingSpinnerContainerPhase",
    )

    val headRotation = 270f * phase
    val arcRotation = lerpThreeStops(phase, 0f, 135f, 450f)
    val dashOffsetFactor = lerpThreeStops(phase, 5.67f, 1.42f, 5.67f)
    val containerRotation = 360f * containerPhase

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = safeScale
                scaleY = safeScale
            }
    ) {
        val minDimension = minOf(this.size.width, this.size.height).coerceAtLeast(1f)
        val stroke = safeStroke.coerceAtMost(minDimension)
        val radius = (minDimension / 2f - stroke / 2f).coerceAtLeast(0.1f)
        val circumference = (2f * PI.toFloat() * radius).coerceAtLeast(1f)
        val dashArrayLength = 5.67f * radius
        val dashOffsetLength = dashOffsetFactor * radius
        val dynamicSweep = (((dashArrayLength - dashOffsetLength).coerceAtLeast(0f) / circumference) * 360f)
            .coerceIn(8f, safeSweep)
        val start = containerRotation + headRotation + arcRotation - 90f

        if (safeTrackAlpha > 0f) {
            drawArc(
                color = color.copy(alpha = safeTrackAlpha),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }

        drawArc(
            color = color,
            startAngle = start,
            sweepAngle = dynamicSweep,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

private const val NativeBaseLoadingContainerDurationMillis = 3000
private const val NativeSpinCustomIconRotateDurationMillis = 2000
private const val NativeSpinContentSpinningOpacity = 0.5f

private fun lerpThreeStops(phase: Float, start: Float, middle: Float, end: Float): Float {
    val p = phase.coerceIn(0f, 1f)
    return if (p <= 0.5f) {
        val t = p / 0.5f
        start + (middle - start) * t
    } else {
        val t = (p - 0.5f) / 0.5f
        middle + (end - middle) * t
    }
}

/**
 * Naive UI Spin 的 Compose 映射。
 *
 * 直接使用时始终显示加载图标；只有包裹内容时，show/spinning/delayMillis 才会控制覆盖态。
 */
@Composable
fun NativeSpin(
    modifier: Modifier = Modifier,
    spinning: Boolean = true,
    show: Boolean? = null,
    description: String? = null,
    size: Dp = NativeThemeDefaults.metrics.heightMedium,
    color: Color = NativeThemeDefaults.palette.primary,
    stroke: Color? = null,
    delayMillis: Int = 0,
    rotateIcon: Boolean = true,
    strokeWidth: Float? = null,
    radius: Float = 100f,
    scale: Float = 1f,
    icon: (@Composable () -> Unit)? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    contentModifier: Modifier = Modifier,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    NativeSpinImpl(
        modifier = modifier,
        spinning = spinning,
        show = show,
        description = description,
        size = size,
        color = color,
        stroke = stroke,
        delayMillis = delayMillis,
        rotateIcon = rotateIcon,
        strokeWidth = strokeWidth,
        radius = radius,
        scale = scale,
        icon = icon,
        descriptionContent = descriptionContent,
        contentModifier = contentModifier,
        content = content,
        style = NativeSpinStyle(),
        interactions = NativeSpinInteractions(),
    )
}

@Composable
fun NativeSpin(
    modifier: Modifier = Modifier,
    spinning: Boolean = true,
    show: Boolean? = null,
    description: String? = null,
    size: Dp = NativeThemeDefaults.metrics.heightMedium,
    color: Color = NativeThemeDefaults.palette.primary,
    stroke: Color? = null,
    delayMillis: Int = 0,
    rotateIcon: Boolean = true,
    strokeWidth: Float? = null,
    radius: Float = 100f,
    scale: Float = 1f,
    style: NativeSpinStyle,
    interactions: NativeSpinInteractions = NativeSpinInteractions(),
    icon: (@Composable () -> Unit)? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    contentModifier: Modifier = Modifier,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    NativeSpinImpl(
        modifier = modifier,
        spinning = spinning,
        show = show,
        description = description,
        size = size,
        color = color,
        stroke = stroke,
        delayMillis = delayMillis,
        rotateIcon = rotateIcon,
        strokeWidth = strokeWidth,
        radius = radius,
        scale = scale,
        icon = icon,
        descriptionContent = descriptionContent,
        contentModifier = contentModifier,
        content = content,
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeSpinImpl(
    modifier: Modifier,
    spinning: Boolean,
    show: Boolean?,
    description: String?,
    size: Dp,
    color: Color,
    stroke: Color?,
    delayMillis: Int,
    rotateIcon: Boolean,
    strokeWidth: Float?,
    radius: Float,
    scale: Float,
    icon: (@Composable () -> Unit)?,
    descriptionContent: (@Composable () -> Unit)?,
    contentModifier: Modifier,
    content: (@Composable BoxScope.() -> Unit)?,
    style: NativeSpinStyle,
    interactions: NativeSpinInteractions,
) {
    val motion = NativeThemeDefaults.motion
    val actualSpinning = show ?: spinning
    val actualColor = stroke ?: color
    val hasContent = content != null
    val resolvedStrokeWidth = remember(size, strokeWidth, radius) {
        nativeSpinStrokeWidthDp(size = size, strokeWidth = strokeWidth, radius = radius)
    }
    var visible by remember(hasContent) { mutableStateOf(!hasContent || (actualSpinning && delayMillis <= 0)) }
    val dispatcher = remember { NativePartInteractionDispatcher(NativeSpinPart.Root) }
    val hovered = remember { mutableStateMapOf<NativeSpinPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeSpinStyle() || interactions != NativeSpinInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }

    LaunchedEffect(hasContent, actualSpinning, delayMillis) {
        if (!hasContent) {
            visible = true
            return@LaunchedEffect
        }
        if (!actualSpinning) {
            visible = false
            return@LaunchedEffect
        }
        val safeDelay = delayMillis.coerceAtLeast(0)
        if (safeDelay <= 0) {
            visible = true
            return@LaunchedEffect
        }
        visible = false
        delay(safeDelay.toLong())
        if (actualSpinning) {
            visible = true
        }
    }

    if (content == null) {
        val rootState = nativeSpinPartState(
            part = NativeSpinPart.Root,
            loading = true,
            hasContent = false,
            delayed = false,
            hovered = hovered[NativeSpinPart.Root] == true,
            pressed = dispatcher.pressedPart == NativeSpinPart.Root,
        )
        NativeComponentInspection(
            component = "NativeSpin",
            modifier = modifier,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "hasContent" to nativeInspectionBoolean(false),
                "spinning" to nativeInspectionBoolean(true),
            ),
        ) { inspectedModifier ->
        NativeSpinBody(
            modifier = inspectedModifier
                .then(style.root?.resolve(rootState) ?: Modifier)
                .then(
                    if (hasCustomization) {
                        Modifier
                            .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                            .nativeFixedInteractionTarget(
                                part = NativeSpinPart.Root,
                                dispatcher = dispatcher,
                                hovered = hovered[NativeSpinPart.Root] == true,
                                onHoverChange = { hovered[NativeSpinPart.Root] = it },
                            )
                            .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                            .nativeOnPointerEvent(PointerEventType.Release) {
                                dispatcher.performPointerClick(NativeSpinPart.Root) {}
                            }
                    } else {
                        Modifier
                    },
                ),
            size = size,
            color = actualColor,
            strokeWidth = resolvedStrokeWidth,
            scale = scale,
            rotateIcon = rotateIcon,
            icon = icon,
            description = description,
            descriptionContent = descriptionContent,
            style = style,
            dispatcher = dispatcher,
            hovered = hovered,
            loading = true,
            hasContent = false,
            delayed = false,
            hasCustomization = hasCustomization,
        )
        }
        return
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) NativeSpinContentSpinningOpacity else 1f,
        animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing),
        label = "nativeSpinContentOpacity",
    )

    val rootState = nativeSpinPartState(
        part = NativeSpinPart.Root,
        loading = visible,
        hasContent = true,
        delayed = actualSpinning && !visible && delayMillis > 0,
        hovered = hovered[NativeSpinPart.Root] == true,
        pressed = dispatcher.pressedPart == NativeSpinPart.Root,
    )
    NativeComponentInspection(
        component = "NativeSpin",
        modifier = modifier,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "hasContent" to nativeInspectionBoolean(true),
            "spinning" to nativeInspectionBoolean(visible),
            "delayed" to nativeInspectionBoolean(actualSpinning && !visible && delayMillis > 0),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .then(style.root?.resolve(rootState) ?: Modifier)
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = NativeSpinPart.Root,
                            dispatcher = dispatcher,
                            hovered = hovered[NativeSpinPart.Root] == true,
                            onHoverChange = { hovered[NativeSpinPart.Root] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClick(NativeSpinPart.Root) {}
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        val contentState = nativeSpinPartState(
            part = NativeSpinPart.Content,
            loading = visible,
            hasContent = true,
            delayed = actualSpinning && !visible && delayMillis > 0,
            hovered = hovered[NativeSpinPart.Content] == true,
            pressed = dispatcher.pressedPart == NativeSpinPart.Content,
        )
        Box(
            modifier = contentModifier
                .graphicsLayer { alpha = contentAlpha }
                .then(style.content?.resolve(contentState) ?: Modifier)
                .nativeFixedPart(
                    component = "NativeSpin",
                    partName = "content",
                    part = NativeSpinPart.Content,
                    dispatcher = dispatcher,
                    state = contentState.state,
                    hovered = hovered[NativeSpinPart.Content] == true,
                    onHoverChange = { hovered[NativeSpinPart.Content] = it },
                    enabled = hasCustomization,
                ),
            content = content,
        )
        if (visible) {
            val overlayState = nativeSpinPartState(
                part = NativeSpinPart.Overlay,
                loading = true,
                hasContent = true,
                delayed = false,
                hovered = hovered[NativeSpinPart.Overlay] == true,
                pressed = dispatcher.pressedPart == NativeSpinPart.Overlay,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(style.overlay?.resolve(overlayState) ?: Modifier)
                    .nativeFixedPart(
                        component = "NativeSpin",
                        partName = "overlay",
                        part = NativeSpinPart.Overlay,
                        dispatcher = dispatcher,
                        state = overlayState.state,
                        hovered = hovered[NativeSpinPart.Overlay] == true,
                        onHoverChange = { hovered[NativeSpinPart.Overlay] = it },
                        enabled = hasCustomization,
                    )
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                            }
                        }
                    },
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing)),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                NativeSpinBody(
                    size = size,
                    color = actualColor,
                    strokeWidth = resolvedStrokeWidth,
                    scale = scale,
                    rotateIcon = rotateIcon,
                    icon = icon,
                    description = description,
                    descriptionContent = descriptionContent,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hovered,
                    loading = visible,
                    hasContent = true,
                    delayed = false,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
    }
}

@Composable
private fun NativeSpinBody(
    modifier: Modifier = Modifier,
    size: Dp,
    color: Color,
    strokeWidth: Float,
    scale: Float,
    rotateIcon: Boolean,
    icon: (@Composable () -> Unit)?,
    description: String?,
    descriptionContent: (@Composable () -> Unit)?,
    style: NativeSpinStyle,
    dispatcher: NativePartInteractionDispatcher<NativeSpinPart>,
    hovered: MutableMap<NativeSpinPart, Boolean>,
    loading: Boolean,
    hasContent: Boolean,
    delayed: Boolean,
    hasCustomization: Boolean,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NativeSpinIndicator(
            modifier = nativeSpinPartModifier(
                part = NativeSpinPart.Indicator,
                style = style,
                dispatcher = dispatcher,
                hovered = hovered,
                loading = loading,
                hasContent = hasContent,
                delayed = delayed,
                hasCustomization = hasCustomization,
            ),
            size = size,
            color = color,
            strokeWidth = strokeWidth,
            scale = scale,
            rotateIcon = rotateIcon,
            trackAlpha = 0f,
            icon = icon,
        )
        if (description != null || descriptionContent != null) {
            CompositionLocalProvider(LocalContentColor provides color) {
                if (descriptionContent != null) {
                    Box(modifier = nativeSpinPartModifier(
                        part = NativeSpinPart.Description,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        loading = loading,
                        hasContent = hasContent,
                        delayed = delayed,
                        hasCustomization = hasCustomization,
                    )) { descriptionContent() }
                } else {
                    NativeSpinDescription(
                        description = description,
                        color = color,
                        modifier = nativeSpinPartModifier(
                            part = NativeSpinPart.Description,
                            style = style,
                            dispatcher = dispatcher,
                            hovered = hovered,
                            loading = loading,
                            hasContent = hasContent,
                            delayed = delayed,
                            hasCustomization = hasCustomization,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeSpinIndicator(
    modifier: Modifier = Modifier,
    size: Dp,
    color: Color,
    strokeWidth: Float,
    scale: Float,
    rotateIcon: Boolean,
    trackAlpha: Float,
    icon: (@Composable () -> Unit)?,
) {
    if (icon == null) {
        NativeLoadingSpinner(
            modifier = modifier,
            size = size,
            color = color,
            strokeWidth = strokeWidth,
            trackAlpha = trackAlpha,
            scale = scale,
        )
        return
    }

    val rotation = if (rotateIcon) {
        val transition = rememberInfiniteTransition(label = "nativeSpinIcon")
        val animatedRotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(animation = tween(NativeSpinCustomIconRotateDurationMillis, easing = LinearEasing)),
            label = "nativeSpinIconRotation",
        )
        animatedRotation
    } else {
        0f
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                rotationZ = if (rotateIcon) rotation else 0f
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            icon()
        }
    }
}

@Composable
private fun NativeSpinDescription(
    description: String?,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (description == null) return
    Text(
        text = description,
        color = color,
        fontSize = 14.sp,
        modifier = modifier,
    )
}

@Composable
private fun nativeSpinPartModifier(
    part: NativeSpinPart,
    style: NativeSpinStyle,
    dispatcher: NativePartInteractionDispatcher<NativeSpinPart>,
    hovered: MutableMap<NativeSpinPart, Boolean>,
    loading: Boolean,
    hasContent: Boolean,
    delayed: Boolean,
    hasCustomization: Boolean,
): Modifier {
    val state = nativeSpinPartState(
        part = part,
        loading = loading,
        hasContent = hasContent,
        delayed = delayed,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeSpin",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[part] == true,
        onHoverChange = { hovered[part] = it },
        enabled = hasCustomization,
    )
}

private fun nativeSpinStrokeWidthDp(
    size: Dp,
    strokeWidth: Float?,
    radius: Float,
): Float {
    val safeRadius = radius.coerceAtLeast(1f)
    val relativeStrokeWidth = strokeWidth ?: nativeSpinDefaultRelativeStrokeWidth(size)
    return (size.value * relativeStrokeWidth / (safeRadius * 2f)).coerceAtLeast(0.6f)
}

private fun nativeSpinDefaultRelativeStrokeWidth(size: Dp): Float {
    return when {
        size <= 28.dp -> 20f
        size >= 40.dp -> 16f
        else -> 18f
    }
}
