package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

private fun drawerDemoTitleKey(id: String): String = "demo.drawer.demos.$id.title"

private fun drawerDemoDescriptionKey(id: String): String = "demo.drawer.demos.$id.description"

private fun drawerApiSectionKey(id: String): String = "demo.drawer.apiSections.$id"

@Composable
private fun drawerText(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.drawer.$key", fallback = fallback)
}

private fun drawerApiRow(
    section: String,
    key: String,
    name: String,
    type: String,
    defaultValue: String,
    description: String,
): DocApiRow = DocApiRow(
    name = name,
    type = type,
    defaultValue = defaultValue,
    description = description,
    descriptionKey = "demo.drawer.api.$section.$key",
)

@Composable
fun DrawerPageAdvanced() {
    DocPageHeader(
        title = "抽屉 Drawer",
        subtitle = "我感觉和 Modal 功能差不太多，位置有点差别。",
    )

    NativeAlert(
        title = drawerText("notice.title", "提示"),
        type = NativeAlertType.Warning,
        bordered = false,
        text = drawerText(
            "notice.content",
            "如果你需要使用 NativeDrawerContent，NativeDrawer 的 nativeScrollbar 需要保持为 true；主体滚动交给 NativeDrawerContent 自己控制。",
        ),
    )

    DocSection(title = drawerText("section.demos", "演示")) {
        DocCardGrid(
            cards = {
                listOf(
                    drawerCard("basic", "基础用法", "从四个方向打开抽屉，默认右侧、默认尺寸 251dp。", drawerBasicCode()) {
                        DrawerBasicDemo()
                    },
                    drawerCard("multiple", "多个抽屉", "可以从一个抽屉里继续打开另一个抽屉。", drawerMultipleCode()) {
                        DrawerMultipleDemo()
                    },
                    drawerCard("closable", "可关闭", "在 NativeDrawerContent 上设置 closable 会显示关闭按钮。", drawerClosableCode()) {
                        DrawerClosableDemo()
                    },
                    drawerCard("target", "显示在指定区域", "Compose 使用 mount = Parent，并把 Drawer 放进目标容器，等价于 Naive 的 to。", drawerTargetCode()) {
                        DrawerTargetDemo()
                    },
                    drawerCard("slot", "自定义头部和底部内容", "header 和 footer slot 对应 Naive 的 DrawerContent slots。", drawerSlotCode()) {
                        DrawerSlotDemo()
                    },
                    drawerCard("scroll", "滚动内容", "nativeScrollbar=false 时使用 NativeScrollbar 渲染抽屉主体滚动条。", drawerScrollCode()) {
                        DrawerScrollDemo()
                    },
                    drawerCard("resizable", "可调整宽高的抽屉", "开启 resizable 后，在抽屉内边缘拖动 3dp 触发条调整尺寸。", drawerResizableCode()) {
                        DrawerResizableDemo()
                    },
                    drawerCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.drawer 覆盖遮罩、面板、关闭按钮和 resize 触发条。", drawerThemeCode()) {
                        DrawerThemeDemo()
                    },
                )
            },
        )
    }

    DrawerApiSections()
}

private fun drawerCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = drawerDemoTitleKey(id),
    descriptionKey = drawerDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun DrawerBasicDemo() {
    var show by remember { mutableStateOf(false) }
    var placement by remember { mutableStateOf(NativeDrawerPlacement.Right) }
    DrawerPlacementButtons { next ->
        placement = next
        show = true
    }
    StonerDrawer(show = show, placement = placement, width = 502.dp, onUpdateShow = { show = it })
}

@Composable
private fun DrawerMultipleDemo() {
    var showOuter by remember { mutableStateOf(false) }
    var showInner by remember { mutableStateOf(false) }
    NativeButton(text = drawerText("samples.comeOn", "来一个！"), onClick = { showOuter = true })
    NativeDrawer(show = showOuter, width = 502.dp, onUpdateShow = { showOuter = it }) {
        NativeDrawerContent(
            title = drawerText("samples.stonerTitle", "斯通纳"),
            footer = {
                NativeButton(text = drawerText("samples.comeAgain", "再来一个！"), onClick = { showInner = true })
            },
        ) {
            StonerParagraph()
        }
        NativeDrawer(show = showInner, width = 251.dp, onUpdateShow = { showInner = it }) {
            NativeDrawerContent(title = drawerText("samples.stonerTitle", "斯通纳")) {
                StonerParagraph()
            }
        }
    }
}

