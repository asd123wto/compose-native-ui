package xyz.labmem.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberDialogState
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val DialogEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeDialogMode {
    /** Render inside the current Compose window with a full-window popup mask. */
    InWindow,

    /** Render with Compose Desktop's native DialogWindow while keeping the Native UI dialog card style. */
    ComposeNative,

    /** Legacy alias of [ComposeNative]. */
    ScreenCentered,
}

enum class NativeDialogType {
    Default,
    Info,
    Success,
    Warning,
    Error,
}

enum class NativeDialogIconPlacement {
    Left,
    Top,
}

private object WindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

/**
 * Modal dialog environment for the Compose demo app.
 *
 * Naive UI separates `NDialog` (the card) from `NDialogProvider` / `useDialog`
 * (the modal environment). Existing Compose call sites use one function for the
 * modal path, so this wrapper keeps that compatibility and delegates the visual
 * card to [NativeDialogCard].
 */
@Composable
fun NativeDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    mode: NativeDialogMode = NativeDialogMode.InWindow,
    type: NativeDialogType = NativeDialogType.Default,
    title: String? = null,
    content: String? = null,
    positiveText: String? = null,
    negativeText: String? = null,
    confirmText: String? = null,
    cancelText: String? = null,
    closable: Boolean? = null,
    closeOnEsc: Boolean? = null,
    closeOnClickOutside: Boolean? = null,
    maskClosable: Boolean? = null,
    loading: Boolean = false,
    bordered: Boolean = false,
    showIcon: Boolean = true,
    iconPlacement: NativeDialogIconPlacement = NativeDialogIconPlacement.Left,
    onPositiveClick: (() -> Boolean)? = null,
    onNegativeClick: (() -> Boolean)? = null,
    onClose: (() -> Boolean)? = null,
    onMaskClick: (() -> Unit)? = null,
    onEsc: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    onDismissRequest: (() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    close: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    body: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val dialogDefaults = NativeThemeDefaults.componentDefaults.dialog
    val locale = NativeThemeDefaults.locale
    val resolvedPositiveText = positiveText ?: confirmText ?: if (onConfirm != null) locale.dialogConfirmText else null
    val resolvedNegativeText = negativeText ?: cancelText ?: if (onCancel != null) locale.dialogCancelText else null
    val resolvedClosable = closable ?: dialogDefaults?.closable ?: true
    val resolvedCloseOnEsc = closeOnEsc ?: dialogDefaults?.closeOnEsc ?: true
    val resolvedMaskClosable = maskClosable
        ?: closeOnClickOutside
        ?: dialogDefaults?.closeOnClickOutside
        ?: true
    val enterDuration = motion.durationMid
    val exitDuration = motion.durationFast

    var mounted by remember { mutableStateOf(show) }
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(show) {
        if (show) {
            mounted = true
            entered = false
            withFrameNanos { }
            entered = true
        } else if (mounted) {
            entered = false
            delay(exitDuration.toLong())
            mounted = false
        }
    }

    if (!mounted) return

    val panelAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(if (entered) enterDuration else exitDuration, easing = DialogEasing),
        label = "dialogPanelAlpha",
    )
    val panelScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.94f,
        animationSpec = tween(if (entered) enterDuration else exitDuration, easing = DialogEasing),
        label = "dialogPanelScale",
    )
    val panelOffsetY by animateDpAsState(
        targetValue = if (entered) 0.dp else (-14).dp,
        animationSpec = tween(if (entered) enterDuration else exitDuration, easing = DialogEasing),
        label = "dialogPanelOffsetY",
    )

    val requestClose = {
        val allowed = onClose?.invoke() ?: true
        if (allowed) {
            (onDismissRequest ?: onCancel)?.invoke()
        }
    }
    val requestPositive = {
        val allowed = onPositiveClick?.invoke() ?: true
        if (allowed) onConfirm?.invoke()
    }
    val requestNegative = {
        val allowed = onNegativeClick?.invoke() ?: true
        if (allowed) onCancel?.invoke()
    }
    val requestMask = {
        onMaskClick?.invoke()
        if (resolvedMaskClosable) {
            (onDismissRequest ?: onCancel)?.invoke()
        }
    }
    val requestEsc = {
        onEsc?.invoke()
        if (resolvedCloseOnEsc) {
            (onDismissRequest ?: onCancel)?.invoke()
        }
    }

    when (mode) {
        NativeDialogMode.InWindow -> NativeDialogInWindow(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            panelModifier = modifier,
            type = type,
            title = title,
            content = content,
            positiveText = resolvedPositiveText,
            negativeText = resolvedNegativeText,
            closable = resolvedClosable,
            closeOnEsc = resolvedCloseOnEsc,
            maskClosable = resolvedMaskClosable,
            loading = loading,
            bordered = bordered,
            showIcon = showIcon,
            iconPlacement = iconPlacement,
            onPositiveClick = requestPositive,
            onNegativeClick = requestNegative,
            onClose = requestClose,
            onMaskClick = requestMask,
            onEsc = requestEsc,
            header = header,
            icon = icon,
            close = close,
            action = action,
            body = body,
        )

        NativeDialogMode.ComposeNative,
        NativeDialogMode.ScreenCentered -> NativeDialogScreenCentered(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            panelModifier = modifier,
            type = type,
            title = title,
            content = content,
            positiveText = resolvedPositiveText,
            negativeText = resolvedNegativeText,
            closable = resolvedClosable,
            closeOnEsc = resolvedCloseOnEsc,
            loading = loading,
            bordered = bordered,
            showIcon = showIcon,
            iconPlacement = iconPlacement,
            onPositiveClick = requestPositive,
            onNegativeClick = requestNegative,
            onClose = requestClose,
            onEsc = requestEsc,
            header = header,
            icon = icon,
            close = close,
            action = action,
            body = body,
        )
    }
}

