package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeMessageTypeTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.ranges.coerceAtLeast

const val NativeMessageDefaultDurationMillis: Long = 3000L

/**
 * @author ltty
 */
enum class NativeMessageType {
    Default,
    Info,
    Success,
    Warning,
    Error,
    Loading,
}

/**
 * @author ltty
 */
enum class NativeMessagePlacement {
    Top,
    TopLeft,
    TopRight,
    Bottom,
    BottomLeft,
    BottomRight,
}

/**
 * @author ltty
 */
@Stable
class NativeMessageRenderProps internal constructor(
    val content: String,
    val type: NativeMessageType,
    val closable: Boolean,
    val showIcon: Boolean,
    val icon: (@Composable () -> Unit)?,
    val onClose: () -> Unit,
)

/**
 * @author ltty
 */
data class NativeMessageSpinProps(
    val strokeWidth: Float? = null,
    val color: Color? = null,
    val scale: Float? = null,
    val size: Dp? = null,
    val durationMillis: Int? = null,
)

/**
 * @author ltty
 */
data class NativeMessageOptions(
    val type: NativeMessageType? = null,
    val title: String? = null,
    val closable: Boolean? = null,
    val durationMillis: Long? = null,
    val showIcon: Boolean = true,
    val keepAliveOnHover: Boolean? = null,
    val timestampText: String? = null,
    val multiline: Boolean = false,
    val maxLines: Int = 2,
    val placement: NativeMessagePlacement? = null,
    val icon: (@Composable () -> Unit)? = null,
    val spinProps: NativeMessageSpinProps? = null,
    val renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    val renderMessage: (@Composable (NativeMessageRenderProps) -> Unit)? = null,
    val onClose: (() -> Unit)? = null,
    val onLeave: (() -> Unit)? = null,
    val onAfterLeave: (() -> Unit)? = null,
    val style: NativeMessageStyle = NativeMessageStyle(),
    val interactions: NativeMessageInteractions = NativeMessageInteractions(),
)

/**
 * @author ltty
 */
data class NativeMessageItem(
    val id: Long = 0L,
    val content: String,
    val title: String? = null,
    val type: NativeMessageType = NativeMessageType.Default,
    val closable: Boolean? = null,
    val durationMillis: Long? = null,
    val showIcon: Boolean = true,
    val keepAliveOnHover: Boolean? = null,
    val timestampText: String? = null,
    val multiline: Boolean = false,
    val maxLines: Int = 2,
    val placement: NativeMessagePlacement? = null,
    val icon: (@Composable () -> Unit)? = null,
    val spinProps: NativeMessageSpinProps? = null,
    val renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    val renderMessage: (@Composable (NativeMessageRenderProps) -> Unit)? = null,
    val onClose: (() -> Unit)? = null,
    val onLeave: (() -> Unit)? = null,
    val onAfterLeave: (() -> Unit)? = null,
    val style: NativeMessageStyle = NativeMessageStyle(),
    val interactions: NativeMessageInteractions = NativeMessageInteractions(),
)

private val MessageEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val MessageEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val MessageEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private const val NativeMessageTransitionMillis = 300
private val NativeMessageTransformOrigin = TransformOrigin(0.5f, 0f)
private val NativeMessageSurfaceMaxWidth = 720.dp
private val NativeMessageShadowHorizontalInset = 7.dp
private val NativeMessageShadowTopInset = 2.dp
private val NativeMessageShadowBottomInset = 6.dp
private val NativeMessagePlacementRenderOrder = listOf(
    NativeMessagePlacement.Top,
    NativeMessagePlacement.TopLeft,
    NativeMessagePlacement.TopRight,
    NativeMessagePlacement.Bottom,
    NativeMessagePlacement.BottomLeft,
    NativeMessagePlacement.BottomRight,
)

private enum class NativeMessagePhase {
    Visible,
    Exiting,
}

private data class NativeMessageNode(
    val item: NativeMessageItem,
    val phase: NativeMessagePhase = NativeMessagePhase.Visible,
)

private data class NativeMessageIconState(
    val type: NativeMessageType,
    val hasCustomIcon: Boolean,
    val color: Color,
)

private fun NativeMessageOptions.toItem(
    id: Long,
    content: String,
    fallbackType: NativeMessageType,
): NativeMessageItem {
    return NativeMessageItem(
        id = id,
        content = content,
        title = title,
        type = type ?: fallbackType,
        closable = closable,
        durationMillis = durationMillis,
        showIcon = showIcon,
        keepAliveOnHover = keepAliveOnHover,
        timestampText = timestampText,
        multiline = multiline,
        maxLines = maxLines,
        placement = placement,
        icon = icon,
        spinProps = spinProps,
        renderContent = renderContent,
        renderMessage = renderMessage,
        onClose = onClose,
        onLeave = onLeave,
        onAfterLeave = onAfterLeave,
        style = style,
        interactions = interactions,
    )
}

