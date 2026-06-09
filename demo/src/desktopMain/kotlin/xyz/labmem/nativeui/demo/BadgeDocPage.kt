package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.components.NativeAvatar
import xyz.labmem.nativeui.components.NativeBadge
import xyz.labmem.nativeui.components.NativeBadgeType
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonGroup
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSpaceAlign
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private fun badgeDemoTitleKey(id: String): String = "demo.badge.demos.$id.title"

private fun badgeDemoDescriptionKey(id: String): String = "demo.badge.demos.$id.description"

private fun badgeApiSectionKey(id: String): String = "demo.badge.apiSections.$id"

private fun badgeApiRow(
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.badge.api.$section.$key",
)

@Composable
fun BadgePageAdvanced() {
    DocPageHeader(
        title = "标记 Badge",
        subtitle = "显示数量、状态点或自定义角标。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                badgeCard("basic", "基础用法", "", badgeBasicCode()) { BadgeBasicDemo() },
                badgeCard("type", "类型", "标记有 default、error、info、success、warning 类型。", badgeTypeCode()) { BadgeTypeDemo() },
                badgeCard("processing", "处理中", "设定 processing 来表明正在处理。", badgeProcessingCode()) { BadgeProcessingDemo() },
                badgeCard("showZero", "显示 0", "设定 showZero 来显示 0。", badgeShowZeroCode()) { BadgeShowZeroDemo() },
                badgeCard("overflow", "溢出", "设定 max 来处理溢出情况。", badgeOverflowCode()) { BadgeOverflowDemo() },
                badgeCard("manual", "受控显示", "", badgeManualCode()) { BadgeManualDemo() },
                badgeCard("customContent", "自定义内容", "在里面插入一些自定义内容。", badgeCustomContentCode()) { BadgeCustomContentDemo() },
                badgeCard("color", "自定义颜色", "", badgeColorCode()) { BadgeColorDemo() },
                badgeCard("raw", "直接使用", "", badgeRawCode()) { BadgeRawDemo() },
                badgeCard("offset", "自定义位置偏移", "", badgeOffsetCode()) { BadgeOffsetDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeBadge Props",
        titleKey = badgeApiSectionKey("props"),
        rows = listOf(
            badgeApiRow("props", "value", "value", "Any?", "null", "标记数量或文本；支持 Number / String。"),
            badgeApiRow("props", "max", "max", "Int?", "null", "数值大于 max 时显示为 max+。"),
            badgeApiRow("props", "dot", "dot", "Boolean", "false", "是否显示为 8dp 状态点。"),
            badgeApiRow("props", "type", "type", "NativeBadgeType", "Default", "Default / Error / Info / Success / Warning。"),
            badgeApiRow("props", "show", "show", "Boolean", "true", "受控显示；为 false 时隐藏角标。"),
            badgeApiRow("props", "showZero", "showZero", "Boolean", "false", "value 为 0 时是否显示。"),
            badgeApiRow("props", "processing", "processing", "Boolean", "false", "显示循环扩散波纹。"),
            badgeApiRow("props", "color", "color", "Color?", "null", "自定义标记颜色；Compose 使用 Color 而不是 CSS 字符串。"),
            badgeApiRow("props", "offset", "offset", "DpOffset?", "null", "在默认位置基础上的 x / y 偏移。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = badgeApiSectionKey("usage"),
        rows = listOf(
            badgeApiRow("usage", "content", "content", "@Composable () -> Unit", "null", "默认 slot，通常放 Avatar、Button、Icon 等被标记内容；为空时以 raw/as-is 模式直接显示徽标。"),
            badgeApiRow("usage", "valueContent", "valueContent", "@Composable () -> Unit", "null", "自定义徽标内部内容，对应 Naive 的 value slot。"),
            badgeApiRow("usage", "tokens", "NativeComponentThemeOverrides.badge", "((NativeBadgeTokens) -> NativeBadgeTokens)?", "null", "可覆盖默认颜色、字号、高度、dot 尺寸、圆角和 processing 波纹扩散距离。"),
            badgeApiRow("usage", "dom", "DOM-only attrs", "-", "-", "Naive 的 title/class/style 和 CSS 字符串颜色是 Web 语义；Compose 侧用 modifier、Color 和 DpOffset 表达。"),
            badgeApiRow("usage", "methods", "Methods", "-", "-", "Badge 没有 controller 或命令式方法，显示状态由 show/value 控制。"),
        ),
    )
}

@Composable
private fun BadgeBasicDemo() {
    var value by remember { mutableIntStateOf(5) }
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(value = value, max = 15) { BadgeAvatar() }
        NativeBadge(value = value, dot = true) { BadgeAvatar() }
        BadgeValueButtons(value = value, onChange = { value = it.coerceIn(0, 16) })
    }
}

@Composable
private fun BadgeTypeDemo() {
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(dot = true) { BadgeAvatar() }
        NativeBadge(dot = true, type = NativeBadgeType.Error) { BadgeAvatar() }
        NativeBadge(dot = true, type = NativeBadgeType.Info) { BadgeAvatar() }
        NativeBadge(dot = true, type = NativeBadgeType.Success) { BadgeAvatar() }
        NativeBadge(dot = true, type = NativeBadgeType.Warning) { BadgeAvatar() }
    }
}

@Composable
private fun BadgeProcessingDemo() {
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(dot = true, processing = true) { BadgeAvatar() }
        NativeBadge(value = 20, processing = true) { BadgeAvatar() }
        NativeBadge(dot = true, type = NativeBadgeType.Info, processing = true) { BadgeAvatar() }
    }
}

