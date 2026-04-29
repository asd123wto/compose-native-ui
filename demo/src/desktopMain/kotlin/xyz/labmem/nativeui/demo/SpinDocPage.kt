package xyz.labmem.nativeui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.swing.JOptionPane
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSpin
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun SpinPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val scope = rememberCoroutineScope()
    var wrapShow by remember { mutableStateOf(false) }
    var descriptionShow by remember { mutableStateOf(false) }
    var customIconShow by remember { mutableStateOf(true) }
    var delayShow by remember { mutableStateOf(false) }

    DocPageHeader(
        title = "加载 Spin",
        subtitle = "按理说它叫做 Loading 也可以，但是为啥叫 Spin 呢？因为还有一个属性更少的内部组件叫 Loading。",
    )


    DocSection(
        title = "组件示例",
    ) {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "提供 small、medium、large 三种常用尺寸。",
                    code = { """
                        DocDemoRow {
                            NativeSpin(size = 16.dp)
                            NativeSpin(size = 20.dp)
                            NativeSpin(size = 28.dp)
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeSpin(size = 16.dp)
                        NativeSpin(size = 20.dp)
                        NativeSpin(size = 28.dp)
                    }
                },
                DocDemoCardSpec(
                    title = "填充内容",
                    description = "将其他内容包裹在 Spin 中，通过 show 控制遮罩显示。",
                    code = { """
                        NativeSpin(
                            show = wrapShow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            DocTabsPanel(
                                title = "啦啦啦",
                                desc = "明天再打开行李箱。宝贝，挂电话啦。"
                            )
                        }
                    """.trimIndent() },
                ) {
                    NativeSpin(
                        show = wrapShow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DocTabsPanel(
                            title = "啦啦啦",
                            desc = "明天再打开行李箱。宝贝，挂电话啦。",
                        )
                    }
                    NativeButton(text = if (wrapShow) "不要再转啦" else "点击来转圈") {
                        wrapShow = !wrapShow
                    }
                },
                DocDemoCardSpec(
                    title = "文字信息",
                    description = "可以在圈圈下面放一段文字说明当前加载状态。",
                    code = { """
                        NativeSpin(
                            show = descriptionShow,
                            modifier = Modifier.fillMaxWidth(),
                            description = "你不知道你有多幸运"
                        ) {
                            DocTabsPanel(
                                title = "啦啦啦",
                                desc = "明天再打开行李箱。宝贝，挂电话啦。"
                            )
                        }
                    """.trimIndent() },
                ) {
                    NativeSpin(
                        show = descriptionShow,
                        modifier = Modifier.fillMaxWidth(),
                        description = "你不知道你有多幸运",
                    ) {
                        DocTabsPanel(
                            title = "啦啦啦",
                            desc = "明天再打开行李箱。宝贝，挂电话啦。",
                        )
                    }
                    NativeButton(text = demoText("点击来转圈")) {
                        descriptionShow = !descriptionShow
                    }
                },
                DocDemoCardSpec(
                    title = "自定义图标",
                    description = "用自定义图标替换默认 Spin 指示器，并保持旋转。",
                    code = { """
                        NativeSpin(
                            show = customIconShow,
                            size = 24.dp,
                            icon = {
                                Text(
                                    text = "↻",
                                    color = palette.primary,
                                    fontSize = 22.sp
                                )
                            }
                        )
                    """.trimIndent() },
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        NativeSpin(
                            show = customIconShow,
                            size = 24.dp,
                            icon = {
                                Text(
                                    text = "↻",
                                    color = palette.primary,
                                    fontSize = 22.sp,
                                )
                            },
                        )
                    }
                    NativeButton(text = if (customIconShow) "隐藏图标" else "显示图标") {
                        customIconShow = !customIconShow
                    }
                },
                DocDemoCardSpec(
                    title = "延迟",
                    description = "设置 delay 后，如果在延迟时间结束前已经完成，就不会显示 Spin，适合避免闪烁。",
                    code = { """
                        NativeSpin(
                            show = delayShow,
                            delayMillis = 1000,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            DocTabsPanel(
                                title = "啦啦啦",
                                desc = "明天再打开行李箱。宝贝，挂电话啦。"
                            )
                        }
                    """.trimIndent() },
                ) {
                    NativeSpin(
                        show = delayShow,
                        delayMillis = 1000,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DocTabsPanel(
                            title = "啦啦啦",
                            desc = "明天再打开行李箱。宝贝，挂电话啦。",
                        )
                    }
                    NativeButton(text = if (delayShow) "停止延迟加载" else "点击来转圈") {
                        if (!delayShow) {
                            scope.launch {
                                delayShow = true
                                delay(1800)
                                delayShow = false
                            }
                        } else {
                            delayShow = false
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "阻塞性方法 Debug",
                    description = "桌面端调用阻塞对话框时，能用这个示例观察加载动画在阻塞场景下的表现。",
                    code = { """
                        NativeButton(text = "点此报警") {
                            JOptionPane.showMessageDialog(null, "已警告")
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("点此报警")) {
                            JOptionPane.showMessageDialog(null, "已警告")
                        }
                        NativeSpin(size = 16.dp)
                        NativeSpin(size = 20.dp)
                        NativeSpin(size = 28.dp)
                    }
                    Text(
                        text = demoText("提示：桌面端阻塞调用会更明显地冻结 UI，这和浏览器环境会有差异。"),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeSpin API",
        rows = listOf(
            DocApiRow("spinning", "Boolean", "true", "是否显示加载状态"),
            DocApiRow("show", "Boolean?", "null", "与 spinning 等价的受控别名，优先级更高"),
            DocApiRow("description", "String?", "null", "加载说明文本"),
            DocApiRow("size", "Dp", "20.dp", "加载指示器尺寸"),
            DocApiRow("color", "Color", "theme.primary", "默认指示器颜色"),
            DocApiRow("stroke", "Color?", "null", "显式指定描边颜色，优先于 color"),
            DocApiRow("delayMillis", "Int", "0", "延迟显示加载态，单位毫秒"),
            DocApiRow("rotateIcon", "Boolean", "true", "自定义图标是否跟随旋转"),
            DocApiRow("strokeWidth", "Float", "2f", "默认指示器线宽"),
            DocApiRow("scale", "Float", "1f", "指示器整体缩放"),
            DocApiRow("icon", "(@Composable () -> Unit)?", "null", "自定义加载图标"),
            DocApiRow("content", "(@Composable BoxScope.() -> Unit)?", "null", "被遮罩包裹的内容"),
            DocApiRow("modifier", "Modifier", "Modifier", "外层修饰符"),
        ),
    )

}
