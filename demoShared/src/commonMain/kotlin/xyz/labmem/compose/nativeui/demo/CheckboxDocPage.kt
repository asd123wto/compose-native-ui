package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun CheckboxPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val locale = NativeThemeDefaults.locale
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
        title = locale.demoMessage("demo.pages.checkbox.title", fallback = "复选框 Checkbox"),
        subtitle = locale.demoMessage("demo.pages.checkbox.subtitle", fallback = "哟，哟，Check it out。"),
    )


    LaunchedEffect(focusNonce) {
        if (focusNonce == 0) return@LaunchedEffect
        delay(1000)
        focusController.blur()
    }

    DocSection(title = locale.demoMessage("demo.checkbox.examples", fallback = "组件示例")) {
        DocCardGrid {
            listOf(
                checkboxCard(
                    id = "basic",
                    title = "基础用法",
                    description = "",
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
                            label = demoStaticText("复选框"),
                        )
                        NativeCheckbox(
                            checked = basicValue,
                            onCheckedChange = { basicValue = it },
                        )
                        NativeCheckbox(
                            checked = basicValue,
                            onCheckedChange = { basicValue = it },
                            disabled = basicDisabled,
                            label = demoStaticText("复选框"),
                        )
                        NativeButton(
                            text = demoText("禁用"),
                            size = NativeSize.Small,
                            onClick = { basicDisabled = !basicDisabled },
                        )
                    }
                },
                checkboxCard(
                    id = "size",
                    title = "尺寸",
                    description = "",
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
                            label = demoStaticText("小"),
                        )
                        NativeCheckbox(
                            checked = mediumSizeChecked,
                            onCheckedChange = { mediumSizeChecked = it },
                            size = NativeSize.Medium,
                            label = demoStaticText("中"),
                        )
                        NativeCheckbox(
                            checked = largeSizeChecked,
                            onCheckedChange = { largeSizeChecked = it },
                            size = NativeSize.Large,
                            label = demoStaticText("大"),
                        )
                    }
                },
                checkboxCard(
                    id = "group",
                    title = "复选框组",
                    description = "",
                    code = {
                        """
                        var cities by remember { mutableStateOf<List<Any>?>(null) }

                        NativeCheckboxGroup(
                            value = cities,
                            controlled = true,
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
                        controlled = true,
                        onUpdateValue = { next, _ -> groupCities = next },
                    ) {
                        DocDemoRow(spacing = 16.dp) {
                            NativeCheckbox(value = "Beijing", label = demoStaticText("北京"))
                            NativeCheckbox(value = "Shanghai", label = demoStaticText("上海"))
                            NativeCheckbox(value = "Guangzhou", label = demoStaticText("广州"))
                            NativeCheckbox(value = "Shenzhen", label = demoStaticText("深圳"))
                        }
                    }
                },
                checkboxCard(
                    id = "grid",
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
                            NativeGridItem { NativeCheckbox(value = "Pushes Open", label = demoStaticText("推开")) }
                            NativeGridItem { NativeCheckbox(value = "The Window", label = demoStaticText("窗户")) }
                            NativeGridItem { NativeCheckbox(value = "And Raises", label = demoStaticText("举起")) }
                            NativeGridItem { NativeCheckbox(value = "The Spyglass", label = demoStaticText("望远镜")) }
                        }
                    }
                },
                checkboxCard(
                    id = "indeterminate",
                    title = "部分选中",
                    description = "",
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
                            NativeSwitch(
                                value = checked,
                                onValueChange = { checked = it as Boolean },
                                checkedContent = { Text("选中") },
                                uncheckedContent = { Text("没选中") },
                            )
                            NativeSwitch(
                                value = indeterminate,
                                onValueChange = { indeterminate = it as Boolean },
                                checkedContent = { Text("部分选中") },
                                uncheckedContent = { Text("非部分选中") },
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
                            label = demoStaticText("复选框"),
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
                            checkedContent = { Text(demoText("选中")) },
                            uncheckedContent = { Text(demoText("没选中")) },
                        )
                        NativeSwitch(
                            value = indeterminate,
                            onValueChange = { indeterminate = it as Boolean },
                            checkedContent = { Text(demoText("部分选中")) },
                            uncheckedContent = { Text(demoText("非部分选中")) },
                        )
                    }
                },
                checkboxCard(
                    id = "controlled",
                    title = "受控复选框",
                    description = "",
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
                        NativeCheckbox(checked = controlledValue, label = demoStaticText("复选框"))
                        NativeSwitch(
                            value = controlledValue,
                            onValueChange = { controlledValue = it as Boolean },
                        )
                    }
                },
                checkboxCard(
                    id = "event",
                    title = "事件",
                    description = "",
                    code = {
                        """
                        NativeCheckbox(
                            checked = checked,
                            label = "事件",
                            onCheckedChange = { checked = it },
                        )

                        NativeCheckboxGroup(
                            value = cities,
                            controlled = true,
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
                            label = demoStaticText("事件"),
                            onCheckedChange = {
                                eventChecked = it
                                pushCheckboxMessage(onPushMessage, it.toString())
                            },
                        )
                        NativeCheckboxGroup(
                            value = eventCities,
                            controlled = true,
                            onUpdateValue = { next, _ ->
                                eventCities = next
                                pushCheckboxMessage(onPushMessage, next.toString())
                            },
                        ) {
                            DocDemoRow {
                                NativeCheckbox(value = "Beijing", label = demoStaticText("北京"))
                                NativeCheckbox(value = "Shanghai", label = demoStaticText("上海"))
                                NativeCheckbox(value = "Guangzhou", label = demoStaticText("广州"))
                                NativeCheckbox(value = "Shenzhen", label = demoStaticText("深圳"))
                            }
                        }
                    }
                },
                checkboxCard(
                    id = "customValue",
                    title = "自定义选中的值",
                    description = "使用 `checked-value` 和 `unchecked-value` 来自定义值。",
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
                            text = demoText("抉择时刻"),
                            color = NativeThemeDefaults.palette.text,
                            fontSize = 14.sp,
                        )
                    }
                },
                checkboxCard(
                    id = "focus",
                    title = "手动 focus & blur",
                    description = "",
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
                            text = demoText("聚焦，一秒后失效"),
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
                    id = "rtl",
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
                                    label = demoStaticText("复选框"),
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
        titleKey = "demo.checkbox.apiSections.checkbox",
        rows = listOf(
            checkboxApiRow(locale, "checkbox", "checked", "checked", "Any?", "null", "非 null 时受控；值等于 checkedValue 表示选中。"),
            checkboxApiRow(locale, "checkbox", "defaultChecked", "defaultChecked", "Any", "false", "非受控初始值，只读取一次。"),
            checkboxApiRow(locale, "checkbox", "checkedValue", "checkedValue", "Any", "true", "选中状态对应的业务值。"),
            checkboxApiRow(locale, "checkbox", "uncheckedValue", "uncheckedValue", "Any", "false", "未选中状态对应的业务值。"),
            checkboxApiRow(locale, "checkbox", "disabled", "disabled", "Boolean?", "null", "显式值优先；null 继承 CheckboxGroup 或 FormItem。"),
            checkboxApiRow(locale, "checkbox", "focusable", "focusable", "Boolean", "true", "是否进入键盘焦点顺序。"),
            checkboxApiRow(locale, "checkbox", "indeterminate", "indeterminate", "Boolean", "false", "显示并暴露部分选中语义；点击仍切换 checked。"),
            checkboxApiRow(locale, "checkbox", "label", "label", "String?", "null", "标签文本。"),
            checkboxApiRow(locale, "checkbox", "size", "size", "NativeSize?", "null", "继承 Group、FormItem 或全局默认，最终 Medium。"),
            checkboxApiRow(locale, "checkbox", "value", "value", "Any?", "null", "在 CheckboxGroup 中作为选项身份。"),
            checkboxApiRow(locale, "checkbox", "controller", "controller", "NativeCheckboxController?", "null", "focus/blur controller；一个 controller 绑定一个活动项。"),
            checkboxApiRow(locale, "checkbox", "style", "style", "NativeCheckboxStyle", "NativeCheckboxStyle()", "v4 单实例样式，覆盖 root/box/mark/label。"),
            checkboxApiRow(locale, "checkbox", "interactions", "interactions", "NativeCheckboxInteractions", "NativeCheckboxInteractions()", "为公开 part 绑定跨平台语义事件。"),
            checkboxApiRow(locale, "checkbox", "content", "content", "@Composable (() -> Unit)?", "null", "默认内容 slot，优先于 label。"),
        ),
        eventRows = listOf(
            checkboxApiRow(locale, "checkboxEvents", "onUpdateChecked", "onUpdateChecked", "((Any) -> Unit)?", "null", "独立 Checkbox 的业务值更新回调。"),
            checkboxApiRow(locale, "checkboxEvents", "onCheckedChange", "onCheckedChange", "((Boolean) -> Unit)?", "null", "独立 Checkbox 的布尔便利回调。"),
        ),
    )

    DocApiSection(
        title = "NativeCheckboxGroup API",
        titleKey = "demo.checkbox.apiSections.group",
        rows = listOf(
            checkboxApiRow(locale, "group", "value", "value", "List<Any>?", "null", "非 null 时受控组选中值。"),
            checkboxApiRow(locale, "group", "defaultValue", "defaultValue", "List<Any>", "emptyList()", "非受控初始选中值，只读取一次。"),
            checkboxApiRow(locale, "group", "controlled", "controlled", "Boolean", "false", "用于表达 value=null 的受控空组。"),
            checkboxApiRow(locale, "group", "disabled", "disabled", "Boolean?", "null", "显式值优先；null 继承 FormItem。"),
            checkboxApiRow(locale, "group", "size", "size", "NativeSize?", "null", "继承 FormItem 或 Checkbox 全局默认，最终 Medium。"),
            checkboxApiRow(locale, "group", "min", "min", "Int?", "null", "最少选中数量；负数按 0。"),
            checkboxApiRow(locale, "group", "max", "max", "Int?", "null", "最多选中数量；负数按 0。"),
            checkboxApiRow(locale, "group", "content", "content", "@Composable () -> Unit", "-", "组选项 slot，可包含 Row、Grid 或 LazyColumn。"),
        ),
        eventRows = listOf(
            checkboxApiRow(locale, "groupEvents", "onUpdateValue", "onUpdateValue", "((List<Any>, NativeCheckboxGroupMeta) -> Unit)?", "null", "组选中值变化回调，包含 actionType 和 value。"),
        ),
    )

    DocApiSection(
        title = "辅助类型 API",
        titleKey = "demo.checkbox.apiSections.types",
        rows = listOf(
            checkboxApiRow(locale, "types", "focus", "NativeCheckboxController.focus()", "() -> Unit", "-", "聚焦当前可交互复选框。"),
            checkboxApiRow(locale, "types", "blur", "NativeCheckboxController.blur()", "() -> Unit", "-", "移除当前复选框焦点。"),
            checkboxApiRow(locale, "types", "actionType", "NativeCheckboxGroupMeta.actionType", "Check / Uncheck", "-", "本次组操作类型。"),
            checkboxApiRow(locale, "types", "metaValue", "NativeCheckboxGroupMeta.value", "Any", "-", "本次变更的选项值。"),
            checkboxApiRow(locale, "types", "parts", "NativeCheckboxPart", "enum", "-", "稳定 anatomy：Root / Box / Mark / Label。"),
            checkboxApiRow(locale, "types", "partState", "NativeCheckboxPartState", "data class", "-", "提供 checked、indeterminate 与通用交互状态。"),
        ),
    )

    DocApiSection(
        title = "State, Interaction, Platforms, And Performance",
        titleKey = "demo.checkbox.usage.title",
        rows = listOf(
            checkboxUsageRow(locale, "ownership"),
            checkboxUsageRow(locale, "groupCallbacks"),
            checkboxUsageRow(locale, "limits"),
            checkboxUsageRow(locale, "indeterminate"),
            checkboxUsageRow(locale, "keyboard"),
            checkboxUsageRow(locale, "form"),
            checkboxUsageRow(locale, "disabledPrecedence"),
            checkboxUsageRow(locale, "touch"),
            checkboxUsageRow(locale, "rtl"),
            checkboxUsageRow(locale, "platform"),
            checkboxUsageRow(locale, "customization"),
            checkboxUsageRow(locale, "performance"),
        ),
    )

}

