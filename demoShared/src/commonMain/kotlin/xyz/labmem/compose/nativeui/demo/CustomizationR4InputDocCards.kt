package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val R4InputAccent = Color(0xFFB45309)
private val R4InputAccentSoft = Color(0x1AF59E0B)

@Composable
private fun r4InputCustomizationCard(
    componentKey: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = { customizationScopedTokenCode(code) },
        titleKey = "demo.customization.$componentKey.card.title",
        descriptionKey = "demo.customization.$componentKey.card.description",
    ) {
        CustomizationDemoBlock(
            title = locale.demoMessage(
                "demo.customization.$componentKey.demo.title",
                fallback = "输入部件样式与事件",
            ),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "内置值更新先执行，再派发命中 part 与组件 root。",
            ),
            content = { CustomizationScopedTokenDemo(content = content) },
        )
    }
}

@Composable
private fun R4InputStatus(text: String) {
    val palette = NativeThemeDefaults.palette
    androidx.compose.material3.Text(
        text = text,
        color = palette.textMuted,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

private fun r4InputPartModifier(active: Boolean): Modifier = Modifier
    .background(if (active) R4InputAccentSoft else Color.Transparent, RoundedCornerShape(5.dp))
    .border(
        width = if (active) 2.dp else 1.dp,
        color = R4InputAccent.copy(alpha = if (active) 0.9f else 0.35f),
        shape = RoundedCornerShape(5.dp),
    )

@Composable
internal fun dynamicInputCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "dynamic-input",
        title = "DynamicInput 个性化",
        description = "每行使用稳定 rowKey，内容区和新增、删除、排序操作分别登记。",
        code = """
NativeDynamicInput(
    value = values,
    controlled = true,
    onUpdateValue = { values = it },
    style = NativeDynamicInputStyle(
        item = NativeDynamicInputPartStyle { state ->
            Modifier.border(1.dp, Color(0xFFB45309), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeDynamicInputInteractions(
        add = NativeDynamicInputPartInteractions { scope ->
            NativeInteractions(onClick = { /* scope.rowKey */ })
        },
    ),
)
""".trimIndent(),
    ) {
        var values by remember { mutableStateOf<List<Any?>>(listOf("Alpha", "Beta")) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeDynamicInput(
                value = values,
                controlled = true,
                onUpdateValue = { values = it },
                min = 1,
                showSortButton = true,
                style = NativeDynamicInputStyle(
                    item = NativeDynamicInputPartStyle { r4InputPartModifier(it.hovered) },
                    action = NativeDynamicInputPartStyle { Modifier.padding(start = 6.dp) },
                ),
                interactions = NativeDynamicInputInteractions(
                    add = NativeDynamicInputPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "add row=${scope.rowKey}" })
                    },
                    remove = NativeDynamicInputPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "remove row=${scope.rowKey}" })
                    },
                ),
            )
            R4InputStatus(status)
        }
    }
}

@Composable
internal fun dynamicTagsCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "dynamic-tags",
        title = "DynamicTags 个性化",
        description = "String 和 NativeDynamicTagsOption 提供稳定 tag identity，输入与触发器独立登记。",
        code = """
NativeDynamicTags(
    value = tags,
    controlled = true,
    onUpdateValue = { tags = it },
    style = NativeDynamicTagsStyle(
        tag = NativeDynamicTagsPartStyle { state ->
            Modifier.background(Color(0x1AF59E0B), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeDynamicTagsInteractions(
        tag = NativeDynamicTagsPartInteractions { scope ->
            NativeInteractions(onClick = { /* scope.tagKey */ })
        },
    ),
)
""".trimIndent(),
    ) {
        var tags by remember { mutableStateOf<List<Any>>(listOf("Compose", NativeDynamicTagsOption("NativeUI", "nativeui"))) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeDynamicTags(
                value = tags,
                controlled = true,
                onUpdateValue = { tags = it },
                style = NativeDynamicTagsStyle(
                    tag = NativeDynamicTagsPartStyle { r4InputPartModifier(it.hovered) },
                    trigger = NativeDynamicTagsPartStyle { r4InputPartModifier(it.active) },
                ),
                interactions = NativeDynamicTagsInteractions(
                    tag = NativeDynamicTagsPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "tag=${scope.tagKey ?: scope.index}" })
                    },
                    trigger = NativeInteractions(onClick = { status = "trigger" }),
                ),
            )
            R4InputStatus(status)
        }
    }
}

