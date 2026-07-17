package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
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
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeNotificationTokens
import xyz.labmem.compose.nativeui.theme.NativeNotificationTypeTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * @author ltty
 */
enum class NativeNotificationType {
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
enum class NativeNotificationPlacement {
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
data class NativeNotificationItem(
    val id: Long = 0L,
    val title: String? = null,
    val description: String? = null,
    val content: String? = null,
    val type: NativeNotificationType = NativeNotificationType.Default,
    val closable: Boolean? = null,
    val durationMillis: Long? = null,
    val keepAliveOnHover: Boolean? = null,
    val showIcon: Boolean = true,
    val icon: (@Composable () -> Unit)? = null,
    val avatar: (@Composable () -> Unit)? = null,
    val meta: (@Composable () -> Unit)? = null,
    val action: (@Composable RowScope.() -> Unit)? = null,
    val renderDescription: (@Composable ColumnScope.() -> Unit)? = null,
    val renderContent: (@Composable ColumnScope.() -> Unit)? = null,
    val onBeforeClose: (() -> Boolean)? = null,
    val onClose: (() -> Unit)? = null,
    val onLeave: (() -> Unit)? = null,
    val onAfterEnter: (() -> Unit)? = null,
    val onAfterLeave: (() -> Unit)? = null,
    val style: NativeNotificationStyle = NativeNotificationStyle(),
    val interactions: NativeNotificationInteractions = NativeNotificationInteractions(),
)

/**
 * @author ltty
 */
@Stable
class NativeNotificationReactive internal constructor(
    private val host: NativeNotificationHostState,
    val id: Long,
) {
    private fun current(): NativeNotificationItem? = host.items.firstOrNull { it.id == id }

    var title: String?
        get() = current()?.title
        set(value) {
            host.update(id) { it.copy(title = value) }
        }

    var description: String?
        get() = current()?.description
        set(value) {
            host.update(id) { it.copy(description = value) }
        }

    var content: String?
        get() = current()?.content
        set(value) {
            host.update(id) { it.copy(content = value) }
        }

    var durationMillis: Long?
        get() = current()?.durationMillis
        set(value) {
            host.update(id) { it.copy(durationMillis = value) }
        }

    var closable: Boolean?
        get() = current()?.closable
        set(value) {
            host.update(id) { it.copy(closable = value) }
        }

    var keepAliveOnHover: Boolean?
        get() = current()?.keepAliveOnHover
        set(value) {
            host.update(id) { it.copy(keepAliveOnHover = value) }
        }

    var type: NativeNotificationType
        get() = current()?.type ?: NativeNotificationType.Default
        set(value) {
            host.update(id) { it.copy(type = value) }
        }

    var showIcon: Boolean
        get() = current()?.showIcon ?: true
        set(value) {
            host.update(id) { it.copy(showIcon = value) }
        }

    var icon: (@Composable () -> Unit)?
        get() = current()?.icon
        set(value) {
            host.update(id) { it.copy(icon = value) }
        }

    var avatar: (@Composable () -> Unit)?
        get() = current()?.avatar
        set(value) {
            host.update(id) { it.copy(avatar = value) }
        }

    var meta: (@Composable () -> Unit)?
        get() = current()?.meta
        set(value) {
            host.update(id) { it.copy(meta = value) }
        }

    var action: (@Composable RowScope.() -> Unit)?
        get() = current()?.action
        set(value) {
            host.update(id) { it.copy(action = value) }
        }

    var renderDescription: (@Composable ColumnScope.() -> Unit)?
        get() = current()?.renderDescription
        set(value) {
            host.update(id) { it.copy(renderDescription = value) }
        }

    var renderContent: (@Composable ColumnScope.() -> Unit)?
        get() = current()?.renderContent
        set(value) {
            host.update(id) { it.copy(renderContent = value) }
        }

    var onBeforeClose: (() -> Boolean)?
        get() = current()?.onBeforeClose
        set(value) {
            host.update(id) { it.copy(onBeforeClose = value) }
        }

    var onClose: (() -> Unit)?
        get() = current()?.onClose
        set(value) {
            host.update(id) { it.copy(onClose = value) }
        }

    var onLeave: (() -> Unit)?
        get() = current()?.onLeave
        set(value) {
            host.update(id) { it.copy(onLeave = value) }
        }

    var onAfterEnter: (() -> Unit)?
        get() = current()?.onAfterEnter
        set(value) {
            host.update(id) { it.copy(onAfterEnter = value) }
        }

    var onAfterLeave: (() -> Unit)?
        get() = current()?.onAfterLeave
        set(value) {
            host.update(id) { it.copy(onAfterLeave = value) }
        }

    fun destroy() {
        host.destroy(id)
    }

    fun hide() {
        destroy()
    }

    fun deactivate() {
        destroy()
    }
}

/**
 * @author ltty
 */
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

