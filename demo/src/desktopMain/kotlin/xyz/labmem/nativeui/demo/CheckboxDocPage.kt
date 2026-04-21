package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeCheckbox
import xyz.labmem.nativeui.components.NativeCheckboxController
import xyz.labmem.nativeui.components.NativeCheckboxGroup
import xyz.labmem.nativeui.components.NativeGrid
import xyz.labmem.nativeui.components.NativeGridItem
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeSwitchSize
import xyz.labmem.nativeui.components.rememberNativeCheckboxController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import androidx.compose.material3.Text

@Composable
fun CheckboxPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    var basicValue by remember { mutableStateOf(false) }
    var basicDisabled by remember { mutableStateOf(true) }

    var smallSizeChecked by remember { mutableStateOf(false) }
    var mediumSizeChecked by remember { mutableStateOf(false) }
    var largeSizeChecked by remember { mutableStateOf(false) }

    var groupCities by remember { mutableStateOf<List<Any>?>(null) }
    var eventChecked by remember { mutableStateOf(false) }
    var eventCities by remember { mutableStateOf<List<Any>?>(null) }

    var indeterminateChecked by remember { mutableStateOf(false) }
    var indeterminate by remember { mutableStateOf(false) }

    var controlledValue by remember { mutableStateOf(false) }
    var customValue by remember { mutableStateOf<Any>("周末支持一个") }

    val focusController = rememberNativeCheckboxController()
    var focusNonce by remember { mutableIntStateOf(0) }

    var rtlValue by remember { mutableStateOf(false) }
    var rtlEnabled by remember { mutableStateOf(false) }

    DocPageHeader(
        title = "复选框 Checkbox",
        subtitle = "在一组选项中进行多选，文档页按 Naive UI checkbox 的 zhCN demo 顺序组织，并补齐卡片说明、示例代码和 API。",
    )

    DocIntroSection(
        summary = "NativeCheckbox 对齐了 Naive UI Checkbox 的主线交互：基础勾选、分组、栅格、部分选中、受控状态、自定义值以及手动 focus / blur。",
        notes = listOf(
            "文档页主示例严格按 Naive UI demo 顺序组织：basic、size、group、grid、indeterminate、controlled、event、customize-value、focus、rtl-debug。",
            "组件额外支持 Tiny 尺寸、Group 的 min / max 约束和 content 插槽，这些属于当前项目扩展能力，不放进 Naive UI 主线 demo 卡片里。",
            "事件型示例统一接入项目里的消息组件，不再用临时文本替代反馈。",
        ),
    )

    LaunchedEffect(focusNonce) {
        if (focusNonce == 0) return@LaunchedEffect
        delay(1000)
        focusController.blur()
    }

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI checkbox zhCN demo") {
        DocCardGrid {
            listOf(
                checkboxCard(
                    title = "基础用法",
                    description = "最基础的复选框用法，同时包含无标签模式和禁用状态切换。",
                    code = {
                        """
                        var value by remember { mutableStateOf(false) }
                        var disabled by remember { mutableStateOf(true) }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NativeCheckbox(
                                checked = value,
                                onCheckedChange = { value = it },
                                label = "复选框",
                            )
                            NativeCheckbox(
                                checked = value,
                                onCheckedChange = { value = it },
                            )
                            NativeCheckbox(
                                checked = value,
                                onCheckedChange = { value = it },
                                disabled = disabled,
                                label = "复选框",
                            )
                            NativeButton(text = "禁用", onClick = { disabled = !disabled })
                        }
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeCheckbox(
                            checked = basicValue,
                            onCheckedChange = { basicValue = it },
                            label = "复选框",
                        )
                        NativeCheckbox(
                            checked = basicValue,
                            onCheckedChange = { basicValue = it },
                        )
                        NativeCheckbox(
                            checked = basicValue,
                            onCheckedChange = { basicValue = it },
                            disabled = basicDisabled,
                            label = "复选框",
                        )
                        NativeButton(
                            text = "禁用",
                            size = NativeSize.Small,
                            onClick = { basicDisabled = !basicDisabled },
                        )
                    }
                },
                checkboxCard(
                    title = "尺寸",
                    description = "支持 small、medium、large 三种尺寸。",
                    code = {
                        """
                        NativeCheckbox(label = "小", size = NativeSize.Small)
                        NativeCheckbox(label = "中", size = NativeSize.Medium)
                        NativeCheckbox(label = "大", size = NativeSize.Large)
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeCheckbox(
                            checked = smallSizeChecked,
                            onCheckedChange = { smallSizeChecked = it },
                            size = NativeSize.Small,
                            label = "小",
                        )
                        NativeCheckbox(
                            checked = mediumSizeChecked,
                            onCheckedChange = { mediumSizeChecked = it },
                            size = NativeSize.Medium,
                            label = "中",
                        )
                        NativeCheckbox(
                            checked = largeSizeChecked,
                            onCheckedChange = { largeSizeChecked = it },
                            size = NativeSize.Large,
                            label = "大",
                        )
                    }
                },
                checkboxCard(
                    title = "选项组",
                    description = "复选框可以和 Checkbox Group 一起使用。",
                    code = {
                        """
                        var cities by remember { mutableStateOf<List<Any>?>(null) }

                        NativeCheckboxGroup(
                            value = cities,
                            onUpdateValue = { next, _ -> cities = next },
                        ) {
                            DocDemoRow(spacing = 16.dp) {
                                NativeCheckbox(value = "Beijing", label = "北京")
                                NativeCheckbox(value = "Shanghai", label = "上海")
                                NativeCheckbox(value = "Guangzhou", label = "广州")
                                NativeCheckbox(value = "Shenzhen", label = "深圳")
                            }
                        }
                        """.trimIndent()
                    },
                ) {
                    NativeCheckboxGroup(
                        value = groupCities,
                        onUpdateValue = { next, _ -> groupCities = next },
                    ) {
                        DocDemoRow(spacing = 16.dp) {
                            NativeCheckbox(value = "Beijing", label = "北京")
                            NativeCheckbox(value = "Shanghai", label = "上海")
                            NativeCheckbox(value = "Guangzhou", label = "广州")
                            NativeCheckbox(value = "Shenzhen", label = "深圳")
                        }
                    }
                },
                checkboxCard(
                    title = "栅格",
                    description = "和栅格一起使用。",
                    code = {
                        """
                        NativeCheckboxGroup {
                            NativeGrid(cols = 2, yGap = 8.dp) {
                                NativeGridItem { NativeCheckbox(value = "Pushes Open", label = "推开") }
                                NativeGridItem { NativeCheckbox(value = "The Window", label = "窗户") }
                                NativeGridItem { NativeCheckbox(value = "And Raises", label = "举起") }
                                NativeGridItem { NativeCheckbox(value = "The Spyglass", label = "望远镜") }
                            }
                        }
                        """.trimIndent()
                    },
                ) {
                    NativeCheckboxGroup {
                        NativeGrid(cols = 2, yGap = 8.dp) {
                            NativeGridItem { NativeCheckbox(value = "Pushes Open", label = "推开") }
                            NativeGridItem { NativeCheckbox(value = "The Window", label = "窗户") }
                            NativeGridItem { NativeCheckbox(value = "And Raises", label = "举起") }
                            NativeGridItem { NativeCheckbox(value = "The Spyglass", label = "望远镜") }
                        }
                    }
                },
                checkboxCard(
                    title = "部分选中",
                    description = "通过 indeterminate 表示部分选中状态。",
                    code = {
                        """
                        var checked by remember { mutableStateOf(false) }
                        var indeterminate by remember { mutableStateOf(false) }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NativeCheckbox(
                                checked = checked,
                                indeterminate = indeterminate,
                                onCheckedChange = { checked = it },
                                label = "复选框",
                            )
                            NativeCheckbox(
                                checked = checked,
                                indeterminate = indeterminate,
                                onCheckedChange = { checked = it },
                            )
                            NativeCheckbox(
                                checked = checked,
                                indeterminate = indeterminate,
                                disabled = true,
                            )
                        }
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeCheckbox(
                            checked = indeterminateChecked,
                            indeterminate = indeterminate,
                            onCheckedChange = { indeterminateChecked = it },
                            label = "复选框",
                        )
                        NativeCheckbox(
                            checked = indeterminateChecked,
                            indeterminate = indeterminate,
                            onCheckedChange = { indeterminateChecked = it },
                        )
                        NativeCheckbox(
                            checked = indeterminateChecked,
                            indeterminate = indeterminate,
                            disabled = true,
                        )
                        NativeSwitch(
                            value = indeterminateChecked,
                            onValueChange = { indeterminateChecked = it as Boolean },
                            size = NativeSwitchSize.Small,
                            checkedContent = { Text("选中") },
                            uncheckedContent = { Text("没选中") },
                        )
                        NativeSwitch(
                            value = indeterminate,
                            onValueChange = { indeterminate = it as Boolean },
                            size = NativeSwitchSize.Small,
                            checkedContent = { Text("部分选中") },
                            uncheckedContent = { Text("非部分选中") },
                        )
                    }
                },
                checkboxCard(
                    title = "受控状态",
                    description = "通过外部状态完全控制 Checkbox 的勾选结果。",
                    code = {
                        """
                        var value by remember { mutableStateOf(false) }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NativeCheckbox(checked = value, label = "复选框")
                            NativeSwitch(value = value, onValueChange = { value = it as Boolean })
                        }
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeCheckbox(checked = controlledValue, label = "复选框")
                        NativeSwitch(
                            value = controlledValue,
                            onValueChange = { controlledValue = it as Boolean },
                        )
                    }
                },
                checkboxCard(
                    title = "事件",
                    description = "演示单个 Checkbox 的 update:checked 和 Checkbox Group 的 update:value 事件。",
                    code = {
                        """
                        NativeCheckbox(
                            checked = checked,
                            label = "事件",
                            onCheckedChange = { checked = it },
                        )

                        NativeCheckboxGroup(
                            value = cities,
                            onUpdateValue = { next, _ -> cities = next },
                        ) {
                            NativeCheckbox(value = "Beijing", label = "北京")
                            NativeCheckbox(value = "Shanghai", label = "上海")
                            NativeCheckbox(value = "Guangzhou", label = "广州")
                            NativeCheckbox(value = "Shenzhen", label = "深圳")
                        }
                        """.trimIndent()
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NativeCheckbox(
                            checked = eventChecked,
                            label = "事件",
                            onCheckedChange = {
                                eventChecked = it
                                pushCheckboxMessage(onPushMessage, it.toString())
                            },
                        )
                        NativeCheckboxGroup(
                            value = eventCities,
                            onUpdateValue = { next, _ ->
                                eventCities = next
                                pushCheckboxMessage(onPushMessage, next.toString())
                            },
                        ) {
                            DocDemoRow {
                                NativeCheckbox(value = "Beijing", label = "北京")
                                NativeCheckbox(value = "Shanghai", label = "上海")
                                NativeCheckbox(value = "Guangzhou", label = "广州")
                                NativeCheckbox(value = "Shenzhen", label = "深圳")
                            }
                        }
                    }
                },
                checkboxCard(
                    title = "自定义选中的值",
                    description = "使用 checked-value 和 unchecked-value 指定选中时的业务值。",
                    code = {
                        """
                        NativeCheckbox(
                            checked = value,
                            checkedValue = "周末加班",
                            uncheckedValue = "周末支持一个",
                            onUpdateChecked = { value = it },
                        ) {
                            Text("抉择时刻")
                        }
                        """.trimIndent()
                    },
                ) {
                    NativeCheckbox(
                        checked = customValue,
                        checkedValue = "周末加班",
                        uncheckedValue = "周末支持一个",
                        onUpdateChecked = {
                            customValue = it
                            pushCheckboxMessage(onPushMessage, it.toString())
                        },
                    ) {
                        Text(
                            text = "抉择时刻",
                            color = NativeThemeDefaults.palette.text,
                            fontSize = 14.sp,
                        )
                    }
                },
                checkboxCard(
                    title = "手动 focus & blur",
                    description = "通过实例方法手动让 Checkbox 聚焦，并在一秒后失焦。",
                    code = {
                        """
                        val controller = rememberNativeCheckboxController()

                        NativeButton(
                            text = "聚焦，一秒后失效",
                            onClick = {
                                controller.focus()
                            },
                        )
                        NativeCheckbox(controller = controller)
                        """.trimIndent()
                    },
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = "聚焦，一秒后失效",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                focusController.focus()
                                focusNonce += 1
                            },
                        )
                        NativeCheckbox(controller = focusController)
                    }
                },
                checkboxCard(
                    title = "Rtl Debug",
                    description = "用于检查 RTL 布局下的排列和焦点表现。",
                    code = {
                        """
                        var rtlEnabled by remember { mutableStateOf(false) }

                        Column {
                            Row {
                                NativeSwitch(
                                    value = rtlEnabled,
                                    onValueChange = { rtlEnabled = it as Boolean },
                                )
                                Text("Rtl")
                            }
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
                            ) {
                                NativeCheckbox(checked = value, onCheckedChange = { value = it }) {
                                    Text("复选框")
                                }
                            }
                        }
                        """.trimIndent()
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DocDemoRow {
                            NativeSwitch(
                                value = rtlEnabled,
                                onValueChange = { rtlEnabled = it as Boolean },
                                size = NativeSwitchSize.Small,
                            )
                            Text(
                                text = "Rtl",
                                color = NativeThemeDefaults.palette.text,
                                fontSize = 14.sp,
                            )
                        }
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (rtlEnabled) LayoutDirection.Rtl else LayoutDirection.Ltr,
                        ) {
                            Row {
                                NativeCheckbox(
                                    checked = rtlValue,
                                    onCheckedChange = { rtlValue = it },
                                    label = "复选框",
                                )
                            }
                        }
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeCheckbox API",
        rows = listOf(
            DocApiRow("checked", "Any?", "null", "受控值；为了兼容 checkedValue / uncheckedValue，这里使用泛型值。"),
            DocApiRow("defaultChecked", "Any", "false", "非受控默认值。"),
            DocApiRow("checkedValue", "Any", "true", "选中时对应的值。"),
            DocApiRow("uncheckedValue", "Any", "false", "未选中时对应的值。"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用。"),
            DocApiRow("focusable", "Boolean", "true", "是否允许键盘 focus。"),
            DocApiRow("indeterminate", "Boolean", "false", "是否部分选中。"),
            DocApiRow("label", "String?", "null", "Checkbox 标签文本。"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸；Naive UI 对齐项是 Small / Medium / Large，项目额外支持 Tiny。"),
            DocApiRow("value", "Any?", "null", "在 Checkbox Group 中使用的选项值。"),
            DocApiRow("controller", "NativeCheckboxController?", "null", "实例方法控制器，支持 focus / blur。"),
            DocApiRow("content", "@Composable (() -> Unit)?", "null", "默认插槽内容；优先于 label。"),
        ),
        eventRows = listOf(
            DocApiRow("onUpdateChecked", "((Any) -> Unit)?", "null", "对齐 Naive UI 的更新回调。"),
            DocApiRow("onCheckedChange", "((Boolean) -> Unit)?", "null", "布尔态变化回调。"),
        ),
    )

    DocApiSection(
        title = "NativeCheckboxGroup API",
        rows = listOf(
            DocApiRow("value", "List<Any>?", "null", "受控组选中值。"),
            DocApiRow("defaultValue", "List<Any>", "emptyList()", "非受控默认选中值。"),
            DocApiRow("disabled", "Boolean", "false", "整组是否禁用。"),
            DocApiRow("min", "Int?", "null", "项目扩展：最少勾选数量。"),
            DocApiRow("max", "Int?", "null", "项目扩展：最多勾选数量。"),
            DocApiRow("content", "@Composable () -> Unit", "-", "组选项内容。"),
        ),
        eventRows = listOf(
            DocApiRow(
                "onUpdateValue",
                "((List<Any>, NativeCheckboxGroupMeta) -> Unit)?",
                "null",
                "组选中值变化回调，包含本次 actionType 和 value。",
            ),
        ),
    )

    DocApiSection(
        title = "辅助类型 API",
        rows = listOf(
            DocApiRow("NativeCheckboxController.focus()", "() -> Unit", "-", "聚焦当前复选框。"),
            DocApiRow("NativeCheckboxController.blur()", "() -> Unit", "-", "移除当前复选框焦点。"),
            DocApiRow("NativeCheckboxGroupMeta.actionType", "Check / Uncheck", "-", "本次组操作的类型。"),
            DocApiRow("NativeCheckboxGroupMeta.value", "Any", "-", "本次变更的选项值。"),
        ),
    )

    DocSummarySection(
        summary = "Checkbox 文档页已经回到 Naive UI 的 demo 结构上，说明、示例代码和 API 也统一补齐了。",
        highlights = listOf(
            "主示例顺序和主题与 Naive UI 对齐，不再混入无关扩展示例。",
            "事件类 demo 已统一接入消息组件，便于和其它数据录入组件保持一致。",
            "项目扩展能力仍然保留，但只在 API 描述中标注，不打乱 Naive UI 主线 demo。",
        ),
    )
}

private fun checkboxCard(
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

private fun pushCheckboxMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(
        NativeMessageItem(
            id = 0L,
            content = content,
            type = NativeMessageType.Info,
        ),
    )
}
