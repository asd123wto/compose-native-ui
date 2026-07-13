@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.components

import kotlinx.coroutines.await
import kotlin.js.Promise

internal actual fun nativeNotifySystemNotification(
    title: String,
    content: String,
    type: NativeSystemNotificationType,
): Boolean {
    return nativeWasmShowSystemNotification(
        title = title,
        content = content,
        type = type.name.lowercase(),
    )
}

internal actual fun nativeSystemNotificationPermission(): NativeSystemNotificationPermission {
    return nativeWasmSystemNotificationPermission().toNativeSystemNotificationPermission()
}

internal actual suspend fun nativeRequestSystemNotificationPermission(): NativeSystemNotificationPermission {
    return nativeWasmRequestSystemNotificationPermission().await().toString().toNativeSystemNotificationPermission()
}

private fun String.toNativeSystemNotificationPermission(): NativeSystemNotificationPermission {
    return when (lowercase()) {
        "granted" -> NativeSystemNotificationPermission.Granted
        "denied" -> NativeSystemNotificationPermission.Denied
        "default" -> NativeSystemNotificationPermission.Default
        else -> NativeSystemNotificationPermission.Unsupported
    }
}

@JsFun(
    """
    () => {
      if (typeof Notification === 'undefined') return 'unsupported';
      return Notification.permission || 'default';
    }
    """,
)
private external fun nativeWasmSystemNotificationPermission(): String

@JsFun(
    """
    () => {
      if (typeof Notification === 'undefined' || typeof Notification.requestPermission !== 'function') {
        return Promise.resolve('unsupported');
      }
      return Notification.requestPermission();
    }
    """,
)
private external fun nativeWasmRequestSystemNotificationPermission(): Promise<JsString>

@JsFun(
    """
    (title, content, type) => {
      try {
        if (typeof Notification === 'undefined') return false;
        if (Notification.permission !== 'granted') return false;
        new Notification(title, {
          body: content,
          tag: 'nativeui-system-notification',
          silent: type === 'none'
        });
        return true;
      } catch (_) {
        return false;
      }
    }
    """,
)
private external fun nativeWasmShowSystemNotification(
    title: String,
    content: String,
    type: String,
): Boolean
