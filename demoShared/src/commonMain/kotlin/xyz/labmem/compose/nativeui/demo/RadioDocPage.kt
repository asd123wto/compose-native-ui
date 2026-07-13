@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeButtonLevel
import xyz.labmem.compose.nativeui.components.NativeCheckbox
import xyz.labmem.compose.nativeui.components.NativeDialog
import xyz.labmem.compose.nativeui.components.NativeRadio
import xyz.labmem.compose.nativeui.components.NativeRadioButton
import xyz.labmem.compose.nativeui.components.NativeRadioGroup
import xyz.labmem.compose.nativeui.components.NativeSection
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.components.NativeTextField
import xyz.labmem.compose.nativeui.components.NativeTooltip
import xyz.labmem.compose.nativeui.components.rememberNativeRadioController
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private data class RadioSong(
    val value: String,
    val label: String,
)

private val radioSongs = listOf(
    RadioSong("rock'n'roll star", "Rock'n'Roll Star"),
    RadioSong("shakermaker", "Shakermaker"),
    RadioSong("live forever", "Live Forever"),
    RadioSong("up in the sky", "Up in the Sky"),
    RadioSong("...", "..."),
)

@Composable
fun RadioPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val songs = remember { radioSongs }
    var basicValue by remember { mutableStateOf<String?>(null) }
    var disabled by remember { mutableStateOf(true) }
    var groupValue by remember { mutableStateOf<Any?>(null) }
    var buttonValue by remember { mutableStateOf<Any?>(null) }
    var sizeValue by remember { mutableStateOf<Any?>(null) }
    var buttonDisabledShakermaker by remember { mutableStateOf(false) }
    var buttonDisabledLiveForever by remember { mutableStateOf(false) }
    var sizeDisabledShakermaker by remember { mutableStateOf(false) }
    var sizeDisabledLiveForever by remember { mutableStateOf(false) }
    var focusValue by remember { mutableStateOf<Any?>(null) }
    var focusInput by remember { mutableStateOf("") }
    var rtlEnabled by remember { mutableStateOf(false) }
    var rtlRadioValue by remember { mutableStateOf<String?>(null) }
    var rtlButtonValue by remember { mutableStateOf<Any?>(null) }
    var controlledRadioValue by remember { mutableStateOf<Any?>(1) }
    var pendingRadioValue by remember { mutableStateOf<Any?>(null) }
    var showConfirm by remember { mutableStateOf(false) }
    var tooltipMode by remember { mutableStateOf<Any?>("direct") }
    val radioController = rememberNativeRadioController()

    DocPageHeader(
        title = "单选 Radio",
        subtitle = "我还小的时候，很喜欢听收音机，比如 FM 106.8 或者 FM 92.1。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                radioDemoCard(
                    id = "basic",
                    title = "基础用法",
                    description = "",
                    code = basicRadioCode(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeRadio(
                            checked = basicValue == "Definitely Maybe",
                            value = "Definitely Maybe",
                            name = "basic-demo",
                            onUpdateChecked = { if (it) basicValue = "Definitely Maybe" },
                        ) {
                            Text("Definitely Maybe", color = palette.text)
                        }
                        NativeRadio(
                            checked = basicValue == "Be Here Now",
                            value = "Be Here Now",
                            name = "basic-demo",
                            onUpdateChecked = { if (it) basicValue = "Be Here Now" },
                        ) {
                            Text("Be Here Now", color = palette.text)
                        }
                        NativeRadio(
                            checked = basicValue == "Be Here Now",
                            value = "Be Here Now",
                            disabled = disabled,
                            name = "basic-demo",
                            label = demoStaticText(" Be Here Now"),
                            onUpdateChecked = { if (it) basicValue = "Be Here Now" },
                        )
                        NativeSwitch(
                            value = disabled,
                            onUpdateValue = { disabled = it == true },
                        )
                    }
                },
                radioDemoCard(
                    id = "group",
                    title = "选项组",
                    description = "一个选项组看起来就挺舒服。",
                    code = groupRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = groupValue,
                        controlled = true,
                        name = "radiogroup",
                        onUpdateValue = { groupValue = it },
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            songs.forEach { song ->
                                NativeRadio(value = song.value) {
                                    Text(song.label, color = palette.text)
                                }
                            }
                        }
                    }
                },
                radioDemoCard(
                    id = "buttonGroup",
                    title = "按钮组",
                    description = "有的时候用按钮显得更优雅一点。",
                    code = buttonGroupRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = buttonValue,
                            controlled = true,
                            name = "radiobuttongroup1",
                            onUpdateValue = { buttonValue = it },
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    NativeRadioButton(
                                        value = song.value,
                                        disabled = (song.label == "Live Forever" && buttonDisabledLiveForever) ||
                                            (song.label == "Shakermaker" && buttonDisabledShakermaker),
                                        label = song.label,
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeCheckbox(
                                checked = buttonDisabledShakermaker,
                                label = demoStaticText("禁用 Shakemaker"),
                                onCheckedChange = { buttonDisabledShakermaker = it },
                            )
                            NativeCheckbox(
                                checked = buttonDisabledLiveForever,
                                label = demoStaticText("禁用 Live Forever"),
                                onCheckedChange = { buttonDisabledLiveForever = it },
                            )
                        }
                    }
                },
                radioDemoCard(
                    id = "size",
                    title = "尺寸",
                    description = "任君挑选。",
                    code = sizeRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = sizeValue,
                            controlled = true,
                            name = "radiobuttongroup2",
                            size = NativeSize.Medium,
                            onUpdateValue = { sizeValue = it },
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    NativeRadioButton(
                                        value = song.value,
                                        disabled = (song.label == "Live Forever" && sizeDisabledLiveForever) ||
                                            (song.label == "Shakermaker" && sizeDisabledShakermaker),
                                    ) {
                                        Text(song.label)
                                    }
                                }
                            }
                        }
                        NativeRadioGroup(
                            value = sizeValue,
                            controlled = true,
                            name = "radiobuttongroup3",
                            size = NativeSize.Large,
                            onUpdateValue = { sizeValue = it },
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                songs.forEach { song ->
                                    NativeRadioButton(
                                        value = song.value,
                                        disabled = (song.label == "Live Forever" && sizeDisabledLiveForever) ||
                                            (song.label == "Shakermaker" && sizeDisabledShakermaker),
                                    ) {
                                        Text(song.label)
                                    }
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeCheckbox(
                                checked = sizeDisabledShakermaker,
                                label = demoStaticText("禁用 Shakemaker"),
                                onCheckedChange = { sizeDisabledShakermaker = it },
                            )
                            NativeCheckbox(
                                checked = sizeDisabledLiveForever,
                                label = demoStaticText("禁用 Live Forever"),
                                onCheckedChange = { sizeDisabledLiveForever = it },
                            )
                        }
                    }
                },
                radioDemoCard(
                    id = "focusController",
                    title = "焦点与控制器",
                    description = "controller 可以控制实际 Radio 的焦点，组内焦点移动不会重复触发表单 blur/focus。",
                    code = focusDebugRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = focusValue,
                            controlled = true,
                            onUpdateValue = { focusValue = it },
                        ) {
                            NativeRadio(
                                value = "Definitely Maybe",
                                controller = radioController,
                            ) {
                                NativeTextField(
                                    value = focusInput,
                                    onValueChange = { focusInput = it },
                                    modifier = Modifier.width(180.dp),
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NativeButton(
                                text = NativeThemeDefaults.locale.demoMessage(
                                    "demo.radio.samples.focus",
                                    fallback = "Focus",
                                ),
                                onClick = radioController::focus,
                            )
                            NativeButton(
                                text = NativeThemeDefaults.locale.demoMessage(
                                    "demo.radio.samples.blur",
                                    fallback = "Blur",
                                ),
                                onClick = radioController::blur,
                            )
                        }
                    }
                },
                radioDemoCard(
                    id = "rtl",
                    title = "RTL",
                    description = "Radio 与连续 RadioButton 的圆角、分隔线和内容顺序跟随 LayoutDirection。",
                    code = rtlDebugRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeSwitch(value = rtlEnabled, onUpdateValue = { rtlEnabled = it == true })
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                NativeRadio(
                                    checked = rtlRadioValue == "Definitely Maybe",
                                    value = "Definitely Maybe",
                                    onUpdateChecked = { if (it) rtlRadioValue = "Definitely Maybe" },
                                ) {
                                    Text("Definitely Maybe")
                                }
                                NativeRadioGroup(
                                    value = rtlButtonValue,
                                    controlled = true,
                                    onUpdateValue = { rtlButtonValue = it },
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                        songs.forEach { song ->
                                            NativeRadioButton(value = song.value, label = song.label)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                radioDemoCard(
                    id = "controlled",
                    title = "受控空值与确认",
                    description = "controlled=true 让 value=null 保持受控空值，外部可以拒绝或延迟本次选择。",
                    code = controlledRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = controlledRadioValue,
                        controlled = true,
                        onUpdateValue = {
                            pendingRadioValue = it
                            showConfirm = true
                        },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NativeRadio(value = 1, label = "change 1")
                            NativeRadio(value = 2, label = "change 2")
                        }
                    }
                    NativeDialog(
                        show = showConfirm,
                        title = NativeThemeDefaults.locale.demoMessage(
                            "demo.radio.samples.confirmTitle",
                            fallback = "提示",
                        ),
                        content = NativeThemeDefaults.locale.demoMessage(
                            "demo.radio.samples.confirmContent",
                            fallback = "是否改变",
                        ),
                        onConfirm = {
                            controlledRadioValue = pendingRadioValue
                            showConfirm = false
                        },
                        onCancel = { showConfirm = false },
                    )
                },
                radioDemoCard(
                    id = "customContent",
                    title = "自定义内容",
                    description = "content 优先于 label，可以组合文本、图标、Tooltip 或其他轻量内容。",
                    code = tooltipDebugRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = tooltipMode,
                        onUpdateValue = { tooltipMode = it },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NativeRadio(value = "direct") {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        NativeThemeDefaults.locale.demoMessage(
                                            "demo.radio.samples.direct",
                                            fallback = "直接",
                                        ),
                                    )
                                    RadioPreviewTooltip(
                                        NativeThemeDefaults.locale.demoMessage(
                                            "demo.radio.samples.tooltip",
                                            fallback = "tooltip content",
                                        ),
                                    ) {
                                        RadioTooltipQuestionIcon()
                                    }
                                }
                            }
                            NativeRadio(value = "paragraph") {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        NativeThemeDefaults.locale.demoMessage(
                                            "demo.radio.samples.split",
                                            fallback = "拆分",
                                        ),
                                    )
                                    RadioPreviewTooltip(
                                        NativeThemeDefaults.locale.demoMessage(
                                            "demo.radio.samples.tooltip",
                                            fallback = "tooltip content",
                                        ),
                                    ) {
                                        RadioTooltipQuestionIcon()
                                    }
                                }
                            }
                        }
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeRadio Props",
        titleKey = "demo.radio.api.radio.title",
        rows = listOf(
            radioApiRow("radio", "checked", "checked", "Boolean?", "null", "非 null 时受控；false 也是受控值。"),
            radioApiRow("radio", "defaultChecked", "defaultChecked", "Boolean", "false", "仅初始化非受控状态，后续参数变化不会重置用户选择。"),
            radioApiRow("radio", "disabled", "disabled", "Boolean?", "null", "与 RadioGroup、FormItem disabled 按 OR 合并，子项 false 不能解除外层禁用。"),
            radioApiRow("radio", "focusable", "focusable", "Boolean", "true", "是否参与三端硬件键盘焦点和组内方向键导航。"),
            radioApiRow("radio", "label", "label", "String?", "null", "标签文本；content 非空时优先渲染 content。"),
            radioApiRow("radio", "name", "name", "String?", "null", "Naive name 兼容元数据；Canvas 平台不会创建原生 input，实际互斥必须使用 NativeRadioGroup。"),
            radioApiRow("radio", "size", "size", "NativeSize?", "null", "依次继承 RadioGroup、FormItem、Radio 全局默认，最终为 Medium。"),
            radioApiRow("radio", "value", "value", "Any", "\"on\"", "选中值；推荐使用稳定的 String、Number 或 Boolean。"),
            radioApiRow("radio", "controller", "controller", "NativeRadioController?", "null", "控制当前 Radio 的 focus/blur；一个 controller 只绑定一个活动 owner。"),
            radioApiRow("radio", "modifier", "modifier", "Modifier", "Modifier", "应用到完整可点击行的 Compose modifier。"),
            radioApiRow("radio", "content", "content", "@Composable (() -> Unit)?", "null", "自定义标签内容，优先级高于 label。"),
        ),
        eventRows = listOf(
            radioApiRow("radio", "onUpdateChecked", "onUpdateChecked", "((Boolean) -> Unit)?", "null", "从未选中变为选中时回调 true；再次选择当前项不回调。"),
            radioApiRow("radio", "onCheckedChange", "onCheckedChange", "((Boolean) -> Unit)?", "null", "与 onUpdateChecked 同步派发的 Compose 兼容回调。"),
        ),
    )

    DocApiSection(
        title = "NativeRadioButton Props",
        titleKey = "demo.radio.api.button.title",
        rows = listOf(
            radioApiRow("button", "checked", "checked", "Boolean?", "null", "独立使用时的受控状态；组内优先由 group.value == value 决定。"),
            radioApiRow("button", "defaultChecked", "defaultChecked", "Boolean", "false", "独立非受控按钮的初始状态。"),
            radioApiRow("button", "disabled", "disabled", "Boolean?", "null", "与 RadioGroup、FormItem disabled 按 OR 合并。"),
            radioApiRow("button", "focusable", "focusable", "Boolean", "true", "是否参与焦点和方向键目标集合。"),
            radioApiRow("button", "label", "label", "String?", "null", "按钮文本；content 非空时优先。"),
            radioApiRow("button", "name", "name", "String?", "null", "兼容 Naive API；Compose Canvas 不创建原生 radio input。"),
            radioApiRow("button", "size", "size", "NativeSize?", "null", "依次继承 RadioGroup、FormItem、Radio 全局默认。"),
            radioApiRow("button", "value", "value", "Any", "\"on\"", "与 group.value 比较的稳定选项值。"),
            radioApiRow("button", "controller", "controller", "NativeRadioController?", "null", "控制当前按钮焦点，owner 规则与 NativeRadio 相同。"),
            radioApiRow("button", "modifier", "modifier", "Modifier", "Modifier", "应用到完整分段按钮。"),
            radioApiRow("button", "content", "content", "@Composable (() -> Unit)?", "null", "自定义按钮内容，优先于 label。"),
        ),
        eventRows = listOf(
            radioApiRow("button", "onUpdateChecked", "onUpdateChecked", "((Boolean) -> Unit)?", "null", "选中时回调 true。"),
            radioApiRow("button", "onCheckedChange", "onCheckedChange", "((Boolean) -> Unit)?", "null", "Compose 兼容选中回调。"),
        ),
    )

    DocApiSection(
        title = "NativeRadioGroup API",
        titleKey = "demo.radio.api.group.title",
        rows = listOf(
            radioApiRow("group", "value", "value", "Any?", "null", "非 null 时自动受控；受控空值需配合 controlled=true。"),
            radioApiRow("group", "defaultValue", "defaultValue", "Any?", "null", "仅初始化非受控组，后续 defaultValue 变化不会重置选择。"),
            radioApiRow("group", "controlled", "controlled", "Boolean", "false", "显式受控开关，用于表达 value=null 或拒绝外部更新。"),
            radioApiRow("group", "disabled", "disabled", "Boolean?", "null", "与 FormItem disabled 按 OR 合并并传递给全部子项。"),
            radioApiRow("group", "name", "name", "String?", "null", "传递给子项的 Naive 兼容 name 元数据。"),
            radioApiRow("group", "size", "size", "NativeSize?", "null", "组内统一尺寸；未指定时继承 FormItem 或 Radio 全局默认。"),
            radioApiRow("group", "modifier", "modifier", "Modifier", "Modifier", "应用到 selectable/focus group 容器。"),
            radioApiRow("group", "content", "content", "@Composable () -> Unit", "-", "Radio 或 RadioButton 子内容。"),
        ),
        eventRows = listOf(
            radioApiRow("group", "onUpdateValue", "onUpdateValue", "((Any) -> Unit)?", "null", "用户选择不同 value 时回调；受控模式必须由外部回写。"),
        ),
    )

    DocApiSection(
        title = "Controller、交互与平台",
        titleKey = "demo.radio.api.usage.title",
        rows = listOf(
            radioApiRow("usage", "controller", "rememberNativeRadioController()", "NativeRadioController", "-", "创建 focus/blur controller；旧 owner 释放不会清理新 owner。"),
            radioApiRow("usage", "keyboard", "keyboard", "Arrow / Space / Enter", "-", "方向键跳过 disabled/focusable=false 并首尾循环；Space/Enter 选择当前项。"),
            radioApiRow("usage", "semantics", "semantics", "selectableGroup + RadioButton", "-", "三端暴露组选中语义、selected 状态和可点击动作。"),
            radioApiRow("usage", "rtl", "RTL", "LayoutDirection", "-", "连续 RadioButton 的 start/end 圆角、外边框和分隔线按 RTL 镜像。"),
            radioApiRow("usage", "platform", "Desktop / Android / Web", "behavior", "-", "共享点击、触摸 pressed、硬件键盘与 semantics；纯触屏平台跳过 hover 状态收集。"),
            radioApiRow("usage", "name", "name", "compatibility", "-", "Canvas 不创建 HTML/Android 原生 radio input，同 name 的独立 Radio 不会自动互斥。"),
            radioApiRow("usage", "performance", "performance", "guidance", "-", "每项只保留稳定 interaction、focus 和组注册；大动态集合应使用稳定 key 并限制同时组合数量。"),
            radioApiRow("usage", "tiny", "NativeSize.Tiny", "NativeSize", "-", "Compose 扩展尺寸，不属于 Naive UI 官方 small/medium/large。"),
        ),
    )

}

