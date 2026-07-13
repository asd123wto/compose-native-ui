package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.*
import kotlin.math.min
import kotlin.math.roundToInt

private val NativeWasmBackTopShadowOffsetY = 2.dp

private val NativeWasmPanelShadowLayers = listOf(
    NativeWasmShadowLayer(offsetY = 6.dp, blurRadius = 16.dp, spread = (-9).dp, alphaFactor = 0.78f),
    NativeWasmShadowLayer(offsetY = 9.dp, blurRadius = 28.dp, spread = 0.dp, alphaFactor = 0.49f),
    NativeWasmShadowLayer(offsetY = 12.dp, blurRadius = 30.dp, spread = 10.dp, alphaFactor = 0.29f),
)

private val NativeWasmPopoverShadowLayers = listOf(
    NativeWasmShadowLayer(offsetY = 3.dp, blurRadius = 6.dp, spread = (-4).dp, alphaFactor = 0.16f),
    NativeWasmShadowLayer(offsetY = 6.dp, blurRadius = 16.dp, spread = 0.dp, alphaFactor = 0.10f),
    NativeWasmShadowLayer(offsetY = 9.dp, blurRadius = 28.dp, spread = 8.dp, alphaFactor = 0.07f),
)

private data class NativeWasmShadowLayer(
    val offsetY: Dp,
    val blurRadius: Dp,
    val spread: Dp,
    val alphaFactor: Float,
)

private data class NativeWasmCachedShadowLayer(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val radius: Float,
    val color: Int,
    val maskFilter: MaskFilter,
)

internal actual fun Modifier.nativeBackTopCompactShadow(
    blurRadius: Dp,
    color: Color,
    cornerRadius: Dp,
    shadowInset: Dp,
): Modifier = drawBehind {
    if (blurRadius <= 0.dp || color.alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        return@drawBehind
    }
    val insetPx = shadowInset.toPx()
    val buttonWidth = size.width - insetPx * 2f
    val buttonHeight = size.height - insetPx * 2f
    if (buttonWidth <= 0f || buttonHeight <= 0f) {
        return@drawBehind
    }
    val blurPx = blurRadius.toPx()
    val offsetYPx = NativeWasmBackTopShadowOffsetY.toPx()
    val radiusPx = cornerRadius.toPx().coerceAtMost(min(buttonWidth, buttonHeight) / 2f)
    val baseRect = RRect.makeXYWH(insetPx, insetPx, buttonWidth, buttonHeight, radiusPx)
    val contactRect = RRect.makeXYWH(
        l = insetPx,
        t = insetPx + offsetYPx * 0.35f,
        w = buttonWidth,
        h = buttonHeight,
        radius = radiusPx,
    )
    drawIntoCanvas { canvas ->
        val paint = Paint()
        try {
            paint.mode = PaintMode.FILL
            paint.isAntiAlias = true
            paint.color = color.copy(alpha = color.alpha * 0.72f).toNativeWasmSkiaColor()
            paint.maskFilter = MaskFilter.makeBlur(
                FilterBlurMode.NORMAL,
                MaskFilter.convertRadiusToSigma((blurPx * 0.32f).coerceAtLeast(0.5f)),
            )
            canvas.skiaCanvas.drawRRect(contactRect, paint)

            paint.color = color.copy(alpha = color.alpha * 0.62f).toNativeWasmSkiaColor()
            paint.maskFilter = MaskFilter.makeBlur(
                FilterBlurMode.NORMAL,
                MaskFilter.convertRadiusToSigma(blurPx.coerceAtLeast(0.5f)),
            )
            canvas.skiaCanvas.save()
            canvas.skiaCanvas.translate(0f, offsetYPx)
            canvas.skiaCanvas.drawRRect(baseRect, paint)
            canvas.skiaCanvas.restore()
            paint.maskFilter = null
        } finally {
            paint.close()
        }
    }
}

internal actual fun Modifier.nativeDrawerBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = nativeWasmBoxShadow(radius = radius, color = color, layers = NativeWasmPanelShadowLayers)

internal actual fun Modifier.nativeModalBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = nativeWasmBoxShadow(radius = radius, color = color, layers = NativeWasmPanelShadowLayers)

internal actual fun Modifier.nativePopoverBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = nativeWasmBoxShadow(radius = radius, color = color, layers = NativeWasmPopoverShadowLayers)

private fun Modifier.nativeWasmBoxShadow(
    radius: Dp,
    color: Color,
    layers: List<NativeWasmShadowLayer>,
): Modifier = drawWithCache {
    val radiusPx = radius.toPx()
    val cachedLayers = if (color.alpha <= 0f || size.width <= 0f || size.height <= 0f) {
        emptyList()
    } else {
        layers.mapNotNull { layer ->
            val spreadPx = layer.spread.toPx()
            val shadowWidth = size.width + spreadPx * 2f
            val shadowHeight = size.height + spreadPx * 2f
            if (shadowWidth <= 0f || shadowHeight <= 0f) {
                null
            } else {
                NativeWasmCachedShadowLayer(
                    left = -spreadPx,
                    top = layer.offsetY.toPx() - spreadPx,
                    width = shadowWidth,
                    height = shadowHeight,
                    radius = (radiusPx + spreadPx).coerceAtLeast(0f),
                    color = color
                        .copy(alpha = color.alpha * layer.alphaFactor)
                        .toNativeWasmSkiaColor(),
                    maskFilter = MaskFilter.makeBlur(
                        FilterBlurMode.NORMAL,
                        MaskFilter.convertRadiusToSigma(layer.blurRadius.toPx().coerceAtLeast(0.5f)),
                    ),
                )
            }
        }
    }
    onDrawBehind {
        if (cachedLayers.isEmpty()) return@onDrawBehind
        drawIntoCanvas { canvas ->
            val paint = Paint()
            try {
                paint.mode = PaintMode.FILL
                paint.isAntiAlias = true
                cachedLayers.forEach { layer ->
                    paint.color = layer.color
                    paint.maskFilter = layer.maskFilter
                    canvas.skiaCanvas.drawRRect(
                        RRect.makeXYWH(
                            layer.left,
                            layer.top,
                            layer.width,
                            layer.height,
                            layer.radius,
                        ),
                        paint,
                    )
                }
                paint.maskFilter = null
            } finally {
                paint.close()
            }
        }
    }
}

private fun Color.toNativeWasmSkiaColor(): Int {
    fun Float.channelToByte(): Int = (coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    return org.jetbrains.skia.Color.makeARGB(
        alpha.channelToByte(),
        red.channelToByte(),
        green.channelToByte(),
        blue.channelToByte(),
    )
}