    fun createReactive(item: NativeNotificationItem): NativeNotificationReactive {
        return NativeNotificationReactive(this, create(item))
    }

    fun open(item: NativeNotificationItem): NativeNotificationReactive {
        return createReactive(item)
    }

    fun info(item: NativeNotificationItem): NativeNotificationReactive {
        return createReactive(item.copy(type = NativeNotificationType.Info))
    }

    fun success(item: NativeNotificationItem): NativeNotificationReactive {
        return createReactive(item.copy(type = NativeNotificationType.Success))
    }

    fun warning(item: NativeNotificationItem): NativeNotificationReactive {
        return createReactive(item.copy(type = NativeNotificationType.Warning))
    }

    fun error(item: NativeNotificationItem): NativeNotificationReactive {
        return createReactive(item.copy(type = NativeNotificationType.Error))
    }

    fun loading(item: NativeNotificationItem): NativeNotificationReactive {
        return createReactive(item.copy(type = NativeNotificationType.Loading, closable = item.closable ?: true))
    }

    fun open(
        title: String? = null,
        description: String? = null,
        content: String? = null,
        type: NativeNotificationType = NativeNotificationType.Default,
        closable: Boolean? = null,
        durationMillis: Long? = null,
        keepAliveOnHover: Boolean? = null,
        showIcon: Boolean = true,
        onClose: (() -> Unit)? = null,
    ): Long {
        return create(
            NativeNotificationItem(
                title = title,
                description = description,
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

    fun info(title: String? = null, content: String? = null, durationMillis: Long? = null): Long {
        return open(title = title, content = content, type = NativeNotificationType.Info, durationMillis = durationMillis)
    }

    fun success(title: String? = null, content: String? = null, durationMillis: Long? = null): Long {
        return open(
            title = title,
            content = content,
            type = NativeNotificationType.Success,
            durationMillis = durationMillis,
        )
    }

    fun warning(title: String? = null, content: String? = null, durationMillis: Long? = null): Long {
        return open(
            title = title,
            content = content,
            type = NativeNotificationType.Warning,
            durationMillis = durationMillis,
        )
    }

    fun error(title: String? = null, content: String? = null, durationMillis: Long? = null): Long {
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
private val NotificationEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NotificationEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private const val NativeNotificationTransitionMillis = 300
private val NativeNotificationTopOrigin = TransformOrigin(0.5f, 0f)
private val NativeNotificationBottomOrigin = TransformOrigin(0.5f, 1f)
private val NativeNotificationWidth = 365.dp
private val NativeNotificationHorizontalInset = 9.dp
private val NativeNotificationTopInset = 3.dp
private val NativeNotificationBottomInset = 8.dp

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
    animateVisibility: Boolean = true,
    style: NativeNotificationStyle = item.style,
    interactions: NativeNotificationInteractions = item.interactions,
    onClose: (() -> Unit)? = null,
    onAfterEnter: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val notificationTokens = NativeThemeDefaults.semantic.notification
    val notificationDefaults = NativeThemeDefaults.componentDefaults.notification
    val typeTokens = notificationTokensOf(item.type, notificationTokens)
    val resolvedClosable = item.closable ?: notificationDefaults?.closable ?: true
    val resolvedKeepAlive = item.keepAliveOnHover ?: notificationDefaults?.keepAliveOnHover ?: false
    val transitionState = remember { MutableTransitionState(false) }
    var hovered by remember { mutableStateOf(false) }
    var remainingMillis by remember(visible, item.durationMillis) { mutableLongStateOf(item.durationMillis ?: 0L) }
    var lastCountdownStartedAt by remember { mutableStateOf<TimeMark?>(null) }
    var enterStarted by remember { mutableStateOf(false) }
    var leaveStarted by remember { mutableStateOf(false) }
    val pauseTimer = resolvedKeepAlive && hovered
    val notificationId = item.id.takeIf { it > 0L }
    val rootScope = remember(notificationId) {
        NativeNotificationPartScope(NativeNotificationPart.Root, notificationId)
    }
    val dispatcher = remember(rootScope) { NativePartInteractionDispatcher(rootScope) }
    val partHovered = remember(notificationId) { mutableStateMapOf<NativeNotificationPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.enabled = visible
        dispatcher.resolveInteractions = interactions::resolve
    }

    fun requestDismiss() {
        onClose?.invoke()
    }

    fun requestClose() {
        if (item.onBeforeClose?.invoke() == false) return
        item.onClose?.invoke()
        requestDismiss()
    }

    LaunchedEffect(visible) {
        if (visible) {
            leaveStarted = false
            enterStarted = true
        } else if (transitionState.currentState || transitionState.targetState) {
            leaveStarted = true
            item.onLeave?.invoke()
        }
        transitionState.targetState = visible
    }

    LaunchedEffect(
        transitionState.currentState,
        transitionState.targetState,
        transitionState.isIdle,
    ) {
        if (enterStarted && transitionState.currentState && transitionState.targetState && transitionState.isIdle) {
            enterStarted = false
            item.onAfterEnter?.invoke()
            onAfterEnter?.invoke()
        }
        if (!transitionState.currentState && !transitionState.targetState && transitionState.isIdle) {
            if (leaveStarted) {
                item.onAfterLeave?.invoke()
            }
            leaveStarted = false
            onAfterLeave?.invoke()
        }
    }

    LaunchedEffect(visible, item.durationMillis) {
        val duration = item.durationMillis
        if (!visible || duration == null || duration <= 0L) {
            remainingMillis = 0L
            lastCountdownStartedAt = null
            return@LaunchedEffect
        }
        remainingMillis = duration
        lastCountdownStartedAt = TimeSource.Monotonic.markNow()
    }

    LaunchedEffect(visible, item.durationMillis, pauseTimer) {
        val duration = item.durationMillis
        if (!visible || duration == null || duration <= 0L || !pauseTimer) return@LaunchedEffect
        val elapsed = lastCountdownStartedAt?.elapsedNow()?.inWholeMilliseconds?.coerceAtLeast(0L) ?: 0L
        remainingMillis = (remainingMillis - elapsed).coerceAtLeast(0L)
        lastCountdownStartedAt = null
    }

    LaunchedEffect(visible, item.durationMillis, pauseTimer, remainingMillis) {
        val duration = item.durationMillis
        if (!visible || duration == null || duration <= 0L || pauseTimer || remainingMillis <= 0L) {
            if (visible && duration != null && duration > 0L && !pauseTimer && remainingMillis <= 0L) {
                requestDismiss()
            }
            return@LaunchedEffect
        }
        lastCountdownStartedAt = TimeSource.Monotonic.markNow()
        delay(remainingMillis)
        if (visible && !(resolvedKeepAlive && hovered)) requestDismiss()
    }

    val notificationContent: @Composable () -> Unit = {
        NativeNotificationSurface(
            item = item,
            typeTokens = typeTokens,
            closeIconColor = notificationTokens.closeIcon,
            closeIconHoverColor = notificationTokens.closeIconHover,
            resolvedClosable = resolvedClosable,
            onClose = ::requestClose,
            modifier = Modifier
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false },
            style = style,
            dispatcher = dispatcher,
            partHovered = partHovered,
            notificationId = notificationId,
            placement = placement,
            visible = visible,
        )
    }

    val inspectedNotificationContent: @Composable () -> Unit = {
        val rootState = nativeNotificationPartState(
            scope = rootScope,
            type = item.type,
            placement = placement,
            closable = resolvedClosable,
            visible = visible,
            hovered = partHovered[NativeNotificationPart.Root] == true,
            pressed = dispatcher.pressedPart == rootScope,
        )
        NativeComponentInspection(
            component = "NativeNotification",
            modifier = modifier,
            stableKey = notificationId,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "type" to nativeInspectionChoice(item.type),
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
                        hovered = partHovered[NativeNotificationPart.Root] == true,
                        onHoverChange = { partHovered[NativeNotificationPart.Root] = it },
                    )
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release) {
                        dispatcher.performPointerClickUnless(
                            setOf(NativeNotificationPartScope(NativeNotificationPart.Close, notificationId)),
                        )
                    },
            ) { notificationContent() }
        }
    }

