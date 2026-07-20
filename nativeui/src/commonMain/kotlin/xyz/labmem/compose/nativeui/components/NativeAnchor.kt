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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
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
 * 动态增删或重排列表时应提供稳定 [key]；未提供时，唯一 href 使用规范化 href，重复 href 按位置保持 identity。
 *
 * @author ltty
 */
@Immutable
data class NativeAnchorLinkSpec(
    val key: Any? = null,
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
        key: Any? = null,
        children: NativeAnchorScope.() -> Unit = {},
    ) {
        val childScope = NativeAnchorScope().apply(children)
        links += NativeAnchorLinkSpec(key = key, title = title, href = href, children = childScope.links)
    }

    fun link(
        href: String,
        key: Any? = null,
        titleContent: @Composable () -> Unit,
        children: NativeAnchorScope.() -> Unit = {},
    ) {
        val childScope = NativeAnchorScope().apply(children)
        links += NativeAnchorLinkSpec(key = key, href = href, titleContent = titleContent, children = childScope.links)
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
        nativeAnchorNormalizeHref(href)?.let { scrollToAction?.invoke(it) }
    }
}

@Composable
fun rememberNativeAnchorController(): NativeAnchorController = remember { NativeAnchorController() }

/**
 * Anchor 状态，持有滚动容器 [ScrollState]、注册目标和当前 active href。
 *
 * Compose 没有浏览器 hash / document.getElementById，目标需要通过 [NativeAnchorTarget] 显式注册。
 * [ScrollState.value]、目标位置和 [bound][NativeAnchor] 的内部比较都使用物理像素。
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
    internal var scrollCommandSerial: Long = 0L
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
    val states = (listOf(state) + additionalStates).distinct()
    val viewportBounds = LocalNativeLazyViewportBounds.current

    SideEffect {
        states.forEach { anchorState ->
            anchorState.viewportBounds = viewportBounds
        }
    }
    LaunchedEffect(states) {
        snapshotFlow { states.map { it.scrollState.value } }
            .collect { scrollTops ->
                states.forEachIndexed { index, anchorState ->
                    anchorState.scrollSignal = scrollTops[index]
                }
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
    LaunchedEffect(state) {
        snapshotFlow { state.scrollState.value }
            .collect { scrollTop -> state.scrollSignal = scrollTop }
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

/**
 * 注册一个可被 Anchor 激活和滚动到的位置，id 会和 `#id` 形式的 href 互相匹配。
 * id 必须是非空的单一 fragment；空值或包含额外 `#` 的值不会注册。
 */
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

    DisposableEffect(states, normalizedHref) {
        onDispose {
            if (normalizedHref != null) states.forEach { it.targetMap.remove(normalizedHref) }
        }
    }

    LaunchedEffect(states, normalizedHref, targetCoordinates, contentCoordinates) {
        val href = normalizedHref ?: return@LaunchedEffect
        val target = targetCoordinates?.takeIf { it.isAttached } ?: return@LaunchedEffect
        states.forEach { currentState ->
            val content = currentState.contentCoordinates?.takeIf { it.isAttached } ?: return@forEach
            val targetTopInContent = runCatching {
                content.localPositionOf(target, Offset.Zero).y
            }.getOrNull() ?: return@forEach
            currentState.targetMap[href] = nativeAnchorTargetInfoFromContentPosition(
                href = href,
                targetTopInContent = targetTopInContent,
                targetHeight = target.size.height.toFloat(),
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
    style: NativeAnchorStyle = NativeAnchorStyle(),
    interactions: NativeAnchorInteractions = NativeAnchorInteractions(),
    links: List<NativeAnchorLinkSpec>,
) {
    NativeAnchorControllerBinding(controller = controller, state = state)
    val lazyScrollSignalHolder = remember { NativeLazyScrollSignalHolder() }
    LaunchedEffect(state) {
        snapshotFlow { state.scrollSignal }
            .collect { scrollTop -> lazyScrollSignalHolder.value = scrollTop }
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
                        controlledActiveHref = null,
                        onNavigate = null,
                        type = type,
                        showRail = showRail,
                        showBackground = showBackground,
                        bound = bound,
                        ignoreGap = ignoreGap,
                        internalScrollable = internalScrollable,
                        maxHeight = maxHeight,
                        links = links,
                        style = style,
                        interactions = interactions,
                    )
                }
            }
        } else {
            NativeAnchorBody(
                state = state,
                controlledActiveHref = null,
                onNavigate = null,
                type = type,
                showRail = showRail,
                showBackground = showBackground,
                bound = bound,
                ignoreGap = ignoreGap,
                internalScrollable = internalScrollable,
                maxHeight = maxHeight,
                links = links,
                modifier = modifier,
                style = style,
                interactions = interactions,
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
    style: NativeAnchorStyle = NativeAnchorStyle(),
    interactions: NativeAnchorInteractions = NativeAnchorInteractions(),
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
        style = style,
        interactions = interactions,
        links = scope.links,
    )
}

