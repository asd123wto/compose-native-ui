package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.awt.BasicStroke
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import javax.imageio.ImageIO
import kotlin.math.*
import java.awt.Color as AwtColor

/**
 * @author ltty
 */
enum class NativeQRCodeErrorCorrectionLevel {
    L,
    M,
    Q,
    H,
}

/**
 * @author ltty
 */
enum class NativeQRCodeType {
    Canvas,
    Svg,
}

@Composable
fun NativeQRCode(
    value: String? = null,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    backgroundColor: Color = Color.White,
    iconSrc: String? = null,
    iconSize: Dp = 40.dp,
    iconBackgroundColor: Color = Color.White,
    iconBorderRadius: Dp = 4.dp,
    size: Dp = 100.dp,
    padding: Dp = 12.dp,
    errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.M,
    type: NativeQRCodeType = NativeQRCodeType.Canvas,
) {
    val tokens = NativeThemeDefaults.semantic.qrCode
    val safeSize = size.coerceAtLeast(1.dp)
    val safePadding = padding.coerceAtLeast(0.dp)
    val qrValue = value ?: "-"
    val matrixResult = remember(qrValue, errorCorrectionLevel) {
        runCatching { nativeQRCodeMatrix(qrValue, errorCorrectionLevel) }
    }
    val matrix = matrixResult.getOrNull()
    val shape = RoundedCornerShape(tokens.borderRadius)
    var iconRasterSize by remember(iconSize) { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .requiredSize(safeSize + safePadding * 2)
            .background(backgroundColor, shape)
            .clip(shape)
            .padding(safePadding),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.requiredSize(safeSize)) {
            drawRect(backgroundColor)
            if (matrix != null) {
                drawNativeQRCodeMatrix(
                    matrix = matrix,
                    foreground = color,
                    background = backgroundColor,
                    crisp = type == NativeQRCodeType.Svg,
                )
            }
        }
        if (!iconSrc.isNullOrBlank()) {
            val drawIconBackground = type == NativeQRCodeType.Canvas
            val iconShape = RoundedCornerShape(iconBorderRadius.coerceAtLeast(0.dp))
            val iconModifier = Modifier
                .requiredSize(iconSize.coerceAtLeast(1.dp))
                .then(if (drawIconBackground) Modifier.background(iconBackgroundColor, iconShape).clip(iconShape) else Modifier)
                .onSizeChanged { sizePx ->
                    iconRasterSize = IntSize(
                        width = (sizePx.width * 2).coerceAtLeast(1),
                        height = (sizePx.height * 2).coerceAtLeast(1),
                    )
                }
            Box(
                modifier = iconModifier,
                contentAlignment = Alignment.Center,
            ) {
                NativeImageRasterized(
                    src = iconSrc,
                    modifier = Modifier.requiredSize(iconSize.coerceAtLeast(1.dp)),
                    objectFit = if (type == NativeQRCodeType.Svg) NativeImageObjectFit.Fill else NativeImageObjectFit.Contain,
                    previewDisabled = true,
                    rasterSize = iconRasterSize.takeIf { it.width > 0 && it.height > 0 },
                )
            }
        }
    }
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

internal fun nativeQRCodeMatrix(
    value: String,
    errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel,
): BitMatrix {
    val content = value.ifEmpty { "-" }
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to errorCorrectionLevel.toZxingLevel(),
        EncodeHintType.MARGIN to 0,
        EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
    )
    return try {
        QRCodeWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            0,
            0,
            hints,
        )
    } catch (error: Exception) {
        QRCodeWriter().encode("-", BarcodeFormat.QR_CODE, 0, 0, hints)
    }
}

private fun DrawScope.drawNativeQRCodeMatrix(
    matrix: BitMatrix,
    foreground: Color,
    background: Color,
    crisp: Boolean,
) {
    val matrixWidth = matrix.width.coerceAtLeast(1)
    val matrixHeight = matrix.height.coerceAtLeast(1)
    val cellSize = min(size.width / matrixWidth, size.height / matrixHeight)
    val drawSize = min(size.width, size.height)
    val offsetX = (size.width - drawSize) / 2f
    val offsetY = (size.height - drawSize) / 2f
    for (y in 0 until matrixHeight) {
        for (x in 0 until matrixWidth) {
            val moduleColor = if (matrix[x, y]) foreground else background
            val left = if (crisp) x * cellSize else floor(x * cellSize)
            val top = if (crisp) y * cellSize else floor(y * cellSize)
            val right = if (crisp) (x + 1) * cellSize else ceil((x + 1) * cellSize)
            val bottom = if (crisp) (y + 1) * cellSize else ceil((y + 1) * cellSize)
            drawRect(
                color = moduleColor,
                topLeft = Offset(offsetX + left, offsetY + top),
                size = Size(
                    width = max(0f, right - left),
                    height = max(0f, bottom - top),
                ),
            )
        }
    }
}

private fun drawNativeQRCodeMatrixOnAwt(
    image: BufferedImage,
    matrix: BitMatrix,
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

private fun NativeQRCodeErrorCorrectionLevel.toZxingLevel(): ErrorCorrectionLevel = when (this) {
    NativeQRCodeErrorCorrectionLevel.L -> ErrorCorrectionLevel.L
    NativeQRCodeErrorCorrectionLevel.M -> ErrorCorrectionLevel.M
    NativeQRCodeErrorCorrectionLevel.Q -> ErrorCorrectionLevel.Q
    NativeQRCodeErrorCorrectionLevel.H -> ErrorCorrectionLevel.H
}

private fun Color.toAwtColor(): AwtColor {
    return AwtColor(
        (red * 255f).roundToInt().coerceIn(0, 255),
        (green * 255f).roundToInt().coerceIn(0, 255),
        (blue * 255f).roundToInt().coerceIn(0, 255),
        (alpha * 255f).roundToInt().coerceIn(0, 255),
    )
}
