@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.theme.NativeBackTopTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.min

private val NativeBackTopDefaultRight = 40.dp
private val NativeBackTopDefaultBottom = 40.dp
private val NativeBackTopDefaultVisibilityHeight = 180.dp
private const val NativeBackTopTransitionMillis = 200
private const val NativeBackTopHoverTransitionMillis = 300
private const val NativeBackTopScrollMillis = 420
private val NativeBackTopShadowOffsetY = 2.dp
private val NativeBackTopEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeBackTopEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeBackTopEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val LocalNativeBackTopIconColor = staticCompositionLocalOf<Color?> { null }

/**
 * Compose 侧 BackTop 的定位方式。Fixed 会在最近的有界父容器内按 right / bottom 放置。
 *
 * @author ltty
 */
enum class NativeBackTopPosition {
    Relative,
    Fixed,
}

@Stable
private data class NativeBackTopPlacement(
    val right: Dp,
    val bottom: Dp,
    val visualInset: Dp,
)

/**
 * 回到顶部按钮，监听普通 [ScrollState]。
 *
 * Compose 没有浏览器 DOM 祖先查找和 selector，推荐显式传入真实滚动容器的 state。
 */
@Composable
fun NativeBackTop(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    right: Dp = NativeBackTopDefaultRight,
    bottom: Dp = NativeBackTopDefaultBottom,
    visibilityHeight: Dp = NativeBackTopDefaultVisibilityHeight,
    show: Boolean? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    position: NativeBackTopPosition = NativeBackTopPosition.Fixed,
    accessibilityLabel: String = NativeThemeDefaults.locale.backTopLabelText,
    style: NativeBackTopStyle = NativeBackTopStyle(),
    interactions: NativeBackTopInteractions = NativeBackTopInteractions(),
    content: @Composable BoxScope.() -> Unit = { NativeBackTopDefaultIcon() },
) {
    val density = LocalDensity.current
    val thresholdPx = remember(visibilityHeight, density) {
        with(density) { visibilityHeight.roundToPx().coerceAtLeast(0) }
    }
    val autoShow by remember(scrollState, thresholdPx) {
        derivedStateOf { scrollState.value >= thresholdPx }
    }
    val scope = rememberCoroutineScope()

    NativeBackTopAutoShowEffect(autoShow = autoShow, onUpdateShow = onUpdateShow)
    NativeBackTopCore(
        modifier = modifier,
        right = right,
        bottom = bottom,
        visible = show ?: autoShow,
        onClick = {
            onClick?.invoke()
            scope.launch { scrollState.animateScrollTo(0, NativeBackTopScrollSpec) }
        },
        position = position,
        accessibilityLabel = accessibilityLabel,
        style = style,
        interactions = interactions,
        content = content,
    )
}

/**
 * 回到顶部按钮，监听 [LazyListState]。
 *
 * Lazy 列表没有稳定的全量像素滚动值；首项之后默认视为已经超过可视高度。
 */
@Composable
fun NativeBackTop(
    lazyListState: LazyListState,
    modifier: Modifier = Modifier,
    right: Dp = NativeBackTopDefaultRight,
    bottom: Dp = NativeBackTopDefaultBottom,
    visibilityHeight: Dp = NativeBackTopDefaultVisibilityHeight,
    show: Boolean? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    position: NativeBackTopPosition = NativeBackTopPosition.Fixed,
    accessibilityLabel: String = NativeThemeDefaults.locale.backTopLabelText,
    style: NativeBackTopStyle = NativeBackTopStyle(),
    interactions: NativeBackTopInteractions = NativeBackTopInteractions(),
    content: @Composable BoxScope.() -> Unit = { NativeBackTopDefaultIcon() },
) {
    val density = LocalDensity.current
    val thresholdPx = remember(visibilityHeight, density) {
        with(density) { visibilityHeight.roundToPx().coerceAtLeast(0) }
    }
    val autoShow by remember(lazyListState, thresholdPx) {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0 ||
                lazyListState.firstVisibleItemScrollOffset >= thresholdPx
        }
    }
    val scope = rememberCoroutineScope()

    NativeBackTopAutoShowEffect(autoShow = autoShow, onUpdateShow = onUpdateShow)
    NativeBackTopCore(
        modifier = modifier,
        right = right,
        bottom = bottom,
        visible = show ?: autoShow,
        onClick = {
            onClick?.invoke()
            scope.launch { lazyListState.animateScrollToItem(0, 0) }
        },
        position = position,
        accessibilityLabel = accessibilityLabel,
        style = style,
        interactions = interactions,
        content = content,
    )
}

