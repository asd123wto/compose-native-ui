package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.generated.resources.*
import xyz.labmem.compose.nativeui.theme.NativeResultTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * @author ltty
 */
enum class NativeResultStatus {
    Info,
    Success,
    Warning,
    Error,
    Status403,
    Status404,
    Status418,
    Status500,
}

/**
 * @author ltty
 */
enum class NativeResultSize {
    Small,
    Medium,
    Large,
    Huge,
}

@Immutable
private data class NativeResultSizeSpec(
    val titleFontSize: TextUnit,
    val fontSize: TextUnit,
    val iconSize: Dp,
)

@Composable
fun NativeResult(
    modifier: Modifier = Modifier,
    status: NativeResultStatus = NativeResultStatus.Info,
    size: NativeResultSize = NativeResultSize.Medium,
    title: String? = null,
    description: String? = null,
    icon: (@Composable () -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.result
    val spec = tokens.spec(size)
    val iconColor = tokens.iconColor(status)
    val hasTitle = !title.isNullOrEmpty()
    val hasDescription = !description.isNullOrEmpty()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                NativeResultTextProvider(tokens = tokens, fontSize = spec.fontSize) {
                    icon()
                }
            } else {
                NativeResultDefaultIcon(
                    status = status,
                    color = iconColor,
                    size = spec.iconSize,
                )
            }
        }

        if (hasTitle || hasDescription) {
            Spacer(modifier = Modifier.height(if (hasTitle) tokens.titleMarginTop else tokens.descriptionMarginTop))
            if (hasTitle) {
                Text(
                    text = title.orEmpty(),
                    color = tokens.titleTextColor,
                    fontSize = spec.titleFontSize,
                    lineHeight = tokens.lineHeight,
                    fontWeight = FontWeight(tokens.titleFontWeight),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (hasDescription) {
                if (hasTitle) Spacer(modifier = Modifier.height(tokens.descriptionMarginTop))
                Text(
                    text = description.orEmpty(),
                    color = tokens.textColor,
                    fontSize = spec.fontSize,
                    lineHeight = tokens.lineHeight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (content != null) {
            Spacer(modifier = Modifier.height(tokens.contentMarginTop))
            NativeResultTextProvider(tokens = tokens, fontSize = spec.fontSize) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    content()
                }
            }
        }

        if (footer != null) {
            Spacer(modifier = Modifier.height(tokens.footerMarginTop))
            NativeResultTextProvider(tokens = tokens, fontSize = spec.fontSize) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    footer()
                }
            }
        }
    }
}

@Composable
private fun NativeResultTextProvider(
    tokens: NativeResultTokens,
    fontSize: TextUnit,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.textColor,
                    fontSize = fontSize,
                    lineHeight = tokens.lineHeight,
                ),
            ),
        ) {
            content()
        }
    }
}

@Composable
private fun NativeResultDefaultIcon(
    status: NativeResultStatus,
    color: Color,
    size: Dp,
) {
    when (status) {
        NativeResultStatus.Info,
        NativeResultStatus.Success,
        NativeResultStatus.Warning,
        NativeResultStatus.Error -> Image(
            painter = painterResource(status.statusIconResource()),
            contentDescription = null,
            colorFilter = ColorFilter.tint(color),
            modifier = Modifier.size(size),
        )

        NativeResultStatus.Status403,
        NativeResultStatus.Status404,
        NativeResultStatus.Status418,
        NativeResultStatus.Status500 -> {
            Image(
                painter = painterResource(status.statusImageResource()),
                contentDescription = status.codeText(),
                modifier = Modifier.size(size),
            )
        }
    }
}

private fun NativeResultTokens.spec(size: NativeResultSize): NativeResultSizeSpec {
    return when (size) {
        NativeResultSize.Small -> NativeResultSizeSpec(titleFontSizeSmall, fontSizeSmall, iconSizeSmall)
        NativeResultSize.Medium -> NativeResultSizeSpec(titleFontSizeMedium, fontSizeMedium, iconSizeMedium)
        NativeResultSize.Large -> NativeResultSizeSpec(titleFontSizeLarge, fontSizeLarge, iconSizeLarge)
        NativeResultSize.Huge -> NativeResultSizeSpec(titleFontSizeHuge, fontSizeHuge, iconSizeHuge)
    }
}

private fun NativeResultTokens.iconColor(status: NativeResultStatus): Color {
    return when (status) {
        NativeResultStatus.Info -> iconColorInfo
        NativeResultStatus.Success -> iconColorSuccess
        NativeResultStatus.Warning -> iconColorWarning
        NativeResultStatus.Error -> iconColorError
        NativeResultStatus.Status403,
        NativeResultStatus.Status404,
        NativeResultStatus.Status418,
        NativeResultStatus.Status500 -> textColor
    }
}

private fun NativeResultStatus.statusIconResource(): DrawableResource {
    return when (this) {
        NativeResultStatus.Info -> Res.drawable.message_info
        NativeResultStatus.Success -> Res.drawable.message_success
        NativeResultStatus.Warning -> Res.drawable.message_warning
        NativeResultStatus.Error -> Res.drawable.message_error
        else -> Res.drawable.message_info
    }
}

private fun NativeResultStatus.statusImageResource(): DrawableResource {
    return when (this) {
        NativeResultStatus.Status403 -> Res.drawable.result_status_403
        NativeResultStatus.Status404 -> Res.drawable.result_status_404
        NativeResultStatus.Status418 -> Res.drawable.result_status_418
        NativeResultStatus.Status500 -> Res.drawable.result_status_500
        else -> Res.drawable.result_status_404
    }
}

private fun NativeResultStatus.codeText(): String {
    return when (this) {
        NativeResultStatus.Status403 -> "403"
        NativeResultStatus.Status404 -> "404"
        NativeResultStatus.Status418 -> "418"
        NativeResultStatus.Status500 -> "500"
        else -> ""
    }
}
