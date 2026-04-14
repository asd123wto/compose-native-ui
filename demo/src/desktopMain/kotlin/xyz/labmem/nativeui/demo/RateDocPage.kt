package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.components.NativeRate
import xyz.labmem.nativeui.components.NativeRateSize
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativexicons.NativeXIcon
import xyz.labmem.nativexicons.NativeXIcons

@Composable
fun RatePageAdvanced() {
    DocPageHeader(
        title = "评分 Rate",
        subtitle = "按 Naive UI rate 的 zhCN demo 顺序实现，覆盖基础评分、尺寸、颜色、自定义图标、半颗、只读与可清空。",
    )

    DocIntroSection(
        summary = "NativeRate 对齐 Naive UI 的核心交互：支持 hover 预览、半颗评分、只读、可清空与自定义图标。默认星形图标直接取自 Naive UI Rate 的 StarIcon。",
        notes = listOf(
            "Naive UI 的 size 支持 small / medium / large / number；Compose 侧用 NativeRateSize.Custom(28.dp) 对应 number。",
            "默认激活色保持 Naive UI 的 #FFCC33，自定义 color 会覆盖激活色。",
            "自定义图标通过 icon slot 提供，行为与 Naive UI 默认插槽一致。",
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
                    NativeRate()
                },
                rateCard(
                    title = "尺寸",
                    description = "有 small、medium 和 large 尺寸。",
                    code = sizeRateCode(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeRate(size = NativeRateSize.Small)
                        NativeRate(size = NativeRateSize.Medium)
                        NativeRate(size = NativeRateSize.Large)
                    }
                },
                rateCard(
                    title = "颜色",
                    description = "支持自定义激活图标颜色。",
                    code = colorRateCode(),
                ) {
                    NativeRate(color = Color(0xFF4FB233))
                },
                rateCard(
                    title = "图标",
                    description = "默认插槽的内容会被用作图标。",
                    code = iconRateCode(),
                ) {
                    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }
                    NativeRate { _ ->
                        NativeXIcon(icon = cashIcon, size = 18.dp, tint = LocalContentColor.current)
                    }
                },
                rateCard(
                    title = "允许半颗",
                    description = "支持半颗评分。",
                    code = allowHalfRateCode(),
                ) {
                    NativeRate(allowHalf = true)
                },
                rateCard(
                    title = "只读",
                    description = "只读时交互失效。",
                    code = readonlyRateCode(),
                ) {
                    NativeRate(readonly = true, defaultValue = 3f)
                },
                rateCard(
                    title = "可清空",
                    description = "开启 clearable 后，再次点击当前值对应的图标会清空为 null。",
                    code = clearableRateCode(),
                ) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    NativeRate(
                        value = value,
                        onUpdateValue = { value = it },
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
            DocApiRow("value", "Float?", "null", "受控值。支持 0.5 递增。"),
            DocApiRow("defaultValue", "Float?", "null", "非受控默认值。"),
            DocApiRow("readonly", "Boolean", "false", "只读，交互失效。"),
            DocApiRow("size", "NativeRateSize", "Medium", "small / medium / large，或用 Custom(dp) 对应 Naive UI number。"),
            DocApiRow("clearable", "Boolean", "false", "点击当前值对应的图标后可清空为 null。"),
            DocApiRow("color", "Color?", "null", "激活图标颜色；默认值为 #FFCC33。"),
            DocApiRow("icon", "Composable slot", "null", "自定义评分图标，对应 Naive UI default slot。"),
        ),
        eventRows = listOf(
            DocApiRow("onClear", "(() -> Unit)?", "null", "清空当前值时触发。"),
            DocApiRow("onUpdateValue", "((Float?) -> Unit)?", "null", "评分值变化时触发。"),
        ),
    )

    DocSummarySection(
        summary = "Rate 当前已完整覆盖 Naive UI zhCN demo 的 7 张卡片与主 API，默认星形、半颗、只读、可清空和自定义图标都已接通。",
        highlights = listOf(
            "默认星形图标直接来自 Naive UI Rate 的 StarIcon。",
            "自定义图标 demo 使用官方 Ionicons 的 cash-outline SVG。",
            "唯一的 Compose 适配是数字 size 改为 NativeRateSize.Custom(dp)。",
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
    NativeRate()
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
            icon = NativeXIcons["ionicons5:CashOutline"]!!,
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