internal fun NativeMessageOptions.toNativeMessageItem(
    id: Long,
    content: String,
    fallbackType: NativeMessageType,
): NativeMessageItem = toItem(id = id, content = content, fallbackType = fallbackType)

private fun messageTokensOf(
    type: NativeMessageType,
    info: NativeMessageTypeTokens,
    success: NativeMessageTypeTokens,
    warning: NativeMessageTypeTokens,
    error: NativeMessageTypeTokens,
): NativeMessageTypeTokens {
    return when (type) {
        NativeMessageType.Default,
        NativeMessageType.Info,
        NativeMessageType.Loading -> info
        NativeMessageType.Success -> success
        NativeMessageType.Warning -> warning
        NativeMessageType.Error -> error
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeMessage(
    content: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    type: NativeMessageType = NativeMessageType.Info,
    closable: Boolean? = null,
    durationMillis: Long? = null,
    visible: Boolean = true,
    showIcon: Boolean = true,
    keepAliveOnHover: Boolean? = null,
    timestampText: String? = null,
    multiline: Boolean = false,
    maxLines: Int = 2,
    icon: (@Composable () -> Unit)? = null,
    spinProps: NativeMessageSpinProps? = null,
    renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    renderMessage: (@Composable (NativeMessageRenderProps) -> Unit)? = null,
    placement: NativeMessagePlacement = NativeMessagePlacement.Top,
    animateVisibility: Boolean = true,
    onClose: (() -> Unit)? = null,
    onRequestClose: (() -> Unit)? = null,
    onLeave: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
) {
    NativeMessageImpl(
        content = content,
        modifier = modifier,
        title = title,
        type = type,
        closable = closable,
        durationMillis = durationMillis,
        visible = visible,
        showIcon = showIcon,
        keepAliveOnHover = keepAliveOnHover,
        timestampText = timestampText,
        multiline = multiline,
        maxLines = maxLines,
        icon = icon,
        spinProps = spinProps,
        renderContent = renderContent,
        renderMessage = renderMessage,
        placement = placement,
        animateVisibility = animateVisibility,
        onClose = onClose,
        onRequestClose = onRequestClose,
        onLeave = onLeave,
        onAfterLeave = onAfterLeave,
        style = NativeMessageStyle(),
        interactions = NativeMessageInteractions(),
        inspectionKey = null,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeMessage(
    content: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    type: NativeMessageType = NativeMessageType.Info,
    closable: Boolean? = null,
    durationMillis: Long? = null,
    visible: Boolean = true,
    showIcon: Boolean = true,
    keepAliveOnHover: Boolean? = null,
    timestampText: String? = null,
    multiline: Boolean = false,
    maxLines: Int = 2,
    style: NativeMessageStyle,
    interactions: NativeMessageInteractions = NativeMessageInteractions(),
    inspectionKey: Long? = null,
    icon: (@Composable () -> Unit)? = null,
    spinProps: NativeMessageSpinProps? = null,
    renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    renderMessage: (@Composable (NativeMessageRenderProps) -> Unit)? = null,
    placement: NativeMessagePlacement = NativeMessagePlacement.Top,
    animateVisibility: Boolean = true,
    onClose: (() -> Unit)? = null,
    onRequestClose: (() -> Unit)? = null,
    onLeave: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
) {
    NativeMessageImpl(
        content = content,
        modifier = modifier,
        title = title,
        type = type,
        closable = closable,
        durationMillis = durationMillis,
        visible = visible,
        showIcon = showIcon,
        keepAliveOnHover = keepAliveOnHover,
        timestampText = timestampText,
        multiline = multiline,
        maxLines = maxLines,
        icon = icon,
        spinProps = spinProps,
        renderContent = renderContent,
        renderMessage = renderMessage,
        placement = placement,
        animateVisibility = animateVisibility,
        onClose = onClose,
        onRequestClose = onRequestClose,
        onLeave = onLeave,
        onAfterLeave = onAfterLeave,
        style = style,
        interactions = interactions,
        inspectionKey = inspectionKey,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeMessageImpl(
    content: String,
    modifier: Modifier,
    title: String?,
    type: NativeMessageType,
    closable: Boolean?,
    durationMillis: Long?,
    visible: Boolean,
    showIcon: Boolean,
    keepAliveOnHover: Boolean?,
    timestampText: String?,
    multiline: Boolean,
    maxLines: Int,
    icon: (@Composable () -> Unit)?,
    spinProps: NativeMessageSpinProps?,
    renderContent: (@Composable ColumnScope.() -> Unit)?,
    renderMessage: (@Composable (NativeMessageRenderProps) -> Unit)?,
    placement: NativeMessagePlacement,
    animateVisibility: Boolean,
    onClose: (() -> Unit)?,
    onRequestClose: (() -> Unit)?,
    onLeave: (() -> Unit)?,
    onAfterLeave: (() -> Unit)?,
    style: NativeMessageStyle,
    interactions: NativeMessageInteractions,
    inspectionKey: Long?,
) {
    val palette = NativeThemeDefaults.palette
    val messageTokens = NativeThemeDefaults.semantic.message
    val messageDefaults = NativeThemeDefaults.componentDefaults.message
    val resolvedClosable = closable ?: messageDefaults?.closable ?: false
    val resolvedDuration = durationMillis ?: messageDefaults?.durationMillis ?: NativeMessageDefaultDurationMillis
    val resolvedKeepAlive = keepAliveOnHover ?: messageDefaults?.keepAliveOnHover ?: false
    val typeTokens = messageTokensOf(
        type = type,
        info = messageTokens.info,
        success = messageTokens.success,
        warning = messageTokens.warning,
        error = messageTokens.error,
    )
    val resolvedIconColor = if (type == NativeMessageType.Loading) {
        palette.primary
    } else {
        typeTokens.icon
    }
    val transitionState = remember { MutableTransitionState(false) }
    var hovered by remember { mutableStateOf(false) }
    var leaveStarted by remember { mutableStateOf(false) }
    val pauseAutoClose = resolvedKeepAlive && hovered
    val fromBottom = remember(placement) { placement.isBottomPlacement() }
    val rootScope = remember(inspectionKey) { NativeMessagePartScope(NativeMessagePart.Root, inspectionKey) }
    val dispatcher = remember(rootScope) { NativePartInteractionDispatcher(rootScope) }
    val partHovered = remember(inspectionKey) { mutableStateMapOf<NativeMessagePart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.enabled = visible
        dispatcher.resolveInteractions = { scope -> interactions.resolve(scope) }
    }

    fun requestCloseFromButton() {
        onClose?.invoke()
        onRequestClose?.invoke()
    }

    LaunchedEffect(visible) {
        if (visible) {
            leaveStarted = false
        } else if (transitionState.currentState || transitionState.targetState) {
            leaveStarted = true
            onLeave?.invoke()
        }
        transitionState.targetState = visible
    }

    LaunchedEffect(
        transitionState.currentState,
        transitionState.targetState,
        transitionState.isIdle,
    ) {
        if (leaveStarted && !transitionState.currentState && !transitionState.targetState && transitionState.isIdle) {
            leaveStarted = false
            onAfterLeave?.invoke()
        }
    }

    LaunchedEffect(visible, resolvedDuration, pauseAutoClose) {
        if (!visible || resolvedDuration <= 0L) return@LaunchedEffect
        if (pauseAutoClose) return@LaunchedEffect
        delay(resolvedDuration)
        if (visible && !pauseAutoClose) {
            onRequestClose?.invoke()
        }
    }

    val messageContent: @Composable () -> Unit = {
        if (renderMessage != null) {
            val renderPropsIcon: (@Composable () -> Unit)? = icon?.let { customIcon ->
                {
                    CompositionLocalProvider(LocalContentColor provides resolvedIconColor) {
                        customIcon()
                    }
                }
            }
            Box(
                modifier = Modifier
                    .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                    .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false },
                contentAlignment = placement.messageBoxAlignment(),
            ) {
                renderMessage(
                    NativeMessageRenderProps(
                        content = content,
                        type = type,
                        closable = resolvedClosable,
                        showIcon = showIcon,
                        icon = renderPropsIcon,
                        onClose = ::requestCloseFromButton,
                    ),
                )
            }
        } else {
            NativeMessageBody(
                modifier = Modifier
                    .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                    .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false },
                content = content,
                title = title,
                timestampText = timestampText,
                type = type,
                iconColor = resolvedIconColor,
                closeIconColor = messageTokens.closeIcon,
                closeIconHoverColor = messageTokens.closeIconHover,
                showIcon = showIcon,
                icon = icon,
                spinProps = spinProps,
                closable = resolvedClosable,
                multiline = multiline,
                maxLines = maxLines,
                renderContent = renderContent,
                onClose = ::requestCloseFromButton,
                style = style,
                dispatcher = dispatcher,
                partHovered = partHovered,
                messageId = inspectionKey,
                placement = placement,
                visible = visible,
            )
        }
    }

    val inspectedMessageContent: @Composable () -> Unit = {
        val rootState = nativeMessagePartState(
            scope = rootScope,
            type = type,
            placement = placement,
            closable = resolvedClosable,
            visible = visible,
            hovered = partHovered[NativeMessagePart.Root] == true,
            pressed = dispatcher.pressedPart == rootScope,
        )
        NativeComponentInspection(
            component = "NativeMessage",
            modifier = modifier,
            stableKey = inspectionKey,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "type" to nativeInspectionChoice(type),
                "placement" to nativeInspectionChoice(placement),
                "closable" to nativeInspectionBoolean(resolvedClosable),
            ),
        ) { inspectedModifier ->
            Box(
                modifier = inspectedModifier
                    .then(style.root?.resolve(rootState) ?: Modifier)
                    .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                    .nativeFixedInteractionTarget(
                        part = rootScope,
                        dispatcher = dispatcher,
                        hovered = partHovered[NativeMessagePart.Root] == true,
                        onHoverChange = { partHovered[NativeMessagePart.Root] = it },
                    )
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release) {
                        dispatcher.performPointerClickUnless(
                            setOf(NativeMessagePartScope(NativeMessagePart.Close, inspectionKey)),
                        )
                    },
                contentAlignment = placement.messageBoxAlignment(),
            ) { messageContent() }
        }
    }

    if (!animateVisibility) {
        if (visible) inspectedMessageContent()
        return
    }

    AnimatedVisibility(
        visibleState = transitionState,
        enter = expandVertically(
            animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
            expandFrom = if (fromBottom) Alignment.Bottom else Alignment.Top,
            clip = false,
        ) + fadeIn(tween(NativeMessageTransitionMillis, easing = MessageEaseIn)) +
            scaleIn(
                animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
                initialScale = 0.85f,
                transformOrigin = NativeMessageTransformOrigin,
            ),
        exit = shrinkVertically(
            animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
            shrinkTowards = if (fromBottom) Alignment.Bottom else Alignment.Top,
            clip = false,
        ) + fadeOut(tween(NativeMessageTransitionMillis, easing = MessageEaseOut)) +
            scaleOut(
                animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
                targetScale = 0.85f,
                transformOrigin = NativeMessageTransformOrigin,
            ),
        modifier = Modifier,
    ) {
        inspectedMessageContent()
    }
}

@Composable
private fun NativeMessageBody(
    content: String,
    title: String?,
    timestampText: String?,
    type: NativeMessageType,
    iconColor: Color,
    closeIconColor: Color,
    closeIconHoverColor: Color,
    showIcon: Boolean,
    icon: (@Composable () -> Unit)?,
    spinProps: NativeMessageSpinProps?,
    closable: Boolean,
    multiline: Boolean,
    maxLines: Int,
    renderContent: (@Composable ColumnScope.() -> Unit)?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    style: NativeMessageStyle,
    dispatcher: NativePartInteractionDispatcher<NativeMessagePartScope>,
    partHovered: MutableMap<NativeMessagePart, Boolean>,
    messageId: Long?,
    placement: NativeMessagePlacement,
    visible: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusSmall)
    val hasIcon = showIcon && (icon != null || type != NativeMessageType.Default)
    val surfaceColor = if (palette.isDark) Color(0xFF48484E) else Color.White
    val contentMaxWidth = (
        NativeMessageSurfaceMaxWidth -
            40.dp -
            if (hasIcon) 30.dp else 0.dp -
            if (closable) 26.dp else 0.dp
        ).coerceAtLeast(0.dp)

    Box(
        modifier = modifier
            .widthIn(
                max = NativeMessageSurfaceMaxWidth + NativeMessageShadowHorizontalInset * 2,
            )
            .nativeMessageSubtleShadow(radius = metrics.radiusSmall, isDark = palette.isDark)
            .padding(
                start = NativeMessageShadowHorizontalInset,
                top = NativeMessageShadowTopInset,
                end = NativeMessageShadowHorizontalInset,
                bottom = NativeMessageShadowBottomInset,
            ),
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = NativeMessageSurfaceMaxWidth)
                .background(surfaceColor, shape)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = if (multiline || title != null || timestampText != null) {
                Alignment.Top
            } else {
                Alignment.CenterVertically
            },
        ) {
            if (hasIcon) {
                Box(
                    modifier = nativeMessagePartModifier(
                        part = NativeMessagePart.Icon,
                        style = style,
                        dispatcher = dispatcher,
                        partHovered = partHovered,
                        messageId = messageId,
                        type = type,
                        placement = placement,
                        closable = closable,
                        visible = visible,
                    )
                        .size(20.dp)
                        .padding(top = if (multiline || title != null || timestampText != null) 1.dp else 0.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    NativeMessageIconSlot(
                        type = type,
                        color = iconColor,
                        icon = icon,
                        spinProps = spinProps,
                    )
                }
                Box(modifier = Modifier.size(10.dp))
            }

            Column(
                modifier = nativeMessagePartModifier(
                    part = NativeMessagePart.Content,
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    messageId = messageId,
                    type = type,
                    placement = placement,
                    closable = closable,
                    visible = visible,
                ).widthIn(max = contentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (title != null || timestampText != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (title != null) {
                            Text(
                                text = title,
                                color = palette.text,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = nativeMessagePartModifier(
                                    part = NativeMessagePart.Header,
                                    style = style,
                                    dispatcher = dispatcher,
                                    partHovered = partHovered,
                                    messageId = messageId,
                                    type = type,
                                    placement = placement,
                                    closable = closable,
                                    visible = visible,
                                ),
                            )
                        } else {
                            Box(modifier = Modifier.weight(1f))
                        }
                        if (timestampText != null) {
                            Text(
                                text = timestampText,
                                color = palette.textMuted,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                modifier = nativeMessagePartModifier(
                                    part = NativeMessagePart.Timestamp,
                                    style = style,
                                    dispatcher = dispatcher,
                                    partHovered = partHovered,
                                    messageId = messageId,
                                    type = type,
                                    placement = placement,
                                    closable = closable,
                                    visible = visible,
                                ),
                            )
                        }
                    }
                }

                if (renderContent != null) {
                    renderContent()
                } else {
                    Text(
                        text = content,
                        color = palette.text,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        maxLines = if (multiline) Int.MAX_VALUE else maxLines.coerceAtLeast(1),
                        overflow = if (multiline) TextOverflow.Clip else TextOverflow.Ellipsis,
                    )
                }
            }

            if (closable) {
                Box(modifier = Modifier.size(10.dp))
                NativeMessageCloseButton(
                    baseColor = closeIconColor,
                    hoverColor = closeIconHoverColor,
                    onClick = {
                        dispatcher.performClick(
                            NativeMessagePartScope(NativeMessagePart.Close, messageId),
                            onClose,
                        )
                    },
                    modifier = nativeMessagePartModifier(
                        part = NativeMessagePart.Close,
                        style = style,
                        dispatcher = dispatcher,
                        partHovered = partHovered,
                        messageId = messageId,
                        type = type,
                        placement = placement,
                        closable = closable,
                        visible = visible,
                    ),
                )
            }
        }
    }
}

