package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
@ReadOnlyComposable
private fun numberAnimationMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun numberAnimationDemoTitleKey(id: String): String = "demo.numberAnimation.demos.$id.title"

private fun numberAnimationDemoDescriptionKey(id: String): String = "demo.numberAnimation.demos.$id.description"

private fun numberAnimationApiSectionKey(id: String): String = "demo.numberAnimation.apiSections.$id"

private fun numberAnimationApiRow(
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
    descriptionKey = "demo.numberAnimation.api.$section.$key",
)

@Composable
fun NumberAnimationPageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    DocPageHeader(
        title = "数字动画 Number Animation",
        subtitle = "这个动画，那么有科技感，快请到我们的大屏上来。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                numberAnimationCard("basic", "基础用法", "组合 Statistic 展示一个可重新播放的数字动画。", numberAnimationBasicCode()) {
                    NumberAnimationBasicDemo()
                },
                numberAnimationCard("precision", "精度", "使用 precision 设定精度。", numberAnimationPrecisionCode()) {
                    NumberAnimationPrecisionDemo()
                },
                numberAnimationCard("separator", "分隔符", "欢乐豆太多的时候容易数不清有几位。", numberAnimationSeparatorCode()) {
                    NumberAnimationSeparatorDemo()
                },
                numberAnimationCard("intl", "国际化", "使用 locale 设定数字分隔符和小数点语言。", numberAnimationIntlCode()) {
                    NumberAnimationIntlDemo()
                },
                numberAnimationCard("finish", "结束的回调", "动画完成时触发 onFinish。", numberAnimationFinishCode()) {
                    NumberAnimationFinishDemo(onPushMessage)
                },
            )
        }
    }

    DocApiSection(
        title = "NumberAnimation Props",
        titleKey = numberAnimationApiSectionKey("props"),
        rows = listOf(
            numberAnimationApiRow("props", "from", "from", "Double", "0.0", "数值动画起始值。"),
            numberAnimationApiRow("props", "to", "to", "Double", "0.0", "数值动画目标值。"),
            numberAnimationApiRow("props", "active", "active", "Boolean", "true", "是否自动播放动画；false 时停在 from，使用 controller.play() 手动播放。"),
            numberAnimationApiRow("props", "duration", "duration", "Int", "2000", "动画持续时间，单位毫秒；源码默认值为 2000ms。"),
            numberAnimationApiRow("props", "precision", "precision", "Int", "0", "保留小数点后几位。"),
            numberAnimationApiRow("props", "showSeparator", "showSeparator", "Boolean", "false", "是否显示千分位分隔符。"),
            numberAnimationApiRow("props", "locale", "locale", "String?", "null", "数字格式化语言，例如 ru-RU；为 null 时使用 JVM 默认 Locale。"),
            numberAnimationApiRow("props", "controller", "controller", "NativeNumberAnimationController", "rememberNativeNumberAnimationController()", "数字动画控制器，当前提供 play()。"),
            numberAnimationApiRow("props", "tabularNums", "tabularNums", "Boolean", "true", "是否使用等宽数字特性，避免动画过程数字宽度跳动。"),
            numberAnimationApiRow("props", "onFinish", "onFinish", "() -> Unit", "null", "动画结束回调。"),
            numberAnimationApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ),
    )

    DocApiSection(
        title = "Methods / Formatting / Differences",
        titleKey = numberAnimationApiSectionKey("usage"),
        rows = listOf(
            numberAnimationApiRow("usage", "play", "NativeNumberAnimationController.play()", "() -> Unit", "-", "播放动画，对应 Naive UI 暴露的 play method。"),
            numberAnimationApiRow("usage", "format", "formatNativeNumberAnimation()", "(value, precision, showSeparator, locale) -> String", "-", "公共格式化函数，便于测试或在自定义组合里复用。"),
            numberAnimationApiRow("usage", "statistic", "NativeStatistic", "-", "-", "Number Animation 没有独立视觉 token；需要 label、prefix、suffix 时推荐组合 NativeStatistic。"),
            numberAnimationApiRow("usage", "locale", "Locale", "-", "-", "Naive UI 使用浏览器 Intl；Compose Desktop 使用 JVM Locale / NumberFormat，极少数 locale 的细节可能随 JDK 数据而不同。"),
            numberAnimationApiRow("usage", "durationDefault", "duration", "-", "-", "Naive 源码默认 duration 为 2000ms，demo-entry 表格写 3000ms；Compose 侧按源码实现。"),
        ),
    )
}

private fun numberAnimationCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = numberAnimationDemoTitleKey(id),
    descriptionKey = numberAnimationDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun NumberAnimationBasicDemo() {
    val controller = rememberNativeNumberAnimationController()
    NativeSpace(vertical = true, size = 12.dp) {
        NativeStatistic(
            label = numberAnimationMessage("demo.numberAnimation.samples.processed", "你一共处理了"),
            tabularNums = true,
            suffix = { Text(numberAnimationMessage("demo.numberAnimation.samples.messages", "条群消息")) },
        ) {
            NativeNumberAnimation(controller = controller, from = 0.0, to = 12_039.0)
        }
        Text(numberAnimationMessage("demo.numberAnimation.samples.encouragement", "花时间、花精力、花心思，愿你每一份努力都不负所望"))
        NativeButton(text = numberAnimationMessage("demo.numberAnimation.samples.play", "播放"), size = NativeSize.Small, onClick = controller::play)
    }
}

