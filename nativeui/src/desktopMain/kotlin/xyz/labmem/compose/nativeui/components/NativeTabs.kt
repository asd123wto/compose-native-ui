package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NaiveTabsEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private const val NaiveTabsBarDurationMillis = 200
private const val NaiveTabsContentDurationMillis = 200
private val NaiveTabsScrollShadowSize = 10.dp
private const val NaiveTabsScrollShadowAlpha = 0.12f

private data class NativeTabTrack(
    val left: Float,
    val width: Float,
)

private data class NativeTabVerticalTrack(
    val top: Float,
    val height: Float,
)

private data class NativeTabsMetrics(
    val itemHeight: Dp,
    val fontSize: TextUnit,
    val horizontalPadding: Dp,
    val radius: Dp,
)

private enum class TabsNavEdge {
    Top, Bottom, Start, End
}

private fun lineTabVerticalPadding(size: NativeTabsSize, barStyle: Boolean): Dp = when (size) {
    NativeTabsSize.Small -> if (barStyle) 4.dp else 6.dp
    NativeTabsSize.Medium -> if (barStyle) 6.dp else 10.dp
    NativeTabsSize.Large -> if (barStyle) 10.dp else 14.dp
}

private fun lineTabsNavHeight(size: NativeTabsSize, barStyle: Boolean): Dp = when (size) {
    NativeTabsSize.Small -> if (barStyle) 30.dp else 34.dp
    NativeTabsSize.Medium -> if (barStyle) 34.dp else 42.dp
    NativeTabsSize.Large -> if (barStyle) 44.dp else 52.dp
}

private fun cardTabHorizontalPadding(size: NativeTabsSize): Dp = when (size) {
    NativeTabsSize.Small -> 16.dp
    NativeTabsSize.Medium -> 20.dp
    NativeTabsSize.Large -> 24.dp
}

private fun cardTabHeight(size: NativeTabsSize): Dp = when (size) {
    NativeTabsSize.Small -> 39.dp
    NativeTabsSize.Medium -> 43.dp
    NativeTabsSize.Large -> 50.dp
}

private fun segmentTabHeight(size: NativeTabsSize): Dp = when (size) {
    NativeTabsSize.Small -> 29.dp
    NativeTabsSize.Medium -> 33.dp
    NativeTabsSize.Large -> 37.dp
}

private fun horizontalTabsNavHeight(type: NativeTabsType, size: NativeTabsSize): Dp = when (type) {
    NativeTabsType.Bar -> lineTabsNavHeight(size, barStyle = true)
    NativeTabsType.Line -> lineTabsNavHeight(size, barStyle = false)
    NativeTabsType.Card -> cardTabHeight(size)
    NativeTabsType.Segment -> segmentTabHeight(size) + 6.dp
}

private fun verticalTabsPadding(type: NativeTabsType, size: NativeTabsSize): Pair<Dp, Dp> {
    return when (type) {
        NativeTabsType.Card -> when (size) {
            NativeTabsSize.Small -> 8.dp to 12.dp
            NativeTabsSize.Medium -> 10.dp to 16.dp
            NativeTabsSize.Large -> 12.dp to 20.dp
        }
        else -> when (size) {
            NativeTabsSize.Small -> 6.dp to 12.dp
            NativeTabsSize.Medium -> 8.dp to 16.dp
            NativeTabsSize.Large -> 10.dp to 20.dp
        }
    }
}

private fun horizontalTabArrangement(
    fullWidth: Boolean,
    justifyContent: NativeTabsJustifyContent?,
    defaultGap: Dp,
): Arrangement.Horizontal {
    if (fullWidth) return Arrangement.SpaceEvenly
    return when (justifyContent) {
        NativeTabsJustifyContent.SpaceBetween -> Arrangement.SpaceBetween
        NativeTabsJustifyContent.SpaceAround -> Arrangement.SpaceAround
        NativeTabsJustifyContent.SpaceEvenly -> Arrangement.SpaceEvenly
        NativeTabsJustifyContent.Center -> Arrangement.spacedBy(defaultGap, Alignment.CenterHorizontally)
        NativeTabsJustifyContent.End -> Arrangement.spacedBy(defaultGap, Alignment.End)
        NativeTabsJustifyContent.Start,
        null -> Arrangement.spacedBy(defaultGap)
    }
}

private fun horizontalCardTabShape(position: NativeTabsPosition, radius: Dp): RoundedCornerShape {
    return if (position == NativeTabsPosition.Bottom) {
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = radius,
            bottomEnd = radius,
        )
    } else {
        RoundedCornerShape(
            topStart = radius,
            topEnd = radius,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )
    }
}

private fun verticalCardTabShape(position: NativeTabsPosition, radius: Dp): RoundedCornerShape {
    return if (position == NativeTabsPosition.Right) {
        RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = radius,
            bottomEnd = radius,
        )
    } else {
        RoundedCornerShape(
            topStart = radius,
            bottomStart = radius,
            topEnd = 0.dp,
            bottomEnd = 0.dp,
        )
    }
}

@Composable
private fun TabsNavAffix(
    modifier: Modifier = Modifier,
    edge: TabsNavEdge?,
    contentPadding: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(modifier = modifier) {
        Box(
            modifier = contentPadding.align(Alignment.Center),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
        if (edge != null) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stroke = 1.dp.toPx()
                when (edge) {
                    TabsNavEdge.Top -> drawRect(
                        color = palette.border,
                        size = Size(size.width, stroke),
                    )
                    TabsNavEdge.Bottom -> drawRect(
                        color = palette.border,
                        topLeft = Offset(0f, size.height - stroke),
                        size = Size(size.width, stroke),
                    )
                    TabsNavEdge.Start -> drawRect(
                        color = palette.border,
                        size = Size(stroke, size.height),
                    )
                    TabsNavEdge.End -> drawRect(
                        color = palette.border,
                        topLeft = Offset(size.width - stroke, 0f),
                        size = Size(stroke, size.height),
                    )
                }
            }
        }
    }
}

@Composable
fun NativeTabsContent(
    panes: List<NativeTabPane>,
    value: String,
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    placement: NativeTabsPosition = NativeTabsPosition.Top,
    panePadding: Dp = 0.dp,
    content: @Composable (pane: NativeTabPane) -> Unit,
) {
    val selectedIndex = panes.indexOfFirst { it.name == value }
    if (panes.isEmpty() || selectedIndex !in panes.indices) return
    NativeTabsContent(
        items = panes.map { it.tab },
        selectedIndex = selectedIndex,
        modifier = modifier,
        animated = animated,
        placement = placement,
        displayDirective = panes[selectedIndex].displayDirective,
        panePadding = panePadding,
        directiveForIndex = { panes[it].displayDirective },
        contentKey = { index, _ -> panes[index].name },
    ) { index, _ ->
        content(panes[index])
    }
}

