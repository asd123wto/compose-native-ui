package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeAlertTokens
import xyz.labmem.compose.nativeui.theme.NativeAlertToneTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeAlertEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
enum class NativeAlertType {
    Default,
    Info,
    Success,
    Warning,
    Error,
}

@Composable
fun NativeAlert(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    type: NativeAlertType = NativeAlertType.Default,
    bordered: Boolean = true,
    closable: Boolean = false,
    showIcon: Boolean = true,
    onClose: () -> Boolean = { true },
    onAfterLeave: () -> Unit = {},
    icon: (@Composable () -> Unit)? = null,
) {
    NativeAlert(
        modifier = modifier,
        title = title,
        type = type,
        bordered = bordered,
        closable = closable,
        showIcon = showIcon,
        onClose = onClose,
        onAfterLeave = onAfterLeave,
        icon = icon,
        style = NativeAlertStyle(),
        interactions = NativeAlertInteractions(),
    ) {
        Text(text)
    }
}

@Composable
fun NativeAlert(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    type: NativeAlertType = NativeAlertType.Default,
    bordered: Boolean = true,
    closable: Boolean = false,
    showIcon: Boolean = true,
    onClose: () -> Boolean = { true },
    onAfterLeave: () -> Unit = {},
    style: NativeAlertStyle,
    interactions: NativeAlertInteractions = NativeAlertInteractions(),
    icon: (@Composable () -> Unit)? = null,
) {
    NativeAlert(
        modifier = modifier,
        title = title,
        type = type,
        bordered = bordered,
        closable = closable,
        showIcon = showIcon,
        onClose = onClose,
        onAfterLeave = onAfterLeave,
        style = style,
        interactions = interactions,
        icon = icon,
    ) { Text(text) }
}

