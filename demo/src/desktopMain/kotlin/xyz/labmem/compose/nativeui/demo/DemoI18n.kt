package xyz.labmem.compose.nativeui.demo

import xyz.labmem.compose.nativeui.i18n.NativeI18nLoadResult
import xyz.labmem.compose.nativeui.i18n.NativeI18nRuntime

internal object DemoI18n {
    private const val Namespace = "demo"

    private val resourcePaths = listOf(
        "demo/i18n/zh-CN.json",
        "demo/i18n/en-US.json",
    )

    fun load(): NativeI18nLoadResult {
        return NativeI18nRuntime.loadResources(
            paths = resourcePaths,
            namespace = Namespace,
        )
    }
}