@Composable
private fun NativeBackTopAutoShowEffect(
    autoShow: Boolean,
    onUpdateShow: ((Boolean) -> Unit)?,
) {
    var initialized by remember { mutableStateOf(false) }
    var lastAutoShow by remember { mutableStateOf(autoShow) }
    LaunchedEffect(autoShow) {
        if (!initialized) {
            initialized = true
            lastAutoShow = autoShow
            return@LaunchedEffect
        }
        if (lastAutoShow != autoShow) {
            lastAutoShow = autoShow
            onUpdateShow?.invoke(autoShow)
        }
    }
}

@Composable
private fun NativeBackTopCore(
    modifier: Modifier,
    right: Dp,
    bottom: Dp,
    visible: Boolean,
    onClick: () -> Unit,
    position: NativeBackTopPosition,
    accessibilityLabel: String,
    style: NativeBackTopStyle,
    interactions: NativeBackTopInteractions,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.backTop
    NativeBackTopPositionBox(
        modifier = modifier,
        position = position,
        placement = NativeBackTopPlacement(
            right = right,
            bottom = bottom,
            visualInset = tokens.shadowInset(),
        ),
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(
                animationSpec = tween(durationMillis = NativeBackTopTransitionMillis, easing = NativeBackTopEaseOut),
            ) + scaleIn(
                initialScale = 0.9f,
                animationSpec = tween(durationMillis = NativeBackTopTransitionMillis, easing = NativeBackTopEaseOut),
            ),
            exit = fadeOut(
                animationSpec = tween(durationMillis = NativeBackTopTransitionMillis, easing = NativeBackTopEaseIn),
            ) + scaleOut(
                targetScale = 0.9f,
                animationSpec = tween(durationMillis = NativeBackTopTransitionMillis, easing = NativeBackTopEaseIn),
            ),
        ) {
            NativeBackTopButton(
                tokens = tokens,
                onClick = onClick,
                accessibilityLabel = accessibilityLabel,
                position = position,
                style = style,
                interactions = interactions,
                content = content,
            )
        }
    }
}

