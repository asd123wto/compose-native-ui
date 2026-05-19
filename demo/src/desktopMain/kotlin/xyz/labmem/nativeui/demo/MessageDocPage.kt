package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonTone
import xyz.labmem.nativeui.components.NativeMessageDefaultDurationMillis
import xyz.labmem.nativeui.components.NativeMessageHostState
import xyz.labmem.nativeui.components.NativeMessageItem
import xyz.labmem.nativeui.components.NativeMessageOptions
import xyz.labmem.nativeui.components.NativeMessagePlacement
import xyz.labmem.nativeui.components.NativeMessageReactive
import xyz.labmem.nativeui.components.NativeMessageRenderProps
import xyz.labmem.nativeui.components.NativeMessageType
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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

    DocSection(title = "演示") {
        DocCardGrid(
            cards = {
                listOf(
                    DocDemoCardSpec(
                        title = "基础用法",
                        description = "",
                        code = { basicMessageCode() },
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
                    ) {
                        ModifyContentMessageDemo(messageApi = messageApi, onFallbackPush = ::push)
                    },
                    DocDemoCardSpec(
                        title = "手动关闭",
                        description = "",
                        code = { manuallyCloseMessageCode() },
                    ) {
                        ManuallyCloseMessageDemo(messageApi = messageApi, onFallbackPush = ::push)
                    },
                    DocDemoCardSpec(
                        title = "关于主题的注意事项",
                        description = "如果你不明确指明主题，被创建信息的主题会与对应 `NativeConfigProvider` 的主题一致。",
                        code = { aboutThemeMessageCode() },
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
        rows = listOf(
            DocApiRow("content", "String", "-", "消息正文。"),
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
        ),
        eventRows = listOf(
            DocApiRow("onClose", "(() -> Unit)?", "null", "点击关闭图标时触发；自动消失不会触发。"),
            DocApiRow("onLeave", "(() -> Unit)?", "null", "消息开始离场时触发。"),
            DocApiRow("onAfterLeave", "(() -> Unit)?", "null", "离场动画结束后触发。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageSpinProps API",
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
        rows = listOf(
            DocApiRow("create(item)", "(NativeMessageItem) -> Long", "-", "兼容旧用法，创建消息并返回 id。"),
            DocApiRow("create(content, options)", "(String, NativeMessageOptions) -> NativeMessageReactive", "-", "创建 default 类型消息并返回可修改句柄。"),
            DocApiRow("info / success / warning / error / loading", "(String, NativeMessageOptions) -> NativeMessageReactive", "-", "按类型创建消息。"),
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
        rows = listOf(
            DocApiRow("closable", "Boolean?", "null", "所有 Message 的默认关闭图标状态。"),
            DocApiRow("durationMillis", "Long?", "null", "所有 Message 的默认持续时长。"),
            DocApiRow("keepAliveOnHover", "Boolean?", "null", "所有 Message 默认是否在 hover 时暂停自动关闭。"),
            DocApiRow("max", "Int?", "null", "限制最多同时展示的消息数量。"),
        ),
    )

    DocApiSection(
        title = "NativeMessageViewport API",
        rows = listOf(
            DocApiRow("messages", "List<NativeMessageItem>", "-", "消息列表，通常来自 NativeMessageHostState.items。"),
            DocApiRow("onDismiss", "(Long) -> Unit", "-", "按 id 移除消息。"),
            DocApiRow("width", "Dp", "720.dp", "消息视口宽度，消息本体随内容自适应，默认对齐 Naive UI max-width 720px。"),
            DocApiRow("maxVisible", "Int", "0", "0 表示不限制；大于 0 时保留最后 maxVisible 条。"),
            DocApiRow("placement", "NativeMessagePlacement", "Top", "Top / TopLeft / TopRight / Bottom / BottomLeft / BottomRight。"),
            DocApiRow("edgePadding", "Dp", "12.dp", "左上、右上、左下、右下位置到边缘的距离。"),
            DocApiRow("defaultDurationMillis", "Long", "3000L", "未指定 durationMillis 时使用的默认持续时间。"),
            DocApiRow("popupLayer", "Boolean", "false", "是否使用独立 Popup 层渲染消息；需要盖过图片预览、对话框等浮层时可开启。"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰。"),
        ),
    )

    DocApiSection(
        title = "Message Compose API 差异",
        rows = listOf(
            DocApiRow("containerClass / containerStyle / to", "DOM API", "-", "`containerClass`、`containerStyle`、`to` 是 DOM/Teleport API；Compose 侧使用 NativeMessageViewport 的 modifier、placement 和宿主布局表达。"),
            DocApiRow("duration", "number", "-", "`duration` 对应 durationMillis，单位从毫秒数 Number 改为 Long。"),
            DocApiRow("spinProps.stroke / radius", "Naive UI API", "-", "`spinProps.radius/stroke` 对应 NativeMessageSpinProps 的 size/color；其余用 strokeWidth、scale、durationMillis 表达。"),
            DocApiRow("content", "VNodeChild", "-", "`content` 目前是 String；复杂内容使用 renderContent 或 renderMessage。"),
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
    val shape = RoundedCornerShape(3.dp)
    val alertType = if (props.type == NativeMessageType.Loading) NativeMessageType.Default else props.type
    val accent = when (alertType) {
        NativeMessageType.Success -> palette.success
        NativeMessageType.Warning -> palette.warning
        NativeMessageType.Error -> palette.error
        else -> palette.info
    }
    val background = when {
        palette.isDark -> accent.copy(alpha = 0.25f)
        alertType == NativeMessageType.Success -> Color(0xFFEDF7F2)
        alertType == NativeMessageType.Warning -> Color(0xFFFEF7ED)
        alertType == NativeMessageType.Error -> Color(0xFFFBEEF1)
        alertType == NativeMessageType.Info -> Color(0xFFEDF5FE)
        else -> palette.cardAlt
    }
    val borderColor = when {
        palette.isDark -> accent.copy(alpha = 0.35f)
        alertType == NativeMessageType.Success -> Color(0xFFC5E7D5)
        alertType == NativeMessageType.Warning -> Color(0xFFFAE0B5)
        alertType == NativeMessageType.Error -> Color(0xFFF3CBD3)
        alertType == NativeMessageType.Info -> Color(0xFFC7DFFB)
        else -> palette.border
    }

    Box(
        modifier = Modifier
            .width(480.dp)
            .shadow(10.dp, shape, clip = false, ambientColor = palette.shadow, spotColor = palette.shadow)
            .background(background, shape)
            .border(1.dp, borderColor, shape),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 11.dp)
                .size(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AlertTypeGlyph(type = alertType, color = accent)
        }
        Column(
            modifier = Modifier.padding(
                start = 44.dp,
                top = 13.dp,
                end = if (props.closable) 42.dp else 13.dp,
                bottom = 13.dp,
            ),
        ) {
            Text(
                text = demoText("你看你手上拿的是什么啊"),
                color = palette.text,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 19.sp,
            )
            Text(
                text = props.content,
                color = palette.textMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 9.dp),
            )
        }
        if (props.closable) {
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 13.dp, end = 14.dp)
                    .size(20.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = props.onClose,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                SmallCloseGlyph(palette.textMuted)
            }
        }
    }
}

@Composable
private fun AlertTypeGlyph(type: NativeMessageType, color: Color) {
    when (type) {
        NativeMessageType.Error -> AlertErrorGlyph(color)
        NativeMessageType.Success -> DemoXIcon("ionicons5:CheckmarkCircle", size = 24.dp, tint = color)
        NativeMessageType.Warning -> DemoXIcon("ionicons5:Warning", size = 24.dp, tint = color)
        NativeMessageType.Info -> DemoXIcon("ionicons5:InformationCircle", size = 24.dp, tint = color)
        NativeMessageType.Default,
        NativeMessageType.Loading -> Unit
    }
}

@Composable
private fun AlertErrorGlyph(color: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        drawCircle(color = color, radius = size.minDimension * 0.42f)
        val inset = size.minDimension * 0.34f
        drawLine(
            color = Color.White,
            start = androidx.compose.ui.geometry.Offset(inset, inset),
            end = androidx.compose.ui.geometry.Offset(size.minDimension - inset, size.minDimension - inset),
            strokeWidth = 2.1f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White,
            start = androidx.compose.ui.geometry.Offset(size.minDimension - inset, inset),
            end = androidx.compose.ui.geometry.Offset(inset, size.minDimension - inset),
            strokeWidth = 2.1f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun SmallCloseGlyph(color: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(3.5f, 3.5f),
            end = androidx.compose.ui.geometry.Offset(size.width - 3.5f, size.height - 3.5f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width - 3.5f, 3.5f),
            end = androidx.compose.ui.geometry.Offset(3.5f, size.height - 3.5f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
    }
}

private fun basicMessageCode(): String = """
    // HostState 对应 Naive UI useMessage() 返回的 API；
    // Viewport 对应 MessageProvider 负责承载消息的部分。
    val message = remember { NativeMessageHostState() }

    NativeMessageViewport(
        messages = message.items,
        onDismiss = message::destroy
    )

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
""".trimIndent()

private fun iconMessageCode(): String = """
    message.warning(
        "I never needed anybody's help in any way",
        NativeMessageOptions(
            // Demo-only icons can reference nativeXIcons directly through DemoXIcon.
            // NativeMessage provides LocalContentColor, so this inherits the warning color.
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
                CustomMessageAlert(props)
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
