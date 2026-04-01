package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.nativeui_logo
import xyz.labmem.demo.ThemeMode
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessagePlacement
import xyz.labmem.nativeui.components.NativeMessageViewport
import xyz.labmem.nativeui.components.NativeNotificationPlacement
import xyz.labmem.nativeui.components.NativeNotificationViewport
import xyz.labmem.nativeui.components.rememberNativeNotificationHostState
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSurface
import xyz.labmem.nativeui.components.NativeTabs
import xyz.labmem.nativeui.components.NativeTabsType
import xyz.labmem.nativeui.core.NativeComponentStandards
import xyz.labmem.nativeui.core.NativeRuleGroup
import xyz.labmem.nativeui.theme.NativeThemeDefaults

data class DocMenuItem(
    val key: String,
    val label: String,
    val available: Boolean,
)

data class DocMenuGroup(
    val title: String,
    val items: List<DocMenuItem>,
)

private const val PAGE_OVERVIEW = "overview"
private const val PAGE_LAYOUT = "layout"
private const val PAGE_SPACE = "space"
private const val PAGE_GRID = "grid"
private const val PAGE_FLEX = "flex"
private const val PAGE_SPLIT = "split"
private const val PAGE_BUTTON = "button"
private const val PAGE_INPUT = "input"
private const val PAGE_SELECT = "select"
private const val PAGE_SWITCH = "switch"
private const val PAGE_CHECKBOX = "checkbox"
private const val PAGE_RADIO = "radio"
private const val PAGE_TABS = "tabs"
private const val PAGE_MENU = "menu"
private const val PAGE_DROPDOWN = "dropdown"
private const val PAGE_MESSAGE = "message"
private const val PAGE_NOTIFICATION = "notification"
private const val PAGE_DIALOG = "dialog"

private val menuGroups = listOf(
    DocMenuGroup(
        title = "通用",
        items = listOf(
            DocMenuItem(PAGE_OVERVIEW, "概览", true),
        ),
    ),
    DocMenuGroup(
        title = "布局",
        items = listOf(
            DocMenuItem(PAGE_LAYOUT, "Layout 布局", true),
            DocMenuItem(PAGE_SPACE, "Space 间距", true),
            DocMenuItem(PAGE_GRID, "Grid 栅格", true),
        ),
    ),
    DocMenuGroup(
        title = "数据录入",
        items = listOf(
            DocMenuItem(PAGE_BUTTON, "Button 按钮", true),
            DocMenuItem(PAGE_INPUT, "Input 输入框", true),
            DocMenuItem(PAGE_SELECT, "Select 选择器", true),
            DocMenuItem(PAGE_SWITCH, "Switch 开关", true),
            DocMenuItem(PAGE_CHECKBOX, "Checkbox 多选框", true),
            DocMenuItem(PAGE_RADIO, "Radio 单选框", true),
        ),
    ),
    DocMenuGroup(
        title = "导航",
        items = listOf(
            DocMenuItem(PAGE_TABS, "Tabs 标签页", true),
            DocMenuItem(PAGE_MENU, "Menu 菜单", true),
            DocMenuItem(PAGE_DROPDOWN, "Dropdown 下拉菜单", true),
        ),
    ),
    DocMenuGroup(
        title = "反馈",
        items = listOf(
            DocMenuItem(PAGE_MESSAGE, "Message 消息", true),
            DocMenuItem(PAGE_NOTIFICATION, "Notification 通知", true),
            DocMenuItem(PAGE_DIALOG, "Dialog 对话框", true),
            DocMenuItem("spin", "Spin 加载中", false),
        ),
    ),
    DocMenuGroup(
        title = "数据展示",
        items = listOf(
            DocMenuItem("tag", "Tag 标签", false),
            DocMenuItem("table", "Table 表格", false),
            DocMenuItem("card", "Card 卡片", false),
        ),
    ),
)

private val resolvedMenuGroups = menuGroups.map { group ->
    if (group.items.any { it.key == PAGE_GRID }) {
        group.copy(
            items = group.items + listOf(
                DocMenuItem(PAGE_FLEX, "Flex 弹性布局", true),
                DocMenuItem(PAGE_SPLIT, "Split 分割面板", true),
            ),
        )
    } else {
        group
    }
}

private val menuItemLabelMap = resolvedMenuGroups
    .flatMap { it.items }
    .associate { it.key to it.label }