/**
 * Anchor 受控入口。适用于 LazyListState、分页容器或由调用方拥有定位逻辑的目录；
 * [activeHref] 控制当前项，[onNavigate] 接收规范化后的 `#id`，不要求注册 [NativeAnchorTarget]。
 */
@Composable
fun NativeAnchor(
    activeHref: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    type: NativeAnchorType = NativeAnchorType.Rail,
    showRail: Boolean = true,
    showBackground: Boolean = true,
    internalScrollable: Boolean = false,
    maxHeight: Dp? = null,
    style: NativeAnchorStyle = NativeAnchorStyle(),
    interactions: NativeAnchorInteractions = NativeAnchorInteractions(),
    links: List<NativeAnchorLinkSpec>,
) {
    val state = rememberNativeAnchorState()
    ProvideNativeAnchorState(state) {
        NativeAnchorBody(
            state = state,
            controlledActiveHref = activeHref,
            onNavigate = onNavigate,
            type = type,
            showRail = showRail,
            showBackground = showBackground,
            bound = 12.dp,
            ignoreGap = false,
            internalScrollable = internalScrollable,
            maxHeight = maxHeight,
            links = links,
            modifier = modifier,
            style = style,
            interactions = interactions,
        )
    }
}

/** Anchor 受控 DSL 入口。 */
@Composable
fun NativeAnchor(
    activeHref: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    type: NativeAnchorType = NativeAnchorType.Rail,
    showRail: Boolean = true,
    showBackground: Boolean = true,
    internalScrollable: Boolean = false,
    maxHeight: Dp? = null,
    style: NativeAnchorStyle = NativeAnchorStyle(),
    interactions: NativeAnchorInteractions = NativeAnchorInteractions(),
    content: NativeAnchorScope.() -> Unit,
) {
    val scope = NativeAnchorScope().apply(content)
    NativeAnchor(
        activeHref = activeHref,
        onNavigate = onNavigate,
        modifier = modifier,
        type = type,
        showRail = showRail,
        showBackground = showBackground,
        internalScrollable = internalScrollable,
        maxHeight = maxHeight,
        style = style,
        interactions = interactions,
        links = scope.links,
    )
}

@Composable
private fun NativeAnchorControllerBinding(controller: NativeAnchorController?, state: NativeAnchorState) {
    val scope = rememberCoroutineScope()
    DisposableEffect(controller, state) {
        if (controller != null) {
            val binding: (String) -> Unit = { href ->
                state.scrollToAnchorHref(scope = scope, href = href, updateTargetedHref = false)
            }
            controller.scrollToAction = binding
            onDispose {
                if (controller.scrollToAction === binding) controller.scrollToAction = null
            }
        } else {
            onDispose {}
        }
    }
}