private fun checkboxApiRow(
    locale: xyz.labmem.compose.nativeui.theme.NativeLocale,
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    fallback: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = locale.demoMessage("demo.checkbox.api.$section.$key", fallback = fallback),
)

private fun checkboxUsageRow(
    locale: xyz.labmem.compose.nativeui.theme.NativeLocale,
    key: String,
): DocApiRow = DocApiRow(
    name = key,
    type = "-",
    defaultValue = "-",
    description = locale.demoMessage("demo.checkbox.usage.$key", fallback = checkboxUsageFallback(key)),
)

private fun checkboxUsageFallback(key: String): String = when (key) {
    "ownership" -> "独立项 checked 非 null 时受控；Group value 非 null 时受控，controlled=true + value=null 表达受控空组；默认值只初始化一次。"
    "groupCallbacks" -> "组内项只通过 Group.onUpdateValue 派发变更，不触发单项 onUpdateChecked/onCheckedChange，和 Naive UI 一致。"
    "limits" -> "到达 min 时已选项禁用，到达 max 时未选项禁用；限制在 Group.toggle 内也会再次校验。"
    "indeterminate" -> "indeterminate 是外部控制的视觉和 ToggleableState.Indeterminate 语义，不会自动由子项推导；点击仍切换 checked。"
    "keyboard" -> "可交互且 focusable 时，Space/Enter 在 key-up 切换；Space key-down 被消费以避免页面滚动。"
    "form" -> "独立项和 Group 都继承 FormItem size/disabled，并在有效更新后触发 input/change 校验。"
    "disabledPrecedence" -> "单项 disabled 非 null 时优先于 Group/FormItem；但 Group min/max 限制仍然生效。"
    "touch" -> "Android 和触屏 Web 不收集 hover 或安装 pointer cursor，保留 pressed 动画和整行点击区域。"
    "rtl" -> "Compose Row 自动镜像 checkbox 与 label 顺序；check mark 几何本身无需镜像。"
    "platform" -> "三端共享状态、键盘和三态 semantics；Desktop/鼠标 Web 有 hover，Android/触屏 Web 仅 pressed。"
    "customization" -> "切换先执行，再按命中 part -> root 派发；consume 不撤销切换。disabled 不派发操作事件，焦点回调仅 root。"
    "performance" -> "Group 用 Set 做成员判断；大组选项放进 LazyColumn 并使用稳定 key，避免一次组合全部项。"
    else -> key
}

private fun checkboxCard(
    id: String,
    title: String,
    description: String,
    code: () -> String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = code,
    titleKey = "demo.checkbox.demos.$id.title",
    descriptionKey = "demo.checkbox.demos.$id.description",
    content = content,
)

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