@Composable
private fun NativeDialogInWindow(
    panelAlpha: Float,
    panelScale: Float,
    panelOffsetY: Dp,
    panelModifier: Modifier,
    type: NativeDialogType,
    title: String?,
    content: String?,
    positiveText: String?,
    negativeText: String?,
    closable: Boolean,
    closeOnEsc: Boolean,
    maskClosable: Boolean,
    loading: Boolean,
    bordered: Boolean,
    showIcon: Boolean,
    iconPlacement: NativeDialogIconPlacement,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    onClose: () -> Unit,
    onMaskClick: () -> Unit,
    onEsc: () -> Unit,
    header: (@Composable () -> Unit)?,
    icon: (@Composable () -> Unit)?,
    close: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    body: (@Composable () -> Unit)?,
) {
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val containerWidth = with(density) { containerSize.width.toDp() }
    val containerHeight = with(density) { containerSize.height.toDp() }

    Popup(
        popupPositionProvider = WindowOriginPositionProvider,
        onDismissRequest = {
            if (closeOnEsc) onEsc()
        },
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = closeOnEsc,
            dismissOnClickOutside = false,
        ),
    ) {
        NativeDialogOverlay(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            containerModifier = Modifier.requiredSize(containerWidth, containerHeight),
            panelModifier = panelModifier,
            showMask = true,
            type = type,
            title = title,
            content = content,
            positiveText = positiveText,
            negativeText = negativeText,
            closable = closable,
            closeOnEsc = closeOnEsc,
            maskClosable = maskClosable,
            loading = loading,
            bordered = bordered,
            showIcon = showIcon,
            iconPlacement = iconPlacement,
            onPositiveClick = onPositiveClick,
            onNegativeClick = onNegativeClick,
            onClose = onClose,
            onMaskClick = onMaskClick,
            onEsc = onEsc,
            header = header,
            icon = icon,
            close = close,
            action = action,
            body = body,
        )
    }
}

