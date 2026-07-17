package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeStepsStatusTokens
import xyz.labmem.compose.nativeui.theme.NativeStepsTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeStepsEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private const val NativeStepsIconSwitchDurationMillis = 300
private val NativeStepsAutoVerticalMaxWidth = 520.dp

/**
 * @author ltty
 */
enum class NativeStepStatus {
    Process,
    Finish,
    Error,
    Wait,
}

/**
 * @author ltty
 */
enum class NativeStepsContentPlacement {
    Right,
    Bottom,
}

/**
 * @author ltty
 */
data class NativeStepSpec(
    val title: String? = null,
    val description: String? = null,
    val status: NativeStepStatus? = null,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val titleContent: (@Composable () -> Unit)? = null,
    val content: (@Composable ColumnScope.() -> Unit)? = null,
)

/**
 * @author ltty
 */
class NativeStepsScope internal constructor() {
    internal val steps = mutableListOf<NativeStepSpec>()

    fun step(
        title: String? = null,
        description: String? = null,
        status: NativeStepStatus? = null,
        disabled: Boolean = false,
        icon: (@Composable () -> Unit)? = null,
        titleContent: (@Composable () -> Unit)? = null,
        content: (@Composable ColumnScope.() -> Unit)? = null,
    ) {
        steps += NativeStepSpec(
            title = title,
            description = description,
            status = status,
            disabled = disabled,
            icon = icon,
            titleContent = titleContent,
            content = content,
        )
    }
}

