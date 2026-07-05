package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.*
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

private const val QrCodeIconUrl = "https://q1.qlogo.cn/g?b=qq&nk=1415488827&s=640"
private const val QrCodeNaiveUrl = "https://www.naiveui.com/"

@Composable
@ReadOnlyComposable
private fun qrCodeMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun qrCodeDemoTitleKey(id: String): String = "demo.qrCode.demos.$id.title"

private fun qrCodeDemoDescriptionKey(id: String): String = "demo.qrCode.demos.$id.description"

private fun qrCodeApiSectionKey(id: String): String = "demo.qrCode.apiSections.$id"

private fun qrCodeApiRow(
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
    descriptionKey = "demo.qrCode.api.$section.$key",
)

@Composable
fun QRCodePageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    DocPageHeader(
        title = "二维码 QR Code",
        subtitle = "总是即将过期。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                qrCodeCard("basic", "基础用法", "基础二维码。", qrCodeBasicCode()) {
                    QRCodeBasicDemo()
                },
                qrCodeCard("icon", "图标", "可以放一些代表性的图标。", qrCodeIconCode()) {
                    QRCodeIconDemo()
                },
                qrCodeCard("size", "尺寸", "调整 size 会改变二维码本体大小，padding 仍然作为外侧留白。", qrCodeSizeCode()) {
                    QRCodeSizeDemo()
                },
                qrCodeCard("color", "颜色", "让二维码不再单调乏味。", qrCodeColorCode()) {
                    QRCodeColorDemo()
                },
                qrCodeCard("errorCorrection", "纠错", "使用 errorCorrectionLevel 来设定纠错级别。", qrCodeErrorCorrectionCode()) {
                    QRCodeErrorCorrectionDemo()
                },
                qrCodeCard("download", "下载", "把二维码导出为 PNG 文件。", qrCodeDownloadCode()) {
                    QRCodeDownloadDemo(onPushMessage)
                },
                qrCodeCard("type", "自定义渲染类型", "通过 type 在 Canvas 和 Svg 两种渲染策略间切换。", qrCodeTypeCode()) {
                    QRCodeTypeDemo()
                },
                qrCodeCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.qrCode 覆盖外框圆角。", qrCodeThemeCode()) {
                    QRCodeThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "QR Code Props",
        titleKey = qrCodeApiSectionKey("props"),
        rows = listOf(
            qrCodeApiRow("props", "value", "value", "String?", "null", "文本信息；为 null 时对齐 Naive 源码编码 '-'。"),
            qrCodeApiRow("props", "color", "color", "Color", "Color.Black", "二维码深色模块颜色；Compose 使用 Color 而不是 CSS hex 字符串。"),
            qrCodeApiRow("props", "backgroundColor", "backgroundColor", "Color", "Color.White", "二维码背景和外层留白颜色。"),
            qrCodeApiRow("props", "iconSrc", "iconSrc", "String?", "null", "中心图标地址，支持 http、https、file URI 和本地文件路径。"),
            qrCodeApiRow("props", "iconSize", "iconSize", "Dp", "40.dp", "图标尺寸。"),
            qrCodeApiRow("props", "iconBackgroundColor", "iconBackgroundColor", "Color", "Color.White", "Canvas 渲染策略下的图标背景色。"),
            qrCodeApiRow("props", "iconBorderRadius", "iconBorderRadius", "Dp", "4.dp", "Canvas 渲染策略下的图标背景圆角。"),
            qrCodeApiRow("props", "size", "size", "Dp", "100.dp", "二维码本体大小，不包含 padding。"),
            qrCodeApiRow("props", "padding", "padding", "Dp", "12.dp", "二维码外侧留白；最终盒模型约等于 size + padding * 2。"),
            qrCodeApiRow("props", "errorCorrectionLevel", "errorCorrectionLevel", "L | M | Q | H", "M", "二维码纠错级别。"),
            qrCodeApiRow("props", "type", "type", "NativeQRCodeType", "Canvas", "渲染策略：Canvas 或 Svg。"),
            qrCodeApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Methods / Theme / Differences",
        titleKey = qrCodeApiSectionKey("usage"),
        rows = listOf(
            qrCodeApiRow("usage", "exportPng", "nativeQRCodeToPngBytes()", "function", "-", "桌面端导出 PNG 字节，可配合 FileDialog、Upload 或自定义存储流程使用。"),
            qrCodeApiRow("usage", "exportImage", "nativeQRCodeToBufferedImage()", "function", "-", "生成 BufferedImage，适合复制、预览或进一步处理。"),
            qrCodeApiRow("usage", "theme", "NativeComponentThemeOverrides.qrCode", "((NativeQRCodeTokens) -> NativeQRCodeTokens)?", "null", "可覆盖外层 borderRadius；二维码默认颜色仍保持黑白以保证可扫。"),
            qrCodeApiRow("usage", "type", "type", "-", "-", "Compose 没有 DOM canvas/svg 节点；Svg 类型表示更接近 SVG 的 crisp 模块绘制和图标处理策略。"),
            qrCodeApiRow("usage", "iconSvg", "Svg icon behavior", "-", "-", "对齐 Naive SVG 行为：Svg 类型图标不额外绘制 iconBackgroundColor / iconBorderRadius。"),
            qrCodeApiRow("usage", "generator", "QR encoder", "ZXing core", "-", "Compose 侧使用 ZXing 生成真实可扫描二维码；Naive UI 源码内置 Nayuki 生成器。"),
            qrCodeApiRow("usage", "methods", "Methods / Events", "-", "-", "QR Code 没有事件、controller 或命令式组件方法；导出通过工具函数完成。"),
        ),
    )

    DocApiSection(
        title = "关于二维码纠错级别",
        titleKey = qrCodeApiSectionKey("errorCorrection"),
        rows = listOf(
            qrCodeApiRow("errorCorrection", "l", "L", "Low", "约 7%", "低纠错，码点更稀疏，适合干净展示。"),
            qrCodeApiRow("errorCorrection", "m", "M", "Medium", "约 15%", "默认级别，平衡密度和容错。"),
            qrCodeApiRow("errorCorrection", "q", "Q", "Quartile", "约 25%", "高纠错，适合轻微遮挡。"),
            qrCodeApiRow("errorCorrection", "h", "H", "High", "约 30%", "最高纠错，中心图标场景通常建议使用。"),
        ),
    )
}

