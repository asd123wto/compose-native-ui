package xyz.labmem.compose.nativeui.components

import android.Manifest
import android.app.*
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicInteger

private const val NativeAndroidNotificationDefaultChannelId = "nativeui_system_notifications"
private const val NativeAndroidNotificationDefaultChannelName = "NativeUI"
private const val NativeAndroidNotificationPermissionRequestCode = 0x4E55

private var nativeAndroidSystemNotificationBridge: NativeAndroidSystemNotificationBridgeState? = null

/**
 * Android 系统通知后端句柄。
 *
 * @author ltty
 */
class NativeAndroidSystemNotificationHandle internal constructor(
    private val state: NativeAndroidSystemNotificationBridgeState,
) {
    fun uninstall() {
        if (nativeAndroidSystemNotificationBridge === state) {
            nativeAndroidSystemNotificationBridge = null
        }
    }
}

/**
 * 安装 Android 系统通知后端，供 [NativeSystemNotificationManager] 使用。
 *
 * 宿主应在 Activity 或 Application 初始化时调用一次。Android 13+ 仍需要
 * 宿主在 manifest 中声明 `android.permission.POST_NOTIFICATIONS`。
 *
 * @author ltty
 */
fun NativeAndroidSystemNotificationBridge(
    context: Context,
    channelId: String = NativeAndroidNotificationDefaultChannelId,
    channelName: String = NativeAndroidNotificationDefaultChannelName,
    channelDescription: String? = null,
    smallIconResId: Int? = null,
): NativeAndroidSystemNotificationHandle {
    val appContext = context.applicationContext ?: context
    val state = NativeAndroidSystemNotificationBridgeState(
        appContext = appContext,
        activity = (context as? Activity)?.let(::WeakReference),
        channelId = channelId,
        channelName = channelName,
        channelDescription = channelDescription,
        smallIconResId = smallIconResId ?: appContext.applicationInfo.icon.takeIf { it != 0 }
            ?: android.R.drawable.ic_dialog_info,
    )
    nativeAndroidSystemNotificationBridge = state
    state.ensureChannel()
    return NativeAndroidSystemNotificationHandle(state)
}

internal actual fun nativeNotifySystemNotification(
    title: String,
    content: String,
    type: NativeSystemNotificationType,
): Boolean {
    return nativeAndroidSystemNotificationBridge?.notify(title, content, type) ?: false
}

internal actual fun nativeSystemNotificationPermission(): NativeSystemNotificationPermission {
    return nativeAndroidSystemNotificationBridge?.permission()
        ?: NativeSystemNotificationPermission.Unsupported
}

internal actual suspend fun nativeRequestSystemNotificationPermission(): NativeSystemNotificationPermission {
    val bridge = nativeAndroidSystemNotificationBridge
        ?: return NativeSystemNotificationPermission.Unsupported
    return bridge.requestPermission()
}

internal class NativeAndroidSystemNotificationBridgeState(
    private val appContext: Context,
    private val activity: WeakReference<Activity>?,
    private val channelId: String,
    private val channelName: String,
    private val channelDescription: String?,
    private val smallIconResId: Int,
) {
    private val nextNotificationId = AtomicInteger(1_800)

    fun permission(): NativeSystemNotificationPermission {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NativeSystemNotificationPermission.Granted
        }
        return if (
            appContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            NativeSystemNotificationPermission.Granted
        } else {
            NativeSystemNotificationPermission.Denied
        }
    }

    fun requestPermission(): NativeSystemNotificationPermission {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NativeSystemNotificationPermission.Granted
        }
        if (permission() == NativeSystemNotificationPermission.Granted) {
            return NativeSystemNotificationPermission.Granted
        }
        activity?.get()?.requestPermissions(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            NativeAndroidNotificationPermissionRequestCode,
        ) ?: return NativeSystemNotificationPermission.Denied
        return NativeSystemNotificationPermission.Default
    }

    fun notify(
        title: String,
        content: String,
        type: NativeSystemNotificationType,
    ): Boolean {
        if (permission() != NativeSystemNotificationPermission.Granted) return false
        return runCatching {
            ensureChannel()
            val manager = notificationManager()
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(appContext, channelId)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(appContext)
            }
            builder
                .setSmallIcon(smallIconResId)
                .setContentTitle(title)
                .setContentText(content)
                .setStyle(Notification.BigTextStyle().bigText(content))
                .setAutoCancel(true)
                .setShowWhen(true)
                .setPriority(type.toAndroidPriority())
                .setCategory(Notification.CATEGORY_STATUS)
                .setColor(0xFF18A058.toInt())
                .setContentIntent(createLaunchPendingIntent())
            if (type == NativeSystemNotificationType.None) {
                builder.setDefaults(0)
            }
            manager.notify(nextNotificationId.incrementAndGet(), builder.build())
            true
        }.getOrDefault(false)
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            channelId,
            channelName,
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = channelDescription
            enableLights(true)
        }
        notificationManager().createNotificationChannel(channel)
    }

    private fun notificationManager(): NotificationManager {
        return appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    private fun createLaunchPendingIntent(): PendingIntent? {
        val intent = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
            ?: return null
        return PendingIntent.getActivity(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

private fun NativeSystemNotificationType.toAndroidPriority(): Int {
    return when (this) {
        NativeSystemNotificationType.None -> Notification.PRIORITY_LOW
        NativeSystemNotificationType.Info -> Notification.PRIORITY_DEFAULT
        NativeSystemNotificationType.Warning -> Notification.PRIORITY_HIGH
        NativeSystemNotificationType.Error -> Notification.PRIORITY_HIGH
    }
}
