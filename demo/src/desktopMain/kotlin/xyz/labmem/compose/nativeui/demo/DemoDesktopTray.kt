package xyz.labmem.compose.nativeui.demo

import com.sun.jna.Callback
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import dorkbox.systemTray.MenuItem as DorkboxMenuItem
import dorkbox.systemTray.Separator as DorkboxSeparator
import dorkbox.systemTray.SystemTray as DorkboxSystemTray
import java.awt.Color
import java.awt.EventQueue
import java.awt.Graphics2D
import java.awt.Image
import java.awt.MenuItem
import java.awt.PopupMenu
import java.awt.RenderingHints
import java.awt.SystemTray as AwtSystemTray
import java.awt.TrayIcon as AwtTrayIcon
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.image.BufferedImage
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import javax.imageio.ImageIO
import javax.swing.SwingUtilities
import xyz.labmem.compose.nativeui.components.NativeSystemNotificationManager
import xyz.labmem.compose.nativeui.components.NativeSystemNotificationType

internal enum class DemoDesktopTrayNotificationType {
    None,
    Info,
    Warning,
    Error,
}

internal data class DemoDesktopTrayMenuState(
    val tooltip: String,
    val windowVisible: Boolean,
    val showText: String,
    val hideText: String,
    val notifyText: String,
    val exitText: String,
    val onShowWindow: () -> Unit,
    val onHideWindow: () -> Unit,
    val onNotify: () -> Unit,
    val onExit: () -> Unit,
)

internal class DemoDesktopTrayController {
    private enum class Backend {
        None,
        AppIndicator,
        Dorkbox,
        Awt,
    }

    private var backend = Backend.None
    private var appIndicatorTray: AppIndicatorTrayBackend? = null
    private var dorkboxTray: DorkboxSystemTray? = null
    private var awtTrayIcon: AwtTrayIcon? = null
    private var awtPopupMenu: PopupMenu? = null
    @Volatile
    private var menuState: DemoDesktopTrayMenuState? = null

    fun install(timeoutMillis: Long = 3_500L): Boolean {
        if (backend != Backend.None) return true
        if (isLinuxHost()) {
            return installAppIndicatorTray(timeoutMillis) ||
                installDorkboxTrayWithTimeout(timeoutMillis) ||
                installLinuxAwtTrayIfExplicitlyAllowed()
        }
        return installDorkboxTrayWithTimeout(timeoutMillis) || installAwtTray()
    }

    fun update(state: DemoDesktopTrayMenuState) {
        menuState = state
        when (backend) {
            Backend.AppIndicator -> appIndicatorTray?.update(state)
            Backend.Dorkbox -> updateDorkboxTray(state)
            Backend.Awt -> updateAwtTray(state)
            Backend.None -> Unit
        }
    }

    fun sendNotification(
        title: String,
        message: String,
        type: DemoDesktopTrayNotificationType = DemoDesktopTrayNotificationType.Info,
    ): Boolean {
        return NativeSystemNotificationManager.notify(
            title = title,
            content = message,
            type = type.toNativeNotificationType(),
        )
    }

    fun dispose() {
        when (backend) {
            Backend.AppIndicator -> appIndicatorTray?.dispose()
            Backend.Dorkbox -> runCatching {
                dorkboxTray?.shutdown()
            }
            Backend.Awt -> disposeAwtTray()
            Backend.None -> Unit
        }
        appIndicatorTray = null
        dorkboxTray = null
        backend = Backend.None
    }

    private fun installAppIndicatorTray(timeoutMillis: Long): Boolean {
        val tray = AppIndicatorTrayBackend(
            onToggleWindow = ::toggleWindowFromTray,
            onNotify = ::notifyFromTray,
            onExit = ::exitFromTray,
        )
        val installed = tray.install(timeoutMillis)
        if (!installed) {
            tray.cancelInit()
            return false
        }
        synchronized(this) {
            if (backend != Backend.None) {
                tray.dispose()
                return false
            }
            appIndicatorTray = tray
            backend = Backend.AppIndicator
            StartupTrace.mark("desktop tray backend=appindicator")
        }
        menuState?.let(tray::update)
        return true
    }

