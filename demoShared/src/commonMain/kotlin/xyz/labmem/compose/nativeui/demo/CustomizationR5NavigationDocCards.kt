package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val R5NavigationAccent = Color(0xFF0F766E)

@Composable
private fun r5NavigationCustomizationCard(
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
                fallback = "导航部件样式与事件",
            ),
            description = locale.demoMessage(
                "demo.customization.$componentKey.demo.description",
                fallback = "内置导航行为先执行，再派发命中 part 与组件 root。",
            ),
            content = { CustomizationScopedTokenDemo(content = content) },
        )
    }
}

@Composable
private fun R5NavigationStatus(text: String) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = text,
        color = palette.textMuted,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

private fun r5NavigationPartModifier(active: Boolean): Modifier = Modifier
    .background(R5NavigationAccent.copy(alpha = if (active) 0.16f else 0.06f))
    .border(
        width = if (active) 2.dp else 1.dp,
        color = R5NavigationAccent.copy(alpha = if (active) 0.9f else 0.35f),
    )

@Composable
internal fun avatarCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "avatar",
    title = "Avatar 个性化",
    description = "root/image/content 反映图片回退和圆角状态，不把图片地址写入 Inspector。",
    code = "NativeAvatar(src = source, style = NativeAvatarStyle(image = ...), interactions = NativeAvatarInteractions(content = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        NativeAvatar(
            src = DemoImageAssets.akioni,
            customSize = 64.dp,
            round = true,
            bordered = true,
            style = NativeAvatarStyle(
                root = NativeAvatarPartStyle { r5NavigationPartModifier(it.hovered) },
                image = NativeAvatarPartStyle { r5NavigationPartModifier(it.hovered) },
            ),
            interactions = NativeAvatarInteractions(
                root = NativeInteractions(onClick = { status = "root" }),
                image = NativeInteractions(onClick = { status = "image -> root" }),
            ),
        )
        NativeAvatar(
            text = "UI",
            customSize = 64.dp,
            style = NativeAvatarStyle(content = NativeAvatarPartStyle { r5NavigationPartModifier(it.pressed) }),
            interactions = NativeAvatarInteractions(content = NativeInteractions(onClick = { status = "content" })),
        )
    }
    R5NavigationStatus(status)
}

@Composable
internal fun carouselCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "carousel",
    title = "Carousel 个性化",
    description = "slide 和 dot 通过稳定 slide key/index 区分，箭头仍保留原生切换行为。",
    code = "NativeCarousel(content = slides, style = NativeCarouselStyle(slide = ...), interactions = NativeCarouselInteractions(dot = { scope -> ... }))",
) {
    var current by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("waiting") }
    val colors = remember { listOf(Color(0xFF134E4A), Color(0xFF1D4ED8), Color(0xFF9F1239)) }
    NativeCarousel(
        modifier = Modifier.fillMaxWidth().height(180.dp),
        currentIndex = current,
        onUpdateCurrentIndex = { next, _ -> current = next },
        showArrow = true,
        style = NativeCarouselStyle(
            slide = NativeCarouselPartStyle { r5NavigationPartModifier(it.selected) },
            dot = NativeCarouselPartStyle { r5NavigationPartModifier(it.selected) },
        ),
        interactions = NativeCarouselInteractions(
            slide = NativeCarouselPartInteractions { scope ->
                NativeInteractions(onClick = { status = "slide=${scope.slideKey ?: scope.index}" })
            },
            dot = NativeCarouselPartInteractions { scope ->
                NativeInteractions(onClick = { status = "dot=${scope.index}" })
            },
        ),
        content = colors.mapIndexed { index, color ->
            NativeCarouselSlide(key = "slide-$index") {
                Box(Modifier.fillMaxSize().background(color), contentAlignment = Alignment.Center) {
                    Text("Slide ${index + 1}", color = Color.White)
                }
            }
        },
    )
    R5NavigationStatus("$status, current=$current")
}

