package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.LocalNativeExternalUriHandler
import xyz.labmem.compose.nativeui.core.NativeExternalUriHandler
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

private const val PageHeaderAnywayUrl = "https://anyway.fm/"

private fun pageHeaderDemoTitleKey(id: String): String = "demo.pageHeader.demos.$id.title"

private fun pageHeaderDemoDescriptionKey(id: String): String = "demo.pageHeader.demos.$id.description"

private fun pageHeaderApiSectionKey(id: String): String = "demo.pageHeader.apiSections.$id"

@Composable
private fun pageHeaderMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.pageHeader.$key", fallback = fallback)
}

private fun pageHeaderApiRow(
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
    descriptionKey = "demo.pageHeader.api.$section.$key",
)

@Composable
fun PageHeaderPageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    DocPageHeader(
        title = "页头 PageHeader",
        subtitle = "我感觉你很可能用不上这个组件，因为根据你拿到的设计稿很可能是重写一个简单。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                pageHeaderCard("basic", "基础用法", "", pageHeaderBasicCode()) {
                    PageHeaderBasicDemo(onPushMessage)
                },
                pageHeaderCard("slots", "Props 与 Slots", "字符串 props 适合简单场景；slots 可以接管标题、副标题、额外区域和返回图标。", pageHeaderSlotsCode()) {
                    PageHeaderSlotsDemo(onPushMessage)
                },
                pageHeaderCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.pageHeader 覆盖标题、返回按钮和区域间距。", pageHeaderThemeCode()) {
                    PageHeaderThemeDemo(onPushMessage)
                },
            )
        }
    }

    DocApiSection(
        title = "NativePageHeader Props",
        titleKey = pageHeaderApiSectionKey("props"),
        rows = listOf(
            pageHeaderApiRow("props", "title", "title", "String?", "null", "主标题文本；非空时优先于 titleContent slot。"),
            pageHeaderApiRow("props", "subtitle", "subtitle", "String?", "null", "副标题文本；非空时优先于 subtitleContent slot。"),
            pageHeaderApiRow("props", "extra", "extra", "String?", "null", "右侧额外文本；非空时优先于 extraContent slot。"),
            pageHeaderApiRow("props", "onBack", "onBack", "(() -> Unit)?", "null", "点击返回区域时触发；只有设置后才渲染返回区域。"),
            pageHeaderApiRow("props", "style", "style", "NativePageHeaderStyle", "NativePageHeaderStyle()", "按 root、header、main、back、avatar、title、subtitle、extra、content、footer 公开 part 解析局部 Modifier。"),
            pageHeaderApiRow("props", "interactions", "interactions", "NativePageHeaderInteractions", "NativePageHeaderInteractions()", "为各公开 part 绑定语义交互；返回按钮仍先执行 onBack。"),
            pageHeaderApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Slots / Events / Theme / Differences",
        titleKey = pageHeaderApiSectionKey("usage"),
        rows = listOf(
            pageHeaderApiRow("usage", "header", "header", "@Composable BoxScope.() -> Unit", "null", "顶部信息 slot，通常放面包屑；存在后与主行间隔 20dp。"),
            pageHeaderApiRow("usage", "avatar", "avatar", "@Composable BoxScope.() -> Unit", "null", "头像区域 slot，通常放 NativeAvatar。"),
            pageHeaderApiRow("usage", "titleContent", "titleContent", "@Composable BoxScope.() -> Unit", "null", "标题 slot；当 title 为空时渲染。"),
            pageHeaderApiRow("usage", "subtitleContent", "subtitleContent", "@Composable BoxScope.() -> Unit", "null", "副标题 slot；当 subtitle 为空时渲染。"),
            pageHeaderApiRow("usage", "extraContent", "extraContent", "@Composable BoxScope.() -> Unit", "null", "右侧额外内容 slot；当 extra 为空时渲染。"),
            pageHeaderApiRow("usage", "back", "back", "@Composable BoxScope.() -> Unit", "null", "返回图标 slot；只有 onBack 非空时渲染。"),
            pageHeaderApiRow("usage", "content", "content", "@Composable ColumnScope.() -> Unit", "null", "默认内容 slot。"),
            pageHeaderApiRow("usage", "footer", "footer", "@Composable ColumnScope.() -> Unit", "null", "底部内容 slot。"),
            pageHeaderApiRow("usage", "tokens", "NativeComponentThemeOverrides.pageHeader", "((NativePageHeaderTokens) -> NativePageHeaderTokens)?", "null", "可覆盖文字色、返回按钮颜色、字号、字重、行高和各区域间距。"),
            pageHeaderApiRow("usage", "priority", "slot priority", "title/subtitle/extra prop > slot", "-", "与 Naive 一致，title、subtitle、extra 字符串非空时优先于对应 slot。"),
            pageHeaderApiRow("usage", "router", "header route", "NativeBreadcrumb + NativeRouteTarget", "-", "PageHeader 不持有路由；header slot 可放 NativeBreadcrumb 展示应用内部页面路径。"),
            pageHeaderApiRow("usage", "selection", "selection", "SelectionContainer", "-", "字符串 props 内置可选中文本；自定义 slot 的可选中能力由调用方按需包 SelectionContainer。"),
            pageHeaderApiRow("usage", "links", "external links", "LocalNativeExternalUriHandler", "-", "Compose 没有浏览器锚点；外链应在 titleContent 等 slot 中读取 LocalNativeExternalUriHandler.current 并调用 open。"),
            pageHeaderApiRow("usage", "events", "onBack", "(() -> Unit)?", "null", "PageHeader 只有一个返回事件；没有其他交互事件。"),
            pageHeaderApiRow("usage", "methods", "Methods", "-", "-", "PageHeader 没有命令式方法或 controller。"),
            pageHeaderApiRow("usage", "rtl", "RTL", "-", "-", "Naive 提供 RTL CSS；当前 Compose 侧不暴露组件级 RTL 参数，按应用布局方向组合。"),
        ),
    )
}