private fun qrCodeCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = qrCodeDemoTitleKey(id),
    descriptionKey = qrCodeDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun QRCodeBasicDemo() {
    val initialText = qrCodeMessage("demo.qrCode.samples.rain", "雨淋湿了天空")
    var text by remember { mutableStateOf(initialText) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NativeQRCode(value = text)
        NativeTextField(
            value = text,
            onValueChange = { text = it },
            maxLength = 60,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun QRCodeIconDemo() {
    NativeSpace(size = 12.dp, wrap = true, align = NativeSpaceAlign.Center) {
        NativeQRCode(
            value = QrCodeNaiveUrl,
            iconSrc = QrCodeIconUrl,
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H,
        )
        NativeQRCode(
            value = QrCodeNaiveUrl,
            iconSrc = QrCodeIconUrl,
            iconBackgroundColor = Color(0xFF333333),
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H,
        )
        NativeQRCode(
            value = QrCodeNaiveUrl,
            iconSrc = QrCodeIconUrl,
            type = NativeQRCodeType.Svg,
            iconSize = 32.dp,
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H,
        )
    }
}

@Composable
private fun QRCodeSizeDemo() {
    var size by remember { mutableIntStateOf(110) }
    val minus10Label = qrCodeMessage("demo.qrCode.samples.minus10", "减 10")
    val add10Label = qrCodeMessage("demo.qrCode.samples.add10", "加 10")
    val sampleText = qrCodeMessage("demo.qrCode.samples.rainEn", "The rain dampened the sky")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButtonGroup {
            NativeButton(text = minus10Label) {
                size -= 10
                if (size < 20) size = 110
            }
            NativeButton(text = add10Label) {
                size += 10
                if (size > 200) size = 110
            }
        }
        NativeQRCode(
            value = sampleText,
            size = size.dp,
        )
    }
}

@Composable
private fun QRCodeColorDemo() {
    var colorValue by remember { mutableStateOf("#225A95FF") }
    val pickedColor = remember(colorValue) { parseQrCodeColor(colorValue) ?: Color(0xFF225A95) }
    NativeSpace(vertical = true, size = 16.dp) {
        NativeSpace(size = 12.dp, wrap = true) {
            NativeQRCode(value = QrCodeNaiveUrl, color = Color(0xFF18A058))
            NativeQRCode(
                value = QrCodeNaiveUrl,
                color = Color(0xFF409EFF),
                backgroundColor = Color(0xFFF5F5F5),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NativeColorPicker(
                value = colorValue,
                onValueChange = { next -> if (next != null) colorValue = next },
            )
            NativeQRCode(
                value = QrCodeNaiveUrl,
                color = pickedColor,
                backgroundColor = Color(0xFFF5F5F5),
            )
        }
    }
}

@Composable
private fun QRCodeErrorCorrectionDemo() {
    var level by remember { mutableStateOf(NativeQRCodeErrorCorrectionLevel.M) }
    val magicText = qrCodeMessage(
        "demo.qrCode.samples.magic",
        "犹如一位幽默风趣的魔术师，巧妙地将繁琐的信息变成了一个神秘的二维码",
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeQRCode(
            value = magicText,
            errorCorrectionLevel = level,
        )
        NativeRadioGroup(
            value = level,
            onUpdateValue = { level = it as NativeQRCodeErrorCorrectionLevel },
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NativeQRCodeErrorCorrectionLevel.entries.forEach { option ->
                    NativeRadioButton(value = option, label = option.name)
                }
            }
        }
    }
}

@Composable
private fun QRCodeDownloadDemo(onPushMessage: (NativeMessageItem) -> Unit) {
    val scope = rememberCoroutineScope()
    val downloadLabel = qrCodeMessage("demo.qrCode.samples.download", "下载")
    val downloadSuccessLabel = qrCodeMessage("demo.qrCode.samples.downloadSuccess", "二维码已保存")
    val downloadCanceledLabel = qrCodeMessage("demo.qrCode.samples.downloadCanceled", "已取消保存")
    NativeSpace(vertical = true, size = 12.dp) {
        NativeQRCode(value = QrCodeNaiveUrl)
        NativeButton(text = downloadLabel) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    saveQrCodePng(value = QrCodeNaiveUrl)
                }
                onPushMessage(
                    NativeMessageItem(
                        content = if (saved) downloadSuccessLabel else downloadCanceledLabel,
                        type = if (saved) NativeMessageType.Success else NativeMessageType.Warning,
                    ),
                )
            }
        }
    }
}

