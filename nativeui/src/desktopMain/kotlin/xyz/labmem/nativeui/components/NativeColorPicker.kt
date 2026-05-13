package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.awt.Color as AwtColor
import javax.swing.JColorChooser
import javax.swing.text.html.StyleSheet
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

private val NativeColorPickerEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeColorPickerEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeColorPickerPopupDurationMillis = 200
private val NativeColorPickerCssColorParser = StyleSheet()

enum class NativeColorPickerMode {
    Rgb,
    Hex,
    Hsl,
    Hsv,
}

enum class NativeColorPickerAction {
    Confirm,
    Clear,
}

enum class NativeColorPickerInternalAction {
    Undo,
    Redo,
}

enum class NativeColorPickerPlacement {
    TopStart,
    Top,
    TopEnd,
    RightStart,
    Right,
    RightEnd,
    BottomStart,
    Bottom,
    BottomEnd,
    LeftStart,
    Left,
    LeftEnd,
}

private fun nativeColorPickerTransformOrigin(placement: NativeColorPickerPlacement): TransformOrigin {
    return when (placement) {
        NativeColorPickerPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeColorPickerPlacement.Bottom -> TransformOrigin(0.5f, 0f)
        NativeColorPickerPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeColorPickerPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeColorPickerPlacement.Top -> TransformOrigin(0.5f, 1f)
        NativeColorPickerPlacement.TopEnd -> TransformOrigin(1f, 1f)
        NativeColorPickerPlacement.RightStart -> TransformOrigin(0f, 0f)
        NativeColorPickerPlacement.Right -> TransformOrigin(0f, 0.5f)
        NativeColorPickerPlacement.RightEnd -> TransformOrigin(0f, 1f)
        NativeColorPickerPlacement.LeftStart -> TransformOrigin(1f, 0f)
        NativeColorPickerPlacement.Left -> TransformOrigin(1f, 0.5f)
        NativeColorPickerPlacement.LeftEnd -> TransformOrigin(1f, 1f)
    }
}

@Composable
private fun CheckerboardBackground(
    modifier: Modifier = Modifier,
    block: Dp = 6.dp,
) {
    Canvas(modifier = modifier) {
        drawRect(Color.White)
        val blockSize = block.toPx().coerceAtLeast(2f)
        var y = 0f
        var row = 0
        while (y < size.height + blockSize) {
            var x = if (row % 2 == 0) 0f else blockSize
            while (x < size.width + blockSize) {
                drawRect(Color(0xFFDDDDDD), topLeft = Offset(x, y), size = Size(blockSize, blockSize))
                x += blockSize * 2
            }
            y += blockSize
            row += 1
        }
    }
}

@Composable
private fun NativeColorPalette(
    hsva: NativeHsva,
    showHandle: Boolean,
    onUpdateHsva: (NativeHsva) -> Unit,
    onCompleteHsva: (NativeHsva) -> Unit,
) {
    var paletteSize by remember { mutableStateOf(IntSize.Zero) }
    fun positionToHsva(offset: Offset): NativeHsva {
        val width = paletteSize.width.coerceAtLeast(1).toFloat()
        val height = paletteSize.height.coerceAtLeast(1).toFloat()
        return hsva.copy(
            s = clampPercent((offset.x.coerceIn(0f, width) / width) * 100f),
            v = clampPercent((1f - offset.y.coerceIn(0f, height) / height) * 100f),
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .onSizeChanged { paletteSize = it }
            .pointerHoverIcon(PointerIcon.Crosshair)
            .pointerInput(paletteSize) {
                detectTapGestures { offset ->
                    val next = positionToHsva(offset)
                    onUpdateHsva(next)
                    onCompleteHsva(next)
                }
            }
            .pointerInput(paletteSize) {
                var lastCommitted = hsva
                detectDragGestures(
                    onDragStart = { offset ->
                        val next = positionToHsva(offset)
                        lastCommitted = next
                        onUpdateHsva(next)
                    },
                    onDragEnd = {
                        onCompleteHsva(lastCommitted)
                    },
                    onDragCancel = {
                        onCompleteHsva(lastCommitted)
                    },
                ) { change, _ ->
                    val next = positionToHsva(change.position)
                    lastCommitted = next
                    onUpdateHsva(next)
                    change.consume()
                }
            }
            .clip(RoundedCornerShape(6.dp)),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.White, rgbaFromHsva(hsva.copy(s = 100f, v = 100f, a = 1f)).toComposeColor()),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black))),
        )
        if (showHandle) {
            BoxWithConstraints(modifier = Modifier.matchParentSize()) {
                val handleSize = 12.dp
                val offsetX = ((maxWidth * (hsva.s / 100f).coerceIn(0f, 1f)) - (handleSize / 2))
                    .coerceIn(0.dp, maxWidth - handleSize)
                val offsetY = ((maxHeight * (1f - (hsva.v / 100f).coerceIn(0f, 1f))) - (handleSize / 2))
                    .coerceIn(0.dp, maxHeight - handleSize)
                Box(
                    modifier = Modifier
                        .padding(start = offsetX, top = offsetY)
                        .size(handleSize)
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .border(1.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(2.dp)
                            .background(rgbaFromHsva(hsva).toComposeColor(), RoundedCornerShape(4.dp)),
                    )
                }
            }
        }
    }
}

@Stable
class NativeColorPickerController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null
    internal var clearAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
    fun clear() = clearAction?.invoke()
}

@Composable
fun rememberNativeColorPickerController(): NativeColorPickerController = remember { NativeColorPickerController() }

