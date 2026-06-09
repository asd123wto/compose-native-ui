package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeAvatar
import xyz.labmem.nativeui.components.NativeAvatarGroup
import xyz.labmem.nativeui.components.NativeAvatarGroupOption
import xyz.labmem.nativeui.components.NativeAvatarText
import xyz.labmem.nativeui.components.NativeScrollbar
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSpaceAlign
import xyz.labmem.nativeui.components.NativeText
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.NativeTooltip
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private const val DemoAvatarUrl = "https://07akioni.oss-cn-beijing.aliyuncs.com/07akioni.jpeg"
private const val DemoAvatarSvgUrl = "https://gw.alipayobjects.com/zos/antfincdn/aPkFc8Sj7n/method-draw-image.svg"

private fun avatarDemoTitleKey(id: String): String = "demo.avatar.demos.$id.title"

private fun avatarDemoDescriptionKey(id: String): String = "demo.avatar.demos.$id.description"

private fun avatarApiSectionKey(id: String): String = "demo.avatar.apiSections.$id"

private fun avatarApiRow(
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
    descriptionKey = "demo.avatar.api.$section.$key",
)

@Composable
fun AvatarPageAdvanced() {
    DocPageHeader(
        title = "头像 Avatar",
        subtitle = "在互联网上，没有人知道你是 *** 。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                avatarCard("size", "尺寸", "头像有 small、medium 和 large 大小，也可以自己设定尺寸。", avatarSizeCode()) {
                    AvatarSizeDemo()
                },
                avatarCard("shape", "形状", "头像可以是圆形。", avatarShapeCode()) {
                    AvatarShapeDemo()
                },
                avatarCard("color", "颜色", "你可以把它设成某种和你爱吃的东西有关的颜色。", avatarColorCode()) {
                    AvatarColorDemo()
                },
                avatarCard("badge", "标记", "和 Badge 一起用也挺好的。", avatarBadgeCode()) {
                    AvatarBadgeDemo()
                },
                avatarCard("icon", "图标", "我喜欢用图标当头像。", avatarIconCode()) {
                    AvatarIconDemo()
                },
                avatarCard("nameSize", "字号", "字号会根据内容文字自动调整。", avatarNameSizeCode()) {
                    AvatarNameSizeDemo()
                },
                avatarCard("fallback", "加载失败时显示的图像", "加载失败时可以使用 fallbackSrc 或 fallback slot。", avatarFallbackCode()) {
                    AvatarFallbackDemo()
                },
                avatarCard("group", "头像组", "头像组会重叠头像，并在超过 max 时显示剩余数量。", avatarGroupCode()) {
                    AvatarGroupDemo()
                },
                avatarCard("lazy", "懒加载", "Compose 侧复用 NativeImage 的懒加载视口判断。", avatarLazyCode()) {
                    AvatarLazyDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Avatar Props",
        titleKey = avatarApiSectionKey("props"),
        rows = listOf(
            avatarApiRow("props", "src", "src", "String?", "null", "图片地址；支持 http、https、file URI 或本地文件路径，内部复用 NativeImage。"),
            avatarApiRow("props", "fallbackSrc", "fallbackSrc", "String?", "null", "图片加载失败时使用的后备图片地址。"),
            avatarApiRow("props", "objectFit", "objectFit", "NativeAvatarObjectFit", "Fill", "图片适应方式：Fill / Contain / Cover / None / ScaleDown。"),
            avatarApiRow("props", "lazy", "lazy", "Boolean", "false", "是否延迟到进入当前窗口或 NativeImage 懒加载视口后再加载。"),
            avatarApiRow("props", "size", "size", "NativeSize?", "null", "Small / Medium / Large；Tiny 按 Small 处理。null 时读取 ConfigProvider，最终 Medium。"),
            avatarApiRow("props", "customSize", "customSize", "Dp?", "null", "自定义头像尺寸，对应 Naive 的 number size。"),
            avatarApiRow("props", "round", "round", "Boolean?", "null", "是否圆形；AvatarGroup 内头像默认圆形。"),
            avatarApiRow("props", "circle", "circle", "Boolean?", "null", "兼容 Naive 的 circle 别名，与 round 合并。"),
            avatarApiRow("props", "bordered", "bordered", "Boolean?", "null", "是否带 2dp 边框；AvatarGroup 内默认 bordered。"),
            avatarApiRow("props", "color", "color", "Color?", "null", "头像背景色；对应 Naive 已废弃但仍可用的 color 语义。"),
            avatarApiRow("props", "textColor", "textColor", "Color?", "null", "文字或 slot 前景色；Compose 侧补充以替代 DOM style。"),
            avatarApiRow("props", "onLoad", "onLoad", "(() -> Unit)?", "null", "图片加载成功回调。"),
            avatarApiRow("props", "onError", "onError", "(() -> Unit)?", "null", "图片加载失败回调。"),
            avatarApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "AvatarGroup Props",
        titleKey = avatarApiSectionKey("group"),
        rows = listOf(
            avatarApiRow("group", "options", "options", "List<NativeAvatarGroupOption>", "-", "头像组选项；包含 src、label 和 key。"),
            avatarApiRow("group", "max", "max", "Int?", "null", "最多显示数量；超过时显示 max - 1 个头像和一个 +N rest 头像。"),
            avatarApiRow("group", "size", "size", "NativeSize?", "null", "组内头像尺寸，传给子 Avatar。"),
            avatarApiRow("group", "customSize", "customSize", "Dp?", "null", "组内头像自定义尺寸。"),
            avatarApiRow("group", "vertical", "vertical", "Boolean", "false", "头像是否纵向排列。"),
            avatarApiRow("group", "expandOnHover", "expandOnHover", "Boolean", "false", "悬浮组时把重叠间距展开为 0。"),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = avatarApiSectionKey("usage"),
        rows = listOf(
            avatarApiRow("usage", "defaultSlot", "content", "(@Composable () -> Unit)?", "null", "头像内容 slot；常用于文字、图标或自定义图片内容。"),
            avatarApiRow("usage", "placeholder", "placeholder", "(@Composable () -> Unit)?", "null", "图片未加载完成时的占位内容。"),
            avatarApiRow("usage", "fallback", "fallback", "(@Composable () -> Unit)?", "null", "图片加载失败时的自定义内容；fallbackSrc 优先用于后备图片。"),
            avatarApiRow("usage", "avatarSlot", "AvatarGroup.avatar", "(scope) -> Unit", "NativeAvatar(src)", "自定义组内头像渲染，scope.option 提供当前选项。"),
            avatarApiRow("usage", "restSlot", "AvatarGroup.rest", "(scope) -> Unit", "+N Avatar", "自定义溢出头像；scope.options 是剩余选项，scope.rest 是剩余数量。"),
            avatarApiRow("usage", "tokens", "NativeComponentThemeOverrides.avatar", "((NativeAvatarTokens) -> NativeAvatarTokens)?", "null", "可覆盖背景、文字、边框、圆角、尺寸和组间距 token。"),
            avatarApiRow("usage", "dom", "DOM-only props", "-", "-", "imgProps、intersectionObserverOptions、HTML loading 属性属于浏览器语义；Compose 侧用 NativeImage 的加载能力和 slots 替代。"),
            avatarApiRow("usage", "badge", "Badge", "-", "-", "正式 NativeBadge 尚未实现；Avatar 可通过外层 Box 或后续 Badge 组件组合。"),
        ),
    )
}

private fun avatarCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = avatarDemoTitleKey(id),
    descriptionKey = avatarDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun AvatarSizeDemo() {
    NativeSpace(align = NativeSpaceAlign.End) {
        NativeAvatar(size = NativeSize.Small, src = DemoAvatarUrl)
        NativeAvatar(size = NativeSize.Medium, src = DemoAvatarUrl)
        NativeAvatar(size = NativeSize.Large, src = DemoAvatarUrl)
        NativeAvatar(customSize = 48.dp, src = DemoAvatarUrl)
    }
}

@Composable
private fun AvatarShapeDemo() {
    NativeSpace(align = NativeSpaceAlign.End) {
        NativeAvatar(round = true, size = NativeSize.Small, src = DemoAvatarUrl)
        NativeAvatar(round = true, size = NativeSize.Medium, src = DemoAvatarUrl)
        NativeAvatar(round = true, size = NativeSize.Large, src = DemoAvatarUrl)
        NativeAvatar(round = true, customSize = 48.dp, src = DemoAvatarUrl)
    }
}

@Composable
private fun AvatarColorDemo() {
    NativeAvatar(text = "M", color = Color.Red, textColor = Color.Yellow)
}

@Composable
private fun AvatarBadgeDemo() {
    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
        NativeAvatar(text = "App", modifier = Modifier.align(Alignment.Center))
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 5.dp, y = (-5).dp)
                .clip(CircleShape)
                .background(Color(0xFFD03050))
                .defaultMinSize(minWidth = 18.dp)
                .padding(horizontal = 5.dp, vertical = 1.dp),
        ) {
            Text("999+", color = Color.White, fontSize = 10.sp)
        }
    }
}

