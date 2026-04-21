package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSpin
import xyz.labmem.nativeui.components.NativeSurface
import xyz.labmem.nativeui.components.NativeTabs
import xyz.labmem.nativeui.components.NativeTabsType
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.rememberNativeInputController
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
private const val PAGE_TIME_PICKER = "time-picker"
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
private const val PAGE_TREE = "tree"

private val sidebarMenuOptions: List<NativeMenuNode> = listOf(
    sidebarMenuItem(PAGE_OVERVIEW, "概览 Overview"),
    NativeMenuGroupOption(
        key = "group-general",
        label = "通用组件 Common Components",
        children = listOf(
            sidebarMenuItem("avatar", "头像 Avatar", available = false),
            sidebarMenuItem(PAGE_BUTTON, "按钮 Button"),
            sidebarMenuItem("card", "卡片 Card", available = false),
            sidebarMenuItem("carousel", "轮播图 Carousel", available = false),
            sidebarMenuItem("collapse", "折叠面板 Collapse", available = false),
            sidebarMenuItem("divider", "分割线 Divider", available = false),
            sidebarMenuItem(PAGE_DROPDOWN, "下拉菜单 Dropdown"),
            sidebarMenuItem("ellipsis", "文本省略 Ellipsis", available = false),
            sidebarMenuItem("gradient-text", "渐变文字 Gradient Text", available = false),
            sidebarMenuItem(PAGE_ICON, "图标 Icon"),
            sidebarMenuItem("page-header", "页头 PageHeader", available = false),
            sidebarMenuItem("tag", "标签 Tag", available = false),
            sidebarMenuItem("typography", "排印 Typography", available = false),
            sidebarMenuItem("watermark", "水印 Watermark", available = false),
            sidebarMenuItem("float-button", "悬浮按钮 Float Button", available = false),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-input",
        label = "数据录入组件 Data Input Components",
        children = listOf(
            sidebarMenuItem(PAGE_AUTO_COMPLETE, "自动填充 Auto Complete"),
            sidebarMenuItem(PAGE_CASCADER, "级联选择 Cascader"),
            sidebarMenuItem(PAGE_COLOR_PICKER, "颜色选择器 Color Picker"),
            sidebarMenuItem(PAGE_CHECKBOX, "复选框 Checkbox"),
            sidebarMenuItem(PAGE_DATE_PICKER, "日期选择器 Date Picker"),
            sidebarMenuItem("dynamic-input", "动态输入 Dynamic Input", available = false),
            sidebarMenuItem(PAGE_DYNAMIC_TAGS, "动态标签 Dynamic Tags"),
            sidebarMenuItem(PAGE_FORM, "表单 Form"),
            sidebarMenuItem(PAGE_INPUT, "文本输入 Input"),
            sidebarMenuItem(PAGE_INPUT_NUMBER, "数字输入 Input Number"),
            sidebarMenuItem("input-otp", "验证码 Input OTP", available = false),
            sidebarMenuItem(PAGE_MENTION, "提及 Mention"),
            sidebarMenuItem(PAGE_RADIO, "单选框 Radio"),
            sidebarMenuItem(PAGE_RATE, "评分 Rate"),
            sidebarMenuItem(PAGE_SELECT, "选择器 Select"),
            sidebarMenuItem(PAGE_SLIDER, "滑动选择 Slider"),
            sidebarMenuItem(PAGE_SWITCH, "开关 Switch"),
            sidebarMenuItem(PAGE_TIME_PICKER, "时间选择器 Time Picker"),
            sidebarMenuItem("transfer", "穿梭框 Transfer", available = false),
            sidebarMenuItem("tree-select", "树型选择 Tree Select", available = false),
            sidebarMenuItem("upload", "上传 Upload", available = false),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-display",
        label = "数据展示组件 Data Display Components",
        children = listOf(
            sidebarMenuItem("calendar", "日历 Calendar", available = false),
            sidebarMenuItem("countdown", "倒计时 Countdown", available = false),
            sidebarMenuItem("code", "代码 Code", available = false),
            sidebarMenuItem("data-table", "数据表格 Data Table", available = false),
            sidebarMenuItem("descriptions", "描述 Descriptions", available = false),
            sidebarMenuItem("empty", "空状态 Empty", available = false),
            sidebarMenuItem("equation", "公式 Equation", available = false),
            sidebarMenuItem("image", "图像 Image", available = false),
            sidebarMenuItem("list", "列表 List", available = false),
            sidebarMenuItem("log", "日志 Log", available = false),
            sidebarMenuItem("number-animation", "数字动画 Number Animation", available = false),
            sidebarMenuItem("qr-code", "二维码 QR Code", available = false),
            sidebarMenuItem("statistic", "统计数据 Statistic", available = false),
            sidebarMenuItem("table", "表格 Table", available = false),
            sidebarMenuItem("thing", "东西 Thing", available = false),
            sidebarMenuItem("time", "时间 Time", available = false),
            sidebarMenuItem("timeline", "时间线 Timeline", available = false),
            sidebarMenuItem(PAGE_TREE, "树 Tree"),
            sidebarMenuItem("infinite-scroll", "无限滚动 Infinite Scroll", available = false),
            sidebarMenuItem("highlight", "高亮文本 Highlight", available = false),
            sidebarMenuItem("heatmap", "热力图 Heatmap", available = false),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-navigation",
        label = "导航组件 Navigation Components",
        children = listOf(
            sidebarMenuItem("affix", "固钉 Affix", available = false),
            sidebarMenuItem("anchor", "锚点 Anchor", available = false),
            sidebarMenuItem("back-top", "回到顶部 Back Top", available = false),
            sidebarMenuItem("breadcrumb", "面包屑 Breadcrumb", available = false),
            sidebarMenuItem("loading-bar", "加载条 Loading Bar", available = false),
            sidebarMenuItem(PAGE_MENU, "菜单 Menu"),
            sidebarMenuItem("pagination", "分页 Pagination", available = false),
            sidebarMenuItem("steps", "步骤条 Steps", available = false),
            sidebarMenuItem(PAGE_TABS, "标签页 Tabs"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-feedback",
        label = "反馈组件 Feedback Components",
        children = listOf(
            sidebarMenuItem("alert", "警告 Alert", available = false),
            sidebarMenuItem("badge", "标记 Badge", available = false),
            sidebarMenuItem(PAGE_DIALOG, "对话框 Dialog"),
            sidebarMenuItem("drawer", "抽屉 Drawer", available = false),
            sidebarMenuItem("marquee", "跑马灯 Marquee", available = false),
            sidebarMenuItem(PAGE_MESSAGE, "消息 Message"),
            sidebarMenuItem("modal", "模态框 Modal", available = false),
            sidebarMenuItem(PAGE_NOTIFICATION, "通知 Notification"),
            sidebarMenuItem("popconfirm", "弹出确认 Popconfirm", available = false),
            sidebarMenuItem("popover", "弹出信息 Popover", available = false),
            sidebarMenuItem("popselect", "弹出选择 Popselect", available = false),
            sidebarMenuItem("progress", "进度 Progress", available = false),
            sidebarMenuItem("result", "结果页 Result", available = false),
            sidebarMenuItem("skeleton", "骨架屏 Skeleton", available = false),
            sidebarMenuItem(PAGE_SPIN, "加载 Spin"),
            sidebarMenuItem("tooltip", "文字提示 Tooltip", available = false),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-layout",
        label = "布局组件 Layout Components",
        children = listOf(
            sidebarMenuItem(PAGE_FLEX, "弹性布局 Flex"),
            sidebarMenuItem(PAGE_LAYOUT, "布局 Layout"),
            sidebarMenuItem("legacy-grid", "旧版栅格 Legacy Grid", available = false),
            sidebarMenuItem(PAGE_GRID, "栅格 Grid"),
            sidebarMenuItem(PAGE_SPACE, "间距 Space"),
            sidebarMenuItem(PAGE_SPLIT, "面板分割 Split"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-utility",
        label = "工具组件 Utility Components",
        children = listOf(
            sidebarMenuItem("collapse-transition", "折叠过渡 Collapse Transition", available = false),
            sidebarMenuItem("discrete", "离散 API Discrete API", available = false),
            sidebarMenuItem("scrollbar", "滚动条 Scrollbar", available = false),
            sidebarMenuItem("virtual-list", "虚拟列表 Virtual List", available = false),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-config",
        label = "配置组件 Config Components",
        children = listOf(
            sidebarMenuItem("config-provider", "全局化配置 Config Provider", available = false),
            sidebarMenuItem("element", "元素 Element", available = false),
            sidebarMenuItem("global-style", "全局样式 Global Style", available = false),
        ),
    ),
)

private val menuItemLabelMap = buildSidebarLabelMap(sidebarMenuOptions)
private val sidebarSearchEntries = buildSidebarSearchEntries(sidebarMenuOptions)

private data class SidebarSearchEntry(
    val key: String,
    val label: String,
    val zhLabel: String,
    val enLabel: String,
    val available: Boolean,
    val order: Int,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RebuiltApp(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    searchShortcutSignal: Int = 0,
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
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchHighlightIndex by remember { mutableIntStateOf(0) }
    val searchInputController = rememberNativeInputController()
    val searchResults = remember(searchQuery) { filterSidebarSearchEntries(sidebarSearchEntries, searchQuery) }
    val notificationHostState = if (interactiveReady) rememberNativeNotificationHostState() else null

    fun openComponentSearch() {
        searchVisible = true
    }

    fun closeComponentSearch() {
        searchVisible = false
        searchQuery = ""
        searchHighlightIndex = 0
    }

    fun jumpToSearchEntry(entry: SidebarSearchEntry) {
        selectedKey = entry.key
        closeComponentSearch()
    }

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

    LaunchedEffect(searchVisible) {
        if (searchVisible) {
            withFrameNanos { }
            searchInputController.focus()
        }
    }

    LaunchedEffect(searchShortcutSignal) {
        if (searchShortcutSignal > 0) {
            openComponentSearch()
        }
    }

    LaunchedEffect(searchResults) {
        searchHighlightIndex = if (searchResults.isEmpty()) 0 else searchHighlightIndex.coerceIn(0, searchResults.lastIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.body)
            .padding(16.dp)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    searchVisible && event.key == Key.Escape -> {
                        closeComponentSearch()
                        true
                    }

                    else -> false
                }
            },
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

        if (searchVisible) {
            ComponentSearchOverlay(
                query = searchQuery,
                results = searchResults,
                highlightedIndex = searchHighlightIndex,
                selectedKey = selectedKey,
                onQueryChange = {
                    searchQuery = it
                    searchHighlightIndex = 0
                },
                onHighlightChange = { searchHighlightIndex = it },
                onSelect = ::jumpToSearchEntry,
                onDismiss = ::closeComponentSearch,
                inputController = searchInputController,
            )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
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
        PAGE_INPUT -> InputPageAdvanced(onPushMessage = onPushMessage)
        PAGE_INPUT_NUMBER -> InputNumberPageAdvanced(onPushMessage = onPushMessage)
        PAGE_SLIDER -> SliderPageAdvanced(onPushMessage = onPushMessage)
        PAGE_AUTO_COMPLETE -> AutoCompletePageAdvanced()
        PAGE_CASCADER -> CascaderPageAdvanced()
        PAGE_COLOR_PICKER -> ColorPickerPageAdvanced(onPushMessage = onPushMessage)
        PAGE_DATE_PICKER -> DatePickerPageAdvanced(onPushMessage = onPushMessage)
        PAGE_TIME_PICKER -> TimePickerPageAdvanced()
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
        PAGE_DROPDOWN -> DropdownPageAdvanced(onPushMessage = onPushMessage)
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
        PAGE_TREE -> TreePageAdvanced(onPushMessage = onPushMessage)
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

private fun buildSidebarSearchEntries(options: List<NativeMenuNode>): List<SidebarSearchEntry> {
    val entries = mutableListOf<SidebarSearchEntry>()

    fun collect(nodes: List<NativeMenuNode>) {
        nodes.forEach { node ->
            when (node) {
                is NativeMenuOption -> {
                    val (zhLabel, enLabel) = splitSidebarMenuLabel(node.label)
                    entries += SidebarSearchEntry(
                        key = node.key as String,
                        label = node.label,
                        zhLabel = zhLabel,
                        enLabel = enLabel,
                        available = node.extra == null,
                        order = entries.size,
                    )
                    collect(node.children)
                }

                is NativeMenuGroupOption -> collect(node.children)
                else -> Unit
            }
        }
    }

    collect(options)
    return entries
}

private fun splitSidebarMenuLabel(label: String): Pair<String, String> {
    val englishStart = label.indexOfFirst { it.isAsciiLetter() }
    if (englishStart == -1) return label.trim() to ""
    return label.substring(0, englishStart).trim() to label.substring(englishStart).trim()
}

private fun Char.isAsciiLetter(): Boolean {
    return (this in 'a'..'z') || (this in 'A'..'Z')
}

private fun filterSidebarSearchEntries(
    entries: List<SidebarSearchEntry>,
    query: String,
): List<SidebarSearchEntry> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return entries

    val lower = trimmed.lowercase()
    val compact = lower.replace(" ", "")

    return entries.mapNotNull { entry ->
        val zh = entry.zhLabel
        val en = entry.enLabel.lowercase()
        val label = entry.label.lowercase()
        val key = entry.key.lowercase()
        val compactCandidates = listOf(en, label, key).map { it.replace(" ", "") }

        val score = when {
            zh == trimmed || en == lower || label == lower || key == lower -> 0
            zh.startsWith(trimmed) || en.startsWith(lower) || compactCandidates.any { it.startsWith(compact) } -> 1
            zh.contains(trimmed) || en.contains(lower) || label.contains(lower) || key.contains(lower) || compactCandidates.any { it.contains(compact) } -> 2
            else -> null
        }

        score?.let { entry to it }
    }.sortedWith(
        compareBy<Pair<SidebarSearchEntry, Int>>(
            { it.second },
            { it.first.order },
        ),
    ).map { it.first }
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
private fun ComponentSearchOverlay(
    query: String,
    results: List<SidebarSearchEntry>,
    highlightedIndex: Int,
    selectedKey: String,
    onQueryChange: (String) -> Unit,
    onHighlightChange: (Int) -> Unit,
    onSelect: (SidebarSearchEntry) -> Unit,
    onDismiss: () -> Unit,
    inputController: xyz.labmem.nativeui.components.NativeInputController,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val panelShape = RoundedCornerShape(metrics.radiusMedium)
    val consumeClicks = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NativeThemeDefaults.semantic.dialog.mask)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        NativeSurface(
            modifier = Modifier
                .padding(top = 88.dp)
                .width(620.dp)
                .clickable(
                    interactionSource = consumeClicks,
                    indication = null,
                    onClick = {},
                ),
            padded = false,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "搜索组件",
                            color = palette.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "支持中文、英文名称查询，回车跳转，Esc 关闭。",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    Text(
                        text = "Ctrl+F",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                }

                NativeTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = "输入组件名称，例如：滑动选择 / Slider / Color Picker",
                    type = NativeInputType.Search,
                    controller = inputController,
                    onKeyDown = { key ->
                        when (key) {
                            Key.DirectionDown -> {
                                if (results.isNotEmpty()) {
                                    onHighlightChange((highlightedIndex + 1).coerceAtMost(results.lastIndex))
                                }
                                true
                            }

                            Key.DirectionUp -> {
                                if (results.isNotEmpty()) {
                                    onHighlightChange((highlightedIndex - 1).coerceAtLeast(0))
                                }
                                true
                            }

                            Key.Enter,
                            Key.NumPadEnter -> {
                                results.getOrNull(highlightedIndex)?.let(onSelect)
                                true
                            }

                            Key.Escape -> {
                                onDismiss()
                                true
                            }

                            else -> false
                        }
                    },
                )

                if (results.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.cardAlt, panelShape)
                            .border(1.dp, palette.border, panelShape)
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                    ) {
                        Text(
                            text = "没有匹配的组件",
                            color = palette.textMuted,
                            fontSize = 13.sp,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(results, key = { _, item -> item.key }) { index, item ->
                            SearchResultRow(
                                entry = item,
                                selected = index == highlightedIndex || item.key == selectedKey,
                                onClick = { onSelect(item) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    entry: SidebarSearchEntry,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val rowShape = RoundedCornerShape(10.dp)
    val rowBackground = if (selected) {
        if (palette.isDark) palette.primary.copy(alpha = 0.22f) else palette.primary.copy(alpha = 0.10f)
    } else {
        palette.cardAlt
    }
    val borderColor = if (selected) palette.primary.copy(alpha = 0.36f) else palette.border

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackground, rowShape)
            .border(1.dp, borderColor, rowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = entry.label,
                color = palette.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.key,
                color = palette.textMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!entry.available) {
            SidebarSoonTag()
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