private data class NativeColorPickerPopupPositionProvider(
    val placement: NativeColorPickerPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val preferredHorizontal = when (placement) {
            NativeColorPickerPlacement.TopStart,
            NativeColorPickerPlacement.BottomStart -> anchorBounds.left
            NativeColorPickerPlacement.Top,
            NativeColorPickerPlacement.Bottom -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            NativeColorPickerPlacement.TopEnd,
            NativeColorPickerPlacement.BottomEnd -> anchorBounds.right - popupContentSize.width
            NativeColorPickerPlacement.RightStart,
            NativeColorPickerPlacement.Right,
            NativeColorPickerPlacement.RightEnd -> anchorBounds.right + gapPx
            NativeColorPickerPlacement.LeftStart,
            NativeColorPickerPlacement.Left,
            NativeColorPickerPlacement.LeftEnd -> anchorBounds.left - popupContentSize.width - gapPx
        }
        val preferredVertical = when (placement) {
            NativeColorPickerPlacement.TopStart,
            NativeColorPickerPlacement.Top,
            NativeColorPickerPlacement.TopEnd -> anchorBounds.top - popupContentSize.height - gapPx
            NativeColorPickerPlacement.BottomStart,
            NativeColorPickerPlacement.Bottom,
            NativeColorPickerPlacement.BottomEnd -> anchorBounds.bottom + gapPx
            NativeColorPickerPlacement.LeftStart,
            NativeColorPickerPlacement.RightStart -> anchorBounds.top
            NativeColorPickerPlacement.Left,
            NativeColorPickerPlacement.Right -> anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2
            NativeColorPickerPlacement.LeftEnd,
            NativeColorPickerPlacement.RightEnd -> anchorBounds.bottom - popupContentSize.height
        }
        val flippedVertical = when (placement) {
            NativeColorPickerPlacement.TopStart,
            NativeColorPickerPlacement.Top,
            NativeColorPickerPlacement.TopEnd -> anchorBounds.bottom + gapPx
            NativeColorPickerPlacement.BottomStart,
            NativeColorPickerPlacement.Bottom,
            NativeColorPickerPlacement.BottomEnd -> anchorBounds.top - popupContentSize.height - gapPx
            else -> preferredVertical
        }
        val flippedHorizontal = when (placement) {
            NativeColorPickerPlacement.LeftStart,
            NativeColorPickerPlacement.Left,
            NativeColorPickerPlacement.LeftEnd -> anchorBounds.right + gapPx
            NativeColorPickerPlacement.RightStart,
            NativeColorPickerPlacement.Right,
            NativeColorPickerPlacement.RightEnd -> anchorBounds.left - popupContentSize.width - gapPx
            else -> preferredHorizontal
        }
        val horizontalFits = preferredHorizontal >= marginPx &&
            preferredHorizontal + popupContentSize.width <= windowSize.width - marginPx
        val verticalFits = preferredVertical >= marginPx &&
            preferredVertical + popupContentSize.height <= windowSize.height - marginPx
        val horizontal = if (horizontalFits) preferredHorizontal else flippedHorizontal
        val vertical = if (verticalFits) preferredVertical else flippedVertical
        val maxX = (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
        val maxY = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
        return IntOffset(horizontal.coerceIn(marginPx, maxX), vertical.coerceIn(marginPx, maxY))
    }
}

private data class NativeRgba(
    val r: Int,
    val g: Int,
    val b: Int,
    val a: Float,
)

private data class NativeHsva(
    val h: Float,
    val s: Float,
    val v: Float,
    val a: Float,
)

private data class NativeHsla(
    val h: Float,
    val s: Float,
    val l: Float,
    val a: Float,
)

private data class NativeParsedColor(
    val mode: NativeColorPickerMode?,
    val rgba: NativeRgba?,
)

private fun clamp01(value: Float): Float = value.coerceIn(0f, 1f)
private fun clampPercent(value: Float): Float = value.coerceIn(0f, 100f)
private fun clampHue(value: Float): Float = when {
    value.isNaN() -> 0f
    value < 0f -> 0f
    value >= 360f -> 359f
    else -> value
}

private fun Float.toDisplayString(): String {
    val rounded = ((this * 100f).roundToInt() / 100f)
    val intValue = rounded.toInt()
    return if (rounded == intValue.toFloat()) intValue.toString() else rounded.toString().trimEnd('0').trimEnd('.')
}

private fun formatAlpha(alpha: Float): String = alpha.toDisplayString()

private fun parseColorMode(value: String?): NativeColorPickerMode? {
    if (value == null) return null
    val trimmed = value.trim().lowercase()
    return when {
        trimmed.startsWith("#") -> NativeColorPickerMode.Hex
        trimmed.startsWith("rgba(") || trimmed.startsWith("rgb(") -> NativeColorPickerMode.Rgb
        trimmed.startsWith("hsla(") || trimmed.startsWith("hsl(") -> NativeColorPickerMode.Hsl
        trimmed.startsWith("hsva(") || trimmed.startsWith("hsv(") -> NativeColorPickerMode.Hsv
        else -> null
    }
}

private fun parseHexColor(value: String): NativeRgba? {
    val raw = value.trim().removePrefix("#")
    val normalized = when (raw.length) {
        3 -> raw.map { "$it$it" }.joinToString("")
        4 -> raw.map { "$it$it" }.joinToString("")
        6, 8 -> raw
        else -> return null
    }
    return try {
        val r = normalized.substring(0, 2).toInt(16)
        val g = normalized.substring(2, 4).toInt(16)
        val b = normalized.substring(4, 6).toInt(16)
        val a = if (normalized.length >= 8) normalized.substring(6, 8).toInt(16) / 255f else 1f
        NativeRgba(r, g, b, a)
    } catch (_: Throwable) {
        null
    }
}

private fun parseRgbColor(value: String): NativeRgba? {
    val match = Regex("""^\s*rgba?\((.+)\)\s*$""", RegexOption.IGNORE_CASE).matchEntire(value) ?: return null
    val parts = match.groupValues[1].split(',').map { it.trim() }
    if (parts.size !in 3..4) return null
    val rgb = parts.take(3).map { it.toIntOrNull()?.coerceIn(0, 255) ?: return null }
    val alpha = parts.getOrNull(3)?.toFloatOrNull()?.let(::clamp01) ?: 1f
    return NativeRgba(rgb[0], rgb[1], rgb[2], alpha)
}

private fun parsePercent(text: String): Float? {
    if (!text.trim().endsWith("%")) return null
    return text.trim().removeSuffix("%").trim().toFloatOrNull()
}

private fun parseHslColor(value: String): NativeRgba? {
    val match = Regex("""^\s*hsla?\((.+)\)\s*$""", RegexOption.IGNORE_CASE).matchEntire(value) ?: return null
    val parts = match.groupValues[1].split(',').map { it.trim() }
    if (parts.size !in 3..4) return null
    val h = parts[0].toFloatOrNull() ?: return null
    val s = parsePercent(parts[1]) ?: return null
    val l = parsePercent(parts[2]) ?: return null
    val a = parts.getOrNull(3)?.toFloatOrNull()?.let(::clamp01) ?: 1f
    return rgbaFromHsla(NativeHsla(clampHue(h), clampPercent(s), clampPercent(l), a))
}

private fun parseHsvColor(value: String): NativeRgba? {
    val match = Regex("""^\s*hsva?\((.+)\)\s*$""", RegexOption.IGNORE_CASE).matchEntire(value) ?: return null
    val parts = match.groupValues[1].split(',').map { it.trim() }
    if (parts.size !in 3..4) return null
    val h = parts[0].toFloatOrNull() ?: return null
    val s = parsePercent(parts[1]) ?: return null
    val v = parsePercent(parts[2]) ?: return null
    val a = parts.getOrNull(3)?.toFloatOrNull()?.let(::clamp01) ?: 1f
    return rgbaFromHsva(NativeHsva(clampHue(h), clampPercent(s), clampPercent(v), a))
}