@Composable
internal fun collapseCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "collapse",
    title = "Collapse 个性化",
    description = "每个 item/header/content 使用业务 name，展开行为和 part 事件保持同一 identity。",
    code = "NativeCollapse(items = items, style = NativeCollapseStyle(header = ...), interactions = NativeCollapseInteractions(header = { scope -> ... }))",
) {
    var expanded by remember { mutableStateOf(listOf<Any>("contract")) }
    var status by remember { mutableStateOf("waiting") }
    NativeCollapse(
        items = listOf(
            NativeCollapseItem("contract", "Public contract") { Text("Part, state, style and interactions") },
            NativeCollapseItem("lifecycle", "Lifecycle") { Text("Stable keys follow composition lifecycle") },
        ),
        expandedNames = expanded,
        onUpdateExpandedNames = { expanded = it },
        style = NativeCollapseStyle(
            header = NativeCollapsePartStyle { r5NavigationPartModifier(it.hovered) },
            content = NativeCollapsePartStyle { r5NavigationPartModifier(it.expanded) },
        ),
        interactions = NativeCollapseInteractions(
            header = NativeCollapsePartInteractions { scope ->
                NativeInteractions(onClick = { status = "header=${scope.name}" })
            },
            content = NativeCollapsePartInteractions { scope ->
                NativeInteractions(onClick = { status = "content=${scope.name}" })
            },
        ),
    )
    R5NavigationStatus("$status, expanded=${expanded.joinToString()}")
}

@Composable
internal fun pageHeaderCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "page-header",
    title = "PageHeader 个性化",
    description = "back/title/content/footer 对应真实布局节点，返回回调与 part 事件按既定顺序执行。",
    code = "NativePageHeader(title = \"Release\", style = NativePageHeaderStyle(title = ...), interactions = NativePageHeaderInteractions(back = ...))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativePageHeader(
        title = "Release R5",
        subtitle = "Navigation and display components",
        extra = "64 components",
        onBack = { status = "built-in back" },
        avatar = { NativeAvatar(text = "R5", customSize = 36.dp) },
        footer = { Text("Inspector-ready public parts") },
        style = NativePageHeaderStyle(
            title = NativePageHeaderPartStyle { r5NavigationPartModifier(it.hovered) },
            footer = NativePageHeaderPartStyle { Modifier.padding(top = 6.dp) },
        ),
        interactions = NativePageHeaderInteractions(
            back = NativeInteractions(onClick = { status = "back -> root" }),
            title = NativeInteractions(onClick = { status = "title -> root" }),
            root = NativeInteractions(onClick = { status = "$status -> root" }),
        ),
    ) { Text("The content part remains independently targetable.") }
    R5NavigationStatus(status)
}

@Composable
internal fun tagCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "tag",
    title = "Tag 个性化",
    description = "checkable 与 closable 的内置状态先更新，再派发 content/close/root 事件。",
    code = "NativeTag(checkable = true, closable = true, style = NativeTagStyle(content = ...), interactions = NativeTagInteractions(close = ...)) { Text(\"R5\") }",
) {
    var checked by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("waiting") }
    NativeTag(
        checkable = true,
        checked = checked,
        closable = true,
        onUpdateChecked = { checked = it },
        onClose = { status = "built-in close" },
        style = NativeTagStyle(
            root = NativeTagPartStyle { r5NavigationPartModifier(it.checked) },
            close = NativeTagPartStyle { r5NavigationPartModifier(it.hovered) },
        ),
        interactions = NativeTagInteractions(
            content = NativeInteractions(onClick = { status = "content -> root" }),
            close = NativeInteractions(onClick = { status = "close -> root" }),
            root = NativeInteractions(onClick = { status = "$status -> root" }),
        ),
    ) { Text("R5 ready") }
    R5NavigationStatus("$status, checked=$checked")
}

