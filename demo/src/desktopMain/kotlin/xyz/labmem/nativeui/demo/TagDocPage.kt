package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.logo_nativeui
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeTag
import xyz.labmem.nativeui.components.NativeTagColor
import xyz.labmem.nativeui.components.NativeTagText
import xyz.labmem.nativeui.components.NativeTagType
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativexicons.NativeXIcon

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
                tagCard("基础", "它有不同的类型。", basicTagCode()) {
                    DemoTagTypes()
                },
                tagCard("无边框", "", borderedTagCode()) {
                    DemoTagTypes(bordered = false)
                },
                tagCard("可关闭", "", closableTagCode()) {
                    DemoClosableTags(onPushMessage)
                },
                tagCard("禁用", "", disabledTagCode()) {
                    DemoDisabledTags(onPushMessage)
                },
                tagCard("尺寸", "", sizeTagCode()) {
                    DemoTagSizes(onPushMessage)
                },
                tagCard("可选择", "它可以变成可选择的。", checkableTagCode()) {
                    DemoCheckableTags()
                },
                tagCard("形状", "圆的 Tag 长得像个胶囊。", shapeTagCode()) {
                    DemoTagShapes(onPushMessage)
                },
                tagCard("颜色", "使用一个颜色对象定制标签的颜色。", colorTagCode()) {
                    NativeTag(
                        color = NativeTagColor(
                            color = Color(0xFFBBBBBB),
                            textColor = Color(0xFF555555),
                            borderColor = Color(0xFF555555),
                        ),
                    ) {
                        NativeTagText(demoText("告别夜晚 等待天亮"))
                    }
                },
                tagCard("头像", "在标签中使用头像。", avatarTagCode()) {
                    TagSpace {
                        NativeTag(avatar = { DemoTagAvatar() }) {
                            NativeTagText("Anyway.FM")
                        }
                        NativeTag(round = true, bordered = false, avatar = { DemoTagAvatar() }) {
                            NativeTagText("Anyway.FM")
                        }
                    }
                },
                tagCard("图标", "在标签中使用图标。", iconTagCode()) {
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
        rows = listOf(
            DocApiRow("bordered", "Boolean?", "null", "是否有边框；null 时读取 Tag 全局默认，最终默认 true"),
            DocApiRow("checkable", "Boolean", "false", "是否可以选择；开启后 type、closable 和 bordered 不参与视觉状态"),
            DocApiRow("checked", "Boolean?", "null", "受控选择状态；配合 checkable 使用"),
            DocApiRow("closable", "Boolean", "false", "是否可关闭；checkable 为 true 时不显示关闭按钮"),
            DocApiRow("color", "NativeTagColor?", "null", "标签颜色；设置后覆盖 type 的背景、边框或文本颜色"),
            DocApiRow("defaultChecked", "Boolean", "false", "非受控初始选择状态"),
            DocApiRow("disabled", "Boolean", "false", "是否禁用"),
            DocApiRow("round", "Boolean", "false", "是否圆角"),
            DocApiRow("size", "NativeSize?", "null", "Tiny / Small / Medium / Large；null 时读取 Tag 全局默认，最终默认 Medium"),
            DocApiRow("strong", "Boolean", "false", "文字是否加粗"),
            DocApiRow("triggerClickOnClose", "Boolean", "false", "关闭时是否同时触发点击事件"),
            DocApiRow("type", "NativeTagType", "Default", "Default / Primary / Info / Success / Warning / Error"),
            DocApiRow("modifier", "Modifier", "Modifier", "Compose 布局修饰符"),
        ),
        eventRows = listOf(
            DocApiRow("onClick", "(() -> Unit)?", "null", "点击标签时触发"),
            DocApiRow("onClose", "(() -> Unit)?", "null", "点击关闭按钮时触发"),
            DocApiRow("onUpdateChecked", "((Boolean) -> Unit)?", "null", "选择状态变化时触发，对应 on-update:checked"),
            DocApiRow("onCheckedChange", "((Boolean) -> Unit)?", "null", "Compose 习惯别名，内部与 onUpdateChecked 同步触发"),
        ),
    )

    DocApiSection(
        title = "NativeTag Slots",
        rows = listOf(
            DocApiRow("avatar", "@Composable () -> Unit", "null", "标签中的头像"),
            DocApiRow("default", "@Composable () -> Unit", "-", "标签内容"),
            DocApiRow("icon", "@Composable () -> Unit", "null", "标签中的图标"),
        ),
    )
}

