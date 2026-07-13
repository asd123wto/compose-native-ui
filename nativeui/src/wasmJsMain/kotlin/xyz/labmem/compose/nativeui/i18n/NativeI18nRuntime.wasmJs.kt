@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.i18n

actual object NativeI18nRuntime {
    actual fun loadNativeUiDefaults(): NativeI18nLoadResult {
        return NativeI18nLoadResult(loaded = 0)
    }

    actual fun loadResource(
        path: String,
        namespace: String,
    ): NativeI18nBundle {
        unsupportedSyncResourceRead(path)
    }

    actual fun loadResources(
        paths: List<String>,
        namespace: String,
    ): NativeI18nLoadResult {
        return NativeI18nLoadResult(
            loaded = 0,
            errors = paths.map { path ->
                "$path: synchronous classpath resource loading is not available on Web/Wasm. Register JSON with NativeI18nRegistry.registerJson()."
            },
        )
    }

    actual fun loadFile(
        path: String,
        namespace: String,
    ): NativeI18nBundle {
        unsupportedSyncResourceRead(path)
    }

    private fun unsupportedSyncResourceRead(path: String): Nothing {
        error(
            "Synchronous resource/file loading is not available on Web/Wasm for '$path'. " +
                "Use NativeI18nRegistry.registerJson() from the host app or the web demo resource loader.",
        )
    }
}

actual object NativeMessageFormat {
    actual fun format(
        pattern: String,
        args: Map<String, Any?>,
        localeTag: String,
    ): String {
        return runCatching {
            val formatter = NativeWasmIntlMessageFormat(pattern, localeTag)
            nativeWasmFormatMessage(formatter, args.toNativeWasmMessageJson())
        }.getOrElse {
            nativeFormatMessageFallback(pattern = pattern, args = args, localeTag = localeTag)
        }
    }
}

@JsModule("intl-messageformat")
@JsName("IntlMessageFormat")
private external class NativeWasmIntlMessageFormat(
    pattern: String,
    locale: String,
)

@JsFun("(formatter, argsJson) => String(formatter.format(JSON.parse(argsJson)))")
private external fun nativeWasmFormatMessage(
    formatter: NativeWasmIntlMessageFormat,
    argsJson: String,
): String

private fun Map<String, Any?>.toNativeWasmMessageJson(): String {
    return entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
        "\"${key.nativeWasmJsonEscape()}\":${value.toNativeWasmJsonValue()}"
    }
}

private fun Any?.toNativeWasmJsonValue(): String {
    return when (this) {
        null -> "null"
        is Boolean -> toString()
        is Byte, is Short, is Int, is Long -> toString()
        is Float -> if (isFinite()) toString() else "null"
        is Double -> if (isFinite()) toString() else "null"
        is Char -> "\"${toString().nativeWasmJsonEscape()}\""
        is String -> "\"${nativeWasmJsonEscape()}\""
        else -> "\"${toString().nativeWasmJsonEscape()}\""
    }
}

private fun String.nativeWasmJsonEscape(): String {
    return buildString(length) {
        this@nativeWasmJsonEscape.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (char.code < 0x20) {
                    append("\\u")
                    append(char.code.toString(16).padStart(4, '0'))
                } else {
                    append(char)
                }
            }
        }
    }
}
