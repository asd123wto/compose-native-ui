package xyz.labmem.compose.nativetwemoji

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntSize
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.labmem.compose.nativetwemoji.generated.resources.Res
import java.io.InputStream

internal actual fun nativeTwemojiConfigureInstallRoot(root: Any?) = Unit

internal actual fun nativeTwemojiManifestCacheKey(path: String): String = "android:$path"

internal actual fun nativeTwemojiReadManifestLines(path: String): List<String> = emptyList()

@Composable
actual fun rememberNativeTwemojiPainter(resourcePath: String): Painter? {
    var painter by remember(resourcePath) { mutableStateOf<Painter?>(null) }
    LaunchedEffect(resourcePath) {
        painter = withContext(Dispatchers.Default) {
            val bytes = NativeTwemojiAndroidBundle.bytes(resourcePath) ?: return@withContext null
            nativeTwemojiAndroidSvgPainter(bytes)
        }
    }
    return painter
}

private object NativeTwemojiAndroidBundle {
    private var archive: NativeTwemojiStoredZipArchive? = null

    suspend fun bytes(path: String): ByteArray? {
        val loaded = archive ?: NativeTwemojiStoredZipArchive(
            readBundleBytes() ?: return null,
        ).also { archive = it }
        return loaded.read(path)
    }

    private suspend fun readBundleBytes(): ByteArray? {
        return runCatching {
            Res.readBytes("files/twemoji/twemoji-bundle.zip")
        }.getOrElse {
            withContext(Dispatchers.IO) {
                openClasspathResource("files/twemoji/twemoji-bundle.zip")?.use(InputStream::readBytes)
            }
        }
    }

    private fun openClasspathResource(path: String): InputStream? {
        val normalized = path.trimStart('/')
        val contextLoader = Thread.currentThread().contextClassLoader
        return contextLoader?.getResourceAsStream(normalized)
            ?: NativeTwemoji::class.java.classLoader?.getResourceAsStream(normalized)
    }
}

private fun nativeTwemojiAndroidSvgPainter(bytes: ByteArray): Painter? = runCatching {
    val svg = SVG.getFromString(bytes.decodeToString())
    val size = nativeTwemojiAndroidResolveSize(svg)
    val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    svg.renderToCanvas(canvas, RectF(0f, 0f, size.width.toFloat(), size.height.toFloat()))
    BitmapPainter(bitmap.asImageBitmap())
}.getOrNull()

private fun nativeTwemojiAndroidResolveSize(svg: SVG): IntSize {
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