@Composable
private fun NativeDialogScreenCentered(
    panelAlpha: Float,
    panelScale: Float,
    panelOffsetY: Dp,
    panelModifier: Modifier,
    type: NativeDialogType,
    title: String?,
    content: String?,
    positiveText: String?,
    negativeText: String?,
    closable: Boolean,
    closeOnEsc: Boolean,
    loading: Boolean,
    bordered: Boolean,
    showIcon: Boolean,
    iconPlacement: NativeDialogIconPlacement,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    onClose: () -> Unit,
    onEsc: () -> Unit,
    header: (@Composable () -> Unit)?,
    icon: (@Composable () -> Unit)?,
    close: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    body: (@Composable () -> Unit)?,
) {
    val dialogState = rememberDialogState(
        position = WindowPosition.Aligned(Alignment.Center),
        size = DpSize.Unspecified,
    )

    DialogWindow(
        onCloseRequest = {
            if (closeOnEsc) onEsc()
        },
        state = dialogState,
        title = "",
        undecorated = true,
        transparent = true,
        resizable = false,
        onPreviewKeyEvent = { event ->
            if (closeOnEsc && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                onEsc()
                true
            } else {
                false
            }
        },
    ) {
        Box(
            modifier = Modifier.padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            NativeDialogCard(
                modifier = Modifier
                    .width(446.dp)
                    .graphicsLayer {
                        alpha = panelAlpha
                        scaleX = panelScale
                        scaleY = panelScale
                    }
                    .offset(y = panelOffsetY)
                    .then(panelModifier),
                type = type,
                title = title,
                content = content,
                positiveText = positiveText,
                negativeText = negativeText,
                closable = closable,
                loading = loading,
                bordered = bordered,
                elevated = true,
                showIcon = showIcon,
                iconPlacement = iconPlacement,
                onPositiveClick = onPositiveClick,
                onNegativeClick = onNegativeClick,
                onClose = onClose,
                header = header,
                icon = icon,
                close = close,
                action = action,
                body = body,
            )
        }
    }
}

