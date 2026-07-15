package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.CoroutineScope
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.*
import kotlin.ranges.coerceIn

private val NativeColorPickerEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeColorPickerEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeColorPickerPopupDurationMillis = 200

/**
 * @author ltty
 */
enum class NativeColorPickerMode {
    Rgb,
    Hex,
    Hsl,
    Hsv,
}

/**
 * @author ltty
 */
enum class NativeColorPickerAction {
    Confirm,
    Clear,
}

/**
 * @author ltty
 */
enum class NativeColorPickerInternalAction {
    Undo,
    Redo,
}

/** Stable public anatomy exposed by [NativeColorPicker]. */
enum class NativeColorPickerPart {
    Trigger,
    Preview,
    Value,
    Panel,
    Saturation,
    Hue,
    Alpha,
    Mode,
    Input,
    Swatch,
    Action,
}

/** Identifies the ColorPicker node associated with a public part. */
enum class NativeColorPickerNodeType {
    Trigger,
    Preview,
    Value,
    Panel,
    Saturation,
    Hue,
    Alpha,
    Mode,
    Input,
    Swatch,
    Action,
}

/** Stable action identity exposed to ColorPicker style and interaction resolvers. */
enum class NativeColorPickerActionKey {
    Confirm,
    Clear,
    Undo,
    Redo,
    Custom,
}

/** Stable identity supplied to ColorPicker style and interaction resolvers. */
@Stable
data class NativeColorPickerPartScope(
    val part: NativeColorPickerPart,
    val key: Any?,
    val nodeType: NativeColorPickerNodeType,
) {
    val swatchColor: String? get() = if (nodeType == NativeColorPickerNodeType.Swatch) key as? String else null
    val actionKey: NativeColorPickerActionKey?
        get() = if (nodeType == NativeColorPickerNodeType.Action) key as? NativeColorPickerActionKey else null
}

/** Common part state plus the active ColorPicker mode. */
@Stable
data class NativeColorPickerPartState(
    val scope: NativeColorPickerPartScope,
    val state: NativePartState,
    val activeMode: NativeColorPickerMode,
) {
    val part: NativeColorPickerPart get() = scope.part
    val key: Any? get() = scope.key
    val nodeType: NativeColorPickerNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one ColorPicker part's visual modifier. */
@Stable
fun interface NativeColorPickerPartStyle {
    @Composable
    fun resolve(state: NativeColorPickerPartState): Modifier
}

/** Resolves semantic handlers for one keyed ColorPicker part. */
@Stable
fun interface NativeColorPickerPartInteractions {
    fun resolve(scope: NativeColorPickerPartScope): NativeInteractions?
}

/** Per-instance visual overrides for ColorPicker's public anatomy. */
@Immutable
data class NativeColorPickerStyle(
    val trigger: NativeColorPickerPartStyle? = null,
    val preview: NativeColorPickerPartStyle? = null,
    val value: NativeColorPickerPartStyle? = null,
    val panel: NativeColorPickerPartStyle? = null,
    val saturation: NativeColorPickerPartStyle? = null,
    val hue: NativeColorPickerPartStyle? = null,
    val alpha: NativeColorPickerPartStyle? = null,
    val mode: NativeColorPickerPartStyle? = null,
    val input: NativeColorPickerPartStyle? = null,
    val swatch: NativeColorPickerPartStyle? = null,
    val action: NativeColorPickerPartStyle? = null,
)

/** Semantic handlers for fixed and keyed ColorPicker parts. */
@Immutable
data class NativeColorPickerInteractions(
    val trigger: NativeInteractions? = null,
    val preview: NativeInteractions? = null,
    val value: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val saturation: NativeInteractions? = null,
    val hue: NativeInteractions? = null,
    val alpha: NativeInteractions? = null,
    val mode: NativeInteractions? = null,
    val input: NativeColorPickerPartInteractions? = null,
    val swatch: NativeColorPickerPartInteractions? = null,
    val action: NativeColorPickerPartInteractions? = null,
)

internal val NativeColorPickerTriggerScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Trigger,
    null,
    NativeColorPickerNodeType.Trigger,
)
internal val NativeColorPickerValueScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Value,
    null,
    NativeColorPickerNodeType.Value,
)
internal val NativeColorPickerPanelScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Panel,
    null,
    NativeColorPickerNodeType.Panel,
)
internal val NativeColorPickerSaturationScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Saturation,
    null,
    NativeColorPickerNodeType.Saturation,
)
internal val NativeColorPickerHueScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Hue,
    null,
    NativeColorPickerNodeType.Hue,
)
internal val NativeColorPickerAlphaScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Alpha,
    null,
    NativeColorPickerNodeType.Alpha,
)
internal val NativeColorPickerPreviewScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Preview,
    null,
    NativeColorPickerNodeType.Preview,
)
internal val NativeColorPickerModeScope = NativeColorPickerPartScope(
    NativeColorPickerPart.Mode,
    null,
    NativeColorPickerNodeType.Mode,
)

