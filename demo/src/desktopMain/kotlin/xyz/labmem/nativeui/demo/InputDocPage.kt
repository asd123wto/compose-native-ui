package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeButtonType
import xyz.labmem.nativeui.components.NativeCascader
import xyz.labmem.nativeui.components.NativeCascaderOption
import xyz.labmem.nativeui.components.NativeDatePicker
import xyz.labmem.nativeui.components.NativeInputNumber
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativePasswordShowOn
import xyz.labmem.nativeui.components.NativePairInput
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSelectOption
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeTextArea
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.NativeTimePicker
import xyz.labmem.nativeui.components.countNativeGraphemes
import xyz.labmem.nativeui.components.rememberNativeInputController
import xyz.labmem.nativeui.core.NativeFieldSlots
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun InputPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette

    var basicValue by remember { mutableStateOf<String?>(null) }
    val basicText = basicValue.orEmpty()
    var roundValue by remember { mutableStateOf("") }
    var iconValue by remember { mutableStateOf("") }
    var loadingValue by remember { mutableStateOf<String?>(null) }
    val loadingText = loadingValue.orEmpty()
    var passwordValue by remember { mutableStateOf("") }
    var disabledActive by remember { mutableStateOf(false) }
    var disabledText by remember { mutableStateOf("") }
    var disabledArea by remember { mutableStateOf("") }
    var disabledPairStart by remember { mutableStateOf("") }
    var disabledPairEnd by remember { mutableStateOf("") }
    var clearText by remember { mutableStateOf("") }
    var clearPassword by remember { mutableStateOf("") }
    var clearArea by remember { mutableStateOf("") }
    var clearCustom by remember { mutableStateOf("") }
    var autoSingle by remember { mutableStateOf("") }
    var autoSmallArea by remember { mutableStateOf("") }
    var autoMinArea by remember { mutableStateOf("") }
    var pairStart by remember { mutableStateOf("") }
    var pairEnd by remember { mutableStateOf("") }
    var groupLeft by remember { mutableStateOf("") }
    var groupRight by remember { mutableStateOf("") }
    var groupNumber by remember { mutableStateOf<Int?>(null) }
    var groupSelect by remember { mutableStateOf<String?>(null) }
    var groupMultiSelect by remember { mutableStateOf<List<String>>(emptyList()) }
    var groupCascader by remember { mutableStateOf<Any?>(null) }
    var groupDate by remember { mutableStateOf<Any?>(null) }
    var groupTime by remember { mutableStateOf<Long?>(null) }
    var passiveText by remember { mutableStateOf("") }
    var passiveArea by remember { mutableStateOf("") }
    var passiveStart by remember { mutableStateOf("") }
    var passiveEnd by remember { mutableStateOf("") }
    var counted by remember { mutableStateOf("") }
    var countedCustom by remember { mutableStateOf("哟") }
    var countedArea by remember { mutableStateOf("") }
    var countedAreaCustom by remember { mutableStateOf("啥") }
    var focusValue by remember {
        mutableStateOf("马儿乖，马儿好，马儿光跑不吃草。".repeat(4))
    }
    val focusController = rememberNativeInputController()
    var eventValue by remember { mutableStateOf("") }
    var eventArea by remember { mutableStateOf("") }
    var focusCount by remember { mutableIntStateOf(0) }
    var blurCount by remember { mutableIntStateOf(0) }
    var inputCount by remember { mutableIntStateOf(0) }
    var keyCount by remember { mutableIntStateOf(0) }
    var statusWarning by remember { mutableStateOf("") }
    var statusError by remember { mutableStateOf("") }
    var onlyNumber by remember { mutableStateOf("") }
    var noSideSpace by remember { mutableStateOf("") }
    var graphemeDefault by remember { mutableStateOf("🌷🏳️‍🌈") }
    var graphemeNote by remember { mutableStateOf("🌷🏳️‍🌈") }

    val selectOptions = remember { listOf(NativeSelectOption("option", "option")) }
    val cascaderOptions = remember {
        listOf(
            NativeCascaderOption(
                label = "option-1",
                value = "option-1",
                children = listOf(NativeCascaderOption(label = "option-1-1", value = "option-1-1")),
            ),
        )
    }

    DocPageHeader(
        title = "文本输入 Input",
        subtitle = "很多年前，人们还在用打孔纸卡输入。",
    )

    DocIntroSection(
        summary = "本页按 naive-ui-ref/src/input/demos/zhCN 的顺序重做示例：基础、尺寸、圆角、前后缀、加载、密码、禁用、可清除、自动尺寸、成对输入、输入组、被动激活、字数限制、手动操作、事件、状态、输入限制和字素计数。",
        notes = listOf(
            "示例只保留 Compose 可直接落地的 type、allowInput、slot 与 Modifier 能力。",
            "InputGroup 仍是用现有组件拼装；passively-activated 已按 wrapper 焦点与 Enter 激活逻辑接入；字素计数已接入独立 API。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对照 naive-ui-ref/src/input/demos/zhCN") {
        DocCardGrid(
            cards = {
                listOf(
                    DocDemoCardSpec(
                        title = "基础用法",
                        description = "文本输入的基础用法。",
                        code = """
                            var value by remember { mutableStateOf<String?>(null) }

                            // 基础 Input
                            NativeTextField(
                                value = value.orEmpty(),
                                onValueChange = { value = it },
                                placeholder = "基本的 Input",
                            )

                            // 基础 Textarea
                            NativeTextArea(
                                value = value.orEmpty(),
                                onValueChange = { value = it },
                                placeholder = "基本的 Textarea",
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(
                                value = basicText,
                                onValueChange = { basicValue = it },
                                placeholder = "基本的 Input",
                            )
                            NativeTextArea(
                                value = basicText,
                                onValueChange = { basicValue = it },
                                placeholder = "基本的 Textarea",
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "尺寸",
                        description = "输入框有 tiny、small、medium 和 large 尺寸。",
                        code = """
                            // tiny / small / medium / large 四种尺寸。
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Tiny, placeholder = "很小")
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Small, placeholder = "小")
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Medium, placeholder = "中")
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Large, placeholder = "大")
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Tiny, placeholder = "很小")
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Small, placeholder = "小")
                            NativeTextField(value = "", onValueChange = {}, placeholder = "中")
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Large, placeholder = "大")
                        }
                    },
                    DocDemoCardSpec(
                        title = "圆角",
                        description = "文本输入可以是圆角的。",
                        code = """
                            // round 只控制外轮廓，尺寸仍由 size 决定。
                            NativeTextField(value = value, onValueChange = { value = it }, size = NativeSize.Small, round = true, placeholder = "小")
                            NativeTextField(value = value, onValueChange = { value = it }, round = true, placeholder = "中")
                            NativeTextField(value = value, onValueChange = { value = it }, size = NativeSize.Large, round = true, placeholder = "大")
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = roundValue, onValueChange = { roundValue = it }, size = NativeSize.Small, round = true, placeholder = "小")
                            NativeTextField(value = roundValue, onValueChange = { roundValue = it }, round = true, placeholder = "中")
                            NativeTextField(value = roundValue, onValueChange = { roundValue = it }, size = NativeSize.Large, round = true, placeholder = "大")
                        }
                    },
                    DocDemoCardSpec(
                        title = "前缀 & 后缀",
                        description = "在前缀后缀添加内容。",
                        code = """
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                size = NativeSize.Medium,
                                placeholder = "搜索",
                                slots = NativeFieldSlots(prefix = { InputFlashIcon() }),
                            )
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                size = NativeSize.Medium,
                                round = true,
                                placeholder = "100,000,000",
                                slots = NativeFieldSlots(suffix = { Text("元") }),
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(
                                value = iconValue,
                                onValueChange = { iconValue = it },
                                size = NativeSize.Medium,
                                placeholder = "搜索",
                                slots = NativeFieldSlots(prefix = { InputFlashIcon() }),
                            )
                            NativeTextField(
                                value = iconValue,
                                onValueChange = { iconValue = it },
                                size = NativeSize.Medium,
                                round = true,
                                placeholder = "100,000,000",
                                slots = NativeFieldSlots(suffix = { Text("元", color = palette.textMuted, fontSize = 14.sp) }),
                            )
                            NativeTextField(
                                value = iconValue,
                                onValueChange = { iconValue = it },
                                size = NativeSize.Medium,
                                round = true,
                                placeholder = "搜索",
                                slots = NativeFieldSlots(suffix = { InputFlashIcon() }),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "加载状态",
                        description = "input 支持加载状态。",
                        code = """
                            NativeTextField(
                                value = value.orEmpty(),
                                onValueChange = { value = it },
                                placeholder = "基本的 Input",
                                loading = true,
                            )
                        """.trimIndent(),
                    ) {
                        NativeTextField(
                            value = loadingText,
                            onValueChange = { loadingValue = it },
                            placeholder = "基本的 Input",
                            loading = true,
                        )
                    },
                    DocDemoCardSpec(
                        title = "密码",
                        description = "对齐 show-password-on=\"mousedown\" 与 \"click\" 两种密码显示模式。",
                        code = """
                            NativeTextField(
                                value = password,
                                onValueChange = { password = it },
                                type = NativeInputType.Password,
                                placeholder = "密码",
                                maxLength = 8,
                                showPasswordOn = NativePasswordShowOn.MouseDown,
                            )
                            NativeTextField(
                                value = password,
                                onValueChange = { password = it },
                                type = NativeInputType.Password,
                                placeholder = "自定义密码图标",
                                maxLength = 8,
                                showPasswordOn = NativePasswordShowOn.Click,
                                passwordVisibleIcon = { InputPasswordVisibleIcon() },
                                passwordInvisibleIcon = { InputPasswordInvisibleIcon() },
                            )
                        """.trimIndent(),
                    ) {
                        DocDemoRow {
                            NativeTextField(
                                value = passwordValue,
                                onValueChange = { passwordValue = it },
                                modifier = Modifier.weight(1f),
                                type = NativeInputType.Password,
                                placeholder = "密码",
                                maxLength = 8,
                                showPasswordOn = NativePasswordShowOn.MouseDown,
                            )
                            NativeTextField(
                                value = passwordValue,
                                onValueChange = { passwordValue = it },
                                modifier = Modifier.weight(1f),
                                type = NativeInputType.Password,
                                placeholder = "自定义密码图标",
                                maxLength = 8,
                                showPasswordOn = NativePasswordShowOn.Click,
                                passwordVisibleIcon = { InputPasswordVisibleIcon() },
                                passwordInvisibleIcon = { InputPasswordInvisibleIcon() },
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "禁用",
                        description = "文本输入可以被禁用。",
                        code = """
                            var active by remember { mutableStateOf(false) }
                            var text by remember { mutableStateOf("") }
                            var area by remember { mutableStateOf("") }
                            var start by remember { mutableStateOf("") }
                            var end by remember { mutableStateOf("") }

                            NativeTextField(value = text, onValueChange = { text = it }, size = NativeSize.Small, round = true, disabled = !active)
                            NativeTextArea(value = area, onValueChange = { area = it }, size = NativeSize.Small, round = true, disabled = !active)
                            NativePairInput(
                                startValue = start,
                                endValue = end,
                                onStartValueChange = { start = it },
                                onEndValueChange = { end = it },
                                separator = "to",
                                clearable = true,
                                disabled = !active,
                                suffix = { InputFlashIcon() },
                            )
                            NativeSwitch(value = active, onValueChange = { active = it as Boolean })
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = disabledText, onValueChange = { disabledText = it }, size = NativeSize.Small, placeholder = "噢！它被禁用了。", disabled = !disabledActive, round = true)
                            NativeTextArea(value = disabledArea, onValueChange = { disabledArea = it }, size = NativeSize.Small, placeholder = "噢！它被禁用了。", disabled = !disabledActive, round = true)
                            NativePairInput(
                                startValue = disabledPairStart,
                                endValue = disabledPairEnd,
                                onStartValueChange = { disabledPairStart = it },
                                onEndValueChange = { disabledPairEnd = it },
                                separator = "to",
                                clearable = true,
                                suffix = { InputFlashIcon() },
                                disabled = !disabledActive,
                            )
                            NativeSwitch(value = disabledActive, onValueChange = { disabledActive = it as Boolean })
                        }
                    },
                    DocDemoCardSpec(
                        title = "可清除",
                        description = "让输入值可以清除（当有值的时候）。",
                        code = """
                            // clearable 在 hover / focus 且有值时显示清除按钮。
                            NativeTextField(value = value, onValueChange = { value = it }, placeholder = "可以清除", clearable = true)

                            // 密码输入同样支持清除。
                            NativeTextField(value = password, onValueChange = { password = it }, type = NativeInputType.Password, clearable = true)

                            // Textarea 也复用同一套 clearable 逻辑。
                            NativeTextArea(value = area, onValueChange = { area = it }, round = true, clearable = true)

                            // clearIcon 可替换默认清除图标。
                            NativeTextField(
                                value = custom,
                                onValueChange = { custom = it },
                                placeholder = "自定义图标",
                                round = true,
                                clearable = true,
                                slots = NativeFieldSlots(clearIcon = { InputTrashIcon() }),
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = clearText, onValueChange = { clearText = it }, placeholder = "可以清除", clearable = true)
                            NativeTextField(value = clearPassword, onValueChange = { clearPassword = it }, type = NativeInputType.Password, placeholder = "可以清除", clearable = true)
                            NativeTextArea(value = clearArea, onValueChange = { clearArea = it }, placeholder = "可以清除", round = true, clearable = true)
                            NativeTextField(
                                value = clearCustom,
                                onValueChange = { clearCustom = it },
                                placeholder = "自定义图标",
                                round = true,
                                clearable = true,
                                slots = NativeFieldSlots(clearIcon = { InputTrashIcon() }),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "自动调整尺寸",
                        description = "自动调整尺寸。",
                        code = """
                            // 单行 autosize 按内容撑开，最小宽度保持为容器 50%，最大不超过容器宽度。
                            BoxWithConstraints(Modifier.fillMaxWidth()) {
                                NativeTextField(
                                    value = value,
                                    onValueChange = { value = it },
                                    placeholder = "自动调整尺寸",
                                    autosize = true,
                                    modifier = Modifier.widthIn(min = maxWidth * 0.5f, max = maxWidth),
                                )
                            }

                            // 限制 minRows / maxRows：内容超过 maxRows 后内部滚动。
                            NativeTextArea(
                                value = smallArea,
                                onValueChange = { smallArea = it },
                                placeholder = "自动调整尺寸",
                                size = NativeSize.Small,
                                autosize = true,
                                minRows = 3,
                                maxRows = 5,
                            )

                            // 只设 minRows：不限制最大高度，随内容继续增高。
                            NativeTextArea(
                                value = minArea,
                                onValueChange = { minArea = it },
                                placeholder = "自动调整尺寸",
                                autosize = true,
                                minRows = 3,
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            BoxWithConstraints(Modifier.fillMaxWidth()) {
                                NativeTextField(
                                    value = autoSingle,
                                    onValueChange = { autoSingle = it },
                                    placeholder = "自动调整尺寸",
                                    autosize = true,
                                    modifier = Modifier.widthIn(min = maxWidth * 0.5f, max = maxWidth),
                                )
                            }
                            NativeTextArea(value = autoSmallArea, onValueChange = { autoSmallArea = it }, placeholder = "自动调整尺寸", size = NativeSize.Small, autosize = true, minRows = 3, maxRows = 5)
                            NativeTextArea(value = autoMinArea, onValueChange = { autoMinArea = it }, placeholder = "自动调整尺寸", autosize = true, minRows = 3)
                        }
                    },
                    DocDemoCardSpec(
                        title = "输入成对值",
                        description = "成对输入与 separator、placeholder、clearable 联动。",
                        code = """
                            NativePairInput(
                                startValue = start,
                                endValue = end,
                                onStartValueChange = { start = it },
                                onEndValueChange = { end = it },
                                separator = "-",
                                placeholderStart = "从",
                                placeholderEnd = "到",
                                clearable = true,
                                onValueChange = { nextStart, nextEnd, meta ->
                                    // 对应 Naive UI 的 update:value，meta.source 为 Start / End / Clear。
                                },
                                onChange = { nextStart, nextEnd, meta ->
                                    // 对应 Naive UI 的 change，左/右输入各自失焦时触发。
                                },
                                onFocus = {
                                    // pair 任一输入框获得焦点。
                                },
                                onBlur = {
                                    // pair 整体失去焦点。
                                },
                                onClear = {
                                    // 点击清除按钮。
                                },
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativePairInput(
                                startValue = pairStart,
                                endValue = pairEnd,
                                onStartValueChange = { pairStart = it },
                                onEndValueChange = { pairEnd = it },
                                separator = "-",
                                placeholderStart = "从",
                                placeholderEnd = "到",
                                clearable = true,
                                onValueChange = { _, _, _ ->
                                    pushInputMessage(onPushMessage, "输入成对值：Input")
                                },
                                onChange = { _, _, _ ->
                                    pushInputMessage(onPushMessage, "输入成对值：Change")
                                },
                                onFocus = { pushInputMessage(onPushMessage, "输入成对值：Focus") },
                                onBlur = { pushInputMessage(onPushMessage, "输入成对值：Blur") },
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "输入组",
                        description = "按照 Naive UI 的 Input Group 结构展示组合输入；Compose 当前用 Row 和现有组件拼接。",
                        code = """
                            // Compose 侧没有单独的 InputGroup 组件，当前用 Row + 负间距拼接。
                            Row(horizontalArrangement = Arrangement.spacedBy((-1).dp)) {
                                NativeTextField(modifier = Modifier.weight(1f), value = left, onValueChange = { left = it })
                                NativeInputNumber(modifier = Modifier.weight(1f), value = number, onValueChange = { number = it })
                                NativeTextField(modifier = Modifier.weight(1f), value = right, onValueChange = { right = it })
                            }

                            // 也可以混合 label / select / cascader / date / time 等现有组件。
                        """.trimIndent(),
                    ) {
                        InputStack {
                            InputGroupRow {
                                NativeTextField(modifier = Modifier.weight(1f), value = groupLeft, onValueChange = { groupLeft = it })
                                NativeInputNumber(modifier = Modifier.weight(1f), value = groupNumber, onValueChange = { groupNumber = it })
                                NativeTextField(modifier = Modifier.weight(1f), value = groupRight, onValueChange = { groupRight = it })
                            }
                            InputGroupRow {
                                InputGroupLabel("https://www.")
                                NativeTextField(modifier = Modifier.weight(1f), value = groupLeft, onValueChange = { groupLeft = it })
                                InputGroupLabel(".com")
                            }
                            InputGroupRow {
                                NativeSelect(modifier = Modifier.weight(1f), options = selectOptions, value = groupSelect, onValueChange = { groupSelect = it })
                                NativeCascader(modifier = Modifier.weight(1f), options = cascaderOptions, value = groupCascader, onValueChange = { groupCascader = it })
                                NativeSelect(
                                    modifier = Modifier.weight(1f),
                                    options = selectOptions,
                                    value = null,
                                    onValueChange = {},
                                    multiple = true,
                                    values = groupMultiSelect,
                                    onValuesChange = { groupMultiSelect = it },
                                )
                            }
                            InputGroupRow {
                                NativeButton(text = "搜索", type = NativeButtonType.Primary) {}
                                NativeTextField(modifier = Modifier.weight(1f), value = groupLeft, onValueChange = { groupLeft = it })
                                NativeButton(text = "搜索", type = NativeButtonType.Primary, level = NativeButtonLevel.Ghost) {}
                            }
                            InputGroupRow {
                                NativeDatePicker(modifier = Modifier.weight(1f), value = groupDate, onUpdateValue = { value, _ -> groupDate = value })
                                NativeTimePicker(modifier = Modifier.weight(1f), value = groupTime, onUpdateValue = { value, _ -> groupTime = value })
                            }
                        }
                    },
                    DocDemoCardSpec(
                        title = "被动激活",
                        description = "聚焦后先进入外层激活态，按 Enter 再激活内部输入框。",
                        code = """
                            // wrapper 先获取焦点，Enter 再进入真实输入框。
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                placeholder = "操作来触发事件",
                                passivelyActivated = true,
                                onFocus = { /* [Event focus] */ },
                                onBlur = { /* [Event blur] */ },
                                onChange = { next -> /* [Event change]: ${'$'}next */ },
                                onKeyUp = { false },
                            )

                            // Textarea / PairInput 同样支持 passivelyActivated。
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(
                                value = passiveText,
                                onValueChange = {
                                    passiveText = it
                                    pushInputMessage(onPushMessage, "[Event input]: $it")
                                },
                                placeholder = "操作来触发事件",
                                passivelyActivated = true,
                                onFocus = { pushInputMessage(onPushMessage, "[Event focus]") },
                                onBlur = { pushInputMessage(onPushMessage, "[Event blur]") },
                                onChange = { value -> pushInputMessage(onPushMessage, "[Event change]: $value") },
                                onKeyUp = {
                                    pushInputMessage(onPushMessage, "[Event keyup]")
                                    false
                                },
                            )
                            NativeTextArea(
                                value = passiveArea,
                                onValueChange = {
                                    passiveArea = it
                                    pushInputMessage(onPushMessage, "[Event input]: $it")
                                },
                                placeholder = "操作来触发事件",
                                passivelyActivated = true,
                                onFocus = { pushInputMessage(onPushMessage, "[Event focus]") },
                                onBlur = { pushInputMessage(onPushMessage, "[Event blur]") },
                                onChange = { value -> pushInputMessage(onPushMessage, "[Event change]: $value") },
                                onKeyUp = {
                                    pushInputMessage(onPushMessage, "[Event keyup]")
                                    false
                                },
                            )
                            NativePairInput(
                                startValue = passiveStart,
                                endValue = passiveEnd,
                                onStartValueChange = { passiveStart = it },
                                onEndValueChange = { passiveEnd = it },
                                separator = "to",
                                passivelyActivated = true,
                                onFocus = { pushInputMessage(onPushMessage, "[Event focus]") },
                                onBlur = { pushInputMessage(onPushMessage, "[Event blur]") },
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "字数限制",
                        description = "惜字如金。",
                        code = """
                            // 默认按 code point 计数，并在达到 maxLength 后限制输入。
                            NativeTextField(value = value, onValueChange = { value = it }, maxLength = 30, showCount = true, clearable = true)

                            // countFormatter 可以改写右侧统计文本。
                            NativeTextField(value = value, onValueChange = { value = it }, showCount = true, countFormatter = { current, _ -> if (value.contains("哟")) "99+" else current.toString() })

                            // Textarea 共用相同的 showCount / maxLength 语义。
                            NativeTextArea(value = value, onValueChange = { value = it }, maxLength = 30, showCount = true)
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = counted, onValueChange = { counted = it }, maxLength = 30, showCount = true, clearable = true)
                            NativeTextField(
                                value = countedCustom,
                                onValueChange = { countedCustom = it },
                                showCount = true,
                                clearable = true,
                                countFormatter = { current, _ -> if (countedCustom.contains("哟")) "99+" else current.toString() },
                            )
                            NativeTextArea(value = countedArea, onValueChange = { countedArea = it }, maxLength = 30, showCount = true)
                            NativeTextArea(
                                value = countedAreaCustom,
                                onValueChange = { countedAreaCustom = it },
                                showCount = true,
                                countFormatter = { current, _ -> if (countedAreaCustom.contains("啥")) "99+" else current.toString() },
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "手动操作",
                        description = "清除、聚焦、失焦、选中、滚动。",
                        code = """
                            val controller = rememberNativeInputController()

                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                controller = controller,
                            )

                            // 这些方法都由 controller 统一暴露。
                            controller.clear()
                            controller.focus()
                            controller.blur()
                            controller.selectAll()
                            controller.scrollToEnd()
                        """.trimIndent(),
                    ) {
                        InputStack {
                            DocDemoRow {
                                NativeButton(text = "Clear", level = NativeButtonLevel.Secondary) { focusController.clear() }
                                NativeButton(text = "Focus", level = NativeButtonLevel.Secondary) { focusController.focus() }
                                NativeButton(text = "Blur", level = NativeButtonLevel.Secondary, focusable = false) { focusController.blur() }
                                NativeButton(text = "Select", level = NativeButtonLevel.Secondary, focusable = false) { focusController.selectAll() }
                                NativeButton(text = "ScrollToEnd", level = NativeButtonLevel.Secondary, focusable = false) { focusController.scrollToEnd() }
                            }
                            NativeTextField(value = focusValue, onValueChange = { focusValue = it }, controller = focusController)
                            InputDemoNote("scrollToEnd 对齐 Native UI：单行输入滚动到末尾；Textarea 仍额外提供 scrollToTop / scrollToBottom。")
                        }
                    },
                    DocDemoCardSpec(
                        title = "事件",
                        description = "展示 focus、blur、input、keyup 对应的 Compose 回调。",
                        code = """
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                onFocus = { /* focus */ },
                                onBlur = { /* blur */ },
                                onChange = { next -> /* blur 后提交 next */ },
                                onKeyDown = { key -> false },
                                onKeyUp = { key -> false },
                                onFocusChange = { focused -> /* true / false */ },
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(
                                value = eventValue,
                                onValueChange = {
                                    eventValue = it
                                    inputCount += 1
                                },
                                placeholder = "触发事件",
                                onFocus = { focusCount += 1 },
                                onBlur = { blurCount += 1 },
                                onKeyDown = { _: Key ->
                                    keyCount += 1
                                    false
                                },
                            )
                            NativeTextArea(
                                value = eventArea,
                                onValueChange = {
                                    eventArea = it
                                    inputCount += 1
                                },
                                placeholder = "触发事件",
                                onFocus = { focusCount += 1 },
                                onBlur = { blurCount += 1 },
                                onKeyDown = { _: Key ->
                                    keyCount += 1
                                    false
                                },
                            )
                            InputDemoNote("focus $focusCount 次，blur $blurCount 次，input $inputCount 次，key $keyCount 次")
                        }
                    },
                    DocDemoCardSpec(
                        title = "验证状态",
                        description = "输入的验证状态可以脱离表单使用。",
                        code = """
                            NativeTextField(value = success, onValueChange = { success = it }, status = NativeStatus.Success)
                            NativeTextField(value = warning, onValueChange = { warning = it }, status = NativeStatus.Warning)
                            NativeTextField(value = error, onValueChange = { error = it }, status = NativeStatus.Error)
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = statusWarning, onValueChange = { statusWarning = it }, status = NativeStatus.Warning)
                            NativeTextField(value = statusError, onValueChange = { statusError = it }, status = NativeStatus.Error)
                        }
                    },
                    DocDemoCardSpec(
                        title = "只允许输入特定值",
                        description = "使用 allowInput 限制输入格式，也可以达到 trim 的效果。",
                        code = """
                            // 只允许数字通过 allowInput 进入组件状态。
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                allowInput = { next -> next.isEmpty() || next.all(Char::isDigit) },
                                placeholder = "只能输入数字",
                            )

                            // 也可以用于禁止前后空格。
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(
                                value = onlyNumber,
                                onValueChange = { onlyNumber = it },
                                allowInput = { next -> next.isEmpty() || next.all(Char::isDigit) },
                                placeholder = "只能输入数字",
                            )
                            NativeTextArea(
                                value = noSideSpace,
                                onValueChange = { noSideSpace = it },
                                allowInput = { next -> !next.startsWith(" ") && !next.endsWith(" ") },
                                placeholder = "没有前后空格",
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "字素计数",
                        description = "浏览器默认 maxlength 与字数统计不能准确拆分所有字符。",
                        code = """
                            val countGraphemes = ::countNativeGraphemes

                            // 默认 showCount / maxLength 按 code point 统计。
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                showCount = true,
                                maxLength = 12,
                            )

                            // 传入 countGraphemes 后，统计和 maxLength 都改按字素判断。
                            NativeTextField(
                                value = value,
                                onValueChange = { value = it },
                                showCount = true,
                                maxLength = 12,
                                countGraphemes = countGraphemes,
                            )
                        """.trimIndent(),
                    ) {
                        InputStack {
                            NativeTextField(value = graphemeDefault, onValueChange = { graphemeDefault = it }, showCount = true, maxLength = 12)
                            NativeTextField(
                                value = graphemeNote,
                                onValueChange = { graphemeNote = it },
                                showCount = true,
                                maxLength = 12,
                                countGraphemes = ::countNativeGraphemes,
                            )
                            InputDemoNote("上面保留默认长度计数；下面传入 countGraphemes 后，会按字素统计并按字素限制最大长度。")
                        }
                    },
                )
            },
        )
    }

    DocApiSection(
        title = "NativeTextField API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "外层布局、尺寸与自定义绘制入口。"),
            DocApiRow("value", "String", "-", "输入值。"),
            DocApiRow("onValueChange", "(String) -> Unit", "-", "输入值变化回调，对齐 on-update:value / on-input 的受控用法。"),
            DocApiRow("placeholder", "String", "\"\"", "占位文本。"),
            DocApiRow("type", "NativeInputType", "Text", "Text / Password / Search / Number / Trim / Textarea。"),
            DocApiRow("size", "NativeSize", "Medium", "Tiny / Small / Medium / Large。"),
            DocApiRow("status", "NativeStatus", "Default", "Default / Success / Warning / Error。"),
            DocApiRow("disabled / readOnly", "Boolean", "false", "禁用与只读。"),
            DocApiRow("round / bordered", "Boolean", "false / true", "圆角与边框。"),
            DocApiRow("clearable / loading", "Boolean", "false", "清除按钮与加载状态。"),
            DocApiRow("showCount / maxLength", "Boolean / Int?", "false / null", "字数统计与最大输入长度。"),
            DocApiRow("countGraphemes", "((String) -> Int)?", "null", "按字素计数字符；设定后 maxLength 改为按字素判断。"),
            DocApiRow("allowInput", "((String) -> Boolean)?", "null", "输入前校验。"),
            DocApiRow("countFormatter", "((Int, Int?) -> String)?", "null", "计数文本格式化。"),
            DocApiRow("textDecoration", "TextDecoration?", "null", "输入文本装饰，例如下划线。"),
            DocApiRow("singleLine", "Boolean", "true", "单行模式；NativeTextArea 固定走多行。"),
            DocApiRow("rows / autosize / resizable / minRows / maxRows", "Int / Boolean / Boolean / Int / Int?", "3 / false / true / 3 / null", "多行输入尺寸；autosize 不传 maxRows 时不限制最大高度，resizable 只在非 autosize Textarea 生效。"),
            DocApiRow("passivelyActivated", "Boolean", "false", "外层先获得焦点，按 Enter 或点击后再激活内部输入框。"),
            DocApiRow("previewState", "NativeInputPreviewState?", "null", "文档预览态覆盖：Hover / Focused。"),
            DocApiRow("slots", "NativeFieldSlots", "NativeFieldSlots()", "prefix / suffix / clearIcon / clearIconPlaceholder 插槽。"),
            DocApiRow("showPasswordToggle", "Boolean", "true", "密码输入是否显示可见性切换按钮。"),
            DocApiRow("showPasswordOn", "NativePasswordShowOn", "Click", "密码显示触发方式：Click / MouseDown。"),
            DocApiRow("passwordVisibleIcon / passwordInvisibleIcon", "Composable slot", "null", "自定义密码明文/密文图标。"),
            DocApiRow("controller", "NativeInputController?", "null", "clear / focus / blur / selectAll / scrollToEnd / scrollToTop / scrollToBottom。"),
        ),
        eventRows = listOf(
            DocApiRow("onEnter", "(() -> Unit)?", "null", "按下 Enter。"),
            DocApiRow("onFocus / onBlur / onChange", "(() -> Unit)? / (() -> Unit)? / ((String) -> Unit)?", "null", "焦点事件与失焦提交事件。"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "点击清除按钮。"),
            DocApiRow("onKeyDown / onKeyUp", "((Key) -> Boolean)?", "null", "按下/抬起键盘事件。"),
            DocApiRow("onFocusChange", "((Boolean) -> Unit)?", "null", "焦点状态变化。"),
        ),
    )

    DocApiSection(
        title = "NativePairInput / NativeTextArea API",
        rows = listOf(
            DocApiRow("NativeTextArea.modifier / placeholder", "Modifier / String", "Modifier / \"\"", "多行输入同样支持布局控制与占位文本。"),
            DocApiRow("NativeTextArea.size / status", "NativeSize / NativeStatus", "Medium / Default", "Textarea 与单行输入共用尺寸和状态。"),
            DocApiRow("NativeTextArea.disabled / readOnly / round / bordered", "Boolean", "false / false / false / true", "禁用、只读、圆角和边框控制。"),
            DocApiRow("NativeTextArea.clearable / loading / showCount", "Boolean", "false", "清除、加载与字数统计。"),
            DocApiRow("NativeTextArea.maxLength / countGraphemes / countFormatter", "Int? / ((String) -> Int)? / ((Int, Int?) -> String)?", "null / null / null", "最大长度、字素计数和统计文本格式化。"),
            DocApiRow("NativeTextArea.rows / autosize / resizable / minRows / maxRows", "Int / Boolean / Boolean / Int / Int?", "3 / false / true / 3 / null", "多行尺寸、自动高度与拖拽缩放。"),
            DocApiRow("NativeTextArea.controller", "NativeInputController?", "null", "支持 clear / focus / blur / selectAll / scrollToEnd / scrollToTop / scrollToBottom。"),
            DocApiRow("NativeTextArea.passivelyActivated", "Boolean", "false", "外层先聚焦，Enter 再激活内部多行输入。"),
            DocApiRow("NativePairInput.startValue / endValue", "String", "-", "左右输入值。"),
            DocApiRow("NativePairInput.modifier / size / status", "Modifier / NativeSize / NativeStatus", "Modifier / Medium / Default", "成对输入的布局、尺寸和状态。"),
            DocApiRow("NativePairInput.separator", "String", "\"to\"", "中间分隔符。"),
            DocApiRow("NativePairInput.placeholderStart / placeholderEnd", "String", "\"\"", "左右占位文本。"),
            DocApiRow("NativePairInput.disabled / readOnly / round / clearable", "Boolean", "false", "禁用、只读、圆角与整体清除。"),
            DocApiRow("NativePairInput.allowInput", "((String) -> Boolean)?", "null", "左右输入共用的输入前校验。"),
            DocApiRow("NativePairInput.suffix", "Composable slot", "null", "成对输入右侧后缀插槽。"),
            DocApiRow("NativePairInput.onValueChange", "((String, String, NativePairInputMeta) -> Unit)?", "null", "左/右输入或清除时触发，对应 Naive UI update:value，meta.source 映射 0 / 1 / clear。"),
            DocApiRow("NativePairInput.onChange", "((String, String, NativePairInputMeta) -> Unit)?", "null", "左/右输入各自失焦且值变化时触发，清除时也会触发，对应 Naive UI change。"),
            DocApiRow("NativePairInput.onEnter", "(() -> Unit)?", "null", "左右任一输入按下 Enter。"),
            DocApiRow("NativePairInput.passivelyActivated", "Boolean", "false", "外层先获得焦点，按 Enter 或点击后再激活左侧输入框。"),
            DocApiRow("NativePairInput.onFocus / onBlur / onClear", "(() -> Unit)?", "null", "成对输入整体焦点和清除事件。"),
            DocApiRow("NativePairInput.onKeyDown / onKeyUp / onFocusChange", "((Key) -> Boolean)? / ((Key) -> Boolean)? / ((Boolean) -> Unit)?", "null", "按键与整体焦点状态变化事件。"),
            DocApiRow("NativeTextArea", "NativeTextField wrapper", "-", "Textarea 使用 NativeTextField 的多行模式，参数语义保持一致，也支持 countGraphemes。"),
        ),
    )

    DocSummarySection(
        summary = "Input demo 已按 Naive UI 文档顺序重排，并只保留 Compose 侧可直接使用的公开能力。",
        highlights = listOf(
            "基础、尺寸、圆角、前后缀、loading、password、disabled、clearable、autosize、pair、count、focus、event、status、allowInput 均有可运行示例。",
            "InputGroup 以现有组件组合呈现；后续如果要完全组件化，应新增 NativeInputGroup / NativeInputGroupLabel。",
            "passively-activated 与字素计数都已下沉到组件 API；字素计数通过 countGraphemes 显式接入。",
        ),
    )
}

@Composable
private fun InputStack(content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = { content() })
}

@Composable
private fun InputDemoNote(text: String) {
    Text(
        text = text,
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    )
}

private fun pushInputMessage(onPushMessage: ((NativeMessageItem) -> Unit)?, content: String) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}

@Composable
private fun InputGroupRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy((-1).dp),
        verticalAlignment = Alignment.CenterVertically,
        content = { content() },
    )
}

@Composable
private fun InputGroupLabel(text: String) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .heightIn(min = NativeThemeDefaults.metrics.heightMedium)
            .background(palette.cardAlt, RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall))
            .border(1.dp, palette.border, RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = palette.text, fontSize = 14.sp)
    }
}

@Composable
private fun InputFlashIcon() {
    DemoXIcon(
        key = "ionicons5:FlashOutline",
        size = 16.dp,
        tint = NativeThemeDefaults.palette.textMuted,
    )
}

@Composable
private fun InputTrashIcon() {
    DemoXIcon(
        key = "ionicons5:TrashBinOutline",
        size = 14.dp,
        tint = NativeThemeDefaults.palette.textMuted,
    )
}

@Composable
private fun InputPasswordVisibleIcon() {
    DemoXIcon(
        key = "ionicons5:GlassesOutline",
        size = 16.dp,
        tint = NativeThemeDefaults.palette.textMuted,
    )
}

@Composable
private fun InputPasswordInvisibleIcon() {
    DemoXIcon(
        key = "ionicons5:Glasses",
        size = 16.dp,
        tint = NativeThemeDefaults.palette.textMuted,
    )
}