@Composable
fun NativeTabsContent(
    items: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    placement: NativeTabsPosition = NativeTabsPosition.Top,
    displayDirective: NativeTabsDisplayDirective = NativeTabsDisplayDirective.If,
    panePadding: Dp = 0.dp,
    directiveForIndex: ((Int) -> NativeTabsDisplayDirective)? = null,
    contentKey: (index: Int, item: String) -> Any = { index, _ -> index },
    content: @Composable (index: Int, item: String) -> Unit,
) {
    if (items.isEmpty() || selectedIndex !in items.indices) return

    val itemKeys = items.mapIndexed { index, item -> contentKey(index, item) }
    val viewed = remember(itemKeys) { mutableStateMapOf<Any, Boolean>() }
    val contentAnimated = animated && (
        placement == NativeTabsPosition.Top || placement == NativeTabsPosition.Bottom
    )

    LaunchedEffect(selectedIndex, itemKeys) {
        if (selectedIndex in itemKeys.indices) viewed[itemKeys[selectedIndex]] = true
    }

    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        val mixedDirectiveMode = directiveForIndex != null
        if (mixedDirectiveMode) {
            Box(modifier = Modifier.fillMaxWidth()) {
                items.forEachIndexed { index, item ->
                    val directive = directiveForIndex.invoke(index)
                    val shouldCompose = when (directive) {
                        NativeTabsDisplayDirective.If -> index == selectedIndex
                        NativeTabsDisplayDirective.Show -> true
                        NativeTabsDisplayDirective.ShowLazy -> viewed[itemKeys[index]] == true || index == selectedIndex
                    }
                    if (!shouldCompose) return@forEachIndexed
                    key(itemKeys[index]) {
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
        } else {
            when (displayDirective) {
                NativeTabsDisplayDirective.If -> {
                    if (contentAnimated) {
                        AnimatedContent(
                            targetState = selectedIndex,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                val enter = slideInHorizontally(
                                    animationSpec = tween(NaiveTabsContentDurationMillis, easing = NaiveTabsEasing),
                                    initialOffsetX = { 32 * direction },
                                ) + fadeIn(animationSpec = tween(NaiveTabsContentDurationMillis, easing = NaiveTabsEasing))
                                val exit = slideOutHorizontally(
                                    animationSpec = tween(NaiveTabsContentDurationMillis, easing = NaiveTabsEasing),
                                    targetOffsetX = { -32 * direction },
                                ) + fadeOut(animationSpec = tween(NaiveTabsContentDurationMillis, easing = NaiveTabsEasing))
                                enter togetherWith exit
                            },
                            label = "nativeTabsContentSlide",
                            modifier = Modifier.fillMaxWidth(),
                            contentKey = { index -> itemKeys[index] },
                        ) { index ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.padding(panePadding)) {
                                    content(index, items[index])
                                }
                            }
                        }
                    } else {
                        key(itemKeys[selectedIndex]) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.padding(panePadding)) {
                                    content(selectedIndex, items[selectedIndex])
                                }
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
                                NativeTabsDisplayDirective.ShowLazy -> viewed[itemKeys[index]] == true || index == selectedIndex
                                NativeTabsDisplayDirective.If -> index == selectedIndex
                            }
                            if (!shouldCompose) return@forEachIndexed
                            key(itemKeys[index]) {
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
    justifyContent: NativeTabsJustifyContent? = null,
    trigger: NativeTabsTrigger? = null,
    beforeChange: (suspend (nextValue: String, currentValue: String) -> Boolean)? = null,
    indicatorVersion: Int = 0,
    addable: Boolean = false,
    addableDisabled: Boolean = false,
    onAdd: (() -> Unit)? = null,
    closable: Boolean = false,
    onClose: ((String) -> Unit)? = null,
    autoScrollToSelected: Boolean = true,
    autoScrollToEndOnAdd: Boolean = false,
    barWidth: Dp? = null,
    tabMinWidth: Dp? = null,
    tabsPadding: Dp = 0.dp,
    tabModifier: Modifier = Modifier,
    addTabModifier: Modifier = Modifier,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
) {
    val tabsDefaults = NativeThemeDefaults.componentDefaults.tabs
    val resolvedType = type ?: tabsDefaults?.type ?: NativeTabsType.Bar
    val resolvedSize = size ?: tabsDefaults?.size ?: NativeTabsSize.Medium
    val resolvedTrigger = trigger ?: tabsDefaults?.trigger ?: NativeTabsTrigger.Click
    val items = panes.map { it.tab }
    val selectedIndex = panes.indexOfFirst { it.name == value }.coerceAtLeast(0)
    val disabledIndices = panes.mapIndexedNotNull { index, pane -> index.takeIf { pane.disabled } }.toSet()
    val hasCustomTabs = panes.any { it.tabContent != null }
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
        justifyContent = justifyContent,
        trigger = resolvedTrigger,
        beforeChange = if (beforeChange == null) null else { nextIndex, currentIndex ->
            beforeChange(panes[nextIndex].name, panes[currentIndex].name)
        },
        indicatorVersion = indicatorVersion,
        addable = addable,
        addableDisabled = addableDisabled,
        onAdd = onAdd,
        closable = closable || panes.any { it.closable == true },
        closableIndices = panes.mapIndexedNotNull { index, pane ->
            index.takeIf { pane.closable ?: closable }
        }.toSet(),
        onClose = if (onClose == null) null else { index ->
            onClose(panes[index].name)
        },
        autoScrollToSelected = autoScrollToSelected,
        autoScrollToEndOnAdd = autoScrollToEndOnAdd,
        barWidth = barWidth,
        tabMinWidth = tabMinWidth,
        tabsPadding = tabsPadding,
        tabModifier = tabModifier,
        addTabModifier = addTabModifier,
        tabContent = if (!hasCustomTabs) null else { index, label, _, _ ->
            panes[index].tabContent?.invoke() ?: Text(label)
        },
        prefix = prefix,
        suffix = suffix,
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
    justifyContent: NativeTabsJustifyContent? = null,
    trigger: NativeTabsTrigger? = null,
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)? = null,
    indicatorVersion: Int = 0,
    addable: Boolean = false,
    addableDisabled: Boolean = false,
    onAdd: (() -> Unit)? = null,
    closable: Boolean = false,
    closableIndices: Set<Int>? = null,
    onClose: ((Int) -> Unit)? = null,
    autoScrollToSelected: Boolean = true,
    autoScrollToEndOnAdd: Boolean = false,
    barWidth: Dp? = null,
    tabMinWidth: Dp? = null,
    tabsPadding: Dp = 0.dp,
    tabModifier: Modifier = Modifier,
    addTabModifier: Modifier = Modifier,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
) {
    val tabsDefaults = NativeThemeDefaults.componentDefaults.tabs
    val resolvedType = type ?: tabsDefaults?.type ?: NativeTabsType.Bar
    val resolvedSize = size ?: tabsDefaults?.size ?: NativeTabsSize.Medium
    val resolvedTrigger = trigger ?: tabsDefaults?.trigger ?: NativeTabsTrigger.Click
    val effectiveAddable = addable && resolvedType == NativeTabsType.Card
    val effectiveClosable = (closable || !closableIndices.isNullOrEmpty()) && resolvedType == NativeTabsType.Card
    if (items.isEmpty() && !effectiveAddable) return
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
            justifyContent = justifyContent,
            trigger = resolvedTrigger,
            beforeChange = beforeChange,
            indicatorVersion = indicatorVersion,
            addable = effectiveAddable,
            addableDisabled = addableDisabled,
            onAdd = onAdd,
            closable = effectiveClosable,
            closableIndices = closableIndices,
            onClose = onClose,
            autoScrollToSelected = autoScrollToSelected,
            autoScrollToEndOnAdd = autoScrollToEndOnAdd,
            barWidth = barWidth,
            tabMinWidth = tabMinWidth,
            tabsPadding = tabsPadding,
            tabModifier = tabModifier,
            addTabModifier = addTabModifier,
            tabContent = tabContent,
            prefix = prefix,
            suffix = suffix,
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
                justifyContent = justifyContent,
                trigger = resolvedTrigger,
                beforeChange = beforeChange,
                indicatorVersion = indicatorVersion,
                addable = effectiveAddable,
                addableDisabled = addableDisabled,
                onAdd = onAdd,
                closable = effectiveClosable,
                closableIndices = closableIndices,
                onClose = onClose,
                autoScrollToSelected = autoScrollToSelected,
                autoScrollToEndOnAdd = autoScrollToEndOnAdd,
                barWidth = barWidth,
                tabMinWidth = tabMinWidth,
                tabsPadding = tabsPadding,
                tabModifier = tabModifier,
                addTabModifier = addTabModifier,
                tabContent = tabContent,
                prefix = prefix,
                suffix = suffix,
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
                addable = effectiveAddable,
                addableDisabled = addableDisabled,
                onAdd = onAdd,
                closable = effectiveClosable,
                closableIndices = closableIndices,
                onClose = onClose,
                autoScrollToSelected = autoScrollToSelected,
                autoScrollToEndOnAdd = autoScrollToEndOnAdd,
                barWidth = barWidth,
                tabsPadding = tabsPadding,
                tabModifier = tabModifier,
                addTabModifier = addTabModifier,
                tabContent = tabContent,
                prefix = prefix,
                suffix = suffix,
            )
        }
    }
}

