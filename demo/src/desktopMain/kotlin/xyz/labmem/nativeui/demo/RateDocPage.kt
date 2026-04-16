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
        subtitle = "对齐 Naive UI rate 的常用能力，覆盖基础评分、尺寸、颜色、图标、半星、只读与可清空。",
    )

    DocIntroSection(
        summary = "NativeRate 目前支持受控与非受控、half rating、只读、可清空、自定义颜色与自定义图标，作为通用 UI 组件可以直接使用。",
        notes = listOf(
            "默认激活色保持与 Naive UI 一致的金黄色 #FFCC33。",
            "size 使用 NativeRateSize.Small / Medium / Large，对应 number 尺寸时可用 NativeRateSize.Custom(dp)。",
            "value 与 defaultValue 都支持 0.5 递增；clearable 模式下再次点击当前值可回到 null。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "示例顺序与 API 说明面向直接接入使用") {
        DocCardGrid {
            listOf(
                rateCard(
                    title = "基础用法",
                    description = "最基础的受控评分组件。",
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
                    description = "支持 small / medium / large 与自定义 dp 尺寸。",
                    code = sizeRateCode(),
                ) {
                    var smallValue by remember { mutableStateOf<Float?>(2f) }
                    var mediumValue by remember { mutableStateOf<Float?>(3f) }
                    var largeValue by remember { mutableStateOf<Float?>(4f) }
                    var customValue by remember { mutableStateOf<Float?>(2f) }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeRate(
                            value = smallValue,
                            size = NativeRateSize.Small,
                            onUpdateValue = { smallValue = it },
                        )
                        NativeRate(
                            value = mediumValue,
                            size = NativeRateSize.Medium,
                            onUpdateValue = { mediumValue = it },
                        )
                        NativeRate(
                            value = largeValue,
                            size = NativeRateSize.Large,
                            onUpdateValue = { largeValue = it },
                        )
                        NativeRate(
                            value = customValue,
                            size = NativeRateSize.Custom(28.dp),
                            count = 3,
                            onUpdateValue = { customValue = it },
                        )
                    }
                },
                rateCard(
                    title = "颜色",
                    description = "支持自定义激活态颜色。",
                    code = colorRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(3f) }
                    NativeRate(
                        value = value,
                        color = Color(0xFF4FB233),
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                    )
                },
                rateCard(
                    title = "图标",
                    description = "icon 插槽可替换默认星形图标。",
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
                    ) { _ ->
                        NativeXIcon(icon = cashIcon, size = 18.dp, tint = LocalContentColor.current)
                    }
                },
                rateCard(
                    title = "允许半星",
                    description = "支持 0.5 递增评分。",
                    code = allowHalfRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(2.5f) }
                    NativeRate(
                        value = value,
                        allowHalf = true,
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                    )
                },
                rateCard(
                    title = "只读",
                    description = "只读状态下不响应 hover / click。",
                    code = readonlyRateCode(),
                ) {
                    NativeRate(readonly = true, defaultValue = 3f)
                },
                rateCard(
                    title = "可清空",
                    description = "再次点击当前评分会回到 null。",
                    code = clearableRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        onUpdateValue = {
                            value = it
                            pushRateMessage(onPushMessage, it)
                        },
                        onClear = {
                            value = null
                            pushRateMessage(onPushMessage, null)
                        },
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
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
            DocApiRow("allowHalf", "Boolean", "false", "是否允许半星评分"),
            DocApiRow("count", "Int", "5", "图标个数"),
            DocApiRow("value", "Float?", "null", "受控值，支持 0.5 递增"),
            DocApiRow("defaultValue", "Float?", "null", "非受控默认值"),
            DocApiRow("readonly", "Boolean", "false", "只读，交互失效"),
            DocApiRow("size", "NativeRateSize", "Medium", "Small / Medium / Large / Custom(dp)"),
            DocApiRow("clearable", "Boolean", "false", "再次点击当前值时可清空为 null"),
            DocApiRow("color", "Color?", "null", "激活态图标颜色，默认 #FFCC33"),
            DocApiRow("icon", "@Composable (index: Int) -> Unit", "null", "自定义评分图标"),
        ),
        eventRows = listOf(
            DocApiRow("onClear", "(() -> Unit)?", "null", "清空当前值时触发"),
            DocApiRow("onUpdateValue", "((Float?) -> Unit)?", "null", "评分值变化时触发"),
        ),
    )

    DocSummarySection(
        summary = "这轮把 Rate 的 API 又过了一遍。组件层没有发现像 Slider 那种会误导调用方的公开参数问题，重点补的是文档示例：现在 count、defaultValue、size.Custom、onClear 与 icon slot 都有实际代码可对照。",
        highlights = listOf(
            "作为通用 UI 组件，可以直接按受控或非受控两种方式接入。",
            "count、half rating、clearable、readonly 与自定义 icon 都能直接组合使用。",
            "示例代码现在不再只有最小调用，而是补成了可直接抄用的版本。",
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

    // 受控模式：value 由外层状态驱动
    NativeRate(
        value = value,
        onUpdateValue = { value = it },
        onClear = { value = null },
    )
""".trimIndent()

private fun sizeRateCode(): String = """
    var smallValue by remember { mutableStateOf<Float?>(2f) }
    var mediumValue by remember { mutableStateOf<Float?>(3f) }
    var largeValue by remember { mutableStateOf<Float?>(4f) }
    var customValue by remember { mutableStateOf<Float?>(2f) }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeRate(
            value = smallValue,
            size = NativeRateSize.Small,
            onUpdateValue = { smallValue = it },
        )
        NativeRate(
            value = mediumValue,
            size = NativeRateSize.Medium,
            onUpdateValue = { mediumValue = it },
        )
        NativeRate(
            value = largeValue,
            size = NativeRateSize.Large,
            onUpdateValue = { largeValue = it },
        )

        // Custom(dp) 对齐 Naive UI 的 number 尺寸
        NativeRate(
            value = customValue,
            size = NativeRateSize.Custom(28.dp),
            count = 3,
            onUpdateValue = { customValue = it },
        )
    }
""".trimIndent()

private fun colorRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(3f) }

    // color 只覆盖激活态图标颜色
    NativeRate(
        value = value,
        color = Color(0xFF4FB233),
        onUpdateValue = { value = it },
    )
""".trimIndent()

private fun iconRateCode(): String = """
    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }
    var value by remember { mutableStateOf<Float?>(null) }

    NativeRate(
        value = value,
        onUpdateValue = { value = it },
    ) { index ->
        // index 可用于按位置切不同图标或颜色
        NativeXIcon(
            icon = cashIcon,
            size = 18.dp,
            tint = LocalContentColor.current,
        )
    }
""".trimIndent()

private fun allowHalfRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(2.5f) }

    // allowHalf = true 时支持 0.5 递增
    NativeRate(
        value = value,
        allowHalf = true,
        onUpdateValue = { value = it },
    )
""".trimIndent()

private fun readonlyRateCode(): String = """
    // 非受控只读：直接展示默认值
    NativeRate(
        readonly = true,
        defaultValue = 3f,
        count = 5,
    )
""".trimIndent()

private fun clearableRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(null) }

    // clearable: 再次点击当前值时回到 null
    NativeRate(
        value = value,
        onUpdateValue = { value = it },
        onClear = { value = null },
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
