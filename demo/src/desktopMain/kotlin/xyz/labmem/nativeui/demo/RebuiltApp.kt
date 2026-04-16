package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.logo_nativeui
import xyz.labmem.demo.StartupSplashHandle
import xyz.labmem.demo.ThemeMode
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessagePlacement
import xyz.labmem.nativeui.components.NativeMessageViewport
import xyz.labmem.nativeui.components.NativeMenu
import xyz.labmem.nativeui.components.NativeMenuGroupOption
import xyz.labmem.nativeui.components.NativeMenuMode
import xyz.labmem.nativeui.components.NativeMenuNode
import xyz.labmem.nativeui.components.NativeMenuOption
import xyz.labmem.nativeui.components.NativeNotificationPlacement
import xyz.labmem.nativeui.components.NativeNotificationViewport
import xyz.labmem.nativeui.components.rememberNativeNotificationHostState
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSpin
import xyz.labmem.nativeui.components.NativeSurface
import xyz.labmem.nativeui.components.NativeTabs
import xyz.labmem.nativeui.components.NativeTabsType
import xyz.labmem.nativeui.core.NativeComponentStandards
import xyz.labmem.nativeui.core.NativeRuleGroup
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private const val PAGE_OVERVIEW = "overview"
private const val PAGE_ICON = "icon"
private const val PAGE_LAYOUT = "layout"
private const val PAGE_SPACE = "space"
private const val PAGE_GRID = "grid"
private const val PAGE_FLEX = "flex"
private const val PAGE_SPLIT = "split"
private const val PAGE_BUTTON = "button"
private const val PAGE_INPUT = "input"
private const val PAGE_INPUT_NUMBER = "input-number"
private const val PAGE_SLIDER = "slider"
private const val PAGE_AUTO_COMPLETE = "auto-complete"
private const val PAGE_CASCADER = "cascader"
private const val PAGE_COLOR_PICKER = "color-picker"
private const val PAGE_DATE_PICKER = "date-picker"
private const val PAGE_DYNAMIC_TAGS = "dynamic-tags"
private const val PAGE_MENTION = "mention"
private const val PAGE_RATE = "rate"
private const val PAGE_FORM = "form"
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
private const val PAGE_SPIN = "spin"