@Composable
private fun AvatarIconDemo() {
    NativeAvatar {
        DemoXIcon("ionicons5:CashOutline", size = 24.dp, tint = Color.White)
    }
}

@Composable
private fun AvatarNameSizeDemo() {
    var value by remember { mutableStateOf("Oasis") }
    Column {
        NativeSpace {
            NativeAvatar(text = value)
            NativeAvatar(text = value, round = true)
        }
        NativeTextField(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.width(220.dp).padding(top = 10.dp),
        )
    }
}

@Composable
private fun AvatarFallbackDemo() {
    NativeSpace(align = NativeSpaceAlign.Center) {
        NativeAvatar(
            round = true,
            size = NativeSize.Small,
            src = "empty.png",
            fallbackSrc = DemoAvatarUrl,
        )
        NativeAvatar(
            round = true,
            size = NativeSize.Small,
            src = "empty.png",
            fallback = { NativeAvatarText("07") },
        )
    }
}

@Composable
private fun AvatarGroupDemo() {
    val options = avatarGroupOptions()
    NativeAvatarGroup(
        options = options,
        customSize = 40.dp,
        max = 3,
        expandOnHover = true,
        avatar = { scope ->
            NativeTooltip(tooltip = scope.option.label ?: "") {
                NativeAvatar(
                    src = scope.option.src,
                    content = scope.option.label?.take(1)?.let { initial ->
                        { NativeAvatarText(initial) }
                    },
                )
            }
        },
        rest = { scope ->
            NativeTooltip(tooltip = scope.options.joinToString { it.label ?: "" }) {
                NativeAvatar(text = "+${scope.rest}")
            }
        },
    )
}

