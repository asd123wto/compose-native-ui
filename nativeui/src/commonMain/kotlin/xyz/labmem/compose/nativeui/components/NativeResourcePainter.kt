package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import xyz.labmem.compose.nativeui.generated.resources.Res

/** Loads bundled SVG and raster resources through NativeUI's cross-platform image decoder. */
@Composable
internal fun rememberNativeResourcePainter(resourcePath: String): Painter? {
    var bitmap by remember(resourcePath) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(resourcePath) {
        if (bitmap == null) {
            bitmap = nativeImageLoadBitmap(Res.getUri(resourcePath), rasterSize = null)
        }
    }
    return bitmap?.let { loaded ->
        remember(loaded) { BitmapPainter(loaded) }
    }
}
