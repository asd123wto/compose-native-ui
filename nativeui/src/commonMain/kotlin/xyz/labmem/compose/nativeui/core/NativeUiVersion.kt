package xyz.labmem.compose.nativeui.core

import xyz.labmem.compose.nativeui.core.NativeUiVersion.VERSION


/**
 * NativeUI module version exposed to applications and the demo documentation.
 *
 * Keep this object as the single source of truth for user-facing component
 * version text. Gradle metadata should be updated together with [VERSION].
 *
 * @author ltty
 */
object NativeUiVersion {
    const val VERSION: String = "0.3.0"
    const val DISPLAY_VERSION: String = "v0.3"
}
