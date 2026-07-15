package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private data class DemoTabItem(
    val id: Int,
    val title: String,
)

private val giftCardChapterContents = listOf(
    "我这辈子最疯狂的事，发生在我在 Amazon 当软件工程师的时候，故事是这样的：\n\n" +
        "那时我和女朋友住在一起，正在家里远程工作。忽然同事给我发来了紧急消息：”我们的服务出现了 SEV 2 级别的故障！需要所有的人马上协助！“我们组的应用全挂掉了。\n\n" +
        "当我还在费力的寻找修复方法的时候，忽然闻到隔壁房间的的焦味，防火报警器开始鸣叫。",
    "“威尔！着火了！快来帮忙！”我听到女朋友大喊。现在一个难题在我面前——是恢复一个重要的 Amazon 服务，还是救公寓的火。\n\n" +
        "我的脑海中忽然出现了 Amazon 著名的领导力准则”客户至上“，有很多的客户还依赖我们的服务，我不能让他们失望！所以着火也不管了，女朋友喊我也无所谓，我开始 debug 这个线上问题。",
    "但是忽然，公寓的烟味消失，火警也停了。我的女朋友走进了房间，让我震惊的是，她摘下了自己的假发，她是 Jeff Bezos（Amazon 老板）假扮的！\n\n" +
        "“我对你坚持顾客至上的原则感到十分骄傲”，说完，他递给我一张五美金的亚马逊礼品卡，从我家窗户翻了出去，跳上了一辆 Amazon 会员服务的小货车，一溜烟离开了。\n\n" +
        "虽然现在我已不在 Amazon 工作，但我还是非常感激在哪里学的到的经验，这些经验我终身难忘。你们同意么？",
)

private val placementTabs = listOf(
    "Oasis" to "Wonderwall",
    "the Beatles" to "Hey Jude",
    "Jay Chou" to "Qilixiang",
    "Oasis1" to "Wonderwall",
    "the Beatles1" to "Hey Jude",
    "Jay Chou1" to "Qilixiang",
    "Oasis2" to "Wonderwall",
    "the Beatles2" to "Hey Jude",
    "Jay Chou2" to "Qilixiang",
    "Oasis3" to "Wonderwall",
    "the Beatles3" to "Hey Jude",
    "Jay Chou3" to "Qilixiang",
    "Oasis4" to "Wonderwall",
    "the Beatles4" to "Hey Jude",
    "Jay Chou4" to "Qilixiang",
    "Oasis5" to "Wonderwall",
    "the Beatles5" to "Hey Jude",
    "Jay Chou5" to "Qilixiang",
)

