package xyz.labmem.compose.nativeui.components

internal data class NativeColorPickerPlatformColor(
    val red: Int,
    val green: Int,
    val blue: Int,
    val alpha: Float = 1f,
)

internal expect fun nativeColorPickerParseNamedColor(name: String): NativeColorPickerPlatformColor?

internal expect fun nativeColorPickerShowNativeChooser(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
): NativeColorPickerPlatformColor?

internal expect fun nativeColorPickerShowNativeChooserAsync(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
    onSelected: (NativeColorPickerPlatformColor?) -> Unit,
)

internal fun nativeColorPickerParseNamedColorFallback(name: String): NativeColorPickerPlatformColor? {
    val trimmed = name.trim().lowercase()
    if (trimmed == "transparent") return NativeColorPickerPlatformColor(0, 0, 0, 0f)
    val hex = nativeColorPickerCssNamedColors[trimmed] ?: return null
    return NativeColorPickerPlatformColor(
        red = (hex shr 16) and 0xff,
        green = (hex shr 8) and 0xff,
        blue = hex and 0xff,
        alpha = 1f,
    )
}

private val nativeColorPickerCssNamedColors = mapOf(
    "black" to 0x000000,
    "silver" to 0xc0c0c0,
    "gray" to 0x808080,
    "grey" to 0x808080,
    "white" to 0xffffff,
    "maroon" to 0x800000,
    "red" to 0xff0000,
    "purple" to 0x800080,
    "fuchsia" to 0xff00ff,
    "magenta" to 0xff00ff,
    "green" to 0x008000,
    "lime" to 0x00ff00,
    "olive" to 0x808000,
    "yellow" to 0xffff00,
    "navy" to 0x000080,
    "blue" to 0x0000ff,
    "teal" to 0x008080,
    "aqua" to 0x00ffff,
    "cyan" to 0x00ffff,
    "orange" to 0xffa500,
    "pink" to 0xffc0cb,
    "brown" to 0xa52a2a,
    "gold" to 0xffd700,
    "coral" to 0xff7f50,
    "tomato" to 0xff6347,
    "salmon" to 0xfa8072,
    "violet" to 0xee82ee,
    "indigo" to 0x4b0082,
    "turquoise" to 0x40e0d0,
    "rebeccapurple" to 0x663399,
)
