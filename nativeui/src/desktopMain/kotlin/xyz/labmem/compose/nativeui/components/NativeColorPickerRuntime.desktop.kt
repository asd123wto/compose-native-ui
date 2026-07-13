package xyz.labmem.compose.nativeui.components

import javax.swing.JColorChooser
import javax.swing.text.html.StyleSheet
import java.awt.Color as AwtColor

private val NativeColorPickerCssColorParser = StyleSheet()

internal actual fun nativeColorPickerParseNamedColor(name: String): NativeColorPickerPlatformColor? {
    val trimmed = name.trim().lowercase()
    if (trimmed == "transparent") return NativeColorPickerPlatformColor(0, 0, 0, 0f)
    val awtColor = NativeColorPickerCssColorParser.stringToColor(trimmed)
        ?: return nativeColorPickerParseNamedColorFallback(trimmed)
    return NativeColorPickerPlatformColor(awtColor.red, awtColor.green, awtColor.blue, 1f)
}

internal actual fun nativeColorPickerShowNativeChooser(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
): NativeColorPickerPlatformColor? {
    val selected = JColorChooser.showDialog(
        null,
        title,
        AwtColor(red.coerceIn(0, 255), green.coerceIn(0, 255), blue.coerceIn(0, 255)),
    ) ?: return null
    return NativeColorPickerPlatformColor(selected.red, selected.green, selected.blue, 1f)
}

internal actual fun nativeColorPickerShowNativeChooserAsync(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
    onSelected: (NativeColorPickerPlatformColor?) -> Unit,
) {
    onSelected(nativeColorPickerShowNativeChooser(title, red, green, blue))
}
