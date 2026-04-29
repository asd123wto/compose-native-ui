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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberDialogState
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val DialogEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeDialogMode {
    InWindow,
    ScreenCentered,
}

private object WindowOriginPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = IntOffset.Zero
}

@Composable
fun NativeDialog(
    show: Boolean,
    title: String,
    content: String,
    modifier: Modifier = Modifier,
    confirmText: String? = null,
    cancelText: String? = null,
    closable: Boolean? = null,
    closeOnEsc: Boolean? = null,
    closeOnClickOutside: Boolean? = null,
    mode: NativeDialogMode = NativeDialogMode.InWindow,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: (() -> Unit)? = onCancel,
) {
    val motion = NativeThemeDefaults.motion
    val dialogDefaults = NativeThemeDefaults.componentDefaults.dialog
    val locale = NativeThemeDefaults.locale
    val resolvedConfirmText = confirmText ?: locale.dialogConfirmText
    val resolvedCancelText = cancelText ?: locale.dialogCancelText
    val resolvedClosable = closable ?: dialogDefaults?.closable ?: true
    val resolvedCloseOnEsc = closeOnEsc ?: dialogDefaults?.closeOnEsc ?: false
    val resolvedCloseOnClickOutside = closeOnClickOutside ?: dialogDefaults?.closeOnClickOutside ?: false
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

    when (mode) {
        NativeDialogMode.InWindow -> NativeDialogInWindow(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            panelModifier = modifier,
            title = title,
            content = content,
            confirmText = resolvedConfirmText,
            cancelText = resolvedCancelText,
            closable = resolvedClosable,
            closeOnEsc = resolvedCloseOnEsc,
            closeOnClickOutside = resolvedCloseOnClickOutside,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        )

        NativeDialogMode.ScreenCentered -> NativeDialogScreenCentered(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            panelModifier = modifier,
            title = title,
            content = content,
            confirmText = resolvedConfirmText,
            cancelText = resolvedCancelText,
            closable = resolvedClosable,
            closeOnEsc = resolvedCloseOnEsc,
            closeOnClickOutside = resolvedCloseOnClickOutside,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        )
    }
}

@Composable
private fun NativeDialogInWindow(
    panelAlpha: Float,
    panelScale: Float,
    panelOffsetY: Dp,
    panelModifier: Modifier,
    title: String,
    content: String,
    confirmText: String,
    cancelText: String,
    closable: Boolean,
    closeOnEsc: Boolean,
    closeOnClickOutside: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: (() -> Unit)?,
) {
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val containerWidth = with(density) { containerSize.width.toDp() }
    val containerHeight = with(density) { containerSize.height.toDp() }

    Popup(
        popupPositionProvider = WindowOriginPositionProvider,
        onDismissRequest = {
            if (closeOnEsc || closeOnClickOutside) {
                onDismissRequest?.invoke()
            }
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
            title = title,
            content = content,
            confirmText = confirmText,
            cancelText = cancelText,
            closable = closable,
            closeOnEsc = closeOnEsc,
            closeOnClickOutside = closeOnClickOutside,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        )
    }
}