@Composable
internal fun formCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "form",
        title = "Form 个性化",
        description = "root/item/label/content/feedback 保留 Form 验证与 path 业务身份。",
        code = """
NativeForm(
    style = NativeFormStyle(
        item = NativeFormPartStyle { Modifier.padding(8.dp) },
        label = NativeFormPartStyle { Modifier.background(Color(0x1AF59E0B)) },
    ),
    interactions = NativeFormInteractions(
        label = NativeFormPartInteractions { scope ->
            NativeInteractions(onClick = { /* scope.path */ })
        },
    ),
) { NativeFormItem(label = "Name", path = "name") { /* input */ } }
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf("") }
        var status by remember { mutableStateOf(waiting) }
        NativeForm(
            style = NativeFormStyle(
                item = NativeFormPartStyle { r4InputPartModifier(it.hovered).padding(8.dp) },
                label = NativeFormPartStyle { Modifier.background(R4InputAccentSoft, RoundedCornerShape(4.dp)) },
                feedback = NativeFormPartStyle { Modifier.padding(horizontal = 4.dp) },
            ),
            interactions = NativeFormInteractions(
                label = NativeFormPartInteractions { scope ->
                    NativeInteractions(onClick = { status = "label path=${scope.path}" })
                },
                content = NativeFormPartInteractions { scope ->
                    NativeInteractions(onContextClick = { status = "content path=${scope.path}" })
                },
            ),
        ) {
            NativeFormItem(label = "Name", path = "name", feedback = "Form feedback") { state ->
                NativeTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    status = state.inputStatus,
                )
            }
        }
        R4InputStatus(status)
    }
}

@Composable
internal fun inputNumberCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "input-number",
        title = "InputNumber 个性化",
        description = "输入底座的 root/input/prefix/suffix/clear 与增减按钮共享实时状态。",
        code = """
