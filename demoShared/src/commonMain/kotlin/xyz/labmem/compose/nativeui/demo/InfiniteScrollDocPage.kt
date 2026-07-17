package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val InfiniteScrollAvatarUrls: List<String> by lazy {
    listOf(
        DemoImageAssets.akioni,
        DemoImageAssets.picsum(2),
        DemoImageAssets.picsum(3),
        DemoImageAssets.picsum(4),
        DemoImageAssets.githubAvatar,
    )
}

private data class InfiniteScrollChatItem(
    val key: String,
    val avatar: String,
    val message: String,
)

private fun infiniteScrollDemoTitleKey(id: String): String = "demo.infiniteScroll.demos.$id.title"

private fun infiniteScrollDemoDescriptionKey(id: String): String = "demo.infiniteScroll.demos.$id.description"

private fun infiniteScrollApiSectionKey(id: String): String = "demo.infiniteScroll.apiSections.$id"

@Composable
private fun infiniteScrollMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = "demo.infiniteScroll.$key", fallback = fallback)

private fun infiniteScrollApiRow(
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
    descriptionKey = "demo.infiniteScroll.api.$section.$key",
)

@Composable
fun InfiniteScrollPageAdvanced() {
    DocPageHeader(
        title = "无限滚动 Infinite Scroll",
        subtitle = "滚雪球，滚啊滚，内容越来越多，停不下来。",
    )

    DocSection(title = infiniteScrollMessage("section.demos", "演示")) {
        DocCardGrid {
            listOf(
                infiniteScrollCard("basic", "基础", "", infiniteScrollBasicCode()) {
                    InfiniteScrollBasicDemo()
                },
                infiniteScrollCard("chat", "稍微复杂的例子", "", infiniteScrollChatCode()) {
                    InfiniteScrollChatDemo()
                },
                infiniteScrollCard("lazy", "LazyList 扩展", "在已有 LazyListState 的列表里只挂触发器；loading item 或列表尺寸变化不会取消正在执行的加载。", infiniteScrollLazyCode()) {
                    InfiniteScrollLazyDemo()
                },
            )
        }
    }

    InfiniteScrollApiSections()
}

private fun infiniteScrollCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = infiniteScrollDemoTitleKey(id),
    descriptionKey = infiniteScrollDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun InfiniteScrollBasicDemo() {
    var count by remember { mutableIntStateOf(6) }
    NativeInfiniteScroll(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        distance = 10.dp,
        onLoad = { count += 1 },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(count) { index ->
                InfiniteScrollBasicItem(index + 1)
            }
        }
    }
}

