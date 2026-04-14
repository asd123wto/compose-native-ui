package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeButtonTone
import xyz.labmem.nativeui.components.NativeInputType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeTabs
import xyz.labmem.nativeui.components.NativeTabsContent
import xyz.labmem.nativeui.components.NativeTabsDisplayDirective
import xyz.labmem.nativeui.components.NativeTabsSize
import xyz.labmem.nativeui.components.NativeTabsTrigger
import xyz.labmem.nativeui.components.NativeTabsType
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private data class DemoTabItem(
    val id: Int,
    val title: String,
)

@Composable
fun TabsPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val dayItems = listOf("日", "周", "月", "年")
    val cityItems = listOf("上海", "杭州", "成都", "深圳")

    var cardIndex by remember { mutableIntStateOf(0) }
    val cardTabs = remember {
        mutableStateListOf("日志", "监控", "分析", "告警", "审计", "工单", "权限", "设置")
    }
    var segmentIndex by remember { mutableIntStateOf(1) }
    var sizeIndex by remember { mutableIntStateOf(1) }
    var triggerClickIndex by remember { mutableIntStateOf(0) }
    var triggerHoverIndex by remember { mutableIntStateOf(0) }
    var noPaneIndex by remember { mutableIntStateOf(0) }

    var beforeIndex by remember { mutableIntStateOf(0) }
    var preventAdmin by remember { mutableStateOf(true) }
    var beforeNotice by remember { mutableStateOf("当前拦截：开启") }

    val directiveItems = listOf("show", "if", "show:lazy")
    var directiveIndex by remember { mutableIntStateOf(0) }
    var previousDirectiveIndex by remember { mutableIntStateOf(0) }
    var directiveShowValue by remember { mutableStateOf("") }
    var directiveIfValue by remember { mutableStateOf("") }
    var directiveShowLazyValue by remember { mutableStateOf("") }

    var manualIndex by remember { mutableIntStateOf(0) }
    var manualVersion by remember { mutableIntStateOf(0) }
    var manualLongTitle by remember { mutableStateOf(false) }
    var manualItems by remember { mutableStateOf(listOf("一号页签", "二号页签", "三号页签")) }
    var manualContents by remember { mutableStateOf(listOf("一号内容", "二号内容", "三号内容")) }

    var dynamicIndex by remember { mutableIntStateOf(0) }
    var dynamicSeed by remember { mutableIntStateOf(9) }
    val dynamicTabs = remember {
        mutableStateListOf(
            DemoTabItem(1, "标签 1"),
            DemoTabItem(2, "标签 2"),
            DemoTabItem(3, "标签 3"),
            DemoTabItem(4, "标签 4"),
            DemoTabItem(5, "标签 5"),
            DemoTabItem(6, "标签 6"),
            DemoTabItem(7, "标签 7"),
            DemoTabItem(8, "标签 8"),
        )
    }
    val dynamicContents = remember { mutableStateMapOf<Int, String>() }

    var authIndex by remember { mutableIntStateOf(0) }
    var loginUser by remember { mutableStateOf("") }
    var loginPwd by remember { mutableStateOf("") }
    var regUser by remember { mutableStateOf("") }
    var regPwd by remember { mutableStateOf("") }
    var regConfirm by remember { mutableStateOf("") }

    DocPageHeader(
        title = "标签页 Tabs",
        subtitle = "用于同级内容分组与切换，支持类型、尺寸、触发方式、切换拦截与动态增删。",
    )

    DocIntroSection(
        summary = "本页覆盖 Tabs 的核心交互语义，重点包含 card 可关闭和滚动、展示指令、手动更新指示条，以及 Too Simple 登录注册示例。",
        notes = listOf(
            "展示指令：同一个 Tabs 中分别演示 show / if / show:lazy 的状态保留差异。",
            "手动更新指示条：在手动修改标签与内容后，通过 indicatorVersion 主动刷新。",
            "card：支持关闭按钮与滚轮横向滚动，标签过多时可继续浏览。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "代码为当前卡片实现（省略 import）") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "卡片类型",
                    description = "Card 类型支持关闭按钮。标签较多时可横向滚动，鼠标滚轮也可滑动。",
                    code = { """
                        var cardIndex by remember { mutableIntStateOf(0) }
                        val cardTabs = remember {
                            mutableStateListOf("日志", "监控", "分析", "告警", "审计", "工单", "权限", "设置")
                        }

                        NativeTabs(
                            items = cardTabs,
                            selectedIndex = cardIndex.coerceIn(0, (cardTabs.lastIndex).coerceAtLeast(0)),
                            onSelectedChange = { cardIndex = it },
                            type = NativeTabsType.Card,
                            autoScrollToSelected = true,
                            closable = cardTabs.size > 1,
                            onClose = { closeIndex ->
                                if (closeIndex !in cardTabs.indices || cardTabs.size <= 1) return@NativeTabs
                                cardTabs.removeAt(closeIndex)
                                cardIndex = cardIndex.coerceAtMost(cardTabs.lastIndex).coerceAtLeast(0)
                            },
                        )

                        NativeTabsContent(
                            items = cardTabs,
                            selectedIndex = cardIndex.coerceIn(0, (cardTabs.lastIndex).coerceAtLeast(0)),
                        ) { _, item ->
                            DocTabsPanel(title = item + " 面板", desc = "Card 标签可关闭，标签过多时支持滚动查看。")
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = cardTabs,
                        selectedIndex = cardIndex.coerceIn(0, (cardTabs.lastIndex).coerceAtLeast(0)),
                        onSelectedChange = { cardIndex = it },
                        type = NativeTabsType.Card,
                        autoScrollToSelected = true,
                        closable = cardTabs.size > 1,
                        onClose = { closeIndex ->
                            if (closeIndex !in cardTabs.indices || cardTabs.size <= 1) return@NativeTabs
                            cardTabs.removeAt(closeIndex)
                            cardIndex = cardIndex.coerceAtMost(cardTabs.lastIndex).coerceAtLeast(0)
                        },
                    )
                    NativeTabsContent(
                        items = cardTabs,
                        selectedIndex = cardIndex.coerceIn(0, (cardTabs.lastIndex).coerceAtLeast(0)),
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 面板", desc = "Card 标签可关闭，标签过多时支持滚动查看。")
                    }
                },
                DocDemoCardSpec(
                    title = "分段类型",
                    description = "Segment 适合视图切换与筛选场景。",
                    code = { """
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = segmentIndex,
                            onSelectedChange = { segmentIndex = it },
                            type = NativeTabsType.Segment
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = segmentIndex,
                        onSelectedChange = { segmentIndex = it },
                        type = NativeTabsType.Segment,
                    )
                    NativeTabsContent(
                        items = dayItems,
                        selectedIndex = segmentIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        DocTabsPanel(title = "$item 视图", desc = "Segment 更适合轻量模式切换。")
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "Small / Medium / Large 三档尺寸对比。",
                    code = { """
                        var sizeIndex by remember { mutableIntStateOf(1) }
                        val dayItems = listOf("日", "周", "月", "年")

                        NativeTabs(
                            items = dayItems,
                            selectedIndex = sizeIndex,
                            onSelectedChange = { sizeIndex = it },
                            size = NativeTabsSize.Small,
                        )
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = sizeIndex,
                            onSelectedChange = { sizeIndex = it },
                            size = NativeTabsSize.Medium,
                        )
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = sizeIndex,
                            onSelectedChange = { sizeIndex = it },
                            size = NativeTabsSize.Large,
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = sizeIndex,
                        onSelectedChange = { sizeIndex = it },
                        size = NativeTabsSize.Small,
                    )
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = sizeIndex,
                        onSelectedChange = { sizeIndex = it },
                        size = NativeTabsSize.Medium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = sizeIndex,
                        onSelectedChange = { sizeIndex = it },
                        size = NativeTabsSize.Large,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                },
                DocDemoCardSpec(
                    title = "展示指令",
                    description = "单个 Tabs 内展示 show / if / show:lazy，输入后切换可观察保留行为。",
                    code = { """
                        val directiveItems = listOf("show", "if", "show:lazy")
                        var directiveIndex by remember { mutableIntStateOf(0) }
                        var previousDirectiveIndex by remember { mutableIntStateOf(0) }
                        var directiveShowValue by remember { mutableStateOf("") }
                        var directiveIfValue by remember { mutableStateOf("") }
                        var directiveShowLazyValue by remember { mutableStateOf("") }

                        NativeTabs(
                            items = directiveItems,
                            selectedIndex = directiveIndex,
                            onSelectedChange = { next ->
                                if (previousDirectiveIndex == 1 && next != 1) {
                                    directiveIfValue = ""
                                }
                                previousDirectiveIndex = next
                                directiveIndex = next
                            },
                        )

                        NativeTabsContent(
                            items = directiveItems,
                            selectedIndex = directiveIndex,
                            directiveForIndex = { index ->
                                when (index) {
                                    0 -> NativeTabsDisplayDirective.Show
                                    1 -> NativeTabsDisplayDirective.If
                                    else -> NativeTabsDisplayDirective.ShowLazy
                                }
                            },
                        ) { _, mode ->
                            when (mode) {
                                "show" -> DirectiveStatePane(
                                    mode = mode,
                                    value = directiveShowValue,
                                    onValueChange = { directiveShowValue = it },
                                    note = "show：切换页签后输入会保留。",
                                )
                                "if" -> DirectiveStatePane(
                                    mode = mode,
                                    value = directiveIfValue,
                                    onValueChange = { directiveIfValue = it },
                                    note = "if：切换后会销毁，回到该页签会重置。",
                                )
                                else -> DirectiveStatePane(
                                    mode = mode,
                                    value = directiveShowLazyValue,
                                    onValueChange = { directiveShowLazyValue = it },
                                    note = "show:lazy：首次访问后和 show 一样会保留。",
                                )
                            }
                        }
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = directiveItems,
                        selectedIndex = directiveIndex,
                        onSelectedChange = { next ->
                            if (previousDirectiveIndex == 1 && next != 1) {
                                directiveIfValue = ""
                            }
                            previousDirectiveIndex = next
                            directiveIndex = next
                        },
                    )
                    NativeTabsContent(
                        items = directiveItems,
                        selectedIndex = directiveIndex,
                        directiveForIndex = { index ->
                            when (index) {
                                0 -> NativeTabsDisplayDirective.Show
                                1 -> NativeTabsDisplayDirective.If
                                else -> NativeTabsDisplayDirective.ShowLazy
                            }
                        },
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, mode ->
                        when (mode) {
                            "show" -> DirectiveStatePane(
                                mode = mode,
                                value = directiveShowValue,
                                onValueChange = { directiveShowValue = it },
                                note = "show：切换页签后输入会保留。",
                            )

                            "if" -> DirectiveStatePane(
                                mode = mode,
                                value = directiveIfValue,
                                onValueChange = { directiveIfValue = it },
                                note = "if：切换后会销毁，回到该页签会重置。",
                            )

                            else -> DirectiveStatePane(
                                mode = mode,
                                value = directiveShowLazyValue,
                                onValueChange = { directiveShowLazyValue = it },
                                note = "show:lazy：首次访问后和 show 一样会保留。",
                            )
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "切换前回调",
                    description = "beforeChange 可拦截切换（示例：拦截“管理”页签）。",
                    code = { """
                        NativeTabs(
                            items = listOf("概览", "成员", "管理"),
                            selectedIndex = beforeIndex,
                            onSelectedChange = { beforeIndex = it },
                            beforeChange = { _, next -> next != 2 }
                        )
                    """.trimIndent() },
                ) {
                    val beforeItems = listOf("概览", "成员", "管理")
                    NativeTabs(
                        items = beforeItems,
                        selectedIndex = beforeIndex,
                        onSelectedChange = { beforeIndex = it },
                        beforeChange = { current, next ->
                            val allowed = !(preventAdmin && next == 2)
                            beforeNotice = if (allowed) {
                                "允许切换：${beforeItems[current]} -> ${beforeItems[next]}"
                            } else {
                                "已拦截切换到：${beforeItems[next]}"
                            }
                            allowed
                        },
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        NativeButton(
                            text = if (preventAdmin) "关闭拦截" else "开启拦截",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                preventAdmin = !preventAdmin
                                beforeNotice = if (preventAdmin) "当前拦截：开启" else "当前拦截：关闭"
                            },
                        )
                    }
                    DocTabsPanel(title = "拦截状态", desc = beforeNotice)
                },
                DocDemoCardSpec(
                    title = "手动更新指示条",
                    description = "手动修改标签与内容后，通过 indicatorVersion 主动触发指示条重算。",
                    code = { """
                        var manualIndex by remember { mutableIntStateOf(0) }
                        var manualVersion by remember { mutableIntStateOf(0) }
                        var manualLongTitle by remember { mutableStateOf(false) }
                        var manualItems by remember { mutableStateOf(listOf("一号页签", "二号页签", "三号页签")) }
                        var manualContents by remember { mutableStateOf(listOf("一号内容", "二号内容", "三号内容")) }

                        NativeButton(text = "反转标签和内容") {
                            manualItems = manualItems.reversed()
                            manualContents = manualContents.reversed()
                            manualIndex = (manualItems.lastIndex - manualIndex).coerceAtLeast(0)
                        }
                        NativeButton(text = if (manualLongTitle) "切换短标题" else "切换长标题") {
                            manualLongTitle = !manualLongTitle
                            manualItems = if (manualLongTitle) {
                                listOf("一号标签-更长标题", "二号标签-更长标题", "三号标签-更长标题")
                            } else {
                                listOf("一号页签", "二号页签", "三号页签")
                            }
                        }
                        NativeButton(text = "手动同步指示条") { manualVersion += 1 }

                        NativeTabs(
                            items = manualItems,
                            selectedIndex = manualIndex.coerceIn(0, (manualItems.lastIndex).coerceAtLeast(0)),
                            onSelectedChange = { manualIndex = it },
                            indicatorVersion = manualVersion,
                        )
                        NativeTabsContent(
                            items = manualItems,
                            selectedIndex = manualIndex.coerceIn(0, (manualItems.lastIndex).coerceAtLeast(0)),
                        ) { index, item ->
                            DocTabsPanel(
                                title = item,
                                desc = manualContents.getOrElse(index) { "无内容" } + "（版本号：" + manualVersion + "）",
                            )
                        )
                    """.trimIndent() },
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeButton(
                            text = "反转标签和内容",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                        ) {
                            manualItems = manualItems.reversed()
                            manualContents = manualContents.reversed()
                            manualIndex = (manualItems.lastIndex - manualIndex).coerceAtLeast(0)
                        }
                        NativeButton(
                            text = if (manualLongTitle) "切换短标题" else "切换长标题",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                        ) {
                            manualLongTitle = !manualLongTitle
                            manualItems = if (manualLongTitle) {
                                listOf("一号标签-更长标题", "二号标签-更长标题", "三号标签-更长标题")
                            } else {
                                listOf("一号页签", "二号页签", "三号页签")
                            }
                        }
                        NativeButton(
                            text = "手动同步指示条",
                            size = NativeSize.Small,
                            tone = NativeButtonTone.Primary,
                        ) { manualVersion += 1 }
                    }
                    NativeTabs(
                        items = manualItems,
                        selectedIndex = manualIndex.coerceIn(0, (manualItems.lastIndex).coerceAtLeast(0)),
                        onSelectedChange = { manualIndex = it },
                        indicatorVersion = manualVersion,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    NativeTabsContent(
                        items = manualItems,
                        selectedIndex = manualIndex.coerceIn(0, (manualItems.lastIndex).coerceAtLeast(0)),
                        modifier = Modifier.padding(top = 8.dp),
                    ) { index, item ->
                        DocTabsPanel(
                            title = item,
                            desc = manualContents.getOrElse(index) { "无内容" } + "（版本号：$manualVersion）",
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "触发方式",
                    description = "支持 Click 与 Hover 两种触发方式。",
                    code = { """
                        val cityItems = listOf("上海", "杭州", "成都", "深圳")
                        var triggerClickIndex by remember { mutableIntStateOf(0) }
                        var triggerHoverIndex by remember { mutableIntStateOf(0) }

                        NativeTabs(
                            items = cityItems,
                            selectedIndex = triggerClickIndex,
                            onSelectedChange = { triggerClickIndex = it },
                            trigger = NativeTabsTrigger.Click,
                        )
                        NativeTabs(
                            items = cityItems,
                            selectedIndex = triggerHoverIndex,
                            onSelectedChange = { triggerHoverIndex = it },
                            trigger = NativeTabsTrigger.Hover,
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = cityItems,
                        selectedIndex = triggerClickIndex,
                        onSelectedChange = { triggerClickIndex = it },
                        trigger = NativeTabsTrigger.Click,
                    )
                    NativeTabs(
                        items = cityItems,
                        selectedIndex = triggerHoverIndex,
                        onSelectedChange = { triggerHoverIndex = it },
                        trigger = NativeTabsTrigger.Hover,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                },
                DocDemoCardSpec(
                    title = "可增加标签",
                    description = "addable + closable 动态增删。标签过多可滚动，且每个标签都有独立内容。",
                    code = { """
                        var dynamicIndex by remember { mutableIntStateOf(0) }
                        var dynamicSeed by remember { mutableIntStateOf(9) }
                        val dynamicTabs = remember {
                            mutableStateListOf(
                                DemoTabItem(1, "标签 1"),
                                DemoTabItem(2, "标签 2"),
                            )
                        }
                        val dynamicContents = remember { mutableStateMapOf<Int, String>() }
                        val dynamicTitles = dynamicTabs.map { it.title }

                        NativeTabs(
                            items = dynamicTitles,
                            selectedIndex = dynamicIndex.coerceIn(0, (dynamicTitles.lastIndex).coerceAtLeast(0)),
                            onSelectedChange = { dynamicIndex = it },
                            type = NativeTabsType.Card,
                            autoScrollToSelected = true,
                            autoScrollToEndOnAdd = true,
                            addable = true,
                            onAdd = {
                                val id = dynamicSeed
                                dynamicSeed += 1
                                dynamicTabs.add(DemoTabItem(id, "标签 " + id))
                                dynamicContents[id] = ""
                                dynamicIndex = dynamicTabs.lastIndex
                            },
                            closable = dynamicTabs.size > 1,
                            onClose = { closeIndex ->
                                if (closeIndex !in dynamicTabs.indices || dynamicTabs.size <= 1) return@NativeTabs
                                val removed = dynamicTabs.removeAt(closeIndex)
                                dynamicContents.remove(removed.id)
                                dynamicIndex = dynamicIndex.coerceAtMost(dynamicTabs.lastIndex).coerceAtLeast(0)
                            },
                        )

                        val activeTab = dynamicTabs.getOrNull(dynamicIndex)
                        if (activeTab != null) {
                            NativeTextField(
                                value = dynamicContents[activeTab.id].orEmpty(),
                                onValueChange = { dynamicContents[activeTab.id] = it },
                                placeholder = "编辑当前标签内容",
                                clearable = true,
                            )
                        )
                    """.trimIndent() },
                ) {
                    val dynamicTitles = dynamicTabs.map { it.title }
                    NativeTabs(
                        items = dynamicTitles,
                        selectedIndex = dynamicIndex.coerceIn(0, (dynamicTitles.lastIndex).coerceAtLeast(0)),
                        onSelectedChange = { dynamicIndex = it },
                        type = NativeTabsType.Card,
                        autoScrollToSelected = true,
                        autoScrollToEndOnAdd = true,
                        addable = true,
                        onAdd = {
                            val id = dynamicSeed
                            dynamicSeed += 1
                            dynamicTabs.add(DemoTabItem(id, "标签 $id"))
                            dynamicContents[id] = ""
                            dynamicIndex = dynamicTabs.lastIndex
                        },
                        closable = dynamicTabs.size > 1,
                        onClose = { closeIndex ->
                            if (closeIndex !in dynamicTabs.indices || dynamicTabs.size <= 1) return@NativeTabs
                            val removed = dynamicTabs.removeAt(closeIndex)
                            dynamicContents.remove(removed.id)
                            dynamicIndex = dynamicIndex.coerceAtMost(dynamicTabs.lastIndex).coerceAtLeast(0)
                        },
                    )
                    val activeTab = dynamicTabs.getOrNull(dynamicIndex)
                    if (activeTab != null) {
                        NativeTextField(
                            value = dynamicContents[activeTab.id].orEmpty(),
                            onValueChange = { dynamicContents[activeTab.id] = it },
                            placeholder = "编辑 ${activeTab.title} 的内容",
                            modifier = Modifier.padding(top = 8.dp),
                            clearable = true,
                        )
                        DocTabsPanel(
                            title = activeTab.title,
                            desc = dynamicContents[activeTab.id].orEmpty().ifBlank { "当前标签暂无内容。" },
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "不使用面板",
                    description = "仅渲染标签，不渲染内容面板。",
                    code = { """
                        NativeTabs(
                            items = dayItems,
                            selectedIndex = noPaneIndex,
                            onSelectedChange = { noPaneIndex = it }
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = dayItems,
                        selectedIndex = noPaneIndex,
                        onSelectedChange = { noPaneIndex = it },
                    )
                },
                DocDemoCardSpec(
                    title = "Too Simple 登录注册",
                    description = "对齐 Naive UI 文档风格：卡片容器、表单行、Line 标签切换与内容留白。",
                    code = { """
                        var authIndex by remember { mutableIntStateOf(0) }
                        var loginUser by remember { mutableStateOf("") }
                        var loginPwd by remember { mutableStateOf("") }
                        var regUser by remember { mutableStateOf("") }
                        var regPwd by remember { mutableStateOf("") }
                        var regConfirm by remember { mutableStateOf("") }
                        val authItems = listOf("登录", "注册")

                        NativeTabs(
                            items = authItems,
                            selectedIndex = authIndex,
                            onSelectedChange = { authIndex = it },
                            type = NativeTabsType.Line,
                        )
                        NativeTabsContent(
                            items = authItems,
                            selectedIndex = authIndex,
                            panePadding = 4.dp,
                        ) { index, _ ->
                            if (index == 0) {
                                AuthFormItem(label = "用户名", value = loginUser, onValueChange = { loginUser = it })
                                AuthFormItem(label = "密码", value = loginPwd, onValueChange = { loginPwd = it }, password = true)
                                NativeButton(text = "登录", tone = NativeButtonTone.Primary, block = true, onClick = {})
                            } else {
                                AuthFormItem(label = "用户名", value = regUser, onValueChange = { regUser = it })
                                AuthFormItem(label = "密码", value = regPwd, onValueChange = { regPwd = it }, password = true)
                                AuthFormItem(label = "重复密码", value = regConfirm, onValueChange = { regConfirm = it }, password = true)
                                NativeButton(text = "注册", tone = NativeButtonTone.Primary, block = true, onClick = {})
                            }
                        }
                    """.trimIndent() },
                ) {
                    val authItems = listOf("登录", "注册")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.cardAlt, RoundedCornerShape(NativeThemeDefaults.metrics.radiusLarge))
                            .border(1.dp, palette.border, RoundedCornerShape(NativeThemeDefaults.metrics.radiusLarge))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NativeTabs(
                            items = authItems,
                            selectedIndex = authIndex,
                            onSelectedChange = { authIndex = it },
                            type = NativeTabsType.Line,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        NativeTabsContent(
                            items = authItems,
                            selectedIndex = authIndex,
                            panePadding = 4.dp,
                        ) { index, _ ->
                            if (index == 0) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuthFormItem(
                                        label = "用户名",
                                        value = loginUser,
                                        onValueChange = { loginUser = it },
                                    )
                                    AuthFormItem(
                                        label = "密码",
                                        value = loginPwd,
                                        onValueChange = { loginPwd = it },
                                        password = true,
                                    )
                                    NativeButton(
                                        text = "登录",
                                        tone = NativeButtonTone.Primary,
                                        level = NativeButtonLevel.Secondary,
                                        strong = true,
                                        block = true,
                                        onClick = {},
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    AuthFormItem(
                                        label = "用户名",
                                        value = regUser,
                                        onValueChange = { regUser = it },
                                    )
                                    AuthFormItem(
                                        label = "密码",
                                        value = regPwd,
                                        onValueChange = { regPwd = it },
                                        password = true,
                                    )
                                    AuthFormItem(
                                        label = "重复密码",
                                        value = regConfirm,
                                        onValueChange = { regConfirm = it },
                                        password = true,
                                    )
                                    NativeButton(
                                        text = "注册",
                                        tone = NativeButtonTone.Primary,
                                        level = NativeButtonLevel.Secondary,
                                        strong = true,
                                        block = true,
                                        onClick = {},
                                    )
                                }
                            }
                        }
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeTabs API",
        rows = listOf(
            DocApiRow("items", "List<String>", "-", "标签项"),
            DocApiRow("selectedIndex", "Int", "-", "当前选中索引"),
            DocApiRow("type", "NativeTabsType", "Line", "类型（Bar/Line/Segment/Card）"),
            DocApiRow("size", "NativeTabsSize", "Medium", "尺寸（Small/Medium/Large）"),
            DocApiRow("trigger", "NativeTabsTrigger", "Click", "触发方式（Click/Hover）"),
            DocApiRow("disabledIndices", "Set<Int>", "emptySet()", "禁用索引集合"),
            DocApiRow("fullWidth", "Boolean", "false", "标签是否等宽铺满"),
            DocApiRow("beforeChange", "((Int, Int) -> Boolean)?", "null", "切换前回调，返回 false 阻止切换"),
            DocApiRow("indicatorVersion", "Int", "0", "手动更新指示条版本号"),
            DocApiRow("addable", "Boolean", "false", "显示新增按钮"),
            DocApiRow("onAdd", "(() -> Unit)?", "null", "新增按钮回调"),
            DocApiRow("closable", "Boolean", "false", "显示关闭按钮"),
            DocApiRow("onClose", "((Int) -> Unit)?", "null", "关闭标签回调"),
            DocApiRow("autoScrollToSelected", "Boolean", "false", "Card 类型下选中项变化时，自动滚动到选中标签"),
            DocApiRow("autoScrollToEndOnAdd", "Boolean", "false", "Card 类型下标签数量增加时，自动滚动到最右侧最新标签"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onSelectedChange", "(Int) -> Unit", "-", "切换回调"),
        ),
    )

    DocApiSection(
        title = "NativeTabsContent API",
        rows = listOf(
            DocApiRow("items", "List<String>", "-", "内容列表"),
            DocApiRow("selectedIndex", "Int", "-", "当前选中索引"),
            DocApiRow("displayDirective", "NativeTabsDisplayDirective", "If", "全局展示指令（If/Show/ShowLazy）"),
            DocApiRow("directiveForIndex", "((Int) -> NativeTabsDisplayDirective)?", "null", "每个 pane 的展示指令（优先于 displayDirective）"),
            DocApiRow("panePadding", "Dp", "0.dp", "面板内边距，可用于登录/注册等内容间隔"),
            DocApiRow("content", "@Composable (Int, String) -> Unit", "-", "内容渲染函数"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
    )

    DocSummarySection(
        summary = "Tabs 页面已覆盖从基础切换到复杂业务容器的主要能力，示例以真实交互路径组织。",
        highlights = listOf(
            "Card、Segment、触发方式、展示指令、切换前回调均提供单独演示。",
            "动态增删标签支持自动滚动到选中项与最新项，便于多页签场景。",
            "NativeTabs 与 NativeTabsContent 的 API 已按职责拆分，文档映射清晰。",
        ),
    )
}

@Composable
private fun DirectiveStatePane(
    mode: String,
    value: String,
    onValueChange: (String) -> Unit,
    note: String,
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = "在 $mode 面板输入后切换观察",
        clearable = true,
    )
    Text(
        text = note,
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 12.sp,
        modifier = Modifier.padding(top = 4.dp),
    )
    DocTabsPanel(
        title = "$mode 模式",
        desc = if (value.isBlank()) "输入后切换页签观察状态变化。" else "当前输入：$value",
    )
}

@Composable
private fun AuthFormItem(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    password: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
        NativeTextField(
            value = value,
            onValueChange = onValueChange,
            type = if (password) NativeInputType.Password else NativeInputType.Text,
        )
    }
}
