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
import xyz.labmem.nativeui.components.NativeMessageItem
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
        subtitle = "没有把握的话不要给星星换颜色，那会是个灾难。",
    )

    DocIntroSection(
        summary = "本页按 naive-ui-ref/src/rate/demos/zhCN 的顺序整理：basic、size、color、icon、allow-half、readonly、clearable。",
        notes = listOf(
            "NativeRate 的默认激活色是 #FFCC33，对齐 Naive UI Rate light theme。",
            "size 默认跟随 NativeFormItem 的尺寸；不在表单内时使用 medium。",
            "Naive UI 的 number size 在 Compose 中用 NativeRateSize.Custom(dp) 表达。",
            "需要受控空值时使用 value = null 与 controlled = true，避免和非受控模式混淆。",
        ),
    )

    NativeSection(title = "演示", subtitle = "示例顺序与 Naive UI Rate 文档一致") {
        DocCardGrid {
            listOf(
                rateCard(
                    title = "基础用法",
                    description = "最基础的评分。",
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
                    description = "允许只激活一半图标。",
                    code = allowHalfRateCode(),
                ) {
                    NativeRate(allowHalf = true)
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
            DocApiRow("color", "Color?", "null", "已激活图标颜色；Naive UI 是 CSS color string，Compose 侧使用 Color"),
            DocApiRow("controlled", "Boolean", "false", "显式受控模式；用于表达 value = null 这种受控空值"),
            DocApiRow("count", "Int", "5", "图标个数"),
            DocApiRow("defaultValue", "Float?", "null", "默认已激活图标个数，对应 default-value"),
            DocApiRow("icon", "@Composable ((Int) -> Unit)?", "null", "自定义评分图标；也可以用尾随 lambda 写成 slot 形式"),
            DocApiRow("readonly", "Boolean", "false", "只读，交互失效"),
            DocApiRow("size", "NativeRateSize?", "null", "Small / Medium / Large / Custom(dp)；null 时跟随 FormItem 或 medium"),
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

    DocSummarySection(
        summary = "Rate 已按 Naive UI 的 7 个官方示例补齐示例代码和 API。组件层同步修正了受控 null、FormItem 校验触发、FormItem 尺寸继承和颜色过渡。",
        highlights = listOf(
            "已对齐：demo 顺序、默认颜色、small/medium/large 尺寸、半颗、只读、可清空、自定义图标、默认 StarIcon SVG。",
            "Compose 化差异：color 使用 Color，不是 CSS color string；number size 使用 NativeRateSize.Custom(dp)。",
            "仍不直接照搬：Naive UI 的 ConfigProvider 默认组件 props 属于 Web 全局配置机制，当前项目暂无对应全局组件 props 注入。",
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
    // 对齐 Naive UI: <n-rate />
    // 不传 value 时为非受控模式，组件内部维护当前评分。
    NativeRate()

    // 受控模式：
    var value by remember { mutableStateOf<Float?>(null) }
    NativeRate(
        value = value,
        controlled = true,
        onUpdateValue = { value = it },
    )
""".trimIndent()

private fun sizeRateCode(): String = """
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 对齐 Naive UI: size="small"
        NativeRate(size = NativeRateSize.Small)

        // 对齐 Naive UI: size="medium"
        NativeRate(size = NativeRateSize.Medium)

        // 对齐 Naive UI: size="large"
        NativeRate(size = NativeRateSize.Large)
    }
""".trimIndent()

private fun colorRateCode(): String = """
    // 对齐 Naive UI: <n-rate color="#4fb233" />
    // Compose 侧使用 Color，而不是 CSS color string。
    NativeRate(color = Color(0xFF4FB233))
""".trimIndent()

private fun iconRateCode(): String = """
    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }

    NativeRate { index ->
        // 默认 slot 会作为每一项的评分图标。
        // index 从 0 开始，可用于按位置切换图标。
        NativeXIcon(
            icon = cashIcon,
            size = 20.dp,
            tint = LocalContentColor.current,
        )
    }
""".trimIndent()

private fun allowHalfRateCode(): String = """
    // allowHalf = true 时，鼠标落在图标左半区会得到 n + 0.5。
    NativeRate(allowHalf = true)
""".trimIndent()

private fun readonlyRateCode(): String = """
    // 对齐 Naive UI: <n-rate readonly :default-value="3" />
    NativeRate(
        readonly = true,
        defaultValue = 3f,
    )
""".trimIndent()

private fun clearableRateCode(): String = """
    // clearable: 再次点击当前值对应图标时清空为 null。
    NativeRate(
        clearable = true,
        allowHalf = true,
    )
""".trimIndent()
