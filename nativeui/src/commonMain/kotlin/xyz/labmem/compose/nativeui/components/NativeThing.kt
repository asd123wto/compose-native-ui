package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.NativeThingTokens

private val LocalNativeThingCustomization = compositionLocalOf<NativeFixedCustomizationScope<NativeThingPart, NativeThingPartState>?> { null }

@Composable
private fun Modifier.nativeThingPart(part: NativeThingPart): Modifier =
    LocalNativeThingCustomization.current?.partModifier(part)?.then(this) ?: this

@Composable
fun NativeThing(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleExtra: String? = null,
    description: String? = null,
    content: String? = null,
    contentIndented: Boolean = false,
    descriptionModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    avatar: (@Composable BoxScope.() -> Unit)? = null,
    header: (@Composable BoxScope.() -> Unit)? = null,
    headerExtra: (@Composable BoxScope.() -> Unit)? = null,
    descriptionContent: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
    defaultContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    NativeThing(
        modifier = modifier,
        title = title,
        titleExtra = titleExtra,
        description = description,
        content = content,
        contentIndented = contentIndented,
        descriptionModifier = descriptionModifier,
        contentModifier = contentModifier,
        avatar = avatar,
        header = header,
        headerExtra = headerExtra,
        descriptionContent = descriptionContent,
        footer = footer,
        action = action,
        style = NativeThingStyle(),
        interactions = NativeThingInteractions(),
        defaultContent = defaultContent,
    )
}

@Composable
fun NativeThing(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleExtra: String? = null,
    description: String? = null,
    content: String? = null,
    contentIndented: Boolean = false,
    descriptionModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    avatar: (@Composable BoxScope.() -> Unit)? = null,
    header: (@Composable BoxScope.() -> Unit)? = null,
    headerExtra: (@Composable BoxScope.() -> Unit)? = null,
    descriptionContent: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
    interactions: NativeThingInteractions,
    defaultContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    NativeThing(
        modifier = modifier,
        title = title,
        titleExtra = titleExtra,
        description = description,
        content = content,
        contentIndented = contentIndented,
        descriptionModifier = descriptionModifier,
        contentModifier = contentModifier,
        avatar = avatar,
        header = header,
        headerExtra = headerExtra,
        descriptionContent = descriptionContent,
        footer = footer,
        action = action,
        style = NativeThingStyle(),
        interactions = interactions,
        defaultContent = defaultContent,
    )
}

@Composable
fun NativeThing(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleExtra: String? = null,
    description: String? = null,
    content: String? = null,
    contentIndented: Boolean = false,
    descriptionModifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    avatar: (@Composable BoxScope.() -> Unit)? = null,
    header: (@Composable BoxScope.() -> Unit)? = null,
    headerExtra: (@Composable BoxScope.() -> Unit)? = null,
    descriptionContent: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
    style: NativeThingStyle,
    interactions: NativeThingInteractions = NativeThingInteractions(),
    defaultContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.thing
    val hasHeader = header != null || title != null || headerExtra != null || titleExtra != null
    val hasDescription = descriptionContent != null || description != null
    val hasContent = content != null || defaultContent != null
    val hasCustomization = style != NativeThingStyle() || interactions != NativeThingInteractions()
    NativeThingTextProvider(tokens) {
      NativeFixedCustomizationHost(
        component = "NativeThing",
        rootPart = NativeThingPart.Root,
        modifier = modifier,
        enabled = hasCustomization,
        resolveInteractions = interactions::resolve,
        stateFactory = { part, hovered, pressed ->
            val visible = when (part) {
                NativeThingPart.Root, NativeThingPart.Main -> true
                NativeThingPart.Avatar -> avatar != null
                NativeThingPart.Header -> hasHeader
                NativeThingPart.Title -> header != null || title != null
                NativeThingPart.HeaderExtra -> headerExtra != null || titleExtra != null
                NativeThingPart.Description -> hasDescription
                NativeThingPart.Content -> hasContent
                NativeThingPart.Footer -> footer != null
                NativeThingPart.Action -> action != null
            }
            NativeThingPartState(part, nativeR6PartState(hovered, pressed), visible, contentIndented)
        },
        commonState = NativeThingPartState::state,
        resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
        partName = ::nativeInspectionPartName,
        properties = {
            nativeInspectionProperties(
                "visible" to nativeInspectionBoolean(it.visible),
                "contentIndented" to nativeInspectionBoolean(it.contentIndented),
            )
        },
      ) { rootModifier ->
        CompositionLocalProvider(LocalNativeThingCustomization provides this) {
          Row(modifier = rootModifier.fillMaxWidth()) {
            val hasNonIndentedHeaderCluster = !contentIndented && (avatar != null || hasHeader || hasDescription)
            val hasIndentedLeadingContent = contentIndented && (hasHeader || hasDescription)
            if (contentIndented && avatar != null) {
                NativeThingAvatar(tokens = tokens, content = avatar)
            }
            Column(modifier = Modifier.nativeThingPart(NativeThingPart.Main).weight(1f)) {
                if (!contentIndented) {
                    NativeThingNonIndentedHeader(
                        tokens = tokens,
                        title = title,
                        titleExtra = titleExtra,
                        avatar = avatar,
                        header = header,
                        headerExtra = headerExtra,
                        description = description,
                        descriptionContent = descriptionContent,
                        descriptionModifier = descriptionModifier,
                    )
                } else {
                    if (hasHeader) {
                        NativeThingStackedHeader(
                            tokens = tokens,
                            title = title,
                            titleExtra = titleExtra,
                            header = header,
                            headerExtra = headerExtra,
                        )
                    }
                    NativeThingDescription(
                        modifier = descriptionModifier.then(
                            if (hasHeader) Modifier.padding(top = tokens.headerToDescriptionGap) else Modifier,
                        ),
                        description = description,
                        descriptionContent = descriptionContent,
                    )
                }
                NativeThingContent(
                    modifier = contentModifier.then(
                        if (hasNonIndentedHeaderCluster || hasIndentedLeadingContent) {
                            Modifier.padding(top = tokens.sectionMarginTop)
                        } else {
                            Modifier
                        },
                    ),
                    content = content,
                    defaultContent = defaultContent,
                )
                if (footer != null) {
                    Column(
                        modifier = Modifier.nativeThingPart(NativeThingPart.Footer).then(if (hasNonIndentedHeaderCluster || hasIndentedLeadingContent || hasContent) {
                            Modifier.padding(top = tokens.sectionMarginTop)
                        } else {
                            Modifier
                        }),
                        content = footer,
                    )
                }
                if (action != null) {
                    Column(
                        modifier = Modifier.nativeThingPart(NativeThingPart.Action).then(if (hasNonIndentedHeaderCluster || hasIndentedLeadingContent || hasContent || footer != null) {
                            Modifier.padding(top = tokens.sectionMarginTop)
                        } else {
                            Modifier
                        }),
                        content = action,
                    )
                }
            }
          }
        }
      }
    }
}

