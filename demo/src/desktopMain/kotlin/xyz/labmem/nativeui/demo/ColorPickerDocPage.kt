package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeColorPicker
import xyz.labmem.nativeui.components.NativeColorPickerAction
import xyz.labmem.nativeui.components.NativeColorPickerMode
import xyz.labmem.nativeui.components.NativeForm
import xyz.labmem.nativeui.components.NativeFormItem
import xyz.labmem.nativeui.components.NativeFormRule
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.core.NativeSize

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
            DocApiRow("value", "String?", "null", "受控颜色值。"),
            DocApiRow("defaultValue", "String?", "与首个 mode 对应的黑色", "非受控默认值。"),
            DocApiRow("show / defaultShow", "Boolean", "false", "受控或非受控的面板显示状态。"),
            DocApiRow("modes", "List<NativeColorPickerMode>", "[Rgb, Hex, Hsl]", "可选颜色模式。"),
            DocApiRow("placement", "NativeColorPickerPlacement", "BottomStart", "面板弹出位置。"),
            DocApiRow("showAlpha", "Boolean", "true", "是否显示 alpha 通道滑块。"),
            DocApiRow("showPreview", "Boolean", "false", "是否显示颜色预览块，并可触发桌面原生选色。"),
            DocApiRow("size", "NativeSize?", "null", "显式值优先；null 时继承 FormItem 或 ColorPicker 全局默认，最终默认 Medium。"),
            DocApiRow("disabled", "Boolean?", "null", "显式值优先；null 时继承 FormItem disabled，最终默认 false。"),
            DocApiRow("swatches", "List<String>?", "null", "底部预设色板；支持标准颜色格式，常见颜色名会转为当前模式，非法值按黑色处理。"),
            DocApiRow("actions", "List<NativeColorPickerAction>?", "null", "显示确认、清除动作。"),
            DocApiRow("onUpdateValue", "((String?) -> Unit)?", "null", "非受控重载中的值更新回调；受控重载也可作为 onValueChange 的别名回调。"),
            DocApiRow("controller", "NativeColorPickerController?", "null", "Compose 扩展：focus / blur / open / close / clear；focus、open、clear 会尊重 disabled。"),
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
}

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