private fun Modifier.nativeMessageSubtleShadow(
    radius: Dp,
    isDark: Boolean,
): Modifier = drawBehind {
    val horizontalInset = NativeMessageShadowHorizontalInset.toPx()
    val topInset = NativeMessageShadowTopInset.toPx()
    val bottomInset = NativeMessageShadowBottomInset.toPx()
    val cardWidth = size.width - horizontalInset * 2
    val cardHeight = size.height - topInset - bottomInset
    if (cardWidth <= 0f || cardHeight <= 0f) return@drawBehind

    val scale = if (isDark) 1.45f else 1f
    val radiusPx = radius.toPx()
    val layers = listOf(
        MessageShadowLayer(expand = 5.dp, offsetY = 0.8.dp, alpha = 0.009f),
        MessageShadowLayer(expand = 4.dp, offsetY = 1.4.dp, alpha = 0.011f),
        MessageShadowLayer(expand = 3.dp, offsetY = 2.dp, alpha = 0.013f),
        MessageShadowLayer(expand = 1.5.dp, offsetY = 1.dp, alpha = 0.015f),
    )
    layers.forEach { layer ->
        val expand = layer.expand.toPx()
        drawRoundRect(
            color = Color.Black.copy(alpha = layer.alpha * scale),
            topLeft = Offset(horizontalInset - expand, topInset + layer.offsetY.toPx() - expand),
            size = Size(cardWidth + expand * 2, cardHeight + expand * 2),
            cornerRadius = CornerRadius(radiusPx + expand, radiusPx + expand),
        )
    }
}

