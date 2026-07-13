package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import xyz.labmem.compose.nativeui.theme.NativeStatisticTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

internal fun nativeStatisticLabelUsesText(label: String?): Boolean = label != null

@Composable
fun NativeStatistic(
    modifier: Modifier = Modifier,
    label: String? = null,
    value: Any? = null,
    tabularNums: Boolean = false,
    labelContent: (@Composable BoxScope.() -> Unit)? = null,
    prefix: (@Composable RowScope.() -> Unit)? = null,
    suffix: (@Composable RowScope.() -> Unit)? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.statistic
    Column(modifier = modifier) {
        if (label != null || labelContent != null) {
            NativeStatisticLabel(tokens = tokens) {
                if (nativeStatisticLabelUsesText(label)) {
                    Text(label.orEmpty())
                } else {
                    labelContent?.invoke(this)
                }
            }
        }
        NativeStatisticValueRow(tokens = tokens, tabularNums = tabularNums) {
            if (prefix != null) {
                NativeStatisticValuePart(
                    color = tokens.valuePrefixTextColor,
                    fontWeight = tokens.valueFontWeight,
                    style = NativeStatisticValueTextStyle(tokens, tabularNums),
                    modifier = Modifier.padding(end = tokens.prefixMarginEnd),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, content = prefix)
                }
            }
            NativeStatisticValuePart(
                color = tokens.valueTextColor,
                fontWeight = tokens.valueFontWeight,
                style = NativeStatisticValueTextStyle(tokens, tabularNums),
            ) {
                if (value != null) {
                    Text(value.toString())
                } else if (content != null) {
                    Box(content = content)
                }
            }
            if (suffix != null) {
                NativeStatisticValuePart(
                    color = tokens.valueSuffixTextColor,
                    fontWeight = tokens.valueFontWeight,
                    style = NativeStatisticValueTextStyle(tokens, tabularNums),
                    modifier = Modifier.padding(start = tokens.suffixMarginStart),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, content = suffix)
                }
            }
        }
    }
}

@Composable
private fun NativeStatisticLabel(
    tokens: NativeStatisticTokens,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides tokens.labelTextColor) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.labelTextColor,
                    fontSize = tokens.labelFontSize,
                    fontWeight = FontWeight(tokens.labelFontWeight),
                ),
            ),
        ) {
            Box(content = content)
        }
    }
}

@Composable
private fun NativeStatisticValueRow(
    tokens: NativeStatisticTokens,
    tabularNums: Boolean,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier.padding(top = tokens.valueMarginTop),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(NativeStatisticValueTextStyle(tokens, tabularNums)),
        ) {
            content()
        }
    }
}

@Composable
private fun NativeStatisticValuePart(
    color: Color,
    fontWeight: Int,
    style: TextStyle,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides color) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                style.copy(
                    color = color,
                    fontWeight = FontWeight(fontWeight),
                ),
            ),
        ) {
            Box(modifier = modifier, content = content)
        }
    }
}

private fun NativeStatisticValueTextStyle(
    tokens: NativeStatisticTokens,
    tabularNums: Boolean,
): TextStyle = TextStyle(
    fontSize = tokens.valueFontSize,
    fontWeight = FontWeight(tokens.valueFontWeight),
    fontFeatureSettings = if (tabularNums) "tnum" else null,
)