@Composable
private fun InfiniteScrollBasicItem(index: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(Color(0x29008000)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = index.toString(),
            color = NativeThemeDefaults.palette.text,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun InfiniteScrollChatDemo() {
    val localeTag = NativeThemeDefaults.locale.localeTag
    val messages = listOf(
        infiniteScrollMessage("samples.monday", "星期一"),
        infiniteScrollMessage("samples.tuesday", "星期二"),
        infiniteScrollMessage("samples.wednesday", "星期三"),
        infiniteScrollMessage("samples.thursday", "星期四"),
        infiniteScrollMessage("samples.friday", "星期五"),
    )
    var items by remember(localeTag) {
        mutableStateOf(List(10) { index -> infiniteScrollMockChatItem(index, messages) })
    }
    var loading by remember { mutableStateOf(false) }
    val noMore = items.size > 16

    NativeInfiniteScroll(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        distance = 10.dp,
        hasMore = !noMore,
        onLoad = {
            if (!loading && !noMore) {
                loading = true
                delay(1000)
                val nextIndex = items.size
                items = items + infiniteScrollMockChatItem(nextIndex, messages) +
                    infiniteScrollMockChatItem(nextIndex + 1, messages)
                loading = false
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                InfiniteScrollMessageRow(item = item, reverse = index % 5 == 0)
            }
            if (loading) {
                InfiniteScrollStatusText(infiniteScrollMessage("samples.loading", "加载中..."))
            }
            if (noMore) {
                InfiniteScrollStatusText(infiniteScrollMessage("samples.noMore", "没有更多了 🤪"))
            }
        }
    }
}

private fun infiniteScrollMockChatItem(index: Int, messages: List<String>): InfiniteScrollChatItem {
    return InfiniteScrollChatItem(
        key = index.toString(),
        avatar = InfiniteScrollAvatarUrls[index % InfiniteScrollAvatarUrls.size],
        message = messages[(index * 3 + 1) % messages.size],
    )
}

@Composable
private fun InfiniteScrollMessageRow(item: InfiniteScrollChatItem, reverse: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .padding(10.dp),
        horizontalArrangement = if (reverse) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (reverse) {
            Text(
                text = "${item.message} ?",
                color = NativeThemeDefaults.palette.text,
                modifier = Modifier.padding(end = 10.dp),
            )
            NativeAvatar(src = item.avatar, round = true, customSize = 28.dp)
        } else {
            NativeAvatar(src = item.avatar, round = true, customSize = 28.dp)
            Text(
                text = item.message,
                color = NativeThemeDefaults.palette.text,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
    }
}

@Composable
private fun InfiniteScrollStatusText(text: String) {
    Text(
        text = text,
        color = NativeThemeDefaults.palette.textMuted,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    )
}

@Composable
private fun InfiniteScrollLazyDemo() {
    val listState = rememberLazyListState()
    var items by remember { mutableStateOf((1..24).map { "Lazy item $it" }) }
    var loading by remember { mutableStateOf(false) }
    val maxItems = 48
    val hasMore = items.size < maxItems

    Box(modifier = Modifier.fillMaxWidth()) {
        NativeLazyScrollbar(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            state = listState,
            trigger = NativeScrollbarTrigger.None,
            contentPadding = PaddingValues(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                count = items.size + if (loading) 1 else 0,
                key = { index -> if (index < items.size) items[index] else "loading" },
            ) { index ->
                if (index < items.size) {
                    InfiniteScrollLazyItem(items[index])
                } else {
                    InfiniteScrollLazyLoading()
                }
            }
        }

        NativeInfiniteScrollTrigger(
            lazyListState = listState,
            distance = 2,
            hasMore = hasMore,
            onLoad = {
                if (!loading && hasMore) {
                    loading = true
                    delay(500)
                    val start = items.size + 1
                    items = items + (start until start + 6).map { "Lazy item $it" }
                    loading = false
                }
            },
        )
    }
}

@Composable
private fun InfiniteScrollLazyItem(label: String) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .background(palette.cardAlt, RoundedCornerShape(4.dp))
            .border(1.dp, palette.border, RoundedCornerShape(4.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            NativeTag(type = NativeTagType.Info, size = NativeSize.Small) {
                Text(label.substringAfterLast(' '))
            }
            Text(label, color = palette.text, fontSize = 13.sp)
        }
    }
}

@Composable
private fun InfiniteScrollLazyLoading() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeSpin(size = 16.dp)
        Text(
            text = infiniteScrollMessage("samples.loading", "加载中..."),
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
private fun InfiniteScrollApiSections() {
    DocApiSection(
        title = "NativeInfiniteScroll Props",
        titleKey = infiniteScrollApiSectionKey("props"),
        rows = listOf(
            infiniteScrollApiRow("props", "style", "style", "NativeInfiniteScrollStyle", "NativeInfiniteScrollStyle()", "按 root、content 公开 part 和 loading/scrollable 状态解析局部 Modifier。"),
            infiniteScrollApiRow("props", "interactions", "interactions", "NativeInfiniteScrollInteractions", "NativeInfiniteScrollInteractions()", "为 root 和 content 绑定语义交互；滚动阈值与 load 回调保持原有所有权。"),
            infiniteScrollApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符；通常设置固定高度。"),
            infiniteScrollApiRow("props", "state", "state", "NativeScrollbarState", "rememberNativeScrollbarState()", "内部 NativeScrollbar 的滚动状态，也可用于命令式滚动。"),
            infiniteScrollApiRow("props", "distance", "distance", "Dp", "0.dp", "触发加载的底部距离阈值；Compose 用 Dp，内部按当前 Density 转成像素，负值按 0 处理。"),
            infiniteScrollApiRow("props", "trigger", "trigger", "NativeScrollbarTrigger", "Hover", "滚动条显示触发方式；Hover 在指针悬浮、实际滚动和拇指拖动期间显示，触屏平台无需 hover。"),
            infiniteScrollApiRow("props", "scrollbarSize", "scrollbarSize", "Dp", "Dp.Unspecified", "滚动条尺寸；未设置时读取 Scrollbar 主题 token。"),
            infiniteScrollApiRow("props", "yPlacement", "yPlacement", "NativeScrollbarYPlacement", "Right", "纵向滚动条位置。"),
            infiniteScrollApiRow("props", "contentPadding", "contentPadding", "Dp", "0.dp", "传给内部 NativeScrollbar 内容区域的 padding。"),
            infiniteScrollApiRow("props", "inverted", "inverted", "Boolean", "false", "反色滚动条，用于深色布局或图片背景。"),
            infiniteScrollApiRow("props", "hasMore", "hasMore", "Boolean", "true", "是否还有更多数据；为 false 时，底部剩余的鼠标、触控板或触摸 nested-scroll 输入会交给外层容器。"),
            infiniteScrollApiRow("props", "xScrollable", "xScrollable", "Boolean", "false", "是否启用内部 NativeScrollbar 的横向滚动能力，对应 scrollbar-props 的横向滚动场景。"),
            infiniteScrollApiRow("props", "xPlacement", "xPlacement", "NativeScrollbarXPlacement", "Bottom", "横向滚动条位置。"),
            infiniteScrollApiRow("props", "content", "content", "@Composable BoxScope.() -> Unit", "-", "默认内容 slot，对应 Naive default slot。"),
        ),
        eventRows = listOf(
            infiniteScrollApiRow("events", "onLoad", "onLoad", "suspend () -> Unit", "null", "滚动接近底部，或在底部继续向下滚轮/触摸时触发；独立 loading gate 防重，布局变化不会取消任务，异常按 Naive 语义吞掉。"),
        ),
    )

    DocApiSection(
        title = "Trigger APIs",
        titleKey = infiniteScrollApiSectionKey("trigger"),
        rows = listOf(
            infiniteScrollApiRow("trigger", "scrollState", "scrollState", "ScrollState", "-", "给已有 verticalScroll 容器挂加载触发器。"),
            infiniteScrollApiRow("trigger", "lazyListState", "lazyListState", "LazyListState", "-", "Compose 扩展：给已有 LazyColumn / NativeLazyScrollbar 挂加载触发器。"),
            infiniteScrollApiRow("trigger", "distanceScroll", "distance (ScrollState)", "Dp", "0.dp", "ScrollState 版本的底部距离阈值。"),
            infiniteScrollApiRow("trigger", "distanceLazy", "distance (LazyListState)", "Int", "0", "LazyListState 版本距离末尾剩余 item 数，不是 Dp。"),
            infiniteScrollApiRow("trigger", "hasMore", "hasMore", "Boolean", "true", "是否还有更多数据；false 时触发器停止调用 onLoad。"),
            infiniteScrollApiRow("trigger", "onLoad", "onLoad", "suspend () -> Unit", "null", "加载回调；独立 loading gate 防重，列表总数、loading item 或尺寸变化不会取消正在执行的任务。"),
        ),
    )

    DocApiSection(
        title = "Triggers / Methods / Differences",
        titleKey = infiniteScrollApiSectionKey("usage"),
        rows = listOf(
            infiniteScrollApiRow("usage", "scrollTrigger", "NativeInfiniteScrollTrigger(scrollState)", "@Composable", "-", "只挂加载触发器，适合已经手写 verticalScroll + ScrollState 的场景。"),
            infiniteScrollApiRow("usage", "lazyTrigger", "NativeInfiniteScrollTrigger(lazyListState)", "@Composable", "-", "Compose 扩展：适合 NativeLazyScrollbar / LazyColumn；distance 表示距离末尾还剩多少个 item。"),
            infiniteScrollApiRow("usage", "stateMethods", "NativeScrollbarState", "scrollTo / scrollBy / scrollToTop / scrollToBottom", "-", "命令式滚动能力来自内部 Scrollbar state；Infinite Scroll 本身没有额外 method。"),
            infiniteScrollApiRow("usage", "scrollbarProps", "scrollbar-props", "-", "-", "Naive 通过对象透传 Scrollbar props；Compose 侧展开为 trigger、scrollbarSize、yPlacement、contentPadding、inverted 和 state。"),
            infiniteScrollApiRow("usage", "wheel", "wheel / touch down", "-", "-", "对齐 Naive 的滚轮检查，并扩展到 Compose nested scroll：内容不足一屏时，Android 纯触控在底部继续滑动也能请求加载。"),
            infiniteScrollApiRow("usage", "boundary", "Nested scroll boundary", "-", "-", "包装版在 canLoadMore=true 时占用底部剩余向下输入；hasMore=false 或 onLoad=null 后才传给外层页面，避免无限滚动区提前穿透。"),
            infiniteScrollApiRow("usage", "triggerBoundary", "Trigger boundary", "-", "-", "独立 Trigger 只负责加载判定，不接管滚轮传递；需要内外滚动边界时优先使用 NativeInfiniteScroll 包装版。"),
            infiniteScrollApiRow("usage", "initial", "initial mount", "-", "-", "包装版、ScrollState Trigger 和 LazyListState Trigger 都不会首次组合自动加载；必须先观察到真实或命令式滚动。"),
            infiniteScrollApiRow("usage", "loadLifetime", "load lifetime", "-", "-", "Trigger 的 LaunchedEffect 只发请求，真正 onLoad 运行在独立 gate 中；加载中插入 spinner/item 或改变 maxValue 不会取消 suspend 回调。"),
            infiniteScrollApiRow("usage", "theme", "Theme", "-", "-", "Infinite Scroll 没有独立主题 token，视觉来自 NativeScrollbar 和内容 slot。"),
            infiniteScrollApiRow("usage", "dom", "DOM-only props", "-", "-", "Naive 的 style/class 和任意 scrollbarProps DOM 能力不搬运；使用 Modifier 与明确的 Scrollbar 参数表达。"),
        ),
    )
}

private fun infiniteScrollBasicCode(): String = """
var count by remember { mutableIntStateOf(6) }

NativeInfiniteScroll(
    modifier = Modifier
        .fillMaxWidth()
        .height(240.dp),
    distance = 10.dp,
    onLoad = { count += 1 },
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .background(Color(0x29008000)),
                contentAlignment = Alignment.Center,
            ) {
                Text("${'$'}{index + 1}")
            }
        }
    }
}
""".trimIndent()

private fun infiniteScrollChatCode(): String = """
var items by remember { mutableStateOf(List(10) { mockMessage(it) }) }
var loading by remember { mutableStateOf(false) }
val noMore = items.size > 16

NativeInfiniteScroll(
    modifier = Modifier
        .fillMaxWidth()
        .height(240.dp),
    distance = 10.dp,
    hasMore = !noMore,
    onLoad = {
        if (!loading && !noMore) {
            loading = true
            delay(1000)
            val nextIndex = items.size
            items = items + mockMessage(nextIndex) + mockMessage(nextIndex + 1)
            loading = false
        }
    },
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            MessageRow(item = item, reverse = index % 5 == 0)
        }
        if (loading) Text("加载中...", modifier = Modifier.fillMaxWidth())
        if (noMore) Text("没有更多了 🤪", modifier = Modifier.fillMaxWidth())
    }
}
""".trimIndent()

private fun infiniteScrollLazyCode(): String = """
val listState = rememberLazyListState()
var items by remember { mutableStateOf((1..24).map { "Lazy item ${'$'}it" }) }
var loading by remember { mutableStateOf(false) }
val hasMore = items.size < 48

Box {
    NativeLazyScrollbar(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        state = listState,
        trigger = NativeScrollbarTrigger.None,
    ) {
        items(count = items.size + if (loading) 1 else 0) { index ->
            if (index < items.size) {
                Text(items[index], modifier = Modifier.padding(12.dp))
            } else {
                NativeSpin(size = 16.dp)
            }
        }
    }

    NativeInfiniteScrollTrigger(
        lazyListState = listState,
        distance = 2, // LazyList 版本的 distance 表示剩余 item 数。
        hasMore = hasMore,
        onLoad = {
            if (!loading && hasMore) {
                loading = true
                delay(500)
                val start = items.size + 1
                items = items + (start until start + 6).map { "Lazy item ${'$'}it" }
                loading = false
            }
        },
    )
}
""".trimIndent()
