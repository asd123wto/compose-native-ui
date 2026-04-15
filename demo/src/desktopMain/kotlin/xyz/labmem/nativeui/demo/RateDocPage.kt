package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeRate
import xyz.labmem.nativeui.components.NativeRateSize
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativexicons.NativeXIcon

@Composable
fun RatePageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "评分 Rate",
        subtitle = "按照 Naive UI rate 的 zhCN demo 顺序实现，覆盖基础评分、尺寸、颜色、图标、允许半颗、只读与可清空。",
    )

    DocIntroSection(
        summary = "NativeRate 对齐 Naive UI 的核心交互：hover 预览、半颗评分、只读、可清空与自定义图标。",
        notes = listOf(
            "Naive UI 的 size 支持 small / medium / large / number；Compose 侧用 NativeRateSize.Custom(dp) 对应 number。",
            "默认激活色保持 Naive UI 的 #FFCC33，自定义 color 会覆盖激活色。",
            "本页所有可交互示例都接入消息组件，评分变化会弹出当前值。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI rate zhCN demo") {
        DocCardGrid {
            listOf(
                rateCard(
                    title = "基础用法",
                    description = "最基础的评分组件。",
                    code = basicRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                        onClear = { pushRateMessage(onPushMessage, null) },
                    )
                },
                rateCard(
                    title = "尺寸",
                    description = "提供 small、medium 和 large 三种尺寸。",
                    code = sizeRateCode(),
                ) {
                    var smallValue by remember { mutableStateOf<Float?>(null) }
                    var mediumValue by remember { mutableStateOf<Float?>(null) }
                    var largeValue by remember { mutableStateOf<Float?>(null) }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeRate(
                            value = smallValue,
                            size = NativeRateSize.Small,
                            onUpdateValue = {
                                smallValue = it
                                pushRateMessage(onPushMessage, it, "Small")
                            },
                            onClear = { pushRateMessage(onPushMessage, null, "Small") },
                        )
                        NativeRate(
                            value = mediumValue,
                            size = NativeRateSize.Medium,
                            onUpdateValue = {
                                mediumValue = it
                                pushRateMessage(onPushMessage, it, "Medium")
                            },
                            onClear = { pushRateMessage(onPushMessage, null, "Medium") },
                        )
                        NativeRate(
                            value = largeValue,
                            size = NativeRateSize.Large,
                            onUpdateValue = {
                                largeValue = it
                                pushRateMessage(onPushMessage, it, "Large")
                            },
                            onClear = { pushRateMessage(onPushMessage, null, "Large") },
                        )
                    }
                },
                rateCard(
                    title = "颜色",
                    description = "支持自定义激活图标颜色。",
                    code = colorRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        color = Color(0xFF4FB233),
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                        onClear = { pushRateMessage(onPushMessage, null) },
                    )
                },
                rateCard(
                    title = "图标",
                    description = "默认插槽的内容会被用作评分图标。",
                    code = iconRateCode(),
                ) {
                    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                        onClear = { pushRateMessage(onPushMessage, null) },
                    ) { _ ->
                        NativeXIcon(icon = cashIcon, size = 18.dp, tint = LocalContentColor.current)
                    }
                },
                rateCard(
                    title = "允许半颗",
                    description = "支持半颗评分。",
                    code = allowHalfRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        allowHalf = true,
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                        onClear = { pushRateMessage(onPushMessage, null) },
                    )
                },
                rateCard(
                    title = "只读",
                    description = "只读状态下交互失效。",
                    code = readonlyRateCode(),
                ) {
                    NativeRate(readonly = true, defaultValue = 3f)
                },
                rateCard(
                    title = "可清空",
                    description = "开启 clearable 后，再次点击当前评分会清空为 null。",
                    code = clearableRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                        onClear = { pushRateMessage(onPushMessage, null) },
                        clearable = true,
                        allowHalf = true,
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeRate API",
        rows = listOf(
            DocApiRow("allowHalf", "Boolean", "false", "允许只激活一半图标。"),
            DocApiRow("count", "Int", "5", "图标个数。"),
            DocApiRow("value", "Float?", "null", "受控值，支持 0.5 递增。"),
            DocApiRow("defaultValue", "Float?", "null", "非受控默认值。"),
            DocApiRow("readonly", "Boolean", "false", "只读，交互失效。"),
            DocApiRow("size", "NativeRateSize", "Medium", "small / medium / large，或用 Custom(dp) 对应 Naive UI number。"),
            DocApiRow("clearable", "Boolean", "false", "再次点击当前评分时可清空为 null。"),
            DocApiRow("color", "Color?", "null", "激活图标颜色，默认值为 #FFCC33。"),
            DocApiRow("icon", "Composable slot", "null", "自定义评分图标，对应 Naive UI default slot。"),
        ),
        eventRows = listOf(
            DocApiRow("onClear", "(() -> Unit)?", "null", "清空当前值时触发。"),
            DocApiRow("onUpdateValue", "((Float?) -> Unit)?", "null", "评分值变化时触发。"),
        ),
    )

    DocSummarySection(
        summary = "Rate 当前覆盖 Naive UI zhCN demo 的 7 张卡片与主要 API，默认星形、半颗、只读、可清空和自定义图标都已接通。",
        highlights = listOf(
            "默认星形图标直接来自项目内置资源。",
            "图标示例使用 Ionicons 的 cash-outline。",
            "本页可交互示例统一接入消息组件，便于直接查看当前评分值。",
        ),
    )
}

private fun rateCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = code,
        content = content,
    )
}

private fun basicRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(null) }

    NativeRate(
        value = value,
        onUpdateValue = { value = it },
    )
""".trimIndent()

private fun sizeRateCode(): String = """
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeRate(size = NativeRateSize.Small)
        NativeRate(size = NativeRateSize.Medium)
        NativeRate(size = NativeRateSize.Large)
    }
""".trimIndent()

private fun colorRateCode(): String = """
    NativeRate(color = Color(0xFF4FB233))
""".trimIndent()

private fun iconRateCode(): String = """
    NativeRate { _ ->
        NativeXIcon(
            icon = requireDemoXIcon("ionicons5:CashOutline"),
            size = 18.dp,
            tint = LocalContentColor.current,
        )
    }
""".trimIndent()

private fun allowHalfRateCode(): String = """
    NativeRate(allowHalf = true)
""".trimIndent()

private fun readonlyRateCode(): String = """
    NativeRate(readonly = true, defaultValue = 3f)
""".trimIndent()

private fun clearableRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(null) }

    NativeRate(
        value = value,
        onUpdateValue = { value = it },
        clearable = true,
        allowHalf = true,
    )
""".trimIndent()

private fun pushRateMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    value: Float?,
    prefix: String? = null,
) {
    val head = prefix?.let { "$it: " } ?: ""
    val content = if (value == null) "${head}当前值 = null" else "${head}当前值 = $value"
    onPushMessage?.invoke(NativeMessageItem(0L, content, type = NativeMessageType.Info))
}