@Composable
private fun rememberTabChangeRequester(
    currentIndex: Int,
    items: List<String>,
    disabledIndices: Set<Int>,
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    onSelectedChange: (Int) -> Unit,
): (Int) -> Unit {
    val scope = rememberCoroutineScope()
    var requestId by remember { mutableIntStateOf(0) }
    return { nextIndex ->
        requestId += 1
        val currentRequestId = requestId
        scope.launch {
            tryChangeIndex(
                currentIndex = currentIndex,
                nextIndex = nextIndex,
                items = items,
                disabledIndices = disabledIndices,
                beforeChange = beforeChange,
                onSelectedChange = onSelectedChange,
                shouldApply = { currentRequestId == requestId },
            )
        }
    }
}

private suspend fun tryChangeIndex(
    currentIndex: Int,
    nextIndex: Int,
    items: List<String>,
    disabledIndices: Set<Int>,
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    onSelectedChange: (Int) -> Unit,
    shouldApply: () -> Boolean,
) {
    if (nextIndex !in items.indices || nextIndex in disabledIndices || nextIndex == currentIndex) return
    if (beforeChange != null) {
        val allowed = try {
            beforeChange(nextIndex, currentIndex)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            false
        }
        if (!allowed) return
    }
    if (!shouldApply()) return
    onSelectedChange(nextIndex)
}

@Composable
private fun tabsMetrics(size: NativeTabsSize): NativeTabsMetrics = when (size) {
    NativeTabsSize.Small -> NativeTabsMetrics(30.dp, 14.sp, 9.dp, 3.dp)
    NativeTabsSize.Medium -> NativeTabsMetrics(36.dp, 14.sp, 11.dp, 3.dp)
    NativeTabsSize.Large -> NativeTabsMetrics(42.dp, 16.sp, 13.dp, 3.dp)
}

