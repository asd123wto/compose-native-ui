package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Data
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.io.File
import java.net.URI
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.Rect as SkiaRect

private val NativeWatermarkLayerId = AtomicLong()

/**
 * 多行文本水印的行内对齐方式。
 *
 * @author ltty
 */
enum class NativeWatermarkTextAlign {
    Left,
    Center,
    Right,
}

/**
 * 水印文字风格；Compose Desktop 中 Oblique 会近似为 Italic。
 *
 * @author ltty
 */
enum class NativeWatermarkFontStyle {
    Normal,
    Italic,
    Oblique,
}

internal data class NativeWatermarkOverlaySpec(
    val id: Long,
    val content: String?,
    val image: String?,
    val cross: Boolean,
    val debug: Boolean,
    val width: Dp,
    val height: Dp,
    val zIndex: Float,
    val xGap: Dp,
    val yGap: Dp,
    val xOffset: Dp,
    val yOffset: Dp,
    val rotate: Float,
    val globalRotate: Float,
    val textAlign: NativeWatermarkTextAlign,
    val fontSize: Dp,
    val fontFamily: FontFamily?,
    val fontStyle: NativeWatermarkFontStyle,
    val fontWeight: Int,
    val fontColor: Color?,
    val lineHeight: Dp,
    val imageWidth: Dp?,
    val imageHeight: Dp?,
    val imageOpacity: Float,
)

/**
 * 管理注册到 NativeWatermarkOverlayHost 的全屏水印层。
 *
 * @author ltty
 */
@Stable
class NativeWatermarkOverlayHostState {
    internal val layers = mutableStateMapOf<Long, NativeWatermarkOverlaySpec>()

    internal fun upsert(spec: NativeWatermarkOverlaySpec) {
        layers[spec.id] = spec
    }

    internal fun remove(id: Long) {
        layers.remove(id)
    }
}

/** 创建可复用的全屏 Watermark 覆盖层宿主状态。 */
@Composable
fun rememberNativeWatermarkOverlayHostState(): NativeWatermarkOverlayHostState {
    return remember { NativeWatermarkOverlayHostState() }
}

private val LocalNativeWatermarkOverlayHostState = staticCompositionLocalOf<NativeWatermarkOverlayHostState?> { null }

/**
 * 全屏 Watermark 覆盖层宿主，通常包在应用窗口内容的最外层。
 *
 * Compose Desktop 的 Popup 不能等价模拟浏览器 `pointer-events: none`，所以全屏水印通过
 * 同窗口 Canvas 覆盖层绘制，既能覆盖整个应用窗口，也不会拦截底层控件的鼠标事件。
 */
@Composable
fun NativeWatermarkOverlayHost(
    modifier: Modifier = Modifier,
    state: NativeWatermarkOverlayHostState = rememberNativeWatermarkOverlayHostState(),
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalNativeWatermarkOverlayHostState provides state) {
        Box(modifier = modifier) {
            content()
            state.layers.values
                .sortedWith(compareBy<NativeWatermarkOverlaySpec> { it.zIndex }.thenBy { it.id })
                .forEach { spec ->
                    NativeWatermarkLayer(
                        content = spec.content,
                        image = spec.image,
                        debug = spec.debug,
                        cross = spec.cross,
                        width = spec.width,
                        height = spec.height,
                        xGap = spec.xGap,
                        yGap = spec.yGap,
                        xOffset = spec.xOffset,
                        yOffset = spec.yOffset,
                        rotate = spec.rotate,
                        globalRotate = spec.globalRotate,
                        textAlign = spec.textAlign,
                        fontSize = spec.fontSize,
                        fontFamily = spec.fontFamily,
                        fontStyle = spec.fontStyle,
                        fontWeight = spec.fontWeight,
                        fontColor = spec.fontColor,
                        lineHeight = spec.lineHeight,
                        imageWidth = spec.imageWidth,
                        imageHeight = spec.imageHeight,
                        imageOpacity = spec.imageOpacity,
                        modifier = Modifier.matchParentSize().zIndex(spec.zIndex),
                    )
                }
        }
    }
}

/**
 * 水印覆盖层，对齐 Naive UI Watermark 的文本、图片、交错、全屏和整体旋转能力。
 *
 * Compose Desktop 没有 DOM 背景图和 CSS user-select；组件会在 Canvas 上重复绘制 tile，
 * `selectable = false` 时用 DisableSelection 阻止子内容文本选择。传入 image 时优先绘制图片，
 * 与 Naive UI 一致，不会在图片加载前退回绘制 content 文本。
 */
