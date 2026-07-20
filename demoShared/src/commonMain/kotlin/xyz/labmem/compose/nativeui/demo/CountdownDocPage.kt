package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
@ReadOnlyComposable
private fun countdownMessage(key: String, fallback: String): String =
    NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)

private fun countdownDemoTitleKey(id: String): String = "demo.countdown.demos.$id.title"

private fun countdownDemoDescriptionKey(id: String): String = "demo.countdown.demos.$id.description"

private fun countdownApiSectionKey(id: String): String = "demo.countdown.apiSections.$id"

private fun countdownApiRow(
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
    descriptionKey = "demo.countdown.api.$section.$key",
)

@Composable
fun CountdownPageAdvanced() {
    DocPageHeader(
        title = "倒计时 Countdown",
        subtitle = "每过一秒，就会少一秒。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                countdownCard("basic", "基础用法", "一个字符串而已。", countdownBasicCode()) {
                    CountdownBasicDemo()
                },
                countdownCard("precision", "精度", "知道的太多对你没有好处。", countdownPrecisionCode()) {
                    CountdownPrecisionDemo()
                },
                countdownCard("render", "自定义倒计时", "通过 render 自定义时间字符串，并放进 Statistic 的默认值 slot。", countdownRenderCode()) {
                    CountdownRenderDemo()
                },
                countdownCard("reset", "重置", "通过 controller.reset() 重新开始倒计时。", countdownResetCode()) {
                    CountdownResetDemo()
                },
                countdownCard("finish", "完成回调", "倒计时结束时触发 onFinish；reset 后可以再次触发。", countdownFinishCode()) {
                    CountdownFinishDemo()
                },
            )
        }
    }

    DocApiSection(
        title = "Countdown Props",
        titleKey = countdownApiSectionKey("props"),
        rows = listOf(
            countdownApiRow("props", "duration", "duration", "Long", "0", "倒计时持续时间，单位毫秒。Compose 侧会响应 duration，改变后按新值重置当前倒计时。"),
            countdownApiRow("props", "active", "active", "Boolean", "true", "是否处于计时状态；切到 false 会暂停，切回 true 会从暂停点继续。"),
            countdownApiRow("props", "precision", "precision", "0 | 1 | 2 | 3", "0", "秒的小数精度；Compose 侧会限制到 0..3。"),
            countdownApiRow("props", "controller", "controller", "NativeCountdownController", "rememberNativeCountdownController()", "倒计时控制器，当前提供 reset()。"),
            countdownApiRow("props", "tabularNums", "tabularNums", "Boolean", "true", "是否使用等宽数字特性；默认开启，便于倒计时不抖动。"),
            countdownApiRow("props", "render", "render", "(NativeCountdownTimeInfo) -> String", "null", "自定义时间字符串渲染函数，对应 Naive UI render prop。"),
            countdownApiRow("props", "content", "content", "@Composable (NativeCountdownTimeInfo) -> Unit", "null", "自定义时间内容 slot；优先用于需要图标、颜色或多段内容的 Compose 场景。"),
            countdownApiRow("props", "onFinish", "onFinish", "() -> Unit", "null", "倒计时结束回调；一次倒计时只触发一次，reset 后可再次触发。"),
            countdownApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "Compose 布局修饰符。"),
        ) + customizationApiRows("style", "NativeCountdownStyle", "NativeCountdownInteractions"),
    )

    DocApiSection(
        title = "Methods / Types / Differences",
        titleKey = countdownApiSectionKey("usage"),
        rows = listOf(
            countdownApiRow("usage", "reset", "NativeCountdownController.reset()", "() -> Unit", "-", "重置倒计时，等价于 Naive UI 暴露的 reset method。一个 controller 应绑定一个当前 Countdown；旧组合销毁不会解绑后来的绑定。"),
            countdownApiRow("usage", "timeInfo", "NativeCountdownTimeInfo", "hours / minutes / seconds / milliseconds / totalMilliseconds", "-", "render 回调收到的时间信息；hours 是总小时数，不会按天取余。"),
            countdownApiRow("usage", "statistic", "NativeStatistic", "-", "-", "Countdown 没有独立视觉 token；需要 label、prefix 或 suffix 时推荐组合 NativeStatistic。"),
            countdownApiRow("usage", "durationReactive", "precision / performance", "-", "-", "precision=0/1/2 分别按秒、100ms、10ms 对齐刷新；precision=2/3 约 30fps。低精度更省电，列表中优先使用 precision=0。"),
        ),
    )
}

private fun countdownCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = countdownDemoTitleKey(id),
    descriptionKey = countdownDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun CountdownBasicDemo() {
    var active by remember { mutableStateOf(false) }
    DocDemoRow {
        NativeCountdown(duration = 5_000L, active = active)
        NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
    }
}

@Composable
private fun CountdownPrecisionDemo() {
    var active by remember { mutableStateOf(false) }
    NativeSpace(size = 12.dp, wrap = true, align = NativeSpaceAlign.Center) {
        NativeCountdown(duration = 3_600_000L, active = active)
        NativeCountdown(duration = 3_600_000L, active = active, precision = 1)
        NativeCountdown(duration = 3_600_000L, active = active, precision = 2)
        NativeCountdown(duration = 3_600_000L, active = active, precision = 3)
        NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
    }
}

