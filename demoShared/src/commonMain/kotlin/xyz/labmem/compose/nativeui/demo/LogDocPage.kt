package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.*
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
@ReadOnlyComposable
private fun logMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun logDemoTitleKey(id: String): String = "demo.log.demos.$id.title"
private fun logDemoDescriptionKey(id: String): String = "demo.log.demos.$id.description"
private fun logApiSectionKey(id: String): String = "demo.log.apiSections.$id"

private fun logApiRow(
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
    descriptionKey = "demo.log.api.$section.$key",
)

@Composable
fun LogPageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    DocPageHeader(
        title = "日志 Log",
        subtitle = "给不断增长的文本一个安静可靠的窗口。",
    )

    DocSection(title = "预备条件") {
        NativeAlert(
            title = "注意",
            type = NativeAlertType.Warning,
            bordered = false,
            text = logMessage(
                "demo.log.precondition",
                "Naive UI 不内置 highlight.js；Compose 侧复用 NativeCodeHighlighter，hljs 只是兼容别名。需要精准日志语言时，可通过 highlighter 或 NativeConfig.codeHighlighter 注入。",
            ),
        )
    }

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                logCard("size", "行数", "使用 rows 来设定 Log 的尺寸。", logSizeCode()) {
                    LogSizeDemo()
                },
                logCard("event", "事件", "触顶、触底和继续滚轮加载是不同事件。", logEventCode()) {
                    LogEventDemo(onPushMessage)
                },
                logCard("scroll", "滚动", "通过 controller.scrollTo() 滚动到顶部、底部或指定位置。", logScrollCode()) {
                    LogScrollDemo(onPushMessage)
                },
                logCard("highlight", "高亮", "通过 NativeCodeHighlighter 高亮每一行日志。", logHighlightCode()) {
                    LogHighlightDemo()
                },
                logCard("loading", "加载", "loading 会在右上角显示加载胶囊。", logLoadingCode()) {
                    LogLoadingDemo()
                },
                logCard("autoBottom", "滚动到最新", "仅在用户停留在底部时追踪新日志；上翻后暂停，避免抢走阅读位置。", logAutoBottomCode()) {
                    LogAutoBottomDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Log Props",
        titleKey = logApiSectionKey("props"),
        rows = listOf(
            logApiRow("props", "log", "log", "String?", "null", "整段日志内容；非空时优先于 lines。未设置 language 时整段使用单个 Text 快路径，避免逐行组合。"),
            logApiRow("props", "lines", "lines", "List<String>", "emptyList()", "按行提供日志内容；当 log 非空时不生效。"),
            logApiRow("props", "loading", "loading", "Boolean", "false", "是否显示加载胶囊。"),
            logApiRow("props", "trim", "trim", "Boolean", "false", "是否对每一行日志 trim 后展示。"),
            logApiRow("props", "language", "language", "String?", "null", "日志语言标识；非空时按行调用高亮器，保留 Naive 语义但组合成本高于纯文本快路径。"),
            logApiRow("props", "rows", "rows", "Int", "15", "日志视窗行数；至少为 1，并与实际 sp 字号、系统 font scale 和 lineHeight 共同计算高度。"),
            logApiRow("props", "fontSize", "fontSize", "Int", "14", "日志文字字号，单位 sp；Android 大字体等系统 font scale 会同步放大视窗。"),
            logApiRow("props", "lineHeight", "lineHeight", "Float", "1.25", "日志行高倍率。"),
            logApiRow("props", "offsetTop", "offsetTop", "Int", "0", "距离顶部多少滚动像素内触发 reachTop。"),
            logApiRow("props", "offsetBottom", "offsetBottom", "Int", "0", "距离底部多少滚动像素内触发 reachBottom。"),
            logApiRow("props", "highlighter", "highlighter", "NativeCodeHighlighter?", "null", "局部高亮器；优先级高于全局配置。"),
            logApiRow("props", "hljs", "hljs", "NativeCodeHighlighter?", "null", "Naive 风格兼容别名；Compose 侧建议使用 highlighter。"),
            logApiRow("props", "spinProps", "spinProps", "NativeLogSpinProps?", "null", "加载图标属性，支持 stroke、strokeWidth、scale 和 radius。"),
            logApiRow("props", "controller", "controller", "NativeLogController", "rememberNativeLogController()", "日志控制器，提供 scrollTo。"),
            logApiRow("props", "onReachTop", "onReachTop", "() -> Unit", "null", "滚动位置到达顶部时触发。"),
            logApiRow("props", "onReachBottom", "onReachBottom", "() -> Unit", "null", "滚动位置到达底部时触发。"),
            logApiRow("props", "onRequireMore", "onRequireMore", "(NativeLogScrollPosition) -> Unit", "null", "触顶/触底，或已经在边界继续滚轮时触发。"),
            logApiRow("props", "onScroll", "onScroll", "(top: Int, maxValue: Int) -> Unit", "null", "滚动位置实际变化时回调物理像素；silent controller 滚动不会派发，可用于暂停或恢复 follow-tail。"),
        ) + customizationApiRows("style", "NativeLogStyle", "NativeLogInteractions"),
    )

    DocApiSection(
        title = "Methods / Theme / Differences",
        titleKey = logApiSectionKey("usage"),
        rows = listOf(
            logApiRow("usage", "scrollToPosition", "controller.scrollTo(position, silent)", "Top | Bottom", "-", "滚动到顶部或底部；请求在下一帧读取最新内容高度，连续命令最后一次生效，silent=true 抑制本次回调。"),
            logApiRow("usage", "scrollToTop", "controller.scrollTo(top, silent)", "Int", "-", "滚动到指定垂直像素位置。"),
            logApiRow("usage", "theme", "NativeComponentThemeOverrides.log", "((NativeLogTokens) -> NativeLogTokens)?", "null", "可覆盖加载胶囊颜色、边框、字号和 loading 色。正文样式来自 Code token。"),
            logApiRow("usage", "code", "Code peer", "-", "-", "无 language 时整段复用一个 NativeCode/Text；启用 language 后按行高亮。精准语法建议注入 NativeCodeHighlighter。"),
            logApiRow("usage", "scrollbar", "NativeScrollbar", "-", "-", "Hover 在指针平台悬浮时显示；Android/触屏 Web 在实际滚动期间显示，拖动拇指时保持可见。"),
            logApiRow("usage", "dom", "DOM-only attrs", "-", "-", "Naive 的 DOM class/style、HTML scroll event 对象不作为 Compose API 暴露。"),
        ),
    )
}