internal fun NativeColorPickerStyle.resolve(part: NativeColorPickerPart): NativeColorPickerPartStyle? = when (part) {
    NativeColorPickerPart.Trigger -> trigger
    NativeColorPickerPart.Preview -> preview
    NativeColorPickerPart.Value -> value
    NativeColorPickerPart.Panel -> panel
    NativeColorPickerPart.Saturation -> saturation
    NativeColorPickerPart.Hue -> hue
    NativeColorPickerPart.Alpha -> alpha
    NativeColorPickerPart.Mode -> mode
    NativeColorPickerPart.Input -> input
    NativeColorPickerPart.Swatch -> swatch
    NativeColorPickerPart.Action -> action
}

internal fun NativeColorPickerInteractions.resolve(
    scope: NativeColorPickerPartScope,
): NativeInteractions? = when (scope.part) {
    NativeColorPickerPart.Trigger -> trigger
    NativeColorPickerPart.Preview -> preview
    NativeColorPickerPart.Value -> value
    NativeColorPickerPart.Panel -> panel
    NativeColorPickerPart.Saturation -> saturation
    NativeColorPickerPart.Hue -> hue
    NativeColorPickerPart.Alpha -> alpha
    NativeColorPickerPart.Mode -> mode
    NativeColorPickerPart.Input -> input?.resolve(scope)
    NativeColorPickerPart.Swatch -> swatch?.resolve(scope)
    NativeColorPickerPart.Action -> action?.resolve(scope)
}

internal fun nativeColorPickerPartState(
    scope: NativeColorPickerPartScope,
    activeMode: NativeColorPickerMode,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
): NativeColorPickerPartState = NativeColorPickerPartState(
    scope = scope,
    activeMode = activeMode,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
    ),
)

/**
 * @author ltty
 */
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

private fun NativeColorPickerPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeColorPickerPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeColorPickerPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeColorPickerPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeColorPickerPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeColorPickerPlacement.Top -> NativePopupPlacement.Top
    NativeColorPickerPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeColorPickerPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeColorPickerPlacement.Right -> NativePopupPlacement.Right
    NativeColorPickerPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeColorPickerPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeColorPickerPlacement.Left -> NativePopupPlacement.Left
    NativeColorPickerPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

