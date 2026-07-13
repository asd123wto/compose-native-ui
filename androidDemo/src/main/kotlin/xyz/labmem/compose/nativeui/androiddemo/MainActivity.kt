package xyz.labmem.compose.nativeui.androiddemo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import xyz.labmem.compose.nativeui.components.NativeAndroidColorPickerBridge
import xyz.labmem.compose.nativeui.components.NativeAndroidImageBridge
import xyz.labmem.compose.nativeui.components.NativeAndroidSystemNotificationBridge
import xyz.labmem.compose.nativeui.components.NativeAndroidUploadBridge
import xyz.labmem.compose.nativeui.core.LocalNativeExternalUriHandler
import xyz.labmem.compose.nativeui.core.NativeAndroidExternalUriHandler
import xyz.labmem.compose.nativeui.demo.NativeUiDemoApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        NativeAndroidColorPickerBridge(this)
        NativeAndroidImageBridge(this)
        NativeAndroidSystemNotificationBridge(this)
        NativeAndroidUploadBridge(this)
        setContent {
            CompositionLocalProvider(
                LocalNativeExternalUriHandler provides NativeAndroidExternalUriHandler(this@MainActivity),
            ) {
                NativeUiDemoApp(
                    contentModifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    onDarkThemeChanged = ::updateSystemBars,
                )
            }
        }
    }

    private fun updateSystemBars(useDarkTheme: Boolean) {
        val style = if (useDarkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B),
            )
        }
        enableEdgeToEdge(
            statusBarStyle = style,
            navigationBarStyle = style,
        )
    }
}