@Composable
private fun NativeThingNonIndentedHeader(
    tokens: NativeThingTokens,
    title: String?,
    titleExtra: String?,
    avatar: (@Composable BoxScope.() -> Unit)?,
    header: (@Composable BoxScope.() -> Unit)?,
    headerExtra: (@Composable BoxScope.() -> Unit)?,
    description: String?,
    descriptionContent: (@Composable BoxScope.() -> Unit)?,
    descriptionModifier: Modifier,
) {
    val hasHeader = header != null || title != null || headerExtra != null || titleExtra != null
    val hasDescription = descriptionContent != null || description != null
    if (avatar == null && !hasHeader && !hasDescription) return

    Row(modifier = Modifier.nativeThingPart(NativeThingPart.Header).fillMaxWidth()) {
        if (avatar != null) {
            NativeThingAvatar(tokens = tokens, content = avatar)
        }
        if (hasHeader || hasDescription) {
            Column(modifier = Modifier.weight(1f)) {
                if (hasHeader) {
                    NativeThingStackedHeader(
                        tokens = tokens,
                        title = title,
                        titleExtra = titleExtra,
                        header = header,
                        headerExtra = headerExtra,
                    )
                }
                NativeThingDescription(
                    modifier = descriptionModifier.then(
                        if (hasHeader) Modifier.padding(top = tokens.headerToDescriptionGap) else Modifier,
                    ),
                    description = description,
                    descriptionContent = descriptionContent,
                )
            }
        }
    }
}

@Composable
private fun NativeThingStackedHeader(
    tokens: NativeThingTokens,
    title: String?,
    titleExtra: String?,
    header: (@Composable BoxScope.() -> Unit)?,
    headerExtra: (@Composable BoxScope.() -> Unit)?,
) {
    val hasTitle = header != null || title != null
    val hasExtra = headerExtra != null || titleExtra != null
    if (!hasTitle && !hasExtra) return
    Row(
        modifier = Modifier.nativeThingPart(NativeThingPart.Header).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasTitle) {
            Box(modifier = Modifier.nativeThingPart(NativeThingPart.Title).then(if (hasExtra) Modifier.weight(1f) else Modifier)) {
                NativeThingTitle(tokens = tokens) {
                    if (header != null) {
                        Box(content = header)
                    } else {
                        Text(title.orEmpty())
                    }
                }
            }
        }
        if (hasExtra) {
            Box(
                modifier = Modifier.nativeThingPart(NativeThingPart.HeaderExtra)
                    .then(if (hasTitle) Modifier.padding(start = tokens.avatarMarginEnd) else Modifier),
                contentAlignment = if (hasTitle) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                if (headerExtra != null) {
                    headerExtra()
                } else {
                    Text(titleExtra.orEmpty())
                }
            }
        }
    }
}

@Composable
private fun NativeThingTitle(
    tokens: NativeThingTokens,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.titleTextColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.titleTextColor,
                    fontSize = tokens.titleFontSize,
                    fontWeight = FontWeight(tokens.titleFontWeight),
                ),
            ),
            content = content,
        )
    }
}

@Composable
private fun RowScope.NativeThingAvatar(
    tokens: NativeThingTokens,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier.nativeThingPart(NativeThingPart.Avatar)
            .padding(top = tokens.avatarMarginTop, end = tokens.avatarMarginEnd),
        content = content,
    )
}

@Composable
private fun NativeThingDescription(
    modifier: Modifier,
    description: String?,
    descriptionContent: (@Composable BoxScope.() -> Unit)?,
) {
    if (descriptionContent == null && description == null) return
    Box(
        modifier = modifier.nativeThingPart(NativeThingPart.Description),
    ) {
        if (descriptionContent != null) {
            descriptionContent()
        } else {
            Text(description.orEmpty())
        }
    }
}

@Composable
private fun NativeThingContent(
    modifier: Modifier,
    content: String?,
    defaultContent: (@Composable ColumnScope.() -> Unit)?,
) {
    if (content == null && defaultContent == null) return
    Column(
        modifier = modifier.nativeThingPart(NativeThingPart.Content),
    ) {
        if (defaultContent != null) {
            defaultContent()
        } else {
            Text(content.orEmpty())
        }
    }
}

@Composable
private fun NativeThingTextProvider(
    tokens: NativeThingTokens,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.textColor,
                    fontSize = tokens.fontSize,
                ),
            ),
            content = content,
        )
    }
}