@Composable
fun RebuiltApp(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    var selectedKey by remember { mutableStateOf(PAGE_OVERVIEW) }
    var messageIdSeed by remember { mutableLongStateOf(0L) }
    var messages by remember { mutableStateOf(listOf<NativeMessageItem>()) }
    var messagePlacement by remember { mutableStateOf(NativeMessagePlacement.Top) }
    val notificationHostState = rememberNativeNotificationHostState()
    var notificationPlacement by remember { mutableStateOf(NativeNotificationPlacement.TopRight) }
    var notificationScrollable by remember { mutableStateOf(false) }
    var notificationMax by remember { mutableIntStateOf(5) }

    fun pushMessage(item: NativeMessageItem) {
        messageIdSeed += 1
        messages = messages + item.copy(id = messageIdSeed)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.body)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DocSidebar(
                groups = resolvedMenuGroups,
                selectedKey = selectedKey,
                onSelect = { selectedKey = it },
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
            )

            NativeSurface(modifier = Modifier.weight(1f), padded = false) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (selectedKey) {
                        PAGE_OVERVIEW -> OverviewPage()
                        PAGE_LAYOUT -> LayoutPageAdvanced()
                        PAGE_SPACE -> SpacePageAdvanced()
                        PAGE_GRID -> GridPageAdvanced()
                        PAGE_FLEX -> FlexPageAdvanced()
                        PAGE_SPLIT -> SplitPageAdvanced()
                        PAGE_BUTTON -> ButtonPageAdvanced()
                        PAGE_INPUT -> InputPageAdvanced()
                        PAGE_SELECT -> SelectPageAdvanced()
                        PAGE_SWITCH -> SwitchPageAdvanced()
                        PAGE_CHECKBOX -> CheckboxPageAdvanced()
                        PAGE_RADIO -> RadioPageAdvanced()
                        PAGE_TABS -> TabsPageAdvanced()
                        PAGE_MENU -> MenuPageAdvanced()
                        PAGE_DROPDOWN -> DropdownPageAdvanced()
                        PAGE_MESSAGE -> MessagePageAdvanced(
                            onPushMessage = ::pushMessage,
                            messagePlacement = messagePlacement,
                            onMessagePlacementChange = { messagePlacement = it },
                        )
                        PAGE_NOTIFICATION -> NotificationPageAdvanced(
                            hostState = notificationHostState,
                            placement = notificationPlacement,
                            onPlacementChange = { notificationPlacement = it },
                            scrollable = notificationScrollable,
                            onScrollableChange = { notificationScrollable = it },
                            max = notificationMax,
                            onMaxChange = { notificationMax = it.coerceIn(1, 12) },
                        )
                        PAGE_DIALOG -> DialogPageAdvanced()
                        else -> ComingSoonPage(menuItemLabelMap[selectedKey] ?: "缁勪欢")
                    }
                }
            }
        }

        NativeMessageViewport(
            messages = messages,
            onDismiss = { id -> messages = messages.filterNot { it.id == id } },
            modifier = Modifier.fillMaxSize(),
            width = 396.dp,
            maxVisible = 6,
            placement = messagePlacement,
            edgePadding = 24.dp,
        )

        NativeNotificationViewport(
            items = notificationHostState.items,
            onDismiss = { id -> notificationHostState.destroy(id) },
            modifier = Modifier.fillMaxSize(),
            width = 392.dp,
            max = notificationMax,
            scrollable = notificationScrollable,
            placement = notificationPlacement,
            edgePadding = 24.dp,
        )
    }
}

