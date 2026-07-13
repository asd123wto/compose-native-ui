package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize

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
        error = {},
    )
}
