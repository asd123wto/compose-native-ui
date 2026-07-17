package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun alertDemoTitleKey(id: String): String = "demo.alert.demos.$id.title"

private fun alertDemoDescriptionKey(id: String): String = "demo.alert.demos.$id.description"

private fun alertApiSectionKey(id: String): String = "demo.alert.apiSections.$id"

private fun alertApiRow(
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
    descriptionKey = "demo.alert.api.$section.$key",
)

@Composable
private fun alertMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)
}

@Composable
fun AlertPageAdvanced() {
    DocPageHeader(
        title = "警示信息 Alert",
        subtitle = "根据我的经验，这东西使用最频繁的场景是让你关掉 AdBlocks。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                alertCard("basic", "基础用法", "", alertBasicCode()) { AlertBasicDemo() },
                alertCard("bordered", "无边框", "通过 bordered 控制边框。", alertBorderedCode()) { AlertBorderedDemo() },
                alertCard("closable", "可以关掉", "点击关闭按钮后 Alert 会折叠隐藏。", alertClosableCode()) { AlertClosableDemo() },
                alertCard("icon", "图标", "可以通过 icon slot 自定义图标。", alertIconCode()) { AlertIconDemo() },
                alertCard("noIcon", "没有图标", "设置 showIcon = false 去掉图标和左侧预留空间。", alertNoIconCode()) { AlertNoIconDemo() },
                alertCard("marquee", "跑马灯", "可以配合 NativeMarquee 实现轮播的效果。", alertMarqueeCode()) { AlertMarqueeDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeAlert Props",
        titleKey = alertApiSectionKey("props"),
        rows = listOf(
            alertApiRow("props", "text", "text", "String", "-", "字符串便利用法；复杂内容使用 content slot。"),
            alertApiRow("props", "title", "title", "String?", "null", "标题文本；也可使用 header slot 自定义。"),
            alertApiRow("props", "type", "type", "NativeAlertType", "Default", "Default / Info / Success / Warning / Error。"),
            alertApiRow("props", "bordered", "bordered", "Boolean", "true", "是否显示边框。"),
            alertApiRow("props", "closable", "closable", "Boolean", "false", "是否显示关闭按钮。"),
            alertApiRow("props", "showIcon", "showIcon", "Boolean", "true", "是否显示图标和左侧图标预留空间。"),
            alertApiRow("props", "onClose", "onClose", "() -> Boolean", "{ true }", "点击关闭按钮时触发；返回 false 可阻止关闭。"),
            alertApiRow("props", "onAfterLeave", "onAfterLeave", "() -> Unit", "{}", "关闭折叠动画结束后触发。"),
            alertApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
            DocApiRow(
                "style",
                "NativeAlertStyle",
                "NativeAlertStyle()",
                "为 root/icon/header/content/close 提供实例级状态样式。",
                descriptionKey = "demo.customization.api.alert.style",
            ),
            DocApiRow(
                "interactions",
                "NativeAlertInteractions",
                "NativeAlertInteractions()",
                "为五个公开 part 绑定语义事件；关闭 veto 先执行，再派发 close 与 root。",
                descriptionKey = "demo.customization.api.alert.interactions",
            ),
        ),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = alertApiSectionKey("usage"),
        rows = listOf(
            alertApiRow("usage", "content", "content", "@Composable ColumnScope.() -> Unit", "null", "默认内容 slot。"),
            alertApiRow("usage", "header", "header", "@Composable () -> Unit", "null", "标题 slot；优先于 title。"),
            alertApiRow("usage", "icon", "icon", "@Composable () -> Unit", "null", "图标 slot；为空时按 type 渲染默认图标，Default 类型默认图标为空。"),
            alertApiRow("usage", "tokens", "NativeComponentThemeOverrides.alert", "((NativeAlertTokens) -> NativeAlertTokens)?", "null", "可覆盖颜色、边框、字号、padding、图标和关闭按钮尺寸。"),
            alertApiRow("usage", "dom", "DOM-only attrs", "-", "-", "Naive 的 on-after-hide 已废弃，Compose 侧不保留；role/class/style 由 modifier 和主题覆盖替代。"),
            alertApiRow("usage", "methods", "Methods", "-", "-", "Alert 没有 controller 或命令式方法；关闭由 closable/onClose 控制。"),
        ),
    )
}

@Composable
private fun AlertBasicDemo() {
    NativeSpace(vertical = true, verticalSize = 12.dp, stretchCrossAxis = true) {
        NativeAlert(
            title = alertMessage("demo.alert.samples.defaultTitle", "Default 类型"),
            type = NativeAlertType.Default,
            icon = { DemoXIcon("ionicons5:Airplane", size = 24.dp) },
            text = alertMessage("demo.alert.samples.backHome", "Gee it's good to be back home"),
        )
        NativeAlert(title = alertMessage("demo.alert.samples.infoTitle", "Info 类型"), type = NativeAlertType.Info, text = alertMessage("demo.alert.samples.backHome", "Gee it's good to be back home"))
        NativeAlert(title = alertMessage("demo.alert.samples.successTitle", "Success 类型"), type = NativeAlertType.Success, text = alertMessage("demo.alert.samples.unpack", "Leave it till tomorrow to unpack my case"))
        NativeAlert(title = alertMessage("demo.alert.samples.warningTitle", "Warning 类型"), type = NativeAlertType.Warning, text = alertMessage("demo.alert.samples.phone", "Honey disconnect the phone"))
        NativeAlert(title = alertMessage("demo.alert.samples.errorTitle", "Error 类型"), type = NativeAlertType.Error, text = alertMessage("demo.alert.samples.ussr", "I'm back in the U.S.S.R."))
    }
}

@Composable
private fun AlertBorderedDemo() {
    var bordered by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeSwitch(value = bordered, onValueChange = { bordered = it == true })
        NativeAlert(
            modifier = Modifier.fillMaxWidth(),
            title = alertMessage("demo.alert.samples.noBorderTitle", "可以没有边框"),
            type = NativeAlertType.Info,
            bordered = bordered,
            text = alertMessage("demo.alert.samples.backHome", "Gee it's good to be back home"),
        )
    }
}