@Composable
private fun AvatarLazyDemo() {
    NativeText(avatarSample("lazySingle"))
    NativeAvatar(lazy = true, src = DemoAvatarUrl)
    Spacer(Modifier.height(12.dp))
    NativeText(avatarSample("lazyScroll"))
    NativeScrollbar(modifier = Modifier.fillMaxWidth().height(104.dp)) {
        NativeSpace(vertical = true) {
            avatarLazySources().forEach { src ->
                NativeAvatar(
                    size = NativeSize.Small,
                    lazy = true,
                    src = src,
                    fallbackSrc = DemoAvatarUrl,
                    placeholder = {},
                    fallback = { NativeAvatarText("?") },
                )
            }
        }
    }
}

@Composable
private fun avatarGroupOptions(): List<NativeAvatarGroupOption> = listOf(
    avatarOption(nameKey("zhangSan"), DemoAvatarSvgUrl),
    avatarOption(nameKey("liSi"), DemoAvatarUrl),
    avatarOption(nameKey("wangWu"), DemoAvatarSvgUrl),
    avatarOption(nameKey("zhaoLiu"), DemoAvatarUrl),
    avatarOption(nameKey("qiZai"), DemoAvatarSvgUrl),
)

private fun avatarLazySources(): List<String> = listOf(
    "https://picsum.photos/id/1/100/100",
    "https://picsum.photos/id/2/100/100",
    "https://picsum.photos/id/3/100/100",
    "https://picsum.photos/id/4/100/100",
    "https://picsum.photos/id/5/100/100",
    "https://picsum.photos/id/7/100/100",
    "https://picsum.photos/id/8/100/100",
    "https://picsum.photos/id/9/100/100",
    "https://picsum.photos/id/10/100/100",
    "xxx.png",
)