private data class MessageShadowLayer(
    val expand: Dp,
    val offsetY: Dp,
    val alpha: Float,
)

@Composable
private fun NativeMessageCloseButton(
    baseColor: Color,
    hoverColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val closeInteraction = remember { MutableInteractionSource() }
    val closeHovered by closeInteraction.collectIsHoveredAsState()
    val closePressed by closeInteraction.collectIsPressedAsState()
    val targetIconColor = when {
        closePressed -> baseColor
        closeHovered -> hoverColor
        else -> baseColor
    }
    val targetBackground = when {
        closePressed -> if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f)
        closeHovered -> if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f)
        else -> Color.Transparent
    }
    val closeIconColor by animateColorAsState(
        targetValue = targetIconColor,
        animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
        label = "nativeMessageCloseIconColor",
    )
    val closeBackground by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
        label = "nativeMessageCloseBackground",
    )

    Box(
        modifier = modifier
            .size(16.dp)
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .clickable(
                interactionSource = closeInteraction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(closeBackground, RoundedCornerShape(metrics.radiusSmall)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val inset = 4.2f
                drawLine(
                    color = closeIconColor,
                    start = androidx.compose.ui.geometry.Offset(inset, inset),
                    end = androidx.compose.ui.geometry.Offset(size.width - inset, size.height - inset),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = closeIconColor,
                    start = androidx.compose.ui.geometry.Offset(size.width - inset, inset),
                    end = androidx.compose.ui.geometry.Offset(inset, size.height - inset),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun nativeMessagePartModifier(
    part: NativeMessagePart,
    style: NativeMessageStyle,
    dispatcher: NativePartInteractionDispatcher<NativeMessagePartScope>,
    partHovered: MutableMap<NativeMessagePart, Boolean>,
    messageId: Long?,
    type: NativeMessageType,
    placement: NativeMessagePlacement,
    closable: Boolean,
    visible: Boolean,
): Modifier {
    val scope = NativeMessagePartScope(part, messageId)
    val state = nativeMessagePartState(
        scope = scope,
        type = type,
        placement = placement,
        closable = closable,
        visible = visible,
        hovered = partHovered[part] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeMessage",
        partName = nativeInspectionPartName(part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = partHovered[part] == true,
        onHoverChange = { partHovered[part] = it },
        stableKey = messageId,
    )
}

@Composable
private fun NativeMessageIconSlot(
    type: NativeMessageType,
    color: Color,
    icon: (@Composable () -> Unit)?,
    spinProps: NativeMessageSpinProps?,
) {
    NativeIconSwitchTransition(
        targetState = NativeMessageIconState(
            type = type,
            hasCustomIcon = icon != null,
            color = color,
        ),
        durationMillis = NativeMessageTransitionMillis,
        initialScale = 0.75f,
        targetScale = 0.75f,
        contentAlignment = Alignment.Center,
        label = "nativeMessageIconSwitch",
    ) { iconState ->
        if (iconState.hasCustomIcon && icon != null) {
            CompositionLocalProvider(LocalContentColor provides iconState.color) {
                icon()
            }
        } else {
            NativeMessageGlyph(type = iconState.type, color = iconState.color, spinProps = spinProps)
        }
    }
}

@Composable
private fun NativeMessageGlyph(
    type: NativeMessageType,
    color: Color,
    spinProps: NativeMessageSpinProps?,
) {
    if (type == NativeMessageType.Loading) {
        NativeLoadingSpinner(
            size = spinProps?.size ?: 20.dp,
            color = spinProps?.color ?: color,
            strokeWidth = spinProps?.strokeWidth ?: 2.8f,
            durationMillis = spinProps?.durationMillis ?: 1600,
            scale = spinProps?.scale ?: 1f,
        )
        return
    }

    val resourcePath = messageIconResourcePath(type) ?: return
    val painter = rememberNativeResourcePainter(resourcePath) ?: return
    Image(
        painter = painter,
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = Modifier.size(20.dp),
    )
}

private fun messageIconResourcePath(type: NativeMessageType): String? {
    return when (type) {
        NativeMessageType.Info -> "drawable/message_info.svg"
        NativeMessageType.Success -> "drawable/message_success.svg"
        NativeMessageType.Warning -> "drawable/message_warning.svg"
        NativeMessageType.Error -> "drawable/message_error.svg"
        NativeMessageType.Default,
        NativeMessageType.Loading -> null
    }
}

@Composable
fun NativeMessageViewport(
    messages: List<NativeMessageItem>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 720.dp,
    maxVisible: Int = 0,
    placement: NativeMessagePlacement = NativeMessagePlacement.Top,
    edgePadding: Dp = 12.dp,
    defaultDurationMillis: Long = NativeMessageDefaultDurationMillis,
    popupLayer: Boolean = false,
) {
    var nodes by remember { mutableStateOf(listOf<NativeMessageNode>()) }
    val messageDefaults = NativeThemeDefaults.componentDefaults.message
    val density = LocalDensity.current
    val resolvedMax = when {
        maxVisible > 0 -> maxVisible
        messageDefaults?.max != null -> messageDefaults.max
        else -> 0
    }
    val exitCleanupMillis = NativeMessageTransitionMillis.toLong()

    val limitedMessages = remember(messages, resolvedMax) {
        if (resolvedMax <= 0 || messages.size <= resolvedMax) messages
        else messages.takeLast(resolvedMax)
    }

    LaunchedEffect(messages, resolvedMax) {
        if (resolvedMax > 0 && messages.size > resolvedMax) {
            messages.dropLast(resolvedMax).forEach { stale -> onDismiss(stale.id) }
        }
    }

    LaunchedEffect(limitedMessages) {
        val incomingById = limitedMessages.associateBy { it.id }
        val existingIds = nodes.map { it.item.id }.toSet()
        val merged = ArrayList<NativeMessageNode>(nodes.size + limitedMessages.size)

        nodes.forEach { node ->
            val incoming = incomingById[node.item.id]
            if (incoming != null) {
                merged += node.copy(item = incoming, phase = NativeMessagePhase.Visible)
            } else {
                merged += if (node.phase == NativeMessagePhase.Exiting) {
                    node
                } else {
                    node.copy(phase = NativeMessagePhase.Exiting)
                }
            }
        }

        limitedMessages.forEach { incoming ->
            if (incoming.id !in existingIds) {
                merged += NativeMessageNode(item = incoming, phase = NativeMessagePhase.Visible)
            }
        }

        nodes = merged
    }

    if (popupLayer) {
        Box(modifier = modifier.fillMaxSize()) {
            NativeMessagePlacementRenderOrder.forEach { groupPlacement ->
                val placementNodes = nodes.filter { (it.item.placement ?: placement) == groupPlacement }
                if (placementNodes.isEmpty()) return@forEach
                val edgePaddingPx = with(density) { edgePadding.roundToPx() }
                val topPaddingPx = with(density) { 12.dp.roundToPx() }
                val bottomPaddingPx = with(density) { 4.dp.roundToPx() }
                Popup(
                    popupPositionProvider = remember(groupPlacement, edgePaddingPx, topPaddingPx, bottomPaddingPx) {
                        NativeMessagePopupPositionProvider(
                            placement = groupPlacement,
                            edgePaddingPx = edgePaddingPx,
                            topPaddingPx = topPaddingPx,
                            bottomPaddingPx = bottomPaddingPx,
                        )
                    },
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false,
                        clippingEnabled = false,
                    ),
                ) {
                    NativeIndependentInspectionRoot(kind = "message") {
                    NativeMessagePlacementColumn(
                        nodes = placementNodes,
                        groupPlacement = groupPlacement,
                        width = width,
                        durationMillis = messageDefaults?.durationMillis,
                        defaultDurationMillis = defaultDurationMillis,
                        exitCleanupMillis = exitCleanupMillis,
                        onDismiss = onDismiss,
                        onExited = { id -> nodes = nodes.filterNot { it.item.id == id } },
                        fillPlacementWidth = false,
                    )
                    }
                }
            }
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            NativeMessagePlacementRenderOrder.forEach { groupPlacement ->
                val placementNodes = nodes.filter { (it.item.placement ?: placement) == groupPlacement }
                if (placementNodes.isEmpty()) return@forEach
                NativeMessagePlacementColumn(
                    nodes = placementNodes,
                    groupPlacement = groupPlacement,
                    width = width,
                    durationMillis = messageDefaults?.durationMillis,
                    defaultDurationMillis = defaultDurationMillis,
                    exitCleanupMillis = exitCleanupMillis,
                    onDismiss = onDismiss,
                    onExited = { id -> nodes = nodes.filterNot { it.item.id == id } },
                    fillPlacementWidth = true,
                    modifier = Modifier
                        .align(groupPlacement.viewportAlignment())
                        .padding(groupPlacement.viewportPadding(edgePadding)),
                )
            }
        }
    }
}

@Composable
private fun NativeMessagePlacementColumn(
    nodes: List<NativeMessageNode>,
    groupPlacement: NativeMessagePlacement,
    width: Dp,
    durationMillis: Long?,
    defaultDurationMillis: Long,
    exitCleanupMillis: Long,
    onDismiss: (Long) -> Unit,
    onExited: (Long) -> Unit,
    fillPlacementWidth: Boolean,
    modifier: Modifier = Modifier,
) {
    val fromBottom = groupPlacement.isBottomPlacement()
    val columnModifier = if (fillPlacementWidth) {
        modifier.width(width + NativeMessageShadowHorizontalInset * 2)
    } else {
        modifier.widthIn(max = width + NativeMessageShadowHorizontalInset * 2)
    }

    Column(
        modifier = columnModifier,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        horizontalAlignment = groupPlacement.messageAlignment(),
    ) {
        nodes.forEach { node ->
            key(node.item.id) {
                NativeMessagePlacementItem(
                    node = node,
                    groupPlacement = groupPlacement,
                    fromBottom = fromBottom,
                    durationMillis = durationMillis,
                    defaultDurationMillis = defaultDurationMillis,
                    exitCleanupMillis = exitCleanupMillis,
                    onDismiss = onDismiss,
                    onExited = onExited,
                    fillPlacementWidth = fillPlacementWidth,
                )
            }
        }
    }
}

@Composable
private fun NativeMessagePlacementItem(
    node: NativeMessageNode,
    groupPlacement: NativeMessagePlacement,
    fromBottom: Boolean,
    durationMillis: Long?,
    defaultDurationMillis: Long,
    exitCleanupMillis: Long,
    onDismiss: (Long) -> Unit,
    onExited: (Long) -> Unit,
    fillPlacementWidth: Boolean,
) {
    val isVisible = node.phase == NativeMessagePhase.Visible
    val itemTransitionState = remember { MutableTransitionState(false) }

    LaunchedEffect(isVisible) {
        itemTransitionState.targetState = isVisible
    }

    LaunchedEffect(node.phase, node.item.id) {
        if (node.phase == NativeMessagePhase.Exiting) {
            node.item.onLeave?.invoke()
            delay(exitCleanupMillis)
            node.item.onAfterLeave?.invoke()
            onExited(node.item.id)
        }
    }

    val itemModifier = if (fillPlacementWidth) Modifier.fillMaxWidth() else Modifier

    Box(
        modifier = itemModifier,
        contentAlignment = groupPlacement.messageBoxAlignment(),
    ) {
        AnimatedVisibility(
            visibleState = itemTransitionState,
            enter = expandVertically(
                animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
                expandFrom = if (fromBottom) Alignment.Bottom else Alignment.Top,
                clip = false,
            ) + fadeIn(tween(NativeMessageTransitionMillis, easing = MessageEaseIn)) +
                scaleIn(
                    animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
                    initialScale = 0.85f,
                    transformOrigin = NativeMessageTransformOrigin,
                ),
            exit = shrinkVertically(
                animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
                shrinkTowards = if (fromBottom) Alignment.Bottom else Alignment.Top,
                clip = false,
            ) + fadeOut(tween(NativeMessageTransitionMillis, easing = MessageEaseOut)) +
                scaleOut(
                    animationSpec = tween(NativeMessageTransitionMillis, easing = MessageEaseInOut),
                    targetScale = 0.85f,
                    transformOrigin = NativeMessageTransformOrigin,
                ),
        ) {
            NativeMessage(
                modifier = Modifier,
                content = node.item.content,
                title = node.item.title,
                type = node.item.type,
                closable = node.item.closable,
                durationMillis = if (isVisible) {
                    node.item.durationMillis ?: durationMillis ?: defaultDurationMillis
                } else {
                    0L
                },
                visible = true,
                showIcon = node.item.showIcon,
                keepAliveOnHover = node.item.keepAliveOnHover,
                timestampText = node.item.timestampText,
                multiline = node.item.multiline,
                maxLines = node.item.maxLines,
                icon = node.item.icon,
                spinProps = node.item.spinProps,
                renderContent = node.item.renderContent,
                renderMessage = node.item.renderMessage,
                placement = groupPlacement,
                animateVisibility = false,
                style = node.item.style,
                interactions = node.item.interactions,
                inspectionKey = node.item.id,
                onClose = node.item.onClose,
                onRequestClose = {
                    if (node.phase == NativeMessagePhase.Visible) {
                        onDismiss(node.item.id)
                    }
                },
            )
        }
    }
}

private fun NativeMessagePlacement.isBottomPlacement(): Boolean {
    return this == NativeMessagePlacement.Bottom ||
        this == NativeMessagePlacement.BottomLeft ||
        this == NativeMessagePlacement.BottomRight
}

private class NativeMessagePopupPositionProvider(
    private val placement: NativeMessagePlacement,
    private val edgePaddingPx: Int,
    private val topPaddingPx: Int,
    private val bottomPaddingPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val anchorLeft = anchorBounds.left
        val anchorTop = anchorBounds.top
        val anchorRight = anchorBounds.right
        val anchorBottom = anchorBounds.bottom
        val anchorWidth = (anchorRight - anchorLeft).coerceAtLeast(0)
        val preferredX = when (placement) {
            NativeMessagePlacement.TopLeft,
            NativeMessagePlacement.BottomLeft -> anchorLeft + edgePaddingPx
            NativeMessagePlacement.TopRight,
            NativeMessagePlacement.BottomRight -> anchorRight - popupContentSize.width - edgePaddingPx
            NativeMessagePlacement.Top,
            NativeMessagePlacement.Bottom -> anchorLeft + (anchorWidth - popupContentSize.width) / 2
        }
        val preferredY = if (placement.isBottomPlacement()) {
            anchorBottom - popupContentSize.height - bottomPaddingPx
        } else {
            anchorTop + topPaddingPx
        }
        return IntOffset(
            x = preferredX.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y = preferredY.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0)),
        )
    }
}

private fun NativeMessagePlacement.viewportAlignment(): Alignment {
    return when (this) {
        NativeMessagePlacement.Top -> Alignment.TopCenter
        NativeMessagePlacement.TopLeft -> Alignment.TopStart
        NativeMessagePlacement.TopRight -> Alignment.TopEnd
        NativeMessagePlacement.Bottom -> Alignment.BottomCenter
        NativeMessagePlacement.BottomLeft -> Alignment.BottomStart
        NativeMessagePlacement.BottomRight -> Alignment.BottomEnd
    }
}

private fun NativeMessagePlacement.messageAlignment(): Alignment.Horizontal {
    return when (this) {
        NativeMessagePlacement.Top,
        NativeMessagePlacement.Bottom -> Alignment.CenterHorizontally
        NativeMessagePlacement.TopLeft,
        NativeMessagePlacement.BottomLeft -> Alignment.Start
        NativeMessagePlacement.TopRight,
        NativeMessagePlacement.BottomRight -> Alignment.End
    }
}

private fun NativeMessagePlacement.messageBoxAlignment(): Alignment {
    return when (this) {
        NativeMessagePlacement.Top,
        NativeMessagePlacement.Bottom -> Alignment.Center
        NativeMessagePlacement.TopLeft,
        NativeMessagePlacement.BottomLeft -> Alignment.CenterStart
        NativeMessagePlacement.TopRight,
        NativeMessagePlacement.BottomRight -> Alignment.CenterEnd
    }
}

private fun NativeMessagePlacement.viewportPadding(edgePadding: Dp): PaddingValues {
    return PaddingValues(
        start = if (this == NativeMessagePlacement.TopLeft || this == NativeMessagePlacement.BottomLeft) edgePadding else 0.dp,
        end = if (this == NativeMessagePlacement.TopRight || this == NativeMessagePlacement.BottomRight) edgePadding else 0.dp,
        top = if (isBottomPlacement()) 0.dp else 12.dp,
        bottom = if (isBottomPlacement()) 4.dp else 0.dp,
    )
}
