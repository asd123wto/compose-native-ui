package xyz.labmem.nativeui.demo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

data class DocApiRow(
    val name: String,
    val type: String,
    val defaultValue: String,
    val description: String,
)

data class DocDemoCardSpec(
    val title: String,
    val description: String,
    val code: () -> String,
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

@Composable
fun DocLazyPage(content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
fun DocPageHeader(title: String, subtitle: String) {
    DocDeferredMount(frameDelay = 0) {
        val palette = NativeThemeDefaults.palette
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = title,
                    color = palette.text,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(text = subtitle, color = palette.textMuted)
            }
        }
    }
}

@Composable
fun DocIntroSection(
    summary: String,
    notes: List<String> = emptyList(),
) {
    DocDeferredMount(frameDelay = 1) {
        val palette = NativeThemeDefaults.palette
        NativeSection(title = "组件说明", subtitle = null) {
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = summary, color = palette.text)
                    notes.forEachIndexed { index, note ->
                        Text(
                            text = "${index + 1}. $note",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DocSummarySection(summary: String, highlights: List<String>) {
    DocDeferredMount(frameDelay = 5) {
        val palette = NativeThemeDefaults.palette
        NativeSection(title = "概括", subtitle = null) {
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = summary, color = palette.text)
                    highlights.forEachIndexed { index, item ->
                        Text(
                            text = "${index + 1}. $item",
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DocApiSection(
    title: String,
    rows: List<DocApiRow>,
    eventRows: List<DocApiRow> = emptyList(),
) {
    DocDeferredMount(frameDelay = 4) {
        val palette = NativeThemeDefaults.palette
        NativeSection(title = title, subtitle = "参数") {
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    DocApiHeader()
                    rows.forEach { row -> DocApiRowView(row) }
                    if (eventRows.isNotEmpty()) {
                        Text(
                            text = "事件",
                            color = palette.text,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
                        )
                        DocApiHeader()
                        eventRows.forEach { row -> DocApiRowView(row) }
                    }
                }
            }
        }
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
        DocApiCell("参数名", 0.18f, true)
        DocApiCell("类型", 0.22f, true)
        DocApiCell("默认值", 0.2f, true)
        DocApiCell("说明", 0.4f, true)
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
        DocApiCell(row.description, 0.4f)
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
        fontSize = 12.sp,
    )
}

@Composable
fun DocCardGrid(cards: @Composable () -> List<DocDemoCardSpec>) {
    DocDeferredMount(frameDelay = 2) {
        val cardList = cards()
        val revealCount = rememberProgressiveCardCount(
            total = cardList.size,
            initial = 2,
            chunkSize = 2,
            frameDelay = 1,
        )
        val visibleCards = remember(cardList, revealCount) { cardList.take(revealCount) }
        val leftCards = remember(visibleCards) { visibleCards.filterIndexed { index, _ -> index % 2 == 0 } }
        val rightCards = remember(visibleCards) { visibleCards.filterIndexed { index, _ -> index % 2 == 1 } }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                leftCards.forEach { spec ->
                    DocDemoCard(spec)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rightCards.forEach { spec ->
                    DocDemoCard(spec)
                }
            }
        }
    }
}

@Composable
fun DocCardColumn(cards: @Composable () -> List<DocDemoCardSpec>) {
    DocDeferredMount(frameDelay = 2) {
        val cardList = cards()
        val revealCount = rememberProgressiveCardCount(
            total = cardList.size,
            initial = 3,
            chunkSize = 2,
            frameDelay = 1,
        )
        val visibleCards = remember(cardList, revealCount) { cardList.take(revealCount) }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            visibleCards.forEach { spec ->
                DocDemoCard(spec)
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
    var revealCount by remember(total, initial, chunkSize) {
        mutableIntStateOf(min(total, initial))
    }

    LaunchedEffect(total, initial, chunkSize, frameDelay) {
        revealCount = min(total, initial)
        repeat(frameDelay.coerceAtLeast(0)) {
            withFrameNanos { }
        }
        while (revealCount < total) {
            withFrameNanos { }
            revealCount = min(total, revealCount + chunkSize)
        }
    }

    return revealCount
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DocDemoCard(spec: DocDemoCardSpec) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val cardShape = RoundedCornerShape(metrics.radiusLarge)
    val codeShape = RoundedCornerShape(metrics.radiusMedium)
    var showCode by remember(spec.title) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.card, cardShape)
            .border(1.dp, palette.border, cardShape)
            .padding(14.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(spec.title, color = palette.text, fontWeight = FontWeight.Medium)
            NativeButton(
                text = if (showCode) "隐藏代码" else "查看代码",
                level = NativeButtonLevel.Secondary,
                size = NativeSize.Small,
                onClick = { showCode = !showCode },
            )
        }
        Text(
            text = spec.description,
            color = palette.textMuted,
            fontSize = 12.sp,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = spec.content,
        )
        AnimatedVisibility(visible = showCode) {
            val codeText = remember(spec) { spec.code() }
            SelectionContainer {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.cardAlt, codeShape)
                        .border(1.dp, palette.border, codeShape)
                        .padding(10.dp),
                ) {
                    Text(
                        text = codeText,
                        color = palette.text,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun DocDemoRow(
    spacing: Dp = 10.dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun DocDeferredMount(
    frameDelay: Int,
    content: @Composable () -> Unit,
) {
    var mounted by remember(frameDelay) { mutableStateOf(frameDelay <= 0) }

    LaunchedEffect(frameDelay) {
        if (frameDelay <= 0) {
            mounted = true
            return@LaunchedEffect
        }
        mounted = false
        repeat(frameDelay) {
            withFrameNanos { }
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
        Text(title, color = palette.text, fontWeight = FontWeight.Medium)
        Text(desc, color = palette.textMuted, fontSize = 12.sp)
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