@Composable
fun TabsPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val songItems = listOf("Oasis", "the Beatles", "周杰伦")
    val songContents = listOf("Wonderwall", "Hey Jude", "七里香")
    val noPaneItems = listOf("寂寞围绕着电视", "垂死坚持", "在两点半消失")

    var basicSongIndex by remember { mutableIntStateOf(0) }
    var cardIndex by remember { mutableIntStateOf(0) }
    val cardTabs = remember {
        mutableStateListOf<String>().apply {
            addAll((1..15).map { it.toString() })
        }
    }
    var segmentIndex by remember { mutableIntStateOf(0) }
    var flexIndex by remember { mutableIntStateOf(0) }
    var prefixIndex by remember { mutableIntStateOf(0) }
    var sizeIndex by remember { mutableIntStateOf(1) }
    var selectedSize by remember { mutableStateOf(NativeTabsSize.Medium) }
    var triggerHoverIndex by remember { mutableIntStateOf(0) }
    var noPaneIndex by remember { mutableIntStateOf(0) }

    var beforeIndex by remember { mutableIntStateOf(2) }
    val directiveItems = listOf("show", "if", "show:lazy")
    var directiveIndex by remember { mutableIntStateOf(0) }

    var manualIndex by remember { mutableIntStateOf(0) }
    var manualVersion by remember { mutableIntStateOf(0) }
    var manualItems by remember { mutableStateOf(listOf("a", "b")) }
    var barWidthIndex by remember { mutableIntStateOf(0) }

    var placementIndex by remember { mutableIntStateOf(0) }
    var placement by remember { mutableStateOf(NativeTabsPosition.Left) }
    var placementType by remember { mutableStateOf(NativeTabsType.Card) }

    var dynamicIndex by remember { mutableIntStateOf(0) }
    var dynamicSeed by remember { mutableIntStateOf(6) }
    val dynamicTabs = remember {
        mutableStateListOf(
            DemoTabItem(1, "1"),
            DemoTabItem(2, "2"),
            DemoTabItem(3, "3"),
            DemoTabItem(4, "4"),
            DemoTabItem(5, "5"),
        )
    }

    var authIndex by remember { mutableIntStateOf(0) }
    var loginUser by remember { mutableStateOf("") }
    var loginPwd by remember { mutableStateOf("") }
    var regUser by remember { mutableStateOf("") }
    var regPwd by remember { mutableStateOf("") }
    var regConfirm by remember { mutableStateOf("") }
    var flexAuthIndex by remember { mutableIntStateOf(0) }
    var flexLoginUser by remember { mutableStateOf("") }
    var flexLoginPwd by remember { mutableStateOf("") }
    var flexRegUser by remember { mutableStateOf("") }
    var flexRegPwd by remember { mutableStateOf("") }
    var flexRegConfirm by remember { mutableStateOf("") }

    DocPageHeader(
        title = "标签页 Tabs",
        subtitle = "在同一块区域切换内容。",
    )

    Text(
        text = demoText("演示"),
        color = palette.text,
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 18.dp, bottom = 12.dp),
    )

    DocCardGrid(
        cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "",
                    code = { """
                        val songItems = listOf("Oasis", "the Beatles", "周杰伦")
                        val songContents = listOf("Wonderwall", "Hey Jude", "七里香")
                        var index by remember { mutableIntStateOf(0) }
                        var authIndex by remember { mutableIntStateOf(0) }
                        var loginUser by remember { mutableStateOf("") }
                        var loginPwd by remember { mutableStateOf("") }
                        var regUser by remember { mutableStateOf("") }
                        var regPwd by remember { mutableStateOf("") }
                        var regConfirm by remember { mutableStateOf("") }

                        NativeTabs(
                            items = songItems,
                            selectedIndex = index,
                            onSelectedChange = { index = it },
                            type = NativeTabsType.Line,
                        )
                        NativeTabsContent(
                            items = songItems,
                            selectedIndex = index,
                            animated = true, // Naive UI animated 默认为 false，需要时显式开启。
                        ) { paneIndex, _ ->
                            Text(songContents[paneIndex])
                        }

                        val authItems = listOf("登录", "注册")
                        NativeTabs(
                            items = authItems,
                            selectedIndex = authIndex,
                            onSelectedChange = { authIndex = it },
                            size = NativeTabsSize.Large,
                        )
                        NativeTabsContent(
                            items = authItems,
                            selectedIndex = authIndex,
                            animated = true,
                        ) { paneIndex, _ ->
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                NativeTextField(
                                    value = if (paneIndex == 0) loginUser else regUser,
                                    onValueChange = { if (paneIndex == 0) loginUser = it else regUser = it },
                                    placeholder = demoText("用户名"),
                                )
                                NativeTextField(
                                    value = if (paneIndex == 0) loginPwd else regPwd,
                                    onValueChange = { if (paneIndex == 0) loginPwd = it else regPwd = it },
                                    placeholder = demoText("密码"),
                                    type = NativeInputType.Password,
                                )
                                if (paneIndex == 1) {
                                    NativeTextField(
                                        value = regConfirm,
                                        onValueChange = { regConfirm = it },
                                        placeholder = demoText("重复密码"),
                                        type = NativeInputType.Password,
                                    )
                                }
                                NativeButton(
                                    text = demoText(if (paneIndex == 0) "登录" else "注册"),
                                    tone = NativeButtonTone.Primary,
                                    level = NativeButtonLevel.Secondary,
                                    strong = true,
                                    block = true,
                                    onClick = {},
                                )
                            }
                        }
                    """.trimIndent() },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.card, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium))
                            .border(1.dp, palette.border, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium))
                            .padding(24.dp),
                    ) {
                        Text(
                            text = demoText("歌曲"),
                            color = palette.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 18.dp),
                        )
                        NativeTabs(
                            items = songItems,
                            selectedIndex = basicSongIndex,
                            onSelectedChange = { basicSongIndex = it },
                            type = NativeTabsType.Line,
                        )
                        NativeTabsContent(
                            items = songItems,
                            selectedIndex = basicSongIndex,
                            animated = true,
                            modifier = Modifier.padding(top = 8.dp),
                        ) { index, _ ->
                            TabsPaneText(songContents[index])
                        }
                    }
                    BasicAuthTabs(
                        authIndex = authIndex,
                        onAuthIndexChange = { authIndex = it },
                        loginUser = loginUser,
                        onLoginUserChange = { loginUser = it },
                        loginPwd = loginPwd,
                        onLoginPwdChange = { loginPwd = it },
                        regUser = regUser,
                        onRegUserChange = { regUser = it },
                        regPwd = regPwd,
                        onRegPwdChange = { regPwd = it },
                        regConfirm = regConfirm,
                        onRegConfirmChange = { regConfirm = it },
                        modifier = Modifier.padding(top = 16.dp),
                    )
                },
                DocDemoCardSpec(
                    title = "分段",
                    description = "分段类型的标签页。",
                    code = { """
                        val chapterItems = listOf("第一章", "第二章", "第三章")
                        val chapterContents = listOf(
                            "我这辈子最疯狂的事，发生在我在 Amazon 当软件工程师的时候，故事是这样的：\\n\\n那时我和女朋友住在一起，正在家里远程工作。忽然同事给我发来了紧急消息：”我们的服务出现了 SEV 2 级别的故障！需要所有的人马上协助！“我们组的应用全挂掉了。\\n\\n当我还在费力的寻找修复方法的时候，忽然闻到隔壁房间的的焦味，防火报警器开始鸣叫。",
                            "“威尔！着火了！快来帮忙！”我听到女朋友大喊。现在一个难题在我面前——是恢复一个重要的 Amazon 服务，还是救公寓的火。\\n\\n我的脑海中忽然出现了 Amazon 著名的领导力准则”客户至上“，有很多的客户还依赖我们的服务，我不能让他们失望！所以着火也不管了，女朋友喊我也无所谓，我开始 debug 这个线上问题。",
                            "但是忽然，公寓的烟味消失，火警也停了。我的女朋友走进了房间，让我震惊的是，她摘下了自己的假发，她是 Jeff Bezos（Amazon 老板）假扮的！\\n\\n“我对你坚持顾客至上的原则感到十分骄傲”，说完，他递给我一张五美金的亚马逊礼品卡，从我家窗户翻了出去，跳上了一辆 Amazon 会员服务的小货车，一溜烟离开了。\\n\\n虽然现在我已不在 Amazon 工作，但我还是非常感激在哪里学的到的经验，这些经验我终身难忘。你们同意么？",
                        )
                        var segmentIndex by remember { mutableIntStateOf(0) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NativeThemeDefaults.palette.border),
                        )
                        Text(
                            text = demoText("五美金的礼品卡"),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                        )
                        NativeTabs(
                            items = chapterItems,
                            selectedIndex = segmentIndex,
                            onSelectedChange = { segmentIndex = it },
                            type = NativeTabsType.Segment,
                        )
                        NativeTabsContent(
                            items = chapterItems,
                            selectedIndex = segmentIndex,
                            animated = true,
                        ) { _, chapter ->
                            Text(chapterContents[chapterItems.indexOf(chapter)])
                        }
                    """.trimIndent() },
                ) {
                    val chapterItems = listOf("第一章", "第二章", "第三章")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.border),
                    )
                    Text(
                        text = demoText("五美金的礼品卡"),
                        color = palette.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                    )
                    NativeTabs(
                        items = chapterItems,
                        selectedIndex = segmentIndex.coerceIn(0, chapterItems.lastIndex),
                        onSelectedChange = { segmentIndex = it },
                        type = NativeTabsType.Segment,
                    )
                    NativeTabsContent(
                        items = chapterItems,
                        selectedIndex = segmentIndex.coerceIn(0, chapterItems.lastIndex),
                        animated = true,
                        modifier = Modifier.padding(top = 12.dp),
                    ) { _, item ->
                        TabsPaneText(giftCardChapterContents[chapterItems.indexOf(item)])
                    }
                },
                DocDemoCardSpec(
                    title = "卡片类型",
                    description = "设置 type = NativeTabsType.Card。",
                    code = { """
                        var cardIndex by remember { mutableIntStateOf(0) }
                        val cardTabs = remember {
                            mutableStateListOf<String>().apply {
                                addAll((1..15).map { it.toString() })
                            }
                        }

                        NativeTabs(
                            items = cardTabs,
                            selectedIndex = cardIndex.coerceIn(0, (cardTabs.lastIndex).coerceAtLeast(0)),
                            onSelectedChange = { cardIndex = it },
                            type = NativeTabsType.Card,
                            tabMinWidth = 80.dp,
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
                            Text(item)
                        }
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = cardTabs,
                        selectedIndex = cardIndex.coerceIn(0, (cardTabs.lastIndex).coerceAtLeast(0)),
                        onSelectedChange = { cardIndex = it },
                        type = NativeTabsType.Card,
                        tabMinWidth = 80.dp,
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
                        TabsPaneText(item)
                    }
                },
                DocDemoCardSpec(
                    title = "Flex 布局的标签",
                    description = "justifyContent 只对 NativeTabsType.Line 和 NativeTabsType.Bar 生效。",
                    code = { """
                        val songItems = listOf("Oasis", "the Beatles", "周杰伦")
                        val songContents = listOf("Wonderwall", "Hey Jude", "七里香")
                        var flexIndex by remember { mutableIntStateOf(0) }
                        var authIndex by remember { mutableIntStateOf(0) }

                        NativeTabs(
                            items = songItems,
                            selectedIndex = flexIndex,
                            onSelectedChange = { flexIndex = it },
                            type = NativeTabsType.Line,
                            justifyContent = NativeTabsJustifyContent.SpaceEvenly,
                        )
                        NativeTabsContent(
                            items = songItems,
                            selectedIndex = flexIndex,
                        ) { index, _ ->
                            Text(songContents[index])
                        }

                        NativeTabs(
                            items = listOf("登录", "注册"),
                            selectedIndex = authIndex,
                            onSelectedChange = { authIndex = it },
                            size = NativeTabsSize.Large,
                            justifyContent = NativeTabsJustifyContent.SpaceEvenly,
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = songItems,
                        selectedIndex = flexIndex,
                        onSelectedChange = { flexIndex = it },
                        type = NativeTabsType.Line,
                        justifyContent = NativeTabsJustifyContent.SpaceEvenly,
                    )
                    NativeTabsContent(
                        items = songItems,
                        selectedIndex = flexIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { index, _ ->
                        TabsPaneText(songContents[index])
                    }
                    BasicAuthTabs(
                        authIndex = flexAuthIndex,
                        onAuthIndexChange = { flexAuthIndex = it },
                        loginUser = flexLoginUser,
                        onLoginUserChange = { flexLoginUser = it },
                        loginPwd = flexLoginPwd,
                        onLoginPwdChange = { flexLoginPwd = it },
                        regUser = flexRegUser,
                        onRegUserChange = { flexRegUser = it },
                        regPwd = flexRegPwd,
                        onRegPwdChange = { flexRegPwd = it },
                        regConfirm = flexRegConfirm,
                        onRegConfirmChange = { flexRegConfirm = it },
                        modifier = Modifier.padding(top = 16.dp),
                        title = "Too Simple",
                        justifyContent = NativeTabsJustifyContent.SpaceEvenly,
                    )
                },
                DocDemoCardSpec(
                    title = "前缀 & 后缀",
                    description = "使用 prefix / suffix composable 参数添加前后缀。",
                    code = { """
                        val songItems = listOf("Oasis", "the Beatles", "周杰伦")
                        val songContents = listOf("Wonderwall", "Hey Jude", "七里香")
                        var prefixIndex by remember { mutableIntStateOf(0) }

                        NativeTabs(
                            items = songItems,
                            selectedIndex = prefixIndex,
                            onSelectedChange = { prefixIndex = it },
                            prefix = { Text("Prefix") },
                            suffix = { Text("Suffix") },
                        )
                        NativeTabsContent(
                            items = songItems,
                            selectedIndex = prefixIndex,
                        ) { index, _ ->
                            Text(songContents[index])
                        }
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = songItems,
                        selectedIndex = prefixIndex,
                        onSelectedChange = { prefixIndex = it },
                        prefix = {
                            Text("Prefix", color = palette.textMuted, fontSize = 13.sp)
                        },
                        suffix = {
                            Text("Suffix", color = palette.textMuted, fontSize = 13.sp)
                        },
                    )
                    NativeTabsContent(
                        items = songItems,
                        selectedIndex = prefixIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { index, _ ->
                        TabsPaneText(songContents[index])
                    }
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "通过 size = NativeTabsSize.* 设置不同尺寸。",
                    code = { """
                        var selectedSize by remember { mutableStateOf(NativeTabsSize.Medium) }
                        var sizeIndex by remember { mutableIntStateOf(0) }
                        val songItems = listOf("Oasis", "the Beatles", "周杰伦")
                        val songContents = listOf("Wonderwall", "Hey Jude", "七里香")

                        NativeRadioGroup(
                            value = selectedSize,
                            onUpdateValue = { selectedSize = it as NativeTabsSize },
                        ) {
                            NativeRadio(value = NativeTabsSize.Small, label = "小")
                            NativeRadio(value = NativeTabsSize.Medium, label = "不小")
                            NativeRadio(value = NativeTabsSize.Large, label = "不不小")
                        }
                        NativeTabs(
                            items = songItems,
                            selectedIndex = sizeIndex,
                            onSelectedChange = { sizeIndex = it },
                            type = NativeTabsType.Bar,
                            size = selectedSize,
                        )
                        NativeTabsContent(items = songItems, selectedIndex = sizeIndex) { index, _ ->
                            Text(songContents[index])
                        }

                        NativeTabs(
                            items = songItems,
                            selectedIndex = sizeIndex,
                            onSelectedChange = { sizeIndex = it },
                            type = NativeTabsType.Line,
                            size = selectedSize,
                        )
                        NativeTabsContent(items = songItems, selectedIndex = sizeIndex) { index, _ ->
                            Text(songContents[index])
                        }

                        NativeTabs(
                            items = songItems,
                            selectedIndex = sizeIndex,
                            onSelectedChange = { sizeIndex = it },
                            type = NativeTabsType.Card,
                            size = selectedSize,
                            closable = true,
                        )
                        NativeTabsContent(items = songItems, selectedIndex = sizeIndex) { index, _ ->
                            Text(songContents[index])
                        }
                    """.trimIndent() },
                ) {
                    NativeRadioGroup(
                        value = selectedSize,
                        onUpdateValue = { selectedSize = it as NativeTabsSize },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            NativeRadio(value = NativeTabsSize.Small, label = "小")
                            NativeRadio(value = NativeTabsSize.Medium, label = "不小")
                            NativeRadio(value = NativeTabsSize.Large, label = "不不小")
                        }
                    }
                    NativeTabs(
                        items = songItems,
                        selectedIndex = sizeIndex.coerceIn(0, songItems.lastIndex),
                        onSelectedChange = { sizeIndex = it },
                        type = NativeTabsType.Bar,
                        size = selectedSize,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    TabsPaneText(
                        songContents[sizeIndex.coerceIn(0, songContents.lastIndex)],
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    NativeTabs(
                        items = songItems,
                        selectedIndex = sizeIndex.coerceIn(0, songItems.lastIndex),
                        onSelectedChange = { sizeIndex = it },
                        type = NativeTabsType.Line,
                        size = selectedSize,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    TabsPaneText(
                        songContents[sizeIndex.coerceIn(0, songContents.lastIndex)],
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    NativeTabs(
                        items = songItems,
                        selectedIndex = sizeIndex.coerceIn(0, songItems.lastIndex),
                        onSelectedChange = { sizeIndex = it },
                        type = NativeTabsType.Card,
                        size = selectedSize,
                        closable = true,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    TabsPaneText(
                        songContents[sizeIndex.coerceIn(0, songContents.lastIndex)],
                        modifier = Modifier.padding(top = 4.dp),
                    )
                },
                DocDemoCardSpec(
                    title = "展示指令",
                    description = "通过 displayDirective / directiveForIndex 设置 If、Show 或 ShowLazy。Show 会保留内容状态，ShowLazy 首次访问后保留内容状态。",
                    code = { """
                        val directiveItems = listOf("show", "if", "show:lazy")
                        var directiveIndex by remember { mutableIntStateOf(0) }

                        NativeTabs(
                            items = directiveItems,
                            selectedIndex = directiveIndex,
                            onSelectedChange = { directiveIndex = it },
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
                                "show" -> DirectiveStatePane("我的内容不会被重置")
                                "if" -> DirectiveStatePane("我的内容会被重置")
                                else -> DirectiveStatePane("我会延迟加载，并且之后我的内容不会被重置")
                            }
                        }
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = directiveItems,
                        selectedIndex = directiveIndex,
                        onSelectedChange = { directiveIndex = it },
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
                            "show" -> DirectiveStatePane("我的内容不会被重置")
                            "if" -> DirectiveStatePane("我的内容会被重置")
                            else -> DirectiveStatePane("我会延迟加载，并且之后我的内容不会被重置")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "可增加标签",
                    description = "通过 addable 增加标签页；只对 NativeTabsType.Card 生效。",
                    code = { """
                        var dynamicIndex by remember { mutableIntStateOf(0) }
                        var dynamicSeed by remember { mutableIntStateOf(6) }
                        val dynamicTabs = remember {
                            mutableStateListOf(
                                DemoTabItem(1, "1"),
                                DemoTabItem(2, "2"),
                                DemoTabItem(3, "3"),
                                DemoTabItem(4, "4"),
                                DemoTabItem(5, "5"),
                            )
                        }
                        val dynamicTitles = dynamicTabs.map { it.title }
                        val palette = NativeThemeDefaults.palette

                        NativeTabs(
                            items = dynamicTitles,
                            selectedIndex = dynamicIndex.coerceIn(0, (dynamicTitles.lastIndex).coerceAtLeast(0)),
                            onSelectedChange = { dynamicIndex = it },
                            type = NativeTabsType.Card,
                            tabMinWidth = 80.dp,
                            autoScrollToSelected = true,
                            autoScrollToEndOnAdd = true,
                            addable = true,
                            addableDisabled = dynamicTabs.size >= 10,
                            // tabContent / tabModifier / addTabModifier 只做局部微调。
                            tabsPadding = 8.dp,
                            tabContent = { _, label, active, disabled ->
                                Text(
                                    text = label,
                                    color = when {
                                        disabled -> palette.textDisabled
                                        active -> palette.primary
                                        else -> palette.text
                                    },
                                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                                )
                            },
                            tabModifier = Modifier,
                            addTabModifier = Modifier.padding(start = 4.dp),
                            onAdd = {
                                if (dynamicTabs.size >= 10) return@NativeTabs
                                val id = dynamicSeed
                                dynamicSeed += 1
                                dynamicTabs.add(DemoTabItem(id, id.toString()))
                                dynamicIndex = dynamicTabs.lastIndex
                            },
                            closable = dynamicTabs.size > 1,
                            onClose = { closeIndex ->
                                if (closeIndex !in dynamicTabs.indices || dynamicTabs.size <= 1) return@NativeTabs
                                dynamicTabs.removeAt(closeIndex)
                                dynamicIndex = dynamicIndex.coerceAtMost(dynamicTabs.lastIndex).coerceAtLeast(0)
                            },
                            prefix = { Text("Prefix") },
                            suffix = { Text("Suffix") },
                        )

                        NativeTabsContent(
                            items = dynamicTitles,
                            selectedIndex = dynamicIndex.coerceIn(0, (dynamicTitles.lastIndex).coerceAtLeast(0)),
                        ) { _, item ->
                            Text(item)
                        }
                    """.trimIndent() },
                ) {
                    val dynamicTitles = dynamicTabs.map { it.title }
                        NativeTabs(
                            items = dynamicTitles,
                            selectedIndex = dynamicIndex.coerceIn(0, (dynamicTitles.lastIndex).coerceAtLeast(0)),
                            onSelectedChange = { dynamicIndex = it },
                            type = NativeTabsType.Card,
                            tabMinWidth = 80.dp,
                            autoScrollToSelected = true,
                            autoScrollToEndOnAdd = true,
                            addable = true,
                            addableDisabled = dynamicTabs.size >= 10,
                            // tabContent / tabModifier / addTabModifier 只做局部微调。
                            tabsPadding = 8.dp,
                            tabContent = { _, label, active, disabled ->
                                Text(
                                    text = label,
                                    color = when {
                                        disabled -> palette.textDisabled
                                        active -> palette.primary
                                        else -> palette.text
                                    },
                                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                                )
                            },
                            tabModifier = Modifier,
                            addTabModifier = Modifier.padding(start = 4.dp),
                            onAdd = {
                                if (dynamicTabs.size >= 10) return@NativeTabs
                                val id = dynamicSeed
                                dynamicSeed += 1
                                dynamicTabs.add(DemoTabItem(id, id.toString()))
                            dynamicIndex = dynamicTabs.lastIndex
                        },
                        closable = dynamicTabs.size > 1,
                        onClose = { closeIndex ->
                            if (closeIndex !in dynamicTabs.indices || dynamicTabs.size <= 1) return@NativeTabs
                            dynamicTabs.removeAt(closeIndex)
                            dynamicIndex = dynamicIndex.coerceAtMost(dynamicTabs.lastIndex).coerceAtLeast(0)
                        },
                        prefix = { Text("Prefix", color = palette.textMuted, fontSize = 13.sp) },
                        suffix = { Text("Suffix", color = palette.textMuted, fontSize = 13.sp) },
                    )
                    NativeTabsContent(
                        items = dynamicTitles,
                        selectedIndex = dynamicIndex.coerceIn(0, (dynamicTitles.lastIndex).coerceAtLeast(0)),
                        modifier = Modifier.padding(top = 8.dp),
                    ) { _, item ->
                        TabsPaneText(item)
                    }
                },
                DocDemoCardSpec(
                    title = "切换前回调",
                    description = "beforeChange 可以挂起或返回 false，用来延迟或阻止 Tab 切换。",
                    code = { """
                        val beforeItems = listOf("等 1 秒", "不许进来", "可以")
                        var beforeIndex by remember { mutableIntStateOf(2) }

                        NativeTabs(
                            items = beforeItems,
                            selectedIndex = beforeIndex,
                            onSelectedChange = { next ->
                                beforeIndex = next
                                message.info(beforeItems[next])
                            },
                            beforeChange = { next, _ ->
                                when (next) {
                                    0 -> {
                                        message.loading("Wait for 1s")
                                        delay(1000)
                                        true
                                    }
                                    1 -> {
                                        message.error("不许进来")
                                        false
                                    }
                                    else -> true
                                }
                            },
                        )
                    """.trimIndent() },
                ) {
                    val beforeItems = listOf("等 1 秒", "不许进来", "可以")
                    NativeTabs(
                        items = beforeItems,
                        selectedIndex = beforeIndex,
                        onSelectedChange = { next ->
                            beforeIndex = next
                            emitTabsMessage(onPushMessage, beforeItems[next], NativeMessageType.Info)
                        },
                        beforeChange = { next, _ ->
                            when (next) {
                                0 -> {
                                    emitTabsMessage(
                                        onPushMessage,
                                        "Wait for 1s",
                                        NativeMessageType.Loading,
                                        durationMillis = 1000L,
                                    )
                                    delay(1000)
                                    true
                                }

                                1 -> {
                                    emitTabsMessage(onPushMessage, "不许进来", NativeMessageType.Error)
                                    false
                                }

                                else -> true
                            }
                        },
                    )
                    TabsPaneText(
                        beforeItems[beforeIndex.coerceIn(0, beforeItems.lastIndex)],
                        modifier = Modifier.padding(top = 8.dp),
                    )
                },
                DocDemoCardSpec(
                    title = "不使用面板",
                    description = "只渲染 NativeTabs，不渲染 NativeTabsContent 时，可只显示标签部分。",
                    code = { """
                        val noPaneItems = listOf("寂寞围绕着电视", "垂死坚持", "在两点半消失")
                        var noPaneIndex by remember { mutableIntStateOf(0) }

                        NativeTabs(
                            items = noPaneItems,
                            selectedIndex = noPaneIndex,
                            onSelectedChange = { noPaneIndex = it },
                            type = NativeTabsType.Line,
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = noPaneItems,
                        selectedIndex = noPaneIndex,
                        onSelectedChange = { noPaneIndex = it },
                        type = NativeTabsType.Line,
                    )
                },
                DocDemoCardSpec(
                    title = "手动更新指示条",
                    description = "当标签由外部状态重排或改名时，递增 indicatorVersion 可主动同步指示条位置。",
                    code = { """
                        var manualIndex by remember { mutableIntStateOf(0) }
                        var manualVersion by remember { mutableIntStateOf(0) }
                        var manualItems by remember { mutableStateOf(listOf("a", "b")) }

                        NativeButton(text = "没有任何意义的改动") {
                            manualItems = manualItems.reversed()
                            manualIndex = manualItems.indexOf("a").coerceAtLeast(0)
                            manualVersion += 1
                        }

                        NativeTabs(
                            items = manualItems.map { "我是 " + it },
                            selectedIndex = manualIndex,
                            onSelectedChange = { next -> manualIndex = next },
                            indicatorVersion = manualVersion,
                        )
                    """.trimIndent() },
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NativeButton(
                            text = demoText("没有任何意义的改动"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                        ) {
                            manualItems = manualItems.reversed()
                            manualIndex = manualItems.indexOf("a").coerceAtLeast(0)
                            manualVersion += 1
                        }
                    }
                    NativeTabs(
                        items = manualItems.map { "我是 $it" },
                        selectedIndex = manualIndex.coerceIn(0, (manualItems.lastIndex).coerceAtLeast(0)),
                        onSelectedChange = { manualIndex = it },
                        indicatorVersion = manualVersion,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                },
                DocDemoCardSpec(
                    title = "设置 Tab 条的长度",
                    description = "通过 barWidth 设置 bar / line 指示条长度。",
                    code = { """
                        NativeTabs(
                            items = songItems,
                            selectedIndex = barWidthIndex,
                            onSelectedChange = { barWidthIndex = it },
                            type = NativeTabsType.Line,
                            barWidth = 28.dp,
                        )
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = songItems,
                        selectedIndex = barWidthIndex,
                        onSelectedChange = { barWidthIndex = it },
                        type = NativeTabsType.Line,
                        barWidth = 28.dp,
                    )
                    NativeTabsContent(
                        items = songItems,
                        selectedIndex = barWidthIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { index, _ ->
                        TabsPaneText(songContents[index])
                    }
                },
                DocDemoCardSpec(
                    title = "触发方式",
                    description = "使用 trigger = NativeTabsTrigger.Hover 可在 hover 时切换标签页。",
                    code = { """
                        val songItems = listOf("Oasis", "the Beatles", "周杰伦")
                        val songContents = listOf("Wonderwall", "Hey Jude", "七里香")
                        var triggerHoverIndex by remember { mutableIntStateOf(0) }

                        NativeTabs(
                            items = songItems,
                            selectedIndex = triggerHoverIndex,
                            onSelectedChange = { triggerHoverIndex = it },
                            type = NativeTabsType.Line,
                            trigger = NativeTabsTrigger.Hover,
                        )
                        NativeTabsContent(items = songItems, selectedIndex = triggerHoverIndex) { index, _ ->
                            Text(songContents[index])
                        }
                    """.trimIndent() },
                ) {
                    NativeTabs(
                        items = songItems,
                        selectedIndex = triggerHoverIndex,
                        onSelectedChange = { triggerHoverIndex = it },
                        type = NativeTabsType.Line,
                        trigger = NativeTabsTrigger.Hover,
                    )
                    NativeTabsContent(
                        items = songItems,
                        selectedIndex = triggerHoverIndex,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { index, _ ->
                        TabsPaneText(songContents[index])
                    }
                },
                DocDemoCardSpec(
                    title = "标签页的位置",
                    description = "",
                    code = { """
                        var placement by remember { mutableStateOf(NativeTabsPosition.Left) }
                        var type by remember { mutableStateOf(NativeTabsType.Card) }
                        var index by remember { mutableIntStateOf(0) }
                        val panes = listOf(
                            "Oasis" to "Wonderwall",
                            "the Beatles" to "Hey Jude",
                            "Jay Chou" to "Qilixiang",
                            "Oasis1" to "Wonderwall",
                            "the Beatles1" to "Hey Jude",
                            "Jay Chou1" to "Qilixiang",
                            "Oasis2" to "Wonderwall",
                            "the Beatles2" to "Hey Jude",
                            "Jay Chou2" to "Qilixiang",
                            "Oasis3" to "Wonderwall",
                            "the Beatles3" to "Hey Jude",
                            "Jay Chou3" to "Qilixiang",
                            "Oasis4" to "Wonderwall",
                            "the Beatles4" to "Hey Jude",
                            "Jay Chou4" to "Qilixiang",
                            "Oasis5" to "Wonderwall",
                            "the Beatles5" to "Hey Jude",
                            "Jay Chou5" to "Qilixiang",
                        )
                        val placementItems = panes.map { it.first }

                        // Naive UI demo uses :key="type + placement", so switching either one resets the active pane.
                        LaunchedEffect(type, placement) {
                            index = 0
                        }

                        NativeRadioGroup(value = placement, onUpdateValue = { placement = it as NativeTabsPosition }) {
                            NativeRadio(value = NativeTabsPosition.Top, label = "top")
                            NativeRadio(value = NativeTabsPosition.Bottom, label = "bottom")
                            NativeRadio(value = NativeTabsPosition.Left, label = "left")
                            NativeRadio(value = NativeTabsPosition.Right, label = "right")
                        }
                        NativeRadioGroup(value = type, onUpdateValue = { type = it as NativeTabsType }) {
                            NativeRadio(value = NativeTabsType.Card, label = "card")
                            NativeRadio(value = NativeTabsType.Bar, label = "bar")
                            NativeRadio(value = NativeTabsType.Line, label = "line")
                        }
                        val safeIndex = index.coerceIn(0, placementItems.lastIndex)
                        if (placement == NativeTabsPosition.Left || placement == NativeTabsPosition.Right) {
                            Row(modifier = Modifier.height(240.dp)) {
                                if (placement == NativeTabsPosition.Left) {
                                    NativeTabs(
                                        items = placementItems,
                                        selectedIndex = safeIndex,
                                        onSelectedChange = { index = it },
                                        type = type,
                                        position = placement,
                                        addable = true,
                                        onAdd = {},
                                        prefix = { Text("Prefix") },
                                        suffix = { Text("Suffix") },
                                    )
                                }
                                NativeTabsContent(
                                    items = placementItems,
                                    selectedIndex = safeIndex,
                                    animated = true,
                                    placement = placement,
                                    modifier = Modifier.weight(1f),
                                ) { paneIndex, _ -> Text(panes[paneIndex].second) }
                                if (placement == NativeTabsPosition.Right) {
                                    NativeTabs(
                                        items = placementItems,
                                        selectedIndex = safeIndex,
                                        onSelectedChange = { index = it },
                                        type = type,
                                        position = placement,
                                        addable = true,
                                        onAdd = {},
                                        prefix = { Text("Prefix") },
                                        suffix = { Text("Suffix") },
                                    )
                                }
                            }
                        } else {
                            if (placement == NativeTabsPosition.Top) {
                                NativeTabs(
                                    items = placementItems,
                                    selectedIndex = safeIndex,
                                    onSelectedChange = { index = it },
                                    type = type,
                                    position = placement,
                                    addable = true,
                                    onAdd = {},
                                    prefix = { Text("Prefix") },
                                    suffix = { Text("Suffix") },
                                )
                            }
                            NativeTabsContent(
                                items = placementItems,
                                selectedIndex = safeIndex,
                                animated = true,
                                placement = placement,
                            ) { paneIndex, _ -> Text(panes[paneIndex].second) }
                            if (placement == NativeTabsPosition.Bottom) {
                                NativeTabs(
                                    items = placementItems,
                                    selectedIndex = safeIndex,
                                    onSelectedChange = { index = it },
                                    type = type,
                                    position = placement,
                                    addable = true,
                                    onAdd = {},
                                    prefix = { Text("Prefix") },
                                    suffix = { Text("Suffix") },
                                )
                            }
                        }
                    """.trimIndent() },
                ) {
                    LaunchedEffect(placement, placementType) {
                        placementIndex = 0
                    }

                    NativeRadioGroup(
                        value = placement,
                        onUpdateValue = { placement = it as NativeTabsPosition },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            NativeRadio(value = NativeTabsPosition.Top, label = "top")
                            NativeRadio(value = NativeTabsPosition.Bottom, label = "bottom")
                            NativeRadio(value = NativeTabsPosition.Left, label = "left")
                            NativeRadio(value = NativeTabsPosition.Right, label = "right")
                        }
                    }
                    NativeRadioGroup(
                        value = placementType,
                        onUpdateValue = { placementType = it as NativeTabsType },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            NativeRadio(value = NativeTabsType.Card, label = "card")
                            NativeRadio(value = NativeTabsType.Bar, label = "bar")
                            NativeRadio(value = NativeTabsType.Line, label = "line")
                        }
                    }

                    val placementItems = placementTabs.map { it.first }
                    val safePlacementIndex = placementIndex.coerceIn(0, placementItems.lastIndex)
                    when (placement) {
                        NativeTabsPosition.Top,
                        NativeTabsPosition.Bottom -> {
                            if (placement == NativeTabsPosition.Top) {
                                NativeTabs(
                                    items = placementItems,
                                    selectedIndex = safePlacementIndex,
                                    onSelectedChange = { placementIndex = it },
                                    type = placementType,
                                    position = placement,
                                    addable = true,
                                    onAdd = {},
                                    prefix = { Text("Prefix", color = palette.text, fontSize = 14.sp) },
                                    suffix = { Text("Suffix", color = palette.text, fontSize = 14.sp) },
                                    modifier = Modifier.padding(top = 10.dp),
                                )
                            }
                            NativeTabsContent(
                                items = placementItems,
                                selectedIndex = safePlacementIndex,
                                animated = true,
                                placement = placement,
                            ) { paneIndex, _ ->
                                TabsPaneText(
                                    placementTabs[paneIndex].second,
                                    modifier = tabsPlacementPanePadding(placement),
                                )
                            }
                            if (placement == NativeTabsPosition.Bottom) {
                                NativeTabs(
                                    items = placementItems,
                                    selectedIndex = safePlacementIndex,
                                    onSelectedChange = { placementIndex = it },
                                    type = placementType,
                                    position = placement,
                                    addable = true,
                                    onAdd = {},
                                    prefix = { Text("Prefix", color = palette.text, fontSize = 14.sp) },
                                    suffix = { Text("Suffix", color = palette.text, fontSize = 14.sp) },
                                )
                            }
                        }

                        NativeTabsPosition.Left,
                        NativeTabsPosition.Right -> {
                            Row(
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .height(240.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(0.dp),
                            ) {
                                if (placement == NativeTabsPosition.Left) {
                                    NativeTabs(
                                        items = placementItems,
                                        selectedIndex = safePlacementIndex,
                                        onSelectedChange = { placementIndex = it },
                                        type = placementType,
                                        position = placement,
                                        addable = true,
                                        onAdd = {},
                                        prefix = { Text("Prefix", color = palette.text, fontSize = 14.sp) },
                                        suffix = { Text("Suffix", color = palette.text, fontSize = 14.sp) },
                                    )
                                }
                                NativeTabsContent(
                                    items = placementItems,
                                    selectedIndex = safePlacementIndex,
                                    animated = true,
                                    placement = placement,
                                    modifier = Modifier.weight(1f),
                                ) { paneIndex, _ ->
                                    TabsPaneText(
                                        placementTabs[paneIndex].second,
                                        modifier = tabsPlacementPanePadding(placement),
                                    )
                                }
                                if (placement == NativeTabsPosition.Right) {
                                    NativeTabs(
                                        items = placementItems,
                                        selectedIndex = safePlacementIndex,
                                        onSelectedChange = { placementIndex = it },
                                        type = placementType,
                                        position = placement,
                                        addable = true,
                                        onAdd = {},
                                        prefix = { Text("Prefix", color = palette.text, fontSize = 14.sp) },
                                        suffix = { Text("Suffix", color = palette.text, fontSize = 14.sp) },
                                    )
                                }
                            }
                        }
                    }
                },
        ) },
    )

    DocApiSection(
        title = "NativeTabs API",
        rows = listOf(
            DocApiRow("panes / value / onValueChange", "List<NativeTabPane> / String / (String) -> Unit", "-", "推荐的 key/name 驱动模型；pane 支持 disabled / closable / tabContent"),
            DocApiRow("items / selectedIndex", "List<String> / Int", "-", "便利适配层；可配合 tabContent 自定义标签渲染"),
            DocApiRow("type", "NativeTabsType?", "null", "显式值优先；null 时读取 Tabs 全局默认，最终默认 Bar"),
            DocApiRow("size", "NativeTabsSize?", "null", "显式值优先；null 时读取 Tabs 全局默认，最终默认 Medium"),
            DocApiRow("position", "NativeTabsPosition", "Top", "标签位置；Segment 类型固定按 Top 处理"),
            DocApiRow("trigger", "NativeTabsTrigger?", "null", "显式值优先；null 时读取 Tabs 全局默认，最终默认 Click"),
            DocApiRow("disabledIndices", "Set<Int>", "emptySet()", "禁用索引集合"),
            DocApiRow("fullWidth", "Boolean", "false", "等宽铺满的便捷开关；和 justifyContent 的分布语义不同"),
            DocApiRow("justifyContent", "NativeTabsJustifyContent?", "null", "仅对 bar / line 生效，对齐 Naive UI 的 justify-content"),
            DocApiRow("beforeChange", "suspend (Int, Int) -> Boolean", "null", "切换前回调，参数顺序是 next, current；可延迟或返回 false 阻止切换"),
            DocApiRow("indicatorVersion", "Int", "0", "手动更新指示条版本号"),
            DocApiRow("barWidth", "Dp?", "null", "限制 bar/line 指示条长度，并在选中标签内居中"),
            DocApiRow("tabMinWidth", "Dp?", "null", "横向 Card 类型下设置标签最小宽度，对应 Naive UI tab-style min-width 的常用场景"),
            DocApiRow("tabsPadding", "Dp", "0.dp", "标签导航两侧留白，对齐 Naive UI 的 tabs-padding"),
            DocApiRow("tabModifier", "Modifier", "Modifier", "单个标签根节点附加 modifier"),
            DocApiRow("addTabModifier", "Modifier", "Modifier", "新增按钮附加 modifier"),
            DocApiRow("tabContent", "(@Composable (index: Int, label: String, active: Boolean, disabled: Boolean) -> Unit)?", "null", "自定义标签渲染；items 便利模型可直接覆盖 label 内容"),
            DocApiRow("addable", "Boolean", "false", "显示新增按钮；按 Naive UI 语义仅 Card 类型生效"),
            DocApiRow("addableDisabled", "Boolean", "false", "新增按钮禁用态；按 Naive UI 语义仅 Card 类型生效"),
            DocApiRow("onAdd", "(() -> Unit)?", "null", "新增按钮回调"),
            DocApiRow("closable", "Boolean", "false", "显示关闭按钮；按 Naive UI 语义仅 Card 类型生效"),
            DocApiRow("closableIndices", "Set<Int>?", "null", "items 便利模型下控制哪些标签可关闭；pane 模型会读取 NativeTabPane.closable"),
            DocApiRow("onClose", "((Int) -> Unit)?", "null", "关闭标签回调"),
            DocApiRow("autoScrollToSelected", "Boolean", "true", "Card 类型下选中项变化时，横向或纵向自动滚动到选中标签"),
            DocApiRow("autoScrollToEndOnAdd", "Boolean", "false", "Card 类型下标签数量增加时，横向或纵向自动滚动到新增标签"),
            DocApiRow("prefix / suffix", "@Composable (() -> Unit)?", "null", "对齐 Naive UI prefix / suffix slot，渲染在 tabs nav 两侧"),
            DocApiRow(
                "style",
                "NativeTabsStyle",
                "NativeTabsStyle()",
                "v4 导航样式：root/nav/tab/label/close/add/indicator/prefix/suffix",
                descriptionKey = "demo.customization.api.tabs.style",
            ),
            DocApiRow(
                "interactions",
                "NativeTabsInteractions",
                "NativeTabsInteractions()",
                "重复 part resolver 通过 index + label 获取稳定身份",
                descriptionKey = "demo.customization.api.tabs.interactions",
            ),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onValueChange / onSelectedChange", "(String) -> Unit / (Int) -> Unit", "-", "key 模型和 index 便利适配层的切换回调"),
        ),
    )

    DocApiSection(
        title = "Tabs 个性化 API",
        titleKey = "demo.customization.api.tabs.title",
        rows = listOf(
            DocApiRow("NativeTabsPart", "enum", "-", "Root / Nav / Tab / Label / Close / Add / Indicator / Prefix / Suffix", descriptionKey = "demo.customization.api.tabs.parts"),
            DocApiRow("NativeTabsPartScope", "data class", "-", "重复部位提供 part、index 和 label；固定部位 index=-1", descriptionKey = "demo.customization.api.tabs.scope"),
            DocApiRow("NativeTabsPartState", "data class", "-", "提供 active、closable、type、position 与通用交互状态", descriptionKey = "demo.customization.api.tabs.state"),
            DocApiRow("event order", "behavior", "-", "选择/新增/关闭先执行，再派发命中 part -> root；consume 不撤销内置行为", descriptionKey = "demo.customization.api.tabs.dispatch"),
            DocApiRow("focus", "behavior", "-", "Tab/Close/Add 报告真实焦点；root 汇总导航焦点，其他部位不伪造 focus", descriptionKey = "demo.customization.api.tabs.focus"),
            DocApiRow("content boundary", "behavior", "-", "NativeTabsContent 是独立内容 API，不属于导航 anatomy", descriptionKey = "demo.customization.api.tabs.content"),
            DocApiRow("platform", "Desktop / Android / Web", "-", "次键释放触发 context click；触屏使用独立 long press，滚动会取消待处理手势", descriptionKey = "demo.customization.api.tabs.platform"),
        ),
    )

    DocApiSection(
        title = "NativeTabsContent API",
        rows = listOf(
            DocApiRow("items", "List<String>", "-", "内容列表"),
            DocApiRow("selectedIndex", "Int", "-", "当前选中索引"),
            DocApiRow("animated", "Boolean", "false", "是否启用内容切换动画；Naive UI 默认 false"),
            DocApiRow("placement", "NativeTabsPosition", "Top", "内容动画只在 top / bottom 生效，left / right 与 Naive UI 一样不做滑动"),
            DocApiRow("displayDirective", "NativeTabsDisplayDirective", "If", "全局展示指令（If/Show/ShowLazy）"),
            DocApiRow("directiveForIndex", "((Int) -> NativeTabsDisplayDirective)?", "null", "每个 pane 的展示指令（优先于 displayDirective）"),
            DocApiRow("contentKey", "(Int, String) -> Any", "{ index, _ -> index }", "内容保留/销毁的稳定 key；pane 模型默认使用 NativeTabPane.name"),
            DocApiRow("panePadding", "Dp", "0.dp", "面板内边距，可用于登录/注册等内容间隔"),
            DocApiRow("content", "@Composable (Int, String) -> Unit", "-", "内容渲染函数"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
    )

}

@Composable
private fun TabsPaneText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = demoText(text),
        color = NativeThemeDefaults.palette.text,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        modifier = modifier,
    )
}