@Composable
private fun NativeDialogOverlay(
    panelAlpha: Float,
    panelScale: Float,
    panelOffsetY: Dp,
    containerModifier: Modifier,
    panelModifier: Modifier,
    showMask: Boolean,
    type: NativeDialogType,
    title: String?,
    content: String?,
    positiveText: String?,
    negativeText: String?,
    closable: Boolean,
    closeOnEsc: Boolean,
    maskClosable: Boolean,
    loading: Boolean,
    bordered: Boolean,
    showIcon: Boolean,
    iconPlacement: NativeDialogIconPlacement,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit,
    onClose: () -> Unit,
    onMaskClick: () -> Unit,
    onEsc: () -> Unit,
    header: (@Composable () -> Unit)?,
    icon: (@Composable () -> Unit)?,
    close: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    body: (@Composable () -> Unit)?,
) {
    val dialogTokens = NativeThemeDefaults.semantic.dialog
    val dismissInteraction = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = containerModifier
            .then(if (showMask) Modifier.background(dialogTokens.mask) else Modifier)
            .onPreviewKeyEvent { event ->
                if (closeOnEsc && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    onEsc()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = dismissInteraction,
                indication = null,
                enabled = maskClosable || showMask,
                onClick = onMaskClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val maxPanelWidth = (maxWidth - 32.dp).coerceAtMost(446.dp).coerceAtLeast(0.dp)
        NativeDialogCard(
            modifier = Modifier
                .width(maxPanelWidth)
                .graphicsLayer {
                    alpha = panelAlpha
                    scaleX = panelScale
                    scaleY = panelScale
                }
                .offset(y = panelOffsetY)
                .then(panelModifier),
            type = type,
            title = title,
            content = content,
            positiveText = positiveText,
            negativeText = negativeText,
            closable = closable,
            loading = loading,
            bordered = bordered,
            elevated = true,
            showIcon = showIcon,
            iconPlacement = iconPlacement,
            onPositiveClick = onPositiveClick,
            onNegativeClick = onNegativeClick,
            onClose = onClose,
            header = header,
            icon = icon,
            close = close,
            action = action,
            body = body,
        )
    }
}

/**
 * Inline Dialog card, equivalent to Naive UI's `NDialog` component surface.
 */
@Composable
fun NativeDialogCard(
    modifier: Modifier = Modifier,
    type: NativeDialogType = NativeDialogType.Default,
    title: String? = null,
    content: String? = null,
    positiveText: String? = null,
    negativeText: String? = null,
    confirmText: String? = null,
    cancelText: String? = null,
    closable: Boolean = true,
    closeFocusable: Boolean = false,
    loading: Boolean = false,
    bordered: Boolean = false,
    elevated: Boolean = false,
    showIcon: Boolean = true,
    iconPlacement: NativeDialogIconPlacement = NativeDialogIconPlacement.Left,
    onPositiveClick: (() -> Unit)? = null,
    onNegativeClick: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    close: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    body: (@Composable () -> Unit)? = null,
) {
    val dialogTokens = NativeThemeDefaults.semantic.dialog
    val metrics = NativeThemeDefaults.metrics
    val palette = NativeThemeDefaults.palette
    val panelShape = RoundedCornerShape(metrics.radiusMedium)
    val resolvedPositiveText = positiveText ?: confirmText
    val resolvedNegativeText = negativeText ?: cancelText
    val hasAction = action != null || resolvedPositiveText != null || resolvedNegativeText != null

    Box(
        modifier = modifier
            .then(
                if (elevated) {
                    Modifier.shadow(
                        elevation = 20.dp,
                        shape = panelShape,
                        ambientColor = dialogTokens.panelShadow,
                        spotColor = dialogTokens.panelShadow,
                    )
                } else {
                    Modifier
                },
            )
            .clip(panelShape)
            .background(dialogTokens.panelBackground, panelShape)
            .then(if (bordered) Modifier.border(1.dp, dialogTokens.panelBorder, panelShape) else Modifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        if (closable) {
            val closeMarginTop = if (iconPlacement == NativeDialogIconPlacement.Top) 10.dp else 20.dp
            val closeMarginEnd = if (iconPlacement == NativeDialogIconPlacement.Top) 16.dp else 26.dp
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = closeMarginTop, end = closeMarginEnd),
            ) {
                if (close != null) {
                    Box(modifier = Modifier.clickable(onClick = { onClose?.invoke() })) {
                        close()
                    }
                } else {
                    NativeDialogCloseButton(
                        focusable = closeFocusable,
                        onClick = { onClose?.invoke() },
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 28.dp, top = 16.dp, end = 28.dp, bottom = 20.dp),
            horizontalAlignment = if (iconPlacement == NativeDialogIconPlacement.Top) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            if (showIcon && iconPlacement == NativeDialogIconPlacement.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp, bottom = 8.dp)
                        .size(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides dialogIconColor(type)) {
                        if (icon != null) {
                            icon()
                        } else {
                            NativeDialogStatusIcon(type = type)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (closable && iconPlacement == NativeDialogIconPlacement.Left) {
                            Modifier.padding(end = 28.dp)
                        } else {
                            Modifier
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (iconPlacement == NativeDialogIconPlacement.Top) {
                    Arrangement.Center
                } else {
                    Arrangement.Start
                },
            ) {
                if (showIcon && iconPlacement == NativeDialogIconPlacement.Left) {
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalContentColor provides dialogIconColor(type)) {
                        if (icon != null) {
                            icon()
                        } else {
                            NativeDialogStatusIcon(type = type)
                        }
                    }
                }
            }
                if (header != null) {
                    header()
                } else if (title != null) {
                    Text(
                        text = title,
                        color = palette.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = if (iconPlacement == NativeDialogIconPlacement.Top) TextAlign.Center else TextAlign.Start,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = if (hasAction) 16.dp else 0.dp),
                contentAlignment = if (iconPlacement == NativeDialogIconPlacement.Top) Alignment.Center else Alignment.TopStart,
            ) {
                if (body != null) {
                    body()
                } else if (content != null) {
                    Text(
                        text = content,
                        color = palette.textMuted,
                        fontSize = 14.sp,
                        textAlign = if (iconPlacement == NativeDialogIconPlacement.Top) TextAlign.Center else TextAlign.Start,
                    )
                }
            }

            if (action != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (iconPlacement == NativeDialogIconPlacement.Top) {
                        Arrangement.Center
                    } else {
                        Arrangement.End
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    action()
                }
            } else if (hasAction) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (iconPlacement == NativeDialogIconPlacement.Top) {
                        Arrangement.Center
                    } else {
                        Arrangement.End
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (resolvedNegativeText != null) {
                        NativeButton(
                            text = resolvedNegativeText,
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Ghost,
                            waveOverflowPadding = 0.dp,
                            onClick = { onNegativeClick?.invoke() },
                        )
                    }
                    if (resolvedNegativeText != null && resolvedPositiveText != null) {
                        Spacer(Modifier.width(12.dp))
                    }
                    if (resolvedPositiveText != null) {
                        NativeButton(
                            text = resolvedPositiveText,
                            size = NativeSize.Small,
                            tone = dialogPositiveButtonTone(type),
                            loading = loading,
                            disabled = loading,
                            waveOverflowPadding = 0.dp,
                            onClick = { onPositiveClick?.invoke() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeDialogCloseButton(
    focusable: Boolean,
    onClick: () -> Unit,
) {
    val dialogTokens = NativeThemeDefaults.semantic.dialog
    val metrics = NativeThemeDefaults.metrics
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val active = hovered || pressed
    val closeIconColor = when {
        active -> dialogTokens.closeIconHover
        else -> dialogTokens.closeIcon
    }

    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(metrics.radiusMedium))
            .background(
                if (active) dialogTokens.closeBackgroundHover else Color.Transparent,
                RoundedCornerShape(metrics.radiusMedium),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = true,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            drawLine(
                color = closeIconColor,
                start = Offset(4f, 4f),
                end = Offset(size.width - 4f, size.height - 4f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = closeIconColor,
                start = Offset(size.width - 4f, 4f),
                end = Offset(4f, size.height - 4f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun NativeDialogStatusIcon(type: NativeDialogType, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier = modifier.size(28.dp)) {
        val stroke = Stroke(width = 2.2f, cap = StrokeCap.Round)
        val center = Offset(size.width / 2f, size.height / 2f)
        when (type) {
            NativeDialogType.Success -> {
                drawCircle(color = color, radius = size.minDimension / 2f - 2.5f, style = stroke)
                drawLine(color, Offset(size.width * 0.30f, size.height * 0.52f), Offset(size.width * 0.43f, size.height * 0.66f), 2.2f, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.43f, size.height * 0.66f), Offset(size.width * 0.72f, size.height * 0.34f), 2.2f, StrokeCap.Round)
            }
            NativeDialogType.Warning -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x, 3f)
                    lineTo(size.width - 3f, size.height - 4f)
                    lineTo(3f, size.height - 4f)
                    close()
                }
                drawPath(path, color = color, style = stroke)
                drawLine(color, Offset(center.x, size.height * 0.34f), Offset(center.x, size.height * 0.58f), 2.2f, StrokeCap.Round)
                drawCircle(color = color, radius = 1.4f, center = Offset(center.x, size.height * 0.72f))
            }
            NativeDialogType.Error -> {
                drawCircle(color = color, radius = size.minDimension / 2f - 2.5f, style = stroke)
                drawLine(color, Offset(size.width * 0.36f, size.height * 0.36f), Offset(size.width * 0.64f, size.height * 0.64f), 2.2f, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.64f, size.height * 0.36f), Offset(size.width * 0.36f, size.height * 0.64f), 2.2f, StrokeCap.Round)
            }
            NativeDialogType.Default,
            NativeDialogType.Info -> {
                drawCircle(color = color, radius = size.minDimension / 2f - 2.5f, style = stroke)
                drawLine(color, Offset(center.x, size.height * 0.45f), Offset(center.x, size.height * 0.70f), 2.2f, StrokeCap.Round)
                drawCircle(color = color, radius = 1.4f, center = Offset(center.x, size.height * 0.30f))
            }
        }
    }
}

@Composable
private fun dialogIconColor(type: NativeDialogType): Color {
    val palette = NativeThemeDefaults.palette
    return when (type) {
        NativeDialogType.Default -> palette.primary
        NativeDialogType.Info -> palette.info
        NativeDialogType.Success -> palette.success
        NativeDialogType.Warning -> palette.warning
        NativeDialogType.Error -> palette.error
    }
}

private fun dialogPositiveButtonTone(type: NativeDialogType): NativeButtonTone {
    return when (type) {
        NativeDialogType.Default -> NativeButtonTone.Primary
        NativeDialogType.Info -> NativeButtonTone.Info
        NativeDialogType.Success -> NativeButtonTone.Success
        NativeDialogType.Warning -> NativeButtonTone.Warning
        NativeDialogType.Error -> NativeButtonTone.Error
    }
}