private val sidebarMenuOptions: List<NativeMenuNode> = listOf(
    NativeMenuGroupOption(
        key = "group-general",
        label = "通用",
        children = listOf(
            sidebarMenuItem(PAGE_OVERVIEW, "概览"),
            sidebarMenuItem(PAGE_BUTTON, "Button 按钮"),
            sidebarMenuItem(PAGE_ICON, "Icon 图标"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-layout",
        label = "布局",
        children = listOf(
            sidebarMenuItem(PAGE_LAYOUT, "Layout 布局"),
            sidebarMenuItem(PAGE_SPACE, "Space 间距"),
            sidebarMenuItem(PAGE_GRID, "Grid 栅格"),
            sidebarMenuItem(PAGE_FLEX, "Flex 弹性布局"),
            sidebarMenuItem(PAGE_SPLIT, "Split 分割面板"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-navigation",
        label = "导航",
        children = listOf(
            sidebarMenuItem(PAGE_DROPDOWN, "Dropdown 下拉菜单"),
            sidebarMenuItem(PAGE_MENU, "Menu 菜单"),
            sidebarMenuItem(PAGE_TABS, "Tabs 标签页"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-input",
        label = "数据录入",
        children = listOf(
            sidebarMenuItem(PAGE_AUTO_COMPLETE, "Auto Complete 自动填充"),
            sidebarMenuItem(PAGE_CASCADER, "Cascader 联级选择"),
            sidebarMenuItem(PAGE_CHECKBOX, "Checkbox 多选框"),
            sidebarMenuItem(PAGE_COLOR_PICKER, "Color Picker 颜色选择器"),
            sidebarMenuItem(PAGE_DATE_PICKER, "Date Picker 日期选择器"),
            sidebarMenuItem(PAGE_DYNAMIC_TAGS, "Dynamic Tags 动态标签"),
            sidebarMenuItem(PAGE_FORM, "Form 表单"),
            sidebarMenuItem(PAGE_INPUT, "Input 输入框"),
            sidebarMenuItem(PAGE_INPUT_NUMBER, "Input Number 数字输入"),
            sidebarMenuItem(PAGE_MENTION, "Mention 提及"),
            sidebarMenuItem(PAGE_RADIO, "Radio 单选框"),
            sidebarMenuItem(PAGE_RATE, "Rate 评分"),
            sidebarMenuItem(PAGE_SELECT, "Select 选择器"),
            sidebarMenuItem(PAGE_SLIDER, "Slider 滑动选择"),
            sidebarMenuItem(PAGE_SWITCH, "Switch 开关"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-display",
        label = "数据展示",
        children = listOf(
            sidebarMenuItem("card", "Card 卡片", available = false),
            sidebarMenuItem("table", "Table 表格", available = false),
            sidebarMenuItem("tag", "Tag 标签", available = false),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-feedback",
        label = "反馈",
        children = listOf(
            sidebarMenuItem(PAGE_DIALOG, "Dialog 对话框"),
            sidebarMenuItem(PAGE_MESSAGE, "Message 消息"),
            sidebarMenuItem(PAGE_NOTIFICATION, "Notification 通知"),
            sidebarMenuItem(PAGE_SPIN, "Spin 加载中"),
        ),
    ),
)

private val menuItemLabelMap = buildSidebarLabelMap(sidebarMenuOptions)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RebuiltApp(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    startupSplash: StartupSplashHandle,
) {
    LaunchedEffect(Unit) {
        xyz.labmem.demo.StartupTrace.mark("rebuilt app composed")
    }
    val palette = NativeThemeDefaults.palette
    var shellReady by remember { mutableStateOf(false) }
    var interactiveReady by remember { mutableStateOf(false) }
    var selectedKey by remember { mutableStateOf(PAGE_OVERVIEW) }
    var renderedKey by remember { mutableStateOf(PAGE_OVERVIEW) }
    var contentLoading by remember { mutableStateOf(false) }
    var warmedPageKeys by remember { mutableStateOf(setOf(PAGE_OVERVIEW)) }
    var messageIdSeed by remember { mutableLongStateOf(0L) }
    var messages by remember { mutableStateOf(listOf<NativeMessageItem>()) }
    var messagePlacement by remember { mutableStateOf(NativeMessagePlacement.Top) }
    var notificationPlacement by remember { mutableStateOf(NativeNotificationPlacement.TopRight) }
    var notificationScrollable by remember { mutableStateOf(false) }
    var notificationMax by remember { mutableIntStateOf(5) }
    val notificationHostState = if (interactiveReady) rememberNativeNotificationHostState() else null

    LaunchedEffect(Unit) {
        withFrameNanos { }
        shellReady = true
        xyz.labmem.demo.StartupTrace.mark("rebuilt shell ready")
        startupSplash.update("主界面骨架已就绪", "正在挂载交互组件...", 0.96f)
        withFrameNanos { }
        delay(90L)
        interactiveReady = true
        xyz.labmem.demo.StartupTrace.mark("rebuilt interactive ready")
        startupSplash.update("主界面已就绪", "正在进入文档首页...", 1.0f)
        delay(120L)
        startupSplash.close()
    }

    fun pushMessage(item: NativeMessageItem) {
        messageIdSeed += 1
        messages = messages + item.copy(id = messageIdSeed)
    }

    LaunchedEffect(selectedKey) {
        if (selectedKey == renderedKey) return@LaunchedEffect
        val firstVisit = selectedKey !in warmedPageKeys
        contentLoading = true
        withFrameNanos { }
        delay(if (firstVisit) 140L else 64L)
        renderedKey = selectedKey
        warmedPageKeys = warmedPageKeys + selectedKey
        withFrameNanos { }
        delay(if (firstVisit) 110L else 36L)
        contentLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.body)
            .padding(16.dp),
    ) {
        if (!shellReady) {
            RebuiltAppStartupShell(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (interactiveReady) {
                    DocSidebar(
                        options = sidebarMenuOptions,
                        selectedKey = selectedKey,
                        onSelect = { selectedKey = it },
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                    )
                } else {
                    RebuiltSidebarSkeleton(themeMode = themeMode)
                }

                NativeSurface(modifier = Modifier.weight(1f), padded = false) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (interactiveReady && notificationHostState != null) {
                            if (isLazyDocPage(renderedKey)) {
                                RenderDocPage(
                                    pageKey = renderedKey,
                                    onPushMessage = ::pushMessage,
                                    messagePlacement = messagePlacement,
                                    onMessagePlacementChange = { messagePlacement = it },
                                    notificationHostState = notificationHostState,
                                    notificationPlacement = notificationPlacement,
                                    onNotificationPlacementChange = { notificationPlacement = it },
                                    notificationScrollable = notificationScrollable,
                                    onNotificationScrollableChange = { notificationScrollable = it },
                                    notificationMax = notificationMax,
                                    onNotificationMaxChange = { notificationMax = it.coerceIn(1, 12) },
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 24.dp, vertical = 20.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    RenderDocPage(
                                        pageKey = renderedKey,
                                        onPushMessage = ::pushMessage,
                                        messagePlacement = messagePlacement,
                                        onMessagePlacementChange = { messagePlacement = it },
                                        notificationHostState = notificationHostState,
                                        notificationPlacement = notificationPlacement,
                                        onNotificationPlacementChange = { notificationPlacement = it },
                                        notificationScrollable = notificationScrollable,
                                        onNotificationScrollableChange = { notificationScrollable = it },
                                        notificationMax = notificationMax,
                                        onNotificationMaxChange = { notificationMax = it.coerceIn(1, 12) },
                                    )
                                }
                            }
                        } else {
                            RebuiltContentSkeleton()
                        }

                        NativeSpin(
                            modifier = Modifier.fillMaxSize(),
                            spinning = contentLoading || !interactiveReady,
                            description = if (interactiveReady) "正在加载页面" else "正在准备界面",
                            size = 22.dp,
                        ) {}
                    }
                }
            }
        }

        if (interactiveReady) {
            NativeMessageViewport(
                messages = messages,
                onDismiss = { id -> messages = messages.filterNot { it.id == id } },
                modifier = Modifier.fillMaxSize(),
                width = 396.dp,
                maxVisible = 6,
                placement = messagePlacement,
                edgePadding = 24.dp,
            )

            if (notificationHostState != null) {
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
    }
}

@Composable
private fun RebuiltAppStartupShell(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RebuiltSidebarSkeleton(themeMode = themeMode, onThemeModeChange = onThemeModeChange)
        NativeSurface(modifier = Modifier.weight(1f), padded = false) {
            RebuiltContentSkeleton()
        }
    }
}

@Composable
private fun RebuiltSidebarSkeleton(
    themeMode: ThemeMode,
    onThemeModeChange: ((ThemeMode) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val themeLabel = when (themeMode) {
        ThemeMode.Light -> "浅色"
        ThemeMode.Dark -> "深色"
        ThemeMode.System -> "系统"
    }

    NativeSurface(modifier = Modifier.width(296.dp).fillMaxHeight(), padded = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo_nativeui),
                    contentDescription = "NativeUI Logo",
                    modifier = Modifier
                        .background(palette.cardAlt, shape)
                        .border(1.dp, palette.border, shape)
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

            NativeSurface(
                modifier = Modifier.fillMaxWidth(),
                padded = true,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("主题", color = palette.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("当前模式：$themeLabel", color = palette.text, fontSize = 13.sp)
                }
            }

            repeat(5) {
                SkeletonBar(
                    width = if (it % 2 == 0) 0.78f else 0.62f,
                    height = 14.dp,
                )
            }
        }
    }
}

@Composable
private fun RebuiltContentSkeleton() {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        SkeletonBar(width = 0.28f, height = 28.dp)
        SkeletonBar(width = 0.48f, height = 14.dp)
        NativeSurface(modifier = Modifier.fillMaxWidth(), padded = true) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonBar(width = 0.20f, height = 16.dp)
                SkeletonBar(width = 0.92f, height = 12.dp)
                SkeletonBar(width = 0.84f, height = 12.dp)
                SkeletonBar(width = 0.74f, height = 12.dp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeSurface(modifier = Modifier.weight(1f), padded = true) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SkeletonBar(width = 0.36f, height = 16.dp)
                    SkeletonBar(width = 0.88f, height = 12.dp)
                    SkeletonBar(width = 0.72f, height = 12.dp)
                }
            }
            NativeSurface(modifier = Modifier.weight(1f), padded = true) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SkeletonBar(width = 0.32f, height = 16.dp)
                    SkeletonBar(width = 0.82f, height = 12.dp)
                    SkeletonBar(width = 0.68f, height = 12.dp)
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(palette.cardAlt, RoundedCornerShape(16.dp))
                .border(1.dp, palette.border, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            NativeSpin(size = 24.dp, color = palette.primary, description = "正在准备界面")
        }
    }
}

@Composable
private fun BoxScope.RebuiltContentOverlayPlaceholder() {
    NativeSpin(
        modifier = Modifier.fillMaxSize(),
        spinning = true,
        description = "正在准备界面",
        size = 22.dp,
    ) {}
}

@Composable
private fun SkeletonBar(
    width: Float,
    height: androidx.compose.ui.unit.Dp,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth(width)
            .background(palette.cardAlt, RoundedCornerShape(999.dp))
            .border(1.dp, palette.border.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
            .padding(vertical = height / 2)
    )
}

@Composable
private fun DocSidebar(
    options: List<NativeMenuNode>,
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

    NativeSurface(modifier = Modifier.width(296.dp).fillMaxHeight(), padded = false) {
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
                    painter = painterResource(Res.drawable.logo_nativeui),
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

            NativeMenu(
                options = options,
                value = selectedKey,
                mode = NativeMenuMode.Vertical,
                rootIndent = 10.dp,
                indent = 16.dp,
                onUpdateValue = { key, _ -> onSelect(key as String) },
            )
        }
    }
}

private fun isLazyDocPage(pageKey: String): Boolean {
    return pageKey == PAGE_SPACE ||
        pageKey == PAGE_GRID ||
        pageKey == PAGE_FLEX
}

@Composable
private fun RenderDocPage(
    pageKey: String,
    onPushMessage: (NativeMessageItem) -> Unit,
    messagePlacement: NativeMessagePlacement,
    onMessagePlacementChange: (NativeMessagePlacement) -> Unit,
    notificationHostState: xyz.labmem.nativeui.components.NativeNotificationHostState,
    notificationPlacement: NativeNotificationPlacement,
    onNotificationPlacementChange: (NativeNotificationPlacement) -> Unit,
    notificationScrollable: Boolean,
    onNotificationScrollableChange: (Boolean) -> Unit,
    notificationMax: Int,
    onNotificationMaxChange: (Int) -> Unit,
) {
    when (pageKey) {
        PAGE_OVERVIEW -> OverviewPage()
        PAGE_ICON -> IconPageAdvanced()
        PAGE_LAYOUT -> LayoutPageAdvanced()
        PAGE_SPACE -> SpacePageAdvanced()
        PAGE_GRID -> GridPageAdvanced()
        PAGE_FLEX -> FlexPageAdvanced()
        PAGE_SPLIT -> SplitPageAdvanced()
        PAGE_BUTTON -> ButtonPageAdvanced()
        PAGE_INPUT -> InputPageAdvanced()
        PAGE_INPUT_NUMBER -> InputNumberPageAdvanced(onPushMessage = onPushMessage)
        PAGE_SLIDER -> SliderPageAdvanced(onPushMessage = onPushMessage)
        PAGE_AUTO_COMPLETE -> AutoCompletePageAdvanced()
        PAGE_CASCADER -> CascaderPageAdvanced()
        PAGE_COLOR_PICKER -> ColorPickerPageAdvanced(onPushMessage = onPushMessage)
        PAGE_DATE_PICKER -> DatePickerPageAdvanced(onPushMessage = onPushMessage)
        PAGE_DYNAMIC_TAGS -> DynamicTagsPageAdvanced()
        PAGE_MENTION -> MentionPageAdvanced(onPushMessage = onPushMessage)
        PAGE_RATE -> RatePageAdvanced(onPushMessage = onPushMessage)
        PAGE_FORM -> FormPageAdvanced(onPushMessage = onPushMessage)
        PAGE_SELECT -> SelectPageAdvanced()
        PAGE_SWITCH -> SwitchPageAdvanced()
        PAGE_CHECKBOX -> CheckboxPageAdvanced(onPushMessage = onPushMessage)
        PAGE_RADIO -> RadioPageAdvanced()
        PAGE_TABS -> TabsPageAdvanced()
        PAGE_MENU -> MenuPageAdvanced()
        PAGE_DROPDOWN -> DropdownPageAdvanced()
        PAGE_MESSAGE -> MessagePageAdvanced(
            onPushMessage = onPushMessage,
            messagePlacement = messagePlacement,
            onMessagePlacementChange = onMessagePlacementChange,
        )
        PAGE_NOTIFICATION -> NotificationPageAdvanced(
            hostState = notificationHostState,
            placement = notificationPlacement,
            onPlacementChange = onNotificationPlacementChange,
            scrollable = notificationScrollable,
            onScrollableChange = onNotificationScrollableChange,
            max = notificationMax,
            onMaxChange = onNotificationMaxChange,
        )
        PAGE_DIALOG -> DialogPageAdvanced()
        PAGE_SPIN -> SpinPageAdvanced()
        else -> ComingSoonPage(menuItemLabelMap[pageKey] ?: "组件")
    }
}

private fun sidebarMenuItem(
    key: String,
    label: String,
    available: Boolean = true,
): NativeMenuOption {
    return NativeMenuOption(
        key = key,
        label = label,
        disabled = false,
        extra = if (available) null else ({ SidebarSoonTag() }),
    )
}

private fun buildSidebarLabelMap(options: List<NativeMenuNode>): Map<String, String> {
    val labels = mutableMapOf<String, String>()

    fun collect(nodes: List<NativeMenuNode>) {
        nodes.forEach { node ->
            when (node) {
                is NativeMenuOption -> {
                    labels[node.key as String] = node.label
                    collect(node.children)
                }
                is NativeMenuGroupOption -> collect(node.children)
                else -> Unit
            }
        }
    }

    collect(options)
    return labels
}

@Composable
private fun SidebarSoonTag() {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .background(palette.cardAlt, RoundedCornerShape(6.dp))
            .border(1.dp, palette.border, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Soon",
            color = palette.textDisabled,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
        )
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
                Text("3. 当前已完整覆盖：Button、Icon、Layout、Space、Grid、Flex、Split、Dropdown、Menu、Tabs、Auto Complete、Cascader、Checkbox、Color Picker、Date Picker、Dynamic Tags、Form、Input、Input Number、Mention、Radio、Rate、Select、Slider、Switch、Dialog、Message、Notification、Spin。", color = palette.text)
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


