package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val colorPickerSwatches = listOf(
    "#FFFFFF",
    "#18A058",
    "#2080F0",
    "#F0A020",
    "rgba(208, 48, 80, 1)",
)

@Composable
fun ColorPickerPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val locale = NativeThemeDefaults.locale
    DocPageHeader(
        title = "颜色选择器 Color Picker",
        subtitle = "和真实世界比起来，它的空间是不连续的。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                colorPickerCard(
                    title = "基础用法",
                    description = "一个基本的颜色选择器。注意如果你在某个模式下选择了值，那么颜色选择器的值的格式会跟随模式。",
                    code = {
                        """
                        NativeColorPicker()
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker()
                },
                colorPickerCard(
                    title = locale.demoMessage("demo.pages.color-picker.demos.controlledNull.title", fallback = "受控空值"),
                    description = locale.demoMessage(
                        "demo.pages.color-picker.demos.controlledNull.description",
                        fallback = "使用 value + onValueChange 重载时，null 是受控空颜色，不会回退默认黑色。",
                    ),
                    code = {
                        """
                        var color by remember { mutableStateOf<String?>(null) }
                        NativeColorPicker(
                            value = color,
                            onValueChange = { color = it },
                            actions = listOf(NativeColorPickerAction.Clear),
                        )
                        """.trimIndent()
                    },
                ) {
                    var color by remember { mutableStateOf<String?>(null) }
                    NativeColorPicker(
                        value = color,
                        onValueChange = { color = it },
                        actions = listOf(NativeColorPickerAction.Clear),
                    )
                },
                colorPickerCard(
                    title = "不透明度",
                    description = "用 `show-alpha` 设定是否可调节 alpha 通道。",
                    code = {
                        """
                        // showAlpha=false 时，输出值不再包含 alpha 通道。
                        NativeColorPicker(
                            showAlpha = false,
                            actions = listOf(NativeColorPickerAction.Confirm),
                            onConfirm = { value ->
                                pushColorPickerMessage(onPushMessage, "confirm: ${'$'}value")
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(
                        showAlpha = false,
                        actions = listOf(NativeColorPickerAction.Confirm),
                        onConfirm = { value ->
                            pushColorPickerMessage(onPushMessage, "confirm: ${value ?: "null"}")
                        },
                    )
                },
                colorPickerCard(
                    title = "尺寸",
                    description = "`small`、`medium`、`large`。",
                    code = {
                        """
                        NativeColorPicker(size = NativeSize.Small)
                        NativeColorPicker()
                        NativeColorPicker(size = NativeSize.Large)
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(size = NativeSize.Small)
                    NativeColorPicker()
                    NativeColorPicker(size = NativeSize.Large)
                },
                colorPickerCard(
                    title = "禁用",
                    description = "禁用后不能展开面板，也不能修改当前颜色值。",
                    code = {
                        """
                        NativeColorPicker(disabled = true)
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(disabled = true)
                },
                colorPickerCard(
                    title = "设定模式",
                    description = "使用 `modes` 设定可选模式。",
                    code = {
                        """
                        // 只允许 hex 模式，输入区不会再循环到 rgb/hsl。
                        NativeColorPicker(
                            modes = listOf(NativeColorPickerMode.Hex),
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(modes = listOf(NativeColorPickerMode.Hex))
                },
                colorPickerCard(
                    title = "可清除",
                    description = "如果你希望颜色选择器可以清空，你可以在 `actions` 属性中添加 `clear`。",
                    code = {
                        """
                        NativeColorPicker(
                            actions = listOf(NativeColorPickerAction.Clear),
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(actions = listOf(NativeColorPickerAction.Clear))
                },
                colorPickerCard(
                    title = "和表单一起使用",
                    description = "ColorPicker 可以进入 Form 校验链路，修改为非 #18A058 会触发错误。",
                    code = {
                        """
                        var color by remember { mutableStateOf("#18A058") }

                        NativeForm(model = mapOf("color" to color)) {
                            NativeFormItem(
                                label = "颜色（#18A058）",
                                path = "color",
                                rule = NativeFormRule(
                                    trigger = setOf("change"),
                                    validator = { _, value ->
                                        if (value != "#18A058") IllegalArgumentException("不许改颜色") else null
                                    },
                                ),
                            ) {
                                NativeColorPicker(
                                    value = color,
                                    onValueChange = { color = it ?: "#18A058" },
                                    showAlpha = false,
                                )
                            }
                        }
                        """.trimIndent()
                    },
                ) {
                    var color by remember { mutableStateOf("#18A058") }
                    NativeForm(model = mapOf("color" to color)) {
                        NativeFormItem(
                            label = demoStaticText("颜色（#18A058）"),
                            path = "color",
                            rule = NativeFormRule(
                                trigger = setOf("change"),
                                validator = { _, value ->
                                    if (value != "#18A058") IllegalArgumentException("不许改颜色") else null
                                },
                            ),
                        ) {
                            NativeColorPicker(
                                value = color,
                                onValueChange = { color = it ?: "#18A058" },
                                showAlpha = false,
                            )
                        }
                    }
                },
                colorPickerCard(
                    title = "色板",
                    description = "你也可以预设一个色板供用户选择。",
                    code = {
                        """
                        NativeColorPicker(
                            swatches = listOf(
                                "#FFFFFF",
                                "#18A058",
                                "#2080F0",
                                "#F0A020",
                                "rgba(208, 48, 80, 1)",
                            ),
                        )
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(swatches = colorPickerSwatches)
                },
                colorPickerCard(
                    title = "自定义触发器",
                    description = "使用 `trigger` 插槽自定义触发器。",
                    code = {
                        """
                        // trigger 只负责打开面板，当前值由 ColorPicker 继续维护。
                        NativeColorPicker(
                            value = color1,
                            onValueChange = { color1 = it ?: color1 },
                            trigger = { value, onClick ->
                                NativeButton(
                                    text = "",
                                    circle = true,
                                    quaternary = true,
                                    icon = {
                                        DemoXIcon(
                                            key = "ionicons5:ColorWand",
                                            size = 16.dp,
                                            tint = parseColorDemoValue(value),
                                        )
                                    },
                                    onClick = { onClick?.invoke() },
                                )
                            },
                        )
                        """.trimIndent()
                    },
                ) {
                    var color1 by remember { mutableStateOf("#18A058") }
                    var color2 by remember { mutableStateOf("#5136C9") }
                    var color3 by remember { mutableStateOf("#722ED1") }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeColorPicker(
                            value = color1,
                            onValueChange = { color1 = it ?: color1 },
                            trigger = { value, onClick ->
                                NativeButton(
                                    text = "",
                                    circle = true,
                                    quaternary = true,
                                    icon = {
                                        DemoXIcon(
                                            key = "ionicons5:ColorWand",
                                            size = 16.dp,
                                            tint = parseColorDemoValue(value),
                                        )
                                    },
                                    onClick = { onClick?.invoke() },
                                )
                            },
                        )
                        NativeColorPicker(
                            value = color2,
                            onValueChange = { color2 = it ?: color2 },
                            trigger = { value, onClick ->
                                ColorPickerRoundTrigger(
                                    value = value,
                                    onClick = { onClick?.invoke() },
                                )
                            },
                        )
                        NativeColorPicker(
                            value = color3,
                            onValueChange = { color3 = it ?: color3 },
                            trigger = { value, onClick ->
                                Text(
                                    text = value ?: "#000000",
                                    color = parseColorDemoValue(value),
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable { onClick?.invoke() },
                                )
                            },
                        )
                    }
                },
                colorPickerCard(
                    title = "原生",
                    description = "点击颜色预览块可以触发桌面系统原生颜色选择器。",
                    code = {
                        """
                        NativeColorPicker(showPreview = true)
                        """.trimIndent()
                    },
                ) {
                    NativeColorPicker(showPreview = true)
                },
                colorPickerCard(
                    title = "Close debug",
                    description = "",
                    code = {
                        """
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(120.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeColorPicker()
                            NativeButton(text = "Stop mousedown", onClick = {})
                        }
                        """.trimIndent()
                    },
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(120.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeColorPicker()
                        NativeButton(text = demoStaticText("Stop mousedown"), level = NativeButtonLevel.Secondary, onClick = {})
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeColorPicker API",
        rows = listOf(
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符。"),
            DocApiRow(
                "style",
                "NativeColorPickerStyle",
                "NativeColorPickerStyle()",
                "为 trigger/preview/value、颜色面板各区域、swatch 与 action 提供实例级 part 样式。",
                descriptionKey = "demo.customization.api.colorPicker.style",
            ),
            DocApiRow(
                "interactions",
                "NativeColorPickerInteractions",
                "NativeColorPickerInteractions()",
                "为固定区域、颜色字符串 swatch 和稳定 action key 绑定语义事件；颜色更新先于事件传播。",
                descriptionKey = "demo.customization.api.colorPicker.interactions",
            ),
            colorPickerPropRow(locale, "value", "String?", "null", "value + onValueChange 重载始终受控；null 是空颜色。"),
            colorPickerPropRow(locale, "defaultValue", "String?", "首个 mode 对应的黑色", "只初始化非受控值一次；后续 modes/showAlpha 变化不会重放默认值。"),
            DocApiRow("show / defaultShow", "Boolean", "false", "受控或非受控的面板显示状态。"),
            DocApiRow("modes", "List<NativeColorPickerMode>", "[Rgb, Hex, Hsl]", "可选颜色模式。"),
            DocApiRow("placement", "NativeColorPickerPlacement", "BottomStart", "面板弹出位置。"),
            DocApiRow("showAlpha", "Boolean", "true", "是否显示 alpha 通道滑块。"),
            DocApiRow(
                "showPreview",
                "Boolean",
                "false",
                "是否显示颜色预览块；点击后 Desktop 使用 Swing、Android 使用 bridge 原生对话框、Web/Wasm 使用浏览器取色器。三端都只选择 RGB 并保留当前 alpha。",
                descriptionKey = "demo.pages.color-picker.api.props.showPreview",
            ),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 ColorPicker 全局默认，最终默认 Medium。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false。"),
            DocApiRow("swatches", "List<String>?", "null", "底部预设色板；支持标准颜色格式，常见颜色名会转为当前模式，非法值按黑色处理。"),
            DocApiRow("actions", "List<NativeColorPickerAction>?", "null", "显示确认、清除动作。"),
            DocApiRow("onUpdateValue", "((String?) -> Unit)?", "null", "非受控重载中的值更新回调；受控重载也可作为 onValueChange 的别名回调。"),
            colorPickerPropRow(locale, "controller", "NativeColorPickerController?", "null", "focus/open/clear 遵守最新 disabled；blur/close 始终可释放状态；最新绑定拥有 controller。"),
            DocApiRow("internalActions", "List<NativeColorPickerInternalAction>?", "null", "Compose 扩展：撤销 / 重做。"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange / onUpdateValue", "(String?) -> Unit", "null", "颜色值变化回调。"),
            DocApiRow("onUpdateShow", "(Boolean) -> Unit", "null", "面板显示状态变化回调。"),
            DocApiRow("onComplete", "(String) -> Unit", "null", "拖动结束后的最终颜色回调。"),
            DocApiRow("onConfirm", "(String?) -> Unit", "null", "点击确认按钮回调。"),
            DocApiRow("onClear", "() -> Unit", "null", "点击清除按钮回调。"),
        ),
    )

    DocApiSection(
        title = "NativeColorPicker Slots",
        rows = listOf(
            DocApiRow("label / renderLabel", "(String?) -> Unit", "null", "自定义默认触发器内部文本。"),
            DocApiRow("trigger", "(value, onClick) -> Unit", "null", "自定义触发器；Compose 侧不暴露 DOM ref。"),
            DocApiRow("action", "ColumnScope.() -> Unit", "null", "自定义面板底部动作区域。"),
        ),
    )

    DocApiSection(
        title = "NativeColorPicker Types",
        rows = listOf(
            DocApiRow("NativeColorPickerMode", "enum", "Rgb / Hex / Hsl / Hsv", "颜色值显示和输出模式。"),
            DocApiRow("NativeColorPickerAction", "enum", "Confirm / Clear", "底部动作按钮；对应 Naive UI actions。"),
            DocApiRow("NativeColorPickerPlacement", "enum", "12 个方向", "Top/Right/Bottom/Left 与 start/end 组合。"),
            DocApiRow("NativeColorPickerController.focus()", "method", "-", "让触发器获得焦点；disabled 时不生效。"),
            DocApiRow("NativeColorPickerController.blur()", "method", "-", "关闭面板并移出交互状态。"),
            DocApiRow("NativeColorPickerController.open() / close()", "method", "-", "命令式打开或关闭面板；open 在 disabled 时不生效。"),
            DocApiRow("NativeColorPickerController.clear()", "method", "-", "清空当前颜色，并触发清除逻辑；disabled 时不生效。"),
        ),
    )

    DocApiSection(
        title = "Platform / Host Setup",
        titleKey = "demo.pages.color-picker.apiSections.platform",
        rows = listOf(
            DocApiRow(
                name = "native chooser",
                type = "showPreview",
                defaultValue = "false",
                description = "点击预览色块时 Desktop 打开 JColorChooser，Web/Wasm 打开 input[type=color]，Android 打开原生 RGB 对话框；当前 alpha 不会被原生 chooser 改写。",
                descriptionKey = "demo.pages.color-picker.api.platform.nativeChooser",
            ),
            DocApiRow(
                name = "NativeAndroidColorPickerBridge",
                type = "Android Activity setup",
                defaultValue = "not installed",
                description = "Android 宿主需在 Activity 初始化时调用 NativeAndroidColorPickerBridge(this)；未安装或 Activity 已销毁时原生 chooser 安静取消，不改变颜色值。",
                descriptionKey = "demo.pages.color-picker.api.platform.androidBridge",
            ),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.color-picker.api.usageTitle", fallback = "状态、交互与性能"),
        rows = listOf(
            colorPickerUsageRow(locale, "stateOwnership", "受控重载显示 value；非受控重载只从 initial defaultValue/modes/showAlpha 初始化一次。"),
            colorPickerUsageRow(locale, "completion", "拖动中更新 value，手势完成后触发 onComplete；Confirm 读取当前合并值。"),
            colorPickerUsageRow(locale, "undo", "每次打开面板重置 undo 栈；无变化的提交不会增加重复历史项。"),
            colorPickerUsageRow(locale, "controllerOwnership", "一个 controller 只绑定一个活动 ColorPicker；重绑定后旧实例销毁不能清除最新动作。"),
            colorPickerUsageRow(locale, "touch", "Android 与纯触屏 Web 不收集 hover，也不安装 pointer cursor；拖动、点击和键盘路径保持可用。"),
            colorPickerUsageRow(locale, "performance", "颜色解析按 value 缓存；保持 modes、swatches 和 slot lambda 稳定，避免重建面板子树。"),
        ),
    )
}

private fun colorPickerPropRow(
    locale: NativeLocale,
    key: String,
    type: String,
    defaultValue: String,
    fallback: String,
): DocApiRow = DocApiRow(
    key,
    type,
    defaultValue,
    locale.demoMessage("demo.pages.color-picker.api.props.$key", fallback = fallback),
)

private fun colorPickerUsageRow(locale: NativeLocale, key: String, fallback: String): DocApiRow = DocApiRow(
    key,
    "behavior",
    "-",
    locale.demoMessage("demo.pages.color-picker.api.usage.$key", fallback = fallback),
)

private fun colorPickerCard(
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

@Composable
private fun ColorPickerRoundTrigger(
    value: String?,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .requiredSize(22.dp)
            .shadow(8.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(parseColorDemoValue(value))
            .border(2.dp, Color.White, CircleShape)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick),
    )
}

private fun parseColorDemoValue(value: String?): Color {
    return when {
        value.isNullOrBlank() -> Color.Black
        value.startsWith("#") && (value.length == 7 || value.length == 9) -> {
            Color(value.removePrefix("#").toLong(16).let { raw ->
                if (value.length == 7) {
                    (0xFF000000 or raw).toInt()
                } else {
                    (((raw and 0xFF) shl 24) or (raw shr 8)).toInt()
                }
            })
        }
        else -> Color.Black
    }
}

private fun pushColorPickerMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}