private fun parseColor(value: String?): NativeParsedColor {
    val mode = parseColorMode(value)
    val rgba = when (mode) {
        NativeColorPickerMode.Hex -> value?.let(::parseHexColor)
        NativeColorPickerMode.Rgb -> value?.let(::parseRgbColor)
        NativeColorPickerMode.Hsl -> value?.let(::parseHslColor)
        NativeColorPickerMode.Hsv -> value?.let(::parseHsvColor)
        null -> null
    }
    return NativeParsedColor(mode, rgba)
}

private fun rgbaToHsva(rgba: NativeRgba): NativeHsva {
    val r = rgba.r / 255f
    val g = rgba.g / 255f
    val b = rgba.b / 255f
    val max = max(r, max(g, b))
    val min = min(r, min(g, b))
    val delta = max - min
    val hue = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val sat = if (max == 0f) 0f else delta / max
    return NativeHsva(clampHue(hue), sat * 100f, max * 100f, clamp01(rgba.a))
}

private fun rgbaToHsla(rgba: NativeRgba): NativeHsla {
    val r = rgba.r / 255f
    val g = rgba.g / 255f
    val b = rgba.b / 255f
    val max = max(r, max(g, b))
    val min = min(r, min(g, b))
    val delta = max - min
    val light = (max + min) / 2f
    val sat = when {
        delta == 0f -> 0f
        else -> delta / (1f - abs(2f * light - 1f))
    }
    val hue = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    return NativeHsla(clampHue(hue), clampPercent(sat * 100f), clampPercent(light * 100f), clamp01(rgba.a))
}

