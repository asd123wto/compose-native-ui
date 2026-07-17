package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

private fun stepsDemoTitleKey(id: String): String = "demo.steps.demos.$id.title"

private fun stepsDemoDescriptionKey(id: String): String = "demo.steps.demos.$id.description"

private fun stepsApiSectionKey(id: String): String = "demo.steps.apiSections.$id"

@Composable
private fun stepsMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun stepsApiRow(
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
    descriptionKey = "demo.steps.api.$section.$key",
)

@Composable
fun StepsPageAdvanced() {
    DocPageHeader(
        title = "步骤 Steps",
        subtitle = "1、2、3...成了！",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                stepsCard("basic", "基础用法", "", stepsBasicCode()) { StepsBasicDemo() },
                stepsCard("size", "尺寸", "有 small 和 medium 大小。", stepsSizeCode()) { StepsSizeDemo() },
                stepsCard("vertical", "垂直", "", stepsVerticalCode()) { StepsVerticalDemo() },
                stepsCard("contentPlacement", "内容位置", "contentPlacement 仅在横向模式下生效。", stepsContentPlacementCode()) {
                    StepsContentPlacementDemo()
                },
                stepsCard("content", "使用 Step 的 Slot", "content slot 可以放入更丰富的步骤内容。", stepsContentCode()) {
                    StepsContentDemo()
                },
                stepsCard("customIcon", "定制图标", "可以定制 finish/error 状态图标，也可以定制单个步骤图标。", stepsCustomIconCode()) {
                    StepsCustomIconDemo()
                },
                stepsCard("click", "点击切换", "设置 onUpdateCurrent 后，可以通过点击切换步骤。", stepsClickCode()) {
                    StepsClickDemo()
                },
                stepsCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.steps 覆盖指示器、连接线和文字颜色。", stepsThemeCode()) {
                    StepsThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Steps Props",
        titleKey = stepsApiSectionKey("props"),
        rows = listOf(
            stepsApiRow("props", "current", "current", "Int?", "null", "当前选中在第几步，和 Naive 一样从 1 开始。为空时每一步默认按 process 渲染；传 0 可得到官方 demo 中的全 wait 灰色状态。"),
            stepsApiRow("props", "status", "status", "NativeStepStatus", "Process", "当前步骤状态：Process / Finish / Error / Wait。"),
            stepsApiRow("props", "size", "size", "NativeSize", "Medium", "步骤条大小；Small 对应 Naive small，Medium 对应 Naive medium，Tiny/Large 会映射到相邻官方尺寸。"),
            stepsApiRow("props", "vertical", "vertical", "Boolean", "false", "是否使用垂直步骤条。"),
            stepsApiRow("props", "responsive", "responsive", "NativeResponsiveMode", "Auto", "自适应模式；Auto 下窄于 520.dp 时自动改为垂直步骤条，Off 保持显式 vertical。"),
            stepsApiRow("props", "contentPlacement", "contentPlacement", "NativeStepsContentPlacement", "Right", "横向模式下步骤内容位置：Right / Bottom；垂直模式下固定为 Right 语义。"),
            stepsApiRow("props", "onUpdateCurrent", "onUpdateCurrent", "((Int) -> Unit)?", "null", "更新当前第几步的回调；设置后非 disabled 步骤可点击。"),
            stepsApiRow("props", "finishIcon", "finishIcon", "@Composable () -> Unit", "null", "Steps 级 finish 状态图标 slot，对应 Naive finish-icon slot。"),
            stepsApiRow("props", "errorIcon", "errorIcon", "@Composable () -> Unit", "null", "Steps 级 error 状态图标 slot，对应 Naive error-icon slot。"),
            stepsApiRow("props", "steps", "steps", "List<NativeStepSpec>", "-", "列表式步骤数据入口；也可以使用 NativeSteps { step(...) } DSL。"),
            stepsApiRow("props", "style", "style", "NativeStepsStyle", "NativeStepsStyle()", "按 root、item、indicator、title、description、separator 公开 part 和步骤状态解析局部 Modifier。"),
            stepsApiRow("props", "interactions", "interactions", "NativeStepsInteractions", "NativeStepsInteractions()", "按 step index 为各公开 part 解析语义交互；可点击步骤先更新 current。"),
            stepsApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Steps Slots",
        titleKey = stepsApiSectionKey("stepsSlots"),
        rows = listOf(
            stepsApiRow("stepsSlots", "default", "content", "NativeStepsScope.() -> Unit", "-", "默认 slot，用 step(...) 声明步骤内容，对应 Naive Steps default slot。"),
            stepsApiRow("stepsSlots", "finishIcon", "finishIcon", "@Composable () -> Unit", "null", "finish 状态图标 slot；优先于默认勾选图标。"),
            stepsApiRow("stepsSlots", "errorIcon", "errorIcon", "@Composable () -> Unit", "null", "error 状态图标 slot；优先于默认错误图标。"),
        ),
    )

    DocApiSection(
        title = "Step Props",
        titleKey = stepsApiSectionKey("stepProps"),
        rows = listOf(
            stepsApiRow("stepProps", "title", "title", "String?", "null", "步骤标题；也可以使用 titleContent slot。"),
            stepsApiRow("stepProps", "description", "description", "String?", "null", "步骤描述；也可以使用 content slot。"),
            stepsApiRow("stepProps", "status", "status", "NativeStepStatus?", "null", "单个步骤状态；设置后优先于 Steps 的 current/status 推导。"),
            stepsApiRow("stepProps", "disabled", "disabled", "Boolean", "false", "是否禁用点击切换；仅在 Steps 设置 onUpdateCurrent 后生效。"),
        ),
    )

    DocApiSection(
        title = "Step Slots",
        titleKey = stepsApiSectionKey("stepSlots"),
        rows = listOf(
            stepsApiRow("stepSlots", "icon", "icon", "@Composable () -> Unit", "null", "步骤图标 slot；仅在 Process / Wait 状态使用，Finish / Error 使用 Steps 级图标。"),
            stepsApiRow("stepSlots", "titleContent", "titleContent", "@Composable () -> Unit", "null", "自定义标题 slot，对应 Naive Step title slot，优先于 title。"),
            stepsApiRow("stepSlots", "content", "content", "@Composable ColumnScope.() -> Unit", "null", "自定义默认内容 slot，对应 Naive Step default slot，优先于 description。"),
        ),
    )

    DocApiSection(
        title = "Events / Theme / Differences",
        titleKey = stepsApiSectionKey("usage"),
        rows = listOf(
            stepsApiRow("usage", "dsl", "NativeSteps { step(...) }", "DSL", "-", "接近 Naive n-steps / n-step 父子结构的声明入口，也可传入 List<NativeStepSpec> 数据。"),
            stepsApiRow("usage", "currentResolution", "current resolution", "Int?", "-", "状态推导顺序为 step.status -> current/status；current = null 表示未设置，current = 0 可得到全部 wait。"),
            stepsApiRow("usage", "contentPlacement", "contentPlacement", "Right / Bottom", "Right", "Bottom 仅在横向模式下改变布局；vertical = true 时固定按 Right 语义渲染。"),
            stepsApiRow("usage", "tokens", "NativeComponentThemeOverrides.steps", "((NativeStepsTokens) -> NativeStepsTokens)?", "null", "可覆盖四种状态的指示器、连接线、标题/描述颜色，以及字号、尺寸和间距。"),
            stepsApiRow("usage", "events", "onUpdateCurrent", "((Int) -> Unit)?", "null", "唯一事件入口；设置后非 disabled Step 可点击并回传 1-based index。"),
            stepsApiRow("usage", "methods", "Methods", "-", "-", "Steps 没有命令式方法或 controller。"),
            stepsApiRow("usage", "interactions", "Composition", "Button / Radio / ConfigProvider / Icon", "-", "官方 demo 的控制区可直接组合 NativeButtonGroup、NativeRadioGroup、NativeConfigProvider 和 DemoXIcon。"),
            stepsApiRow("usage", "dom", "DOM props / RTL CSS", "-", "-", "Naive 的 class/style/RTL CSS 是 Web 能力；Compose 侧通过 modifier、主题 token 与布局方向表达，不暴露 DOM class/style 参数。"),
        ),
    )
}

private fun stepsCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = stepsDemoTitleKey(id),
    descriptionKey = stepsDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun StepsBasicDemo() {
    var current by remember { mutableStateOf<Int?>(1) }
    var status by remember { mutableStateOf(NativeStepStatus.Process) }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSteps(current = current, status = status) {
            demoSteps()
        }
        StepsControls(
            current = current,
            onCurrentChange = { current = it },
            status = status,
            onStatusChange = { status = it },
        )
    }
}