@Composable
fun NativeWatermark(
    modifier: Modifier = Modifier,
    content: String? = null,
    image: String? = null,
    cross: Boolean = false,
    debug: Boolean = false,
    fullscreen: Boolean = false,
    width: Dp = 32.dp,
    height: Dp = 32.dp,
    zIndex: Float = 10f,
    xGap: Dp = 0.dp,
    yGap: Dp = 0.dp,
    xOffset: Dp = 0.dp,
    yOffset: Dp = 0.dp,
    rotate: Float = 0f,
    globalRotate: Float = 0f,
    textAlign: NativeWatermarkTextAlign = NativeWatermarkTextAlign.Left,
    selectable: Boolean = true,
    fontSize: Dp = 14.dp,
    fontFamily: FontFamily? = null,
    fontStyle: NativeWatermarkFontStyle = NativeWatermarkFontStyle.Normal,
    fontWeight: Int = 400,
    fontColor: Color? = null,
    lineHeight: Dp = 14.dp,
    imageWidth: Dp? = null,
    imageHeight: Dp? = null,
    imageOpacity: Float = 1f,
    contentSlot: (@Composable BoxScope.() -> Unit)? = null,
) {
    val body: @Composable BoxScope.() -> Unit = {
        if (contentSlot != null) {
            if (selectable) {
                contentSlot()
            } else {
                DisableSelection { contentSlot() }
            }
        }
        NativeWatermarkLayer(
            content = content,
            image = image,
            debug = debug,
            cross = cross,
            width = width,
            height = height,
            xGap = xGap,
            yGap = yGap,
            xOffset = xOffset,
            yOffset = yOffset,
            rotate = rotate,
            globalRotate = globalRotate,
            textAlign = textAlign,
            fontSize = fontSize,
            fontFamily = fontFamily,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontColor = fontColor,
            lineHeight = lineHeight,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            imageOpacity = imageOpacity,
            modifier = Modifier.matchParentSize(),
        )
    }

    if (fullscreen && contentSlot == null) {
        val hostState = LocalNativeWatermarkOverlayHostState.current
        if (hostState != null) {
            val layerId = remember { NativeWatermarkLayerId.incrementAndGet() }
            val spec = NativeWatermarkOverlaySpec(
                id = layerId,
                content = content,
                image = image,
                cross = cross,
                debug = debug,
                width = width,
                height = height,
                zIndex = zIndex,
                xGap = xGap,
                yGap = yGap,
                xOffset = xOffset,
                yOffset = yOffset,
                rotate = rotate,
                globalRotate = globalRotate,
                textAlign = textAlign,
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontStyle = fontStyle,
                fontWeight = fontWeight,
                fontColor = fontColor,
                lineHeight = lineHeight,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                imageOpacity = imageOpacity,
            )
            SideEffect {
                hostState.upsert(spec)
            }
            DisposableEffect(hostState, layerId) {
                onDispose {
                    hostState.remove(layerId)
                }
            }
            return
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .zIndex(zIndex),
        ) {
            body()
        }
    } else {
        Box(
            modifier = modifier
                .then(if (fullscreen) Modifier.fillMaxSize() else Modifier)
                .zIndex(zIndex),
        ) {
            body()
        }
    }
}