    private fun installDorkboxTrayWithTimeout(timeoutMillis: Long): Boolean {
        val executor = Executors.newSingleThreadExecutor { task ->
            Thread(task, "NativeUI Dorkbox Tray Init").apply {
                isDaemon = true
            }
        }
        val future = executor.submit<Boolean> {
            installDorkboxTray()
        }
        return try {
            future.get(timeoutMillis, TimeUnit.MILLISECONDS)
        } catch (_: TimeoutException) {
            StartupTrace.mark("desktop tray dorkbox timeout=${timeoutMillis}ms")
            false
        } catch (error: Throwable) {
            StartupTrace.mark("desktop tray dorkbox failed=${error.javaClass.simpleName}")
            false
        } finally {
            executor.shutdownNow()
        }
    }

    private fun installDorkboxTray(): Boolean {
        return runCatching {
            DorkboxSystemTray.AUTO_FIX_INCONSISTENCIES = true
            DorkboxSystemTray.FORCE_TRAY_TYPE = DorkboxSystemTray.TrayType.AutoDetect
            val tray = DorkboxSystemTray.get("NativeUI Demo") ?: return@runCatching false
            if (isLinuxHost() && tray.type == DorkboxSystemTray.TrayType.Awt) {
                StartupTrace.mark("desktop tray dorkbox awt skipped on linux")
                tray.shutdown()
                return@runCatching false
            }
            tray.setImage(createTrayImage())
            tray.setTooltip("NativeUI Desktop")
            synchronized(this) {
                if (backend != Backend.None) {
                    tray.shutdown()
                    return@runCatching false
                }
                dorkboxTray = tray
                backend = Backend.Dorkbox
                StartupTrace.mark("desktop tray backend=dorkbox type=${tray.type}")
                true
            }
        }.getOrElse { error ->
            StartupTrace.mark("desktop tray dorkbox failed=${error.javaClass.simpleName}")
            false
        }
    }

    private fun updateDorkboxTray(state: DemoDesktopTrayMenuState) {
        val tray = dorkboxTray ?: return
        runCatching {
            tray.setTooltip(state.tooltip)
            val menu = tray.menu
            menu.entries.toList().forEach { entry ->
                menu.remove(entry)
            }
            menu.add(
                DorkboxMenuItem(if (state.windowVisible) state.hideText else state.showText) {
                    invokeTrayAction(::toggleWindowFromTray)
                },
            )
            menu.add(
                DorkboxMenuItem(state.notifyText) {
                    invokeTrayAction(::notifyFromTray)
                },
            )
            menu.add(DorkboxSeparator())
            menu.add(
                DorkboxMenuItem(state.exitText) {
                    invokeTrayAction(::exitFromTray)
                },
            )
        }.onFailure { error ->
            StartupTrace.mark("desktop tray dorkbox update failed=${error.javaClass.simpleName}")
        }
    }

    private fun installLinuxAwtTrayIfExplicitlyAllowed(): Boolean {
        if (!isLinuxAwtFallbackAllowed()) {
            StartupTrace.mark("desktop tray awt skipped on linux")
            return false
        }
        StartupTrace.mark("desktop tray awt explicitly allowed on linux")
        return installAwtTray()
    }

