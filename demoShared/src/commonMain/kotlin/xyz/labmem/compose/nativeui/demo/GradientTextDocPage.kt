package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeGradientText
import xyz.labmem.compose.nativeui.components.NativeGradientTextGradient
import xyz.labmem.compose.nativeui.components.NativeGradientTextType
import xyz.labmem.compose.nativeui.components.NativeSpace
import xyz.labmem.compose.nativeui.theme.*

private fun gradientTextDemoTitleKey(id: String): String = "demo.gradientText.demos.$id.title"

private fun gradientTextDemoDescriptionKey(id: String): String = "demo.gradientText.demos.$id.description"

private fun gradientTextApiSectionKey(id: String): String = "demo.gradientText.apiSections.$id"

@Composable
private fun gradientTextMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.gradientText.$key", fallback = fallback)
}

private fun gradientTextApiRow(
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
    descriptionKey = "demo.gradientText.api.$section.$key",
)

@Composable
fun GradientTextPageAdvanced() {
    DocPageHeader(
        title = "渐变文字 Gradient Text",
        subtitle = "这个东西看起来没啥用，实际上确实没啥用。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                gradientTextCard("basic", "基础用法", "它有不同的类型。", gradientTextBasicCode()) {
                    GradientTextBasicDemo()
                },
                gradientTextCard("size", "尺寸", "size 会覆盖 fontSize，未设置时继承当前文本样式。", gradientTextSizeCode()) {
                    GradientTextSizeDemo()
                },
                gradientTextCard("custom", "定制", "使用结构化 Linear 或 Custom(Brush) 定制渐变。", gradientTextCustomCode()) {
                    GradientTextCustomDemo()
                },
                gradientTextCard("slot", "默认插槽", "默认 slot 会继承渐变 brush 和字重，复杂布局可以自己组合。", gradientTextSlotCode()) {
                    GradientTextSlotDemo()
                },
                gradientTextCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.gradientText 覆盖默认色带、角度和字重。", gradientTextThemeCode()) {
                    GradientTextThemeDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "NativeGradientText Props",
        titleKey = gradientTextApiSectionKey("props"),
        rows = listOf(
            gradientTextApiRow("props", "text", "text", "String", "-", "字符串便利用法；复杂内容使用 content slot。"),
            gradientTextApiRow("props", "type", "type", "NativeGradientTextType", "Primary", "渐变文字类型：Primary / Info / Success / Warning / Error / Danger；Danger 兼容映射为 Error。"),
            gradientTextApiRow("props", "size", "size", "TextUnit", "Unspecified", "文字大小；对应 Naive size，优先级高于 fontSize。"),
            gradientTextApiRow("props", "fontSize", "fontSize", "TextUnit", "Unspecified", "兼容 Naive 源码中的 fontSize；size 未指定时生效。"),
            gradientTextApiRow("props", "gradient", "gradient", "NativeGradientTextGradient?", "null", "文字渐变色参数；Linear(from, to, degrees) 对应 Naive 对象写法，Custom(Brush) 表达任意 Compose brush。"),
            gradientTextApiRow("props", "color", "color", "NativeGradientTextGradient?", "null", "兼容 Naive color 别名；同时设置时优先于 gradient。"),
            gradientTextApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ) + customizationApiRows("style", "NativeGradientTextStyle", "NativeGradientTextInteractions"),
    )

    DocApiSection(
        title = "Slots / Gradient / Theme / Differences",
        titleKey = gradientTextApiSectionKey("usage"),
        rows = listOf(
            gradientTextApiRow("usage", "content", "content", "@Composable () -> Unit", "-", "默认内容 slot；通常放 Text，组件会通过 LocalTextStyle 注入渐变 brush。"),
            gradientTextApiRow("usage", "linear", "NativeGradientTextGradient.Linear", "from / to / degrees", "degrees = 0f", "结构化线性渐变；对应 Naive 对象写法中的 from、to 和 deg。"),
            gradientTextApiRow("usage", "customBrush", "NativeGradientTextGradient.Custom", "Brush", "-", "任意 Compose Brush；用于替代 Naive 的 CSS gradient 字符串。"),
            gradientTextApiRow("usage", "colorPriority", "color ?: gradient", "-", "-", "Naive 源码中 color 优先于 gradient；Compose 侧保持同样优先级。"),
            gradientTextApiRow("usage", "tokens", "NativeComponentThemeOverrides.gradientText", "((NativeGradientTextTokens) -> NativeGradientTextTokens)?", "null", "可覆盖默认角度、字重以及各 type 的起止颜色。"),
            gradientTextApiRow("usage", "cssString", "CSS gradient string", "-", "-", "Naive 支持 CSS 字符串；Compose 侧用 NativeGradientTextGradient.Custom(Brush) 表达任意渐变。"),
            gradientTextApiRow("usage", "nowrap", "white-space: nowrap", "-", "-", "字符串便利用法默认单行不换行；自定义 content slot 的换行行为由内部 Text 自行控制。"),
            gradientTextApiRow("usage", "events", "Events", "-", "-", "Gradient Text 没有事件回调。"),
            gradientTextApiRow("usage", "methods", "Methods", "-", "-", "Gradient Text 没有命令式方法或 controller。"),
        ),
    )
}

