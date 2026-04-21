@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.demo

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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCheckbox
import xyz.labmem.nativeui.components.NativeDialog
import xyz.labmem.nativeui.components.NativeRadio
import xyz.labmem.nativeui.components.NativeRadioButton
import xyz.labmem.nativeui.components.NativeRadioGroup
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.rememberNativeRadioController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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

    NativeSection(title = "演示", subtitle = "顺序对照 naive-ui-ref/src/radio/demos/zhCN") {
        DocCardColumn {
            listOf(
                radioDemoCard(
                    title = "基础用法",
                    description = "独立 Radio 可以通过 checked 和 onUpdateChecked 控制选中状态。",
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
                            label = " Be Here Now",
                            onUpdateChecked = { if (it) basicValue = "Be Here Now" },
                        )
                        NativeSwitch(
                            value = disabled,
                            onUpdateValue = { disabled = it == true },
                        )
                    }
                },
                radioDemoCard(
                    title = "选项组",
                    description = "一个选项组看起来就挺舒服。",
                    code = groupRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = groupValue,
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
                    title = "按钮组",
                    description = "有的时候用按钮显得更优雅一点。",
                    code = buttonGroupRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = buttonValue,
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
                                label = "禁用 Shakemaker",
                                onCheckedChange = { buttonDisabledShakermaker = it },
                            )
                            NativeCheckbox(
                                checked = buttonDisabledLiveForever,
                                label = "禁用 Live Forever",
                                onCheckedChange = { buttonDisabledLiveForever = it },
                            )
                        }
                    }
                },
                radioDemoCard(
                    title = "尺寸",
                    description = "任君挑选。",
                    code = sizeRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRadioGroup(
                            value = sizeValue,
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
                                label = "禁用 Shakemaker",
                                onCheckedChange = { sizeDisabledShakermaker = it },
                            )
                            NativeCheckbox(
                                checked = sizeDisabledLiveForever,
                                label = "禁用 Live Forever",
                                onCheckedChange = { sizeDisabledLiveForever = it },
                            )
                        }
                    }
                },
                radioDemoCard(
                    title = "基础用法",
                    description = "Radio 内容可以放入输入框；点击输入框区域也会选中该 Radio。",
                    code = focusDebugRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = focusValue,
                        onUpdateValue = { focusValue = it },
                    ) {
                        NativeRadio(
                            value = "Definitely Maybe",
                            controller = radioController,
                        ) {
                            NativeTextField(
                                value = focusInput,
                                onValueChange = { focusInput = it },
                                modifier = Modifier.width(220.dp),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeButton(
                            text = "Focus",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { radioController.focus() },
                        )
                        NativeButton(
                            text = "Blur",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { radioController.blur() },
                        )
                    }
                },
                radioDemoCard(
                    title = "Rtl Debug",
                    description = "通过 LayoutDirection 模拟 Naive UI config-provider 的 RTL 场景。",
                    code = rtlDebugRadioCode(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeSwitch(
                                value = rtlEnabled,
                                onUpdateValue = { rtlEnabled = it == true },
                            )
                            Text("Rtl", color = palette.text)
                        }
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NativeRadio(
                                    checked = rtlRadioValue == "Definitely Maybe",
                                    value = "Definitely Maybe",
                                    name = "basic-demo-rtl",
                                    onUpdateChecked = { if (it) rtlRadioValue = "Definitely Maybe" },
                                ) {
                                    Text("Definitely Maybe", color = palette.text)
                                }
                                NativeRadioGroup(
                                    value = rtlButtonValue,
                                    name = "radiobuttongroup-rtl",
                                    onUpdateValue = { rtlButtonValue = it },
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                        songs.forEach { song ->
                                            NativeRadioButton(value = song.value) {
                                                Text(song.label)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                radioDemoCard(
                    title = "Uncontrolled Debug",
                    description = "受控 value 不会在回调中立即改值；确认后才更新。",
                    code = uncontrolledDebugRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = controlledRadioValue,
                        onUpdateValue = {
                            pendingRadioValue = it
                            showConfirm = true
                        },
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeRadio(value = 1) {
                                Text("change 1", color = palette.text)
                            }
                            NativeRadio(value = 2) {
                                Text("change 2", color = palette.text)
                            }
                        }
                    }
                    Text("value: $controlledRadioValue", color = palette.textMuted, fontSize = 12.sp)
                    NativeDialog(
                        show = showConfirm,
                        title = "提示",
                        content = "是否改变",
                        confirmText = "确定",
                        cancelText = "取消",
                        onConfirm = {
                            controlledRadioValue = pendingRadioValue
                            showConfirm = false
                        },
                        onCancel = { showConfirm = false },
                        onDismissRequest = { showConfirm = false },
                    )
                },
                radioDemoCard(
                    title = "Tooltip debug",
                    description = "Radio 的 label 区域可以组合 Tooltip 内容。",
                    code = tooltipDebugRadioCode(),
                ) {
                    NativeRadioGroup(
                        value = tooltipMode,
                        name = "radiogroup-tooltip",
                        onUpdateValue = { tooltipMode = it },
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf("direct" to "直接", "paragraph" to "拆分").forEach { (value, label) ->
                                NativeRadio(value = value) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(label, color = palette.text)
                                        RadioPreviewTooltip(
                                            text = "reloaded using link preload but not used within a few seconds from the window's load event. Pleas",
                                        ) {
                                            RadioTooltipQuestionIcon()
                                        }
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
        rows = listOf(
            DocApiRow("checked", "Boolean?", "null", "受控选中状态，对应 Naive UI checked"),
            DocApiRow("defaultChecked", "Boolean", "false", "非受控默认选中状态，对应 default-checked"),
            DocApiRow("disabled", "Boolean", "false", "禁用状态"),
            DocApiRow("focusable", "Boolean", "true", "是否参与键盘焦点，Compose 桌面端扩展能力"),
            DocApiRow("label", "String?", "null", "标签文本；也可以使用 content 插槽"),
            DocApiRow("name", "String?", "null", "radio 元素的 name；未设置时继承 NativeRadioGroup 的 name"),
            DocApiRow("size", "NativeSize", "Medium", "大小：Small / Medium / Large；Tiny 是 Compose 高密度扩展"),
            DocApiRow("value", "Any", "\"on\"", "选中值；按 Naive UI 语义使用 String / Number / Boolean"),
            DocApiRow("controller", "NativeRadioController?", "null", "手动 focus / blur，Compose 桌面端扩展能力"),
            DocApiRow("modifier", "Modifier", "Modifier", "Compose 布局修饰符"),
            DocApiRow("content", "@Composable (() -> Unit)?", "null", "Compose 插槽，优先级高于 label"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateChecked", "((Boolean) -> Unit)?", "null", "选中状态变化回调，对齐 on-update:checked"),
            DocApiRow("onCheckedChange", "((Boolean) -> Unit)?", "null", "Compose 兼容回调"),
        ),
    )

    DocApiSection(
        title = "NativeRadioButton Props",
        rows = listOf(
            DocApiRow("checked", "Boolean?", "null", "受控选中状态；通常放在 NativeRadioGroup 内使用 value 控制"),
            DocApiRow("defaultChecked", "Boolean", "false", "非受控默认选中状态"),
            DocApiRow("disabled", "Boolean", "false", "禁用状态"),
            DocApiRow("focusable", "Boolean", "true", "是否参与键盘焦点，Compose 桌面端扩展能力"),
            DocApiRow("label", "String?", "null", "按钮文本；也可以使用 content 插槽"),
            DocApiRow("name", "String?", "null", "radio 元素的 name；未设置时继承 NativeRadioGroup 的 name"),
            DocApiRow("size", "NativeSize", "Medium", "不在 NativeRadioGroup 内时生效；组内优先使用 group.size"),
            DocApiRow("value", "Any", "\"on\"", "按钮选中值"),
            DocApiRow("controller", "NativeRadioController?", "null", "手动 focus / blur，Compose 桌面端扩展能力"),
            DocApiRow("modifier", "Modifier", "Modifier", "Compose 布局修饰符"),
            DocApiRow("content", "@Composable (() -> Unit)?", "null", "Compose 插槽，优先级高于 label"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateChecked", "((Boolean) -> Unit)?", "null", "选中状态变化回调，对齐 on-update:checked"),
            DocApiRow("onCheckedChange", "((Boolean) -> Unit)?", "null", "Compose 兼容回调"),
        ),
    )

    DocApiSection(
        title = "NativeRadioGroup API",
        rows = listOf(
            DocApiRow("disabled", "Boolean", "false", "整组禁用状态"),
            DocApiRow("name", "String?", "null", "组内 Radio 的 name"),
            DocApiRow("size", "NativeSize", "Medium", "统一组内尺寸：Small / Medium / Large"),
            DocApiRow("value", "Any?", "null", "受控选中值；null 是合法值"),
            DocApiRow("defaultValue", "Any?", "null", "非受控默认选中值"),
            DocApiRow("modifier", "Modifier", "Modifier", "Compose 布局修饰符"),
            DocApiRow("content", "@Composable () -> Unit", "-", "组内容"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateValue", "((Any) -> Unit)?", "null", "选中值变化回调，对齐 on-update:value"),
        ),
    )

    DocApiSection(
        title = "Compose 实用扩展",
        rows = listOf(
            DocApiRow("rememberNativeRadioController()", "NativeRadioController", "-", "创建可传给 NativeRadio / NativeRadioButton 的 focus controller"),
            DocApiRow("NativeSize.Tiny", "NativeSize", "-", "项目扩展尺寸，不属于 Naive UI 官方尺寸"),
        ),
    )

    DocSummarySection(
        summary = "Radio demo 与 API 已按 Naive UI Radio 页面重排：basic、group、button-group、size、focus debug、rtl debug、uncontrolled debug、tooltip debug。",
        highlights = listOf(
            "Radio 圆点尺寸按 Naive UI common token 对齐：small 14、medium 16、large 18。",
            "RadioButton 选中态保持白底、绿色文字与边框，按钮之间使用独立 1dp splitor。",
            "Compose 不能直接照搬 DOM input 属性，保留 focus controller、modifier 等桌面实用能力并单独标注。",
        ),
    )
}

private fun radioDemoCard(
    title: String,
    description: String,
    code: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

private fun androidx.compose.ui.geometry.Rect.toIntRect(): IntRect = IntRect(
    left = left.toInt(),
    top = top.toInt(),
    right = right.toInt(),
    bottom = bottom.toInt(),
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
    var hovered by remember(text) { mutableStateOf(false) }
    var anchorBounds by remember(text) { mutableStateOf(IntRect.Zero) }
    Box(
        modifier = Modifier
            .onGloballyPositioned { anchorBounds = it.boundsInWindow().toIntRect() }
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        content()
        if (hovered && anchorBounds != IntRect.Zero) {
            Popup(
                popupPositionProvider = remember(anchorBounds) { RadioTooltipPositionProvider(anchorBounds) },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                ),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .background(Color(0xFF1F2225), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0x1A000000), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(text = text, color = Color.White, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    Canvas(modifier = Modifier.size(10.dp, 5.dp)) {
                        val path = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width / 2f, size.height)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path, Color(0xFF1F2225))
                    }
                }
            }
        }
    }
}

private class RadioTooltipPositionProvider(
    private val anchorBounds: IntRect,
    private val gap: Int = 4,
    private val margin: Int = 8,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): androidx.compose.ui.unit.IntOffset {
        val x = (this.anchorBounds.left + (this.anchorBounds.width - popupContentSize.width) / 2)
            .coerceIn(margin, windowSize.width - popupContentSize.width - margin)
        val preferredY = this.anchorBounds.top - popupContentSize.height - gap
        val y = if (preferredY >= margin) preferredY else this.anchorBounds.bottom + gap
        return androidx.compose.ui.unit.IntOffset(x, y.coerceAtMost(windowSize.height - popupContentSize.height - margin))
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

    NativeRadioGroup(value = value, name = "radiogroup", onUpdateValue = { value = it }) {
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

    NativeRadioGroup(value = value, name = "radiobuttongroup1", onUpdateValue = { value = it }) {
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

    NativeRadioGroup(value = value, size = NativeSize.Medium, onUpdateValue = { value = it }) {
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

    NativeRadioGroup(value = value, size = NativeSize.Large, onUpdateValue = { value = it }) {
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

    NativeRadioGroup(value = value, onUpdateValue = { value = it }) {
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

        NativeRadioGroup(value = buttonValue, name = "radiobuttongroup-rtl", onUpdateValue = { buttonValue = it }) {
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

private fun uncontrolledDebugRadioCode(): String = """
    var value by remember { mutableStateOf<Any?>(1) }
    var pendingValue by remember { mutableStateOf<Any?>(null) }
    var showConfirm by remember { mutableStateOf(false) }

    NativeRadioGroup(
        value = value,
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
