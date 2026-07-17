package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*

private fun watermarkDemoTitleKey(id: String): String = "demo.watermark.demos.$id.title"

private fun watermarkDemoDescriptionKey(id: String): String = "demo.watermark.demos.$id.description"

private fun watermarkApiSectionKey(id: String): String = "demo.watermark.apiSections.$id"

@Composable
private fun watermarkMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.watermark.$key", fallback = fallback)
}

private fun watermarkApiRow(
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
    descriptionKey = "demo.watermark.api.$section.$key",
)

@Composable
fun WatermarkPageAdvanced() {
    DocPageHeader(
        title = "水印 Watermark",
        subtitle = "出现在钱上的时候比较可爱。",
    )

    DocSection(title = "演示") {
        DocCardColumn {
            listOf(
                watermarkCard("basic", "基本用法", "", watermarkBasicCode()) {
                    WatermarkBasicDemo()
                },
                watermarkCard("fullscreen", "全屏幕", "可以打开全屏，这样显得很专业。", watermarkFullscreenCode()) {
                    WatermarkFullscreenDemo()
                },
                watermarkCard("image", "图片", "放点图。跨平台 demo 使用打包的 Compose Resource，避免运行环境和跨域策略影响展示。", watermarkImageCode()) {
                    WatermarkImageDemo()
                },
                watermarkCard(
                    id = "multiline",
                    title = "多行文本",
                    description = "自 2.38.2 起，支持由 \\n 分割的多行文本。水印支持显示多行文本内容。",
                    code = watermarkMultilineCode(),
                ) {
                    WatermarkMultilineDemo()
                },
                watermarkCard("custom", "自定义水印", "通过配置自定义参数来预览水印效果。", watermarkCustomCode()) {
                    WatermarkCustomDemo()
                },
                watermarkCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.watermark 覆盖默认文字颜色和字体。", watermarkThemeCode()) {
                    WatermarkThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeWatermark Props",
        titleKey = watermarkApiSectionKey("props"),
        rows = listOf(
            watermarkApiRow("props", "content", "content", "String?", "null", "水印文本；支持用 \\n 分割多行文本。"),
            watermarkApiRow("props", "image", "image", "String?", "null", "水印图片路径；支持 Compose Resource URI、http/https、file URI 和本地文件路径。"),
            watermarkApiRow("props", "cross", "cross", "Boolean", "false", "是否绘制交错水印，第二组 tile 会偏移 width / 2 与 height / 2。"),
            watermarkApiRow("props", "debug", "debug", "Boolean", "false", "是否显示水印 tile 调试边框。"),
            watermarkApiRow("props", "fullscreen", "fullscreen", "Boolean", "false", "无 contentSlot 且存在 NativeWatermarkOverlayHost 时覆盖当前窗口；否则填充当前组合区域。"),
            watermarkApiRow("props", "width", "width", "Dp", "32.dp", "单个水印区域宽度。"),
            watermarkApiRow("props", "height", "height", "Dp", "32.dp", "单个水印区域高度。"),
            watermarkApiRow("props", "zIndex", "zIndex", "Float", "10f", "覆盖层 zIndex。"),
            watermarkApiRow("props", "xGap", "xGap", "Dp", "0.dp", "水印区域之间的水平间隔。"),
            watermarkApiRow("props", "yGap", "yGap", "Dp", "0.dp", "水印区域之间的垂直间隔。"),
            watermarkApiRow("props", "xOffset", "xOffset", "Dp", "0.dp", "水印内容在 tile 内的水平偏移。"),
            watermarkApiRow("props", "yOffset", "yOffset", "Dp", "0.dp", "水印内容在 tile 内的垂直偏移。"),
            watermarkApiRow("props", "rotate", "rotate", "Float", "0f", "单个水印内容的旋转角度。"),
            watermarkApiRow("props", "globalRotate", "globalRotate", "Float", "0f", "整个水印覆盖层的整体旋转角度。"),
            watermarkApiRow("props", "textAlign", "textAlign", "NativeWatermarkTextAlign", "Left", "多行文本对齐方式：Left / Center / Right。"),
            watermarkApiRow("props", "selectable", "selectable", "Boolean", "true", "被水印覆盖的文本是否可选中；false 时用 DisableSelection 包裹 contentSlot。"),
            watermarkApiRow("props", "fontSize", "fontSize", "Dp", "14.dp", "水印文字大小。"),
            watermarkApiRow("props", "fontFamily", "fontFamily", "FontFamily?", "null", "水印字体；为空时使用主题 token。"),
            watermarkApiRow("props", "fontStyle", "fontStyle", "NativeWatermarkFontStyle", "Normal", "文字风格：Normal / Italic / Oblique；Oblique 在 Compose 中近似为 Italic。"),
            watermarkApiRow("props", "fontWeight", "fontWeight", "Int", "400", "文字字重。"),
            watermarkApiRow("props", "fontColor", "fontColor", "Color?", "null", "文字颜色；为空时使用主题 token 的 rgba(128,128,128,.3) 近似值。"),
            watermarkApiRow("props", "lineHeight", "lineHeight", "Dp", "14.dp", "多行文本行高。"),
            watermarkApiRow("props", "imageWidth", "imageWidth", "Dp?", "null", "水印图片绘制宽度；只设宽度时按图片比例推导高度。"),
            watermarkApiRow("props", "imageHeight", "imageHeight", "Dp?", "null", "水印图片绘制高度；只设高度时按图片比例推导宽度。"),
            watermarkApiRow("props", "imageOpacity", "imageOpacity", "Float", "1f", "水印图片不透明度，范围会限制在 0 到 1。"),
            watermarkApiRow("props", "style", "style", "NativeWatermarkStyle", "NativeWatermarkStyle()", "按 root、content、overlay 公开 part 和 fullscreen/image 状态解析局部 Modifier。"),
            watermarkApiRow("props", "interactions", "interactions", "NativeWatermarkInteractions", "NativeWatermarkInteractions()", "为 root、content、overlay 绑定语义交互；默认空定制保持水印层指针穿透。"),
            watermarkApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = watermarkApiSectionKey("usage"),
        rows = listOf(
            watermarkApiRow("usage", "contentSlot", "contentSlot", "@Composable BoxScope.() -> Unit", "null", "默认内容 slot；水印层会覆盖在它上方。"),
            watermarkApiRow("usage", "overlayHost", "NativeWatermarkOverlayHost", "@Composable", "-", "推荐放在应用根部，为 fullscreen 水印提供同窗口覆盖层。"),
            watermarkApiRow("usage", "overlayHostState", "rememberNativeWatermarkOverlayHostState", "NativeWatermarkOverlayHostState", "-", "需要外部管理覆盖层生命周期时传给 NativeWatermarkOverlayHost；普通用法可省略。"),
            watermarkApiRow("usage", "tokens", "NativeComponentThemeOverrides.watermark", "((NativeWatermarkTokens) -> NativeWatermarkTokens)?", "null", "可覆盖默认水印文字颜色和字体。"),
            watermarkApiRow("usage", "drawing", "Canvas tiles", "-", "-", "Naive 用 canvas 生成 CSS 背景图；Compose 侧直接在 Canvas 中重复绘制 tile。"),
            watermarkApiRow("usage", "imageLoading", "image loading", "resource / URL / file / local path", "-", "各平台通过 NativeImage 后端读取图片字节；Web 远程 URL 仍受浏览器 CORS 限制，打包资源不受影响。"),
            watermarkApiRow("usage", "cssFont", "fontVariant / fontStretch", "-", "-", "Naive 的 font-variant、font-stretch 和 CSS 字符串字体能力未暴露；Compose 使用 FontFamily、FontStyle、FontWeight 表达。"),
            watermarkApiRow("usage", "fullscreenSlot", "fullscreen + host", "NativeWatermarkOverlayHost", "-", "全屏水印通过同窗口 overlay host 绘制，不使用 Popup，因此不会拦截底层控件点击。"),
            watermarkApiRow("usage", "events", "Events", "-", "-", "Watermark 没有事件回调。"),
            watermarkApiRow("usage", "methods", "Methods", "-", "-", "Watermark 没有命令式方法或 controller。"),
        ),
    )
}

private fun watermarkCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = watermarkDemoTitleKey(id),
    descriptionKey = watermarkDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun WatermarkBasicDemo() {
    NativeWatermark(
        content = watermarkMessage("samples.secret", "核心机密"),
        cross = true,
        selectable = true,
        fontSize = 16.dp,
        lineHeight = 16.dp,
        width = 192.dp,
        height = 128.dp,
        xOffset = 12.dp,
        yOffset = 28.dp,
        rotate = -15f,
    ) {
        WatermarkSampleTable()
    }
}

@Composable
private fun WatermarkFullscreenDemo() {
    var show by remember { mutableStateOf(false) }
    val isEn = NativeThemeDefaults.locale.localeTag.startsWith("en")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NativeSwitch(value = show, onValueChange = { show = it == true })
        if (show) {
            NativeWatermark(
                content = watermarkMessage("samples.fullscreenText", "大家艰苦一下，一切都会有的"),
                cross = true,
                fullscreen = true,
                fontSize = 16.dp,
                lineHeight = 16.dp,
                width = 384.dp,
                height = 384.dp,
                xOffset = 12.dp,
                yOffset = if (isEn) 80.dp else 60.dp,
                rotate = -15f,
            )
        }
    }
}

@Composable
private fun WatermarkImageDemo() {
    var show by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NativeSwitch(value = show, onValueChange = { show = it == true })
        if (show) {
            NativeWatermark(
                image = DemoImageAssets.akioni,
                cross = true,
                fullscreen = true,
                fontSize = 16.dp,
                lineHeight = 16.dp,
                width = 384.dp,
                height = 384.dp,
                xOffset = 12.dp,
                imageWidth = 64.dp,
                imageOpacity = 0.24f,
            )
        }
    }
}

@Composable
private fun WatermarkMultilineDemo() {
    val content = watermarkMessage("samples.multilineContent", "Naive UI\n有点意思...")
    NativeWatermark(
        content = content,
        cross = true,
        selectable = true,
        fontSize = 16.dp,
        lineHeight = 16.dp,
        width = 192.dp,
        height = 128.dp,
        xOffset = 12.dp,
        yOffset = 28.dp,
        rotate = -15f,
    ) {
        WatermarkSampleTable()
    }
}

@Composable
private fun WatermarkCustomDemo() {
    val initialContent = watermarkMessage("samples.customContent", "水印\n自定义水印")
    var content by remember { mutableStateOf(initialContent) }
    var fontSize by remember { mutableStateOf(16.0) }
    var rotate by remember { mutableFloatStateOf(-15f) }
    var fontColor by remember { mutableStateOf("rgba(128, 128, 128, .3)") }
    var cross by remember { mutableStateOf(true) }
    var fontStyle by remember { mutableStateOf("normal") }
    var fontWeight by remember { mutableStateOf(400.0) }
    var globalRotate by remember { mutableFloatStateOf(0f) }
    var lineHeight by remember { mutableStateOf(16.0) }
    var height by remember { mutableStateOf(128.0) }
    var width by remember { mutableStateOf(192.0) }
    var xGap by remember { mutableStateOf(0.0) }
    var yGap by remember { mutableStateOf(0.0) }
    var xOffset by remember { mutableStateOf(12.0) }
    var yOffset by remember { mutableStateOf(28.0) }
    var zIndex by remember { mutableStateOf(10.0) }
    var textAlign by remember { mutableStateOf("left") }
    val palette = NativeThemeDefaults.palette
    val shape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val compact = maxWidth < 980.dp
        if (compact) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                WatermarkCustomPreview(
                    content = content,
                    cross = cross,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    width = width,
                    height = height,
                    xOffset = xOffset,
                    yOffset = yOffset,
                    rotate = rotate,
                    fontColor = parseWatermarkColor(fontColor),
                    fontStyle = fontStyle.toWatermarkFontStyle(),
                    fontWeight = fontWeight.toInt(),
                    globalRotate = globalRotate,
                    xGap = xGap,
                    yGap = yGap,
                    zIndex = zIndex.toFloat(),
                    textAlign = textAlign.toWatermarkTextAlign(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.cardAlt, shape)
                        .border(1.dp, palette.border, shape)
                        .padding(14.dp),
                ) {
                    WatermarkControls(
                        content = content,
                        onContentChange = { content = it },
                        fontSize = fontSize,
                        onFontSizeChange = { fontSize = it },
                        rotate = rotate,
                        onRotateChange = { rotate = it },
                        fontColor = fontColor,
                        onFontColorChange = { fontColor = it },
                        cross = cross,
                        onCrossChange = { cross = it },
                        fontStyle = fontStyle,
                        onFontStyleChange = { fontStyle = it },
                        fontWeight = fontWeight,
                        onFontWeightChange = { fontWeight = it },
                        globalRotate = globalRotate,
                        onGlobalRotateChange = { globalRotate = it },
                        lineHeight = lineHeight,
                        onLineHeightChange = { lineHeight = it },
                        height = height,
                        onHeightChange = { height = it },
                        width = width,
                        onWidthChange = { width = it },
                        xGap = xGap,
                        onXGapChange = { xGap = it },
                        yGap = yGap,
                        onYGapChange = { yGap = it },
                        xOffset = xOffset,
                        onXOffsetChange = { xOffset = it },
                        yOffset = yOffset,
                        onYOffsetChange = { yOffset = it },
                        zIndex = zIndex,
                        onZIndexChange = { zIndex = it },
                        textAlign = textAlign,
                        onTextAlignChange = { textAlign = it },
                    )
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                WatermarkCustomPreview(
                    modifier = Modifier.weight(1f),
                    content = content,
                    cross = cross,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    width = width,
                    height = height,
                    xOffset = xOffset,
                    yOffset = yOffset,
                    rotate = rotate,
                    fontColor = parseWatermarkColor(fontColor),
                    fontStyle = fontStyle.toWatermarkFontStyle(),
                    fontWeight = fontWeight.toInt(),
                    globalRotate = globalRotate,
                    xGap = xGap,
                    yGap = yGap,
                    zIndex = zIndex.toFloat(),
                    textAlign = textAlign.toWatermarkTextAlign(),
                )
                Box(
                    modifier = Modifier
                        .width(360.dp)
                        .background(palette.cardAlt, shape)
                        .border(1.dp, palette.border, shape)
                        .padding(14.dp),
                ) {
                    WatermarkControls(
                        content = content,
                        onContentChange = { content = it },
                        fontSize = fontSize,
                        onFontSizeChange = { fontSize = it },
                        rotate = rotate,
                        onRotateChange = { rotate = it },
                        fontColor = fontColor,
                        onFontColorChange = { fontColor = it },
                        cross = cross,
                        onCrossChange = { cross = it },
                        fontStyle = fontStyle,
                        onFontStyleChange = { fontStyle = it },
                        fontWeight = fontWeight,
                        onFontWeightChange = { fontWeight = it },
                        globalRotate = globalRotate,
                        onGlobalRotateChange = { globalRotate = it },
                        lineHeight = lineHeight,
                        onLineHeightChange = { lineHeight = it },
                        height = height,
                        onHeightChange = { height = it },
                        width = width,
                        onWidthChange = { width = it },
                        xGap = xGap,
                        onXGapChange = { xGap = it },
                        yGap = yGap,
                        onYGapChange = { yGap = it },
                        xOffset = xOffset,
                        onXOffsetChange = { xOffset = it },
                        yOffset = yOffset,
                        onYOffsetChange = { yOffset = it },
                        zIndex = zIndex,
                        onZIndexChange = { zIndex = it },
                        textAlign = textAlign,
                        onTextAlignChange = { textAlign = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun WatermarkThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    watermark = { tokens ->
                        tokens.copy(
                            fontColor = Color(0xFF0F766E).copy(alpha = 0.28f),
                            fontFamily = FontFamily.Monospace,
                        )
                    },
                ),
            ),
        ),
    ) {
        NativeWatermark(
            content = "NativeUI",
            cross = true,
            fontSize = 18.dp,
            lineHeight = 18.dp,
            width = 180.dp,
            height = 96.dp,
            xOffset = 12.dp,
            yOffset = 28.dp,
            rotate = -18f,
        ) {
            WatermarkSampleTable()
        }
    }
}

@Composable
private fun WatermarkCustomPreview(
    content: String,
    cross: Boolean,
    fontSize: Double,
    lineHeight: Double,
    width: Double,
    height: Double,
    xOffset: Double,
    yOffset: Double,
    rotate: Float,
    fontColor: Color,
    fontStyle: NativeWatermarkFontStyle,
    fontWeight: Int,
    globalRotate: Float,
    xGap: Double,
    yGap: Double,
    zIndex: Float,
    textAlign: NativeWatermarkTextAlign,
    modifier: Modifier = Modifier,
) {
    NativeWatermark(
        modifier = modifier,
        content = content,
        cross = cross,
        selectable = true,
        fontSize = fontSize.dp,
        lineHeight = lineHeight.dp,
        width = width.dp,
        height = height.dp,
        xOffset = xOffset.dp,
        yOffset = yOffset.dp,
        rotate = rotate,
        fontColor = fontColor,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        globalRotate = globalRotate,
        xGap = xGap.dp,
        yGap = yGap.dp,
        zIndex = zIndex,
        textAlign = textAlign,
    ) {
        NativeSpace(vertical = true, verticalSize = 14.dp, stretchCrossAxis = true) {
            SelectionContainer {
                NativeH4(
                    text = watermarkMessage(
                        "samples.customParagraph",
                        "底层逻辑是打通信息屏障，创建行业新生态。顶层设计时聚焦用户感知赛道，通过差异化和颗粒度达到引爆点。交付价值是在垂直领域采取复用大发达成持久收益。抽离透传归因分析作为抓手为产品赋能，体验度量作为闭环的评判标准。",
                    ),
                    prefix = NativeTypographyHeadingPrefix.Bar,
                )
            }
            WatermarkSampleTable(custom = true)
            NativeImage(
                src = DemoImageAssets.carousel4,
                height = 180.dp,
                previewDisabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)),
            )
        }
    }
}

