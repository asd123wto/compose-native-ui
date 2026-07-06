package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.*
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.generated.resources.logo_nativeui
import xyz.labmem.compose.nativeui.i18n.NativeI18nRuntime
import xyz.labmem.compose.nativeui.theme.NativeConfig
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeTheme
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativexicons.NativeXIconsBootstrap
import java.awt.EventQueue
import java.awt.Frame
import androidx.compose.ui.Alignment as UiAlignment
import xyz.labmem.compose.nativeui.generated.resources.Res as NativeUiRes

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
        var windowVisible by remember { mutableStateOf(true) }
        var windowActivationSeed by remember { mutableStateOf(0) }
        var mainWindow by remember { mutableStateOf<Frame?>(null) }
        val trayController = remember { DemoDesktopTrayController() }
        val appScope = rememberCoroutineScope()
        val traySupported = remember { DemoDesktopTrayController.isSupported() }
        var trayInstalled by remember { mutableStateOf(false) }
        val windowState = rememberWindowState(
            position = WindowPosition.Aligned(UiAlignment.Center),
            size = DpSize(1660.dp, 1000.dp),
        )
        val appIcon = painterResource(NativeUiRes.drawable.logo_nativeui)
        val activeLocale = language.locale
        val systemDark = isSystemInDarkTheme()
        val useDarkTheme = when (themeMode) {
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
            ThemeMode.System -> systemDark
        }
        val appTitle = activeLocale.demoMessage("demo.desktop.title", fallback = "NativeUI Desktop")
        val trayAvailable = traySupported && trayInstalled
        val latestTrayAvailable = rememberUpdatedState(trayAvailable)
        val latestWindowVisible = rememberUpdatedState(windowVisible)
        val latestMainWindow = rememberUpdatedState(mainWindow)
        val latestActiveLocale = rememberUpdatedState(activeLocale)

        LaunchedEffect(trayController, traySupported) {
            trayInstalled = if (traySupported) {
                withContext(Dispatchers.IO) {
                    trayController.install()
                }
            } else {
                false
            }
            StartupTrace.mark("desktop tray supported=$traySupported installed=$trayInstalled")
        }
        DisposableEffect(trayController) {
            onDispose {
                StartupTrace.mark("desktop tray disposed")
                trayController.dispose()
                trayInstalled = false
            }
        }
        if (trayAvailable) {
            LaunchedEffect(trayController) {
                awaitCancellation()
            }
        }

        fun runOnComposeScope(action: () -> Unit) {
            appScope.launch {
                action()
            }
        }

        lateinit var showMainWindowAction: () -> Unit
        lateinit var hideToTrayAction: () -> Unit

        fun sendSystemNotification(
            titleKey: String = "demo.desktop.notification.sampleTitle",
            messageKey: String = "demo.desktop.notification.sampleMessage",
            titleFallback: String = "NativeUI Desktop",
            messageFallback: String = "这是一条来自 Compose Desktop 托盘的系统通知。",
            type: DemoDesktopTrayNotificationType = DemoDesktopTrayNotificationType.Info,
        ) {
            if (!latestTrayAvailable.value) return
            val locale = latestActiveLocale.value
            trayController.sendNotification(
                title = locale.demoMessage(titleKey, fallback = titleFallback),
                message = locale.demoMessage(messageKey, fallback = messageFallback),
                type = type,
            )
        }

        fun updateTrayMenu(windowVisibleValue: Boolean = latestWindowVisible.value) {
            if (!latestTrayAvailable.value) return
            val locale = latestActiveLocale.value
            trayController.update(
                DemoDesktopTrayMenuState(
                    tooltip = locale.demoMessage("demo.desktop.title", fallback = "NativeUI Desktop"),
                    windowVisible = windowVisibleValue,
                    showText = locale.demoMessage("demo.desktop.tray.show", fallback = "显示窗口"),
                    hideText = locale.demoMessage("demo.desktop.tray.hide", fallback = "隐藏到托盘"),
                    notifyText = locale.demoMessage("demo.desktop.tray.notify", fallback = "发送系统通知"),
                    exitText = locale.demoMessage("demo.desktop.tray.exit", fallback = "退出"),
                    onShowWindow = { runOnComposeScope { showMainWindowAction() } },
                    onHideWindow = { runOnComposeScope { hideToTrayAction() } },
                    onNotify = { runOnComposeScope { sendSystemNotification() } },
                    onExit = { runOnComposeScope { exitApplication() } },
                ),
            )
        }

        showMainWindowAction = {
            windowVisible = true
            windowActivationSeed += 1
            updateTrayMenu(windowVisibleValue = true)
            activateWindow(latestMainWindow.value)
        }

        hideToTrayAction = {
            StartupTrace.mark(
                "desktop tray hide requested available=${latestTrayAvailable.value} " +
                    "visible=${latestWindowVisible.value} window=${latestMainWindow.value != null}",
            )
            if (!latestTrayAvailable.value) {
                exitApplication()
            } else if (latestWindowVisible.value) {
                windowVisible = false
                updateTrayMenu(windowVisibleValue = false)
                latestMainWindow.value?.let(::hideWindow)
                sendSystemNotification(
                    titleKey = "demo.desktop.tray.hiddenTitle",
                    messageKey = "demo.desktop.tray.hiddenMessage",
                    titleFallback = "NativeUI 已在后台运行",
                    messageFallback = "可以从系统托盘恢复窗口或退出应用。",
                    type = DemoDesktopTrayNotificationType.Info,
                )
            }
        }

        LaunchedEffect(trayAvailable, appTitle, windowVisible, language) {
            updateTrayMenu(windowVisibleValue = windowVisible)
        }

        Window(
            onCloseRequest = { hideToTrayAction() },
            title = appTitle,
            state = windowState,
            icon = appIcon,
            onPreviewKeyEvent = { event ->
                if (event.type == KeyEventType.KeyDown && event.isCtrlPressed && event.key == Key.F) {
                    searchShortcutSeed += 1
                    true
                } else {
                    false
                }
            },
        ) {
            DisposableEffect(window) {
                mainWindow = window
                onDispose {
                    if (mainWindow === window) {
                        mainWindow = null
                    }
                }
            }
            LaunchedEffect(windowActivationSeed, windowVisible) {
                if (windowVisible) {
                    activateWindow(window)
                }
            }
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
                        onSystemNotificationRequest = if (trayAvailable) {
                            { sendSystemNotification() }
                        } else {
                            null
                        },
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

private fun hideWindow(window: Frame) {
    runOnAwtEventQueue {
        window.isVisible = false
    }
}

private fun activateWindow(window: Frame?) {
    val target = window ?: return
    runOnAwtEventQueue {
        if ((target.extendedState and Frame.ICONIFIED) != 0) {
            target.extendedState = target.extendedState and Frame.ICONIFIED.inv()
        }
        target.isVisible = true
        target.toFront()
        target.requestFocus()
    }
}

private fun runOnAwtEventQueue(action: () -> Unit) {
    if (EventQueue.isDispatchThread()) {
        action()
    } else {
        EventQueue.invokeLater(action)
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