@Composable
fun NativeSteps(
    modifier: Modifier = Modifier,
    current: Int? = null,
    status: NativeStepStatus = NativeStepStatus.Process,
    size: NativeSize = NativeSize.Medium,
    vertical: Boolean = false,
    responsive: NativeResponsiveMode = NativeResponsiveMode.Auto,
    contentPlacement: NativeStepsContentPlacement = NativeStepsContentPlacement.Right,
    onUpdateCurrent: ((Int) -> Unit)? = null,
    finishIcon: (@Composable () -> Unit)? = null,
    errorIcon: (@Composable () -> Unit)? = null,
    style: NativeStepsStyle = NativeStepsStyle(),
    interactions: NativeStepsInteractions = NativeStepsInteractions(),
    steps: List<NativeStepSpec>,
) {
    val tokens = NativeThemeDefaults.semantic.steps
    val spec = nativeStepsSizeSpec(size, tokens)

    val rootScope = remember { NativeStepsPartScope(NativeStepsPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeStepsPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeStepsStyle() || interactions != NativeStepsInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { scope ->
            scope.part == NativeStepsPart.Root || scope.index?.let { steps.getOrNull(it - 1)?.disabled != true } != false
        }
    }
    val rootState = nativeStepsPartState(
        scope = rootScope,
        status = status,
        vertical = vertical,
        disabled = false,
        selected = current != null,
    )
    NativeComponentInspection(
        component = "NativeSteps",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "status" to nativeInspectionChoice(status),
            "current" to current?.let(::nativeInspectionNumber),
        ),
    ) { inspectedModifier ->
    BoxWithConstraints(
        modifier = inspectedModifier
            .fillMaxWidth()
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = rootScope,
                            dispatcher = dispatcher,
                            hovered = hoveredParts[rootScope] == true,
                            onHoverChange = { hoveredParts[rootScope] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClickUnless(emptySet())
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        val resolvedVertical = nativeStepsResolveVertical(
            explicitVertical = vertical,
            responsive = responsive,
            width = maxWidth,
        )
        val resolvedContentPlacement = if (resolvedVertical) NativeStepsContentPlacement.Right else contentPlacement

        if (resolvedVertical) {
            Column(modifier = Modifier.fillMaxWidth()) {
                steps.forEachIndexed { index, step ->
                    NativeStepItem(
                        step = step,
                        index = index + 1,
                        isLast = index == steps.lastIndex,
                        current = current,
                        stepsStatus = status,
                        spec = spec,
                        tokens = tokens,
                        vertical = true,
                        contentPlacement = resolvedContentPlacement,
                        onUpdateCurrent = onUpdateCurrent,
                        finishIcon = finishIcon,
                        errorIcon = errorIcon,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                steps.forEachIndexed { index, step ->
                    NativeStepItem(
                        step = step,
                        index = index + 1,
                        isLast = index == steps.lastIndex,
                        current = current,
                        stepsStatus = status,
                        spec = spec,
                        tokens = tokens,
                        vertical = false,
                        contentPlacement = resolvedContentPlacement,
                        onUpdateCurrent = onUpdateCurrent,
                        finishIcon = finishIcon,
                        errorIcon = errorIcon,
                        modifier = Modifier.weight(1f),
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                    )
                }
            }
        }
    }
    }
}

@Composable
fun NativeSteps(
    modifier: Modifier = Modifier,
    current: Int? = null,
    status: NativeStepStatus = NativeStepStatus.Process,
    size: NativeSize = NativeSize.Medium,
    vertical: Boolean = false,
    responsive: NativeResponsiveMode = NativeResponsiveMode.Auto,
    contentPlacement: NativeStepsContentPlacement = NativeStepsContentPlacement.Right,
    onUpdateCurrent: ((Int) -> Unit)? = null,
    finishIcon: (@Composable () -> Unit)? = null,
    errorIcon: (@Composable () -> Unit)? = null,
    style: NativeStepsStyle = NativeStepsStyle(),
    interactions: NativeStepsInteractions = NativeStepsInteractions(),
    content: NativeStepsScope.() -> Unit,
) {
    val scope = NativeStepsScope().apply(content)
    NativeSteps(
        modifier = modifier,
        current = current,
        status = status,
        size = size,
        vertical = vertical,
        responsive = responsive,
        contentPlacement = contentPlacement,
        onUpdateCurrent = onUpdateCurrent,
        finishIcon = finishIcon,
        errorIcon = errorIcon,
        style = style,
        interactions = interactions,
        steps = scope.steps,
    )
}

internal fun nativeStepsResolveVertical(
    explicitVertical: Boolean,
    responsive: NativeResponsiveMode,
    width: Dp,
): Boolean {
    return explicitVertical || (responsive == NativeResponsiveMode.Auto && width < NativeStepsAutoVerticalMaxWidth)
}

@Composable
private fun NativeStepItem(
    step: NativeStepSpec,
    index: Int,
    isLast: Boolean,
    current: Int?,
    stepsStatus: NativeStepStatus,
    spec: NativeStepsSizeSpec,
    tokens: NativeStepsTokens,
    vertical: Boolean,
    contentPlacement: NativeStepsContentPlacement,
    onUpdateCurrent: ((Int) -> Unit)?,
    finishIcon: (@Composable () -> Unit)?,
    errorIcon: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    style: NativeStepsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeStepsPartScope>,
    hoveredParts: MutableMap<NativeStepsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val status = nativeStepsResolveStatus(
        stepStatus = step.status,
        current = current,
        stepsStatus = stepsStatus,
        index = index,
    )
    val statusTokens = tokens.statusTokens(status)
    val motion = NativeThemeDefaults.motion
    val splitorColor by animateColorAsState(
        targetValue = statusTokens.splitorColor,
        animationSpec = tween(motion.durationMid, easing = NativeStepsEasing),
        label = "nativeStepsSplitorColor",
    )
    val clickable = onUpdateCurrent != null && !step.disabled
    val interactionSource = remember { MutableInteractionSource() }
    val pointerIcon = when {
        step.disabled -> NativePointerIcons.Disabled
        clickable -> PointerIcon.Hand
        else -> null
    }
    val itemScope = remember(index) { NativeStepsPartScope(NativeStepsPart.Item, index) }
    val baseModifier = modifier.then(nativeStepsPartModifier(
        scope = itemScope,
        style = style,
        dispatcher = dispatcher,
        hovered = hoveredParts,
        status = status,
        vertical = vertical,
        disabled = step.disabled,
        selected = index == current,
        enabled = hasCustomization,
    ))
        .then(if (vertical) Modifier.fillMaxWidth() else Modifier)
        .then(if (pointerIcon != null) Modifier.pointerHoverIcon(pointerIcon) else Modifier)
        .then(
            if (clickable) {
                Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { dispatcher.performClick(itemScope) { onUpdateCurrent(index) } },
                    )
                    .semantics { role = Role.Button }
            } else {
                Modifier
            },
        )

    when {
        vertical -> {
            Row(
                modifier = baseModifier
                    .padding(bottom = if (isLast) 0.dp else tokens.verticalItemMarginBottom)
                    .defaultMinSize(minHeight = spec.indicatorSize)
                    .drawBehind {
                        if (!isLast) {
                            val x = spec.indicatorSize.toPx() / 2f
                            val startY = spec.indicatorSize.toPx()
                            val endY = size.height + tokens.verticalSplitorOvershoot.toPx()
                            if (endY > startY) {
                                drawLine(
                                    color = splitorColor,
                                    start = Offset(x, startY),
                                    end = Offset(x, endY),
                                    strokeWidth = tokens.splitorWidth.toPx(),
                                    cap = StrokeCap.Butt,
                                )
                            }
                        }
                    },
                verticalAlignment = Alignment.Top,
            ) {
                NativeStepIndicator(
                    index = index,
                    step = step,
                    status = status,
                    statusTokens = statusTokens,
                    spec = spec,
                    tokens = tokens,
                    finishIcon = finishIcon,
                    errorIcon = errorIcon,
                    modifier = nativeStepsPartModifier(
                        scope = NativeStepsPartScope(NativeStepsPart.Indicator, index),
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        status = status,
                        vertical = vertical,
                        disabled = step.disabled,
                        selected = index == current,
                        enabled = hasCustomization,
                    ),
                )
                NativeStepContent(
                    step = step,
                    statusTokens = statusTokens,
                    spec = spec,
                    tokens = tokens,
                    vertical = true,
                    contentPlacement = contentPlacement,
                    isLast = isLast,
                    splitorColor = splitorColor,
                    modifier = Modifier.weight(1f),
                    index = index,
                    current = current,
                    status = status,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }

        contentPlacement == NativeStepsContentPlacement.Bottom -> {
            Column(modifier = baseModifier) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NativeStepIndicator(
                        index = index,
                        step = step,
                        status = status,
                        statusTokens = statusTokens,
                        spec = spec,
                        tokens = tokens,
                        finishIcon = finishIcon,
                        errorIcon = errorIcon,
                        modifier = nativeStepsPartModifier(
                            scope = NativeStepsPartScope(NativeStepsPart.Indicator, index),
                            style = style,
                            dispatcher = dispatcher,
                            hovered = hoveredParts,
                            status = status,
                            vertical = vertical,
                            disabled = step.disabled,
                            selected = index == current,
                            enabled = hasCustomization,
                        ),
                    )
                    if (!isLast) {
                        NativeStepSplitor(
                            color = splitorColor,
                            tokens = tokens,
                            modifier = Modifier.weight(1f),
                            verticalOffset = 0.dp,
                            partModifier = nativeStepsPartModifier(
                                scope = NativeStepsPartScope(NativeStepsPart.Separator, index),
                                style = style,
                                dispatcher = dispatcher,
                                hovered = hoveredParts,
                                status = status,
                                vertical = vertical,
                                disabled = step.disabled,
                                selected = index == current,
                                enabled = hasCustomization,
                            ),
                        )
                    }
                }
                NativeStepContent(
                    step = step,
                    statusTokens = statusTokens,
                    spec = spec,
                    tokens = tokens,
                    vertical = false,
                    contentPlacement = contentPlacement,
                    isLast = isLast,
                    splitorColor = splitorColor,
                    modifier = Modifier.fillMaxWidth(),
                    index = index,
                    current = current,
                    status = status,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }

        else -> {
            Row(
                modifier = baseModifier,
                verticalAlignment = Alignment.Top,
            ) {
                NativeStepIndicator(
                    index = index,
                    step = step,
                    status = status,
                    statusTokens = statusTokens,
                    spec = spec,
                    tokens = tokens,
                    finishIcon = finishIcon,
                    errorIcon = errorIcon,
                    modifier = nativeStepsPartModifier(
                        scope = NativeStepsPartScope(NativeStepsPart.Indicator, index),
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        status = status,
                        vertical = vertical,
                        disabled = step.disabled,
                        selected = index == current,
                        enabled = hasCustomization,
                    ),
                )
                NativeStepContent(
                    step = step,
                    statusTokens = statusTokens,
                    spec = spec,
                    tokens = tokens,
                    vertical = false,
                    contentPlacement = contentPlacement,
                    isLast = isLast,
                    splitorColor = splitorColor,
                    modifier = Modifier.weight(1f),
                    index = index,
                    current = current,
                    status = status,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
}

@Composable
private fun NativeStepIndicator(
    index: Int,
    step: NativeStepSpec,
    status: NativeStepStatus,
    statusTokens: NativeStepsStatusTokens,
    spec: NativeStepsSizeSpec,
    tokens: NativeStepsTokens,
    finishIcon: (@Composable () -> Unit)?,
    errorIcon: (@Composable () -> Unit)?,
    modifier: Modifier,
) {
    val motion = NativeThemeDefaults.motion
    val indicatorColor by animateColorAsState(
        targetValue = statusTokens.indicatorColor,
        animationSpec = tween(motion.durationMid, easing = NativeStepsEasing),
        label = "nativeStepsIndicatorColor",
    )
    val borderColor by animateColorAsState(
        targetValue = statusTokens.indicatorBorderColor,
        animationSpec = tween(motion.durationMid, easing = NativeStepsEasing),
        label = "nativeStepsIndicatorBorderColor",
    )
    val textColor by animateColorAsState(
        targetValue = statusTokens.indicatorTextColor,
        animationSpec = tween(motion.durationMid, easing = NativeStepsEasing),
        label = "nativeStepsIndicatorTextColor",
    )
    val contentState = nativeStepsIndicatorContentState(
        status = status,
        index = index,
        hasCustomIcon = step.icon != null,
    )

    Box(
        modifier = modifier
            .size(spec.indicatorSize)
            .background(indicatorColor, CircleShape)
            .border(tokens.indicatorBorderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides textColor) {
            // Naive 用 NIconSwitchTransition 包住指示器内容，数字切换为勾/叉时不能直接硬替换。
            NativeIconSwitchTransition(
                targetState = contentState,
                modifier = Modifier.size(spec.indicatorIconSize),
                durationMillis = NativeStepsIconSwitchDurationMillis,
                label = "nativeStepsIndicatorIconSwitch",
            ) { state ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    when (state.kind) {
                        NativeStepsIndicatorKind.Finish -> {
                            if (finishIcon != null) {
                                finishIcon()
                            } else {
                                NativeStepCheckIcon(color = textColor)
                            }
                        }

                        NativeStepsIndicatorKind.Error -> {
                            if (errorIcon != null) {
                                errorIcon()
                            } else {
                                NativeStepCloseIcon(color = textColor)
                            }
                        }

                        NativeStepsIndicatorKind.Custom -> {
                            if (step.icon != null) {
                                step.icon.invoke()
                            } else {
                                NativeStepIndexText(
                                    index = state.index,
                                    color = textColor,
                                    spec = spec,
                                )
                            }
                        }

                        NativeStepsIndicatorKind.Index -> {
                            NativeStepIndexText(
                                index = state.index,
                                color = textColor,
                                spec = spec,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeStepIndexText(
    index: Int,
    color: Color,
    spec: NativeStepsSizeSpec,
) {
    // Compose centers the line box; compact digits need optical correction to center their visible glyphs.
    Text(
        text = index.toString(),
        modifier = Modifier.offset(y = spec.indicatorIndexVerticalOffset),
        color = color,
        fontSize = spec.indicatorIndexFontSize,
        lineHeight = spec.indicatorIconSize.toSpLineHeight(),
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

@Composable
private fun NativeStepContent(
    step: NativeStepSpec,
    statusTokens: NativeStepsStatusTokens,
    spec: NativeStepsSizeSpec,
    tokens: NativeStepsTokens,
    vertical: Boolean,
    contentPlacement: NativeStepsContentPlacement,
    isLast: Boolean,
    splitorColor: Color,
    modifier: Modifier = Modifier,
    index: Int,
    current: Int?,
    status: NativeStepStatus,
    style: NativeStepsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeStepsPartScope>,
    hoveredParts: MutableMap<NativeStepsPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val headerOffset = with(density) {
        ((spec.indicatorSize.toPx() - spec.headerFontSize.toPx()) / 2f).coerceAtLeast(0f).toDp()
    }
    val descriptionTop = if (vertical) tokens.verticalDescriptionMarginTop else tokens.descriptionMarginTop
    val startPadding = if (contentPlacement == NativeStepsContentPlacement.Right) tokens.contentMarginLeft else 0.dp
    val titleColor by animateColorAsState(
        targetValue = statusTokens.headerTextColor,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeStepsEasing),
        label = "nativeStepsTitleColor",
    )
    val descriptionColor by animateColorAsState(
        targetValue = statusTokens.descriptionTextColor,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeStepsEasing),
        label = "nativeStepsDescriptionColor",
    )
    Column(
        modifier = modifier.padding(start = startPadding),
    ) {
        Row(
            modifier = nativeStepsPartModifier(
                scope = NativeStepsPartScope(NativeStepsPart.Title, index),
                style = style,
                dispatcher = dispatcher,
                hovered = hoveredParts,
                status = status,
                vertical = vertical,
                disabled = step.disabled,
                selected = index == current,
                enabled = hasCustomization,
            )
                .fillMaxWidth()
                .padding(top = headerOffset),
            verticalAlignment = Alignment.Top,
        ) {
            CompositionLocalProvider(LocalContentColor provides titleColor) {
                ProvideTextStyle(
                    LocalTextStyle.current.merge(
                        TextStyle(
                            color = titleColor,
                            fontSize = spec.headerFontSize,
                            lineHeight = spec.headerFontSize,
                            fontWeight = FontWeight(tokens.stepHeaderFontWeight),
                        ),
                    ),
                ) {
                    if (step.titleContent != null) {
                        step.titleContent.invoke()
                    } else {
                        Text(
                            text = step.title.orEmpty(),
                            color = titleColor,
                            fontSize = spec.headerFontSize,
                            lineHeight = spec.headerFontSize,
                            fontWeight = FontWeight(tokens.stepHeaderFontWeight),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (!vertical && contentPlacement == NativeStepsContentPlacement.Right && !isLast) {
                NativeStepSplitor(
                    color = splitorColor,
                    tokens = tokens,
                    modifier = Modifier.weight(1f),
                    verticalOffset = spec.headerFontSize.toDpOrZero() / 2f,
                    partModifier = nativeStepsPartModifier(
                        scope = NativeStepsPartScope(NativeStepsPart.Separator, index),
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        status = status,
                        vertical = vertical,
                        disabled = step.disabled,
                        selected = index == current,
                        enabled = hasCustomization,
                    ),
                )
            }
        }

        if (step.content != null || !step.description.isNullOrBlank()) {
            Column(
                modifier = nativeStepsPartModifier(
                    scope = NativeStepsPartScope(NativeStepsPart.Description, index),
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    status = status,
                    vertical = vertical,
                    disabled = step.disabled,
                    selected = index == current,
                    enabled = hasCustomization,
                )
                    .fillMaxWidth()
                    .padding(top = descriptionTop),
            ) {
                CompositionLocalProvider(LocalContentColor provides descriptionColor) {
                    ProvideTextStyle(
                        LocalTextStyle.current.merge(
                            TextStyle(
                                color = descriptionColor,
                                fontSize = tokens.descriptionFontSize,
                                lineHeight = tokens.descriptionLineHeight,
                            ),
                        ),
                    ) {
                        if (step.content != null) {
                            step.content.invoke(this)
                        } else {
                            Text(
                                text = step.description.orEmpty(),
                                color = descriptionColor,
                                fontSize = tokens.descriptionFontSize,
                                lineHeight = tokens.descriptionLineHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeStepSplitor(
    color: Color,
    tokens: NativeStepsTokens,
    modifier: Modifier = Modifier,
    verticalOffset: Dp,
    partModifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.then(partModifier)
            .padding(start = tokens.splitorMarginHorizontal, end = tokens.splitorMarginHorizontal, top = verticalOffset)
            .height(tokens.splitorWidth)
            .background(color),
    )
}

@Composable
private fun nativeStepsPartModifier(
    scope: NativeStepsPartScope,
    style: NativeStepsStyle,
    dispatcher: NativePartInteractionDispatcher<NativeStepsPartScope>,
    hovered: MutableMap<NativeStepsPartScope, Boolean>,
    status: NativeStepStatus,
    vertical: Boolean,
    disabled: Boolean,
    selected: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeStepsPartState(
        scope = scope,
        status = status,
        vertical = vertical,
        disabled = disabled,
        selected = selected,
        hovered = hovered[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeSteps",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[scope] == true,
        onHoverChange = { hovered[scope] = it },
        enabled = enabled,
        stableKey = scope.index,
        properties = nativeInspectionProperties(
            "index" to scope.index?.let(::nativeInspectionNumber),
            "status" to nativeInspectionChoice(status),
            "vertical" to nativeInspectionBoolean(vertical),
        ),
    )
}

@Composable
private fun NativeStepCheckIcon(color: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = (size.minDimension * 0.14f).coerceAtLeast(1.5f)
        drawLine(
            color = color,
            start = Offset(size.width * 0.18f, size.height * 0.52f),
            end = Offset(size.width * 0.42f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.42f, size.height * 0.76f),
            end = Offset(size.width * 0.84f, size.height * 0.24f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun NativeStepCloseIcon(color: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = (size.minDimension * 0.14f).coerceAtLeast(1.5f)
        drawLine(
            color = color,
            start = Offset(size.width * 0.24f, size.height * 0.24f),
            end = Offset(size.width * 0.76f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.76f, size.height * 0.24f),
            end = Offset(size.width * 0.24f, size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private data class NativeStepsSizeSpec(
    val headerFontSize: TextUnit,
    val indicatorIndexFontSize: TextUnit,
    val indicatorIndexVerticalOffset: Dp,
    val indicatorSize: Dp,
    val indicatorIconSize: Dp,
)

private enum class NativeStepsIndicatorKind {
    Index,
    Custom,
    Finish,
    Error,
}

private data class NativeStepsIndicatorContentState(
    val kind: NativeStepsIndicatorKind,
    val index: Int,
)

private fun nativeStepsIndicatorContentState(
    status: NativeStepStatus,
    index: Int,
    hasCustomIcon: Boolean,
): NativeStepsIndicatorContentState {
    val kind = when (status) {
        NativeStepStatus.Finish -> NativeStepsIndicatorKind.Finish
        NativeStepStatus.Error -> NativeStepsIndicatorKind.Error
        NativeStepStatus.Process,
        NativeStepStatus.Wait -> if (hasCustomIcon) NativeStepsIndicatorKind.Custom else NativeStepsIndicatorKind.Index
    }
    return NativeStepsIndicatorContentState(kind = kind, index = index)
}

private fun nativeStepsSizeSpec(size: NativeSize, tokens: NativeStepsTokens): NativeStepsSizeSpec {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> NativeStepsSizeSpec(
            headerFontSize = tokens.stepHeaderFontSizeSmall,
            indicatorIndexFontSize = tokens.indicatorIndexFontSizeSmall,
            indicatorIndexVerticalOffset = (-2).dp,
            indicatorSize = tokens.indicatorSizeSmall,
            indicatorIconSize = tokens.indicatorIconSizeSmall,
        )

        NativeSize.Medium,
        NativeSize.Large -> NativeStepsSizeSpec(
            headerFontSize = tokens.stepHeaderFontSizeMedium,
            indicatorIndexFontSize = tokens.indicatorIndexFontSizeMedium,
            indicatorIndexVerticalOffset = 0.dp,
            indicatorSize = tokens.indicatorSizeMedium,
            indicatorIconSize = tokens.indicatorIconSizeMedium,
        )
    }
}

private fun NativeStepsTokens.statusTokens(status: NativeStepStatus): NativeStepsStatusTokens {
    return when (status) {
        NativeStepStatus.Process -> process
        NativeStepStatus.Finish -> finish
        NativeStepStatus.Error -> error
        NativeStepStatus.Wait -> wait
    }
}

internal fun nativeStepsResolveStatus(
    stepStatus: NativeStepStatus?,
    current: Int?,
    stepsStatus: NativeStepStatus,
    index: Int,
): NativeStepStatus {
    if (stepStatus != null) return stepStatus
    val currentIndex = current ?: return NativeStepStatus.Process
    return when {
        index < currentIndex -> NativeStepStatus.Finish
        index == currentIndex -> stepsStatus
        else -> NativeStepStatus.Wait
    }
}

@Composable
private fun TextUnit.toDpOrZero(): Dp {
    if (!isSpecified) return 0.dp
    return with(androidx.compose.ui.platform.LocalDensity.current) { this@toDpOrZero.toDp() }
}

@Composable
private fun Dp.toSpLineHeight(): TextUnit {
    return with(androidx.compose.ui.platform.LocalDensity.current) { this@toSpLineHeight.toSp() }
}
