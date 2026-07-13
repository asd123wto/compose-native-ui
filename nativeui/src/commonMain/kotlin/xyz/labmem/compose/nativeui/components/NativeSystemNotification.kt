package xyz.labmem.compose.nativeui.components

/**
 * @author ltty
 */
enum class NativeSystemNotificationType {
    None,
    Info,
    Warning,
    Error,
}

enum class NativeSystemNotificationPermission {
    Unsupported,
    Default,
    Granted,
    Denied,
}

/**
 * 系统级消息提示入口。
 *
 * Desktop 目标默认接入系统通知；Web 目标需要先由用户授予浏览器通知权限；
 * Android 目标需要宿主提供 Context 与通知渠道桥接，未安装桥接时返回 Unsupported。
 *
 * @author ltty
 */
object NativeSystemNotificationManager {
    fun permission(): NativeSystemNotificationPermission {
        return nativeSystemNotificationPermission()
    }

    suspend fun requestPermission(): NativeSystemNotificationPermission {
        return nativeRequestSystemNotificationPermission()
    }

    fun notify(
        title: String,
        content: String,
        type: NativeSystemNotificationType = NativeSystemNotificationType.Info,
    ): Boolean {
        return nativeNotifySystemNotification(title, content, type)
    }
}

internal expect fun nativeNotifySystemNotification(
    title: String,
    content: String,
    type: NativeSystemNotificationType,
): Boolean

internal expect fun nativeSystemNotificationPermission(): NativeSystemNotificationPermission

internal expect suspend fun nativeRequestSystemNotificationPermission(): NativeSystemNotificationPermission
