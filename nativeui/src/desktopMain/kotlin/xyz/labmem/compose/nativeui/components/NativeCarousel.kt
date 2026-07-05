package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.*

private val NativeCarouselEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
// Compose Desktop reports ordinary wheel notches around 1f; browser WheelEvent deltas are much larger.
private const val NativeCarouselWheelResponseStep = 1f
private const val NativeCarouselWheelMinCooldownMillis = 120L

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
    content: List<NativeCarouselSlide>,
) {
    val safeSlides = remember(content) { content.ifEmpty { emptyList() } }
    val total = safeSlides.size
    val safeSlidesPerView = slidesPerView?.takeIf { it > 0f }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var dragStartedAtMillis by remember { mutableLongStateOf(0L) }
    var viewportMainPx by remember { mutableIntStateOf(0) }
    var wheelDeltaAccumulator by remember { mutableFloatStateOf(0f) }
    var lastWheelSwitchAtMillis by remember { mutableLongStateOf(0L) }
    val density = LocalDensity.current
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
    var uncontrolledIndex by remember(defaultIndex, displayTotal) {
        mutableIntStateOf(defaultIndex.coerceIn(0, (displayTotal - 1).coerceAtLeast(0)))
    }
    val mergedIndex = (currentIndex ?: uncontrolledIndex).coerceIn(0, (displayTotal - 1).coerceAtLeast(0))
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

    fun updateIndex(target: Int) {
        if (displayTotal <= 0) return
        val bounded = when {
            loop -> ((target % displayTotal) + displayTotal) % displayTotal
            else -> target.coerceIn(0, displayTotal - 1)
        }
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
        if (loop || mergedIndex > 0) updateIndex(mergedIndex - 1)
    }

    fun next() {
        if (loop || mergedIndex < displayTotal - 1) updateIndex(mergedIndex + 1)
    }

    val state = remember(total, mergedIndex, loop, displayTotal, canLoop) {
        derivedStateOf {
            NativeCarouselState(
                total = displayTotal,
                currentIndex = mergedIndex,
                canPrev = loop || mergedIndex > 0,
                canNext = loop || mergedIndex < displayTotal - 1,
                toAction = ::updateIndex,
                prevAction = ::prev,
                nextAction = ::next,
            )
        }
    }.value

    DisposableEffect(controller, state) {
        controller.currentIndexProvider = { state.currentIndex }
        controller.toAction = { state.to(it) }
        controller.prevAction = { state.prev() }
        controller.nextAction = { state.next() }
        onDispose {
            controller.currentIndexProvider = null
            controller.toAction = null
            controller.prevAction = null
            controller.nextAction = null
        }
    }

    var hovered by remember { mutableStateOf(false) }
    LaunchedEffect(autoplay, intervalMillis, displayTotal, hovered, mergedIndex) {
        if (!autoplay || hovered || displayTotal < 2) return@LaunchedEffect
        while (true) {
            delay(intervalMillis.coerceAtLeast(0L))
            next()
        }
    }

    val animatedIndex by animateFloatAsState(
        targetValue = if (canLoop) visualIndexTarget else mergedIndex.toFloat(),
        animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
        label = "native-carousel-index",
    )
    val animatedDragOffsetPx by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = tween(
            durationMillis = if (dragging) 0 else transitionDurationMillis.coerceAtLeast(0),
            easing = NativeCarouselEasing,
        ),
        label = "native-carousel-drag-offset",
    )
    // Naive's touchable gates browser TouchEvent handlers; desktop mouse drag stays controlled by draggable.
    val effectiveDraggable = draggable

    Box(
        modifier = modifier
            .clipToBounds()
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .then(
                if (mousewheel) {
                    Modifier.onPointerEvent(PointerEventType.Scroll, pass = PointerEventPass.Initial) { event ->
                        val delta = event.changes.firstOrNull()?.scrollDelta ?: return@onPointerEvent
                        val relevant = if (direction == NativeCarouselDirection.Vertical) {
                            delta.y
                        } else if (abs(delta.x) > abs(delta.y)) {
                            delta.x
                        } else {
                            delta.y
                        }
                        event.changes.forEach { it.consume() }
                        wheelDeltaAccumulator += relevant
                        val now = System.currentTimeMillis()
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
                if (effectiveDraggable) {
                    Modifier.pointerInput(direction, mergedIndex, displayTotal, loop) {
                        detectDragGestures(
                            onDragStart = {
                                dragging = true
                                dragStartedAtMillis = System.currentTimeMillis()
                            },
                            onDragEnd = {
                                val elapsed = (System.currentTimeMillis() - dragStartedAtMillis).coerceAtLeast(1L)
                                val velocity = dragOffsetPx / elapsed.toFloat()
                                val threshold = viewportMainPx * 0.5f
                                when {
                                    dragOffsetPx > threshold || velocity > 0.4f -> prev()
                                    dragOffsetPx < -threshold || velocity < -0.4f -> next()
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
                            onDrag = { change, dragAmount ->
                                dragOffsetPx += if (direction == NativeCarouselDirection.Vertical) dragAmount.y else dragAmount.x
                                val maxOffset = viewportMainPx.toFloat().coerceAtLeast(1f)
                                dragOffsetPx = dragOffsetPx.coerceIn(-maxOffset, maxOffset)
                                change.consume()
                            },
                        )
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
            dragOffsetPx = if (effect == NativeCarouselEffect.Slide) animatedDragOffsetPx else 0f,
            loop = loop,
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
            modifier = Modifier.fillMaxSize(),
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
                )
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

@Composable
private fun NativeCarouselSlides(
    slides: List<NativeCarouselSlide>,
    index: Int,
    displayIndex: Float,
    displayTotal: Int,
    direction: NativeCarouselDirection,
    effect: NativeCarouselEffect,
    slidesPerView: Float?,
    centeredSlides: Boolean,
    spaceBetween: Dp,
    dragOffsetPx: Float,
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
) {
    Layout(
        modifier = modifier,
        content = {
            slides.forEachIndexed { slideIndex, slide ->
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
                val alpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
                    label = "native-carousel-slide-alpha",
                )
                val cardOffsetUnit by animateFloatAsState(
                    targetValue = when {
                        effect != NativeCarouselEffect.Card -> 0f
                        slideIndex == prev -> -1f
                        slideIndex == next -> 1f
                        else -> 0f
                    },
                    animationSpec = tween(transitionDurationMillis.coerceAtLeast(0), easing = NativeCarouselEasing),
                    label = "native-carousel-card-offset",
                )
                val scale by animateFloatAsState(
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            this.alpha = alpha
                            if (effect == NativeCarouselEffect.Custom || effect == NativeCarouselEffect.Card) {
                                scaleX = scale
                                scaleY = scale
                            }
                            if (effect == NativeCarouselEffect.Card) {
                                // Naive adds translateZ for card depth; Compose approximates it with scale and own-size offset.
                                val slideMainPx = (viewportMainPx.toFloat() * slide.mainSizeFraction(direction)).coerceAtLeast(1f)
                                val offsetPx = cardOffsetUnit * slideMainPx / 2f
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
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth.takeIf { it != Constraints.Infinity } ?: constraints.minWidth
        val height = constraints.maxHeight.takeIf { it != Constraints.Infinity } ?: constraints.minHeight
        val horizontal = direction == NativeCarouselDirection.Horizontal
        onViewportMainSize(if (horizontal) width else height)
        val spacePx = spaceBetween.roundToPx()
        val measured = measurables.mapIndexed { slideIndex, measurable ->
            val slide = slides[slideIndex]
            val childWidth = when {
                effect == NativeCarouselEffect.Slide && horizontal && slidesPerView != null && !centeredSlides -> {
                    ((width - ((slidesPerView - 1f) * spacePx)) / slidesPerView).roundToInt().coerceAtLeast(1)
                }

                slide.widthFraction != null -> (width * slide.widthFraction).roundToInt().coerceAtLeast(1)
                else -> width
            }
            val childHeight = when {
                effect == NativeCarouselEffect.Slide && !horizontal && slidesPerView != null && !centeredSlides -> {
                    ((height - ((slidesPerView - 1f) * spacePx)) / slidesPerView).roundToInt().coerceAtLeast(1)
                }

                slide.heightFraction != null -> (height * slide.heightFraction).roundToInt().coerceAtLeast(1)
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
            when (effect) {
                NativeCarouselEffect.Slide -> placeSlideEffect(
                    placeables = measured,
                    index = index,
                    displayIndex = displayIndex,
                    displayTotal = displayTotal,
                    horizontal = horizontal,
                    centeredSlides = centeredSlides,
                    spacePx = spacePx,
                    dragOffsetPx = dragOffsetPx,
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

private fun nativeCarouselSlideTranslates(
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

private fun nativeCarouselLastViewTranslate(
    mainSizes: List<Float>,
    translates: List<Float>,
    viewport: Float,
): Float {
    val lastTranslate = translates.lastOrNull() ?: return 0f
    val lastSize = mainSizes.lastOrNull() ?: return 0f
    return (lastTranslate + lastSize - viewport).coerceAtLeast(0f)
}

private fun nativeCarouselAutoDisplayTotal(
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

private fun NativeCarouselSlide.mainSizeFraction(
    direction: NativeCarouselDirection,
): Float {
    return when (direction) {
        NativeCarouselDirection.Horizontal -> widthFraction
        NativeCarouselDirection.Vertical -> heightFraction
    } ?: 1f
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
) {
    val tokens = NativeThemeDefaults.semantic.carousel
    val locale = NativeThemeDefaults.locale
    val verticalPlacement = placement == NativeCarouselDotPlacement.Left || placement == NativeCarouselDotPlacement.Right
    val arrangement = Arrangement.spacedBy(8.dp)
    val modifier = Modifier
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
                    trigger = trigger,
                    keyboard = keyboard,
                    direction = direction,
                    contentDescription = locale.t(
                        "carousel.page",
                        args = mapOf("index" to dotIndex + 1),
                        fallback = "Carousel page ${dotIndex + 1}",
                    ),
                    onSelect = { state.to(dotIndex) },
                    onPrev = state::prev,
                    onNext = state::next,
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
                    trigger = trigger,
                    keyboard = keyboard,
                    direction = direction,
                    contentDescription = locale.t(
                        "carousel.page",
                        args = mapOf("index" to dotIndex + 1),
                        fallback = "Carousel page ${dotIndex + 1}",
                    ),
                    onSelect = { state.to(dotIndex) },
                    onPrev = state::prev,
                    onNext = state::next,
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
    keyboard: Boolean,
    direction: NativeCarouselDirection,
    contentDescription: String,
    onSelect: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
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
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(targetColor, RoundedCornerShape(999.dp))
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .hoverable(interaction)
            .onPointerEvent(PointerEventType.Enter) {
                if (trigger == NativeCarouselTrigger.Hover) onSelect()
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = {
                    if (trigger == NativeCarouselTrigger.Click) onSelect()
                },
            )
            .focusable(interactionSource = interaction)
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Enter, Key.Spacebar -> {
                        onSelect()
                        true
                    }

                    Key.DirectionLeft, Key.DirectionDown, Key.PageDown -> {
                        if (!keyboard) false else {
                            if (direction == NativeCarouselDirection.Horizontal && event.key == Key.DirectionDown) {
                                false
                            } else {
                                onPrev()
                                true
                            }
                        }
                    }

                    Key.DirectionRight, Key.DirectionUp, Key.PageUp -> {
                        if (!keyboard) false else {
                            if (direction == NativeCarouselDirection.Horizontal && event.key == Key.DirectionUp) {
                                false
                            } else {
                                onNext()
                                true
                            }
                        }
                    }

                    else -> false
                }
            }
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
                progressBarRangeInfo = ProgressBarRangeInfo(if (active) 1f else 0f, 0f..1f)
            },
    )
}

@Composable
private fun BoxScope.NativeCarouselArrowGroup(
    state: NativeCarouselState,
    placement: NativeCarouselDotPlacement,
    direction: NativeCarouselDirection,
) {
    val verticalGroup = placement == NativeCarouselDotPlacement.Left || placement == NativeCarouselDotPlacement.Right
    val modifier = Modifier
        .align(placement.arrowAlignment())
        .padding(placement.arrowPadding())
    if (verticalGroup) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeCarouselArrowButton(
                forward = false,
                direction = direction,
                enabled = state.canPrev,
                onClick = state::prev,
            )
            NativeCarouselArrowButton(
                forward = true,
                direction = direction,
                enabled = state.canNext,
                onClick = state::next,
            )
        }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeCarouselArrowButton(
                forward = false,
                direction = direction,
                enabled = state.canPrev,
                onClick = state::prev,
            )
            NativeCarouselArrowButton(
                forward = true,
                direction = direction,
                enabled = state.canNext,
                onClick = state::next,
            )
        }
    }
}

@Composable
private fun NativeCarouselArrowButton(
    forward: Boolean,
    direction: NativeCarouselDirection,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.carousel
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val background = if (hovered && enabled) tokens.arrowBackgroundHover else tokens.arrowBackground
    Box(
        modifier = Modifier
            .size(tokens.arrowSize)
            .background(background, RoundedCornerShape(tokens.arrowBorderRadius))
            .alpha(if (enabled) 1f else 0.45f)
            .pointerHoverIcon(nativeClickablePointerIcon(enabled))
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(tokens.arrowIconSize)
                .graphicsLayer {
                    rotationZ = when (direction) {
                        NativeCarouselDirection.Horizontal -> if (forward) 0f else 180f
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

private fun nativeCarouselDisplayTotal(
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
    return max(total - slidesPerView.roundToInt(), 0) + 1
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
