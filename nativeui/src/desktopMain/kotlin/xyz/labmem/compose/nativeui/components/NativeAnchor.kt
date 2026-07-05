package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.theme.NativeAnchorTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.roundToInt

private val NativeAnchorEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * Anchor 的展示类型。Rail 对应 Naive 默认侧边轨道，Block 对应块状活动背景。
 *
 * @author ltty
 */
enum class NativeAnchorType {
    Rail,
    Block,
}

/**
 * Anchor 链接数据。Compose 中用 [children] 表达 Naive AnchorLink 的默认 slot 嵌套。
 *
 * @author ltty
 */
@Immutable
data class NativeAnchorLinkSpec(
    val title: String? = null,
    val href: String? = null,
    val titleContent: (@Composable () -> Unit)? = null,
    val children: List<NativeAnchorLinkSpec> = emptyList(),
)

/**
 * Anchor DSL scope，用 `link(...)` 声明层级链接。
 *
 * @author ltty
 */
class NativeAnchorScope internal constructor() {
    internal val links = mutableListOf<NativeAnchorLinkSpec>()

    fun link(
        title: String,
        href: String,
        children: NativeAnchorScope.() -> Unit = {},
    ) {
        val childScope = NativeAnchorScope().apply(children)
        links += NativeAnchorLinkSpec(title = title, href = href, children = childScope.links)
    }

    fun link(
        href: String,
        titleContent: @Composable () -> Unit,
        children: NativeAnchorScope.() -> Unit = {},
    ) {
        val childScope = NativeAnchorScope().apply(children)
        links += NativeAnchorLinkSpec(href = href, titleContent = titleContent, children = childScope.links)
    }
}

/**
 * Anchor 的命令式控制器，对应 Naive AnchorInst.scrollTo。
 *
 * @author ltty
 */
@Stable
class NativeAnchorController internal constructor() {
    internal var scrollToAction: ((String) -> Unit)? = null

    fun scrollTo(href: String) {
        scrollToAction?.invoke(nativeAnchorNormalizeHref(href))
    }
}

@Composable
fun rememberNativeAnchorController(): NativeAnchorController = remember { NativeAnchorController() }

/**
 * Anchor 状态，持有滚动容器 [ScrollState]、注册目标和当前 active href。
 *
 * Compose Desktop 没有浏览器 hash / document.getElementById，目标需要通过 [NativeAnchorTarget] 显式注册。
 * @author ltty
 */
@Stable
class NativeAnchorState internal constructor(
    val scrollState: ScrollState,
) {
    internal var viewportBounds by mutableStateOf<Rect?>(null)
    internal var contentCoordinates by mutableStateOf<LayoutCoordinates?>(null)
    internal var scrollSignal by mutableIntStateOf(0)
    internal var skipScrollHandling by mutableStateOf(false)
    internal var lockedActiveHref by mutableStateOf<String?>(null)
    internal var lockedActiveScrollTop by mutableStateOf<Int?>(null)
    /** 滚动解析出的当前高亮 href；页面滚动会更新它。 */
    var activeHref by mutableStateOf<String?>(null)
        internal set
    /** 最近一次由 AnchorLink 点击产生的 target href；滚动和 controller.scrollTo 不会更新它。 */
    var targetedHref by mutableStateOf<String?>(null)
        internal set
    internal val targetMap = mutableStateMapOf<String, NativeAnchorTargetInfo>()
}

/** 创建 Anchor 状态；传入的 [scrollState] 必须和滚动容器使用的是同一个实例。 */
@Composable
fun rememberNativeAnchorState(
    scrollState: ScrollState = rememberScrollState(),
): NativeAnchorState = remember(scrollState) { NativeAnchorState(scrollState) }

/**
 * 把 Anchor 接到已经存在的 [NativeScrollbar] 内容上。
 *
 * 这相当于 Naive Anchor 的 `listen-to` / `offset-target` 场景：滚动容器由外部拥有，Host 只负责
 * 向 [NativeAnchorTarget] 提供内容坐标和视口边界。
 */
