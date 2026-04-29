package xyz.labmem.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonTone
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessagePlacement
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun MessagePageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
    messagePlacement: NativeMessagePlacement,
    onMessagePlacementChange: (NativeMessagePlacement) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    var closeCount by remember { mutableIntStateOf(0) }

    fun push(item: NativeMessageItem) {
        val originalOnClose = item.onClose
        onPushMessage(
            item.copy(
                onClose = {
                    originalOnClose?.invoke()
                    closeCount += 1
                },
            ),
        )
    }

    DocPageHeader(
        title = "消息 Message",
        subtitle = "（一般是）从浏览器顶部降下来的神谕。",
    )


    DocSection(title = "演示") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "位置 placement",
                    description = "支持 top、top-left、top-right、bottom、bottom-left、bottom-right。",
                    code = { """
                        var messagePlacement by remember { mutableStateOf(NativeMessagePlacement.Top) }
                        var messages by remember { mutableStateOf(listOf<NativeMessageItem>()) }

                        NativeMessageViewport(
                            messages = messages,
                            onDismiss = { id ->
                                messages = messages.filterNot { it.id == id }
                            },
                            placement = NativeMessagePlacement.TopRight
                        )

                        NativeButton(text = "bottom-right") {
                            messagePlacement = NativeMessagePlacement.BottomRight
                        }
                        NativeButton(text = "触发一条消息预览") {
                            messages = messages + NativeMessageItem(
                                id = System.currentTimeMillis(),
                                type = NativeMessageType.Info,
                                title = "位置预览",
                                content = "当前 placement: " + messagePlacement.name,
                                durationMillis = 2200L
                            )
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = "top") { onMessagePlacementChange(NativeMessagePlacement.Top) }
                        NativeButton(text = "top-left") { onMessagePlacementChange(NativeMessagePlacement.TopLeft) }
                        NativeButton(text = "top-right") { onMessagePlacementChange(NativeMessagePlacement.TopRight) }
                    }
                    DocDemoRow {
                        NativeButton(text = demoStaticText("bottom")) { onMessagePlacementChange(NativeMessagePlacement.Bottom) }
                        NativeButton(text = "bottom-left") { onMessagePlacementChange(NativeMessagePlacement.BottomLeft) }
                        NativeButton(text = "bottom-right") { onMessagePlacementChange(NativeMessagePlacement.BottomRight) }
                    }
                    NativeButton(text = demoText("触发一条消息预览"), tone = NativeButtonTone.Primary) {
                        push(
                            NativeMessageItem(
                                id = 0,
                                type = NativeMessageType.Info,
                                title = "位置预览",
                                content = "当前 placement: ${messagePlacement.name}",
                                durationMillis = 2200L,
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "消息类型",
                    description = "展示 Info、Success、Warning、Error、Loading 五种语义消息。",
                    code = { """
                        NativeButton(text = "信息") {
                            push(NativeMessageItem(id = 0, content = "信息提示", type = NativeMessageType.Info))
                        }
                        NativeButton(text = "加载中") {
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    content = "任务处理中，请稍候…",
                                    type = NativeMessageType.Loading,
                                    durationMillis = null
                                )
                            )
                        }
                        NativeButton(text = "错误") {
                            push(NativeMessageItem(id = 0, content = "请求失败", type = NativeMessageType.Error))
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("信息"), tone = NativeButtonTone.Info) {
                            push(NativeMessageItem(id = 0, content = "信息提示", type = NativeMessageType.Info))
                        }
                        NativeButton(text = demoText("成功"), tone = NativeButtonTone.Success) {
                            push(NativeMessageItem(id = 0, content = "操作成功", type = NativeMessageType.Success))
                        }
                    }
                    DocDemoRow {
                        NativeButton(text = demoText("警告"), tone = NativeButtonTone.Warning) {
                            push(NativeMessageItem(id = 0, content = "请检查参数", type = NativeMessageType.Warning))
                        }
                        NativeButton(text = demoText("加载中")) {
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    content = "任务处理中，请稍候…",
                                    type = NativeMessageType.Loading,
                                    durationMillis = null,
                                ),
                            )
                        }
                    }
                    DocDemoRow {
                        NativeButton(text = demoText("错误"), tone = NativeButtonTone.Error) {
                            push(NativeMessageItem(id = 0, content = "请求失败", type = NativeMessageType.Error))
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "时长控制",
                    description = "展示自动关闭、悬浮是否暂停计时，以及常驻消息。",
                    code = { """
                        push(NativeMessageItem(id = 0, content = "1 秒后关闭", durationMillis = 1000L))
                        push(NativeMessageItem(id = 0, content = "悬浮继续倒计时", keepAliveOnHover = false))
                        push(NativeMessageItem(id = 0, content = "常驻消息", durationMillis = null))
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("1 秒自动关闭"), tone = NativeButtonTone.Primary) {
                            push(NativeMessageItem(id = 0, content = "1 秒后关闭", durationMillis = 1000L))
                        }
                        NativeButton(text = demoText("悬浮不中断计时")) {
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    content = "悬浮继续倒计时",
                                    keepAliveOnHover = false,
                                ),
                            )
                        }
                    }
                    NativeButton(text = demoText("常驻消息")) {
                        push(
                            NativeMessageItem(
                                id = 0,
                                title = "常驻",
                                content = "不会自动关闭",
                                durationMillis = null,
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "图标与关闭",
                    description = "展示 closable、showIcon 以及自定义图标。",
                    code = { """
                        push(NativeMessageItem(id = 0, content = "隐藏关闭按钮", closable = false))
                        push(NativeMessageItem(id = 0, content = "不显示图标", showIcon = false))
                        push(
                            NativeMessageItem(
                                id = 0,
                                type = NativeMessageType.Success,
                                content = "自定义图标",
                                icon = { SparkGlyph(palette.success) }
                            )
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("不可关闭"), tone = NativeButtonTone.Warning) {
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    content = "隐藏关闭按钮",
                                    closable = false,
                                ),
                            )
                        }
                        NativeButton(text = demoText("隐藏图标")) {
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    content = "不显示图标",
                                    showIcon = false,
                                ),
                            )
                        }
                    }
                    NativeButton(text = demoText("自定义图标")) {
                        push(
                            NativeMessageItem(
                                id = 0,
                                type = NativeMessageType.Success,
                                content = "使用自定义图标",
                                icon = { SparkGlyph(palette.success) },
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "标题与多行",
                    description = "展示 title、timestamp、multiline、maxLines 的组合效果。",
                    code = { """
                        push(
                            NativeMessageItem(
                                id = 0,
                                type = NativeMessageType.Warning,
                                title = "发布提醒",
                                timestampText = "10:24:00",
                                content = "本次发布包含较多变更，请先验证。",
                                multiline = true,
                                maxLines = 6
                            )
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("多行消息"), tone = NativeButtonTone.Primary) {
                        push(
                            NativeMessageItem(
                                id = 0,
                                type = NativeMessageType.Warning,
                                title = "发布提醒",
                                timestampText = "10:24:00",
                                content = "本次发布包含较多变更，请先在预发环境验证并观察一段时间后再推进生产。",
                                multiline = true,
                                maxLines = 6,
                                durationMillis = 5200L,
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "自定义内容",
                    description = "通过 renderContent 渲染自定义正文，可放操作链接或多段信息。",
                    code = { """
                        push(
                            NativeMessageItem(
                                id = 0,
                                title = "上传任务",
                                content = "占位",
                                multiline = true,
                                renderContent = {
                                    Text("已完成 2 / 3 个文件上传")
                                    Text("查看详情")
                                }
                            )
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("自定义内容"), tone = NativeButtonTone.Info) {
                        push(
                            NativeMessageItem(
                                id = 0,
                                title = "上传任务",
                                content = "占位",
                                multiline = true,
                                renderContent = {
                                    Text(demoText("已完成 2 / 3 个文件上传"), color = palette.textMuted)
                                    DocDemoRow {
                                        Text(demoText("查看详情"), color = palette.primary, fontSize = 12.sp)
                                        Text(demoText("重试失败项"), color = palette.primary, fontSize = 12.sp)
                                    }
                                },
                                durationMillis = 5200L,
                            ),
                        )
                    }
                    Text(
                        demoText("onClose 次数：{count}", mapOf("count" to closeCount)),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "队列展示",
                    description = "快速触发多条消息，验证 maxVisible、入场和退场动画表现。",
                    code = { """
                        repeat(8) { idx ->
                            val type = when (idx % 5) {
                                0 -> NativeMessageType.Info
                                1 -> NativeMessageType.Success
                                2 -> NativeMessageType.Warning
                                3 -> NativeMessageType.Error
                                else -> NativeMessageType.Loading
                            }
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    type = type,
                                    content = "队列消息 #${'$'}{idx + 1}"
                                )
                            )
                        }
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("连续触发 8 条"), tone = NativeButtonTone.Primary) {
                        repeat(8) { idx ->
                            val type = when (idx % 5) {
                                0 -> NativeMessageType.Info
                                1 -> NativeMessageType.Success
                                2 -> NativeMessageType.Warning
                                3 -> NativeMessageType.Error
                                else -> NativeMessageType.Loading
                            }
                            push(
                                NativeMessageItem(
                                    id = 0,
                                    type = type,
                                    content = "队列消息 #${idx + 1}",
                                    durationMillis = 1800L + idx * 160L,
                                ),
                            )
                        }
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeMessage API",
        rows = listOf(
            DocApiRow("content / title", "String / String?", "- / null", "正文和标题"),
            DocApiRow("type", "NativeMessageType", "Info", "消息类型（Info/Success/Warning/Error/Loading）"),
            DocApiRow("visible", "Boolean", "true", "显示状态"),
            DocApiRow("durationMillis", "Long?", "2400L", "自动关闭时长"),
            DocApiRow("closable", "Boolean?", "null", "显式值优先；null 时读取 Message 全局默认，最终默认 true"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示图标"),
            DocApiRow("icon", "@Composable (() -> Unit)?", "null", "自定义图标"),
            DocApiRow("timestampText", "String?", "null", "时间文本"),
            DocApiRow("multiline / maxLines", "Boolean / Int", "false / 2", "多行和行数限制"),
            DocApiRow("keepAliveOnHover", "Boolean", "true", "悬浮暂停倒计时"),
            DocApiRow("renderContent", "@Composable ColumnScope.() -> Unit", "null", "自定义正文"),
            DocApiRow("placement", "NativeMessagePlacement", "Top", "动画方向参考的位置语义（通常由 Viewport 统一传入）"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onClose", "(() -> Unit)?", "null", "关闭回调"),
            DocApiRow("onAfterLeave", "(() -> Unit)?", "null", "退出动画结束回调"),
        ),
    )

    DocApiSection(
        title = "NativeMessageViewport API",
        rows = listOf(
            DocApiRow("messages", "List<NativeMessageItem>", "-", "消息列表"),
            DocApiRow("onDismiss", "(Long) -> Unit", "-", "按 id 移除消息"),
            DocApiRow("width", "Dp", "360.dp", "视口宽度"),
            DocApiRow("maxVisible", "Int", "6", "最大可见数量"),
            DocApiRow(
                "placement",
                "NativeMessagePlacement",
                "Top",
                "消息位置：Top / TopLeft / TopRight / Bottom / BottomLeft / BottomRight",
            ),
            DocApiRow("edgePadding", "Dp", "24.dp", "视口与窗口边缘的安全内边距"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
    )

}
