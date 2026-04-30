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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.theme.NativeNotificationTokens
import xyz.labmem.nativeui.theme.NativeNotificationTypeTokens
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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
    val closable: Boolean? = null,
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
        closable: Boolean? = null,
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
    val motion = NativeThemeDefaults.motion
    val notificationDefaults = NativeThemeDefaults.componentDefaults.notification
    val typeTokens = notificationTokensOf(item.type, notificationTokens)
    val metrics = NativeThemeDefaults.metrics
    val resolvedClosable = item.closable ?: notificationDefaults?.closable ?: true
    val transitionState = remember { MutableTransitionState(false) }
    var hovered by remember { mutableStateOf(false) }
    var remainingMillis by remember(visible, item.durationMillis) { mutableLongStateOf(item.durationMillis ?: 0L) }
    var lastCountdownStartedAt by remember { mutableLongStateOf(0L) }
    val fromBottom = remember(placement) {
        placement == NativeNotificationPlacement.BottomLeft ||
            placement == NativeNotificationPlacement.BottomRight
    }
    val pauseTimer = item.keepAliveOnHover && hovered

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

    LaunchedEffect(visible, item.durationMillis) {
        val duration = item.durationMillis
        if (!visible || duration == null || duration <= 0L) {
            remainingMillis = 0L
            lastCountdownStartedAt = 0L
            return@LaunchedEffect
        }
        remainingMillis = duration
        lastCountdownStartedAt = System.currentTimeMillis()
    }

    LaunchedEffect(visible, item.durationMillis, pauseTimer) {
        val duration = item.durationMillis
        if (!visible || duration == null || duration <= 0L || !pauseTimer) return@LaunchedEffect
        val elapsed = (System.currentTimeMillis() - lastCountdownStartedAt).coerceAtLeast(0L)
        remainingMillis = (remainingMillis - elapsed).coerceAtLeast(0L)
    }

    LaunchedEffect(visible, item.durationMillis, pauseTimer, remainingMillis) {
        val duration = item.durationMillis
        if (!visible || duration == null || duration <= 0L || pauseTimer || remainingMillis <= 0L) {
            if (visible && duration != null && duration > 0L && !pauseTimer && remainingMillis <= 0L) {
                onClose?.invoke()
            }
            return@LaunchedEffect
        }
        lastCountdownStartedAt = System.currentTimeMillis()
        delay(remainingMillis)
        if (visible && !(item.keepAliveOnHover && hovered)) onClose?.invoke()
    }

    AnimatedVisibility(
        visibleState = transitionState,
        enter = fadeIn(tween(motion.durationFast, easing = NotificationEasing)) +
            slideInVertically(
                tween(motion.durationMid, easing = NotificationEasing),
                initialOffsetY = { if (fromBottom) 24 else -24 },
            ) +
            scaleIn(tween(motion.durationMid, easing = NotificationEasing), initialScale = 0.96f),
        exit = fadeOut(tween(motion.durationFast, easing = NotificationEasing)) +
            slideOutVertically(
                tween(motion.durationFast, easing = NotificationEasing),
                targetOffsetY = { if (fromBottom) 18 else -18 },
            ) +
            scaleOut(tween(motion.durationFast, easing = NotificationEasing), targetScale = 0.98f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .background(typeTokens.background, RoundedCornerShape(metrics.radiusLarge))
                .border(1.dp, typeTokens.border, RoundedCornerShape(metrics.radiusLarge))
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

            if (resolvedClosable) {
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
    if (type == NativeNotificationType.Loading) {
        NativeLoadingSpinner(
            size = 12.dp,
            color = color,
            strokeWidth = 1.9f,
        )
        return
    }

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

            NativeNotificationType.Loading -> Unit
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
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
    val motion = NativeThemeDefaults.motion
    val exitCleanupMillis = motion.durationMid.toLong()
    val viewportScrollState = rememberScrollState()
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

    var viewportHovered by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(viewportAlignment)
                .padding(horizontal = edgePadding, vertical = 14.dp)
                .width(width)
                .then(
                    if (scrollable) {
                        Modifier.heightIn(max = maxHeight)
                    } else {
                        Modifier
                    }
                )
                .onPointerEvent(PointerEventType.Enter) { viewportHovered = true }
                .onPointerEvent(PointerEventType.Exit) { viewportHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (scrollable) {
                            Modifier
                                .verticalScroll(viewportScrollState)
                                .padding(end = 8.dp)
                        } else {
                            Modifier
                        },
                    )
                    .animateContentSize(animationSpec = tween(motion.durationMid, easing = NotificationEasing)),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                nodes.forEach { node ->
                    key(node.item.id) {
                        val isVisible = node.phase == NativeNotificationPhase.Visible

                        LaunchedEffect(node.phase, node.item.id) {
                            if (node.phase == NativeNotificationPhase.Exiting) {
                                delay(exitCleanupMillis)
                                nodes = nodes.filterNot { it.item.id == node.item.id }
                            }
                        }

                        AnimatedVisibility(
                            visible = isVisible,
                            enter = expandVertically(
                                animationSpec = tween(motion.durationMid, easing = NotificationEasing),
                                expandFrom = if (fromBottom) Alignment.Bottom else Alignment.Top,
                            ) + fadeIn(tween(motion.durationFast, easing = NotificationEasing)),
                            exit = shrinkVertically(
                                animationSpec = tween(motion.durationMid, easing = NotificationEasing),
                                shrinkTowards = if (fromBottom) Alignment.Bottom else Alignment.Top,
                            ) + fadeOut(tween(motion.durationFast, easing = NotificationEasing)),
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
            if (scrollable) {
                NativeScrollStateVerticalScrollbar(
                    state = viewportScrollState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp),
                    visible = viewportHovered,
                )
            }
        }
    }
}