@Composable
fun NativeAnchorHost(
    state: NativeAnchorState,
    modifier: Modifier = Modifier,
    additionalStates: List<NativeAnchorState> = emptyList(),
    content: @Composable BoxScope.() -> Unit,
) {
    val states = remember(state, additionalStates) { listOf(state) + additionalStates }
    val viewportBounds = LocalNativeLazyViewportBounds.current
    val scrollTops = states.map { it.scrollState.value }

    SideEffect {
        states.forEachIndexed { index, anchorState ->
            anchorState.viewportBounds = viewportBounds
            anchorState.scrollSignal = scrollTops.getOrElse(index) { anchorState.scrollState.value }
        }
    }

    ProvideNativeAnchorStates(states) {
        Box(
            modifier = modifier.onGloballyPositioned { coordinates ->
                states.forEach { it.contentCoordinates = coordinates }
            },
            content = content,
        )
    }
}

/**
 * Anchor 推荐滚动容器。
 *
 * 它内部使用 [NativeScrollbar]，并向 [NativeAnchorTarget] 提供 viewport bounds 和滚动信号。
 */
@Composable
fun NativeAnchorViewport(
    state: NativeAnchorState,
    modifier: Modifier = Modifier,
    xScrollable: Boolean = false,
    trigger: NativeScrollbarTrigger = NativeScrollbarTrigger.None,
    contentPadding: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    LaunchedEffect(state.scrollState.value) {
        state.scrollSignal = state.scrollState.value
    }
    ProvideNativeAnchorState(state) {
        NativeScrollbar(
            modifier = modifier.onGloballyPositioned { state.viewportBounds = it.boundsInWindow() },
            state = rememberNativeScrollbarState(verticalScrollState = state.scrollState),
            xScrollable = xScrollable,
            trigger = trigger,
            contentPadding = contentPadding,
        ) {
            Box(
                modifier = Modifier.onGloballyPositioned { state.contentCoordinates = it },
                content = content,
            )
        }
    }
}

/** 注册一个可被 Anchor 激活和滚动到的位置，id 会和 `#id` 形式的 href 互相匹配。 */
@Composable
fun NativeAnchorTarget(
    id: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val states = LocalNativeAnchorStates.current
    var targetCoordinates by remember(id) { mutableStateOf<LayoutCoordinates?>(null) }
    val normalizedHref = remember(id) { nativeAnchorNormalizeHref(id) }
    val contentCoordinates = states.map { it.contentCoordinates }
    val scrollSignals = states.map { it.scrollSignal }

    DisposableEffect(states, normalizedHref) {
        onDispose { states.forEach { it.targetMap.remove(normalizedHref) } }
    }

    LaunchedEffect(states, normalizedHref, targetCoordinates, contentCoordinates, scrollSignals) {
        val target = targetCoordinates?.takeIf { it.isAttached } ?: return@LaunchedEffect
        states.forEach { currentState ->
            val content = currentState.contentCoordinates?.takeIf { it.isAttached } ?: return@forEach
            val targetTopInContent = content.localPositionOf(target, Offset.Zero).y
            currentState.targetMap[normalizedHref] = nativeAnchorTargetInfoFromContentPosition(
                href = normalizedHref,
                targetTopInContent = targetTopInContent,
                targetHeight = target.size.height.toFloat(),
                currentScrollTop = currentState.scrollState.value,
            )
        }
    }

    Box(
        modifier = modifier.onGloballyPositioned { targetCoordinates = it },
        content = content,
    )
}

/**
 * Anchor 列表式入口。
 *
 * [affix] 为 true 时会复用 [NativeAffix]，并用 [state] 中的同一个 scrollState 作为监听目标。
 */