@Composable
private fun DrawerClosableDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = drawerText("samples.open", "打开"), onClick = { show = true })
    NativeDrawer(show = show, width = 502.dp, onUpdateShow = { show = it }) {
        NativeDrawerContent(title = drawerText("samples.stonerTitle", "斯通纳"), closable = true) {
            StonerParagraph()
        }
    }
}

@Composable
private fun DrawerTargetDemo() {
    var show by remember { mutableStateOf(false) }
    var placement by remember { mutableStateOf(NativeDrawerPlacement.Right) }
    DrawerPlacementButtons { next ->
        placement = next
        show = true
    }
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .padding(top = 10.dp)
            .fillMaxWidth()
            .height(300.dp)
            .border(1.dp, palette.border.copy(alpha = 0.8f), RoundedCornerShape(3.dp))
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        Text(drawerText("samples.targetArea", "显示区域"), color = palette.textMuted)
        NativeDrawer(
            show = show,
            modifier = Modifier.matchParentSize(),
            placement = placement,
            width = 200.dp,
            height = 200.dp,
            mount = NativeDrawerMount.Parent,
            trapFocus = false,
            blockScroll = false,
            onUpdateShow = { show = it },
        ) {
            NativeDrawerContent(title = drawerText("samples.stonerTitle", "斯通纳")) {
                StonerParagraph()
            }
        }
    }
}

@Composable
private fun DrawerSlotDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButtonGroup {
        NativeButton(text = drawerText("samples.open", "打开"), onClick = { show = true })
    }
    NativeDrawer(show = show, width = 502.dp, onUpdateShow = { show = it }) {
        NativeDrawerContent(
            header = {
                Text(drawerText("samples.header", "Header"), fontWeight = FontWeight.SemiBold)
            },
            footer = {
                NativeButton(text = drawerText("samples.footer", "Footer"), onClick = { show = false })
            },
        ) {
            StonerParagraph()
        }
    }
}

