package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun NotificationPageAdvanced(
    hostState: NativeNotificationHostState,
    maxHostState: NativeNotificationHostState,
    placementHostState: NativeNotificationHostState,
    onPlacementChange: (NativeNotificationPlacement) -> Unit,
    onPushMessage: (NativeMessageItem) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val scope = rememberCoroutineScope()
    var changedNotification by remember { mutableStateOf<NativeNotificationReactive?>(null) }
    var satisfactionNotification by remember { mutableStateOf<NativeNotificationReactive?>(null) }
    var satisfactionRead by remember { mutableStateOf(false) }

    fun message(content: String, type: NativeMessageType = NativeMessageType.Info) {
        onPushMessage(NativeMessageItem(content = content, type = type))
    }

    DocPageHeader(title = "通知 Notification", subtitle = "通知某人。")

    DocSection(title = "演示") {
        DocCardGrid(
            cards = {
                listOf(
                    DocDemoCardSpec(
                        title = "基础用法",
                        description = "",
                        code = { notificationBasicCode() },
                    ) {
                        DocDemoRow {
                            NativeButton(text = demoStaticText("Wouldn't it be Nice")) {
                                hostState.create(
                                    NativeNotificationItem(
                                        title = "Wouldn't it be Nice",
                                        description = "From the Beach Boys",
                                        content = BeachBoysLyric,
                                        meta = { NotificationMeta("2019-5-27 15:11") },
                                        avatar = { NotificationAvatar("A", palette.primary) },
                                        onAfterLeave = { message("Wouldn't it be Nice", NativeMessageType.Success) },
                                    ),
                                )
                            }
                            NativeButton(text = demoStaticText("Satisfaction")) {
                                satisfactionRead = false
                                satisfactionNotification = hostState.createReactive(
                                    NativeNotificationItem(
                                        title = "Satisfaction",
                                        content = SatisfactionLyric,
                                        meta = { NotificationMeta("2019-5-27 15:11") },
                                        action = {
                                            NativeButton(
                                                text = demoText("已读"),
                                                size = NativeSize.Small,
                                                tone = NativeButtonTone.Primary,
                                                level = NativeButtonLevel.Secondary,
                                                onClick = {
                                                    satisfactionRead = true
                                                    satisfactionNotification?.destroy()
                                                    satisfactionNotification = null
                                                },
                                            )
                                        },
                                        onBeforeClose = {
                                            if (!satisfactionRead) {
                                                message(demoStaticText("请设为已读"), NativeMessageType.Warning)
                                                false
                                            } else {
                                                true
                                            }
                                        },
                                    ),
                                )
                            }
                        }
                    },
                    DocDemoCardSpec(
                        title = "类型",
                        description = "",
                        code = { notificationTypeCode() },
                    ) {
                        DocDemoRow {
                            NotificationTypeButton("信息", NativeNotificationType.Info, hostState)
                            NotificationTypeButton("成功", NativeNotificationType.Success, hostState)
                            NotificationTypeButton("警告", NativeNotificationType.Warning, hostState)
                            NotificationTypeButton("错误", NativeNotificationType.Error, hostState)
                        }
                    },
                    DocDemoCardSpec(
                        title = "动态修改内容",
                        description = "你可以修改已经存在的通知",
                        code = { notificationChangeContentCode() },
                    ) {
                        DocDemoRow {
                            NativeButton(text = demoText("打开它")) {
                                changedNotification = hostState.createReactive(
                                    NativeNotificationItem(
                                        title = "Wouldn't it be Nice",
                                        description = "From the Beach Boys",
                                        content = BeachBoysLyric,
                                        meta = { NotificationMeta("2019-5-27 15:11") },
                                        avatar = { NotificationAvatar("A", palette.primary) },
                                        onClose = { changedNotification = null },
                                        onAfterLeave = { changedNotification = null },
                                    ),
                                )
                            }
                            NativeButton(
                                text = demoText("改它"),
                                disabled = changedNotification == null,
                                onClick = {
                                    changedNotification?.renderContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .background(palette.cardAlt, RoundedCornerShape(3.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("07akioni.jpeg", color = palette.textMuted, fontSize = 13.sp)
                                        }
                                    }
                                },
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "可滚动",
                        description = "改变这个属性会导致已经存在全部通知被清空，确保你在合适的时机修改了这个属性。",
                        code = { notificationScrollableCode() },
                    ) {
                        NativeButton(text = demoText("看看这个东西怎么滚动")) {
                            repeat(5) {
                                hostState.create(
                                    NativeNotificationItem(
                                        title = demoStaticText("很多个通知"),
                                        content = scrollableNotificationContent(),
                                    ),
                                )
                            }
                        }
                    },
                    DocDemoCardSpec(
                        title = "不可关闭",
                        description = "通知可以不能被关闭",
                        code = { notificationClosableCode() },
                    ) {
                        NativeButton(text = demoText("不能关闭")) {
                            hostState.create(
                                NativeNotificationItem(
                                    title = "Close Me if You Can",
                                    durationMillis = 2000L,
                                    closable = false,
                                    onAfterLeave = {
                                        hostState.create(
                                            NativeNotificationItem(
                                                title = "Ha Ha Ha Ha!",
                                                durationMillis = 2000L,
                                                closable = false,
                                                onAfterLeave = {
                                                    hostState.create(
                                                        NativeNotificationItem(
                                                            title = "No, You Can't",
                                                            durationMillis = 2000L,
                                                            closable = false,
                                                        ),
                                                    )
                                                },
                                            ),
                                        )
                                    },
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "持续时间",
                        description = "自动关闭。",
                        code = { notificationDurationCode() },
                    ) {
                        NativeButton(text = demoText("持续时间 10000ms")) {
                            var count = 10
                            var reactive: NativeNotificationReactive? = null
                            reactive = hostState.createReactive(
                                NativeNotificationItem(
                                    title = demoStaticText("平山道 + 雨 = 什么？"),
                                    content = demoStaticText(
                                        "你有 {count} 秒来回答这个问题",
                                        mapOf("count" to count),
                                    ),
                                    durationMillis = 10000L,
                                    closable = false,
                                    onAfterEnter = {
                                        scope.launch {
                                            while (count > 0) {
                                                delay(1000L)
                                                count -= 1
                                                reactive?.content = demoStaticText(
                                                    "你有 {count} 秒来回答这个问题",
                                                    mapOf("count" to count),
                                                )
                                            }
                                        }
                                    },
                                    onAfterLeave = {
                                        hostState.create(
                                            NativeNotificationItem(
                                                title = demoStaticText("答案是平山河"),
                                                content = demoStaticText("这其实连个冷笑话都算不上"),
                                                durationMillis = 10000L,
                                            ),
                                        )
                                    },
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "限制数量",
                        description = "",
                        code = { notificationMaxCode() },
                    ) {
                        var index by remember { mutableIntStateOf(0) }
                        NativeButton(text = demoText("最多允许 3 个通知")) {
                            index += 1
                            maxHostState.info(
                                title = demoStaticText("通知框序号: {index}", mapOf("index" to index)),
                                content = demoStaticText("你可以限制通知框的数量"),
                            )
                            maxHostState.items
                                .dropLast(3)
                                .forEach { maxHostState.destroy(it.id) }
                        }
                    },
                    DocDemoCardSpec(
                        title = "弹出位置",
                        description = "",
                        code = { notificationPlacementCode() },
                    ) {
                        DocDemoRow {
                            NotificationPlacementButton("左上", NativeNotificationPlacement.TopLeft, placementHostState, onPlacementChange)
                            NotificationPlacementButton("右上", NativeNotificationPlacement.TopRight, placementHostState, onPlacementChange)
                            NotificationPlacementButton("左下", NativeNotificationPlacement.BottomLeft, placementHostState, onPlacementChange)
                            NotificationPlacementButton("右下", NativeNotificationPlacement.BottomRight, placementHostState, onPlacementChange)
                            NotificationPlacementButton("下", NativeNotificationPlacement.Bottom, placementHostState, onPlacementChange)
                            NotificationPlacementButton("上", NativeNotificationPlacement.Top, placementHostState, onPlacementChange)
                        }
                    },
                )
            },
        )
    }

    NotificationApiDocs()
}

@Composable
private fun NotificationTypeButton(text: String, type: NativeNotificationType, hostState: NativeNotificationHostState) {
    NativeButton(text = demoText(text)) {
        hostState.create(
            NativeNotificationItem(
                type = type,
                content = demoStaticText("说点啥呢"),
                meta = { NotificationMeta(demoText("想不出来")) },
                durationMillis = 2500L,
                keepAliveOnHover = true,
            ),
        )
    }
}

@Composable
private fun NotificationPlacementButton(
    text: String,
    placement: NativeNotificationPlacement,
    hostState: NativeNotificationHostState,
    onPlacementChange: (NativeNotificationPlacement) -> Unit,
) {
    NativeButton(text = demoText(text)) {
        onPlacementChange(placement)
        hostState.info(title = placement.name, content = demoStaticText("你可以切换弹出位置"))
    }
}

@Composable
private fun NotificationAvatar(text: String, color: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NotificationMeta(text: String) {
    Text(text = text, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp, lineHeight = 18.sp)
}

@Composable
private fun NotificationApiDocs() {
    DocApiSection(
        title = "NativeNotificationItem API",
        rows = listOf(
            DocApiRow("id", "Long", "0L", "通知唯一标识；create 时自动分配。"),
            DocApiRow("title", "String?", "null", "标题；对应 Naive UI title。"),
            DocApiRow("description", "String?", "null", "描述；对应 Naive UI description。"),
            DocApiRow("content", "String?", "null", "正文；对应 Naive UI content。"),
            DocApiRow("type", "NativeNotificationType", "Default", "类型；Naive UI 正式类型为 Default/Info/Success/Warning/Error，Loading 是 Compose 扩展。"),
            DocApiRow("closable", "Boolean?", "null", "显式值优先；null 时读取全局默认，最终默认 true。"),
            DocApiRow("durationMillis", "Long?", "null", "自动关闭时长；null 或 0L 表示常驻。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "null", "null 读取全局默认，最终默认 false。"),
            DocApiRow("avatar / icon", "@Composable (() -> Unit)?", "null", "头像或自定义图标。"),
            DocApiRow("meta", "@Composable (() -> Unit)?", "null", "底部 meta 信息。"),
            DocApiRow("action", "@Composable RowScope.() -> Unit", "null", "底部操作区。"),
            DocApiRow("renderDescription / renderContent", "@Composable ColumnScope.() -> Unit", "null", "自定义描述或正文。"),
            DocApiRow(
                "style",
                "NativeNotificationStyle",
                "NativeNotificationStyle()",
                "为 root/avatar/header/description/content/meta/action/close 提供实例级状态样式。",
                descriptionKey = "demo.customization.api.notification.style",
            ),
            DocApiRow(
                "interactions",
                "NativeNotificationInteractions",
                "NativeNotificationInteractions()",
                "重复 part resolver 读取稳定 notificationId；关闭 veto 先执行，再派发 close 与 root。",
                descriptionKey = "demo.customization.api.notification.interactions",
            ),
        ),
        eventRows = listOf(
            DocApiRow("onBeforeClose", "(() -> Boolean)?", "null", "点击关闭前调用；返回 false 取消关闭，对应 Naive UI onClose 返回 false 的语义。"),
            DocApiRow("onClose", "(() -> Unit)?", "null", "点击关闭按钮并通过 onBeforeClose 后触发；自动关闭不会触发。"),
            DocApiRow("onAfterEnter / onLeave / onAfterLeave", "(() -> Unit)?", "null", "进入完成、开始离场、离场完成回调。"),
        ),
    )

    DocApiSection(
        title = "NativeNotificationHostState API",
        rows = listOf(
            DocApiRow("items", "List<NativeNotificationItem>", "-", "当前通知列表。"),
            DocApiRow("create(item)", "(NativeNotificationItem) -> Long", "-", "兼容旧用法，创建通知并返回 id。"),
            DocApiRow("createReactive(item)", "(NativeNotificationItem) -> NativeNotificationReactive", "-", "创建通知并返回可修改句柄，对应 Naive UI NotificationReactive。"),
            DocApiRow("open(item) / info(item) / success(item) / warning(item) / error(item) / loading(item)", "(NativeNotificationItem) -> NativeNotificationReactive", "-", "option-object 风格快捷方法；返回可修改句柄，对齐 Naive UI injection methods。"),
            DocApiRow("open(...) / info(...) / success(...) / warning(...) / error(...) / loading(...)", "Long", "-", "字符串参数兼容快捷方法；创建后返回 id。"),
            DocApiRow("update(id, transform)", "Boolean", "-", "按 id 更新通知。"),
            DocApiRow("destroy / destroyAll", "(Long) -> Unit / () -> Unit", "-", "销毁单条或全部通知。"),
        ),
    )

    DocApiSection(
        title = "NativeNotificationReactive API",
        rows = listOf(
            DocApiRow("title / description / content", "String?", "-", "可变标题、描述与正文。"),
            DocApiRow("durationMillis", "Long?", "-", "可变持续时长。"),
            DocApiRow("closable", "Boolean?", "-", "可变关闭按钮状态。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "-", "可变 hover 保持状态。"),
            DocApiRow("type", "NativeNotificationType", "-", "可变类型。"),
            DocApiRow("showIcon / icon / avatar", "Boolean / slot", "-", "可变图标显示、自定义图标和头像。"),
            DocApiRow("meta / action", "slot", "-", "可变底部 meta 与操作区。"),
            DocApiRow("renderDescription / renderContent", "@Composable ColumnScope.() -> Unit", "null", "可变自定义描述和正文。"),
            DocApiRow("onBeforeClose / onClose / onLeave / onAfterEnter / onAfterLeave", "callbacks", "-", "可变生命周期回调。"),
            DocApiRow("destroy / hide / deactivate", "() -> Unit", "-", "关闭该通知；hide/deactivate 是兼容别名。"),
        ),
    )

    DocApiSection(
        title = "NativeNotificationViewport API",
        rows = listOf(
            DocApiRow("items", "List<NativeNotificationItem>", "-", "通知列表。"),
            DocApiRow("onDismiss", "(Long) -> Unit", "-", "按 id 移除通知。"),
            DocApiRow("width", "Dp", "365.dp", "通知宽度，对齐 Naive UI width。"),
            DocApiRow("max", "Int", "0", "最大可见数量；0 表示不限制；与 Naive UI 一样不受 scrollable 开关影响。"),
            DocApiRow("scrollable", "Boolean", "true", "是否启用可滚动堆栈；top/bottom 居中位置不启用滚动。"),
            DocApiRow("placement", "NativeNotificationPlacement", "TopRight", "Top / Bottom / TopLeft / TopRight / BottomLeft / BottomRight。"),
            DocApiRow("edgePadding", "Dp", "12.dp", "与窗口边缘内边距。"),
            DocApiRow("maxHeight", "Dp", "Dp.Unspecified", "滚动模式下最大高度；未设置时使用窗口可用高度，对齐 Naive UI 100vh。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰。"),
            DocApiRow(
                "Inspector identity",
                "notificationId",
                "-",
                "Host 创建的 id 作为可见实例稳定身份；离场卸载后注销，title/description/content 不进入 Inspector 属性。",
                descriptionKey = "demo.customization.api.notification.inspector",
            ),
        ),
    )

    DocApiSection(
        title = "Notification Compose API 差异",
        rows = listOf(
            DocApiRow("provider", "HostState + Viewport", "-", "Naive UI 的 Provider 实例列表隔离，在 Compose 中用独立 NativeNotificationHostState 与 Viewport 表达。"),
            DocApiRow("containerClass / containerStyle / to", "DOM API", "-", "`containerClass`、`containerStyle`、`to` 是 DOM/Teleport API；Compose 侧使用 Viewport modifier 与宿主布局表达。"),
            DocApiRow("duration", "number", "-", "`duration` 对应 durationMillis，单位从毫秒数 Number 改为 Long。"),
            DocApiRow("content / title / meta / action", "VNodeChild", "-", "简单内容使用 String，复杂内容使用 composable slot。"),
            DocApiRow("loading type", "Compose extension", "-", "Naive UI Notification 没有 loading 快捷类型；Compose 侧保留已有扩展。"),
        ),
    )

    DocApiSection(
        title = "NativeNotificationDefaults API",
        rows = listOf(
            DocApiRow("closable", "Boolean?", "null", "全局默认是否显示关闭按钮；null 时组件最终默认 true。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "null", "全局默认 hover 时是否保持显示；null 时最终默认 false。"),
        ),
    )
}

private const val BeachBoysLyric = """Wouldn't it be nice if we were older
Then we wouldn't have to wait so long
And wouldn't it be nice to live together
In the kind of world where we belong"""

private const val SatisfactionLyric = """I cant get no satisfaction
I cant get no satisfaction
Cause I try and I try and I try and I try
I cant get no, I cant get no"""

private fun scrollableNotificationContent(): String {
    return List(7) { demoStaticText("试着滚起来") }.joinToString("\n")
}

private fun notificationBasicCode(): String = """
// 创建一次 host，并在应用根部附近挂载 NativeNotificationViewport。
val notification = rememberNativeNotificationHostState()

Box(Modifier.fillMaxSize()) {
    NativeButton(text = "Wouldn't it be Nice") {
        notification.create(
            NativeNotificationItem(
                title = "Wouldn't it be Nice",
                description = "From the Beach Boys",
                content = "...",
                meta = { Text("2019-5-27 15:11") },
                avatar = { /* avatar */ }
            )
        )
    }

    NativeNotificationViewport(
        items = notification.items,
        onDismiss = notification::destroy,
        modifier = Modifier.fillMaxSize()
    )
}
""".trimIndent()

private fun notificationTypeCode(): String = """
// 类型只影响左侧图标颜色，通知卡片本身保持中性背景。
notification.info(
    NativeNotificationItem(
        content = "说点啥呢",
        meta = { Text("想不出来") },
        durationMillis = 2500L,
        keepAliveOnHover = true
    )
)
""".trimIndent()

private fun notificationChangeContentCode(): String = """
var n by remember { mutableStateOf<NativeNotificationReactive?>(null) }

// createReactive 会返回可修改句柄，对应 Naive UI 的 NotificationReactive。
n = notification.createReactive(NativeNotificationItem(content = "..."))
n?.renderContent = { /* custom content */ }
""".trimIndent()

private fun notificationScrollableCode(): String = """
// Viewport 通常放在应用外壳层，负责统一承载通知列表。
NativeNotificationViewport(
    items = hostState.items,
    scrollable = true,
    onDismiss = hostState::destroy
)
""".trimIndent()

private fun notificationClosableCode(): String = """
// closable=false 会移除右上角关闭按钮。
notification.create(
    NativeNotificationItem(
        title = "Close Me if You Can",
        durationMillis = 2000L,
        closable = false
    )
)
""".trimIndent()

private fun notificationDurationCode(): String = """
// null 或 0L 表示常驻，正数表示自动关闭时长。
notification.create(
    NativeNotificationItem(
        title = "平山道 + 雨 = 什么？",
        durationMillis = 10000L,
        closable = false
    )
)
""".trimIndent()

private fun notificationMaxCode(): String = """
// 这个 demo 使用独立 host，对齐嵌套 NNotificationProvider(max=3) 的语义。
val maxHostState = rememberNativeNotificationHostState()

NativeNotificationViewport(
    items = maxHostState.items,
    max = 3,
    onDismiss = maxHostState::destroy
)
""".trimIndent()

private fun notificationPlacementCode(): String = """
// 这个 demo 使用独立 host，对齐嵌套 NNotificationProvider(placement) 的语义。
val placementHostState = rememberNativeNotificationHostState()

NativeNotificationViewport(
    items = placementHostState.items,
    placement = placement,
    onDismiss = placementHostState::destroy
)
""".trimIndent()
