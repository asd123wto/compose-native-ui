package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.debug.NativeDevTools
import xyz.labmem.compose.nativeui.debug.NativeInspectionHost
import xyz.labmem.compose.nativeui.debug.NativeInspectionOverlay
import xyz.labmem.compose.nativeui.debug.rememberNativeInspectionState
import xyz.labmem.compose.nativeui.inspection.NativeInspectionValue
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private const val InspectorDemoRootId = "customization-inspector"

@Composable
internal fun inspectorCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.inspector.cardTitle", fallback = "组件选择与边界高亮"),
        description = locale.demoMessage(
            "demo.customization.inspector.cardDescription",
            fallback = "开启选择后命中最深公开节点；输入内容始终脱敏。",
        ),
        code = { inspectorCustomizationCode() },
        titleKey = "demo.customization.inspector.cardTitle",
        descriptionKey = "demo.customization.inspector.cardDescription",
    ) {
        val inspectionState = rememberNativeInspectionState()
        var inputValue by remember { mutableStateOf("") }
        var checked by remember { mutableStateOf(true) }
        var selected by remember { mutableStateOf<String?>("design") }
        var showDevTools by remember { mutableStateOf(false) }
        val selectedNode = inspectionState.selectedNode

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NativeButton(
                    text = if (inspectionState.selectionMode) {
                        locale.demoMessage("demo.customization.inspector.stopSelecting", fallback = "退出选择")
                    } else {
                        locale.demoMessage("demo.customization.inspector.startSelecting", fallback = "选择组件")
                    },
                    onClick = { inspectionState.setSelectionMode(!inspectionState.selectionMode) },
                )
                NativeButton(
                    text = locale.demoMessage("demo.customization.inspector.clearSelection", fallback = "清除选择"),
                    onClick = inspectionState::clearSelection,
                )
                NativeButton(
                    text = locale.demoMessage("demo.customization.inspector.openDevTools", fallback = "打开 DevTools"),
                    onClick = { showDevTools = true },
                )
                Text(
                    text = locale.demoMessage(
                        "demo.customization.inspector.nodeCount",
                        fallback = "节点 {count}",
                        args = mapOf("count" to inspectionState.nodes.size),
                    ),
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(palette.cardAlt)
                    .border(1.dp, palette.border, RoundedCornerShape(6.dp)),
            ) {
                NativeInspectionHost(
                    enabled = true,
                    state = inspectionState,
                    rootId = InspectorDemoRootId,
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NativeCard(
                            title = locale.demoMessage("demo.customization.inspector.sampleTitle", fallback = "检查工作区"),
                            size = xyz.labmem.compose.nativeui.core.NativeCardSize.Small,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                NativeButton(
                                    text = locale.demoMessage("demo.customization.inspector.sampleAction", fallback = "运行"),
                                    onClick = {},
                                )
                                NativeCheckbox(
                                    checked = checked,
                                    onCheckedChange = { checked = it },
                                    label = locale.demoMessage("demo.customization.inspector.sampleCheck", fallback = "启用检查"),
                                )
                            }
                        }
                        NativeTextField(
                            value = inputValue,
                            onValueChange = { inputValue = it },
                            placeholder = locale.demoMessage("demo.customization.inspector.sampleInput", fallback = "敏感输入不会被采集"),
                        )
                        NativeSelect(
                            options = listOf(
                                NativeSelectOption("Design", "design"),
                                NativeSelectOption("Code", "code"),
                            ),
                            value = selected,
                            onValueChange = { selected = it },
                        )
                    }
                }
                NativeInspectionOverlay(
                    state = inspectionState,
                    rootId = InspectorDemoRootId,
                    modifier = Modifier.fillMaxSize().zIndex(10f),
                )
                NativeDevTools(
                    show = showDevTools,
                    onShowChange = { showDevTools = it },
                    inspectionState = inspectionState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(minOf(maxWidth * 0.94f, 390.dp))
                        .zIndex(20f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                InspectorValue(
                    label = locale.demoMessage("demo.customization.inspector.selectedNode", fallback = "选中节点"),
                    value = selectedNode?.let { node ->
                        listOfNotNull(node.component, node.part, node.stableKey).joinToString(" / ")
                    } ?: locale.demoMessage("demo.customization.inspector.none", fallback = "未选择"),
                    modifier = Modifier.weight(1f),
                )
                InspectorValue(
                    label = locale.demoMessage("demo.customization.inspector.properties", fallback = "安全属性"),
                    value = selectedNode?.properties
                        ?.entries
                        ?.joinToString { (name, value) -> "$name=${inspectionValueText(value)}" }
                        ?.ifBlank { "-" }
                        ?: "-",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun InspectorValue(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = NativeThemeDefaults.palette
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = label, color = palette.textMuted, fontSize = 12.sp)
        Text(text = value, color = palette.text, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

private fun inspectionValueText(value: NativeInspectionValue): String = when (value) {
    is NativeInspectionValue.Text -> value.value
    is NativeInspectionValue.BooleanValue -> value.value.toString()
    is NativeInspectionValue.NumberValue -> buildString {
        append(value.value)
        value.unit?.let { append(' ').append(it) }
    }
    is NativeInspectionValue.Choice -> value.value
    NativeInspectionValue.Redacted -> "<redacted>"
}

private fun inspectorCustomizationCode(): String = """
val state = rememberNativeInspectionState()
var showDevTools by remember { mutableStateOf(false) }

Box {
    NativeInspectionHost(enabled = true, state = state, rootId = "main-window") {
        NativeCard(title = "Workspace") {
            NativeButton(text = "Run", onClick = {})
        }
    }
    NativeInspectionOverlay(state = state, rootId = "main-window")
    NativeDevTools(
        show = showDevTools,
        onShowChange = { showDevTools = it },
        inspectionState = state,
    )
}
""".trimIndent()