private fun rgbaFromHsva(hsva: NativeHsva): NativeRgba {
    val c = (hsva.v / 100f) * (hsva.s / 100f)
    val x = c * (1 - abs((hsva.h / 60f) % 2 - 1))
    val m = (hsva.v / 100f) - c
    val (rp, gp, bp) = when {
        hsva.h < 60f -> Triple(c, x, 0f)
        hsva.h < 120f -> Triple(x, c, 0f)
        hsva.h < 180f -> Triple(0f, c, x)
        hsva.h < 240f -> Triple(0f, x, c)
        hsva.h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return NativeRgba(
        r = ((rp + m) * 255f).roundToInt().coerceIn(0, 255),
        g = ((gp + m) * 255f).roundToInt().coerceIn(0, 255),
        b = ((bp + m) * 255f).roundToInt().coerceIn(0, 255),
        a = clamp01(hsva.a),
    )
}

private fun rgbaFromHsla(hsla: NativeHsla): NativeRgba {
    val c = (1f - abs(2f * (hsla.l / 100f) - 1f)) * (hsla.s / 100f)
    val x = c * (1 - abs((hsla.h / 60f) % 2 - 1))
    val m = (hsla.l / 100f) - c / 2f
    val (rp, gp, bp) = when {
        hsla.h < 60f -> Triple(c, x, 0f)
        hsla.h < 120f -> Triple(x, c, 0f)
        hsla.h < 180f -> Triple(0f, c, x)
        hsla.h < 240f -> Triple(0f, x, c)
        hsla.h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return NativeRgba(
        r = ((rp + m) * 255f).roundToInt().coerceIn(0, 255),
        g = ((gp + m) * 255f).roundToInt().coerceIn(0, 255),
        b = ((bp + m) * 255f).roundToInt().coerceIn(0, 255),
        a = clamp01(hsla.a),
    )
}

private fun hexChannel(value: Int): String = value.coerceIn(0, 255).toString(16).padStart(2, '0').uppercase()
private fun colorUnitString(value: Int): String = value.coerceAtLeast(0).toString()
private fun alphaPercentString(alpha: Float): String = "${(alpha * 100f).toInt().coerceIn(0, 100)}%"

private fun formatColor(
    rgba: NativeRgba,
    mode: NativeColorPickerMode,
    showAlpha: Boolean,
): String {
    val effective = if (showAlpha) rgba else rgba.copy(a = 1f)
    return when (mode) {
        NativeColorPickerMode.Hex -> {
            val base = "#${hexChannel(effective.r)}${hexChannel(effective.g)}${hexChannel(effective.b)}"
            if (showAlpha) base + hexChannel((effective.a * 255f).roundToInt()) else base
        }
        NativeColorPickerMode.Rgb -> {
            if (showAlpha) {
                "rgba(${effective.r}, ${effective.g}, ${effective.b}, ${formatAlpha(effective.a)})"
            } else {
                "rgb(${effective.r}, ${effective.g}, ${effective.b})"
            }
        }
        NativeColorPickerMode.Hsl -> {
            val hsla = rgbaToHsla(effective)
            if (showAlpha) {
                "hsla(${hsla.h.roundToInt()}, ${hsla.s.roundToInt()}%, ${hsla.l.roundToInt()}%, ${formatAlpha(hsla.a)})"
            } else {
                "hsl(${hsla.h.roundToInt()}, ${hsla.s.roundToInt()}%, ${hsla.l.roundToInt()}%)"
            }
        }
        NativeColorPickerMode.Hsv -> {
            val hsva = rgbaToHsva(effective)
            if (showAlpha) {
                "hsva(${hsva.h.roundToInt()}, ${hsva.s.roundToInt()}%, ${hsva.v.roundToInt()}%, ${formatAlpha(hsva.a)})"
            } else {
                "hsv(${hsva.h.roundToInt()}, ${hsva.s.roundToInt()}%, ${hsva.v.roundToInt()}%)"
            }
        }
    }
}

private fun deriveDefaultColor(
    modes: List<NativeColorPickerMode>,
    showAlpha: Boolean,
): String {
    return formatColor(
        NativeRgba(0, 0, 0, 1f),
        modes.firstOrNull() ?: NativeColorPickerMode.Rgb,
        showAlpha,
    )
}

private fun parseCssNamedColor(value: String): NativeRgba? {
    val trimmed = value.trim().lowercase()
    if (trimmed == "transparent") return NativeRgba(0, 0, 0, 0f)
    val awtColor = NativeColorPickerCssColorParser.stringToColor(trimmed) ?: return null
    return NativeRgba(awtColor.red, awtColor.green, awtColor.blue, 1f)
}

private fun swatchColorRgba(color: String): NativeRgba {
    return parseColor(color).rgba
        ?: parseCssNamedColor(color)
        ?: NativeRgba(0, 0, 0, 1f)
}

private fun convertSwatchColorToMode(
    color: String,
    mode: NativeColorPickerMode,
    showAlpha: Boolean,
): String {
    val parsed = parseColor(color)
    if (parsed.rgba != null && parsed.mode == mode) return color
    val rgba = parsed.rgba ?: parseCssNamedColor(color) ?: NativeRgba(0, 0, 0, 1f)
    return formatColor(rgba, mode, showAlpha)
}

private fun NativeRgba.toComposeColor(): Color {
    return Color(r / 255f, g / 255f, b / 255f, a)
}

private fun calculateContrastTextColor(rgba: NativeRgba): Color {
    fun luminance(channel: Int): Float {
        val normalized = channel / 255f
        return if (normalized <= 0.03928f) normalized / 12.92f else (((normalized + 0.055f) / 1.055f).toDouble().pow(2.4)).toFloat()
    }
    val alpha = rgba.a
    val blendedR = (rgba.r * alpha + 255 * (1 - alpha)).roundToInt()
    val blendedG = (rgba.g * alpha + 255 * (1 - alpha)).roundToInt()
    val blendedB = (rgba.b * alpha + 255 * (1 - alpha)).roundToInt()
    val l1 = 0.2126f * luminance(blendedR) + 0.7152f * luminance(blendedG) + 0.0722f * luminance(blendedB)
    val l2 = 1f
    val contrast = (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
    return if (contrast >= 4.5f) Color.White else Color.Black
}

@Composable
fun NativeColorPicker(
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    onUpdateValue: ((String?) -> Unit)? = null,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    modes: List<NativeColorPickerMode> = listOf(
        NativeColorPickerMode.Rgb,
        NativeColorPickerMode.Hex,
        NativeColorPickerMode.Hsl,
    ),
    placement: NativeColorPickerPlacement = NativeColorPickerPlacement.BottomStart,
    showAlpha: Boolean = true,
    showPreview: Boolean = false,
    swatches: List<String>? = null,
    disabled: Boolean? = null,
    actions: List<NativeColorPickerAction>? = null,
    internalActions: List<NativeColorPickerInternalAction>? = null,
    size: NativeSize? = null,
    renderLabel: (@Composable (String?) -> Unit)? = null,
    label: (@Composable (String?) -> Unit)? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
    trigger: (@Composable (value: String?, onClick: (() -> Unit)?) -> Unit)? = null,
    onComplete: ((String) -> Unit)? = null,
    onConfirm: ((String?) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    controller: NativeColorPickerController? = null,
) {
    NativeColorPickerImpl(
        value = value,
        onValueCommit = {
            onValueChange(it)
            onUpdateValue?.invoke(it)
        },
        modifier = modifier,
        show = show,
        defaultShow = defaultShow,
        modes = modes,
        placement = placement,
        showAlpha = showAlpha,
        showPreview = showPreview,
        swatches = swatches,
        disabled = disabled,
        actions = actions,
        internalActions = internalActions,
        size = size,
        renderLabel = renderLabel,
        label = label,
        action = action,
        trigger = trigger,
        onComplete = onComplete,
        onConfirm = onConfirm,
        onClear = onClear,
        onUpdateShow = onUpdateShow,
        controller = controller,
    )
}

@Composable
fun NativeColorPicker(
    modifier: Modifier = Modifier,
    defaultValue: String? = null,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    modes: List<NativeColorPickerMode> = listOf(
        NativeColorPickerMode.Rgb,
        NativeColorPickerMode.Hex,
        NativeColorPickerMode.Hsl,
    ),
    placement: NativeColorPickerPlacement = NativeColorPickerPlacement.BottomStart,
    showAlpha: Boolean = true,
    showPreview: Boolean = false,
    swatches: List<String>? = null,
    disabled: Boolean? = null,
    actions: List<NativeColorPickerAction>? = null,
    internalActions: List<NativeColorPickerInternalAction>? = null,
    size: NativeSize? = null,
    renderLabel: (@Composable (String?) -> Unit)? = null,
    label: (@Composable (String?) -> Unit)? = null,
    action: (@Composable ColumnScope.() -> Unit)? = null,
    trigger: (@Composable (value: String?, onClick: (() -> Unit)?) -> Unit)? = null,
    onComplete: ((String) -> Unit)? = null,
    onConfirm: ((String?) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onUpdateValue: ((String?) -> Unit)? = null,
    controller: NativeColorPickerController? = null,
) {
    var uncontrolledValue: String? by remember(defaultValue, modes, showAlpha) {
        mutableStateOf(defaultValue ?: deriveDefaultColor(modes, showAlpha))
    }
    NativeColorPickerImpl(
        value = uncontrolledValue,
        onValueCommit = {
            uncontrolledValue = it
            onUpdateValue?.invoke(it)
        },
        modifier = modifier,
        show = show,
        defaultShow = defaultShow,
        modes = modes,
        placement = placement,
        showAlpha = showAlpha,
        showPreview = showPreview,
        swatches = swatches,
        disabled = disabled,
        actions = actions,
        internalActions = internalActions,
        size = size,
        renderLabel = renderLabel,
        label = label,
        action = action,
        trigger = trigger,
        onComplete = onComplete,
        onConfirm = onConfirm,
        onClear = onClear,
        onUpdateShow = onUpdateShow,
        controller = controller,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeColorPickerImpl(
    value: String?,
    onValueCommit: (String?) -> Unit,
    modifier: Modifier,
    show: Boolean?,
    defaultShow: Boolean,
    modes: List<NativeColorPickerMode>,
    placement: NativeColorPickerPlacement,
    showAlpha: Boolean,
    showPreview: Boolean,
    swatches: List<String>?,
    disabled: Boolean?,
    actions: List<NativeColorPickerAction>?,
    internalActions: List<NativeColorPickerInternalAction>?,
    size: NativeSize?,
    renderLabel: (@Composable (String?) -> Unit)?,
    label: (@Composable (String?) -> Unit)?,
    action: (@Composable ColumnScope.() -> Unit)?,
    trigger: (@Composable (value: String?, onClick: (() -> Unit)?) -> Unit)?,
    onComplete: ((String) -> Unit)?,
    onConfirm: ((String?) -> Unit)?,
    onClear: (() -> Unit)?,
    onUpdateShow: ((Boolean) -> Unit)?,
    controller: NativeColorPickerController?,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val locale = NativeThemeDefaults.locale
    val colorPickerDefaults = NativeThemeDefaults.componentDefaults.colorPicker
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = colorPickerDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val popupProvider = remember(placement) { NativeColorPickerPopupPositionProvider(placement, gapPx = 6, marginPx = 8) }
    var internalShow by remember { mutableStateOf(defaultShow) }
    val mergedShow = show ?: internalShow
    val parsed = remember(value) { parseColor(value) }
    val currentRgba = parsed.rgba
    val fallbackRgba = currentRgba ?: NativeRgba(0, 0, 0, 1f)
    val currentHsva = remember(currentRgba) { currentRgba?.let(::rgbaToHsva) }
    var displayedMode by remember(modes) {
        mutableStateOf(parsed.mode?.takeIf { it in modes } ?: modes.firstOrNull() ?: NativeColorPickerMode.Rgb)
    }
    var popupMounted by remember { mutableStateOf(defaultShow) }
    val undoStack = remember { mutableStateListOf<String?>(value) }
    var undoIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(parsed.mode, modes) {
        val parsedMode = parsed.mode
        if (parsedMode != null && parsedMode in modes) {
            displayedMode = parsedMode
        } else if (displayedMode !in modes) {
            displayedMode = modes.firstOrNull() ?: NativeColorPickerMode.Rgb
        }
    }

    fun updateShow(next: Boolean) {
        if (show == null) internalShow = next
        onUpdateShow?.invoke(next)
        if (next) popupMounted = true
        if (next) {
            undoStack.clear()
            undoStack += value
            undoIndex = 0
        }
    }

    fun commitValue(next: String?, pushStack: Boolean = false) {
        onValueCommit(next)
        formFieldState.triggerChange()
        formFieldState.triggerInput()
        if (pushStack) {
            if (undoStack.isEmpty() || undoStack.lastOrNull() != next) {
                while (undoStack.size > undoIndex + 1) undoStack.removeLast()
                undoStack += next
                undoIndex = undoStack.lastIndex
            }
        }
    }

    fun completeValue(next: String?) {
        commitValue(next, pushStack = true)
        next?.let { onComplete?.invoke(it) }
    }

    fun updateFromRgba(next: NativeRgba, pushStack: Boolean = false) {
        val formatted = formatColor(next, displayedMode, showAlpha)
        if (pushStack) completeValue(formatted) else commitValue(formatted, pushStack = false)
    }

    fun updateDisplayedMode() {
        if (modes.size <= 1) return
        val currentIndex = modes.indexOf(displayedMode).takeIf { it >= 0 } ?: 0
        displayedMode = modes[(currentIndex + 1) % modes.size]
    }

    fun openNativeChooser() {
        val awtInitial = AwtColor(fallbackRgba.r, fallbackRgba.g, fallbackRgba.b)
        val selected = JColorChooser.showDialog(null, locale.colorPickerNativeChooserTitle, awtInitial) ?: return
        val next = NativeRgba(selected.red, selected.green, selected.blue, if (showAlpha) fallbackRgba.a else 1f)
        completeValue(formatColor(next, displayedMode, showAlpha))
    }

    fun clearValue() {
        commitValue(null, pushStack = true)
        onClear?.invoke()
        updateShow(false)
    }

    controller?.focusAction = { focusRequester.requestFocus() }
    controller?.blurAction = { updateShow(false) }
    controller?.openAction = { if (!resolvedDisabled) updateShow(true) }
    controller?.closeAction = { updateShow(false) }
    controller?.clearAction = { clearValue() }

    LaunchedEffect(mergedShow) {
        if (mergedShow) popupMounted = true
    }

    val shouldRenderPopup = popupMounted || mergedShow

    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> palette.border
            focused -> palette.primary
            hovered -> palette.borderHover
            else -> palette.border
        },
        animationSpec = tween(motion.durationMid, easing = NativeColorPickerEaseOut),
        label = "nativeColorPickerBorder",
    )

    val triggerShape = RoundedCornerShape(metrics.radiusSmall)
    val triggerHeight = when (resolvedSize) {
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Large -> metrics.heightLarge
        else -> metrics.heightMedium
    }
    val popupProgress by animateFloatAsState(
        targetValue = if (mergedShow) 1f else 0f,
        animationSpec = tween(
            NativeColorPickerPopupDurationMillis,
            easing = if (mergedShow) NativeColorPickerEaseOut else NativeColorPickerEaseIn,
        ),
        finishedListener = { progress ->
            if (progress == 0f && !mergedShow) popupMounted = false
        },
        label = "nativeColorPickerPopupProgress",
    )
    val popupScale = 0.9f + 0.1f * popupProgress

    val onTriggerClick = if (resolvedDisabled) null else {
        {
            updateShow(true)
        }
    }

    Box(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable(enabled = !resolvedDisabled, interactionSource = interactionSource)
            .pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
            .onPointerEvent(PointerEventType.Enter) {}
    ) {
        if (trigger != null) {
            trigger(value, onTriggerClick)
        } else {
            NativeColorPickerTrigger(
                value = value,
                rgba = parsed.rgba,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(triggerHeight)
                    .border(1.dp, borderColor, triggerShape)
                    .clip(triggerShape)
                    .clickable(
                        enabled = !resolvedDisabled,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onTriggerClick?.invoke() },
                    ),
                disabled = resolvedDisabled,
                label = label ?: renderLabel,
            )
        }

        if (shouldRenderPopup) {
            val popupShape = RoundedCornerShape(metrics.radiusMedium)
            val popupOrigin = nativeColorPickerTransformOrigin(placement)
            Popup(
                popupPositionProvider = popupProvider,
                onDismissRequest = { updateShow(false) },
                properties = PopupProperties(focusable = true),
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        alpha = popupProgress
                        scaleX = popupScale
                        scaleY = popupScale
                        transformOrigin = popupOrigin
                        shape = popupShape
                        clip = false
                        shadowElevation = 8.dp.toPx()
                    },
                ) {
                    NativeColorPickerPanel(
                        value = value,
                        rgba = currentRgba,
                        hsva = currentHsva,
                        displayedMode = displayedMode,
                        modes = modes,
                        showAlpha = showAlpha,
                        showPreview = showPreview,
                        swatches = swatches,
                        actions = actions,
                        internalActions = internalActions,
                        action = action,
                        onRequestModeChange = ::updateDisplayedMode,
                        onUpdateRgba = { next -> updateFromRgba(next, pushStack = false) },
                        onCompleteRgba = { next -> completeValue(formatColor(next, displayedMode, showAlpha)) },
                        onSelectSwatch = { swatch ->
                            completeValue(convertSwatchColorToMode(swatch, displayedMode, showAlpha))
                        },
                        onPreviewPick = ::openNativeChooser,
                        onClear = ::clearValue,
                        onConfirm = {
                            onConfirm?.invoke(value)
                            updateShow(false)
                        },
                        undoable = undoIndex > 0,
                        redoable = undoIndex < undoStack.lastIndex,
                        onUndo = {
                            if (undoIndex <= 0) return@NativeColorPickerPanel
                            undoIndex -= 1
                            val next = undoStack[undoIndex]
                            commitValue(next, pushStack = false)
                        },
                        onRedo = {
                            if (undoIndex >= undoStack.lastIndex) return@NativeColorPickerPanel
                            undoIndex += 1
                            val next = undoStack[undoIndex]
                            commitValue(next, pushStack = false)
                        },
                    )
                }
            }
        } 
    }
}

@Composable
private fun NativeColorPickerTrigger(
    value: String?,
    rgba: NativeRgba?,
    modifier: Modifier,
    disabled: Boolean,
    label: (@Composable (String?) -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val fillShape = RoundedCornerShape(metrics.radiusSmall)
    Box(modifier = modifier.background(if (disabled) palette.cardAlt else palette.card)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(4.dp)
                .clip(fillShape),
        ) {
            CheckerboardBackground(modifier = Modifier.matchParentSize(), block = 4.dp)
            rgba?.let {
                Box(modifier = Modifier.matchParentSize().background(it.toComposeColor()))
            }
            if (value != null && rgba != null) {
                Box(modifier = Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                    val textColor = calculateContrastTextColor(rgba)
                    if (label != null) {
                        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                            CompositionLocalTextColor(textColor) { label(value) }
                        }
                    } else {
                        Text(
                            text = value,
                            color = textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompositionLocalTextColor(
    color: Color,
    content: @Composable () -> Unit,
) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides color,
        content = content,
    )
}

@Composable
private fun NativeColorPickerPanel(
    value: String?,
    rgba: NativeRgba?,
    hsva: NativeHsva?,
    displayedMode: NativeColorPickerMode,
    modes: List<NativeColorPickerMode>,
    showAlpha: Boolean,
    showPreview: Boolean,
    swatches: List<String>?,
    actions: List<NativeColorPickerAction>?,
    internalActions: List<NativeColorPickerInternalAction>?,
    action: (@Composable ColumnScope.() -> Unit)?,
    onRequestModeChange: () -> Unit,
    onUpdateRgba: (NativeRgba) -> Unit,
    onCompleteRgba: (NativeRgba) -> Unit,
    onSelectSwatch: (String) -> Unit,
    onPreviewPick: () -> Unit,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    undoable: Boolean,
    redoable: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
) {
    var draftHsva by remember { mutableStateOf(hsva ?: NativeHsva(0f, 0f, 0f, 1f)) }
    var gestureActive by remember { mutableStateOf(false) }
    var skipNextHsvaSync by remember { mutableStateOf(false) }
    LaunchedEffect(skipNextHsvaSync) {
        if (skipNextHsvaSync) {
            withFrameNanos { }
            skipNextHsvaSync = false
        }
    }
    LaunchedEffect(hsva) {
        when {
            skipNextHsvaSync -> skipNextHsvaSync = false
            !gestureActive && hsva != null -> draftHsva = hsva
        }
    }
    LaunchedEffect(value) {
        if (value == null && !gestureActive) {
            skipNextHsvaSync = false
            hsva?.let {
                draftHsva = it
            }
        }
    }
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val displayedHsva = draftHsva
    val displayedRgba = rgbaFromHsva(displayedHsva)
    val hasValue = rgba != null || gestureActive
    Column(
        modifier = Modifier
            .width(240.dp)
            .background(palette.card, shape)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeColorPalette(
                hsva = displayedHsva,
                showHandle = hasValue,
                onUpdateHsva = {
                    gestureActive = true
                    draftHsva = it
                    onUpdateRgba(rgbaFromHsva(it))
                },
                onCompleteHsva = {
                    draftHsva = it
                    skipNextHsvaSync = true
                    gestureActive = false
                    onCompleteRgba(rgbaFromHsva(it))
                },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NativeHueSlider(
                        hue = displayedHsva.h,
                        onUpdateHue = { hue ->
                            val next = displayedHsva.copy(h = hue)
                            draftHsva = next
                            if (hasValue) {
                                gestureActive = true
                                onUpdateRgba(rgbaFromHsva(next))
                            }
                        },
                        onCompleteHue = { hue ->
                            val next = displayedHsva.copy(h = hue)
                            draftHsva = next
                            if (hasValue) {
                                skipNextHsvaSync = true
                                gestureActive = false
                                onCompleteRgba(rgbaFromHsva(next))
                            }
                        },
                    )
                    if (showAlpha) {
                        NativeAlphaSlider(
                            rgba = displayedRgba,
                            alpha = displayedHsva.a,
                            enabled = hasValue,
                            onUpdateAlpha = { alpha ->
                                val next = displayedHsva.copy(a = alpha)
                                gestureActive = true
                                draftHsva = next
                                onUpdateRgba(rgbaFromHsva(next))
                            },
                            onCompleteAlpha = { alpha ->
                                val next = displayedHsva.copy(a = alpha)
                                draftHsva = next
                                skipNextHsvaSync = true
                                gestureActive = false
                                onCompleteRgba(rgbaFromHsva(next))
                            },
                        )
                    }
                }
                if (showPreview) {
                    NativeColorPreview(rgba = displayedRgba, onClick = onPreviewPick)
                }
            }
            NativeColorInput(
                mode = displayedMode,
                modes = modes,
                showAlpha = showAlpha,
                value = value,
                rgba = rgba,
                onRequestModeChange = onRequestModeChange,
                onCommitValue = { next ->
                    val parsed = parseColor(next)
                    val nextRgba = parsed.rgba ?: return@NativeColorInput
                    gestureActive = false
                    draftHsva = rgbaToHsva(nextRgba)
                    onCompleteRgba(nextRgba)
                },
            )
            if (!swatches.isNullOrEmpty()) {
                NativeColorSwatches(swatches = swatches, onSelect = onSelectSwatch)
            }
        }
        if (!actions.isNullOrEmpty()) {
            NativeColorPickerActions(
                clearEnabled = value != null,
                actions = actions,
                onClear = onClear,
                onConfirm = onConfirm,
            )
        }
        if (action != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .nativeColorPickerActionDivider()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                content = action,
            )
        } else if (!internalActions.isNullOrEmpty()) {
            NativeColorPickerInternalActions(
                actions = internalActions,
                undoable = undoable,
                redoable = redoable,
                onUndo = onUndo,
                onRedo = onRedo,
            )
        }
    }
}

@Composable
private fun NativeHueSlider(
    hue: Float,
    onUpdateHue: (Float) -> Unit,
    onCompleteHue: (Float) -> Unit,
) {
    var sliderSize by remember { mutableStateOf(IntSize.Zero) }
    val handleColor = rgbaFromHsva(NativeHsva(hue, 100f, 100f, 1f)).toComposeColor()
    fun positionToHue(x: Float): Float {
        val width = sliderSize.width.coerceAtLeast(1).toFloat()
        return clampHue((x.coerceIn(0f, width) / width) * 359f)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Red,
                        Color.Yellow,
                        Color.Green,
                        Color.Cyan,
                        Color.Blue,
                        Color.Magenta,
                        Color.Red,
                    ),
                ),
            )
            .onSizeChanged { sliderSize = it }
            .pointerHoverIcon(PointerIcon.Hand)
            .pointerInput(sliderSize) {
                detectTapGestures { offset ->
                    val next = positionToHue(offset.x)
                    onUpdateHue(next)
                    onCompleteHue(next)
                }
            }
            .pointerInput(sliderSize) {
                var lastHue = hue
                detectDragGestures(
                    onDragStart = { offset ->
                        val next = positionToHue(offset.x)
                        lastHue = next
                        onUpdateHue(next)
                    },
                    onDragEnd = { onCompleteHue(lastHue) },
                    onDragCancel = { onCompleteHue(lastHue) },
                ) { change, _ ->
                    val next = positionToHue(change.position.x)
                    lastHue = next
                    onUpdateHue(next)
                    change.consume()
                }
            },
    ) {
        CheckerboardOverlayShadow()
        ColorSliderHandle(
            fraction = (hue / 359f).coerceIn(0f, 1f),
            color = handleColor,
        )
    }
}