@Composable
private fun NativeBackTopButton(
    tokens: NativeBackTopTokens,
    onClick: () -> Unit,
    accessibilityLabel: String,
    position: NativeBackTopPosition,
    style: NativeBackTopStyle,
    interactions: NativeBackTopInteractions,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val targetIconColor = when {
        pressed -> tokens.iconColorPressed
        hovered -> tokens.iconColorHover
        else -> tokens.iconColor
    }
    val targetShadowElevation = if (pressed || hovered) tokens.shadowBlurHover else tokens.shadowBlur
    val targetShadowColor = when {
        pressed -> tokens.shadowColorPressed
        hovered -> tokens.shadowColorHover
        else -> tokens.shadowColor
    }
    val animatedIconColor by animateColorAsState(
        targetValue = targetIconColor,
        animationSpec = NativeBackTopHoverColorSpec,
        label = "native-back-top-icon-color",
    )
    val animatedShadowColor by animateColorAsState(
        targetValue = targetShadowColor,
        animationSpec = NativeBackTopHoverColorSpec,
        label = "native-back-top-shadow-color",
    )
    val animatedShadowElevation by animateDpAsState(
        targetValue = targetShadowElevation,
        animationSpec = NativeBackTopHoverDpSpec,
        label = "native-back-top-shadow-elevation",
    )
    val shadowInset = tokens.shadowInset()
    val shapeRadius = tokens.borderRadius
    val shape = RoundedCornerShape(shapeRadius)
    val dispatcher = remember { NativePartInteractionDispatcher(NativeBackTopPart.Root) }
    val partHovered = remember { mutableStateMapOf<NativeBackTopPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeBackTopStyle() || interactions != NativeBackTopInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativeBackTopPartState(
        part = NativeBackTopPart.Root,
        position = position,
        visible = true,
        hovered = partHovered[NativeBackTopPart.Root] == true,
        pressed = dispatcher.pressedPart == NativeBackTopPart.Root,
    )

    NativeComponentInspection(
        component = "NativeBackTop",
        modifier = style.root?.resolve(rootState) ?: Modifier,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "position" to nativeInspectionChoice(position),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .nativeBackTopCompactShadow(
                blurRadius = animatedShadowElevation,
                color = animatedShadowColor,
                cornerRadius = shapeRadius,
                shadowInset = shadowInset,
            )
            .padding(shadowInset)
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = NativeBackTopPart.Root,
                            dispatcher = dispatcher,
                            hovered = partHovered[NativeBackTopPart.Root] == true,
                            onHoverChange = { partHovered[NativeBackTopPart.Root] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = nativeBackTopPartModifier(
                part = NativeBackTopPart.Button,
                style = style,
                dispatcher = dispatcher,
                hovered = partHovered,
                position = position,
                enabled = hasCustomization,
            )
                .widthIn(min = tokens.width)
                .defaultMinSize(minWidth = tokens.width, minHeight = tokens.height)
                .background(tokens.color, shape)
                .hoverable(interactionSource)
                .pointerHoverIcon(nativeClickablePointerIcon(true))
                .semantics { contentDescription = accessibilityLabel }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { dispatcher.performClick(NativeBackTopPart.Button, onClick) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides tokens.textColor,
                LocalNativeBackTopIconColor provides animatedIconColor,
            ) {
                ProvideTextStyle(
                    LocalTextStyle.current.merge(
                        TextStyle(
                            color = tokens.textColor,
                            fontSize = tokens.fontSize,
                            textAlign = TextAlign.Center,
                        ),
                    ),
                ) {
                    Box(modifier = nativeBackTopPartModifier(
                        part = NativeBackTopPart.Content,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = partHovered,
                        position = position,
                        enabled = hasCustomization,
                    )) {
                        content()
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun nativeBackTopPartModifier(
    part: NativeBackTopPart,
    style: NativeBackTopStyle,
    dispatcher: NativePartInteractionDispatcher<NativeBackTopPart>,
    hovered: MutableMap<NativeBackTopPart, Boolean>,
    position: NativeBackTopPosition,
    enabled: Boolean,
): Modifier {
    val state = nativeBackTopPartState(
        part = part,
        position = position,
        visible = true,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeBackTop",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[part] == true,
        onHoverChange = { hovered[part] = it },
        enabled = enabled,
    )
}

private fun NativeBackTopTokens.shadowInset(): Dp {
    // Skia blur can extend outside the button bounds; reserve room so animation never clips into a square edge.
    return shadowBlurHover + NativeBackTopShadowOffsetY
}

private val NativeBackTopHoverColorSpec = tween<Color>(
    durationMillis = NativeBackTopHoverTransitionMillis,
    easing = NativeBackTopEaseInOut,
)

private val NativeBackTopHoverDpSpec = tween<Dp>(
    durationMillis = NativeBackTopHoverTransitionMillis,
    easing = NativeBackTopEaseInOut,
)

private val NativeBackTopScrollSpec: AnimationSpec<Float> = tween(
    durationMillis = NativeBackTopScrollMillis,
    easing = NativeBackTopEaseInOut,
)

@Composable
private fun NativeBackTopPositionBox(
    modifier: Modifier,
    position: NativeBackTopPosition,
    placement: NativeBackTopPlacement,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeable = measurables.firstOrNull()?.measure(looseConstraints)
        if (placeable == null) {
            return@Layout layout(0, 0) {}
        }
        if (position == NativeBackTopPosition.Relative || !constraints.hasBoundedWidth || !constraints.hasBoundedHeight) {
            return@Layout layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        }
        val insetPx = placement.visualInset.roundToPx()
        val containerSize = IntSize(constraints.maxWidth, constraints.maxHeight)
        val x = containerSize.width - placeable.width - placement.right.roundToPx() + insetPx
        val y = containerSize.height - placeable.height - placement.bottom.roundToPx() + insetPx
        layout(containerSize.width, containerSize.height) {
            placeable.place(
                IntOffset(
                    x = x.coerceAtLeast(0),
                    y = y.coerceAtLeast(0),
                ),
            )
        }
    }
}

@Composable
private fun NativeBackTopDefaultIcon() {
    val tokens = NativeThemeDefaults.semantic.backTop
    val color = LocalNativeBackTopIconColor.current ?: LocalContentColor.current
    Canvas(modifier = Modifier.size(tokens.iconSize)) {
        val scale = min(size.width / 24f, size.height / 24f)
        val offset = Offset(
            x = (size.width - 24f * scale) / 2f,
            y = (size.height - 24f * scale) / 2f,
        )
        fun p(x: Float, y: Float): Offset = Offset(offset.x + x * scale, offset.y + y * scale)
        val strokeWidth = 2.1f * scale
        drawLine(
            color = color,
            start = p(12f, 17f),
            end = p(12f, 5.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = p(7f, 10.5f),
            end = p(12f, 5.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = p(17f, 10.5f),
            end = p(12f, 5.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = p(5f, 19f),
            end = p(19f, 19f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
