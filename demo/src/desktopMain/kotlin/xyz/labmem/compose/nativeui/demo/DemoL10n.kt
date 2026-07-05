package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

internal val LocalDemoPageKey = staticCompositionLocalOf<String?> { null }

internal object DemoRuntimeL10n {
    var locale: NativeLocale = NativeLocale.zhCN()
}

@Composable
internal fun ProvideDemoPageKey(
    pageKey: String,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDemoPageKey provides pageKey, content = content)
}

@Composable
@ReadOnlyComposable
internal fun demoText(
    source: String,
    args: Map<String, Any?> = emptyMap(),
): String {
    return NativeThemeDefaults.locale.demoText(source = source, args = args)
}

internal fun NativeLocale.demoText(
    source: String,
    args: Map<String, Any?> = emptyMap(),
): String {
    val key = demoSourceKey(source)
    val fallback = if (localeTag.startsWith("en")) demoEnglishFallback(source) else source
    return t(
        key = key,
        args = args,
        fallback = fallback,
    ).takeUsableI18nResult(key = key, fallback = fallback)
}

internal fun demoStaticText(
    source: String,
    args: Map<String, Any?> = emptyMap(),
): String {
    return DemoRuntimeL10n.locale.demoText(source = source, args = args)
}

internal fun NativeLocale.demoMessage(
    key: String,
    args: Map<String, Any?> = emptyMap(),
    fallback: String? = null,
): String {
    val resolvedFallback = fallback ?: key
    return t(key = key, args = args, fallback = fallback)
        .takeUsableI18nResult(key = key, fallback = resolvedFallback)
}

internal fun NativeLocale.demoMessageOrNull(
    key: String,
    args: Map<String, Any?> = emptyMap(),
): String? {
    val result = t(key = key, args = args, fallback = null)
    val normalized = result.trim()
    return result.takeIf {
        normalized.isNotEmpty() &&
            !normalized.equals("null", ignoreCase = true) &&
            result != key
    }
}

internal fun demoSourceKey(source: String): String {
    return "demo.text.${source.fnv1a32Hex()}"
}

private fun String.fnv1a32Hex(): String {
    var hash = 0x811c9dc5.toInt()
    for (char in this) {
        hash = hash xor char.code
        hash *= 0x01000193
    }
    return hash.toUInt().toString(16).padStart(8, '0')
}

private fun demoEnglishFallback(source: String): String {
    val normalized = source.trim()
    val parenEnglish = Regex("[（(]([A-Za-z0-9][A-Za-z0-9 /_+&.-]*)[）)]")
        .find(normalized)
        ?.groupValues
        ?.getOrNull(1)
        ?.trim()
    if (!parenEnglish.isNullOrEmpty()) return parenEnglish.toDemoTitleCase()

    val asciiStart = normalized.indexOfFirst { it in 'A'..'Z' || it in 'a'..'z' }
    if (asciiStart >= 0) {
        return normalized.substring(asciiStart)
            .trim(' ', ':', '：', '(', ')', '（', '）')
            .ifEmpty { normalized }
    }

    return normalized
}

private fun String.takeUsableI18nResult(key: String, fallback: String): String {
    val normalized = trim()
    return if (
        normalized.isEmpty() ||
        normalized.equals("null", ignoreCase = true) ||
        normalized == key
    ) {
        fallback
    } else {
        this
    }
}

private fun String.toDemoTitleCase(): String {
    return split(Regex("[-_ ]+"))
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
}
