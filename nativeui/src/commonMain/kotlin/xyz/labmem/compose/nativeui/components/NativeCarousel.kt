package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.*
import kotlin.time.TimeSource

private val NativeCarouselEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
// Compose Desktop reports ordinary wheel notches around 1f; browser WheelEvent deltas are much larger.
private const val NativeCarouselWheelResponseStep = 1f
private const val NativeCarouselWheelMinCooldownMillis = 120L
private const val NativeCarouselMinAutoplayDelayMillis = 16L

internal enum class NativeCarouselKeyboardAction {
    None,
    Select,
    Previous,
    Next,
}

/**
 * @author ltty
 */
enum class NativeCarouselDotType {
    Dot, Line
}

/**
 * @author ltty
 */
enum class NativeCarouselDotPlacement {
    Top, Bottom, Left, Right
}

/**
 * @author ltty
 */
enum class NativeCarouselDirection {
    Horizontal, Vertical
}

/**
 * @author ltty
 */
enum class NativeCarouselEffect {
    Slide, Fade, Card, Custom
}

/**
 * @author ltty
 */
enum class NativeCarouselTrigger {
    Click, Hover
}

/**
 * @author ltty
 */
@Stable
class NativeCarouselController internal constructor() {
    internal var currentIndexProvider: (() -> Int)? = null
    internal var toAction: ((Int) -> Unit)? = null
    internal var prevAction: (() -> Unit)? = null
    internal var nextAction: (() -> Unit)? = null

    fun getCurrentIndex(): Int = currentIndexProvider?.invoke() ?: 0

    fun to(index: Int) {
        toAction?.invoke(index)
    }

    fun prev() {
        prevAction?.invoke()
    }

    fun next() {
        nextAction?.invoke()
    }
}

@Composable
fun rememberNativeCarouselController(): NativeCarouselController = remember {
    NativeCarouselController()
}

/**
 * @author ltty
 */
@Stable
class NativeCarouselState internal constructor(
    val total: Int,
    val currentIndex: Int,
    val canPrev: Boolean,
    val canNext: Boolean,
    private val toAction: (Int) -> Unit,
    private val prevAction: () -> Unit,
    private val nextAction: () -> Unit,
) {
    fun to(index: Int) = toAction(index)

    fun prev() = prevAction()

    fun next() = nextAction()
}

/**
 * @author ltty
 */
@Stable
class NativeCarouselItemScope internal constructor(
    val index: Int,
    val isPrev: Boolean,
    val isNext: Boolean,
    val isActive: Boolean,
)

/**
 * @author ltty
 */
data class NativeCarouselSlide(
    val key: Any,
    val widthFraction: Float? = null,
    val heightFraction: Float? = null,
    val content: @Composable BoxScope.(NativeCarouselItemScope) -> Unit,
)

