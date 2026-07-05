package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.generated.resources.Res as NativeUiRes
import xyz.labmem.compose.nativeui.generated.resources.logo_nativeui
import xyz.labmem.compose.nativeui.components.NativeMessageItem
import xyz.labmem.compose.nativeui.components.NativeMessageType
import xyz.labmem.compose.nativeui.components.NativeAvatar
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.components.NativeSpaceAlign
import xyz.labmem.compose.nativeui.components.NativeSwitch
import xyz.labmem.compose.nativeui.components.NativeTag
import xyz.labmem.compose.nativeui.components.NativeTagColor
import xyz.labmem.compose.nativeui.components.NativeTagText
import xyz.labmem.compose.nativeui.components.NativeTagType
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativexicons.NativeXIcon

private fun tagDemoTitleKey(id: String): String = "demo.tag.demos.$id.title"

private fun tagDemoDescriptionKey(id: String): String = "demo.tag.demos.$id.description"

private fun tagApiSectionKey(id: String): String = "demo.tag.apiSections.$id"

private fun tagApiRow(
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
    descriptionKey = "demo.tag.api.$section.$key",
)

@Composable
private fun tagMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)
}

@Composable
fun TagPageAdvanced(
    onPushMessage: ((NativeMessageItem) -> Unit)? = null,
) {
    DocPageHeader(
        title = "标签 Tag",
        subtitle = "通常用来展示一些属性，偶尔也用来当一些备选的属性。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                tagCard("basic", "基础", "它有不同的类型。", basicTagCode()) {
                    DemoTagTypes()
                },
                tagCard("bordered", "无边框", "设置 bordered = false 可以隐藏边框。", borderedTagCode()) {
                    DemoTagTypes(bordered = false)
                },
                tagCard("closable", "可关闭", "点击关闭按钮触发 onClose。", closableTagCode()) {
                    DemoClosableTags(onPushMessage)
                },
                tagCard("disabled", "禁用", "禁用后标签点击、关闭和选择都不触发。", disabledTagCode()) {
                    DemoDisabledTags(onPushMessage)
                },
                tagCard("size", "尺寸", "支持 Tiny / Small / Medium / Large 四种尺寸。", sizeTagCode()) {
                    DemoTagSizes(onPushMessage)
                },
                tagCard("checkable", "可选择", "它可以变成可选择的。", checkableTagCode()) {
                    DemoCheckableTags()
                },
                tagCard("shape", "形状", "圆的 Tag 长得像个胶囊。", shapeTagCode()) {
                    DemoTagShapes(onPushMessage)
                },
                tagCard("color", "颜色", "使用一个颜色对象定制标签的颜色。", colorTagCode()) {
                    NativeTag(
                        color = NativeTagColor(
                            color = Color(0xFFBBBBBB),
                            textColor = Color(0xFF555555),
                            borderColor = Color(0xFF555555),
                        ),
                    ) {
                        NativeTagText(tagMessage("demo.tag.samples.waitingForDawn", "告别夜晚 等待天亮"))
                    }
                },
                tagCard("avatar", "头像", "在标签中使用头像。", avatarTagCode()) {
                    TagSpace {
                        NativeTag(avatar = { DemoTagAvatar() }) {
                            NativeTagText("Anyway.FM")
                        }
                        NativeTag(round = true, bordered = false, avatar = { DemoTagAvatar() }) {
                            NativeTagText("Anyway.FM")
                        }
                    }
                },
                tagCard("icon", "图标", "在标签中使用图标。", iconTagCode()) {
                    val checkIcon = remember { requireDemoXIcon("ionicons5:CheckmarkCircle") }
                    TagSpace {
                        NativeTag(
                            type = NativeTagType.Success,
                            icon = {
                                NativeXIcon(icon = checkIcon, size = 16.dp)
                            },
                        ) {
                            NativeTagText("Checked")
                        }
                        NativeTag(
                            round = true,
                            bordered = false,
                            type = NativeTagType.Success,
                            icon = {
                                NativeXIcon(icon = checkIcon, size = 16.dp)
                            },
                        ) {
                            NativeTagText("Checked")
                        }
                    }
                },
            )
        }
    }

    DocApiSection(
        title = "NativeTag Props",
        titleKey = tagApiSectionKey("props"),
        rows = listOf(
            tagApiRow("props", "bordered", "bordered", "Boolean?", "null", "是否有边框；null 时读取 Tag 全局默认，最终默认 true。"),
            tagApiRow("props", "checkable", "checkable", "Boolean", "false", "是否可以选择；开启后按 Naive 语义使用 checkable 的颜色状态，type、closable 和 bordered 不参与视觉状态。"),
            tagApiRow("props", "checked", "checked", "Boolean?", "null", "受控选择状态；配合 checkable 使用。"),
            tagApiRow("props", "closable", "closable", "Boolean", "false", "是否可关闭；checkable 为 true 时不显示关闭按钮。"),
            tagApiRow("props", "color", "color", "NativeTagColor?", "null", "标签颜色；设置后覆盖 type 的背景、边框或文本颜色。"),
            tagApiRow("props", "defaultChecked", "defaultChecked", "Boolean", "false", "非受控初始选择状态。"),
            tagApiRow("props", "disabled", "disabled", "Boolean", "false", "是否禁用；禁用后 click、close、checkable 更新都不触发。"),
            tagApiRow("props", "round", "round", "Boolean", "false", "是否圆角，开启后按高度生成胶囊形状。"),
            tagApiRow("props", "size", "size", "NativeSize?", "null", "Tiny / Small / Medium / Large；null 时读取 Tag 全局默认，最终默认 Medium。"),
            tagApiRow("props", "strong", "strong", "Boolean", "false", "文字是否加粗。"),
            tagApiRow("props", "triggerClickOnClose", "triggerClickOnClose", "Boolean", "false", "关闭时是否同时触发标签点击事件，对应 Naive trigger-click-on-close。"),
            tagApiRow("props", "type", "type", "NativeTagType", "Default", "Default / Primary / Info / Success / Warning / Error。"),
            tagApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
        eventRows = listOf(
            tagApiRow("events", "onClick", "onClick", "(() -> Unit)?", "null", "点击标签时触发；disabled 时不触发。"),
            tagApiRow("events", "onClose", "onClose", "(() -> Unit)?", "null", "点击关闭按钮时触发；disabled 时不触发。"),
            tagApiRow("events", "onUpdateChecked", "onUpdateChecked", "((Boolean) -> Unit)?", "null", "选择状态变化时触发，对应 Naive on-update:checked。"),
            tagApiRow("events", "onCheckedChange", "onCheckedChange", "((Boolean) -> Unit)?", "null", "兼容旧命名；内部与 onUpdateChecked 同步触发。"),
        ),
    )

    DocApiSection(
        title = "NativeTag Slots",
        titleKey = tagApiSectionKey("slots"),
        rows = listOf(
            tagApiRow("slots", "avatar", "avatar", "@Composable () -> Unit", "null", "标签中的头像；圆角标签会自动处理头像左侧负 margin。"),
            tagApiRow("slots", "default", "content", "@Composable () -> Unit", "-", "标签内容；推荐使用 NativeTagText 获得正确颜色、字号和省略。"),
            tagApiRow("slots", "icon", "icon", "@Composable () -> Unit", "null", "标签中的图标，颜色通过 LocalContentColor 继承。"),
        ),
    )

    DocApiSection(
        title = "NativeTag Types / Theme / Methods",
        titleKey = tagApiSectionKey("usage"),
        rows = listOf(
            tagApiRow("usage", "type", "NativeTagType", "enum", "Default", "Default / Primary / Success / Info / Warning / Error。"),
            tagApiRow("usage", "color", "NativeTagColor", "data class", "-", "可分别设置 color、borderColor、textColor；未设置的字段继续使用对应 type token。"),
            tagApiRow("usage", "defaults", "NativeComponentDefaults.tag", "NativeTagDefaults?", "null", "可通过 ConfigProvider 设置默认 size / bordered。"),
            tagApiRow("usage", "tokens", "NativeComponentThemeOverrides.tag", "((NativeTagTokens) -> NativeTagTokens)?", "null", "可覆盖各类型颜色、checkable 状态、尺寸、关闭按钮和字体 token。"),
            tagApiRow("usage", "methods", "Methods", "-", "-", "Naive 的 setTextContent 是 DOM 方法；Compose 侧不暴露命令式改文本，推荐用状态驱动 content。"),
            tagApiRow("usage", "mouseEvents", "mouseenter / mouseleave", "-", "-", "Compose 侧不暴露 DOM MouseEvent 参数；需要悬浮状态时用 modifier 或上层交互状态组合。"),
        ),
    )
}