private fun logCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = logDemoTitleKey(id),
    descriptionKey = logDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun LogSizeDemo() {
    NativeLog(
        rows = 5,
        log = (1..6).joinToString("\n"),
    )
}

@Composable
private fun LogEventDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    var logs by remember { mutableStateOf(makeDemoLogLines(16)) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    NativeLog(
        log = logs.joinToString("\n"),
        loading = loading,
        trim = true,
        rows = 8,
        onRequireMore = { from ->
            pushLogMessage(onPushMessage, "Require More from ${from.name.lowercase()}")
            appendLogFromBoundary(
                from = from,
                loading = loading,
                setLoading = { loading = it },
                scope = scope,
                logs = logs,
                setLogs = { logs = it },
            )
        },
        onReachTop = { pushLogMessage(onPushMessage, "Reach Top") },
        onReachBottom = { pushLogMessage(onPushMessage, "Reach Bottom") },
    )
}

@Composable
private fun LogScrollDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    val controller = rememberNativeLogController()
    val logs = remember { makeDemoLogLines(16) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButtonGroup {
            NativeButton(text = logMessage("demo.log.samples.bottom", "Bottom")) {
                controller.scrollTo(NativeLogScrollPosition.Bottom)
            }
            NativeButton(text = logMessage("demo.log.samples.bottomSilent", "Bottom silent")) {
                controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
            }
            NativeButton(text = logMessage("demo.log.samples.top", "Top")) {
                controller.scrollTo(NativeLogScrollPosition.Top)
            }
            NativeButton(text = logMessage("demo.log.samples.topSilent", "Top silent")) {
                controller.scrollTo(NativeLogScrollPosition.Top, silent = true)
            }
        }
        NativeLog(
            controller = controller,
            log = logs.joinToString("\n"),
            trim = true,
            rows = 8,
            onRequireMore = { from ->
                pushLogMessage(onPushMessage, "Require More from ${from.name.lowercase()}")
            },
            onReachTop = { pushLogMessage(onPushMessage, "Reach Top") },
            onReachBottom = { pushLogMessage(onPushMessage, "Reach Bottom") },
        )
    }
}

@Composable
private fun LogHighlightDemo() {
    val highlighter = remember {
        NativeCodeHighlighter { code, _, colors ->
            buildAnnotatedString {
                append(code)
                Regex("""\b\d+(?:\.\d+)?\b""").findAll(code).forEach {
                    addStyle(
                        SpanStyle(color = colors.number, fontWeight = FontWeight.SemiBold),
                        it.range.first,
                        it.range.last + 1,
                    )
                }
            }
        }
    }
    NativeLog(
        log = makeDemoLogLines(24).joinToString("\n"),
        language = "naive-log",
        highlighter = highlighter,
        trim = true,
        rows = 8,
    )
}

@Composable
private fun LogLoadingDemo() {
    var loading by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeSwitch(value = loading, onUpdateValue = { loading = it as Boolean })
        NativeLog(
            loading = loading,
            log = makeDemoLogLines(24).joinToString("\n"),
            rows = 8,
        )
    }
}

