package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCheckbox
import xyz.labmem.nativeui.components.NativeRadio
import xyz.labmem.nativeui.components.NativeRadioButton
import xyz.labmem.nativeui.components.NativeRadioGroup
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.rememberNativeRadioController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private data class RadioSong(
    val value: String,
    val label: String,
)

@Composable
fun RadioPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val songs = remember {
        listOf(
            RadioSong("rock'n'roll star", "Rock'n'Roll Star"),
            RadioSong("shakermaker", "Shakermaker"),
            RadioSong("live forever", "Live Forever"),
            RadioSong("up in the sky", "Up in the Sky"),
            RadioSong("married with children", "Married With Children"),
        )
    }

    var basicValue by remember { mutableStateOf<String?>(null) }
    var basicDisabled by remember { mutableStateOf(true) }
    var groupValue by remember { mutableStateOf<Any?>("shakermaker") }
    var buttonValue by remember { mutableStateOf<Any?>("rock'n'roll star") }
    var sizeValue by remember { mutableStateOf<Any?>("rock'n'roll star") }
    var disableShakermaker by remember { mutableStateOf(false) }
    var disableLiveForever by remember { mutableStateOf(false) }
    var tinyValue by remember { mutableStateOf<Any?>("a") }
    val radioController = rememberNativeRadioController()
    var controlledValue by remember { mutableStateOf<Any?>("one") }

    DocPageHeader(
        title = "单选 Radio",
        subtitle = "用于在多个备选项中选择一个结果，支持基础单选、选项组、按钮组和尺寸。",
    )

    DocIntroSection(
        summary = "本页先完整对齐 Naive UI Radio 官方示例（basic / group / button-group / size），再补充 Compose 扩展能力。",
        notes = listOf(
            "官方语义对齐：Radio、RadioButton、RadioGroup 的受控/非受控参数保持一致。",
            "按钮组支持组内边框联动，首项和末项自动处理圆角。",
            "禁用态统一使用禁止鼠标样式，保持全项目一致交互语言。",
        ),
    )

    NativeSection(title = "组件示例（官方对齐）", subtitle = "示例顺序与 Naive UI Radio 文档一致") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "独立单选 + 禁用状态切换。",
                    code = { """
                        var basicValue by remember { mutableStateOf<String?>(null) }
                        var disabled by remember { mutableStateOf(true) }

                        NativeRadio(
                            checked = basicValue == "Definitely Maybe",
                            value = "Definitely Maybe",
                            name = "basic-demo",
                            onCheckedChange = { if (it) basicValue = "Definitely Maybe" }
                        ) { Text("Definitely Maybe") }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeRadio(
                                checked = basicValue == "Definitely Maybe",
                                value = "Definitely Maybe",
                                name = "basic-demo",
                                onCheckedChange = { if (it) basicValue = "Definitely Maybe" },
                            ) {
                                Text("Definitely Maybe", color = palette.text)
                            }
                            NativeRadio(
                                checked = basicValue == "Be Here Now",
                                value = "Be Here Now",
                                name = "basic-demo",
                                onCheckedChange = { if (it) basicValue = "Be Here Now" },
                            ) {
                                Text("Be Here Now", color = palette.text)
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeRadio(
                                checked = basicValue == "Be Here Now",
                                value = "Be Here Now",
                                disabled = basicDisabled,
                                name = "basic-demo",
                                label = "Be Here Now",
                                onCheckedChange = { if (it) basicValue = "Be Here Now" },
                            )
                            NativeSwitch(
                                value = basicDisabled,
                                onUpdateValue = { basicDisabled = it == true },
                                checkedContent = { Text("禁用", fontSize = 10.sp, color = palette.text) },
                                uncheckedContent = { Text("启用", fontSize = 10.sp, color = palette.text) },
                            )
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "选项组",
                    description = "RadioGroup 管理同组单选值。",
                    code = { """
                        var value by remember { mutableStateOf<Any?>("shakermaker") }
                        NativeRadioGroup(value = value, name = "radiogroup", onUpdateValue = { value = it }) {
                            NativeRadio(value = "rock'n'roll star", label = "Rock'n'Roll Star")
                            NativeRadio(value = "shakermaker", label = "Shakermaker")
                        }
                    """.trimIndent() },
                ) {
                    NativeRadioGroup(
                        value = groupValue,
                        name = "radiogroup",
                        onUpdateValue = { groupValue = it },
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                songs.take(3).forEach { song ->
                                    NativeRadio(value = song.value, label = song.label)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                songs.drop(3).forEach { song ->
                                    NativeRadio(value = song.value, label = song.label)
                                }
                            }
                        }
                    }
                    Text(
                        text = "当前值：${groupValue ?: "null"}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "按钮组",
                    description = "RadioButton 组合成分段按钮组，可独立禁用某项。",
                    code = { """
                        NativeRadioGroup(value = buttonValue, name = "radiobuttongroup1", onUpdateValue = { buttonValue = it }) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    NativeRadioButton(value = song.value, disabled = song.label == "Shakermaker" && disableShakermaker) {
                                        Text(song.label)
                                    }
                                }
                            }
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = buttonValue,
                            name = "radiobuttongroup1",
                            onUpdateValue = { buttonValue = it },
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    val disabled = (song.label == "Live Forever" && disableLiveForever) ||
                                        (song.label == "Shakermaker" && disableShakermaker)
                                    NativeRadioButton(
                                        value = song.value,
                                        disabled = disabled,
                                    ) {
                                        Text(song.label)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NativeCheckbox(
                                checked = disableShakermaker,
                                onCheckedChange = { disableShakermaker = it },
                                label = "禁用 Shakermaker",
                            )
                            NativeCheckbox(
                                checked = disableLiveForever,
                                onCheckedChange = { disableLiveForever = it },
                                label = "禁用 Live Forever",
                            )
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "按钮组支持 Small / Medium / Large（官方使用 medium 与 large）。",
                    code = { """
                        NativeRadioGroup(value = sizeValue, size = NativeSize.Medium, onUpdateValue = { sizeValue = it }) {
                            songs.forEach { song -> NativeRadioButton(value = song.value) { Text(song.label) } }
                        }
                        NativeRadioGroup(value = sizeValue, size = NativeSize.Large, onUpdateValue = { sizeValue = it }) {
                            songs.forEach { song -> NativeRadioButton(value = song.value) { Text(song.label) } }
                        }
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = sizeValue,
                            name = "radiobuttongroup-medium",
                            size = NativeSize.Medium,
                            onUpdateValue = { sizeValue = it },
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    val disabled = (song.label == "Live Forever" && disableLiveForever) ||
                                        (song.label == "Shakermaker" && disableShakermaker)
                                    NativeRadioButton(value = song.value, disabled = disabled) { Text(song.label) }
                                }
                            }
                        }
                        NativeRadioGroup(
                            value = sizeValue,
                            name = "radiobuttongroup-large",
                            size = NativeSize.Large,
                            onUpdateValue = { sizeValue = it },
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    val disabled = (song.label == "Live Forever" && disableLiveForever) ||
                                        (song.label == "Shakermaker" && disableShakermaker)
                                    NativeRadioButton(value = song.value, disabled = disabled) { Text(song.label) }
                                }
                            }
                        }
                    }
                },
            ) },
        )
    }

    NativeSection(title = "Compose 拓展", subtitle = "在官方能力之上补充桌面端增强能力") {
        DocCardColumn(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "Tiny 尺寸",
                    description = "额外提供 Tiny，用于工具栏或高密度面板。",
                    code = { """
                        NativeRadioGroup(value = tinyValue, size = NativeSize.Tiny, onUpdateValue = { tinyValue = it }) {
                            NativeRadio(value = "a", label = "A")
                            NativeRadio(value = "b", label = "B")
                        }
                    """.trimIndent() },
                ) {
                    NativeRadioGroup(
                        value = tinyValue,
                        size = NativeSize.Tiny,
                        onUpdateValue = { tinyValue = it },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NativeRadio(value = "a", label = "选项 A")
                            NativeRadio(value = "b", label = "选项 B")
                            NativeRadio(value = "c", label = "选项 C")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "焦点控制器",
                    description = "通过 controller 手动 focus/blur，便于表单引导。",
                    code = { """
                        val controller = rememberNativeRadioController()
                        NativeRadio(controller = controller, label = "受控焦点项")
                        controller.focus()
                        controller.blur()
                    """.trimIndent() },
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeRadio(
                            checked = controlledValue == "one",
                            value = "one",
                            controller = radioController,
                            onCheckedChange = { if (it) controlledValue = "one" },
                        ) {
                            Text("受控焦点项", color = palette.text)
                        }
                        NativeButton(
                            text = "聚焦",
                            level = NativeButtonLevel.Secondary,
                            size = NativeSize.Small,
                            onClick = { radioController.focus() },
                        )
                        NativeButton(
                            text = "失焦",
                            level = NativeButtonLevel.Secondary,
                            size = NativeSize.Small,
                            onClick = { radioController.blur() },
                        )
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeRadio / NativeRadioButton API（官方对齐）",
        rows = listOf(
            DocApiRow("checked", "Boolean?", "null", "受控选中状态"),
            DocApiRow("defaultChecked", "Boolean", "false", "非受控默认选中状态"),
            DocApiRow("disabled", "Boolean", "false", "禁用状态"),
            DocApiRow("label", "String?", "null", "标签文本"),
            DocApiRow("name", "String?", "null", "同组 name（未设置时可继承 RadioGroup 的 name）"),
            DocApiRow("size", "NativeSize", "Medium", "大小（官方 small/medium/large；额外支持 tiny）"),
            DocApiRow("value", "Any", "\"on\"", "选中值（支持 string/number/boolean 等）"),
            DocApiRow("focusable", "Boolean", "true", "是否允许键盘聚焦"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
            DocApiRow("content", "@Composable (() -> Unit)?", "null", "自定义标签内容（优先于 label）"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateChecked", "((Boolean) -> Unit)?", "null", "选中变化回调（对齐 Naive 命名）"),
            DocApiRow("onCheckedChange", "((Boolean) -> Unit)?", "null", "布尔选中变化回调"),
        ),
    )

    DocApiSection(
        title = "NativeRadioGroup API（官方对齐）",
        rows = listOf(
            DocApiRow("disabled", "Boolean", "false", "整组禁用"),
            DocApiRow("name", "String?", "null", "组内 Radio 的 name"),
            DocApiRow("size", "NativeSize", "Medium", "组内统一尺寸"),
            DocApiRow("value", "Any?", "null", "受控选中值"),
            DocApiRow("defaultValue", "Any?", "null", "非受控默认选中值"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
            DocApiRow("content", "@Composable () -> Unit", "-", "组内容器"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((Any) -> Unit)?", "null", "选中值变化回调"),
        ),
    )

    DocApiSection(
        title = "Compose 拓展 API",
        rows = listOf(
            DocApiRow("rememberNativeRadioController()", "NativeRadioController", "-", "创建控制器，支持 focus/blur"),
            DocApiRow("NativeRadioController.focus()", "() -> Unit", "-", "手动聚焦"),
            DocApiRow("NativeRadioController.blur()", "() -> Unit", "-", "手动失焦"),
            DocApiRow("NativeSize.Tiny", "size 枚举项", "-", "高密度场景扩展尺寸"),
        ),
    )

    DocSummarySection(
        summary = "Radio 已先按 Naive UI 官方文档能力完成基础对齐，再补充 Compose 桌面增强能力。",
        highlights = listOf(
            "官方对齐：基础用法、选项组、按钮组、尺寸四类示例全覆盖。",
            "语义一致：Radio / RadioButton / RadioGroup 的受控与事件命名保持一致。",
            "拓展能力：新增 Tiny 尺寸与焦点控制器，便于桌面端表单交互编排。",
        ),
    )
}