@Composable
private fun TagSpace(content: @Composable () -> Unit) {
    NativeSpace(horizontalSize = 12.dp, verticalSize = 10.dp, align = NativeSpaceAlign.Center, content = content)
}

@Composable
private fun DemoTagTypes(bordered: Boolean? = null) {
    TagSpace {
        NativeTag(bordered = bordered) { NativeTagText(tagMessage("demo.tag.samples.loveBeforeAd", "爱在西元前")) }
        NativeTag(type = NativeTagType.Success, bordered = bordered) { NativeTagText(tagMessage("demo.tag.samples.shouldNot", "不该")) }
        NativeTag(type = NativeTagType.Warning, bordered = bordered) { NativeTagText(tagMessage("demo.tag.samples.supermanCannotFly", "超人不会飞")) }
        NativeTag(type = NativeTagType.Error, bordered = bordered) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
        NativeTag(type = NativeTagType.Info, bordered = bordered) { NativeTagText(tagMessage("demo.tag.samples.everywhereYouAre", "哪里都是你")) }
    }
}

@Composable
private fun DemoClosableTags(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    TagSpace {
        NativeTag(closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.loveBeforeAd", "爱在西元前")) }
        NativeTag(type = NativeTagType.Success, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.shouldNot", "不该")) }
        NativeTag(type = NativeTagType.Warning, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.supermanCannotFly", "超人不会飞")) }
        NativeTag(type = NativeTagType.Error, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
        NativeTag(
            type = NativeTagType.Info,
            closable = true,
            onClick = { pushTagMessage(onPushMessage, "tag click") },
            onClose = { pushTagMessage(onPushMessage, "tag close") },
        ) {
            NativeTagText(tagMessage("demo.tag.samples.everywhereYouAre", "哪里都是你"))
        }
    }
}

@Composable
private fun DemoDisabledTags(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    var disabled by remember { mutableStateOf(true) }
    TagSpace {
        NativeTag(closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.loveBeforeAd", "爱在西元前")) }
        NativeTag(type = NativeTagType.Success, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.shouldNot", "不该")) }
        NativeTag(type = NativeTagType.Warning, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.supermanCannotFly", "超人不会飞")) }
        NativeTag(type = NativeTagType.Error, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
        NativeTag(type = NativeTagType.Info, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.everywhereYouAre", "哪里都是你")) }
        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
    }
}

@Composable
private fun DemoTagSizes(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    TagSpace {
        NativeTag(closable = true, size = NativeSize.Tiny, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.loveBeforeAd", "爱在西元前")) }
        NativeTag(type = NativeTagType.Success, closable = true, size = NativeSize.Small, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.shouldNot", "不该")) }
        NativeTag(type = NativeTagType.Warning, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.supermanCannotFly", "超人不会飞")) }
        NativeTag(type = NativeTagType.Error, closable = true, size = NativeSize.Large, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
    }
}

@Composable
private fun DemoCheckableTags() {
    var checked by remember { mutableStateOf(false) }
    TagSpace {
        NativeTag(checkable = true, checked = checked, disabled = true, onUpdateChecked = { checked = it }) { NativeTagText(tagMessage("demo.tag.samples.loveBeforeAd", "爱在西元前")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(tagMessage("demo.tag.samples.shouldNot", "不该")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(tagMessage("demo.tag.samples.supermanCannotFly", "超人不会飞")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(tagMessage("demo.tag.samples.everywhereYouAre", "哪里都是你")) }
    }
}

@Composable
private fun DemoTagShapes(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    TagSpace {
        NativeTag(type = NativeTagType.Success, size = NativeSize.Small, round = true, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.shouldNot", "不该")) }
        NativeTag(type = NativeTagType.Error, round = true, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
        NativeTag(type = NativeTagType.Error, size = NativeSize.Large, round = true, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(tagMessage("demo.tag.samples.handwrittenPast", "手写的从前")) }
    }
}

@Composable
private fun DemoTagAvatar() {
    NativeAvatar(color = Color.White) {
        Image(
            painter = painterResource(NativeUiRes.drawable.logo_nativeui),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private fun tagCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = { code },
        titleKey = tagDemoTitleKey(id),
        descriptionKey = tagDemoDescriptionKey(id),
        content = content,
    )
}

private fun pushTagMessage(
    onPushMessage: ((NativeMessageItem) -> Unit)?,
    content: String,
) {
    onPushMessage?.invoke(NativeMessageItem(id = 0L, content = content, type = NativeMessageType.Info))
}

private fun basicTagCode(): String = """
    NativeSpace(horizontalSize = 12.dp, verticalSize = 10.dp) {
        NativeTag { NativeTagText("爱在西元前") }
        NativeTag(type = NativeTagType.Success) { NativeTagText("不该") }
        NativeTag(type = NativeTagType.Warning) { NativeTagText("超人不会飞") }
        NativeTag(type = NativeTagType.Error) { NativeTagText("手写的从前") }
        NativeTag(type = NativeTagType.Info) { NativeTagText("哪里都是你") }
    }
""".trimIndent()

private fun borderedTagCode(): String = """
    NativeTag(bordered = false) {
        NativeTagText("爱在西元前")
    }
""".trimIndent()

private fun closableTagCode(): String = """
    NativeTag(
        closable = true,
        onClose = { message.info("tag close") },
    ) {
        NativeTagText("爱在西元前")
    }
""".trimIndent()

private fun disabledTagCode(): String = """
    var disabled by remember { mutableStateOf(true) }

    NativeSpace(horizontalSize = 12.dp, verticalSize = 10.dp) {
        NativeTag(closable = true, disabled = disabled) {
            NativeTagText("爱在西元前")
        }
        NativeSwitch(
            value = disabled,
            onValueChange = { disabled = it as Boolean },
        )
    }
""".trimIndent()

private fun sizeTagCode(): String = """
    NativeSpace(horizontalSize = 12.dp, verticalSize = 10.dp) {
        NativeTag(closable = true, size = NativeSize.Tiny) { NativeTagText("爱在西元前") }
        NativeTag(type = NativeTagType.Success, closable = true, size = NativeSize.Small) { NativeTagText("不该") }
        NativeTag(type = NativeTagType.Warning, closable = true) { NativeTagText("超人不会飞") }
        NativeTag(type = NativeTagType.Error, closable = true, size = NativeSize.Large) { NativeTagText("手写的从前") }
    }
""".trimIndent()

private fun checkableTagCode(): String = """
    var checked by remember { mutableStateOf(false) }

    NativeTag(
        checked = checked,
        checkable = true,
        onUpdateChecked = { checked = it },
    ) {
        NativeTagText("不该")
    }
""".trimIndent()

private fun shapeTagCode(): String = """
    NativeTag(
        type = NativeTagType.Success,
        round = true,
        closable = true,
    ) {
        NativeTagText("不该")
    }
""".trimIndent()

private fun colorTagCode(): String = """
    NativeTag(
        color = NativeTagColor(
            color = Color(0xFFBBBBBB),
            textColor = Color(0xFF555555),
            borderColor = Color(0xFF555555),
        ),
    ) {
        NativeTagText("告别夜晚 等待天亮")
    }
""".trimIndent()

private fun avatarTagCode(): String = """
    NativeTag(avatar = { AvatarContent() }) {
        NativeTagText("Anyway.FM")
    }

    NativeTag(
        round = true,
        bordered = false,
        avatar = { AvatarContent() },
    ) {
        NativeTagText("Anyway.FM")
    }
""".trimIndent()

private fun iconTagCode(): String = """
    val checkIcon = remember { requireDemoXIcon("ionicons5:CheckmarkCircle") }

    NativeTag(
        type = NativeTagType.Success,
        icon = { NativeXIcon(icon = checkIcon, size = 16.dp) },
    ) {
        NativeTagText("Checked")
    }
""".trimIndent()
