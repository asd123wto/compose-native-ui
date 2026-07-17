@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max

/**
 * @author ltty
 */
enum class NativeAvatarObjectFit {
    Fill,
    Contain,
    Cover,
    None,
    ScaleDown,
}

/**
 * @author ltty
 */
data class NativeAvatarGroupOption(
    val src: String? = null,
    val label: String? = null,
    val key: Any = label ?: src ?: "",
)

/**
 * @author ltty
 */
data class NativeAvatarGroupAvatarScope(
    val option: NativeAvatarGroupOption,
)

/**
 * @author ltty
 */
data class NativeAvatarGroupRestScope(
    val options: List<NativeAvatarGroupOption>,
    val rest: Int,
)

private data class NativeAvatarGroupContext(
    val size: Dp?,
    val bordered: Boolean = true,
)

private val LocalNativeAvatarGroupContext = compositionLocalOf<NativeAvatarGroupContext?> { null }

@Composable
fun NativeAvatar(
    text: String,
    modifier: Modifier = Modifier,
    size: NativeSize? = null,
    customSize: Dp? = null,
    round: Boolean? = null,
    circle: Boolean? = null,
    bordered: Boolean? = null,
    color: Color? = null,
    textColor: Color? = null,
    style: NativeAvatarStyle = NativeAvatarStyle(),
    interactions: NativeAvatarInteractions = NativeAvatarInteractions(),
) {
    NativeAvatar(
        modifier = modifier,
        size = size,
        customSize = customSize,
        round = round,
        circle = circle,
        bordered = bordered,
        color = color,
        textColor = textColor,
        style = style,
        interactions = interactions,
    ) {
        NativeAvatarText(text)
    }
}