    private fun installAwtTray(): Boolean {
        if (!AwtSystemTray.isSupported()) return false
        return callOnAwtEventQueue {
            if (awtTrayIcon != null) return@callOnAwtEventQueue true
            val icon = AwtTrayIcon(createTrayImage(), "NativeUI Desktop").apply {
                isImageAutoSize = true
                addActionListener { showMainWindow() }
                addMouseListener(
                    object : MouseAdapter() {
                        override fun mouseClicked(event: MouseEvent) {
                            if (SwingUtilities.isLeftMouseButton(event) && event.clickCount >= 2) {
                                showMainWindow()
                            }
                        }
                    },
                )
            }
            runCatching {
                AwtSystemTray.getSystemTray().add(icon)
                synchronized(this) {
                    if (backend != Backend.None) {
                        AwtSystemTray.getSystemTray().remove(icon)
                        return@runCatching false
                    }
                    awtTrayIcon = icon
                    backend = Backend.Awt
                    StartupTrace.mark("desktop tray backend=awt")
                    true
                }
            }.getOrDefault(false)
        }
    }

    private fun updateAwtTray(state: DemoDesktopTrayMenuState) {
        runOnAwtEventQueue {
            awtTrayIcon?.let { icon ->
                icon.toolTip = state.tooltip
                icon.popupMenu = buildAwtPopupMenu(state).also {
                    awtPopupMenu = it
                }
            }
        }
    }

    private fun disposeAwtTray() {
        runOnAwtEventQueue {
            awtPopupMenu?.removeAll()
            awtPopupMenu = null
            awtTrayIcon?.popupMenu = null
            awtTrayIcon?.let { AwtSystemTray.getSystemTray().remove(it) }
            awtTrayIcon = null
        }
    }

    private fun showMainWindow() {
        menuState?.onShowWindow?.let(::invokeTrayAction)
    }

    private fun buildAwtPopupMenu(state: DemoDesktopTrayMenuState): PopupMenu {
        return PopupMenu().apply {
            add(MenuItem(if (state.windowVisible) state.hideText else state.showText).apply {
                addActionListener {
                    toggleWindowFromTray()
                }
            })
            add(MenuItem(state.notifyText).apply {
                addActionListener { notifyFromTray() }
            })
            addSeparator()
            add(MenuItem(state.exitText).apply {
                addActionListener { exitFromTray() }
            })
        }
    }

    private fun toggleWindowFromTray() {
        val state = menuState ?: return
        if (state.windowVisible) {
            state.onHideWindow()
        } else {
            state.onShowWindow()
        }
    }

    private fun notifyFromTray() {
        menuState?.onNotify?.invoke()
    }

    private fun exitFromTray() {
        menuState?.onExit?.invoke()
    }

    private fun DemoDesktopTrayNotificationType.toNativeNotificationType(): NativeSystemNotificationType {
        return when (this) {
            DemoDesktopTrayNotificationType.None -> NativeSystemNotificationType.None
            DemoDesktopTrayNotificationType.Info -> NativeSystemNotificationType.Info
            DemoDesktopTrayNotificationType.Warning -> NativeSystemNotificationType.Warning
            DemoDesktopTrayNotificationType.Error -> NativeSystemNotificationType.Error
        }
    }

    companion object {
        fun isSupported(): Boolean {
            return true
        }
    }
}

