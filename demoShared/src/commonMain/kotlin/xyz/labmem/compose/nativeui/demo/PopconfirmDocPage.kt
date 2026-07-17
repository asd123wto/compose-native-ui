package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

private fun popconfirmDemoTitleKey(id: String): String = "demo.popconfirm.demos.$id.title"

private fun popconfirmDemoDescriptionKey(id: String): String = "demo.popconfirm.demos.$id.description"

private fun popconfirmApiSectionKey(id: String): String = "demo.popconfirm.apiSections.$id"

@Composable
private fun popconfirmText(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = "demo.popconfirm.$key", fallback = fallback)
}

private fun popconfirmApiRow(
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
    descriptionKey = "demo.popconfirm.api.$section.$key",
)

@Composable
fun PopconfirmPageAdvanced(onPushMessage: ((NativeMessageItem) -> Unit)? = null) {
    fun push(content: String, type: NativeMessageType = NativeMessageType.Info) {
        onPushMessage?.invoke(NativeMessageItem(id = 0L, content = content, type = type))
    }

    DocPageHeader(
        title = "弹出确认 Popconfirm",
        subtitle = "一个确认，弹出来的。",
    )

    DocSection(title = popconfirmText("section.demos", "演示")) {
        DocCardGrid(
            cards = {
                listOf(
                    popconfirmCard("basic", "基础用法", "", popconfirmBasicCode()) {
                        PopconfirmBasicDemo(::push)
                    },
                    popconfirmCard("customAction", "自定义操作", "action slot 会完全替换默认按钮区。", popconfirmCustomActionCode()) {
                        PopconfirmCustomActionDemo()
                    },
                    popconfirmCard("customIcon", "自定义图标", "icon slot 替换默认 warning 图标。", popconfirmCustomIconCode()) {
                        PopconfirmCustomIconDemo()
                    },
                    popconfirmCard("event", "事件", "positive-click 和 negative-click 返回 false 时保持弹层打开。", popconfirmEventCode()) {
                        PopconfirmEventDemo(::push)
                    },
                    popconfirmCard("noIcon", "没有图标", "showIcon = false 时只显示确认内容和操作区。", popconfirmNoIconCode()) {
                        PopconfirmNoIconDemo()
                    },
                    popconfirmCard("actions", "操作", "positiveText / negativeText 为 null 时隐藏对应默认按钮。", popconfirmActionsCode()) {
                        PopconfirmActionsDemo(::push)
                    },
                    popconfirmCard("async", "异步确认", "suspend 回调结束后再决定是否关闭。", popconfirmAsyncCode()) {
                        PopconfirmAsyncDemo(::push)
                    },
                    popconfirmCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.popconfirm 覆盖图标和间距，Popover 外壳仍走 popover token。", popconfirmThemeCode()) {
                        PopconfirmThemeDemo()
                    },
                )
            },
        )
    }

    PopconfirmApiSections()
}

private fun popconfirmCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = popconfirmDemoTitleKey(id),
    descriptionKey = popconfirmDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun PopconfirmBasicDemo(push: (String, NativeMessageType) -> Unit) {
    val yes = popconfirmText("samples.yes", "是的")
    val no = popconfirmText("samples.no", "并不")
    NativePopconfirm(
        text = popconfirmText("samples.stonerQuote", "一切都将一去杳然，任何人都无法将其捕获。"),
        onPositiveClick = {
            push(yes, NativeMessageType.Info)
        },
        onNegativeClick = {
            push(no, NativeMessageType.Info)
        },
    ) {
        NativeButton(text = popconfirmText("samples.quote", "引用")) {}
    }
}

@Composable
private fun PopconfirmCustomActionDemo() {
    var show by remember { mutableStateOf(false) }
    NativeSpace(wrap = true) {
        NativePopconfirm(
            show = show,
            onUpdateShow = { show = it },
            text = popconfirmText("samples.elephant", "譬如，我或许可以就大象本身写一点什么，但对象的驯化却不知从何写起。"),
            action = {
                NativeButton(text = popconfirmText("samples.maybe", "或许吧"), size = NativeSize.Small) {
                    show = false
                }
            },
        ) {
            NativeButton(text = popconfirmText("samples.quote", "引用")) {}
        }
        NativePopconfirm(
            text = popconfirmText("samples.elephant", "譬如，我或许可以就大象本身写一点什么，但对象的驯化却不知从何写起。"),
            positiveText = popconfirmText("samples.oh", "噢!"),
        ) {
            NativeButton(text = popconfirmText("samples.quote", "引用")) {}
        }
    }
}

