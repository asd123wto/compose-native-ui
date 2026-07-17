package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

private fun loadingBarDemoTitleKey(id: String): String = "demo.loadingBar.demos.$id.title"

private fun loadingBarDemoDescriptionKey(id: String): String = "demo.loadingBar.demos.$id.description"

private fun loadingBarApiSectionKey(id: String): String = "demo.loadingBar.apiSections.$id"

@Composable
private fun loadingBarMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.loadingBar.$key", fallback = fallback)
}

private fun loadingBarApiRow(
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.loadingBar.api.$section.$key",
)

@Composable
fun LoadingBarPageAdvanced() {
    DocPageHeader(
        title = "加载条 Loading Bar",
        subtitle = "焦虑的安慰剂，疗效尚可。",
    )

    NativeAlert(
        title = loadingBarMessage("notice.title", "使用前提"),
        type = NativeAlertType.Warning,
        bordered = false,
        text = loadingBarMessage(
            "notice.content",
            "如果你想使用加载条，需要把调用其方法的内容放在 NativeLoadingBarProvider 内部并通过 useNativeLoadingBar() 取得实例。",
        ),
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                loadingBarCard("basic", "基础用法", "", loadingBarBasicCode()) {
                    LoadingBarBasicDemo()
                },
                loadingBarCard("container", "在局部使用进度条", "你可以通过 Provider 的放置位置和容器修饰符控制进度条显示在哪个区域。", loadingBarContainerCode()) {
                    LoadingBarContainerDemo()
                },
                loadingBarCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.loadingBar 或 NativeLoadingBarStyle 覆盖颜色与高度。", loadingBarThemeCode()) {
                    LoadingBarThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeLoadingBarProvider Props",
        titleKey = loadingBarApiSectionKey("providerProps"),
        rows = listOf(
            loadingBarApiRow("providerProps", "state", "state", "NativeLoadingBarState", "rememberNativeLoadingBarState()", "Provider 持有的加载条状态，也可由外部创建并传入。"),
            loadingBarApiRow("providerProps", "modifier", "modifier", "Modifier", "Modifier", "Provider 外层容器修饰符；通常用于决定加载条可覆盖的区域。"),
            loadingBarApiRow("providerProps", "containerModifier", "containerModifier", "Modifier", "Modifier", "加载条容器修饰符，对应 Naive container-style / container-class 的 Compose 映射。"),
            loadingBarApiRow("providerProps", "loadingBarModifier", "loadingBarModifier", "Modifier", "Modifier", "加载条本体修饰符；用于补充裁剪、透明度等 Compose 样式。"),
            loadingBarApiRow("providerProps", "loadingBarStyle", "loadingBarStyle", "NativeLoadingBarStyle", "NativeLoadingBarStyle()", "覆盖 loading/error 颜色和高度，并为 root/bar 提供读取 status/progress 的 part 样式。"),
            DocApiRow(
                "interactions",
                "NativeLoadingBarInteractions",
                "NativeLoadingBarInteractions()",
                "为 root/bar 绑定语义事件；组件只在命令式加载条可见与离场期间登记 Inspector。",
                descriptionKey = "demo.customization.api.loadingBar.interactions",
            ),
            loadingBarApiRow("providerProps", "content", "content", "@Composable BoxScope.() -> Unit", "-", "默认内容 slot；调用 useNativeLoadingBar() 的内容应位于该 Provider 内部。"),
        ),
    )

    DocApiSection(
        title = "NativeLoadingBarState Methods",
        titleKey = loadingBarApiSectionKey("methods"),
        rows = listOf(
            loadingBarApiRow("methods", "start", "start()", "() -> Unit", "-", "开始加载条，宽度从 0% 线性推进到 80%。"),
            loadingBarApiRow("methods", "finish", "finish()", "() -> Unit", "-", "完成加载条，200ms 推进到 100%，随后 800ms 淡出。"),
            loadingBarApiRow("methods", "error", "error()", "() -> Unit", "-", "将加载条切换为错误状态并结束；如果尚未 start，会直接显示 100% 错误条再淡出。"),
            loadingBarApiRow("methods", "fail", "fail()", "() -> Unit", "-", "error() 的别名，便于和部分业务命名保持一致。"),
            loadingBarApiRow("methods", "update", "update(value)", "(Float) -> Unit", "-", "Compose 扩展能力，手动更新进度，取值会限制在 0..0.95。"),
            loadingBarApiRow("methods", "destroy", "destroy()", "() -> Unit", "-", "立即销毁并重置加载条状态。"),
        ),
    )

    DocApiSection(
        title = "Style / Theme / Differences",
        titleKey = loadingBarApiSectionKey("usage"),
        rows = listOf(
            loadingBarApiRow("usage", "style", "NativeLoadingBarStyle", "data class", "colors/height + root/bar", "局部颜色与高度未设置时读取 NativeLoadingBarTokens；root/bar resolver 读取实时 status、progress 与 visible 状态。"),
            loadingBarApiRow("usage", "tokens", "NativeComponentThemeOverrides.loadingBar", "((NativeLoadingBarTokens) -> NativeLoadingBarTokens)?", "null", "主题 token 覆盖入口；默认高度为 2.dp，loading 色为 primary，暗色 error 色对齐 Naive UI 使用 red。"),
            loadingBarApiRow("usage", "provider", "useNativeLoadingBar()", "@Composable () -> NativeLoadingBarState", "-", "对应 Naive useLoadingBar；必须在 NativeLoadingBarProvider 内调用。"),
            loadingBarApiRow("usage", "discrete", "createNativeDiscreteApi(...).loadingBar", "NativeLoadingBarState", "-", "离散 API 复用同一套状态和动画，适合在 Provider 外触发全局加载条。"),
            loadingBarApiRow("usage", "to", "to / container-class / container-style", "-", "-", "Naive 的 DOM Teleport 和 class/style 不直接搬运；Compose 通过 Provider 放置位置、modifier 和 containerModifier 表达挂载容器。"),
            loadingBarApiRow("usage", "animation", "animation", "-", "-", "动画对齐 Naive UI：start 0% -> 80% 用 4s linear，finish/error 200ms 到 100%，进入 300ms、离开 800ms 淡出。"),
        ),
    )
}

