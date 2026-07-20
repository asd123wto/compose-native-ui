package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.LocalNativeAdaptiveInfo
import xyz.labmem.compose.nativeui.core.NativeBreakpoint
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs
import kotlin.math.min

enum class DocPageAnchorKind {
    Demo,
    Api,
}

internal data class DocPageAnchorEntry(
    val sourceKey: String,
    val id: String,
    val title: String,
    val kind: DocPageAnchorKind,
    val order: Int,
)

@Stable
internal class DocPageAnchorRegistry {
    private val registeredEntries = mutableStateListOf<DocPageAnchorEntry>()
    private var nextOrder = 0

    val entries: List<DocPageAnchorEntry>
        get() = registeredEntries.sortedBy { it.order }

    fun register(
        sourceKey: String,
        id: String,
        title: String,
        kind: DocPageAnchorKind,
    ) {
        val existingIndex = registeredEntries.indexOfFirst { it.sourceKey == sourceKey }
        if (existingIndex >= 0) {
            val existing = registeredEntries[existingIndex]
            registeredEntries[existingIndex] = existing.copy(id = id, title = title, kind = kind)
            return
        }
        registeredEntries += DocPageAnchorEntry(
            sourceKey = sourceKey,
            id = id,
            title = title,
            kind = kind,
            order = nextOrder++,
        )
    }

    fun unregister(sourceKey: String) {
        registeredEntries.removeAll { it.sourceKey == sourceKey }
    }
}

internal val LocalDocPageAnchorRegistry = staticCompositionLocalOf<DocPageAnchorRegistry?> { null }
internal val LocalDocPageAnchorState = staticCompositionLocalOf<NativeAnchorState?> { null }
internal val LocalDocLazyPageTargetedAnchorId = staticCompositionLocalOf<String?> { null }
internal val LocalDemoMessageDispatcher = staticCompositionLocalOf<((NativeMessageItem) -> Unit)?> { null }

@Composable
private fun docAdaptiveHorizontalPadding(): Dp {
    return when (LocalNativeAdaptiveInfo.current.breakpoint) {
        NativeBreakpoint.Compact -> 16.dp
        NativeBreakpoint.Medium -> 24.dp
        NativeBreakpoint.Expanded -> 32.dp
        NativeBreakpoint.Wide -> 40.dp
    }
}

data class DocApiRow(
    val name: String,
    val type: String,
    val defaultValue: String,
    val description: String,
    val descriptionKey: String? = null,
)

internal fun customizationApiRows(
    styleName: String,
    styleType: String,
    interactionsType: String,
): List<DocApiRow> = listOf(
    DocApiRow(
        name = styleName,
        type = styleType,
        defaultValue = "$styleType()",
        description = "按公开 part 和当前状态解析 Modifier；空值不改变默认视觉与布局。",
        descriptionKey = "demo.customization.api.style",
    ),
    DocApiRow(
        name = "interactions",
        type = interactionsType,
        defaultValue = "$interactionsType()",
        description = "为公开 part 绑定语义事件；内置行为先执行，part 事件再向 root 传播。",
        descriptionKey = "demo.customization.api.interactions",
    ),
)

data class DocDemoCardSpec(
    val title: String,
    val description: String,
    val code: () -> String,
    val titleKey: String? = null,
    val descriptionKey: String? = null,
    val content: @Composable ColumnScope.() -> Unit,
) {
    constructor(
        title: String,
        description: String,
        code: String,
        content: @Composable ColumnScope.() -> Unit,
    ) : this(
        title = title,
        description = description,
        code = { code },
        content = content,
    )
}

class DocLazyPageScope {
    internal val items = mutableListOf<DocLazyPageItem>()

    @Suppress("UNUSED_PARAMETER")
    fun item(
        key: Any? = null,
        contentType: Any? = null,
        anchor: DocLazyPageAnchorSpec? = null,
        content: @Composable () -> Unit,
    ) {
        items += DocLazyPageItem(
            key = key,
            contentType = contentType,
            anchor = anchor,
            content = content,
        )
    }
}