@Composable
private fun PopconfirmCustomIconDemo() {
    NativePopconfirm(
        text = popconfirmText("samples.payToWin", "不充钱怎么变强？"),
        positiveText = "ok",
        negativeText = "not ok",
        icon = {
            DemoXIcon("ionicons4:MdHand", size = 20.dp, tint = Color.Red)
        },
    ) {
        NativeButton(text = popconfirmText("samples.quitGame", "退出游戏")) {}
    }
}

@Composable
private fun PopconfirmEventDemo(push: (String, NativeMessageType) -> Unit) {
    var keepOpen by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NativePopconfirm(
            text = popconfirmText("samples.bilibili", "我看 B 站的时候，听说有些游戏冲钱也是找罪受。"),
            onPositiveClick = {
                push("positive click", NativeMessageType.Info)
                if (keepOpen) false else Unit
            },
            onNegativeClick = {
                push("negative click", NativeMessageType.Info)
            },
        ) {
            NativeButton(text = popconfirmText("samples.quitGame", "退出游戏")) {}
        }
        NativeCheckbox(checked = keepOpen, onCheckedChange = { keepOpen = it }) {
            Text(popconfirmText("samples.keepOpen", "确定回调返回 false，保持弹层打开"))
        }
    }
}

@Composable
private fun PopconfirmNoIconDemo() {
    NativePopconfirm(
        text = popconfirmText("samples.justSo", "就是这样"),
        showIcon = false,
    ) {
        NativeButton(text = popconfirmText("samples.noIcon", "没图标")) {}
    }
}

@Composable
private fun PopconfirmActionsDemo(push: (String, NativeMessageType) -> Unit) {
    val yes = popconfirmText("samples.yes", "是的")
    val no = popconfirmText("samples.no", "并不")
    NativeSpace(wrap = true) {
        NativePopconfirm(
            text = popconfirmText("samples.stonerQuote", "一切都将一去杳然，任何人都无法将其捕获。"),
            onPositiveClick = {
                push(yes, NativeMessageType.Info)
            },
            onNegativeClick = {
                push(no, NativeMessageType.Info)
            },
        ) {
            NativeButton(text = popconfirmText("samples.quote", "引用")) {}
        }
        NativePopconfirm(
            text = popconfirmText("samples.stonerQuote", "一切都将一去杳然，任何人都无法将其捕获。"),
            negativeText = null,
            onPositiveClick = {
                push(yes, NativeMessageType.Info)
            },
        ) {
            NativeButton(text = popconfirmText("samples.onlyPositive", "只有确定")) {}
        }
        NativePopconfirm(
            text = popconfirmText("samples.stonerQuote", "一切都将一去杳然，任何人都无法将其捕获。"),
            positiveText = null,
            onNegativeClick = {
                push(no, NativeMessageType.Info)
            },
        ) {
            NativeButton(text = popconfirmText("samples.onlyNegative", "只有取消")) {}
        }
        NativePopconfirm(
            text = popconfirmText("samples.stonerQuote", "一切都将一去杳然，任何人都无法将其捕获。"),
            positiveText = null,
            negativeText = null,
        ) {
            NativeButton(text = popconfirmText("samples.nothing", "什么也没有")) {}
        }
        NativePopconfirm(
            text = popconfirmText("samples.stonerQuote", "一切都将一去杳然，任何人都无法将其捕获。"),
            action = {
                Text(popconfirmText("samples.customAction", "自定义 action"))
            },
        ) {
            NativeButton(text = popconfirmText("samples.customAction", "自定义 action")) {}
        }
    }
}

@Composable
private fun PopconfirmAsyncDemo(push: (String, NativeMessageType) -> Unit) {
    var loading by remember { mutableStateOf(false) }
    val done = popconfirmText("samples.asyncDone", "异步确认完成")
    NativePopconfirm(
        text = popconfirmText("samples.asyncContent", "确认后会等待一小会儿再关闭。"),
        positiveText = popconfirmText("samples.asyncConfirm", "异步确认"),
        positiveButtonProps = NativePopconfirmButtonProps(type = NativeButtonType.Primary, loading = loading),
        onPositiveClickAsync = {
            loading = true
            try {
                delay(900)
                push(done, NativeMessageType.Success)
                true
            } finally {
                loading = false
            }
        },
    ) {
        NativeButton(text = popconfirmText("samples.asyncButton", "异步确认")) {}
    }
}