@Composable
private fun TagSpace(content: @Composable () -> Unit) {
    NativeSpace(horizontalSize = 12.dp, verticalSize = 10.dp, content = content)
}

@Composable
private fun DemoTagTypes(bordered: Boolean? = null) {
    TagSpace {
        NativeTag(bordered = bordered) { NativeTagText(demoText("爱在西元前")) }
        NativeTag(type = NativeTagType.Success, bordered = bordered) { NativeTagText(demoText("不该")) }
        NativeTag(type = NativeTagType.Warning, bordered = bordered) { NativeTagText(demoText("超人不会飞")) }
        NativeTag(type = NativeTagType.Error, bordered = bordered) { NativeTagText(demoText("手写的从前")) }
        NativeTag(type = NativeTagType.Info, bordered = bordered) { NativeTagText(demoText("哪里都是你")) }
    }
}

@Composable
private fun DemoClosableTags(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    TagSpace {
        NativeTag(closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("爱在西元前")) }
        NativeTag(type = NativeTagType.Success, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("不该")) }
        NativeTag(type = NativeTagType.Warning, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("超人不会飞")) }
        NativeTag(type = NativeTagType.Error, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("手写的从前")) }
        NativeTag(
            type = NativeTagType.Info,
            closable = true,
            onClick = { pushTagMessage(onPushMessage, "tag click") },
            onClose = { pushTagMessage(onPushMessage, "tag close") },
        ) {
            NativeTagText(demoText("哪里都是你"))
        }
    }
}

@Composable
private fun DemoDisabledTags(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    var disabled by remember { mutableStateOf(true) }
    TagSpace {
        NativeTag(closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("爱在西元前")) }
        NativeTag(type = NativeTagType.Success, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("不该")) }
        NativeTag(type = NativeTagType.Warning, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("超人不会飞")) }
        NativeTag(type = NativeTagType.Error, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("手写的从前")) }
        NativeTag(type = NativeTagType.Info, closable = true, disabled = disabled, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("哪里都是你")) }
        NativeSwitch(value = disabled, onValueChange = { disabled = it as Boolean })
    }
}

@Composable
private fun DemoTagSizes(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    TagSpace {
        NativeTag(closable = true, size = NativeSize.Tiny, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("爱在西元前")) }
        NativeTag(type = NativeTagType.Success, closable = true, size = NativeSize.Small, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("不该")) }
        NativeTag(type = NativeTagType.Warning, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("超人不会飞")) }
        NativeTag(type = NativeTagType.Error, closable = true, size = NativeSize.Large, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("手写的从前")) }
    }
}

@Composable
private fun DemoCheckableTags() {
    var checked by remember { mutableStateOf(false) }
    TagSpace {
        NativeTag(checkable = true, checked = checked, disabled = true, onUpdateChecked = { checked = it }) { NativeTagText(demoText("爱在西元前")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(demoText("不该")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(demoText("超人不会飞")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(demoText("手写的从前")) }
        NativeTag(checkable = true, checked = checked, onUpdateChecked = { checked = it }) { NativeTagText(demoText("哪里都是你")) }
    }
}

@Composable
private fun DemoTagShapes(onPushMessage: ((NativeMessageItem) -> Unit)?) {
    TagSpace {
        NativeTag(type = NativeTagType.Success, size = NativeSize.Small, round = true, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("不该")) }
        NativeTag(type = NativeTagType.Error, round = true, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("手写的从前")) }
        NativeTag(type = NativeTagType.Error, size = NativeSize.Large, round = true, closable = true, onClose = { pushTagMessage(onPushMessage, "tag close") }) { NativeTagText(demoText("手写的从前")) }
    }
}

@Composable
private fun DemoTagAvatar() {
    Image(
        painter = painterResource(Res.drawable.logo_nativeui),
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Color.White),
    )
}

private fun tagCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec {
    return DocDemoCardSpec(
        title = title,
        description = description,
        code = code,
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
