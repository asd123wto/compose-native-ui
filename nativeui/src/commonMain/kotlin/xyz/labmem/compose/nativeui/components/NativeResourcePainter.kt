package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import xyz.labmem.compose.nativeui.generated.resources.Res

private object NativeResourceBitmapCache {
    private val bitmaps = mutableMapOf<String, ImageBitmap>()

    fun get(path: String): ImageBitmap? = bitmaps[path]

    fun put(path: String, bitmap: ImageBitmap) {
        bitmaps[path] = bitmap
    }
}

/** Loads bundled SVG and raster resources through NativeUI's cross-platform image decoder. */
@Composable
internal fun rememberNativeResourcePainter(resourcePath: String): Painter? {
    var bitmap by remember(resourcePath) {
        mutableStateOf(NativeResourceBitmapCache.get(resourcePath))
    }
    LaunchedEffect(resourcePath) {
        if (bitmap == null) {
            nativeImageLoadBitmap(Res.getUri(resourcePath), rasterSize = null)?.let { loaded ->
                NativeResourceBitmapCache.put(resourcePath, loaded)
                bitmap = loaded
            }
        }
    }
    return bitmap?.let { loaded ->
        remember(loaded) { BitmapPainter(loaded) }
    }
}
