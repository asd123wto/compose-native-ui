package xyz.labmme.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.labmme.nativeui.theme.NativeNotificationTokens
import xyz.labmme.nativeui.theme.NativeNotificationTypeTokens
import xyz.labmme.nativeui.theme.NativeThemeDefaults

enum class NativeNotificationType {
    Default,
    Info,
    Success,
    Warning,
    Error,
    Loading,
}

enum class NativeNotificationPlacement {
    TopLeft,
    TopRight,
    BottomLeft,
    BottomRight,
}

data class NativeNotificationItem(
    val id: Long = 0L,
    val title: String,
    val content: String? = null,
    val type: NativeNotificationType = NativeNotificationType.Default,
    val closable: Boolean = true,
    val durationMillis: Long? = 4500L,
    val keepAliveOnHover: Boolean = true,
    val showIcon: Boolean = true,
    val icon: (@Composable () -> Unit)? = null,
    val avatar: (@Composable () -> Unit)? = null,
    val meta: (@Composable () -> Unit)? = null,
    val action: (@Composable RowScope.() -> Unit)? = null,
    val renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    val onClose: (() -> Unit)? = null,
)

@Stable
class NativeNotificationHostState {
    private var idSeed by mutableLongStateOf(0L)
    var items by mutableStateOf(listOf<NativeNotificationItem>())
        private set

    private fun nextId(): Long {
        idSeed += 1L
        return idSeed
    }

    private fun normalizeId(id: Long): Long {
        if (id <= 0L || items.any { it.id == id }) return nextId()
        if (id > idSeed) idSeed = id
        return id
    }

    fun create(item: NativeNotificationItem): Long {
        val assigned = normalizeId(item.id)
        items = items + item.copy(id = assigned)
        return assigned
    }

    fun open(
        title: String,
        content: String? = null,
        type: NativeNotificationType = NativeNotificationType.Default,
        closable: Boolean = true,
        durationMillis: Long? = 4500L,
        keepAliveOnHover: Boolean = true,
        showIcon: Boolean = true,
        onClose: (() -> Unit)? = null,
    ): Long {
        return create(
            NativeNotificationItem(
                title = title,
                content = content,
                type = type,
                closable = closable,
                durationMillis = durationMillis,
                keepAliveOnHover = keepAliveOnHover,
                showIcon = showIcon,
                onClose = onClose,
            ),
        )
    }

    fun info(title: String, content: String? = null, durationMillis: Long? = 4500L): Long {
        return open(title = title, content = content, type = NativeNotificationType.Info, durationMillis = durationMillis)
    }

    fun success(title: String, content: String? = null, durationMillis: Long? = 4500L): Long {
        return open(
            title = title,
            content = content,
            type = NativeNotificationType.Success,
            durationMillis = durationMillis,
        )
    }

    fun warning(title: String, content: String? = null, durationMillis: Long? = 4500L): Long {
        return open(
            title = title,
            content = content,
            type = NativeNotificationType.Warning,
            durationMillis = durationMillis,
        )
    }

    fun error(title: String, content: String? = null, durationMillis: Long? = 4500L): Long {
        return open(
            title = title,
            content = content,
            type = NativeNotificationType.Error,
            durationMillis = durationMillis,
        )
    }

    fun loading(title: String, content: String? = null, durationMillis: Long? = null): Long {
        return open(
            title = title,
            content = content,
            type = NativeNotificationType.Loading,
            durationMillis = durationMillis,
            closable = true,
        )
    }

    fun update(id: Long, transform: (NativeNotificationItem) -> NativeNotificationItem): Boolean {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return false
        val old = items[index]
        val next = transform(old).copy(id = id)
        val updated = items.toMutableList()
        updated[index] = next
        items = updated
        return true
    }

    fun destroy(id: Long) {
        items = items.filterNot { it.id == id }
    }

    fun destroyAll() {
        items = emptyList()
    }
}

@Composable
fun rememberNativeNotificationHostState(): NativeNotificationHostState {
    return remember { NativeNotificationHostState() }
}

private val NotificationEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private const val NotificationExitCleanupMillis = 240L
private const val NotificationTimerTickMillis = 36L

private enum class NativeNotificationPhase {
    Visible,
    Exiting,
}

private data class NativeNotificationNode(
    val item: NativeNotificationItem,
    val phase: NativeNotificationPhase = NativeNotificationPhase.Visible,
)

