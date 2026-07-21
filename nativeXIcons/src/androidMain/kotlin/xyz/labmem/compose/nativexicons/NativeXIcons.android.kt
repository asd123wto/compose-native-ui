package xyz.labmem.compose.nativexicons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntSize
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import xyz.labmem.compose.nativexicons.generated.resources.Res
import java.io.InputStream

internal actual fun nativeXIconsConfigureInstallRoot(root: Any?) = Unit

internal actual fun nativeXIconsManifestCacheKey(path: String): String = "android:$path"

internal actual fun nativeXIconsReadManifestLines(path: String): List<String> = emptyList()

@Composable
actual fun rememberNativeXIconPainter(
    resourcePath: String,
    tint: Color,
): Painter? {
    var painter by remember(resourcePath) { mutableStateOf<Painter?>(null) }
    LaunchedEffect(resourcePath, tint) {
        val loadedPainter = withContext(Dispatchers.Default) {
            val bytes = NativeXIconsAndroidBundle.bytes(resourcePath) ?: return@withContext null
            nativeXIconsAndroidSvgPainter(bytes, tint)
        }
        if (loadedPainter != null) painter = loadedPainter
    }
    return painter
}

private object NativeXIconsAndroidBundle {
    @Volatile
    private var archive: NativeXIconsStoredZipArchive? = null
    private val archiveMutex = Mutex()

    suspend fun bytes(path: String): ByteArray? {
        val loaded = archive ?: archiveMutex.withLock {
            archive ?: readBundleBytes()
                ?.let(::NativeXIconsStoredZipArchive)
                ?.also { archive = it }
        } ?: return null
        return loaded.read(path)
    }

    private suspend fun readBundleBytes(): ByteArray? {
        return runCatching {
            Res.readBytes("files/xicons/xicons-bundle.zip")
        }.getOrElse {
            withContext(Dispatchers.IO) {
                openClasspathResource("files/xicons/xicons-bundle.zip")?.use(InputStream::readBytes)
            }
        }
    }

    private fun openClasspathResource(path: String): InputStream? {
        val normalized = path.trimStart('/')
        val contextLoader = Thread.currentThread().contextClassLoader
        return contextLoader?.getResourceAsStream(normalized)
            ?: NativeXIcons::class.java.classLoader?.getResourceAsStream(normalized)
    }
}

private fun nativeXIconsAndroidSvgPainter(
    bytes: ByteArray,
    tint: Color,
): Painter? = runCatching {
    val svgText = bytes.decodeToString()
        .replace("currentColor", tint.toSvgColor())
    val svg = SVG.getFromString(svgText)
    val size = nativeXIconsAndroidResolveSize(svg)
    val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    svg.renderToCanvas(canvas, RectF(0f, 0f, size.width.toFloat(), size.height.toFloat()))
    BitmapPainter(bitmap.asImageBitmap())
}.getOrNull()

private fun nativeXIconsAndroidResolveSize(svg: SVG): IntSize {
    val viewBox = svg.documentViewBox
    val width = svg.documentWidth
        .takeIf { it.isFinite() && it > 0f }
        ?: viewBox?.width()?.takeIf { it.isFinite() && it > 0f }
        ?: 128f
    val height = svg.documentHeight
        .takeIf { it.isFinite() && it > 0f }
        ?: viewBox?.height()?.takeIf { it.isFinite() && it > 0f }
        ?: 128f
    return IntSize(
        width = width.toInt().coerceIn(1, 512),
        height = height.toInt().coerceIn(1, 512),
    )
}

private fun Color.toSvgColor(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "rgba($r,$g,$b,$alpha)"
}
