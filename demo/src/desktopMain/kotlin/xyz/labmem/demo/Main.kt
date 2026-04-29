package xyz.labmem.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.Alignment as UiAlignment
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.logo_nativeui
import xyz.labmem.nativeui.demo.RebuiltApp
import xyz.labmem.nativeui.i18n.NativeI18nRuntime
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeLocale
import xyz.labmem.nativeui.theme.NativeTheme
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativexicons.NativeXIconsBootstrap

enum class ThemeMode { Light, Dark, System }

enum class DemoLanguage(
    val localeTag: String,
) {
    ZhCN("zh-CN"),
    EnUS("en-US");

    val locale: NativeLocale
        get() = NativeLocale.forLocaleTag(localeTag)
}

fun main() {
    StartupTrace.mark("main entered")
    val startupSplash = StartupSplash.show()
    startupSplash.update("正在启动演示程序", "正在创建启动窗口...", 0.08f)
    StartupTrace.mark("startup splash shown")

    val startupFailure = runBlocking {
        runCatching {
            StartupTrace.mark("bootstrap started")
            startupSplash.update("正在准备图标资源", "正在检查本地缓存...", 0.16f)
            NativeXIconsBootstrap.ensureInstalled(
                appName = "NativeUI Desktop",
                onProgress = { progress ->
                    val progressValue = 0.16f + ((progress.fraction ?: 0f).coerceIn(0f, 1f) * 0.44f)
                    startupSplash.update(progress.stage, progress.detail, progressValue)
                },
            )
            startupSplash.update("正在加载语言包", "正在载入 NativeUI 组件文案...", 0.58f)
            val nativeI18nResult = NativeI18nRuntime.loadNativeUiDefaults()
            if (!nativeI18nResult.successful) {
                error("NativeUI i18n: ${nativeI18nResult.errors.joinToString()}")
            }

            startupSplash.update("正在加载语言包", "正在载入 demo 项目文案...", 0.62f)
            val demoI18nResult = DemoI18n.load()
            if (!demoI18nResult.successful) {
                error("Demo i18n: ${demoI18nResult.errors.joinToString()}")
            }
            StartupTrace.mark("bootstrap finished")
        }.exceptionOrNull()
    }

    application {
        StartupTrace.mark("compose application entered")
        val startupLocale = NativeLocale.zhCN()
        startupSplash.update(
            startupLocale.t("demo.startup.composeStage", fallback = "正在初始化 Compose"),
            startupLocale.t("demo.startup.composeDetail", fallback = "正在装配 Compose Desktop 运行环境..."),
            0.70f,
        )

        var themeMode by remember { mutableStateOf(ThemeMode.System) }
        var language by remember { mutableStateOf(DemoLanguage.ZhCN) }
        var searchShortcutSeed by remember { mutableStateOf(0) }
        val windowState = rememberWindowState(
            position = WindowPosition.Aligned(UiAlignment.Center),
            size = DpSize(1440.dp, 1000.dp),
        )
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
            onPreviewKeyEvent = { event ->
                if (event.type == KeyEventType.KeyDown && event.isCtrlPressed && event.key == Key.F) {
                    searchShortcutSeed += 1
                    true
                } else {
                    false
                }
            },
        ) {
            StartupTrace.mark("window content entered")
            startupSplash.update(
                startupLocale.t("demo.startup.windowStage", fallback = "主窗口已创建"),
                startupLocale.t("demo.startup.windowDetail", fallback = "正在挂载界面内容..."),
                0.82f,
            )
            NativeTheme(
                darkTheme = useDarkTheme,
                config = NativeConfig(locale = language.locale),
            ) {
                if (startupFailure == null) {
                    RebuiltApp(
                        themeMode = themeMode,
                        onThemeModeChange = { themeMode = it },
                        language = language,
                        onLanguageChange = { language = it },
                        searchShortcutSignal = searchShortcutSeed,
                        startupSplash = startupSplash,
                    )
                } else {
                    val failureMessage = startupFailure.message
                        ?: startupLocale.t("demo.startup.unknownError", fallback = "未知错误")
                    startupSplash.update(
                        startupLocale.t("demo.startup.startupFailure", fallback = "启动初始化失败"),
                        failureMessage,
                        1.0f,
                    )
                    StartupFailurePage(failureMessage)
                }
            }
        }
    }
}

@Composable
private fun StartupFailurePage(
    message: String,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.body),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            color = palette.text,
            fontSize = 14.sp,
        )
    }
}