@Composable
private fun NativeAlphaSlider(
    rgba: NativeRgba,
    alpha: Float,
    enabled: Boolean,
    onUpdateAlpha: (Float) -> Unit,
    onCompleteAlpha: (Float) -> Unit,
) {
    var sliderSize by remember { mutableStateOf(IntSize.Zero) }
    fun positionToAlpha(x: Float): Float {
        val width = sliderSize.width.coerceAtLeast(1).toFloat()
        return clamp01(x.coerceIn(0f, width) / width)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .onSizeChanged { sliderSize = it }
            .pointerHoverIcon(nativeClickablePointerIcon(enabled))
            .pointerInput(sliderSize, enabled) {
                detectTapGestures { offset ->
                    if (!enabled) return@detectTapGestures
                    val next = positionToAlpha(offset.x)
                    onUpdateAlpha(next)
                    onCompleteAlpha(next)
                }
            }
            .pointerInput(sliderSize, enabled) {
                var lastAlpha = alpha
                detectDragGestures(
                    onDragStart = { offset ->
                        if (enabled) {
                            val next = positionToAlpha(offset.x)
                            lastAlpha = next
                            onUpdateAlpha(next)
                        }
                    },
                    onDragEnd = { if (enabled) onCompleteAlpha(lastAlpha) },
                    onDragCancel = { if (enabled) onCompleteAlpha(lastAlpha) },
                ) { change, _ ->
                    if (!enabled) return@detectDragGestures
                    val next = positionToAlpha(change.position.x)
                    lastAlpha = next
                    onUpdateAlpha(next)
                    change.consume()
                }
            },
    ) {
        CheckerboardBackground(modifier = Modifier.matchParentSize())
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            rgba.copy(a = 0f).toComposeColor(),
                            rgba.copy(a = 1f).toComposeColor(),
                        ),
                    ),
                ),
        )
        CheckerboardOverlayShadow()
        if (enabled) {
            ColorSliderHandle(
                fraction = alpha.coerceIn(0f, 1f),
                color = rgba.copy(a = alpha).toComposeColor(),
            )
        }
    }
}