private fun pageHeaderCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = pageHeaderDemoTitleKey(id),
    descriptionKey = pageHeaderDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun PageHeaderBasicDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val options = pageHeaderMoreOptions()
    val breadcrumbPodcast = pageHeaderMessage("samples.podcast", "播客")
    val breadcrumbCollection = pageHeaderMessage("samples.collection", "精选")
    val breadcrumbSuperCollection = pageHeaderMessage("samples.superCollection", "超级精选")
    val breadcrumbAnyway = pageHeaderMessage("samples.anywayFm", "Anyway.FM")
    NativePageHeader(
        subtitle = pageHeaderMessage("samples.subtitle", "让你的听觉更懂视觉"),
        onBack = { pushPageHeaderBackMessage(onPushMessage) },
        header = {
            NativeBreadcrumb {
                item(
                    breadcrumbPodcast,
                    to = NativeRouteTarget.Name("overview"),
                    onClick = { pushBreadcrumbHeaderMessage(onPushMessage, "overview") },
                )
                item(
                    breadcrumbCollection,
                    onClick = { pushBreadcrumbHeaderMessage(onPushMessage, "collection") },
                )
                item(
                    breadcrumbSuperCollection,
                    onClick = { pushBreadcrumbHeaderMessage(onPushMessage, "superCollection") },
                )
                item(
                    breadcrumbAnyway,
                    onClick = { pushBreadcrumbHeaderMessage(onPushMessage, "Anyway.FM") },
                )
            }
        },
        avatar = {
            NativeAvatar(src = DemoImageAssets.githubAvatar)
        },
        titleContent = {
            PageHeaderAnywayLink(onPushMessage)
        },
        extraContent = {
            NativeSpace(size = 8.dp, inline = true, wrap = false) {
                NativeButton(text = pageHeaderMessage("samples.refresh", "催更")) {}
                NativeDropdown(options = options, placement = NativeDropdownPlacement.BottomStart) {
                    NativeButton(
                        text = "",
                        level = NativeButtonLevel.Quaternary,
                        bordered = false,
                        icon = { DemoXIcon("ionicons5:EllipsisHorizontal", size = 18.dp) },
                    ) {}
                }
            }
        },
        footer = {
            SelectionContainer {
                Text(pageHeaderMessage("samples.footerDate", "截止到 2021 年 4 月 3 日"))
            }
        },
    ) {
        PageHeaderStatisticGrid()
    }
}

@Composable
private fun PageHeaderSlotsDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    NativePageHeader(
        title = pageHeaderMessage("samples.simpleTitle", "作品详情"),
        subtitle = pageHeaderMessage("samples.simpleSubtitle", "字符串 props 的轻量入口"),
        extra = pageHeaderMessage("samples.extraText", "草稿"),
        onBack = { pushPageHeaderBackMessage(onPushMessage) },
    ) {
        SelectionContainer {
            Text(pageHeaderMessage("samples.simpleContent", "只有 title、subtitle、extra 和默认内容时，PageHeader 仍保持同一套排版节奏。"))
        }
    }
    NativePageHeader(
        modifier = Modifier.padding(top = 24.dp),
        onBack = { pushPageHeaderBackMessage(onPushMessage) },
        back = {
            Text(pageHeaderMessage("samples.backSlot", "返回"), fontSize = 14.sp)
        },
        titleContent = {
            Text(pageHeaderMessage("samples.slotTitle", "Slot 标题"), fontWeight = FontWeight.Bold)
        },
        subtitleContent = {
            Text(pageHeaderMessage("samples.slotSubtitle", "由 subtitleContent 渲染"))
        },
        extraContent = {
            NativeButton(text = pageHeaderMessage("samples.save", "保存"), type = NativeButtonType.Primary, size = NativeSize.Small) {}
        },
        footer = {
            SelectionContainer {
                Text(pageHeaderMessage("samples.slotFooter", "back slot 仍然只在 onBack 存在时显示。"))
            }
        },
    )
}

