package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeAlert
import xyz.labmem.compose.nativeui.components.NativeAlertType
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeSpin
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun SpinPageAdvanced() {
    var wrapShow by remember { mutableStateOf(false) }
    var descriptionShow by remember { mutableStateOf(false) }
    var delayShow by remember { mutableStateOf(false) }

    DocPageHeader(
        title = "加载 Spin",
        subtitle = "按理说它叫做 Loading 也可以，但是为啥叫 Spin 呢？因为还有一个属性更少的内部组件叫 Loading。",
    )

    DocSection(title = "组件示例") {
        DocCardGrid(
            cards = {
                listOf(
                    DocDemoCardSpec(
                        title = "基础用法",
                        description = "有 `small`、`medium` 和 `large` 的 Spin.",
                        code = { basicSpinCode() },
                    ) {
                        DocDemoRow {
                            NativeSpin(size = 28.dp)
                            NativeSpin(size = 34.dp)
                            NativeSpin(size = 40.dp)
                        }
                    },
                    DocDemoCardSpec(
                        title = "填充内容",
                        description = "你可以把其他内容包裹在 Spin 中。",
                        code = { wrapSpinCode() },
                    ) {
                        NativeSpin(
                            show = wrapShow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SpinDemoAlert()
                        }
                        NativeButton(text = demoText("点击来转圈")) {
                            wrapShow = !wrapShow
                        }
                    },
                    DocDemoCardSpec(
                        title = "文字信息",
                        description = "你可以在圈圈的下面放一点文字信息。",
                        code = { descriptionSpinCode() },
                    ) {
                        NativeSpin(
                            show = descriptionShow,
                            modifier = Modifier.fillMaxWidth(),
                            descriptionContent = {
                                Text(demoText("你不知道你有多幸运"))
                            },
                        ) {
                            SpinDemoAlert()
                        }
                        NativeButton(text = demoText("点击来转圈")) {
                            descriptionShow = !descriptionShow
                        }
                    },
                    DocDemoCardSpec(
                        title = "自定义图标",
                        description = "",
                        code = { customizeIconSpinCode() },
                    ) {
                        NativeSpin(
                            show = false,
                            icon = {
                                DemoXIcon("ionicons5:Reload", size = 34.dp)
                            },
                        )
                    },
                    DocDemoCardSpec(
                        title = "延迟",
                        description = "你可以设置一个显示延迟时间。在延迟时间到达前结束，Spin 将不会显示",
                        code = { delaySpinCode() },
                    ) {
                        NativeSpin(
                            show = delayShow,
                            delayMillis = 1000,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SpinDemoAlert(title = "La La La")
                        }
                        NativeButton(text = demoText(if (delayShow) "不要再转啦" else "点击来转圈")) {
                            delayShow = !delayShow
                        }
                    },
                    DocDemoCardSpec(
                        title = "阻塞性方法 Debug",
                        description = "在调用 alert() 之类的阻塞性方法的时候，仍然可看到旋转动画，但不会有圆圈的收缩和伸展动画。",
                        code = { blockingDebugSpinCode() },
                    ) {
                        val alertMessage = demoText("已举办!")
                        var fallbackVisible by remember { mutableStateOf(false) }
                        DocDemoRow {
                            NativeButton(text = demoText("点此报警")) {
                                fallbackVisible = !demoShowBlockingAlert(alertMessage)
                            }
                            NativeSpin(size = 28.dp)
                            NativeSpin(size = 34.dp)
                            NativeSpin(size = 40.dp)
                        }
                        if (fallbackVisible) {
                            NativeAlert(
                                title = alertMessage,
                                type = NativeAlertType.Info,
                                modifier = Modifier.padding(top = 10.dp),
                            )
                        }
                    },
                )
            },
        )
    }

    DocApiSection(
        title = "NativeSpin API",
        rows = listOf(
            DocApiRow("spinning", "Boolean", "true", "兼容 Naive UI 已废弃的 spinning；show 为空时使用它。"),
            DocApiRow("show", "Boolean?", "null", "包裹内容时是否显示加载态；直接使用 Spin 时和 Naive UI 一样不生效。"),
            DocApiRow("description", "String?", "null", "加载说明文本，对应 Naive UI description prop。"),
            DocApiRow("descriptionContent", "(@Composable () -> Unit)?", "null", "加载说明插槽，对应 Naive UI #description。"),
            DocApiRow("size", "Dp", "34.dp", "加载指示器尺寸；28/34/40.dp 对应 small/medium/large。"),
            DocApiRow("color", "Color", "theme.primary", "默认指示器颜色。"),
            DocApiRow("stroke", "Color?", "null", "显式指定描边颜色，优先于 color。"),
            DocApiRow("strokeWidth", "Float?", "null", "加载图标相对线宽，按 Naive UI 外半径 100 的语义换算。"),
            DocApiRow("radius", "Float", "100f", "加载图标外侧半径，按 Naive UI spinProps.radius 语义换算。"),
            DocApiRow("scale", "Float", "1f", "加载图标缩放比例，对应 Naive UI spinProps.scale。"),
            DocApiRow("delayMillis", "Int", "0", "延迟显示加载态，单位毫秒；只在包裹内容时生效。"),
            DocApiRow("rotateIcon", "Boolean", "true", "自定义图标是否旋转；默认加载图标始终旋转。"),
            DocApiRow("icon", "(@Composable () -> Unit)?", "null", "自定义加载图标，对应 Naive UI #icon。"),
            DocApiRow("contentModifier", "Modifier", "Modifier", "内容包裹层修饰符，对应 content-class/content-style 的 Compose 映射。"),
            DocApiRow("content", "(@Composable BoxScope.() -> Unit)?", "null", "默认内容插槽；传入后 Spin 会包裹内容。"),
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符。"),
            DocApiRow(
                "style",
                "NativeSpinStyle",
                "NativeSpinStyle()",
                "定制化重载为 root/content/overlay/indicator/description 提供读取 loading/hasContent/delayed 的状态样式。",
                descriptionKey = "demo.customization.api.spin.style",
            ),
            DocApiRow(
                "interactions",
                "NativeSpinInteractions",
                "NativeSpinInteractions()",
                "为五个公开 part 绑定语义事件；overlay/indicator/description 向 Spin root 传播。",
                descriptionKey = "demo.customization.api.spin.interactions",
            ),
        ),
    )

    DocApiSection(
        title = "NativeLoadingSpinner API",
        rows = listOf(
            DocApiRow("size", "Dp", "14.dp", "底层加载圆环尺寸；NativeSpin 会按 Spin size 传入。"),
            DocApiRow("color", "Color", "-", "圆环颜色。"),
            DocApiRow("strokeWidth", "Float", "1.8f", "绘制线宽；这是像素线宽，不是 Spin 的相对线宽。"),
            DocApiRow("sweepAngle", "Float", "300f", "最大弧线角度；会限制在 20 到 340 度之间。"),
            DocApiRow("durationMillis", "Int?", "null", "圆环伸缩动画时长；null 使用主题慢速动画，最小会按 1ms 处理。"),
            DocApiRow("scale", "Float", "1f", "圆环整体缩放，最小按 0.01 处理。"),
            DocApiRow("trackAlpha", "Float", "0f", "轨道透明度；0 表示不绘制轨道。"),
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符。"),
        ),
    )
}

