package xyz.labmem.demo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.logo_nativeui
import xyz.labmem.nativeui.demo.RebuiltApp
import xyz.labmem.nativeui.theme.NativeTheme

enum class ThemeMode { Light, Dark, System }

fun main() = application {
    var themeMode by remember { mutableStateOf(ThemeMode.System) }
    val windowState = rememberWindowState(size = DpSize(1440.dp, 1000.dp))
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> systemDark
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "NativeUI Desktop",
        state = windowState,
        icon = painterResource(Res.drawable.logo_nativeui),
    ) {
        NativeTheme(darkTheme = useDarkTheme) {
            RebuiltApp(
                themeMode = themeMode,
                onThemeModeChange = { themeMode = it },
            )
        }
    }
}