private fun loadingBarCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = loadingBarDemoTitleKey(id),
    descriptionKey = loadingBarDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun LoadingBarBasicDemo() {
    val state = rememberNativeLoadingBarState()
    NativeLoadingBarProvider(
        modifier = Modifier.fillMaxWidth(),
        state = state,
    ) {
        LoadingBarBasicTrigger()
    }
}

@Composable
private fun LoadingBarBasicTrigger() {
    val loadingBar = useNativeLoadingBar()
    var disabled by remember { mutableStateOf(true) }
    NativeSpace(wrap = true) {
        NativeButton(text = loadingBarMessage("samples.start", "开始")) {
            loadingBar.start()
            disabled = false
        }
        NativeButton(
            text = loadingBarMessage("samples.finish", "结束"),
            disabled = disabled,
        ) {
            loadingBar.finish()
            disabled = true
        }
        NativeButton(text = loadingBarMessage("samples.error", "报个错")) {
            loadingBar.error()
            disabled = true
        }
    }
}

@Composable
private fun LoadingBarContainerDemo() {
    val state = rememberNativeLoadingBarState()
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)
    NativeLoadingBarProvider(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(shape)
            .background(palette.cardAlt)
            .border(1.dp, palette.border, shape),
        state = state,
        containerModifier = Modifier.padding(1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = loadingBarMessage("samples.containerHint", "加载条会被限制在这个局部容器顶部。"),
                color = palette.textMuted,
                fontSize = 13.sp,
            )
            NativeSpace(wrap = true) {
                NativeButton(text = "Start", onClick = state::start)
                NativeButton(text = "Finish", onClick = state::finish)
            }
        }
    }
}

@Composable
private fun LoadingBarThemeDemo() {
    val state = rememberNativeLoadingBarState()
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    loadingBar = { tokens ->
                        tokens.copy(
                            loadingColor = if (palette.isDark) Color(0xFF70C0E8) else palette.info,
                            errorColor = if (palette.isDark) Color(0xFFFF7A7A) else palette.error,
                            height = 4.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeLoadingBarProvider(
            modifier = Modifier.fillMaxWidth(),
            state = state,
        ) {
            NativeSpace(wrap = true, align = NativeSpaceAlign.Center) {
                NativeButton(text = loadingBarMessage("samples.start", "开始"), onClick = state::start)
                NativeButton(text = loadingBarMessage("samples.finish", "结束"), onClick = state::finish)
                NativeButton(text = loadingBarMessage("samples.error", "报个错"), onClick = state::error)
            }
        }
    }
}

private fun loadingBarBasicCode(): String = """
NativeLoadingBarProvider {
    LoadingBarTrigger()
}

@Composable
fun LoadingBarTrigger() {
    val loadingBar = useNativeLoadingBar()
    var disabled by remember { mutableStateOf(true) }
    NativeSpace {
        NativeButton(text = "开始") {
            loadingBar.start()
            disabled = false
        }
        NativeButton(text = "结束", disabled = disabled) {
            loadingBar.finish()
            disabled = true
        }
        NativeButton(text = "报个错") {
            loadingBar.error()
            disabled = true
        }
    }
}
""".trimIndent()

private fun loadingBarContainerCode(): String = """
val loadingBar = rememberNativeLoadingBarState()
val shape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)

NativeLoadingBarProvider(
    modifier = Modifier
        .fillMaxWidth()
        .height(142.dp)
        .clip(shape)
        .background(NativeThemeDefaults.palette.cardAlt)
        .border(1.dp, NativeThemeDefaults.palette.border, shape),
    state = loadingBar,
    // Compose 用 Provider 的放置位置和容器 modifier 表达 Naive 的 to/container-style。
    containerModifier = Modifier.padding(1.dp)
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("加载条会被限制在这个局部容器顶部。")
        NativeSpace {
            NativeButton(text = "Start", onClick = loadingBar::start)
            NativeButton(text = "Finish", onClick = loadingBar::finish)
        }
    }
}
""".trimIndent()

private fun loadingBarThemeCode(): String = """
val loadingBar = rememberNativeLoadingBarState()
val palette = NativeThemeDefaults.palette

NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                loadingBar = { tokens ->
                    tokens.copy(
                        loadingColor = if (palette.isDark) Color(0xFF70C0E8) else palette.info,
                        errorColor = if (palette.isDark) Color(0xFFFF7A7A) else palette.error,
                        height = 4.dp
                    )
                }
            )
        )
    )
) {
    NativeLoadingBarProvider(state = loadingBar) {
        NativeSpace {
            NativeButton(text = "开始", onClick = loadingBar::start)
            NativeButton(text = "结束", onClick = loadingBar::finish)
            NativeButton(text = "报个错", onClick = loadingBar::error)
        }
    }
}
""".trimIndent()