@Composable
fun NativeAnchor(
    state: NativeAnchorState,
    modifier: Modifier = Modifier,
    type: NativeAnchorType = NativeAnchorType.Rail,
    showRail: Boolean = true,
    showBackground: Boolean = true,
    bound: Dp = 12.dp,
    ignoreGap: Boolean = false,
    internalScrollable: Boolean = false,
    maxHeight: Dp? = null,
    affix: Boolean = false,
    top: Dp? = null,
    bottom: Dp? = null,
    triggerTop: Dp? = null,
    triggerBottom: Dp? = null,
    position: NativeAffixPosition = NativeAffixPosition.Fixed,
    controller: NativeAnchorController? = null,
    links: List<NativeAnchorLinkSpec>,
) {
    NativeAnchorControllerBinding(controller = controller, state = state)
    val lazyScrollSignalHolder = remember { NativeLazyScrollSignalHolder() }
    LaunchedEffect(state.scrollSignal) {
        lazyScrollSignalHolder.value = state.scrollSignal
    }
    ProvideNativeAnchorState(state) {
        if (affix) {
            CompositionLocalProvider(
                LocalNativeLazyViewportBounds provides state.viewportBounds,
                LocalNativeLazyScrollSignal provides lazyScrollSignalHolder,
            ) {
                NativeAffix(
                    scrollState = state.scrollState,
                    modifier = modifier,
                    top = top,
                    bottom = bottom,
                    triggerTop = triggerTop,
                    triggerBottom = triggerBottom,
                    position = position,
                ) {
                    NativeAnchorBody(
                        state = state,
                        type = type,
                        showRail = showRail,
                        showBackground = showBackground,
                        bound = bound,
                        ignoreGap = ignoreGap,
                        internalScrollable = internalScrollable,
                        maxHeight = maxHeight,
                        links = links,
                    )
                }
            }
        } else {
            NativeAnchorBody(
                state = state,
                type = type,
                showRail = showRail,
                showBackground = showBackground,
                bound = bound,
                ignoreGap = ignoreGap,
                internalScrollable = internalScrollable,
                maxHeight = maxHeight,
                links = links,
                modifier = modifier,
            )
        }
    }
}

/** Anchor DSL 入口。 */
@Composable
fun NativeAnchor(
    state: NativeAnchorState,
    modifier: Modifier = Modifier,
    type: NativeAnchorType = NativeAnchorType.Rail,
    showRail: Boolean = true,
    showBackground: Boolean = true,
    bound: Dp = 12.dp,
    ignoreGap: Boolean = false,
    internalScrollable: Boolean = false,
    maxHeight: Dp? = null,
    affix: Boolean = false,
    top: Dp? = null,
    bottom: Dp? = null,
    triggerTop: Dp? = null,
    triggerBottom: Dp? = null,
    position: NativeAffixPosition = NativeAffixPosition.Fixed,
    controller: NativeAnchorController? = null,
    content: NativeAnchorScope.() -> Unit,
) {
    val scope = NativeAnchorScope().apply(content)
    NativeAnchor(
        state = state,
        modifier = modifier,
        type = type,
        showRail = showRail,
        showBackground = showBackground,
        bound = bound,
        ignoreGap = ignoreGap,
        internalScrollable = internalScrollable,
        maxHeight = maxHeight,
        affix = affix,
        top = top,
        bottom = bottom,
        triggerTop = triggerTop,
        triggerBottom = triggerBottom,
        position = position,
        controller = controller,
        links = scope.links,
    )
}

@Composable
private fun NativeAnchorControllerBinding(controller: NativeAnchorController?, state: NativeAnchorState) {
    val scope = rememberCoroutineScope()
    DisposableEffect(controller, state) {
        if (controller != null) {
            controller.scrollToAction = { href ->
                state.scrollToAnchorHref(scope = scope, href = href, updateTargetedHref = false)
            }
        }
        onDispose {
            if (controller != null && controller.scrollToAction != null) {
                controller.scrollToAction = null
            }
        }
    }
}