@Composable
private fun AlertClosableDemo() {
    NativeSpace(vertical = true, verticalSize = 12.dp, stretchCrossAxis = true) {
        NativeAlert(title = alertMessage("demo.alert.samples.defaultTitle", "Default 类型"), type = NativeAlertType.Default, closable = true, icon = { DemoXIcon("ionicons5:Airplane", size = 24.dp) }, text = alertMessage("demo.alert.samples.backHome", "Gee it's good to be back home"))
        NativeAlert(title = alertMessage("demo.alert.samples.infoTitle", "Info 类型"), type = NativeAlertType.Info, closable = true, text = alertMessage("demo.alert.samples.backHome", "Gee it's good to be back home"))
        NativeAlert(title = alertMessage("demo.alert.samples.successTitle", "Success 类型"), type = NativeAlertType.Success, closable = true, text = alertMessage("demo.alert.samples.unpack", "Leave it till tomorrow to unpack my case"))
        NativeAlert(title = alertMessage("demo.alert.samples.warningTitle", "Warning 类型"), type = NativeAlertType.Warning, closable = true, text = alertMessage("demo.alert.samples.phone", "Honey disconnect the phone"))
        NativeAlert(title = alertMessage("demo.alert.samples.errorTitle", "Error 类型"), type = NativeAlertType.Error, closable = true, text = alertMessage("demo.alert.samples.ussr", "I'm back in the U.S.S.R."))
    }
}

@Composable
private fun AlertIconDemo() {
    NativeAlert(
        title = alertMessage("demo.alert.samples.songTitle", "Back in the U.S.S.R."),
        icon = { DemoXIcon("ionicons5:Airplane", size = 24.dp) },
    ) {
        NativeText(alertMessage("demo.alert.samples.longLine1", "Well the Ukraine girls really knock me out"))
        NativeText(alertMessage("demo.alert.samples.longLine2", "They leave the West behind"))
        NativeText(alertMessage("demo.alert.samples.longLine3", "And Moscow girls make me sing and shout"))
        NativeText(alertMessage("demo.alert.samples.longLine4", "That Georgia's always on my mind"))
        NativeText(alertMessage("demo.alert.samples.longLine5", "Aw come on!"), type = NativeTypographyType.Primary)
    }
}

@Composable
private fun AlertNoIconDemo() {
    NativeAlert(showIcon = false) {
        NativeText(alertMessage("demo.alert.samples.noIcon1", "Yeah I'm back in the U.S.S.R."))
        NativeText(alertMessage("demo.alert.samples.noIcon2", "You don't know how lucky you are boys"))
    }
}

@Composable
private fun AlertMarqueeDemo() {
    NativeAlert(type = NativeAlertType.Error, title = alertMessage("demo.alert.samples.marqueeTitle", "呵呵")) {
        NativeMarquee(text = alertMessage("demo.alert.samples.marqueeContent", "测试环境又挂了。"))
    }
}

private fun alertCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = alertDemoTitleKey(id),
    descriptionKey = alertDemoDescriptionKey(id),
    content = content,
)

private fun alertBasicCode(): String = """
NativeAlert(
    title = "Info 类型",
    type = NativeAlertType.Info,
    text = "Gee it's good to be back home",
)

NativeAlert(
    title = "Default 类型",
    type = NativeAlertType.Default,
    icon = { DemoXIcon("ionicons5:Airplane", size = 24.dp) },
    text = "Gee it's good to be back home",
)
""".trimIndent()

private fun alertBorderedCode(): String = """
var bordered by remember { mutableStateOf(true) }

NativeSwitch(value = bordered, onValueChange = { bordered = it == true })
NativeAlert(
    title = "可以没有边框",
    type = NativeAlertType.Info,
    bordered = bordered,
    text = "Gee it's good to be back home",
)
""".trimIndent()

private fun alertClosableCode(): String = """
NativeAlert(
    title = "Info 类型",
    type = NativeAlertType.Info,
    closable = true,
    onClose = {
        // 返回 false 可阻止关闭。
        true
    },
    onAfterLeave = {
        // 关闭折叠动画结束后触发。
    },
    text = "Gee it's good to be back home",
)
""".trimIndent()

private fun alertIconCode(): String = """
NativeAlert(
    title = "Back in the U.S.S.R.",
    icon = { DemoXIcon("ionicons5:Airplane", size = 24.dp) },
) {
    NativeText("Well the Ukraine girls really knock me out")
    NativeText("They leave the West behind")
}
""".trimIndent()

private fun alertNoIconCode(): String = """
NativeAlert(showIcon = false) {
    NativeText("Yeah I'm back in the U.S.S.R.")
    NativeText("You don't know how lucky you are boys")
}
""".trimIndent()

private fun alertMarqueeCode(): String = """
NativeAlert(type = NativeAlertType.Error, title = "呵呵") {
    NativeMarquee(text = "测试环境又挂了。")
}
""".trimIndent()