private fun nativeColorPickerTransformOrigin(placement: NativeColorPickerPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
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
    modifier: Modifier = Modifier,
    onSelectHsva: (NativeHsva) -> Unit,
    onUpdateHsva: (NativeHsva) -> Unit,
    onCompleteHsva: (NativeHsva) -> Unit,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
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
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .onSizeChanged { paletteSize = it }
            .then(if (supportsMouseHover) Modifier.pointerHoverIcon(PointerIcon.Crosshair) else Modifier)
            .pointerInput(paletteSize) {
                detectTapGestures { offset ->
                    onSelectHsva(positionToHsva(offset))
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

/**
 * @author ltty
 */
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

internal data class NativeColorPickerControllerActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
    val open: () -> Unit,
    val close: () -> Unit,
    val clear: () -> Unit,
)

internal class NativeColorPickerControllerBinding {
    var disabled: Boolean = false
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}
    var openTarget: () -> Unit = {}
    var closeTarget: () -> Unit = {}
    var clearTarget: () -> Unit = {}

    fun focus() {
        if (!disabled) focusTarget()
    }

    fun blur() = blurTarget()

    fun open() {
        if (!disabled) openTarget()
    }

    fun close() = closeTarget()

    fun clear() {
        if (!disabled) clearTarget()
    }
}

internal fun NativeColorPickerController.install(actions: NativeColorPickerControllerActions) {
    focusAction = actions.focus
    blurAction = actions.blur
    openAction = actions.open
    closeAction = actions.close
    clearAction = actions.clear
}

internal fun NativeColorPickerController.uninstall(actions: NativeColorPickerControllerActions) {
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
    if (openAction === actions.open) openAction = null
    if (closeAction === actions.close) closeAction = null
    if (clearAction === actions.clear) clearAction = null
}

private data class NativeColorPickerPopupPositionProvider(
    val placement: NativeColorPickerPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gapPx,
        marginPx = marginPx,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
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

internal fun nativeColorPickerInitialValue(
    defaultValue: String?,
    modes: List<NativeColorPickerMode>,
    showAlpha: Boolean,
): String = defaultValue ?: deriveDefaultColor(modes, showAlpha)

private fun parseCssNamedColor(value: String): NativeRgba? {
    val parsed = nativeColorPickerParseNamedColor(value) ?: return null
    return NativeRgba(parsed.red, parsed.green, parsed.blue, parsed.alpha)
}

private fun swatchColorRgba(color: String): NativeRgba {
    return parseColor(color).rgba
        ?: parseCssNamedColor(color)
        ?: NativeRgba(0, 0, 0, 1f)
}

private fun NativeRgba.sameColor(other: NativeRgba?): Boolean {
    if (other == null) return false
    return r == other.r && g == other.g && b == other.b && abs(a - other.a) <= (1f / 255f)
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
    style: NativeColorPickerStyle = NativeColorPickerStyle(),
    interactions: NativeColorPickerInteractions = NativeColorPickerInteractions(),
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
        style = style,
        interactions = interactions,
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
    style: NativeColorPickerStyle = NativeColorPickerStyle(),
    interactions: NativeColorPickerInteractions = NativeColorPickerInteractions(),
) {
    var uncontrolledValue: String? by remember {
        mutableStateOf(nativeColorPickerInitialValue(defaultValue, modes, showAlpha))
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
        style = style,
        interactions = interactions,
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
    style: NativeColorPickerStyle,
    interactions: NativeColorPickerInteractions,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val locale = NativeThemeDefaults.locale
    val colorPickerDefaults = NativeThemeDefaults.componentDefaults.colorPicker
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val focusManager = LocalFocusManager.current
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = colorPickerDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val interactionSource = remember { MutableInteractionSource() }
    val hoveredState by interactionSource.collectIsHoveredAsState()
    var triggerHovered by remember { mutableStateOf(false) }
    val hovered = supportsMouseHover && (hoveredState || triggerHovered)
    val focused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val popupProvider = remember(placement) { NativeColorPickerPopupPositionProvider(placement, gapPx = 6, marginPx = 8) }
    var internalShow by remember { mutableStateOf(defaultShow) }
    val mergedShow = show ?: internalShow
    val parsed = remember(value) { parseColor(value) }
    val currentRgba = parsed.rgba
    val fallbackRgba = currentRgba ?: NativeRgba(0, 0, 0, 1f)
    val currentHsva = remember(currentRgba) { currentRgba?.let(::rgbaToHsva) }
    var displayedMode by remember {
        mutableStateOf(parsed.mode?.takeIf { it in modes } ?: modes.firstOrNull() ?: NativeColorPickerMode.Rgb)
    }
    val undoStack = remember { mutableStateListOf<String?>(value) }
    var undoIndex by remember { mutableIntStateOf(0) }
    val hasTriggerCustomization = style.trigger != null || style.value != null ||
        interactions.trigger != null || interactions.value != null
    val hasPanelCustomization = style.preview != null || style.panel != null || style.saturation != null ||
        style.hue != null || style.alpha != null || style.mode != null || style.input != null ||
        style.swatch != null || style.action != null || interactions.preview != null ||
        interactions.panel != null || interactions.saturation != null || interactions.hue != null ||
        interactions.alpha != null || interactions.mode != null || interactions.input != null ||
        interactions.swatch != null || interactions.action != null
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeColorPickerTriggerScope) }
    triggerDispatcher.enabled = hasTriggerCustomization && !resolvedDisabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    val panelDispatcher = remember { NativePartInteractionDispatcher(NativeColorPickerPanelScope) }
    panelDispatcher.enabled = hasPanelCustomization && mergedShow && !resolvedDisabled
    panelDispatcher.resolveInteractions = currentInteractions::resolve
    panelDispatcher.isPartEnabled = { scope ->
        when (scope.actionKey) {
            NativeColorPickerActionKey.Clear -> value != null
            NativeColorPickerActionKey.Undo -> undoIndex > 0
            NativeColorPickerActionKey.Redo -> undoIndex < undoStack.lastIndex
            else -> true
        }
    }
    var valueHovered by remember { mutableStateOf(false) }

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
        nativeColorPickerShowNativeChooserAsync(
            title = locale.colorPickerNativeChooserTitle,
            red = fallbackRgba.r,
            green = fallbackRgba.g,
            blue = fallbackRgba.b,
        ) { selected ->
            selected ?: return@nativeColorPickerShowNativeChooserAsync
            val next = NativeRgba(selected.red, selected.green, selected.blue, if (showAlpha) fallbackRgba.a else 1f)
            completeValue(formatColor(next, displayedMode, showAlpha))
        }
    }

    fun clearValue() {
        commitValue(null, pushStack = true)
        onClear?.invoke()
        updateShow(false)
    }

    val controllerBinding = remember { NativeColorPickerControllerBinding() }
    controllerBinding.disabled = resolvedDisabled
    controllerBinding.focusTarget = { focusRequester.requestFocus() }
    controllerBinding.blurTarget = {
        focusManager.clearFocus(force = true)
        updateShow(false)
    }
    controllerBinding.openTarget = { updateShow(true) }
    controllerBinding.closeTarget = { updateShow(false) }
    controllerBinding.clearTarget = ::clearValue
    val controllerActions = remember(controllerBinding) {
        NativeColorPickerControllerActions(
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
            open = controllerBinding::open,
            close = controllerBinding::close,
            clear = controllerBinding::clear,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose { controller?.uninstall(controllerActions) }
    }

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
    val onTriggerClick = if (resolvedDisabled) null else {
        {
            val builtIn = { updateShow(true) }
            if (hasTriggerCustomization) {
                triggerDispatcher.performClick(NativeColorPickerTriggerScope, builtIn)
            } else {
                builtIn()
            }
        }
    }

    val hasValue = currentRgba != null
    val triggerState = nativeColorPickerPartState(
        scope = NativeColorPickerTriggerScope,
        activeMode = displayedMode,
        disabled = resolvedDisabled,
        hovered = hovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = focused,
        selected = hasValue,
        expanded = mergedShow,
    )
    val valueState = nativeColorPickerPartState(
        scope = NativeColorPickerValueScope,
        activeMode = displayedMode,
        disabled = resolvedDisabled,
        hovered = valueHovered,
        pressed = triggerDispatcher.pressedPart == NativeColorPickerValueScope,
        focused = focused,
        selected = hasValue,
        expanded = mergedShow,
    )

    NativeComponentInspection(
        component = "NativeColorPicker",
        modifier = modifier.then(style.trigger?.resolve(triggerState) ?: Modifier),
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "activeMode" to nativeInspectionChoice(displayedMode),
            "selected" to nativeInspectionBoolean(hasValue),
            "expanded" to nativeInspectionBoolean(mergedShow),
            "placement" to nativeInspectionChoice(placement),
            "showAlpha" to nativeInspectionBoolean(showAlpha),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .focusRequester(focusRequester)
            .focusable(enabled = !resolvedDisabled, interactionSource = interactionSource)
            .nativeOnPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasTriggerCustomization) {
                    Modifier
                        .onGloballyPositioned(triggerDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(triggerDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            )
            .then(
                if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
                else Modifier,
            )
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
                valueModifier = nativeTrackedPartModifier(
                    modifier = (style.value?.resolve(valueState) ?: Modifier).nativePartInspection(
                        component = "NativeColorPicker",
                        part = "value",
                        state = valueState.state,
                        properties = nativeInspectionProperties(
                            "activeMode" to nativeInspectionChoice(displayedMode),
                            "selected" to nativeInspectionBoolean(hasValue),
                        ),
                    ),
                    dispatcher = triggerDispatcher,
                    part = NativeColorPickerValueScope,
                    enabled = hasTriggerCustomization,
                    hovered = valueHovered,
                    onHoverChange = { valueHovered = it },
                ),
            )
        }

        NativePopupLayer(
            visible = mergedShow,
            popupPositionProvider = popupProvider,
            focusable = true,
            exitDurationMillis = NativeColorPickerPopupDurationMillis,
            onDismissRequest = { updateShow(false) },
        ) { popupMotion ->
            val popupShape = RoundedCornerShape(metrics.radiusMedium)
            val popupOrigin = nativeColorPickerTransformOrigin(placement)
                Box(
                    modifier = Modifier.nativeOverlayScaleLayer(
                        motion = popupMotion,
                        transformOrigin = popupOrigin,
                        shadowElevation = 8.dp,
                        shape = popupShape,
                    ),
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
                        expanded = mergedShow,
                        disabled = resolvedDisabled,
                        style = style,
                        dispatcher = panelDispatcher,
                        hasCustomization = hasPanelCustomization,
                        customizationScope = customizationScope,
                        touchSlop = touchSlop,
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
    valueModifier: Modifier,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val fillShape = RoundedCornerShape(metrics.radiusSmall)
    Box(modifier = modifier.background(if (disabled) palette.cardAlt else palette.card)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(4.dp)
                .then(valueModifier)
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
    expanded: Boolean,
    disabled: Boolean,
    style: NativeColorPickerStyle,
    dispatcher: NativePartInteractionDispatcher<NativeColorPickerPartScope>,
    hasCustomization: Boolean,
    customizationScope: CoroutineScope,
    touchSlop: Float,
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
    val panelColor = NativeThemeDefaults.semantic.select.menuBackground
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val displayedHsva = draftHsva
    val displayedRgba = rgbaFromHsva(displayedHsva)
    val hasValue = rgba != null || gestureActive
    var panelHovered by remember { mutableStateOf(false) }
    var saturationHovered by remember { mutableStateOf(false) }
    var hueHovered by remember { mutableStateOf(false) }
    var alphaHovered by remember { mutableStateOf(false) }
    var previewHovered by remember { mutableStateOf(false) }
    var customActionHovered by remember { mutableStateOf(false) }
    val panelState = nativeColorPickerPartState(
        scope = NativeColorPickerPanelScope,
        activeMode = displayedMode,
        disabled = disabled,
        hovered = panelHovered,
        pressed = dispatcher.pressedPart != null,
        selected = hasValue,
        expanded = expanded,
    )
    fun partState(
        scope: NativeColorPickerPartScope,
        hovered: Boolean,
        selected: Boolean = hasValue,
        partDisabled: Boolean = disabled,
    ): NativeColorPickerPartState = nativeColorPickerPartState(
        scope = scope,
        activeMode = displayedMode,
        disabled = partDisabled,
        hovered = hovered,
        pressed = dispatcher.pressedPart == scope,
        selected = selected,
        expanded = expanded,
    )
    val saturationState = partState(NativeColorPickerSaturationScope, saturationHovered)
    val hueState = partState(NativeColorPickerHueScope, hueHovered)
    val alphaState = partState(
        NativeColorPickerAlphaScope,
        alphaHovered,
        partDisabled = disabled || !hasValue,
    )
    val previewState = partState(NativeColorPickerPreviewScope, previewHovered)
    dispatcher.isPartEnabled = { scope ->
        when (scope.actionKey) {
            NativeColorPickerActionKey.Clear -> value != null
            NativeColorPickerActionKey.Undo -> undoable
            NativeColorPickerActionKey.Redo -> redoable
            else -> scope != NativeColorPickerAlphaScope || hasValue
        }
    }
    NativeComponentInspection(
        component = "NativeColorPicker",
        modifier = Modifier
            .width(240.dp)
            .then(style.panel?.resolve(panelState) ?: Modifier),
        part = "panel",
        state = panelState.state,
        properties = nativeInspectionProperties(
            "activeMode" to nativeInspectionChoice(displayedMode),
            "selected" to nativeInspectionBoolean(hasValue),
            "expanded" to nativeInspectionBoolean(expanded),
            "showAlpha" to nativeInspectionBoolean(showAlpha),
            "showPreview" to nativeInspectionBoolean(showPreview),
        ),
    ) { inspectedModifier ->
    Column(
        modifier = inspectedModifier
            .background(panelColor, shape)
            .nativeOnPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                if (hasCustomization) dispatcher.resolveInteractions(NativeColorPickerPanelScope)?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (hasCustomization) dispatcher.resolveInteractions(NativeColorPickerPanelScope)?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            dispatcher.performPointerClick(NativeColorPickerPanelScope) {}
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeColorPalette(
                hsva = displayedHsva,
                showHandle = hasValue,
                modifier = nativeTrackedPartModifier(
                    modifier = (style.saturation?.resolve(saturationState) ?: Modifier).nativePartInspection(
                        component = "NativeColorPicker",
                        part = "saturation",
                        state = saturationState.state,
                        properties = nativeInspectionProperties(
                            "activeMode" to nativeInspectionChoice(displayedMode),
                            "selected" to nativeInspectionBoolean(hasValue),
                        ),
                    ),
                    dispatcher = dispatcher,
                    part = NativeColorPickerSaturationScope,
                    enabled = hasCustomization,
                    hovered = saturationHovered,
                    onHoverChange = { saturationHovered = it },
                ),
                onSelectHsva = {
                    val builtIn = {
                        gestureActive = true
                        draftHsva = it
                        onUpdateRgba(rgbaFromHsva(it))
                        skipNextHsvaSync = true
                        gestureActive = false
                        onCompleteRgba(rgbaFromHsva(it))
                    }
                    if (hasCustomization) {
                        dispatcher.performClick(NativeColorPickerSaturationScope, builtIn)
                    } else {
                        builtIn()
                    }
                },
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
                        modifier = nativeTrackedPartModifier(
                            modifier = (style.hue?.resolve(hueState) ?: Modifier).nativePartInspection(
                                component = "NativeColorPicker",
                                part = "hue",
                                state = hueState.state,
                                properties = nativeInspectionProperties(
                                    "activeMode" to nativeInspectionChoice(displayedMode),
                                    "selected" to nativeInspectionBoolean(hasValue),
                                ),
                            ),
                            dispatcher = dispatcher,
                            part = NativeColorPickerHueScope,
                            enabled = hasCustomization,
                            hovered = hueHovered,
                            onHoverChange = { hueHovered = it },
                        ),
                        onSelectHue = { hue ->
                            val builtIn = {
                                val next = displayedHsva.copy(h = hue)
                                draftHsva = next
                                if (hasValue) {
                                    gestureActive = true
                                    onUpdateRgba(rgbaFromHsva(next))
                                    skipNextHsvaSync = true
                                    gestureActive = false
                                    onCompleteRgba(rgbaFromHsva(next))
                                }
                            }
                            if (hasCustomization) {
                                dispatcher.performClick(NativeColorPickerHueScope, builtIn)
                            } else {
                                builtIn()
                            }
                        },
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
                            modifier = nativeTrackedPartModifier(
                                modifier = (style.alpha?.resolve(alphaState) ?: Modifier).nativePartInspection(
                                    component = "NativeColorPicker",
                                    part = "alpha",
                                    state = alphaState.state,
                                    properties = nativeInspectionProperties(
                                        "activeMode" to nativeInspectionChoice(displayedMode),
                                        "selected" to nativeInspectionBoolean(hasValue),
                                    ),
                                ),
                                dispatcher = dispatcher,
                                part = NativeColorPickerAlphaScope,
                                enabled = hasCustomization,
                                hovered = alphaHovered,
                                onHoverChange = { alphaHovered = it },
                            ),
                            onSelectAlpha = { alpha ->
                                val builtIn = {
                                    val next = displayedHsva.copy(a = alpha)
                                    gestureActive = true
                                    draftHsva = next
                                    onUpdateRgba(rgbaFromHsva(next))
                                    skipNextHsvaSync = true
                                    gestureActive = false
                                    onCompleteRgba(rgbaFromHsva(next))
                                }
                                if (hasCustomization) {
                                    dispatcher.performClick(NativeColorPickerAlphaScope, builtIn)
                                } else {
                                    builtIn()
                                }
                            },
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
                    NativeColorPreview(
                        rgba = displayedRgba,
                        modifier = nativeTrackedPartModifier(
                            modifier = (style.preview?.resolve(previewState) ?: Modifier).nativePartInspection(
                                component = "NativeColorPicker",
                                part = "preview",
                                state = previewState.state,
                                properties = nativeInspectionProperties(
                                    "activeMode" to nativeInspectionChoice(displayedMode),
                                    "selected" to nativeInspectionBoolean(hasValue),
                                ),
                            ),
                            dispatcher = dispatcher,
                            part = NativeColorPickerPreviewScope,
                            enabled = hasCustomization,
                            hovered = previewHovered,
                            onHoverChange = { previewHovered = it },
                        ),
                        onClick = {
                            val builtIn = onPreviewPick
                            if (hasCustomization) {
                                dispatcher.performClick(NativeColorPickerPreviewScope, builtIn)
                            } else {
                                builtIn()
                            }
                        },
                    )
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
                expanded = expanded,
                disabled = disabled,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
            )
            if (!swatches.isNullOrEmpty()) {
                NativeColorSwatches(
                    swatches = swatches,
                    selectedRgba = rgba,
                    activeMode = displayedMode,
                    expanded = expanded,
                    disabled = disabled,
                    style = style,
                    dispatcher = dispatcher,
                    hasCustomization = hasCustomization,
                    onSelect = onSelectSwatch,
                )
            }
        }
        if (!actions.isNullOrEmpty()) {
            NativeColorPickerActions(
                clearEnabled = value != null,
                actions = actions,
                onClear = onClear,
                onConfirm = onConfirm,
                activeMode = displayedMode,
                expanded = expanded,
                disabled = disabled,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
            )
        }
        if (action != null) {
            val customActionScope = remember {
                NativeColorPickerPartScope(
                    NativeColorPickerPart.Action,
                    NativeColorPickerActionKey.Custom,
                    NativeColorPickerNodeType.Action,
                )
            }
            val customActionState = partState(
                scope = customActionScope,
                hovered = customActionHovered,
                selected = false,
            )
            Column(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                    .fillMaxWidth()
                    .nativeColorPickerActionDivider()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .then(style.action?.resolve(customActionState) ?: Modifier)
                    .nativePartInspection(
                        component = "NativeColorPicker",
                        part = "action",
                        stableKey = NativeColorPickerActionKey.Custom,
                        state = customActionState.state,
                        properties = nativeInspectionProperties(
                            "action" to nativeInspectionChoice(NativeColorPickerActionKey.Custom),
                            "activeMode" to nativeInspectionChoice(displayedMode),
                        ),
                    ),
                    dispatcher = dispatcher,
                    part = customActionScope,
                    enabled = hasCustomization,
                    hovered = customActionHovered,
                    onHoverChange = { customActionHovered = it },
                ),
                content = action,
            )
        } else if (!internalActions.isNullOrEmpty()) {
            NativeColorPickerInternalActions(
                actions = internalActions,
                undoable = undoable,
                redoable = redoable,
                onUndo = onUndo,
                onRedo = onRedo,
                activeMode = displayedMode,
                expanded = expanded,
                disabled = disabled,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
            )
        }
    }
    }
}

@Composable
private fun NativeHueSlider(
    hue: Float,
    modifier: Modifier = Modifier,
    onSelectHue: (Float) -> Unit,
    onUpdateHue: (Float) -> Unit,
    onCompleteHue: (Float) -> Unit,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    var sliderSize by remember { mutableStateOf(IntSize.Zero) }
    val handleColor = rgbaFromHsva(NativeHsva(hue, 100f, 100f, 1f)).toComposeColor()
    fun positionToHue(x: Float): Float {
        val width = sliderSize.width.coerceAtLeast(1).toFloat()
        return clampHue((x.coerceIn(0f, width) / width) * 359f)
    }
    Box(
        modifier = modifier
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
            .then(if (supportsMouseHover) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .pointerInput(sliderSize) {
                detectTapGestures { offset ->
                    onSelectHue(positionToHue(offset.x))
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
    modifier: Modifier = Modifier,
    onSelectAlpha: (Float) -> Unit,
    onUpdateAlpha: (Float) -> Unit,
    onCompleteAlpha: (Float) -> Unit,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    var sliderSize by remember { mutableStateOf(IntSize.Zero) }
    fun positionToAlpha(x: Float): Float {
        val width = sliderSize.width.coerceAtLeast(1).toFloat()
        return clamp01(x.coerceIn(0f, width) / width)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .onSizeChanged { sliderSize = it }
            .then(
                if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(enabled))
                else Modifier,
            )
            .pointerInput(sliderSize, enabled) {
                detectTapGestures { offset ->
                    if (!enabled) return@detectTapGestures
                    onSelectAlpha(positionToAlpha(offset.x))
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .then(if (supportsMouseHover) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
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
    expanded: Boolean,
    disabled: Boolean,
    style: NativeColorPickerStyle,
    dispatcher: NativePartInteractionDispatcher<NativeColorPickerPartScope>,
    hasCustomization: Boolean,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    var modeHovered by remember { mutableStateOf(false) }
    val modeState = nativeColorPickerPartState(
        scope = NativeColorPickerModeScope,
        activeMode = mode,
        disabled = disabled || modes.size <= 1,
        hovered = modeHovered,
        pressed = dispatcher.pressedPart == NativeColorPickerModeScope,
        selected = true,
        expanded = expanded,
    )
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
            modifier = nativeTrackedPartModifier(
                modifier = Modifier
                .width(72.dp)
                .then(
                        if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(!disabled && modes.size > 1))
                    else Modifier,
                )
                .clickable(
                    enabled = !disabled && modes.size > 1,
                    onClick = {
                        val builtIn = onRequestModeChange
                        if (hasCustomization) {
                            dispatcher.performClick(NativeColorPickerModeScope, builtIn)
                        } else {
                            builtIn()
                        }
                    },
                )
                .then(style.mode?.resolve(modeState) ?: Modifier)
                .nativePartInspection(
                    component = "NativeColorPicker",
                    part = "mode",
                    state = modeState.state,
                    properties = nativeInspectionProperties(
                        "activeMode" to nativeInspectionChoice(mode),
                    ),
                ),
                dispatcher = dispatcher,
                part = NativeColorPickerModeScope,
                enabled = hasCustomization,
                hovered = modeHovered,
                onHoverChange = { modeHovered = it },
            ),
            color = NativeThemeDefaults.palette.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Row(modifier = Modifier.width(144.dp), horizontalArrangement = Arrangement.spacedBy((-1).dp)) {
            val inputWidths = nativeColorInputUnitWidths(units.map { it.first })
            units.forEach { (label, unitValue) ->
                val inputScope = remember(label) {
                    NativeColorPickerPartScope(
                        NativeColorPickerPart.Input,
                        label,
                        NativeColorPickerNodeType.Input,
                    )
                }
                var inputHovered by remember(label) { mutableStateOf(false) }
                val inputState = nativeColorPickerPartState(
                    scope = inputScope,
                    activeMode = mode,
                    disabled = disabled,
                    hovered = inputHovered,
                    pressed = dispatcher.pressedPart == inputScope,
                    selected = true,
                    expanded = expanded,
                )
                NativeColorInputUnit(
                    modifier = nativeTrackedPartModifier(
                        modifier = Modifier
                            .width(inputWidths[label] ?: 36.dp)
                            .then(style.input?.resolve(inputState) ?: Modifier)
                            .nativePartInspection(
                                component = "NativeColorPicker",
                                part = "input",
                                stableKey = label,
                                state = inputState.state,
                                properties = nativeInspectionProperties(
                                    "activeMode" to nativeInspectionChoice(mode),
                                    "value" to NativeInspectionRedacted,
                                ),
                            ),
                        dispatcher = dispatcher,
                        part = inputScope,
                        enabled = hasCustomization,
                        hovered = inputHovered,
                        onHoverChange = { inputHovered = it },
                    ),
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
    selectedRgba: NativeRgba?,
    activeMode: NativeColorPickerMode,
    expanded: Boolean,
    disabled: Boolean,
    style: NativeColorPickerStyle,
    dispatcher: NativePartInteractionDispatcher<NativeColorPickerPartScope>,
    hasCustomization: Boolean,
    onSelect: (String) -> Unit,
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        swatches.forEach { swatch ->
            val swatchShape = RoundedCornerShape(3.dp)
            val swatchRgba = swatchColorRgba(swatch)
            val showCheckerboard = swatchRgba.a < 0.999f
            val swatchScope = remember(swatch) {
                NativeColorPickerPartScope(
                    NativeColorPickerPart.Swatch,
                    swatch,
                    NativeColorPickerNodeType.Swatch,
                )
            }
            var swatchHovered by remember(swatch) { mutableStateOf(false) }
            val selected = swatchRgba.sameColor(selectedRgba)
            val swatchState = nativeColorPickerPartState(
                scope = swatchScope,
                activeMode = activeMode,
                disabled = disabled,
                hovered = swatchHovered,
                pressed = dispatcher.pressedPart == swatchScope,
                selected = selected,
                expanded = expanded,
            )
            val performSelect = {
                val builtIn = { onSelect(swatch) }
                if (hasCustomization) {
                    dispatcher.performClick(swatchScope, builtIn)
                } else {
                    builtIn()
                }
            }
            Box(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                    .requiredSize(18.dp)
                    .then(if (supportsMouseHover) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
                    .onPreviewKeyEvent { event ->
                        if (!disabled && event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            performSelect()
                            true
                        } else {
                            false
                        }
                    }
                    .focusable(enabled = !disabled)
                    .clickable(enabled = !disabled) { performSelect() }
                    .clip(swatchShape)
                    .then(style.swatch?.resolve(swatchState) ?: Modifier)
                    .nativePartInspection(
                        component = "NativeColorPicker",
                        part = "swatch",
                        stableKey = swatch,
                        state = swatchState.state,
                        properties = nativeInspectionProperties(
                            "activeMode" to nativeInspectionChoice(activeMode),
                            "selected" to nativeInspectionBoolean(selected),
                        ),
                    ),
                    dispatcher = dispatcher,
                    part = swatchScope,
                    enabled = hasCustomization,
                    hovered = swatchHovered,
                    onHoverChange = { swatchHovered = it },
                ),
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
    activeMode: NativeColorPickerMode,
    expanded: Boolean,
    disabled: Boolean,
    style: NativeColorPickerStyle,
    dispatcher: NativePartInteractionDispatcher<NativeColorPickerPartScope>,
    hasCustomization: Boolean,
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
            NativeColorPickerActionButton(
                text = locale.colorPickerConfirmText,
                actionKey = NativeColorPickerActionKey.Confirm,
                enabled = !disabled,
                activeMode = activeMode,
                expanded = expanded,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
                onClick = onConfirm,
            )
        }
        if (actions.contains(NativeColorPickerAction.Clear)) {
            NativeColorPickerActionButton(
                text = locale.colorPickerClearText,
                actionKey = NativeColorPickerActionKey.Clear,
                enabled = !disabled && clearEnabled,
                activeMode = activeMode,
                expanded = expanded,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
                onClick = onClear,
            )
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
    activeMode: NativeColorPickerMode,
    expanded: Boolean,
    disabled: Boolean,
    style: NativeColorPickerStyle,
    dispatcher: NativePartInteractionDispatcher<NativeColorPickerPartScope>,
    hasCustomization: Boolean,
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
            NativeColorPickerActionButton(
                text = locale.t("global.undo", fallback = "撤销"),
                actionKey = NativeColorPickerActionKey.Undo,
                enabled = !disabled && undoable,
                activeMode = activeMode,
                expanded = expanded,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
                onClick = onUndo,
            )
        }
        if (actions.contains(NativeColorPickerInternalAction.Redo)) {
            NativeColorPickerActionButton(
                text = locale.t("global.redo", fallback = "重做"),
                actionKey = NativeColorPickerActionKey.Redo,
                enabled = !disabled && redoable,
                activeMode = activeMode,
                expanded = expanded,
                style = style,
                dispatcher = dispatcher,
                hasCustomization = hasCustomization,
                onClick = onRedo,
            )
        }
    }
}

@Composable
private fun NativeColorPickerActionButton(
    text: String,
    actionKey: NativeColorPickerActionKey,
    enabled: Boolean,
    activeMode: NativeColorPickerMode,
    expanded: Boolean,
    style: NativeColorPickerStyle,
    dispatcher: NativePartInteractionDispatcher<NativeColorPickerPartScope>,
    hasCustomization: Boolean,
    onClick: () -> Unit,
) {
    val actionScope = remember(actionKey) {
        NativeColorPickerPartScope(
            NativeColorPickerPart.Action,
            actionKey,
            NativeColorPickerNodeType.Action,
        )
    }
    var hovered by remember(actionKey) { mutableStateOf(false) }
    val actionState = nativeColorPickerPartState(
        scope = actionScope,
        activeMode = activeMode,
        disabled = !enabled,
        hovered = hovered,
        pressed = dispatcher.pressedPart == actionScope,
        expanded = expanded,
    )
    NativeButton(
        text = text,
        modifier = nativeTrackedPartModifier(
            modifier = (style.action?.resolve(actionState) ?: Modifier).nativePartInspection(
                component = "NativeColorPicker",
                part = "action",
                stableKey = actionKey,
                state = actionState.state,
                properties = nativeInspectionProperties(
                    "action" to nativeInspectionChoice(actionKey),
                    "activeMode" to nativeInspectionChoice(activeMode),
                ),
            ),
            dispatcher = dispatcher,
            part = actionScope,
            enabled = hasCustomization,
            hovered = hovered,
            onHoverChange = { hovered = it },
        ),
        size = NativeSize.Small,
        disabled = !enabled,
        onClick = {
            val builtIn = onClick
            if (hasCustomization) {
                dispatcher.performClick(actionScope, builtIn)
            } else {
                builtIn()
            }
        },
    )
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