@Composable
private fun DrawerScrollDemo() {
    var show by remember { mutableStateOf(false) }
    NativeButton(text = drawerText("samples.open", "打开"), onClick = { show = true })
    NativeDrawer(show = show, width = 480.dp, onUpdateShow = { show = it }) {
        NativeDrawerContent(title = "Stoner", nativeScrollbar = false) {
            Text(drawerLongText(), fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun DrawerResizableDemo() {
    var show by remember { mutableStateOf(false) }
    var placement by remember { mutableStateOf(NativeDrawerPlacement.Right) }
    DrawerPlacementButtons { next ->
        placement = next
        show = true
    }
    NativeDrawer(
        show = show,
        placement = placement,
        defaultWidth = 502.dp,
        minWidth = 180.dp,
        minHeight = 160.dp,
        resizable = true,
        onUpdateShow = { show = it },
    ) {
        NativeDrawerContent(title = drawerText("samples.stonerTitle", "斯通纳")) {
            StonerParagraph()
            Text(
                drawerText("samples.resizeHint", "把鼠标移到抽屉内边缘，拖动 3dp 的触发条调整尺寸。"),
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun DrawerThemeDemo() {
    var show by remember { mutableStateOf(false) }
    val palette = NativeThemeDefaults.palette
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    drawer = { tokens ->
                        tokens.copy(
                            maskColor = Color.Black.copy(alpha = 0.18f),
                            color = if (palette.isDark) Color(0xFF303846) else Color(0xFFF8FBFF),
                            titleTextColor = palette.primary,
                            resizableTriggerColorHover = palette.primaryPressed,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeButton(text = drawerText("samples.open", "打开"), onClick = { show = true })
        NativeDrawer(
            show = show,
            width = 360.dp,
            resizable = true,
            onUpdateShow = { show = it },
        ) {
            NativeDrawerContent(title = drawerText("samples.themeTitle", "主题化抽屉"), closable = true) {
                Text(drawerText("samples.themeBody", "遮罩、面板、标题色和 resize 触发条都来自 Drawer token。"))
            }
        }
    }
}

@Composable
private fun DrawerPlacementButtons(onSelect: (NativeDrawerPlacement) -> Unit) {
    NativeButtonGroup {
        NativeButton(text = drawerText("samples.top", "上"), onClick = { onSelect(NativeDrawerPlacement.Top) })
        NativeButton(text = drawerText("samples.right", "右"), onClick = { onSelect(NativeDrawerPlacement.Right) })
        NativeButton(text = drawerText("samples.bottom", "下"), onClick = { onSelect(NativeDrawerPlacement.Bottom) })
        NativeButton(text = drawerText("samples.left", "左"), onClick = { onSelect(NativeDrawerPlacement.Left) })
    }
}

@Composable
private fun StonerDrawer(
    show: Boolean,
    placement: NativeDrawerPlacement,
    width: androidx.compose.ui.unit.Dp,
    onUpdateShow: (Boolean) -> Unit,
) {
    NativeDrawer(show = show, width = width, placement = placement, onUpdateShow = onUpdateShow) {
        NativeDrawerContent(title = drawerText("samples.stonerTitle", "斯通纳")) {
            StonerParagraph()
        }
    }
}

@Composable
private fun StonerParagraph() {
    Text(drawerText("samples.stonerBody", "《斯通纳》是美国作家约翰·威廉姆斯在 1965 年出版的小说。"))
}

@Composable
private fun drawerLongText(): String {
    return drawerText(
        "samples.longText",
        "William Stoner is born on a small farm in 1891. One day his father suggests he should attend the University of Missouri to study agriculture. Stoner agrees but quickly falls in love with literary studies. Without telling his parents, Stoner quits the agriculture program and studies only the humanities. He completes his MA in English and begins teaching. World War I begins, and despite pressure from friends, Stoner decides to remain in school during the war. At a faculty party, Stoner meets Edith and later marries her. His marriage is difficult, his teaching life is long, and the novel follows a quiet life with unusual precision. ".repeat(6),
    )
}

@Composable
private fun DrawerApiSections() {
    DocApiSection(
        title = "Drawer Props",
        titleKey = drawerApiSectionKey("drawerProps"),
        rows = drawerPropsRows(),
        eventRows = drawerEventRows(),
    )
    DocApiSection(
        title = "DrawerContent Props",
        titleKey = drawerApiSectionKey("contentProps"),
        rows = drawerContentPropsRows(),
    )
    DocApiSection(
        title = "Slots / Composition",
        titleKey = drawerApiSectionKey("slots"),
        rows = drawerSlotsRows(),
    )
    DocApiSection(
        title = "Theme / Differences",
        titleKey = drawerApiSectionKey("theme"),
        rows = drawerThemeRows(),
    )
}

private fun drawerPropsRows(): List<DocApiRow> = listOf(
    drawerApiRow("props", "show", "show", "Boolean", "false", "是否展示抽屉。"),
    drawerApiRow("props", "placement", "placement", "NativeDrawerPlacement", "Right", "抽屉展示的位置：Top / Right / Bottom / Left。"),
    drawerApiRow("props", "width", "width", "Dp?", "null", "抽屉宽度，在 Left / Right 时生效。"),
    drawerApiRow("props", "height", "height", "Dp?", "null", "抽屉高度，在 Top / Bottom 时生效。"),
    drawerApiRow("props", "defaultWidth", "defaultWidth", "Dp", "251.dp", "非受控宽度默认值，在 Left / Right 时生效。"),
    drawerApiRow("props", "defaultHeight", "defaultHeight", "Dp", "251.dp", "非受控高度默认值，在 Top / Bottom 时生效。"),
    drawerApiRow("props", "minMax", "minWidth / maxWidth / minHeight / maxHeight", "Dp?", "null", "拖拽调整尺寸时的最小/最大宽高。"),
    drawerApiRow("props", "resizable", "resizable", "Boolean", "false", "是否可以拖拽内边缘调整宽高。"),
    drawerApiRow("props", "maskClosable", "maskClosable", "Boolean", "true", "点击遮罩时是否关闭抽屉。"),
    drawerApiRow("props", "showMask", "showMask", "NativeDrawerMask", "Visible", "遮罩模式：Visible、Transparent 或 Hidden。"),
    drawerApiRow("props", "displayDirective", "displayDirective", "NativeDrawerDisplayDirective", "If", "保留 Naive display-directive 命名；Compose 关闭后仍会卸载 Popup，避免透明层拦截交互。"),
    drawerApiRow("props", "nativeScrollbar", "nativeScrollbar", "Boolean", "true", "使用 NativeDrawerContent 时应保持 true；DrawerContent 自己管理主体滚动。"),
    drawerApiRow("props", "mount", "mount", "NativeDrawerMount", "Window", "Window 对应 Naive 默认挂到 body；Parent 用于放进指定容器，替代 to selector。"),
    drawerApiRow("props", "closeOnEsc", "closeOnEsc", "Boolean", "true", "是否在按下 Esc 时关闭抽屉。"),
    drawerApiRow("props", "autoFocus", "autoFocus", "Boolean", "true", "保留 Naive 自动聚焦语义；Compose Desktop 不伪造浏览器焦点锁。"),
    drawerApiRow("props", "trapFocus", "trapFocus", "Boolean", "true", "保留 Naive 焦点锁语义；隐藏遮罩时不使用整窗透明层。"),
    drawerApiRow("props", "blockScroll", "blockScroll", "Boolean", "true", "保留 Naive body 滚动锁命名；Compose Desktop 没有浏览器 body。"),
    drawerApiRow("props", "zIndex", "zIndex", "Float?", "null", "Parent mount 下参与 Compose zIndex；Window Popup 的层级由组合顺序决定。"),
    drawerApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 修饰符入口，对应 Naive class/style 类能力。"),
    DocApiRow(
        "style",
        "NativeDrawerStyle",
        "NativeDrawerStyle()",
        "为 root/mask/panel/header/content/footer/close/resizer 提供实例级状态样式。",
        descriptionKey = "demo.customization.api.drawer.style",
    ),
    DocApiRow(
        "interactions",
        "NativeDrawerInteractions",
        "NativeDrawerInteractions()",
        "内置显隐与 resize 先执行，再派发命中 part 与 root；Window Popup 使用独立 Inspector root。",
        descriptionKey = "demo.customization.api.drawer.interactions",
    ),
)

private fun drawerEventRows(): List<DocApiRow> = listOf(
    drawerApiRow("events", "onUpdateShow", "onUpdateShow", "(Boolean) -> Unit", "null", "显示状态更新回调，对应 Naive on-update:show。"),
    drawerApiRow("events", "onUpdateWidth", "onUpdateWidth", "(Dp) -> Unit", "null", "宽度改变回调，对应 Naive on-update:width。"),
    drawerApiRow("events", "onUpdateHeight", "onUpdateHeight", "(Dp) -> Unit", "null", "高度改变回调，对应 Naive on-update:height。"),
    drawerApiRow("events", "onMaskClick", "onMaskClick", "() -> Unit", "null", "点击遮罩时触发。"),
    drawerApiRow("events", "onEsc", "onEsc", "() -> Unit", "null", "按下 Esc 时触发。"),
    drawerApiRow("events", "onAfterEnter", "onAfterEnter", "() -> Unit", "null", "抽屉进入动画结束后触发。"),
    drawerApiRow("events", "onAfterLeave", "onAfterLeave", "() -> Unit", "null", "抽屉离开动画结束后触发。"),
)

private fun drawerContentPropsRows(): List<DocApiRow> = listOf(
    drawerApiRow("contentProps", "title", "title", "String?", "null", "抽屉主体标题。"),
    drawerApiRow("contentProps", "closable", "closable", "Boolean", "false", "是否显示关闭按钮。"),
    drawerApiRow("contentProps", "nativeScrollbar", "nativeScrollbar", "Boolean", "true", "主体部分是否使用 Compose 原生滚动；false 时使用 NativeScrollbar。"),
    drawerApiRow("contentProps", "modifier", "modifier", "Modifier", "Modifier", "Compose 样式入口，对应 class/style 类能力。"),
    drawerApiRow("contentProps", "header", "header", "RowScope.() -> Unit", "null", "自定义头部内容，对应 Naive header slot。"),
    drawerApiRow("contentProps", "footer", "footer", "RowScope.() -> Unit", "null", "自定义底部内容，对应 Naive footer slot。"),
    drawerApiRow("contentProps", "content", "content", "ColumnScope.() -> Unit", "-", "抽屉主体内容，对应 Naive default slot。"),
)

private fun drawerSlotsRows(): List<DocApiRow> = listOf(
    drawerApiRow("slots", "drawerDefault", "NativeDrawer content", "BoxScope.() -> Unit", "-", "抽屉原始内容区域；推荐直接放 NativeDrawerContent。"),
    drawerApiRow("slots", "contentDefault", "NativeDrawerContent content", "ColumnScope.() -> Unit", "-", "DrawerContent 主体默认插槽。"),
    drawerApiRow("slots", "contentHeader", "NativeDrawerContent header", "RowScope.() -> Unit", "null", "DrawerContent 头部插槽。"),
    drawerApiRow("slots", "contentFooter", "NativeDrawerContent footer", "RowScope.() -> Unit", "null", "DrawerContent 底部插槽。"),
    drawerApiRow("slots", "methods", "Methods / Controller", "None", "-", "Drawer 没有命令式 controller；使用 show / onUpdateShow 受控管理显示状态。"),
)

private fun drawerThemeRows(): List<DocApiRow> = listOf(
    drawerApiRow("theme", "tokens", "NativeDrawerTokens", "Component tokens", "-", "maskColor、color、textColor、titleTextColor、boxShadow、dividerColor、close*、resizableTriggerColorHover、padding、radius 等。"),
    drawerApiRow("theme", "shadowPlatform", "platform shadow", "boxShadow3 mapping", "-", "Desktop/Web 使用缓存的三层 Skia blur 对齐 Naive boxShadow3；Android 使用带主题 ambient/spot color 的平台 elevation 近似。Drawer 贴边绘制，阴影预留区保持 0.dp。"),
    drawerApiRow("theme", "pointerCursor", "resizable pointer", "Platform mapping", "-", "resizable=true 时 Desktop/Web 使用 ew-resize / ns-resize；Android 外接鼠标使用系统双向 resize 指针，纯触控仍直接拖拽。"),
    drawerApiRow("theme", "animation", "Animation", "300ms enter / 200ms leave", "-", "抽屉主体按 Naive slide-in-from-* 过渡，遮罩 fade 200ms。"),
    drawerApiRow("theme", "to", "to / target", "NativeDrawerMount.Parent", "-", "Compose 无 DOM selector；把 Drawer 放进目标 Box，并使用 mount = Parent。"),
    drawerApiRow("theme", "hiddenMask", "showMask = Hidden", "Panel-only Popup", "-", "为避免透明窗口拦截底层页面，隐藏遮罩时只挂载面板区域，不提供全局 clickoutside。"),
    drawerApiRow("theme", "nativeScrollbar", "native-scrollbar", "Compose mapping", "-", "DrawerContent 的 nativeScrollbar=false 使用 NativeScrollbar；true 使用 Compose 原生滚动。"),
)

private fun drawerBasicCode(): String = """
var show by remember { mutableStateOf(false) }
var placement by remember { mutableStateOf(NativeDrawerPlacement.Right) }

NativeButtonGroup {
    NativeButton("上") { placement = NativeDrawerPlacement.Top; show = true }
    NativeButton("右") { placement = NativeDrawerPlacement.Right; show = true }
    NativeButton("下") { placement = NativeDrawerPlacement.Bottom; show = true }
    NativeButton("左") { placement = NativeDrawerPlacement.Left; show = true }
}

NativeDrawer(show = show, width = 502.dp, placement = placement, onUpdateShow = { show = it }) {
    NativeDrawerContent(title = "斯通纳") {
        Text("《斯通纳》是美国作家约翰·威廉姆斯在 1965 年出版的小说。")
    }
}
""".trimIndent()

private fun drawerMultipleCode(): String = """
var showOuter by remember { mutableStateOf(false) }
var showInner by remember { mutableStateOf(false) }

NativeButton("来一个！") { showOuter = true }
NativeDrawer(show = showOuter, width = 502.dp, onUpdateShow = { showOuter = it }) {
    NativeDrawerContent(title = "斯通纳", footer = {
        NativeButton("再来一个！") { showInner = true }
    }) {
        Text("《斯通纳》是美国作家约翰·威廉姆斯在 1965 年出版的小说。")
    }
    NativeDrawer(show = showInner, width = 251.dp, onUpdateShow = { showInner = it }) {
        NativeDrawerContent(title = "斯通纳") { Text("...") }
    }
}
""".trimIndent()

private fun drawerClosableCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton("打开") { show = true }
NativeDrawer(show = show, width = 502.dp, onUpdateShow = { show = it }) {
    NativeDrawerContent(title = "斯通纳", closable = true) {
        Text("《斯通纳》是美国作家约翰·威廉姆斯在 1965 年出版的小说。")
    }
}
""".trimIndent()

private fun drawerTargetCode(): String = """
Box(
    Modifier
        .fillMaxWidth()
        .height(300.dp)
        .border(1.dp, Color.LightGray)
        .clipToBounds(),
) {
    // Compose 无 DOM selector；把 Drawer 放进目标容器，并用 Parent mount。
    NativeDrawer(
        show = show,
        modifier = Modifier.matchParentSize(),
        placement = placement,
        width = 200.dp,
        height = 200.dp,
        mount = NativeDrawerMount.Parent,
        trapFocus = false,
        blockScroll = false,
        onUpdateShow = { show = it },
    ) {
        NativeDrawerContent(title = "斯通纳") { Text("...") }
    }
}
""".trimIndent()

private fun drawerSlotCode(): String = """
NativeDrawer(show = show, width = 502.dp, onUpdateShow = { show = it }) {
    NativeDrawerContent(
        header = { Text("Header", fontWeight = FontWeight.SemiBold) },
        footer = { NativeButton("Footer") { show = false } },
    ) {
        Text("抽屉主体内容")
    }
}
""".trimIndent()

private fun drawerScrollCode(): String = """
NativeDrawer(show = show, width = 480.dp, onUpdateShow = { show = it }) {
    NativeDrawerContent(title = "Stoner", nativeScrollbar = false) {
        Text(longText, lineHeight = 22.sp)
    }
}
""".trimIndent()

private fun drawerResizableCode(): String = """
NativeDrawer(
    show = show,
    placement = placement,
    defaultWidth = 502.dp,
    minWidth = 180.dp,
    minHeight = 160.dp,
    resizable = true,
    onUpdateShow = { show = it },
) {
    NativeDrawerContent(title = "斯通纳") {
        Text("拖动抽屉内边缘的 3dp 触发条调整尺寸。")
    }
}
""".trimIndent()

private fun drawerThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                drawer = { it.copy(resizableTriggerColorHover = Color(0xFF18A058)) },
            ),
        ),
    ),
) {
    NativeDrawer(show = show, width = 360.dp, resizable = true, onUpdateShow = { show = it }) {
        NativeDrawerContent(title = "主题化抽屉", closable = true) {
            Text("Drawer token 可以覆盖遮罩、面板、标题色和 resize 触发条。")
        }
    }
}
""".trimIndent()
