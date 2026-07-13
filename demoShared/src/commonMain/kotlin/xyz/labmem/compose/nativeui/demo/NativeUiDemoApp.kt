package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeSpin
import xyz.labmem.compose.nativeui.i18n.NativeI18nLoadResult
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeTheme
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * Shared full documentation app used by Android, Web and Desktop hosts.
 *
 * [contentModifier] is applied inside the theme-colored window backdrop so hosts can inset interactive content
 * without leaving transparent system-bar regions outside the active theme. Web may pass [initialI18nResult]
 * after preloading Compose Resources before mounting the viewport.
 */
@Composable
fun NativeUiDemoApp(
    contentModifier: Modifier = Modifier,
    initialI18nResult: NativeI18nLoadResult? = null,
    initialThemeMode: ThemeMode = ThemeMode.System,
    initialLanguage: DemoLanguage = DemoLanguage.ZhCN,
    searchShortcutSignal: Int = 0,
    onSystemNotificationRequest: (() -> Unit)? = null,
    onDarkThemeChanged: (Boolean) -> Unit = {},
    startupSplash: DemoStartupHandle = NoopDemoStartupHandle,
    onTrace: (String) -> Unit = {},
) {
    var themeMode by remember { mutableStateOf(initialThemeMode) }
    var language by remember { mutableStateOf(initialLanguage) }
    var i18nResult by remember(initialI18nResult) { mutableStateOf(initialI18nResult) }
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> systemDark
    }

    LaunchedEffect(initialI18nResult) {
        if (initialI18nResult != null) return@LaunchedEffect
        onTrace("shared i18n bootstrap started")
        i18nResult = DemoI18n.loadBundled()
        onTrace("shared i18n bootstrap finished")
    }
    LaunchedEffect(useDarkTheme) {
        onDarkThemeChanged(useDarkTheme)
    }

    NativeTheme(
        darkTheme = useDarkTheme,
        config = NativeConfig(locale = language.locale),
    ) {
        DemoTypography {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NativeThemeDefaults.palette.body),
            ) {
                Box(modifier = Modifier.fillMaxSize().then(contentModifier)) {
                    when (val result = i18nResult) {
                        null -> DemoBootstrapPage()
                        else -> if (result.successful) {
                            RebuiltApp(
                                themeMode = themeMode,
                                onThemeModeChange = { themeMode = it },
                                language = language,
                                onLanguageChange = { language = it },
                                searchShortcutSignal = searchShortcutSignal,
                                onSystemNotificationRequest = onSystemNotificationRequest,
                                startupSplash = startupSplash,
                                onTrace = onTrace,
                            )
                        } else {
                            DemoBootstrapFailure(result.errors.joinToString("\n"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoBootstrapPage() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NativeThemeDefaults.palette.body),
        contentAlignment = Alignment.Center,
    ) {
        NativeSpin(size = 34.dp, description = "Loading NativeUI docs")
    }
}

@Composable
private fun DemoBootstrapFailure(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NativeThemeDefaults.palette.body),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = message, color = NativeThemeDefaults.palette.error)
    }
}