@Composable
private fun TabAddButton(
    onAdd: (() -> Unit)?,
    size: NativeTabsSize,
    modifier: Modifier = Modifier,
    square: Boolean = false,
    fullWidth: Boolean = false,
    enabled: Boolean = true,
    height: Dp? = null,
    shape: RoundedCornerShape? = null,
) {
    if (onAdd == null) return
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val metrics = tabsMetrics(size)
    val resolvedShape = shape ?: RoundedCornerShape(metrics.radius)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val squareBackground = if (palette.isDark) Color(0x0AFFFFFF) else Color(0xFFF7F7FA)
    val squareBorder = if (palette.isDark) Color(0x17FFFFFF) else Color(0xFFEFEFF5)

    val background by animateColorAsState(
        targetValue = if (square) squareBackground else if (hovered && enabled) palette.cardPressed else palette.cardAlt,
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabsAddBackground",
    )
    val border by animateColorAsState(
        targetValue = if (square) squareBorder else if (hovered && enabled) palette.borderHover else palette.border,
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabsAddBorder",
    )
    val foreground by animateColorAsState(
        targetValue = when {
            !enabled -> palette.textDisabled
            hovered -> palette.primary
            else -> palette.textMuted
        },
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabsAddForeground",
    )

    Box(
        modifier = modifier
            .then(
                if (square) {
                    Modifier
                        .height(height ?: metrics.itemHeight)
                        .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.width(34.dp))
                } else {
                    Modifier.size(height ?: (metrics.itemHeight - 2.dp))
                }
            )
            .clip(resolvedShape)
            .background(background, resolvedShape)
            .border(1.dp, border, resolvedShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onAdd,
            )
            .pointerHoverIcon(nativeClickablePointerIcon(enabled)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "+",
            color = foreground,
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
    justifyContent: NativeTabsJustifyContent?,
    trigger: NativeTabsTrigger,
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    indicatorVersion: Int,
    addable: Boolean,
    addableDisabled: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    closableIndices: Set<Int>?,
    onClose: ((Int) -> Unit)?,
    autoScrollToSelected: Boolean,
    autoScrollToEndOnAdd: Boolean,
    barWidth: Dp?,
    tabMinWidth: Dp?,
    tabsPadding: Dp,
    tabModifier: Modifier,
    addTabModifier: Modifier,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?,
    prefix: (@Composable () -> Unit)?,
    suffix: (@Composable () -> Unit)?,
) {
    val navHeight = horizontalTabsNavHeight(type, size)
    val affixEdge = when {
        type == NativeTabsType.Line && position == NativeTabsPosition.Bottom -> TabsNavEdge.Top
        type == NativeTabsType.Line -> TabsNavEdge.Bottom
        type == NativeTabsType.Card && position == NativeTabsPosition.Bottom -> TabsNavEdge.Top
        type == NativeTabsType.Card -> TabsNavEdge.Bottom
        else -> null
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (prefix != null) {
            TabsNavAffix(
                modifier = Modifier.height(navHeight),
                edge = affixEdge,
                contentPadding = Modifier.padding(end = 16.dp),
            ) {
                prefix()
            }
        }
        val navModifier = Modifier.weight(1f)
        when (type) {
            NativeTabsType.Bar -> LineTabs(
                items = items,
                selectedIndex = selectedIndex,
                onSelectedChange = onSelectedChange,
                modifier = navModifier,
                size = size,
                position = position,
                disabledIndices = disabledIndices,
                fullWidth = fullWidth,
                justifyContent = justifyContent,
                trigger = trigger,
                beforeChange = beforeChange,
                indicatorVersion = indicatorVersion,
                addable = addable,
                addableDisabled = addableDisabled,
                onAdd = onAdd,
                closable = closable,
                closableIndices = closableIndices,
                onClose = onClose,
                barStyle = true,
                barWidth = barWidth,
                tabsPadding = tabsPadding,
                tabModifier = tabModifier,
                addTabModifier = addTabModifier,
                tabContent = tabContent,
            )

            NativeTabsType.Line -> LineTabs(
                items = items,
                selectedIndex = selectedIndex,
                onSelectedChange = onSelectedChange,
                modifier = navModifier,
                size = size,
                position = position,
                disabledIndices = disabledIndices,
                fullWidth = fullWidth,
                justifyContent = justifyContent,
                trigger = trigger,
                beforeChange = beforeChange,
                indicatorVersion = indicatorVersion,
                addable = addable,
                addableDisabled = addableDisabled,
                onAdd = onAdd,
                closable = closable,
                closableIndices = closableIndices,
                onClose = onClose,
                barStyle = false,
                barWidth = barWidth,
                tabsPadding = tabsPadding,
                tabModifier = tabModifier,
                addTabModifier = addTabModifier,
                tabContent = tabContent,
            )

            NativeTabsType.Segment -> SegmentTabs(
                items = items,
                selectedIndex = selectedIndex,
                onSelectedChange = onSelectedChange,
                modifier = navModifier,
                size = size,
                disabledIndices = disabledIndices,
                trigger = trigger,
                beforeChange = beforeChange,
                addable = addable,
                addableDisabled = addableDisabled,
                onAdd = onAdd,
                closable = closable,
                closableIndices = closableIndices,
                onClose = onClose,
                tabModifier = tabModifier,
                addTabModifier = addTabModifier,
                tabContent = tabContent,
            )

            NativeTabsType.Card -> CardTabs(
                items = items,
                selectedIndex = selectedIndex,
                onSelectedChange = onSelectedChange,
                modifier = navModifier,
                size = size,
                position = position,
                disabledIndices = disabledIndices,
                fullWidth = fullWidth,
                trigger = trigger,
                beforeChange = beforeChange,
                addable = addable,
                addableDisabled = addableDisabled,
                onAdd = onAdd,
                closable = closable,
                closableIndices = closableIndices,
                onClose = onClose,
                autoScrollToSelected = autoScrollToSelected,
                autoScrollToEndOnAdd = autoScrollToEndOnAdd,
                tabMinWidth = tabMinWidth,
                tabsPadding = tabsPadding,
                tabModifier = tabModifier,
                addTabModifier = addTabModifier,
                tabContent = tabContent,
            )
        }
        if (suffix != null) {
            TabsNavAffix(
                modifier = Modifier.height(navHeight),
                edge = affixEdge,
                contentPadding = Modifier.padding(start = 16.dp),
            ) {
                suffix()
            }
        }
    }
}

@Composable
private fun NativeTabLabel(
    index: Int,
    label: String,
    active: Boolean,
    disabled: Boolean,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (tabContent != null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            tabContent(index, label, active, disabled)
        }
    } else {
        Text(
            text = label,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier,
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
    justifyContent: NativeTabsJustifyContent?,
    trigger: NativeTabsTrigger,
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    indicatorVersion: Int,
    addable: Boolean,
    addableDisabled: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    closableIndices: Set<Int>?,
    onClose: ((Int) -> Unit)?,
    barStyle: Boolean,
    barWidth: Dp?,
    tabsPadding: Dp,
    tabModifier: Modifier,
    addTabModifier: Modifier,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val metrics = tabsMetrics(size)
    val density = LocalDensity.current
    val tracks = remember(items, indicatorVersion) { mutableStateMapOf<Int, NativeTabTrack>() }
    val requestChangeIndex = rememberTabChangeRequester(
        currentIndex = selectedIndex,
        items = items,
        disabledIndices = disabledIndices,
        beforeChange = beforeChange,
        onSelectedChange = onSelectedChange,
    )
    val scrollState = rememberScrollState()
    var viewportWidth by remember { mutableStateOf(0f) }
    var hoverIndex by remember { mutableStateOf<Int?>(null) }
    var replayIndicator by remember(indicatorVersion) { mutableStateOf(true) }
    val useFlexJustify = fullWidth || justifyContent != null
    val showStartShadow = !useFlexJustify && scrollState.value > 0
    val showEndShadow = !useFlexJustify && scrollState.maxValue > 0 && scrollState.value < scrollState.maxValue
    LaunchedEffect(indicatorVersion) {
        hoverIndex = null
        replayIndicator = true
        withFrameNanos { }
        replayIndicator = false
    }
    LaunchedEffect(selectedIndex, items, viewportWidth) {
        if (selectedIndex !in items.indices || viewportWidth <= 0f || useFlexJustify) return@LaunchedEffect
        var track = tracks[selectedIndex]
        repeat(3) {
            if (track != null) return@repeat
            withFrameNanos { }
            track = tracks[selectedIndex]
        }
        val selectedTrack = track ?: return@LaunchedEffect
        val current = scrollState.value.toFloat()
        val padding = 8f
        val tabStart = selectedTrack.left
        val tabEnd = selectedTrack.left + selectedTrack.width
        val viewStart = current
        val viewEnd = current + viewportWidth
        val target = when {
            tabStart < viewStart + padding -> (tabStart - padding).coerceAtLeast(0f)
            tabEnd > viewEnd - padding -> (tabEnd - viewportWidth + padding).coerceAtLeast(0f)
            else -> return@LaunchedEffect
        }
        scrollState.animateScrollTo(target.toInt().coerceIn(0, scrollState.maxValue))
    }

    val selectedTrack = tracks[selectedIndex] ?: NativeTabTrack(0f, 0f)
    val selectedDisabled = selectedIndex in disabledIndices
    val indicatorAtTop = position == NativeTabsPosition.Bottom
    val barWidthPx = with(density) { barWidth?.toPx() }
    val targetSelectedWidth = if (barWidthPx != null && selectedTrack.width >= barWidthPx) {
        barWidthPx
    } else {
        selectedTrack.width
    }
    val targetSelectedLeft = if (barWidthPx != null && selectedTrack.width >= barWidthPx) {
        selectedTrack.left + (selectedTrack.width - barWidthPx) / 2f
    } else {
        selectedTrack.left
    }

    val selectedLeft by animateFloatAsState(
        targetValue = targetSelectedLeft,
        animationSpec = tween(NaiveTabsBarDurationMillis, easing = NaiveTabsEasing),
        label = "lineTabSelectedLeft",
    )
    val selectedWidth by animateFloatAsState(
        targetValue = if (replayIndicator) 0f else targetSelectedWidth,
        animationSpec = tween(NaiveTabsBarDurationMillis, easing = NaiveTabsEasing),
        label = "lineTabSelectedWidth",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(lineTabsNavHeight(size, barStyle))
            .clipToBounds()
            .onPointerEvent(PointerEventType.Exit) { hoverIndex = null },
    ) {
        if (!barStyle) {
            Box(
                modifier = Modifier
                    .then(if (indicatorAtTop) Modifier.align(Alignment.TopStart) else Modifier.align(Alignment.BottomStart))
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.border),
            )
        }

        if (selectedWidth > 0f) {
            Box(
                modifier = Modifier
                    .then(if (indicatorAtTop) Modifier.align(Alignment.TopStart) else Modifier.align(Alignment.BottomStart))
                    .offset(x = with(density) { (selectedLeft - scrollState.value).toDp() })
                    .width(with(density) { selectedWidth.toDp() })
                    .height(2.dp)
                    .background(
                        if (selectedDisabled) palette.textDisabled else tabsTokens.lineSelectedIndicator,
                        RoundedCornerShape(if (barStyle) 1.dp else 0.dp),
                    ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { viewportWidth = it.width.toFloat() }
                .then(if (useFlexJustify) Modifier else Modifier.horizontalScroll(scrollState))
                .onPointerEvent(PointerEventType.Scroll) { event ->
                    if (useFlexJustify) return@onPointerEvent
                    val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    if (deltaY != 0f) {
                        scrollState.dispatchRawDelta(deltaY * 56f)
                        event.changes.forEach { it.consume() }
                    }
                },
            horizontalArrangement = horizontalTabArrangement(fullWidth, justifyContent, 36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!useFlexJustify && tabsPadding > 0.dp) {
                Box(modifier = Modifier.width(tabsPadding).height(lineTabsNavHeight(size, barStyle)))
            }
            items.forEachIndexed { index, label ->
                val disabled = index in disabledIndices
                val active = selectedIndex == index
                val hovered = !disabled && hoverIndex == index
                val textColor by animateColorAsState(
                    targetValue = when {
                        disabled -> palette.textDisabled
                        active -> palette.primary
                        hovered -> palette.primary
                        else -> palette.text
                    },
                    animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
                    label = "lineTabText-$index",
                )

                Box(
                    modifier = Modifier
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
                                requestChangeIndex(index)
                            }
                        }
                        .clickable(
                            enabled = !disabled && trigger == NativeTabsTrigger.Click,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            requestChangeIndex(index)
                        }
                        .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                        .clip(RoundedCornerShape(metrics.radius))
                        .background(Color.Transparent, RoundedCornerShape(metrics.radius))
                        .then(tabModifier)
                        .padding(horizontal = 0.dp, vertical = lineTabVerticalPadding(size, barStyle)),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeTabLabel(
                            index = index,
                            label = label,
                            active = active,
                            disabled = disabled,
                            color = textColor,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            fontSize = metrics.fontSize,
                            tabContent = tabContent,
                        )
                        val canClose = closable && onClose != null && !disabled &&
                            (closableIndices == null || index in closableIndices)
                        if (canClose) {
                            TabCloseButton(onClick = { onClose(index) })
                        }
                    }
                }
            }
            if (addable) {
                TabAddButton(
                    onAdd = onAdd,
                    size = size,
                    enabled = !addableDisabled,
                    modifier = addTabModifier,
                )
            }
            if (!useFlexJustify && tabsPadding > 0.dp) {
                Box(modifier = Modifier.width(tabsPadding).height(lineTabsNavHeight(size, barStyle)))
            }
        }
        if (showStartShadow) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(NaiveTabsScrollShadowSize)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Black.copy(alpha = NaiveTabsScrollShadowAlpha), Color.Transparent),
                        ),
                    ),
            )
        }
        if (showEndShadow) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(NaiveTabsScrollShadowSize)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = NaiveTabsScrollShadowAlpha)),
                        ),
                    ),
            )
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
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    addable: Boolean,
    addableDisabled: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    closableIndices: Set<Int>?,
    onClose: ((Int) -> Unit)?,
    tabModifier: Modifier,
    addTabModifier: Modifier,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val metrics = tabsMetrics(size)
    val tabHeight = segmentTabHeight(size)
    val density = LocalDensity.current
    val requestChangeIndex = rememberTabChangeRequester(
        currentIndex = selectedIndex,
        items = items,
        disabledIndices = disabledIndices,
        beforeChange = beforeChange,
        onSelectedChange = onSelectedChange,
    )
    var trackWidth by remember { mutableStateOf(0f) }
    val gapPx = 0f
    val safeInsetPx = with(density) { 1.dp.toPx() }

    val itemWidth = remember(trackWidth, items.size) {
        if (items.isEmpty()) 0f else ((trackWidth - gapPx * (items.size - 1)) / items.size).coerceAtLeast(0f)
    }
    val hasSelectedItem = selectedIndex in items.indices
    val pillLeft by animateFloatAsState(
        targetValue = if (!hasSelectedItem) 0f else selectedIndex * (itemWidth + gapPx) + safeInsetPx,
        animationSpec = tween(motion.durationMid, easing = NaiveTabsEasing),
        label = "segmentTabPillLeft",
    )
    val pillWidth = if (hasSelectedItem) (itemWidth - safeInsetPx * 2f).coerceAtLeast(0f) else 0f

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(tabsTokens.segmentTrackBackground, RoundedCornerShape(metrics.radius))
                .padding(3.dp),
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
                            .height(tabHeight)
                            .shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(metrics.radius),
                                clip = false,
                                ambientColor = Color.Black.copy(alpha = 0.04f),
                                spotColor = Color.Black.copy(alpha = 0.08f),
                            )
                            .background(tabsTokens.segmentPillBackground, RoundedCornerShape(metrics.radius))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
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
                                .height(tabHeight)
                                .clip(RoundedCornerShape(metrics.radius))
                                .then(tabModifier)
                                .clickable(
                                    enabled = !disabled && trigger == NativeTabsTrigger.Click,
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) {
                                    requestChangeIndex(index)
                                }
                                .onPointerEvent(PointerEventType.Enter) {
                                    if (!disabled && trigger == NativeTabsTrigger.Hover) {
                                        requestChangeIndex(index)
                                    }
                                }
                                .pointerHoverIcon(nativeClickablePointerIcon(!disabled)),
                            contentAlignment = Alignment.Center,
                        ) {
                            NativeTabLabel(
                                index = index,
                                label = label,
                                active = active,
                                disabled = disabled,
                                color = textColor,
                                fontSize = metrics.fontSize,
                                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                                tabContent = tabContent,
                            )
                        }
                    }
                }
            }
        }

        if (addable) {
            TabAddButton(
                onAdd = onAdd,
                size = size,
                modifier = addTabModifier,
                square = true,
                enabled = !addableDisabled,
            )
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
    position: NativeTabsPosition,
    disabledIndices: Set<Int>,
    fullWidth: Boolean,
    trigger: NativeTabsTrigger,
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    addable: Boolean,
    addableDisabled: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    closableIndices: Set<Int>?,
    onClose: ((Int) -> Unit)?,
    autoScrollToSelected: Boolean,
    autoScrollToEndOnAdd: Boolean,
    tabMinWidth: Dp?,
    tabsPadding: Dp,
    tabModifier: Modifier,
    addTabModifier: Modifier,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = tabsMetrics(size)
    val tabHeight = cardTabHeight(size)
    val horizontalPadding = cardTabHorizontalPadding(size)
    val tabShape = horizontalCardTabShape(position, metrics.radius)
    val tabBorderColor = if (palette.isDark) Color(0x17FFFFFF) else Color(0xFFEFEFF5)
    val tabBackgroundColor = if (palette.isDark) Color(0x0AFFFFFF) else Color(0xFFF7F7FA)
    val baselineAlignment = if (position == NativeTabsPosition.Bottom) Alignment.TopStart else Alignment.BottomStart
    val tabsAlignment = if (position == NativeTabsPosition.Bottom) Alignment.Top else Alignment.Bottom
    val activeCoverAlignment = if (position == NativeTabsPosition.Bottom) Alignment.TopCenter else Alignment.BottomCenter
    val scrollState = rememberScrollState()
    val tracks = remember(items) { mutableStateMapOf<Int, NativeTabTrack>() }
    val requestChangeIndex = rememberTabChangeRequester(
        currentIndex = selectedIndex,
        items = items,
        disabledIndices = disabledIndices,
        beforeChange = beforeChange,
        onSelectedChange = onSelectedChange,
    )
    var viewportWidth by remember { mutableStateOf(0f) }
    var previousItemsCount by remember { mutableStateOf(items.size) }
    val addFixed = addable && scrollState.maxValue > 0
    val showStartShadow = scrollState.value > 0
    val showEndShadow = scrollState.maxValue > 0 && scrollState.value < scrollState.maxValue

    LaunchedEffect(selectedIndex, items, autoScrollToSelected, viewportWidth) {
        if (!autoScrollToSelected) return@LaunchedEffect
        if (selectedIndex !in items.indices || viewportWidth <= 0f) return@LaunchedEffect
        var track = tracks[selectedIndex]
        repeat(3) {
            if (track != null) return@repeat
            withFrameNanos { }
            track = tracks[selectedIndex]
        }
        val selectedTrack = track ?: return@LaunchedEffect
        val current = scrollState.value.toFloat()
        val padding = 8f
        val tabStart = selectedTrack.left
        val tabEnd = selectedTrack.left + selectedTrack.width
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
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = tabsAlignment,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .align(baselineAlignment)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(tabBorderColor),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .onSizeChanged { viewportWidth = it.width.toFloat() }
                    .onPointerEvent(PointerEventType.Scroll) { event ->
                        val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                        if (deltaY != 0f) {
                            scrollState.dispatchRawDelta(deltaY * 56f)
                            event.changes.forEach { it.consume() }
                        }
                    },
                horizontalArrangement = if (fullWidth) Arrangement.spacedBy(0.dp) else Arrangement.spacedBy(4.dp),
                verticalAlignment = tabsAlignment,
            ) {
                if (tabsPadding > 0.dp) {
                    TabsNavAffix(
                        modifier = Modifier
                            .width(tabsPadding)
                            .height(tabHeight),
                        edge = if (position == NativeTabsPosition.Bottom) TabsNavEdge.Top else TabsNavEdge.Bottom,
                    ) {}
                }
                items.forEachIndexed { index, label ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val disabled = index in disabledIndices
                    val active = selectedIndex == index
                    val canClose = closable && onClose != null && !disabled &&
                        (closableIndices == null || index in closableIndices)
                    val background = if (active) Color.Transparent else tabBackgroundColor
                    val foreground = when {
                        disabled -> palette.textDisabled
                        active -> palette.primary
                        else -> palette.text
                    }

                    Box(
                        modifier = Modifier
                            .then(if (fullWidth) Modifier.weight(1f) else Modifier)
                            .then(if (tabMinWidth != null) Modifier.widthIn(min = tabMinWidth) else Modifier)
                            .then(tabModifier)
                            .onGloballyPositioned { coordinates ->
                                tracks[index] = NativeTabTrack(
                                    left = coordinates.positionInParent().x,
                                    width = coordinates.size.width.toFloat(),
                                )
                            }
                            .height(tabHeight)
                            .clip(tabShape)
                            .background(background, tabShape)
                            .border(1.dp, tabBorderColor, tabShape)
                            .clickable(
                                enabled = !disabled && trigger == NativeTabsTrigger.Click,
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                requestChangeIndex(index)
                            }
                            .onPointerEvent(PointerEventType.Enter) {
                                if (!disabled && trigger == NativeTabsTrigger.Hover) {
                                    requestChangeIndex(index)
                                }
                            }
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (active) {
                            Box(
                                modifier = Modifier
                                    .align(activeCoverAlignment)
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(palette.card),
                            )
                        }
                        Row(
                            modifier = (if (fullWidth || canClose) Modifier.fillMaxWidth() else Modifier)
                                .padding(
                                    start = horizontalPadding,
                                    end = if (canClose) 8.dp else horizontalPadding,
                                ),
                            horizontalArrangement = if (canClose) {
                                Arrangement.SpaceBetween
                            } else {
                                Arrangement.Center
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeTabLabel(
                                index = index,
                                label = label,
                                active = active,
                                disabled = disabled,
                                color = foreground,
                                fontSize = metrics.fontSize,
                                fontWeight = FontWeight.Normal,
                                tabContent = tabContent,
                            )
                            if (canClose) {
                                TabCloseButton(
                                    onClick = { onClose(index) },
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                        }
                    }
                }
                if (addable && !addFixed) {
                    if (items.isNotEmpty()) {
                        TabsNavAffix(
                            modifier = Modifier
                                .width(4.dp)
                                .height(tabHeight),
                            edge = if (position == NativeTabsPosition.Bottom) TabsNavEdge.Top else TabsNavEdge.Bottom,
                        ) {}
                    }
                    TabAddButton(
                        onAdd = onAdd,
                        size = size,
                        modifier = addTabModifier,
                        square = true,
                        enabled = !addableDisabled,
                        height = tabHeight,
                        shape = tabShape,
                    )
                }
                if (tabsPadding > 0.dp) {
                    TabsNavAffix(
                        modifier = Modifier
                            .width(tabsPadding)
                            .height(tabHeight),
                        edge = if (position == NativeTabsPosition.Bottom) TabsNavEdge.Top else TabsNavEdge.Bottom,
                    ) {}
                }
            }
            if (showStartShadow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(NaiveTabsScrollShadowSize)
                        .height(tabHeight)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = NaiveTabsScrollShadowAlpha), Color.Transparent),
                            ),
                        ),
                )
            }
            if (showEndShadow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(NaiveTabsScrollShadowSize)
                        .height(tabHeight)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = NaiveTabsScrollShadowAlpha)),
                            ),
                        ),
                )
            }
        }
        if (addFixed) {
            TabsNavAffix(
                modifier = Modifier
                    .width(4.dp)
                    .height(tabHeight),
                edge = if (position == NativeTabsPosition.Bottom) TabsNavEdge.Top else TabsNavEdge.Bottom,
            ) {}
            TabAddButton(
                onAdd = onAdd,
                size = size,
                modifier = addTabModifier,
                square = true,
                enabled = !addableDisabled,
                height = tabHeight,
                shape = tabShape,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TabCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val color by animateColorAsState(
        targetValue = when {
            pressed -> if (palette.isDark) Color.White.copy(alpha = 0.52f) else Color(0xFF595959)
            hovered -> if (palette.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF262626)
            else -> if (palette.isDark) Color.White.copy(alpha = 0.52f) else Color(0xFF595959)
        },
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabCloseColor",
    )
    val background by animateColorAsState(
        targetValue = when {
            pressed -> if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f)
            hovered -> if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f)
            else -> Color.Transparent
        },
        animationSpec = tween(motion.durationFast, easing = NaiveTabsEasing),
        label = "tabCloseBackground",
    )
    Canvas(
        modifier = modifier
            .size(18.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(background, RoundedCornerShape(3.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand),
    ) {
        val iconSize = size.minDimension * 14f / 18f
        val iconStart = (size.minDimension - iconSize) / 2f
        val iconEnd = iconStart + iconSize
        val pathInset = iconSize * 2f / 12f
        val start = iconStart + pathInset
        val end = iconEnd - pathInset
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(start, start),
            end = androidx.compose.ui.geometry.Offset(end, end),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(end, start),
            end = androidx.compose.ui.geometry.Offset(start, end),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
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
    beforeChange: (suspend (nextIndex: Int, currentIndex: Int) -> Boolean)?,
    addable: Boolean,
    addableDisabled: Boolean,
    onAdd: (() -> Unit)?,
    closable: Boolean,
    closableIndices: Set<Int>?,
    onClose: ((Int) -> Unit)?,
    autoScrollToSelected: Boolean,
    autoScrollToEndOnAdd: Boolean,
    barWidth: Dp?,
    tabsPadding: Dp,
    tabModifier: Modifier,
    addTabModifier: Modifier,
    tabContent: (@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?,
    prefix: (@Composable () -> Unit)?,
    suffix: (@Composable () -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val tabsTokens = NativeThemeDefaults.semantic.tabs
    val metrics = tabsMetrics(size)
    val tabHeight = if (type == NativeTabsType.Card) cardTabHeight(size) else metrics.itemHeight
    val navWidth = if (type == NativeTabsType.Card) 112.dp else 132.dp
    val cardShape = verticalCardTabShape(position, metrics.radius)
    val activeCoverAlignment = if (position == NativeTabsPosition.Right) Alignment.CenterStart else Alignment.CenterEnd
    val indicatorAlignment = if (position == NativeTabsPosition.Left) Alignment.CenterEnd else Alignment.CenterStart
    val baselineAlignment = if (position == NativeTabsPosition.Left) Alignment.CenterEnd else Alignment.CenterStart
    val affixEdge = when {
        type == NativeTabsType.Line && position == NativeTabsPosition.Left -> TabsNavEdge.End
        type == NativeTabsType.Line -> TabsNavEdge.Start
        type == NativeTabsType.Card && position == NativeTabsPosition.Left -> TabsNavEdge.End
        type == NativeTabsType.Card -> TabsNavEdge.Start
        else -> null
    }
    val (affixVerticalPadding, affixHorizontalPadding) = verticalTabsPadding(type, size)
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val tracks = remember(items) { mutableStateMapOf<Int, NativeTabVerticalTrack>() }
    var previousItemsCount by remember { mutableIntStateOf(items.size) }
    val addFixed = addable && scrollState.maxValue > 0
    val showStartShadow = scrollState.value > 0
    val showEndShadow = scrollState.maxValue > 0 && scrollState.value < scrollState.maxValue
    val requestChangeIndex = rememberTabChangeRequester(
        currentIndex = selectedIndex,
        items = items,
        disabledIndices = disabledIndices,
        beforeChange = beforeChange,
        onSelectedChange = onSelectedChange,
    )
    LaunchedEffect(selectedIndex, items, autoScrollToSelected) {
        if (!autoScrollToSelected) return@LaunchedEffect
        if (selectedIndex !in items.indices) return@LaunchedEffect
        var track = tracks[selectedIndex]
        repeat(3) {
            if (track != null) return@repeat
            withFrameNanos { }
            track = tracks[selectedIndex]
        }
        val selectedTrack = track ?: return@LaunchedEffect
        val current = scrollState.value.toFloat()
        val viewportHeight = scrollState.viewportSize.toFloat()
        if (viewportHeight <= 0f) return@LaunchedEffect
        val padding = 8f
        val tabStart = selectedTrack.top
        val tabEnd = selectedTrack.top + selectedTrack.height
        val viewStart = current
        val viewEnd = current + viewportHeight
        val target = when {
            tabStart < viewStart + padding -> (tabStart - padding).coerceAtLeast(0f)
            tabEnd > viewEnd - padding -> (tabEnd - viewportHeight + padding).coerceAtLeast(0f)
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
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }
    val selectedTrack = tracks[selectedIndex]
    val selectedTop by animateFloatAsState(
        targetValue = (selectedTrack?.top ?: 0f) - scrollState.value,
        animationSpec = tween(NaiveTabsBarDurationMillis, easing = NaiveTabsEasing),
        label = "verticalTabSelectedTop",
    )
    val selectedHeightTarget = selectedTrack?.height ?: 0f
    val selectedHeight by animateFloatAsState(
        targetValue = selectedHeightTarget,
        animationSpec = tween(NaiveTabsBarDurationMillis, easing = NaiveTabsEasing),
        label = "verticalTabSelectedHeight",
    )

    Column(
        modifier = modifier
            .width(navWidth),
    ) {
        if (prefix != null) {
            TabsNavAffix(
                modifier = Modifier.fillMaxWidth(),
                edge = affixEdge,
                contentPadding = Modifier.padding(
                    horizontal = affixHorizontalPadding,
                    vertical = affixVerticalPadding,
                ),
            ) {
                prefix()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds(),
        ) {
            if (type == NativeTabsType.Line || type == NativeTabsType.Card) {
                Box(
                    modifier = Modifier
                        .align(baselineAlignment)
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(palette.border),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(if (type == NativeTabsType.Card) 4.dp else 8.dp),
            ) {
                if (tabsPadding > 0.dp) {
                    TabsNavAffix(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tabsPadding),
                        edge = affixEdge,
                    ) {}
                }
                items.forEachIndexed { index, label ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val hoveredRaw by interactionSource.collectIsHoveredAsState()
                    val disabled = index in disabledIndices
                    val hovered = hoveredRaw && !disabled
                    val active = selectedIndex == index
                    val canClose = closable && onClose != null && !disabled &&
                        (closableIndices == null || index in closableIndices)

                    val background = when (type) {
                        NativeTabsType.Bar -> Color.Transparent
                        NativeTabsType.Line -> Color.Transparent
                        NativeTabsType.Segment -> if (active) tabsTokens.segmentPillBackground else if (hovered) tabsTokens.segmentHoverBackground else Color.Transparent
                        NativeTabsType.Card -> if (active) palette.card else palette.cardAlt
                    }
                    val foreground = when {
                        disabled -> palette.textDisabled
                        active -> palette.primary
                        hovered -> palette.primary
                        else -> palette.text
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tabHeight)
                            .then(tabModifier)
                            .onGloballyPositioned { coordinates ->
                                tracks[index] = NativeTabVerticalTrack(
                                    top = coordinates.positionInParent().y,
                                    height = coordinates.size.height.toFloat(),
                                )
                            }
                            .clip(if (type == NativeTabsType.Card) cardShape else RoundedCornerShape(metrics.radius))
                            .background(background, if (type == NativeTabsType.Card) cardShape else RoundedCornerShape(metrics.radius))
                            .then(
                                if (type == NativeTabsType.Card) Modifier.border(
                                    1.dp,
                                    palette.border,
                                    cardShape
                                ) else Modifier
                            )
                            .clickable(
                                enabled = !disabled && trigger == NativeTabsTrigger.Click,
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                requestChangeIndex(index)
                            }
                            .onPointerEvent(PointerEventType.Enter) {
                                if (!disabled && trigger == NativeTabsTrigger.Hover) {
                                    requestChangeIndex(index)
                                }
                            }
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (type == NativeTabsType.Card && active) {
                            Box(
                                modifier = Modifier
                                    .then(if (activeCoverAlignment == Alignment.CenterStart) Modifier.align(Alignment.CenterStart) else Modifier.align(Alignment.CenterEnd))
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(palette.card),
                            )
                        }
                        Row(
                            modifier = (if (canClose) Modifier.fillMaxWidth() else Modifier)
                                .padding(
                                    start = affixHorizontalPadding,
                                    end = if (canClose) 8.dp else affixHorizontalPadding,
                                ),
                            horizontalArrangement = if (canClose) {
                                Arrangement.SpaceBetween
                            } else {
                                Arrangement.Center
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeTabLabel(
                                index = index,
                                label = label,
                                active = active,
                                disabled = disabled,
                                color = foreground,
                                fontSize = metrics.fontSize,
                                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                                tabContent = tabContent,
                            )
                            if (canClose) {
                                TabCloseButton(
                                    onClick = { onClose(index) },
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                        }
                    }
                }
                if (addable && !addFixed) {
                    if (items.isNotEmpty()) {
                        TabsNavAffix(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            edge = affixEdge,
                        ) {}
                    }
                    TabAddButton(
                        onAdd = onAdd,
                        size = size,
                        modifier = addTabModifier,
                        square = true,
                        fullWidth = true,
                        enabled = !addableDisabled,
                        height = tabHeight,
                        shape = cardShape,
                    )
                }
                if (tabsPadding > 0.dp) {
                    TabsNavAffix(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tabsPadding),
                        edge = affixEdge,
                    ) {}
                }
            }
            if ((type == NativeTabsType.Line || type == NativeTabsType.Bar) && selectedTrack != null && selectedHeight > 0f) {
                val heightDp = with(density) {
                    val limitedHeight = barWidth?.toPx()?.takeIf { it <= selectedHeight }
                    (limitedHeight ?: selectedHeight).toDp()
                }
                val topDp = with(density) {
                    val limitedHeight = barWidth?.toPx()?.takeIf { it <= selectedHeight }
                    val centeredOffset = if (limitedHeight != null) (selectedHeight - limitedHeight) / 2f else 0f
                    (selectedTop + centeredOffset).toDp()
                }
                Box(
                    modifier = Modifier
                        .align(if (indicatorAlignment == Alignment.CenterEnd) Alignment.TopEnd else Alignment.TopStart)
                        .offset(y = topDp)
                        .width(2.dp)
                        .height(heightDp)
                        .background(tabsTokens.lineSelectedIndicator),
                )
            }
            if (showStartShadow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(NaiveTabsScrollShadowSize)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = NaiveTabsScrollShadowAlpha), Color.Transparent),
                            ),
                        ),
                )
            }
            if (showEndShadow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(NaiveTabsScrollShadowSize)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = NaiveTabsScrollShadowAlpha)),
                            ),
                        ),
                )
            }
        }

        if (addFixed) {
            TabsNavAffix(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                edge = affixEdge,
            ) {}
            TabAddButton(
                onAdd = onAdd,
                size = size,
                modifier = addTabModifier,
                square = true,
                fullWidth = true,
                enabled = !addableDisabled,
                height = tabHeight,
                shape = cardShape,
            )
        }
        if (suffix != null) {
            TabsNavAffix(
                modifier = Modifier.fillMaxWidth(),
                edge = affixEdge,
                contentPadding = Modifier.padding(
                    horizontal = affixHorizontalPadding,
                    vertical = affixVerticalPadding,
                ),
            ) {
                suffix()
            }
        }
    }
}