@Composable
@OptIn(ExperimentalComposeUiApi::class)
fun NativeCarousel(
    modifier: Modifier = Modifier,
    defaultIndex: Int = 0,
    currentIndex: Int? = null,
    onUpdateCurrentIndex: ((currentIndex: Int, lastIndex: Int) -> Unit)? = null,
    showArrow: Boolean = false,
    dotType: NativeCarouselDotType = NativeCarouselDotType.Dot,
    dotPlacement: NativeCarouselDotPlacement = NativeCarouselDotPlacement.Bottom,
    slidesPerView: Float? = 1f,
    spaceBetween: Dp = 0.dp,
    centeredSlides: Boolean = false,
    direction: NativeCarouselDirection = NativeCarouselDirection.Horizontal,
    autoplay: Boolean = false,
    intervalMillis: Long = 5_000L,
    loop: Boolean = true,
    effect: NativeCarouselEffect = NativeCarouselEffect.Slide,
    showDots: Boolean = true,
    trigger: NativeCarouselTrigger = NativeCarouselTrigger.Click,
    transitionDurationMillis: Int = 300,
    draggable: Boolean = false,
    touchable: Boolean = true,
    mousewheel: Boolean = false,
    keyboard: Boolean = false,
    prevSlideScale: Float = 0.82f,
    nextSlideScale: Float = 0.82f,
    controller: NativeCarouselController = rememberNativeCarouselController(),
    arrow: (@Composable BoxScope.(NativeCarouselState) -> Unit)? = null,
    dots: (@Composable BoxScope.(NativeCarouselState) -> Unit)? = null,
    style: NativeCarouselStyle = NativeCarouselStyle(),
    interactions: NativeCarouselInteractions = NativeCarouselInteractions(),
    content: List<NativeCarouselSlide>,
) {
    val safeSlides = content
    val total = safeSlides.size
    val safeSlidesPerView = slidesPerView?.let { value ->
        if (value.isFinite()) value.coerceAtLeast(1f) else 1f
    }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dragStartedAtMillis by remember { mutableLongStateOf(0L) }
    var viewportMainPx by remember { mutableIntStateOf(0) }
    var wheelDeltaAccumulator by remember { mutableFloatStateOf(0f) }
    var lastWheelSwitchAtMillis by remember { mutableLongStateOf(0L) }
    val clockStart = remember { TimeSource.Monotonic.markNow() }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val spacePx = with(density) { spaceBetween.toPx() }
    val displayTotal = nativeCarouselDisplayTotal(
        total = total,
        slidesPerView = safeSlidesPerView,
        centeredSlides = centeredSlides,
        effect = effect,
        slides = safeSlides,
        direction = direction,
        viewportMainPx = viewportMainPx,
        spacePx = spacePx,
    )
    var uncontrolledIndex by remember { mutableIntStateOf(defaultIndex) }
    val mergedIndex = nativeCarouselClampIndex(currentIndex ?: uncontrolledIndex, displayTotal)
    val latestOnUpdate by rememberUpdatedState(onUpdateCurrentIndex)
    val latestIndex by rememberUpdatedState(mergedIndex)
    // Compose can place each slide only once per layout pass, so continuous loop uses visual coordinates
    // instead of Naive's duplicated DOM nodes.
    val canLoop = loop && total > 1 && displayTotal > 1 && safeSlidesPerView == 1f && effect == NativeCarouselEffect.Slide && !centeredSlides
    var visualIndexTarget by remember(displayTotal, canLoop) {
        mutableFloatStateOf(mergedIndex.toFloat())
    }
    var visualIndexDirection by remember(displayTotal, canLoop) {
        mutableFloatStateOf(0f)
    }
    val rootScope = remember { NativeCarouselPartScope(NativeCarouselPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeCarouselPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeCarouselStyle() || interactions != NativeCarouselInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }

    LaunchedEffect(displayTotal, currentIndex) {
        if (currentIndex == null) {
            uncontrolledIndex = nativeCarouselClampIndex(uncontrolledIndex, displayTotal)
        }
    }

    LaunchedEffect(mergedIndex, canLoop, displayTotal) {
        val visualTargetIndex = nativeCarouselNormalizedLoopIndex(visualIndexTarget, displayTotal)
        val targetAlreadySynced = canLoop && visualTargetIndex == mergedIndex
        if (targetAlreadySynced) return@LaunchedEffect
        val nextTarget = if (canLoop) {
            nativeCarouselDirectionalLoopIndex(
                index = mergedIndex,
                anchor = visualIndexTarget,
                total = displayTotal,
                direction = mergedIndex - visualTargetIndex,
            )
        } else {
            mergedIndex.toFloat()
        }
        visualIndexDirection = nextTarget - visualIndexTarget
        visualIndexTarget = nextTarget
    }

    fun updateIndex(target: Int, loopNavigation: Boolean = false) {
        if (displayTotal <= 0) return
        val bounded = nativeCarouselBoundedIndex(
            target = target,
            total = displayTotal,
            loopNavigation = loopNavigation && canLoop,
        )
        val last = latestIndex
        if (bounded != last) {
            val nextTarget = if (canLoop) {
                nativeCarouselDirectionalLoopIndex(
                    index = bounded,
                    anchor = visualIndexTarget,
                    total = displayTotal,
                    direction = target - last,
                )
            } else {
                bounded.toFloat()
            }
            visualIndexDirection = nextTarget - visualIndexTarget
            visualIndexTarget = nextTarget
            if (currentIndex == null) uncontrolledIndex = bounded
            latestOnUpdate?.invoke(bounded, last)
        }
    }

    fun prev() {
        if (canLoop || mergedIndex > 0) updateIndex(mergedIndex - 1, loopNavigation = true)
    }

    fun next() {
        if (canLoop || mergedIndex < displayTotal - 1) updateIndex(mergedIndex + 1, loopNavigation = true)
    }

    val state = remember(mergedIndex, displayTotal, canLoop) {
        NativeCarouselState(
            total = displayTotal,
            currentIndex = mergedIndex,
            canPrev = canLoop || mergedIndex > 0,
            canNext = canLoop || mergedIndex < displayTotal - 1,
            toAction = { updateIndex(it) },
            prevAction = ::prev,
            nextAction = ::next,
        )
    }
    val latestState by rememberUpdatedState(state)

    DisposableEffect(controller) {
        controller.currentIndexProvider = { latestState.currentIndex }
        controller.toAction = { latestState.to(it) }
        controller.prevAction = { latestState.prev() }
        controller.nextAction = { latestState.next() }
        onDispose {
            controller.currentIndexProvider = null
            controller.toAction = null
            controller.prevAction = null
            controller.nextAction = null
        }
    }

    var hovered by remember { mutableStateOf(false) }
    LaunchedEffect(autoplay, intervalMillis, transitionDurationMillis, displayTotal, hovered, dragging, mergedIndex, canLoop) {
        if (
            !autoplay || hovered || dragging || displayTotal < 2 ||
            (!canLoop && mergedIndex >= displayTotal - 1)
        ) {
            return@LaunchedEffect
        }
        val autoplayDelay = nativeCarouselAutoplayDelay(intervalMillis, transitionDurationMillis)
        while (true) {
            delay(autoplayDelay)
            next()
        }
    }

    val animatedIndex = animateFloatAsState(
        targetValue = if (canLoop) visualIndexTarget else mergedIndex.toFloat(),
        animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
        label = "native-carousel-index",
    )
    val animatedDragOffsetPx = animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = tween(
            durationMillis = if (dragging) 0 else transitionDurationMillis.coerceAtLeast(0),
            easing = NativeCarouselEasing,
        ),
        label = "native-carousel-drag-offset",
    )
    val rootState = nativeCarouselPartState(
        scope = rootScope,
        direction = direction,
        effect = effect,
        dragging = dragging,
        selected = total > 0,
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )
    NativeComponentInspection(
        component = "NativeCarousel",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "direction" to nativeInspectionChoice(direction),
            "effect" to nativeInspectionChoice(effect),
            "dragging" to nativeInspectionBoolean(dragging),
            "currentIndex" to nativeInspectionNumber(mergedIndex),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .clipToBounds()
            .then(
                if (supportsMouseHover) {
                    Modifier
                        .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                        .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                } else {
                    Modifier
                },
            )
            .then(
                if (mousewheel) {
                    Modifier.nativeOnPointerEvent(PointerEventType.Scroll, pass = PointerEventPass.Initial) { event ->
                        val delta = event.changes.firstOrNull()?.scrollDelta ?: return@nativeOnPointerEvent
                        val relevant = if (direction == NativeCarouselDirection.Vertical) {
                            delta.y
                        } else if (abs(delta.x) > abs(delta.y)) {
                            delta.x
                        } else {
                            delta.y
                        }
                        event.changes.forEach { it.consume() }
                        wheelDeltaAccumulator += relevant
                        val now = clockStart.elapsedNow().inWholeMilliseconds
                        val cooldown = max(
                            NativeCarouselWheelMinCooldownMillis,
                            transitionDurationMillis.coerceAtLeast(0).toLong(),
                        )
                        if (
                            abs(wheelDeltaAccumulator) >= NativeCarouselWheelResponseStep
                            && now - lastWheelSwitchAtMillis >= cooldown
                        ) {
                            if (wheelDeltaAccumulator > 0f) next() else prev()
                            wheelDeltaAccumulator = 0f
                            lastWheelSwitchAtMillis = now
                        }
                    }
                } else {
                    Modifier
                },
            )
            .then(
                if (draggable || touchable) {
                    Modifier.pointerInput(
                        direction,
                        layoutDirection,
                        draggable,
                        touchable,
                        mergedIndex,
                        displayTotal,
                        canLoop,
                        effect,
                        safeSlidesPerView,
                        centeredSlides,
                        viewportMainPx,
                        spacePx,
                        safeSlides,
                    ) {
                        awaitEachGesture {
                            nativeCarouselAwaitDragGesture(
                                direction = direction,
                                layoutDirection = layoutDirection,
                                draggable = draggable,
                                touchable = touchable,
                                onDragStart = {
                                    dragOffsetPx = 0f
                                    dragging = true
                                    dragStartedAtMillis = clockStart.elapsedNow().inWholeMilliseconds
                                },
                                onDrag = { delta ->
                                    val maxOffset = viewportMainPx.toFloat().coerceAtLeast(1f)
                                    dragOffsetPx = (dragOffsetPx + delta).coerceIn(-maxOffset, maxOffset)
                                },
                                onDragEnd = {
                                    val elapsed = (clockStart.elapsedNow().inWholeMilliseconds - dragStartedAtMillis)
                                        .coerceAtLeast(1L)
                                    val velocity = dragOffsetPx / elapsed.toFloat()
                                    val nearestIndex = if (!canLoop && effect == NativeCarouselEffect.Slide) {
                                        nativeCarouselDragDestination(
                                            currentIndex = mergedIndex,
                                            dragOffsetPx = dragOffsetPx,
                                            viewportMainPx = viewportMainPx,
                                            displayTotal = displayTotal,
                                            slides = safeSlides,
                                            slidesPerView = safeSlidesPerView,
                                            centeredSlides = centeredSlides,
                                            direction = direction,
                                            spacePx = spacePx,
                                        )
                                    } else {
                                        mergedIndex
                                    }
                                    when {
                                        nearestIndex != mergedIndex -> updateIndex(nearestIndex)
                                        dragOffsetPx > viewportMainPx * 0.5f || velocity > 0.4f -> prev()
                                        dragOffsetPx < -viewportMainPx * 0.5f || velocity < -0.4f -> next()
                                    }
                                    dragging = false
                                    dragStartedAtMillis = 0L
                                    dragOffsetPx = 0f
                                },
                                onDragCancel = {
                                    dragging = false
                                    dragStartedAtMillis = 0L
                                    dragOffsetPx = 0f
                                },
                            )
                        }
                    }
                } else {
                    Modifier
                },
            )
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
        NativeCarouselSlides(
            slides = safeSlides,
            index = mergedIndex,
            displayIndex = animatedIndex,
            displayTotal = displayTotal,
            direction = direction,
            effect = effect,
            slidesPerView = safeSlidesPerView,
            centeredSlides = centeredSlides,
            spaceBetween = spaceBetween,
            dragOffsetPx = animatedDragOffsetPx,
            loop = canLoop,
            slideLoop = canLoop,
            autoSlides = safeSlidesPerView == null && !centeredSlides,
            loopDirection = when {
                dragOffsetPx > 0f -> -1f
                dragOffsetPx < 0f -> 1f
                else -> visualIndexDirection
            },
            prevSlideScale = prevSlideScale,
            nextSlideScale = nextSlideScale,
            transitionDurationMillis = transitionDurationMillis,
            viewportMainPx = viewportMainPx,
            onSlideClick = { slideIndex ->
                updateIndex(slideIndex)
            },
            onViewportMainSize = { viewportMainPx = it },
            modifier = nativeCarouselPartModifier(
                scope = NativeCarouselPartScope(NativeCarouselPart.Slides),
                style = style,
                dispatcher = dispatcher,
                hovered = hoveredParts,
                direction = direction,
                effect = effect,
                dragging = dragging,
                selected = true,
                enabled = hasCustomization,
            ).fillMaxSize(),
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            dragging = dragging,
            hasCustomization = hasCustomization,
        )

        if (showDots && displayTotal > 1) {
            if (dots != null) {
                dots(state)
            } else {
                NativeCarouselDots(
                    state = state,
                    type = dotType,
                    placement = dotPlacement,
                    trigger = trigger,
                    keyboard = keyboard,
                    direction = direction,
                    showArrow = showArrow,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    effect = effect,
                    dragging = dragging,
                    hasCustomization = hasCustomization,
                )
            }
        }

        if (showArrow && displayTotal > 1) {
            if (arrow != null) {
                arrow(state)
            } else {
                NativeCarouselArrowGroup(
                    state = state,
                    placement = dotPlacement,
                    direction = direction,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    effect = effect,
                    dragging = dragging,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
    }
}

@Composable
fun NativeCarousel(
    modifier: Modifier = Modifier,
    defaultIndex: Int = 0,
    currentIndex: Int? = null,
    onUpdateCurrentIndex: ((currentIndex: Int, lastIndex: Int) -> Unit)? = null,
    showArrow: Boolean = false,
    dotType: NativeCarouselDotType = NativeCarouselDotType.Dot,
    dotPlacement: NativeCarouselDotPlacement = NativeCarouselDotPlacement.Bottom,
    slidesPerView: Float? = 1f,
    spaceBetween: Dp = 0.dp,
    centeredSlides: Boolean = false,
    direction: NativeCarouselDirection = NativeCarouselDirection.Horizontal,
    autoplay: Boolean = false,
    intervalMillis: Long = 5_000L,
    loop: Boolean = true,
    effect: NativeCarouselEffect = NativeCarouselEffect.Slide,
    showDots: Boolean = true,
    trigger: NativeCarouselTrigger = NativeCarouselTrigger.Click,
    transitionDurationMillis: Int = 300,
    draggable: Boolean = false,
    touchable: Boolean = true,
    mousewheel: Boolean = false,
    keyboard: Boolean = false,
    prevSlideScale: Float = 0.82f,
    nextSlideScale: Float = 0.82f,
    controller: NativeCarouselController = rememberNativeCarouselController(),
    arrow: (@Composable BoxScope.(NativeCarouselState) -> Unit)? = null,
    dots: (@Composable BoxScope.(NativeCarouselState) -> Unit)? = null,
    style: NativeCarouselStyle = NativeCarouselStyle(),
    interactions: NativeCarouselInteractions = NativeCarouselInteractions(),
    content: @Composable NativeCarouselDslScope.() -> Unit,
) {
    val scope = NativeCarouselDslScope()
    scope.content()
    NativeCarousel(
        modifier = modifier,
        defaultIndex = defaultIndex,
        currentIndex = currentIndex,
        onUpdateCurrentIndex = onUpdateCurrentIndex,
        showArrow = showArrow,
        dotType = dotType,
        dotPlacement = dotPlacement,
        slidesPerView = slidesPerView,
        spaceBetween = spaceBetween,
        centeredSlides = centeredSlides,
        direction = direction,
        autoplay = autoplay,
        intervalMillis = intervalMillis,
        loop = loop,
        effect = effect,
        showDots = showDots,
        trigger = trigger,
        transitionDurationMillis = transitionDurationMillis,
        draggable = draggable,
        touchable = touchable,
        mousewheel = mousewheel,
        keyboard = keyboard,
        prevSlideScale = prevSlideScale,
        nextSlideScale = nextSlideScale,
        controller = controller,
        arrow = arrow,
        dots = dots,
        style = style,
        interactions = interactions,
        content = scope.items.toList(),
    )
}

/**
 * @author ltty
 */
class NativeCarouselDslScope internal constructor() {
    internal val items = mutableListOf<NativeCarouselSlide>()

    fun item(
        key: Any = items.size,
        widthFraction: Float? = null,
        heightFraction: Float? = null,
        content: @Composable BoxScope.(NativeCarouselItemScope) -> Unit,
    ) {
        items += NativeCarouselSlide(
            key = key,
            widthFraction = widthFraction,
            heightFraction = heightFraction,
            content = content,
        )
    }
}

internal fun nativeCarouselTriggerForCapabilities(
    trigger: NativeCarouselTrigger,
    supportsMouseHover: Boolean,
): NativeCarouselTrigger {
    return if (trigger == NativeCarouselTrigger.Hover && !supportsMouseHover) {
        NativeCarouselTrigger.Click
    } else {
        trigger
    }
}

internal fun nativeCarouselPointerDragEnabled(
    pointerType: PointerType,
    draggable: Boolean,
    touchable: Boolean,
): Boolean {
    return when (pointerType) {
        PointerType.Mouse -> draggable
        PointerType.Touch, PointerType.Stylus, PointerType.Eraser -> touchable
        else -> draggable || touchable
    }
}

internal fun nativeCarouselMainAxisDelta(
    direction: NativeCarouselDirection,
    layoutDirection: LayoutDirection,
    offset: Offset,
): Float {
    return when (direction) {
        NativeCarouselDirection.Vertical -> offset.y
        NativeCarouselDirection.Horizontal -> if (layoutDirection == LayoutDirection.Ltr) offset.x else -offset.x
    }
}

private suspend fun AwaitPointerEventScope.nativeCarouselAwaitDragGesture(
    direction: NativeCarouselDirection,
    layoutDirection: LayoutDirection,
    draggable: Boolean,
    touchable: Boolean,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
    if (!nativeCarouselPointerDragEnabled(down.type, draggable, touchable)) return
    if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return

    val startPosition = down.position
    var lastPosition = startPosition
    var started = false
    while (true) {
        val event = awaitPointerEvent(pass = PointerEventPass.Main)
        val change = event.changes.firstOrNull { it.id == down.id }
        if (change == null) {
            if (started) onDragCancel()
            return
        }
        if (!change.pressed) {
            if (started) onDragEnd()
            return
        }
        if (change.isConsumed) {
            if (started) onDragCancel()
            return
        }

        val totalOffset = change.position - startPosition
        val totalMain = nativeCarouselMainAxisDelta(direction, layoutDirection, totalOffset)
        val totalCross = when (direction) {
            NativeCarouselDirection.Horizontal -> totalOffset.y
            NativeCarouselDirection.Vertical -> totalOffset.x
        }
        if (!started) {
            val slop = viewConfiguration.touchSlop
            if (abs(totalCross) > slop && abs(totalCross) > abs(totalMain)) return
            if (abs(totalMain) <= slop) {
                lastPosition = change.position
                continue
            }
            started = true
            onDragStart()
            val overSlop = totalMain - sign(totalMain) * slop
            if (overSlop != 0f) onDrag(overSlop)
            change.consume()
        } else {
            val delta = nativeCarouselMainAxisDelta(
                direction = direction,
                layoutDirection = layoutDirection,
                offset = change.position - lastPosition,
            )
            if (delta != 0f) onDrag(delta)
            change.consume()
        }
        lastPosition = change.position
    }
}

internal fun nativeCarouselClampIndex(index: Int, total: Int): Int {
    return if (total <= 0) 0 else index.coerceIn(0, total - 1)
}

internal fun nativeCarouselBoundedIndex(
    target: Int,
    total: Int,
    loopNavigation: Boolean,
): Int {
    if (total <= 0) return 0
    return if (loopNavigation) {
        ((target % total) + total) % total
    } else {
        target.coerceIn(0, total - 1)
    }
}

internal fun nativeCarouselAutoplayDelay(
    intervalMillis: Long,
    transitionDurationMillis: Int,
): Long {
    return max(
        NativeCarouselMinAutoplayDelayMillis,
        max(intervalMillis.coerceAtLeast(0L), transitionDurationMillis.coerceAtLeast(0).toLong()),
    )
}

internal fun nativeCarouselKeyboardAction(
    direction: NativeCarouselDirection,
    key: Key,
): NativeCarouselKeyboardAction {
    if (key == Key.Enter || key == Key.Spacebar) return NativeCarouselKeyboardAction.Select
    return when (direction) {
        NativeCarouselDirection.Horizontal -> when (key) {
            Key.DirectionLeft, Key.PageDown -> NativeCarouselKeyboardAction.Previous
            Key.DirectionRight, Key.PageUp -> NativeCarouselKeyboardAction.Next
            else -> NativeCarouselKeyboardAction.None
        }

        NativeCarouselDirection.Vertical -> when (key) {
            Key.DirectionDown, Key.PageDown -> NativeCarouselKeyboardAction.Previous
            Key.DirectionUp, Key.PageUp -> NativeCarouselKeyboardAction.Next
            else -> NativeCarouselKeyboardAction.None
        }
    }
}

@Composable
private fun NativeCarouselSlides(
    slides: List<NativeCarouselSlide>,
    index: Int,
    displayIndex: State<Float>,
    displayTotal: Int,
    direction: NativeCarouselDirection,
    effect: NativeCarouselEffect,
    slidesPerView: Float?,
    centeredSlides: Boolean,
    spaceBetween: Dp,
    dragOffsetPx: State<Float>,
    loop: Boolean,
    slideLoop: Boolean,
    autoSlides: Boolean,
    loopDirection: Float,
    prevSlideScale: Float,
    nextSlideScale: Float,
    transitionDurationMillis: Int,
    viewportMainPx: Int,
    onSlideClick: (Int) -> Unit,
    onViewportMainSize: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: NativeCarouselStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCarouselPartScope>,
    hoveredParts: MutableMap<NativeCarouselPartScope, Boolean>,
    dragging: Boolean,
    hasCustomization: Boolean,
) {
    Layout(
        modifier = modifier,
        content = {
            slides.forEachIndexed { slideIndex, slide ->
                key(slide.key) {
                    val prev = nativeCarouselPrevIndex(index, slides.size, loop)
                    val next = nativeCarouselNextIndex(index, slides.size, loop)
                    val scope = remember(index, slideIndex, prev, next) {
                        NativeCarouselItemScope(
                            index = slideIndex,
                            isPrev = slideIndex == prev,
                            isNext = slideIndex == next,
                            isActive = slideIndex == index,
                        )
                    }
                    val isCardSide = slideIndex == prev || slideIndex == next
                    val targetAlpha = when (effect) {
                        NativeCarouselEffect.Fade, NativeCarouselEffect.Custom -> if (slideIndex == index) 1f else 0f
                        NativeCarouselEffect.Card -> when {
                            slideIndex == index -> 1f
                            isCardSide -> 0.4f
                            else -> 0f
                        }

                        NativeCarouselEffect.Slide -> 1f
                    }
                    val alpha = animateFloatAsState(
                        targetValue = targetAlpha,
                        animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
                        label = "native-carousel-slide-alpha",
                    )
                    val cardOffsetUnit = animateFloatAsState(
                        targetValue = when {
                            effect != NativeCarouselEffect.Card -> 0f
                            slideIndex == prev -> -1f
                            slideIndex == next -> 1f
                            else -> 0f
                        },
                        animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
                        label = "native-carousel-card-offset",
                    )
                    val scale = animateFloatAsState(
                        targetValue = when (effect) {
                            NativeCarouselEffect.Custom -> if (slideIndex == index) 1f else 0.8f
                            NativeCarouselEffect.Card -> when {
                                slideIndex == index -> 1f
                                slideIndex == prev -> prevSlideScale
                                slideIndex == next -> nextSlideScale
                                else -> min(prevSlideScale, nextSlideScale) * 0.78f
                            }

                            NativeCarouselEffect.Fade, NativeCarouselEffect.Slide -> 1f
                        },
                        animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
                        label = "native-carousel-slide-scale",
                    )
                    val clickInteraction = remember { MutableInteractionSource() }
                    val partScope = remember(slide.key, slideIndex) {
                        NativeCarouselPartScope(
                            part = NativeCarouselPart.Slide,
                            slideKey = slide.key,
                            index = slideIndex,
                        )
                    }
                    Box(
                        modifier = nativeCarouselPartModifier(
                            scope = partScope,
                            style = style,
                            dispatcher = dispatcher,
                            hovered = hoveredParts,
                            direction = direction,
                            effect = effect,
                            dragging = dragging,
                            selected = slideIndex == index,
                            enabled = hasCustomization,
                        )
                            .fillMaxSize()
                            .graphicsLayer {
                                this.alpha = alpha.value
                                if (effect == NativeCarouselEffect.Custom || effect == NativeCarouselEffect.Card) {
                                    scaleX = scale.value
                                    scaleY = scale.value
                                }
                                if (effect == NativeCarouselEffect.Card) {
                                    // Naive adds translateZ for card depth; Compose approximates it with scale and own-size offset.
                                    val slideMainPx = (viewportMainPx.toFloat() * slide.mainSizeFraction(direction)).coerceAtLeast(1f)
                                    val offsetPx = cardOffsetUnit.value * slideMainPx / 2f
                                    if (direction == NativeCarouselDirection.Horizontal) {
                                        translationX = offsetPx
                                    } else {
                                        translationY = offsetPx
                                    }
                                }
                            }
                            .zIndex(
                                when {
                                    slideIndex == index -> 2f
                                    isCardSide -> 1f
                                    else -> 0f
                                },
                            )
                            .then(
                                if (effect == NativeCarouselEffect.Card && isCardSide) {
                                    Modifier
                                        .pointerHoverIcon(nativeClickablePointerIcon(true))
                                        .clickable(
                                            indication = null,
                                            interactionSource = clickInteraction,
                                            role = Role.Button,
                                            onClick = { onSlideClick(slideIndex) },
                                        )
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        slide.content(this, scope)
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth.takeIf { it != Constraints.Infinity } ?: constraints.minWidth
        val height = constraints.maxHeight.takeIf { it != Constraints.Infinity } ?: constraints.minHeight
        val horizontal = direction == NativeCarouselDirection.Horizontal
        onViewportMainSize(if (horizontal) width else height)
        val spacePx = spaceBetween.roundToPx()
        val measured = measurables.mapIndexed { slideIndex, measurable ->
            val slide = slides[slideIndex]
            val widthFraction = slide.widthFraction.nativeCarouselValidFractionOrNull()
            val heightFraction = slide.heightFraction.nativeCarouselValidFractionOrNull()
            val childWidth = when {
                effect == NativeCarouselEffect.Slide && horizontal && slidesPerView != null && !centeredSlides -> {
                    ((width - ((slidesPerView - 1f) * spacePx)) / slidesPerView).roundToInt().coerceAtLeast(1)
                }

                widthFraction != null -> {
                    (width * widthFraction).roundToInt().coerceAtLeast(1)
                }
                else -> width
            }
            val childHeight = when {
                effect == NativeCarouselEffect.Slide && !horizontal && slidesPerView != null && !centeredSlides -> {
                    ((height - ((slidesPerView - 1f) * spacePx)) / slidesPerView).roundToInt().coerceAtLeast(1)
                }

                heightFraction != null -> {
                    (height * heightFraction).roundToInt().coerceAtLeast(1)
                }
                else -> height
            }
            measurable.measure(
                Constraints.fixed(
                    width = childWidth.coerceAtLeast(1),
                    height = childHeight.coerceAtLeast(1),
                ),
            )
        }
        layout(width, height) {
            val resolvedDisplayIndex = displayIndex.value
            val resolvedDragOffsetPx = if (effect == NativeCarouselEffect.Slide) dragOffsetPx.value else 0f
            when (effect) {
                NativeCarouselEffect.Slide -> placeSlideEffect(
                    placeables = measured,
                    index = index,
                    displayIndex = resolvedDisplayIndex,
                    displayTotal = displayTotal,
                    horizontal = horizontal,
                    centeredSlides = centeredSlides,
                    spacePx = spacePx,
                    dragOffsetPx = resolvedDragOffsetPx,
                    loop = slideLoop,
                    autoSlides = autoSlides,
                    loopDirection = loopDirection,
                    width = width,
                    height = height,
                )

                NativeCarouselEffect.Fade, NativeCarouselEffect.Custom -> {
                    measured.forEach { placeable ->
                        placeable.placeRelative((width - placeable.width) / 2, (height - placeable.height) / 2)
                    }
                }

                NativeCarouselEffect.Card -> placeCenteredEffect(
                    placeables = measured,
                    width = width,
                    height = height,
                )
            }
        }
    }
}

private fun Placeable.PlacementScope.placeSlideEffect(
    placeables: List<Placeable>,
    index: Int,
    displayIndex: Float,
    displayTotal: Int,
    horizontal: Boolean,
    centeredSlides: Boolean,
    spacePx: Int,
    dragOffsetPx: Float,
    loop: Boolean,
    autoSlides: Boolean,
    loopDirection: Float,
    width: Int,
    height: Int,
) {
    if (loop && placeables.size > 1) {
        val mainUnit = (if (horizontal) placeables.first().width else placeables.first().height) + spacePx
        placeables.forEachIndexed { slideIndex, placeable ->
            val virtualIndex = nativeCarouselDirectionalLoopCoordinate(
                slideIndex = slideIndex,
                displayIndex = displayIndex,
                total = placeables.size,
                direction = loopDirection,
            )
            val relative = virtualIndex - displayIndex
            val mainOffset = (relative * mainUnit + dragOffsetPx).roundToInt()
            val crossOffset = if (centeredSlides) {
                if (horizontal) (height - placeable.height) / 2 else (width - placeable.width) / 2
            } else {
                0
            }
            if (horizontal) {
                placeable.placeRelative(mainOffset, crossOffset)
            } else {
                placeable.placeRelative(crossOffset, mainOffset)
            }
        }
        return
    }

    val translate = nativeCarouselTranslateForDisplayIndex(
        placeables = placeables,
        displayIndex = displayIndex,
        displayTotal = displayTotal,
        horizontal = horizontal,
        centeredSlides = centeredSlides,
        autoSlides = autoSlides,
        spacePx = spacePx,
        width = width,
        height = height,
    )
    val normalizedBase = -translate + dragOffsetPx
    var cursor = normalizedBase.roundToInt()
    placeables.forEach { placeable ->
        val crossOffset = if (centeredSlides) {
            if (horizontal) (height - placeable.height) / 2 else (width - placeable.width) / 2
        } else {
            0
        }
        if (horizontal) {
            placeable.placeRelative(cursor, crossOffset)
            cursor += placeable.width + spacePx
        } else {
            placeable.placeRelative(crossOffset, cursor)
            cursor += placeable.height + spacePx
        }
    }
}

private fun nativeCarouselTranslateForDisplayIndex(
    placeables: List<Placeable>,
    displayIndex: Float,
    displayTotal: Int,
    horizontal: Boolean,
    centeredSlides: Boolean,
    autoSlides: Boolean,
    spacePx: Int,
    width: Int,
    height: Int,
): Float {
    if (placeables.isEmpty() || displayTotal <= 0) return 0f
    val maxIndex = (displayTotal - 1).coerceAtLeast(0)
    val clampedIndex = displayIndex.coerceIn(0f, maxIndex.toFloat())
    val lower = floor(clampedIndex).toInt().coerceIn(0, maxIndex)
    val upper = ceil(clampedIndex).toInt().coerceIn(0, maxIndex)
    val fraction = clampedIndex - lower
    val lowerTranslate = nativeCarouselTranslateAt(
        index = lower,
        placeables = placeables,
        displayTotal = displayTotal,
        horizontal = horizontal,
        centeredSlides = centeredSlides,
        autoSlides = autoSlides,
        spacePx = spacePx,
        width = width,
        height = height,
    )
    val upperTranslate = nativeCarouselTranslateAt(
        index = upper,
        placeables = placeables,
        displayTotal = displayTotal,
        horizontal = horizontal,
        centeredSlides = centeredSlides,
        autoSlides = autoSlides,
        spacePx = spacePx,
        width = width,
        height = height,
    )
    return lowerTranslate + (upperTranslate - lowerTranslate) * fraction
}

private fun nativeCarouselTranslateAt(
    index: Int,
    placeables: List<Placeable>,
    displayTotal: Int,
    horizontal: Boolean,
    centeredSlides: Boolean,
    autoSlides: Boolean,
    spacePx: Int,
    width: Int,
    height: Int,
): Float {
    val translates = nativeCarouselSlideTranslates(
        mainSizes = placeables.map { if (horizontal) it.width.toFloat() else it.height.toFloat() },
        viewport = if (horizontal) width.toFloat() else height.toFloat(),
        centeredSlides = centeredSlides,
        spacePx = spacePx.toFloat(),
    )
    if (translates.isEmpty()) return 0f
    val lastIndex = (displayTotal - 1).coerceAtLeast(0)
    return if (autoSlides && index >= lastIndex) {
        nativeCarouselLastViewTranslate(
            mainSizes = placeables.map { if (horizontal) it.width.toFloat() else it.height.toFloat() },
            translates = translates,
            viewport = if (horizontal) width.toFloat() else height.toFloat(),
        )
    } else {
        translates[index.coerceIn(0, translates.lastIndex)]
    }
}

internal fun nativeCarouselSlideTranslates(
    mainSizes: List<Float>,
    viewport: Float,
    centeredSlides: Boolean,
    spacePx: Float,
): List<Float> {
    var previousTranslate = 0f
    return mainSizes.map { slideSize ->
        var translate = previousTranslate
        if (centeredSlides) {
            translate += (slideSize - viewport) / 2f
        }
        previousTranslate += slideSize + spacePx
        translate
    }
}

internal fun nativeCarouselLastViewTranslate(
    mainSizes: List<Float>,
    translates: List<Float>,
    viewport: Float,
): Float {
    val lastTranslate = translates.lastOrNull() ?: return 0f
    val lastSize = mainSizes.lastOrNull() ?: return 0f
    return (lastTranslate + lastSize - viewport).coerceAtLeast(0f)
}

internal fun nativeCarouselAutoDisplayTotal(
    mainSizes: List<Float>,
    viewport: Float,
    spacePx: Float,
): Int {
    if (mainSizes.isEmpty() || viewport <= 0f) return mainSizes.size
    val translates = nativeCarouselSlideTranslates(
        mainSizes = mainSizes,
        viewport = viewport,
        centeredSlides = false,
        spacePx = spacePx,
    )
    var lastViewSize = mainSizes.last()
    var index = mainSizes.size
    while (index > 1 && lastViewSize < viewport) {
        index -= 1
        lastViewSize += translates[index] - translates[index - 1]
    }
    return (index + 1).coerceIn(1, mainSizes.size)
}

internal fun nativeCarouselDragDestination(
    currentIndex: Int,
    dragOffsetPx: Float,
    viewportMainPx: Int,
    displayTotal: Int,
    slides: List<NativeCarouselSlide>,
    slidesPerView: Float?,
    centeredSlides: Boolean,
    direction: NativeCarouselDirection,
    spacePx: Float,
): Int {
    if (displayTotal <= 0 || slides.isEmpty() || viewportMainPx <= 0 || dragOffsetPx == 0f) {
        return nativeCarouselClampIndex(currentIndex, displayTotal)
    }
    val viewport = viewportMainPx.toFloat()
    val mainSizes = if (slidesPerView != null && !centeredSlides) {
        val slideSize = ((viewport - (slidesPerView - 1f) * spacePx) / slidesPerView).coerceAtLeast(1f)
        List(slides.size) { slideSize }
    } else {
        slides.map { slide -> viewport * slide.mainSizeFraction(direction) }
    }
    val translates = nativeCarouselSlideTranslates(
        mainSizes = mainSizes,
        viewport = viewport,
        centeredSlides = centeredSlides,
        spacePx = spacePx,
    )
    if (translates.isEmpty()) return nativeCarouselClampIndex(currentIndex, displayTotal)

    fun translateAt(index: Int): Float {
        return if (slidesPerView == null && !centeredSlides && index >= displayTotal - 1) {
            nativeCarouselLastViewTranslate(mainSizes, translates, viewport)
        } else {
            translates[index.coerceIn(0, translates.lastIndex)]
        }
    }

    val boundedCurrent = nativeCarouselClampIndex(currentIndex, displayTotal)
    val targetTranslate = translateAt(boundedCurrent) - dragOffsetPx
    return (0 until displayTotal).minBy { candidate -> abs(translateAt(candidate) - targetTranslate) }
}

private fun NativeCarouselSlide.mainSizeFraction(
    direction: NativeCarouselDirection,
): Float {
    return (when (direction) {
        NativeCarouselDirection.Horizontal -> widthFraction
        NativeCarouselDirection.Vertical -> heightFraction
    }).nativeCarouselValidFractionOrNull() ?: 1f
}

private fun Float?.nativeCarouselValidFractionOrNull(): Float? {
    return this?.takeIf { it.isFinite() && it > 0f }
}

private fun Placeable.PlacementScope.placeCenteredEffect(
    placeables: List<Placeable>,
    width: Int,
    height: Int,
) {
    placeables.forEach { placeable ->
        placeable.placeRelative((width - placeable.width) / 2, (height - placeable.height) / 2)
    }
}

@Composable
private fun BoxScope.NativeCarouselDots(
    state: NativeCarouselState,
    type: NativeCarouselDotType,
    placement: NativeCarouselDotPlacement,
    trigger: NativeCarouselTrigger,
    keyboard: Boolean,
    direction: NativeCarouselDirection,
    showArrow: Boolean,
    style: NativeCarouselStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCarouselPartScope>,
    hoveredParts: MutableMap<NativeCarouselPartScope, Boolean>,
    effect: NativeCarouselEffect,
    dragging: Boolean,
    hasCustomization: Boolean,
) {
    val tokens = NativeThemeDefaults.semantic.carousel
    val locale = NativeThemeDefaults.locale
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val resolvedTrigger = nativeCarouselTriggerForCapabilities(trigger, supportsMouseHover)
    val focusRequesters = remember(state.total) { List(state.total) { FocusRequester() } }
    val verticalPlacement = placement == NativeCarouselDotPlacement.Left || placement == NativeCarouselDotPlacement.Right
    val arrangement = Arrangement.spacedBy(8.dp)
    val modifier = nativeCarouselPartModifier(
        scope = NativeCarouselPartScope(NativeCarouselPart.Dots),
        style = style,
        dispatcher = dispatcher,
        hovered = hoveredParts,
        direction = direction,
        effect = effect,
        dragging = dragging,
        selected = true,
        enabled = hasCustomization,
    )
        .align(placement.dotAlignment(showArrow))
        .padding(placement.dotPadding(showArrow))
        .semantics {
            contentDescription = locale.t("carousel.dots", fallback = "Carousel dots")
        }
    if (verticalPlacement) {
        Column(
            modifier = modifier,
            verticalArrangement = arrangement,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            repeat(state.total) { dotIndex ->
                NativeCarouselDot(
                    active = dotIndex == state.currentIndex,
                    type = type,
                    vertical = true,
                    tokens = tokens,
                    trigger = resolvedTrigger,
                    supportsMouseHover = supportsMouseHover,
                    keyboard = keyboard,
                    direction = direction,
                    focusRequester = focusRequesters[dotIndex],
                    contentDescription = locale.t(
                        "carousel.page",
                        args = mapOf("index" to dotIndex + 1),
                        fallback = "Carousel page ${dotIndex + 1}",
                    ),
                    onSelect = { state.to(dotIndex) },
                    onPrev = {
                        if (state.canPrev) {
                            val target = if (state.currentIndex > 0) state.currentIndex - 1 else state.total - 1
                            state.prev()
                            focusRequesters[target].requestFocus()
                        }
                    },
                    onNext = {
                        if (state.canNext) {
                            val target = if (state.currentIndex < state.total - 1) state.currentIndex + 1 else 0
                            state.next()
                            focusRequesters[target].requestFocus()
                        }
                    },
                    index = dotIndex,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    effect = effect,
                    dragging = dragging,
                    hasCustomization = hasCustomization,
                )
            }
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = arrangement,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(state.total) { dotIndex ->
                NativeCarouselDot(
                    active = dotIndex == state.currentIndex,
                    type = type,
                    vertical = false,
                    tokens = tokens,
                    trigger = resolvedTrigger,
                    supportsMouseHover = supportsMouseHover,
                    keyboard = keyboard,
                    direction = direction,
                    focusRequester = focusRequesters[dotIndex],
                    contentDescription = locale.t(
                        "carousel.page",
                        args = mapOf("index" to dotIndex + 1),
                        fallback = "Carousel page ${dotIndex + 1}",
                    ),
                    onSelect = { state.to(dotIndex) },
                    onPrev = {
                        if (state.canPrev) {
                            val target = if (state.currentIndex > 0) state.currentIndex - 1 else state.total - 1
                            state.prev()
                            focusRequesters[target].requestFocus()
                        }
                    },
                    onNext = {
                        if (state.canNext) {
                            val target = if (state.currentIndex < state.total - 1) state.currentIndex + 1 else 0
                            state.next()
                            focusRequesters[target].requestFocus()
                        }
                    },
                    index = dotIndex,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    effect = effect,
                    dragging = dragging,
                    hasCustomization = hasCustomization,
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun NativeCarouselDot(
    active: Boolean,
    type: NativeCarouselDotType,
    vertical: Boolean,
    tokens: xyz.labmem.compose.nativeui.theme.NativeCarouselTokens,
    trigger: NativeCarouselTrigger,
    supportsMouseHover: Boolean,
    keyboard: Boolean,
    direction: NativeCarouselDirection,
    focusRequester: FocusRequester,
    contentDescription: String,
    onSelect: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    index: Int,
    style: NativeCarouselStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCarouselPartScope>,
    hoveredParts: MutableMap<NativeCarouselPartScope, Boolean>,
    effect: NativeCarouselEffect,
    dragging: Boolean,
    hasCustomization: Boolean,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered = if (supportsMouseHover) interaction.collectIsHoveredAsState().value else false
    var focused by remember { mutableStateOf(false) }
    val targetColor = when {
        active -> tokens.dotColorActive
        focused -> tokens.dotColorFocus
        hovered -> tokens.dotColorFocus
        else -> tokens.dotColor
    }
    val length by animateDpAsState(
        targetValue = if (type == NativeCarouselDotType.Line && active) tokens.dotLineWidthActive else if (type == NativeCarouselDotType.Line) tokens.dotLineWidth else tokens.dotSize,
        animationSpec = tween(300, easing = NativeCarouselEasing),
        label = "native-carousel-dot-length",
    )
    val width = if (type == NativeCarouselDotType.Line && !vertical) length else if (type == NativeCarouselDotType.Line) 4.dp else tokens.dotSize
    val height = if (type == NativeCarouselDotType.Line && vertical) length else if (type == NativeCarouselDotType.Line) 4.dp else tokens.dotSize
    val partScope = remember(index) { NativeCarouselPartScope(NativeCarouselPart.Dot, index = index) }
    Box(
        modifier = nativeCarouselPartModifier(
            scope = partScope,
            style = style,
            dispatcher = dispatcher,
            hovered = hoveredParts,
            direction = direction,
            effect = effect,
            dragging = dragging,
            selected = active,
            focused = focused,
            enabled = hasCustomization,
        )
            .width(width)
            .height(height)
            .background(targetColor, RoundedCornerShape(999.dp))
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .then(if (supportsMouseHover) Modifier.hoverable(interaction) else Modifier)
            .then(
                if (trigger == NativeCarouselTrigger.Hover && supportsMouseHover) {
                    Modifier.nativeOnPointerEvent(PointerEventType.Enter) { onSelect() }
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = {
                    if (trigger == NativeCarouselTrigger.Click) {
                        dispatcher.performClick(partScope, onSelect)
                    }
                },
            )
            .focusRequester(focusRequester)
            .focusable(interactionSource = interaction)
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val action = nativeCarouselKeyboardAction(direction, event.key)
                if (
                    action != NativeCarouselKeyboardAction.Select &&
                    (event.isShiftPressed || event.isAltPressed || event.isCtrlPressed || event.isMetaPressed)
                ) {
                    return@onPreviewKeyEvent false
                }
                when (action) {
                    NativeCarouselKeyboardAction.Select -> {
                        onSelect()
                        true
                    }

                    NativeCarouselKeyboardAction.Previous -> {
                        if (!keyboard) false else {
                            onPrev()
                            true
                        }
                    }

                    NativeCarouselKeyboardAction.Next -> {
                        if (!keyboard) false else {
                            onNext()
                            true
                        }
                    }

                    NativeCarouselKeyboardAction.None -> false
                }
            }
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
                selected = active
            },
    )
}

@Composable
private fun BoxScope.NativeCarouselArrowGroup(
    state: NativeCarouselState,
    placement: NativeCarouselDotPlacement,
    direction: NativeCarouselDirection,
    style: NativeCarouselStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCarouselPartScope>,
    hoveredParts: MutableMap<NativeCarouselPartScope, Boolean>,
    effect: NativeCarouselEffect,
    dragging: Boolean,
    hasCustomization: Boolean,
) {
    val verticalGroup = placement == NativeCarouselDotPlacement.Left || placement == NativeCarouselDotPlacement.Right
    val locale = NativeThemeDefaults.locale
    val modifier = nativeCarouselPartModifier(
        scope = NativeCarouselPartScope(NativeCarouselPart.Arrows),
        style = style,
        dispatcher = dispatcher,
        hovered = hoveredParts,
        direction = direction,
        effect = effect,
        dragging = dragging,
        selected = true,
        enabled = hasCustomization,
    )
        .align(placement.arrowAlignment())
        .padding(placement.arrowPadding())
    if (verticalGroup) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeCarouselArrowButton(
                forward = false,
                direction = direction,
                enabled = state.canPrev,
                contentDescription = locale.t("carousel.previous", fallback = "Previous carousel page"),
                onClick = state::prev,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                effect = effect,
                dragging = dragging,
                hasCustomization = hasCustomization,
            )
            NativeCarouselArrowButton(
                forward = true,
                direction = direction,
                enabled = state.canNext,
                contentDescription = locale.t("carousel.next", fallback = "Next carousel page"),
                onClick = state::next,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                effect = effect,
                dragging = dragging,
                hasCustomization = hasCustomization,
            )
        }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeCarouselArrowButton(
                forward = false,
                direction = direction,
                enabled = state.canPrev,
                contentDescription = locale.t("carousel.previous", fallback = "Previous carousel page"),
                onClick = state::prev,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                effect = effect,
                dragging = dragging,
                hasCustomization = hasCustomization,
            )
            NativeCarouselArrowButton(
                forward = true,
                direction = direction,
                enabled = state.canNext,
                contentDescription = locale.t("carousel.next", fallback = "Next carousel page"),
                onClick = state::next,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                effect = effect,
                dragging = dragging,
                hasCustomization = hasCustomization,
            )
        }
    }
}

@Composable
private fun NativeCarouselArrowButton(
    forward: Boolean,
    direction: NativeCarouselDirection,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    style: NativeCarouselStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCarouselPartScope>,
    hoveredParts: MutableMap<NativeCarouselPartScope, Boolean>,
    effect: NativeCarouselEffect,
    dragging: Boolean,
    hasCustomization: Boolean,
) {
    val tokens = NativeThemeDefaults.semantic.carousel
    val interaction = remember { MutableInteractionSource() }
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val layoutDirection = LocalLayoutDirection.current
    val hovered = if (supportsMouseHover) interaction.collectIsHoveredAsState().value else false
    val background = if (hovered && enabled) tokens.arrowBackgroundHover else tokens.arrowBackground
    val partScope = remember(forward) {
        NativeCarouselPartScope(if (forward) NativeCarouselPart.Next else NativeCarouselPart.Previous)
    }
    Box(
        modifier = nativeCarouselPartModifier(
            scope = partScope,
            style = style,
            dispatcher = dispatcher,
            hovered = hoveredParts,
            direction = direction,
            effect = effect,
            dragging = dragging,
            disabled = !enabled,
            selected = false,
            enabled = hasCustomization,
        )
            .size(tokens.arrowSize)
            .background(background, RoundedCornerShape(tokens.arrowBorderRadius))
            .alpha(if (enabled) 1f else 0.45f)
            .pointerHoverIcon(nativeClickablePointerIcon(enabled))
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = { dispatcher.performClick(partScope, onClick) },
            )
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(tokens.arrowIconSize)
                .graphicsLayer {
                    rotationZ = when (direction) {
                        NativeCarouselDirection.Horizontal -> {
                            val logicalForward = if (forward) 0f else 180f
                            if (layoutDirection == LayoutDirection.Ltr) logicalForward else logicalForward + 180f
                        }
                        NativeCarouselDirection.Vertical -> if (forward) 90f else -90f
                    }
                }
                .drawWithContent {
                    val strokeWidth = 2.dp.toPx()
                    val pathSize = min(size.width, size.height)
                    drawLine(
                        color = tokens.arrowColor,
                        start = Offset(pathSize * 0.34f, pathSize * 0.22f),
                        end = Offset(pathSize * 0.68f, pathSize * 0.50f),
                        strokeWidth = strokeWidth,
                    )
                    drawLine(
                        color = tokens.arrowColor,
                        start = Offset(pathSize * 0.68f, pathSize * 0.50f),
                        end = Offset(pathSize * 0.34f, pathSize * 0.78f),
                        strokeWidth = strokeWidth,
                    )
                },
        )
    }
}

@Composable
private fun nativeCarouselPartModifier(
    scope: NativeCarouselPartScope,
    style: NativeCarouselStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCarouselPartScope>,
    hovered: MutableMap<NativeCarouselPartScope, Boolean>,
    direction: NativeCarouselDirection,
    effect: NativeCarouselEffect,
    dragging: Boolean,
    disabled: Boolean = false,
    selected: Boolean = false,
    focused: Boolean = false,
    enabled: Boolean,
): Modifier {
    val state = nativeCarouselPartState(
        scope = scope,
        direction = direction,
        effect = effect,
        dragging = dragging,
        disabled = disabled,
        selected = selected,
        focused = focused,
        hovered = hovered[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeCarousel",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[scope] == true,
        onHoverChange = { hovered[scope] = it },
        enabled = enabled,
        stableKey = scope.slideKey ?: scope.index,
        properties = nativeInspectionProperties(
            "index" to scope.index?.let(::nativeInspectionNumber),
            "direction" to nativeInspectionChoice(direction),
            "effect" to nativeInspectionChoice(effect),
            "dragging" to nativeInspectionBoolean(dragging),
        ),
    )
}

private fun NativeCarouselDotPlacement.dotAlignment(showArrow: Boolean): Alignment {
    return when (this) {
        NativeCarouselDotPlacement.Top -> if (showArrow) Alignment.TopStart else Alignment.TopCenter
        NativeCarouselDotPlacement.Bottom -> if (showArrow) Alignment.BottomStart else Alignment.BottomCenter
        NativeCarouselDotPlacement.Left -> if (showArrow) Alignment.TopStart else Alignment.CenterStart
        NativeCarouselDotPlacement.Right -> if (showArrow) Alignment.TopEnd else Alignment.CenterEnd
    }
}

private fun NativeCarouselDotPlacement.dotPadding(showArrow: Boolean): PaddingValues {
    return when (this) {
        NativeCarouselDotPlacement.Top -> if (showArrow) PaddingValues(start = 18.dp, top = 18.dp) else PaddingValues(top = 12.dp)
        NativeCarouselDotPlacement.Bottom -> if (showArrow) PaddingValues(start = 18.dp, bottom = 18.dp) else PaddingValues(bottom = 12.dp)
        NativeCarouselDotPlacement.Left -> if (showArrow) PaddingValues(start = 18.dp, top = 18.dp) else PaddingValues(start = 12.dp)
        NativeCarouselDotPlacement.Right -> if (showArrow) PaddingValues(end = 18.dp, top = 18.dp) else PaddingValues(end = 12.dp)
    }
}

private fun NativeCarouselDotPlacement.arrowAlignment(): Alignment {
    return when (this) {
        NativeCarouselDotPlacement.Top -> Alignment.TopEnd
        NativeCarouselDotPlacement.Bottom -> Alignment.BottomEnd
        NativeCarouselDotPlacement.Left -> Alignment.BottomStart
        NativeCarouselDotPlacement.Right -> Alignment.BottomEnd
    }
}

private fun NativeCarouselDotPlacement.arrowPadding(): PaddingValues {
    return when (this) {
        NativeCarouselDotPlacement.Top -> PaddingValues(top = 12.dp, end = 12.dp)
        NativeCarouselDotPlacement.Bottom -> PaddingValues(bottom = 12.dp, end = 12.dp)
        NativeCarouselDotPlacement.Left -> PaddingValues(start = 12.dp, bottom = 12.dp)
        NativeCarouselDotPlacement.Right -> PaddingValues(end = 12.dp, bottom = 12.dp)
    }
}

internal fun nativeCarouselDisplayTotal(
    total: Int,
    slidesPerView: Float?,
    centeredSlides: Boolean,
    effect: NativeCarouselEffect,
    slides: List<NativeCarouselSlide>,
    direction: NativeCarouselDirection,
    viewportMainPx: Int,
    spacePx: Float,
): Int {
    if (total <= 0) return 0
    if (effect != NativeCarouselEffect.Slide || centeredSlides) return total
    if (slidesPerView == null) {
        if (viewportMainPx <= 0) return total
        return nativeCarouselAutoDisplayTotal(
            mainSizes = slides.map { slide -> viewportMainPx * slide.mainSizeFraction(direction) },
            viewport = viewportMainPx.toFloat(),
            spacePx = spacePx,
        )
    }
    return ceil(max(total - slidesPerView, 0f)).toInt() + 1
}

private fun nativeCarouselPrevIndex(index: Int, total: Int, loop: Boolean): Int {
    if (total <= 0) return -1
    return when {
        index > 0 -> index - 1
        loop -> total - 1
        else -> -1
    }
}

private fun nativeCarouselNextIndex(index: Int, total: Int, loop: Boolean): Int {
    if (total <= 0) return -1
    return when {
        index < total - 1 -> index + 1
        loop -> 0
        else -> -1
    }
}

private fun nativeCarouselNearestLoopIndex(
    index: Int,
    anchor: Float,
    total: Int,
): Float {
    if (total <= 1) return index.toFloat()
    val cycle = total.toFloat()
    val base = index.toFloat()
    val revolution = ((anchor - base) / cycle).roundToInt()
    return listOf(
        base + (revolution - 1) * cycle,
        base + revolution * cycle,
        base + (revolution + 1) * cycle,
    ).minBy { abs(it - anchor) }
}

private fun nativeCarouselDirectionalLoopIndex(
    index: Int,
    anchor: Float,
    total: Int,
    direction: Int,
): Float {
    if (total <= 1) return index.toFloat()
    if (direction == 0) return nativeCarouselNearestLoopIndex(index, anchor, total)
    val cycle = total.toFloat()
    val base = index.toFloat()
    val revolution = ((anchor - base) / cycle).roundToInt()
    val candidates = (-2..2).map { step -> base + (revolution + step) * cycle }
    return if (direction > 0) {
        candidates.filter { it > anchor }.minOrNull() ?: candidates.max()
    } else {
        candidates.filter { it < anchor }.maxOrNull() ?: candidates.min()
    }
}

private fun nativeCarouselNormalizedLoopIndex(
    visualIndex: Float,
    total: Int,
): Int {
    if (total <= 0) return 0
    val rounded = visualIndex.roundToInt()
    return ((rounded % total) + total) % total
}

private fun nativeCarouselDirectionalLoopCoordinate(
    slideIndex: Int,
    displayIndex: Float,
    total: Int,
    direction: Float,
): Float {
    if (total <= 1) return slideIndex.toFloat()
    if (direction == 0f) return nativeCarouselNearestLoopIndex(slideIndex, displayIndex, total)
    val cycle = total.toFloat()
    val base = slideIndex.toFloat()
    val revolution = ((displayIndex - base) / cycle).roundToInt()
    val candidates = (-2..2).map { step -> base + (revolution + step) * cycle }
    return if (direction > 0f) {
        val lowerBound = floor(displayIndex)
        candidates.filter { it >= lowerBound }.minOrNull() ?: candidates.max()
    } else {
        val upperBound = ceil(displayIndex)
        candidates.filter { it <= upperBound }.maxOrNull() ?: candidates.min()
    }
}