@Composable
internal fun floatButtonCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "float-button",
    title = "FloatButton 个性化",
    description = "body/icon/description/menu 使用真实可见节点；菜单 Popup 保留当前组件 ownership。",
    code = "NativeFloatButton(position = NativeFloatButtonPosition.Relative, menuTrigger = Click, style = NativeFloatButtonStyle(body = ...), interactions = ...)",
) {
    var open by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("waiting") }
    NativeFloatButton(
        position = NativeFloatButtonPosition.Relative,
        shape = NativeFloatButtonShape.Square,
        type = NativeFloatButtonType.Primary,
        description = "Tools",
        menuTrigger = NativeFloatButtonMenuTrigger.Click,
        showMenu = open,
        onUpdateShowMenu = { open = it },
        style = NativeFloatButtonStyle(
            body = NativeFloatButtonPartStyle { r5NavigationPartModifier(it.hovered) },
            menu = NativeFloatButtonPartStyle { Modifier.padding(8.dp) },
        ),
        interactions = NativeFloatButtonInteractions(
            body = NativeInteractions(onClick = { status = "body" }),
            menu = NativeInteractions(onClick = { status = "menu" }),
        ),
        menu = {
            NativeButton(text = "Inspect", onClick = { status = "menu action" })
        },
    ) { Text("+") }
    R5NavigationStatus("$status, menuOpen=$open")
}

@Composable
internal fun affixCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "affix",
    title = "Affix 个性化",
    description = "Affix 只有真实 root part，状态中公开 position、edge 和 affixed。",
    code = "NativeAffix(scrollState = scrollState, top = 0.dp, style = NativeAffixStyle(root = ...), interactions = NativeAffixInteractions(root = ...))",
) {
    val scrollState = rememberScrollState()
    var status by remember { mutableStateOf("waiting") }
    Box(Modifier.fillMaxWidth().height(150.dp).verticalScroll(scrollState)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(36.dp))
            NativeAffix(
                scrollState = scrollState,
                top = 0.dp,
                position = NativeAffixPosition.Absolute,
                style = NativeAffixStyle(root = NativeAffixPartStyle { r5NavigationPartModifier(it.affixed) }),
                interactions = NativeAffixInteractions(root = NativeInteractions(onClick = { status = "affix root" })),
            ) { Text("Pinned release filter", modifier = Modifier.padding(10.dp)) }
            repeat(5) { Text("Scrollable row ${it + 1}", modifier = Modifier.fillMaxWidth().padding(10.dp)) }
        }
    }
    R5NavigationStatus("$status, scroll=${scrollState.value}")
}

@Composable
internal fun anchorCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "anchor",
    title = "Anchor 个性化",
    description = "重复 link 使用显式 key/href/level，样式与事件 resolver 读取同一 scope。",
    code = "NativeAnchor(state = state, links = links, style = NativeAnchorStyle(link = ...), interactions = NativeAnchorInteractions(link = { scope -> ... }))",
) {
    val state = rememberNativeAnchorState()
    var status by remember { mutableStateOf("waiting") }
    NativeAnchor(
        state = state,
        type = NativeAnchorType.Block,
        style = NativeAnchorStyle(link = NativeAnchorPartStyle { r5NavigationPartModifier(it.selected) }),
        interactions = NativeAnchorInteractions(
            link = NativeAnchorPartInteractions { scope ->
                NativeInteractions(onClick = { status = "link=${scope.key}, level=${scope.level}" })
            },
        ),
        links = listOf(
            NativeAnchorLinkSpec(key = "overview", title = "Overview", href = "#overview"),
            NativeAnchorLinkSpec(key = "api", title = "API", href = "#api"),
        ),
    )
    R5NavigationStatus(status)
}

@Composable
internal fun backTopCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "back-top",
    title = "BackTop 个性化",
    description = "强制可见的相对定位按钮便于验证 button/content/root 的点击传播。",
    code = "NativeBackTop(scrollState = state, show = true, position = Relative, style = NativeBackTopStyle(button = ...), interactions = ...)",
) {
    val scrollState = rememberScrollState(initial = 80)
    var status by remember { mutableStateOf("waiting") }
    NativeBackTop(
        scrollState = scrollState,
        show = true,
        position = NativeBackTopPosition.Relative,
        onClick = { status = "built-in scroll top" },
        style = NativeBackTopStyle(button = NativeBackTopPartStyle { r5NavigationPartModifier(it.hovered) }),
        interactions = NativeBackTopInteractions(
            content = NativeInteractions(onClick = { status = "content -> root" }),
            root = NativeInteractions(onClick = { status = "$status -> root" }),
        ),
    ) { Text("Top", modifier = Modifier.padding(8.dp)) }
    R5NavigationStatus(status)
}

