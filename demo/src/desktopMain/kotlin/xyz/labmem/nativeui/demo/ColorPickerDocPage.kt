package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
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
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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
        subtitle = "选择颜色时使用它，文档页按 Naive UI color-picker 的 zhCN demo 顺序组织，并保留 Compose Desktop 的可实现差异说明。",
    )

    DocIntroSection(
        summary = "NativeColorPicker 对齐 Naive UI 的触发器、调色板、色相条、透明度条、模式切换、色板和动作区结构，实现了数据录入组件所需的主线行为。",
        notes = listOf(
            "支持 rgb / hex / hsl / hsv 四种模式；一旦在某个模式下确认颜色，组件值会跟随该模式输出。",
            "show-preview 在 Compose Desktop 中通过系统颜色选择器近似浏览器原生颜色输入，不是 DOM 的 input[type=color] 原样实现。",
            "Naive UI 的 to 和 trigger 插槽 ref 属于 DOM/Teleport 能力，Compose Desktop 没有 1:1 对应 API，文档页会在 API 表里单独标注。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI color-picker zhCN demo") {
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
                    description = "它也是数据录入组件，所以可以直接放进表单校验链路里。",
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
                                    modifier = Modifier.clickable { onClick?.invoke() },
                                )
                            },
                        )
                    }
                },
                colorPickerCard(
                    title = "原生",
                    description = "点击颜色预览块可以触发桌面环境的原生颜色选择器近似能力，适合需要系统选择体验的场景。",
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
                    description = "用于检查弹层关闭时的边界交互。Compose Desktop 没有 DOM 的 `mousedown.stop`，这里保留同样的相邻按钮场景。",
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
                        NativeButton(text = "Stop mousedown", level = NativeButtonLevel.Secondary, onClick = {})
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeColorPicker API",
        rows = listOf(
            DocApiRow("value", "String?", "null", "受控颜色值。"),
            DocApiRow("defaultValue", "String?", "与首个 mode 对应的黑色", "非受控默认值。"),
            DocApiRow("show / defaultShow", "Boolean", "false", "受控或非受控的面板显示状态。"),
            DocApiRow("modes", "List<NativeColorPickerMode>", "[Rgb, Hex, Hsl]", "可选颜色模式。"),
            DocApiRow("placement", "NativeColorPickerPlacement", "BottomStart", "面板弹出位置。"),
            DocApiRow("showAlpha", "Boolean", "true", "是否显示 alpha 通道滑块。"),
            DocApiRow("showPreview", "Boolean", "false", "是否显示颜色预览块，并可触发桌面原生选色。"),
            DocApiRow("size", "NativeSize", "Medium", "触发器尺寸。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用。"),
            DocApiRow("swatches", "List<String>?", "null", "底部预设色板。"),
            DocApiRow("actions", "List<NativeColorPickerAction>?", "null", "显示确认、清除动作。"),
            DocApiRow("renderLabel / label", "Composable slot", "null", "自定义触发器内部文本内容。"),
            DocApiRow("trigger", "Composable slot", "null", "自定义触发器；Compose Desktop 版本不提供 DOM ref 回调。"),
            DocApiRow("action", "Composable slot", "null", "自定义底部动作区域。"),
            DocApiRow("controller", "NativeColorPickerController?", "null", "Compose 扩展：focus / blur / open / close / clear。"),
            DocApiRow("internalActions", "List<NativeColorPickerInternalAction>?", "null", "Compose 扩展：撤销 / 重做。"),
            DocApiRow("未直接照搬", "to", "-", "Teleport 目标是 DOM 能力，Compose Desktop 中不适用。"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange / onUpdateValue", "(String?) -> Unit", "null", "颜色值变化回调。"),
            DocApiRow("onUpdateShow", "(Boolean) -> Unit", "null", "面板显示状态变化回调。"),
            DocApiRow("onComplete", "(String) -> Unit", "null", "拖动结束后的最终颜色回调。"),
            DocApiRow("onConfirm", "(String?) -> Unit", "null", "点击确认按钮回调。"),
            DocApiRow("onClear", "() -> Unit", "null", "点击清除按钮回调。"),
        ),
    )

    DocSummarySection(
        summary = "Color Picker 的 demo 已按 Naive UI 的 zhCN 页面顺序落齐，并补充了 Compose Desktop 下无法 1:1 对应的 API 差异说明。",
        highlights = listOf(
            "主线 demo 已覆盖：基础、不透明度、尺寸、禁用、模式、可清除、表单、色板、自定义触发器、原生预览和 close debug。",
            "原生颜色选择器能力在桌面端用系统颜色选择器近似实现，保留了“点击预览块唤起系统选色”的使用路径。",
            "Compose 扩展能力没有混进 Naive UI demo 卡片里，而是集中放在 API 中说明，避免文档页偏离参考实现。",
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
private fun ColorPickerTriggerDot(value: String?) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(parseColorDemoValue(value))
            .border(1.dp, NativeThemeDefaults.palette.border, CircleShape),
    )
}

@Composable
private fun ColorPickerRoundTrigger(
    value: String?,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .shadow(8.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(parseColorDemoValue(value))
            .border(2.dp, Color.White, CircleShape)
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
