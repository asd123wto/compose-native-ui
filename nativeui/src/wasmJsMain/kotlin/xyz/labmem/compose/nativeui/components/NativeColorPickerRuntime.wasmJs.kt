@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

internal actual fun nativeColorPickerParseNamedColor(name: String): NativeColorPickerPlatformColor? {
    return nativeColorPickerParseNamedColorFallback(name)
}

internal actual fun nativeColorPickerShowNativeChooser(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
): NativeColorPickerPlatformColor? = null

internal actual fun nativeColorPickerShowNativeChooserAsync(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
    onSelected: (NativeColorPickerPlatformColor?) -> Unit,
) {
    nativeWasmShowColorPicker(red, green, blue) { value ->
        onSelected(value?.toNativeColorPickerPlatformColor())
    }
}

private fun String.toNativeColorPickerPlatformColor(): NativeColorPickerPlatformColor? {
    val hex = trim().removePrefix("#")
    if (hex.length != 6) return null
    val value = hex.toIntOrNull(16) ?: return null
    return NativeColorPickerPlatformColor(
        red = (value shr 16) and 0xff,
        green = (value shr 8) and 0xff,
        blue = value and 0xff,
        alpha = 1f,
    )
}

@JsFun(
    """
    (red, green, blue, callback) => {
      try {
        if (typeof document === 'undefined') {
          callback(null);
          return;
        }
        const input = document.createElement('input');
        const toHex = (channel) => {
          const next = Math.max(0, Math.min(255, Number(channel) || 0));
          return next.toString(16).padStart(2, '0');
        };
        input.type = 'color';
        input.value = '#' + toHex(red) + toHex(green) + toHex(blue);
        input.style.position = 'fixed';
        input.style.left = '-10000px';
        input.style.top = '-10000px';
        input.style.opacity = '0';
        input.style.width = '1px';
        input.style.height = '1px';
        input.setAttribute('aria-hidden', 'true');
        let settled = false;
        const cleanup = () => {
          setTimeout(() => {
            input.onchange = null;
            input.oncancel = null;
            input.remove();
          }, 0);
        };
        input.onchange = () => {
          if (settled) return;
          settled = true;
          callback(input.value || null);
          cleanup();
        };
        input.oncancel = () => {
          if (settled) return;
          settled = true;
          callback(null);
          cleanup();
        };
        document.body.appendChild(input);
        input.click();
      } catch (_) {
        callback(null);
      }
    }
    """,
)
private external fun nativeWasmShowColorPicker(
    red: Int,
    green: Int,
    blue: Int,
    callback: (String?) -> Unit,
)
