@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
internal fun NativeInternalSelectGroupHeader(
    label: String,
    itemHeight: Dp,
    modifier: Modifier = Modifier,
    fontSize: TextUnit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = itemHeight)
            .padding(horizontal = tokens.menuOptionHorizontalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            color = tokens.groupText,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun NativeInternalSelectOptionRow(
    disabled: Boolean,
    pending: Boolean,
    itemHeight: Dp,
    modifier: Modifier = Modifier,
    disabledAlpha: Float = 0.5f,
    contentPaddingEnd: Dp? = null,
    onPending: () -> Unit,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.select
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = when {
        disabled -> Color.Transparent
        hovered || pending -> tokens.optionHover
        else -> Color.Transparent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = itemHeight)
            .onPointerEvent(PointerEventType.Enter) {
                if (!disabled) {
                    hovered = true
                    onPending()
                }
            }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .padding(horizontal = tokens.menuOptionBackgroundInset)
            .background(background, RoundedCornerShape(4.dp))
            .alpha(if (disabled) disabledAlpha else 1f)
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                enabled = !disabled,
                indication = null,
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .padding(
                start = tokens.menuOptionHorizontalPadding,
                end = contentPaddingEnd ?: tokens.menuOptionHorizontalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}