private class AppIndicatorTrayBackend(
    private val onToggleWindow: () -> Unit,
    private val onNotify: () -> Unit,
    private val onExit: () -> Unit,
) {
    private val callbacks = mutableListOf<Callback>()
    private val idleCallbacks = mutableListOf<Callback>()
    private val cancelled = AtomicBoolean(false)

    @Volatile
    private var installed = false

    @Volatile
    private var gtkThread: Thread? = null

    @Volatile
    private var gtk: GtkLibrary? = null

    @Volatile
    private var glib: GlibLibrary? = null

    @Volatile
    private var gobject: GObjectLibrary? = null

    @Volatile
    private var appIndicator: AppIndicatorLibrary? = null

    @Volatile
    private var indicator: Pointer? = null

    @Volatile
    private var menu: Pointer? = null

    fun install(timeoutMillis: Long): Boolean {
        if (!isLinuxHost()) return false

        val ready = CountDownLatch(1)
        val success = AtomicBoolean(false)
        val iconFile = runCatching { createTrayPngIcon() }
            .onFailure { error ->
                StartupTrace.mark("desktop tray appindicator icon failed=${error.javaClass.simpleName}")
            }
            .getOrNull() ?: return false

        val thread = Thread(
            {
                runCatching {
                    val loadedGtk = loadNativeLibrary<GtkLibrary>("gtk-3", "libgtk-3.so.0")
                    val loadedGlib = loadNativeLibrary<GlibLibrary>("glib-2.0", "libglib-2.0.so.0")
                    val loadedGObject = loadNativeLibrary<GObjectLibrary>("gobject-2.0", "libgobject-2.0.so.0")
                    val loadedAppIndicator = loadNativeLibrary<AppIndicatorLibrary>(
                        "ayatana-appindicator3",
                        "libayatana-appindicator3.so.1",
                        "appindicator3",
                        "libappindicator3.so.1",
                    )

                    gtk = loadedGtk
                    glib = loadedGlib
                    gobject = loadedGObject
                    appIndicator = loadedAppIndicator

                    if (loadedGtk.gtk_init_check(null, null) == 0) {
                        StartupTrace.mark("desktop tray appindicator gtk init failed")
                        ready.countDown()
                        return@runCatching
                    }
                    if (cancelled.get()) {
                        ready.countDown()
                        return@runCatching
                    }

                    val createdIndicator = loadedAppIndicator.app_indicator_new_with_path(
                        APP_INDICATOR_ID,
                        APP_INDICATOR_ICON_NAME,
                        APP_INDICATOR_CATEGORY_APPLICATION_STATUS,
                        iconFile.parentFile.absolutePath,
                    )
                    if (createdIndicator.isNullPointer()) {
                        StartupTrace.mark("desktop tray appindicator create failed")
                        ready.countDown()
                        return@runCatching
                    }

                    indicator = createdIndicator
                    loadedAppIndicator.app_indicator_set_icon_theme_path(
                        createdIndicator,
                        iconFile.parentFile.absolutePath,
                    )
                    loadedAppIndicator.app_indicator_set_icon(createdIndicator, APP_INDICATOR_ICON_NAME)
                    loadedAppIndicator.app_indicator_set_title(createdIndicator, "NativeUI Desktop")
                    loadedAppIndicator.app_indicator_set_status(createdIndicator, APP_INDICATOR_STATUS_ACTIVE)
                    installed = true
                    success.set(true)
                    ready.countDown()

                    if (cancelled.get()) {
                        loadedAppIndicator.app_indicator_set_status(createdIndicator, APP_INDICATOR_STATUS_PASSIVE)
                        installed = false
                        return@runCatching
                    }

                    loadedGtk.gtk_main()
                }.onFailure { error ->
                    StartupTrace.mark("desktop tray appindicator failed=${error.javaClass.simpleName}")
                    ready.countDown()
                }
            },
            "NativeUI AppIndicator Tray",
        ).apply {
            isDaemon = true
        }
        gtkThread = thread
        thread.start()

        val completed = ready.await(timeoutMillis, TimeUnit.MILLISECONDS)
        if (!completed) {
            StartupTrace.mark("desktop tray appindicator timeout=${timeoutMillis}ms")
            return false
        }
        return success.get()
    }

    fun cancelInit() {
        cancelled.set(true)
        if (installed) dispose()
    }

    fun update(state: DemoDesktopTrayMenuState) {
        if (!installed) return
        scheduleOnGtk {
            rebuildMenu(state)
        }
    }

    fun dispose() {
        cancelled.set(true)
        if (!installed) return
        scheduleOnGtk {
            val currentIndicator = indicator
            if (currentIndicator != null && !currentIndicator.isNullPointer()) {
                appIndicator?.app_indicator_set_status(currentIndicator, APP_INDICATOR_STATUS_PASSIVE)
            }
            menu?.let { currentMenu ->
                gtk?.gtk_widget_destroy(currentMenu)
            }
            menu = null
            installed = false
            gtk?.gtk_main_quit()
            synchronized(callbacks) {
                callbacks.clear()
            }
            synchronized(idleCallbacks) {
                idleCallbacks.clear()
            }
        }
    }

    private fun rebuildMenu(state: DemoDesktopTrayMenuState) {
        val loadedGtk = gtk ?: return
        val loadedGObject = gobject ?: return
        val loadedAppIndicator = appIndicator ?: return
        val currentIndicator = indicator ?: return

        menu?.let(loadedGtk::gtk_widget_destroy)
        val nextMenu = loadedGtk.gtk_menu_new()
        val toggleItem = addGtkMenuItem(
            gtk = loadedGtk,
            gobject = loadedGObject,
            menu = nextMenu,
            label = if (state.windowVisible) state.hideText else state.showText,
            action = onToggleWindow,
        )
        addGtkMenuItem(
            gtk = loadedGtk,
            gobject = loadedGObject,
            menu = nextMenu,
            label = state.notifyText,
            action = onNotify,
        )
        loadedGtk.gtk_menu_shell_append(nextMenu, loadedGtk.gtk_separator_menu_item_new())
        addGtkMenuItem(
            gtk = loadedGtk,
            gobject = loadedGObject,
            menu = nextMenu,
            label = state.exitText,
            action = onExit,
        )
        loadedGtk.gtk_widget_show_all(nextMenu)
        loadedAppIndicator.app_indicator_set_title(currentIndicator, state.tooltip)
        loadedAppIndicator.app_indicator_set_menu(currentIndicator, nextMenu)
        loadedAppIndicator.app_indicator_set_secondary_activate_target(currentIndicator, toggleItem)
        menu = nextMenu
    }

    private fun addGtkMenuItem(
        gtk: GtkLibrary,
        gobject: GObjectLibrary,
        menu: Pointer,
        label: String,
        action: () -> Unit,
    ): Pointer {
        val item = gtk.gtk_menu_item_new_with_label(label)
        val callback = GtkSignalCallback { _, _ ->
            invokeTrayAction(action)
        }
        synchronized(callbacks) {
            callbacks.add(callback)
        }
        gobject.g_signal_connect_data(item, "activate", callback, null, null, 0)
        gtk.gtk_menu_shell_append(menu, item)
        return item
    }

    private fun scheduleOnGtk(action: () -> Unit) {
        val loadedGlib = glib ?: return
        lateinit var callback: GtkIdleCallback
        callback = GtkIdleCallback {
            try {
                action()
            } finally {
                synchronized(idleCallbacks) {
                    idleCallbacks.remove(callback)
                }
            }
            0
        }
        synchronized(idleCallbacks) {
            idleCallbacks.add(callback)
        }
        loadedGlib.g_idle_add(callback, null)
    }
}

