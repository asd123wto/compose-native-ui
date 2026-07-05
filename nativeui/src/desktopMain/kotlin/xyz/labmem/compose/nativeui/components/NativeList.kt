package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeListTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeListEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
@Immutable
data class NativeListItem(
    val key: Any? = null,
    val onClick: (() -> Unit)? = null,
    val prefix: (@Composable RowScope.() -> Unit)? = null,
    val suffix: (@Composable RowScope.() -> Unit)? = null,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * @author ltty
 */
class NativeListScope internal constructor() {
    internal val items = mutableListOf<NativeListItem>()

    fun item(
        key: Any? = null,
        onClick: (() -> Unit)? = null,
        prefix: (@Composable RowScope.() -> Unit)? = null,
        suffix: (@Composable RowScope.() -> Unit)? = null,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        items += NativeListItem(
            key = key,
            onClick = onClick,
            prefix = prefix,
            suffix = suffix,
            content = content,
        )
    }
}

@Composable
fun NativeList(
    items: List<NativeListItem>,
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = false,
    clickable: Boolean = false,
    hoverable: Boolean = false,
    showDivider: Boolean = true,
    header: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.list
    NativeListContainer(
        modifier = modifier,
        tokens = tokens,
        size = size,
        bordered = bordered,
        hoverable = hoverable,
        hasDefaultContent = items.isNotEmpty(),
        header = header,
        footer = footer,
    ) {
        items.forEachIndexed { index, item ->
            NativeListItemView(
                item = item,
                index = index,
                isLastChild = index == items.lastIndex && footer == null,
                tokens = tokens,
                size = size,
                bordered = bordered,
                clickable = clickable,
                hoverable = hoverable,
                showDivider = showDivider,
            )
        }
    }
}

@Composable
fun NativeList(
    modifier: Modifier = Modifier,
    size: NativeSize = NativeSize.Medium,
    bordered: Boolean = false,
    clickable: Boolean = false,
    hoverable: Boolean = false,
    showDivider: Boolean = true,
    header: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    content: NativeListScope.() -> Unit,
) {
    val scope = NativeListScope().apply(content)
    NativeList(
        items = scope.items,
        modifier = modifier,
        size = size,
        bordered = bordered,
        clickable = clickable,
        hoverable = hoverable,
        showDivider = showDivider,
        header = header,
        footer = footer,
    )
}

@Composable
private fun NativeListContainer(
    modifier: Modifier,
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
    hoverable: Boolean,
    hasDefaultContent: Boolean,
    header: (@Composable BoxScope.() -> Unit)?,
    footer: (@Composable BoxScope.() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.color, shape)
            .then(if (bordered) Modifier.border(tokens.dividerWidth, tokens.borderColor, shape) else Modifier)
            .clip(shape),
    ) {
        NativeListTextProvider(tokens) {
            if (header != null) {
                NativeListHeaderFooter(
                    tokens = tokens,
                    size = size,
                    padded = bordered || hoverable,
                    hasBottomDivider = hasDefaultContent || footer != null,
                    content = header,
                )
            }
            content()
            if (footer != null) {
                NativeListHeaderFooter(
                    tokens = tokens,
                    size = size,
                    padded = bordered || hoverable,
                    hasBottomDivider = false,
                    content = footer,
                )
            }
        }
    }
}

@Composable
private fun NativeListHeaderFooter(
    tokens: NativeListTokens,
    size: NativeSize,
    padded: Boolean,
    hasBottomDivider: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (hasBottomDivider) Modifier.nativeListBottomBorder(tokens.dividerWidth, tokens.borderColor) else Modifier)
            .padding(nativeListHeaderFooterPadding(tokens, size, padded)),
        content = content,
    )
}

@Composable
private fun NativeListItemView(
    item: NativeListItem,
    index: Int,
    isLastChild: Boolean,
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
    clickable: Boolean,
    hoverable: Boolean,
    showDivider: Boolean,
) {
    val interactionSource = remember(item.key, index) { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val rowShape = RoundedCornerShape(if (hoverable) tokens.borderRadius else 0.dp)
    val backgroundColor by animateColorAsState(
        targetValue = if (hoverable && hovered) tokens.colorHover else tokens.color,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeListEasing),
        label = "nativeListItemBackground",
    )
    val dividerColor by animateColorAsState(
        targetValue = if (showDivider && !isLastChild && !(hoverable && hovered)) tokens.borderColor else Color.Transparent,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeListEasing),
        label = "nativeListItemDivider",
    )
    val hasClickAction = item.onClick != null
    val showClickablePointer = clickable || hasClickAction

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, rowShape)
            .hoverable(interactionSource = interactionSource, enabled = hoverable || showClickablePointer)
            .pointerHoverIcon(nativeClickablePointerIcon(showClickablePointer))
            .then(
                if (hasClickAction) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) {
                        item.onClick?.invoke()
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(nativeListItemPadding(tokens, size, bordered || hoverable)),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.prefix != null) {
                Row(
                    modifier = Modifier.padding(end = tokens.prefixMarginEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    content = item.prefix,
                )
            }
            Column(modifier = Modifier.weight(1f), content = item.content)
            if (item.suffix != null) {
                Row(
                    modifier = Modifier.padding(start = tokens.suffixMarginStart),
                    verticalAlignment = Alignment.CenterVertically,
                    content = item.suffix,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(tokens.dividerWidth)
                .background(dividerColor),
        )
    }
}

@Composable
private fun NativeListTextProvider(
    tokens: NativeListTokens,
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

private fun nativeListItemPadding(
    tokens: NativeListTokens,
    size: NativeSize,
    padded: Boolean,
): PaddingValues {
    val vertical = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> tokens.itemPaddingVertical
        NativeSize.Large -> 14.dp
    }
    return PaddingValues(
        horizontal = if (padded) tokens.itemPaddingHorizontal else 0.dp,
        vertical = vertical,
    )
}

private fun nativeListHeaderFooterPadding(
    tokens: NativeListTokens,
    size: NativeSize,
    bordered: Boolean,
): PaddingValues {
    val vertical = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> tokens.headerFooterPaddingVertical
        NativeSize.Large -> 14.dp
    }
    return PaddingValues(
        horizontal = if (bordered) tokens.itemPaddingHorizontal else 0.dp,
        vertical = vertical,
    )
}

private fun Modifier.nativeListBottomBorder(width: androidx.compose.ui.unit.Dp, color: Color): Modifier {
    return drawWithContent {
        drawContent()
        val stroke = width.toPx()
        drawLine(
            color = color,
            start = Offset(0f, size.height - stroke / 2f),
            end = Offset(size.width, size.height - stroke / 2f),
            strokeWidth = stroke,
        )
    }
}