@Composable
private fun NativeWatermarkLayer(
    content: String?,
    image: String?,
    debug: Boolean,
    cross: Boolean,
    width: Dp,
    height: Dp,
    xGap: Dp,
    yGap: Dp,
    xOffset: Dp,
    yOffset: Dp,
    rotate: Float,
    globalRotate: Float,
    textAlign: NativeWatermarkTextAlign,
    fontSize: Dp,
    fontFamily: FontFamily?,
    fontStyle: NativeWatermarkFontStyle,
    fontWeight: Int,
    fontColor: Color?,
    lineHeight: Dp,
    imageWidth: Dp?,
    imageHeight: Dp?,
    imageOpacity: Float,
    modifier: Modifier,
) {
    val tokens = NativeThemeDefaults.semantic.watermark
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val lines = remember(content) { content.orEmpty().split('\n') }
    val textStyle = TextStyle(
        color = fontColor ?: tokens.fontColor,
        fontSize = with(density) { fontSize.toSp() },
        lineHeight = with(density) { lineHeight.toSp() },
        fontFamily = fontFamily ?: tokens.fontFamily,
        fontStyle = fontStyle.toComposeFontStyle(),
        fontWeight = FontWeight(fontWeight),
        textAlign = textAlign.toComposeTextAlign(),
    )
    val textLayouts = remember(lines, textStyle) {
        lines.map { line ->
            textMeasurer.measure(AnnotatedString(line), style = textStyle)
        }
    }
    var imageBitmap by remember(image) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(image) {
        imageBitmap = if (image.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) { nativeWatermarkLoadBitmap(image) }
        }
    }

    Canvas(modifier = modifier) {
        val markWidth = width.toPx().coerceAtLeast(1f)
        val markHeight = height.toPx().coerceAtLeast(1f)
        val tileWidth = (width + xGap).toPx().coerceAtLeast(1f)
        val tileHeight = (height + yGap).toPx().coerceAtLeast(1f)
        val offset = Offset(xOffset.toPx(), yOffset.toPx())
        val bitmap = imageBitmap
        val imageRequested = !image.isNullOrBlank()
        val text = if (imageRequested) "" else content.orEmpty()
        val imageSize = bitmap?.let {
            nativeWatermarkImageSize(
                bitmap = it,
                imageWidth = imageWidth?.toPx(),
                imageHeight = imageHeight?.toPx(),
            )
        }
        if (text.isBlank() && bitmap == null && !debug) return@Canvas

        withTransform({
            if (globalRotate != 0f) {
                rotate(globalRotate, pivot = center)
            }
        }) {
            drawNativeWatermarkTiles(
                tileWidth = tileWidth,
                tileHeight = tileHeight,
                markWidth = markWidth,
                markHeight = markHeight,
                globalRotate = globalRotate,
                cross = cross,
                debug = debug,
                rotate = rotate,
                offset = offset,
                content = text,
                textLayouts = textLayouts,
                lineHeightPx = lineHeight.toPx(),
                textAlign = textAlign,
                bitmap = bitmap,
                imageSize = imageSize,
                imageOpacity = imageOpacity,
            )
        }
    }
}

private fun DrawScope.drawNativeWatermarkTiles(
    tileWidth: Float,
    tileHeight: Float,
    markWidth: Float,
    markHeight: Float,
    globalRotate: Float,
    cross: Boolean,
    debug: Boolean,
    rotate: Float,
    offset: Offset,
    content: String,
    textLayouts: List<TextLayoutResult>,
    lineHeightPx: Float,
    textAlign: NativeWatermarkTextAlign,
    bitmap: ImageBitmap?,
    imageSize: Size?,
    imageOpacity: Float,
) {
    val spill = when {
        globalRotate != 0f -> max(size.width, size.height) * 1.42f
        rotate != 0f || cross -> max(size.width, size.height) * 0.5f
        else -> 0f
    }
    val startX = -spill
    val startY = -spill
    val columns = ceil((size.width + spill * 2f) / tileWidth).toInt().coerceAtLeast(1)
    val rows = ceil((size.height + spill * 2f) / tileHeight).toInt().coerceAtLeast(1)
    repeat(rows) { row ->
        repeat(columns) { column ->
            val origin = Offset(startX + column * tileWidth, startY + row * tileHeight)
            drawNativeWatermarkTile(
                origin = origin,
                markWidth = markWidth,
                markHeight = markHeight,
                debug = debug,
                rotate = rotate,
                offset = offset,
                content = content,
                textLayouts = textLayouts,
                lineHeightPx = lineHeightPx,
                textAlign = textAlign,
                bitmap = bitmap,
                imageSize = imageSize,
                imageOpacity = imageOpacity,
            )
            if (cross) {
                drawNativeWatermarkTile(
                    origin = origin + Offset(markWidth / 2f, markHeight / 2f),
                    markWidth = markWidth,
                    markHeight = markHeight,
                    debug = false,
                    rotate = rotate,
                    offset = offset,
                    content = content,
                    textLayouts = textLayouts,
                    lineHeightPx = lineHeightPx,
                    textAlign = textAlign,
                    bitmap = bitmap,
                    imageSize = imageSize,
                    imageOpacity = imageOpacity,
                )
            }
        }
    }
}

