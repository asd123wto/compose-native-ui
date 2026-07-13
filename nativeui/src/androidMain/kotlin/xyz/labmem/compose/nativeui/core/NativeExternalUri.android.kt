package xyz.labmem.compose.nativeui.core

import android.content.Context
import android.content.Intent
import android.net.Uri

actual object NativeExternalUriRuntime {
    actual val defaultHandler: NativeExternalUriHandler = NativeExternalUriHandler { false }
}

/**
 * Android 宿主提供 Context 后使用的外部 URI handler。
 *
 * @author ltty
 */
fun NativeAndroidExternalUriHandler(context: Context): NativeExternalUriHandler {
    val appContext = context.applicationContext ?: context
    return NativeExternalUriHandler { uri ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
