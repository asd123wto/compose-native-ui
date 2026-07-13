package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import java.awt.BasicStroke
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import javax.imageio.ImageIO
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import java.awt.Color as AwtColor

internal actual val nativeQRCodeIconImageSupported: Boolean = true

@Composable
internal actual fun NativeQRCodeIconImage(
    src: String,
    modifier: Modifier,
    fillBounds: Boolean,
    rasterSize: IntSize?,
) {
    NativeImageRasterized(
        src = src,
        modifier = modifier,
        objectFit = if (fillBounds) NativeImageObjectFit.Fill else NativeImageObjectFit.Contain,
        previewDisabled = true,
        rasterSize = rasterSize,
    )
}

fun nativeQRCodeToPngBytes(
    value: String? = null,
    color: Color = Color.Black,
    backgroundColor: Color = Color.White,
    iconSrc: String? = null,
    iconSize: Int = 40,
    iconBackgroundColor: Color = Color.White,
    iconBorderRadius: Int = 4,
    size: Int = 100,
    padding: Int = 12,
    errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.M,
): ByteArray {
    val image = nativeQRCodeToBufferedImage(
        value = value,
        color = color,
        backgroundColor = backgroundColor,
        iconSrc = iconSrc,
        iconSize = iconSize,
        iconBackgroundColor = iconBackgroundColor,
        iconBorderRadius = iconBorderRadius,
        size = size,
        padding = padding,
        errorCorrectionLevel = errorCorrectionLevel,
    )
    return ByteArrayOutputStream().use { output ->
        ImageIO.write(image, "png", output)
        output.toByteArray()
    }
}

fun nativeQRCodeToBufferedImage(
    value: String? = null,
    color: Color = Color.Black,
    backgroundColor: Color = Color.White,
    iconSrc: String? = null,
    iconSize: Int = 40,
    iconBackgroundColor: Color = Color.White,
    iconBorderRadius: Int = 4,
    size: Int = 100,
    padding: Int = 12,
    errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.M,
): BufferedImage {
    val safeSize = size.coerceAtLeast(1)
    val safePadding = padding.coerceAtLeast(0)
    val outputSize = safeSize + safePadding * 2
    val image = BufferedImage(outputSize, outputSize, BufferedImage.TYPE_INT_ARGB)
    val graphics = image.createGraphics()
    try {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF)
        graphics.color = backgroundColor.toAwtColor()
        graphics.fillRect(0, 0, outputSize, outputSize)
        val matrix = nativeQRCodeMatrix(value ?: "-", errorCorrectionLevel)
        drawNativeQRCodeMatrixOnAwt(
            image = image,
            matrix = matrix,
            foreground = color.toAwtColor(),
            background = backgroundColor.toAwtColor(),
            offset = safePadding,
            size = safeSize,
        )
        val icon = iconSrc?.takeIf { it.isNotBlank() }?.let(::nativeQRCodeReadImage)
        if (icon != null && iconSize > 0) {
            val finalIconSize = iconSize.coerceAtMost(safeSize)
            val center = safePadding + (safeSize - finalIconSize) / 2.0
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            graphics.color = iconBackgroundColor.toAwtColor()
            graphics.fill(
                RoundRectangle2D.Double(
                    center,
                    center,
                    finalIconSize.toDouble(),
                    finalIconSize.toDouble(),
                    iconBorderRadius.coerceAtLeast(0).toDouble() * 2,
                    iconBorderRadius.coerceAtLeast(0).toDouble() * 2,
                ),
            )
            val aspectRatio = icon.width.toDouble() / icon.height.coerceAtLeast(1).toDouble()
            val scaledWidth = if (aspectRatio >= 1.0) finalIconSize.toDouble() else finalIconSize * aspectRatio
            val scaledHeight = if (aspectRatio <= 1.0) finalIconSize.toDouble() else finalIconSize / aspectRatio
            val left = center + (finalIconSize - scaledWidth) / 2.0
            val top = center + (finalIconSize - scaledHeight) / 2.0
            graphics.drawImage(
                icon,
                left.roundToInt(),
                top.roundToInt(),
                scaledWidth.roundToInt().coerceAtLeast(1),
                scaledHeight.roundToInt().coerceAtLeast(1),
                null,
            )
        }
    } finally {
        graphics.dispose()
    }
    return image
}

private fun drawNativeQRCodeMatrixOnAwt(
    image: BufferedImage,
    matrix: NativeQRCodeMatrix,
    foreground: AwtColor,
    background: AwtColor,
    offset: Int,
    size: Int,
) {
    val width = matrix.width.coerceAtLeast(1)
    val scale = size.toDouble() / width.toDouble()
    val graphics = image.createGraphics()
    try {
        graphics.stroke = BasicStroke(0f)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                graphics.color = if (matrix[x, y]) foreground else background
                val left = floor(x * scale).toInt()
                val top = floor(y * scale).toInt()
                val right = ceil((x + 1) * scale).toInt()
                val bottom = ceil((y + 1) * scale).toInt()
                graphics.fillRect(
                    offset + left,
                    offset + top,
                    (right - left).coerceAtLeast(1),
                    (bottom - top).coerceAtLeast(1),
                )
            }
        }
    } finally {
        graphics.dispose()
    }
}

private fun nativeQRCodeReadImage(src: String): BufferedImage? {
    return runCatching {
        when {
            src.startsWith("http://", ignoreCase = true) ||
                src.startsWith("https://", ignoreCase = true) -> URI(src).toURL().openStream().use(ImageIO::read)
            src.startsWith("file:", ignoreCase = true) -> ImageIO.read(File(URI(src)))
            else -> ImageIO.read(File(src))
        }
    }.getOrNull()
}

private fun Color.toAwtColor(): AwtColor {
    return AwtColor(
        (red * 255f).roundToInt().coerceIn(0, 255),
        (green * 255f).roundToInt().coerceIn(0, 255),
        (blue * 255f).roundToInt().coerceIn(0, 255),
        (alpha * 255f).roundToInt().coerceIn(0, 255),
    )
}
