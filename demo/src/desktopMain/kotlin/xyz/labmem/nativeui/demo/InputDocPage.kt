package xyz.labmem.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeInputPreviewState
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativePairInput
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeTextArea
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.rememberNativeInputController
import xyz.labmem.nativeui.core.NativeFieldSlots
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun InputPageAdvanced() {
    val palette = NativeThemeDefaults.palette

    var text by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var trim by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("18800001111") }
    var limited by remember { mutableStateOf("") }
    var counted by remember { mutableStateOf("") }
    var fixedArea by remember { mutableStateOf("") }
    var autoArea by remember { mutableStateOf("") }
    var pairLeft by remember { mutableStateOf("杭州") }
    var pairRight by remember { mutableStateOf("上海") }

    var eventValue by remember { mutableStateOf("") }
    var enterCount by remember { mutableIntStateOf(0) }
    var focusInCount by remember { mutableIntStateOf(0) }
    var focusOutCount by remember { mutableIntStateOf(0) }
    var latestFocusState by remember { mutableStateOf("未聚焦") }

    var manualValue by remember { mutableStateOf("可手动操作的输入内容") }
    val manualController = rememberNativeInputController()

    var areaManualValue by remember {
        mutableStateOf((1..18).joinToString("\n") { index -> "第 $index 行：用于测试手动滚动能力" })
    }
    val areaController = rememberNativeInputController()

    DocPageHeader(
        title = "输入框 Input",
        subtitle = "输入框用于收集文本、数字、密码及多行内容，支持状态反馈、事件回调与实例控制。",
    )

    DocIntroSection(
        summary = "本页按输入场景拆分能力：每个场景单独卡片，覆盖基础类型、成对值、事件、手动操作与 Textarea。",
        notes = listOf(
            "推荐优先使用受控模式（value + onValueChange），保证表单状态单一来源。",
            "事件场景建议同时监听 onEnter 与焦点事件，便于做校验和提交。",
            "实例控制通过 NativeInputController 提供 clear/focus/blur/selectAll/scrollToTop/scrollToBottom。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "代码为当前卡片实现（省略 import）") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础类型",
                    description = "Text、Search、Number、Trim 四种基础输入行为。",
                    code = { """
                        NativeTextField(value = text, onValueChange = { text = it })
                        NativeTextField(
                            value = search,
                            onValueChange = { search = it },
                            type = NativeInputType.Search
                        )
                        NativeTextField(
                            value = number,
                            onValueChange = { number = it },
                            type = NativeInputType.Number
                        )
                        NativeTextField(
                            value = trim,
                            onValueChange = { trim = it },
                            type = NativeInputType.Trim
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "文本输入",
                        clearable = true,
                    )
                    NativeTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = "搜索输入",
                        type = NativeInputType.Search,
                        clearable = true,
                    )
                    NativeTextField(
                        value = number,
                        onValueChange = { number = it },
                        placeholder = "数字输入",
                        type = NativeInputType.Number,
                        clearable = true,
                    )
                    NativeTextField(
                        value = trim,
                        onValueChange = { trim = it },
                        placeholder = "自动去首尾空格",
                        type = NativeInputType.Trim,
                        clearable = true,
                    )
                },
                DocDemoCardSpec(
                    title = "输入成对值",
                    description = "单框双值输入，中间分隔符支持 to / - / : 等，形态对齐 Naive UI。",
                    code = { """
                        var pairLeft by remember { mutableStateOf("杭州") }
                        var pairRight by remember { mutableStateOf("上海") }

                        NativePairInput(
                            startValue = pairLeft,
                            endValue = pairRight,
                            onStartValueChange = { pairLeft = it },
                            onEndValueChange = { pairRight = it },
                            separator = "to",
                        )
                    """.trimIndent() },
                ) {
                    NativePairInput(
                        startValue = pairLeft,
                        endValue = pairRight,
                        onStartValueChange = { pairLeft = it },
                        onEndValueChange = { pairRight = it },
                        separator = "to",
                        placeholderStart = "起始值",
                        placeholderEnd = "结束值",
                        clearable = true,
                    )
                    NativePairInput(
                        startValue = pairLeft,
                        endValue = pairRight,
                        onStartValueChange = { pairLeft = it },
                        onEndValueChange = { pairRight = it },
                        separator = "-",
                        placeholderStart = "开始",
                        placeholderEnd = "结束",
                        clearable = true,
                    )
                    Text(
                        text = "当前成对值：$pairLeft ↔ $pairRight",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "密码与清空",
                    description = "密码眼睛开关、clearable 和 loading 状态组合。",
                    code = { """
                        NativeTextField(
                            value = password,
                            onValueChange = { password = it },
                            type = NativeInputType.Password,
                            clearable = true
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = password,
                        onValueChange = { password = it },
                        type = NativeInputType.Password,
                        placeholder = "密码输入",
                        clearable = true,
                    )
                    NativeTextField(
                        value = password,
                        onValueChange = { password = it },
                        type = NativeInputType.Password,
                        placeholder = "隐藏眼睛开关",
                        showPasswordToggle = false,
                    )
                    NativeTextField(
                        value = "加载中示例",
                        onValueChange = {},
                        loading = true,
                        readOnly = true,
                    )
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "Tiny / Small / Medium / Large 四档尺寸。",
                    code = { """
                        NativeTextField(
                            value = text,
                            onValueChange = { text = it },
                            size = NativeSize.Tiny
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "Tiny",
                        size = NativeSize.Tiny,
                    )
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "Small",
                        size = NativeSize.Small,
                    )
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "Medium",
                        size = NativeSize.Medium,
                    )
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "Large",
                        size = NativeSize.Large,
                    )
                },
                DocDemoCardSpec(
                    title = "状态",
                    description = "Success / Warning / Error 状态和 disabled / readOnly 展示。",
                    code = { """
                        NativeTextField(
                            value = text,
                            onValueChange = { text = it },
                            status = NativeStatus.Success
                        )
                        NativeTextField(value = "禁用", onValueChange = {}, disabled = true)
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "成功状态",
                        status = NativeStatus.Success,
                    )
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "警告状态",
                        status = NativeStatus.Warning,
                    )
                    NativeTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = "错误状态",
                        status = NativeStatus.Error,
                    )
                    NativeTextField(value = "禁用", onValueChange = {}, disabled = true)
                    NativeTextField(value = "只读", onValueChange = {}, readOnly = true)
                },
                DocDemoCardSpec(
                    title = "预览态",
                    description = "文档专用的 Hover / Focused 预览效果。",
                    code = { """
                        NativeTextField(
                            value = text,
                            onValueChange = { text = it },
                            previewState = NativeInputPreviewState.Hover
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = "Hover 预览",
                        onValueChange = {},
                        readOnly = true,
                        previewState = NativeInputPreviewState.Hover,
                    )
                    NativeTextField(
                        value = "Focused 预览",
                        onValueChange = {},
                        readOnly = true,
                        previewState = NativeInputPreviewState.Focused,
                    )
                },
                DocDemoCardSpec(
                    title = "前后插槽",
                    description = "prefix / suffix 与 clearable 组合。",
                    code = { """
                        NativeTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            clearable = true,
                            slots = NativeFieldSlots(
                                prefix = { Text("+86") },
                                suffix = { Text("手机号") }
                            )
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        clearable = true,
                        slots = NativeFieldSlots(
                            prefix = { Text("+86", color = palette.textMuted) },
                            suffix = { Text("手机号", color = palette.textMuted) },
                        ),
                    )
                },
                DocDemoCardSpec(
                    title = "事件",
                    description = "展示 onEnter、onFocus、onBlur、onFocusChange 事件。",
                    code = { """
                        NativeTextField(
                            value = eventValue,
                            onValueChange = { eventValue = it },
                            onEnter = { enterCount += 1 },
                            onFocus = { focusInCount += 1 },
                            onBlur = { focusOutCount += 1 },
                            onFocusChange = { focused ->
                                latestFocusState = if (focused) "已聚焦" else "已失焦"
                            }
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = eventValue,
                        onValueChange = { eventValue = it },
                        placeholder = "按 Enter、切换焦点触发事件",
                        onEnter = { enterCount += 1 },
                        onFocus = { focusInCount += 1 },
                        onBlur = { focusOutCount += 1 },
                        onFocusChange = { focused ->
                            latestFocusState = if (focused) "已聚焦" else "已失焦"
                        },
                    )
                    Text(
                        text = "Enter：$enterCount 次，聚焦：$focusInCount 次，失焦：$focusOutCount 次，当前：$latestFocusState",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "手动操作（单行）",
                    description = "通过 NativeInputController 手动清除、聚焦、失焦、全选。",
                    code = { """
                        val controller = rememberNativeInputController()
                        NativeTextField(
                            value = manualValue,
                            onValueChange = { manualValue = it },
                            controller = controller
                        )
                        controller.clear()
                        controller.focus()
                        controller.blur()
                        controller.selectAll()
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = manualValue,
                        onValueChange = { manualValue = it },
                        placeholder = "手动操作输入框",
                        controller = manualController,
                        clearable = true,
                    )
                    DocDemoRow {
                        NativeButton(text = "清除", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            manualController.clear()
                        }
                        NativeButton(text = "聚焦", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            manualController.focus()
                        }
                        NativeButton(text = "失焦", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            manualController.blur()
                        }
                        NativeButton(text = "全选", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            manualController.selectAll()
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "手动操作（滚动）",
                    description = "多行输入通过 controller 手动滚动到顶部/底部（定位到首行/末行）。",
                    code = { """
                        val areaController = rememberNativeInputController()
                        NativeTextArea(
                            value = areaManualValue,
                            onValueChange = { areaManualValue = it },
                            rows = 5,
                            controller = areaController
                        )
                        areaController.scrollToTop()
                        areaController.scrollToBottom()
                    """.trimIndent() },
                ) {
                    NativeTextArea(
                        value = areaManualValue,
                        onValueChange = { areaManualValue = it },
                        rows = 5,
                        controller = areaController,
                        showCount = true,
                    )
                    DocDemoRow {
                        NativeButton(text = "滚到顶部", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            areaController.scrollToTop()
                        }
                        NativeButton(text = "滚到底部", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            areaController.scrollToBottom()
                        }
                        NativeButton(text = "全选", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            areaController.selectAll()
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "输入约束与计数",
                    description = "allowInput、maxLength、countFormatter 组合示例。",
                    code = { """
                        NativeTextField(
                            value = limited,
                            onValueChange = { limited = it },
                            allowInput = { next ->
                                next.all { it.isLetter() || it.isWhitespace() }
                            }
                        )
                        NativeTextField(
                            value = counted,
                            onValueChange = { counted = it },
                            showCount = true,
                            maxLength = 40
                        )
                    """.trimIndent() },
                ) {
                    NativeTextField(
                        value = limited,
                        onValueChange = { limited = it },
                        placeholder = "仅允许字母和空格",
                        allowInput = { next -> next.all { it.isLetter() || it.isWhitespace() } },
                        clearable = true,
                    )
                    NativeTextField(
                        value = counted,
                        onValueChange = { counted = it },
                        placeholder = "计数格式化",
                        showCount = true,
                        maxLength = 40,
                        countFormatter = { current, max ->
                            if (max == null) "$current 字" else "$current / $max 字"
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "Textarea",
                    description = "固定行数和自动高度两种多行输入模式。",
                    code = { """
                        NativeTextArea(
                            value = fixedArea,
                            onValueChange = { fixedArea = it },
                            rows = 4
                        )
                        NativeTextArea(
                            value = autoArea,
                            onValueChange = { autoArea = it },
                            autosize = true,
                            minRows = 2,
                            maxRows = 6
                        )
                    """.trimIndent() },
                ) {
                    NativeTextArea(
                        value = fixedArea,
                        onValueChange = { fixedArea = it },
                        placeholder = "固定行数（rows = 4）",
                        rows = 4,
                        showCount = true,
                    )
                    NativeTextArea(
                        value = autoArea,
                        onValueChange = { autoArea = it },
                        placeholder = "自动高度（minRows = 2, maxRows = 6）",
                        autosize = true,
                        minRows = 2,
                        maxRows = 6,
                        showCount = true,
                    )
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeTextField API",
        rows = listOf(
            DocApiRow("value", "String", "-", "输入值"),
            DocApiRow("onValueChange", "(String) -> Unit", "-", "输入变化回调"),
            DocApiRow("placeholder", "String", "\"\"", "占位文本"),
            DocApiRow("type", "NativeInputType", "Text", "输入类型（Text/Search/Number/Trim/Password/Textarea）"),
            DocApiRow("password", "Boolean", "false", "兼容参数，true 时等同 Password"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Tiny/Small/Medium/Large）"),
            DocApiRow("status", "NativeStatus", "Default", "状态（Success/Warning/Error）"),
            DocApiRow("disabled / readOnly", "Boolean", "false", "禁用与只读"),
            DocApiRow("round", "Boolean", "false", "胶囊圆角"),
            DocApiRow("clearable", "Boolean", "false", "显示清空按钮"),
            DocApiRow("loading", "Boolean", "false", "尾部加载动画"),
            DocApiRow("showCount", "Boolean", "false", "显示字数计数"),
            DocApiRow("maxLength", "Int?", "null", "最大输入长度"),
            DocApiRow("allowInput", "((String) -> Boolean)?", "null", "输入前校验"),
            DocApiRow("countFormatter", "((Int, Int?) -> String)?", "null", "计数字符串格式化"),
            DocApiRow("singleLine", "Boolean", "true", "单行模式"),
            DocApiRow("rows", "Int", "3", "多行固定行数"),
            DocApiRow("autosize", "Boolean", "false", "多行自动高度"),
            DocApiRow("minRows / maxRows", "Int", "3 / 6", "自动高度上下界"),
            DocApiRow("previewState", "NativeInputPreviewState?", "null", "文档预览态"),
            DocApiRow("slots", "NativeFieldSlots", "NativeFieldSlots()", "前后插槽"),
            DocApiRow("showPasswordToggle", "Boolean", "true", "密码眼睛开关"),
            DocApiRow("controller", "NativeInputController?", "null", "实例控制器（clear/focus/blur/select/scroll）"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onEnter", "(() -> Unit)?", "null", "按下 Enter 回调"),
            DocApiRow("onFocus", "(() -> Unit)?", "null", "获得焦点回调"),
            DocApiRow("onBlur", "(() -> Unit)?", "null", "失去焦点回调"),
            DocApiRow("onFocusChange", "((Boolean) -> Unit)?", "null", "焦点变化回调"),
        ),
    )

    DocApiSection(
        title = "NativeInputController API",
        rows = listOf(
            DocApiRow("clear()", "() -> Unit", "-", "清空输入值"),
            DocApiRow("focus()", "() -> Unit", "-", "聚焦输入框"),
            DocApiRow("blur()", "() -> Unit", "-", "让输入框失焦"),
            DocApiRow("selectAll()", "() -> Unit", "-", "选中全部文本"),
            DocApiRow("scrollToTop()", "() -> Unit", "-", "滚动到顶部（多行）"),
            DocApiRow("scrollToBottom()", "() -> Unit", "-", "滚动到底部（多行）"),
        ),
    )

    DocApiSection(
        title = "NativePairInput API",
        rows = listOf(
            DocApiRow("startValue / endValue", "String", "-", "左右输入值"),
            DocApiRow("onStartValueChange / onEndValueChange", "(String) -> Unit", "-", "左右输入变化回调"),
            DocApiRow("separator", "String", "\"to\"", "中间分隔符文本"),
            DocApiRow("placeholderStart / placeholderEnd", "String", "\"\"", "左右占位文本"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Tiny/Small/Medium/Large）"),
            DocApiRow("status", "NativeStatus", "Default", "状态（Success/Warning/Error）"),
            DocApiRow("disabled / readOnly", "Boolean", "false", "禁用与只读"),
            DocApiRow("round", "Boolean", "false", "胶囊圆角"),
            DocApiRow("clearable", "Boolean", "false", "显示清空按钮"),
            DocApiRow("allowInput", "((String) -> Boolean)?", "null", "输入前校验"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onEnter", "(() -> Unit)?", "null", "任一输入按下 Enter 回调"),
        ),
    )

    DocApiSection(
        title = "NativeTextArea API",
        rows = listOf(
            DocApiRow("value", "String", "-", "输入值"),
            DocApiRow("onValueChange", "(String) -> Unit", "-", "输入变化回调"),
            DocApiRow("rows", "Int", "3", "固定行数"),
            DocApiRow("autosize", "Boolean", "false", "自动高度"),
            DocApiRow("minRows / maxRows", "Int", "3 / 6", "自动高度上下界"),
            DocApiRow("showCount", "Boolean", "false", "显示计数"),
            DocApiRow("maxLength", "Int?", "null", "最大长度"),
            DocApiRow("controller", "NativeInputController?", "null", "实例控制器"),
            DocApiRow("其他参数", "同 NativeTextField", "-", "其余参数行为一致"),
        ),
        eventRows = listOf(
            DocApiRow("onEnter", "(() -> Unit)?", "null", "按下 Enter 回调"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点事件"),
            DocApiRow("onFocusChange", "((Boolean) -> Unit)?", "null", "焦点变化回调"),
        ),
    )

    DocSummarySection(
        summary = "Input 页面已形成“能力点 -> 示例 -> API”闭环，单行与多行都支持完整受控与手动操作。",
        highlights = listOf(
            "成对值、事件、实例控制、输入约束都提供了可运行示例代码。",
            "TextField / PairInput / TextArea 三套 API 在术语和参数语义上保持统一。",
            "前后插槽、状态、预览态、计数规则等细节已在卡片中独立展示；数字输入已拆到 Input Number 独立页面。",
        ),
    )
}
