package xyz.labmem.compose.nativeui.debug

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.inspection.NativeInspectionNode
import xyz.labmem.compose.nativeui.inspection.NativeInspectionValue
import xyz.labmem.compose.nativeui.theme.NativeComponentThemeOverrides
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.roundToInt

/** An additional page hosted by [NativeDevTools]. */
interface NativeDevToolsExtension {
    val id: String
    val title: String
    val order: Int

    @Composable
    fun Content()
}

private enum class NativeDevToolsBuiltInPage(val id: String) {
    Components("components"),
    Layout("layout"),
    Compose("compose"),
    Theme("theme"),
}

private data class NativeDevToolsPage(
    val id: String,
    val title: String,
    val extension: NativeDevToolsExtension? = null,
)

/**
 * NativeUI's optional in-app debug panel. It only inspects registered NativeUI
 * nodes and explicit `Modifier.nativeInspectable` nodes; it is not an IDE
 * Layout Inspector replacement and does not expose Compose internals.
 */
@Composable
fun NativeDevTools(
    show: Boolean,
    onShowChange: (Boolean) -> Unit,
    inspectionState: NativeInspectionState,
    extensions: List<NativeDevToolsExtension> = emptyList(),
    modifier: Modifier = Modifier,
    sampleIntervalMillis: Long = 500L,
) {
    if (!show) return

    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    val pages = remember(extensions, locale) {
        listOf(
            NativeDevToolsPage("components", locale.t("devTools.components", fallback = "Components")),
            NativeDevToolsPage("layout", locale.t("devTools.layout", fallback = "Layout")),
            NativeDevToolsPage("compose", locale.t("devTools.compose", fallback = "Compose")),
            NativeDevToolsPage("theme", locale.t("devTools.theme", fallback = "Theme")),
        ) + extensions
            .distinctBy { it.id }
            .filter { extension -> extension.id !in NativeDevToolsBuiltInPage.entries.map { it.id } }
            .sortedWith(compareBy<NativeDevToolsExtension> { it.order }.thenBy { it.id })
            .map { NativeDevToolsPage(it.id, it.title, it) }
    }
    var selectedPageId by remember { mutableStateOf(NativeDevToolsBuiltInPage.Components.id) }
    val selectedPage = pages.firstOrNull { it.id == selectedPageId } ?: pages.first()

    LaunchedEffect(inspectionState, sampleIntervalMillis) {
        val interval = sampleIntervalMillis.coerceAtLeast(100L)
        while (true) {
            inspectionState.sampleCompositionStats()
            delay(interval)
        }
    }

    Column(
        modifier = modifier
            .widthIn(min = 320.dp, max = 560.dp)
            .fillMaxHeight()
            .background(palette.card)
            .border(1.dp, palette.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DevToolsText(
                text = "Native DevTools",
                color = palette.text,
                fontSize = 15,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            DevToolsAction(
                label = locale.t("devTools.close", fallback = "Close"),
                onClick = { onShowChange(false) },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
        ) {
            pages.forEach { page ->
                val active = page.id == selectedPage.id
                BasicText(
                    text = page.title,
                    modifier = Modifier
                        .background(if (active) palette.primary.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { selectedPageId = page.id }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    style = TextStyle(
                        color = if (active) palette.primary else palette.textMuted,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                )
            }
        }
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(palette.border))

        when (selectedPage.id) {
            NativeDevToolsBuiltInPage.Components.id -> NativeDevToolsComponentsPage(inspectionState)
            NativeDevToolsBuiltInPage.Layout.id -> NativeDevToolsLayoutPage(inspectionState)
            NativeDevToolsBuiltInPage.Compose.id -> NativeDevToolsComposePage(inspectionState)
            NativeDevToolsBuiltInPage.Theme.id -> NativeDevToolsThemePage()
            else -> Box(Modifier.fillMaxSize().padding(12.dp)) { selectedPage.extension?.Content() }
        }
    }
}

@Composable
private fun ColumnScope.NativeDevToolsComponentsPage(state: NativeInspectionState) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    var query by remember { mutableStateOf("") }
    val normalizedQuery = query.trim().lowercase()
    val nodes = state.nodes
    val byId = remember(nodes) { nodes.associateBy { it.id } }
    val filtered = if (normalizedQuery.isEmpty()) nodes else nodes.filter { node ->
        node.component.lowercase().contains(normalizedQuery) ||
            node.part?.lowercase()?.contains(normalizedQuery) == true ||
            node.stableKey?.lowercase()?.contains(normalizedQuery) == true
    }

    BasicTextField(
        value = query,
        onValueChange = { query = it },
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .border(1.dp, palette.border)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        singleLine = true,
        textStyle = TextStyle(color = palette.text, fontSize = 12.sp),
        decorationBox = { input ->
            Box {
                if (query.isEmpty()) {
                    DevToolsText(locale.t("devTools.search", fallback = "Search components"), palette.textMuted, 12)
                }
                input()
            }
        },
    )
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        filtered.forEach { node ->
            val depth = nativeDevToolsNodeDepth(node, byId)
            val selected = state.selectedNodeId == node.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (selected) palette.primary.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable { state.select(node.id) }
                    .padding(start = (8 + depth * 14).dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DevToolsText(
                    text = buildString {
                        append(node.component)
                        node.part?.let { append('.').append(it) }
                    },
                    color = if (selected) palette.primary else palette.text,
                    fontSize = 12,
                    modifier = Modifier.weight(1f),
                )
                node.stableKey?.let {
                    DevToolsText(it, palette.textMuted, 10, maxLines = 1, modifier = Modifier.widthIn(max = 110.dp))
                }
            }
        }
        if (filtered.isEmpty()) {
            DevToolsText(
                locale.t("devTools.noNodes", fallback = "No matching registered nodes"),
                palette.textMuted,
                12,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@Composable
private fun ColumnScope.NativeDevToolsLayoutPage(state: NativeInspectionState) {
    val locale = NativeThemeDefaults.locale
    val node = state.selectedNode
    DevToolsScrollablePage {
        DevToolsSection(locale.t("devTools.selection", fallback = "Selection")) {
            DevToolsProperty("node", node?.let { "${it.component}.${it.part ?: "root"}" } ?: "-")
            DevToolsProperty("rootId", node?.rootId ?: "-")
            DevToolsProperty("parentId", node?.parentId ?: "-")
            DevToolsProperty("mounted", (node != null).toString())
            DevToolsProperty("visibleBounds", (node?.boundsInWindow?.isEmpty == false).toString())
        }
        DevToolsSection(locale.t("devTools.coordinates", fallback = "Window coordinates")) {
            val bounds = node?.boundsInWindow
            DevToolsProperty("x", bounds?.left?.nativeDevToolsNumber() ?: "-")
            DevToolsProperty("y", bounds?.top?.nativeDevToolsNumber() ?: "-")
            DevToolsProperty("width", bounds?.width?.nativeDevToolsNumber() ?: "-")
            DevToolsProperty("height", bounds?.height?.nativeDevToolsNumber() ?: "-")
        }
        DevToolsSection(locale.t("devTools.safeProperties", fallback = "Safe properties")) {
            node?.properties?.forEach { (name, value) -> DevToolsProperty(name, value.nativeDevToolsText()) }
            if (node?.properties.isNullOrEmpty()) DevToolsProperty("-", "-")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DevToolsAction(
                label = if (state.selectionMode) {
                    locale.t("devTools.stopSelecting", fallback = "Stop selecting")
                } else {
                    locale.t("devTools.selectComponent", fallback = "Select component")
                },
                onClick = { state.setSelectionMode(!state.selectionMode) },
            )
            DevToolsAction(locale.t("devTools.clear", fallback = "Clear"), state::clearSelection)
        }
    }
}

@Composable
private fun ColumnScope.NativeDevToolsComposePage(state: NativeInspectionState) {
    val locale = NativeThemeDefaults.locale
    val summary = state.compositionSummary
    val selected = state.selectedNode?.composition
    DevToolsScrollablePage {
        DevToolsSection(locale.t("devTools.instrumentation", fallback = "Library instrumentation")) {
            DevToolsProperty("mountedNodes", summary.mountedNodes.toString())
            DevToolsProperty("compositionPasses", summary.compositionPasses.toString())
            DevToolsProperty("estimatedRecompositions", summary.estimatedRecompositionPasses.toString())
            DevToolsProperty("layoutPasses", summary.layoutPasses.toString())
            DevToolsProperty("drawPasses", summary.drawPasses.toString())
            DevToolsProperty("mountCount", summary.mountCount.toString())
            DevToolsProperty("disposeCount", summary.disposeCount.toString())
            DevToolsProperty("hottestPassesPerSecond1s", summary.hottestPassesPerSecond.nativeDevToolsNumber())
            DevToolsProperty("hottestPassesPerSecond5s", summary.hottestFiveSecondAverage.nativeDevToolsNumber())
        }
        DevToolsSection(locale.t("devTools.selectedNode", fallback = "Selected node")) {
            DevToolsProperty("compositionPasses", selected?.compositionPasses?.toString() ?: "-")
            DevToolsProperty("estimatedRecompositions", selected?.estimatedRecompositionPasses?.toString() ?: "-")
            DevToolsProperty("layoutPasses", selected?.layoutPasses?.toString() ?: "-")
            DevToolsProperty("drawPasses", selected?.drawPasses?.toString() ?: "-")
            DevToolsProperty("passesPerSecond1s", selected?.passesPerSecond?.nativeDevToolsNumber() ?: "-")
            DevToolsProperty("passesPerSecond5s", selected?.passesPerSecondFiveSecondAverage?.nativeDevToolsNumber() ?: "-")
            DevToolsProperty("firstComposedAtMillis", selected?.firstComposedAtMillis?.toString() ?: "-")
            DevToolsProperty("lastComposedAtMillis", selected?.lastComposedAtMillis?.toString() ?: "-")
            DevToolsProperty("accuracy", selected?.accuracy?.name ?: "-")
        }
        if ((selected?.passesPerSecond ?: 0.0) >= 30.0) {
            DevToolsText(
                text = locale.t(
                    "devTools.highFrequency",
                    fallback = "This node is composing at least 30 times per second.",
                ),
                color = NativeThemeDefaults.palette.warning,
                fontSize = 11,
            )
        }
        DevToolsText(
            text = locale.t(
                "devTools.composeLimit",
                fallback = "Estimates do not expose state sources, compiler skip causes, Slot Table data, or arbitrary Modifier nodes.",
            ),
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 11,
        )
    }
}

@Composable
private fun ColumnScope.NativeDevToolsThemePage() {
    val config = NativeThemeDefaults.config
    val palette = config.palette
    val semantic = config.semantic
    val locale = NativeThemeDefaults.locale
    DevToolsScrollablePage {
        DevToolsSection(locale.t("devTools.effectivePalette", fallback = "Effective palette")) {
            DevToolsProperty("isDark", palette.isDark.toString())
            nativeDevToolsPaletteValues(palette).forEach { (name, value) -> DevToolsColorProperty(name, value) }
        }
        DevToolsSection(locale.t("devTools.semanticTokens", fallback = "Semantic tokens")) {
            DevToolsColorProperty("button.primaryTone.accent", semantic.button.primaryTone.accent)
            DevToolsColorProperty("input.focusRing", semantic.input.focusRing)
            DevToolsColorProperty("select.optionSelectedBackground", semantic.select.optionSelectedBackground)
            DevToolsColorProperty("menu.itemActive", semantic.menu.itemActive)
            DevToolsColorProperty("switch.focusRing", semantic.switch.focusRing)
            DevToolsColorProperty("checkbox.focusRing", semantic.checkbox.focusRing)
            DevToolsColorProperty("tabs.lineSelectedIndicator", semantic.tabs.lineSelectedIndicator)
            DevToolsColorProperty("tree.dropMark", semantic.tree.dropMark)
            DevToolsColorProperty("scrollbar.color", semantic.scrollbar.color)
            DevToolsColorProperty("card.borderColor", semantic.card.borderColor)
        }
        DevToolsSection(locale.t("devTools.componentOverrides", fallback = "Component overrides")) {
            val names = nativeDevToolsComponentOverrideNames(config.themeOverrides.componentThemeOverrides)
            DevToolsProperty("active", names.ifEmpty { listOf("-") }.joinToString())
        }
    }
}

@Composable
private fun DevToolsScrollablePage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

@Composable
private fun DevToolsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        DevToolsText(title, NativeThemeDefaults.palette.text, 12, FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun DevToolsProperty(name: String, value: String) {
    val palette = NativeThemeDefaults.palette
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DevToolsText(name, palette.textMuted, 11, modifier = Modifier.weight(0.46f))
        DevToolsText(value, palette.text, 11, modifier = Modifier.weight(0.54f))
    }
}

@Composable
private fun DevToolsColorProperty(name: String, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        DevToolsText(name, NativeThemeDefaults.palette.textMuted, 11, modifier = Modifier.weight(1f))
        Spacer(Modifier.size(12.dp).background(color).border(1.dp, NativeThemeDefaults.palette.border))
        DevToolsText(color.nativeDevToolsHex(), NativeThemeDefaults.palette.text, 11)
    }
}

@Composable
private fun DevToolsAction(label: String, onClick: () -> Unit) {
    val palette = NativeThemeDefaults.palette
    BasicText(
        text = label,
        modifier = Modifier
            .border(1.dp, palette.border)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        style = TextStyle(color = palette.text, fontSize = 11.sp),
    )
}

@Composable
private fun DevToolsText(
    text: String,
    color: Color,
    fontSize: Int,
    fontWeight: FontWeight = FontWeight.Normal,
    maxLines: Int = Int.MAX_VALUE,
    modifier: Modifier = Modifier,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(color = color, fontSize = fontSize.sp, fontWeight = fontWeight),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun nativeDevToolsNodeDepth(
    node: NativeInspectionNode,
    byId: Map<String, NativeInspectionNode>,
): Int {
    var depth = 0
    var parentId = node.parentId
    val visited = mutableSetOf<String>()
    while (parentId != null && visited.add(parentId)) {
        val parent = byId[parentId] ?: break
        if (parent.rootId != node.rootId) break
        depth += 1
        parentId = parent.parentId
    }
    return depth
}

private fun NativeInspectionValue.nativeDevToolsText(): String = when (this) {
    is NativeInspectionValue.Text -> value
    is NativeInspectionValue.BooleanValue -> value.toString()
    is NativeInspectionValue.NumberValue -> "${value.nativeDevToolsNumber()}${unit?.let { " $it" }.orEmpty()}"
    is NativeInspectionValue.Choice -> value
    NativeInspectionValue.Redacted -> "<redacted>"
}

private fun Number.nativeDevToolsNumber(): String {
    val value = toDouble()
    return if (value % 1.0 == 0.0) value.toLong().toString() else ((value * 100.0).roundToInt() / 100.0).toString()
}

private fun Color.nativeDevToolsHex(): String {
    fun channel(value: Float): String = (value.coerceIn(0f, 1f) * 255f).roundToInt().toString(16).padStart(2, '0').uppercase()
    return "#${channel(alpha)}${channel(red)}${channel(green)}${channel(blue)}"
}

private fun nativeDevToolsPaletteValues(palette: xyz.labmem.compose.nativeui.theme.NativePalette): List<Pair<String, Color>> = listOf(
    "body" to palette.body,
    "card" to palette.card,
    "cardAlt" to palette.cardAlt,
    "cardPressed" to palette.cardPressed,
    "border" to palette.border,
    "borderHover" to palette.borderHover,
    "text" to palette.text,
    "textMuted" to palette.textMuted,
    "textDisabled" to palette.textDisabled,
    "primary" to palette.primary,
    "primaryHover" to palette.primaryHover,
    "primaryPressed" to palette.primaryPressed,
    "primarySuppl" to palette.primarySuppl,
    "info" to palette.info,
    "success" to palette.success,
    "warning" to palette.warning,
    "error" to palette.error,
    "shadow" to palette.shadow,
)

internal fun nativeDevToolsComponentOverrideNames(overrides: NativeComponentThemeOverrides?): List<String> {
    if (overrides == null) return emptyList()
    return buildList {
        if (overrides.button != null) add("button")
        if (overrides.input != null) add("input")
        if (overrides.select != null) add("select")
        if (overrides.tag != null) add("tag")
        if (overrides.dropdown != null) add("dropdown")
        if (overrides.menu != null) add("menu")
        if (overrides.switch != null) add("switch")
        if (overrides.slider != null) add("slider")
        if (overrides.checkbox != null) add("checkbox")
        if (overrides.radio != null) add("radio")
        if (overrides.rate != null) add("rate")
        if (overrides.tabs != null) add("tabs")
        if (overrides.message != null) add("message")
        if (overrides.notification != null) add("notification")
        if (overrides.dialog != null) add("dialog")
        if (overrides.modal != null) add("modal")
        if (overrides.drawer != null) add("drawer")
        if (overrides.popover != null) add("popover")
        if (overrides.tooltip != null) add("tooltip")
        if (overrides.popconfirm != null) add("popconfirm")
        if (overrides.split != null) add("split")
        if (overrides.tree != null) add("tree")
        if (overrides.transfer != null) add("transfer")
        if (overrides.upload != null) add("upload")
        if (overrides.scrollbar != null) add("scrollbar")
        if (overrides.card != null) add("card")
        if (overrides.skeleton != null) add("skeleton")
        if (overrides.carousel != null) add("carousel")
        if (overrides.gradientText != null) add("gradientText")
        if (overrides.highlight != null) add("highlight")
        if (overrides.pageHeader != null) add("pageHeader")
        if (overrides.watermark != null) add("watermark")
        if (overrides.backTop != null) add("backTop")
        if (overrides.floatButton != null) add("floatButton")
        if (overrides.breadcrumb != null) add("breadcrumb")
        if (overrides.anchor != null) add("anchor")
        if (overrides.avatar != null) add("avatar")
        if (overrides.divider != null) add("divider")
        if (overrides.thing != null) add("thing")
        if (overrides.descriptions != null) add("descriptions")
        if (overrides.statistic != null) add("statistic")
        if (overrides.timeline != null) add("timeline")
        if (overrides.steps != null) add("steps")
        if (overrides.loadingBar != null) add("loadingBar")
        if (overrides.code != null) add("code")
        if (overrides.log != null) add("log")
        if (overrides.qrCode != null) add("qrCode")
        if (overrides.calendar != null) add("calendar")
        if (overrides.pagination != null) add("pagination")
        if (overrides.table != null) add("table")
        if (overrides.dataTable != null) add("dataTable")
        if (overrides.collapse != null) add("collapse")
        if (overrides.list != null) add("list")
        if (overrides.badge != null) add("badge")
        if (overrides.result != null) add("result")
        if (overrides.progress != null) add("progress")
        if (overrides.alert != null) add("alert")
        if (overrides.typography != null) add("typography")
        if (overrides.heatmap != null) add("heatmap")
    }
}