@Composable
private fun CheckerboardOverlayShadow() {
    Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
        drawRect(Color.Transparent)
        drawRect(
            color = Color.Black.copy(alpha = 0.08f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f),
        )
    }
}

@Composable
private fun ColorSliderHandle(
    fraction: Float,
    color: Color,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp),
    ) {
        val handleSize = 12.dp
        val offsetX = ((maxWidth * fraction.coerceIn(0f, 1f)) - (handleSize / 2))
            .coerceIn(0.dp, maxWidth - handleSize)
        Box(
            modifier = Modifier
                .padding(start = offsetX)
                .size(handleSize)
                .background(Color.White, RoundedCornerShape(6.dp))
                .border(1.dp, Color.Black.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(2.dp)
                    .background(color, RoundedCornerShape(4.dp)),
            )
        }
    }
}

@Composable
private fun NativeColorPreview(
    rgba: NativeRgba,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick),
    ) {
        CheckerboardBackground(modifier = Modifier.matchParentSize())
        Box(modifier = Modifier.matchParentSize().background(rgba.toComposeColor()))
    }
}

@Composable
private fun NativeColorInput(
    mode: NativeColorPickerMode,
    modes: List<NativeColorPickerMode>,
    showAlpha: Boolean,
    value: String?,
    rgba: NativeRgba?,
    onRequestModeChange: () -> Unit,
    onCommitValue: (String) -> Unit,
) {
    val units = remember(mode, showAlpha, rgba, value) {
        if (rgba == null) {
            return@remember when (mode) {
                NativeColorPickerMode.Hex -> listOf("HEX" to "")
                NativeColorPickerMode.Rgb -> buildList {
                    add("R" to "")
                    add("G" to "")
                    add("B" to "")
                    if (showAlpha) add("A" to "")
                }
                NativeColorPickerMode.Hsl -> buildList {
                    add("H" to "")
                    add("S" to "")
                    add("L" to "")
                    if (showAlpha) add("A" to "")
                }
                NativeColorPickerMode.Hsv -> buildList {
                    add("H" to "")
                    add("S" to "")
                    add("V" to "")
                    if (showAlpha) add("A" to "")
                }
            }
        }
        when (mode) {
            NativeColorPickerMode.Hex -> listOf("HEX" to formatColor(rgba, NativeColorPickerMode.Hex, showAlpha))
            NativeColorPickerMode.Rgb -> buildList {
                add("R" to colorUnitString(rgba.r))
                add("G" to colorUnitString(rgba.g))
                add("B" to colorUnitString(rgba.b))
                if (showAlpha) add("A" to alphaPercentString(rgba.a))
            }
            NativeColorPickerMode.Hsl -> {
                val hsla = rgbaToHsla(rgba)
                buildList {
                    add("H" to colorUnitString(hsla.h.roundToInt()))
                    add("S" to colorUnitString(hsla.s.roundToInt()))
                    add("L" to colorUnitString(hsla.l.roundToInt()))
                    if (showAlpha) add("A" to alphaPercentString(hsla.a))
                }
            }
            NativeColorPickerMode.Hsv -> {
                val hsva = rgbaToHsva(rgba)
                buildList {
                    add("H" to colorUnitString(hsva.h.roundToInt()))
                    add("S" to colorUnitString(hsva.s.roundToInt()))
                    add("V" to colorUnitString(hsva.v.roundToInt()))
                    if (showAlpha) add("A" to alphaPercentString(hsva.a))
                }
            }
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = mode.name.uppercase() + if (showAlpha) "A" else "",
            modifier = Modifier
                .width(72.dp)
                .pointerHoverIcon(nativeClickablePointerIcon(modes.size > 1))
                .clickable(enabled = modes.size > 1, onClick = onRequestModeChange),
            color = NativeThemeDefaults.palette.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Row(modifier = Modifier.width(144.dp), horizontalArrangement = Arrangement.spacedBy((-1).dp)) {
            val inputWidths = nativeColorInputUnitWidths(units.map { it.first })
            units.forEach { (label, unitValue) ->
                NativeColorInputUnit(
                    modifier = Modifier.width(inputWidths[label] ?: 36.dp),
                    label = label,
                    initialValue = unitValue,
                    onCommit = { text ->
                        val formatted = buildColorFromUnitInput(
                            mode = mode,
                            showAlpha = showAlpha,
                            current = rgba ?: NativeRgba(0, 0, 0, 1f),
                            label = label,
                            text = text,
                        ) ?: return@NativeColorInputUnit
                        onCommitValue(formatted)
                    },
                )
            }
        }
    }
}

private fun nativeColorInputUnitWidths(labels: List<String>): Map<String, Dp> {
    if (labels.size == 1 && labels.firstOrNull() == "HEX") return mapOf("HEX" to 144.dp)
    val alphaWidth = if ("A" in labels) 48.dp else 0.dp
    val colorCount = labels.count { it != "A" }.coerceAtLeast(1)
    val colorWidth = ((144 - alphaWidth.value.toInt()) / colorCount).dp
    return labels.associateWith { label -> if (label == "A") alphaWidth else colorWidth }
}

@Composable
private fun NativeColorInputUnit(
    label: String,
    initialValue: String,
    onCommit: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember(label, initialValue) { mutableStateOf(initialValue) }
    NativeFormIsolatedContent {
        NativeTextField(
            value = draft,
            onValueChange = { draft = it },
            modifier = modifier,
            placeholder = label,
            size = NativeSize.Small,
            textAlign = TextAlign.Center,
            contentHorizontalPadding = 4.dp,
            onBlur = {
                onCommit(draft)
                draft = initialValue
            },
            onEnter = {
                onCommit(draft)
                draft = initialValue
            },
        )
    }
}

private fun buildColorFromUnitInput(
    mode: NativeColorPickerMode,
    showAlpha: Boolean,
    current: NativeRgba,
    label: String,
    text: String,
): String? {
    return when (mode) {
        NativeColorPickerMode.Hex -> {
            val next = if (text.startsWith("#")) text else "#$text"
            parseHexColor(next)?.let { formatColor(it, NativeColorPickerMode.Hex, showAlpha) }
        }
        NativeColorPickerMode.Rgb -> {
            var r = current.r
            var g = current.g
            var b = current.b
            var a = current.a
            when (label) {
                "R" -> r = normalizeColorUnitInput(text, 0, 255) ?: return null
                "G" -> g = normalizeColorUnitInput(text, 0, 255) ?: return null
                "B" -> b = normalizeColorUnitInput(text, 0, 255) ?: return null
                "A" -> a = normalizeAlphaUnitInput(text) ?: return null
            }
            formatColor(NativeRgba(r, g, b, a), NativeColorPickerMode.Rgb, showAlpha)
        }
        NativeColorPickerMode.Hsl -> {
            val hsla = rgbaToHsla(current)
            val h = if (label == "H") normalizeColorUnitInput(text, 0, 360) ?: return null else hsla.h.roundToInt()
            val s = if (label == "S") normalizeColorUnitInput(text, 0, 100) ?: return null else hsla.s.roundToInt()
            val l = if (label == "L") normalizeColorUnitInput(text, 0, 100) ?: return null else hsla.l.roundToInt()
            val a = if (label == "A") normalizeAlphaUnitInput(text) ?: return null else hsla.a
            parseColor("hsla($h, ${s}%, ${l}%, ${formatAlpha(a)})").rgba?.let { formatColor(it, NativeColorPickerMode.Hsl, showAlpha) }
        }
        NativeColorPickerMode.Hsv -> {
            val hsva = rgbaToHsva(current)
            val h = if (label == "H") normalizeColorUnitInput(text, 0, 360) ?: return null else hsva.h.roundToInt()
            val s = if (label == "S") normalizeColorUnitInput(text, 0, 100) ?: return null else hsva.s.roundToInt()
            val v = if (label == "V") normalizeColorUnitInput(text, 0, 100) ?: return null else hsva.v.roundToInt()
            val a = if (label == "A") normalizeAlphaUnitInput(text) ?: return null else hsva.a
            parseColor("hsva($h, ${s}%, ${v}%, ${formatAlpha(a)})").rgba?.let { formatColor(it, NativeColorPickerMode.Hsv, showAlpha) }
        }
    }
}

private fun normalizeColorUnitInput(text: String, min: Int, max: Int): Int? {
    val trimmed = text.trim()
    if (!Regex("""^\d{1,3}\.?\d*$""").matches(trimmed)) return null
    return trimmed.toFloatOrNull()?.toInt()?.coerceIn(min, max)
}

private fun normalizeAlphaUnitInput(text: String): Float? {
    val trimmed = text.trim()
    if (!Regex("""^\d{1,3}\.?\d*%$""").matches(trimmed)) return null
    return trimmed.removeSuffix("%").toFloatOrNull()?.toInt()?.coerceIn(0, 100)?.div(100f)
}

@Composable
private fun NativeColorSwatches(
    swatches: List<String>,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        swatches.forEach { swatch ->
            val swatchShape = RoundedCornerShape(3.dp)
            val swatchRgba = swatchColorRgba(swatch)
            val showCheckerboard = swatchRgba.a < 0.999f
            Box(
                modifier = Modifier
                    .requiredSize(18.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            onSelect(swatch)
                            true
                        } else {
                            false
                        }
                    }
                    .focusable()
                    .clickable { onSelect(swatch) }
                    .clip(swatchShape),
            ) {
                if (showCheckerboard) {
                    CheckerboardBackground(modifier = Modifier.matchParentSize(), block = 4.dp)
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(swatchRgba.toComposeColor())
                        .border(1.dp, Color.Black.copy(alpha = 0.15f), swatchShape),
                )
            }
        }
    }
}

