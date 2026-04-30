package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.components.NativeRate
import xyz.labmem.nativeui.components.NativeRateSize
import xyz.labmem.nativexicons.NativeXIcon

@Composable
fun RatePageAdvanced() {
    DocPageHeader(
        title = "评分 Rate",
        subtitle = "没有把握的话不要给星星换颜色，那会是个灾难。",
    )


    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                rateCard(
                    title = "基础用法",
                    description = "",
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
                    description = "灾难就是这么发生的。",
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
                        NativeXIcon(
                            icon = cashIcon,
                            size = 20.dp,
                            tint = LocalContentColor.current,
                        )
                    }
                },
                rateCard(
                    title = "允许半颗",
                    description = "",
                    code = allowHalfRateCode(),
                ) {
                    NativeRate(allowHalf = true)
                },
                rateCard(
                    title = "只读",
                    description = "",
                    code = readonlyRateCode(),
                ) {
                    NativeRate(readonly = true, defaultValue = 3f)
                },
                rateCard(
                    title = "可清空",
                    description = "设定 clearable 后，点击当前值对应的图标会把值设为 null。",
                    code = clearableRateCode(),
                ) {
                    NativeRate(clearable = true, allowHalf = true)
                },
            )
        }
    }

    DocApiSection(
        title = "NativeRate Props",
        rows = listOf(
            DocApiRow("allowHalf", "Boolean", "false", "允许只激活一半图标，对应 allow-half"),
            DocApiRow("clearable", "Boolean", "false", "是否可清空；点击当前值对应图标后值会被设为 null"),
            DocApiRow("color", "Color?", "null", "已激活图标颜色"),
            DocApiRow("controlled", "Boolean", "false", "显式受控模式；用于表达 value = null 这种受控空值"),
            DocApiRow("count", "Int", "5", "图标个数"),
            DocApiRow("defaultValue", "Float?", "null", "默认已激活图标个数，对应 default-value"),
            DocApiRow("icon", "@Composable ((Int) -> Unit)?", "null", "自定义评分图标"),
            DocApiRow("readonly", "Boolean", "false", "只读，交互失效"),
            DocApiRow("size", "NativeRateSize?", "null", "Small / Medium / Large / Custom(dp)；null 时继承 FormItem 或 Rate 全局默认，最终默认 Medium"),
            DocApiRow("value", "Float?", "null", "受控值；Naive UI 类型是 number | null"),
            DocApiRow("modifier", "Modifier", "Modifier", "Compose 布局修饰符"),
        ),
        eventRows = listOf(
            DocApiRow("onClear", "(() -> Unit)?", "null", "清除当前值时触发，对应 on-clear"),
            DocApiRow("onUpdateValue", "((Float?) -> Unit)?", "null", "值变化时触发，对应 on-update:value"),
        ),
    )

    DocApiSection(
        title = "NativeRate Slots",
        rows = listOf(
            DocApiRow("default", "@Composable (index: Int) -> Unit", "null", "评分图标插槽；index 从 0 开始，与 Naive UI slot info.index 对齐"),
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
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeRate(size = NativeRateSize.Small)
        NativeRate(size = NativeRateSize.Medium)
        NativeRate(size = NativeRateSize.Large)
    }
""".trimIndent()

private fun colorRateCode(): String = """
    NativeRate(color = Color(0xFF4FB233))
""".trimIndent()

private fun iconRateCode(): String = """
    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }

    NativeRate {
        NativeXIcon(
            icon = cashIcon,
            size = 20.dp,
            tint = LocalContentColor.current,
        )
    }
""".trimIndent()

private fun allowHalfRateCode(): String = """
    NativeRate(allowHalf = true)
""".trimIndent()

private fun readonlyRateCode(): String = """
    NativeRate(
        readonly = true,
        defaultValue = 3f,
    )
""".trimIndent()

private fun clearableRateCode(): String = """
    NativeRate(
        clearable = true,
        allowHalf = true,
    )
""".trimIndent()