@Composable
private fun BadgeShowZeroDemo() {
    var value by remember { mutableIntStateOf(0) }
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(value = value) { BadgeAvatar() }
        NativeBadge(value = value, showZero = true) { BadgeAvatar() }
        BadgeValueButtons(value = value, onChange = { value = it.coerceIn(0, 16) })
    }
}

@Composable
private fun BadgeOverflowDemo() {
    var value by remember { mutableIntStateOf(101) }
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(value = value, showZero = true) { BadgeAvatar() }
        NativeBadge(value = value, max = 99) { BadgeAvatar() }
        NativeBadge(value = value, showZero = true, max = 100) { BadgeAvatar() }
        NativeBadge(value = value, showZero = true, max = 10) { BadgeAvatar() }
        BadgeValueButtons(value = value, onChange = { value = it.coerceIn(0, 120) })
    }
}

@Composable
private fun BadgeManualDemo() {
    var value by remember { mutableIntStateOf(5) }
    var show by remember { mutableStateOf(true) }
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(value = value, max = 15, show = show) { BadgeAvatar() }
        NativeBadge(value = value, dot = true, show = show) { BadgeAvatar() }
        BadgeValueButtons(value = value, onChange = { value = it.coerceIn(0, 16) })
        NativeSwitch(value = show, onValueChange = { show = it == true })
    }
}

@Composable
private fun BadgeCustomContentDemo() {
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(value = NativeThemeDefaults.locale.demoMessage("demo.badge.samples.new", fallback = "新")) { BadgeAvatar() }
        NativeBadge(value = NativeThemeDefaults.locale.demoMessage("demo.badge.samples.hot", fallback = "火")) { BadgeAvatar() }
        NativeBadge(
            processing = true,
            valueContent = { DemoXIcon("ionicons5:LockClosedOutline", size = 12.dp) },
        ) {
            BadgeAvatar()
        }
    }
}

@Composable
private fun BadgeColorDemo() {
    NativeBadge(value = 15, color = Color.Gray) {
        BadgeAvatar()
    }
}

@Composable
private fun BadgeRawDemo() {
    var value by remember { mutableIntStateOf(5) }
    NativeSpace(size = 24.dp, align = NativeSpaceAlign.Center) {
        NativeBadge(value = value, max = 15)
        NativeBadge(value = value, dot = true)
        BadgeValueButtons(value = value, onChange = { value = it.coerceIn(0, 16) })
    }
}

@Composable
private fun BadgeOffsetDemo() {
    NativeBadge(value = 5, max = 15, offset = DpOffset(x = (-17).dp, y = 17.dp)) {
        BadgeAvatar()
    }
}

@Composable
private fun BadgeAvatar() {
    NativeAvatar(text = "")
}