@Composable
private fun NativeAnchorBody(
    state: NativeAnchorState,
    type: NativeAnchorType,
    showRail: Boolean,
    showBackground: Boolean,
    bound: Dp,
    ignoreGap: Boolean,
    internalScrollable: Boolean,
    maxHeight: Dp?,
    links: List<NativeAnchorLinkSpec>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.anchor
    val motion = NativeThemeDefaults.motion
    val hrefs = remember(links) { links.flatMap { it.flattenHrefs() } }
    val boundPx = with(density) { bound.toPx() }
    var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var linkColumnHeightPx by remember { mutableIntStateOf(0) }
    val titleCoordinatesMap = remember { mutableStateMapOf<String, LayoutCoordinates>() }
    val titleMetrics = remember(state.activeHref, rootCoordinates, titleCoordinatesMap.toMap(), density, tokens) {
        val root = rootCoordinates?.takeIf { it.isAttached } ?: return@remember null
        val title = state.activeHref?.let { titleCoordinatesMap[it] }?.takeIf { it.isAttached } ?: return@remember null
        val titlePosition = root.localPositionOf(title, Offset.Zero)
        val backgroundStart = with(density) { tokens.railWidth.toPx() / 2f }
        NativeAnchorTitleMetrics(
            top = with(density) { titlePosition.y.toDp() },
            height = with(density) { title.size.height.toDp() },
            width = with(density) { (titlePosition.x + title.size.width - backgroundStart).coerceAtLeast(0f).toDp() },
        )
    }
    val onTitleCoordinates: (String, LayoutCoordinates) -> Unit = { href, coordinates ->
        titleCoordinatesMap[href] = coordinates
    }

    LaunchedEffect(state.scrollSignal, state.targetMap.toMap(), hrefs, boundPx, ignoreGap) {
        if (state.skipScrollHandling) return@LaunchedEffect
        val lockedHref = state.lockedActiveHref
        val lockedScrollTop = state.lockedActiveScrollTop
        val currentScrollTop = state.scrollState.value
        if (
            lockedHref != null &&
            lockedScrollTop == currentScrollTop &&
            state.targetMap.containsKey(lockedHref)
        ) {
            state.activeHref = lockedHref
            return@LaunchedEffect
        }
        if (lockedHref != null && lockedScrollTop != currentScrollTop) {
            state.lockedActiveHref = null
            state.lockedActiveScrollTop = null
        }
        state.activeHref = nativeAnchorResolveActiveHref(
            targets = hrefs.mapNotNull { state.targetMap[it] },
            currentActiveHref = state.activeHref,
            boundPx = boundPx,
            ignoreGap = ignoreGap,
        )
    }

    val showActualRail = type == NativeAnchorType.Rail && showRail
    val linkColumnHeight = with(density) { linkColumnHeightPx.toDp() }
    val backgroundTop by animateDpAsState(
        targetValue = titleMetrics?.top ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorBackgroundTop",
    )
    val backgroundHeight by animateDpAsState(
        targetValue = titleMetrics?.height ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorBackgroundHeight",
    )
    val backgroundWidth by animateDpAsState(
        targetValue = titleMetrics?.width ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorBackgroundWidth",
    )
    val railBarTop by animateDpAsState(
        targetValue = titleMetrics?.top ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorRailBarTop",
    )
    val railBarHeight by animateDpAsState(
        targetValue = titleMetrics?.height ?: 21.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorRailBarHeight",
    )
    val railBarColor by animateColorAsState(
        targetValue = if (state.activeHref != null) tokens.railColorActive else Color.Transparent,
        animationSpec = tween(motion.durationMid, easing = NativeAnchorEasing),
        label = "nativeAnchorRailBarColor",
    )

    val body: @Composable BoxScope.() -> Unit = {
        if (showActualRail && showBackground && titleMetrics != null) {
            Box(
                modifier = Modifier
                    .offset(x = tokens.railWidth / 2, y = backgroundTop)
                    .width(backgroundWidth)
                    .height(backgroundHeight)
                    .clip(
                        androidx.compose.foundation.shape.RoundedCornerShape(
                            topEnd = tokens.activeBackgroundRadius,
                            bottomEnd = tokens.activeBackgroundRadius,
                        ),
                    )
                    .background(tokens.linkColor),
            )
        }
        if (showActualRail) {
            Box(
                modifier = Modifier
                    .width(tokens.railWidth)
                    .height(linkColumnHeight)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(tokens.railWidth / 2))
                    .background(tokens.railColor),
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = railBarTop)
                        .width(tokens.railWidth)
                        .height(railBarHeight)
                        .background(railBarColor),
                )
            }
        }
        Box(modifier = Modifier.padding(start = if (showActualRail) tokens.railWidth else 0.dp)) {
            Box(modifier = Modifier.onSizeChanged { linkColumnHeightPx = it.height }) {
                NativeAnchorLinkColumn(
                    links = links,
                    state = state,
                    tokens = tokens,
                    type = type,
                    showRail = showActualRail,
                    level = 0,
                    onTitleCoordinates = onTitleCoordinates,
                )
            }
        }
    }

    val rootModifier = modifier
        .then(if (maxHeight != null) Modifier.heightIn(max = maxHeight) else Modifier)

    NativeAnchorTextProvider(tokens = tokens) {
        if (internalScrollable) {
            NativeScrollbar(modifier = rootModifier) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { rootCoordinates = it },
                    content = body,
                )
            }
        } else {
            Box(
                modifier = rootModifier.onGloballyPositioned { rootCoordinates = it },
                content = body,
            )
        }
    }
}