private fun notificationTokensOf(
    type: NativeNotificationType,
    tokens: NativeNotificationTokens,
): NativeNotificationTypeTokens {
    return when (type) {
        NativeNotificationType.Default -> tokens.default
        NativeNotificationType.Info -> tokens.info
        NativeNotificationType.Success -> tokens.success
        NativeNotificationType.Warning -> tokens.warning
        NativeNotificationType.Error -> tokens.error
        NativeNotificationType.Loading -> tokens.info
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeNotification(
    item: NativeNotificationItem,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    placement: NativeNotificationPlacement = NativeNotificationPlacement.TopRight,
    onClose: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val notificationTokens = NativeThemeDefaults.semantic.notification
    val typeTokens = notificationTokensOf(item.type, notificationTokens)
    val transitionState = remember { MutableTransitionState(false) }
    var hovered by remember { mutableStateOf(false) }
    val fromBottom = remember(placement) {
        placement == NativeNotificationPlacement.BottomLeft ||
            placement == NativeNotificationPlacement.BottomRight
    }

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

    LaunchedEffect(visible, item.durationMillis, item.keepAliveOnHover) {
        val duration = item.durationMillis ?: return@LaunchedEffect
        if (!visible || duration <= 0L) return@LaunchedEffect
        var remaining = duration
        while (remaining > 0L && visible) {
            if (item.keepAliveOnHover && hovered) {
                delay(NotificationTimerTickMillis)
                continue
            }
            val step = minOf(remaining, NotificationTimerTickMillis)
            delay(step)
            if (!(item.keepAliveOnHover && hovered)) remaining -= step
        }
        if (visible) onClose?.invoke()
    }

    AnimatedVisibility(
        visibleState = transitionState,
        enter = fadeIn(tween(160, easing = NotificationEasing)) +
            slideInVertically(
                tween(220, easing = NotificationEasing),
                initialOffsetY = { if (fromBottom) 24 else -24 },
            ) +
            scaleIn(tween(220, easing = NotificationEasing), initialScale = 0.96f),
        exit = fadeOut(tween(180, easing = NotificationEasing)) +
            slideOutVertically(
                tween(190, easing = NotificationEasing),
                targetOffsetY = { if (fromBottom) 18 else -18 },
            ) +
            scaleOut(tween(190, easing = NotificationEasing), targetScale = 0.98f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .background(typeTokens.background, RoundedCornerShape(10.dp))
                .border(1.dp, typeTokens.border, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (item.avatar != null) {
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center,
                ) { item.avatar.invoke() }
            }

            if (item.showIcon) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(typeTokens.iconBackground, RoundedCornerShape(999.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (item.icon != null) item.icon.invoke()
                    else NativeNotificationGlyph(item.type, color = typeTokens.icon)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        color = palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.meta != null) {
                        Box(
                            modifier = Modifier.padding(start = 10.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) { item.meta.invoke() }
                    }
                }

                if (item.renderContent != null) {
                    item.renderContent.invoke(this)
                } else if (!item.content.isNullOrBlank()) {
                    Text(
                        text = item.content,
                        color = palette.textMuted,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (item.action != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        content = item.action,
                    )
                }
            }

            if (item.closable) {
                val closeInteraction = remember { MutableInteractionSource() }
                val closeHovered by closeInteraction.collectIsHoveredAsState()
                val closePressed by closeInteraction.collectIsPressedAsState()
                val closeIconColor = when {
                    closePressed -> notificationTokens.closeIconHover
                    closeHovered -> notificationTokens.closeIconHover
                    else -> notificationTokens.closeIcon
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

@Composable
private fun NativeNotificationGlyph(type: NativeNotificationType, color: Color) {
    val loadingRotation by rememberInfiniteTransition(label = "native-notification-loading")
        .animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
            ),
            label = "native-notification-loading-angle",
        )

    Canvas(modifier = Modifier.size(12.dp)) {
        when (type) {
            NativeNotificationType.Default -> {
                drawCircle(
                    color = color,
                    radius = 2f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                )
            }

            NativeNotificationType.Info -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width / 2f, 3.6f),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 2.2f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = color,
                    radius = 1.3f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, 1.8f),
                )
            }

            NativeNotificationType.Success -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(1.8f, size.height * 0.58f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 2f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height - 2f),
                    end = androidx.compose.ui.geometry.Offset(size.width - 1.7f, 2.2f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round,
                )
            }

            NativeNotificationType.Warning -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width / 2f, 1.9f),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 3.3f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = color,
                    radius = 1.15f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 1.4f),
                )
            }

            NativeNotificationType.Error -> {
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(2f, 2f),
                    end = androidx.compose.ui.geometry.Offset(size.width - 2f, size.height - 2f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = androidx.compose.ui.geometry.Offset(size.width - 2f, 2f),
                    end = androidx.compose.ui.geometry.Offset(2f, size.height - 2f),
                    strokeWidth = 1.9f,
                    cap = StrokeCap.Round,
                )
            }

            NativeNotificationType.Loading -> {
                rotate(loadingRotation) {
                    drawArc(
                        color = color,
                        startAngle = -35f,
                        sweepAngle = 300f,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(1.2f, 1.2f),
                        size = androidx.compose.ui.geometry.Size(size.width - 2.4f, size.height - 2.4f),
                        style = Stroke(width = 1.9f, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}

@Composable
fun NativeNotificationViewport(
    items: List<NativeNotificationItem>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 380.dp,
    max: Int = 5,
    scrollable: Boolean = false,
    placement: NativeNotificationPlacement = NativeNotificationPlacement.TopRight,
    edgePadding: Dp = 20.dp,
    maxHeight: Dp = 560.dp,
) {
    var nodes by remember { mutableStateOf(listOf<NativeNotificationNode>()) }
    val fromBottom = remember(placement) {
        placement == NativeNotificationPlacement.BottomLeft ||
            placement == NativeNotificationPlacement.BottomRight
    }
    val viewportAlignment = when (placement) {
        NativeNotificationPlacement.TopLeft -> Alignment.TopStart
        NativeNotificationPlacement.TopRight -> Alignment.TopEnd
        NativeNotificationPlacement.BottomLeft -> Alignment.BottomStart
        NativeNotificationPlacement.BottomRight -> Alignment.BottomEnd
    }
    val incomingItems = remember(items, max, scrollable) {
        if (scrollable || max <= 0 || items.size <= max) items
        else items.takeLast(max)
    }

    LaunchedEffect(items, max, scrollable) {
        if (!scrollable && max > 0 && items.size > max) {
            items.dropLast(max).forEach { stale -> onDismiss(stale.id) }
        }
    }

    LaunchedEffect(incomingItems) {
        val incomingById = incomingItems.associateBy { it.id }
        val existingIds = nodes.map { it.item.id }.toSet()
        val merged = ArrayList<NativeNotificationNode>(nodes.size + incomingItems.size)

        nodes.forEach { node ->
            val incoming = incomingById[node.item.id]
            if (incoming != null) {
                merged += node.copy(item = incoming, phase = NativeNotificationPhase.Visible)
            } else {
                merged += if (node.phase == NativeNotificationPhase.Exiting) {
                    node
                } else {
                    node.copy(phase = NativeNotificationPhase.Exiting)
                }
            }
        }

        incomingItems.forEach { incoming ->
            if (incoming.id !in existingIds) {
                merged += NativeNotificationNode(item = incoming, phase = NativeNotificationPhase.Visible)
            }
        }

        nodes = merged
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(viewportAlignment)
                .padding(horizontal = edgePadding, vertical = 14.dp)
                .width(width)
                .then(
                    if (scrollable) {
                        Modifier
                            .heightIn(max = maxHeight)
                            .verticalScroll(rememberScrollState())
                    } else {
                        Modifier
                    },
                )
                .animateContentSize(animationSpec = tween(220, easing = NotificationEasing)),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            nodes.forEach { node ->
                key(node.item.id) {
                    val isVisible = node.phase == NativeNotificationPhase.Visible

                    LaunchedEffect(node.phase, node.item.id) {
                        if (node.phase == NativeNotificationPhase.Exiting) {
                            delay(NotificationExitCleanupMillis)
                            nodes = nodes.filterNot { it.item.id == node.item.id }
                        }
                    }

                    AnimatedVisibility(
                        visible = isVisible,
                        enter = expandVertically(
                            animationSpec = tween(220, easing = NotificationEasing),
                            expandFrom = if (fromBottom) Alignment.Bottom else Alignment.Top,
                        ) + fadeIn(tween(170, easing = NotificationEasing)),
                        exit = shrinkVertically(
                            animationSpec = tween(220, easing = NotificationEasing),
                            shrinkTowards = if (fromBottom) Alignment.Bottom else Alignment.Top,
                        ) + fadeOut(tween(170, easing = NotificationEasing)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        NativeNotification(
                            item = node.item,
                            modifier = Modifier.fillMaxWidth(),
                            visible = true,
                            placement = placement,
                            onClose = {
                                if (node.phase == NativeNotificationPhase.Visible) {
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