private fun gradientTextCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = gradientTextDemoTitleKey(id),
    descriptionKey = gradientTextDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun GradientTextBasicDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeGradientText(text = gradientTextMessage("samples.boom", "炸了"), type = NativeGradientTextType.Error)
        NativeGradientText(text = gradientTextMessage("samples.emmm", "噢"), type = NativeGradientTextType.Info)
        NativeGradientText(text = gradientTextMessage("samples.oops", "注意"), type = NativeGradientTextType.Warning)
        NativeGradientText(text = gradientTextMessage("samples.haha", "成了"), type = NativeGradientTextType.Success)
    }
}

@Composable
private fun GradientTextSizeDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ProvideTextStyle(TextStyle(fontSize = 36.sp)) {
            NativeSpace(horizontalSize = 18.dp, verticalSize = 8.dp) {
                NativeGradientText(text = "Live Forever", type = NativeGradientTextType.Info)
                NativeGradientText(text = "Live Forever", type = NativeGradientTextType.Danger)
            }
        }
        NativeGradientText(text = "Married with Children", size = 24.sp, type = NativeGradientTextType.Warning)
        NativeGradientText(text = "Back in the USSR", size = 24.sp, type = NativeGradientTextType.Success)
    }
}

@Composable
private fun GradientTextCustomDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeGradientText(
            text = gradientTextMessage("samples.customColor", "定制颜色"),
            size = 24.sp,
            gradient = NativeGradientTextGradient.Linear(
                from = Color(0xFF555555),
                to = Color(0xFFAAAAAA),
            ),
        )
        NativeGradientText(
            text = gradientTextMessage("samples.customColor", "定制颜色"),
            size = 24.sp,
            gradient = NativeGradientTextGradient.Linear(
                degrees = 180f,
                from = Color(0xFF555555),
                to = Color(0xFFAAAAAA),
            ),
        )
        NativeGradientText(
            text = gradientTextMessage("samples.scribbledColor", "瞎写的颜色"),
            size = 24.sp,
            gradient = NativeGradientTextGradient.Custom(
                Brush.linearGradient(
                    0f to Color.Red,
                    0.5f to Color.Green,
                    1f to Color.Blue,
                ),
            ),
        )
    }
}

