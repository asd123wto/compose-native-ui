package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonType
import xyz.labmem.nativeui.components.NativeImage
import xyz.labmem.nativeui.components.NativeImageGroup
import xyz.labmem.nativeui.components.NativeImageObjectFit
import xyz.labmem.nativeui.components.NativeImagePreview
import xyz.labmem.nativeui.components.NativeImageToolbarAction
import xyz.labmem.nativeui.components.NativeImageToolbarStyle
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeScrollbar
import xyz.labmem.nativeui.components.NativeScrollbarTrigger
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.rememberNativeScrollbarState
import xyz.labmem.nativeui.components.rememberNativeImageController
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.awt.Desktop
import java.awt.Image as AwtImage
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.File
import java.net.URI
import javax.imageio.ImageIO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DemoImageAkioniUrl = "https://07akioni.oss-cn-beijing.aliyuncs.com/07akioni.jpeg"
private const val DemoImageMethodDrawUrl = "https://gw.alipayobjects.com/zos/antfincdn/aPkFc8Sj7n/method-draw-image.svg"

@Composable
fun ImagePageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "图像 Image",
                subtitle = "预览一下。",
            )
        }

        item {
            DocSection(title = "演示") {
                DocCardGrid {
                    listOf(
                        imageCard("基础用法", "", basicImageCode()) {
                            NativeImage(
                                src = demoImageAkioni(),
                                width = 100.dp,
                                alt = "07akioni",
                            )
                        },
                        imageCard("成组使用", "", groupImageCode()) {
                            val sources = remember { demoImageSources() }
                            NativeImageGroup {
                                NativeSpace {
                                    sources.forEachIndexed { index, source ->
                                        NativeImage(
                                            src = source,
                                            width = 100.dp,
                                            alt = "image-$index",
                                            modifier = Modifier.clip(RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall)),
                                        )
                                    }
                                }
                            }
                        },
                        imageCard("加载失败", "使用 `fallbackSrc` 设定失败时的图像。或者你可以使用下一个例子里的 `error` slot。", imageErrorCode()) {
                            NativeImage(
                                src = "人生嘛，失败总是难免的",
                                fallbackSrc = demoImageAkioni(),
                                width = 100.dp,
                            )
                        },
                        imageCard("加载失败的插槽", "你可以使用 `error` slot 来自定义加载失败时的内容。", customErrorImageCode()) {
                            var url by remember { mutableStateOf("人生嘛，失败总是难免的") }
                            NativeSpace(vertical = true) {
                                NativeSpace {
                                    NativeButton(
                                        text = demoText("加载失败"),
                                        type = NativeButtonType.Error,
                                        onClick = { url = "人生嘛，失败总是难免的" },
                                    )
                                    NativeButton(
                                        text = demoText("刷新"),
                                        type = NativeButtonType.Primary,
                                        onClick = { url = demoImageAkioni() },
                                    )
                                }
                                NativeImage(
                                    src = url,
                                    width = 100.dp,
                                    error = {
                                        DemoXIcon(
                                            key = "ionicons5:ImageOutline",
                                            size = 100.dp,
                                            tint = Color.LightGray,
                                        )
                                    },
                                )
                            }
                        },
                        imageCard("禁止预览", "你可以使用 `previewDisabled` 来禁止预览。", previewDisabledImageCode()) {
                            NativeImage(
                                src = demoImageAkioni(),
                                width = 100.dp,
                                previewDisabled = true,
                            )
                        },
                        imageCard("自定义工具栏", "使用 `renderToolbar` 调整预览工具栏内容。", customToolbarImageCode()) {
                            val imageSource = remember { demoPicsumImage(10) }
                            val scope = rememberCoroutineScope()
                            NativeImage(
                                src = imageSource,
                                width = 100.dp,
                                height = 100.dp,
                                objectFit = NativeImageObjectFit.Cover,
                                renderToolbar = {
                                    renderAction(NativeImageToolbarAction.Prev)
                                    renderAction(NativeImageToolbarAction.Next)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    NativeButton(
                                        text = "",
                                        type = NativeButtonType.Primary,
                                        circle = true,
                                        waveOverflowPadding = 0.dp,
                                        icon = { DemoXIcon("ionicons5:OpenOutline", size = 18.dp) },
                                        onClick = {
                                            scope.launch {
                                                openImageSource(imageSource, onPushMessage)
                                            }
                                        },
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    NativeButton(
                                        text = "",
                                        type = NativeButtonType.Primary,
                                        circle = true,
                                        waveOverflowPadding = 0.dp,
                                        icon = { DemoXIcon("ionicons5:ClipboardOutline", size = 18.dp) },
                                        onClick = {
                                            scope.launch {
                                                copyImageSource(imageSource, onPushMessage)
                                            }
                                        },
                                    )
                                },
                            )
                        },
                        imageCard("使用主题变量自定义工具栏样式", "默认的工具栏样式不一定符合你的需求，我们来调整一下。", customToolbarThemeImageCode()) {
                            val palette = NativeThemeDefaults.palette
                            NativeImageGroup(
                                toolbarStyle = NativeImageToolbarStyle(
                                    color = palette.card,
                                    iconColor = palette.text,
                                    borderRadius = NativeThemeDefaults.metrics.radiusSmall,
                                    shadowElevation = 8.dp,
                                    shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.36f else 0.18f),
                                ),
                            ) {
                                NativeSpace {
                                    NativeImage(src = demoImageAkioni(), width = 100.dp, alt = "07akioni")
                                    NativeImage(src = demoImageMethodDraw(), width = 100.dp, alt = "method draw")
                                }
                            }
                        },
                        imageCard("工具栏的弹出提示", "设定 `showToolbarTooltip` 来使用弹出提示。因为有的用户不知道如何进行键盘操作。", toolbarTooltipImageCode()) {
                            NativeImageGroup(showToolbarTooltip = true) {
                                NativeSpace {
                                    NativeImage(src = demoImageAkioni(), width = 100.dp)
                                    NativeImage(src = demoImageMethodDraw(), width = 100.dp)
                                }
                            }
                        },
                        imageCard("懒加载", "让图片进入窗口或最近的 `NativeScrollbar` 可见区域后再加载。", lazyImageCode()) {
                            val scrollbarState = rememberNativeScrollbarState()
                            NativeSpace(vertical = true, verticalSize = 10.dp) {
                                Text(text = demoText("单独设置 `lazy` 属性"), color = NativeThemeDefaults.palette.textMuted, fontSize = 13.sp)
                                NativeImage(
                                    lazy = true,
                                    width = 100.dp,
                                    src = demoImageAkioni(),
                                    placeholder = { ImageLoadingBox(100.dp) },
                                )
                                Text(text = demoText("滚动容器内的懒加载"), color = NativeThemeDefaults.palette.textMuted, fontSize = 13.sp)
                                NativeScrollbar(
                                    state = scrollbarState,
                                    trigger = NativeScrollbarTrigger.None,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        demoPicsumImages().forEach { source ->
                                            NativeImage(
                                                lazy = true,
                                                width = 100.dp,
                                                height = 100.dp,
                                                src = source,
                                                placeholder = { ImageLoadingBox(100.dp) },
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        imageCard("预览时的属性", "可以通过 `previewModifier` 设定预览时图像的属性。", previewedImagePropsCode()) {
                            NativeImage(
                                src = demoImageAkioni(),
                                width = 100.dp,
                                previewModifier = Modifier.border(8.dp, Color.White),
                            )
                        },
                        imageCard("手动打开预览", "通过调用 `showPreview` 来触发大图预览。", manualPreviewImageCode()) {
                            val controller = rememberNativeImageController()
                            NativeSpace(vertical = true) {
                                NativeButton(
                                    text = demoText("展示图片预览"),
                                    type = NativeButtonType.Primary,
                                    onClick = { controller.showPreview() },
                                )
                                NativeImage(
                                    src = demoImageAkioni(),
                                    width = 100.dp,
                                    controller = controller,
                                )
                            }
                        },
                        imageCard("单独使用预览", "`NativeImagePreview` 可以脱离 `NativeImage` 单独使用。", standalonePreviewImageCode()) {
                            var show by remember { mutableStateOf(false) }
                            NativeSpace(vertical = true) {
                                NativeButton(text = demoText("点击预览图片"), type = NativeButtonType.Primary, onClick = { show = true })
                                NativeImagePreview(
                                    src = demoImageAkioni(),
                                    show = show,
                                    onUpdateShow = {
                                        show = it
                                        pushImageMessage(onPushMessage, it.toString())
                                    },
                                    onClose = { pushImageMessage(onPushMessage, "close") },
                                )
                            }
                        },
                        imageCard("单独使用多图预览组件", "使用 `NativeImageGroup.srcList` 预览多张图片，无需嵌套 `NativeImage`。", componentPreviewGroupImageCode()) {
                            var show by remember { mutableStateOf(false) }
                            var currentIndex by remember { mutableIntStateOf(0) }
                            val sources = remember { demoManyImageSources() }
                            NativeSpace(vertical = true) {
                                NativeButton(text = demoText("点击预览多图"), type = NativeButtonType.Primary, onClick = { show = true })
                                Text(
                                    text = demoStaticText("currentIndex: {index}", mapOf("index" to currentIndex)),
                                    color = NativeThemeDefaults.palette.textMuted,
                                    fontSize = 13.sp,
                                )
                                NativeImageGroup(
                                    srcList = sources,
                                    show = show,
                                    current = currentIndex,
                                    onUpdateShow = {
                                        show = it
                                        pushImageMessage(onPushMessage, it.toString())
                                    },
                                    onUpdateCurrent = {
                                        currentIndex = it
                                        pushImageMessage(onPushMessage, it.toString())
                                    },
                                )
                            }
                        },
                        imageCard("自定义工具栏动作", "使用 `renderToolbar` 自由组合内置动作。", customToolbarActionsImageCode()) {
                            NativeImage(
                                src = demoImageAkioni(),
                                width = 100.dp,
                                height = 100.dp,
                                objectFit = NativeImageObjectFit.Cover,
                                renderToolbar = {
                                    renderAction(NativeImageToolbarAction.RotateCounterclockwise)
                                    renderAction(NativeImageToolbarAction.RotateClockwise)
                                    renderAction(NativeImageToolbarAction.ZoomOut)
                                    renderAction(NativeImageToolbarAction.ZoomIn)
                                    renderAction(NativeImageToolbarAction.Close)
                                },
                            )
                        },
                        imageCard("填充方式", "`objectFit` 控制图片在容器内的适配方式。", objectFitImageCode()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                listOf(
                                    "Cover" to NativeImageObjectFit.Cover,
                                    "Contain" to NativeImageObjectFit.Contain,
                                    "Fill" to NativeImageObjectFit.Fill,
                                ).forEach { (label, fit) ->
                                    Box(contentAlignment = Alignment.BottomCenter) {
                                        NativeImage(
                                            src = demoImageAkioni(),
                                            width = 92.dp,
                                            height = 72.dp,
                                            objectFit = fit,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(NativeThemeDefaults.metrics.radiusSmall))
                                                .background(NativeThemeDefaults.palette.cardAlt),
                                        )
                                        Text(
                                            text = label,
                                            color = NativeThemeDefaults.palette.textMuted,
                                            fontSize = 11.sp,
                                            modifier = Modifier
                                                .background(NativeThemeDefaults.palette.card.copy(alpha = 0.86f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }

        item {
            DocApiSection(
                title = "Image API",
                rows = imageApiRows(),
                eventRows = imageEventRows(),
            )
        }

        item {
            DocApiSection(
                title = "ImageGroup / ImagePreview API",
                rows = imageGroupPreviewApiRows(),
            )
        }
    }
}

private fun imageCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title, description, code, content)

private fun demoImageAkioni(): String = demoImageResourceFile("upload_akioni.jpeg") ?: DemoImageAkioniUrl

private fun demoImageMethodDraw(): String = demoImageResourceFile("image_method_draw.svg") ?: DemoImageMethodDrawUrl

private fun demoImageSources(): List<String> = listOf(demoImageAkioni(), demoImageMethodDraw())

private fun demoPicsumImage(id: Int): String = demoImageResourceFile("image_picsum_$id.jpg") ?: "https://picsum.photos/id/$id/100/100"

private fun demoPicsumImages(): List<String> = (1..10).map(::demoPicsumImage)

private fun demoManyImageSources(): List<String> = listOf(
    demoImageAkioni(),
    demoImageMethodDraw(),
) + demoPicsumImages()

private fun demoImageResourceFile(name: String): String? {
    return File("demo/src/commonMain/composeResources/drawable/$name")
        .takeIf { it.exists() && it.isFile }
        ?.absolutePath
}

private fun pushImageMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
    type: NativeMessageType = NativeMessageType.Info,
) {
    onPushMessage?.invoke(NativeMessageItem(content = demoStaticText(content), type = type))
}

private suspend fun openImageSource(
    source: String,
    onPushMessage: ((NativeMessageItem) -> Unit)?,
) {
    runCatching {
        withContext(Dispatchers.IO) {
            if (!Desktop.isDesktopSupported()) error("Desktop API is not supported")
            Desktop.getDesktop().open(resolveImageFileForDesktop(source))
        }
    }.onSuccess {
        pushImageMessage(onPushMessage, "打开图片", NativeMessageType.Success)
    }.onFailure {
        pushImageMessage(onPushMessage, "打开图片失败", NativeMessageType.Error)
    }
}

private suspend fun copyImageSource(
    source: String,
    onPushMessage: ((NativeMessageItem) -> Unit)?,
) {
    runCatching {
        withContext(Dispatchers.IO) {
            val image = readAwtImage(source) ?: error("Image is not readable")
            Toolkit.getDefaultToolkit()
                .systemClipboard
                .setContents(ImageTransferable(image), null)
        }
    }.onSuccess {
        pushImageMessage(onPushMessage, "已复制到剪贴板", NativeMessageType.Success)
    }.onFailure {
        pushImageMessage(onPushMessage, "复制失败", NativeMessageType.Error)
    }
}

private fun resolveImageFileForDesktop(source: String): File {
    val local = when {
        source.startsWith("file:", ignoreCase = true) -> File(URI(source))
        source.startsWith("http://", ignoreCase = true) ||
            source.startsWith("https://", ignoreCase = true) -> null
        else -> File(source)
    }
    if (local != null && local.exists() && local.isFile) return local

    val suffix = URI(source).path
        ?.substringAfterLast('/', "")
        ?.substringAfterLast('.', "")
        ?.takeIf { it.isNotBlank() && it.length <= 8 }
        ?.let { ".$it" }
        ?: ".png"
    val tempFile = kotlin.io.path.createTempFile(prefix = "native-image-", suffix = suffix).toFile()
    tempFile.deleteOnExit()
    URI(source).toURL().openStream().use { input ->
        tempFile.outputStream().use { output -> input.copyTo(output) }
    }
    return tempFile
}

private fun readAwtImage(source: String): AwtImage? {
    return when {
        source.startsWith("file:", ignoreCase = true) -> ImageIO.read(File(URI(source)))
        source.startsWith("http://", ignoreCase = true) ||
            source.startsWith("https://", ignoreCase = true) -> ImageIO.read(URI(source).toURL())
        else -> ImageIO.read(File(source))
    }
}

private class ImageTransferable(
    private val image: AwtImage,
) : Transferable {
    override fun getTransferDataFlavors(): Array<DataFlavor> = arrayOf(DataFlavor.imageFlavor)

    override fun isDataFlavorSupported(flavor: DataFlavor?): Boolean = flavor == DataFlavor.imageFlavor

    override fun getTransferData(flavor: DataFlavor?): Any {
        if (!isDataFlavorSupported(flavor)) throw UnsupportedFlavorException(flavor)
        return image
    }
}

@Composable
private fun ImageLoadingBox(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(Color.Black.copy(alpha = 0.06f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = demoText("Loading"),
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 13.sp,
        )
    }
}

private fun imageApiRows(): List<DocApiRow> = listOf(
    DocApiRow("src", "String?", "null", "图片来源，支持本地路径、file URL 和 http(s) URL。"),
    DocApiRow("alt", "String?", "null", "图片说明。"),
    DocApiRow("width / height", "Dp?", "null", "图片容器宽高。Compose 侧使用 Dp 明确布局尺寸。"),
    DocApiRow("previewSrc", "String?", "null", "预览时使用的图片来源；未传时使用 src。"),
    DocApiRow("fallbackSrc", "String?", "null", "图片加载失败时回退显示的来源；如果回退图加载成功，会先触发 onError 再触发 onLoad，但图片仍保持预览禁用状态。"),
    DocApiRow("objectFit", "NativeImageObjectFit", "Fill", "图片在容器内的适配方式：Fill / Contain / Cover / None / ScaleDown。"),
    DocApiRow("previewDisabled", "Boolean", "false", "是否禁用点击图片预览。"),
    DocApiRow("lazy", "Boolean", "false", "是否让图片进入窗口或最近的 `NativeScrollbar` 可见区域后再开始加载。"),
    DocApiRow("previewModifier", "Modifier", "Modifier", "预览大图节点的修饰符，对应 Naive UI 的 previewed-img-props 的样式类用途。"),
    DocApiRow("showToolbar", "Boolean", "true", "预览时是否显示底部工具栏。"),
    DocApiRow("showToolbarTooltip", "Boolean", "false", "是否显示预览工具栏按钮提示。"),
    DocApiRow("toolbarStyle", "NativeImageToolbarStyle", "默认工具栏样式", "覆盖预览工具栏颜色、图标颜色、圆角和阴影。"),
    DocApiRow("controller", "NativeImageController?", "null", "命令式控制器，支持 click / showPreview。"),
    DocApiRow("placeholder / error", "Composable slot", "null", "加载中和加载失败插槽。"),
    DocApiRow("renderToolbar", "NativeImageToolbarScope.() -> Unit", "null", "自定义预览工具栏；scope.renderAction 可复用上一张、下一张、旋转、原始尺寸、缩放、下载、关闭等内置动作。"),
)

private fun imageEventRows(): List<DocApiRow> = listOf(
    DocApiRow("onLoad", "() -> Unit", "null", "图片加载完成回调；fallbackSrc 成功加载时也会触发。"),
    DocApiRow("onError", "() -> Unit", "null", "图片加载失败回调；如果 fallbackSrc 成功，也会先触发失败回调并保持预览禁用。"),
)

private fun imageGroupPreviewApiRows(): List<DocApiRow> = listOf(
    DocApiRow("NativeImageGroup.srcList", "List<String>", "empty", "预览图片列表。为空时会自动收集子 `NativeImage`；传入后可单独作为多图预览使用。"),
    DocApiRow("current / defaultCurrent", "Int? / Int", "null / 0", "当前预览图片下标。"),
    DocApiRow("show / defaultShow", "Boolean? / Boolean", "null / false", "受控或非受控的预览显示状态。"),
    DocApiRow("onUpdateShow", "(Boolean) -> Unit", "null", "预览显示状态变化回调。"),
    DocApiRow("onUpdateCurrent", "(Int) -> Unit", "null", "当前图片变化回调。"),
    DocApiRow("onPreviewPrev / onPreviewNext", "() -> Unit", "null", "点击上一张或下一张后的回调。"),
    DocApiRow("NativeImagePreview.src / srcList", "String? / List<String>", "null / empty", "单独使用预览时的图片来源。"),
    DocApiRow("NativeImagePreview.onUpdateCurrent", "(Int) -> Unit", "null", "单独预览组件的受控当前下标变化回调。"),
    DocApiRow("NativeImageToolbarStyle", "data class", "-", "工具栏主题覆盖：color、iconColor、borderRadius、shadowElevation、shadowColor。"),
    DocApiRow("NativeImageToolbarAction", "enum", "-", "工具栏动作：上一张、下一张、旋转、原始尺寸、缩放、下载、关闭。"),
    DocApiRow("preview interactions", "built-in", "-", "预览层交互：Esc 关闭，方向键切图/缩放，双击图片切换原始尺寸，拖拽结束会按视口边界回弹；Compose 额外支持鼠标滚轮缩放。"),
    DocApiRow("desktop behavior", "Compose", "-", "下载动作在桌面端打开保存文件对话框；自定义打开或复制图片等阻塞操作应在 coroutine 中切到 Dispatchers.IO。"),
    DocApiRow("DOM-only APIs", "Naive UI", "-", "Naive UI 的 imgProps、previewed-img-props、intersection-observer-options、teleport target 属于 DOM API；Compose 侧分别使用 Modifier、previewModifier、NativeScrollbar 可见区域和 Popup 层表达。"),
)

private fun basicImageCode(): String = """
NativeImage(
    src = imagePath,
    width = 100.dp,
)
""".trimIndent()

private fun groupImageCode(): String = """
val images = listOf(imagePath, svgImagePath)

NativeImageGroup {
    NativeSpace {
        images.forEach { source ->
            NativeImage(
                src = source,
                width = 100.dp,
            )
        }
    }
}
""".trimIndent()

private fun previewDisabledImageCode(): String = """
NativeImage(
    src = imagePath,
    width = 100.dp,
    previewDisabled = true,
)
""".trimIndent()

private fun imageErrorCode(): String = """
NativeImage(
    src = "人生嘛，失败总是难免的",
    fallbackSrc = imagePath,
    width = 100.dp,
)
""".trimIndent()

private fun customErrorImageCode(): String = """
var url by remember { mutableStateOf("人生嘛，失败总是难免的") }

NativeSpace(vertical = true) {
    NativeSpace {
        NativeButton(text = "加载失败", type = NativeButtonType.Error) {
            url = "人生嘛，失败总是难免的"
        }
        NativeButton(text = "刷新", type = NativeButtonType.Primary) {
            url = imagePath
        }
    }
    NativeImage(
        src = url,
        width = 100.dp,
        error = {
            // 加载失败时渲染自定义占位内容。
            DemoXIcon("ionicons5:ImageOutline", size = 100.dp)
        },
    )
}
""".trimIndent()

private fun manualPreviewImageCode(): String = """
val controller = rememberNativeImageController()

NativeSpace(vertical = true) {
    NativeButton(text = "展示图片预览", type = NativeButtonType.Primary) {
        controller.showPreview()
    }
    NativeImage(
        src = imagePath,
        width = 100.dp,
        controller = controller,
    )
}
""".trimIndent()

private fun toolbarTooltipImageCode(): String = """
NativeImageGroup(showToolbarTooltip = true) {
    NativeSpace {
        NativeImage(src = imagePath, width = 100.dp)
        NativeImage(src = svgImagePath, width = 100.dp)
    }
}
""".trimIndent()

private fun customToolbarImageCode(): String = """
val imagePath = "D:/pictures/demo.jpg"
val scope = rememberCoroutineScope()

NativeImage(
    src = imagePath,
    width = 100.dp,
    height = 100.dp,
    renderToolbar = {
        renderAction(NativeImageToolbarAction.Prev)
        renderAction(NativeImageToolbarAction.Next)
        Spacer(modifier = Modifier.width(12.dp))
        NativeButton(
            text = "",
            type = NativeButtonType.Primary,
            circle = true,
            waveOverflowPadding = 0.dp,
            icon = { DemoXIcon("ionicons5:OpenOutline", size = 18.dp) },
            onClick = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        // 桌面端直接调用系统默认图片程序打开本地文件。
                        Desktop.getDesktop().open(File(imagePath))
                    }
                }
            },
        )
        Spacer(modifier = Modifier.width(12.dp))
        NativeButton(
            text = "",
            type = NativeButtonType.Primary,
            circle = true,
            waveOverflowPadding = 0.dp,
            icon = { DemoXIcon("ionicons5:ClipboardOutline", size = 18.dp) },
            onClick = {
                scope.launch {
                    withContext(Dispatchers.IO) {
                        val image = ImageIO.read(File(imagePath))
                        Toolkit.getDefaultToolkit()
                            .systemClipboard
                            .setContents(ImageTransferable(image), null)
                    }
                }
            },
        )
    },
)
""".trimIndent()

private fun customToolbarThemeImageCode(): String = """
val palette = NativeThemeDefaults.palette

NativeImageGroup(
    toolbarStyle = NativeImageToolbarStyle(
        color = palette.card,
        iconColor = palette.text,
        borderRadius = NativeThemeDefaults.metrics.radiusSmall,
        shadowElevation = 8.dp,
        shadowColor = Color.Black.copy(alpha = 0.18f),
    ),
) {
    NativeSpace {
        NativeImage(src = imagePath, width = 100.dp)
        NativeImage(src = svgImagePath, width = 100.dp)
    }
}
""".trimIndent()

private fun lazyImageCode(): String = """
NativeSpace(vertical = true) {
    Text("单独设置 lazy 属性")
    NativeImage(
        lazy = true,
        width = 100.dp,
        src = imagePath,
        placeholder = {
            // 图片尚未进入可见区域或还在加载时展示占位内容。
            Text("Loading")
        },
    )

    Text("滚动容器内的懒加载")
    NativeScrollbar(
        modifier = Modifier.height(100.dp),
        trigger = NativeScrollbarTrigger.None,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            images.forEach { source ->
                NativeImage(
                    lazy = true,
                    width = 100.dp,
                    height = 100.dp,
                    src = source,
                    placeholder = { Text("Loading") },
                )
            }
        }
    }
}
""".trimIndent()

private fun previewedImagePropsCode(): String = """
NativeImage(
    src = imagePath,
    width = 100.dp,
    // Compose 中用 Modifier 表达 Naive UI previewed-img-props 的样式用途。
    previewModifier = Modifier.border(8.dp, Color.White),
)
""".trimIndent()

private fun componentPreviewGroupImageCode(): String = """
var show by remember { mutableStateOf(false) }
var currentIndex by remember { mutableIntStateOf(0) }
val images = listOf(imagePath, svgImagePath) + picsumImages

NativeButton(text = "点击预览多图", onClick = { show = true })
Text("currentIndex: ${'$'}currentIndex")
NativeImageGroup(
    srcList = images,
    show = show,
    current = currentIndex,
    onUpdateShow = { show = it },
    onUpdateCurrent = { currentIndex = it },
)
""".trimIndent()

private fun customToolbarActionsImageCode(): String = """
NativeImage(
    src = imagePath,
    width = 100.dp,
    height = 100.dp,
    renderToolbar = {
        renderAction(NativeImageToolbarAction.RotateCounterclockwise)
        renderAction(NativeImageToolbarAction.RotateClockwise)
        renderAction(NativeImageToolbarAction.ZoomOut)
        renderAction(NativeImageToolbarAction.ZoomIn)
        renderAction(NativeImageToolbarAction.Close)
    },
)
""".trimIndent()

private fun standalonePreviewImageCode(): String = """
var show by remember { mutableStateOf(false) }

NativeButton(
    text = "点击预览图片",
    type = NativeButtonType.Primary,
    onClick = { show = true },
)
NativeImagePreview(
    src = imagePath,
    show = show,
    onUpdateShow = {
        show = it
        // 可在这里调用 Message 展示 show 状态。
    },
    onClose = {
        // 可在这里调用 Message 展示 close。
    },
)
""".trimIndent()

private fun objectFitImageCode(): String = """
NativeImage(
    src = imagePath,
    width = 92.dp,
    height = 72.dp,
    objectFit = NativeImageObjectFit.Cover,
)
""".trimIndent()