NativeInputNumber(
    value = value,
    onValueChange = { value = it },
    style = NativeInputNumberStyle(
        root = NativeInputNumberPartStyle { state ->
            Modifier.border(2.dp, Color(0xFFB45309), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeInputNumberInteractions(
        add = NativeInteractions(onClick = {}),
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<Double?>(8.0) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeInputNumber(
                value = value,
                onValueChange = { value = it },
                min = 0.0,
                max = 20.0,
                style = NativeInputNumberStyle(
                    root = NativeInputNumberPartStyle { r4InputPartModifier(it.focused || it.hovered) },
                    add = NativeInputNumberPartStyle { r4InputPartModifier(it.pressed) },
                    minus = NativeInputNumberPartStyle { r4InputPartModifier(it.pressed) },
                ),
                interactions = NativeInputNumberInteractions(
                    add = NativeInteractions(onClick = { status = "add -> $value" }),
                    minus = NativeInteractions(onClick = { status = "minus -> $value" }),
                ),
            )
            R4InputStatus(status)
        }
    }
}

@Composable
internal fun inputOtpCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "input-otp",
        title = "Input OTP 个性化",
        description = "每个 cell 使用 index identity，并公开 filled、masked、status 与真实焦点。",
        code = """
NativeInputOtp(
    value = value,
    onUpdateValue = { next, _ -> value = next },
    style = NativeInputOtpStyle(
        cell = NativeInputOtpPartStyle { state ->
            Modifier.border(2.dp, Color(0xFFB45309), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeInputOtpInteractions(
        cell = NativeInputOtpPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf(listOf("1", "", "", "")) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeInputOtp(
                value = value,
                length = 4,
                onUpdateValue = { next, _ -> value = next },
                style = NativeInputOtpStyle(
                    cell = NativeInputOtpPartStyle { r4InputPartModifier(it.focused || it.filled) },
                ),
                interactions = NativeInputOtpInteractions(
                    cell = NativeInputOtpPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "cell=${scope.index}" })
                    },
                ),
            )
            R4InputStatus(status)
        }
    }
}

@Composable
internal fun rateCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "rate",
        title = "Rate 个性化",
        description = "item 与真实 icon 分开登记，评分更新或清空后再派发命中事件。",
        code = """
NativeRate(
    value = value,
    controlled = true,
    onUpdateValue = { value = it },
    style = NativeRateStyle(
        icon = NativeRatePartStyle { state ->
            Modifier.background(Color(0x1AF59E0B), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeRateInteractions(
        item = NativeRatePartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value by remember { mutableStateOf<Float?>(3f) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeRate(
                value = value,
                controlled = true,
                allowHalf = true,
                clearable = true,
                onUpdateValue = { value = it },
                style = NativeRateStyle(
                    item = NativeRatePartStyle { r4InputPartModifier(it.hovered || it.active) },
                    icon = NativeRatePartStyle { Modifier.padding(2.dp) },
                ),
                interactions = NativeRateInteractions(
                    item = NativeRatePartInteractions { scope ->
                        NativeInteractions(onClick = { status = "item=${scope.index}, value=$value" })
                    },
                    icon = NativeRatePartInteractions { scope ->
                        NativeInteractions(onClick = { status = "icon=${scope.index}, value=$value" })
                    },
                ),
            )
            R4InputStatus(status)
        }
    }
}

@Composable
internal fun sliderCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "slider",
        title = "Slider 个性化",
        description = "rail/fill/thumb/mark/markLabel/tooltip 都绑定真实布局，重复节点携带 index 或 value。",
        code = """
NativeSlider(
    value = value,
    controlled = true,
    onValueChange = { value = it },
    style = NativeSliderStyle(
        thumb = NativeSliderPartStyle { state ->
            Modifier.border(2.dp, Color(0xFFB45309), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeSliderInteractions(
        thumb = NativeSliderPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        var value: NativeSliderValue by remember { mutableStateOf(NativeSliderSingleValue(35f)) }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeSlider(
                value = value,
                controlled = true,
                onValueChange = { value = it },
                marks = mapOf(0f to NativeSliderMark.text("0"), 50f to NativeSliderMark.text("50"), 100f to NativeSliderMark.text("100")),
                style = NativeSliderStyle(
                    rail = NativeSliderPartStyle { r4InputPartModifier(it.hovered || it.dragging) },
                    thumb = NativeSliderPartStyle { r4InputPartModifier(it.focused || it.active) },
                    markLabel = NativeSliderPartStyle { if (it.selected) Modifier.background(R4InputAccentSoft) else Modifier },
                ),
                interactions = NativeSliderInteractions(
                    thumb = NativeSliderPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "thumb=${scope.index}, value=${scope.value}" })
                    },
                    markLabel = NativeSliderPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "mark=${scope.value}" })
                    },
                ),
            )
            R4InputStatus(status)
        }
    }
}

@Composable
internal fun uploadCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    return r4InputCustomizationCard(
        componentKey = "upload",
        title = "Upload 个性化",
        description = "trigger/dragger、文件列表、file/name/action/progress 使用稳定 fileId 与强类型 action。",
        code = """
NativeUpload(
    defaultFileList = files,
    showTrigger = false,
    style = NativeUploadStyle(
        file = NativeUploadPartStyle { state ->
            Modifier.border(1.dp, Color(0xFFB45309), RoundedCornerShape(5.dp))
        },
    ),
    interactions = NativeUploadInteractions(
        action = NativeUploadPartInteractions { scope -> NativeInteractions(onClick = {}) },
    ),
)
""".trimIndent(),
    ) {
        val files = remember {
            listOf(
                NativeUploadFileInfo(id = "r4-uploading", name = "design-spec.pdf", status = NativeUploadFileStatus.Uploading, percentage = 62),
                NativeUploadFileInfo(id = "r4-finished", name = "tokens.json", status = NativeUploadFileStatus.Finished),
            )
        }
        var status by remember { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeUpload(
                defaultFileList = files,
                defaultUpload = false,
                showTrigger = false,
                showDownloadButton = false,
                style = NativeUploadStyle(
                    file = NativeUploadPartStyle { r4InputPartModifier(it.hovered) },
                    action = NativeUploadPartStyle { r4InputPartModifier(it.pressed) },
                    progress = NativeUploadPartStyle { Modifier.padding(horizontal = 4.dp) },
                ),
                interactions = NativeUploadInteractions(
                    file = NativeUploadPartInteractions { scope ->
                        NativeInteractions(onContextClick = { status = "file=${scope.fileId}" })
                    },
                    action = NativeUploadPartInteractions { scope ->
                        NativeInteractions(onClick = { status = "action=${scope.action}, file=${scope.fileId}" })
                    },
                ),
            )
            R4InputStatus(status)
        }
    }
}