data class DocLazyPageAnchorSpec(
    val id: String,
    val title: String,
    val titleKey: String? = null,
    val kind: DocPageAnchorKind = DocPageAnchorKind.Demo,
)

internal data class DocLazyPageItem(
    val key: Any?,
    val contentType: Any?,
    val anchor: DocLazyPageAnchorSpec?,
    val content: @Composable () -> Unit,
)

internal data class DocLazyPageNavigationEntry(
    val id: String,
    val title: String,
    val kind: DocPageAnchorKind,
    val itemIndex: Int,
)

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun DocLazyPage(
    estimatedItemSize: Dp = Dp.Unspecified,
    estimatedItemSizeForContentType: (Any?) -> Dp = { Dp.Unspecified },
    lazyCacheAhead: Dp = 0.dp,
    lazyCacheBehind: Dp = 0.dp,
    liveScrollOnThumbDrag: Boolean = false,
    rightNavigation: Boolean = false,
    content: DocLazyPageScope.() -> Unit,
) {
    val pageItems = DocLazyPageScope().apply(content).items
    val listState = if (lazyCacheAhead > 0.dp || lazyCacheBehind > 0.dp) {
        rememberLazyListState(
            cacheWindow = LazyLayoutCacheWindow(
                ahead = lazyCacheAhead.coerceAtLeast(0.dp),
                behind = lazyCacheBehind.coerceAtLeast(0.dp),
            ),
        )
    } else {
        rememberLazyListState()
    }
    val horizontalPadding = docAdaptiveHorizontalPadding()
    val verticalPadding = if (LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact) 18.dp else 22.dp
    val locale = NativeThemeDefaults.locale
    val navigationEntries = pageItems.mapIndexedNotNull { index, item ->
        item.anchor?.let { anchor ->
            DocLazyPageNavigationEntry(
                id = anchor.id,
                title = anchor.titleKey
                    ?.let { key -> locale.demoMessage(key, fallback = anchor.title) }
                    ?: demoText(anchor.title),
                kind = anchor.kind,
                itemIndex = index,
            )
        }
    }
    var targetedAnchorId by remember(pageItems.map { it.key }) { mutableStateOf<String?>(null) }
    val activeAnchorId by remember(listState, navigationEntries) {
        derivedStateOf {
            docLazyPageActiveAnchorId(
                entries = navigationEntries,
                firstVisibleItemIndex = listState.firstVisibleItemIndex,
            )
        }
    }
    val coroutineScope = rememberCoroutineScope()
    var navigationJob by remember { mutableStateOf<Job?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptiveInfo = LocalNativeAdaptiveInfo.current
        val showRightNavigation = rightNavigation &&
                adaptiveInfo.width >= DOC_RIGHT_RAIL_REVEAL_WIDTH &&
                navigationEntries.isNotEmpty()
        val rightRailWidth = if (adaptiveInfo.breakpoint == NativeBreakpoint.Medium) {
            184.dp
        } else {
            DOC_RIGHT_RAIL_WIDTH
        }

        Row(modifier = Modifier.fillMaxSize()) {
            CompositionLocalProvider(
                LocalDocLazyPageTargetedAnchorId provides targetedAnchorId,
            ) {
                NativeLazyScrollbar(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = verticalPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    estimatedItemSize = estimatedItemSize,
                    estimatedItemSizeForContentType = estimatedItemSizeForContentType,
                    itemContentType = { index -> pageItems[index].contentType ?: "doc-lazy-page-item" },
                    liveScrollOnThumbDrag = liveScrollOnThumbDrag,
                ) {
                    items(
                        count = pageItems.size,
                        key = { index -> pageItems[index].key ?: "doc-lazy-page-item-$index" },
                        contentType = { index -> pageItems[index].contentType ?: "doc-lazy-page-item" },
                    ) { index ->
                        val item = pageItems[index]
                        if (item.key != null) {
                            androidx.compose.runtime.key(item.key) {
                                item.content()
                            }
                        } else {
                            item.content()
                        }
                    }
                }
            }

            if (showRightNavigation) {
                DocLazyPageRightNavigation(
                    entries = navigationEntries,
                    activeAnchorId = activeAnchorId,
                    modifier = Modifier
                        .width(rightRailWidth)
                        .fillMaxHeight()
                        .padding(start = 22.dp, top = verticalPadding + 8.dp, end = 8.dp, bottom = 24.dp),
                    onSelect = { entry ->
                        targetedAnchorId = entry.id
                        navigationJob?.cancel()
                        navigationJob = coroutineScope.launch {
                            if (docLazyPageShouldAnimateNavigation(
                                    firstVisibleItemIndex = listState.firstVisibleItemIndex,
                                    targetItemIndex = entry.itemIndex,
                                )
                            ) {
                                listState.animateScrollToItem(entry.itemIndex)
                            } else {
                                listState.scrollToItem(entry.itemIndex)
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DocLazyPageRightNavigation(
    entries: List<DocLazyPageNavigationEntry>,
    activeAnchorId: String?,
    modifier: Modifier = Modifier,
    onSelect: (DocLazyPageNavigationEntry) -> Unit,
) {
    val entryByHref = remember(entries) { entries.associateBy { "#${it.id}" } }
    val demoLinks = remember(entries) {
        entries.filter { it.kind == DocPageAnchorKind.Demo }.map { entry ->
            NativeAnchorLinkSpec(key = entry.id, title = entry.title, href = "#${entry.id}")
        }
    }
    val apiLinks = remember(entries) {
        entries.filter { it.kind == DocPageAnchorKind.Api }.map { entry ->
            NativeAnchorLinkSpec(key = entry.id, title = entry.title, href = "#${entry.id}")
        }
    }
    val links = remember(demoLinks, apiLinks) {
        if (apiLinks.isEmpty()) {
            demoLinks
        } else {
            demoLinks + NativeAnchorLinkSpec(
                key = "doc-lazy-page-api",
                title = "API",
                children = apiLinks,
            )
        }
    }

    NativeAnchor(
        activeHref = activeAnchorId,
        onNavigate = { href -> entryByHref[href]?.let(onSelect) },
        modifier = modifier,
        showRail = false,
        showBackground = false,
        internalScrollable = true,
        maxHeight = 720.dp,
        links = links,
    )
}

internal fun docLazyPageActiveAnchorId(
    entries: List<DocLazyPageNavigationEntry>,
    firstVisibleItemIndex: Int,
): String? {
    if (entries.isEmpty()) return null
    return entries.lastOrNull { it.itemIndex <= firstVisibleItemIndex }?.id ?: entries.first().id
}

internal fun docLazyPageShouldAnimateNavigation(
    firstVisibleItemIndex: Int,
    targetItemIndex: Int,
): Boolean = abs(firstVisibleItemIndex - targetItemIndex) <= 4

fun DocLazyPageScope.demoCardsSection(
    key: Any,
    title: String,
    subtitle: String? = null,
    cards: List<DocDemoCardSpec>,
) {
    item(key = "$key.header", contentType = "demo-card-section-header") {
        DocLazySectionHeader(title = title, subtitle = subtitle)
    }
    cards.forEachIndexed { index, spec ->
        val anchor = docLazyDemoAnchor(
            title = spec.title,
            titleKey = spec.titleKey,
            index = index,
        )
        item(
            key = "$key.card.${spec.titleKey ?: spec.title}.$index",
            contentType = "demo-card",
            anchor = anchor,
        ) {
            DocDemoCard(spec, anchorId = anchor.id)
        }
    }
}

internal fun docLazyDemoAnchor(
    title: String,
    titleKey: String? = null,
    index: Int = 0,
): DocLazyPageAnchorSpec {
    val seed = titleKey ?: title
    return DocLazyPageAnchorSpec(
        id = "demo-${index + 1}-${docPageAnchorSlug(seed)}",
        title = title,
        titleKey = titleKey,
        kind = DocPageAnchorKind.Demo,
    )
}

@Composable
private fun DocLazySectionHeader(title: String, subtitle: String?) {
    val palette = NativeThemeDefaults.palette
    val compact = LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = demoText(title),
            color = palette.text,
            fontSize = if (compact) 20.sp else 22.sp,
            fontWeight = FontWeight.Medium,
        )
        if (subtitle != null) {
            Text(
                text = demoText(subtitle),
                color = palette.textMuted,
                fontSize = 13.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
fun DocPageHeader(title: String, subtitle: String) {
    DocDeferredMount(frameDelay = 0) {
        val palette = NativeThemeDefaults.palette
        val locale = NativeThemeDefaults.locale
        val compact = LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact
        val pageKey = LocalDemoPageKey.current
        val resolvedTitle = pageKey
            ?.let { locale.demoMessageOrNull("demo.pages.$it.title") }
            ?: demoText(title)
        val resolvedSubtitle = pageKey
            ?.let { locale.demoMessageOrNull("demo.pages.$it.subtitle") }
            ?: demoText(subtitle)
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = resolvedTitle,
                    color = palette.text,
                    fontSize = if (compact) 26.sp else 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = resolvedSubtitle,
                    color = palette.textMuted,
                    lineHeight = if (compact) 21.sp else 24.sp,
                )
            }
        }
    }
}

@Composable
fun DocSection(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val compact = LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = demoText(title),
            color = palette.text,
            fontSize = if (compact) 20.sp else 22.sp,
            fontWeight = FontWeight.Medium,
        )
        if (subtitle != null) {
            Text(
                text = demoText(subtitle),
                color = palette.textMuted,
                fontSize = 13.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Box(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun DocApiSection(
    title: String,
    rows: List<DocApiRow>,
    eventRows: List<DocApiRow> = emptyList(),
    titleKey: String? = null,
) {
    DocDeferredMount(frameDelay = 4) {
        val palette = NativeThemeDefaults.palette
        val compact = LocalNativeAdaptiveInfo.current.breakpoint == NativeBreakpoint.Compact
        val resolvedTitle = titleKey
            ?.let { key -> NativeThemeDefaults.locale.demoMessage(key, fallback = title) }
            ?: demoText(title)
        val anchorId = rememberDocPageAnchorId(prefix = "api", seed = titleKey ?: title)
        DocPageAnchorTarget(
            id = anchorId,
            title = resolvedTitle,
            kind = DocPageAnchorKind.Api,
        ) {
            SelectionContainer {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = resolvedTitle,
                        color = palette.text,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (compact) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { row -> DocApiCompactRowView(row) }
                        }
                    } else {
                        DocApiHeader()
                        rows.forEach { row -> DocApiRowView(row) }
                    }
                    if (eventRows.isNotEmpty()) {
                        Text(
                            text = demoText("Events"),
                            color = palette.text,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
                        )
                        if (compact) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                eventRows.forEach { row -> DocApiCompactRowView(row) }
                            }
                        } else {
                            DocApiHeader()
                            eventRows.forEach { row -> DocApiRowView(row) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocApiCompactRowView(row: DocApiRow) {
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, shape)
            .border(1.dp, palette.border, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DocApiCompactField(demoText("名称"), row.name, strong = true)
        DocApiCompactField(demoText("类型"), row.type)
        DocApiCompactField(demoText("默认值"), row.defaultValue)
        val resolvedDescription = row.descriptionKey
            ?.let { key -> NativeThemeDefaults.locale.demoMessage(key, fallback = row.description) }
            ?: demoText(row.description)
        DocApiCompactField(demoText("说明"), resolvedDescription)
    }
}

@Composable
private fun DocApiCompactField(label: String, value: String, strong: Boolean = false) {
    val palette = NativeThemeDefaults.palette
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            color = palette.textMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value,
            color = if (strong) palette.text else palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
            fontWeight = if (strong) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

@Composable
private fun DocApiHeader() {
    val palette = NativeThemeDefaults.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt)
            .border(1.dp, palette.border)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DocApiCell(demoText("名称"), 0.18f, true)
        DocApiCell(demoText("类型"), 0.22f, true)
        DocApiCell(demoText("默认值"), 0.2f, true)
        DocApiCell(demoText("说明"), 0.4f, true)
    }
}

@Composable
private fun DocApiRowView(row: DocApiRow) {
    val palette = NativeThemeDefaults.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.border)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DocApiCell(row.name, 0.18f)
        DocApiCell(row.type, 0.22f)
        DocApiCell(row.defaultValue, 0.2f)
        val resolvedDescription = row.descriptionKey
            ?.let { key -> NativeThemeDefaults.locale.demoMessage(key, fallback = row.description) }
            ?: demoText(row.description)
        DocApiCell(resolvedDescription, 0.4f)
    }
}

@Composable
private fun RowScope.DocApiCell(text: String, weight: Float, header: Boolean = false) {
    val palette = NativeThemeDefaults.palette
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        color = if (header) palette.text else palette.textMuted,
        fontWeight = if (header) FontWeight.Medium else FontWeight.Normal,
        fontSize = if (header) 13.sp else 12.sp,
        lineHeight = 20.sp,
    )
}

@Composable
fun DocCardGrid(cards: @Composable () -> List<DocDemoCardSpec>) {
    DocDeferredMount(frameDelay = 2) {
        val cardList = cards()
        DocRegisterDemoCards(cardList)
        val revealCount = rememberProgressiveCardCount(
            total = cardList.size,
            initial = 2,
            chunkSize = 2,
            frameDelay = 1,
        )
        val visibleCards = remember(cardList, revealCount) { cardList.take(revealCount) }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useTwoColumns = maxWidth >= 960.dp
            if (!useTwoColumns) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    visibleCards.forEachIndexed { index, spec ->
                        DocDemoCard(spec, anchorId = docDemoAnchorId(spec, index))
                    }
                }
            } else {
                NativeGrid(
                    modifier = Modifier.fillMaxWidth(),
                    cols = 2,
                    xGap = 16.dp,
                ) {
                    NativeGridItem {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            visibleCards.withIndex()
                                .filter { (index, _) -> index % 2 == 0 }
                                .forEach { (index, spec) ->
                                    DocDemoCard(spec, anchorId = docDemoAnchorId(spec, index))
                                }
                        }
                    }
                    NativeGridItem {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            visibleCards.withIndex()
                                .filter { (index, _) -> index % 2 == 1 }
                                .forEach { (index, spec) ->
                                    DocDemoCard(spec, anchorId = docDemoAnchorId(spec, index))
                                }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocCardColumn(
    initial: Int = 3,
    chunkSize: Int = 2,
    frameDelay: Int = 1,
    cards: @Composable () -> List<DocDemoCardSpec>,
) {
    DocDeferredMount(frameDelay = 2) {
        val cardList = cards()
        DocRegisterDemoCards(cardList)
        val revealCount = rememberProgressiveCardCount(
            total = cardList.size,
            initial = initial,
            chunkSize = chunkSize,
            frameDelay = frameDelay,
        )
        val visibleCards = remember(cardList, revealCount) { cardList.take(revealCount) }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            visibleCards.forEachIndexed { index, spec ->
                DocDemoCard(spec, anchorId = docDemoAnchorId(spec, index))
            }
        }
    }
}

@Composable
private fun rememberProgressiveCardCount(
    total: Int,
    initial: Int,
    chunkSize: Int,
    frameDelay: Int = 0,
): Int {
    var revealCount by rememberSaveable(total, initial, chunkSize) {
        mutableStateOf(min(total, initial))
    }

    LaunchedEffect(total, initial, chunkSize, frameDelay) {
        val initialCount = min(total, initial)
        if (revealCount < initialCount) {
            revealCount = initialCount
        }
        if (revealCount >= total) return@LaunchedEffect
        while (revealCount < total) {
            repeat(frameDelay.coerceAtLeast(1)) { demoAwaitUiFrame() }
            revealCount = min(total, revealCount + chunkSize)
        }
    }

    return revealCount
}

@Composable
internal fun DocDemoCard(
    spec: DocDemoCardSpec,
    targeted: Boolean = false,
    anchorId: String? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val codeShape = RoundedCornerShape(metrics.radiusMedium)
    var showCode by remember(spec.title) { mutableStateOf(false) }
    val codeText = remember(spec) { spec.code() }
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val pushMessage = LocalDemoMessageDispatcher.current
    val copiedMessage = demoText("已复制到剪贴板")
    val copyFailedMessage = demoText("复制失败")
    val resolvedTitle = spec.titleKey
        ?.let { key -> NativeThemeDefaults.locale.demoMessage(key, fallback = spec.title) }
        ?: demoText(spec.title)
    val resolvedAnchorId = anchorId ?: rememberDocPageAnchorId(prefix = "demo", seed = spec.titleKey ?: spec.title)
    DocPageAnchorTarget(
        id = resolvedAnchorId,
        title = resolvedTitle,
        kind = DocPageAnchorKind.Demo,
        register = anchorId == null,
    ) {
        val pageAnchorState = LocalDocPageAnchorState.current
        val targetedByAnchor = pageAnchorState?.targetedHref == "#$resolvedAnchorId"
        val targetedByLazyNavigation = LocalDocLazyPageTargetedAnchorId.current == resolvedAnchorId
        NativeCard(
            modifier = Modifier.fillMaxWidth(),
            title = resolvedTitle,
            size = NativeCardSize.Small,
            targeted = targeted || targetedByAnchor || targetedByLazyNavigation,
            headerExtra = {
                NativeTooltip(tooltip = demoText("复制代码")) {
                    NativeButton(
                        text = "",
                        level = NativeButtonLevel.Text,
                        size = NativeSize.Small,
                        circle = true,
                        icon = { DemoXIcon("ionicons5:CopyOutline", size = 15.dp, tint = palette.textMuted) },
                        onClick = {
                            // Web 剪贴板必须保留在原始点击回调内，否则浏览器会拒绝权限。
                            runCatching { clipboardManager.setText(AnnotatedString(codeText)) }
                                .onSuccess {
                                    pushMessage?.invoke(
                                        NativeMessageItem(
                                            content = copiedMessage,
                                            type = NativeMessageType.Success,
                                        ),
                                    )
                                }
                                .onFailure {
                                    pushMessage?.invoke(
                                        NativeMessageItem(
                                            content = copyFailedMessage,
                                            type = NativeMessageType.Error,
                                        ),
                                    )
                                }
                        },
                    )
                }
                NativeTooltip(tooltip = if (showCode) demoText("隐藏代码") else demoText("查看代码")) {
                    NativeButton(
                        text = "",
                        level = NativeButtonLevel.Text,
                        size = NativeSize.Small,
                        circle = true,
                        icon = { DemoXIcon("ionicons5:CodeOutline", size = 15.dp, tint = palette.textMuted) },
                        onClick = { showCode = !showCode },
                    )
                }
            },
        ) {
            if (spec.description.isNotBlank()) {
                val resolvedDescription = spec.descriptionKey
                    ?.let { key -> NativeThemeDefaults.locale.demoMessage(key, fallback = spec.description) }
                    ?: demoText(spec.description)
                Text(
                    text = resolvedDescription,
                    color = palette.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 21.sp,
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val columnScope = this
                CompositionLocalProvider(LocalContentColor provides palette.text) {
                    spec.content(columnScope)
                }
            }
            NativeCollapseTransition(show = showCode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.cardAlt, codeShape)
                        .border(1.dp, palette.border, codeShape)
                        .padding(10.dp),
                ) {
                    NativeCode(
                        code = codeText,
                        modifier = Modifier.fillMaxWidth(),
                        language = "kotlin",
                        trim = false,
                        fontSize = 12.sp,
                        style = TextStyle(lineHeight = 20.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DocRegisterDemoCards(cards: List<DocDemoCardSpec>) {
    val registry = LocalDocPageAnchorRegistry.current ?: return
    val registrations = cards.mapIndexed { index, spec ->
        DocPageAnchorRegistration(
            sourceKey = "demo:${docDemoAnchorId(spec, index)}",
            id = docDemoAnchorId(spec, index),
            title = spec.titleKey
                ?.let { key -> NativeThemeDefaults.locale.demoMessage(key, fallback = spec.title) }
                ?: demoText(spec.title),
            kind = DocPageAnchorKind.Demo,
        )
    }
    SideEffect {
        registrations.forEach { registration ->
            registry.register(
                sourceKey = registration.sourceKey,
                id = registration.id,
                title = registration.title,
                kind = registration.kind,
            )
        }
    }
    DisposableEffect(registry, registrations.map { it.sourceKey }) {
        onDispose {
            registrations.forEach { registration -> registry.unregister(registration.sourceKey) }
        }
    }
}

@Composable
private fun DocPageAnchorTarget(
    id: String,
    title: String,
    kind: DocPageAnchorKind,
    register: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val registry = LocalDocPageAnchorRegistry.current
    val sourceKey = remember(id, kind) { "${kind.name.lowercase()}:$id" }
    if (registry != null && register) {
        SideEffect {
            registry.register(
                sourceKey = sourceKey,
                id = id,
                title = title,
                kind = kind,
            )
        }
        DisposableEffect(registry, sourceKey) {
            onDispose { registry.unregister(sourceKey) }
        }
    }
    if (registry != null) {
        NativeAnchorTarget(id = id, modifier = Modifier.fillMaxWidth(), content = content)
    } else {
        Box(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

private data class DocPageAnchorRegistration(
    val sourceKey: String,
    val id: String,
    val title: String,
    val kind: DocPageAnchorKind,
)

@Composable
private fun rememberDocPageAnchorId(prefix: String, seed: String): String {
    val registry = LocalDocPageAnchorRegistry.current
    return remember(registry, prefix, seed) {
        "$prefix-${docPageAnchorSlug(seed)}-${nextDocPageAnchorSerial()}"
    }
}

private fun docDemoAnchorId(spec: DocDemoCardSpec, index: Int): String {
    return "demo-${index + 1}-${docPageAnchorSlug(spec.titleKey ?: spec.title)}"
}

private var docPageAnchorSerial = 0

private fun nextDocPageAnchorSerial(): Int {
    docPageAnchorSerial += 1
    return docPageAnchorSerial
}

private fun docPageAnchorSlug(value: String): String {
    val slug = buildString {
        value.lowercase().forEach { char ->
            when {
                char in 'a'..'z' || char in '0'..'9' -> append(char)
                char == '-' || char == '_' -> append('-')
                char == '.' || char == ' ' || char == '/' -> append('-')
            }
        }
    }.trim('-').replace(Regex("-+"), "-")
    return slug.ifBlank {
        val hash = value.hashCode().toUInt().toString(16)
        "section-$hash"
    }
}

@Composable
fun DocDemoRow(
    spacing: Dp = 10.dp,
    align: NativeSpaceAlign? = NativeSpaceAlign.Center,
    content: @Composable () -> Unit,
) {
    NativeSpace(horizontalSize = spacing, verticalSize = 10.dp, align = align, content = content)
}

@Composable
private fun DocDeferredMount(
    frameDelay: Int,
    content: @Composable () -> Unit,
) {
    var mounted by rememberSaveable(frameDelay) { mutableStateOf(frameDelay <= 0) }

    LaunchedEffect(frameDelay) {
        if (mounted) return@LaunchedEffect
        repeat(frameDelay) {
            demoAwaitUiFrame()
        }
        mounted = true
    }

    if (mounted) {
        content()
    }
}

@Composable
fun DocTabsPanel(title: String, desc: String) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val panelShape = RoundedCornerShape(metrics.radiusMedium)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardAlt, panelShape)
            .border(1.dp, palette.border, panelShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(demoText(title), color = palette.text, fontWeight = FontWeight.Medium)
        Text(demoText(desc), color = palette.textMuted, fontSize = 12.sp)
    }
}

@Composable
fun MiniPlusGlyph(color: Color) {
    Canvas(modifier = Modifier.size(13.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(cx, 1.8f),
            end = androidx.compose.ui.geometry.Offset(cx, size.height - 1.8f),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(1.8f, cy),
            end = androidx.compose.ui.geometry.Offset(size.width - 1.8f, cy),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun SparkGlyph(color: Color) {
    Canvas(modifier = Modifier.size(10.dp)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width / 2f, 0.8f),
            end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height - 0.8f),
            strokeWidth = 1.7f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(0.8f, size.height / 2f),
            end = androidx.compose.ui.geometry.Offset(size.width - 0.8f, size.height / 2f),
            strokeWidth = 1.7f,
            cap = StrokeCap.Round,
        )
    }
}
