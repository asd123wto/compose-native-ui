package xyz.labmem.compose.nativeui.components

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume

private const val NativeAndroidNotificationDefaultChannelId = "nativeui_system_notifications"
private const val NativeAndroidNotificationDefaultChannelName = "NativeUI"
private const val NativeAndroidNotificationPermissionRequestCode = 0x4E55
private const val NativeAndroidNotificationPreferencesName = "nativeui_system_notifications"
private const val NativeAndroidNotificationPermissionRequestedKey = "post_notifications_permission_requested"
private const val NativeAndroidNotificationPermissionExtraRequestId = "nativeui.notification.permission.request_id"
private const val NativeAndroidNotificationPermissionStateRequestStarted = "nativeui.notification.permission.started"

private var nativeAndroidSystemNotificationBridge: NativeAndroidSystemNotificationBridgeState? = null
private val nativeAndroidNotificationPermissionRequestId = AtomicInteger()
private val nativeAndroidNotificationPermissionCallbacks =
    mutableMapOf<Int, (NativeSystemNotificationPermission) -> Unit>()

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
 * 宿主在 manifest 中声明 `android.permission.POST_NOTIFICATIONS`。权限请求由
 * 库内透明 Activity 承接，并在系统返回最终结果后恢复挂起调用。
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
        val isGranted =
            appContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return nativeAndroidNotificationPermission(
            isGranted = isGranted,
            wasRequested = permissionPreferences().getBoolean(
                NativeAndroidNotificationPermissionRequestedKey,
                false,
            ) || activity?.get()?.shouldShowRequestPermissionRationale(
                Manifest.permission.POST_NOTIFICATIONS,
            ) == true,
        )
    }

    suspend fun requestPermission(): NativeSystemNotificationPermission {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NativeSystemNotificationPermission.Granted
        }
        if (permission() == NativeSystemNotificationPermission.Granted) {
            return NativeSystemNotificationPermission.Granted
        }
        return suspendCancellableCoroutine { continuation ->
            val requestId = nativeAndroidNotificationPermissionRegister { result ->
                if (continuation.isActive) continuation.resume(result)
            }
            continuation.invokeOnCancellation {
                nativeAndroidNotificationPermissionCancel(requestId)
            }
            val intent = Intent(appContext, NativeSystemNotificationPermissionActivity::class.java).apply {
                putExtra(NativeAndroidNotificationPermissionExtraRequestId, requestId)
            }
            runCatching {
                activity?.get()?.startActivity(intent)
                    ?: appContext.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure {
                nativeAndroidNotificationPermissionComplete(requestId, permission())
            }
        }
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

    private fun permissionPreferences() = appContext.getSharedPreferences(
        NativeAndroidNotificationPreferencesName,
        Context.MODE_PRIVATE,
    )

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

/** Internal transparent host for the Android 13+ notification permission result. */
class NativeSystemNotificationPermissionActivity : Activity() {
    private var requestId: Int = -1
    private var requestStarted = false
    private var completed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestId = intent.getIntExtra(NativeAndroidNotificationPermissionExtraRequestId, -1)
        requestStarted = savedInstanceState?.getBoolean(
            NativeAndroidNotificationPermissionStateRequestStarted,
            false,
        ) == true
        if (requestId < 0) {
            finish()
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            complete(NativeSystemNotificationPermission.Granted, wasRequested = false)
            return
        }
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            complete(NativeSystemNotificationPermission.Granted, wasRequested = false)
            return
        }
        if (!requestStarted) {
            requestStarted = true
            runCatching {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NativeAndroidNotificationPermissionRequestCode,
                )
            }.onFailure {
                complete(currentPermission(), wasRequested = false)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(NativeAndroidNotificationPermissionStateRequestStarted, requestStarted)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated by Android; keeping the library free of an AndroidX Activity dependency.")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != NativeAndroidNotificationPermissionRequestCode) return
        val granted = nativeAndroidNotificationPermissionGrantResult(permissions, grantResults)
        if (granted == null) {
            complete(currentPermission(), wasRequested = false)
            return
        }
        complete(
            result = if (granted) {
                NativeSystemNotificationPermission.Granted
            } else {
                NativeSystemNotificationPermission.Denied
            },
            wasRequested = true,
        )
    }

    override fun onDestroy() {
        if (!completed && requestId >= 0 && !isChangingConfigurations) {
            nativeAndroidNotificationPermissionComplete(requestId, currentPermission())
        }
        super.onDestroy()
    }

    private fun currentPermission(): NativeSystemNotificationPermission {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val requested = getSharedPreferences(
            NativeAndroidNotificationPreferencesName,
            Context.MODE_PRIVATE,
        ).getBoolean(NativeAndroidNotificationPermissionRequestedKey, false)
        return nativeAndroidNotificationPermission(granted, requested)
    }

    private fun complete(
        result: NativeSystemNotificationPermission,
        wasRequested: Boolean,
    ) {
        if (completed) return
        completed = true
        if (wasRequested) {
            getSharedPreferences(NativeAndroidNotificationPreferencesName, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(NativeAndroidNotificationPermissionRequestedKey, true)
                .apply()
        }
        nativeAndroidNotificationPermissionComplete(requestId, result)
        finish()
    }
}

private fun nativeAndroidNotificationPermissionRegister(
    callback: (NativeSystemNotificationPermission) -> Unit,
): Int {
    val requestId = nativeAndroidNotificationPermissionRequestId.incrementAndGet()
    synchronized(nativeAndroidNotificationPermissionCallbacks) {
        nativeAndroidNotificationPermissionCallbacks[requestId] = callback
    }
    return requestId
}

private fun nativeAndroidNotificationPermissionCancel(requestId: Int) {
    synchronized(nativeAndroidNotificationPermissionCallbacks) {
        nativeAndroidNotificationPermissionCallbacks.remove(requestId)
    }
}

private fun nativeAndroidNotificationPermissionComplete(
    requestId: Int,
    permission: NativeSystemNotificationPermission,
) {
    val callback = synchronized(nativeAndroidNotificationPermissionCallbacks) {
        nativeAndroidNotificationPermissionCallbacks.remove(requestId)
    }
    callback?.invoke(permission)
}

internal fun nativeAndroidNotificationPermission(
    isGranted: Boolean,
    wasRequested: Boolean,
): NativeSystemNotificationPermission {
    return when {
        isGranted -> NativeSystemNotificationPermission.Granted
        wasRequested -> NativeSystemNotificationPermission.Denied
        else -> NativeSystemNotificationPermission.Default
    }
}

internal fun nativeAndroidNotificationPermissionGrantResult(
    permissions: Array<out String>,
    grantResults: IntArray,
): Boolean? {
    val permissionIndex = permissions.indexOf(Manifest.permission.POST_NOTIFICATIONS)
    if (permissionIndex !in grantResults.indices) return null
    return grantResults[permissionIndex] == PackageManager.PERMISSION_GRANTED
}

private fun NativeSystemNotificationType.toAndroidPriority(): Int {
    return when (this) {
        NativeSystemNotificationType.None -> Notification.PRIORITY_LOW
        NativeSystemNotificationType.Info -> Notification.PRIORITY_DEFAULT
        NativeSystemNotificationType.Warning -> Notification.PRIORITY_HIGH
        NativeSystemNotificationType.Error -> Notification.PRIORITY_HIGH
    }
}