@Composable
internal fun breadcrumbCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "breadcrumb",
    title = "Breadcrumb 个性化",
    description = "item/link/separator 以位置 index 区分，最后一项状态保持 selected。",
    code = "NativeBreadcrumb(items = items, style = NativeBreadcrumbStyle(link = ...), interactions = NativeBreadcrumbInteractions(link = { scope -> ... }))",
) {
    var status by remember { mutableStateOf("waiting") }
    NativeBreadcrumb(
        items = listOf(
            NativeBreadcrumbItemSpec(text = "Home", onClick = { status = "built-in home" }),
            NativeBreadcrumbItemSpec(text = "Components", onClick = { status = "built-in components" }),
            NativeBreadcrumbItemSpec(text = "R5", clickable = false),
        ),
        style = NativeBreadcrumbStyle(link = NativeBreadcrumbPartStyle { r5NavigationPartModifier(it.selected) }),
        interactions = NativeBreadcrumbInteractions(
            link = NativeBreadcrumbPartInteractions { scope ->
                NativeInteractions(onClick = { status = "link index=${scope.index}" })
            },
            separator = NativeBreadcrumbPartInteractions { scope ->
                NativeInteractions(onClick = { status = "separator index=${scope.index}" })
            },
        ),
    )
    R5NavigationStatus(status)
}

@Composable
internal fun paginationCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "pagination",
    title = "Pagination 个性化",
    description = "page/prev/next 使用 itemType 与 page，受控 page 更新后再派发 part 事件。",
    code = "NativePagination(page = page, pageCount = 8, style = NativePaginationStyle(item = ...), interactions = NativePaginationInteractions(item = { scope -> ... }))",
) {
    var page by remember { mutableIntStateOf(2) }
    var status by remember { mutableStateOf("waiting") }
    NativePagination(
        page = page,
        pageCount = 8,
        onUpdatePage = { page = it },
        prefix = { Text("Page") },
        suffix = { Text("of ${it.pageCount}") },
        style = NativePaginationStyle(item = NativePaginationPartStyle { r5NavigationPartModifier(it.selected) }),
        interactions = NativePaginationInteractions(
            item = NativePaginationPartInteractions { scope ->
                NativeInteractions(onClick = { status = "${scope.itemType} page=${scope.page}" })
            },
        ),
    )
    R5NavigationStatus("$status, current=$page")
}

@Composable
internal fun stepsCustomizationCard(): DocDemoCardSpec = r5NavigationCustomizationCard(
    componentKey = "steps",
    title = "Steps 个性化",
    description = "item/indicator/title/description/separator 都携带 1-based step index。",
    code = "NativeSteps(current = current, style = NativeStepsStyle(indicator = ...), interactions = NativeStepsInteractions(item = { scope -> ... })) { step(...) }",
) {
    var current by remember { mutableIntStateOf(2) }
    var status by remember { mutableStateOf("waiting") }
    NativeSteps(
        current = current,
        onUpdateCurrent = { current = it },
        style = NativeStepsStyle(
            item = NativeStepsPartStyle { r5NavigationPartModifier(it.selected) },
            indicator = NativeStepsPartStyle { r5NavigationPartModifier(it.selected) },
        ),
        interactions = NativeStepsInteractions(
            item = NativeStepsPartInteractions { scope ->
                NativeInteractions(onClick = { status = "step=${scope.index}" })
            },
        ),
    ) {
        step("Contract", "Public parts")
        step("Demo", "Interactive cards")
        step("Verify", "Three targets")
    }
    R5NavigationStatus("$status, current=$current")
}