@Composable
private fun QRCodeTypeDemo() {
    val text = qrCodeMessage("demo.qrCode.samples.rain", "雨淋湿了天空")
    NativeSpace(size = 12.dp, wrap = true) {
        NativeQRCode(value = text, type = NativeQRCodeType.Canvas)
        NativeQRCode(value = text, type = NativeQRCodeType.Svg)
    }
}

@Composable
private fun QRCodeThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    qrCode = { tokens -> tokens.copy(borderRadius = 12.dp) },
                ),
            ),
        ),
    ) {
        NativeQRCode(
            value = QrCodeNaiveUrl,
            color = Color(0xFF0E7A55),
            backgroundColor = Color(0xFFF4FBF6),
            padding = 16.dp,
        )
    }
}

private fun parseQrCodeColor(value: String): Color? {
    val hex = value.trim().removePrefix("#")
    fun pair(index: Int): Int = hex.substring(index, index + 2).toInt(16)
    return runCatching {
        when (hex.length) {
            3 -> Color(
                red = "${hex[0]}${hex[0]}".toInt(16) / 255f,
                green = "${hex[1]}${hex[1]}".toInt(16) / 255f,
                blue = "${hex[2]}${hex[2]}".toInt(16) / 255f,
            )
            4 -> Color(
                red = "${hex[0]}${hex[0]}".toInt(16) / 255f,
                green = "${hex[1]}${hex[1]}".toInt(16) / 255f,
                blue = "${hex[2]}${hex[2]}".toInt(16) / 255f,
                alpha = "${hex[3]}${hex[3]}".toInt(16) / 255f,
            )
            6 -> Color(pair(0) / 255f, pair(2) / 255f, pair(4) / 255f)
            8 -> Color(pair(0) / 255f, pair(2) / 255f, pair(4) / 255f, pair(6) / 255f)
            else -> null
        }
    }.getOrNull()
}

private fun saveQrCodePng(value: String): Boolean {
    val target = chooseQrCodeSaveFile() ?: return false
    return runCatching {
        target.parentFile?.mkdirs()
        target.writeBytes(
            nativeQRCodeToPngBytes(
                value = value,
                size = 100,
                padding = 12,
            ),
        )
        true
    }.getOrDefault(false)
}