@Composable
private fun NativeAnchorBody(
    state: NativeAnchorState,
    controlledActiveHref: String?,
    onNavigate: ((String) -> Unit)?,
    type: NativeAnchorType,
    showRail: Boolean,
    showBackground: Boolean,
    bound: Dp,
    ignoreGap: Boolean,
    internalScrollable: Boolean,
    maxHeight: Dp?,
    links: List<NativeAnchorLinkSpec>,
    modifier: Modifier = Modifier,
    style: NativeAnchorStyle,
    interactions: NativeAnchorInteractions,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.anchor
    val motion = NativeThemeDefaults.motion
    val hrefs = remember(links) { links.flatMap { it.flattenHrefs() } }
    val activeHref = if (onNavigate != null) {
        controlledActiveHref?.let(::nativeAnchorNormalizeHref)
    } else {
        state.activeHref
    }
    val boundPx = with(density) { bound.toPx() }
    var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var linkColumnHeightPx by remember { mutableIntStateOf(0) }
    val titleCoordinatesMap = remember { mutableStateMapOf<String, LayoutCoordinates>() }
    val titleMetrics = remember(activeHref, rootCoordinates, titleCoordinatesMap.toMap(), density, tokens) {
        val root = rootCoordinates?.takeIf { it.isAttached } ?: return@remember null
        val title = activeHref?.let { titleCoordinatesMap[it] }?.takeIf { it.isAttached } ?: return@remember null
        val titlePosition = runCatching {
            root.localPositionOf(title, Offset.Zero)
        }.getOrNull() ?: return@remember null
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

    LaunchedEffect(state, hrefs, boundPx, ignoreGap, onNavigate) {
        if (onNavigate != null) return@LaunchedEffect
        snapshotFlow {
            NativeAnchorResolveSnapshot(
                scrollTop = state.scrollSignal,
                targets = hrefs.mapNotNull { state.targetMap[it] },
                skipScrollHandling = state.skipScrollHandling,
                lockedHref = state.lockedActiveHref,
                lockedScrollTop = state.lockedActiveScrollTop,
            )
        }.collect { snapshot ->
            if (snapshot.skipScrollHandling) return@collect
            val lockedHref = snapshot.lockedHref
            if (
                lockedHref != null &&
                snapshot.lockedScrollTop == snapshot.scrollTop &&
                snapshot.targets.any { it.href == lockedHref }
            ) {
                state.activeHref = lockedHref
                return@collect
            }
            if (lockedHref != null && snapshot.lockedScrollTop != snapshot.scrollTop) {
                state.lockedActiveHref = null
                state.lockedActiveScrollTop = null
            }
            state.activeHref = nativeAnchorResolveActiveHref(
                targets = snapshot.targets,
                currentActiveHref = state.activeHref,
                currentScrollTop = snapshot.scrollTop,
                boundPx = boundPx,
                ignoreGap = ignoreGap,
            )
        }
    }

    val showActualRail = type == NativeAnchorType.Rail && showRail
    val linkColumnHeight = with(density) { linkColumnHeightPx.toDp() }
    val backgroundTop = animateDpAsState(
        targetValue = titleMetrics?.top ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorBackgroundTop",
    )
    val backgroundHeight = animateDpAsState(
        targetValue = titleMetrics?.height ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorBackgroundHeight",
    )
    val backgroundWidth = animateDpAsState(
        targetValue = titleMetrics?.width ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorBackgroundWidth",
    )
    val railBarTop = animateDpAsState(
        targetValue = titleMetrics?.top ?: 0.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorRailBarTop",
    )
    val railBarHeight = animateDpAsState(
        targetValue = titleMetrics?.height ?: 21.dp,
        animationSpec = tween(150, easing = NativeAnchorEasing),
        label = "nativeAnchorRailBarHeight",
    )
    val railBarColor = animateColorAsState(
        targetValue = if (activeHref != null) tokens.railColorActive else Color.Transparent,
        animationSpec = tween(motion.durationMid, easing = NativeAnchorEasing),
        label = "nativeAnchorRailBarColor",
    )
    val railWidthState = rememberUpdatedState(tokens.railWidth)
    val rootScope = remember { NativeAnchorPartScope(NativeAnchorPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeAnchorPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeAnchorStyle() || interactions != NativeAnchorInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }

    val body: @Composable BoxScope.() -> Unit = {
        if (showActualRail && showBackground && titleMetrics != null) {
            Box(
                modifier = nativeAnchorPartModifier(
                    scope = NativeAnchorPartScope(NativeAnchorPart.Background),
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    type = type,
                    active = activeHref != null,
                    enabled = hasCustomization,
                )
                    .offset {
                        IntOffset(
                            x = tokens.railWidth.roundToPx() / 2,
                            y = backgroundTop.value.roundToPx(),
                        )
                    }
                    .nativeAnchorAnimatedSize(backgroundWidth, backgroundHeight)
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
                modifier = nativeAnchorPartModifier(
                    scope = NativeAnchorPartScope(NativeAnchorPart.Rail),
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hoveredParts,
                    type = type,
                    active = activeHref != null,
                    enabled = hasCustomization,
                )
                    .width(tokens.railWidth)
                    .height(linkColumnHeight)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(tokens.railWidth / 2))
                    .background(tokens.railColor),
            ) {
                Box(
                    modifier = nativeAnchorPartModifier(
                        scope = NativeAnchorPartScope(NativeAnchorPart.Indicator),
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        type = type,
                        active = activeHref != null,
                        enabled = hasCustomization,
                    )
                        .offset { IntOffset(0, railBarTop.value.roundToPx()) }
                        .nativeAnchorAnimatedSize(
                            width = railWidthState,
                            height = railBarHeight,
                        )
                        .drawBehind { drawRect(railBarColor.value) },
                )
            }
        }
        Box(modifier = Modifier.padding(start = if (showActualRail) tokens.railWidth else 0.dp)) {
            Box(modifier = Modifier.onSizeChanged { linkColumnHeightPx = it.height }) {
                NativeAnchorLinkColumn(
                    links = links,
                    state = state,
                    activeHref = activeHref,
                    onNavigate = onNavigate,
                    tokens = tokens,
                    type = type,
                    showRail = showActualRail,
                    level = 0,
                    onTitleCoordinates = onTitleCoordinates,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }

    val rootModifier = modifier
        .then(if (maxHeight != null) Modifier.heightIn(max = maxHeight) else Modifier)
    val rootState = nativeAnchorPartState(
        scope = rootScope,
        type = type,
        active = activeHref != null,
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )

    NativeComponentInspection(
        component = "NativeAnchor",
        modifier = rootModifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "type" to nativeInspectionChoice(type),
            "active" to nativeInspectionBoolean(activeHref != null),
        ),
    ) { inspectedModifier ->
    NativeAnchorTextProvider(tokens = tokens) {
        if (internalScrollable) {
            NativeScrollbar(modifier = inspectedModifier.nativeAnchorRootInteractionModifier(
                dispatcher = dispatcher,
                rootScope = rootScope,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                customizationScope = customizationScope,
                touchSlop = touchSlop,
            )) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { rootCoordinates = it },
                    content = body,
                )
            }
        } else {
            Box(
                modifier = inspectedModifier
                    .onGloballyPositioned { rootCoordinates = it }
                    .nativeAnchorRootInteractionModifier(
                        dispatcher = dispatcher,
                        rootScope = rootScope,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                        customizationScope = customizationScope,
                        touchSlop = touchSlop,
                    ),
                content = body,
            )
        }
    }
    }
}

@Composable
private fun NativeAnchorLinkColumn(
    links: List<NativeAnchorLinkSpec>,
    state: NativeAnchorState,
    activeHref: String?,
    onNavigate: ((String) -> Unit)?,
    tokens: NativeAnchorTokens,
    type: NativeAnchorType,
    showRail: Boolean,
    level: Int,
    onTitleCoordinates: (String, LayoutCoordinates) -> Unit,
    style: NativeAnchorStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAnchorPartScope>,
    hoveredParts: MutableMap<NativeAnchorPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val normalizedHrefs = links.map { link -> link.href?.let(::nativeAnchorNormalizeHref) }
    val hrefCounts = normalizedHrefs.filterNotNull().groupingBy { it }.eachCount()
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
        links.forEachIndexed { index, link ->
            val normalizedHref = normalizedHrefs[index]
            val identity = when {
                link.key != null -> NativeAnchorLinkIdentity("explicit", link.key)
                normalizedHref != null && hrefCounts[normalizedHref] == 1 -> {
                    NativeAnchorLinkIdentity("href", normalizedHref)
                }
                else -> NativeAnchorLinkIdentity("position", index)
            }
            key(identity) {
                NativeAnchorLink(
                    link = link,
                    state = state,
                    tokens = tokens,
                    type = type,
                    showRail = showRail,
                    level = level,
                    activeHref = activeHref,
                    active = normalizedHref != null && normalizedHref == activeHref,
                    onNavigate = onNavigate,
                    onTitleCoordinates = onTitleCoordinates,
                    identityKey = link.key ?: normalizedHref ?: nativeInspectionCompositeKey(level, index),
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
private fun NativeAnchorLink(
    link: NativeAnchorLinkSpec,
    state: NativeAnchorState,
    tokens: NativeAnchorTokens,
    type: NativeAnchorType,
    showRail: Boolean,
    level: Int,
    activeHref: String?,
    active: Boolean,
    onNavigate: ((String) -> Unit)?,
    onTitleCoordinates: (String, LayoutCoordinates) -> Unit,
    identityKey: Any?,
    style: NativeAnchorStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAnchorPartScope>,
    hoveredParts: MutableMap<NativeAnchorPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val hovered by if (supportsMouseHover) {
        interactionSource.collectIsHoveredAsState()
    } else {
        remember { mutableStateOf(false) }
    }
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
    val partScope = remember(identityKey, normalizedHref, level) {
        NativeAnchorPartScope(
            part = NativeAnchorPart.Link,
            key = identityKey,
            href = normalizedHref,
            level = level,
        )
    }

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
                    modifier = nativeAnchorPartModifier(
                        scope = partScope,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        type = type,
                        active = active,
                        enabled = hasCustomization,
                    )
                        .padding(end = tokens.titlePaddingEnd)
                        .then(if (supportsMouseHover) Modifier.hoverable(interactionSource) else Modifier)
                        .then(if (clickable) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
                        .then(
                            if (clickable) {
                                Modifier.clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) {
                                    val navigate = {
                                        if (onNavigate != null) {
                                            state.targetedHref = normalizedHref
                                            onNavigate(normalizedHref)
                                        } else {
                                            state.scrollToAnchorHref(
                                                scope = scope,
                                                href = normalizedHref,
                                                updateTargetedHref = true,
                                            )
                                        }
                                    }
                                    if (hasCustomization) {
                                        dispatcher.performClick(partScope, navigate)
                                    } else {
                                        navigate()
                                    }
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
                    activeHref = activeHref,
                    onNavigate = onNavigate,
                    tokens = tokens,
                    type = type,
                    showRail = showRail,
                    level = level + 1,
                    onTitleCoordinates = onTitleCoordinates,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
}

private fun Modifier.nativeAnchorRootInteractionModifier(
    dispatcher: NativePartInteractionDispatcher<NativeAnchorPartScope>,
    rootScope: NativeAnchorPartScope,
    hoveredParts: MutableMap<NativeAnchorPartScope, Boolean>,
    hasCustomization: Boolean,
    customizationScope: kotlinx.coroutines.CoroutineScope,
    touchSlop: Float,
): Modifier = then(
    if (hasCustomization) {
        Modifier
            .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
            .nativePartInteractionTarget(
                dispatcher = dispatcher,
                part = rootScope,
                onHoverChange = { hoveredParts[rootScope] = it },
            )
            .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
    } else {
        Modifier
    },
)

@Composable
private fun nativeAnchorPartModifier(
    scope: NativeAnchorPartScope,
    style: NativeAnchorStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAnchorPartScope>,
    hovered: MutableMap<NativeAnchorPartScope, Boolean>,
    type: NativeAnchorType,
    active: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeAnchorPartState(
        scope = scope,
        type = type,
        active = active,
        hovered = hovered[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeAnchor",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[scope] == true,
        onHoverChange = { hovered[scope] = it },
        enabled = enabled,
        stableKey = nativeInspectionCompositeKey(scope.level, scope.key ?: scope.href),
        properties = nativeInspectionProperties(
            "level" to scope.level?.let(::nativeInspectionNumber),
            "active" to nativeInspectionBoolean(active),
        ),
    )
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

private data class NativeAnchorLinkIdentity(
    val source: String,
    val value: Any,
)

private fun Modifier.nativeAnchorAnimatedSize(
    width: State<Dp>,
    height: State<Dp>,
): Modifier = layout { measurable, constraints ->
    val resolvedWidth = constraints.constrainWidth(width.value.roundToPx().coerceAtLeast(0))
    val resolvedHeight = constraints.constrainHeight(height.value.roundToPx().coerceAtLeast(0))
    val placeable = measurable.measure(Constraints.fixed(resolvedWidth, resolvedHeight))
    layout(resolvedWidth, resolvedHeight) { placeable.place(0, 0) }
}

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
    val commandSerial = ++scrollCommandSerial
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
            if (scrollCommandSerial == commandSerial) {
                // Near the bottom of a scroll container, scrollTo may be clamped before the clicked
                // target can reach the bound. Keep the clicked href active until real scrolling resumes.
                lockedActiveHref = href
                lockedActiveScrollTop = scrollState.value
                skipScrollHandling = false
            }
        }
    }
}

internal data class NativeAnchorTargetInfo(
    val href: String,
    val height: Float,
    val scrollTop: Float,
)

private data class NativeAnchorResolveSnapshot(
    val scrollTop: Int,
    val targets: List<NativeAnchorTargetInfo>,
    val skipScrollHandling: Boolean,
    val lockedHref: String?,
    val lockedScrollTop: Int?,
)

internal fun nativeAnchorTargetInfoFromContentPosition(
    href: String,
    targetTopInContent: Float,
    targetHeight: Float,
): NativeAnchorTargetInfo {
    return NativeAnchorTargetInfo(
        href = href,
        height = targetHeight,
        scrollTop = targetTopInContent,
    )
}

internal fun nativeAnchorResolveActiveHref(
    targets: List<NativeAnchorTargetInfo>,
    currentActiveHref: String?,
    currentScrollTop: Int,
    boundPx: Float,
    ignoreGap: Boolean,
): String? {
    // 对齐 Naive BaseAnchor：按 top 升序、高度降序折叠，ignoreGap 时保留刚经过的目标。
    val sorted = targets.sortedWith(
        compareBy<NativeAnchorTargetInfo> { it.scrollTop }
            .thenByDescending { it.height },
    )
    return sorted.fold(null as NativeAnchorTargetInfo?) { previous, link ->
        val linkTop = link.scrollTop - currentScrollTop
        val previousTop = previous?.scrollTop?.minus(currentScrollTop)
        when {
            linkTop + link.height < 0f -> {
                if (ignoreGap) link else previous
            }

            linkTop <= boundPx -> {
                when {
                    previous == null -> link
                    linkTop == previousTop && link.href == currentActiveHref -> link
                    previousTop == null || linkTop > previousTop -> link
                    else -> previous
                }
            }

            else -> previous
        }
    }?.href
}

private fun NativeAnchorLinkSpec.flattenHrefs(): List<String> {
    val current = listOfNotNull(href?.let(::nativeAnchorNormalizeHref))
    return current + children.flatMap { it.flattenHrefs() }
}

internal fun nativeAnchorNormalizeHref(href: String): String? {
    val trimmed = href.trim()
    if (trimmed.isEmpty()) return null
    val fragment = if (trimmed.startsWith("#")) trimmed.drop(1) else trimmed
    if (fragment.isEmpty() || '#' in fragment) return null
    return "#$fragment"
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