@Composable
private fun NativeColorPickerActions(
    clearEnabled: Boolean,
    actions: List<NativeColorPickerAction>,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
) {
    val locale = NativeThemeDefaults.locale
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .nativeColorPickerActionDivider()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
    ) {
        if (actions.contains(NativeColorPickerAction.Confirm)) {
            NativeButton(text = locale.colorPickerConfirmText, size = NativeSize.Small, onClick = onConfirm)
        }
        if (actions.contains(NativeColorPickerAction.Clear)) {
            NativeButton(text = locale.colorPickerClearText, size = NativeSize.Small, disabled = !clearEnabled, onClick = onClear)
        }
    }
}

@Composable
private fun NativeColorPickerInternalActions(
    actions: List<NativeColorPickerInternalAction>,
    undoable: Boolean,
    redoable: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
) {
    val locale = NativeThemeDefaults.locale
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .nativeColorPickerActionDivider()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
    ) {
        if (actions.contains(NativeColorPickerInternalAction.Undo)) {
            NativeButton(text = locale.t("global.undo", fallback = "撤销"), size = NativeSize.Small, disabled = !undoable, onClick = onUndo)
        }
        if (actions.contains(NativeColorPickerInternalAction.Redo)) {
            NativeButton(text = locale.t("global.redo", fallback = "重做"), size = NativeSize.Small, disabled = !redoable, onClick = onRedo)
        }
    }
}

@Composable
private fun Modifier.nativeColorPickerActionDivider(): Modifier {
    val dividerColor = NativeThemeDefaults.palette.border
    return drawBehind {
        drawLine(
            color = dividerColor,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 1.dp.toPx(),
        )
    }
}
