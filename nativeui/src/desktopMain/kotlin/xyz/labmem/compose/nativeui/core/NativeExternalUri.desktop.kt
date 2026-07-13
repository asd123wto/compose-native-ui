package xyz.labmem.compose.nativeui.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual object NativeExternalUriRuntime {
    actual val defaultHandler: NativeExternalUriHandler = NativeExternalUriHandler { uri ->
        withContext(Dispatchers.IO) {
            NativeDesktopLinks.openExternalLink(uri)
        }
    }
}
