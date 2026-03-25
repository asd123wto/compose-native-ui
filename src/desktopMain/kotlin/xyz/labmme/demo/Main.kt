package xyz.labmme.demo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import xyz.labmme.nativeui.demo.RebuiltApp
import xyz.labmme.nativeui.theme.NativeTheme

enum class ThemeMode { Light, Dark, System }

private const val WindowIconSvg = "svg/nativeui_logo.svg"

fun main() = application {
    var themeMode by remember { mutableStateOf(ThemeMode.System) }
    val windowState = rememberWindowState(size = DpSize(1220.dp, 820.dp))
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
        icon = painterResource(WindowIconSvg),
    ) {
        NativeTheme(darkTheme = useDarkTheme) {
            RebuiltApp(
                themeMode = themeMode,
                onThemeModeChange = { themeMode = it },
            )
        }
    }
}
