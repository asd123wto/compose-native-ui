package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.*
import xyz.labmem.compose.nativeui.theme.NativeLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.ranges.coerceAtLeast
import xyz.labmem.compose.nativeui.generated.resources.Res as NativeUiRes

private const val PAGE_OVERVIEW = "overview"
private const val PAGE_ICON = "icon"
private const val PAGE_LAYOUT = "layout"
private const val PAGE_SPACE = "space"
private const val PAGE_GRID = "grid"
private const val PAGE_FLEX = "flex"
private const val PAGE_SPLIT = "split"
private const val PAGE_AVATAR = "avatar"
private const val PAGE_BADGE = "badge"
private const val PAGE_ALERT = "alert"
private const val PAGE_MARQUEE = "marquee"
private const val PAGE_BUTTON = "button"
private const val PAGE_CARD = "card"
private const val PAGE_CAROUSEL = "carousel"
private const val PAGE_COLLAPSE = "collapse"
private const val PAGE_DIVIDER = "divider"
private const val PAGE_TAG = "tag"
private const val PAGE_TYPOGRAPHY = "typography"
private const val PAGE_GRADIENT_TEXT = "gradient-text"
private const val PAGE_PAGE_HEADER = "page-header"
private const val PAGE_WATERMARK = "watermark"
private const val PAGE_FLOAT_BUTTON = "float-button"
private const val PAGE_EMPTY = "empty"
private const val PAGE_ELLIPSIS = "ellipsis"
private const val PAGE_TOOLTIP = "tooltip"
private const val PAGE_INPUT = "input"
private const val PAGE_INPUT_OTP = "input-otp"
private const val PAGE_INPUT_NUMBER = "input-number"
private const val PAGE_SLIDER = "slider"
private const val PAGE_AUTO_COMPLETE = "auto-complete"
private const val PAGE_CASCADER = "cascader"
private const val PAGE_COLOR_PICKER = "color-picker"
private const val PAGE_DATE_PICKER = "date-picker"
private const val PAGE_TIME_PICKER = "time-picker"
private const val PAGE_DYNAMIC_INPUT = "dynamic-input"
private const val PAGE_DYNAMIC_TAGS = "dynamic-tags"
private const val PAGE_MENTION = "mention"
private const val PAGE_RATE = "rate"
private const val PAGE_FORM = "form"
private const val PAGE_SELECT = "select"
private const val PAGE_TRANSFER = "transfer"
private const val PAGE_TREE_SELECT = "tree-select"
private const val PAGE_UPLOAD = "upload"
private const val PAGE_IMAGE = "image"
private const val PAGE_LIST = "list"
private const val PAGE_CALENDAR = "calendar"
private const val PAGE_CODE = "code"
private const val PAGE_DATA_TABLE = "data-table"
private const val PAGE_INFINITE_SCROLL = "infinite-scroll"
private const val PAGE_HIGHLIGHT = "highlight"
private const val PAGE_HEATMAP = "heatmap"
private const val PAGE_TABLE = "table"
private const val PAGE_LOG = "log"
private const val PAGE_QR_CODE = "qr-code"
private const val PAGE_COUNTDOWN = "countdown"
private const val PAGE_NUMBER_ANIMATION = "number-animation"
private const val PAGE_DESCRIPTIONS = "descriptions"
private const val PAGE_STATISTIC = "statistic"
private const val PAGE_THING = "thing"
private const val PAGE_TIME = "time"
private const val PAGE_TIMELINE = "timeline"
private const val PAGE_SWITCH = "switch"
private const val PAGE_CHECKBOX = "checkbox"
private const val PAGE_RADIO = "radio"
private const val PAGE_TABS = "tabs"
private const val PAGE_AFFIX = "affix"
private const val PAGE_ANCHOR = "anchor"
private const val PAGE_BREADCRUMB = "breadcrumb"
private const val PAGE_BACK_TOP = "back-top"
private const val PAGE_LOADING_BAR = "loading-bar"
private const val PAGE_MENU = "menu"
private const val PAGE_DROPDOWN = "dropdown"
private const val PAGE_PAGINATION = "pagination"
private const val PAGE_STEPS = "steps"
private const val PAGE_MESSAGE = "message"
private const val PAGE_NOTIFICATION = "notification"
private const val PAGE_DIALOG = "dialog"
private const val PAGE_DRAWER = "drawer"
private const val PAGE_MODAL = "modal"
private const val PAGE_POPCONFIRM = "popconfirm"
private const val PAGE_POPOVER = "popover"
private const val PAGE_POPSELECT = "popselect"
private const val PAGE_PROGRESS = "progress"
private const val PAGE_RESULT = "result"
private const val PAGE_SKELETON = "skeleton"
private const val PAGE_SPIN = "spin"
private const val PAGE_TREE = "tree"
private const val PAGE_CONFIG_PROVIDER = "config-provider"
private const val PAGE_ELEMENT = "element"
private const val PAGE_GLOBAL_STYLE = "global-style"
private const val PAGE_CUSTOMIZATION = "customization"
private const val PAGE_COLLAPSE_TRANSITION = "collapse-transition"
private const val PAGE_DISCRETE = "discrete"
private const val PAGE_SCROLLBAR = "scrollbar"
private const val PAGE_VIRTUAL_LIST = "virtual-list"
private const val DEMO_REPO_URL = "https://gitee.com/notar_development_group/compose-desktop-ui"
private val DOC_HEADER_HEIGHT = 60.dp
private val DOC_DESKTOP_SIDEBAR_WIDTH = 272.dp
internal val DOC_RIGHT_RAIL_WIDTH = 210.dp
private val DOC_SIDEBAR_REVEAL_WIDTH = 1200.dp
internal val DOC_RIGHT_RAIL_REVEAL_WIDTH = 900.dp