@Composable
private fun StepsSizeDemo() {
    var current by remember { mutableStateOf<Int?>(1) }
    var status by remember { mutableStateOf(NativeStepStatus.Process) }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSteps(size = NativeSize.Small, current = current, status = status) {
            demoSteps()
        }
        StepsControls(
            current = current,
            onCurrentChange = { current = it },
            status = status,
            onStatusChange = { status = it },
        )
    }
}

@Composable
private fun StepsVerticalDemo() {
    var current by remember { mutableStateOf<Int?>(1) }
    var status by remember { mutableStateOf(NativeStepStatus.Process) }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSteps(vertical = true, current = current, status = status) {
            demoSteps(includeBreak = true)
        }
        StepsControls(
            total = 5,
            current = current,
            onCurrentChange = { current = it },
            status = status,
            onStatusChange = { status = it },
        )
    }
}

@Composable
private fun StepsContentPlacementDemo() {
    var current by remember { mutableStateOf<Int?>(1) }
    var status by remember { mutableStateOf(NativeStepStatus.Process) }
    var placement by remember { mutableStateOf(NativeStepsContentPlacement.Bottom) }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSteps(current = current, status = status, contentPlacement = placement) {
            demoSteps()
        }
        NativeSpace(wrap = true, align = NativeSpaceAlign.Center) {
            NativeRadioGroup(value = placement, onUpdateValue = { placement = it as NativeStepsContentPlacement }) {
                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    NativeRadioButton(value = NativeStepsContentPlacement.Right, label = "Right")
                    NativeRadioButton(value = NativeStepsContentPlacement.Bottom, label = "Bottom")
                }
            }
            StepsControls(
                current = current,
                onCurrentChange = { current = it },
                status = status,
                onStatusChange = { status = it },
                showStatusLabel = false,
            )
        }
    }
}

