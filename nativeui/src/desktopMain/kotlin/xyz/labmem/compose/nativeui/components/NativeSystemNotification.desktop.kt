package xyz.labmem.compose.nativeui.components

import java.awt.Color
import java.awt.Graphics2D
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.util.concurrent.TimeUnit

private var nativeSystemNotificationTrayIcon: TrayIcon? = null

internal enum class NativeDesktopNotificationBackend {
    NotifySend,
    AppleScript,
    TrayIcon,
}

@Synchronized
internal actual fun nativeNotifySystemNotification(
    title: String,
    content: String,
    type: NativeSystemNotificationType,
): Boolean {
    return nativeDesktopNotificationBackends(System.getProperty("os.name").orEmpty()).any { backend ->
        when (backend) {
            NativeDesktopNotificationBackend.NotifySend -> nativeNotifyWithNotifySend(title, content, type)
            NativeDesktopNotificationBackend.AppleScript -> nativeNotifyWithAppleScript(title, content)
            NativeDesktopNotificationBackend.TrayIcon -> nativeNotifyWithTrayIcon(title, content, type)
        }
    }
}

internal fun nativeDesktopNotificationBackends(osName: String): List<NativeDesktopNotificationBackend> {
    val normalized = osName.lowercase()
    return when {
        "linux" in normalized -> listOf(
            NativeDesktopNotificationBackend.NotifySend,
            NativeDesktopNotificationBackend.TrayIcon,
        )
        "mac" in normalized || "darwin" in normalized -> listOf(
            NativeDesktopNotificationBackend.AppleScript,
            NativeDesktopNotificationBackend.TrayIcon,
        )
        else -> listOf(NativeDesktopNotificationBackend.TrayIcon)
    }
}

private fun nativeNotifyWithTrayIcon(
    title: String,
    content: String,
    type: NativeSystemNotificationType,
): Boolean {
    return try {
        if (!SystemTray.isSupported()) return false
        val tray = SystemTray.getSystemTray()
        val icon = nativeSystemNotificationTrayIcon ?: nativeCreateSystemNotificationTrayIcon().also {
            tray.add(it)
            nativeSystemNotificationTrayIcon = it
        }
        icon.displayMessage(title, content, type.toTrayType())
        true
    } catch (_: Throwable) {
        false
    }
}

private fun nativeNotifyWithAppleScript(title: String, content: String): Boolean {
    val script = "display notification ${nativeAppleScriptString(content)} with title ${nativeAppleScriptString(title)}"
    return nativeRunNotificationCommand(listOf("osascript", "-e", script))
}

internal actual fun nativeSystemNotificationPermission(): NativeSystemNotificationPermission {
    return NativeSystemNotificationPermission.Granted
}

internal actual suspend fun nativeRequestSystemNotificationPermission(): NativeSystemNotificationPermission {
    return nativeSystemNotificationPermission()
}

private fun nativeNotifyWithNotifySend(
    title: String,
    content: String,
    type: NativeSystemNotificationType,
): Boolean {
    return nativeRunNotificationCommand(
        listOf(
            "notify-send",
            "-a",
            "NativeUI",
            "-u",
            type.toNotifySendUrgency(),
            "-i",
            type.toNotifySendIcon(),
            title,
            content,
        ),
    )
}

private fun nativeRunNotificationCommand(command: List<String>): Boolean {
    return try {
        val process = ProcessBuilder(command).start()
        try {
            process.waitFor(2, TimeUnit.SECONDS) && process.exitValue() == 0
        } finally {
            if (process.isAlive) process.destroyForcibly()
        }
    } catch (_: Throwable) {
        false
    }
}

private fun nativeAppleScriptString(value: String): String {
    return value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace('\n', ' ')
        .replace('\r', ' ')
        .let { "\"$it\"" }
}

private fun NativeSystemNotificationType.toTrayType(): TrayIcon.MessageType {
    return when (this) {
        NativeSystemNotificationType.None -> TrayIcon.MessageType.NONE
        NativeSystemNotificationType.Info -> TrayIcon.MessageType.INFO
        NativeSystemNotificationType.Warning -> TrayIcon.MessageType.WARNING
        NativeSystemNotificationType.Error -> TrayIcon.MessageType.ERROR
    }
}

private fun nativeCreateSystemNotificationTrayIcon(): TrayIcon {
    val image = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
    val graphics = image.createGraphics()
    nativeDrawSystemNotificationIcon(graphics)
    graphics.dispose()

    return TrayIcon(image, "NativeUI System Notification").apply {
        isImageAutoSize = true
        toolTip = "NativeUI"
    }
}

private fun nativeDrawSystemNotificationIcon(graphics: Graphics2D) {
    graphics.color = Color(24, 160, 88)
    graphics.fillRoundRect(0, 0, 16, 16, 6, 6)
    graphics.color = Color(255, 255, 255)
    graphics.fillOval(5, 5, 6, 6)
}

private fun NativeSystemNotificationType.toNotifySendUrgency(): String {
    return when (this) {
        NativeSystemNotificationType.None -> "low"
        NativeSystemNotificationType.Info -> "normal"
        NativeSystemNotificationType.Warning -> "normal"
        NativeSystemNotificationType.Error -> "critical"
    }
}

private fun NativeSystemNotificationType.toNotifySendIcon(): String {
    return when (this) {
        NativeSystemNotificationType.None -> "dialog-information"
        NativeSystemNotificationType.Info -> "dialog-information"
        NativeSystemNotificationType.Warning -> "dialog-warning"
        NativeSystemNotificationType.Error -> "dialog-error"
    }
}