    if (!animateVisibility) {
        if (visible) inspectedNotificationContent()
        return
    }

    AnimatedVisibility(
        visibleState = transitionState,
        enter = nativeNotificationEnterTransition(placement),
        exit = nativeNotificationExitTransition(placement),
        modifier = Modifier,
    ) {
        inspectedNotificationContent()
    }
}

@Composable
private fun NativeNotificationSurface(
    item: NativeNotificationItem,
    typeTokens: NativeNotificationTypeTokens,
    closeIconColor: Color,
    closeIconHoverColor: Color,
    resolvedClosable: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    style: NativeNotificationStyle,
    dispatcher: NativePartInteractionDispatcher<NativeNotificationPartScope>,
    partHovered: MutableMap<NativeNotificationPart, Boolean>,
    notificationId: Long?,
    placement: NativeNotificationPlacement,
    visible: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusSmall)
    val surfaceColor = typeTokens.background
    val hasAvatar = item.avatar != null ||
        item.icon != null ||
        (item.showIcon && item.type != NativeNotificationType.Default)

    Box(
        modifier = modifier
            .widthIn(max = NativeNotificationWidth + NativeNotificationHorizontalInset * 2)
            .nativeNotificationShadow(radius = metrics.radiusSmall, isDark = palette.isDark)
            .padding(
                start = NativeNotificationHorizontalInset,
                top = NativeNotificationTopInset,
                end = NativeNotificationHorizontalInset,
                bottom = NativeNotificationBottomInset,
            ),
    ) {
        Box(
            modifier = Modifier
                .width(NativeNotificationWidth)
                .background(surfaceColor, shape),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                if (hasAvatar) {
                    Box(
                        modifier = nativeNotificationPartModifier(
                            part = NativeNotificationPart.Avatar,
                            style = style,
                            dispatcher = dispatcher,
                            partHovered = partHovered,
                            notificationId = notificationId,
                            type = item.type,
                            placement = placement,
                            closable = resolvedClosable,
                            visible = visible,
                        ).size(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item.avatar != null) {
                            item.avatar.invoke()
                        } else {
                            NativeIconSwitchTransition(
                                targetState = NativeNotificationIconState(
                                    type = item.type,
                                    hasCustomIcon = item.icon != null,
                                    color = typeTokens.icon,
                                ),
                                durationMillis = NativeNotificationTransitionMillis,
                                initialScale = 0.75f,
                                targetScale = 0.75f,
                                label = "nativeNotificationIconSwitch",
                            ) { iconState ->
                                if (iconState.hasCustomIcon && item.icon != null) {
                                    CompositionLocalProvider(LocalContentColor provides iconState.color) {
                                        item.icon.invoke()
                                    }
                                } else {
                                    NativeNotificationGlyph(iconState.type, color = iconState.color)
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.size(12.dp))
                } else {
                    Box(modifier = Modifier.size(8.dp))
                }

                NativeNotificationMain(
                    item = item,
                    closable = resolvedClosable,
                    modifier = Modifier.weight(1f),
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    notificationId = notificationId,
                    placement = placement,
                    visible = visible,
                )
            }

            if (resolvedClosable) {
                NativeNotificationCloseButton(
                    baseColor = closeIconColor,
                    hoverColor = closeIconHoverColor,
                    onClick = {
                        dispatcher.performClick(
                            NativeNotificationPartScope(NativeNotificationPart.Close, notificationId),
                            onClose,
                        )
                    },
                    modifier = nativeNotificationPartModifier(
                        part = NativeNotificationPart.Close,
                        style = style,
                        dispatcher = dispatcher,
                        partHovered = partHovered,
                        notificationId = notificationId,
                        type = item.type,
                        placement = placement,
                        closable = resolvedClosable,
                        visible = visible,
                    )
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 12.dp),
                )
            }
        }
    }
}

private data class NativeNotificationIconState(
    val type: NativeNotificationType,
    val hasCustomIcon: Boolean,
    val color: Color,
)

@Composable
private fun NativeNotificationMain(
    item: NativeNotificationItem,
    closable: Boolean,
    modifier: Modifier = Modifier,
    style: NativeNotificationStyle,
    dispatcher: NativePartInteractionDispatcher<NativeNotificationPartScope>,
    partHovered: MutableMap<NativeNotificationPart, Boolean>,
    notificationId: Long?,
    placement: NativeNotificationPlacement,
    visible: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = modifier,
    ) {
        if (!item.title.isNullOrBlank()) {
            Text(
                text = item.title,
                color = palette.text,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = nativeNotificationPartModifier(
                    part = NativeNotificationPart.Header,
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    notificationId = notificationId,
                    type = item.type,
                    placement = placement,
                    closable = closable,
                    visible = visible,
                ).then(if (closable) Modifier.padding(end = 20.dp) else Modifier),
            )
        }

        if (item.renderDescription != null) {
            Column(
                modifier = nativeNotificationPartModifier(
                    part = NativeNotificationPart.Description,
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    notificationId = notificationId,
                    type = item.type,
                    placement = placement,
                    closable = closable,
                    visible = visible,
                ).padding(top = if (item.title.isNullOrBlank()) 0.dp else 8.dp),
            ) {
                item.renderDescription.invoke(this)
            }
        } else if (!item.description.isNullOrBlank()) {
            Text(
                text = item.description,
                color = palette.textMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = nativeNotificationPartModifier(
                    part = NativeNotificationPart.Description,
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    notificationId = notificationId,
                    type = item.type,
                    placement = placement,
                    closable = closable,
                    visible = visible,
                ).padding(top = if (item.title.isNullOrBlank()) 0.dp else 8.dp),
            )
        }

        if (item.renderContent != null) {
            Column(
                modifier = nativeNotificationPartModifier(
                    part = NativeNotificationPart.Content,
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    notificationId = notificationId,
                    type = item.type,
                    placement = placement,
                    closable = closable,
                    visible = visible,
                ).padding(top = if (item.title.isNullOrBlank() && item.description.isNullOrBlank()) 0.dp else 12.dp),
                content = item.renderContent,
            )
        } else if (!item.content.isNullOrBlank()) {
            Text(
                text = item.content,
                color = palette.text,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = nativeNotificationPartModifier(
                    part = NativeNotificationPart.Content,
                    style = style,
                    dispatcher = dispatcher,
                    partHovered = partHovered,
                    notificationId = notificationId,
                    type = item.type,
                    placement = placement,
                    closable = closable,
                    visible = visible,
                ).padding(top = if (item.title.isNullOrBlank() && item.description.isNullOrBlank()) 0.dp else 12.dp),
            )
        }

        if (item.meta != null || item.action != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (item.meta != null) {
                    Box(
                        modifier = nativeNotificationPartModifier(
                            part = NativeNotificationPart.Meta,
                            style = style,
                            dispatcher = dispatcher,
                            partHovered = partHovered,
                            notificationId = notificationId,
                            type = item.type,
                            placement = placement,
                            closable = closable,
                            visible = visible,
                        ),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        item.meta.invoke()
                    }
                } else {
                    Box(modifier = Modifier.weight(1f))
                }
                if (item.action != null) {
                    Row(
                        modifier = nativeNotificationPartModifier(
                            part = NativeNotificationPart.Action,
                            style = style,
                            dispatcher = dispatcher,
                            partHovered = partHovered,
                            notificationId = notificationId,
                            type = item.type,
                            placement = placement,
                            closable = closable,
                            visible = visible,
                        ),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        content = item.action,
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeNotificationCloseButton(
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
    val closeIconColor by animateColorAsState(
        targetValue = if (closeHovered || closePressed) hoverColor else baseColor,
        animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEasing),
        label = "nativeNotificationCloseIcon",
    )
    val closeBackground by animateColorAsState(
        targetValue = when {
            closePressed -> if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f)
            closeHovered -> if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f)
            else -> Color.Transparent
        },
        animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEasing),
        label = "nativeNotificationCloseBackground",
    )

    Box(
        modifier = modifier
            .size(20.dp)
            .background(closeBackground, RoundedCornerShape(metrics.radiusSmall))
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .clickable(
                interactionSource = closeInteraction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val inset = 4.2f
            drawLine(
                color = closeIconColor,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = closeIconColor,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = 1.7f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun nativeNotificationPartModifier(
    part: NativeNotificationPart,
    style: NativeNotificationStyle,
    dispatcher: NativePartInteractionDispatcher<NativeNotificationPartScope>,
    partHovered: MutableMap<NativeNotificationPart, Boolean>,
    notificationId: Long?,
    type: NativeNotificationType,
    placement: NativeNotificationPlacement,
    closable: Boolean,
    visible: Boolean,
): Modifier {
    val scope = NativeNotificationPartScope(part, notificationId)
    val state = nativeNotificationPartState(
        scope = scope,
        type = type,
        placement = placement,
        closable = closable,
        visible = visible,
        hovered = partHovered[part] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeNotification",
        partName = nativeInspectionPartName(part),
        part = scope,
        dispatcher = dispatcher,
        state = state.state,
        hovered = partHovered[part] == true,
        onHoverChange = { partHovered[part] = it },
        stableKey = notificationId,
    )
}

private fun Modifier.nativeNotificationShadow(
    radius: Dp,
    isDark: Boolean,
): Modifier = drawBehind {
    val horizontalInset = NativeNotificationHorizontalInset.toPx()
    val topInset = NativeNotificationTopInset.toPx()
    val bottomInset = NativeNotificationBottomInset.toPx()
    val cardWidth = size.width - horizontalInset * 2
    val cardHeight = size.height - topInset - bottomInset
    if (cardWidth <= 0f || cardHeight <= 0f) return@drawBehind

    val scale = if (isDark) 1.45f else 1f
    val radiusPx = radius.toPx()
    val layers = listOf(
        NotificationShadowLayer(expand = 8.dp, offsetY = 2.dp, alpha = 0.010f),
        NotificationShadowLayer(expand = 6.dp, offsetY = 4.dp, alpha = 0.012f),
        NotificationShadowLayer(expand = 4.dp, offsetY = 6.dp, alpha = 0.014f),
        NotificationShadowLayer(expand = 2.dp, offsetY = 2.dp, alpha = 0.016f),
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

private data class NotificationShadowLayer(
    val expand: Dp,
    val offsetY: Dp,
    val alpha: Float,
)

private fun nativeNotificationEnterTransition(
    placement: NativeNotificationPlacement,
) = expandVertically(
    animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEasing),
    expandFrom = if (placement.isBottomPlacement()) Alignment.Bottom else Alignment.Top,
    clip = false,
) + fadeIn(tween(NativeNotificationTransitionMillis, easing = NotificationEasing)) +
    when (placement) {
        NativeNotificationPlacement.TopLeft,
        NativeNotificationPlacement.BottomLeft -> slideInHorizontally(
            animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEaseOut),
            initialOffsetX = { -it },
        )
        NativeNotificationPlacement.TopRight,
        NativeNotificationPlacement.BottomRight -> slideInHorizontally(
            animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEaseOut),
            initialOffsetX = { it },
        )
        NativeNotificationPlacement.Top,
        NativeNotificationPlacement.Bottom -> scaleIn(
            animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEaseOut),
            initialScale = 0.85f,
            transformOrigin = if (placement == NativeNotificationPlacement.Bottom) {
                NativeNotificationBottomOrigin
            } else {
                NativeNotificationTopOrigin
            }
        )
    }

private fun nativeNotificationExitTransition(
    placement: NativeNotificationPlacement,
) = shrinkVertically(
    animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEasing),
    shrinkTowards = if (placement.isBottomPlacement()) Alignment.Bottom else Alignment.Top,
    clip = false,
) + fadeOut(tween(NativeNotificationTransitionMillis, easing = NotificationEasing)) +
    when (placement) {
        NativeNotificationPlacement.TopLeft,
        NativeNotificationPlacement.BottomLeft -> slideOutHorizontally(
            animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEaseIn),
            targetOffsetX = { -it },
        )
        NativeNotificationPlacement.TopRight,
        NativeNotificationPlacement.BottomRight -> slideOutHorizontally(
            animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEaseIn),
            targetOffsetX = { it },
        )
        NativeNotificationPlacement.Top,
        NativeNotificationPlacement.Bottom -> scaleOut(
            animationSpec = tween(NativeNotificationTransitionMillis, easing = NotificationEaseIn),
            targetScale = 0.85f,
            transformOrigin = if (placement == NativeNotificationPlacement.Bottom) {
                NativeNotificationBottomOrigin
            } else {
                NativeNotificationTopOrigin
            },
        )
    }