@Composable
private fun StepsContentDemo() {
    var current by remember { mutableStateOf(1) }
    var status by remember { mutableStateOf(NativeStepStatus.Process) }
    val buttonTone = when (status) {
        NativeStepStatus.Error -> NativeButtonTone.Error
        NativeStepStatus.Finish -> NativeButtonTone.Success
        else -> NativeButtonTone.Default
    }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSteps(current = current, status = status) {
            demoStepContent("需求评审", "把目标、范围和边界写清楚。", current == 1, buttonTone) {
                current = current % 4 + 1
            }
            demoStepContent("设计方案", "确认交互、视觉和 API 取舍。", current == 2, buttonTone) {
                current = current % 4 + 1
            }
            demoStepContent("编码实现", "按组件、文档、测试一起推进。", current == 3, buttonTone) {
                current = current % 4 + 1
            }
            demoStepContent("验收发布", "检查主题、i18n 和示例代码。", current == 4, buttonTone) {
                current = current % 4 + 1
            }
        }
        StepsStatusRadios(status = status, onStatusChange = { status = it })
    }
}

@Composable
private fun StepsCustomIconDemo() {
    var current by remember { mutableStateOf<Int?>(1) }
    var status by remember { mutableStateOf(NativeStepStatus.Finish) }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSteps(
            current = current,
            status = status,
            finishIcon = { DemoXIcon("ionicons5:HappyOutline", size = 18.dp, tint = LocalContentColor.current) },
            errorIcon = { DemoXIcon("ionicons5:SadOutline", size = 18.dp, tint = LocalContentColor.current) },
        ) {
            demoSteps(
                lastIcon = { DemoXIcon("ionicons5:CafeOutline", size = 18.dp, tint = LocalContentColor.current) },
            )
        }
        StepsControls(
            current = current,
            onCurrentChange = { current = it },
            status = status,
            onStatusChange = { status = it },
        )
    }
}

