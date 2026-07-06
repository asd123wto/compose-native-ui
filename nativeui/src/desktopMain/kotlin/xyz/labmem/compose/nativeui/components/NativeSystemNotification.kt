package xyz.labmem.compose.nativeui.components

import java.awt.Color
import java.awt.Graphics2D
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.util.concurrent.TimeUnit

/**
 * @author ltty
 */
enum class NativeSystemNotificationType {
    None,
    Info,
    Warning,
    Error,
}

/**
 * @author ltty
 */
object NativeSystemNotificationManager {
    private var trayIcon: TrayIcon? = null

    @Synchronized
    fun notify(
        title: String,
        content: String,
        type: NativeSystemNotificationType = NativeSystemNotificationType.Info,
    ): Boolean {
        if (isLinuxHost()) {
            return notifyWithNotifySend(title, content, type)
        }
        return try {
            if (!SystemTray.isSupported()) return false
            val tray = SystemTray.getSystemTray()
            val icon = trayIcon ?: createTrayIcon().also {
                tray.add(it)
                trayIcon = it
            }
            icon.displayMessage(title, content, toTrayType(type))
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun notifyWithNotifySend(
        title: String,
        content: String,
        type: NativeSystemNotificationType,
    ): Boolean {
        return try {
            val process = ProcessBuilder(
                "notify-send",
                "-a",
                "NativeUI",
                "-u",
                toNotifySendUrgency(type),
                "-i",
                toNotifySendIcon(type),
                title,
                content,
            ).start()
            process.waitFor(2, TimeUnit.SECONDS) && process.exitValue() == 0
        } catch (_: Throwable) {
            false
        }
    }

    private fun toTrayType(type: NativeSystemNotificationType): TrayIcon.MessageType {
        return when (type) {
            NativeSystemNotificationType.None -> TrayIcon.MessageType.NONE
            NativeSystemNotificationType.Info -> TrayIcon.MessageType.INFO
            NativeSystemNotificationType.Warning -> TrayIcon.MessageType.WARNING
            NativeSystemNotificationType.Error -> TrayIcon.MessageType.ERROR
        }
    }

    private fun createTrayIcon(): TrayIcon {
        val image = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        drawIcon(graphics)
        graphics.dispose()

        return TrayIcon(image, "NativeUI System Notification").apply {
            isImageAutoSize = true
            toolTip = "NativeUI"
        }
    }

    private fun drawIcon(graphics: Graphics2D) {
        graphics.color = Color(24, 160, 88)
        graphics.fillRoundRect(0, 0, 16, 16, 6, 6)
        graphics.color = Color(255, 255, 255)
        graphics.fillOval(5, 5, 6, 6)
    }

    private fun toNotifySendUrgency(type: NativeSystemNotificationType): String {
        return when (type) {
            NativeSystemNotificationType.None -> "low"
            NativeSystemNotificationType.Info -> "normal"
            NativeSystemNotificationType.Warning -> "normal"
            NativeSystemNotificationType.Error -> "critical"
        }
    }

    private fun toNotifySendIcon(type: NativeSystemNotificationType): String {
        return when (type) {
            NativeSystemNotificationType.None -> "dialog-information"
            NativeSystemNotificationType.Info -> "dialog-information"
            NativeSystemNotificationType.Warning -> "dialog-warning"
            NativeSystemNotificationType.Error -> "dialog-error"
        }
    }

    private fun isLinuxHost(): Boolean {
        return System.getProperty("os.name").contains("linux", ignoreCase = true)
    }
}
