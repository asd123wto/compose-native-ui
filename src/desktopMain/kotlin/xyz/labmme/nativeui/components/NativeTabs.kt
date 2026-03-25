package xyz.labmme.nativeui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import xyz.labmme.nativeui.theme.NativeThemeDefaults

private val NaiveTabsEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private data class NativeTabTrack(
    val left: Float,
    val width: Float,
)

enum class NativeTabsType {
    Line, Segment
}

@Composable
fun NativeTabsContent(
    items: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    content: @Composable (index: Int, item: String) -> Unit,
) {
    if (items.isEmpty() || selectedIndex !in items.indices) return

    val motion = NativeThemeDefaults.motion

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp)),
    ) {
        AnimatedContent(
            targetState = selectedIndex,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                val enter = slideInHorizontally(
                    animationSpec = tween(motion.durationMid + 60, easing = NaiveTabsEasing),
                    initialOffsetX = { it * direction },
                )
                val exit = slideOutHorizontally(
                    animationSpec = tween(motion.durationMid + 60, easing = NaiveTabsEasing),
                    targetOffsetX = { -it * direction },
                )
                enter togetherWith exit
            },
            label = "nativeTabsContentSlide",
            modifier = Modifier.fillMaxWidth(),
            contentKey = { it },
        ) { index ->
            Box(modifier = Modifier.fillMaxWidth()) {
                content(index, items[index])
            }
        }
    }
}

@Composable
fun NativeTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    type: NativeTabsType = NativeTabsType.Line,
    disabledIndices: Set<Int> = emptySet(),
    fullWidth: Boolean = false,
) {
    when (type) {
        NativeTabsType.Line -> LineTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            disabledIndices = disabledIndices,
            fullWidth = fullWidth,
        )
        NativeTabsType.Segment -> SegmentTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            disabledIndices = disabledIndices,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LineTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier,
    disabledIndices: Set<Int>,
    fullWidth: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val density = LocalDensity.current
    val tracks = remember { mutableStateMapOf<Int, NativeTabTrack>() }
    var hoverIndex by remember { mutableStateOf<Int?>(null) }

    fun trackOf(index: Int): NativeTabTrack = tracks[index] ?: NativeTabTrack(0f, 0f)

    val selectedTrack = trackOf(selectedIndex)
    val hoveredTrack = hoverIndex?.let(::trackOf) ?: selectedTrack

    val selectedLeft by animateFloatAsState(
        targetValue = selectedTrack.left,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "lineTabSelectedLeft",
    )
    val selectedWidth by animateFloatAsState(
        targetValue = selectedTrack.width,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "lineTabSelectedWidth",
    )
    val hoverLeft by animateFloatAsState(
        targetValue = hoveredTrack.left,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "lineTabHoverLeft",
    )
    val hoverWidth by animateFloatAsState(
        targetValue = hoveredTrack.width,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "lineTabHoverWidth",
    )
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hoverIndex != null && hoverIndex != selectedIndex && hoveredTrack.width > 0f) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "lineTabHoverAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .onPointerEvent(PointerEventType.Exit) { hoverIndex = null }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border)
        )

        if (hoverWidth > 0f && hoverAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = with(density) { hoverLeft.toDp() }, y = (-1).dp)
                    .width(with(density) { hoverWidth.toDp() })
                    .height(3.dp)
                    .background(
                        tabsTokens.lineHoverIndicator.copy(alpha = hoverAlpha),
                        RoundedCornerShape(999.dp),
                    )
            )
        }

        if (selectedWidth > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = with(density) { selectedLeft.toDp() }, y = (-1).dp)
                    .width(with(density) { selectedWidth.toDp() })
                    .height(3.dp)
                    .background(tabsTokens.lineSelectedIndicator, RoundedCornerShape(999.dp))
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (fullWidth) Arrangement.spacedBy(0.dp) else Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, label ->
                val disabled = index in disabledIndices
                val active = selectedIndex == index
                val hovered = !disabled && hoverIndex == index
                val foreground by animateColorAsState(
                    targetValue = when {
                        disabled -> palette.textDisabled
                        active -> palette.primary
                        hovered -> palette.text
                        else -> palette.textMuted
                    },
                    animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                    label = "lineTabText${'$'}index",
                )

                Box(
                    modifier = Modifier
                        .then(if (fullWidth) Modifier.weight(1f) else Modifier)
                        .onGloballyPositioned { coordinates ->
                            tracks[index] = NativeTabTrack(
                                left = coordinates.positionInParent().x,
                                width = coordinates.size.width.toFloat(),
                            )
                        }
                        .onPointerEvent(PointerEventType.Enter) {
                            if (!disabled) hoverIndex = index
                        }
                        .clickable(
                            enabled = !disabled,
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                        ) { onSelectedChange(index) }
                        .then(if (!disabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
                        .padding(top = 4.dp, bottom = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = foreground,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SegmentTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier,
    disabledIndices: Set<Int>,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val density = LocalDensity.current
    var trackWidth by remember { mutableStateOf(0f) }
    val gapPx = with(density) { 4.dp.toPx() }
    val safeInsetPx = with(density) { 1.dp.toPx() }

    val itemWidth = remember(trackWidth, items.size) {
        if (items.isEmpty()) 0f
        else ((trackWidth - gapPx * (items.size - 1)) / items.size).coerceAtLeast(0f)
    }

    val pillLeft by animateFloatAsState(
        targetValue = if (items.isEmpty()) 0f else selectedIndex * (itemWidth + gapPx) + safeInsetPx,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "segmentTabPillLeft",
    )
    val pillWidth by animateFloatAsState(
        targetValue = (itemWidth - safeInsetPx * 2f).coerceAtLeast(0f),
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "segmentTabPillWidth",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(tabsTokens.segmentTrackBackground, RoundedCornerShape(4.dp))
            .border(1.dp, tabsTokens.segmentTrackBorder, RoundedCornerShape(4.dp))
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { trackWidth = it.width.toFloat() }
        ) {
            if (pillWidth > 0f) {
                Box(
                    modifier = Modifier
                        .offset(x = with(density) { pillLeft.toDp() })
                        .width(with(density) { pillWidth.toDp() })
                        .height(34.dp)
                        .shadow(6.dp, RoundedCornerShape(3.dp), ambientColor = palette.shadow, spotColor = palette.shadow)
                        .background(tabsTokens.segmentPillBackground, RoundedCornerShape(3.dp))
                        .border(1.dp, tabsTokens.segmentPillBorder, RoundedCornerShape(3.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, label ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val hoveredRaw by interactionSource.collectIsHoveredAsState()
                    val disabled = index in disabledIndices
                    val hovered = hoveredRaw && !disabled
                    val active = selectedIndex == index
                    val textColor by animateColorAsState(
                        targetValue = when {
                            disabled -> palette.textDisabled
                            active -> tabsTokens.segmentActiveText
                            hovered -> palette.text
                            else -> palette.textMuted
                        },
                        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                        label = "segmentTabText${'$'}index",
                    )
                    val itemBackground by animateColorAsState(
                        targetValue = when {
                            disabled -> Color.Transparent
                            active -> Color.Transparent
                            hovered -> tabsTokens.segmentHoverBackground
                            else -> Color.Transparent
                        },
                        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                        label = "segmentTabItemBackground${'$'}index",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(itemBackground)
                            .clickable(
                                enabled = !disabled,
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectedChange(index) },
                            )
                            .then(if (!disabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = textColor,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}