private val sidebarMenuOptions: List<NativeMenuNode> = listOf(
    sidebarMenuItem(PAGE_OVERVIEW, "概览 Overview"),
    NativeMenuGroupOption(
        key = "group-general",
        label = "通用组件(15)",
        children = listOf(
            sidebarMenuItem(PAGE_AVATAR, "头像 Avatar"),
            sidebarMenuItem(PAGE_BUTTON, "按钮 Button"),
            sidebarMenuItem(PAGE_CARD, "卡片 Card"),
            sidebarMenuItem(PAGE_CAROUSEL, "轮播图 Carousel"),
            sidebarMenuItem(PAGE_COLLAPSE, "折叠面板 Collapse"),
            sidebarMenuItem(PAGE_DIVIDER, "分割线 Divider"),
            sidebarMenuItem(PAGE_DROPDOWN, "下拉菜单 Dropdown"),
            sidebarMenuItem(PAGE_ELLIPSIS, "文本省略 Ellipsis"),
            sidebarMenuItem(PAGE_GRADIENT_TEXT, "渐变文字 Gradient Text"),
            sidebarMenuItem(PAGE_ICON, "图标 Icon"),
            sidebarMenuItem(PAGE_PAGE_HEADER, "页头 PageHeader"),
            sidebarMenuItem(PAGE_TAG, "标签 Tag"),
            sidebarMenuItem(PAGE_TYPOGRAPHY, "排印 Typography"),
            sidebarMenuItem(PAGE_WATERMARK, "水印 Watermark"),
            sidebarMenuItem(PAGE_FLOAT_BUTTON, "悬浮按钮 Float Button"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-input",
        label = "数据录入组件(21)",
        children = listOf(
            sidebarMenuItem(PAGE_AUTO_COMPLETE, "自动填充 Auto Complete"),
            sidebarMenuItem(PAGE_CASCADER, "级联选择 Cascader"),
            sidebarMenuItem(PAGE_COLOR_PICKER, "颜色选择器 Color Picker"),
            sidebarMenuItem(PAGE_CHECKBOX, "复选框 Checkbox"),
            sidebarMenuItem(PAGE_DATE_PICKER, "日期选择器 Date Picker"),
            sidebarMenuItem(PAGE_DYNAMIC_INPUT, "动态录入 Dynamic Input"),
            sidebarMenuItem(PAGE_DYNAMIC_TAGS, "动态标签 Dynamic Tags"),
            sidebarMenuItem(PAGE_FORM, "表单 Form"),
            sidebarMenuItem(PAGE_INPUT, "文本输入 Input"),
            sidebarMenuItem(PAGE_INPUT_NUMBER, "数字输入 Input Number"),
            sidebarMenuItem(PAGE_INPUT_OTP, "验证码 Input OTP"),
            sidebarMenuItem(PAGE_MENTION, "提及 Mention"),
            sidebarMenuItem(PAGE_RADIO, "单选框 Radio"),
            sidebarMenuItem(PAGE_RATE, "评分 Rate"),
            sidebarMenuItem(PAGE_SELECT, "选择器 Select"),
            sidebarMenuItem(PAGE_SLIDER, "滑动选择 Slider"),
            sidebarMenuItem(PAGE_SWITCH, "开关 Switch"),
            sidebarMenuItem(PAGE_TIME_PICKER, "时间选择器 Time Picker"),
            sidebarMenuItem(PAGE_TRANSFER, "穿梭框 Transfer"),
            sidebarMenuItem(PAGE_TREE_SELECT, "树型选择 Tree Select"),
            sidebarMenuItem(PAGE_UPLOAD, "上传 Upload"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-display",
        label = "数据展示组件(20)",
        children = listOf(
            sidebarMenuItem(PAGE_CALENDAR, "日历 Calendar"),
            sidebarMenuItem(PAGE_COUNTDOWN, "倒计时 Countdown"),
            sidebarMenuItem(PAGE_CODE, "代码 Code"),
            sidebarMenuItem(PAGE_DATA_TABLE, "数据表格 Data Table"),
            sidebarMenuItem(PAGE_DESCRIPTIONS, "描述 Descriptions"),
            sidebarMenuItem(PAGE_EMPTY, "空状态 Empty"),
            sidebarMenuItem(PAGE_IMAGE, "图像 Image"),
            sidebarMenuItem(PAGE_LIST, "列表 List"),
            sidebarMenuItem(PAGE_LOG, "日志 Log"),
            sidebarMenuItem(PAGE_NUMBER_ANIMATION, "数字动画 Number Animation"),
            sidebarMenuItem(PAGE_QR_CODE, "二维码 QR Code"),
            sidebarMenuItem(PAGE_STATISTIC, "统计数据 Statistic"),
            sidebarMenuItem(PAGE_TABLE, "表格 Table"),
            sidebarMenuItem(PAGE_THING, "东西 Thing"),
            sidebarMenuItem(PAGE_TIME, "时间 Time"),
            sidebarMenuItem(PAGE_TIMELINE, "时间线 Timeline"),
            sidebarMenuItem(PAGE_TREE, "树 Tree"),
            sidebarMenuItem(PAGE_INFINITE_SCROLL, "无限滚动 Infinite Scroll"),
            sidebarMenuItem(PAGE_HIGHLIGHT, "高亮文本 Highlight"),
            sidebarMenuItem(PAGE_HEATMAP, "热力图 Heatmap"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-navigation",
        label = "导航组件(9)",
        children = listOf(
            sidebarMenuItem(PAGE_AFFIX, "固钉 Affix"),
            sidebarMenuItem(PAGE_ANCHOR, "锚点 Anchor"),
            sidebarMenuItem(PAGE_BACK_TOP, "回到顶部 Back Top"),
            sidebarMenuItem(PAGE_BREADCRUMB, "面包屑 Breadcrumb"),
            sidebarMenuItem(PAGE_LOADING_BAR, "加载条 Loading Bar"),
            sidebarMenuItem(PAGE_MENU, "菜单 Menu"),
            sidebarMenuItem(PAGE_PAGINATION, "分页 Pagination"),
            sidebarMenuItem(PAGE_STEPS, "步骤条 Steps"),
            sidebarMenuItem(PAGE_TABS, "标签页 Tabs"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-feedback",
        label = "反馈组件(16)",
        children = listOf(
            sidebarMenuItem(PAGE_ALERT, "警告 Alert"),
            sidebarMenuItem(PAGE_BADGE, "标记 Badge"),
            sidebarMenuItem(PAGE_DIALOG, "对话框 Dialog"),
            sidebarMenuItem(PAGE_DRAWER, "抽屉 Drawer"),
            sidebarMenuItem(PAGE_MARQUEE, "跑马灯 Marquee"),
            sidebarMenuItem(PAGE_MESSAGE, "消息 Message"),
            sidebarMenuItem(PAGE_MODAL, "模态框 Modal"),
            sidebarMenuItem(PAGE_NOTIFICATION, "通知 Notification"),
            sidebarMenuItem(PAGE_POPCONFIRM, "弹出确认 Popconfirm"),
            sidebarMenuItem(PAGE_POPOVER, "弹出信息 Popover"),
            sidebarMenuItem(PAGE_POPSELECT, "弹出选择 Popselect"),
            sidebarMenuItem(PAGE_PROGRESS, "进度 Progress"),
            sidebarMenuItem(PAGE_RESULT, "结果页 Result"),
            sidebarMenuItem(PAGE_SKELETON, "骨架屏 Skeleton"),
            sidebarMenuItem(PAGE_SPIN, "加载 Spin"),
            sidebarMenuItem(PAGE_TOOLTIP, "文字提示 Tooltip"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-layout",
        label = "布局组件(5)",
        children = listOf(
            sidebarMenuItem(PAGE_FLEX, "弹性布局 Flex"),
            sidebarMenuItem(PAGE_LAYOUT, "布局 Layout"),
            sidebarMenuItem(PAGE_GRID, "栅格 Grid"),
            sidebarMenuItem(PAGE_SPACE, "间距 Space"),
            sidebarMenuItem(PAGE_SPLIT, "面板分割 Split"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-utility",
        label = "工具组件(4)",
        children = listOf(
            sidebarMenuItem(PAGE_COLLAPSE_TRANSITION, "折叠过渡 Collapse Transition"),
            sidebarMenuItem(PAGE_DISCRETE, "离散 API Discrete API"),
            sidebarMenuItem(PAGE_SCROLLBAR, "滚动条 Scrollbar"),
            sidebarMenuItem(PAGE_VIRTUAL_LIST, "虚拟列表 Virtual List"),
        ),
    ),
    NativeMenuGroupOption(
        key = "group-config",
        label = "配置组件(4)",
        children = listOf(
            sidebarMenuItem(PAGE_CONFIG_PROVIDER, "全局化配置 Config Provider"),
            sidebarMenuItem(PAGE_ELEMENT, "元素 Element"),
            sidebarMenuItem(PAGE_GLOBAL_STYLE, "全局样式 Global Style"),
            sidebarMenuItem(PAGE_CUSTOMIZATION, "自定义样式 Customization"),
        ),
    ),
)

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
    language: DemoLanguage,
    onLanguageChange: (DemoLanguage) -> Unit,
    searchShortcutSignal: Int = 0,
    onSystemNotificationRequest: (() -> Unit)? = null,
    startupSplash: DemoStartupHandle = NoopDemoStartupHandle,
    onTrace: (String) -> Unit = {},
) {
    LaunchedEffect(Unit) {
        onTrace("rebuilt app composed")
    }
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    DemoRuntimeL10n.locale = locale
    val localizedSidebarOptions = remember(locale.localeTag) {
        localizeSidebarMenuOptions(sidebarMenuOptions, locale)
    }
    val demoRoutes = remember { buildDemoRoutes(sidebarMenuOptions) }
    val demoRouter = rememberNativeRouter(
        routes = demoRoutes,
        initialRoute = NativeRouteTarget.Name(PAGE_OVERVIEW),
    )
    val selectedKey = demoRouter.currentRoute.name ?: PAGE_OVERVIEW
    val menuItemLabelMap = remember(localizedSidebarOptions) {
        buildSidebarLabelMap(localizedSidebarOptions)
    }
    val sidebarSearchEntries = remember(localizedSidebarOptions) {
        buildSidebarSearchEntries(localizedSidebarOptions)
    }
    var shellReady by remember { mutableStateOf(false) }
    var interactiveReady by remember { mutableStateOf(false) }
    var renderedKey by remember { mutableStateOf(PAGE_OVERVIEW) }
    var contentLoading by remember { mutableStateOf(false) }
    var warmedPageKeys by remember { mutableStateOf(setOf(PAGE_OVERVIEW)) }
    val messageHostState = remember { NativeMessageHostState() }
    val pushMessage: (NativeMessageItem) -> Unit = remember(messageHostState) {
        { item ->
            messageHostState.create(item)
            Unit
        }
    }
    var notificationPlacement by remember { mutableStateOf(NativeNotificationPlacement.TopRight) }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchHighlightIndex by remember { mutableIntStateOf(0) }
    var sidebarRevealKey by remember { mutableStateOf<String?>(null) }
    val searchInputController = rememberNativeInputController()
    val searchResults = remember(searchQuery, sidebarSearchEntries) {
        filterSidebarSearchEntries(sidebarSearchEntries, searchQuery)
    }
    val notificationHostState = if (interactiveReady) rememberNativeNotificationHostState() else null
    val notificationMaxHostState = if (interactiveReady) rememberNativeNotificationHostState() else null
    val notificationPlacementHostState = if (interactiveReady) rememberNativeNotificationHostState() else null

    fun openComponentSearch() {
        searchVisible = true
    }

    fun closeComponentSearch() {
        searchVisible = false
        searchQuery = ""
        searchHighlightIndex = 0
    }

    fun jumpToSearchEntry(entry: SidebarSearchEntry) {
        demoRouter.navigate(NativeRouteTarget.Name(entry.key))
        sidebarRevealKey = entry.key
        closeComponentSearch()
    }

    LaunchedEffect(Unit) {
        demoAwaitUiFrame()
        shellReady = true
        onTrace("rebuilt shell ready")
        startupSplash.update(
            locale.demoMessage("demo.startup.shellReady", fallback = "主界面骨架已就绪"),
            locale.demoMessage("demo.startup.mountingInteractive", fallback = "正在挂载交互组件..."),
            0.96f,
        )
        demoAwaitUiFrame()
        delay(90L)
        interactiveReady = true
        onTrace("rebuilt interactive ready")
        startupSplash.update(
            locale.demoMessage("demo.startup.appReady", fallback = "主界面已就绪"),
            locale.demoMessage("demo.startup.enteringDocs", fallback = "正在进入文档首页..."),
            1.0f,
        )
        delay(120L)
        startupSplash.close()
    }

    LaunchedEffect(selectedKey) {
        if (selectedKey == renderedKey) return@LaunchedEffect
        val firstVisit = selectedKey !in warmedPageKeys
        contentLoading = true
        demoAwaitUiFrame()
        delay(if (firstVisit) 140L else 64L)
        renderedKey = selectedKey
        warmedPageKeys = warmedPageKeys + selectedKey
        demoAwaitUiFrame()
        delay(if (firstVisit) 110L else 36L)
        contentLoading = false
    }

    LaunchedEffect(searchVisible) {
        if (searchVisible) {
            demoAwaitUiFrame()
            searchInputController.focus()
        }
    }

    LaunchedEffect(searchShortcutSignal) {
        if (searchShortcutSignal > 0) {
            openComponentSearch()
        }
    }

    LaunchedEffect(searchResults) {
        searchHighlightIndex =
            if (searchResults.isEmpty()) 0 else searchHighlightIndex.coerceIn(0, searchResults.lastIndex)
    }

    NativeRouterProvider(demoRouter) {
        NativeModalPointerTracker(modifier = Modifier.fillMaxSize()) {
            NativeWatermarkOverlayHost(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.body),
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val adaptiveInfo = remember(maxWidth) {
                        NativeAdaptiveInfo(width = maxWidth, breakpoint = nativeBreakpointForWidth(maxWidth))
                    }
                    val showDesktopSidebar = maxWidth >= DOC_SIDEBAR_REVEAL_WIDTH

                    CompositionLocalProvider(
                        LocalNativeAdaptiveInfo provides adaptiveInfo,
                        LocalDemoMessageDispatcher provides pushMessage,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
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
                if (interactiveReady) {
                    NativeMessageViewport(
                        messages = messageHostState.items,
                        onDismiss = messageHostState::destroy,
                        modifier = Modifier.fillMaxSize(),
                        width = 720.dp,
                        edgePadding = 12.dp,
                        popupLayer = true,
                    )
                }

                if (!shellReady) {
                    RebuiltAppStartupShell(
                        showSidebar = showDesktopSidebar,
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        DocTopHeader(
                            selectedKey = selectedKey,
                            options = localizedSidebarOptions,
                            showDesktopControls = showDesktopSidebar,
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange,
                            language = language,
                            onLanguageChange = onLanguageChange,
                            onSystemNotificationRequest = onSystemNotificationRequest,
                            onSearchOpen = ::openComponentSearch,
                            onSelect = {
                                demoRouter.navigate(NativeRouteTarget.Name(it))
                                sidebarRevealKey = it
                            },
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            if (showDesktopSidebar) {
                                if (interactiveReady) {
                                    DocSidebar(
                                        options = localizedSidebarOptions,
                                        selectedKey = selectedKey,
                                        revealSelectedKey = sidebarRevealKey,
                                        onRevealConsumed = { sidebarRevealKey = null },
                                        onSelect = { demoRouter.navigate(NativeRouteTarget.Name(it)) },
                                    )
                                } else {
                                    RebuiltSidebarSkeleton()
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    if (interactiveReady && notificationHostState != null) {
                                        if (isLazyDocPage(renderedKey)) {
                                            RenderDocPage(
                                                pageKey = renderedKey,
                                                onPushMessage = pushMessage,
                                                messageHostState = messageHostState,
                                                notificationHostState = notificationHostState,
                                                notificationMaxHostState = notificationMaxHostState,
                                                notificationPlacementHostState = notificationPlacementHostState,
                                                onNotificationPlacementChange = { notificationPlacement = it },
                                                componentLabels = menuItemLabelMap,
                                            )
                                        } else {
                                            key(renderedKey) {
                                                val docScrollbarState = rememberNativeScrollbarState()
                                                DocDocumentLayout(
                                                    pageKey = renderedKey,
                                                    scrollbarState = docScrollbarState,
                                                ) { pageScrollState ->
                                                    RenderDocPage(
                                                        pageKey = renderedKey,
                                                        onPushMessage = pushMessage,
                                                        messageHostState = messageHostState,
                                                        notificationHostState = notificationHostState,
                                                        notificationMaxHostState = notificationMaxHostState,
                                                        notificationPlacementHostState = notificationPlacementHostState,
                                                        onNotificationPlacementChange = { notificationPlacement = it },
                                                        componentLabels = menuItemLabelMap,
                                                        pageScrollState = pageScrollState,
                                                    )
                                                }

                                                if (renderedKey == PAGE_BACK_TOP) {
                                                    NativeBackTop(
                                                        modifier = Modifier.fillMaxSize(),
                                                        scrollState = docScrollbarState.verticalScrollState,
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        RebuiltContentSkeleton()
                                    }

                                    NativeSpin(
                                        modifier = Modifier.fillMaxSize(),
                                        spinning = contentLoading || !interactiveReady,
                                        description = if (interactiveReady) {
                                            locale.t("demo.loadingPage")
                                        } else {
                                            locale.t("demo.preparingUi")
                                        },
                                        size = 22.dp,
                                    ) {}
                                }
                            }
                        }
                    }
                }

                if (interactiveReady) {
                    if (notificationHostState != null) {
                        if (
                            renderedKey == PAGE_NOTIFICATION &&
                            notificationMaxHostState != null &&
                            notificationPlacementHostState != null
                        ) {
                            NotificationDemoViewports(
                                hostState = notificationHostState,
                                maxHostState = notificationMaxHostState,
                                placementHostState = notificationPlacementHostState,
                                placement = notificationPlacement,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            NativeNotificationViewport(
                                items = notificationHostState.items,
                                onDismiss = { id -> notificationHostState.destroy(id) },
                                modifier = Modifier.fillMaxSize(),
                                width = 365.dp,
                                max = 0,
                                scrollable = true,
                                placement = NativeNotificationPlacement.TopRight,
                                edgePadding = 24.dp,
                            )
                        }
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
        }
    }
}
}
}

@Composable
private fun DocTopHeader(
    selectedKey: String,
    options: List<NativeMenuNode>,
    showDesktopControls: Boolean,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    language: DemoLanguage,
    onLanguageChange: (DemoLanguage) -> Unit,
    onSystemNotificationRequest: (() -> Unit)?,
    onSearchOpen: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    val adaptiveInfo = LocalNativeAdaptiveInfo.current
    val compact = adaptiveInfo.breakpoint == NativeBreakpoint.Compact
    val horizontalPadding = if (compact) 16.dp else 32.dp
    val searchUsesWeight = compact || !showDesktopControls

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(DOC_HEADER_HEIGHT)
            .background(palette.body),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DocHeaderLogo(showText = !compact)

            if (showDesktopControls) {
                NativeMenu(
                    modifier = Modifier.weight(1f),
                    options = listOf(
                        NativeMenuOption(key = PAGE_OVERVIEW, label = locale.demoMessage("demo.nav.top.overview", fallback = "概览")),
                        NativeMenuOption(key = PAGE_BUTTON, label = locale.demoMessage("demo.nav.top.components", fallback = "组件")),
                    ),
                    value = if (selectedKey == PAGE_OVERVIEW) PAGE_OVERVIEW else PAGE_BUTTON,
                    mode = NativeMenuMode.Horizontal,
                    onUpdateValue = { key, _ -> onSelect(key as String) },
                )
            }

            Box(if (searchUsesWeight) Modifier.weight(1f) else Modifier.width(216.dp)) {
                NativeTextField(
                    value = "",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = locale.demoMessage("demo.search.placeholder.short", fallback = "搜索"),
                    type = NativeInputType.Search,
                    readOnly = true,
                    onFocus = onSearchOpen,
                )
            }

            if (showDesktopControls) {
                DocHeaderActions(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    onSystemNotificationRequest = onSystemNotificationRequest,
                )
            } else {
                DocMobileMenuPopover(
                    options = options,
                    selectedKey = selectedKey,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    language = language,
                    onLanguageChange = onLanguageChange,
                    onSystemNotificationRequest = onSystemNotificationRequest,
                    onSelect = onSelect,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border),
        )
    }
}

@Composable
private fun DocHeaderLogo(showText: Boolean) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusMedium)

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .background(palette.cardAlt, shape)
                .border(1.dp, palette.border, shape)
                .padding(3.dp)
                .size(32.dp),
        ) {
            NativeImage(
                src = NativeUiRes.getUri("drawable/logo_nativeui.svg"),
                previewDisabled = true,
                alt = "NativeUI Logo",
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (showText) {
            Text(
                text = locale.demoMessage("demo.app.brand", fallback = "NativeUI"),
                color = palette.text,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DocHeaderActions(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    language: DemoLanguage,
    onLanguageChange: (DemoLanguage) -> Unit,
    onSystemNotificationRequest: (() -> Unit)?,
) {
    val locale = NativeThemeDefaults.locale
    val externalUriHandler = LocalNativeExternalUriHandler.current
    val scope = rememberCoroutineScope()
    val nextThemeLabel = when (themeMode) {
        ThemeMode.Light -> locale.demoMessage("demo.theme.dark", fallback = "深色")
        ThemeMode.Dark -> locale.demoMessage("demo.theme.system", fallback = "系统")
        ThemeMode.System -> locale.demoMessage("demo.theme.light", fallback = "浅色")
    }
    val nextLanguageLabel = when (language) {
        DemoLanguage.ZhCN -> "English"
        DemoLanguage.EnUS -> "中文"
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeButton(
            text = nextLanguageLabel,
            size = NativeSize.Small,
            level = NativeButtonLevel.Quaternary,
            onClick = {
                onLanguageChange(if (language == DemoLanguage.ZhCN) DemoLanguage.EnUS else DemoLanguage.ZhCN)
            },
        )
        NativeButton(
            text = nextThemeLabel,
            size = NativeSize.Small,
            level = NativeButtonLevel.Quaternary,
            onClick = {
                onThemeModeChange(
                    when (themeMode) {
                        ThemeMode.Light -> ThemeMode.Dark
                        ThemeMode.Dark -> ThemeMode.System
                        ThemeMode.System -> ThemeMode.Light
                    },
                )
            },
        )
        if (onSystemNotificationRequest != null) {
            NativeButton(
                text = locale.demoMessage("demo.desktop.notification.button", fallback = "系统通知"),
                size = NativeSize.Small,
                level = NativeButtonLevel.Quaternary,
                onClick = onSystemNotificationRequest,
            )
        }
        NativeButton(
            text = "Gitee",
            size = NativeSize.Small,
            level = NativeButtonLevel.Quaternary,
            onClick = {
                scope.launch {
                    externalUriHandler.open(DEMO_REPO_URL)
                }
            },
        )
        Text(
            text = NativeUiVersion.DISPLAY_VERSION,
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun DocMobileMenuPopover(
    options: List<NativeMenuNode>,
    selectedKey: String,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    language: DemoLanguage,
    onLanguageChange: (DemoLanguage) -> Unit,
    onSystemNotificationRequest: (() -> Unit)?,
    onSelect: (String) -> Unit,
) {
    var show by remember { mutableStateOf(false) }
    val menuScrollState = rememberScrollState()
    val density = LocalDensity.current
    val adaptiveInfo = LocalNativeAdaptiveInfo.current
    val popupPositionProvider = remember(density) {
        DocMobileMenuPositionProvider(
            marginPx = with(density) { 12.dp.roundToPx() },
            gapPx = with(density) { 8.dp.roundToPx() },
        )
    }
    val menuWidth = minOf(288.dp, (adaptiveInfo.width - 24.dp).coerceAtLeast(180.dp))
    val wasShown = show

    Box {
        NativeButton(
            text = "",
            size = NativeSize.Small,
            level = NativeButtonLevel.Quaternary,
            circle = true,
            icon = { DocMenuGlyph(color = NativeThemeDefaults.palette.text) },
            onClick = { show = !wasShown },
        )

        if (show) {
            Popup(
                popupPositionProvider = popupPositionProvider,
                onDismissRequest = { show = false },
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    clippingEnabled = false,
                ),
            ) {
                NativeSurface(
                    modifier = Modifier.width(menuWidth),
                    padded = false,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 560.dp)
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            NativeTabs(
                                items = listOf(
                                    NativeThemeDefaults.locale.demoMessage(
                                        "demo.theme.light",
                                        fallback = "浅色",
                                    ),
                                    NativeThemeDefaults.locale.demoMessage(
                                        "demo.theme.dark",
                                        fallback = "深色",
                                    ),
                                    NativeThemeDefaults.locale.demoMessage(
                                        "demo.theme.system",
                                        fallback = "系统",
                                    ),
                                ),
                                selectedIndex = when (themeMode) {
                                    ThemeMode.Light -> 0
                                    ThemeMode.Dark -> 1
                                    ThemeMode.System -> 2
                                },
                                onSelectedChange = { index ->
                                    onThemeModeChange(
                                        when (index) {
                                            0 -> ThemeMode.Light
                                            1 -> ThemeMode.Dark
                                            else -> ThemeMode.System
                                        },
                                    )
                                },
                                type = NativeTabsType.Segment,
                            )
                            NativeTabs(
                                items = listOf(
                                    NativeThemeDefaults.locale.demoMessage(
                                        "demo.language.zhCN",
                                        fallback = "中文",
                                    ),
                                    NativeThemeDefaults.locale.demoMessage(
                                        "demo.language.enUS",
                                        fallback = "English",
                                    ),
                                ),
                                selectedIndex = if (language == DemoLanguage.ZhCN) 0 else 1,
                                onSelectedChange = { index ->
                                    onLanguageChange(if (index == 0) DemoLanguage.ZhCN else DemoLanguage.EnUS)
                                },
                                type = NativeTabsType.Segment,
                            )
                            if (onSystemNotificationRequest != null) {
                                NativeButton(
                                    text = NativeThemeDefaults.locale.demoMessage(
                                        "demo.desktop.notification.button",
                                        fallback = "系统通知",
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    size = NativeSize.Small,
                                    level = NativeButtonLevel.Secondary,
                                    block = true,
                                    onClick = {
                                        show = false
                                        onSystemNotificationRequest()
                                    },
                                )
                            }
                        }
                        NativeMenu(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp),
                            options = options,
                            value = selectedKey,
                            mode = NativeMenuMode.Vertical,
                            verticalScrollState = menuScrollState,
                            rootIndent = 10.dp,
                            indent = 16.dp,
                            onUpdateValue = { key, _ ->
                                show = false
                                onSelect(key as String)
                            },
                        )
                    }
                }
            }
        }
    }
}

private class DocMobileMenuPositionProvider(
    private val marginPx: Int,
    private val gapPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
        val preferredX = when (layoutDirection) {
            LayoutDirection.Rtl -> anchorBounds.left
            LayoutDirection.Ltr -> anchorBounds.right - popupContentSize.width
        }
        val x = preferredX.coerceIn(marginPx, maxX)

        val belowY = anchorBounds.bottom + gapPx
        val aboveY = anchorBounds.top - gapPx - popupContentSize.height
        val maxY = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
        val y = when {
            belowY <= maxY -> belowY
            aboveY >= marginPx -> aboveY
            else -> belowY.coerceIn(marginPx, maxY)
        }

        return IntOffset(x, y)
    }
}

@Composable
private fun DocMenuGlyph(color: androidx.compose.ui.graphics.Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val stroke = 1.8f
        val left = size.width * 0.2f
        val right = size.width * 0.8f
        drawLine(color, androidx.compose.ui.geometry.Offset(left, size.height * 0.3f), androidx.compose.ui.geometry.Offset(right, size.height * 0.3f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, androidx.compose.ui.geometry.Offset(left, size.height * 0.5f), androidx.compose.ui.geometry.Offset(right, size.height * 0.5f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, androidx.compose.ui.geometry.Offset(left, size.height * 0.7f), androidx.compose.ui.geometry.Offset(right, size.height * 0.7f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
private fun DocDocumentLayout(
    pageKey: String,
    scrollbarState: NativeScrollbarState,
    content: @Composable (ScrollState) -> Unit,
) {
    val anchorRegistry = remember(pageKey) { DocPageAnchorRegistry() }
    val anchorState = rememberNativeAnchorState(scrollbarState.verticalScrollState)
    val anchorEntries = anchorRegistry.entries

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptiveInfo = LocalNativeAdaptiveInfo.current
        val showRightRail = adaptiveInfo.width >= DOC_RIGHT_RAIL_REVEAL_WIDTH && pageKey != PAGE_OVERVIEW
        val horizontalPadding = when (adaptiveInfo.breakpoint) {
            NativeBreakpoint.Compact -> 16.dp
            NativeBreakpoint.Medium -> 28.dp
            NativeBreakpoint.Expanded -> 40.dp
            NativeBreakpoint.Wide -> 56.dp
        }
        val verticalPadding = if (adaptiveInfo.breakpoint == NativeBreakpoint.Compact) 22.dp else 36.dp
        val rightRailWidth = if (adaptiveInfo.breakpoint == NativeBreakpoint.Medium) 184.dp else DOC_RIGHT_RAIL_WIDTH

        CompositionLocalProvider(
            LocalDocPageAnchorRegistry provides anchorRegistry,
            LocalDocPageAnchorState provides anchorState,
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                NativeScrollbar(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    state = scrollbarState,
                ) {
                    NativeAnchorHost(
                        state = anchorState,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                            verticalArrangement = Arrangement.spacedBy(22.dp),
                        ) {
                            content(scrollbarState.verticalScrollState)
                        }
                    }
                }

                if (showRightRail) {
                    Box(
                        modifier = Modifier
                            .width(rightRailWidth)
                            .fillMaxHeight()
                            .padding(
                                start = 22.dp,
                                top = verticalPadding + 8.dp,
                                end = 8.dp,
                                bottom = 24.dp,
                            ),
                    ) {
                        if (anchorEntries.isNotEmpty()) {
                            DocPageRightAnchor(
                                entries = anchorEntries,
                                state = anchorState,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocPageRightAnchor(
    entries: List<DocPageAnchorEntry>,
    state: NativeAnchorState,
    modifier: Modifier = Modifier,
) {
    val demoLinks = entries
        .filter { it.kind == DocPageAnchorKind.Demo }
        .map { NativeAnchorLinkSpec(title = it.title, href = "#${it.id}") }
    val apiLinks = entries
        .filter { it.kind == DocPageAnchorKind.Api }
        .map { NativeAnchorLinkSpec(title = it.title, href = "#${it.id}") }
    val links = if (apiLinks.isEmpty()) {
        demoLinks
    } else {
        demoLinks + NativeAnchorLinkSpec(
            title = "API",
            children = apiLinks,
        )
    }

    Box(modifier = modifier) {
        NativeAnchor(
            state = state,
            links = links,
            showRail = false,
            showBackground = false,
            internalScrollable = true,
            maxHeight = 720.dp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RebuiltAppStartupShell(
    showSidebar: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
    ) {
        if (showSidebar) {
            RebuiltSidebarSkeleton()
        }
        NativeSurface(modifier = Modifier.weight(1f), padded = false) {
            RebuiltContentSkeleton()
        }
    }
}

@Composable
private fun RebuiltSidebarSkeleton() {
    NativeSurface(modifier = Modifier.width(DOC_DESKTOP_SIDEBAR_WIDTH).fillMaxHeight(), padded = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            repeat(8) {
                SkeletonBar(
                    width = when (it % 4) {
                        0 -> 0.78f
                        1 -> 0.62f
                        2 -> 0.86f
                        else -> 0.54f
                    },
                    height = 14.dp,
                )
            }
        }
    }
}

@Composable
private fun RebuiltContentSkeleton() {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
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
            NativeSpin(size = 24.dp, color = palette.primary, description = locale.t("demo.preparingUi"))
        }
    }
}

@Composable
private fun BoxScope.RebuiltContentOverlayPlaceholder() {
    val locale = NativeThemeDefaults.locale
    NativeSpin(
        modifier = Modifier.fillMaxSize(),
        spinning = true,
        description = locale.t("demo.preparingUi"),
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
    revealSelectedKey: String?,
    onRevealConsumed: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val menuController = rememberNativeMenuController()
    val menuScrollState = rememberScrollState()
    val menuOptionPositions = remember { mutableStateMapOf<String, IntRange>() }

    LaunchedEffect(revealSelectedKey) {
        val key = revealSelectedKey ?: return@LaunchedEffect
        demoAwaitUiFrame()
        demoAwaitUiFrame()
        menuController.showOption(key)
        scrollSidebarMenuToKey(
            key = key,
            scrollState = menuScrollState,
            optionPositions = menuOptionPositions,
        )
        onRevealConsumed()
    }

    NativeSurface(modifier = Modifier.width(DOC_DESKTOP_SIDEBAR_WIDTH).fillMaxHeight(), padded = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            NativeMenu(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                options = options,
                value = selectedKey,
                mode = NativeMenuMode.Vertical,
                controller = menuController,
                verticalScrollState = menuScrollState,
                onVerticalOptionPositioned = { key, top, bottom ->
                    if (key is String) {
                        menuOptionPositions[key] = top until bottom
                    }
                },
                rootIndent = 10.dp,
                indent = 16.dp,
                onUpdateValue = { key, _ -> onSelect(key as String) },
            )
        }
    }
}

private suspend fun scrollSidebarMenuToKey(
    key: String,
    scrollState: ScrollState,
    optionPositions: Map<String, IntRange>,
) {
    demoAwaitUiFrame()
    var attempts = 0
    var targetBounds = optionPositions[key]
    while (attempts < 12 && (targetBounds == null || scrollState.maxValue <= 0 || scrollState.viewportSize <= 0)) {
        demoAwaitUiFrame()
        targetBounds = optionPositions[key]
        attempts += 1
    }
    val resolvedBounds = targetBounds ?: return
    val targetCenter = (resolvedBounds.first + resolvedBounds.last) / 2
    val desired = (targetCenter - scrollState.viewportSize / 2).coerceIn(0, scrollState.maxValue)
    if (desired != scrollState.value) {
        scrollState.scrollTo(desired)
    }
}

private const val NotificationMaxHostIdOffset = 1_000_000_000_000L
private const val NotificationPlacementHostIdOffset = 2_000_000_000_000L

@Composable
private fun NotificationDemoViewports(
    hostState: NativeNotificationHostState,
    maxHostState: NativeNotificationHostState,
    placementHostState: NativeNotificationHostState,
    placement: NativeNotificationPlacement,
    modifier: Modifier = Modifier,
) {
    // Naive UI 多个同 placement 的 Provider 会叠在同一视觉通道。
    // 这里保持各 demo host 隔离，同时合并同 placement 项，避免固定浮层互相覆盖。
    val topRightItems =
        hostState.items +
                maxHostState.items.withNotificationIdOffset(NotificationMaxHostIdOffset) +
                if (placement == NativeNotificationPlacement.TopRight) {
                    placementHostState.items.withNotificationIdOffset(NotificationPlacementHostIdOffset)
                } else {
                    emptyList()
                }

    NativeNotificationViewport(
        items = topRightItems,
        onDismiss = { id ->
            destroyDemoNotificationByScopedId(
                id = id,
                hostState = hostState,
                maxHostState = maxHostState,
                placementHostState = placementHostState,
            )
        },
        modifier = modifier,
        width = 365.dp,
        max = 0,
        scrollable = true,
        placement = NativeNotificationPlacement.TopRight,
        edgePadding = 24.dp,
    )

    if (placement != NativeNotificationPlacement.TopRight) {
        NativeNotificationViewport(
            items = placementHostState.items.withNotificationIdOffset(NotificationPlacementHostIdOffset),
            onDismiss = { id ->
                destroyDemoNotificationByScopedId(
                    id = id,
                    hostState = hostState,
                    maxHostState = maxHostState,
                    placementHostState = placementHostState,
                )
            },
            modifier = modifier,
            width = 365.dp,
            max = 0,
            scrollable = true,
            placement = placement,
            edgePadding = 24.dp,
        )
    }
}

private fun List<NativeNotificationItem>.withNotificationIdOffset(offset: Long): List<NativeNotificationItem> {
    return map { it.copy(id = it.id + offset) }
}

private fun destroyDemoNotificationByScopedId(
    id: Long,
    hostState: NativeNotificationHostState,
    maxHostState: NativeNotificationHostState,
    placementHostState: NativeNotificationHostState,
) {
    when {
        id >= NotificationPlacementHostIdOffset -> placementHostState.destroy(id - NotificationPlacementHostIdOffset)
        id >= NotificationMaxHostIdOffset -> maxHostState.destroy(id - NotificationMaxHostIdOffset)
        else -> hostState.destroy(id)
    }
}

private fun isLazyDocPage(pageKey: String): Boolean {
    return pageKey == PAGE_SPACE ||
            pageKey == PAGE_GRID ||
            pageKey == PAGE_FLEX ||
            pageKey == PAGE_ELEMENT ||
            pageKey == PAGE_GLOBAL_STYLE ||
            pageKey == PAGE_COLLAPSE_TRANSITION ||
            pageKey == PAGE_DISCRETE ||
            pageKey == PAGE_SCROLLBAR ||
            pageKey == PAGE_VIRTUAL_LIST ||
            pageKey == PAGE_IMAGE ||
            pageKey == PAGE_TRANSFER ||
            pageKey == PAGE_TREE_SELECT ||
            pageKey == PAGE_UPLOAD ||
            pageKey == PAGE_DYNAMIC_INPUT ||
            pageKey == PAGE_INPUT_OTP ||
            pageKey == PAGE_DATA_TABLE ||
            pageKey == PAGE_CUSTOMIZATION
}

@Composable
private fun RenderDocPage(
    pageKey: String,
    onPushMessage: (NativeMessageItem) -> Unit,
    messageHostState: NativeMessageHostState,
    notificationHostState: NativeNotificationHostState,
    notificationMaxHostState: NativeNotificationHostState?,
    notificationPlacementHostState: NativeNotificationHostState?,
    onNotificationPlacementChange: (NativeNotificationPlacement) -> Unit,
    componentLabels: Map<String, String>,
    pageScrollState: ScrollState? = null,
) {
    ProvideDemoPageKey(pageKey) {
        when (pageKey) {
            PAGE_OVERVIEW -> OverviewPage()
            PAGE_ICON -> IconPageAdvanced()
            PAGE_LAYOUT -> LayoutPageAdvanced()
            PAGE_SPACE -> SpacePageAdvanced()
            PAGE_GRID -> GridPageAdvanced()
            PAGE_FLEX -> FlexPageAdvanced()
            PAGE_SPLIT -> SplitPageAdvanced(onPushMessage = onPushMessage)
            PAGE_AVATAR -> AvatarPageAdvanced()
            PAGE_BADGE -> BadgePageAdvanced()
            PAGE_ALERT -> AlertPageAdvanced()
            PAGE_MARQUEE -> MarqueePageAdvanced()
            PAGE_BUTTON -> ButtonPageAdvanced()
            PAGE_CARD -> CardPageAdvanced()
            PAGE_CAROUSEL -> CarouselPageAdvanced()
            PAGE_COLLAPSE -> CollapsePageAdvanced(onPushMessage = onPushMessage)
            PAGE_DIVIDER -> DividerPageAdvanced()
            PAGE_TAG -> TagPageAdvanced(onPushMessage = onPushMessage)
            PAGE_TYPOGRAPHY -> TypographyPageAdvanced(onPushMessage = onPushMessage)
            PAGE_GRADIENT_TEXT -> GradientTextPageAdvanced()
            PAGE_PAGE_HEADER -> PageHeaderPageAdvanced(onPushMessage = onPushMessage)
            PAGE_WATERMARK -> WatermarkPageAdvanced()
            PAGE_FLOAT_BUTTON -> FloatButtonPageAdvanced()
            PAGE_EMPTY -> EmptyPageAdvanced()
            PAGE_ELLIPSIS -> EllipsisPageAdvanced()
            PAGE_TOOLTIP -> TooltipPageAdvanced(onPushMessage = onPushMessage)
            PAGE_INPUT -> InputPageAdvanced(onPushMessage = onPushMessage)
            PAGE_INPUT_NUMBER -> InputNumberPageAdvanced(onPushMessage = onPushMessage)
            PAGE_INPUT_OTP -> InputOtpPageAdvanced(onPushMessage = onPushMessage)
            PAGE_SLIDER -> SliderPageAdvanced()
            PAGE_AUTO_COMPLETE -> AutoCompletePageAdvanced()
            PAGE_CASCADER -> CascaderPageAdvanced()
            PAGE_COLOR_PICKER -> ColorPickerPageAdvanced(onPushMessage = onPushMessage)
            PAGE_DATE_PICKER -> DatePickerPageAdvanced(onPushMessage = onPushMessage)
            PAGE_TIME_PICKER -> TimePickerPageAdvanced(onPushMessage = onPushMessage)
            PAGE_DYNAMIC_INPUT -> DynamicInputPageAdvanced()
            PAGE_DYNAMIC_TAGS -> DynamicTagsPageAdvanced()
            PAGE_MENTION -> MentionPageAdvanced(onPushMessage = onPushMessage)
            PAGE_RATE -> RatePageAdvanced()
            PAGE_FORM -> FormPageAdvanced(onPushMessage = onPushMessage)
            PAGE_SELECT -> SelectPageAdvanced()
            PAGE_TRANSFER -> TransferPageAdvanced()
            PAGE_TREE_SELECT -> TreeSelectPageAdvanced(onPushMessage = onPushMessage)
            PAGE_UPLOAD -> UploadPageAdvanced(
                onPushMessage = onPushMessage,
                notificationHostState = notificationHostState,
            )

            PAGE_IMAGE -> ImagePageAdvanced(onPushMessage = onPushMessage)
            PAGE_LIST -> ListPageAdvanced(onPushMessage = onPushMessage)
            PAGE_CALENDAR -> CalendarPageAdvanced(onPushMessage = onPushMessage)
            PAGE_CODE -> CodePageAdvanced()
            PAGE_DATA_TABLE -> DataTablePageAdvanced(onPushMessage = onPushMessage)
            PAGE_INFINITE_SCROLL -> InfiniteScrollPageAdvanced()
            PAGE_HIGHLIGHT -> HighlightPageAdvanced()
            PAGE_HEATMAP -> HeatmapPageAdvanced()
            PAGE_TABLE -> TablePageAdvanced()
            PAGE_LOG -> LogPageAdvanced(onPushMessage = onPushMessage)
            PAGE_QR_CODE -> QRCodePageAdvanced(onPushMessage = onPushMessage)
            PAGE_COUNTDOWN -> CountdownPageAdvanced()
            PAGE_NUMBER_ANIMATION -> NumberAnimationPageAdvanced(onPushMessage = onPushMessage)
            PAGE_DESCRIPTIONS -> DescriptionsPageAdvanced()
            PAGE_STATISTIC -> StatisticPageAdvanced()
            PAGE_THING -> ThingPageAdvanced()
            PAGE_TIME -> TimePageAdvanced()
            PAGE_TIMELINE -> TimelinePageAdvanced()
            PAGE_SWITCH -> SwitchPageAdvanced()
            PAGE_CHECKBOX -> CheckboxPageAdvanced(onPushMessage = onPushMessage)
            PAGE_RADIO -> RadioPageAdvanced()
            PAGE_TABS -> TabsPageAdvanced(onPushMessage = onPushMessage)
            PAGE_AFFIX -> AffixPageAdvanced()
            PAGE_ANCHOR -> AnchorPageAdvanced(pageScrollState = pageScrollState)
            PAGE_BREADCRUMB -> BreadcrumbPageAdvanced(onPushMessage = onPushMessage)
            PAGE_BACK_TOP -> BackTopPageAdvanced()
            PAGE_LOADING_BAR -> LoadingBarPageAdvanced()
            PAGE_MENU -> MenuPageAdvanced(onPushMessage = onPushMessage)
            PAGE_DROPDOWN -> DropdownPageAdvanced(onPushMessage = onPushMessage)
            PAGE_PAGINATION -> PaginationPageAdvanced()
            PAGE_STEPS -> StepsPageAdvanced()
            PAGE_MESSAGE -> MessagePageAdvanced(
                onPushMessage = onPushMessage,
                messageHostState = messageHostState,
            )

            PAGE_NOTIFICATION -> NotificationPageAdvanced(
                hostState = notificationHostState,
                maxHostState = notificationMaxHostState ?: notificationHostState,
                placementHostState = notificationPlacementHostState ?: notificationHostState,
                onPlacementChange = onNotificationPlacementChange,
                onPushMessage = onPushMessage,
            )

            PAGE_DIALOG -> DialogPageAdvanced(onPushMessage = onPushMessage)
            PAGE_DRAWER -> DrawerPageAdvanced()
            PAGE_MODAL -> ModalPageAdvanced()
            PAGE_POPCONFIRM -> PopconfirmPageAdvanced(onPushMessage = onPushMessage)
            PAGE_POPOVER -> PopoverPageAdvanced(onPushMessage = onPushMessage)
            PAGE_POPSELECT -> PopselectPageAdvanced()
            PAGE_PROGRESS -> ProgressPageAdvanced()
            PAGE_RESULT -> ResultPageAdvanced()
            PAGE_SKELETON -> SkeletonPageAdvanced()
            PAGE_SPIN -> SpinPageAdvanced()
            PAGE_TREE -> TreePageAdvanced(onPushMessage = onPushMessage)
            PAGE_CONFIG_PROVIDER -> ConfigProviderPageAdvanced()
            PAGE_ELEMENT -> ElementPageAdvanced()
            PAGE_GLOBAL_STYLE -> GlobalStylePageAdvanced()
            PAGE_CUSTOMIZATION -> CustomizationPageAdvanced()
            PAGE_COLLAPSE_TRANSITION -> CollapseTransitionPageAdvanced()
            PAGE_DISCRETE -> DiscretePageAdvanced()
            PAGE_SCROLLBAR -> ScrollbarPageAdvanced()
            PAGE_VIRTUAL_LIST -> VirtualListPageAdvanced()
            else -> ComingSoonPage(componentLabels[pageKey] ?: demoText(demoText("组件")))
        }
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

private fun buildDemoRoutes(options: List<NativeMenuNode>): List<NativeRoute> {
    val routes = mutableListOf<NativeRoute>()

    fun collect(nodes: List<NativeMenuNode>) {
        nodes.forEach { node ->
            when (node) {
                is NativeMenuOption -> {
                    val key = node.key as? String ?: return@forEach
                    routes += NativeRoute(path = "/$key", name = key)
                    collect(node.children)
                }

                is NativeMenuGroupOption -> collect(node.children)
                else -> Unit
            }
        }
    }

    collect(options)
    return routes
}

private fun localizeSidebarMenuOptions(
    options: List<NativeMenuNode>,
    locale: NativeLocale,
): List<NativeMenuNode> {
    return options.map { node ->
        when (node) {
            is NativeMenuOption -> node.copy(
                label = locale.demoMessage(
                    key = "demo.nav.items.${node.key}",
                    fallback = locale.demoText(node.label),
                ),
                children = localizeSidebarMenuOptions(node.children, locale),
            )

            is NativeMenuGroupOption -> node.copy(
                label = locale.demoMessage(
                    key = "demo.nav.groups.${node.key.toString().removePrefix("group-")}",
                    fallback = locale.demoText(node.label),
                ),
                children = localizeSidebarMenuOptions(node.children, locale).filterIsInstance<NativeMenuOption>(),
            )

            else -> node
        }
    }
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
            zh.contains(trimmed) || en.contains(lower) || label.contains(lower) || key.contains(lower) || compactCandidates.any {
                it.contains(
                    compact
                )
            } -> 2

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
            text = demoStaticText("Soon"),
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
    inputController: xyz.labmem.compose.nativeui.components.NativeInputController,
) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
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
                .padding(top = 88.dp, start = 16.dp, end = 16.dp)
                .widthIn(max = 620.dp)
                .fillMaxWidth()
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
                            text = locale.demoMessage("demo.search.title", fallback = "搜索组件"),
                            color = palette.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = locale.demoMessage(
                                "demo.search.subtitle",
                                fallback = "支持中文、英文名称查询，回车跳转，Esc 关闭。",
                            ),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                    Text(
                        text = demoStaticText("Ctrl+F"),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                }

                NativeTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = locale.demoMessage(
                        "demo.search.placeholder",
                        fallback = "输入组件名称，例如：滑动选择 / Slider / Color Picker",
                    ),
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
                            text = locale.demoMessage("demo.search.empty", fallback = "没有匹配的组件"),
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
    val locale = NativeThemeDefaults.locale
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                locale.demoMessage("demo.overview.title", fallback = "概览"),
                color = palette.text,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                locale.demoMessage(
                    "demo.overview.subtitle",
                    fallback = "这里汇总当前底座、组件接入范围与 demo 约定；组件 API 和示例请查看对应组件页面。",
                ),
                color = palette.textMuted,
            )
        }
    }

    DocSection(title = locale.demoMessage("demo.overview.foundation.title", fallback = "底层能力")) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = locale.demoMessage(
                        "demo.overview.foundation.version",
                        args = mapOf("version" to NativeUiVersion.DISPLAY_VERSION),
                        fallback = "当前组件版本：${NativeUiVersion.DISPLAY_VERSION}",
                    ),
                    color = palette.text,
                )
                OverviewLine(
                    "demo.overview.foundation.config",
                    "NativeConfigProvider 作为主题、组件默认值与 locale 的统一入口。"
                )
                OverviewLine(
                    "demo.overview.foundation.theme",
                    "palette / metrics / motion / component tokens 支持全局合并与局部覆盖。"
                )
                OverviewLine(
                    "demo.overview.foundation.i18n",
                    "NativeUI 内置文案与 demo 项目文案分包加载，应用侧可以继续注册自己的 JSON 语言包。"
                )
                OverviewLine(
                    "demo.overview.foundation.interaction",
                    "组件状态、动效、弹层、controller 命名已经按统一底座收敛。"
                )
            }
        }
    }

    DocSection(title = locale.demoMessage("demo.overview.demoI18n.title", fallback = "Demo 国际化")) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OverviewLine(
                    "demo.overview.demoI18n.runtime",
                    "语言包使用 JSON + Unicode MessageFormat，在启动阶段动态载入。"
                )
                OverviewLine(
                    "demo.overview.demoI18n.scope",
                    "nativeui 模块只保存组件默认文案；demo 模块保存文档、导航、示例与 API 文案。"
                )
                OverviewLine(
                    "demo.overview.demoI18n.switcher",
                    "侧边栏语言切换会刷新导航、页面标题、示例标题、API 表头与 demo 页面文案。"
                )
            }
        }
    }

    DocSection(title = locale.demoMessage("demo.overview.scope.title", fallback = "已接入范围")) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OverviewLine(
                    "demo.overview.scope.general",
                    "通用：Avatar / Badge / Button / Card / Carousel / Collapse / Divider / Dropdown / Ellipsis / Gradient Text / Icon / PageHeader / Tag / Typography / Watermark / Float Button"
                )
                OverviewLine(
                    "demo.overview.scope.input",
                    "数据录入：Auto Complete / Cascader / Checkbox / Color Picker / Date Picker / Dynamic Input / Dynamic Tags / Form / Input / Input Number / Input OTP / Mention / Radio / Rate / Select / Slider / Switch / Time Picker / Transfer / Tree Select / Upload"
                )
                OverviewLine("demo.overview.scope.navigation", "导航：Affix / Anchor / BackTop / Breadcrumb / Loading Bar / Menu / Pagination / Steps / Tabs")
                OverviewLine("demo.overview.scope.feedback", "反馈：Alert / Dialog / Drawer / Marquee / Message / Modal / Notification / Popconfirm / Popover / Popselect / Progress / Result / Skeleton / Spin / Tooltip")
                OverviewLine("demo.overview.scope.layout", "布局：Flex / Grid / Layout / Space / Split")
                OverviewLine("demo.overview.scope.display", "数据展示：Calendar / Code / Countdown / Data Table / Descriptions / Empty / Heatmap / Highlight / Image / Infinite Scroll / List / Log / Number Animation / QR Code / Statistic / Table / Thing / Time / Timeline / Tree / Virtual List")
            }
        }
    }

}

@Composable
private fun OverviewLine(
    key: String,
    fallback: String,
) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    Text(
        text = locale.demoMessage(key, fallback = fallback),
        color = palette.text,
    )
}

@Composable
private fun ComingSoonPage(componentName: String) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(componentName, color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(
                locale.demoMessage(
                    "demo.comingSoon.subtitle",
                    fallback = "该组件尚未实现，菜单骨架已预留。",
                ),
                color = palette.textMuted,
            )
        }
    }

    DocSection(title = "Coming Soon", subtitle = null) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    locale.demoMessage("demo.comingSoon.placeholder", fallback = "当前页面为文档占位。"),
                    color = palette.text,
                )
                Text(
                    locale.demoMessage(
                        "demo.comingSoon.detail",
                        fallback = "后续会补齐组件实现、示例区和 API 参数表。",
                    ),
                    color = palette.textMuted,
                )
            }
        }
    }
}
