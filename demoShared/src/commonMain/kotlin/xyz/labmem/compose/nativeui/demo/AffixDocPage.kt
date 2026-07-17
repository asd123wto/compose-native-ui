package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun affixDemoTitleKey(id: String): String = "demo.affix.demos.$id.title"

private fun affixDemoDescriptionKey(id: String): String = "demo.affix.demos.$id.description"

private fun affixApiSectionKey(id: String): String = "demo.affix.apiSections.$id"

@Composable
private fun affixMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.affix.$key", fallback = fallback)
}

private fun affixApiRow(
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
    descriptionKey = "demo.affix.api.$section.$key",
)

@Composable
fun AffixPageAdvanced() {
    DocPageHeader(
        title = "固钉 Affix",
        subtitle = "Affix 可以让内容在页面滚动的时候固定在一个位置，它和 position: sticky 有那么点像不过可以做更多事。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                affixCard(
                    id = "basic",
                    title = "基础用法",
                    description = "Affix 有 triggerTop、top、triggerBottom 和 bottom。triggerTop 是顶部固定的触发距离，top 是固定后的顶部位置；底部参数同理。",
                    code = affixBasicCode(),
                ) {
                    AffixBasicDemo()
                },
                affixCard(
                    id = "position",
                    title = "位置",
                    description = "Affix 可以 absolute 或者 fixed 定位。默认情况下位置是 fixed，因为大多数情况下，滚动的元素是 document。",
                    code = affixPositionCode(),
                ) {
                    AffixPositionDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeAffix Props",
        titleKey = affixApiSectionKey("props"),
        rows = listOf(
            affixApiRow("props", "scrollState", "scrollState", "ScrollState", "-", "需要监听的滚动容器状态；对应 Naive listen-to 解析出的滚动元素。"),
            affixApiRow("props", "top", "top", "Dp?", "null", "顶部固定后距离视口顶部的距离；未设置时使用 triggerTop。"),
            affixApiRow("props", "bottom", "bottom", "Dp?", "null", "底部固定后距离视口底部的距离；未设置时使用 triggerBottom。"),
            affixApiRow("props", "triggerTop", "triggerTop", "Dp?", "null", "触发顶部固定时，Affix 与滚动视口顶部的距离。"),
            affixApiRow("props", "triggerBottom", "triggerBottom", "Dp?", "null", "触发底部固定时，Affix 与滚动视口底部的距离。"),
            affixApiRow("props", "position", "position", "NativeAffixPosition", "Fixed", "定位语义：Fixed 使用窗口级 Popup 近似 CSS fixed；Absolute 在最近的 NativeScrollbar 视口内偏移定位。"),
            affixApiRow("props", "style", "style", "NativeAffixStyle", "NativeAffixStyle()", "为 root 公开 part 按 affixed、position 和 edge 状态解析局部 Modifier。"),
            affixApiRow("props", "interactions", "interactions", "NativeAffixInteractions", "NativeAffixInteractions()", "为 Affix root 绑定语义交互，不改变滚动监听和固钉定位。"),
            affixApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符；fixed 固钉时内容会脱离原位置，absolute 固钉时在原层级偏移。"),
            affixApiRow("props", "content", "content", "@Composable BoxScope.() -> Unit", "-", "默认内容 slot，对应 Naive Affix default slot。"),
        ),
    )

    DocApiSection(
        title = "Slots / Methods / Differences",
        titleKey = affixApiSectionKey("usage"),
        rows = listOf(
            affixApiRow("usage", "defaultSlot", "content", "@Composable BoxScope.() -> Unit", "-", "默认内容 slot，可放 Tag、Button、状态提示或自定义布局。"),
            affixApiRow("usage", "nativeScrollbar", "NativeScrollbar", "-", "-", "推荐把 Affix 放在 NativeScrollbar 内容内部，组件会读取最近滚动视口边界并监听同一个 ScrollState。"),
            affixApiRow("usage", "position", "Fixed / Absolute", "-", "Fixed", "Naive 使用 CSS position；Compose 侧 Fixed 以窗口 Popup 近似，Absolute 以容器内 offset 近似。"),
            affixApiRow("usage", "webProps", "listen-to / target", "-", "-", "Naive 的 selector、HTMLElement、Document、Window 和 deprecated target 是 Web 能力；Compose 侧用显式 ScrollState 替代。"),
            affixApiRow("usage", "deprecated", "offset-top / offset-bottom", "-", "-", "Naive 已废弃旧参数；Compose 侧只提供 triggerTop / triggerBottom。"),
            affixApiRow("usage", "events", "Events", "-", "-", "Affix 没有事件。需要响应状态变化时，建议由滚动 state 在业务侧派生。"),
            affixApiRow("usage", "methods", "Methods", "-", "-", "Affix 没有命令式 methods 或 controller。"),
            affixApiRow("usage", "theme", "Theme", "-", "-", "Naive Affix 没有视觉 token；组件本身不改变内容样式，主题由子内容决定。"),
        ),
    )
}

