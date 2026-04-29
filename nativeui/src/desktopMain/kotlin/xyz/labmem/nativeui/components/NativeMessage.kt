package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.theme.NativeMessageTypeTokens
import xyz.labmem.nativeui.theme.NativeThemeDefaults

enum class NativeMessageType {
    Info, Success, Warning, Error, Loading
}

enum class NativeMessagePlacement {
    Top,
    TopLeft,
    TopRight,
    Bottom,
    BottomLeft,
    BottomRight,
}

data class NativeMessageItem(
    val id: Long,
    val content: String,
    val title: String? = null,
    val type: NativeMessageType = NativeMessageType.Info,
    val closable: Boolean = true,
    val durationMillis: Long? = 2400L,
    val showIcon: Boolean = true,
    val keepAliveOnHover: Boolean = true,
    val timestampText: String? = null,
    val multiline: Boolean = false,
    val maxLines: Int = 2,
    val icon: (@Composable () -> Unit)? = null,
    val renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    val onClose: (() -> Unit)? = null,
)

private val MessageEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private enum class NativeMessagePhase {
    Visible,
    Exiting,
}

private data class NativeMessageNode(
    val item: NativeMessageItem,
    val phase: NativeMessagePhase = NativeMessagePhase.Visible,
)

private fun messageTokensOf(
    type: NativeMessageType,
    info: NativeMessageTypeTokens,
    success: NativeMessageTypeTokens,
    warning: NativeMessageTypeTokens,
    error: NativeMessageTypeTokens,
): NativeMessageTypeTokens {
    return when (type) {
        NativeMessageType.Info -> info
        NativeMessageType.Success -> success
        NativeMessageType.Warning -> warning
        NativeMessageType.Error -> error
        NativeMessageType.Loading -> info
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
    keepAliveOnHover: Boolean = true,
    timestampText: String? = null,
    multiline: Boolean = false,
    maxLines: Int = 2,
    icon: (@Composable () -> Unit)? = null,
    renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    placement: NativeMessagePlacement = NativeMessagePlacement.Top,
    onClose: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val messageTokens = NativeThemeDefaults.semantic.message
    val motion = NativeThemeDefaults.motion
    val resolvedClosable = closable ?: NativeThemeDefaults.componentDefaults.message?.closable ?: true
    val typeTokens = messageTokensOf(
        type = type,
        info = messageTokens.info,
        success = messageTokens.success,
        warning = messageTokens.warning,
        error = messageTokens.error,
    )

    val transitionState = remember { MutableTransitionState(false) }
    var hovered by remember { mutableStateOf(false) }
    var remainingMillis by remember(visible, durationMillis) { mutableLongStateOf(durationMillis ?: 0L) }
    var lastCountdownStartedAt by remember { mutableLongStateOf(0L) }
    val fromBottom = remember(placement) {
        placement == NativeMessagePlacement.Bottom ||
            placement == NativeMessagePlacement.BottomLeft ||
            placement == NativeMessagePlacement.BottomRight
    }
    val pauseTimer = keepAliveOnHover && hovered

    LaunchedEffect(visible) {
        transitionState.targetState = visible
    }

    LaunchedEffect(
        transitionState.currentState,
        transitionState.targetState,
        transitionState.isIdle,
    ) {
        if (!transitionState.currentState && !transitionState.targetState && transitionState.isIdle) {
            onAfterLeave?.invoke()
        }
    }

    LaunchedEffect(visible, durationMillis) {
        if (!visible || durationMillis == null || durationMillis <= 0L) {
            remainingMillis = 0L
            lastCountdownStartedAt = 0L
            return@LaunchedEffect
        }
        remainingMillis = durationMillis
        lastCountdownStartedAt = System.currentTimeMillis()
    }

    LaunchedEffect(visible, durationMillis, pauseTimer) {
        if (!visible || durationMillis == null || durationMillis <= 0L || !pauseTimer) return@LaunchedEffect
        val elapsed = (System.currentTimeMillis() - lastCountdownStartedAt).coerceAtLeast(0L)
        remainingMillis = (remainingMillis - elapsed).coerceAtLeast(0L)
    }

    LaunchedEffect(visible, durationMillis, pauseTimer, remainingMillis) {
        if (!visible || durationMillis == null || durationMillis <= 0L || pauseTimer || remainingMillis <= 0L) {
            if (visible && durationMillis != null && durationMillis > 0L && !pauseTimer && remainingMillis <= 0L) {
                onClose?.invoke()
            }
            return@LaunchedEffect
        }
        lastCountdownStartedAt = System.currentTimeMillis()
        delay(remainingMillis)
        if (visible && !(keepAliveOnHover && hovered)) onClose?.invoke()
    }

    AnimatedVisibility(
        visibleState = transitionState,
        enter = fadeIn(tween(motion.durationFast, easing = MessageEasing)) +
            slideInVertically(
                tween(motion.durationMid, easing = MessageEasing),
                initialOffsetY = { if (fromBottom) 20 else -20 },
            ) +
            scaleIn(tween(motion.durationMid, easing = MessageEasing), initialScale = 0.95f),
        exit = fadeOut(tween(motion.durationFast, easing = MessageEasing)) +
            slideOutVertically(
                tween(motion.durationFast, easing = MessageEasing),
                targetOffsetY = { if (fromBottom) 14 else -14 },
            ) +
            scaleOut(tween(motion.durationFast, easing = MessageEasing), targetScale = 0.98f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .background(typeTokens.background, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                .border(1.dp, typeTokens.border, androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                .padding(horizontal = 0.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(if (multiline) 34.dp else 28.dp)
                    .background(
                        typeTokens.icon,
                        androidx.compose.foundation.shape.RoundedCornerShape(
                            topEnd = 999.dp,
                            bottomEnd = 999.dp,
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                if (showIcon) {
                    Box(
                        modifier = Modifier.padding(top = if (multiline) 2.dp else 0.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .background(
                                    typeTokens.iconBackground,
                                    androidx.compose.foundation.shape.RoundedCornerShape(999.dp),
                                ),
                        contentAlignment = Alignment.Center,
                        ) {
                            if (icon != null) {
                                icon()
                            } else {
                                NativeMessageGlyph(type = type, color = typeTokens.icon)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (title != null || timestampText != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            title?.let {
                                Text(
                                    text = it,
                                    color = palette.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } ?: Box(modifier = Modifier.weight(1f))
                            timestampText?.let {
                                Text(
                                    text = it,
                                    color = palette.textMuted,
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
                            maxLines = if (multiline) Int.MAX_VALUE else maxLines.coerceAtLeast(1),
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

            if (resolvedClosable) {
                    val closeInteraction = remember { MutableInteractionSource() }
                    val closeHovered by closeInteraction.collectIsHoveredAsState()
                    val closePressed by closeInteraction.collectIsPressedAsState()
                    val closeIconColor = when {
                        closePressed -> messageTokens.closeIconHover
                        closeHovered -> messageTokens.closeIconHover
                        else -> messageTokens.closeIcon
                    }

                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(
                                interactionSource = closeInteraction,
                                indication = null,
                                onClick = { onClose?.invoke() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(11.dp)) {
                            drawLine(
                                color = closeIconColor,
                                start = androidx.compose.ui.geometry.Offset(1.6f, 1.6f),
                                end = androidx.compose.ui.geometry.Offset(size.width - 1.6f, size.height - 1.6f),
                                strokeWidth = 1.6f,
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = closeIconColor,
                                start = androidx.compose.ui.geometry.Offset(size.width - 1.6f, 1.6f),
                                end = androidx.compose.ui.geometry.Offset(1.6f, size.height - 1.6f),
                                strokeWidth = 1.6f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeMessageGlyph(type: NativeMessageType, color: Color) {
    if (type == NativeMessageType.Loading) {
        NativeLoadingSpinner(
            size = 10.dp,
            color = color,
            strokeWidth = 1.8f,
        )
        return
    }

    Canvas(modifier = Modifier.size(10.dp)) {
        when (type) {
            NativeMessageType.Info -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width / 2f, 3.3f),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 2f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = color,
                    radius = 1.2f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, 1.6f),
                )
            }

            NativeMessageType.Success -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(1.4f, size.height * 0.56f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 1.7f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 1.7f),
                    end = androidx.compose.ui.geometry.Offset(size.width - 1.3f, 2f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
            }

            NativeMessageType.Warning -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width / 2f, 1.6f),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 3f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = color,
                    radius = 1.1f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 1.2f),
                )
            }

            NativeMessageType.Error -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(1.7f, 1.7f),
                    end = androidx.compose.ui.geometry.Offset(size.width - 1.7f, size.height - 1.7f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width - 1.7f, 1.7f),
                    end = androidx.compose.ui.geometry.Offset(1.7f, size.height - 1.7f),
                    strokeWidth = 1.8f,
                    cap = StrokeCap.Round,
                )
            }

            NativeMessageType.Loading -> Unit
        }
    }
}

@Composable
fun NativeMessageViewport(
    messages: List<NativeMessageItem>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 360.dp,
    maxVisible: Int = 6,
    placement: NativeMessagePlacement = NativeMessagePlacement.Top,
    edgePadding: Dp = 24.dp,
) {
    var nodes by remember { mutableStateOf(listOf<NativeMessageNode>()) }
    val motion = NativeThemeDefaults.motion
    val exitCleanupMillis = motion.durationMid.toLong()
    val fromBottom = remember(placement) {
        placement == NativeMessagePlacement.Bottom ||
            placement == NativeMessagePlacement.BottomLeft ||
            placement == NativeMessagePlacement.BottomRight
    }
    val viewportAlignment = when (placement) {
        NativeMessagePlacement.Top -> Alignment.TopCenter
        NativeMessagePlacement.TopLeft -> Alignment.TopStart
        NativeMessagePlacement.TopRight -> Alignment.TopEnd
        NativeMessagePlacement.Bottom -> Alignment.BottomCenter
        NativeMessagePlacement.BottomLeft -> Alignment.BottomStart
        NativeMessagePlacement.BottomRight -> Alignment.BottomEnd
    }

    val limitedMessages = remember(messages, maxVisible) {
        if (maxVisible <= 0 || messages.size <= maxVisible) messages
        else messages.takeLast(maxVisible)
    }

    LaunchedEffect(messages, maxVisible) {
        if (maxVisible > 0 && messages.size > maxVisible) {
            messages
                .dropLast(maxVisible)
                .forEach { stale -> onDismiss(stale.id) }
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
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(viewportAlignment)
                .padding(horizontal = edgePadding, vertical = 12.dp)
                .width(width)
                .animateContentSize(animationSpec = tween(motion.durationMid, easing = MessageEasing)),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        nodes.forEach { node ->
            key(node.item.id) {
                val isVisible = node.phase == NativeMessagePhase.Visible

                LaunchedEffect(node.phase, node.item.id) {
                    if (node.phase == NativeMessagePhase.Exiting) {
                        delay(exitCleanupMillis)
                        nodes = nodes.filterNot { it.item.id == node.item.id }
                    }
                }

                AnimatedVisibility(
                    visible = isVisible,
                    enter = expandVertically(
                        animationSpec = tween(motion.durationMid, easing = MessageEasing),
                        expandFrom = if (fromBottom) Alignment.Bottom else Alignment.Top,
                    ) + fadeIn(tween(motion.durationFast, easing = MessageEasing)),
                    exit = shrinkVertically(
                        animationSpec = tween(motion.durationMid, easing = MessageEasing),
                        shrinkTowards = if (fromBottom) Alignment.Bottom else Alignment.Top,
                    ) + fadeOut(tween(motion.durationFast, easing = MessageEasing)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    NativeMessage(
                        modifier = Modifier.fillMaxWidth(),
                        content = node.item.content,
                        title = node.item.title,
                        type = node.item.type,
                        closable = node.item.closable,
                        durationMillis = if (isVisible) node.item.durationMillis else null,
                        visible = true,
                        showIcon = node.item.showIcon,
                        keepAliveOnHover = node.item.keepAliveOnHover,
                        timestampText = node.item.timestampText,
                        multiline = node.item.multiline,
                        maxLines = node.item.maxLines,
                        icon = node.item.icon,
                        renderContent = node.item.renderContent,
                        placement = placement,
                        onClose = {
                            if (node.phase == NativeMessagePhase.Visible) {
                                node.item.onClose?.invoke()
                                onDismiss(node.item.id)
                            }
                        },
                    )
                }
            }
        }
        }
    }
}


