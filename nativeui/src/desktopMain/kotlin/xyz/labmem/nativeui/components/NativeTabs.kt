package xyz.labmem.nativeui.components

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NaiveTabsEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private data class NativeTabTrack(
    val left: Float,
    val width: Float,
)

private data class NativeTabsMetrics(
    val itemHeight: Dp,
    val fontSize: TextUnit,
    val horizontalPadding: Dp,
    val radius: Dp,
)

@Composable
fun NativeTabsContent(
    panes: List<NativeTabPane>,
    value: String,
    modifier: Modifier = Modifier,
    panePadding: Dp = 0.dp,
    content: @Composable (pane: NativeTabPane) -> Unit,
) {
    val selectedIndex = panes.indexOfFirst { it.name == value }
    if (panes.isEmpty() || selectedIndex !in panes.indices) return
    NativeTabsContent(
        items = panes.map { it.tab },
        selectedIndex = selectedIndex,
        modifier = modifier,
        displayDirective = panes[selectedIndex].displayDirective,
        panePadding = panePadding,
        directiveForIndex = { panes[it].displayDirective },
    ) { index, _ ->
        content(panes[index])
    }
}

@Composable
fun NativeTabsContent(
    items: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    displayDirective: NativeTabsDisplayDirective = NativeTabsDisplayDirective.If,
    panePadding: Dp = 0.dp,
    directiveForIndex: ((Int) -> NativeTabsDisplayDirective)? = null,
    content: @Composable (index: Int, item: String) -> Unit,
) {
    if (items.isEmpty() || selectedIndex !in items.indices) return

    val motion = NativeThemeDefaults.motion
    val viewed = remember(items) { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(selectedIndex, items) {
        if (selectedIndex in items.indices) viewed[selectedIndex] = true
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp)),
    ) {
        val mixedDirectiveMode = directiveForIndex != null
        if (mixedDirectiveMode) {
            Box(modifier = Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, item ->
                    val directive = directiveForIndex.invoke(index)
                    val shouldCompose = when (directive) {
                        NativeTabsDisplayDirective.If -> index == selectedIndex
                        NativeTabsDisplayDirective.Show -> true
                        NativeTabsDisplayDirective.ShowLazy -> viewed[index] == true || index == selectedIndex
                    }
                    if (!shouldCompose) return@forEachIndexed
                    val active = index == selectedIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (active) Modifier else Modifier.height(0.dp).alpha(0f)),
                    ) {
                        Box(modifier = Modifier.padding(panePadding)) {
                            content(index, item)
                        }
                    }
                }
            }
            return@BoxWithConstraints
        }

        when (displayDirective) {
            NativeTabsDisplayDirective.If -> {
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
                        Box(modifier = Modifier.padding(panePadding)) {
                            content(index, items[index])
                        }
                    }
                }
            }

            NativeTabsDisplayDirective.Show,
            NativeTabsDisplayDirective.ShowLazy -> {
                Box(modifier = Modifier.fillMaxWidth()) {
                    items.forEachIndexed { index, item ->
                        val shouldCompose = when (displayDirective) {
                            NativeTabsDisplayDirective.Show -> true
                            NativeTabsDisplayDirective.ShowLazy -> viewed[index] == true || index == selectedIndex
                            NativeTabsDisplayDirective.If -> index == selectedIndex
                        }
                        if (!shouldCompose) return@forEachIndexed
                        val active = index == selectedIndex
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (active) Modifier else Modifier.height(0.dp).alpha(0f)),
                        ) {
                            Box(modifier = Modifier.padding(panePadding)) {
                                content(index, item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NativeTabs(
    panes: List<NativeTabPane>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    type: NativeTabsType? = null,
    size: NativeTabsSize? = null,
    position: NativeTabsPosition = NativeTabsPosition.Top,
    fullWidth: Boolean = false,
    trigger: NativeTabsTrigger? = null,
    beforeChange: ((currentValue: String, nextValue: String) -> Boolean)? = null,
    indicatorVersion: Int = 0,
    addable: Boolean = false,
    onAdd: (() -> Unit)? = null,
    closable: Boolean = false,
    onClose: ((String) -> Unit)? = null,
    autoScrollToSelected: Boolean = false,
    autoScrollToEndOnAdd: Boolean = false,
) {
    val tabsDefaults = NativeThemeDefaults.componentDefaults.tabs
    val resolvedType = type ?: tabsDefaults?.type ?: NativeTabsType.Line
    val resolvedSize = size ?: tabsDefaults?.size ?: NativeTabsSize.Medium
    val resolvedTrigger = trigger ?: tabsDefaults?.trigger ?: NativeTabsTrigger.Click
    val items = panes.map { it.tab }
    val selectedIndex = panes.indexOfFirst { it.name == value }.coerceAtLeast(0)
    val disabledIndices = panes.mapIndexedNotNull { index, pane -> index.takeIf { pane.disabled } }.toSet()
    NativeTabs(
        items = items,
        selectedIndex = selectedIndex,
        onSelectedChange = { nextIndex -> onValueChange(panes[nextIndex].name) },
        modifier = modifier,
        type = resolvedType,
        size = resolvedSize,
        position = position,
        disabledIndices = disabledIndices,
        fullWidth = fullWidth,
        trigger = resolvedTrigger,
        beforeChange = if (beforeChange == null) null else { currentIndex, nextIndex ->
            beforeChange(panes[currentIndex].name, panes[nextIndex].name)
        },
        indicatorVersion = indicatorVersion,
        addable = addable,
        onAdd = onAdd,
        closable = closable,
        onClose = if (onClose == null) null else { index ->
            onClose(panes[index].name)
        },
        autoScrollToSelected = autoScrollToSelected,
        autoScrollToEndOnAdd = autoScrollToEndOnAdd,
    )
}

@Composable
fun NativeTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    type: NativeTabsType? = null,
    size: NativeTabsSize? = null,
    position: NativeTabsPosition = NativeTabsPosition.Top,
    disabledIndices: Set<Int> = emptySet(),
    fullWidth: Boolean = false,
    trigger: NativeTabsTrigger? = null,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)? = null,
    indicatorVersion: Int = 0,
    addable: Boolean = false,
    onAdd: (() -> Unit)? = null,
    closable: Boolean = false,
    onClose: ((Int) -> Unit)? = null,
    autoScrollToSelected: Boolean = false,
    autoScrollToEndOnAdd: Boolean = false,
) {
    val tabsDefaults = NativeThemeDefaults.componentDefaults.tabs
    val resolvedType = type ?: tabsDefaults?.type ?: NativeTabsType.Line
    val resolvedSize = size ?: tabsDefaults?.size ?: NativeTabsSize.Medium
    val resolvedTrigger = trigger ?: tabsDefaults?.trigger ?: NativeTabsTrigger.Click
    if (items.isEmpty()) return
    if (resolvedType == NativeTabsType.Segment) {
        HorizontalTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            type = resolvedType,
            size = resolvedSize,
            position = NativeTabsPosition.Top,
            disabledIndices = disabledIndices,
            fullWidth = fullWidth,
            trigger = resolvedTrigger,
            beforeChange = beforeChange,
            indicatorVersion = indicatorVersion,
            addable = addable,
            onAdd = onAdd,
            closable = closable,
            onClose = onClose,
            autoScrollToSelected = autoScrollToSelected,
            autoScrollToEndOnAdd = autoScrollToEndOnAdd,
        )
    } else {
        when (position) {
            NativeTabsPosition.Top,
            NativeTabsPosition.Bottom -> HorizontalTabs(
                items = items,
                selectedIndex = selectedIndex,
                onSelectedChange = onSelectedChange,
                modifier = modifier,
                type = resolvedType,
                size = resolvedSize,
                position = position,
                disabledIndices = disabledIndices,
                fullWidth = fullWidth,
                trigger = resolvedTrigger,
                beforeChange = beforeChange,
                indicatorVersion = indicatorVersion,
                addable = addable,
                onAdd = onAdd,
                closable = closable,
                onClose = onClose,
                autoScrollToSelected = autoScrollToSelected,
                autoScrollToEndOnAdd = autoScrollToEndOnAdd,
            )

            NativeTabsPosition.Left,
            NativeTabsPosition.Right -> VerticalTabs(
                items = items,
                selectedIndex = selectedIndex,
                onSelectedChange = onSelectedChange,
                modifier = modifier,
                type = resolvedType,
                size = resolvedSize,
                position = position,
                disabledIndices = disabledIndices,
                trigger = resolvedTrigger,
                beforeChange = beforeChange,
                addable = addable,
                onAdd = onAdd,
                closable = closable,
                onClose = onClose,
                autoScrollToSelected = autoScrollToSelected,
                autoScrollToEndOnAdd = autoScrollToEndOnAdd,
            )
        }
    }
}

private fun tryChangeIndex(
    currentIndex: Int,
    nextIndex: Int,
    items: List<String>,
    disabledIndices: Set<Int>,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)?,
    onSelectedChange: (Int) -> Unit,
) {
    if (nextIndex !in items.indices || nextIndex in disabledIndices || nextIndex == currentIndex) return
    if (beforeChange != null && !beforeChange(currentIndex, nextIndex)) return
    onSelectedChange(nextIndex)
}