private fun avatarOption(
    label: String,
    src: String,
): NativeAvatarGroupOption = NativeAvatarGroupOption(src = src, label = label, key = label)

@Composable
private fun nameKey(id: String): String {
    return avatarSample(id)
}

@Composable
private fun avatarSample(id: String): String {
    return NativeThemeDefaults.locale.demoMessage("demo.avatar.samples.$id", fallback = id)
}

private fun avatarSizeCode(): String = """
    NativeSpace(align = NativeSpaceAlign.End) {
        NativeAvatar(size = NativeSize.Small, src = avatarUrl)
        NativeAvatar(size = NativeSize.Medium, src = avatarUrl)
        NativeAvatar(size = NativeSize.Large, src = avatarUrl)
        NativeAvatar(customSize = 48.dp, src = avatarUrl)
    }
""".trimIndent()

private fun avatarShapeCode(): String = """
    NativeSpace(align = NativeSpaceAlign.End) {
        NativeAvatar(round = true, size = NativeSize.Small, src = avatarUrl)
        NativeAvatar(round = true, size = NativeSize.Medium, src = avatarUrl)
        NativeAvatar(round = true, size = NativeSize.Large, src = avatarUrl)
        NativeAvatar(round = true, customSize = 48.dp, src = avatarUrl)
    }
""".trimIndent()

private fun avatarColorCode(): String = """
    NativeAvatar(
        text = "M",
        color = Color.Red,
        textColor = Color.Yellow,
    )
""".trimIndent()

private fun avatarBadgeCode(): String = """
    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
        NativeAvatar(text = "App")
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 5.dp, y = (-5).dp)
                .clip(CircleShape)
                .background(Color(0xFFD03050))
                .defaultMinSize(minWidth = 18.dp)
                .padding(horizontal = 5.dp, vertical = 1.dp),
        ) {
            Text("999+", color = Color.White, fontSize = 10.sp)
        }
    }
""".trimIndent()

private fun avatarIconCode(): String = """
    NativeAvatar {
        NativeXIcon(icon = cashIcon, size = 24.dp)
    }
""".trimIndent()

private fun avatarNameSizeCode(): String = """
    var value by remember { mutableStateOf("Oasis") }

    NativeSpace {
        NativeAvatar(text = value)
        NativeAvatar(text = value, round = true)
    }
    NativeTextField(value = value, onValueChange = { value = it })
""".trimIndent()

private fun avatarFallbackCode(): String = """
    NativeAvatar(
        round = true,
        size = NativeSize.Small,
        src = "empty.png",
        fallbackSrc = avatarUrl,
    )

    NativeAvatar(
        round = true,
        size = NativeSize.Small,
        src = "empty.png",
        fallback = { NativeAvatarText("07") },
    )
""".trimIndent()

private fun avatarGroupCode(): String = """
    NativeAvatarGroup(
        options = options,
        customSize = 40.dp,
        max = 3,
        expandOnHover = true,
        avatar = { scope ->
            NativeTooltip(tooltip = scope.option.label ?: "") {
                NativeAvatar(src = scope.option.src)
            }
        },
        rest = { scope ->
            NativeAvatar(text = "+${'$'}{scope.rest}")
        },
    )
""".trimIndent()

private fun avatarLazyCode(): String = """
    NativeText("Set lazy alone")
    NativeAvatar(lazy = true, src = avatarUrl)

    NativeText("Lazy in a scroll container")
    NativeScrollbar(modifier = Modifier.height(104.dp)) {
        NativeSpace(vertical = true) {
            srcList.forEach { src ->
                NativeAvatar(
                    size = NativeSize.Small,
                    lazy = true,
                    src = src,
                    fallbackSrc = avatarUrl,
                    placeholder = {},
                )
            }
        }
    }
""".trimIndent()
