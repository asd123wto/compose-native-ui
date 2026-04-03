package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCheckbox
import xyz.labmem.nativeui.components.NativeCheckboxGroup
import xyz.labmem.nativeui.components.rememberNativeCheckboxController
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun CheckboxPageAdvanced() {
    val palette = NativeThemeDefaults.palette

    var basicChecked by remember { mutableStateOf(false) }
    var tinyChecked by remember { mutableStateOf(true) }
    var smallChecked by remember { mutableStateOf(false) }
    var mediumChecked by remember { mutableStateOf(true) }
    var largeChecked by remember { mutableStateOf(false) }
    var disabledChecked by remember { mutableStateOf(true) }
    var groupValues by remember { mutableStateOf(listOf<Any>("杭州", "成都")) }
    var groupMetaText by remember { mutableStateOf("暂无操作") }
    var gridValues by remember { mutableStateOf(listOf<Any>("杭州", "南京")) }
    var childValues by remember { mutableStateOf(listOf<Any>("西湖")) }
    var controlledChecked by remember { mutableStateOf<Any>("off") }
    var customValue by remember { mutableStateOf<Any>("night") }
    var eventText by remember { mutableStateOf("false") }
    val focusController = rememberNativeCheckboxController()
    var focusChecked by remember { mutableStateOf(false) }

    val allChildren = listOf("西湖", "灵隐", "钱塘江")
    val allChecked = childValues.size == allChildren.size
    val indeterminate = childValues.isNotEmpty() && !allChecked

    DocPageHeader(
        title = "复选框 Checkbox",
        subtitle = "在一组可选项中进行多选，支持不确定态、自定义值、分组约束与焦点控制。",
    )

    DocIntroSection(
        summary = "Checkbox 适合承载“多项可并存”的勾选交互。当前实现覆盖 Naive UI Checkbox 常用能力，并保持和现有组件统一的 API 风格。",
        notes = listOf(
            "单个 Checkbox 同时支持受控与非受控模式；默认值使用 defaultChecked。",
            "Group 支持 min / max 约束，并通过 meta 返回本次是勾选还是取消。",
            "支持 indeterminate（不确定态）和 checkedValue / uncheckedValue 自定义值模式。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "代码为当前卡片实现（省略 import）") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "最常见的受控勾选与禁用态。",
                    code = { """
                        var basicChecked by remember { mutableStateOf(false) }
                        NativeCheckbox(
                            checked = basicChecked,
                            onCheckedChange = { basicChecked = it },
                            label = "默认复选框"
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeCheckbox(
                            checked = basicChecked,
                            onCheckedChange = { basicChecked = it },
                            label = "默认复选框",
                        )
                        NativeCheckbox(
                            checked = disabledChecked,
                            disabled = true,
                            label = "禁用且选中",
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "支持 Tiny / Small / Medium / Large。",
                    code = { """
                        NativeCheckbox(size = NativeSize.Tiny, label = "Tiny")
                        NativeCheckbox(size = NativeSize.Small, label = "Small")
                        NativeCheckbox(size = NativeSize.Medium, label = "Medium")
                        NativeCheckbox(size = NativeSize.Large, label = "Large")
                    """.trimIndent() },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeCheckbox(checked = tinyChecked, onCheckedChange = { tinyChecked = it }, size = NativeSize.Tiny, label = "Tiny")
                        NativeCheckbox(checked = smallChecked, onCheckedChange = { smallChecked = it }, size = NativeSize.Small, label = "Small")
                        NativeCheckbox(checked = mediumChecked, onCheckedChange = { mediumChecked = it }, size = NativeSize.Medium, label = "Medium")
                        NativeCheckbox(checked = largeChecked, onCheckedChange = { largeChecked = it }, size = NativeSize.Large, label = "Large")
                    }
                },
                DocDemoCardSpec(
                    title = "分组与约束",
                    description = "min=1、max=3，超限项会自动不可点。",
                    code = { """
                        var groupValues by remember { mutableStateOf(listOf<Any>("杭州", "成都")) }
                        NativeCheckboxGroup(
                            value = groupValues,
                            min = 1,
                            max = 3,
                            onUpdateValue = { next, _ -> groupValues = next }
                        ) {
                            NativeCheckbox(value = "上海", label = "上海")
                            NativeCheckbox(value = "杭州", label = "杭州")
                            NativeCheckbox(value = "成都", label = "成都")
                            NativeCheckbox(value = "深圳", label = "深圳")
                        }
                    """.trimIndent() },
                ) {
                    NativeCheckboxGroup(
                        value = groupValues,
                        min = 1,
                        max = 3,
                        onUpdateValue = { next, meta ->
                            groupValues = next
                            groupMetaText = "${meta.actionType} -> ${meta.value}"
                        },
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NativeCheckbox(value = "上海", label = "上海")
                            NativeCheckbox(value = "杭州", label = "杭州")
                            NativeCheckbox(value = "成都", label = "成都")
                            NativeCheckbox(value = "深圳", label = "深圳")
                        }
                    }
                    Text(
                        text = "当前值：${groupValues.joinToString("、")}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "最近操作：$groupMetaText",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "栅格布局",
                    description = "按两列栅格排布分组复选框。",
                    code = { """
                        NativeCheckboxGroup(value = gridValues, onUpdateValue = { next, _ -> gridValues = next }) {
                            Row { NativeCheckbox(value = "上海", label = "上海"); NativeCheckbox(value = "杭州", label = "杭州") }
                            Row { NativeCheckbox(value = "南京", label = "南京"); NativeCheckbox(value = "苏州", label = "苏州") }
                        }
                    """.trimIndent() },
                ) {
                    NativeCheckboxGroup(
                        value = gridValues,
                        onUpdateValue = { next, _ -> gridValues = next },
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                NativeCheckbox(value = "上海", label = "上海", modifier = Modifier.weight(1f))
                                NativeCheckbox(value = "杭州", label = "杭州", modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                NativeCheckbox(value = "南京", label = "南京", modifier = Modifier.weight(1f))
                                NativeCheckbox(value = "苏州", label = "苏州", modifier = Modifier.weight(1f))
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "不确定态",
                    description = "常用于“全选”场景，父项展示 indeterminate。",
                    code = { """
                        val allChildren = listOf("西湖", "灵隐", "钱塘江")
                        val allChecked = childValues.size == allChildren.size
                        val indeterminate = childValues.isNotEmpty() && !allChecked

                        NativeCheckbox(
                            checked = allChecked,
                            indeterminate = indeterminate,
                            label = "全选"
                        )
                    """.trimIndent() },
                ) {
                    NativeCheckbox(
                        checked = allChecked,
                        indeterminate = indeterminate,
                        onCheckedChange = { next ->
                            childValues = if (next) allChildren else emptyList()
                        },
                        label = "全选",
                    )
                    NativeCheckboxGroup(
                        value = childValues,
                        onUpdateValue = { next, _ -> childValues = next },
                        modifier = Modifier.padding(start = 26.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            allChildren.forEach { place ->
                                NativeCheckbox(value = place, label = place)
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "受控模式",
                    description = "checked 与 onUpdateChecked 组合管理外部状态。",
                    code = { """
                        var controlledChecked by remember { mutableStateOf<Any>("off") }
                        NativeCheckbox(
                            checked = controlledChecked,
                            checkedValue = "on",
                            uncheckedValue = "off",
                            onUpdateChecked = { controlledChecked = it },
                            label = "受控值"
                        )
                    """.trimIndent() },
                ) {
                    NativeCheckbox(
                        checked = controlledChecked,
                        checkedValue = "on",
                        uncheckedValue = "off",
                        onUpdateChecked = { controlledChecked = it },
                        label = "受控值（on/off）",
                    )
                    Text(
                        text = "当前值：$controlledChecked",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "onCheckedChange + onUpdateChecked 同时返回。",
                    code = { """
                        NativeCheckbox(
                            checked = basicChecked,
                            onCheckedChange = { checked -> eventText = checked.toString() },
                            onUpdateChecked = { raw -> println(raw) },
                            label = "监听变化"
                        )
                    """.trimIndent() },
                ) {
                    NativeCheckbox(
                        checked = basicChecked,
                        onCheckedChange = { checked ->
                            basicChecked = checked
                            eventText = checked.toString()
                        },
                        onUpdateChecked = { raw ->
                            eventText = "$eventText / raw=$raw"
                        },
                        label = "监听变化",
                    )
                    Text(
                        text = "最近回调：$eventText",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "自定义值",
                    description = "checkedValue / uncheckedValue 可绑定业务值。",
                    code = { """
                        var customValue by remember { mutableStateOf<Any>("night") }
                        NativeCheckbox(
                            checked = customValue,
                            checkedValue = "day",
                            uncheckedValue = "night",
                            onUpdateChecked = { customValue = it },
                            label = "白天模式"
                        )
                    """.trimIndent() },
                ) {
                    NativeCheckbox(
                        checked = customValue,
                        checkedValue = "day",
                        uncheckedValue = "night",
                        onUpdateChecked = { customValue = it },
                        label = "白天模式",
                    )
                    Text(
                        text = "业务值：$customValue",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "焦点控制",
                    description = "通过 controller 手动 focus / blur。",
                    code = { """
                        val controller = rememberNativeCheckboxController()
                        NativeCheckbox(controller = controller, label = "可聚焦复选框")
                        controller.focus()
                        controller.blur()
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeCheckbox(
                            checked = focusChecked,
                            onCheckedChange = { focusChecked = it },
                            controller = focusController,
                            label = "可聚焦复选框",
                        )
                        NativeButton(
                            text = "聚焦",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { focusController.focus() },
                        )
                        NativeButton(
                            text = "失焦",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { focusController.blur() },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "自定义标签内容",
                    description = "content 插槽可完全自定义右侧文本。",
                    code = { """
                        NativeCheckbox(checked = true) {
                            Text(
                                text = "高优先级任务",
                                color = palette.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    """.trimIndent() },
                ) {
                    NativeCheckbox(
                        checked = true,
                        content = {
                            Text(
                                text = "高优先级任务",
                                color = palette.error,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                    )
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeCheckbox API",
        rows = listOf(
            DocApiRow("checked", "Any?", "null", "受控值；null 时使用内部状态"),
            DocApiRow("defaultChecked", "Any", "false", "非受控默认值"),
            DocApiRow("checkedValue", "Any", "true", "选中值"),
            DocApiRow("uncheckedValue", "Any", "false", "未选中值"),
            DocApiRow("value", "Any?", "null", "Group 模式下当前项的值"),
            DocApiRow("disabled", "Boolean", "false", "禁用状态"),
            DocApiRow("focusable", "Boolean", "true", "是否可被键盘聚焦"),
            DocApiRow("indeterminate", "Boolean", "false", "不确定态"),
            DocApiRow("label", "String?", "null", "文本标签"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Tiny/Small/Medium/Large）"),
            DocApiRow("controller", "NativeCheckboxController?", "null", "实例控制器"),
            DocApiRow("content", "@Composable (() -> Unit)?", "null", "标签内容插槽（优先于 label）"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateChecked", "((Any) -> Unit)?", "null", "对齐 Naive UI 命名的更新回调"),
            DocApiRow("onCheckedChange", "((Boolean) -> Unit)?", "null", "布尔态变化回调"),
        ),
    )

    DocApiSection(
        title = "NativeCheckboxGroup API",
        rows = listOf(
            DocApiRow("value", "List<Any>?", "null", "受控组选中值"),
            DocApiRow("defaultValue", "List<Any>", "emptyList()", "非受控默认组选中值"),
            DocApiRow("disabled", "Boolean", "false", "整组禁用"),
            DocApiRow("min", "Int?", "null", "最少选中数量约束"),
            DocApiRow("max", "Int?", "null", "最多选中数量约束"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
            DocApiRow("content", "@Composable () -> Unit", "-", "组内容"),
        ),
        eventRows = listOf(
            DocApiRow(
                "onUpdateValue",
                "((List<Any>, NativeCheckboxGroupMeta) -> Unit)?",
                "null",
                "组选中变化回调（含 actionType + value）",
            ),
        ),
    )

    DocApiSection(
        title = "辅助类型 API",
        rows = listOf(
            DocApiRow("NativeCheckboxController.focus()", "() -> Unit", "-", "聚焦当前复选框"),
            DocApiRow("NativeCheckboxController.blur()", "() -> Unit", "-", "取消焦点"),
            DocApiRow("NativeCheckboxGroupMeta.actionType", "NativeCheckboxGroupActionType", "-", "动作类型：Check / Uncheck"),
            DocApiRow("NativeCheckboxGroupMeta.value", "Any", "-", "本次变更的选项值"),
            DocApiRow("NativeCheckboxGroupActionType", "enum", "-", "Check / Uncheck"),
        ),
    )

    DocSummarySection(
        summary = "Checkbox 已按当前项目组件规范接入：主题 token、交互动画、完整示例与 API 文档同步到位。",
        highlights = listOf(
            "覆盖基础、尺寸、分组、栅格、不确定态、受控/非受控、自定义值、焦点控制。",
            "Group 的 min/max 约束与 meta 回调可直接支撑业务表单校验场景。",
            "接口命名延续 Naive UI 语义，同时保持与现有 Compose 组件一致的使用体验。",
        ),
    )
}