private fun interface GtkSignalCallback : Callback {
    fun callback(widget: Pointer?, data: Pointer?)
}

private fun interface GtkIdleCallback : Callback {
    fun callback(data: Pointer?): Int
}

private interface GtkLibrary : Library {
    fun gtk_init_check(argc: Pointer?, argv: Pointer?): Int
    fun gtk_menu_new(): Pointer
    fun gtk_menu_item_new_with_label(label: String): Pointer
    fun gtk_separator_menu_item_new(): Pointer
    fun gtk_menu_shell_append(menuShell: Pointer, child: Pointer)
    fun gtk_widget_show_all(widget: Pointer)
    fun gtk_widget_destroy(widget: Pointer)
    fun gtk_main()
    fun gtk_main_quit()
}

private interface GlibLibrary : Library {
    fun g_idle_add(function: GtkIdleCallback, data: Pointer?): Int
}

private interface GObjectLibrary : Library {
    fun g_signal_connect_data(
        instance: Pointer,
        detailedSignal: String,
        handler: Callback,
        data: Pointer?,
        destroyData: Callback?,
        connectFlags: Int,
    ): Long
}

private interface AppIndicatorLibrary : Library {
    fun app_indicator_new_with_path(
        id: String,
        iconName: String,
        category: Int,
        iconThemePath: String,
    ): Pointer