@Composable
private fun LogAutoBottomDemo() {
    val controller = rememberNativeLogController()
    var count by remember { mutableIntStateOf(2) }
    var followTail by remember { mutableStateOf(true) }
    val logs = remember(count) {
        (1..count).flatMap { index ->
            makeDemoLogLines(4, seed = index * 11)
        }
    }

    LaunchedEffect(logs.size, followTail) {
        if (followTail) {
            controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButtonGroup {
            NativeButton(text = logMessage("demo.log.samples.addData", "Add data")) {
                count += 1
            }
            NativeButton(
                text = if (followTail) {
                    logMessage("demo.log.samples.followingLatest", "Following latest")
                } else {
                    logMessage("demo.log.samples.followLatest", "Follow latest")
                },
                disabled = followTail,
                onClick = {
                    followTail = true
                    controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
                },
            )
        }
        NativeLog(
            controller = controller,
            log = logs.joinToString("\n"),
            language = "naive-log",
            highlighter = NativeCodeHighlighter { code, _, colors ->
                buildAnnotatedString {
                    append(code)
                    Regex("""\b\d+\b""").findAll(code).forEach {
                        addStyle(SpanStyle(color = colors.number, fontWeight = FontWeight.SemiBold), it.range.first, it.range.last + 1)
                    }
                }
            },
            trim = true,
            rows = 8,
            onScroll = { top, maxValue ->
                followTail = maxValue - top <= 24
            },
        )
    }
}

private fun makeDemoLogLines(count: Int, seed: Int = 0): List<String> =
    List(count) { index ->
        val value = (seed + index + 1) * 17
        "[${(index + 1).toString().padStart(2, '0')}] worker-${value % 7} processed ${value * 3} bytes in ${40 + value % 90}ms"
    }

private fun pushLogMessage(onPushMessage: (NativeMessageItem) -> Unit, content: String) {
    onPushMessage(NativeMessageItem(content = content, type = NativeMessageType.Info))
}

private fun appendLogFromBoundary(
    from: NativeLogScrollPosition,
    loading: Boolean,
    setLoading: (Boolean) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope,
    logs: List<String>,
    setLogs: (List<String>) -> Unit,
) {
    if (loading) return
    setLoading(true)
    scope.launch {
        delay(1000)
        setLogs(
            if (from == NativeLogScrollPosition.Top) {
                makeDemoLogLines(10) + logs
            } else {
                logs + makeDemoLogLines(10)
            },
        )
        setLoading(false)
    }
}

private fun logSizeCode(): String = """
    NativeLog(
        rows = 5,
        log = "1\n2\n3\n4\n5\n6",
    )
""".trimIndent()

private fun logEventCode(): String = """
    NativeLog(
        log = logs.joinToString("\n"),
        loading = loading,
        trim = true,
        onRequireMore = { from -> /* load from top or bottom */ },
        onReachTop = { /* reached top */ },
        onReachBottom = { /* reached bottom */ },
    )
""".trimIndent()

private fun logScrollCode(): String = """
    val controller = rememberNativeLogController()

    NativeButton(text = "Bottom") {
        controller.scrollTo(NativeLogScrollPosition.Bottom)
    }
    NativeButton(text = "Bottom silent") {
        controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
    }
    NativeLog(
        controller = controller,
        log = logs.joinToString("\n"),
        trim = true,
        onRequireMore = { from -> /* load from top or bottom */ },
        onReachTop = { /* reached top */ },
        onReachBottom = { /* reached bottom */ },
    )
""".trimIndent()

private fun logHighlightCode(): String = """
    NativeLog(
        log = logs.joinToString("\n"),
        language = "naive-log",
        highlighter = NativeCodeHighlighter { code, language, colors ->
            buildAnnotatedString {
                append(code)
                Regex("\\b\\d+(?:\\.\\d+)?\\b").findAll(code).forEach {
                    addStyle(SpanStyle(color = colors.number), it.range.first, it.range.last + 1)
                }
            }
        },
        trim = true,
    )
""".trimIndent()

private fun logLoadingCode(): String = """
    var loading by remember { mutableStateOf(false) }

    NativeSwitch(value = loading, onUpdateValue = { loading = it as Boolean })
    NativeLog(loading = loading, log = logs.joinToString("\n"))
""".trimIndent()

private fun logAutoBottomCode(): String = """
    val controller = rememberNativeLogController()
    var followTail by remember { mutableStateOf(true) }

    LaunchedEffect(logs.size, followTail) {
        if (followTail) {
            controller.scrollTo(NativeLogScrollPosition.Bottom, silent = true)
        }
    }
    NativeLog(
        controller = controller,
        log = logs.joinToString("\n"),
        onScroll = { top, maxValue ->
            followTail = maxValue - top <= 24
        },
    )
""".trimIndent()
