package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun messageDemoTitleKey(id: String): String = "demo.pages.message.demos.$id.title"

private fun messageDemoDescriptionKey(id: String): String = "demo.pages.message.demos.$id.description"

private fun messageApiSectionKey(id: String): String = "demo.pages.message.apiSections.$id"

@Composable
private fun messagePageText(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage("demo.pages.message.$key", fallback = fallback)
}

@Composable
fun MessagePageAdvanced(
    onPushMessage: (NativeMessageItem) -> Unit,
    messageHostState: NativeMessageHostState? = null,
) {
    val palette = NativeThemeDefaults.palette
    val messageApi = messageHostState

    fun push(item: NativeMessageItem) {
        if (messageApi != null) {
            messageApi.create(item)
        } else {
            onPushMessage(item)
        }
    }

    DocPageHeader(
        title = "消息 Message",
        subtitle = "（一般是）从浏览器顶部降下来的神谕。",
    )

    NativeAlert(
        type = NativeAlertType.Warning,
        title = messagePageText("prerequisite.title", "使用前提"),
        bordered = false,
    ) {
        Text(
            messagePageText(
                "prerequisite.content",
                "在 Compose 中通常先 remember 一个 NativeMessageHostState，再把 NativeMessageViewport 挂在页面或应用根部；业务代码通过 hostState.info()/success()/warning()/error()/loading() 创建消息。需要全应用定位时挂在应用根层，需要局部定位时挂在页面容器内。",
            ),
        )
    }

    DocSection(title = "演示") {
        DocCardGrid(
            cards = {
                listOf(
                    DocDemoCardSpec(
                        title = "基础用法",
                        description = "",
                        code = { basicMessageCode() },
                        titleKey = messageDemoTitleKey("basic"),
                        descriptionKey = messageDemoDescriptionKey("basic"),
                    ) {
                        DocDemoRow {
                            NativeButton(text = demoText("信息（Hover不消失）")) {
                                push(
                                    NativeMessageItem(
                                        content = "I don't know why nobody told you how to unfold your love",
                                        type = NativeMessageType.Info,
                                        keepAliveOnHover = true,
                                    ),
                                )
                            }
                            NativeButton(text = demoText("错误"), tone = NativeButtonTone.Error) {
                                push(NativeMessageItem(content = "Once upon a time you dressed so fine", type = NativeMessageType.Error))
                            }
                            NativeButton(text = demoText("警告"), tone = NativeButtonTone.Warning) {
                                push(NativeMessageItem(content = "How many roads must a man walk down", type = NativeMessageType.Warning))
                            }
                        }
                        DocDemoRow {
                            NativeButton(text = demoText("成功"), tone = NativeButtonTone.Success) {
                                push(
                                    NativeMessageItem(
                                        content = "'Cause you walked hand in hand With another man in my place",
                                        type = NativeMessageType.Success,
                                    ),
                                )
                            }
                            NativeButton(text = demoText("加载中")) {
                                push(
                                    NativeMessageItem(
                                        content = "If I were you, I will realize that I love you more than any other guy",
                                        type = NativeMessageType.Loading,
                                    ),
                                )
                            }
                        }
                    },
                    DocDemoCardSpec(
                        title = "图标",
                        description = "",
                        code = { iconMessageCode() },
                        titleKey = messageDemoTitleKey("icon"),
                        descriptionKey = messageDemoDescriptionKey("icon"),
                    ) {
                        NativeButton(text = demoText("沙漏图标")) {
                            push(
                                NativeMessageItem(
                                    content = "I never needed anybody's help in any way",
                                    type = NativeMessageType.Warning,
                                    icon = { DemoXIcon("ionicons4:MdHourglass", size = 20.dp) },
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "时间",
                        description = "设定 Message 的持续时间。",
                        code = { timingMessageCode() },
                        titleKey = messageDemoTitleKey("timing"),
                        descriptionKey = messageDemoDescriptionKey("timing"),
                    ) {
                        NativeButton(text = demoText("持续 5 秒")) {
                            push(
                                NativeMessageItem(
                                    content = "I don't know why nobody told you how to unfold your love",
                                    type = NativeMessageType.Info,
                                    durationMillis = 5000L,
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "可关闭",
                        description = "设定 `closable` 使 Message 可以通过点击关闭。",
                        code = { closableMessageCode() },
                        titleKey = messageDemoTitleKey("closable"),
                        descriptionKey = messageDemoDescriptionKey("closable"),
                    ) {
                        NativeButton(text = demoText("打开信息")) {
                            push(
                                NativeMessageItem(
                                    content = "I don't know why nobody told you how to unfold your love",
                                    type = NativeMessageType.Info,
                                    closable = true,
                                    durationMillis = 5000L,
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "修改创建的信息",
                        description = "",
                        code = { modifyContentMessageCode() },
                        titleKey = messageDemoTitleKey("modifyContent"),
                        descriptionKey = messageDemoDescriptionKey("modifyContent"),
                    ) {
                        ModifyContentMessageDemo(messageApi = messageApi, onFallbackPush = ::push)
                    },
                    DocDemoCardSpec(
                        title = "手动关闭",
                        description = "",
                        code = { manuallyCloseMessageCode() },
                        titleKey = messageDemoTitleKey("manuallyClose"),
                        descriptionKey = messageDemoDescriptionKey("manuallyClose"),
                    ) {
                        ManuallyCloseMessageDemo(messageApi = messageApi, onFallbackPush = ::push)
                    },
                    DocDemoCardSpec(
                        title = "关于主题的注意事项",
                        description = "如果你不明确指明主题，被创建信息的主题会与对应 `NativeConfigProvider` 的主题一致。",
                        code = { aboutThemeMessageCode() },
                        titleKey = messageDemoTitleKey("aboutTheme"),
                        descriptionKey = messageDemoDescriptionKey("aboutTheme"),
                    ) {
                        NativeButton(text = demoText("你可以在 Message 还在的时候切换主题")) {
                            push(
                                NativeMessageItem(
                                    content = "I don't know why nobody told you how to unfold your love",
                                    type = NativeMessageType.Info,
                                    durationMillis = 5000L,
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "多行",
                        description = "",
                        code = { multipleLineMessageCode() },
                        titleKey = messageDemoTitleKey("multipleLine"),
                        descriptionKey = messageDemoDescriptionKey("multipleLine"),
                    ) {
                        NativeButton(text = demoText("多行")) {
                            push(
                                NativeMessageItem(
                                    content = "I don't know why nobody told you how to unfold your love. Once upon a time you dressed so fine. How many roads must a man walk down. 'Cause you walked hand in hand With another man in my place. If I were you, I will realize that I love you more than any other guy.",
                                    type = NativeMessageType.Info,
                                    multiline = true,
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "位置",
                        description = "",
                        code = { placementMessageCode() },
                        titleKey = messageDemoTitleKey("placement"),
                        descriptionKey = messageDemoDescriptionKey("placement"),
                    ) {
                        DocDemoRow {
                            PlacementButton("顶部", NativeMessagePlacement.Top, ::push)
                            PlacementButton("底部", NativeMessagePlacement.Bottom, ::push)
                            PlacementButton("左上", NativeMessagePlacement.TopLeft, ::push)
                        }
                        DocDemoRow {
                            PlacementButton("右上", NativeMessagePlacement.TopRight, ::push)
                            PlacementButton("左下", NativeMessagePlacement.BottomLeft, ::push)
                            PlacementButton("右下", NativeMessagePlacement.BottomRight, ::push)
                        }
                    },
                    DocDemoCardSpec(
                        title = "自定义信息渲染",
                        description = "有些人表示特别想用 Alert 来当成 Message，当然换个别的也行。",
                        code = { customizeMessageCode() },
                        titleKey = messageDemoTitleKey("customizeMessage"),
                        descriptionKey = messageDemoDescriptionKey("customizeMessage"),
                    ) {
                        NativeButton(text = demoStaticText("No Party For Cao Dong")) {
                            push(
                                NativeMessageItem(
                                    content = "那东西我们早就不屑啦，哈哈哈",
                                    type = NativeMessageType.Error,
                                    closable = true,
                                    renderMessage = { props -> CustomMessageAlert(props) },
                                ),
                            )
                        }
                    },
                    DocDemoCardSpec(
                        title = "无图标",
                        description = "",
                        code = { noIconMessageCode() },
                        titleKey = messageDemoTitleKey("noIcon"),
                        descriptionKey = messageDemoDescriptionKey("noIcon"),
                    ) {
                        NativeButton(text = demoText("无图标")) {
                            push(
                                NativeMessageItem(
                                    content = "I never needed anybody's help in any way",
                                    type = NativeMessageType.Warning,
                                    showIcon = false,
                                ),
                            )
                        }
                    },
                )
            },
        )
    }

    DocApiSection(
        title = "NativeMessageItem / NativeMessageOptions API",
        titleKey = messageApiSectionKey("itemOptions"),
        rows = listOf(
            DocApiRow("content", "String", "-", "消息正文；HostState 的快捷方法也接受 Number 并转为文本。"),
            DocApiRow("type", "NativeMessageType", "Default / Info", "Host create 默认 Default；直接 NativeMessage 默认 Info。"),
            DocApiRow("durationMillis", "Long?", "null", "null 使用 Provider 默认 3000ms；0L 表示不自动关闭。"),
            DocApiRow("closable", "Boolean?", "null", "null 使用 Provider 默认；Naive UI 默认 false。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "null", "null 使用 Provider 默认；Naive UI 默认 false。"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示类型图标；Default 类型默认没有图标。"),
            DocApiRow("icon", "@Composable (() -> Unit)?", "null", "自定义图标。"),
            DocApiRow("spinProps", "NativeMessageSpinProps?", "null", "加载图标参数，对应 Naive UI spinProps。"),
            DocApiRow("renderMessage", "@Composable (NativeMessageRenderProps) -> Unit", "null", "自定义整条消息渲染，对应 Naive UI render。"),
            DocApiRow("renderContent", "@Composable ColumnScope.() -> Unit", "null", "Compose 扩展：只替换默认消息正文。"),
            DocApiRow("title / timestampText", "String?", "null", "Compose 扩展：在正文上方展示标题或时间。"),
            DocApiRow("multiline / maxLines", "Boolean / Int", "false / 2", "Compose 扩展：控制正文换行和行数。"),
            DocApiRow("placement", "NativeMessagePlacement?", "null", "Compose 扩展：覆盖单条消息的位置，用来模拟局部 MessageProvider placement。"),
            DocApiRow(
                "style",
                "NativeMessageStyle",
                "NativeMessageStyle()",
                "为 root/icon/header/content/timestamp/close 提供实例级状态样式，resolver 可读取 messageId。",
                descriptionKey = "demo.customization.api.message.style",
            ),
            DocApiRow(
                "interactions",
                "NativeMessageInteractions",
                "NativeMessageInteractions()",
                "重复 part resolver 读取稳定 messageId；关闭请求先执行，再派发 close 与 root。",
                descriptionKey = "demo.customization.api.message.interactions",
            ),
        ),
        eventRows = listOf(
            DocApiRow("onClose", "(() -> Unit)?", "null", "点击关闭图标时触发；自动消失不会触发。"),
            DocApiRow("onLeave", "(() -> Unit)?", "null", "消息开始离场时触发。"),
            DocApiRow("onAfterLeave", "(() -> Unit)?", "null", "离场动画结束后触发。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageSpinProps API",
        titleKey = messageApiSectionKey("spinProps"),
        rows = listOf(
            DocApiRow("strokeWidth", "Float?", "null", "加载图标线宽；对应 Naive UI spinProps.strokeWidth。"),
            DocApiRow("color", "Color?", "null", "加载图标颜色；对应 Naive UI spinProps.stroke。"),
            DocApiRow("scale", "Float?", "null", "加载图标缩放；对应 Naive UI spinProps.scale。"),
            DocApiRow("size", "Dp?", "null", "Compose 扩展：加载图标尺寸，对应 Naive UI radius 的可视尺寸语义。"),
            DocApiRow("durationMillis", "Int?", "null", "Compose 扩展：加载图标旋转动画时长。"),
        ),
    )

    DocApiSection(
        title = "NativeMessage API",
        titleKey = messageApiSectionKey("message"),
        rows = listOf(
            DocApiRow("content", "String", "-", "消息正文。"),
            DocApiRow("modifier", "Modifier", "Modifier", "直接渲染单条消息时的外层修饰符。"),
            DocApiRow("type", "NativeMessageType", "Info", "消息类型。"),
            DocApiRow("closable", "Boolean?", "null", "null 使用全局默认；最终默认 false。"),
            DocApiRow("durationMillis", "Long?", "null", "null 使用全局默认；0L 表示不自动关闭。"),
            DocApiRow("visible", "Boolean", "true", "受控可见状态；false 时执行离场动画。"),
            DocApiRow("showIcon", "Boolean", "true", "是否显示类型图标；Default 类型默认没有图标。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "null", "null 使用全局默认；最终默认 false。"),
            DocApiRow("icon", "@Composable (() -> Unit)?", "null", "自定义图标。"),
            DocApiRow("spinProps", "NativeMessageSpinProps?", "null", "加载图标参数，对应 Naive UI spinProps。"),
            DocApiRow("renderMessage", "@Composable (NativeMessageRenderProps) -> Unit", "null", "自定义整条消息渲染，对应 Naive UI render。"),
            DocApiRow("renderContent", "@Composable ColumnScope.() -> Unit", "null", "Compose 扩展：只替换默认消息正文。"),
            DocApiRow("placement", "NativeMessagePlacement", "Top", "消息显示位置，用于决定动画展开方向。"),
            DocApiRow("animateVisibility", "Boolean", "true", "是否由 NativeMessage 自己执行入场/离场动画；在 Viewport 中会关闭以避免重复动画。"),
            DocApiRow(
                "style / interactions",
                "NativeMessageStyle / NativeMessageInteractions",
                "empty",
                "定制化重载公开六个 part；inspectionKey 可为直接渲染实例提供稳定 Inspector/事件身份。",
                descriptionKey = "demo.customization.api.message.direct",
            ),
        ),
        eventRows = listOf(
            DocApiRow("onClose", "(() -> Unit)?", "null", "点击关闭图标时触发；自动消失不会触发。"),
            DocApiRow("onRequestClose", "(() -> Unit)?", "null", "关闭请求回调；自动关闭或点击关闭都会调用，业务侧通常在这里移除消息。"),
            DocApiRow("onLeave", "(() -> Unit)?", "null", "消息开始离场时触发。"),
            DocApiRow("onAfterLeave", "(() -> Unit)?", "null", "离场动画结束后触发。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageRenderProps API",
        titleKey = messageApiSectionKey("renderProps"),
        rows = listOf(
            DocApiRow("content", "String", "-", "渲染函数收到的消息正文。"),
            DocApiRow("type", "NativeMessageType", "-", "当前消息类型。"),
            DocApiRow("closable", "Boolean", "-", "解析全局默认值后的关闭图标状态。"),
            DocApiRow("showIcon", "Boolean", "-", "是否要求显示图标。"),
            DocApiRow("icon", "@Composable (() -> Unit)?", "null", "用户传入的自定义图标；会继承消息类型颜色。"),
            DocApiRow("onClose", "() -> Unit", "-", "触发关闭请求。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageHostState API",
        titleKey = messageApiSectionKey("hostState"),
        rows = listOf(
            DocApiRow("create(item)", "(NativeMessageItem) -> Long", "-", "兼容旧用法，创建消息并返回 id。"),
            DocApiRow("create(content, options)", "(String | Number, NativeMessageOptions) -> NativeMessageReactive", "-", "创建 default 类型消息并返回可修改句柄。"),
            DocApiRow("info / success / warning / error / loading", "(String | Number, NativeMessageOptions) -> NativeMessageReactive", "-", "按类型创建消息。"),
            DocApiRow("open", "(content, type, durationMillis) -> Long", "-", "兼容旧用法。新代码优先使用 create 或类型方法。"),
            DocApiRow("update", "(id, transform) -> Boolean", "-", "按 id 更新已存在的消息。"),
            DocApiRow("destroy / destroyAll", "(Long) -> Unit / () -> Unit", "-", "关闭单条或全部消息。"),
            DocApiRow("NativeMessageReactive.content", "String", "-", "可变内容，对应 MessageReactive.content。"),
            DocApiRow("NativeMessageReactive.durationMillis", "Long?", "-", "可变持续时长，对应 MessageReactive.duration。"),
            DocApiRow("NativeMessageReactive.closable", "Boolean?", "-", "可变关闭图标状态，对应 MessageReactive.closable。"),
            DocApiRow("NativeMessageReactive.keepAliveOnHover", "Boolean?", "-", "可变 hover 保持状态，对应 MessageReactive.keepAliveOnHover。"),
            DocApiRow("NativeMessageReactive.type", "NativeMessageType", "-", "可变类型，对应 MessageReactive.type。"),
            DocApiRow("NativeMessageReactive.icon", "@Composable (() -> Unit)?", "null", "可变图标，对应 MessageReactive.icon。"),
            DocApiRow("NativeMessageReactive.showIcon", "Boolean", "-", "可变图标显示状态，对应 MessageReactive.showIcon。"),
            DocApiRow("NativeMessageReactive.onClose", "(() -> Unit)?", "null", "可变关闭回调，对应 MessageReactive.onClose。"),
            DocApiRow("NativeMessageReactive.destroy", "() -> Unit", "-", "关闭这条消息。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageDefaults / NativeConfig API",
        titleKey = messageApiSectionKey("defaults"),
        rows = listOf(
            DocApiRow("closable", "Boolean?", "null", "所有 Message 的默认关闭图标状态。"),
            DocApiRow("durationMillis", "Long?", "null", "所有 Message 的默认持续时长。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "null", "所有 Message 默认是否在 hover 时暂停自动关闭。"),
            DocApiRow("max", "Int?", "null", "限制最多同时展示的消息数量。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageViewport API",
        titleKey = messageApiSectionKey("viewport"),
        rows = listOf(
            DocApiRow("messages", "List<NativeMessageItem>", "-", "消息列表，通常来自 NativeMessageHostState.items。"),
            DocApiRow("onDismiss", "(Long) -> Unit", "-", "按 id 移除消息。"),
            DocApiRow("width", "Dp", "720.dp", "消息 placement 列的最大宽度；默认消息本体随内容自适应，并在 720dp 内截断换行。"),
            DocApiRow("maxVisible", "Int", "0", "0 表示读取 NativeConfig 的 message.max；没有全局默认时不限制。大于 0 时保留最后 maxVisible 条。"),
            DocApiRow("placement", "NativeMessagePlacement", "Top", "Top / TopLeft / TopRight / Bottom / BottomLeft / BottomRight。"),
            DocApiRow("edgePadding", "Dp", "12.dp", "左上、右上、左下、右下位置到边缘的距离。"),
            DocApiRow("defaultDurationMillis", "Long", "3000L", "未指定 durationMillis 时使用的默认持续时间。"),
            DocApiRow("popupLayer", "Boolean", "false", "是否使用独立 Popup 层渲染消息；Popup 会以当前 Viewport 的 modifier 边界为锚点，适合应用根层或局部页面 Provider。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰。"),
            DocApiRow(
                "Inspector identity",
                "messageId / placement root",
                "-",
                "Host 创建的 id 会传给可见消息；popupLayer 为每个 placement 分配独立 root，卸载后注销，正文不进入 Inspector 属性。",
                descriptionKey = "demo.customization.api.message.inspector",
            ),
        ),
    )

    DocApiSection(
        title = "Message Compose API 差异",
        titleKey = messageApiSectionKey("differences"),
        rows = listOf(
            DocApiRow("containerClass / containerStyle / to", "DOM API", "-", "`containerClass`、`containerStyle`、`to` 是 DOM/Teleport API；Compose 侧使用 NativeMessageViewport 的 modifier、placement 和宿主布局表达。"),
            DocApiRow("duration", "number", "-", "`duration` 对应 durationMillis，单位从毫秒数 Number 改为 Long。"),
            DocApiRow("spinProps.stroke / radius", "Naive UI API", "-", "`spinProps.radius/stroke` 对应 NativeMessageSpinProps 的 size/color；其余用 strokeWidth、scale、durationMillis 表达。"),
            DocApiRow("content", "VNodeChild", "-", "`content` 在 HostState 快捷方法中支持 String / Number；复杂内容使用 renderContent 或 renderMessage。"),
            DocApiRow("MessageProvider", "Compose host", "-", "Compose 侧没有注入上下文；通常把 NativeMessageHostState 作为状态传入页面，把 NativeMessageViewport 挂在应用根层或页面容器。"),
        ),
    )
}

@Composable
private fun ModifyContentMessageDemo(
    messageApi: NativeMessageHostState?,
    onFallbackPush: (NativeMessageItem) -> Unit,
) {
    val types = remember {
        listOf(
            NativeMessageType.Success,
            NativeMessageType.Info,
            NativeMessageType.Warning,
            NativeMessageType.Error,
            NativeMessageType.Loading,
        )
    }
    var count by remember { mutableIntStateOf(0) }
    var typeIndex by remember { mutableIntStateOf(0) }
    var messageReactive by remember { mutableStateOf<NativeMessageReactive?>(null) }

    DocDemoRow {
        NativeButton(text = demoText("先开个信息")) {
            messageReactive = messageApi?.create(
                content = count.toString(),
                options = NativeMessageOptions(
                    type = types[typeIndex],
                    durationMillis = 10000L,
                ),
            )
            if (messageApi == null) {
                onFallbackPush(
                    NativeMessageItem(
                        content = count.toString(),
                        type = types[typeIndex],
                        durationMillis = 10000L,
                    ),
                )
            }
        }
        NativeButton(text = demoText("改变类型")) {
            typeIndex = (typeIndex + 1) % types.size
            messageReactive?.type = types[typeIndex]
        }
        NativeButton(text = demoText("加一")) {
            count += 1
            messageReactive?.content = count.toString()
        }
    }
}

@Composable
private fun ManuallyCloseMessageDemo(
    messageApi: NativeMessageHostState?,
    onFallbackPush: (NativeMessageItem) -> Unit,
) {
    var messageReactive by remember { mutableStateOf<NativeMessageReactive?>(null) }

    DocDemoRow {
        NativeButton(text = demoText("打开")) {
            if (messageReactive == null) {
                messageReactive = messageApi?.info(
                    content = "3 * 3 * 4 * 4 * ?",
                    options = NativeMessageOptions(durationMillis = 0L),
                )
                if (messageApi == null) {
                    onFallbackPush(
                        NativeMessageItem(
                            content = "3 * 3 * 4 * 4 * ?",
                            type = NativeMessageType.Info,
                            durationMillis = 0L,
                        ),
                    )
                }
            }
        }
        NativeButton(text = demoText("关闭")) {
            messageReactive?.destroy()
            messageReactive = null
        }
    }
}

@Composable
private fun PlacementButton(
    label: String,
    placement: NativeMessagePlacement,
    push: (NativeMessageItem) -> Unit,
) {
    NativeButton(text = demoText(label)) {
        push(
            NativeMessageItem(
                content = "How many roads must a man walk down",
                type = NativeMessageType.Info,
                placement = placement,
            ),
        )
    }
}

@Composable
private fun CustomMessageAlert(props: NativeMessageRenderProps) {
    val palette = NativeThemeDefaults.palette
    val alertType = when (props.type) {
        NativeMessageType.Success -> NativeAlertType.Success
        NativeMessageType.Warning -> NativeAlertType.Warning
        NativeMessageType.Error -> NativeAlertType.Error
        NativeMessageType.Info -> NativeAlertType.Info
        NativeMessageType.Default,
        NativeMessageType.Loading -> NativeAlertType.Default
    }

    NativeAlert(
        title = demoText("你看你手上拿的是什么啊"),
        type = alertType,
        closable = props.closable,
        showIcon = props.showIcon,
        icon = props.icon,
        onClose = {
            props.onClose()
            true
        },
        modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(NativeThemeDefaults.semantic.alert.borderRadius),
                clip = false,
                ambientColor = palette.shadow,
                spotColor = palette.shadow,
            ),
    ) {
        Text(props.content)
    }
}

private fun basicMessageCode(): String = """
    // HostState 对应 Naive UI useMessage() 返回的 API；
    // Viewport 对应 MessageProvider 负责承载消息的部分。
    val message = remember { NativeMessageHostState() }

    Box(Modifier.fillMaxSize()) {
        NativeMessageViewport(
            messages = message.items,
            onDismiss = message::destroy,
            modifier = Modifier.fillMaxSize(),
            popupLayer = true
        )

        Column {
            NativeButton(text = "信息（Hover不消失）") {
                message.info(
                    "I don't know why nobody told you how to unfold your love",
                    NativeMessageOptions(keepAliveOnHover = true)
                )
            }
            NativeButton(text = "错误") {
                message.error("Once upon a time you dressed so fine")
            }
            NativeButton(text = "警告") {
                message.warning("How many roads must a man walk down")
            }
            NativeButton(text = "成功") {
                message.success("'Cause you walked hand in hand With another man in my place")
            }
            NativeButton(text = "加载中") {
                message.loading(
                    "If I were you, I will realize that I love you more than any other guy",
                    NativeMessageOptions(
                        spinProps = NativeMessageSpinProps(scale = 0.85f)
                    )
                )
            }
        }
    }
""".trimIndent()


private fun iconMessageCode(): String = """
    message.warning(
        "I never needed anybody's help in any way",
        NativeMessageOptions(
            // demo 图标可以直接使用 nativeXIcons；NativeMessage 会提供 LocalContentColor，
            // 因此自定义图标默认继承当前消息类型颜色。
            icon = { DemoXIcon("ionicons4:MdHourglass", size = 20.dp) }
        )
    )
""".trimIndent()

private fun timingMessageCode(): String = """
    message.info(
        "I don't know why nobody told you how to unfold your love",
        NativeMessageOptions(durationMillis = 5000L)
    )
""".trimIndent()

private fun closableMessageCode(): String = """
    message.info(
        "I don't know why nobody told you how to unfold your love",
        NativeMessageOptions(
            closable = true,
            durationMillis = 5000L
        )
    )
""".trimIndent()

private fun modifyContentMessageCode(): String = """
    val types = listOf(
        NativeMessageType.Success,
        NativeMessageType.Info,
        NativeMessageType.Warning,
        NativeMessageType.Error,
        NativeMessageType.Loading
    )
    var count by remember { mutableIntStateOf(0) }
    var typeIndex by remember { mutableIntStateOf(0) }
    var msgReactive by remember { mutableStateOf<NativeMessageReactive?>(null) }

    NativeButton(text = "先开个信息") {
        msgReactive = message.create(
            count.toString(),
            NativeMessageOptions(
                type = types[typeIndex],
                durationMillis = 10000L
            )
        )
    }
    NativeButton(text = "改变类型") {
        typeIndex = (typeIndex + 1) % types.size
        msgReactive?.type = types[typeIndex]
    }
    NativeButton(text = "加一") {
        count += 1
        msgReactive?.content = count.toString()
    }
""".trimIndent()

private fun manuallyCloseMessageCode(): String = """
    var messageReactive by remember { mutableStateOf<NativeMessageReactive?>(null) }

    NativeButton(text = "打开") {
        if (messageReactive == null) {
            // Naive UI 使用 duration = 0；Compose API 对齐为 durationMillis = 0L。
            messageReactive = message.info(
                "3 * 3 * 4 * 4 * ?",
                NativeMessageOptions(durationMillis = 0L)
            )
        }
    }
    NativeButton(text = "关闭") {
        messageReactive?.destroy()
        messageReactive = null
    }
""".trimIndent()

private fun aboutThemeMessageCode(): String = """
    // Message 会读取当前 NativeConfigProvider / NativeTheme 的 palette 和 tokens。
    message.info(
        "I don't know why nobody told you how to unfold your love",
        NativeMessageOptions(durationMillis = 5000L)
    )
""".trimIndent()

private fun multipleLineMessageCode(): String = """
    message.info(
        "I don't know why nobody told you how to unfold your love. " +
            "Once upon a time you dressed so fine. " +
            "How many roads must a man walk down. " +
            "'Cause you walked hand in hand With another man in my place. " +
            "If I were you, I will realize that I love you more than any other guy.",
        NativeMessageOptions(multiline = true)
    )
""".trimIndent()

private fun placementMessageCode(): String = """
    NativeMessageViewport(
        messages = message.items,
        onDismiss = message::destroy
    )

    NativeButton(text = "顶部") {
        message.create(
            NativeMessageItem(
                content = "How many roads must a man walk down",
                type = NativeMessageType.Info,
                placement = NativeMessagePlacement.Top
            )
        )
    }
""".trimIndent()

private fun customizeMessageCode(): String = """
    message.error(
        "那东西我们早就不屑啦，哈哈哈",
        NativeMessageOptions(
            closable = true,
            renderMessage = { props ->
                NativeAlert(
                    title = "你看你手上拿的是什么啊",
                    type = NativeAlertType.Error,
                    closable = props.closable,
                    showIcon = props.showIcon,
                    icon = props.icon,
                    onClose = {
                        props.onClose()
                        true
                    },
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(NativeThemeDefaults.semantic.alert.borderRadius),
                            clip = false,
                            ambientColor = NativeThemeDefaults.palette.shadow,
                            spotColor = NativeThemeDefaults.palette.shadow
                        )
                ) {
                    Text(props.content)
                }
            }
        )
    )
""".trimIndent()

private fun noIconMessageCode(): String = """
    message.warning(
        "I never needed anybody's help in any way",
        NativeMessageOptions(showIcon = false)
    )
""".trimIndent()