@Composable
private fun StepsClickDemo() {
    var current by remember { mutableStateOf<Int?>(1) }
    NativeSteps(current = current, onUpdateCurrent = { current = it }) {
        demoSteps(disableLast = true)
    }
}

@Composable
private fun StepsThemeDemo() {
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    steps = { tokens ->
                        tokens.copy(
                            process = tokens.process.copy(
                                indicatorColor = palette.info,
                                indicatorBorderColor = palette.info,
                                splitorColor = palette.info.copy(alpha = 0.35f),
                                headerTextColor = palette.info,
                            ),
                            finish = tokens.finish.copy(
                                indicatorTextColor = palette.success,
                                indicatorBorderColor = palette.success,
                                splitorColor = palette.success,
                            ),
                            stepHeaderFontWeight = 700,
                            splitorMarginHorizontal = 16.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeSteps(current = 3, status = NativeStepStatus.Process) {
            demoSteps()
        }
    }
}

@Composable
private fun StepsControls(
    total: Int = 4,
    current: Int?,
    onCurrentChange: (Int?) -> Unit,
    status: NativeStepStatus,
    onStatusChange: (NativeStepStatus) -> Unit,
    showStatusLabel: Boolean = true,
) {
    NativeSpace(wrap = true, align = NativeSpaceAlign.Center) {
        NativeButtonGroup {
            NativeButton(
                text = "",
                icon = { DemoXIcon("ionicons5:ChevronBack", size = 16.dp) },
                onClick = { onCurrentChange(stepsPrev(current, total)) },
            )
            NativeButton(
                text = "",
                icon = { DemoXIcon("ionicons5:ChevronForward", size = 16.dp) },
                onClick = { onCurrentChange(stepsNext(current, total)) },
            )
        }
        if (showStatusLabel) {
            StepsStatusRadios(status = status, onStatusChange = onStatusChange)
        }
    }
}

@Composable
private fun StepsStatusRadios(
    status: NativeStepStatus,
    onStatusChange: (NativeStepStatus) -> Unit,
) {
    NativeRadioGroup(value = status, size = NativeSize.Medium, onUpdateValue = { onStatusChange(it as NativeStepStatus) }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeRadioButton(value = NativeStepStatus.Error, label = "Error")
            NativeRadioButton(value = NativeStepStatus.Process, label = "Process")
            NativeRadioButton(value = NativeStepStatus.Wait, label = "Wait")
            NativeRadioButton(value = NativeStepStatus.Finish, label = "Finish")
        }
    }
}

private fun NativeStepsScope.demoSteps(
    includeBreak: Boolean = false,
    disableLast: Boolean = false,
    lastIcon: (@Composable () -> Unit)? = null,
) {
    step(title = "需求评审", description = "把目标、范围和边界写清楚。")
    step(title = "设计方案", description = "确认交互、视觉和 API 取舍。")
    if (includeBreak) {
        step(title = "暂停")
    }
    step(title = "编码实现", description = "按组件、文档、测试一起推进。")
    step(
        title = "验收发布",
        description = "检查主题、i18n 和示例代码。",
        disabled = disableLast,
        icon = lastIcon,
    )
}