@Composable
private fun PopconfirmThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    popconfirm = { tokens ->
                        tokens.copy(
                            iconColor = Color(0xFFE11D48),
                            iconSize = 22.dp,
                            actionButtonGap = 10.dp,
                        )
                    },
                    popover = { tokens ->
                        tokens.copy(borderRadius = 6.dp)
                    },
                ),
            ),
        ),
    ) {
        NativePopconfirm(
            text = popconfirmText("samples.themeContent", "Popconfirm 面板 token 和 Popover 外壳 token 会一起生效。"),
            icon = {
                DemoXIcon("ionicons5:AlertCircleOutline", size = 22.dp, tint = LocalContentColor.current)
            },
            positiveButtonProps = NativePopconfirmButtonProps(type = NativeButtonType.Primary, strong = true),
        ) {
            NativeButton(text = popconfirmText("samples.themeButton", "主题覆盖")) {}
        }
    }
}

@Composable
private fun PopconfirmApiSections() {
    DocApiSection(
        title = "Popconfirm Props",
        titleKey = popconfirmApiSectionKey("props"),
        rows = listOf(
            popconfirmApiRow("props", "text", "text", "String", "-", "字符串便利用法；复杂内容使用 popconfirm slot。"),
            popconfirmApiRow("props", "positiveText", "positiveText", "String?", "locale.confirm", "确定按钮文字；null 时隐藏确定按钮。"),
            popconfirmApiRow("props", "negativeText", "negativeText", "String?", "locale.cancel", "取消按钮文字；null 时隐藏取消按钮。"),
            popconfirmApiRow("props", "showIcon", "showIcon", "Boolean", "true", "是否显示默认 warning 图标。"),
            popconfirmApiRow("props", "positiveButtonProps", "positiveButtonProps", "NativePopconfirmButtonProps", "Primary small", "确定按钮属性，对应 Naive positive-button-props 的 Compose 映射。"),
            popconfirmApiRow("props", "negativeButtonProps", "negativeButtonProps", "NativePopconfirmButtonProps", "Default small", "取消按钮属性，对应 Naive negative-button-props 的 Compose 映射。"),
            popconfirmApiRow("props", "show", "show", "Boolean?", "null", "受控显示状态；null 时由 Popover 内部管理。"),
            popconfirmApiRow("props", "defaultShow", "defaultShow", "Boolean", "false", "非受控模式下的初始显示状态。"),
            popconfirmApiRow("props", "disabled", "disabled", "Boolean", "false", "禁用触发器并隐藏弹层。"),
            popconfirmApiRow("props", "trigger", "trigger", "NativePopoverTrigger", "Click", "默认 click；也可使用 hover / focus / manual。"),
            popconfirmApiRow("props", "placement", "placement", "NativePopoverPlacement", "Top", "继承 Popover 的 12 个方向。"),
            popconfirmApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "触发器外层布局修饰符。"),
        ),
    )
    DocApiSection(
        title = "Popover Props",
        titleKey = popconfirmApiSectionKey("popoverProps"),
        rows = listOf(
            popconfirmApiRow("popoverProps", "showArrow", "showArrow", "Boolean", "true", "是否显示箭头；overlap=true 时自动隐藏。"),
            popconfirmApiRow("popoverProps", "overlap", "overlap", "Boolean", "false", "弹层覆盖触发元素。"),
            popconfirmApiRow("popoverProps", "flip", "flip", "Boolean", "true", "空间不足时是否翻转到相反方向。"),
            popconfirmApiRow("popoverProps", "animated", "animated", "Boolean", "true", "是否启用 Popover fade + scale 动画。"),
            popconfirmApiRow("popoverProps", "delay", "delayMillis / durationMillis", "Int", "100 / 100", "hover 触发的打开延迟和离开关闭延迟。"),
            popconfirmApiRow("popoverProps", "keepAlive", "keepAliveOnHover", "Boolean", "true", "hover 模式下鼠标移入弹层是否保持显示。"),
            popconfirmApiRow("popoverProps", "width", "width / widthMode / minWidth / maxWidth / maxHeight", "Dp? / NativePopoverWidthMode / Dp?", "null / Content / null / 480.dp / null", "弹层尺寸约束；widthMode=Trigger 时跟随触发元素宽度。"),
            popconfirmApiRow("popoverProps", "contentPadding", "contentPadding", "PaddingValues?", "null", "覆盖 Popover 默认内容 padding。"),
            popconfirmApiRow("popoverProps", "scrollable", "scrollable", "Boolean", "false", "内容使用 NativeScrollbar 滚动。"),
            popconfirmApiRow("popoverProps", "manual", "x / y", "Int?", "null", "同时设置时使用窗口像素坐标手动定位。"),
        ),
    )
    DocApiSection(
        title = "Button Props",
        titleKey = popconfirmApiSectionKey("buttonProps"),
        rows = listOf(
            popconfirmApiRow("buttonProps", "type", "type", "NativeButtonType?", "Primary / null", "确定按钮默认 Primary，取消按钮默认 null。"),
            popconfirmApiRow("buttonProps", "tone", "tone", "NativeButtonTone", "Default", "按钮色调；通常和 type 二选一使用。"),
            popconfirmApiRow("buttonProps", "level", "level", "NativeButtonLevel", "Solid", "按钮层级：Solid / Secondary / Tertiary / Quaternary / Ghost / Text。"),
            popconfirmApiRow("buttonProps", "shortcuts", "secondary / tertiary / quaternary / ghost / textMode", "Boolean", "false", "Button level 的兼容快捷入口。"),
            popconfirmApiRow("buttonProps", "state", "disabled / loading", "Boolean", "false", "按钮禁用和加载状态。"),
            popconfirmApiRow("buttonProps", "style", "bordered / strong", "Boolean?", "null", "按钮边框和字重覆盖。"),
            popconfirmApiRow("buttonProps", "others", "other Button props", "-", "-", "未暴露的复杂按钮能力可通过 action slot 自定义整个操作区。"),
        ),
    )
    DocApiSection(
        title = "Events / Slots / Methods",
        titleKey = popconfirmApiSectionKey("usage"),
        rows = listOf(
            popconfirmApiRow("usage", "onPositiveClick", "onPositiveClick", "() -> Any?", "null", "点击确定后的回调；只有返回 false 时保持弹层打开，其它返回值都会关闭。"),
            popconfirmApiRow("usage", "onNegativeClick", "onNegativeClick", "() -> Any?", "null", "点击取消后的回调；只有返回 false 时保持弹层打开，其它返回值都会关闭。"),
            popconfirmApiRow("usage", "async", "onPositiveClickAsync / onNegativeClickAsync", "suspend () -> Any?", "null", "对应 Naive Promise 语义；挂起结束后再决定是否关闭。"),
            popconfirmApiRow("usage", "onUpdateShow", "onUpdateShow", "(Boolean) -> Unit", "null", "显示状态变化回调，对应 on-update:show。"),
            popconfirmApiRow("usage", "onClickOutside", "onClickOutside", "() -> Unit", "null", "点击实际面板（含箭头）之外时触发；透明阴影安全区也属于外部。只有 Click trigger 会关闭，Hover / Focus / Manual 仅回调。"),
            popconfirmApiRow("usage", "triggerSlot", "content", "@Composable () -> Unit", "-", "触发内容，对应 Naive trigger slot。"),
            popconfirmApiRow("usage", "defaultSlot", "popconfirm", "@Composable () -> Unit", "-", "弹出确认的主体内容，对应 default slot。"),
            popconfirmApiRow("usage", "iconSlot", "icon", "@Composable () -> Unit", "null", "自定义图标，对应 icon slot。"),
            popconfirmApiRow("usage", "actionSlot", "action", "@Composable () -> Unit", "null", "自定义操作区；提供后不会渲染默认 positive/negative 按钮。"),
            DocApiRow(
                "style",
                "NativePopconfirmStyle",
                "NativePopconfirmStyle()",
                "覆盖 trigger/panel/icon/content/action/positiveButton/negativeButton；按钮状态包含 active action 与 loading。",
                descriptionKey = "demo.customization.api.popconfirm.style",
            ),
            DocApiRow(
                "interactions",
                "NativePopconfirmInteractions",
                "NativePopconfirmInteractions()",
                "确认或取消回调先执行，再派发按钮/action/panel；consume 不改变关闭与异步状态机。",
                descriptionKey = "demo.customization.api.popconfirm.interactions",
            ),
            popconfirmApiRow("usage", "controller", "NativePopoverController", "setShow / syncPosition", "null", "复用 Popover controller；一个 controller 只绑定一个当前浮层，旧 owner 销毁不会清除新绑定。setShow 更新非受控内部状态，syncPosition 触发定位刷新。"),
            popconfirmApiRow("usage", "tokens", "NativeComponentThemeOverrides.popconfirm", "((NativePopconfirmTokens) -> NativePopconfirmTokens)?", "null", "可覆盖字号、图标尺寸/颜色、图标间距和 action 间距；弹层外观由 popover token 控制。"),
            popconfirmApiRow("usage", "dom", "DOM-only props", "-", "-", "Naive 的 class/style/to/z-index 等 DOM 能力由 Compose modifier、Popup 放置和主题覆盖替代。"),
        ),
    )
}

