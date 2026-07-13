@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.core

actual object NativeExternalUriRuntime {
    actual val defaultHandler: NativeExternalUriHandler = NativeExternalUriHandler { uri ->
        nativeOpenExternalUri(uri)
    }
}

private fun nativeOpenExternalUri(uri: String): Boolean = js(
    """
    {
      if (typeof window === 'undefined' || typeof window.open !== 'function') return false;
      const opened = window.open(uri, '_blank', 'noopener,noreferrer');
      return opened !== null;
    }
    """,
)
