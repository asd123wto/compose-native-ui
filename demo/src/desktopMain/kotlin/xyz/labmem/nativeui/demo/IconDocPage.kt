package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonType
import xyz.labmem.nativeui.components.NativeIcon
import xyz.labmem.nativeui.components.NativeIconWrapper
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSelectOption
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativexicons.NativeXIcon
import xyz.labmem.nativexicons.NativeXIconRef
import xyz.labmem.nativexicons.NativeXIcons

@Composable
fun IconPageAdvanced() {
    DocPageHeader(
        title = "图标 Icon",
        subtitle = "按 Naive UI icon 的 zhCN demo 与 API 实现，并补充全量 xicons 图标预览选择。",
    )

    DocIntroSection(
        summary = "NativeIcon 对齐 Naive UI 的 n-icon。xicons 全量 SVG 现在以单 bundle 形式打包，运行时先安装到本地缓存，再按需读取。",
        notes = listOf(
            "进入 Icon 页不会立刻读取全量 manifest，只有点击“加载图标库”后才会访问 NativeXIcons.all。",
            "Naive UI 的 component: Component 在 Compose 侧对应为 DrawableResource 或 NativeXIcon 图标引用。",
            "全量图标资源不再以 2 万多个散文件直接进入 runtime classpath。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "顺序对齐 Naive UI icon zhCN demo") {
        DocCardGrid {
            listOf(
                iconCard(
                    title = "基础用法",
                    description = "最基础的图标用法。",
                    code = basicIconCode(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        NativeIcon(size = 40.dp) {
                            DemoXIcon("ionicons5:GameControllerOutline", size = 40.dp, tint = LocalContentColor.current)
                        }
                        NativeIcon(size = 40.dp, color = Color(0xFF0E7A0D)) {
                            DemoXIcon("ionicons5:GameController", size = 40.dp, tint = LocalContentColor.current)
                        }
                        NativeIcon(size = 40.dp) {
                            DemoXIcon("ionicons5:GameController", size = 40.dp, tint = LocalContentColor.current)
                        }
                    }
                },
                iconCard(
                    title = "自定义图标",
                    description = "将自定义 SVG 放进图标中。确保 SVG 设置了 viewBox 属性。",
                    code = customIconCode(),
                ) {
                    NativeIcon(size = 40.dp) {
                        DemoXIcon("ionicons5:AddCircle", size = 40.dp, tint = LocalContentColor.current)
                    }
                },
                iconCard(
                    title = "深度",
                    description = "为了搭配不同层级的文字颜色，图标提供 depth 选项。",
                    code = depthIconCode(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        (1..5).forEach { depth ->
                            NativeIcon(size = 40.dp, depth = depth) {
                                DemoXIcon("ionicons5:CashOutline", size = 40.dp, tint = LocalContentColor.current)
                            }
                        }
                    }
                },
                iconCard(
                    title = "带背景色的图标",
                    description = "有的时候加一个背景显得没那么单调。",
                    code = iconWrapperCode(),
                ) {
                    NativeIconWrapper(size = 24.dp, borderRadius = 10.dp) {
                        NativeIcon(size = 18.dp) {
                            DemoXIcon("fluent:Checkmark16Filled", size = 18.dp, tint = LocalContentColor.current)
                        }
                    }
                },
            )
        }
    }

    NativeSection(title = "图标预览选择", subtitle = "点击后加载全量 xicons 注册表，再筛选、预览并选取图标") {
        DocCardColumn {
            listOf(
                iconCard(
                    title = "图标库预览",
                    description = "支持按包名和关键字过滤。点击“加载图标库”后再读取全量 manifest，展示前 200 个匹配结果。",
                    code = iconPickerCode(),
                ) {
                    IconPickerDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeIcon API",
        rows = listOf(
            DocApiRow("color", "Color?", "null", "图标颜色。"),
            DocApiRow("depth", "Int?", "null", "图标深度，对齐 Naive UI 的 1 到 5。"),
            DocApiRow("size", "Dp?", "null", "图标大小。Naive UI 是 number|string，Compose 侧对应为 Dp。"),
            DocApiRow("component", "DrawableResource?", "null", "要展示的 SVG 图标资源，对应 Naive UI 的 component。"),
            DocApiRow("content", "Composable slot", "null", "图标内容插槽，对应 Naive UI 默认插槽。"),
        ),
    )

    DocApiSection(
        title = "NativeIconWrapper API",
        rows = listOf(
            DocApiRow("size", "Dp", "24.dp", "容器尺寸。"),
            DocApiRow("borderRadius", "Dp", "6.dp", "圆角大小。"),
            DocApiRow("color", "Color?", "null", "背景色。默认取主题主色。"),
            DocApiRow("iconColor", "Color?", "null", "图标颜色。默认是白色。"),
        ),
    )

    DocApiSection(
        title = "NativeXIcons Registry API",
        rows = listOf(
            DocApiRow("NativeXIcons.all", "List<NativeXIconRef>", "-", "全量 xicons 图标注册表，首次访问时才会读取 manifest。"),
            DocApiRow("NativeXIcons.packs", "List<String>", "-", "当前已导入的图标包列表。"),
            DocApiRow("NativeXIcons[key]", "NativeXIconRef?", "-", "按 pack:name 获取图标，如 ionicons5:GameController。"),
            DocApiRow("NativeXIconRef.key", "String", "-", "图标唯一键，格式为 pack:name。"),
            DocApiRow("NativeXIconRef.resourcePath", "String", "-", "运行时 SVG 资源路径。"),
        ),
    )

    DocSummarySection(
        summary = "Icon 当前对齐了 Naive UI icon 页的 4 张 demo 卡，并补充了全量 xicons 图标注册表和预览选择器。",
        highlights = listOf(
            "基础用法、深度、自定义图标、图标背景容器均已接通。",
            "全量 xicons 以单 bundle 资源打包，首次运行安装到本地缓存，再按需读取。",
            "进入 Icon 页不会立刻读取 manifest，只有点击加载图标库后才会访问 NativeXIcons.all。",
        ),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconPickerDemo() {
    val palette = NativeThemeDefaults.palette
    val scope = rememberCoroutineScope()
    var libraryLoaded by remember { mutableStateOf(false) }
    var libraryLoading by remember { mutableStateOf(false) }
    var allIcons by remember { mutableStateOf<List<NativeXIconRef>>(emptyList()) }
    var packs by remember { mutableStateOf<List<String>>(emptyList()) }
    var keyword by remember { mutableStateOf("") }
    var selectedPack by remember { mutableStateOf("__all__") }
    var selectedIcon by remember { mutableStateOf<NativeXIconRef?>(null) }

    val packOptions = remember(packs) {
        listOf(NativeSelectOption(label = "全部", value = "__all__")) +
            packs.map { NativeSelectOption(label = it, value = it) }
    }

    val matchedIcons = remember(allIcons, keyword, selectedPack) {
        allIcons.filter { icon ->
            val packMatched = selectedPack == "__all__" || icon.pack == selectedPack
            val keywordMatched = keyword.isBlank() ||
                icon.name.contains(keyword, ignoreCase = true) ||
                icon.pack.contains(keyword, ignoreCase = true) ||
                icon.key.contains(keyword, ignoreCase = true)
            packMatched && keywordMatched
        }
    }
    val visibleIcons = remember(matchedIcons) { matchedIcons.take(200) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!libraryLoaded) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "图标预览不会在进入页面时自动读取全量 manifest。点击下方按钮后才开始加载图标库。",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
                NativeButton(
                    text = if (libraryLoading) "正在加载图标库..." else "加载图标库",
                    type = NativeButtonType.Primary,
                    disabled = libraryLoading,
                    loading = libraryLoading,
                    onClick = {
                        if (libraryLoading || libraryLoaded) return@NativeButton
                        libraryLoading = true
                        scope.launch {
                            val loadedIcons = withContext(Dispatchers.Default) { NativeXIcons.all }
                            val loadedPacks = withContext(Dispatchers.Default) { NativeXIcons.packs }
                            allIcons = loadedIcons
                            packs = loadedPacks
                            selectedPack = if (loadedPacks.contains("ionicons5")) "ionicons5" else "__all__"
                            selectedIcon = NativeXIcons["ionicons5:GameController"] ?: loadedIcons.firstOrNull()
                            libraryLoaded = true
                            libraryLoading = false
                        }
                    },
                )
            }
            return
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NativeTextField(
                modifier = Modifier.width(320.dp),
                value = keyword,
                onValueChange = { keyword = it },
                placeholder = "输入图标名称或包名筛选",
                clearable = true,
            )
            NativeSelect(
                options = packOptions,
                value = selectedPack,
                onValueChange = { selectedPack = it ?: "__all__" },
                modifier = Modifier.width(180.dp),
            )
        }

        selectedIcon?.let { icon ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.cardAlt, RoundedCornerShape(10.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(palette.card, RoundedCornerShape(10.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    NativeXIcon(icon = icon, size = 36.dp)
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = icon.name, color = palette.text)
                    Text(text = icon.key, color = palette.textMuted, fontSize = 12.sp)
                    Text(
                        text = """NativeXIcon(icon = NativeXIcons["${icon.key}"]!!, size = 24.dp)""",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Text(
            text = "匹配 ${matchedIcons.size} 个，当前展示 ${visibleIcons.size} 个",
            color = palette.textMuted,
            fontSize = 12.sp,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .background(palette.cardAlt, RoundedCornerShape(10.dp))
                .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                visibleIcons.forEach { icon ->
                    IconPickerItem(
                        icon = icon,
                        selected = selectedIcon?.key == icon.key,
                        onClick = { selectedIcon = icon },
                    )
                }
            }
        }
    }
}

@Composable
private fun IconPickerItem(
    icon: NativeXIconRef,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .size(width = 104.dp, height = 80.dp)
            .background(
                if (selected) palette.primary.copy(alpha = 0.10f) else palette.card,
                shape,
            )
            .border(
                1.dp,
                if (selected) palette.primary else palette.border,
                shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeXIcon(icon = icon, size = 24.dp)
            Text(
                text = icon.name,
                color = palette.textMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun iconCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = code,
        content = content,
    )
}

private fun basicIconCode(): String = """
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NativeIcon(size = 40.dp) {
            DemoXIcon("ionicons5:GameControllerOutline", size = 40.dp, tint = LocalContentColor.current)
        }
        NativeIcon(
            size = 40.dp,
            color = Color(0xFF0E7A0D),
        ) {
            DemoXIcon("ionicons5:GameController", size = 40.dp, tint = LocalContentColor.current)
        }
        NativeIcon(size = 40.dp) {
            DemoXIcon("ionicons5:GameController", size = 40.dp, tint = LocalContentColor.current)
        }
    }
""".trimIndent()

private fun customIconCode(): String = """
    NativeIcon(size = 40.dp) {
        DemoXIcon("ionicons5:AddCircle", size = 40.dp, tint = LocalContentColor.current)
    }
""".trimIndent()

private fun depthIconCode(): String = """
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        (1..5).forEach { depth ->
            NativeIcon(size = 40.dp, depth = depth) {
                DemoXIcon("ionicons5:CashOutline", size = 40.dp, tint = LocalContentColor.current)
            }
        }
    }
""".trimIndent()

private fun iconWrapperCode(): String = """
    NativeIconWrapper(size = 24.dp, borderRadius = 10.dp) {
        NativeIcon(size = 18.dp) {
            DemoXIcon("fluent:Checkmark16Filled", size = 18.dp, tint = LocalContentColor.current)
        }
    }
""".trimIndent()

private fun iconPickerCode(): String = """
    NativeButton(text = "加载图标库", type = NativeButtonType.Primary) {
        val icon = NativeXIcons["ionicons5:GameController"]

        if (icon != null) {
            NativeXIcon(icon = icon, size = 24.dp)
        }
    }
""".trimIndent()
