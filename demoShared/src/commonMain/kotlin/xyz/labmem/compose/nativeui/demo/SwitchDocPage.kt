package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.components.NativeSwitchRailInfo
import xyz.labmem.compose.nativeui.components.NativeSwitchRailStyle
import xyz.labmem.compose.nativeui.components.NativeSwitchSize
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun SwitchPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    val scope = rememberCoroutineScope()

    var basicValue by remember { mutableStateOf(false) }
    var loadingValue by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var eventValue by remember { mutableStateOf(false) }
    var customValue by remember { mutableStateOf<Any>("周末支持一下") }
    var iconValue by remember { mutableStateOf(false) }
    var controlledValue by remember { mutableStateOf<Any?>(null) }

    DocPageHeader(
        title = "开关 Switch",
        subtitle = "我有一个 Switch，不过没时间玩。每每这个时候，我都会回忆起童年玩 NDS 的快乐时光。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "",
                    code = { basicSwitchCode() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = basicValue,
                            onUpdateValue = { basicValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = basicValue,
                            disabled = true,
                        )
                    }
                },
                DocDemoCardSpec(
                    title = locale.demoMessage("demo.pages.switch.demos.controlledNull.title", fallback = "受控空值"),
                    description = locale.demoMessage(
                        "demo.pages.switch.demos.controlledNull.description",
                        fallback = "controlled=true 让 value=null 表示受控未选中，而不是回退 defaultValue。",
                    ),
                    code = { controlledNullSwitchCode() },
                ) {
                    NativeSwitch(
                        value = controlledValue,
                        controlled = true,
                        checkedValue = "on",
                        uncheckedValue = "off",
                        onUpdateValue = { controlledValue = it },
                    )
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "",
                    code = { sizeSwitchCode() },
                ) {
                    DocDemoRow {
                        NativeSwitch(size = NativeSwitchSize.Small)
                        NativeSwitch(size = NativeSwitchSize.Medium)
                        NativeSwitch(size = NativeSwitchSize.Large)
                    }
                },
                DocDemoCardSpec(
                    title = "内容",
                    description = "向开关中加入内容。",
                    code = { contentSwitchCode() },
                ) {
                    NativeSwitch(
                        checkedContent = {
                            Text(demoText("自然赠予你，树冠 微风 肩头的暴雨"))
                        },
                        uncheckedContent = {
                            Text(demoText("片刻后生成，平衡 忠诚 不息的身体"))
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "加载中",
                    description = "",
                    code = { loadingSwitchCode() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            loading = true,
                            rubberBand = false,
                        )
                        NativeSwitch(
                            value = loadingValue,
                            loading = loading,
                            rubberBand = false,
                            onUpdateValue = { next ->
                                loading = true
                                scope.launch {
                                    delay(2000)
                                    loadingValue = next as Boolean
                                    loading = false
                                }
                            },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "",
                    code = { eventSwitchCode() },
                ) {
                    NativeSwitch(
                        value = eventValue,
                        onUpdateValue = {
                            eventValue = it as Boolean
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "自定义选中值",
                    description = "使用 `checked-value` 和 `unchecked-value` 来自定义值。",
                    code = { customValueSwitchCode() },
                ) {
                    NativeSwitch(
                        value = customValue,
                        checkedValue = "周末加班",
                        uncheckedValue = "周末支持一下",
                        onUpdateValue = { customValue = it },
                    )
                },
                DocDemoCardSpec(
                    title = "形状",
                    description = "开关可以设为方形。",
                    code = { shapeSwitchCode() },
                ) {
                    DocDemoRow {
                        NativeSwitch(round = false)
                        NativeSwitch()
                    }
                },
                DocDemoCardSpec(
                    title = "自定义颜色",
                    description = "",
                    code = { colorSwitchCode() },
                ) {
                    NativeSwitch(
                        railStyle = { info: NativeSwitchRailInfo ->
                            if (info.checked) {
                                NativeSwitchRailStyle(
                                    background = Color(0xFFD03050),
                                    focusRing = Color(0x40D03050),
                                )
                            } else {
                                NativeSwitchRailStyle(
                                    background = Color(0xFF2080F0),
                                    focusRing = Color(0x402080F0),
                                )
                            }
                        },
                        checkedContent = {
                            Text(demoText("傍晚六点下班"))
                        },
                        uncheckedContent = {
                            Text(demoText("午夜零点下班"))
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "自定义图标",
                    description = "",
                    code = { iconSwitchCode() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = iconValue,
                            size = NativeSwitchSize.Medium,
                            icon = {
                                ProvideTextStyle(LocalTextStyle.current.copy(fontSize = 14.sp, lineHeight = 18.sp)) {
                                    Text("🤔")
                                }
                            },
                            onUpdateValue = { iconValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = iconValue,
                            size = NativeSwitchSize.Large,
                            checkedIcon = { SwitchArrowGlyph(forward = true, color = palette.textMuted) },
                            uncheckedIcon = { SwitchArrowGlyph(forward = false, color = palette.textMuted) },
                            onUpdateValue = { iconValue = it as Boolean },
                        )
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeSwitch API",
        rows = listOf(
            switchApiRow(locale, "value", "Any?", "null", "非 null 自动受控；controlled=true 时 null 表示受控未选中。"),
            switchApiRow(locale, "controlled", "Boolean", "false", "显式受控模式，用于表达 value=null。"),
            switchApiRow(locale, "defaultValue", "Any", "false", "只在首次组合初始化非受控状态。"),
            DocApiRow("checkedValue", "Any", "true", "选中值"),
            DocApiRow("uncheckedValue", "Any", "false", "未选中值"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false"),
            DocApiRow("loading", "Boolean", "false", "加载状态（阻止切换）"),
            DocApiRow("size", "NativeSwitchSize?", "null", "显式值优先；null 时继承 FormItem 或 Switch 全局默认，最终默认 Medium"),
            DocApiRow("round", "Boolean", "true", "是否圆角开关"),
            DocApiRow("rubberBand", "Boolean", "true", "按压时是否启用橡皮筋形变"),
            DocApiRow(
                "railStyle",
                "((NativeSwitchRailInfo) -> NativeSwitchRailStyle)?",
                "null",
                "按 focused/checked 动态计算轨道样式",
            ),
            DocApiRow("spinProps", "NativeSwitchSpinProps", "NativeSwitchSpinProps()", "加载图标参数"),
            DocApiRow("checkedContent / uncheckedContent", "@Composable (() -> Unit)?", "null", "轨道文本内容插槽"),
            DocApiRow("icon / checkedIcon / uncheckedIcon", "@Composable (() -> Unit)?", "null", "按钮图标插槽"),
            switchApiRow(locale, "style", "NativeSwitchStyle", "NativeSwitchStyle()", "v4 单实例样式，覆盖 root/rail/thumb/icon/checkedContent/uncheckedContent。"),
            switchApiRow(locale, "interactions", "NativeSwitchInteractions", "NativeSwitchInteractions()", "为公开 part 绑定跨平台语义事件。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange", "((Any) -> Unit)?", "null", "值变化回调"),
            DocApiRow("onUpdateValue", "((Any) -> Unit)?", "null", "对齐 Naive UI 命名的更新回调"),
        ),
    )

    DocApiSection(
        title = "辅助类型 API",
        rows = listOf(
            DocApiRow("NativeSwitchSize", "enum", "Medium", "Small / Medium / Large"),
            DocApiRow("NativeSwitchRailInfo", "data class", "-", "focused / checked 上下文"),
            DocApiRow("NativeSwitchRailStyle", "data class", "-", "background/border/focusRing/text 颜色覆盖"),
            DocApiRow("NativeSwitchSpinProps", "data class", "-", "strokeWidth/color/scale/radius"),
            DocApiRow(
                "NativeSwitchPart",
                "enum",
                "-",
                "Root / Rail / Thumb / Icon / CheckedContent / UncheckedContent",
                descriptionKey = "demo.customization.api.switch.parts",
            ),
            DocApiRow(
                "NativeSwitchPartState",
                "data class",
                "-",
                "提供 checked、loading 与通用交互状态",
                descriptionKey = "demo.customization.api.switch.state",
            ),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.switch.api.usageTitle", fallback = "状态、交互与平台"),
        rows = listOf(
            switchUsageRow(locale, "stateOwnership", "受控和非受控交互都维护内部 shadow；受控显示始终由 value 决定。"),
            switchUsageRow(locale, "callbacks", "值没有变化时不重复触发回调或 Form input/change。"),
            switchUsageRow(locale, "keyboard", "Space 在 key-up 提交；loading 阻止切换但仍可聚焦，disabled 不可聚焦。"),
            switchUsageRow(locale, "semantics", "暴露 Role.Switch、ToggleableState、disabled 和可访问 onClick。"),
            switchUsageRow(locale, "platform", "Desktop 与鼠标 Web 显示指针光标；Android 和纯触屏 Web 不安装 hover cursor。"),
            switchUsageRow(locale, "customization", "切换先执行，再按命中 part -> root 派发；loading/disabled 不派发操作事件，焦点回调仅 root。"),
            switchUsageRow(locale, "performance", "Interaction、动画与输入状态保持在单个组件内；大量开关应放入 Lazy 列表。"),
        ),
    )
}

private fun switchApiRow(
    locale: NativeLocale,
    key: String,
    type: String,
    defaultValue: String,
    fallback: String,
): DocApiRow = DocApiRow(
    key,
    type,
    defaultValue,
    locale.demoMessage("demo.pages.switch.api.props.$key", fallback = fallback),
)

private fun switchUsageRow(locale: NativeLocale, key: String, fallback: String): DocApiRow = DocApiRow(
    key,
    "behavior",
    "-",
    locale.demoMessage("demo.pages.switch.api.usage.$key", fallback = fallback),
)

@Composable
private fun SwitchArrowGlyph(
    forward: Boolean,
    color: Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val y = size.height / 2f
        val startX = if (forward) size.width * 0.28f else size.width * 0.72f
        val endX = if (forward) size.width * 0.72f else size.width * 0.28f
        val strokeWidth = (size.minDimension * 0.09f).coerceIn(1.2f, 1.8f)
        drawLine(color, Offset(startX, y), Offset(endX, y), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        val arrowSign = if (forward) -1f else 1f
        drawLine(
            color,
            Offset(endX, y),
            Offset(endX + arrowSign * size.width * 0.18f, y - size.height * 0.18f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color,
            Offset(endX, y),
            Offset(endX + arrowSign * size.width * 0.18f, y + size.height * 0.18f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

private fun basicSwitchCode(): String = """
    var active by remember { mutableStateOf(false) }

    DocDemoRow {
        NativeSwitch(
            value = active,
            onUpdateValue = { active = it as Boolean }
        )
        NativeSwitch(
            value = active,
            disabled = true
        )
    }
""".trimIndent()

private fun sizeSwitchCode(): String = """
    DocDemoRow {
        NativeSwitch(size = NativeSwitchSize.Small)
        NativeSwitch(size = NativeSwitchSize.Medium)
        NativeSwitch(size = NativeSwitchSize.Large)
    }
""".trimIndent()

private fun controlledNullSwitchCode(): String = """
    var value by remember { mutableStateOf<Any?>(null) }

    NativeSwitch(
        value = value,
        controlled = true,
        checkedValue = "on",
        uncheckedValue = "off",
        onUpdateValue = { value = it },
    )
""".trimIndent()

private fun contentSwitchCode(): String = """
    NativeSwitch(
        checkedContent = { Text("自然赠予你，树冠 微风 肩头的暴雨") },
        uncheckedContent = { Text("片刻后生成，平衡 忠诚 不息的身体") }
    )
""".trimIndent()

private fun loadingSwitchCode(): String = """
    var active by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    DocDemoRow {
        NativeSwitch(rubberBand = false, loading = true)
        NativeSwitch(
            value = active,
            loading = loading,
            rubberBand = false,
            onUpdateValue = { next ->
                loading = true
                scope.launch {
                    delay(2000)
                    active = next as Boolean
                    loading = false
                }
            }
        )
    }
""".trimIndent()

private fun eventSwitchCode(): String = """
    var active by remember { mutableStateOf(false) }

    NativeSwitch(
        value = active,
        onUpdateValue = { next ->
            active = next as Boolean
            message.info("Update value: ${'$'}next")
        }
    )
""".trimIndent()

private fun customValueSwitchCode(): String = """
    NativeSwitch(
        checkedValue = "周末加班",
        uncheckedValue = "周末支持一下",
        onUpdateValue = { value ->
            message.info(value.toString())
        }
    )
""".trimIndent()

private fun shapeSwitchCode(): String = """
    DocDemoRow {
        NativeSwitch(round = false)
        NativeSwitch()
    }
""".trimIndent()

private fun colorSwitchCode(): String = """
    fun railStyle(info: NativeSwitchRailInfo): NativeSwitchRailStyle {
        return if (info.checked) {
            NativeSwitchRailStyle(
                background = Color(0xFFD03050),
                focusRing = Color(0x40D03050)
            )
        } else {
            NativeSwitchRailStyle(
                background = Color(0xFF2080F0),
                focusRing = Color(0x402080F0)
            )
        }
    }

    NativeSwitch(
        railStyle = ::railStyle,
        checkedContent = { Text("傍晚六点下班") },
        uncheckedContent = { Text("午夜零点下班") }
    )
""".trimIndent()

private fun iconSwitchCode(): String = """
    var active by remember { mutableStateOf(false) }

    DocDemoRow {
        NativeSwitch(
            value = active,
            size = NativeSwitchSize.Medium,
            icon = { Text("🤔") },
            onUpdateValue = { active = it as Boolean }
        )
        NativeSwitch(
            value = active,
            size = NativeSwitchSize.Large,
            checkedIcon = { ArrowForwardIcon() },
            uncheckedIcon = { ArrowBackIcon() },
            onUpdateValue = { active = it as Boolean }
        )
    }
""".trimIndent()