private fun radioDemoCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = "demo.radio.demos.$id.title",
    descriptionKey = "demo.radio.demos.$id.description",
    content = content,
)

private fun radioApiRow(
    section: String,
    id: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.radio.api.$section.$id",
)

@Composable
private fun RadioTooltipQuestionIcon() {
    Box(
        modifier = Modifier
            .size(14.dp)
            .background(Color(0xFF1F1F23), RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text("?", color = Color.White, fontSize = 10.sp, lineHeight = 10.sp)
    }
}

@Composable
private fun RadioPreviewTooltip(
    text: String,
    content: @Composable () -> Unit,
) {
    NativeTooltip(tooltip = text) {
        content()
    }
}

private fun basicRadioCode(): String = """
    var checkedValue by remember { mutableStateOf<String?>(null) }
    var disabled by remember { mutableStateOf(true) }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeRadio(
            checked = checkedValue == "Definitely Maybe",
            value = "Definitely Maybe",
            name = "basic-demo",
            onUpdateChecked = { if (it) checkedValue = "Definitely Maybe" },
        ) {
            Text("Definitely Maybe")
        }
        NativeRadio(
            checked = checkedValue == "Be Here Now",
            value = "Be Here Now",
            name = "basic-demo",
            onUpdateChecked = { if (it) checkedValue = "Be Here Now" },
        ) {
            Text("Be Here Now")
        }
        NativeRadio(
            checked = checkedValue == "Be Here Now",
            value = "Be Here Now",
            disabled = disabled,
            name = "basic-demo",
            label = " Be Here Now",
            onUpdateChecked = { if (it) checkedValue = "Be Here Now" },
        )
        NativeSwitch(value = disabled, onUpdateValue = { disabled = it == true })
    }
""".trimIndent()

private fun groupRadioCode(): String = """
    val songs = listOf(
        "rock'n'roll star" to "Rock'n'Roll Star",
        "shakermaker" to "Shakermaker",
        "live forever" to "Live Forever",
        "up in the sky" to "Up in the Sky",
        "..." to "...",
    )
    var value by remember { mutableStateOf<Any?>(null) }

    NativeRadioGroup(value = value, controlled = true, name = "radiogroup", onUpdateValue = { value = it }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            songs.forEach { (songValue, label) ->
                NativeRadio(value = songValue) {
                    Text(label)
                }
            }
        }
    }
""".trimIndent()

private fun buttonGroupRadioCode(): String = """
    val songs = listOf(
        "rock'n'roll star" to "Rock'n'Roll Star",
        "shakermaker" to "Shakermaker",
        "live forever" to "Live Forever",
        "up in the sky" to "Up in the Sky",
        "..." to "...",
    )
    var value by remember { mutableStateOf<Any?>(null) }
    var disabledShakermaker by remember { mutableStateOf(false) }
    var disabledLiveForever by remember { mutableStateOf(false) }

    NativeRadioGroup(value = value, controlled = true, name = "radiobuttongroup1", onUpdateValue = { value = it }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            songs.forEach { (songValue, label) ->
                NativeRadioButton(
                    value = songValue,
                    label = label,
                    disabled = (label == "Live Forever" && disabledLiveForever) ||
                        (label == "Shakermaker" && disabledShakermaker),
                )
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeCheckbox(
            checked = disabledShakermaker,
            label = "禁用 Shakemaker",
            onCheckedChange = { disabledShakermaker = it },
        )
        NativeCheckbox(
            checked = disabledLiveForever,
            label = "禁用 Live Forever",
            onCheckedChange = { disabledLiveForever = it },
        )
    }
""".trimIndent()

private fun sizeRadioCode(): String = """
    val songs = listOf(
        "rock'n'roll star" to "Rock'n'Roll Star",
        "shakermaker" to "Shakermaker",
        "live forever" to "Live Forever",
        "up in the sky" to "Up in the Sky",
        "..." to "...",
    )
    var value by remember { mutableStateOf<Any?>(null) }
    var disabledShakermaker by remember { mutableStateOf(false) }
    var disabledLiveForever by remember { mutableStateOf(false) }

    NativeRadioGroup(value = value, controlled = true, size = NativeSize.Medium, onUpdateValue = { value = it }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            songs.forEach { (songValue, label) ->
                NativeRadioButton(
                    value = songValue,
                    disabled = (label == "Live Forever" && disabledLiveForever) ||
                        (label == "Shakermaker" && disabledShakermaker),
                ) {
                    Text(label)
                }
            }
        }
    }

    NativeRadioGroup(value = value, controlled = true, size = NativeSize.Large, onUpdateValue = { value = it }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            songs.forEach { (songValue, label) ->
                NativeRadioButton(
                    value = songValue,
                    disabled = (label == "Live Forever" && disabledLiveForever) ||
                        (label == "Shakermaker" && disabledShakermaker),
                ) {
                    Text(label)
                }
            }
        }
    }
""".trimIndent()

private fun focusDebugRadioCode(): String = """
    var value by remember { mutableStateOf<Any?>(null) }
    var input by remember { mutableStateOf("") }
    val radioController = rememberNativeRadioController()

    NativeRadioGroup(value = value, controlled = true, onUpdateValue = { value = it }) {
        NativeRadio(
            value = "Definitely Maybe",
            controller = radioController,
        ) {
            // Radio 的 label 插槽可以承载任意 Compose 内容。
            NativeTextField(value = input, onValueChange = { input = it })
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeButton(text = "Focus", onClick = { radioController.focus() })
        NativeButton(text = "Blur", onClick = { radioController.blur() })
    }
""".trimIndent()

private fun rtlDebugRadioCode(): String = """
    val songs = listOf(
        "rock'n'roll star" to "Rock'n'Roll Star",
        "shakermaker" to "Shakermaker",
        "live forever" to "Live Forever",
        "up in the sky" to "Up in the Sky",
        "..." to "...",
    )
    var rtlEnabled by remember { mutableStateOf(false) }
    var radioValue by remember { mutableStateOf<String?>(null) }
    var buttonValue by remember { mutableStateOf<Any?>(null) }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        NativeRadio(
            checked = radioValue == "Definitely Maybe",
            value = "Definitely Maybe",
            name = "basic-demo-rtl",
            onUpdateChecked = { if (it) radioValue = "Definitely Maybe" },
        ) {
            Text("Definitely Maybe")
        }

        NativeRadioGroup(value = buttonValue, controlled = true, name = "radiobuttongroup-rtl", onUpdateValue = { buttonValue = it }) {
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                songs.forEach { (songValue, label) ->
                    NativeRadioButton(value = songValue) {
                        Text(label)
                    }
                }
            }
        }
    }
""".trimIndent()

private fun controlledRadioCode(): String = """
    var value by remember { mutableStateOf<Any?>(1) }
    var pendingValue by remember { mutableStateOf<Any?>(null) }
    var showConfirm by remember { mutableStateOf(false) }

    NativeRadioGroup(
        value = value,
        controlled = true,
        onUpdateValue = {
            pendingValue = it
            showConfirm = true
        },
    ) {
        NativeRadio(value = 1) { Text("change 1") }
        NativeRadio(value = 2) { Text("change 2") }
    }

    NativeDialog(
        show = showConfirm,
        title = "提示",
        content = "是否改变",
        onConfirm = {
            value = pendingValue
            showConfirm = false
        },
        onCancel = { showConfirm = false },
    )
""".trimIndent()

private fun tooltipDebugRadioCode(): String = """
    var mode by remember { mutableStateOf<Any?>("direct") }

    NativeRadioGroup(value = mode, name = "radiogroup", onUpdateValue = { mode = it }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeRadio(value = "direct") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("直接")
                    RadioPreviewTooltip("tooltip content") {
                        RadioTooltipQuestionIcon()
                    }
                }
            }
            NativeRadio(value = "paragraph") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("拆分")
                    RadioPreviewTooltip("tooltip content") {
                        RadioTooltipQuestionIcon()
                    }
                }
            }
        }
    }
""".trimIndent()