@Composable
fun NativeAlert(
    modifier: Modifier = Modifier,
    title: String? = null,
    type: NativeAlertType = NativeAlertType.Default,
    bordered: Boolean = true,
    closable: Boolean = false,
    showIcon: Boolean = true,
    onClose: () -> Boolean = { true },
    onAfterLeave: () -> Unit = {},
    icon: (@Composable () -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    NativeAlertImpl(
        modifier = modifier,
        title = title,
        type = type,
        bordered = bordered,
        closable = closable,
        showIcon = showIcon,
        onClose = onClose,
        onAfterLeave = onAfterLeave,
        icon = icon,
        header = header,
        content = content,
        style = NativeAlertStyle(),
        interactions = NativeAlertInteractions(),
    )
}

@Composable
fun NativeAlert(
    modifier: Modifier = Modifier,
    title: String? = null,
    type: NativeAlertType = NativeAlertType.Default,
    bordered: Boolean = true,
    closable: Boolean = false,
    showIcon: Boolean = true,
    onClose: () -> Boolean = { true },
    onAfterLeave: () -> Unit = {},
    style: NativeAlertStyle,
    interactions: NativeAlertInteractions = NativeAlertInteractions(),
    icon: (@Composable () -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    NativeAlertImpl(
        modifier = modifier,
        title = title,
        type = type,
        bordered = bordered,
        closable = closable,
        showIcon = showIcon,
        onClose = onClose,
        onAfterLeave = onAfterLeave,
        icon = icon,
        header = header,
        content = content,
        style = style,
        interactions = interactions,
    )
}

@Composable
private fun NativeAlertImpl(
    modifier: Modifier,
    title: String?,
    type: NativeAlertType,
    bordered: Boolean,
    closable: Boolean,
    showIcon: Boolean,
    onClose: () -> Boolean,
    onAfterLeave: () -> Unit,
    icon: (@Composable () -> Unit)?,
    header: (@Composable () -> Unit)?,
    content: (@Composable ColumnScope.() -> Unit)?,
    style: NativeAlertStyle,
    interactions: NativeAlertInteractions,
) {
    val tokens = NativeThemeDefaults.semantic.alert
    val tone = nativeAlertTone(tokens, type)
    var visible by remember { mutableStateOf(true) }
    val duration = NativeThemeDefaults.motion.durationMid
    val dispatcher = remember { NativePartInteractionDispatcher(NativeAlertPart.Root) }
    val hovered = remember { mutableStateMapOf<NativeAlertPart, Boolean>() }
    val scope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    SideEffect {
        dispatcher.resolveInteractions = interactions::resolve
    }

    LaunchedEffect(visible, duration) {
        if (!visible) {
            delay(duration.toLong())
            onAfterLeave()
        }
    }

    NativeCollapseTransition(show = visible, durationMillis = duration) {
        val rootState = nativeAlertPartState(
            part = NativeAlertPart.Root,
            type = type,
            bordered = bordered,
            closable = closable,
            hovered = hovered[NativeAlertPart.Root] == true,
            pressed = dispatcher.pressedPart == NativeAlertPart.Root,
        )
        NativeComponentInspection(
            component = "NativeAlert",
            modifier = modifier,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "type" to nativeInspectionChoice(type),
                "bordered" to nativeInspectionBoolean(bordered),
                "closable" to nativeInspectionBoolean(closable),
            ),
        ) { inspectedModifier ->
        NativeAlertSurface(
            modifier = inspectedModifier
                .then(style.root?.resolve(rootState) ?: Modifier)
                .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                .nativeFixedInteractionTarget(
                    part = NativeAlertPart.Root,
                    dispatcher = dispatcher,
                    hovered = hovered[NativeAlertPart.Root] == true,
                    onHoverChange = { hovered[NativeAlertPart.Root] = it },
                )
                .nativePartInteractionRoot(dispatcher, scope, touchSlop)
                .nativeOnPointerEvent(PointerEventType.Release) {
                    dispatcher.performPointerClickUnless(setOf(NativeAlertPart.Close))
                },
            tokens = tokens,
            tone = tone,
            type = type,
            title = title,
            bordered = bordered,
            closable = closable,
            showIcon = showIcon,
            icon = icon,
            header = header,
            content = content,
            style = style,
            dispatcher = dispatcher,
            hovered = hovered,
            onClose = {
                dispatcher.performClick(NativeAlertPart.Close) {
                    if (onClose()) visible = false
                }
            },
        )
        }
    }
}

@Composable
private fun NativeAlertSurface(
    modifier: Modifier,
    tokens: NativeAlertTokens,
    tone: NativeAlertToneTokens,
    type: NativeAlertType,
    title: String?,
    bordered: Boolean,
    closable: Boolean,
    showIcon: Boolean,
    icon: (@Composable () -> Unit)?,
    header: (@Composable () -> Unit)?,
    content: (@Composable ColumnScope.() -> Unit)?,
    style: NativeAlertStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAlertPart>,
    hovered: MutableMap<NativeAlertPart, Boolean>,
    onClose: () -> Unit,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    val bodyStart = if (showIcon) {
        tokens.iconMarginStart + tokens.iconSize + tokens.iconMarginEnd
    } else {
        tokens.padding
    }
    val hasHeader = header != null || !title.isNullOrEmpty()
    val bodyEnd = if (closable && !hasHeader) {
        tokens.closeSize + tokens.padding + 2.dp
    } else {
        tokens.padding
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(tone.color, shape)
            .then(if (bordered) Modifier.border(1.dp, tone.borderColor, shape) else Modifier),
    ) {
        if (showIcon) {
            NativeAlertIconContainer(
                tokens = tokens,
                tone = tone,
                type = type,
                icon = icon,
                modifier = nativeAlertPartModifier(
                    part = NativeAlertPart.Icon,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hovered,
                    type = type,
                    bordered = bordered,
                    closable = closable,
                ),
            )
        }
        if (closable) {
            NativeAlertCloseButton(
                tokens = tokens,
                tone = tone,
                onClick = onClose,
                modifier = nativeAlertPartModifier(
                    part = NativeAlertPart.Close,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hovered,
                    type = type,
                    bordered = bordered,
                    closable = closable,
                )
                    .align(Alignment.TopEnd)
                    .padding(top = tokens.closeMarginTop, end = tokens.closeMarginEnd),
            )
        }
        Column(
            modifier = Modifier.padding(
                PaddingValues(
                    start = bodyStart,
                    top = tokens.padding,
                    end = bodyEnd,
                    bottom = tokens.padding,
                ),
            ),
        ) {
            if (hasHeader) {
                Box(modifier = nativeAlertPartModifier(
                    part = NativeAlertPart.Header,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hovered,
                    type = type,
                    bordered = bordered,
                    closable = closable,
                ).padding(end = if (closable) tokens.closeSize + 4.dp else 0.dp)) {
                    CompositionLocalProvider(LocalContentColor provides tone.titleTextColor) {
                        ProvideTextStyle(
                            LocalTextStyle.current.merge(
                                TextStyle(
                                    color = tone.titleTextColor,
                                    fontSize = tokens.titleFontSize,
                                    lineHeight = tokens.titleLineHeight,
                                    fontWeight = FontWeight(tokens.titleFontWeight),
                                ),
                            ),
                        ) {
                            if (header != null) header() else Text(title.orEmpty())
                        }
                    }
                }
            }
            if (content != null) {
                Column(modifier = nativeAlertPartModifier(
                    part = NativeAlertPart.Content,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hovered,
                    type = type,
                    bordered = bordered,
                    closable = closable,
                ).padding(top = if (hasHeader) tokens.titleContentGap else 0.dp)) {
                    CompositionLocalProvider(LocalContentColor provides tone.contentTextColor) {
                        ProvideTextStyle(
                            LocalTextStyle.current.merge(
                                TextStyle(
                                    color = tone.contentTextColor,
                                    fontSize = tokens.fontSize,
                                    lineHeight = tokens.lineHeight,
                                ),
                            ),
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.NativeAlertIconContainer(
    tokens: NativeAlertTokens,
    tone: NativeAlertToneTokens,
    type: NativeAlertType,
    icon: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .align(Alignment.TopStart)
            .padding(start = tokens.iconMarginStart, top = tokens.iconMarginTop)
            .size(tokens.iconSize),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides tone.iconColor) {
            if (icon != null) {
                icon()
            } else {
                NativeAlertDefaultIcon(type = type, color = tone.iconColor)
            }
        }
    }
}

@Composable
private fun nativeAlertPartModifier(
    part: NativeAlertPart,
    style: NativeAlertStyle,
    dispatcher: NativePartInteractionDispatcher<NativeAlertPart>,
    hovered: MutableMap<NativeAlertPart, Boolean>,
    type: NativeAlertType,
    bordered: Boolean,
    closable: Boolean,
): Modifier {
    val state = nativeAlertPartState(
        part = part,
        type = type,
        bordered = bordered,
        closable = closable,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeAlert",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[part] == true,
        onHoverChange = { hovered[part] = it },
    )
}

@Composable
private fun NativeAlertDefaultIcon(type: NativeAlertType, color: Color) {
    if (type == NativeAlertType.Default) return
    Canvas(modifier = Modifier.size(24.dp)) {
        val stroke = Stroke(width = 2.2f, cap = StrokeCap.Round)
        when (type) {
            NativeAlertType.Success -> {
                drawCircle(color = color, radius = size.minDimension / 2.4f, style = stroke)
                drawLine(color, Offset(size.width * 0.30f, size.height * 0.52f), Offset(size.width * 0.45f, size.height * 0.67f), strokeWidth = 2.4f, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.45f, size.height * 0.67f), Offset(size.width * 0.72f, size.height * 0.36f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            }

            NativeAlertType.Info -> {
                drawCircle(color = color, radius = size.minDimension / 2.4f, style = stroke)
                drawCircle(color = color, radius = 1.5f, center = Offset(size.width / 2f, size.height * 0.34f))
                drawLine(color, Offset(size.width / 2f, size.height * 0.47f), Offset(size.width / 2f, size.height * 0.70f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            }

            NativeAlertType.Warning -> {
                val top = Offset(size.width / 2f, size.height * 0.17f)
                val left = Offset(size.width * 0.18f, size.height * 0.78f)
                val right = Offset(size.width * 0.82f, size.height * 0.78f)
                drawLine(color, top, left, strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(color, left, right, strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(color, right, top, strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width / 2f, size.height * 0.38f), Offset(size.width / 2f, size.height * 0.58f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawCircle(color = color, radius = 1.4f, center = Offset(size.width / 2f, size.height * 0.68f))
            }

            NativeAlertType.Error -> {
                drawCircle(color = color, radius = size.minDimension / 2.4f, style = stroke)
                drawLine(color, Offset(size.width * 0.36f, size.height * 0.36f), Offset(size.width * 0.64f, size.height * 0.64f), strokeWidth = 2.4f, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.64f, size.height * 0.36f), Offset(size.width * 0.36f, size.height * 0.64f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            }

            NativeAlertType.Default -> Unit
        }
    }
}

@Composable
private fun NativeAlertCloseButton(
    tokens: NativeAlertTokens,
    tone: NativeAlertToneTokens,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tone.closeIconColorPressed
            hovered -> tone.closeIconColorHover
            else -> tone.closeIconColor
        },
        animationSpec = tween(150, easing = NativeAlertEasing),
        label = "nativeAlertCloseIcon",
    )
    val background by animateColorAsState(
        targetValue = when {
            pressed -> tone.closeColorPressed
            hovered -> tone.closeColorHover
            else -> Color.Transparent
        },
        animationSpec = tween(150, easing = NativeAlertEasing),
        label = "nativeAlertCloseBackground",
    )

    Box(
        modifier = modifier
            .size(tokens.closeSize)
            .background(background, RoundedCornerShape(tokens.borderRadius))
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(tokens.closeIconSize)) {
            val inset = size.minDimension * 0.28f
            drawLine(iconColor, Offset(inset, inset), Offset(size.width - inset, size.height - inset), strokeWidth = 1.7f, cap = StrokeCap.Round)
            drawLine(iconColor, Offset(size.width - inset, inset), Offset(inset, size.height - inset), strokeWidth = 1.7f, cap = StrokeCap.Round)
        }
    }
}

private fun nativeAlertTone(tokens: NativeAlertTokens, type: NativeAlertType): NativeAlertToneTokens {
    return when (type) {
        NativeAlertType.Default -> tokens.defaultTone
        NativeAlertType.Info -> tokens.infoTone
        NativeAlertType.Success -> tokens.successTone
        NativeAlertType.Warning -> tokens.warningTone
        NativeAlertType.Error -> tokens.errorTone
    }
}
