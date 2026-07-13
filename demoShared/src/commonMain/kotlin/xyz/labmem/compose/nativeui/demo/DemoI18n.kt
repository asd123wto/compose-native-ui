package xyz.labmem.compose.nativeui.demo

import xyz.labmem.compose.nativeui.i18n.NativeI18nLoadResult
import xyz.labmem.compose.nativeui.i18n.NativeI18nNamespaces
import xyz.labmem.compose.nativeui.i18n.NativeI18nRegistry
import xyz.labmem.compose.nativeui.demo.generated.resources.Res as DemoRes
import xyz.labmem.compose.nativeui.generated.resources.Res as NativeUiRes

object DemoI18n {
    private const val Namespace = "demo"

    /** Compose Resources loader shared by Android, Web and Desktop hosts. */
    suspend fun loadBundled(): NativeI18nLoadResult {
        var loaded = 0
        val errors = mutableListOf<String>()

        suspend fun register(
            localeTag: String,
            namespace: String,
            path: String,
            readBytes: suspend (String) -> ByteArray,
        ) {
            try {
                NativeI18nRegistry.registerJson(
                    localeTag = localeTag,
                    json = readBytes(path).decodeToString(),
                    namespace = namespace,
                )
                loaded += 1
            } catch (error: Throwable) {
                errors += "$path: ${error.message ?: error::class.simpleName.orEmpty()}"
            }
        }

        register("zh-CN", NativeI18nNamespaces.NativeUi, "files/i18n/zh-CN.json", NativeUiRes::readBytes)
        register("en-US", NativeI18nNamespaces.NativeUi, "files/i18n/en-US.json", NativeUiRes::readBytes)
        register("zh-CN", Namespace, "files/demo/i18n/zh-CN.json", DemoRes::readBytes)
        register("en-US", Namespace, "files/demo/i18n/en-US.json", DemoRes::readBytes)
        return NativeI18nLoadResult(loaded = loaded, errors = errors)
    }
}
