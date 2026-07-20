package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import xyz.labmem.compose.nativeui.theme.NativeGradientTextTokens
import xyz.labmem.compose.nativeui.theme.NativeGradientTextToneTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Gradient Text type. `Danger` is kept for Naive UI compatibility and resolves to the error tone.
 * @author ltty
 */
enum class NativeGradientTextType {
    Primary,
    Info,
    Success,
    Warning,
    Error,
    Danger,
}

/**
 * Gradient configuration for [NativeGradientText].
 *
 * [Linear] maps Naive UI's `{ from, to, deg }` object form. [Custom] is the Compose
 * replacement for arbitrary CSS gradient strings.
 * @author ltty
 */
@Immutable
sealed class NativeGradientTextGradient {
    @Immutable
    data class Linear(
        val from: Color,
        val to: Color,
        val degrees: Float = 0f,
    ) : NativeGradientTextGradient()

    @Immutable
    data class Custom(
        val brush: Brush,
    ) : NativeGradientTextGradient()
}

/**
 * String convenience overload. It mirrors Naive UI's `white-space: nowrap` by rendering
 * the text on a single non-wrapping line.
 */
@Composable
fun NativeGradientText(
    text: String,
    modifier: Modifier = Modifier,
    type: NativeGradientTextType = NativeGradientTextType.Primary,
    size: TextUnit = TextUnit.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    gradient: NativeGradientTextGradient? = null,
    color: NativeGradientTextGradient? = null,
    style: NativeGradientTextStyle = NativeGradientTextStyle(),
    interactions: NativeGradientTextInteractions = NativeGradientTextInteractions(),
) {
    NativeGradientText(
        modifier = modifier,
        type = type,
        size = size,
        fontSize = fontSize,
        gradient = gradient,
        color = color,
        style = style,
        interactions = interactions,
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
        )
    }
}

/**
 * Applies a gradient brush and strong font weight to the current [LocalTextStyle], then renders [content].
 */
@Composable
fun NativeGradientText(
    modifier: Modifier = Modifier,
    type: NativeGradientTextType = NativeGradientTextType.Primary,
    size: TextUnit = TextUnit.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    gradient: NativeGradientTextGradient? = null,
    color: NativeGradientTextGradient? = null,
    style: NativeGradientTextStyle = NativeGradientTextStyle(),
    interactions: NativeGradientTextInteractions = NativeGradientTextInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.gradientText
    val tone = nativeGradientTextTone(tokens, type)
    val brush = nativeGradientTextBrush(color ?: gradient, tone, tokens.rotateDegrees)
    val resolvedFontSize = when {
        size.isSpecified -> size
        fontSize.isSpecified -> fontSize
        else -> TextUnit.Unspecified
    }
    val textStyle = LocalTextStyle.current.merge(
        TextStyle(
            brush = brush,
            fontSize = resolvedFontSize,
            fontWeight = FontWeight(tokens.fontWeight),
        ),
    )
    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeGradientText",
        enabled = style != NativeGradientTextStyle() || interactions != NativeGradientTextInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeGradientTextPartState(
                state = nativeR6PartState(hovered, pressed),
                type = type,
                customGradient = color != null || gradient != null,
            )
        },
        commonState = NativeGradientTextPartState::state,
        style = { style.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "type" to nativeInspectionChoice(it.type),
                "customGradient" to nativeInspectionBoolean(it.customGradient),
            )
        },
    )
    Box(modifier = rootModifier) {
        ProvideTextStyle(textStyle) {
            content()
        }
    }
}

private fun nativeGradientTextTone(
    tokens: NativeGradientTextTokens,
    type: NativeGradientTextType,
): NativeGradientTextToneTokens {
    return when (type) {
        NativeGradientTextType.Primary -> tokens.primaryTone
        NativeGradientTextType.Info -> tokens.infoTone
        NativeGradientTextType.Success -> tokens.successTone
        NativeGradientTextType.Warning -> tokens.warningTone
        NativeGradientTextType.Error, NativeGradientTextType.Danger -> tokens.errorTone
    }
}

private fun nativeGradientTextBrush(
    gradient: NativeGradientTextGradient?,
    tone: NativeGradientTextToneTokens,
    defaultDegrees: Float,
): Brush {
    return when (gradient) {
        is NativeGradientTextGradient.Custom -> gradient.brush
        is NativeGradientTextGradient.Linear -> NativeGradientTextAngleBrush(
            from = gradient.from,
            to = gradient.to,
            degrees = gradient.degrees,
        )

        null -> NativeGradientTextAngleBrush(
            from = tone.colorStart,
            to = tone.colorEnd,
            degrees = defaultDegrees,
        )
    }
}

@Immutable
private data class NativeGradientTextAngleBrush(
    val from: Color,
    val to: Color,
    val degrees: Float,
) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        // CSS linear-gradient angles point to the color-line direction: 0deg is up, 90deg is right.
        val width = size.width.coerceAtLeast(1f)
        val height = size.height.coerceAtLeast(1f)
        val radians = degrees / 180f * PI.toFloat()
        val directionX = sin(radians)
        val directionY = -cos(radians)
        val distance = sqrt(width * width + height * height) / 2f
        val center = Offset(width / 2f, height / 2f)
        return LinearGradientShader(
            colors = listOf(from, to),
            from = Offset(center.x - directionX * distance, center.y - directionY * distance),
            to = Offset(center.x + directionX * distance, center.y + directionY * distance),
            tileMode = TileMode.Clamp,
        )
    }
}