@Composable
private fun NativeAnchorLinkColumn(
    links: List<NativeAnchorLinkSpec>,
    state: NativeAnchorState,
    tokens: NativeAnchorTokens,
    type: NativeAnchorType,
    showRail: Boolean,
    level: Int,
    onTitleCoordinates: (String, LayoutCoordinates) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            when {
                type == NativeAnchorType.Block -> tokens.blockItemGap
                level > 0 -> tokens.nestedItemGap
                else -> 0.dp
            },
        ),
    ) {
        links.forEach { link ->
            NativeAnchorLink(
                link = link,
                state = state,
                tokens = tokens,
                type = type,
                showRail = showRail,
                level = level,
                active = link.href?.let { nativeAnchorNormalizeHref(it) } == state.activeHref,
                onTitleCoordinates = onTitleCoordinates,
            )
        }
    }
}

@Composable
private fun NativeAnchorLink(
    link: NativeAnchorLinkSpec,
    state: NativeAnchorState,
    tokens: NativeAnchorTokens,
    type: NativeAnchorType,
    showRail: Boolean,
    level: Int,
    active: Boolean,
    onTitleCoordinates: (String, LayoutCoordinates) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = NativeThemeDefaults.motion
    val textColor by animateColorAsState(
        targetValue = when {
            active -> tokens.linkTextColorActive
            pressed -> tokens.linkTextColorPressed
            hovered -> tokens.linkTextColorHover
            else -> tokens.linkTextColor
        },
        animationSpec = tween(motion.durationMid, easing = NativeAnchorEasing),
        label = "nativeAnchorLinkColor",
    )
    val blockBackground by animateColorAsState(
        targetValue = if (type == NativeAnchorType.Block && active) tokens.linkColor else Color.Transparent,
        animationSpec = tween(motion.durationMid, easing = NativeAnchorEasing),
        label = "nativeAnchorBlockBackground",
    )
    val normalizedHref = link.href?.let { nativeAnchorNormalizeHref(it) }
    val clickable = normalizedHref != null
    val linkStartPadding = nativeAnchorLinkStartPadding(
        type = type,
        showRail = showRail,
        level = level,
        tokens = tokens,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (type == NativeAnchorType.Block) {
                        Modifier
                            .padding(bottom = 0.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(tokens.linkBorderRadius))
                            .background(blockBackground)
                            .padding(horizontal = tokens.blockPaddingHorizontal, vertical = tokens.blockPaddingVertical)
                    } else {
                        Modifier.padding(start = linkStartPadding)
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = if (normalizedHref != null) {
                    Modifier.onGloballyPositioned { onTitleCoordinates(normalizedHref, it) }
                } else {
                    Modifier
                },
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = tokens.titlePaddingEnd)
                        .hoverable(interactionSource)
                        .then(if (clickable) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
                        .then(
                            if (clickable) {
                                Modifier.clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) {
                                    val href = normalizedHref ?: return@clickable
                                    state.scrollToAnchorHref(scope = scope, href = href, updateTargetedHref = true)
                                }
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    NativeAnchorTextProvider(tokens = tokens, color = textColor) {
                        if (link.titleContent != null) {
                            link.titleContent.invoke()
                        } else if (link.title != null) {
                            Text(
                                text = link.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        if (link.children.isNotEmpty()) {
            Box(modifier = Modifier.padding(start = linkStartPadding)) {
                NativeAnchorLinkColumn(
                    links = link.children,
                    state = state,
                    tokens = tokens,
                    type = type,
                    showRail = showRail,
                    level = level + 1,
                    onTitleCoordinates = onTitleCoordinates,
                )
            }
        }
    }
}

@Composable
private fun NativeAnchorTextProvider(
    tokens: NativeAnchorTokens,
    color: Color = tokens.linkTextColor,
    content: @Composable () -> Unit,
) {
    val lineHeight = tokens.linkFontSize.nativeAnchorLineHeight(tokens.linkLineHeightRatio)
    CompositionLocalProvider(LocalContentColor provides color) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = color,
                    fontSize = tokens.linkFontSize,
                    lineHeight = lineHeight,
                ),
            ),
            content = content,
        )
    }
}

private data class NativeAnchorTitleMetrics(
    val top: Dp,
    val height: Dp,
    val width: Dp,
)

private fun nativeAnchorLinkStartPadding(
    type: NativeAnchorType,
    showRail: Boolean,
    level: Int,
    tokens: NativeAnchorTokens,
): Dp {
    return when {
        type == NativeAnchorType.Block -> tokens.blockPaddingHorizontal
        showRail || level > 0 -> tokens.linkPaddingStart
        else -> 0.dp
    }
}

private fun NativeAnchorState.scrollToAnchorHref(
    scope: CoroutineScope,
    href: String,
    updateTargetedHref: Boolean,
) {
    val target = targetMap[href] ?: return
    if (updateTargetedHref) {
        targetedHref = href
    }
    scope.launch {
        skipScrollHandling = true
        lockedActiveHref = null
        lockedActiveScrollTop = null
        activeHref = href
        try {
            scrollState.animateScrollTo(
                target.scrollTop.roundToInt().coerceIn(0, scrollState.maxValue),
            )
        } finally {
            // Near the bottom of a scroll container, scrollTo may be clamped before the clicked
            // target can reach the bound. Keep the clicked href active until real scrolling resumes.
            lockedActiveHref = href
            lockedActiveScrollTop = scrollState.value
            skipScrollHandling = false
        }
    }
}

internal data class NativeAnchorTargetInfo(
    val href: String,
    val top: Float,
    val height: Float,
    val scrollTop: Float,
)

internal fun nativeAnchorTargetInfoFromContentPosition(
    href: String,
    targetTopInContent: Float,
    targetHeight: Float,
    currentScrollTop: Int,
): NativeAnchorTargetInfo {
    return NativeAnchorTargetInfo(
        href = href,
        top = targetTopInContent - currentScrollTop,
        height = targetHeight,
        scrollTop = targetTopInContent,
    )
}

internal fun nativeAnchorResolveActiveHref(
    targets: List<NativeAnchorTargetInfo>,
    currentActiveHref: String?,
    boundPx: Float,
    ignoreGap: Boolean,
): String? {
    // 对齐 Naive BaseAnchor：按 top 升序、高度降序折叠，ignoreGap 时保留刚经过的目标。
    val sorted = targets.sortedWith(
        compareBy<NativeAnchorTargetInfo> { it.top }
            .thenByDescending { it.height },
    )
    return sorted.fold(null as NativeAnchorTargetInfo?) { previous, link ->
        when {
            link.top + link.height < 0f -> {
                if (ignoreGap) link else previous
            }

            link.top <= boundPx -> {
                when {
                    previous == null -> link
                    link.top == previous.top && link.href == currentActiveHref -> link
                    link.top > previous.top -> link
                    else -> previous
                }
            }

            else -> previous
        }
    }?.href
}

private fun NativeAnchorLinkSpec.flattenHrefs(): List<String> {
    val current = href?.let { listOf(nativeAnchorNormalizeHref(it)) } ?: emptyList()
    return current + children.flatMap { it.flattenHrefs() }
}

private fun nativeAnchorNormalizeHref(href: String): String {
    val trimmed = href.trim()
    return if (trimmed.startsWith("#")) trimmed else "#$trimmed"
}

private fun TextUnit.nativeAnchorLineHeight(ratio: Float): androidx.compose.ui.unit.TextUnit {
    return if (isSpecified) {
        (value * ratio.coerceAtLeast(1f)).sp
    } else {
        androidx.compose.ui.unit.TextUnit.Unspecified
    }
}

private val LocalNativeAnchorState = staticCompositionLocalOf<NativeAnchorState?> { null }
private val LocalNativeAnchorStates = staticCompositionLocalOf<List<NativeAnchorState>> { emptyList() }

@Composable
private fun ProvideNativeAnchorState(
    state: NativeAnchorState,
    content: @Composable () -> Unit,
) {
    ProvideNativeAnchorStates(listOf(state), content)
}

@Composable
private fun ProvideNativeAnchorStates(
    states: List<NativeAnchorState>,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalNativeAnchorState provides states.firstOrNull(),
        LocalNativeAnchorStates provides states,
        content = content,
    )
}