private fun popconfirmBasicCode(): String = """
@Composable
fun Demo(push: (String) -> Unit) {
    NativePopconfirm(
        text = "一切都将一去杳然，任何人都无法将其捕获。",
        onPositiveClick = {
            push("是的")
        },
        onNegativeClick = {
            push("并不")
        },
    ) {
        NativeButton(text = "引用") {}
    }
}
""".trimIndent()

private fun popconfirmCustomActionCode(): String = """
@Composable
fun Demo() {
    var show by remember { mutableStateOf(false) }
    NativePopconfirm(
        show = show,
        onUpdateShow = { show = it },
        text = "譬如，我或许可以就大象本身写一点什么，但对象的驯化却不知从何写起。",
        action = {
            NativeButton(text = "或许吧", size = NativeSize.Small) {
                show = false
            }
        },
    ) {
        NativeButton(text = "引用") {}
    }
}
""".trimIndent()

private fun popconfirmCustomIconCode(): String = """
NativePopconfirm(
    text = "不充钱怎么变强？",
    positiveText = "ok",
    negativeText = "not ok",
    icon = {
        DemoXIcon("ionicons4:MdHand", size = 20.dp, tint = Color.Red)
    },
) {
    NativeButton(text = "退出游戏") {}
}
""".trimIndent()