private fun NativeStepsScope.demoStepContent(
    title: String,
    description: String,
    showButton: Boolean,
    buttonTone: NativeButtonTone,
    onNext: () -> Unit,
) {
    step(title = title) {
        Text(description)
        if (showButton) {
            NativeButton(
                text = stepsMessage("demo.steps.samples.next", "下一步"),
                size = NativeSize.Small,
                tone = buttonTone,
                modifier = Modifier.padding(top = 8.dp),
                onClick = onNext,
            )
        }
    }
}

private fun stepsNext(current: Int?, total: Int): Int? {
    // Naive 官方 demo 会走到 current 为 0/null 的全 wait 状态；Compose demo 用 0 表达这个可见状态。
    return when {
        current == null || current <= 0 -> 1
        current >= total -> 0
        else -> current + 1
    }
}

private fun stepsPrev(current: Int?, total: Int): Int? {
    return when {
        current == null -> total
        current <= 0 -> total
        current <= 1 -> 0
        else -> current - 1
    }
}

private fun stepsBasicCode(): String = """
var current by remember { mutableStateOf<Int?>(1) }
var status by remember { mutableStateOf(NativeStepStatus.Process) }

NativeSpace(vertical = true, size = 16.dp) {
    NativeSteps(current = current, status = status) {
        step("需求评审", "把目标、范围和边界写清楚。")
        step("设计方案", "确认交互、视觉和 API 取舍。")
        step("编码实现", "按组件、文档、测试一起推进。")
        step("验收发布", "检查主题、i18n 和示例代码。")
    }
    NativeSpace(wrap = true, align = NativeSpaceAlign.Center) {
        NativeButtonGroup {
            NativeButton(text = "", icon = { DemoXIcon("ionicons5:ChevronBack", size = 16.dp) }) {
                current = when {
                    current == null -> 4
                    current <= 0 -> 4
                    current == 1 -> 0
                    else -> current!! - 1
                }
            }
            NativeButton(text = "", icon = { DemoXIcon("ionicons5:ChevronForward", size = 16.dp) }) {
                current = when {
                    current == null || current <= 0 -> 1
                    current >= 4 -> 0
                    else -> current!! + 1
                }
            }
        }
        NativeRadioGroup(value = status, size = NativeSize.Medium, onUpdateValue = { status = it as NativeStepStatus }) {
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                NativeRadioButton(value = NativeStepStatus.Error, label = "Error")
                NativeRadioButton(value = NativeStepStatus.Process, label = "Process")
                NativeRadioButton(value = NativeStepStatus.Wait, label = "Wait")
                NativeRadioButton(value = NativeStepStatus.Finish, label = "Finish")
            }
        }
    }
}
""".trimIndent()

private fun stepsSizeCode(): String = """
var current by remember { mutableStateOf<Int?>(1) }
var status by remember { mutableStateOf(NativeStepStatus.Process) }

NativeSpace(vertical = true, size = 16.dp) {
    NativeSteps(size = NativeSize.Small, current = current, status = status) {
        step("需求评审", "把目标、范围和边界写清楚。")
        step("设计方案", "确认交互、视觉和 API 取舍。")
        step("编码实现", "按组件、文档、测试一起推进。")
        step("验收发布", "检查主题、i18n 和示例代码。")
    }
    // 控制区可复用基础用法中的 ButtonGroup + RadioGroup 组合。
}
""".trimIndent()

private fun stepsVerticalCode(): String = """
var current by remember { mutableStateOf<Int?>(1) }
var status by remember { mutableStateOf(NativeStepStatus.Process) }

NativeSpace(vertical = true, size = 16.dp) {
    NativeSteps(vertical = true, current = current, status = status) {
        step("需求评审", "把目标、范围和边界写清楚。")
        step("设计方案", "确认交互、视觉和 API 取舍。")
        step("暂停")
        step("编码实现", "按组件、文档、测试一起推进。")
        step("验收发布", "检查主题、i18n 和示例代码。")
    }
    // vertical 只改变步骤条方向，current/status 的受控方式保持一致。
}
""".trimIndent()

