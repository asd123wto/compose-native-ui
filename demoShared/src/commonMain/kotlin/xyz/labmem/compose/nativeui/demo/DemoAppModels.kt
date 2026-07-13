package xyz.labmem.compose.nativeui.demo

import xyz.labmem.compose.nativeui.theme.NativeLocale

enum class ThemeMode {
    Light,
    Dark,
    System,
}

enum class DemoLanguage(
    val localeTag: String,
) {
    ZhCN("zh-CN"),
    EnUS("en-US");

    val locale: NativeLocale
        get() = NativeLocale.forLocaleTag(localeTag)
}

/** Optional host hook used by the Desktop startup window. Android and Web use the no-op default. */
interface DemoStartupHandle {
    fun update(stage: String, detail: String, progress: Float)

    fun close()
}

object NoopDemoStartupHandle : DemoStartupHandle {
    override fun update(stage: String, detail: String, progress: Float) = Unit

    override fun close() = Unit
}