private fun DrawScope.drawNativeWatermarkTile(
    origin: Offset,
    markWidth: Float,
    markHeight: Float,
    debug: Boolean,
    rotate: Float,
    offset: Offset,
    content: String,
    textLayouts: List<TextLayoutResult>,
    lineHeightPx: Float,
    textAlign: NativeWatermarkTextAlign,
    bitmap: ImageBitmap?,
    imageSize: Size?,
    imageOpacity: Float,
) {
    if (debug) {
        drawRect(Color.Gray, topLeft = origin, size = Size(markWidth, markHeight), style = Stroke(1f))
    }
    rotate(degrees = rotate, pivot = origin) {
        if (bitmap != null && imageSize != null) {
            drawImage(
                image = bitmap,
                srcSize = IntSize(bitmap.width, bitmap.height),
                dstOffset = IntOffset(
                    (origin.x + offset.x).roundToInt(),
                    (origin.y + offset.y).roundToInt(),
                ),
                dstSize = IntSize(imageSize.width.roundToInt().coerceAtLeast(1), imageSize.height.roundToInt().coerceAtLeast(1)),
                alpha = imageOpacity.coerceIn(0f, 1f),
            )
            return@rotate
        }
        if (content.isBlank()) return@rotate
        if (debug) {
            drawRect(Color.Green, topLeft = origin, size = Size(markWidth, markHeight), style = Stroke(1f))
        }
        val maxLineWidth = textLayouts.maxOfOrNull { it.size.width }?.toFloat() ?: 0f
        textLayouts.forEachIndexed { index, layout ->
            val alignOffset = when (textAlign) {
                NativeWatermarkTextAlign.Left -> 0f
                NativeWatermarkTextAlign.Center -> (maxLineWidth - layout.size.width) / 2f
                NativeWatermarkTextAlign.Right -> maxLineWidth - layout.size.width
            }
            drawText(
                textLayoutResult = layout,
                topLeft = origin + offset + Offset(alignOffset, lineHeightPx * index),
            )
        }
    }
}

private fun nativeWatermarkImageSize(
    bitmap: ImageBitmap,
    imageWidth: Float?,
    imageHeight: Float?,
): Size {
    val intrinsicWidth = bitmap.width.toFloat().coerceAtLeast(1f)
    val intrinsicHeight = bitmap.height.toFloat().coerceAtLeast(1f)
    val width = imageWidth ?: imageHeight?.let { intrinsicWidth * it / intrinsicHeight } ?: intrinsicWidth
    val height = imageHeight ?: imageWidth?.let { intrinsicHeight * it / intrinsicWidth } ?: intrinsicHeight
    return Size(width.coerceAtLeast(1f), height.coerceAtLeast(1f))
}

private fun NativeWatermarkFontStyle.toComposeFontStyle(): FontStyle {
    return when (this) {
        NativeWatermarkFontStyle.Normal -> FontStyle.Normal
        NativeWatermarkFontStyle.Italic,
        NativeWatermarkFontStyle.Oblique -> FontStyle.Italic
    }
}

private fun NativeWatermarkTextAlign.toComposeTextAlign(): TextAlign {
    return when (this) {
        NativeWatermarkTextAlign.Left -> TextAlign.Start
        NativeWatermarkTextAlign.Center -> TextAlign.Center
        NativeWatermarkTextAlign.Right -> TextAlign.End
    }
}

private fun nativeWatermarkLoadBitmap(src: String): ImageBitmap? {
    val bytes = nativeWatermarkReadBytes(src) ?: return null
    if (nativeWatermarkLooksSvg(src, bytes)) {
        return nativeWatermarkRenderSvg(bytes)
    }
    return runCatching {
        SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}

private fun nativeWatermarkReadBytes(src: String): ByteArray? {
    return runCatching {
        when {
            src.startsWith("http://", ignoreCase = true) ||
                src.startsWith("https://", ignoreCase = true) -> URI(src).toURL().readBytes()
            src.startsWith("file:", ignoreCase = true) -> File(URI(src)).readBytes()
            else -> File(src).takeIf { it.exists() && it.isFile }?.readBytes()
        }
    }.getOrNull()
}

private fun nativeWatermarkLooksSvg(src: String, bytes: ByteArray): Boolean {
    val path = src.substringBefore('?').substringBefore('#').lowercase()
    if (path.endsWith(".svg")) return true
    val header = bytes.decodeToString(endIndex = minOf(bytes.size, 256)).trimStart()
    return header.startsWith("<svg", ignoreCase = true) || header.contains("<svg", ignoreCase = true)
}

private fun nativeWatermarkRenderSvg(bytes: ByteArray): ImageBitmap? = runCatching {
    val surface = Surface.makeRasterN32Premul(128, 128)
    val dom = SVGDOM(Data.makeFromBytes(bytes))
    dom.root?.apply {
        width = SVGLength(128f, SVGLengthUnit.PX)
        height = SVGLength(128f, SVGLengthUnit.PX)
        if (viewBox == null) {
            viewBox = SkiaRect.makeXYWH(0f, 0f, 128f, 128f)
        }
    }
    dom.render(surface.canvas)
    surface.makeImageSnapshot().toComposeImageBitmap()
}.getOrNull()