@Composable
private fun BadgeValueButtons(
    value: Int,
    onChange: (Int) -> Unit,
) {
    NativeButtonGroup {
        NativeButton(
            text = "",
            icon = { DemoXIcon("ionicons5:Add", size = 18.dp) },
            onClick = { onChange(value + 1) },
        )
        NativeButton(
            text = "",
            icon = { DemoXIcon("ionicons5:Remove", size = 18.dp) },
            onClick = { onChange(value - 1) },
        )
    }
}

private fun badgeCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = badgeDemoTitleKey(id),
    descriptionKey = badgeDemoDescriptionKey(id),
    content = content,
)

private fun badgeBasicCode(): String = """
var value by remember { mutableIntStateOf(5) }

// 默认 slot 放被标记的目标组件。
NativeBadge(value = value, max = 15) {
    NativeAvatar(text = "")
}
NativeBadge(value = value, dot = true) {
    NativeAvatar(text = "")
}
NativeButtonGroup {
    NativeButton(text = "", icon = { DemoXIcon("ionicons5:Add", size = 18.dp) }) {
        value = minOf(16, value + 1)
    }
    NativeButton(text = "", icon = { DemoXIcon("ionicons5:Remove", size = 18.dp) }) {
        value = maxOf(0, value - 1)
    }
}
""".trimIndent()

private fun badgeTypeCode(): String = """
NativeBadge(dot = true) { NativeAvatar(text = "") }
NativeBadge(dot = true, type = NativeBadgeType.Error) { NativeAvatar(text = "") }
NativeBadge(dot = true, type = NativeBadgeType.Info) { NativeAvatar(text = "") }
NativeBadge(dot = true, type = NativeBadgeType.Success) { NativeAvatar(text = "") }
NativeBadge(dot = true, type = NativeBadgeType.Warning) { NativeAvatar(text = "") }
""".trimIndent()

private fun badgeProcessingCode(): String = """
NativeBadge(dot = true, processing = true) {
    NativeAvatar(text = "")
}
NativeBadge(value = 20, processing = true) {
    NativeAvatar(text = "")
}
""".trimIndent()

private fun badgeShowZeroCode(): String = """
// showZero 默认为 false，所以 value = 0 时默认隐藏。
NativeBadge(value = 0) {
    NativeAvatar(text = "")
}
// 显式设置 showZero 后显示数字 0。
NativeBadge(value = 0, showZero = true) {
    NativeAvatar(text = "")
}
""".trimIndent()

private fun badgeOverflowCode(): String = """
// max 只影响能解析为数字的 value。
NativeBadge(value = 101, showZero = true) { NativeAvatar(text = "") }
NativeBadge(value = 101, max = 99) { NativeAvatar(text = "") }
NativeBadge(value = 101, showZero = true, max = 100) { NativeAvatar(text = "") }
NativeBadge(value = 101, showZero = true, max = 10) { NativeAvatar(text = "") }
""".trimIndent()

private fun badgeManualCode(): String = """
var show by remember { mutableStateOf(true) }

NativeBadge(value = 5, max = 15, show = show) {
    NativeAvatar(text = "")
}
NativeBadge(value = 5, dot = true, show = show) {
    NativeAvatar(text = "")
}
NativeSwitch(value = show, onValueChange = { show = it == true })
""".trimIndent()

private fun badgeCustomContentCode(): String = """
NativeBadge(value = "新") {
    NativeAvatar(text = "")
}

// valueContent 对应 Naive 的 value slot。
NativeBadge(
    processing = true,
    valueContent = { DemoXIcon("ionicons5:LockClosedOutline", size = 12.dp) },
) {
    NativeAvatar(text = "")
}
""".trimIndent()

private fun badgeColorCode(): String = """
// Compose 使用 Color，而不是 CSS 颜色字符串。
NativeBadge(value = 15, color = Color.Gray) {
    NativeAvatar(text = "")
}
""".trimIndent()

private fun badgeRawCode(): String = """
// 没有默认 slot 时，Badge 本身会原地渲染。
NativeBadge(value = 5, max = 15)
NativeBadge(value = 5, dot = true)
""".trimIndent()

private fun badgeOffsetCode(): String = """
// Compose 使用 DpOffset，而不是 Naive 的 string/number 数组。
NativeBadge(
    value = 5,
    max = 15,
    offset = DpOffset(x = (-17).dp, y = 17.dp),
) {
    NativeAvatar(text = "")
}
""".trimIndent()