private fun affixCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = affixDemoTitleKey(id),
    descriptionKey = affixDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun AffixBasicDemo() {
    val scrollbarState = rememberNativeScrollbarState(
        verticalScrollState = rememberScrollState(),
    )
    AffixDemoContainer {
        NativeScrollbar(
            modifier = Modifier.matchParentSize(),
            state = scrollbarState,
            trigger = NativeScrollbarTrigger.None,
        ) {
            AffixScrollDocument {
                NativeGrid(cols = 2) {
                    NativeGridItem {
                        NativeAffix(
                            scrollState = scrollbarState.verticalScrollState,
                            top = 120.dp,
                            triggerTop = 60.dp,
                        ) {
                            NativeTag {
                                NativeTagText(affixMessage("samples.top60", "顶部触发距离 60px"))
                            }
                        }
                    }
                    NativeGridItem {
                        NativeAffix(
                            scrollState = scrollbarState.verticalScrollState,
                            bottom = 120.dp,
                            triggerBottom = 60.dp,
                        ) {
                            NativeTag {
                                NativeTagText(affixMessage("samples.bottom60", "底部触发距离 60px"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AffixPositionDemo() {
    val scrollbarState = rememberNativeScrollbarState(
        verticalScrollState = rememberScrollState(),
    )
    AffixDemoContainer {
        NativeScrollbar(
            modifier = Modifier.matchParentSize(),
            state = scrollbarState,
            trigger = NativeScrollbarTrigger.None,
        ) {
            AffixScrollDocument {
                NativeGrid(cols = 2) {
                    NativeGridItem {
                        NativeAffix(
                            scrollState = scrollbarState.verticalScrollState,
                            triggerTop = 50.dp,
                            position = NativeAffixPosition.Absolute,
                        ) {
                            NativeTag {
                                NativeTagText(affixMessage("samples.top50", "顶部触发距离 50px"))
                            }
                        }
                    }
                    NativeGridItem {
                        NativeAffix(
                            scrollState = scrollbarState.verticalScrollState,
                            triggerBottom = 60.dp,
                            position = NativeAffixPosition.Absolute,
                        ) {
                            NativeTag {
                                NativeTagText(affixMessage("samples.bottom60", "底部触发距离 60px"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AffixDemoContainer(
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(affixGray(alpha = 0.30f), RoundedCornerShape(3.dp)),
        content = content,
    )
}

@Composable
private fun AffixScrollDocument(content: @Composable ColumnScope.() -> Unit) {
    // NativeScrollbar 的 content 是 BoxScope；这里显式恢复 Naive demo 的块级文档流。
    Column(modifier = Modifier.fillMaxWidth()) {
        AffixPaddingBlock()
        AffixContentArea(content = content)
    }
}

@Composable
private fun AffixPaddingBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(affixGray(alpha = 0.15f)),
    )
}

@Composable
private fun AffixContentArea(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(600.dp),
        content = content,
    )
}

@Composable
private fun affixGray(alpha: Float) = NativeThemeDefaults.palette.text.copy(alpha = alpha)

private fun affixBasicCode(): String = """
val state = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState()
)

NativeScrollbar(
    modifier = Modifier.fillMaxWidth().height(200.dp),
    state = state,
    trigger = NativeScrollbarTrigger.None
) {
    // NativeScrollbar 的 content 是 BoxScope；依赖文档流位置时显式套 Column。
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.fillMaxWidth().height(150.dp))
        Column(Modifier.fillMaxWidth().height(600.dp)) {
            NativeGrid(cols = 2) {
                NativeGridItem {
                    NativeAffix(
                        scrollState = state.verticalScrollState,
                        top = 120.dp,
                        triggerTop = 60.dp
                    ) {
                        NativeTag {
                            NativeTagText("顶部触发距离 60px")
                        }
                    }
                }
                NativeGridItem {
                    NativeAffix(
                        scrollState = state.verticalScrollState,
                        bottom = 120.dp,
                        triggerBottom = 60.dp
                    ) {
                        NativeTag {
                            NativeTagText("底部触发距离 60px")
                        }
                    }
                }
            }
        }
    }
}
""".trimIndent()

private fun affixPositionCode(): String = """
val state = rememberNativeScrollbarState(
    verticalScrollState = rememberScrollState()
)

Box(Modifier.fillMaxWidth().height(200.dp)) {
    NativeScrollbar(
        modifier = Modifier.matchParentSize(),
        state = state,
        trigger = NativeScrollbarTrigger.None
    ) {
        // NativeScrollbar 的 content 是 BoxScope；依赖文档流位置时显式套 Column。
        Column(Modifier.fillMaxWidth()) {
            Spacer(Modifier.fillMaxWidth().height(150.dp))
            Column(Modifier.fillMaxWidth().height(600.dp)) {
                NativeGrid(cols = 2) {
                    NativeGridItem {
                        NativeAffix(
                            scrollState = state.verticalScrollState,
                            triggerTop = 50.dp,
                            position = NativeAffixPosition.Absolute
                        ) {
                            NativeTag {
                                NativeTagText("顶部触发距离 50px")
                            }
                        }
                    }
                    NativeGridItem {
                        NativeAffix(
                            scrollState = state.verticalScrollState,
                            triggerBottom = 60.dp,
                            position = NativeAffixPosition.Absolute
                        ) {
                            NativeTag {
                                NativeTagText("底部触发距离 60px")
                            }
                        }
                    }
                }
            }
        }
    }
}
""".trimIndent()