@Composable
private fun SpinDemoAlert(
    title: String = "啦啦啦",
    content: String = "明天再打开行李箱。宝贝，挂电话啦。",
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusSmall)
    val successTone = if (palette.isDark) palette.primarySuppl else palette.success
    val titleColor = if (palette.isDark) palette.text else Color(0xFF1F2225)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(successTone.copy(alpha = if (palette.isDark) 0.25f else 0.08f), shape)
            .border(1.dp, successTone.copy(alpha = if (palette.isDark) 0.35f else 0.25f), shape),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 11.dp),
        ) {
            DemoXIcon(
                "ionicons5:CheckmarkCircle",
                size = 24.dp,
                tint = successTone,
            )
        }
        Column(
            modifier = Modifier.padding(start = 44.dp, top = 13.dp, end = 13.dp, bottom = 13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text(
                text = demoText(title),
                color = titleColor,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 19.sp,
            )
            Text(
                text = demoText(content),
                color = palette.text,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

private fun basicSpinCode(): String = """
    DocDemoRow {
        // 28/34/40.dp 对应 Naive UI 的 small/medium/large；
        // 默认相对线宽分别是 20/18/16，所以视觉粗细会有轻微差异。
        NativeSpin(size = 28.dp)
        NativeSpin(size = 34.dp)
        NativeSpin(size = 40.dp)
    }
""".trimIndent()

private fun wrapSpinCode(): String = """
    var show by remember { mutableStateOf(false) }

    // show 只在包裹内容时控制加载态；直接使用 Spin 时不生效。
    NativeSpin(
        show = show,
        modifier = Modifier.fillMaxWidth()
    ) {
        SpinDemoAlert()
    }
    NativeButton(text = "点击来转圈") {
        show = !show
    }
""".trimIndent()

private fun descriptionSpinCode(): String = """
    var show by remember { mutableStateOf(false) }

    NativeSpin(
        show = show,
        modifier = Modifier.fillMaxWidth(),
        // 对应 Naive UI 的 #description 插槽。
        descriptionContent = {
            Text("你不知道你有多幸运")
        }
    ) {
        SpinDemoAlert()
    }
    NativeButton(text = "点击来转圈") {
        show = !show
    }
""".trimIndent()

private fun customizeIconSpinCode(): String = """
    NativeSpin(
        // 直接使用 Spin 时，show 不会隐藏加载图标；这和 Naive UI 一致。
        show = false,
        icon = {
            DemoXIcon("ionicons5:Reload", size = 34.dp)
        }
    )
""".trimIndent()

private fun delaySpinCode(): String = """
    var show by remember { mutableStateOf(false) }

    // delayMillis 只延迟显示 Spin，不延迟内容本身。
    NativeSpin(
        show = show,
        delayMillis = 1000,
        modifier = Modifier.fillMaxWidth()
    ) {
        SpinDemoAlert(title = "La La La")
    }
    NativeButton(text = if (show) "不要再转啦" else "点击来转圈") {
        show = !show
    }
""".trimIndent()

private fun blockingDebugSpinCode(): String = """
    NativeButton(text = "点此报警") {
        JOptionPane.showMessageDialog(null, "已举办!")
    }
    NativeSpin(size = 28.dp)
    NativeSpin(size = 34.dp)
    NativeSpin(size = 40.dp)
""".trimIndent()
