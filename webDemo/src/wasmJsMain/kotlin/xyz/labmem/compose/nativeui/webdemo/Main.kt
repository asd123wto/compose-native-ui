@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.webdemo

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.demo.DemoI18n
import xyz.labmem.compose.nativeui.demo.NativeUiDemoApp

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    updateWebStartupStage("preloading i18n")
    MainScope().launch {
        val i18nResult = DemoI18n.loadBundled()
        updateWebStartupStage("mounting compose")
        ComposeViewport(viewportContainerId = "root") {
            NativeUiDemoApp(
                initialI18nResult = i18nResult,
                onTrace = ::updateWebStartupStage,
            )
        }
    }
}

@JsFun("(stage) => { document.documentElement.dataset.nativeUiStage = stage }")
private external fun updateWebStartupStage(stage: String)
