package xyz.labmem.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeSwitchRailInfo
import xyz.labmem.nativeui.components.NativeSwitchRailStyle
import xyz.labmem.nativeui.components.NativeSwitchSize
import xyz.labmem.nativeui.components.NativeSwitchSpinProps
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativeui.core.NativeSize

@Composable
fun SwitchPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val scope = rememberCoroutineScope()

    var basicValue by remember { mutableStateOf(false) }
    var contentValue by remember { mutableStateOf(false) }
    var loadingValue by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var eventValue by remember { mutableStateOf("false") }
    var uncontrolledValueText by remember { mutableStateOf("true") }
    var customValue by remember { mutableStateOf<Any>("周末支持一下") }
    var shapeRound by remember { mutableStateOf(false) }
    var railColorValue by remember { mutableStateOf(false) }
    var iconValue by remember { mutableStateOf(false) }
    var iconTypeValue by remember { mutableStateOf(false) }
    var spinValue by remember { mutableStateOf(false) }

    DocPageHeader(
        title = "开关 Switch",
        subtitle = "我有一个 Switch，不过没时间玩。每每这个时候，我都会回忆起童年玩 NDS 的快乐时光。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "受控开关 + 禁用态。",
                    code = { """
                        var basicValue by remember { mutableStateOf(false) }

                        NativeSwitch(
                            value = basicValue,
                            onValueChange = { basicValue = it as Boolean }
                        )
                        NativeSwitch(
                            value = basicValue,
                            disabled = true
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = basicValue,
                            onValueChange = { basicValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = basicValue,
                            disabled = true,
                        )
                    }
                    Text(
                        demoText("当前值：{value}", mapOf("value" to basicValue)),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "支持 small / medium / large。",
                    code = { """
                        NativeSwitch(size = NativeSwitchSize.Small)
                        NativeSwitch(size = NativeSwitchSize.Medium)
                        NativeSwitch(size = NativeSwitchSize.Large)
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(size = NativeSwitchSize.Small)
                        NativeSwitch(size = NativeSwitchSize.Medium)
                        NativeSwitch(size = NativeSwitchSize.Large)
                    }
                },
                DocDemoCardSpec(
                    title = "内容",
                    description = "开关内可显示选中/未选中内容。",
                    code = { """
                        var contentValue by remember { mutableStateOf(false) }

                        NativeSwitch(
                            value = contentValue,
                            onValueChange = { contentValue = it as Boolean },
                            checkedContent = { Text("自然赠予你，树冠 微风 肩头的暴雨") },
                            uncheckedContent = { Text("片刻后生成，平衡 忠诚 不息的身体") }
                        )
                    """.trimIndent() },
                ) {
                    NativeSwitch(
                        value = contentValue,
                        onValueChange = { contentValue = it as Boolean },
                        checkedContent = { Text(demoText("自然赠予你，树冠 微风 肩头的暴雨"), fontWeight = FontWeight.Medium) },
                        uncheckedContent = { Text(demoText("片刻后生成，平衡 忠诚 不息的身体"), fontWeight = FontWeight.Medium) },
                    )
                },
                DocDemoCardSpec(
                    title = "加载中",
                    description = "静态 loading + 回调控制的异步 loading。",
                    code = { """
                        var loadingValue by remember { mutableStateOf(false) }
                        var loading by remember { mutableStateOf(false) }

                        NativeSwitch(loading = true, rubberBand = false)
                        NativeSwitch(
                            value = loadingValue,
                            loading = loading,
                            rubberBand = false,
                            onValueChange = { next ->
                                if (loading) return@NativeSwitch
                                loading = true
                                scope.launch {
                                    delay(2000)
                                    loadingValue = next as Boolean
                                    loading = false
                                }
                            }
                        )
                    """.trimIndent() },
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
                            onValueChange = { next ->
                                if (loading) return@NativeSwitch
                                loading = true
                                scope.launch {
                                    delay(2000)
                                    loadingValue = next as Boolean
                                    loading = false
                                }
                            },
                        )
                    }
                    Text(
                text = if (loading) {
                    demoText("异步更新中，请稍候")
                } else {
                    demoText("当前值：{value}", mapOf("value" to loadingValue))
                },
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "onValueChange 与 onUpdateValue 同时回调。",
                    code = { """
                        var basicValue by remember { mutableStateOf(false) }
                        var eventValue by remember { mutableStateOf("false") }

                        NativeSwitch(
                            value = basicValue,
                            onValueChange = { next ->
                                basicValue = next as Boolean
                            },
                            onUpdateValue = { next ->
                                eventValue = next.toString()
                            }
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = basicValue,
                            onValueChange = { next ->
                                basicValue = next as Boolean
                            },
                            onUpdateValue = { next ->
                                eventValue = next.toString()
                            },
                        )
                        NativeButton(
                            text = demoText("重置"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                basicValue = false
                                eventValue = "false"
                            },
                        )
                    }
                    Text(
                        demoText("最近一次回调值：{value}", mapOf("value" to eventValue)),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "非受控模式",
                    description = "不传 value，使用 defaultValue 初始化，并通过回调监听。",
                    code = { """
                        var uncontrolledValueText by remember { mutableStateOf("true") }

                        NativeSwitch(
                            defaultValue = true,
                            onUpdateValue = { next ->
                                uncontrolledValueText = next.toString()
                            }
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            defaultValue = true,
                            onUpdateValue = { next ->
                                uncontrolledValueText = next.toString()
                            },
                        )
                        Text(
                            demoText("当前内部值：{value}", mapOf("value" to uncontrolledValueText)),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "自定义选中值",
                    description = "用 checkedValue / uncheckedValue 指定业务值。",
                    code = { """
                        var customValue by remember { mutableStateOf<Any>("周末支持一下") }

                        NativeSwitch(
                            value = customValue,
                            checkedValue = "周末加班",
                            uncheckedValue = "周末支持一下",
                            onValueChange = { customValue = it },
                        )
                    """.trimIndent() },
                ) {
                    NativeSwitch(
                        value = customValue,
                        checkedValue = "周末加班",
                        uncheckedValue = "周末支持一下",
                        onValueChange = { customValue = it },
                    )
                    Text(
                        demoText("当前值：{value}", mapOf("value" to customValue)),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "形状与橡皮筋",
                    description = "支持 round 形状切换和 rubberBand 按压形变。",
                    code = { """
                        NativeSwitch(
                            value = shapeRound,
                            round = false,
                            onValueChange = { shapeRound = it as Boolean }
                        )
                        NativeSwitch(
                            value = shapeRound,
                            rubberBand = false,
                            onValueChange = { shapeRound = it as Boolean }
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = shapeRound,
                            round = false,
                            onValueChange = { shapeRound = it as Boolean },
                        )
                        NativeSwitch(
                            value = shapeRound,
                            rubberBand = false,
                            onValueChange = { shapeRound = it as Boolean },
                        )
                    }
                    Text(demoText("左侧为方形，右侧关闭橡皮筋。"), color = palette.textMuted, fontSize = 12.sp)
                },
                DocDemoCardSpec(
                    title = "自定义轨道颜色",
                    description = "通过 railStyle 根据 focused/checked 定制轨道。",
                    code = { """
                        val railStyle: (NativeSwitchRailInfo) -> NativeSwitchRailStyle = { info ->
                            if (info.checked) {
                                NativeSwitchRailStyle(
                                    background = Color(0xFFD03050),
                                    border = Color(0xFFB62B48),
                                    focusRing = Color(0x66D03050)
                                )
                            } else {
                                NativeSwitchRailStyle(
                                    background = Color(0xFF2080F0),
                                    border = Color(0xFF1C72D8),
                                    focusRing = Color(0x662080F0)
                                )
                            }
                        }

                        NativeSwitch(
                            value = railColorValue,
                            onValueChange = { railColorValue = it as Boolean },
                            railStyle = railStyle,
                            checkedContent = { Text("傍晚六点下班") },
                            uncheckedContent = { Text("午夜零点下班") },
                        )
                    """.trimIndent() },
                ) {
                    NativeSwitch(
                        value = railColorValue,
                        onValueChange = { railColorValue = it as Boolean },
                        railStyle = { info: NativeSwitchRailInfo ->
                            if (info.checked) {
                                NativeSwitchRailStyle(
                                    background = palette.error,
                                    border = palette.error.copy(alpha = 0.82f),
                                    focusRing = palette.error.copy(alpha = 0.40f),
                                )
                            } else {
                                NativeSwitchRailStyle(
                                    background = palette.info,
                                    border = palette.info.copy(alpha = 0.82f),
                                    focusRing = palette.info.copy(alpha = 0.40f),
                                )
                            }
                        },
                        checkedContent = { Text(demoText("傍晚六点下班"), fontWeight = FontWeight.Medium) },
                        uncheckedContent = { Text(demoText("午夜零点下班"), fontWeight = FontWeight.Medium) },
                    )
                },
                DocDemoCardSpec(
                    title = "自定义图标",
                    description = "支持 icon / checkedIcon / uncheckedIcon（示例改为 emoji）。",
                    code = { """
                        var iconValue by remember { mutableStateOf(false) }

                        NativeSwitch(
                            value = iconValue,
                            size = NativeSwitchSize.Medium,
                            icon = { Text("🤔") },
                            onValueChange = { iconValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = iconValue,
                            size = NativeSwitchSize.Large,
                            checkedIcon = { Text("👉") },
                            uncheckedIcon = { Text("👈") },
                            onValueChange = { iconValue = it as Boolean },
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = iconValue,
                            size = NativeSwitchSize.Medium,
                            icon = { Text("🤔") },
                            onValueChange = { iconValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = iconValue,
                            size = NativeSwitchSize.Large,
                            checkedIcon = { Text("👉") },
                            uncheckedIcon = { Text("👈") },
                            onValueChange = { iconValue = it as Boolean },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "图标类型扩展",
                    description = "除了 emoji，也可使用文字、线性绘制图标与彩色图标。",
                    code = { """
                        var iconTypeValue by remember { mutableStateOf(false) }

                        NativeSwitch(
                            value = iconTypeValue,
                            checkedIcon = { Text("ON", fontWeight = FontWeight.Bold) },
                            uncheckedIcon = { Text("OFF", fontSize = 9.sp) },
                            onValueChange = { iconTypeValue = it as Boolean }
                        )
                        NativeSwitch(
                            value = iconTypeValue,
                            checkedIcon = { MiniPlusGlyph(Color(0xFF18A058)) },
                            uncheckedIcon = { SparkGlyph(Color(0xFF767C82)) },
                            onValueChange = { iconTypeValue = it as Boolean }
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = iconTypeValue,
                            checkedIcon = { Text("ON", fontWeight = FontWeight.Bold) },
                            uncheckedIcon = { Text("OFF", fontSize = 9.sp) },
                            onValueChange = { iconTypeValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = iconTypeValue,
                            checkedIcon = { MiniPlusGlyph(palette.success) },
                            uncheckedIcon = { SparkGlyph(palette.textMuted) },
                            onValueChange = { iconTypeValue = it as Boolean },
                        )
                        NativeSwitch(
                            value = iconTypeValue,
                            checkedIcon = { Text("🔆") },
                            uncheckedIcon = { Text("🌙") },
                            onValueChange = { iconTypeValue = it as Boolean },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "spinProps",
                    description = "可自定义加载图标的粗细、缩放与颜色。",
                    code = { """
                        NativeSwitch(
                            value = spinValue,
                            loading = true,
                            spinProps = NativeSwitchSpinProps(
                                strokeWidth = 2.4f,
                                color = Color(0xFF18A058),
                                scale = 1.15f,
                                radius = 6.2.dp
                            )
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSwitch(
                            value = spinValue,
                            loading = true,
                        )
                        NativeSwitch(
                            value = spinValue,
                            loading = true,
                            spinProps = NativeSwitchSpinProps(
                                strokeWidth = 2.4f,
                                color = palette.success,
                                scale = 1.15f,
                                radius = 6.2.dp,
                            ),
                        )
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeSwitch API",
        rows = listOf(
            DocApiRow("value", "Any?", "null", "受控值；null 时使用内部状态（defaultValue）"),
            DocApiRow("defaultValue", "Any", "false", "非受控模式默认值"),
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
        ),
    )

}