@Composable
fun NativeAvatar(
    modifier: Modifier = Modifier,
    size: NativeSize? = null,
    customSize: Dp? = null,
    src: String? = null,
    fallbackSrc: String? = null,
    objectFit: NativeAvatarObjectFit = NativeAvatarObjectFit.Fill,
    lazy: Boolean = false,
    round: Boolean? = null,
    circle: Boolean? = null,
    bordered: Boolean? = null,
    color: Color? = null,
    textColor: Color? = null,
    onLoad: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    fallback: (@Composable () -> Unit)? = null,
    style: NativeAvatarStyle = NativeAvatarStyle(),
    interactions: NativeAvatarInteractions = NativeAvatarInteractions(),
    content: (@Composable () -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.avatar
    val defaults = NativeThemeDefaults.componentDefaults.avatar
    val groupContext = LocalNativeAvatarGroupContext.current
    val tagRound = LocalNativeAvatarTagRound.current
    val resolvedSize = customSize ?: groupContext?.size ?: nativeAvatarSize(size ?: defaults?.size, tokens.heightMedium)
    val resolvedRound = when {
        groupContext != null -> true
        round != null || circle != null -> (round == true || circle == true)
        tagRound != null -> tagRound
        defaults?.round != null -> defaults.round
        else -> false
    }
    val resolvedBordered = bordered ?: groupContext?.bordered ?: defaults?.bordered ?: false
    val shape = nativeAvatarShape(resolvedRound, tokens.borderRadius)
    val background = color ?: tokens.color
    val foreground = textColor ?: tokens.textColor
    val inheritTagSize = tagRound != null && customSize == null && size == null && groupContext == null
    var avatarPixelSize by remember { mutableStateOf<IntSize?>(null) }
    val hasImage = !src.isNullOrBlank()
    val dispatcher = remember { NativePartInteractionDispatcher(NativeAvatarPart.Root) }
    val hovered = remember { mutableStateMapOf<NativeAvatarPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeAvatarStyle() || interactions != NativeAvatarInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativeAvatarPartState(
        part = NativeAvatarPart.Root,
        hasImage = hasImage,
        round = resolvedRound,
        bordered = resolvedBordered,
        hovered = hovered[NativeAvatarPart.Root] == true,
        pressed = dispatcher.pressedPart == NativeAvatarPart.Root,
    )
    val rootModifier = Modifier
        .then(if (inheritTagSize) Modifier.fillMaxSize() else Modifier.requiredSize(resolvedSize))
        .onSizeChanged { avatarPixelSize = it }
        .clip(shape)
        .background(background)
        .then(
            if (resolvedBordered) {
                Modifier.border(tokens.borderWidth, tokens.borderColor, shape)
            } else {
                Modifier
            },
        )

    NativeComponentInspection(
        component = "NativeAvatar",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "hasImage" to nativeInspectionBoolean(hasImage),
            "round" to nativeInspectionBoolean(resolvedRound),
            "bordered" to nativeInspectionBoolean(resolvedBordered),
        ),
    ) { inspectedModifier ->
        Box(
            modifier = inspectedModifier
                .then(rootModifier)
                .then(
                    if (hasCustomization) {
                        Modifier
                            .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                            .nativeFixedInteractionTarget(
                                part = NativeAvatarPart.Root,
                                dispatcher = dispatcher,
                                hovered = hovered[NativeAvatarPart.Root] == true,
                                onHoverChange = { hovered[NativeAvatarPart.Root] = it },
                            )
                            .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                            .nativeOnPointerEvent(PointerEventType.Release) {
                                dispatcher.performPointerClickUnless(emptySet())
                            }
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (hasImage) {
                Box(
                    modifier = nativeAvatarPartModifier(
                        part = NativeAvatarPart.Image,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasImage = true,
                        round = resolvedRound,
                        bordered = resolvedBordered,
                        enabled = hasCustomization,
                    ).fillMaxSize(),
                ) {
                    NativeImageRasterized(
                        src = src.orEmpty(),
                        fallbackSrc = fallbackSrc,
                        objectFit = objectFit.toNativeImageObjectFit(),
                        lazy = lazy,
                        previewDisabled = true,
                        rasterSize = avatarPixelSize?.let { nativeAvatarRasterSize(it) },
                        onLoad = onLoad,
                        onError = onError,
                        placeholder = placeholder,
                        error = fallback,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                Box(
                    modifier = nativeAvatarPartModifier(
                        part = NativeAvatarPart.Content,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasImage = false,
                        round = resolvedRound,
                        bordered = resolvedBordered,
                        enabled = hasCustomization,
                    ).fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides foreground) {
                        ProvideTextStyle(
                            LocalTextStyle.current.merge(
                                TextStyle(
                                    color = foreground,
                                    fontSize = tokens.fontSize,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                ),
                            ),
                        ) {
                            content?.invoke()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NativeAvatarText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val tokens = NativeThemeDefaults.semantic.avatar
    val textMeasurer = rememberTextMeasurer()
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val density = LocalDensity.current
        val style = LocalTextStyle.current.merge(
            TextStyle(
                color = LocalContentColor.current,
                fontSize = tokens.fontSize,
                lineHeight = tokens.fontSize * 1.25f,
                textAlign = TextAlign.Center,
            ),
        )
        val measuredText = remember(text, style, density) {
            textMeasurer.measure(
                text = AnnotatedString(text.ifEmpty { " " }),
                style = style,
                overflow = TextOverflow.Clip,
                softWrap = false,
                maxLines = 1,
                constraints = Constraints(),
            )
        }
        val scale = remember(maxWidth, maxHeight, measuredText, density) {
            with(density) {
                val availableWidth = maxWidth.toPx().coerceAtLeast(1f)
                val availableHeight = maxHeight.toPx().coerceAtLeast(1f)
                val textWidth = measuredText.size.width.coerceAtLeast(1).toFloat()
                val textHeight = measuredText.size.height.coerceAtLeast(1).toFloat()
                minOf((availableWidth / textWidth) * 0.9f, (availableHeight / textHeight) * 0.9f, 1f)
            }
        }
        val textWidth = with(density) { measuredText.size.width.coerceAtLeast(1).toDp() }
        val textHeight = with(density) { measuredText.size.height.coerceAtLeast(1).toDp() }
        Text(
            text = text,
            style = style,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .requiredWidth(textWidth)
                .requiredHeight(textHeight)
                .graphicsLayer(scaleX = scale, scaleY = scale),
        )
    }
}

@Composable
fun NativeAvatarGroup(
    options: List<NativeAvatarGroupOption>,
    modifier: Modifier = Modifier,
    max: Int? = null,
    size: NativeSize? = null,
    customSize: Dp? = null,
    vertical: Boolean = false,
    expandOnHover: Boolean = false,
    style: NativeAvatarGroupStyle = NativeAvatarGroupStyle(),
    interactions: NativeAvatarGroupInteractions = NativeAvatarGroupInteractions(),
    avatar: @Composable (NativeAvatarGroupAvatarScope) -> Unit = { scope ->
        NativeAvatar(
            src = scope.option.src,
            content = scope.option.label?.let { label ->
                { NativeAvatarText(label) }
            },
        )
    },
    rest: @Composable (NativeAvatarGroupRestScope) -> Unit = { scope ->
        NativeAvatar(text = "+${scope.rest}")
    },
) {
    val tokens = NativeThemeDefaults.semantic.avatar
    val resolvedSize = customSize ?: nativeAvatarSize(size, tokens.heightMedium)
    val displayedOptions = nativeAvatarGroupDisplayedOptions(options, max)
    val restOptions = nativeAvatarGroupRestOptions(options, max)
    var hovered by remember { mutableStateOf(false) }
    val rootScope = remember { NativeAvatarGroupPartScope(NativeAvatarGroupPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeAvatarGroupPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeAvatarGroupStyle() || interactions != NativeAvatarGroupInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val gap by animateDpAsState(
        targetValue = if (expandOnHover && hovered) 0.dp else tokens.groupGap,
        label = "NativeAvatarGroupGap",
    )
    val rootState = nativeAvatarGroupPartState(
        scope = rootScope,
        vertical = vertical,
        expanded = expandOnHover && hovered,
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )
    val groupModifier = Modifier
        .then(
            if (expandOnHover) {
                Modifier
                    .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                    .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            } else {
                Modifier
            },
        )

    NativeComponentInspection(
        component = "NativeAvatarGroup",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "vertical" to nativeInspectionBoolean(vertical),
            "expanded" to nativeInspectionBoolean(expandOnHover && hovered),
        ),
    ) { inspectedModifier ->
        CompositionLocalProvider(LocalNativeAvatarGroupContext provides NativeAvatarGroupContext(resolvedSize)) {
            NativeAvatarGroupLayout(
                modifier = inspectedModifier
                    .then(groupModifier)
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
                vertical = vertical,
                gap = gap,
            ) {
                displayedOptions.forEachIndexed { index, option ->
                    val partScope = NativeAvatarGroupPartScope(
                        part = NativeAvatarGroupPart.Avatar,
                        key = option.key,
                        index = index,
                    )
                    Box(modifier = nativeAvatarGroupPartModifier(
                        scope = partScope,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        vertical = vertical,
                        expanded = expandOnHover && hovered,
                        enabled = hasCustomization,
                    )) {
                        avatar(NativeAvatarGroupAvatarScope(option))
                    }
                }
                if (restOptions.isNotEmpty()) {
                    val partScope = NativeAvatarGroupPartScope(
                        part = NativeAvatarGroupPart.Rest,
                        key = restOptions.size,
                        index = displayedOptions.size,
                    )
                    Box(modifier = nativeAvatarGroupPartModifier(
                        scope = partScope,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hoveredParts,
                        vertical = vertical,
                        expanded = expandOnHover && hovered,
                        enabled = hasCustomization,
                    )) {
                        rest(NativeAvatarGroupRestScope(restOptions, restOptions.size))
                    }
                }
            }
        }
    }
}

@Composable
fun NativeAvatarGroup(
    modifier: Modifier = Modifier,
    size: NativeSize? = null,
    customSize: Dp? = null,
    vertical: Boolean = false,
    expandOnHover: Boolean = false,
    style: NativeAvatarGroupStyle = NativeAvatarGroupStyle(),
    interactions: NativeAvatarGroupInteractions = NativeAvatarGroupInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.avatar
    val resolvedSize = customSize ?: nativeAvatarSize(size, tokens.heightMedium)
    var hovered by remember { mutableStateOf(false) }
    val rootScope = remember { NativeAvatarGroupPartScope(NativeAvatarGroupPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeAvatarGroupPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeAvatarGroupStyle() || interactions != NativeAvatarGroupInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val gap by animateDpAsState(
        targetValue = if (expandOnHover && hovered) 0.dp else tokens.groupGap,
        label = "NativeAvatarGroupSlotGap",
    )
    val rootState = nativeAvatarGroupPartState(
        scope = rootScope,
        vertical = vertical,
        expanded = expandOnHover && hovered,
        hovered = hoveredParts[rootScope] == true,
        pressed = dispatcher.pressedPart == rootScope,
    )
    val groupModifier = Modifier
        .then(
            if (expandOnHover) {
                Modifier
                    .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                    .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
            } else {
                Modifier
            },
        )
    NativeComponentInspection(
        component = "NativeAvatarGroup",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "vertical" to nativeInspectionBoolean(vertical),
            "expanded" to nativeInspectionBoolean(expandOnHover && hovered),
        ),
    ) { inspectedModifier ->
        CompositionLocalProvider(LocalNativeAvatarGroupContext provides NativeAvatarGroupContext(resolvedSize)) {
            NativeAvatarGroupLayout(
                modifier = inspectedModifier
                    .then(groupModifier)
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
                vertical = vertical,
                gap = gap,
            ) {
                content()
            }
        }
    }
}

@Composable
private fun nativeAvatarPartModifier(
    part: NativeAvatarPart,
    style: NativeAvatarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAvatarPart>,
    hovered: MutableMap<NativeAvatarPart, Boolean>,
    hasImage: Boolean,
    round: Boolean,
    bordered: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeAvatarPartState(
        part = part,
        hasImage = hasImage,
        round = round,
        bordered = bordered,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeAvatar",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[part] == true,
        onHoverChange = { hovered[part] = it },
        enabled = enabled,
    )
}

@Composable
private fun nativeAvatarGroupPartModifier(
    scope: NativeAvatarGroupPartScope,
    style: NativeAvatarGroupStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAvatarGroupPartScope>,
    hovered: MutableMap<NativeAvatarGroupPartScope, Boolean>,
    vertical: Boolean,
    expanded: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeAvatarGroupPartState(
        scope = scope,
        vertical = vertical,
        expanded = expanded,
        hovered = hovered[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeAvatarGroup",
        partName = nativeInspectionPartName(scope.part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[scope] == true,
        onHoverChange = { hovered[scope] = it },
        enabled = enabled,
        stableKey = scope.key ?: scope.index,
        properties = nativeInspectionProperties(
            "index" to scope.index?.let(::nativeInspectionNumber),
            "vertical" to nativeInspectionBoolean(vertical),
        ),
    )
}

@Composable
private fun NativeAvatarGroupLayout(
    modifier: Modifier,
    vertical: Boolean,
    gap: Dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val gapPx = with(density) { gap.roundToPx() }
        val steps = placeables.map { placeable ->
            if (vertical) placeable.height + gapPx else placeable.width + gapPx
        }
        val mainSize = if (placeables.isEmpty()) {
            0
        } else {
            val occupiedBeforeLast = steps.dropLast(1).sum()
            val last = placeables.last()
            occupiedBeforeLast + if (vertical) last.height else last.width
        }.coerceAtLeast(0)
        val crossSize = placeables.maxOfOrNull { if (vertical) it.width else it.height } ?: 0
        val width = if (vertical) crossSize else mainSize
        val height = if (vertical) mainSize else crossSize
        layout(
            width = width.coerceIn(constraints.minWidth, constraints.maxWidth),
            height = height.coerceIn(constraints.minHeight, constraints.maxHeight),
        ) {
            var cursor = 0
            placeables.forEachIndexed { index, placeable ->
                if (vertical) {
                    placeable.placeRelative((width - placeable.width) / 2, cursor, zIndex = index.toFloat())
                    cursor += placeable.height + gapPx
                } else {
                    placeable.placeRelative(cursor, (height - placeable.height) / 2, zIndex = index.toFloat())
                    cursor += placeable.width + gapPx
                }
            }
        }
    }
}

private fun nativeAvatarSize(size: NativeSize?, fallback: Dp): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small -> 28.dp
        null,
        NativeSize.Medium -> fallback
        NativeSize.Large -> 40.dp
    }
}

private fun nativeAvatarShape(round: Boolean, radius: Dp): Shape {
    return if (round) RoundedCornerShape(50) else RoundedCornerShape(radius)
}

private fun nativeAvatarRasterSize(size: IntSize): IntSize {
    val multiplier = 2
    return IntSize(
        width = max(size.width * multiplier, size.width).coerceAtMost(4096),
        height = max(size.height * multiplier, size.height).coerceAtMost(4096),
    )
}

private fun NativeAvatarObjectFit.toNativeImageObjectFit(): NativeImageObjectFit {
    return when (this) {
        NativeAvatarObjectFit.Fill -> NativeImageObjectFit.Fill
        NativeAvatarObjectFit.Contain -> NativeImageObjectFit.Contain
        NativeAvatarObjectFit.Cover -> NativeImageObjectFit.Cover
        NativeAvatarObjectFit.None -> NativeImageObjectFit.None
        NativeAvatarObjectFit.ScaleDown -> NativeImageObjectFit.ScaleDown
    }
}

private fun nativeAvatarGroupDisplayedOptions(
    options: List<NativeAvatarGroupOption>,
    max: Int?,
): List<NativeAvatarGroupOption> {
    if (max == null || max <= 0) return options
    return when {
        options.size > max -> options.take((max - 1).coerceAtLeast(0))
        options.size == max -> options.take(max)
        else -> options
    }
}

private fun nativeAvatarGroupRestOptions(
    options: List<NativeAvatarGroupOption>,
    max: Int?,
): List<NativeAvatarGroupOption> {
    if (max == null || max <= 0) return emptyList()
    return if (options.size > max) {
        options.drop((max - 1).coerceAtLeast(0))
    } else {
        emptyList()
    }
}