private fun stepsContentPlacementCode(): String = """
var current by remember { mutableStateOf<Int?>(1) }
var status by remember { mutableStateOf(NativeStepStatus.Process) }
var placement by remember { mutableStateOf(NativeStepsContentPlacement.Bottom) }

NativeSpace(vertical = true, size = 16.dp) {
    NativeSteps(current = current, status = status, contentPlacement = placement) {
        step("需求评审", "把目标、范围和边界写清楚。")
        step("设计方案", "确认交互、视觉和 API 取舍。")
        step("编码实现", "按组件、文档、测试一起推进。")
        step("验收发布", "检查主题、i18n 和示例代码。")
    }
    NativeRadioGroup(value = placement, onUpdateValue = { placement = it as NativeStepsContentPlacement }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeRadioButton(value = NativeStepsContentPlacement.Right, label = "Right")
            NativeRadioButton(value = NativeStepsContentPlacement.Bottom, label = "Bottom")
        }
    }
}
""".trimIndent()

private fun stepsContentCode(): String = """
var current by remember { mutableStateOf(1) }

NativeSteps(current = current) {
    step(title = "需求评审") {
        Text("把目标、范围和边界写清楚。")
        if (current == 1) {
            NativeButton(text = "下一步", size = NativeSize.Small) {
                current = current % 4 + 1
            }
        }
    }
    step(title = "设计方案") { Text("确认交互、视觉和 API 取舍。") }
    step(title = "编码实现") { Text("按组件、文档、测试一起推进。") }
    step(title = "验收发布") { Text("检查主题、i18n 和示例代码。") }
}
""".trimIndent()

private fun stepsCustomIconCode(): String = """
var current by remember { mutableStateOf<Int?>(1) }
var status by remember { mutableStateOf(NativeStepStatus.Finish) }

NativeSteps(
    current = current,
    status = status,
    finishIcon = { DemoXIcon("ionicons5:HappyOutline", tint = LocalContentColor.current) },
    errorIcon = { DemoXIcon("ionicons5:SadOutline", tint = LocalContentColor.current) }
) {
    step("需求评审", "把目标、范围和边界写清楚。")
    step("设计方案", "确认交互、视觉和 API 取舍。")
    step("编码实现", "按组件、文档、测试一起推进。")
    step(
        title = "验收发布",
        description = "检查主题、i18n 和示例代码。",
        icon = { DemoXIcon("ionicons5:CafeOutline", tint = LocalContentColor.current) }
    )
}
""".trimIndent()

private fun stepsClickCode(): String = """
var current by remember { mutableStateOf<Int?>(1) }

NativeSteps(current = current, onUpdateCurrent = { current = it }) {
    step("需求评审", "把目标、范围和边界写清楚。")
    step("设计方案", "确认交互、视觉和 API 取舍。")
    step("编码实现", "按组件、文档、测试一起推进。")
    step("验收发布", "禁用的步骤不会触发 onUpdateCurrent。", disabled = true)
}
""".trimIndent()

private fun stepsThemeCode(): String = """
val palette = NativeThemeDefaults.palette

NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                steps = { tokens ->
                    tokens.copy(
                        process = tokens.process.copy(
                            indicatorColor = palette.info,
                            indicatorBorderColor = palette.info,
                            splitorColor = palette.info.copy(alpha = 0.35f),
                            headerTextColor = palette.info
                        ),
                        finish = tokens.finish.copy(
                            indicatorTextColor = palette.success,
                            indicatorBorderColor = palette.success,
                            splitorColor = palette.success
                        ),
                        splitorMarginHorizontal = 16.dp,
                        stepHeaderFontWeight = 700
                    )
                }
            )
        )
    )
) {
    NativeSteps(current = 3) {
        step("需求评审", "把目标、范围和边界写清楚。")
        step("设计方案", "确认交互、视觉和 API 取舍。")
        step("编码实现", "按组件、文档、测试一起推进。")
        step("验收发布", "检查主题、i18n 和示例代码。")
    }
}
""".trimIndent()