@Composable
private fun GradientTextSlotDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NativeGradientText(
            size = 28.sp,
            gradient = NativeGradientTextGradient.Linear(
                from = Color(0xFF7C3AED),
                to = Color(0xFF06B6D4),
                degrees = 90f,
            ),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(gradientTextMessage("samples.slotPrefix", "组合"))
                Text(gradientTextMessage("samples.slotHighlight", "内容"), fontWeight = FontWeight.Bold)
            }
        }
        NativeGradientText(
            size = 18.sp,
            type = NativeGradientTextType.Info,
        ) {
            Text(gradientTextMessage("samples.slotDescription", "slot 内部 Text 自己决定换行、粗细和布局。"))
        }
    }
}

@Composable
private fun GradientTextThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    gradientText = { tokens ->
                        tokens.copy(
                            fontWeight = 700,
                            rotateDegrees = 135f,
                            primaryTone = NativeGradientTextToneTokens(
                                colorStart = Color(0xFFFFD166),
                                colorEnd = Color(0xFF06D6A0),
                            ),
                        )
                    },
                ),
            ),
        ),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            NativeGradientText(text = "NativeUI", size = 34.sp)
            NativeGradientText(text = "Gradient", type = NativeGradientTextType.Primary, size = 34.sp)
        }
    }
}

private fun gradientTextBasicCode(): String = """
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    NativeGradientText(text = "炸了", type = NativeGradientTextType.Error)
    NativeGradientText(text = "噢", type = NativeGradientTextType.Info)
    NativeGradientText(text = "注意", type = NativeGradientTextType.Warning)
    NativeGradientText(text = "成了", type = NativeGradientTextType.Success)
}
""".trimIndent()

private fun gradientTextSizeCode(): String = """
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    ProvideTextStyle(TextStyle(fontSize = 36.sp)) {
        NativeSpace(horizontalSize = 18.dp, verticalSize = 8.dp) {
            NativeGradientText(text = "Live Forever", type = NativeGradientTextType.Info)
            NativeGradientText(text = "Live Forever", type = NativeGradientTextType.Danger)
        }
    }

    NativeGradientText(
        text = "Married with Children",
        size = 24.sp,
        type = NativeGradientTextType.Warning,
    )
    NativeGradientText(
        text = "Back in the USSR",
        size = 24.sp,
        type = NativeGradientTextType.Success,
    )
}
""".trimIndent()

private fun gradientTextCustomCode(): String = """
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    NativeGradientText(
        text = "定制颜色",
        size = 24.sp,
        gradient = NativeGradientTextGradient.Linear(
            from = Color(0xFF555555),
            to = Color(0xFFAAAAAA),
        ),
    )

    NativeGradientText(
        text = "定制颜色",
        size = 24.sp,
        gradient = NativeGradientTextGradient.Linear(
            degrees = 180f,
            from = Color(0xFF555555),
            to = Color(0xFFAAAAAA),
        ),
    )

    NativeGradientText(
        text = "瞎写的颜色",
        size = 24.sp,
        gradient = NativeGradientTextGradient.Custom(
            Brush.linearGradient(
                0f to Color.Red,
                0.5f to Color.Green,
                1f to Color.Blue,
            ),
        ),
    )
}
""".trimIndent()

private fun gradientTextSlotCode(): String = """
NativeGradientText(
    size = 28.sp,
    gradient = NativeGradientTextGradient.Linear(
        from = Color(0xFF7C3AED),
        to = Color(0xFF06B6D4),
        degrees = 90f,
    ),
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("组合")
        Text("内容", fontWeight = FontWeight.Bold)
    }
}
""".trimIndent()

private fun gradientTextThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                gradientText = { tokens ->
                    tokens.copy(
                        fontWeight = 700,
                        rotateDegrees = 135f,
                        primaryTone = NativeGradientTextToneTokens(
                            colorStart = Color(0xFFFFD166),
                            colorEnd = Color(0xFF06D6A0),
                        ),
                    )
                },
            ),
        ),
    ),
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NativeGradientText(text = "NativeUI", size = 34.sp)
        NativeGradientText(text = "Gradient", size = 34.sp)
    }
}
""".trimIndent()
