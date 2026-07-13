package xyz.labmem.compose.nativeui.demo

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativexicons.NativeXIcon
import xyz.labmem.compose.nativexicons.NativeXIconRef
import xyz.labmem.compose.nativexicons.NativeXIcons

internal fun requireDemoXIcon(key: String): NativeXIconRef {
    return requireNotNull(NativeXIcons[key]) { "Missing nativeXIcon: $key" }
}

@Composable
internal fun DemoXIcon(
    key: String,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null,
) {
    val icon = remember(key) { requireDemoXIcon(key) }
    NativeXIcon(
        icon = icon,
        modifier = modifier,
        size = size,
        tint = tint,
        contentDescription = contentDescription,
    )
}