private fun popconfirmEventCode(): String = """
NativePopconfirm(
    text = "我看 B 站的时候，听说有些游戏冲钱也是找罪受。",
    onPositiveClick = {
        push("positive click")
        // Return false to keep the popconfirm open.
        Unit
    },
    onNegativeClick = {
        push("negative click")
    },
) {
    NativeButton(text = "退出游戏") {}
}
""".trimIndent()

private fun popconfirmNoIconCode(): String = """
NativePopconfirm(
    text = "就是这样",
    showIcon = false,
) {
    NativeButton(text = "没图标") {}
}
""".trimIndent()

private fun popconfirmActionsCode(): String = """
NativeSpace(wrap = true) {
    NativePopconfirm(text = "内容", negativeText = null) {
        NativeButton(text = "只有确定") {}
    }
    NativePopconfirm(text = "内容", positiveText = null) {
        NativeButton(text = "只有取消") {}
    }
    NativePopconfirm(text = "内容", positiveText = null, negativeText = null) {
        NativeButton(text = "什么也没有") {}
    }
    NativePopconfirm(text = "内容", action = { Text("自定义 action") }) {
        NativeButton(text = "自定义 action") {}
    }
}
""".trimIndent()

private fun popconfirmAsyncCode(): String = """
@Composable
fun Demo(push: (String) -> Unit) {
    var loading by remember { mutableStateOf(false) }
    NativePopconfirm(
        text = "确认后会等待一小会儿再关闭。",
        positiveText = "异步确认",
        positiveButtonProps = NativePopconfirmButtonProps(
            type = NativeButtonType.Primary,
            loading = loading
        ),
        onPositiveClickAsync = {
            loading = true
            try {
                delay(900)
                push("异步确认完成")
                true
            } finally {
                loading = false
            }
        },
    ) {
        NativeButton(text = "异步确认") {}
    }
}
""".trimIndent()

private fun popconfirmThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                popconfirm = { tokens ->
                    tokens.copy(iconColor = Color(0xFFE11D48), iconSize = 22.dp)
                },
                popover = { tokens ->
                    tokens.copy(borderRadius = 6.dp)
                },
            ),
        ),
    ),
) {
    NativePopconfirm(text = "主题覆盖") {
        NativeButton(text = "主题覆盖") {}
    }
}
""".trimIndent()