@Composable
private fun PageHeaderThemeDemo(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val themeTitle = pageHeaderMessage("samples.themeTitle", "主题化页面")
    val themeSubtitle = pageHeaderMessage("samples.themeSubtitle", "返回按钮和标题都来自 PageHeader token")
    val podcast = pageHeaderMessage("samples.podcast", "播客")
    val preview = pageHeaderMessage("samples.preview", "预览")
    val themeFooter = pageHeaderMessage("samples.themeFooter", "局部 ConfigProvider 只影响这个 PageHeader。")
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    pageHeader = { tokens ->
                        tokens.copy(
                            titleTextColor = Color(0xFF0F766E),
                            subtitleTextColor = Color(0xFF64748B),
                            backColor = Color(0xFF0F766E),
                            backColorHover = Color(0xFF14B8A6),
                            backColorPressed = Color(0xFF0D9488),
                            titleFontSize = 20.sp,
                            titleFontWeight = 700,
                            sectionMarginTop = 16.dp,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativePageHeader(
            title = themeTitle,
            subtitle = themeSubtitle,
            onBack = { pushPageHeaderBackMessage(onPushMessage) },
            header = {
                NativeBreadcrumb {
                    item(
                        podcast,
                        to = NativeRouteTarget.Name("overview"),
                    )
                    item(
                        themeTitle,
                        to = NativeRouteTarget.Name("page-header"),
                    )
                }
            },
            extraContent = {
                NativeButton(text = preview, size = NativeSize.Small) {}
            },
            footer = {
                SelectionContainer {
                    Text(themeFooter)
                }
            },
        )
    }
}

@Composable
private fun PageHeaderAnywayLink(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    val openFailedMessage = pageHeaderMessage("samples.openFailed", "无法打开浏览器：")
    val scope = rememberCoroutineScope()
    val externalUriHandler = LocalNativeExternalUriHandler.current
    Text(
        text = "Anyway.FM",
        modifier = Modifier
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable {
                scope.launch {
                    openPageHeaderLink(
                        url = PageHeaderAnywayUrl,
                        externalUriHandler = externalUriHandler,
                        openFailedMessage = openFailedMessage,
                        onPushMessage = onPushMessage,
                    )
                }
            },
        color = LocalContentColor.current,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun PageHeaderStatisticGrid() {
    val stats = listOf(
        pageHeaderMessage("samples.episodes", "正片") to pageHeaderMessage("samples.episodesValue", "125 集"),
        pageHeaderMessage("samples.guests", "嘉宾") to pageHeaderMessage("samples.guestsValue", "22 位"),
        pageHeaderMessage("samples.apologies", "道歉") to pageHeaderMessage("samples.apologiesValue", "36 次"),
        pageHeaderMessage("samples.topics", "话题") to pageHeaderMessage("samples.topicsValue", "83 个"),
        pageHeaderMessage("samples.links", "参考链接") to pageHeaderMessage("samples.linksValue", "2,346 个"),
    )
    NativeGrid(cols = 5, xGap = 16.dp, yGap = 12.dp) {
        stats.forEach { (label, value) ->
            NativeGridItem {
                SelectionContainer {
                    NativeStatistic(label = label, value = value)
                }
            }
        }
    }
}

@Composable
private fun pageHeaderMoreOptions(): List<NativeDropdownOption> {
    val label = pageHeaderMessage("samples.moreEpisodes", "催更")
    return listOf(
        NativeDropdownOption("more-1", label),
        NativeDropdownOption("more-2", label),
        NativeDropdownOption("more-3", label),
    )
}

private fun pushPageHeaderBackMessage(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    onPushMessage?.invoke(NativeMessageItem(content = "[onBack]", type = NativeMessageType.Info))
}

private fun pushBreadcrumbHeaderMessage(onPushMessage: ((NativeMessageItem) -> Unit)?, key: String) {
    onPushMessage?.invoke(NativeMessageItem(content = "[breadcrumb] $key", type = NativeMessageType.Info))
}

private suspend fun openPageHeaderLink(
    url: String,
    externalUriHandler: NativeExternalUriHandler,
    openFailedMessage: String = "无法打开浏览器：",
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val opened = externalUriHandler.open(url)
    if (!opened) {
        onPushMessage?.invoke(
            NativeMessageItem(
                content = "$openFailedMessage$url",
                type = NativeMessageType.Warning,
            ),
        )
    }
}

private fun pageHeaderBasicCode(): String = """
val scope = rememberCoroutineScope()
val externalUriHandler = LocalNativeExternalUriHandler.current
val avatarUri = Res.getUri("drawable/upload_github_avatar.jpg")
val options = listOf(
    NativeDropdownOption("more-1", "催更"),
    NativeDropdownOption("more-2", "催更"),
    NativeDropdownOption("more-3", "催更"),
)

NativePageHeader(
    subtitle = "让你的听觉更懂视觉",
    onBack = { /* message.info("[onBack]") */ },
    header = {
        // PageHeader 的 header slot 通常放 Breadcrumb，展示应用内部页面路径。
        NativeBreadcrumb {
            item("播客", to = NativeRouteTarget.Name("overview"))
            item("精选")
            item("超级精选")
            item("Anyway.FM")
        }
    },
    avatar = {
        NativeAvatar(src = avatarUri)
    },
    titleContent = {
        Text(
            text = "Anyway.FM",
            modifier = Modifier
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable {
                    scope.launch {
                        externalUriHandler.open("$PageHeaderAnywayUrl")
                    }
                },
            color = LocalContentColor.current,
            fontWeight = FontWeight.SemiBold,
        )
    },
    extraContent = {
        NativeSpace(size = 8.dp, inline = true, wrap = false) {
            NativeButton(text = "催更") {}
            NativeDropdown(options = options, placement = NativeDropdownPlacement.BottomStart) {
                NativeButton(
                    text = "",
                    level = NativeButtonLevel.Quaternary,
                    bordered = false,
                    icon = { DemoXIcon("ionicons5:EllipsisHorizontal", size = 18.dp) },
                ) {}
            }
        }
    },
    footer = {
        SelectionContainer {
            Text("截止到 2021 年 4 月 3 日")
        }
    },
) {
    NativeGrid(cols = 5, xGap = 16.dp) {
        NativeGridItem { SelectionContainer { NativeStatistic(label = "正片", value = "125 集") } }
        NativeGridItem { SelectionContainer { NativeStatistic(label = "嘉宾", value = "22 位") } }
        NativeGridItem { SelectionContainer { NativeStatistic(label = "道歉", value = "36 次") } }
        NativeGridItem { SelectionContainer { NativeStatistic(label = "话题", value = "83 个") } }
        NativeGridItem { SelectionContainer { NativeStatistic(label = "参考链接", value = "2,346 个") } }
    }
}
""".trimIndent()

private fun pageHeaderSlotsCode(): String = """
NativePageHeader(
    title = "作品详情",
    subtitle = "字符串 props 的轻量入口",
    extra = "草稿",
    onBack = { /* back */ },
) {
    Text("只有 title、subtitle、extra 和默认内容时，PageHeader 仍保持同一套排版节奏。")
}

NativePageHeader(
    onBack = { /* back */ },
    back = { Text("返回", fontSize = 14.sp) },
    titleContent = { Text("Slot 标题", fontWeight = FontWeight.Bold) },
    subtitleContent = { Text("由 subtitleContent 渲染") },
    extraContent = {
        NativeButton(text = "保存", type = NativeButtonType.Primary, size = NativeSize.Small) {}
    },
    footer = {
        Text("back slot 仍然只在 onBack 存在时显示。")
    },
)
""".trimIndent()

private fun pageHeaderThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                pageHeader = { tokens ->
                    tokens.copy(
                        titleTextColor = Color(0xFF0F766E),
                        backColor = Color(0xFF0F766E),
                        backColorHover = Color(0xFF14B8A6),
                        titleFontSize = 20.sp,
                        titleFontWeight = 700,
                        sectionMarginTop = 16.dp,
                    )
                },
            ),
        ),
    ),
) {
    NativePageHeader(
        title = "主题化页面",
        subtitle = "返回按钮和标题都来自 PageHeader token",
        onBack = { /* back */ },
        header = {
            NativeBreadcrumb {
                item("播客", to = NativeRouteTarget.Name("overview"))
                item("主题化页面", to = NativeRouteTarget.Name("page-header"))
            }
        },
        extraContent = {
            NativeButton(text = "预览", size = NativeSize.Small) {}
        },
    )
}
""".trimIndent()
