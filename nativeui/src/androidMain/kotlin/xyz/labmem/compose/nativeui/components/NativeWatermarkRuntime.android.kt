package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize

internal actual suspend fun nativeWatermarkLoadBitmap(src: String): ImageBitmap? {
    return nativeAndroidLoadImageBitmap(
        src = src,
        rasterSize = IntSize(128, 128),
        defaultSvgSize = IntSize(128, 128),
    ).getOrNull()
}