private fun tabsPlacementPanePadding(placement: NativeTabsPosition): Modifier = when (placement) {
    NativeTabsPosition.Top -> Modifier.padding(top = 12.dp)
    NativeTabsPosition.Bottom -> Modifier.padding(bottom = 12.dp)
    NativeTabsPosition.Left -> Modifier.padding(start = 12.dp)
    NativeTabsPosition.Right -> Modifier.padding(end = 12.dp)
}

private fun emitTabsMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
    type: NativeMessageType = NativeMessageType.Info,
    durationMillis: Long? = 2400L,
) {
    onPushMessage?.invoke(
        NativeMessageItem(
            id = 0L,
            content = demoStaticText(content),
            type = type,
            durationMillis = durationMillis,
        ),
    )
}

@Composable
private fun DirectiveStatePane(placeholder: String) {
    var value by remember { mutableStateOf("") }
    NativeTextField(
        value = value,
        onValueChange = { value = it },
        placeholder = demoText(placeholder),
        clearable = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun BasicAuthTabs(
    authIndex: Int,
    onAuthIndexChange: (Int) -> Unit,
    loginUser: String,
    onLoginUserChange: (String) -> Unit,
    loginPwd: String,
    onLoginPwdChange: (String) -> Unit,
    regUser: String,
    onRegUserChange: (String) -> Unit,
    regPwd: String,
    onRegPwdChange: (String) -> Unit,
    regConfirm: String,
    onRegConfirmChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    justifyContent: NativeTabsJustifyContent? = null,
    fullWidth: Boolean = false,
) {
    val palette = NativeThemeDefaults.palette
    val authItems = listOf("登录", "注册")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.card, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium))
            .border(1.dp, palette.border, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (title != null) {
            Text(
                text = demoText(title),
                color = palette.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        NativeTabs(
            items = authItems,
            selectedIndex = authIndex.coerceIn(0, authItems.lastIndex),
            onSelectedChange = onAuthIndexChange,
            size = NativeTabsSize.Large,
            justifyContent = justifyContent,
            fullWidth = fullWidth,
        )
        NativeTabsContent(
            items = authItems,
            selectedIndex = authIndex.coerceIn(0, authItems.lastIndex),
            animated = true,
        ) { index, _ ->
            if (index == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AuthFormItem(label = demoStaticText("用户名"), value = loginUser, onValueChange = onLoginUserChange)
                    AuthFormItem(label = demoStaticText("密码"), value = loginPwd, onValueChange = onLoginPwdChange, password = true)
                    NativeButton(
                        text = demoText("登录"),
                        tone = NativeButtonTone.Primary,
                        level = NativeButtonLevel.Secondary,
                        strong = true,
                        block = true,
                        onClick = {},
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AuthFormItem(label = demoStaticText("用户名"), value = regUser, onValueChange = onRegUserChange)
                    AuthFormItem(label = demoStaticText("密码"), value = regPwd, onValueChange = onRegPwdChange, password = true)
                    AuthFormItem(label = demoStaticText("重复密码"), value = regConfirm, onValueChange = onRegConfirmChange, password = true)
                    NativeButton(
                        text = demoText("注册"),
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
