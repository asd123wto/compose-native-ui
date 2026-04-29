package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeButtonTone
import xyz.labmem.nativeui.components.NativeNotificationHostState
import xyz.labmem.nativeui.components.NativeNotificationItem
import xyz.labmem.nativeui.components.NativeNotificationPlacement
import xyz.labmem.nativeui.components.NativeNotificationType
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSystemNotificationManager
import xyz.labmem.nativeui.components.NativeSystemNotificationType
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun NotificationPageAdvanced(
    hostState: NativeNotificationHostState,
    placement: NativeNotificationPlacement,
    onPlacementChange: (NativeNotificationPlacement) -> Unit,
    scrollable: Boolean,
    onScrollableChange: (Boolean) -> Unit,
    max: Int,
    onMaxChange: (Int) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    var closeCount by remember { mutableIntStateOf(0) }
    var updatingId by remember { mutableLongStateOf(0L) }
    var systemResult by remember { mutableStateOf("未触发") }

    fun push(item: NativeNotificationItem): Long {
        val originalOnClose = item.onClose
        return hostState.create(
            item.copy(
                onClose = {
                    originalOnClose?.invoke()
                    closeCount += 1
                },
            ),
        )
    }

    DocPageHeader(
        title = "通知 Notification",
        subtitle = "通知某人。",
    )


    DocSection(title = "组件示例") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "通过 hostState.create 创建一条默认通知。",
                    code = { """
                        val hostState = rememberNativeNotificationHostState()

                        NativeButton(text = "打开默认通知") {
                            hostState.create(
                                NativeNotificationItem(
                                    title = "默认通知",
                                    content = "这是一条默认类型通知。"
                                )
                            )
                        }
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开默认通知"), tone = NativeButtonTone.Primary) {
                        push(
                            NativeNotificationItem(
                                title = "默认通知",
                                content = "这是一条默认类型通知。",
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "类型",
                    description = "展示 Default / Info / Success / Warning / Error / Loading。",
                    code = { """
                        hostState.open(title = "默认", content = "普通提示", type = NativeNotificationType.Default)
                        hostState.info(title = "信息", content = "信息更新完成")
                        hostState.success(title = "成功", content = "部署成功")
                        hostState.warning(title = "警告", content = "磁盘空间不足")
                        hostState.error(title = "错误", content = "网络请求失败")
                        hostState.loading(title = "加载中", content = "任务处理中…")
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("默认")) {
                            push(
                                NativeNotificationItem(
                                    title = "默认通知",
                                    content = "普通提示信息",
                                    type = NativeNotificationType.Default,
                                ),
                            )
                        }
                        NativeButton(text = demoText("信息"), tone = NativeButtonTone.Info) {
                            hostState.info(title = "信息通知", content = "系统配置已同步")
                        }
                        NativeButton(text = demoText("成功"), tone = NativeButtonTone.Success) {
                            hostState.success(title = "成功通知", content = "版本发布成功")
                        }
                    }
                    DocDemoRow {
                        NativeButton(text = demoText("警告"), tone = NativeButtonTone.Warning) {
                            hostState.warning(title = "警告通知", content = "资源即将耗尽")
                        }
                        NativeButton(text = demoText("错误"), tone = NativeButtonTone.Error) {
                            hostState.error(title = "错误通知", content = "请求失败，请稍后重试")
                        }
                        NativeButton(text = demoText("加载中")) {
                            hostState.loading(title = "加载通知", content = "任务处理中，请稍候")
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "位置 placement",
                    description = "支持 top-left / top-right / bottom-left / bottom-right。",
                    code = { """
                        var placement by remember { mutableStateOf(NativeNotificationPlacement.TopRight) }

                        NativeButton(text = "左上") { placement = NativeNotificationPlacement.TopLeft }
                        NativeButton(text = "右上") { placement = NativeNotificationPlacement.TopRight }
                        NativeButton(text = "左下") { placement = NativeNotificationPlacement.BottomLeft }
                        NativeButton(text = "右下") { placement = NativeNotificationPlacement.BottomRight }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("左上")) { onPlacementChange(NativeNotificationPlacement.TopLeft) }
                        NativeButton(text = demoText("右上")) { onPlacementChange(NativeNotificationPlacement.TopRight) }
                        NativeButton(text = demoText("左下")) { onPlacementChange(NativeNotificationPlacement.BottomLeft) }
                        NativeButton(text = demoText("右下")) { onPlacementChange(NativeNotificationPlacement.BottomRight) }
                    }
                    NativeButton(text = demoText("触发位置预览")) {
                        push(
                            NativeNotificationItem(
                                title = "位置预览",
                                content = "当前位置：${placement.name}",
                                type = NativeNotificationType.Info,
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "时长与悬浮",
                    description = "支持自动关闭、常驻通知，以及悬浮时是否暂停倒计时。",
                    code = { """
                        hostState.create(
                            NativeNotificationItem(
                                title = "2 秒自动关闭",
                                content = "倒计时结束后自动移除",
                                durationMillis = 2000L
                            )
                        )
                        hostState.create(
                            NativeNotificationItem(
                                title = "悬浮不中断计时",
                                content = "鼠标悬浮也继续倒计时",
                                keepAliveOnHover = false
                            )
                        )
                        hostState.create(
                            NativeNotificationItem(
                                title = "常驻通知",
                                content = "不会自动关闭",
                                durationMillis = null
                            )
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("2 秒自动关闭"), tone = NativeButtonTone.Primary) {
                            push(
                                NativeNotificationItem(
                                    title = "2 秒自动关闭",
                                    content = "倒计时结束后自动移除",
                                    durationMillis = 2000L,
                                ),
                            )
                        }
                        NativeButton(text = demoText("悬浮不中断计时")) {
                            push(
                                NativeNotificationItem(
                                    title = "悬浮不中断计时",
                                    content = "鼠标悬浮也继续倒计时",
                                    keepAliveOnHover = false,
                                ),
                            )
                        }
                    }
                    NativeButton(text = demoText("常驻通知"), level = NativeButtonLevel.Secondary) {
                        push(
                            NativeNotificationItem(
                                title = "常驻通知",
                                content = "不会自动关闭，请手动关闭",
                                durationMillis = null,
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "Meta / Action / Avatar",
                    description = "支持标题右侧 meta、底部 action 区，以及头像槽位。",
                    code = { """
                        hostState.create(
                            NativeNotificationItem(
                                title = "发布任务",
                                content = "v2.3.1 正在灰度发布",
                                type = NativeNotificationType.Info,
                                avatar = {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(palette.success, RoundedCornerShape(999.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("A", color = Color.White)
                                    }
                                },
                                meta = { Text("刚刚") },
                                action = {
                                    NativeButton(text = "查看", size = NativeSize.Small) {}
                                    NativeButton(text = "关闭", size = NativeSize.Small) {}
                                }
                            )
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开复杂通知"), tone = NativeButtonTone.Info) {
                        push(
                            NativeNotificationItem(
                                title = "发布任务",
                                content = "v2.3.1 正在灰度发布，请关注监控指标变化。",
                                type = NativeNotificationType.Info,
                                avatar = {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(palette.success, RoundedCornerShape(999.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("A", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                },
                                meta = { Text(demoText("刚刚"), color = palette.textMuted, fontSize = 12.sp) },
                                action = {
                                    NativeButton(
                                        text = demoText("查看详情"),
                                        size = NativeSize.Small,
                                        level = NativeButtonLevel.Secondary,
                                    ) {}
                                    NativeButton(
                                        text = demoText("标记已读"),
                                        size = NativeSize.Small,
                                        tone = NativeButtonTone.Primary,
                                        level = NativeButtonLevel.Secondary,
                                    ) {}
                                },
                            ),
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "动态更新",
                    description = "通过 id 更新同一条通知内容，模拟“进行中 -> 完成”的状态流转。",
                    code = { """
                        var updatingId by remember { mutableLongStateOf(0L) }

                        NativeButton(text = "开始上传") {
                            if (updatingId == 0L) {
                                updatingId = hostState.create(
                                    NativeNotificationItem(
                                        title = "上传中",
                                        content = "当前进度 0%",
                                        type = NativeNotificationType.Loading,
                                        durationMillis = null,
                                        closable = false
                                    )
                                )
                            } else {
                                hostState.update(updatingId) {
                                    it.copy(content = "继续上传中…")
                                }
                            }
                        }

                        NativeButton(text = "标记完成") {
                            if (updatingId != 0L) {
                                hostState.update(updatingId) {
                                    it.copy(
                                        title = "上传完成",
                                        content = "文件已全部上传",
                                        type = NativeNotificationType.Success,
                                        durationMillis = 2400L,
                                        closable = true
                                    )
                                }
                                updatingId = 0L
                            }
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("开始上传"), tone = NativeButtonTone.Primary) {
                            if (updatingId == 0L) {
                                updatingId = push(
                                    NativeNotificationItem(
                                        title = "上传中",
                                        content = "当前进度 0%",
                                        type = NativeNotificationType.Loading,
                                        durationMillis = null,
                                        closable = false,
                                    ),
                                )
                            } else {
                                hostState.update(updatingId) {
                                    it.copy(content = "继续上传中…")
                                }
                            }
                        }
                        NativeButton(text = demoText("标记完成"), tone = NativeButtonTone.Success) {
                            if (updatingId != 0L) {
                                hostState.update(updatingId) {
                                    it.copy(
                                        title = "上传完成",
                                        content = "文件已全部上传",
                                        type = NativeNotificationType.Success,
                                        durationMillis = 2400L,
                                        closable = true,
                                    )
                                }
                                updatingId = 0L
                            }
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "队列控制（max / scrollable）",
                    description = "provider 级控制最大条数与滚动模式。",
                    code = { """
                        var max by remember { mutableIntStateOf(5) }
                        var scrollable by remember { mutableStateOf(false) }

                        NativeButton(text = "max=3") { max = 3 }
                        NativeButton(text = "max=5") { max = 5 }
                        NativeButton(text = if (scrollable) "关闭滚动模式" else "开启滚动模式") {
                            scrollable = !scrollable
                        }

                        repeat(8) { idx ->
                            hostState.create(
                                NativeNotificationItem(
                                    title = "队列通知 #${'$'}{idx + 1}",
                                    content = "用于验证 max / scrollable 行为"
                                )
                            )
                        }
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoStaticText("max=3"), size = NativeSize.Small) { onMaxChange(3) }
                        NativeButton(text = demoStaticText("max=5"), size = NativeSize.Small) { onMaxChange(5) }
                        NativeButton(text = demoStaticText("max=8"), size = NativeSize.Small) { onMaxChange(8) }
                    }
                    DocDemoRow {
                        NativeButton(
                            text = if (scrollable) "关闭滚动模式" else "开启滚动模式",
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = { onScrollableChange(!scrollable) },
                        )
                        NativeButton(text = demoText("连续触发 8 条"), tone = NativeButtonTone.Primary, size = NativeSize.Small) {
                            repeat(8) { idx ->
                                val type = when (idx % 5) {
                                    0 -> NativeNotificationType.Info
                                    1 -> NativeNotificationType.Success
                                    2 -> NativeNotificationType.Warning
                                    3 -> NativeNotificationType.Error
                                    else -> NativeNotificationType.Default
                                }
                                push(
                                    NativeNotificationItem(
                                        title = "队列通知 #${idx + 1}",
                                        content = "当前 max=$max，scrollable=$scrollable",
                                        type = type,
                                    ),
                                )
                            }
                        }
                    }
                    Text(
                        demoText(
                            "当前配置：max={max}，scrollable={scrollable}",
                            mapOf("max" to max, "scrollable" to scrollable),
                        ),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "销毁控制",
                    description = "支持按 id 销毁与 destroyAll 批量清空。",
                    code = { """
                        val id = hostState.create(
                            NativeNotificationItem(
                                title = "可手动销毁",
                                content = "记录返回 id 后可精准销毁"
                            )
                        )
                        hostState.destroy(id)
                        hostState.destroyAll()
                    """.trimIndent() },
                ) {
                    var lastId by remember { mutableLongStateOf(0L) }
                    DocDemoRow {
                        NativeButton(text = demoText("创建可销毁通知"), size = NativeSize.Small) {
                            val createdId = push(
                                NativeNotificationItem(
                                    title = "可手动销毁",
                                    content = "记录返回 id 后可精准销毁",
                                ),
                            )
                            lastId = createdId
                            hostState.update(createdId) { it.copy(content = "通知 id = $createdId") }
                        }
                        NativeButton(
                            text = demoText("按 id 销毁"),
                            size = NativeSize.Small,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                if (lastId != 0L) hostState.destroy(lastId)
                            },
                        )
                        NativeButton(
                            text = demoText("全部清空"),
                            size = NativeSize.Small,
                            tone = NativeButtonTone.Warning,
                            level = NativeButtonLevel.Secondary,
                            onClick = { hostState.destroyAll() },
                        )
                    }
                    Text(
                        demoText("onClose 次数：{count}", mapOf("count" to closeCount)),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "系统级通知",
                    description = "调用操作系统托盘通知。若系统不支持，会回退到应用内 Notification。",
                    code = { """
                        val ok = NativeSystemNotificationManager.notify(
                            title = "NativeUI 桌面通知",
                            content = "系统级通知已触发",
                            type = NativeSystemNotificationType.Info
                        )
                        if (!ok) {
                            hostState.warning(
                                title = "系统通知不可用",
                                content = "当前环境不支持托盘通知，已回退到应用内通知"
                            )
                        }
                    """.trimIndent() },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeButton(text = demoText("发送系统通知"), tone = NativeButtonTone.Primary) {
                            val ok = NativeSystemNotificationManager.notify(
                                title = "NativeUI 桌面通知",
                                content = "系统级通知已触发",
                                type = NativeSystemNotificationType.Info,
                            )
                            systemResult = if (ok) "已发送系统通知" else "当前环境不支持系统托盘通知"
                            if (!ok) {
                                hostState.warning(
                                    title = "系统通知不可用",
                                    content = "当前环境不支持托盘通知，已回退到应用内通知",
                                )
                            }
                        }
                        NativeButton(
                            text = demoText("发送系统警告"),
                            tone = NativeButtonTone.Warning,
                            level = NativeButtonLevel.Secondary,
                            onClick = {
                                NativeSystemNotificationManager.notify(
                                    title = "NativeUI 警告",
                                    content = "磁盘空间不足，请及时清理",
                                    type = NativeSystemNotificationType.Warning,
                                )
                            },
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.cardAlt, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium))
                            .border(1.dp, palette.border, RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium))
                            .padding(10.dp),
                    ) {
                        Text(
                            demoText("系统通知结果：{result}", mapOf("result" to systemResult)),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeNotificationItem API",
        rows = listOf(
            DocApiRow("id", "Long", "0L", "通知唯一标识（create 时自动分配）"),
            DocApiRow("title / content", "String / String?", "- / null", "标题与正文"),
            DocApiRow("type", "NativeNotificationType", "Default", "类型（Default/Info/Success/Warning/Error/Loading）"),
            DocApiRow("closable", "Boolean?", "null", "显式值优先；null 时读取 Notification 全局默认，最终默认 true"),
            DocApiRow("durationMillis", "Long?", "4500L", "自动关闭时长；null 表示常驻"),
            DocApiRow("keepAliveOnHover", "Boolean", "true", "悬浮时是否暂停倒计时"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示图标"),
            DocApiRow("icon", "@Composable (() -> Unit)?", "null", "自定义图标"),
            DocApiRow("avatar", "@Composable (() -> Unit)?", "null", "头像插槽"),
            DocApiRow("meta", "@Composable (() -> Unit)?", "null", "标题右侧信息"),
            DocApiRow("action", "@Composable RowScope.() -> Unit", "null", "底部操作区"),
            DocApiRow("renderContent", "@Composable ColumnScope.() -> Unit", "null", "自定义正文内容"),
        ),
        eventRows = listOf(
            DocApiRow("onClose", "(() -> Unit)?", "null", "关闭回调"),
        ),
    )

    DocApiSection(
        title = "NativeNotificationViewport API",
        rows = listOf(
            DocApiRow("items", "List<NativeNotificationItem>", "-", "通知列表"),
            DocApiRow("onDismiss", "(Long) -> Unit", "-", "按 id 移除通知"),
            DocApiRow("width", "Dp", "380.dp", "通知宽度"),
            DocApiRow("max", "Int", "5", "最大可见数量（scrollable=false 时生效）"),
            DocApiRow("scrollable", "Boolean", "false", "是否启用可滚动堆栈"),
            DocApiRow("placement", "NativeNotificationPlacement", "TopRight", "位置（TopLeft/TopRight/BottomLeft/BottomRight）"),
            DocApiRow("edgePadding", "Dp", "20.dp", "与窗口边缘内边距"),
            DocApiRow("maxHeight", "Dp", "560.dp", "滚动模式下最大高度"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
    )

    DocApiSection(
        title = "NativeNotificationHostState API",
        rows = listOf(
            DocApiRow("items", "List<NativeNotificationItem>", "-", "当前通知列表"),
            DocApiRow("create(item)", "(NativeNotificationItem) -> Long", "-", "创建通知并返回 id"),
            DocApiRow("open(params)", "Long", "-", "按参数创建通知"),
            DocApiRow("info/success/warning/error/loading", "Long", "-", "类型快捷方法"),
            DocApiRow("update(id, transform)", "Boolean", "-", "更新指定通知"),
            DocApiRow("destroy(id)", "Unit", "-", "销毁单条通知"),
            DocApiRow("destroyAll()", "Unit", "-", "销毁全部通知"),
        ),
    )

    DocApiSection(
        title = "系统级通知 API",
        rows = listOf(
            DocApiRow("NativeSystemNotificationManager.notify", "(title, content, type) -> Boolean", "-", "发送系统托盘通知，返回是否成功"),
            DocApiRow("NativeSystemNotificationType", "None/Info/Warning/Error", "Info", "系统通知类型"),
        ),
    )

}