    fun app_indicator_set_status(self: Pointer, status: Int)
    fun app_indicator_set_menu(self: Pointer, menu: Pointer)
    fun app_indicator_set_icon(self: Pointer, iconName: String)
    fun app_indicator_set_icon_theme_path(self: Pointer, iconThemePath: String)
    fun app_indicator_set_secondary_activate_target(self: Pointer, menuItem: Pointer?)
    fun app_indicator_set_title(self: Pointer, title: String)
}

private inline fun <reified T : Library> loadNativeLibrary(vararg names: String): T {
    var lastFailure: Throwable? = null
    for (name in names) {
        val loaded = runCatching {
            Native.load(name, T::class.java)
        }.onFailure { error ->
            lastFailure = error
        }.getOrNull()
        if (loaded != null) return loaded
    }
    throw IllegalStateException("Unable to load native library: ${names.joinToString()}", lastFailure)
}

private fun invokeTrayAction(action: () -> Unit) {
    runOnAwtEventQueue(action)
}

private fun runOnAwtEventQueue(action: () -> Unit) {
    if (EventQueue.isDispatchThread()) {
        action()
    } else {
        EventQueue.invokeLater(action)
    }
}

private fun callOnAwtEventQueue(action: () -> Boolean): Boolean {
    if (EventQueue.isDispatchThread()) return action()
    var result = false
    runCatching {
        EventQueue.invokeAndWait {
            result = runCatching(action).getOrDefault(false)
        }
    }
    return result
}

private fun isLinuxHost(): Boolean {
    return System.getProperty("os.name").contains("linux", ignoreCase = true)
}

private fun isLinuxAwtFallbackAllowed(): Boolean {
    return System.getenv("NATIVEUI_DEMO_ALLOW_AWT_TRAY") == "1"
}

private fun Pointer?.isNullPointer(): Boolean {
    return this == null || Pointer.nativeValue(this) == 0L
}

private fun createTrayImage(): Image {
    return createTrayBufferedImage()
}

private fun createTrayPngIcon(): File {
    val iconDir = File(System.getProperty("java.io.tmpdir"), "nativeui-demo-tray").apply {
        mkdirs()
    }
    val iconFile = File(iconDir, "$APP_INDICATOR_ICON_NAME.png")
    if (!iconFile.isFile || iconFile.length() == 0L) {
        ImageIO.write(createTrayBufferedImage(), "png", iconFile)
    }
    return iconFile
}

private fun createTrayBufferedImage(): BufferedImage {
    val image = BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB)
    val graphics = image.createGraphics()
    graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    drawNativeUiTrayIcon(graphics)
    graphics.dispose()
    return image
}

private fun drawNativeUiTrayIcon(graphics: Graphics2D) {
    graphics.color = Color(242, 246, 255)
    graphics.fillRoundRect(2, 2, 28, 28, 8, 8)
    graphics.color = Color(104, 130, 255)
    graphics.fillRoundRect(7, 7, 5, 18, 3, 3)
    graphics.color = Color(255, 111, 191)
    graphics.fillRoundRect(20, 7, 5, 18, 3, 3)
    graphics.color = Color(42, 214, 153)
    val x = intArrayOf(12, 17, 22, 17)
    val y = intArrayOf(8, 8, 24, 24)
    graphics.fillPolygon(x, y, x.size)
}

private const val APP_INDICATOR_ID = "nativeui-demo"
private const val APP_INDICATOR_ICON_NAME = "nativeui-demo-tray"
private const val APP_INDICATOR_CATEGORY_APPLICATION_STATUS = 0
private const val APP_INDICATOR_STATUS_PASSIVE = 0
private const val APP_INDICATOR_STATUS_ACTIVE = 1