@Composable
private fun NativeDialogScreenCentered(
    panelAlpha: Float,
    panelScale: Float,
    panelOffsetY: Dp,
    panelModifier: Modifier,
    title: String,
    content: String,
    confirmText: String,
    cancelText: String,
    closable: Boolean,
    closeOnEsc: Boolean,
    closeOnClickOutside: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: (() -> Unit)?,
) {
    val dialogState = rememberDialogState(position = WindowPosition.Aligned(Alignment.Center))

    DialogWindow(
        onCloseRequest = {
            if (closeOnEsc) onDismissRequest?.invoke()
        },
        state = dialogState,
        title = "",
        undecorated = true,
        transparent = true,
        resizable = false,
    ) {
        NativeDialogOverlay(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            containerModifier = Modifier.padding(20.dp),
            panelModifier = panelModifier,
            showMask = false,
            title = title,
            content = content,
            confirmText = confirmText,
            cancelText = cancelText,
            closable = closable,
            closeOnEsc = closeOnEsc,
            closeOnClickOutside = closeOnClickOutside,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        )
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
    title: String,
    content: String,
    confirmText: String,
    cancelText: String,
    closable: Boolean,
    closeOnEsc: Boolean,
    closeOnClickOutside: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: (() -> Unit)?,
) {
    val dialogTokens = NativeThemeDefaults.semantic.dialog
    val dismissInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = containerModifier
            .then(if (showMask) Modifier.background(dialogTokens.mask) else Modifier)
            .onPreviewKeyEvent { event ->
                if (closeOnEsc && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    onDismissRequest?.invoke()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = dismissInteraction,
                indication = null,
                onClick = {
                    if (closeOnClickOutside) {
                        onDismissRequest?.invoke()
                    }
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        NativeDialogPanel(
            panelAlpha = panelAlpha,
            panelScale = panelScale,
            panelOffsetY = panelOffsetY,
            modifier = panelModifier,
            title = title,
            content = content,
            confirmText = confirmText,
            cancelText = cancelText,
            closable = closable,
            onConfirm = onConfirm,
            onCancel = onCancel,
            onDismissRequest = onDismissRequest,
        )
    }
}

@Composable
private fun NativeDialogPanel(
    panelAlpha: Float,
    panelScale: Float,
    panelOffsetY: Dp,
    modifier: Modifier = Modifier,
    title: String,
    content: String,
    confirmText: String,
    cancelText: String,
    closable: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: (() -> Unit)?,
) {
    val dialogTokens = NativeThemeDefaults.semantic.dialog
    val metrics = NativeThemeDefaults.metrics
    val panelShape = RoundedCornerShape(metrics.radiusLarge)

    Box(
        modifier = Modifier
            .widthIn(min = 420.dp, max = 620.dp)
            .graphicsLayer {
                alpha = panelAlpha
                scaleX = panelScale
                scaleY = panelScale
            }
            .offset(y = panelOffsetY)
            .shadow(
                elevation = 20.dp,
                shape = panelShape,
                ambientColor = dialogTokens.panelShadow,
                spotColor = dialogTokens.panelShadow,
            )
            .clip(panelShape)
            .background(dialogTokens.panelBackground, panelShape)
            .border(1.dp, dialogTokens.panelBorder, panelShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(20.dp)
            .then(modifier),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = title, color = NativeThemeDefaults.palette.text)
                if (closable) {
                    val closeInteraction = remember { MutableInteractionSource() }
                    val closeHover by closeInteraction.collectIsHoveredAsState()
                    val closePressed by closeInteraction.collectIsPressedAsState()
                    val closeIconColor = when {
                        closePressed -> dialogTokens.closeIconHover
                        closeHover -> dialogTokens.closeIconHover
                        else -> dialogTokens.closeIcon
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(metrics.radiusLarge))
                            .background(
                                if (closeHover || closePressed) {
                                    dialogTokens.closeBackgroundHover
                                } else {
                                    dialogTokens.panelBackground
                                },
                                RoundedCornerShape(metrics.radiusLarge),
                            )
                            .border(
                                1.dp,
                                if (closeHover || closePressed) {
                                    dialogTokens.closeBorderHover
                                } else {
                                    dialogTokens.panelBackground
                                },
                                RoundedCornerShape(metrics.radiusLarge),
                            )
                            .clickable(
                                interactionSource = closeInteraction,
                                indication = null,
                                onClick = { onDismissRequest?.invoke() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(14.dp)) {
                            drawLine(
                                color = closeIconColor,
                                start = androidx.compose.ui.geometry.Offset(1.8f, 1.8f),
                                end = androidx.compose.ui.geometry.Offset(size.width - 1.8f, size.height - 1.8f),
                                strokeWidth = 2f,
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = closeIconColor,
                                start = androidx.compose.ui.geometry.Offset(size.width - 1.8f, 1.8f),
                                end = androidx.compose.ui.geometry.Offset(1.8f, size.height - 1.8f),
                                strokeWidth = 2f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }

            Text(text = content, color = NativeThemeDefaults.palette.textMuted)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            ) {
                NativeButton(
                    text = cancelText,
                    level = NativeButtonLevel.Secondary,
                    onClick = onCancel,
                )
                NativeButton(
                    text = confirmText,
                    tone = NativeButtonTone.Primary,
                    onClick = onConfirm,
                )
            }
        }
    }
}

