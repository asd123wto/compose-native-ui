package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativexicons.NativeXIcon

@Composable
fun RatePageAdvanced() {
    val locale = NativeThemeDefaults.locale
    DocPageHeader(
        title = locale.demoMessage("demo.pages.rate.title", fallback = "评分 Rate"),
        subtitle = locale.demoMessage(
            "demo.pages.rate.subtitle",
            fallback = "没有把握的话不要给星星换颜色，那会是个灾难。",
        ),
    )

    DocSection(title = locale.demoMessage("demo.pages.rate.examples", fallback = "组件示例")) {
        DocCardGrid {
            listOf(
                rateCard("basic", basicRateCode()) {
                    NativeRate()
                },
                rateCard("size", sizeRateCode()) {
                    NativeSpace(size = 12.dp) {
                        NativeRate(size = NativeRateSize.Small)
                        NativeRate(size = NativeRateSize.Medium)
                        NativeRate(size = NativeRateSize.Large)
                        NativeRate(size = NativeRateSize.Custom(30.dp))
                    }
                },
                rateCard("color", colorRateCode()) {
                    NativeRate(color = Color(0xFF4FB233))
                },
                rateCard("icon", iconRateCode()) {
                    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }
                    NativeRate { _ ->
                        NativeXIcon(
                            icon = cashIcon,
                            size = 20.dp,
                            tint = LocalContentColor.current,
                        )
                    }
                },
                rateCard("allowHalf", allowHalfRateCode()) {
                    NativeRate(allowHalf = true)
                },
                rateCard("readonly", readonlyRateCode()) {
                    NativeRate(readonly = true, defaultValue = 3f)
                },
                rateCard("clearable", clearableRateCode()) {
                    NativeRate(clearable = true, allowHalf = true)
                },
                rateCard("controlled", controlledRateCode()) {
                    var value by remember { mutableStateOf<Float?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRate(
                            value = value,
                            controlled = true,
                            allowHalf = true,
                            clearable = true,
                            onUpdateValue = { value = it },
                        )
                        Text(
                            locale.demoMessage(
                                "demo.pages.rate.samples.currentValue",
                                args = mapOf("value" to (value?.toString() ?: "null")),
                                fallback = "当前值：${value ?: "null"}",
                            ),
                            color = NativeThemeDefaults.palette.textMuted,
                        )
                        NativeSpace(size = 8.dp) {
                            NativeButton(
                                text = locale.demoMessage("demo.pages.rate.samples.clear", fallback = "清空"),
                                size = NativeSize.Small,
                                onClick = { value = null },
                            )
                            NativeButton(
                                text = locale.demoMessage("demo.pages.rate.samples.setThreeHalf", fallback = "设为 3.5"),
                                size = NativeSize.Small,
                                onClick = { value = 3.5f },
                            )
                        }
                    }
                },
                rateCard("rtl", rtlRateCode()) {
                    var rtl by remember { mutableStateOf(true) }
                    var value by remember { mutableStateOf<Float?>(2.5f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Text(
                                locale.demoMessage("demo.pages.rate.samples.rtl", fallback = "RTL"),
                                color = NativeThemeDefaults.palette.textMuted,
                            )
                            NativeSwitch(value = rtl, onUpdateValue = { rtl = it == true })
                        }
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                        ) {
                            NativeRate(
                                value = value,
                                allowHalf = true,
                                onUpdateValue = { value = it },
                            )
                        }
                    }
                },
                rateCard("keyboard", keyboardRateCode()) {
                    var value by remember { mutableStateOf<Float?>(2.5f) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeRate(
                            value = value,
                            allowHalf = true,
                            onUpdateValue = { value = it },
                        )
                        Text(
                            locale.demoMessage(
                                "demo.pages.rate.samples.currentValue",
                                args = mapOf("value" to (value?.toString() ?: "null")),
                                fallback = "当前值：${value ?: "null"}",
                            ),
                            color = NativeThemeDefaults.palette.textMuted,
                        )
                    }
                },
            )
        }
    }

    DocApiSection(
        title = locale.demoMessage("demo.pages.rate.api.propsTitle", fallback = "NativeRate Props"),
        rows = listOf(
            ratePropRow(locale, "allowHalf", "Boolean", "false"),
            ratePropRow(locale, "count", "Int", "5"),
            ratePropRow(locale, "value", "Float?", "null"),
            ratePropRow(locale, "controlled", "Boolean", "false"),
            ratePropRow(locale, "defaultValue", "Float?", "null"),
            ratePropRow(locale, "readonly", "Boolean", "false"),
            ratePropRow(locale, "size", "NativeRateSize?", "null"),
            ratePropRow(locale, "clearable", "Boolean", "false"),
            ratePropRow(locale, "color", "Color?", "null"),
            ratePropRow(locale, "icon", "@Composable (Int) -> Unit", "null"),
            DocApiRow(
                "style",
                "NativeRateStyle",
                "NativeRateStyle()",
                "为 root/item/icon 提供实例级样式；item 与实际 icon 分开登记并公开 index、active 与 preview 状态。",
                descriptionKey = "demo.customization.api.rate.style",
            ),
            DocApiRow(
                "interactions",
                "NativeRateInteractions",
                "NativeRateInteractions()",
                "item/icon resolver 使用 index identity；评分更新或 clear 完成后，再派发命中 part 与 root。",
                descriptionKey = "demo.customization.api.rate.interactions",
            ),
            ratePropRow(locale, "modifier", "Modifier", "Modifier"),
        ),
        eventRows = listOf(
            rateEventRow(locale, "onClear", "(() -> Unit)?"),
            rateEventRow(locale, "onUpdateValue", "((Float?) -> Unit)?"),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.rate.api.typesTitle", fallback = "Size And Slot Types"),
        rows = listOf(
            rateTypeRow(locale, "size", "NativeRateSize", "sealed interface"),
            rateTypeRow(locale, "customSize", "NativeRateSize.Custom", "data class"),
            rateTypeRow(locale, "iconSlot", "icon(index)", "@Composable slot"),
        ),
    )

    DocApiSection(
        title = locale.demoMessage("demo.pages.rate.api.usageTitle", fallback = "State, Interaction, And Platforms"),
        rows = listOf(
            rateUsageRow(locale, "stateOwnership"),
            rateUsageRow(locale, "normalization"),
            rateUsageRow(locale, "clearable"),
            rateUsageRow(locale, "pointer"),
            rateUsageRow(locale, "keyboard"),
            rateUsageRow(locale, "semantics"),
            rateUsageRow(locale, "rtl"),
            rateUsageRow(locale, "form"),
            rateUsageRow(locale, "platform"),
            rateUsageRow(locale, "performance"),
        ),
    )
}