@Composable
private fun NumberAnimationPrecisionDemo() {
    val controller = rememberNativeNumberAnimationController()
    NativeSpace(vertical = true, size = 12.dp) {
        NativeStatistic(label = "JJJJNM", tabularNums = true) {
            NativeNumberAnimation(
                controller = controller,
                from = 0.0,
                to = 24.0,
                active = false,
                precision = 2,
            )
        }
        NativeButton(text = numberAnimationMessage("demo.numberAnimation.samples.play", "播放"), size = NativeSize.Small, onClick = controller::play)
    }
}

@Composable
private fun NumberAnimationSeparatorDemo() {
    val controller = rememberNativeNumberAnimationController()
    NativeSpace(vertical = true, size = 12.dp) {
        NativeStatistic(label = numberAnimationMessage("demo.numberAnimation.samples.target", "一个小目标"), tabularNums = true) {
            NativeNumberAnimation(
                controller = controller,
                from = 0.0,
                to = 100_000_000.0,
                active = false,
                showSeparator = true,
            )
        }
        NativeButton(text = numberAnimationMessage("demo.numberAnimation.samples.play", "播放"), size = NativeSize.Small, onClick = controller::play)
    }
}

@Composable
private fun NumberAnimationIntlDemo() {
    val controller = rememberNativeNumberAnimationController()
    NativeSpace(vertical = true, size = 12.dp) {
        NativeStatistic(label = numberAnimationMessage("demo.numberAnimation.samples.russian", "你可能不知道俄语的小数点是逗号"), tabularNums = true) {
            NativeNumberAnimation(
                controller = controller,
                from = 0.0,
                to = 699_700.699,
                active = false,
                precision = 3,
                locale = "ru-RU",
                showSeparator = true,
            )
        }
        NativeButton(text = numberAnimationMessage("demo.numberAnimation.samples.play", "播放"), size = NativeSize.Small, onClick = controller::play)
    }
}

@Composable
private fun NumberAnimationFinishDemo(
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    val controller = rememberNativeNumberAnimationController()
    val finishedText = numberAnimationMessage("demo.numberAnimation.samples.finished", "Finished")
    NativeSpace(vertical = true, size = 12.dp) {
        NativeStatistic(label = numberAnimationMessage("demo.numberAnimation.samples.finishLabel", "完成之后发个消息"), tabularNums = true) {
            NativeNumberAnimation(
                controller = controller,
                from = 0.0,
                to = 100_000_000.0,
                active = false,
                showSeparator = true,
                onFinish = {
                    onPushMessage(
                        NativeMessageItem(
                            content = finishedText,
                            type = NativeMessageType.Success,
                        ),
                    )
                },
            )
        }
        NativeButton(text = numberAnimationMessage("demo.numberAnimation.samples.start", "开始"), size = NativeSize.Small, onClick = controller::play)
    }
}

private fun numberAnimationBasicCode(): String = """
    val controller = rememberNativeNumberAnimationController()

    NativeSpace(vertical = true, size = 12.dp) {
        NativeStatistic(
            label = "你一共处理了",
            tabularNums = true,
            suffix = { Text("条群消息") }
        ) {
            NativeNumberAnimation(
                controller = controller,
                from = 0.0,
                to = 12_039.0
            )
        }
        Text("花时间、花精力、花心思，愿你每一份努力都不负所望")
        NativeButton(text = "播放", onClick = controller::play)
    }
""".trimIndent()

private fun numberAnimationPrecisionCode(): String = """
    val controller = rememberNativeNumberAnimationController()

    NativeStatistic(label = "JJJJNM", tabularNums = true) {
        NativeNumberAnimation(
            controller = controller,
            from = 0.0,
            to = 24.0,
            active = false,
            precision = 2
        )
    }
    NativeButton(text = "播放", onClick = controller::play)
""".trimIndent()

private fun numberAnimationSeparatorCode(): String = """
    val controller = rememberNativeNumberAnimationController()

    NativeStatistic(label = "一个小目标", tabularNums = true) {
        NativeNumberAnimation(
            controller = controller,
            from = 0.0,
            to = 100_000_000.0,
            active = false,
            showSeparator = true
        )
    }
    NativeButton(text = "播放", onClick = controller::play)
""".trimIndent()

private fun numberAnimationIntlCode(): String = """
    val controller = rememberNativeNumberAnimationController()

    NativeStatistic(label = "你可能不知道俄语的小数点是逗号", tabularNums = true) {
        NativeNumberAnimation(
            controller = controller,
            from = 0.0,
            to = 699_700.699,
            active = false,
            precision = 3,
            locale = "ru-RU",
            showSeparator = true
        )
    }
    NativeButton(text = "播放", onClick = controller::play)
""".trimIndent()

private fun numberAnimationFinishCode(): String = """
    val controller = rememberNativeNumberAnimationController()

    NativeStatistic(label = "完成之后发个消息", tabularNums = true) {
        NativeNumberAnimation(
            controller = controller,
            from = 0.0,
            to = 100_000_000.0,
            active = false,
            showSeparator = true,
            onFinish = {
                onPushMessage(
                    NativeMessageItem(
                        content = "Finished",
                        type = NativeMessageType.Success
                    )
                )
            }
        )
    }
    NativeButton(text = "开始", onClick = controller::play)
""".trimIndent()
