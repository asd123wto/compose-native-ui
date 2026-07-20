package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * @author ltty
 */
enum class NativeEmptySize(
    val iconSize: Dp,
    val fontSize: TextUnit,
) {
    Tiny(28.dp, 12.sp),
    Small(34.dp, 14.sp),
    Medium(40.dp, 14.sp),
    Large(46.dp, 15.sp),
    Huge(52.dp, 16.sp),
}

@Composable
fun NativeEmpty(
    text: String = NativeThemeDefaults.locale.emptyDescription,
    modifier: Modifier = Modifier,
    iconColor: Color = NativeThemeDefaults.palette.textDisabled,
    textColor: Color = iconColor,
    verticalPadding: Dp = 0.dp,
    size: NativeEmptySize = NativeEmptySize.Medium,
    showIcon: Boolean = true,
    showDescription: Boolean = true,
    icon: (@Composable (color: Color, size: Dp) -> Unit)? = null,
    extra: (@Composable () -> Unit)? = null,
    style: NativeEmptyStyle = NativeEmptyStyle(),
    interactions: NativeEmptyInteractions = NativeEmptyInteractions(),
) {
    val hasCustomization = style != NativeEmptyStyle() || interactions != NativeEmptyInteractions()
    NativeFixedCustomizationHost(
        component = "NativeEmpty",
        rootPart = NativeEmptyPart.Root,
        modifier = modifier,
        enabled = hasCustomization,
        resolveInteractions = interactions::resolve,
        stateFactory = { part, hovered, pressed ->
            val visible = when (part) {
                NativeEmptyPart.Root -> true
                NativeEmptyPart.Icon -> showIcon
                NativeEmptyPart.Description -> showDescription
                NativeEmptyPart.Extra -> extra != null
            }
            NativeEmptyPartState(part, nativeR6PartState(hovered, pressed), size, visible)
        },
        commonState = NativeEmptyPartState::state,
        resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
        partName = ::nativeInspectionPartName,
        properties = {
            nativeInspectionProperties(
                "size" to nativeInspectionChoice(it.size),
                "visible" to nativeInspectionBoolean(it.visible),
            )
        },
    ) { rootModifier ->
      Column(
        modifier = rootModifier
            .fillMaxWidth()
            .padding(vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showIcon) {
            Box(
                modifier = partModifier(NativeEmptyPart.Icon).size(size.iconSize),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    icon(iconColor, size.iconSize)
                } else {
                    NativeEmptyIcon(
                        color = iconColor,
                        modifier = Modifier.size(size.iconSize),
                    )
                }
            }
        }
        if (showDescription) {
            if (showIcon) Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                modifier = partModifier(NativeEmptyPart.Description),
                color = textColor,
                fontSize = size.fontSize,
                lineHeight = (size.fontSize.value * 1.5f).sp,
                textAlign = TextAlign.Center,
            )
        }
        if (extra != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = partModifier(NativeEmptyPart.Extra)) { extra() }
        }
      }
    }
}

@Composable
fun NativeEmptyIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val painter = rememberNativeResourcePainter("drawable/empty.svg") ?: return
    Image(
        painter = painter,
        contentDescription = null,
        modifier = modifier,
        colorFilter = ColorFilter.tint(color),
    )
}