@Composable
private fun rateCard(
    id: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    return DocDemoCardSpec(
        title = locale.demoMessage(
            "demo.pages.rate.demos.$id.title",
            fallback = rateDemoTitleFallback(id),
        ),
        description = locale.demoMessage(
            "demo.pages.rate.demos.$id.description",
            fallback = rateDemoDescriptionFallback(id),
        ),
        code = code,
        content = content,
    )
}

private fun ratePropRow(locale: NativeLocale, key: String, type: String, defaultValue: String): DocApiRow = DocApiRow(
    key,
    type,
    defaultValue,
    locale.demoMessage("demo.pages.rate.api.props.$key", fallback = ratePropFallback(key)),
)

private fun rateEventRow(locale: NativeLocale, key: String, type: String): DocApiRow = DocApiRow(
    key,
    type,
    "null",
    locale.demoMessage("demo.pages.rate.api.events.$key", fallback = rateEventFallback(key)),
)

private fun rateTypeRow(locale: NativeLocale, key: String, name: String, type: String): DocApiRow = DocApiRow(
    name,
    type,
    "-",
    locale.demoMessage("demo.pages.rate.api.types.$key", fallback = rateTypeFallback(key)),
)

private fun rateUsageRow(locale: NativeLocale, key: String): DocApiRow = DocApiRow(
    key,
    "-",
    "-",
    locale.demoMessage("demo.pages.rate.api.usage.$key", fallback = rateUsageFallback(key)),
)

private fun rateDemoTitleFallback(id: String): String = when (id) {
    "basic" -> "基础用法"
    "size" -> "尺寸"
    "color" -> "颜色"
    "icon" -> "图标"
    "allowHalf" -> "允许半颗"
    "readonly" -> "只读"
    "clearable" -> "可清空"
    "controlled" -> "受控空值"
    "rtl" -> "RTL 半颗"
    "keyboard" -> "键盘与无障碍"
    else -> id
}

private fun rateDemoDescriptionFallback(id: String): String = when (id) {
    "basic" -> "默认是 5 个图标、非受控空值。"
    "size" -> "Small、Medium、Large 以及安全的 Custom(dp) 尺寸。"
    "color" -> "color 覆盖激活图标颜色。"
    "icon" -> "icon slot 接收从 0 开始的 index，并继承 LocalContentColor。"
    "allowHalf" -> "allowHalf 将指针和键盘步长切换为 0.5。"
    "readonly" -> "只读状态保留值和进度语义，但拒绝指针、键盘与 setProgress 更新。"
    "clearable" -> "点击当前值对应的完整或半颗图标时触发 onClear，并提议 null。"
    "controlled" -> "controlled=true 可以把 value=null 表达为受控空值；外部必须回写 onUpdateValue。"
    "rtl" -> "RTL 中半颗位于每个图标的逻辑起始侧，也就是物理右半边；左右方向键同步反转。"
    "keyboard" -> "焦点位于评分行时，方向键按 1 或 0.5 步进，Home/End 跳到边界。"
    else -> ""
}