private fun chooseQrCodeSaveFile(): File? {
    val dialog = FileDialog(null as Frame?, "Save QR Code", FileDialog.SAVE).apply {
        file = "QRCode.png"
    }
    return try {
        dialog.isVisible = true
        dialog.file?.let { name ->
            val file = File(dialog.directory, name)
            if (file.extension.equals("png", ignoreCase = true)) {
                file
            } else {
                File(file.parentFile, "${file.name}.png")
            }
        }
    } finally {
        dialog.dispose()
    }
}

private fun qrCodeBasicCode(): String = """
    var text by remember { mutableStateOf("雨淋湿了天空") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeQRCode(value = text)
        NativeTextField(
            value = text,
            onValueChange = { text = it },
            maxLength = 60
        )
    }
""".trimIndent()

private fun qrCodeIconCode(): String = """
    NativeSpace(size = 12.dp, wrap = true) {
        NativeQRCode(
            value = "https://www.naiveui.com/",
            iconSrc = "$QrCodeIconUrl",
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H
        )
        NativeQRCode(
            value = "https://www.naiveui.com/",
            iconSrc = "$QrCodeIconUrl",
            iconBackgroundColor = Color(0xFF333333),
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H
        )
        NativeQRCode(
            value = "https://www.naiveui.com/",
            iconSrc = "$QrCodeIconUrl",
            type = NativeQRCodeType.Svg,
            iconSize = 32.dp,
            errorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.H
        )
    }
""".trimIndent()

private fun qrCodeSizeCode(): String = """
    var size by remember { mutableIntStateOf(110) }

    NativeButtonGroup {
        NativeButton(text = "减 10") {
            size -= 10
            if (size < 20) size = 110
        }
        NativeButton(text = "加 10") {
            size += 10
            if (size > 200) size = 110
        }
    }
    NativeQRCode(
        value = "The rain dampened the sky",
        size = size.dp
    )
""".trimIndent()

private fun qrCodeColorCode(): String = """
    var colorValue by remember { mutableStateOf("#225A95FF") }
    val color = parseQrCodeColor(colorValue) ?: Color(0xFF225A95)

    NativeSpace(vertical = true, size = 16.dp) {
        NativeSpace(size = 12.dp, wrap = true) {
            NativeQRCode(
                value = "https://www.naiveui.com/",
                color = Color(0xFF18A058)
            )
            NativeQRCode(
                value = "https://www.naiveui.com/",
                color = Color(0xFF409EFF),
                backgroundColor = Color(0xFFF5F5F5)
            )
        }
        NativeColorPicker(
            value = colorValue,
            onValueChange = { if (it != null) colorValue = it }
        )
        NativeQRCode(
            value = "https://www.naiveui.com/",
            color = color,
            backgroundColor = Color(0xFFF5F5F5)
        )
    }
""".trimIndent()

private fun qrCodeErrorCorrectionCode(): String = """
    var level by remember { mutableStateOf(NativeQRCodeErrorCorrectionLevel.M) }

    NativeQRCode(
        value = "犹如一位幽默风趣的魔术师，巧妙地将繁琐的信息变成了一个神秘的二维码",
        errorCorrectionLevel = level
    )
    NativeRadioGroup(value = level, onUpdateValue = { level = it as NativeQRCodeErrorCorrectionLevel }) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            NativeQRCodeErrorCorrectionLevel.entries.forEach { option ->
                NativeRadioButton(value = option, label = option.name)
            }
        }
    }
""".trimIndent()

private fun qrCodeDownloadCode(): String = """
    NativeQRCode(value = "https://www.naiveui.com/")
    NativeButton(text = "下载") {
        val target = chooseQrCodeSaveFile()
        if (target != null) {
            target.writeBytes(
                nativeQRCodeToPngBytes(
                    value = "https://www.naiveui.com/",
                    size = 100,
                    padding = 12
                )
            )
        }
    }
""".trimIndent()

private fun qrCodeTypeCode(): String = """
    val text = "雨淋湿了天空"

    NativeSpace(size = 12.dp, wrap = true) {
        NativeQRCode(value = text, type = NativeQRCodeType.Canvas)
        NativeQRCode(value = text, type = NativeQRCodeType.Svg)
    }
""".trimIndent()

private fun qrCodeThemeCode(): String = """
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    qrCode = { tokens ->
                        tokens.copy(borderRadius = 12.dp)
                    }
                )
            )
        )
    ) {
        NativeQRCode(
            value = "https://www.naiveui.com/",
            color = Color(0xFF0E7A55),
            backgroundColor = Color(0xFFF4FBF6),
            padding = 16.dp
        )
    }
""".trimIndent()