@Composable
private fun NativeNotificationGlyph(type: NativeNotificationType, color: Color) {
    if (type == NativeNotificationType.Loading) {
        NativeLoadingSpinner(
            size = 28.dp,
            color = color,
            strokeWidth = 3f,
        )
        return
    }

    val resourcePath = notificationIconResourcePath(type) ?: return
    val painter = rememberNativeResourcePainter(resourcePath) ?: return
    Image(
        painter = painter,
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = Modifier.size(28.dp),
    )
}

private fun notificationIconResourcePath(type: NativeNotificationType): String? {
    return when (type) {
        NativeNotificationType.Info -> "drawable/message_info.svg"
        NativeNotificationType.Success -> "drawable/message_success.svg"
        NativeNotificationType.Warning -> "drawable/message_warning.svg"
        NativeNotificationType.Error -> "drawable/message_error.svg"
        NativeNotificationType.Default,
        NativeNotificationType.Loading -> null
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeNotificationViewport(
    items: List<NativeNotificationItem>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = NativeNotificationWidth,
    max: Int = 0,
    scrollable: Boolean = true,
    placement: NativeNotificationPlacement = NativeNotificationPlacement.TopRight,
    edgePadding: Dp = 12.dp,
    maxHeight: Dp = Dp.Unspecified,
) {
    var nodes by remember { mutableStateOf(listOf<NativeNotificationNode>()) }
    val exitCleanupMillis = NativeNotificationTransitionMillis.toLong()
    val viewportScrollState = rememberScrollState()
    val viewportAlignment = when (placement) {
        NativeNotificationPlacement.Top -> Alignment.TopCenter
        NativeNotificationPlacement.TopLeft -> Alignment.TopStart
        NativeNotificationPlacement.TopRight -> Alignment.TopEnd
        NativeNotificationPlacement.Bottom -> Alignment.BottomCenter
        NativeNotificationPlacement.BottomLeft -> Alignment.BottomStart
        NativeNotificationPlacement.BottomRight -> Alignment.BottomEnd
    }
    val incomingItems = remember(items, max) {
        if (max <= 0 || items.size <= max) items
        else items.takeLast(max)
    }

    LaunchedEffect(items, max) {
        if (max > 0 && items.size > max) {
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
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableMaxHeight = if (this.maxHeight == Dp.Infinity) {
            560.dp
        } else {
            this.maxHeight
        }
        val resolvedMaxHeight = if (maxHeight == Dp.Unspecified) {
            availableMaxHeight
        } else {
            minOf(maxHeight, availableMaxHeight)
        }
        Box(
            modifier = Modifier
                .align(viewportAlignment)
                .padding(placement.notificationViewportPadding(edgePadding))
                .width(width + NativeNotificationHorizontalInset * 2)
                .then(
                    if (scrollable && !placement.isCenterPlacement()) {
                        Modifier.heightIn(max = resolvedMaxHeight)
                    } else {
                        Modifier
                    }
                )
                .nativeOnPointerEvent(PointerEventType.Enter) { viewportHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { viewportHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (scrollable && !placement.isCenterPlacement()) {
                            Modifier
                                .verticalScroll(viewportScrollState)
                                .padding(end = 8.dp)
                        } else {
                            Modifier
                        },
                    ),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                nodes.forEach { node ->
                    key(node.item.id) {
                        val isVisible = node.phase == NativeNotificationPhase.Visible
                        val itemTransitionState = remember { MutableTransitionState(false) }
                        var afterEnterDispatched by remember(node.item.id) { mutableStateOf(false) }

                        LaunchedEffect(isVisible) {
                            itemTransitionState.targetState = isVisible
                        }

                        LaunchedEffect(
                            itemTransitionState.currentState,
                            itemTransitionState.targetState,
                            itemTransitionState.isIdle,
                        ) {
                            if (
                                !afterEnterDispatched &&
                                itemTransitionState.currentState &&
                                itemTransitionState.targetState &&
                                itemTransitionState.isIdle
                            ) {
                                afterEnterDispatched = true
                                node.item.onAfterEnter?.invoke()
                            }
                        }

                        LaunchedEffect(node.phase, node.item.id) {
                            if (node.phase == NativeNotificationPhase.Exiting) {
                                node.item.onLeave?.invoke()
                                delay(exitCleanupMillis)
                                node.item.onAfterLeave?.invoke()
                                nodes = nodes.filterNot { it.item.id == node.item.id }
                            }
                        }

                        AnimatedVisibility(
                            visibleState = itemTransitionState,
                            enter = nativeNotificationEnterTransition(placement),
                            exit = nativeNotificationExitTransition(placement),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            NativeNotification(
                                item = node.item,
                                modifier = Modifier.fillMaxWidth(),
                                visible = true,
                                placement = placement,
                                animateVisibility = false,
                                onClose = {
                                    if (node.phase == NativeNotificationPhase.Visible) {
                                        onDismiss(node.item.id)
                                    }
                                },
                            )
                        }
                    }
                }
            }
            if (scrollable && !placement.isCenterPlacement()) {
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

private fun NativeNotificationPlacement.isBottomPlacement(): Boolean {
    return this == NativeNotificationPlacement.Bottom ||
        this == NativeNotificationPlacement.BottomLeft ||
        this == NativeNotificationPlacement.BottomRight
}

private fun NativeNotificationPlacement.isCenterPlacement(): Boolean {
    return this == NativeNotificationPlacement.Top || this == NativeNotificationPlacement.Bottom
}

private fun NativeNotificationPlacement.notificationViewportPadding(edgePadding: Dp): PaddingValues {
    return PaddingValues(
        start = if (this == NativeNotificationPlacement.TopLeft || this == NativeNotificationPlacement.BottomLeft) edgePadding else 0.dp,
        end = if (this == NativeNotificationPlacement.TopRight || this == NativeNotificationPlacement.BottomRight) edgePadding else 0.dp,
        top = if (isBottomPlacement()) 0.dp else 12.dp,
        bottom = if (isBottomPlacement()) 12.dp else 0.dp,
    )
}
