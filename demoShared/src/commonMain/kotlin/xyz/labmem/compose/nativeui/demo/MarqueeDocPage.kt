package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeImage
import xyz.labmem.compose.nativeui.components.NativeMarquee
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun marqueeDemoTitleKey(id: String): String = "demo.marquee.demos.$id.title"

private fun marqueeDemoDescriptionKey(id: String): String = "demo.marquee.demos.$id.description"

private fun marqueeApiSectionKey(id: String): String = "demo.marquee.apiSections.$id"

private fun marqueeApiRow(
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
    descriptionKey = "demo.marquee.api.$section.$key",
)

@Composable
private fun marqueeMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)
}

@Composable
fun MarqueePageAdvanced() {
    DocPageHeader(
        title = "跑马灯 Marquee",
        subtitle = "让一段内容按固定速度连续横向滚动。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                marqueeCard("basic", "基础用法", "在跑马灯中输入文字。", marqueeBasicCode()) { MarqueeBasicDemo() },
                marqueeCard("image", "图片", "可以将任何内容放入跑马灯中。", marqueeImageCode()) { MarqueeImageDemo() },
                marqueeCard("autoFill", "自动填充", "使用 autoFill 属性让内容重复铺满容器空白。", marqueeAutoFillCode()) { MarqueeAutoFillDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeMarquee Props",
        titleKey = marqueeApiSectionKey("props"),
        rows = listOf(
            marqueeApiRow("props", "autoFill", "autoFill", "Boolean", "false", "是否重复内容以铺满容器空白。"),
            marqueeApiRow("props", "speed", "speed", "Float", "48f", "移动速度，单位为像素每秒。"),
            marqueeApiRow("props", "text", "text", "String", "-", "文字便利用法，内部会保持单行不换行。"),
            marqueeApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "默认会填满父宽；需要限制宽度或添加外边距时传入。"),
        ) + customizationApiRows("style", "NativeMarqueeStyle", "NativeMarqueeInteractions"),
    )

    DocApiSection(
        title = "Slots / Differences",
        titleKey = marqueeApiSectionKey("usage"),
        rows = listOf(
            marqueeApiRow("usage", "content", "content", "@Composable () -> Unit", "-", "默认内容 slot，可放文本、图片或任意 Compose 内容。"),
            marqueeApiRow("usage", "theme", "Theme", "-", "-", "Naive Marquee 本身没有颜色 token；内容样式由 slot 内组件控制。"),
            marqueeApiRow("usage", "dom", "DOM-only attrs", "-", "-", "Naive 的 class/style 和 CSS 动画事件是 Web 语义；Compose 侧使用 modifier 与帧驱动动画替代。"),
            marqueeApiRow("usage", "methods", "Methods", "-", "-", "Marquee 没有 controller 或命令式方法。"),
        ),
    )
}

@Composable
private fun MarqueeBasicDemo() {
    NativeMarquee(
        text = marqueeMessage("demo.marquee.samples.basicText", "谁用运气换呼吸 谁用灵魂换稻米 谁用运气换呼吸 谁用灵魂换稻米"),
    )
}

@Composable
private fun MarqueeImageDemo() {
    NativeMarquee {
        NativeImage(
            src = DemoImageAssets.akioni,
            width = 80.dp,
            height = 80.dp,
            modifier = Modifier.padding(end = 24.dp),
        )
    }
}

@Composable
private fun MarqueeAutoFillDemo() {
    NativeMarquee(autoFill = true) {
        NativeImage(
            src = DemoImageAssets.akioni,
            width = 80.dp,
            height = 80.dp,
            modifier = Modifier.padding(end = 24.dp),
        )
    }
}

private fun marqueeCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = marqueeDemoTitleKey(id),
    descriptionKey = marqueeDemoDescriptionKey(id),
    content = content,
)

private fun marqueeBasicCode(): String = """
NativeMarquee(text = "谁用运气换呼吸 谁用灵魂换稻米 谁用运气换呼吸 谁用灵魂换稻米")
""".trimIndent()

private fun marqueeImageCode(): String = """
val imageUri = Res.getUri("drawable/upload_akioni.jpeg")

NativeMarquee {
    NativeImage(
        src = imageUri,
        width = 80.dp,
        height = 80.dp,
        modifier = Modifier.padding(end = 24.dp),
    )
}
""".trimIndent()

private fun marqueeAutoFillCode(): String = """
val imageUri = Res.getUri("drawable/upload_akioni.jpeg")

NativeMarquee(autoFill = true) {
    NativeImage(
        src = imageUri,
        width = 80.dp,
        height = 80.dp,
        modifier = Modifier.padding(end = 24.dp),
    )
}
""".trimIndent()
