package xyz.labmem.compose.nativeui.i18n

import android.icu.text.MessageFormat
import android.icu.util.ULocale
import java.io.File
import java.text.FieldPosition

actual object NativeI18nRuntime {
    private val nativeUiResourcePaths = listOf(
        "composeResources/xyz.labmem.compose.nativeui.generated.resources/files/i18n/zh-CN.json",
        "composeResources/xyz.labmem.compose.nativeui.generated.resources/files/i18n/en-US.json",
    )

    actual fun loadNativeUiDefaults(): NativeI18nLoadResult {
        return loadResources(
            paths = nativeUiResourcePaths,
            namespace = NativeI18nNamespaces.NativeUi,
        )
    }

    actual fun loadResource(
        path: String,
        namespace: String,
    ): NativeI18nBundle {
        val normalizedPath = path.trimStart('/')
        val classLoader = Thread.currentThread().contextClassLoader
            ?: NativeI18nRuntime::class.java.classLoader
        val stream = classLoader?.getResourceAsStream(normalizedPath)
            ?: NativeI18nRuntime::class.java.classLoader?.getResourceAsStream(normalizedPath)
            ?: error("I18n resource not found: $path")
        val json = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        return NativeI18nRegistry.registerJson(
            localeTag = localeTagFromPath(path),
            json = json,
            namespace = namespace,
        )
    }

    actual fun loadResources(
        paths: List<String>,
        namespace: String,
    ): NativeI18nLoadResult {
        var loaded = 0
        val errors = mutableListOf<String>()
        paths.forEach { path ->
            runCatching {
                loadResource(path = path, namespace = namespace)
                loaded += 1
            }.onFailure { error ->
                errors += "${path}: ${error.message ?: error::class.simpleName.orEmpty()}"
            }
        }
        return NativeI18nLoadResult(loaded = loaded, errors = errors)
    }

    actual fun loadFile(
        path: String,
        namespace: String,
    ): NativeI18nBundle {
        val file = File(path)
        val json = file.readText(Charsets.UTF_8)
        return NativeI18nRegistry.registerJson(
            localeTag = localeTagFromPath(file.name),
            json = json,
            namespace = namespace,
        )
    }

    private fun localeTagFromPath(path: String): String {
        return path.substringAfterLast('/')
            .substringAfterLast(File.separatorChar)
            .substringBeforeLast('.')
            .replace('_', '-')
    }
}

actual object NativeMessageFormat {
    actual fun format(
        pattern: String,
        args: Map<String, Any?>,
        localeTag: String,
    ): String {
        return runCatching {
            val format = MessageFormat(pattern, ULocale.forLanguageTag(localeTag))
            val values = HashMap<String, Any>()
            args.forEach { (key, value) ->
                values[key] = value ?: ""
            }
            format.format(values, StringBuffer(), FieldPosition(0)).toString()
        }.getOrElse {
            // Android host tests expose ICU stubs without formatter data. Devices use ICU above.
            nativeFormatMessageFallback(pattern = pattern, args = args, localeTag = localeTag)
        }
    }
}