@Composable
private fun tabsMetrics(size: NativeTabsSize): NativeTabsMetrics = when (size) {
    NativeTabsSize.Small -> NativeTabsMetrics(30.dp, 12.sp, 9.dp, 4.dp)
    NativeTabsSize.Medium -> NativeTabsMetrics(36.dp, 13.sp, 11.dp, 4.dp)
    NativeTabsSize.Large -> NativeTabsMetrics(42.dp, 14.sp, 13.dp, 5.dp)
}

@Composable
private fun TabAddButton(
    onAdd: (() -> Unit)?,
    size: NativeTabsSize,
    square: Boolean = false,
) {
    if (onAdd == null) return
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val metrics = tabsMetrics(size)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    val background by animateColorAsState(
        targetValue = if (hovered) palette.cardPressed else palette.cardAlt,
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabsAddBackground",
    )
    val border by animateColorAsState(
        targetValue = if (hovered) palette.borderHover else palette.border,
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabsAddBorder",
    )

    Box(
        modifier = Modifier
            .then(if (square) Modifier.size(metrics.itemHeight) else Modifier.size(metrics.itemHeight - 2.dp))
            .clip(RoundedCornerShape(metrics.radius))
            .background(background, RoundedCornerShape(metrics.radius))
            .border(1.dp, border, RoundedCornerShape(metrics.radius))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onAdd)
            .pointerHoverIcon(PointerIcon.Hand),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "+",
            color = palette.textMuted,
            fontSize = metrics.fontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HorizontalTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier,
    type: NativeTabsType,
    size: NativeTabsSize,
    position: NativeTabsPosition,
    disabledIndices: Set<Int>,
    fullWidth: Boolean,
    trigger: NativeTabsTrigger,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)?,
    indicatorVersion: Int,
    addable: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    onClose: ((Int) -> Unit)?,
    autoScrollToSelected: Boolean,
    autoScrollToEndOnAdd: Boolean,
) {
    when (type) {
        NativeTabsType.Bar -> LineTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            size = size,
            position = position,
            disabledIndices = disabledIndices,
            fullWidth = fullWidth,
            trigger = trigger,
            beforeChange = beforeChange,
            indicatorVersion = indicatorVersion,
            addable = addable,
            onAdd = onAdd,
            closable = closable,
            onClose = onClose,
            barStyle = true,
        )

        NativeTabsType.Line -> LineTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            size = size,
            position = position,
            disabledIndices = disabledIndices,
            fullWidth = fullWidth,
            trigger = trigger,
            beforeChange = beforeChange,
            indicatorVersion = indicatorVersion,
            addable = addable,
            onAdd = onAdd,
            closable = closable,
            onClose = onClose,
            barStyle = false,
        )

        NativeTabsType.Segment -> SegmentTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            size = size,
            disabledIndices = disabledIndices,
            trigger = trigger,
            beforeChange = beforeChange,
            addable = addable,
            onAdd = onAdd,
            closable = closable,
            onClose = onClose,
        )

        NativeTabsType.Card -> CardTabs(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedChange = onSelectedChange,
            modifier = modifier,
            size = size,
            disabledIndices = disabledIndices,
            fullWidth = fullWidth,
            trigger = trigger,
            beforeChange = beforeChange,
            addable = addable,
            onAdd = onAdd,
            closable = closable,
            onClose = onClose,
            autoScrollToSelected = autoScrollToSelected,
            autoScrollToEndOnAdd = autoScrollToEndOnAdd,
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
    size: NativeTabsSize,
    position: NativeTabsPosition,
    disabledIndices: Set<Int>,
    fullWidth: Boolean,
    trigger: NativeTabsTrigger,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)?,
    indicatorVersion: Int,
    addable: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    onClose: ((Int) -> Unit)?,
    barStyle: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val metrics = tabsMetrics(size)
    val density = LocalDensity.current
    val tracks = remember(indicatorVersion) { mutableStateMapOf<Int, NativeTabTrack>() }
    var hoverIndex by remember { mutableStateOf<Int?>(null) }
    var replayIndicator by remember(indicatorVersion) { mutableStateOf(true) }
    LaunchedEffect(indicatorVersion) {
        hoverIndex = null
        replayIndicator = true
        withFrameNanos { }
        replayIndicator = false
    }

    val selectedTrack = tracks[selectedIndex] ?: NativeTabTrack(0f, 0f)
    val hoveredTrack = tracks[hoverIndex] ?: selectedTrack
    val indicatorAtTop = position == NativeTabsPosition.Bottom

    val selectedLeft by animateFloatAsState(
        targetValue = selectedTrack.left,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "lineTabSelectedLeft",
    )
    val selectedWidth by animateFloatAsState(
        targetValue = if (replayIndicator) 0f else selectedTrack.width,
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
            .height(metrics.itemHeight + 6.dp)
            .onPointerEvent(PointerEventType.Exit) { hoverIndex = null },
    ) {
        Box(
            modifier = Modifier
                .then(if (indicatorAtTop) Modifier.align(Alignment.TopStart) else Modifier.align(Alignment.BottomStart))
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border),
        )

        if (!barStyle && hoverWidth > 0f && hoverAlpha > 0f) {
            Box(
                modifier = Modifier
                    .then(if (indicatorAtTop) Modifier.align(Alignment.TopStart) else Modifier.align(Alignment.BottomStart))
                    .offset(x = with(density) { hoverLeft.toDp() })
                    .width(with(density) { hoverWidth.toDp() })
                    .height(3.dp)
                    .background(tabsTokens.lineHoverIndicator.copy(alpha = hoverAlpha), RoundedCornerShape(999.dp)),
            )
        }

        if (!barStyle && selectedWidth > 0f) {
            Box(
                modifier = Modifier
                    .then(if (indicatorAtTop) Modifier.align(Alignment.TopStart) else Modifier.align(Alignment.BottomStart))
                    .offset(x = with(density) { selectedLeft.toDp() })
                    .width(with(density) { selectedWidth.toDp() })
                    .height(3.dp)
                    .background(tabsTokens.lineSelectedIndicator, RoundedCornerShape(999.dp)),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (fullWidth) Arrangement.spacedBy(0.dp) else Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, label ->
                val disabled = index in disabledIndices
                val active = selectedIndex == index
                val hovered = !disabled && hoverIndex == index
                val textColor by animateColorAsState(
                    targetValue = when {
                        disabled -> palette.textDisabled
                        active -> if (barStyle) palette.primaryPressed else palette.primary
                        hovered -> palette.text
                        else -> palette.textMuted
                    },
                    animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                label = "lineTabText-$index",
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
                            if (disabled) return@onPointerEvent
                            hoverIndex = index
                            if (trigger == NativeTabsTrigger.Hover) {
                                tryChangeIndex(
                                    selectedIndex,
                                    index,
                                    items,
                                    disabledIndices,
                                    beforeChange,
                                    onSelectedChange
                                )
                            }
                        }
                        .clickable(
                            enabled = !disabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            tryChangeIndex(selectedIndex, index, items, disabledIndices, beforeChange, onSelectedChange)
                        }
                        .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                        .clip(RoundedCornerShape(metrics.radius))
                        .background(
                            when {
                                !barStyle -> Color.Transparent
                                active -> if (palette.isDark) palette.primary.copy(alpha = 0.22f) else palette.primary.copy(
                                    alpha = 0.12f
                                )

                                hovered -> palette.cardPressed
                                else -> Color.Transparent
                            },
                            RoundedCornerShape(metrics.radius),
                        )
                        .padding(horizontal = metrics.horizontalPadding, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            color = textColor,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            fontSize = metrics.fontSize,
                        )
                        if (closable && onClose != null && !disabled) {
                            TabCloseButton(onClick = { onClose(index) })
                        }
                    }
                }
            }

            if (addable) {
                TabAddButton(onAdd = onAdd, size = size)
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
    size: NativeTabsSize,
    disabledIndices: Set<Int>,
    trigger: NativeTabsTrigger,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)?,
    addable: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    onClose: ((Int) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val metrics = tabsMetrics(size)
    val density = LocalDensity.current
    var trackWidth by remember { mutableStateOf(0f) }
    val gapPx = with(density) { 4.dp.toPx() }
    val safeInsetPx = with(density) { 1.dp.toPx() }

    val itemWidth = remember(trackWidth, items.size) {
        if (items.isEmpty()) 0f else ((trackWidth - gapPx * (items.size - 1)) / items.size).coerceAtLeast(0f)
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

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(tabsTokens.segmentTrackBackground, RoundedCornerShape(metrics.radius))
                .border(1.dp, tabsTokens.segmentTrackBorder, RoundedCornerShape(metrics.radius))
                .padding(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { trackWidth = it.width.toFloat() },
            ) {
                if (pillWidth > 0f) {
                    Box(
                        modifier = Modifier
                            .offset(x = with(density) { pillLeft.toDp() })
                            .width(with(density) { pillWidth.toDp() })
                            .height(metrics.itemHeight)
                            .background(tabsTokens.segmentPillBackground, RoundedCornerShape(metrics.radius))
                            .border(1.dp, tabsTokens.segmentPillBorder, RoundedCornerShape(metrics.radius)),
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
                label = "segmentTabText-$index",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(metrics.itemHeight)
                                .clip(RoundedCornerShape(metrics.radius))
                                .clickable(
                                    enabled = !disabled,
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) {
                                    tryChangeIndex(
                                        selectedIndex,
                                        index,
                                        items,
                                        disabledIndices,
                                        beforeChange,
                                        onSelectedChange
                                    )
                                }
                                .onPointerEvent(PointerEventType.Enter) {
                                    if (!disabled && trigger == NativeTabsTrigger.Hover) {
                                        tryChangeIndex(
                                            selectedIndex,
                                            index,
                                            items,
                                            disabledIndices,
                                            beforeChange,
                                            onSelectedChange
                                        )
                                    }
                                }
                                .pointerHoverIcon(nativeClickablePointerIcon(!disabled)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = textColor,
                                fontSize = metrics.fontSize,
                                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }

        if (addable) {
            TabAddButton(onAdd = onAdd, size = size, square = true)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CardTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier,
    size: NativeTabsSize,
    disabledIndices: Set<Int>,
    fullWidth: Boolean,
    trigger: NativeTabsTrigger,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)?,
    addable: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    onClose: ((Int) -> Unit)?,
    autoScrollToSelected: Boolean,
    autoScrollToEndOnAdd: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val metrics = tabsMetrics(size)
    val scrollState = rememberScrollState()
    val tracks = remember(items) { mutableStateMapOf<Int, NativeTabTrack>() }
    var viewportWidth by remember { mutableStateOf(0f) }
    var previousItemsCount by remember { mutableStateOf(items.size) }

    LaunchedEffect(selectedIndex, items, autoScrollToSelected, viewportWidth) {
        if (!autoScrollToSelected) return@LaunchedEffect
        if (selectedIndex !in items.indices || viewportWidth <= 0f) return@LaunchedEffect
        withFrameNanos { }
        val track = tracks[selectedIndex] ?: return@LaunchedEffect
        val current = scrollState.value.toFloat()
        val padding = 8f
        val tabStart = track.left
        val tabEnd = track.left + track.width
        val viewStart = current
        val viewEnd = current + viewportWidth

        val target = when {
            tabStart < viewStart + padding -> (tabStart - padding).coerceAtLeast(0f)
            tabEnd > viewEnd - padding -> (tabEnd - viewportWidth + padding).coerceAtLeast(0f)
            else -> return@LaunchedEffect
        }
        scrollState.animateScrollTo(target.toInt().coerceIn(0, scrollState.maxValue))
    }

    LaunchedEffect(items.size, autoScrollToEndOnAdd) {
        val oldSize = previousItemsCount
        previousItemsCount = items.size
        if (!autoScrollToEndOnAdd) return@LaunchedEffect
        if (items.size <= oldSize) return@LaunchedEffect
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
                .onSizeChanged { viewportWidth = it.width.toFloat() }
                .onPointerEvent(PointerEventType.Scroll) { event ->
                    val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    if (deltaY != 0f) {
                        scrollState.dispatchRawDelta(deltaY * 56f)
                        event.changes.forEach { it.consume() }
                    }
                },
            horizontalArrangement = if (fullWidth) Arrangement.spacedBy(0.dp) else Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, label ->
                val interactionSource = remember { MutableInteractionSource() }
                val hoveredRaw by interactionSource.collectIsHoveredAsState()
                val disabled = index in disabledIndices
                val hovered = hoveredRaw && !disabled
                val active = selectedIndex == index
                val background by animateColorAsState(
                    targetValue = when {
                        disabled -> palette.cardAlt
                        active -> palette.card
                        hovered -> palette.cardPressed
                        else -> palette.cardAlt
                    },
                    animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                    label = "cardTabBackground-$index",
                )
                val border by animateColorAsState(
                    targetValue = when {
                        disabled -> palette.border
                        active -> palette.primary
                        hovered -> palette.borderHover
                        else -> palette.border
                    },
                    animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                label = "cardTabBorder-$index",
                )
                val foreground by animateColorAsState(
                    targetValue = when {
                        disabled -> palette.textDisabled
                        active -> palette.primary
                        hovered -> palette.text
                        else -> palette.textMuted
                    },
                    animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                label = "cardTabForeground-$index",
                )

                Box(
                    modifier = Modifier
                        .then(if (fullWidth) Modifier.weight(1f) else Modifier.widthIn(min = 92.dp))
                        .onGloballyPositioned { coordinates ->
                            tracks[index] = NativeTabTrack(
                                left = coordinates.positionInParent().x,
                                width = coordinates.size.width.toFloat(),
                            )
                        }
                        .height(metrics.itemHeight + 2.dp)
                        .clip(RoundedCornerShape(metrics.radius))
                        .background(background, RoundedCornerShape(metrics.radius))
                        .border(1.dp, border, RoundedCornerShape(metrics.radius))
                        .clickable(enabled = !disabled, interactionSource = interactionSource, indication = null) {
                            tryChangeIndex(selectedIndex, index, items, disabledIndices, beforeChange, onSelectedChange)
                        }
                        .onPointerEvent(PointerEventType.Enter) {
                            if (!disabled && trigger == NativeTabsTrigger.Hover) {
                                tryChangeIndex(selectedIndex, index, items, disabledIndices, beforeChange, onSelectedChange)
                            }
                        }
                        .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                        .padding(horizontal = metrics.horizontalPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            color = foreground,
                            fontSize = metrics.fontSize,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (closable && onClose != null && !disabled) {
                            TabCloseButton(onClick = { onClose(index) })
                        }
                    }
                }
            }
        }
        if (addable) {
            TabAddButton(onAdd = onAdd, size = size, square = true)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TabCloseButton(onClick: () -> Unit) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val color by animateColorAsState(
        targetValue = if (hovered) palette.text else palette.textMuted,
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabCloseColor",
    )
    Text(
        text = "×",
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .padding(horizontal = 2.dp),
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
@Suppress("UNUSED_PARAMETER")
private fun VerticalTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier,
    type: NativeTabsType,
    size: NativeTabsSize,
    position: NativeTabsPosition,
    disabledIndices: Set<Int>,
    trigger: NativeTabsTrigger,
    beforeChange: ((currentIndex: Int, nextIndex: Int) -> Boolean)?,
    addable: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    onClose: ((Int) -> Unit)?,
    autoScrollToSelected: Boolean,
    autoScrollToEndOnAdd: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val metrics = tabsMetrics(size)
    val indicatorRight = position == NativeTabsPosition.Right

    Column(
        modifier = modifier.width(132.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items.forEachIndexed { index, label ->
            val interactionSource = remember { MutableInteractionSource() }
            val hoveredRaw by interactionSource.collectIsHoveredAsState()
            val disabled = index in disabledIndices
            val hovered = hoveredRaw && !disabled
            val active = selectedIndex == index

            val background = when (type) {
                NativeTabsType.Bar -> if (active) {
                    if (palette.isDark) palette.primary.copy(alpha = 0.22f) else palette.primary.copy(alpha = 0.12f)
                } else if (hovered) {
                    palette.cardPressed
                } else {
                    Color.Transparent
                }

                NativeTabsType.Line -> if (hovered) palette.cardPressed else Color.Transparent
                NativeTabsType.Segment -> if (active) tabsTokens.segmentPillBackground else if (hovered) tabsTokens.segmentHoverBackground else Color.Transparent
                NativeTabsType.Card -> if (active) palette.card else if (hovered) palette.cardPressed else palette.cardAlt
            }
            val foreground = when {
                disabled -> palette.textDisabled
                active -> palette.primary
                hovered -> palette.text
                else -> palette.textMuted
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(metrics.itemHeight)
                    .clip(RoundedCornerShape(metrics.radius))
                    .background(background, RoundedCornerShape(metrics.radius))
                    .then(
                        if (type == NativeTabsType.Card) Modifier.border(
                            1.dp,
                            if (active) palette.primary else palette.border,
                            RoundedCornerShape(metrics.radius)
                        ) else Modifier
                    )
                    .clickable(enabled = !disabled, interactionSource = interactionSource, indication = null) {
                        tryChangeIndex(selectedIndex, index, items, disabledIndices, beforeChange, onSelectedChange)
                    }
                    .onPointerEvent(PointerEventType.Enter) {
                        if (!disabled && trigger == NativeTabsTrigger.Hover) {
                            tryChangeIndex(selectedIndex, index, items, disabledIndices, beforeChange, onSelectedChange)
                        }
                    }
                    .pointerHoverIcon(nativeClickablePointerIcon(!disabled)),
                contentAlignment = Alignment.Center,
            ) {
                if ((type == NativeTabsType.Line || type == NativeTabsType.Bar) && active) {
                    Box(
                        modifier = Modifier
                            .then(if (indicatorRight) Modifier.align(Alignment.CenterEnd) else Modifier.align(Alignment.CenterStart))
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(tabsTokens.lineSelectedIndicator),
                    )
                }
                Text(
                    text = label,
                    color = foreground,
                    fontSize = metrics.fontSize,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }

        if (addable) {
            TabAddButton(onAdd = onAdd, size = size, square = true)
        }
    }
}
