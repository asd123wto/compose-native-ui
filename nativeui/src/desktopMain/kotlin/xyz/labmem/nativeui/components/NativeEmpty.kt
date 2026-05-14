package xyz.labmem.nativeui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.empty
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showIcon) {
            Box(
                modifier = Modifier.size(size.iconSize),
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
                color = textColor,
                fontSize = size.fontSize,
                lineHeight = (size.fontSize.value * 1.5f).sp,
                textAlign = TextAlign.Center,
            )
        }
        if (extra != null) {
            Spacer(modifier = Modifier.height(12.dp))
            extra()
        }
    }
}

@Composable
fun NativeEmptyIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(Res.drawable.empty),
        contentDescription = null,
        modifier = modifier,
        colorFilter = ColorFilter.tint(color),
    )
}