private fun ratePropFallback(key: String): String = when (key) {
    "allowHalf" -> "允许选择和显示半个图标；指针、键盘和 semantics 步长均为 0.5。"
    "count" -> "最大评分和图标数量；负数按 0 处理。"
    "value" -> "非 null 时自动受控；会过滤非有限数并限制在 0..count。"
    "controlled" -> "显式受控开关，用于表达 value=null 的受控空值。"
    "defaultValue" -> "仅初始化非受控状态一次；配置变化归一化当前值，不重放默认值。"
    "readonly" -> "保留显示、焦点与只读进度语义，但不安装更新动作。"
    "size" -> "继承 FormItem 或 Rate 全局默认，最终为 Medium；Custom 必须是有限正数。"
    "clearable" -> "点击当前合并值对应图标时调用 onClear，再通过 onUpdateValue(null) 提议清空。"
    "color" -> "激活图标颜色；null 使用 Rate 主题 token。"
    "icon" -> "自定义图标 slot，index 从 0 开始；应读取 LocalContentColor。"
    "modifier" -> "应用到完整评分行及其焦点/进度语义。"
    else -> key
}

private fun rateEventFallback(key: String): String = when (key) {
    "onClear" -> "clearable 命中当前值时先触发。"
    "onUpdateValue" -> "普通选择传出 Float，清空传出 null；受控模式必须由外部决定是否回写。"
    else -> key
}

private fun rateTypeFallback(key: String): String = when (key) {
    "size" -> "Small、Medium、Large、Custom。"
    "customSize" -> "自定义 Dp；非有限、0 或负数回退 Medium token。"
    "iconSlot" -> "每个完整图标组合一次；半激活图标为底图加逻辑起始半边覆盖层。"
    else -> key
}

private fun rateUsageFallback(key: String): String = when (key) {
    "stateOwnership" -> "value 非 null 自动受控；controlled=true + value=null 是受控空值；否则 defaultValue 只初始化一次。受控父级拒绝更新时不会留下乐观显示。"
    "normalization" -> "非有限值按空值处理，值限制在 0..count；显示按 1 或 0.5 的可表达粒度向下对齐，用户更新始终产生可选择的离散值。"
    "clearable" -> "只比较当前合并值，不比较上一次提议值；因此受控父级拒绝选择后，再次点击不会被误判为清空。"
    "pointer" -> "鼠标 hover 提供预览，触摸按压提供短暂预览；触摸提交后立即回到真实合并值。"
    "keyboard" -> "Up 增、Down 减；Left/Right 服从布局方向；Home 为 0，End 为 count。readonly 不处理按键。"
    "semantics" -> "根节点暴露 ProgressBarRangeInfo、格式化 stateDescription 和可编辑时的 setProgress；步数与 allowHalf 一致。"
    "rtl" -> "Row 顺序、半颗命中、半边裁剪和左右方向键共享逻辑方向；RTL 的半颗覆盖物理右半边。"
    "form" -> "size 可继承 FormItem；每次正常选择或清空都会触发 Form change/input。"
    "platform" -> "Desktop、Android、Web/Wasm 共享状态、键盘和 semantics；只有支持鼠标 hover 的平台安装 hover 监听。"
    "performance" -> "每颗图标独立持有颜色、半颗透明度和缩放动画；完整激活只组合一份图标，稳定 pointerInput 不因值变化重启。count 很大时仍会线性增加组合与布局成本。"
    else -> key
}

private fun basicRateCode(): String = """
    NativeRate()
""".trimIndent()

private fun sizeRateCode(): String = """
    NativeSpace(size = 12.dp) {
        NativeRate(size = NativeRateSize.Small)
        NativeRate(size = NativeRateSize.Medium)
        NativeRate(size = NativeRateSize.Large)
        NativeRate(size = NativeRateSize.Custom(30.dp))
    }
""".trimIndent()

private fun colorRateCode(): String = """
    NativeRate(color = Color(0xFF4FB233))
""".trimIndent()

private fun iconRateCode(): String = """
    val cashIcon = remember { requireDemoXIcon("ionicons5:CashOutline") }

    NativeRate { _ ->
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
        onClear = { log("cleared") },
        onUpdateValue = { value -> log("value = ${'$'}value") },
    )
""".trimIndent()

private fun controlledRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(null) }

    NativeRate(
        value = value,
        controlled = true,
        allowHalf = true,
        clearable = true,
        onUpdateValue = { value = it },
    )
""".trimIndent()

private fun rtlRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(2.5f) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NativeRate(
            value = value,
            allowHalf = true,
            onUpdateValue = { value = it },
        )
    }
""".trimIndent()

private fun keyboardRateCode(): String = """
    var value by remember { mutableStateOf<Float?>(2.5f) }

    NativeRate(
        value = value,
        allowHalf = true,
        onUpdateValue = { value = it },
    )
""".trimIndent()