@Composable
private fun WatermarkControls(
    content: String,
    onContentChange: (String) -> Unit,
    fontSize: Double,
    onFontSizeChange: (Double) -> Unit,
    rotate: Float,
    onRotateChange: (Float) -> Unit,
    fontColor: String,
    onFontColorChange: (String) -> Unit,
    cross: Boolean,
    onCrossChange: (Boolean) -> Unit,
    fontStyle: String,
    onFontStyleChange: (String) -> Unit,
    fontWeight: Double,
    onFontWeightChange: (Double) -> Unit,
    globalRotate: Float,
    onGlobalRotateChange: (Float) -> Unit,
    lineHeight: Double,
    onLineHeightChange: (Double) -> Unit,
    height: Double,
    onHeightChange: (Double) -> Unit,
    width: Double,
    onWidthChange: (Double) -> Unit,
    xGap: Double,
    onXGapChange: (Double) -> Unit,
    yGap: Double,
    onYGapChange: (Double) -> Unit,
    xOffset: Double,
    onXOffsetChange: (Double) -> Unit,
    yOffset: Double,
    onYOffsetChange: (Double) -> Unit,
    zIndex: Double,
    onZIndexChange: (Double) -> Unit,
    textAlign: String,
    onTextAlignChange: (String) -> Unit,
) {
    val normalLabel = watermarkMessage("samples.styleNormal", "正常")
    val italicLabel = watermarkMessage("samples.styleItalic", "斜体")
    val obliqueLabel = watermarkMessage("samples.styleOblique", "倾斜")
    val leftLabel = watermarkMessage("samples.alignLeft", "左对齐")
    val centerLabel = watermarkMessage("samples.alignCenter", "居中")
    val rightLabel = watermarkMessage("samples.alignRight", "右对齐")
    NativeForm(labelPlacement = NativeFormLabelPlacement.Top, showFeedback = false) {
        NativeFormItem(label = watermarkMessage("samples.contentLabel", "水印内容")) {
            NativeTextArea(
                value = content,
                onValueChange = onContentChange,
                placeholder = watermarkMessage("samples.contentPlaceholder", "请输入水印内容"),
                rows = 2,
                resizable = false,
            )
        }
        NativeGrid(cols = 2, xGap = 12.dp, yGap = 2.dp) {
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.fontSize", "字体大小")) {
                    NumberControl(fontSize, onFontSizeChange, min = 8.0, max = 32.0)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.fontColor", "字体颜色")) {
                    NativeColorPicker(value = fontColor, onValueChange = { onFontColorChange(it ?: fontColor) })
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.fontStyle", "字体风格")) {
                    NativeSelect(
                        options = listOf(
                            NativeSelectOption(normalLabel, "normal"),
                            NativeSelectOption(italicLabel, "italic"),
                            NativeSelectOption(obliqueLabel, "oblique"),
                        ),
                        value = fontStyle,
                        onValueChange = { if (it != null) onFontStyleChange(it) },
                    )
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.fontWeight", "字重")) {
                    NumberControl(fontWeight, onFontWeightChange, min = 100.0, max = 900.0, step = 100.0, precision = 0)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.cross", "是否跨越边界")) {
                    NativeSwitch(value = cross, onValueChange = { onCrossChange(it == true) })
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.rotate", "旋转角度")) {
                    SliderControl(value = rotate, onValueChange = onRotateChange, min = -90f, max = 90f)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.globalRotate", "整体旋转")) {
                    SliderControl(value = globalRotate, onValueChange = onGlobalRotateChange, min = -180f, max = 180f)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.lineHeight", "行高")) {
                    NumberControl(lineHeight, onLineHeightChange, min = 1.0)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.height", "高度")) {
                    NumberControl(height, onHeightChange, min = 1.0)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.width", "宽度")) {
                    NumberControl(width, onWidthChange, min = 1.0)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.xGap", "X轴间隔")) {
                    NumberControl(xGap, onXGapChange)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.yGap", "Y轴间隔")) {
                    NumberControl(yGap, onYGapChange)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.xOffset", "X轴偏移")) {
                    NumberControl(xOffset, onXOffsetChange)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.yOffset", "Y轴偏移")) {
                    NumberControl(yOffset, onYOffsetChange)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.zIndex", "Z轴高度")) {
                    NumberControl(zIndex, onZIndexChange, precision = 0)
                }
            }
            NativeGridItem {
                NativeFormItem(label = watermarkMessage("samples.textAlign", "文本对齐")) {
                    NativeSelect(
                        options = listOf(
                            NativeSelectOption(leftLabel, "left"),
                            NativeSelectOption(centerLabel, "center"),
                            NativeSelectOption(rightLabel, "right"),
                        ),
                        value = textAlign,
                        onValueChange = { if (it != null) onTextAlignChange(it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberControl(
    value: Double,
    onValueChange: (Double) -> Unit,
    min: Double? = null,
    max: Double? = null,
    step: Double = 1.0,
    precision: Int? = 0,
) {
    NativeInputNumber(
        value = value,
        onValueChange = { onValueChange((it ?: value).coerceInNullable(min, max)) },
        min = min,
        max = max,
        step = step,
        precision = precision,
    )
}

@Composable
private fun SliderControl(
    value: Float,
    onValueChange: (Float) -> Unit,
    min: Float,
    max: Float,
) {
    NativeSlider(
        value = NativeSliderSingleValue(value),
        onValueChange = { next ->
            onValueChange(((next as? NativeSliderSingleValue)?.value ?: value).coerceIn(min, max))
        },
        min = min,
        max = max,
        step = NativeSliderStep.Fixed(1f),
    )
}

@Composable
private fun WatermarkSampleTable(custom: Boolean = false) {
    val showOfficialWords = custom || !NativeThemeDefaults.locale.localeTag.startsWith("en")
    val header = if (showOfficialWords) {
        listOf(
            watermarkMessage("samples.tableReview", "复盘"),
            watermarkMessage("samples.tableEmpower", "赋能"),
            watermarkMessage("samples.tableCollaborate", "协同"),
            "...",
            watermarkMessage("samples.tableConnect", "串联"),
        )
    } else {
        List(5) { "..." }
    }
    val firstRow = if (showOfficialWords) {
        listOf(
            watermarkMessage("samples.tableAlign", "拉通"),
            watermarkMessage("samples.tableEnable", "打通"),
            watermarkMessage("samples.tableEstablish", "树立"),
            "...",
            watermarkMessage("samples.tableFulfill", "履约"),
        )
    } else {
        List(5) { "..." }
    }
    NativeTable(bordered = false, singleLine = false) {
        thead {
            tr {
                header.forEach { th(it) }
            }
        }
        tbody {
            tr {
                firstRow.forEach { td(it) }
            }
            tr {
                repeat(5) { td("...") }
            }
        }
    }
}

private fun String.toWatermarkFontStyle(): NativeWatermarkFontStyle = when (this) {
    "italic" -> NativeWatermarkFontStyle.Italic
    "oblique" -> NativeWatermarkFontStyle.Oblique
    else -> NativeWatermarkFontStyle.Normal
}

private fun String.toWatermarkTextAlign(): NativeWatermarkTextAlign = when (this) {
    "center" -> NativeWatermarkTextAlign.Center
    "right" -> NativeWatermarkTextAlign.Right
    else -> NativeWatermarkTextAlign.Left
}

private fun Double.coerceInNullable(min: Double?, max: Double?): Double {
    return when {
        min != null && this < min -> min
        max != null && this > max -> max
        else -> this
    }
}

private fun parseWatermarkColor(value: String): Color {
    val trimmed = value.trim()
    parseHexColor(trimmed)?.let { return it }
    parseRgbaColor(trimmed)?.let { return it }
    return Color(0xFF808080).copy(alpha = 0.30f)
}

private fun parseHexColor(value: String): Color? {
    if (!value.startsWith("#")) return null
    val hex = value.drop(1)
    return runCatching {
        when (hex.length) {
            6 -> watermarkColorFromArgbHex("FF$hex")
            8 -> watermarkColorFromArgbHex(hex)
            else -> null
        }
    }.getOrNull()
}

private fun watermarkColorFromArgbHex(hex: String): Color {
    val argb = hex.toLong(16)
    val alpha = ((argb shr 24) and 0xFF) / 255f
    val red = ((argb shr 16) and 0xFF) / 255f
    val green = ((argb shr 8) and 0xFF) / 255f
    val blue = (argb and 0xFF) / 255f
    return Color(red = red, green = green, blue = blue, alpha = alpha)
}

private fun parseRgbaColor(value: String): Color? {
    val match = Regex("""rgba?\(([^)]+)\)""", RegexOption.IGNORE_CASE).matchEntire(value) ?: return null
    val parts = match.groupValues[1].split(',').map { it.trim() }
    if (parts.size < 3) return null
    return runCatching {
        val red = parts[0].toFloat().coerceIn(0f, 255f) / 255f
        val green = parts[1].toFloat().coerceIn(0f, 255f) / 255f
        val blue = parts[2].toFloat().coerceIn(0f, 255f) / 255f
        val alpha = parts.getOrNull(3)?.trimStart('.')?.let { alphaPart ->
            if (alphaPart == parts.getOrNull(3)) alphaPart.toFloat() else "0.$alphaPart".toFloat()
        }?.coerceIn(0f, 1f) ?: 1f
        Color(red, green, blue, alpha)
    }.getOrNull()
}

private fun watermarkBasicCode(): String = """
NativeWatermark(
    content = "核心机密",
    cross = true,
    selectable = true,
    fontSize = 16.dp,
    lineHeight = 16.dp,
    width = 192.dp,
    height = 128.dp,
    xOffset = 12.dp,
    yOffset = 28.dp,
    rotate = -15f,
) {
    NativeTable(bordered = false, singleLine = false) {
        thead {
            tr {
                th("复盘")
                th("赋能")
                th("协同")
                th("...")
                th("串联")
            }
        }
        tbody {
            tr {
                td("拉通")
                td("打通")
                td("树立")
                td("...")
                td("履约")
            }
            tr {
                repeat(5) { td("...") }
            }
        }
    }
}
""".trimIndent()

private fun watermarkFullscreenCode(): String = """
var show by remember { mutableStateOf(false) }

// 建议在应用窗口根部放置一次；demo 应用已在 RebuiltApp 根部接入。
NativeWatermarkOverlayHost(modifier = Modifier.fillMaxSize()) {
    NativeSwitch(value = show, onValueChange = { show = it == true })
    if (show) {
        NativeWatermark(
            content = "大家艰苦一下，一切都会有的",
            cross = true,
            fullscreen = true,
            fontSize = 16.dp,
            lineHeight = 16.dp,
            width = 384.dp,
            height = 384.dp,
            xOffset = 12.dp,
            yOffset = 60.dp,
            rotate = -15f,
        )
    }
}
""".trimIndent()

private fun watermarkImageCode(): String = """
var show by remember { mutableStateOf(false) }
val watermarkImage = Res.getUri("drawable/upload_akioni.jpeg")

NativeWatermarkOverlayHost(modifier = Modifier.fillMaxSize()) {
    NativeSwitch(value = show, onValueChange = { show = it == true })
    if (show) {
        NativeWatermark(
            image = watermarkImage,
            cross = true,
            fullscreen = true,
            width = 384.dp,
            height = 384.dp,
            xOffset = 12.dp,
            imageWidth = 64.dp,
            imageOpacity = 0.24f,
        )
    }
}
""".trimIndent()

private fun watermarkMultilineCode(): String = """
val content = "Naive UI\n有点意思..."

NativeWatermark(
    content = content,
    cross = true,
    selectable = true,
    fontSize = 16.dp,
    lineHeight = 16.dp,
    width = 192.dp,
    height = 128.dp,
    xOffset = 12.dp,
    yOffset = 28.dp,
    rotate = -15f,
) {
    NativeTable(bordered = false, singleLine = false) {
        thead {
            tr {
                th("复盘")
                th("赋能")
                th("协同")
                th("...")
                th("串联")
            }
        }
        tbody {
            tr {
                td("拉通")
                td("打通")
                td("树立")
                td("...")
                td("履约")
            }
            tr {
                repeat(5) { td("...") }
            }
        }
    }
}
""".trimIndent()

private fun watermarkCustomCode(): String = """
var content by remember { mutableStateOf("水印\n自定义水印") }
val sampleImage = Res.getUri("drawable/carousel_4.jpeg")
var fontSize by remember { mutableStateOf(16.0) }
var rotate by remember { mutableFloatStateOf(-15f) }
var fontColor by remember { mutableStateOf(Color(0xFF808080).copy(alpha = 0.30f)) }
var cross by remember { mutableStateOf(true) }
var fontStyle by remember { mutableStateOf(NativeWatermarkFontStyle.Normal) }
var fontWeight by remember { mutableStateOf(400.0) }
var globalRotate by remember { mutableFloatStateOf(0f) }
var lineHeight by remember { mutableStateOf(16.0) }
var height by remember { mutableStateOf(128.0) }
var width by remember { mutableStateOf(192.0) }
var xGap by remember { mutableStateOf(0.0) }
var yGap by remember { mutableStateOf(0.0) }
var xOffset by remember { mutableStateOf(12.0) }
var yOffset by remember { mutableStateOf(28.0) }
var zIndex by remember { mutableStateOf(10.0) }
var textAlign by remember { mutableStateOf(NativeWatermarkTextAlign.Left) }

NativeWatermark(
    content = content,
    cross = cross,
    selectable = true,
    fontSize = fontSize.dp,
    lineHeight = lineHeight.dp,
    width = width.dp,
    height = height.dp,
    xOffset = xOffset.dp,
    yOffset = yOffset.dp,
    rotate = rotate,
    fontColor = fontColor,
    fontStyle = fontStyle,
    fontWeight = fontWeight.toInt(),
    globalRotate = globalRotate,
    xGap = xGap.dp,
    yGap = yGap.dp,
    zIndex = zIndex.toFloat(),
    textAlign = textAlign,
) {
    NativeSpace(vertical = true, stretchCrossAxis = true) {
        NativeH4(
            text = "底层逻辑是打通信息屏障，创建行业新生态。",
            prefix = NativeTypographyHeadingPrefix.Bar,
        )
        NativeTable(bordered = false, singleLine = false) {
            thead { tr { th("复盘"); th("赋能"); th("协同"); th("..."); th("串联") } }
            tbody { tr { td("拉通"); td("打通"); td("树立"); td("..."); td("履约") } }
        }
        NativeImage(
            src = sampleImage,
            height = 180.dp,
            previewDisabled = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

NativeForm(labelPlacement = NativeFormLabelPlacement.Top, showFeedback = false) {
    NativeFormItem(label = "水印内容") {
        NativeTextArea(value = content, onValueChange = { content = it }, rows = 2)
    }
    NativeFormItem(label = "字体大小") {
        NativeInputNumber(value = fontSize, onValueChange = { fontSize = it ?: fontSize }, min = 8.0, max = 32.0)
    }
    NativeFormItem(label = "字体颜色") {
        NativeColorPicker(
            value = "rgba(128, 128, 128, .3)",
            onValueChange = {
                // 示例中可以把颜色字符串解析为 Compose Color 后传给 fontColor。
            },
        )
    }
    NativeFormItem(label = "旋转角度") {
        NativeSlider(
            value = NativeSliderSingleValue(rotate),
            onValueChange = { rotate = (it as NativeSliderSingleValue).value },
            min = -90f,
            max = 90f,
        )
    }
}
""".trimIndent()

private fun watermarkThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                watermark = { tokens ->
                    tokens.copy(
                        fontColor = Color(0xFF0F766E).copy(alpha = 0.28f),
                        fontFamily = FontFamily.Monospace,
                    )
                },
            ),
        ),
    ),
) {
    NativeWatermark(
        content = "NativeUI",
        cross = true,
        fontSize = 18.dp,
        lineHeight = 18.dp,
        width = 180.dp,
        height = 96.dp,
        xOffset = 12.dp,
        yOffset = 28.dp,
        rotate = -18f,
    ) {
        NativeTable(bordered = false, singleLine = false) {
            thead { tr { th("复盘"); th("赋能"); th("协同"); th("..."); th("串联") } }
            tbody { tr { td("拉通"); td("打通"); td("树立"); td("..."); td("履约") } }
        }
    }
}
""".trimIndent()
