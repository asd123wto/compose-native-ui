package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.graphics.ImageBitmap

internal expect suspend fun nativeWatermarkLoadBitmap(src: String): ImageBitmap?
