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
import xyz.labmem.nativeui.components.NativeGrid
import xyz.labmem.nativeui.components.NativeGridItem
import xyz.labmem.nativeui.components.NativeInputGroup
import xyz.labmem.nativeui.components.NativeInputGroupLabel
import xyz.labmem.nativeui.components.NativeInputNumber
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativePasswordShowOn
import xyz.labmem.nativeui.components.NativePairInput
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeResponsiveInt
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


    DocSection(title = "组件示例") {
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
                                placeholder = demoText("基本的 Input"),
                            )
                            NativeTextArea(
                                value = basicText,
                                onValueChange = { basicValue = it },
                                placeholder = demoText("基本的 Textarea"),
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
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Tiny, placeholder = demoText("很小"))
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Small, placeholder = demoText("小"))
                            NativeTextField(value = "", onValueChange = {}, placeholder = demoText("中"))
                            NativeTextField(value = "", onValueChange = {}, size = NativeSize.Large, placeholder = demoText("大"))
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
                            NativeTextField(value = roundValue, onValueChange = { roundValue = it }, size = NativeSize.Small, round = true, placeholder = demoText("小"))
                            NativeTextField(value = roundValue, onValueChange = { roundValue = it }, round = true, placeholder = demoText("中"))
                            NativeTextField(value = roundValue, onValueChange = { roundValue = it }, size = NativeSize.Large, round = true, placeholder = demoText("大"))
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
                                placeholder = demoText("搜索"),
                                slots = NativeFieldSlots(prefix = { InputFlashIcon() }),
                            )
                            NativeTextField(
                                value = iconValue,
                                onValueChange = { iconValue = it },
                                size = NativeSize.Medium,
                                round = true,
                                placeholder = "100,000,000",
                                slots = NativeFieldSlots(suffix = { Text(demoText("元"), color = palette.textMuted, fontSize = 14.sp) }),
                            )
                            NativeTextField(
                                value = iconValue,
                                onValueChange = { iconValue = it },
                                size = NativeSize.Medium,
                                round = true,
                                placeholder = demoText("搜索"),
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
                            placeholder = demoText("基本的 Input"),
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
                        NativeGrid(
                            modifier = Modifier.fillMaxWidth(),
                            cols = 2,
                            colsResponsive = NativeResponsiveInt(xs = 1, s = 1, m = 2),
                            xGap = 10.dp,
                            yGap = 10.dp,
                        ) {
                            NativeGridItem {
                                NativeTextField(
                                    value = passwordValue,
                                    onValueChange = { passwordValue = it },
                                    type = NativeInputType.Password,
                                    placeholder = demoText("密码"),
                                    maxLength = 8,
                                    showPasswordOn = NativePasswordShowOn.MouseDown,
                                )
                            }
                            NativeGridItem {
                                NativeTextField(
                                    value = passwordValue,
                                    onValueChange = { passwordValue = it },
                                    type = NativeInputType.Password,
                                    placeholder = demoText("自定义密码图标"),
                                    maxLength = 8,
                                    showPasswordOn = NativePasswordShowOn.Click,
                                    passwordVisibleIcon = { InputPasswordVisibleIcon() },
                                    passwordInvisibleIcon = { InputPasswordInvisibleIcon() },
                                )
                            }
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
                            NativeTextField(value = disabledText, onValueChange = { disabledText = it }, size = NativeSize.Small, placeholder = demoText("噢！它被禁用了。"), disabled = !disabledActive, round = true)
                            NativeTextArea(value = disabledArea, onValueChange = { disabledArea = it }, size = NativeSize.Small, placeholder = demoText("噢！它被禁用了。"), disabled = !disabledActive, round = true)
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
                            NativeTextField(value = clearText, onValueChange = { clearText = it }, placeholder = demoText("可以清除"), clearable = true)
                            NativeTextField(value = clearPassword, onValueChange = { clearPassword = it }, type = NativeInputType.Password, placeholder = demoText("可以清除"), clearable = true)
                            NativeTextArea(value = clearArea, onValueChange = { clearArea = it }, placeholder = demoText("可以清除"), round = true, clearable = true)
                            NativeTextField(
                                value = clearCustom,
                                onValueChange = { clearCustom = it },
                                placeholder = demoText("自定义图标"),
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
                                    placeholder = demoText("自动调整尺寸"),
                                    autosize = true,
                                    modifier = Modifier.widthIn(min = maxWidth * 0.5f, max = maxWidth),
                                )
                            }
                            NativeTextArea(value = autoSmallArea, onValueChange = { autoSmallArea = it }, placeholder = demoText("自动调整尺寸"), size = NativeSize.Small, autosize = true, minRows = 3, maxRows = 5)
                            NativeTextArea(value = autoMinArea, onValueChange = { autoMinArea = it }, placeholder = demoText("自动调整尺寸"), autosize = true, minRows = 3)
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
                            NativeInputGroup {
                                NativeTextField(modifier = Modifier.weight(1f), value = groupLeft, onValueChange = { groupLeft = it })
                                NativeInputNumber(modifier = Modifier.weight(1f), value = groupNumber, onValueChange = { groupNumber = it })
                                NativeTextField(modifier = Modifier.weight(1f), value = groupRight, onValueChange = { groupRight = it })
                            }
                            NativeInputGroup {
                                NativeInputGroupLabel("https://www.")
                                NativeTextField(modifier = Modifier.weight(1f), value = groupLeft, onValueChange = { groupLeft = it })
                                NativeInputGroupLabel(".com")
                            }
                            NativeInputGroup {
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
                            NativeInputGroup {
                                NativeButton(text = demoText("搜索"), type = NativeButtonType.Primary) {}
                                NativeTextField(modifier = Modifier.weight(1f), value = groupLeft, onValueChange = { groupLeft = it })
                                NativeButton(text = demoText("搜索"), type = NativeButtonType.Primary, level = NativeButtonLevel.Ghost) {}
                            }
                            NativeInputGroup {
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
                                placeholder = demoText("操作来触发事件"),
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
                                placeholder = demoText("操作来触发事件"),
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
                                NativeButton(text = demoText("清除"), level = NativeButtonLevel.Secondary) { focusController.clear() }
                                NativeButton(text = demoText("聚焦"), level = NativeButtonLevel.Secondary) { focusController.focus() }
                                NativeButton(text = demoText("失焦"), level = NativeButtonLevel.Secondary, focusable = false) { focusController.blur() }
                                NativeButton(text = demoText("全选"), level = NativeButtonLevel.Secondary, focusable = false) { focusController.selectAll() }
                                NativeButton(text = demoText("滚动到末尾"), level = NativeButtonLevel.Secondary, focusable = false) { focusController.scrollToEnd() }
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
                                placeholder = demoText("触发事件"),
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
                                placeholder = demoText("触发事件"),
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
                                placeholder = demoText("只能输入数字"),
                            )
                            NativeTextArea(
                                value = noSideSpace,
                                onValueChange = { noSideSpace = it },
                                allowInput = { next -> !next.startsWith(" ") && !next.endsWith(" ") },
                                placeholder = demoText("没有前后空格"),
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
            DocApiRow("placeholder", "String?", "locale.inputPlaceholder", "占位文本；默认读取 NativeLocale.Input。"),
            DocApiRow("type", "NativeInputType", "Text", "Text / Password / Search / Number / Trim / Textarea。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 Input 全局默认，最终默认 Medium。"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default。"),
            DocApiRow("disabled / readOnly", "Boolean? / Boolean", "null / false", "disabled 可继承 FormItem；readOnly 为显式参数。"),
            DocApiRow("round / bordered", "Boolean / Boolean?", "false / null", "bordered 为 null 时读取 Input 全局默认，最终默认 true。"),
            DocApiRow("clearable / loading", "Boolean? / Boolean?", "null / null", "clearable 为 null 时读取 Input 全局默认；loading 为 null 时不占后缀空间，false/true 时按 Naive UI 预留加载位。"),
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
            DocApiRow("showPasswordToggle", "Boolean", "false", "旧版兼容开关；为 true 时等价于 showPasswordOn = Click。"),
            DocApiRow("showPasswordOn", "NativePasswordShowOn?", "null", "密码显示触发方式：Click / MouseDown；null 时不显示切换按钮。"),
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
            DocApiRow("NativeTextArea.modifier / placeholder", "Modifier / String?", "Modifier / locale.inputPlaceholder", "多行输入同样支持布局控制与占位文本。"),
            DocApiRow("NativeTextArea.size / status", "NativeSize? / NativeStatus?", "null / null", "Textarea 与单行输入共用 provider、FormItem 和显式参数优先级。"),
            DocApiRow("NativeTextArea.disabled / readOnly / round / bordered", "Boolean? / Boolean / Boolean / Boolean?", "null / false / false / null", "禁用可继承 FormItem；bordered 可读取 Input 全局默认。"),
            DocApiRow("NativeTextArea.clearable / loading / showCount", "Boolean? / Boolean? / Boolean", "null / null / false", "清除、加载与字数统计；loading 的 null/false/true 语义与 NativeTextField 一致。"),
            DocApiRow("NativeTextArea.maxLength / countGraphemes / countFormatter", "Int? / ((String) -> Int)? / ((Int, Int?) -> String)?", "null / null / null", "最大长度、字素计数和统计文本格式化。"),
            DocApiRow("NativeTextArea.rows / autosize / resizable / minRows / maxRows", "Int / Boolean / Boolean / Int / Int?", "3 / false / true / 3 / null", "多行尺寸、自动高度与拖拽缩放。"),
            DocApiRow("NativeTextArea.controller", "NativeInputController?", "null", "支持 clear / focus / blur / selectAll / scrollToEnd / scrollToTop / scrollToBottom。"),
            DocApiRow("NativeTextArea.passivelyActivated", "Boolean", "false", "外层先聚焦，Enter 再激活内部多行输入。"),
            DocApiRow("NativePairInput.startValue / endValue", "String", "-", "左右输入值。"),
            DocApiRow("NativePairInput.modifier / size / status", "Modifier / NativeSize? / NativeStatus?", "Modifier / null / null", "成对输入的布局、尺寸和状态；size/status 可继承 FormItem 或 Input 全局默认。"),
            DocApiRow("NativePairInput.separator", "String", "\"to\"", "中间分隔符。"),
            DocApiRow("NativePairInput.placeholderStart / placeholderEnd", "String", "\"\"", "左右占位文本。"),
            DocApiRow("NativePairInput.disabled / readOnly / round / bordered / clearable / loading", "Boolean? / Boolean / Boolean / Boolean? / Boolean / Boolean?", "null / false / false / null / false / null", "禁用可继承 FormItem；bordered 可读取 Input 全局默认；loading 为 null 时不占位。"),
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

    DocApiSection(
        title = "NativeInputGroup / NativeInputGroupLabel API",
        rows = listOf(
            DocApiRow("NativeInputGroup.modifier", "Modifier", "Modifier", "输入组外层布局；内部按 Naive UI 使用 -1px 合并相邻边框。"),
            DocApiRow("NativeInputGroup.content", "@Composable () -> Unit", "-", "输入组内容，可放入 Input、InputNumber、Select、Button 等组件。"),
            DocApiRow("NativeInputGroupLabel.text", "String", "-", "标签文本。"),
            DocApiRow("NativeInputGroupLabel.size", "NativeSize?", "null", "标签尺寸；null 时读取 Input 全局默认，最终默认 Medium。"),
            DocApiRow("NativeInputGroupLabel.bordered", "Boolean?", "null", "是否显示边框；null 时读取 Input 全局默认，最终默认 true。"),
            DocApiRow("NativeInputGroupLabel.content", "Composable slot", "null", "自定义标签内容。"),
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
