package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativePageHeaderTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativePageHeaderEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * 页头容器，对齐 Naive UI PageHeader 的 header、avatar、title、subtitle、extra、default、footer 和 back slots。
 *
 * `title`、`subtitle`、`extra` 字符串与 Naive 一样优先于对应 slot；需要完全自定义时保持字符串为 `null`。
 * `onBack` 为 `null` 时不会渲染返回区域，单独传入 `back` slot 也不会显示。
 */
@Composable
fun NativePageHeader(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    extra: String? = null,
    onBack: (() -> Unit)? = null,
    header: (@Composable BoxScope.() -> Unit)? = null,
    avatar: (@Composable BoxScope.() -> Unit)? = null,
    titleContent: (@Composable BoxScope.() -> Unit)? = null,
    subtitleContent: (@Composable BoxScope.() -> Unit)? = null,
    extraContent: (@Composable BoxScope.() -> Unit)? = null,
    back: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    style: NativePageHeaderStyle = NativePageHeaderStyle(),
    interactions: NativePageHeaderInteractions = NativePageHeaderInteractions(),
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.pageHeader
    val hasHeader = header != null
    val hasBack = onBack != null
    val hasAvatar = avatar != null
    val hasTitleText = !title.isNullOrEmpty()
    val hasSubtitleText = !subtitle.isNullOrEmpty()
    val hasExtraText = !extra.isNullOrEmpty()
    val hasTitle = hasTitleText || titleContent != null
    val hasSubtitle = hasSubtitleText || subtitleContent != null
    val hasExtra = hasExtraText || extraContent != null
    val hasMain = hasBack || hasAvatar || hasTitle || hasSubtitle || hasExtra
    val hasContent = content != null
    val hasFooter = footer != null
    val dispatcher = remember { NativePartInteractionDispatcher(NativePageHeaderPart.Root) }
    val hovered = remember { mutableStateMapOf<NativePageHeaderPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativePageHeaderStyle() || interactions != NativePageHeaderInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val rootState = nativePageHeaderPartState(
        part = NativePageHeaderPart.Root,
        hasBack = hasBack,
        hasAvatar = hasAvatar,
        hovered = hovered[NativePageHeaderPart.Root] == true,
        pressed = dispatcher.pressedPart == NativePageHeaderPart.Root,
    )

    NativeComponentInspection(
        component = "NativePageHeader",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "hasBack" to nativeInspectionBoolean(hasBack),
            "hasAvatar" to nativeInspectionBoolean(hasAvatar),
        ),
    ) { inspectedModifier ->
        NativePageHeaderTextProvider(
            color = tokens.textColor,
            style = TextStyle(
                color = tokens.textColor,
                fontSize = tokens.fontSize,
                lineHeight = tokens.fontSize.nativePageHeaderLineHeight(tokens.lineHeightRatio),
            ),
        ) {
        Column(
            modifier = inspectedModifier
                .then(
                    if (hasCustomization) {
                        Modifier
                            .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                            .nativeFixedInteractionTarget(
                                part = NativePageHeaderPart.Root,
                                dispatcher = dispatcher,
                                hovered = hovered[NativePageHeaderPart.Root] == true,
                                onHoverChange = { hovered[NativePageHeaderPart.Root] = it },
                            )
                            .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                            .nativeOnPointerEvent(PointerEventType.Release) {
                                dispatcher.performPointerClickUnless(setOf(NativePageHeaderPart.Back))
                            }
                    } else {
                        Modifier
                    },
                ),
        ) {
            if (hasHeader) {
                Box(
                    modifier = nativePageHeaderPartModifier(
                        part = NativePageHeaderPart.Header,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasBack = hasBack,
                        hasAvatar = hasAvatar,
                        enabled = hasCustomization,
                    )
                        .fillMaxWidth()
                        .then(
                            if (hasMain || hasContent || hasFooter) {
                                Modifier.padding(bottom = tokens.headerMarginBottom)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    header.invoke(this)
                }
            }
            if (hasMain) {
                NativePageHeaderMain(
                    tokens = tokens,
                    title = title,
                    subtitle = subtitle,
                    extra = extra,
                    onBack = onBack,
                    avatar = avatar,
                    titleContent = titleContent,
                    subtitleContent = subtitleContent,
                    extraContent = extraContent,
                    back = back,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = hovered,
                    hasCustomization = hasCustomization,
                )
            }
            if (content != null) {
                Column(
                    modifier = nativePageHeaderPartModifier(
                        part = NativePageHeaderPart.Content,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasBack = hasBack,
                        hasAvatar = hasAvatar,
                        enabled = hasCustomization,
                    ).then(if (hasHeader || hasMain) {
                        Modifier
                            .fillMaxWidth()
                            .padding(top = tokens.sectionMarginTop)
                    } else {
                        Modifier.fillMaxWidth()
                    }),
                    content = content,
                )
            }
            if (footer != null) {
                Column(
                    modifier = nativePageHeaderPartModifier(
                        part = NativePageHeaderPart.Footer,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasBack = hasBack,
                        hasAvatar = hasAvatar,
                        enabled = hasCustomization,
                    ).then(if (hasHeader || hasMain || hasContent) {
                        Modifier
                            .fillMaxWidth()
                            .padding(top = tokens.sectionMarginTop)
                    } else {
                        Modifier.fillMaxWidth()
                    }),
                    content = footer,
                )
            }
        }
    }
    }
}

@Composable
private fun NativePageHeaderMain(
    tokens: NativePageHeaderTokens,
    title: String?,
    subtitle: String?,
    extra: String?,
    onBack: (() -> Unit)?,
    avatar: (@Composable BoxScope.() -> Unit)?,
    titleContent: (@Composable BoxScope.() -> Unit)?,
    subtitleContent: (@Composable BoxScope.() -> Unit)?,
    extraContent: (@Composable BoxScope.() -> Unit)?,
    back: (@Composable BoxScope.() -> Unit)?,
    style: NativePageHeaderStyle,
    dispatcher: NativePartInteractionDispatcher<NativePageHeaderPart>,
    hovered: MutableMap<NativePageHeaderPart, Boolean>,
    hasCustomization: Boolean,
) {
    val hasExtraText = !extra.isNullOrEmpty()
    val hasExtra = hasExtraText || extraContent != null
    Layout(
        modifier = nativePageHeaderPartModifier(
            part = NativePageHeaderPart.Main,
            style = style,
            dispatcher = dispatcher,
            hovered = hovered,
            hasBack = onBack != null,
            hasAvatar = avatar != null,
            enabled = hasCustomization,
        ).fillMaxWidth(),
        content = {
            Row(
                modifier = Modifier.layoutId("main"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    NativePageHeaderBack(
                        tokens = tokens,
                        onBack = onBack,
                        back = back,
                        modifier = nativePageHeaderPartModifier(
                            part = NativePageHeaderPart.Back,
                            style = style,
                            dispatcher = dispatcher,
                            hovered = hovered,
                            hasBack = true,
                            hasAvatar = avatar != null,
                            enabled = hasCustomization,
                        ),
                        dispatcher = dispatcher,
                    )
                }
                if (avatar != null) {
                    Box(
                        modifier = nativePageHeaderPartModifier(
                            part = NativePageHeaderPart.Avatar,
                            style = style,
                            dispatcher = dispatcher,
                            hovered = hovered,
                            hasBack = onBack != null,
                            hasAvatar = true,
                            enabled = hasCustomization,
                        ).padding(end = tokens.avatarMarginEnd),
                    ) {
                        avatar.invoke(this)
                    }
                }
                NativePageHeaderTitle(
                    tokens = tokens,
                    title = title,
                    titleContent = titleContent,
                    modifier = nativePageHeaderPartModifier(
                        part = NativePageHeaderPart.Title,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasBack = onBack != null,
                        hasAvatar = avatar != null,
                        enabled = hasCustomization,
                    ),
                )
                NativePageHeaderSubtitle(
                    tokens = tokens,
                    subtitle = subtitle,
                    subtitleContent = subtitleContent,
                    modifier = nativePageHeaderPartModifier(
                        part = NativePageHeaderPart.Subtitle,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasBack = onBack != null,
                        hasAvatar = avatar != null,
                        enabled = hasCustomization,
                    ),
                )
            }
            if (hasExtra) {
                Box(
                    modifier = nativePageHeaderPartModifier(
                        part = NativePageHeaderPart.Extra,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = hovered,
                        hasBack = onBack != null,
                        hasAvatar = avatar != null,
                        enabled = hasCustomization,
                    ).layoutId("extra"),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    if (hasExtraText) {
                        SelectionContainer {
                            Text(extra.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    } else if (extraContent != null) {
                        extraContent.invoke(this)
                    }
                }
            }
        },
    ) { measurables, constraints ->
        // Naive 使用 flex 让 extra 自然贴右；Compose 里 NativeSpace 等内容在有界宽度下会填满父级，
        // 因此先按自然宽度测量 extra，再把剩余宽度交给主标题区。
        val mainMeasurable = measurables.first { it.layoutId == "main" }
        val extraMeasurable = measurables.firstOrNull { it.layoutId == "extra" }
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val extraPlaceable = extraMeasurable?.measure(
            looseConstraints.copy(maxWidth = Constraints.Infinity),
        )
        val remainingWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - (extraPlaceable?.width ?: 0)).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val mainPlaceable = mainMeasurable.measure(
            looseConstraints.copy(maxWidth = remainingWidth),
        )
        val contentWidth = mainPlaceable.width + (extraPlaceable?.width ?: 0)
        val layoutWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        }
        val layoutHeight = maxOf(mainPlaceable.height, extraPlaceable?.height ?: 0)
            .coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(layoutWidth, layoutHeight) {
            val mainY = (layoutHeight - mainPlaceable.height) / 2
            mainPlaceable.placeRelative(0, mainY)
            extraPlaceable?.let { placeable ->
                val extraY = (layoutHeight - placeable.height) / 2
                placeable.placeRelative(layoutWidth - placeable.width, extraY)
            }
        }
    }
}

@Composable
private fun RowScope.NativePageHeaderBack(
    tokens: NativePageHeaderTokens,
    onBack: () -> Unit,
    back: (@Composable BoxScope.() -> Unit)?,
    modifier: Modifier,
    dispatcher: NativePartInteractionDispatcher<NativePageHeaderPart>,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val color by animateColorAsState(
        targetValue = when {
            pressed -> tokens.backColorPressed
            hovered -> tokens.backColorHover
            else -> tokens.backColor
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativePageHeaderEasing),
        label = "nativePageHeaderBackColor",
    )
    Box(
        modifier = modifier
            .padding(end = tokens.backMarginEnd)
            .defaultMinSize(minWidth = tokens.backSize, minHeight = tokens.backSize)
            .hoverable(interactionSource)
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { dispatcher.performClick(NativePageHeaderPart.Back, onBack) },
            ),
        contentAlignment = Alignment.Center,
    ) {
        NativePageHeaderTextProvider(
            color = color,
            style = TextStyle(
                color = color,
                fontSize = tokens.backFontSize,
                lineHeight = tokens.backFontSize.nativePageHeaderLineHeight(tokens.lineHeightRatio),
            ),
        ) {
            if (back != null) {
                back.invoke(this)
            } else {
                NativePageHeaderBackIcon(size = tokens.backSize, color = color)
            }
        }
    }
}

@Composable
private fun RowScope.NativePageHeaderTitle(
    tokens: NativePageHeaderTokens,
    title: String?,
    titleContent: (@Composable BoxScope.() -> Unit)?,
    modifier: Modifier,
) {
    val hasTitleText = !title.isNullOrEmpty()
    if (!hasTitleText && titleContent == null) return
    Box(modifier = modifier.padding(end = tokens.titleMarginEnd)) {
        NativePageHeaderTextProvider(
            color = tokens.titleTextColor,
            style = TextStyle(
                color = tokens.titleTextColor,
                fontSize = tokens.titleFontSize,
                lineHeight = tokens.titleFontSize.nativePageHeaderLineHeight(tokens.lineHeightRatio),
                fontWeight = FontWeight(tokens.titleFontWeight),
            ),
        ) {
            if (hasTitleText) {
                SelectionContainer {
                    Text(title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else if (titleContent != null) {
                titleContent.invoke(this)
            }
        }
    }
}

@Composable
private fun NativePageHeaderSubtitle(
    tokens: NativePageHeaderTokens,
    subtitle: String?,
    subtitleContent: (@Composable BoxScope.() -> Unit)?,
    modifier: Modifier,
) {
    val hasSubtitleText = !subtitle.isNullOrEmpty()
    if (!hasSubtitleText && subtitleContent == null) return
    Box(modifier = modifier) {
        NativePageHeaderTextProvider(
            color = tokens.subtitleTextColor,
            style = TextStyle(
                color = tokens.subtitleTextColor,
                fontSize = tokens.subtitleFontSize,
                lineHeight = tokens.subtitleFontSize.nativePageHeaderLineHeight(tokens.lineHeightRatio),
            ),
        ) {
            if (hasSubtitleText) {
                SelectionContainer {
                    Text(subtitle.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else if (subtitleContent != null) {
                subtitleContent.invoke(this)
            }
        }
    }
}

@Composable
private fun nativePageHeaderPartModifier(
    part: NativePageHeaderPart,
    style: NativePageHeaderStyle,
    dispatcher: NativePartInteractionDispatcher<NativePageHeaderPart>,
    hovered: MutableMap<NativePageHeaderPart, Boolean>,
    hasBack: Boolean,
    hasAvatar: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativePageHeaderPartState(
        part = part,
        hasBack = hasBack,
        hasAvatar = hasAvatar,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativePageHeader",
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
private fun NativePageHeaderTextProvider(
    color: Color,
    style: TextStyle,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides color) {
        ProvideTextStyle(LocalTextStyle.current.merge(style), content = content)
    }
}

private fun TextUnit.nativePageHeaderLineHeight(ratio: Float): TextUnit {
    return if (isSpecified) {
        (value * ratio.coerceAtLeast(1f)).sp
    } else {
        TextUnit.Unspecified
    }
}

@Composable
private fun NativePageHeaderBackIcon(size: Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        val strokeWidth = 2.dp.toPx()
        val width = this.size.width
        val height = this.size.height
        val centerY = height / 2f
        val startX = width * 0.24f
        val pointX = width * 0.48f
        val endX = width * 0.78f
        val wingTop = height * 0.28f
        val wingBottom = height * 0.72f
        drawLine(
            color = color,
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(startX, centerY),
            end = Offset(pointX, wingTop),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(startX, centerY),
            end = Offset(pointX, wingBottom),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