@Composable
private fun DocSidebar(
    groups: List<DocMenuGroup>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val navCardShape = RoundedCornerShape(metrics.radiusMedium)
    val themeItems = listOf("浅色", "深色", "系统")
    val themeIndex = when (themeMode) {
        ThemeMode.Light -> 0
        ThemeMode.Dark -> 1
        ThemeMode.System -> 2
    }

    NativeSurface(modifier = Modifier.width(260.dp).fillMaxHeight(), padded = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(Res.drawable.nativeui_logo),
                    contentDescription = "NativeUI Logo",
                    modifier = Modifier
                        .background(palette.cardAlt, navCardShape)
                        .border(1.dp, palette.border, navCardShape)
                        .padding(3.dp)
                        .size(28.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "NativeUI 文档",
                        color = palette.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                    )
                    Text(
                        text = "Compose Desktop 组件库",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "主题",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                NativeTabs(
                    items = themeItems,
                    selectedIndex = themeIndex,
                    onSelectedChange = { index ->
                        val mode = when (index) {
                            0 -> ThemeMode.Light
                            1 -> ThemeMode.Dark
                            else -> ThemeMode.System
                        }
                        onThemeModeChange(mode)
                    },
                    type = NativeTabsType.Segment,
                )
            }

            groups.forEach { group ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = group.title,
                        color = palette.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    group.items.forEach { item ->
                        val active = selectedKey == item.key
                        val bgColor = if (active) {
                            palette.primary.copy(alpha = if (palette.isDark) 0.24f else 0.14f)
                        } else {
                            palette.card
                        }
                        val textColor = when {
                            active -> palette.primary
                            item.available -> palette.text
                            else -> palette.textDisabled
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgColor, navCardShape)
                                .border(
                                    1.dp,
                                    if (active) {
                                        palette.primary.copy(alpha = if (palette.isDark) 0.45f else 0.3f)
                                    } else {
                                        palette.border
                                    },
                                    navCardShape,
                                )
                                .clickable { onSelect(item.key) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(item.label, color = textColor, fontSize = 13.sp)
                            if (!item.available) {
                                Text("Soon", color = palette.textDisabled, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewPage() {
    val palette = NativeThemeDefaults.palette
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("概览", color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(
                "这里仅保留统一规范与本批重点；组件 API 和示例请查看对应组件页面。",
                color = palette.textMuted,
            )
        }
    }

    NativeSection(title = "文档概述", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. 文档结构统一为：组件说明 -> 组件示例（可切换代码）-> API 参数表 -> 概括。", color = palette.text)
                Text("2. 术语与交互语义参考 Naive UI（如 type、placement、displayDirective、beforeChange 等）。", color = palette.text)
                Text("3. 当前已完整覆盖：Layout、Space、Grid、Flex、Split、Button、Input、Select、Switch、Checkbox、Radio、Tabs、Menu、Dropdown、Message、Notification、Dialog。", color = palette.text)
            }
        }
    }

    NativeSection(title = "组件协同检查（当前）", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. 组件协同状态：整体可协同，核心基础组件（Button / Input / Tabs）已在多个页面复用。", color = palette.text)
                Text("2. Demo 互相使用：大部分组件页都复用了至少 1 个其它组件；Button 页主要保持单组件展示。", color = palette.text)
                Text("3. 已纳入新规则：后续每个新组件页至少新增 1 个跨组件协同示例，确保组件体系互相咬合。", color = palette.text)
            }
        }
    }

    OverviewRuleSection(NativeComponentStandards.uiRules)
    OverviewRuleSection(NativeComponentStandards.motionRules)
    OverviewRuleSection(NativeComponentStandards.apiRules)
    OverviewRuleSection(NativeComponentStandards.demoRules)
    OverviewRuleSection(NativeComponentStandards.qualityRules)

    NativeSection(title = "本批重点", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. 依赖升级：Compose Plugin 已升级到 1.10.3。", color = palette.text)
                Text("2. 架构收敛：已清理历史实现，仅保留 NativeUI Compose 方案。", color = palette.text)
                Text("3. 文档站保持“组件示例 + API 表”结构，继续按 Naive UI 风格扩展。", color = palette.text)
            }
        }
    }

    NativeSection(title = "版本基线（2026-03-25）", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. compose-plugin：1.10.3", color = palette.text)
                Text("2. kotlin：2.2.20（与当前项目配置保持一致）", color = palette.text)
                Text("3. coroutines：1.10.1", color = palette.text)
                Text("4. gradle wrapper：9.4.1", color = palette.text)
            }
        }
    }

    NativeSection(title = "代码审查结论", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. 阻断级问题：未发现（编译通过，核心交互可用）。", color = palette.text)
                Text("2. 已处理：升级后 API 变更导致的 mouseClickable 编译错误。", color = palette.text)
                Text("3. 已处理：Dialog 已迁移到 DialogWindow，去掉旧接口弃用警告。", color = palette.text)
                Text("4. 已处理：图片资源已迁移到 Compose Resources，去掉旧版 painterResource(resourcePath)。", color = palette.text)
            }
        }
    }
}

@Composable
private fun OverviewRuleSection(group: NativeRuleGroup) {
    val palette = NativeThemeDefaults.palette
    NativeSection(title = group.title, subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                group.rules.forEachIndexed { index, rule ->
                    Text("${index + 1}. ${rule.title}：${rule.requirement}", color = palette.text)
                    Text("示例：${rule.example}", color = palette.textMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ComingSoonPage(componentName: String) {
    val palette = NativeThemeDefaults.palette
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(componentName, color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("该组件尚未实现，菜单骨架已预留。", color = palette.textMuted)
        }
    }

    NativeSection(title = "Coming Soon", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("当前页面为文档占位。", color = palette.text)
                Text("后续会补齐组件实现、示例区和 API 参数表。", color = palette.textMuted)
            }
        }
    }
}