@Composable
private fun CountdownRenderDemo() {
    var active by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        NativeStatistic(
            modifier = Modifier.weight(1f),
            label = countdownMessage("demo.countdown.samples.statisticLabel", "大哥你玩技术，玩它有啥用啊"),
            tabularNums = true,
        ) {
            NativeCountdown(
                duration = 996_000L,
                active = active,
                render = ::renderCountdownText,
            )
        }
        NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
    }
}

private fun renderCountdownText(info: NativeCountdownTimeInfo): String {
    return "烫烫烫${info.hours.toString().padStart(2, '0')}锟斤拷${info.minutes.toString().padStart(2, '0')}:${info.seconds.toString().padStart(2, '0')}"
}

@Composable
private fun CountdownResetDemo() {
    var active by remember { mutableStateOf(true) }
    val controller = rememberNativeCountdownController()
    DocDemoRow {
        NativeCountdown(
            duration = 86_400_000L,
            active = active,
            controller = controller,
        )
        NativeButton(
            text = countdownMessage("demo.countdown.samples.reset", "重置"),
            size = xyz.labmem.compose.nativeui.core.NativeSize.Tiny,
            level = NativeButtonLevel.Tertiary,
            onClick = { controller.reset() },
        )
        NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
    }
}

@Composable
private fun CountdownFinishDemo() {
    var active by remember { mutableStateOf(false) }
    var finishedCount by remember { mutableIntStateOf(0) }
    val controller = rememberNativeCountdownController()
    NativeSpace(vertical = true, size = 12.dp) {
        DocDemoRow {
            NativeCountdown(
                duration = 3_000L,
                active = active,
                controller = controller,
                onFinish = {
                    active = false
                    finishedCount += 1
                },
            )
            NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
            NativeButton(
                text = countdownMessage("demo.countdown.samples.reset", "重置"),
                size = xyz.labmem.compose.nativeui.core.NativeSize.Tiny,
                level = NativeButtonLevel.Tertiary,
                onClick = {
                    controller.reset()
                    active = true
                },
            )
        }
        Text(countdownMessage("demo.countdown.samples.finishCount", "完成次数：{count}").replace("{count}", finishedCount.toString()))
    }
}

private fun countdownBasicCode(): String = """
    var active by remember { mutableStateOf(false) }

    DocDemoRow {
        NativeCountdown(duration = 5_000L, active = active)
        NativeSwitch(
            value = active,
            onUpdateValue = { active = it as Boolean }
        )
    }
""".trimIndent()

private fun countdownPrecisionCode(): String = """
    var active by remember { mutableStateOf(false) }

    NativeSpace(size = 12.dp, wrap = true, align = NativeSpaceAlign.Center) {
        NativeCountdown(duration = 3_600_000L, active = active)
        NativeCountdown(duration = 3_600_000L, active = active, precision = 1)
        NativeCountdown(duration = 3_600_000L, active = active, precision = 2)
        NativeCountdown(duration = 3_600_000L, active = active, precision = 3)
        NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
    }
""".trimIndent()

private fun countdownRenderCode(): String = """
    var active by remember { mutableStateOf(false) }

    NativeStatistic(
        label = "大哥你玩技术，玩它有啥用啊",
        tabularNums = true
    ) {
        NativeCountdown(
            duration = 996_000L,
            active = active,
            content = { info ->
                Text(
                    "烫烫烫${'$'}{info.hours.toString().padStart(2, '0')}锟斤拷" +
                        "${'$'}{info.minutes.toString().padStart(2, '0')}:${'$'}{info.seconds.toString().padStart(2, '0')}"
                )
            }
        )
    }
""".trimIndent()

private fun countdownResetCode(): String = """
    var active by remember { mutableStateOf(true) }
    val controller = rememberNativeCountdownController()

    DocDemoRow {
        NativeCountdown(
            duration = 86_400_000L,
            active = active,
            controller = controller
        )
        NativeButton(
            text = "重置",
            size = NativeSize.Tiny,
            level = NativeButtonLevel.Tertiary,
            onClick = { controller.reset() }
        )
        NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
    }
""".trimIndent()

private fun countdownFinishCode(): String = """
    var active by remember { mutableStateOf(false) }
    var finishedCount by remember { mutableIntStateOf(0) }
    val controller = rememberNativeCountdownController()

    NativeSpace(vertical = true, size = 12.dp) {
        DocDemoRow {
            NativeCountdown(
                duration = 3_000L,
                active = active,
                controller = controller,
                onFinish = {
                    active = false
                    finishedCount += 1
                }
            )
            NativeSwitch(value = active, onUpdateValue = { active = it as Boolean })
            NativeButton(
                text = "重置",
                size = NativeSize.Tiny,
                level = NativeButtonLevel.Tertiary,
                onClick = {
                    controller.reset()
                    active = true
                }
            )
        }
        Text("完成次数：${'$'}finishedCount")
    }
""".trimIndent()
