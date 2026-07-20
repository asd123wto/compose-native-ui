package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.NativeButton
import xyz.labmem.compose.nativeui.components.NativeResult
import xyz.labmem.compose.nativeui.components.NativeResultSize
import xyz.labmem.compose.nativeui.components.NativeResultStatus
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private fun resultDemoTitleKey(id: String): String = "demo.result.demos.$id.title"

private fun resultDemoDescriptionKey(id: String): String = "demo.result.demos.$id.description"

private fun resultApiSectionKey(id: String): String = "demo.result.apiSections.$id"

@Composable
private fun resultMessage(key: String, fallback: String): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, fallback = fallback)
}

private fun resultApiRow(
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
    descriptionKey = "demo.result.api.$section.$key",
)

@Composable
fun ResultPageAdvanced() {
    DocPageHeader(
        title = "结果页 Result",
        subtitle = "结果页用来展示操作结果，HTTP 状态插画内置于 nativeui 组件资源中。",
    )

    DocSection(title = "演示") {
        DocCardGrid {
            listOf(
                resultCard("s404", "404", "", resultStatusCode("Status404", "404 资源不存在", "生活总归带点荒谬", "找点乐子吧")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Status404,
                        title = resultMessage("demo.result.samples.s404Title", "404 资源不存在"),
                        description = resultMessage("demo.result.samples.s404Description", "生活总归带点荒谬"),
                        button = resultMessage("demo.result.samples.s404Button", "找点乐子吧"),
                    )
                },
                resultCard("s403", "403", "", resultStatusCode("Status403", "403 禁止访问", "总有些门是对你关闭的", "放轻松")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Status403,
                        title = resultMessage("demo.result.samples.s403Title", "403 禁止访问"),
                        description = resultMessage("demo.result.samples.s403Description", "总有些门是对你关闭的"),
                        button = resultMessage("demo.result.samples.s403Button", "放轻松"),
                    )
                },
                resultCard("s500", "500", "", resultStatusCode("Status500", "500 服务器错误", "服务器出错可能说明该雇更多程序员了", "散财消灾")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Status500,
                        title = resultMessage("demo.result.samples.s500Title", "500 服务器错误"),
                        description = resultMessage("demo.result.samples.s500Description", "服务器出错可能说明该雇更多程序员了"),
                        button = resultMessage("demo.result.samples.s500Button", "散财消灾"),
                    )
                },
                resultCard("s418", "418", "", resultStatusCode("Status418", "418 我是个杯具", "一切尽在不言中", "接受真相就是这么简单")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Status418,
                        title = resultMessage("demo.result.samples.s418Title", "418 我是个杯具"),
                        description = resultMessage("demo.result.samples.s418Description", "一切尽在不言中"),
                        button = resultMessage("demo.result.samples.s418Button", "接受真相就是这么简单"),
                    )
                },
                resultCard("info", "信息", "", resultStatusCode("Info", "信息", "在这个年代，信息就是金钱，金钱就是信息。", "我需要信息")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Info,
                        title = resultMessage("demo.result.samples.infoTitle", "信息"),
                        description = resultMessage("demo.result.samples.infoDescription", "在这个年代，信息就是金钱，金钱就是信息。"),
                        button = resultMessage("demo.result.samples.infoButton", "我需要信息"),
                    )
                },
                resultCard("success", "成功", "", resultStatusCode("Success", "成功", "失败的孩子", "我喜欢")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Success,
                        title = resultMessage("demo.result.samples.successTitle", "成功"),
                        description = resultMessage("demo.result.samples.successDescription", "失败的孩子"),
                        button = resultMessage("demo.result.samples.successButton", "我喜欢"),
                    )
                },
                resultCard("warning", "警告", "", resultStatusCode("Warning", "警告", "在它变成错误以前一般不会有人管它", "听起来有那么点悲伤，哈哈哈")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Warning,
                        title = resultMessage("demo.result.samples.warningTitle", "警告"),
                        description = resultMessage("demo.result.samples.warningDescription", "在它变成错误以前一般不会有人管它"),
                        button = resultMessage("demo.result.samples.warningButton", "听起来有那么点悲伤，哈哈哈"),
                    )
                },
                resultCard("error", "错误", "", resultStatusCode("Error", "错误", "它是红的", "还是离它远点吧")) {
                    ResultStatusDemo(
                        status = NativeResultStatus.Error,
                        title = resultMessage("demo.result.samples.errorTitle", "错误"),
                        description = resultMessage("demo.result.samples.errorDescription", "它是红的"),
                        button = resultMessage("demo.result.samples.errorButton", "还是离它远点吧"),
                    )
                },
                resultCard("size", "尺寸", "", resultSizeCode()) {
                    NativeResult(
                        status = NativeResultStatus.Status404,
                        title = resultMessage("demo.result.samples.sizeTitle", "大！大！啊"),
                        description = resultMessage("demo.result.samples.sizeDescription", "这么大"),
                        size = NativeResultSize.Huge,
                        footer = {
                            NativeButton(text = resultMessage("demo.result.samples.sizeButton", "哦")) {}
                        },
                    )
                },
                resultCard("custom", "自定义图标", "可以随便放一些东西，不一定是图标。", resultCustomCode()) {
                    NativeResult(
                        title = resultMessage("demo.result.samples.customTitle", "如何成功"),
                        description = resultMessage("demo.result.samples.customDescription", "写好报告，搞乱项目，增本降效，做大蛋糕"),
                        icon = {
                            Text(
                                text = resultMessage("demo.result.samples.customIcon", "底层逻辑是打通信息屏障，创建行业新生态。顶层设计时聚焦用户感知赛道，通过差异化和颗粒度达到引爆点。交付价值是在垂直领域采取复用大发达成持久收益。抽离透传归因分析作为抓手为产品赋能，体验度量作为闭环的评判标准。亮点是载体，优势是链路。思考整个生命周期，完善逻辑考虑资源倾斜。方法论是组合拳达到平台化标准。"),
                                modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(),
                                color = NativeThemeDefaults.semantic.result.textColor,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                textAlign = TextAlign.Start,
                            )
                        },
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeResult Props",
        titleKey = resultApiSectionKey("props"),
        rows = listOf(
            resultApiRow("props", "status", "status", "NativeResultStatus", "Info", "结果状态：Info / Success / Warning / Error / Status403 / Status404 / Status418 / Status500。"),
            resultApiRow("props", "size", "size", "NativeResultSize", "Medium", "尺寸：Small / Medium / Large / Huge。"),
            resultApiRow("props", "title", "title", "String?", "null", "标题文本。"),
            resultApiRow("props", "description", "description", "String?", "null", "描述文本。"),
            resultApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层布局修饰符。"),
        ) + customizationApiRows("style", "NativeResultStyle", "NativeResultInteractions"),
    )

    DocApiSection(
        title = "Slots / Theme / Differences",
        titleKey = resultApiSectionKey("usage"),
        rows = listOf(
            resultApiRow("usage", "content", "content", "@Composable ColumnScope.() -> Unit", "null", "默认内容 slot，对应 Naive 的 default slot。"),
            resultApiRow("usage", "footer", "footer", "@Composable ColumnScope.() -> Unit", "null", "底部内容 slot，通常放置按钮。"),
            resultApiRow("usage", "icon", "icon", "@Composable () -> Unit", "null", "自定义图标区域；可以放任意 Compose 内容，不限于图标。"),
            resultApiRow("usage", "tokens", "NativeComponentThemeOverrides.result", "((NativeResultTokens) -> NativeResultTokens)?", "null", "可覆盖文本色、标题字号、图标色、图标尺寸和上下间距。"),
            resultApiRow("usage", "twemoji", "HTTP status artwork", "built-in SVG", "-", "403 / 404 / 418 / 500 只把组件需要的 twemoji SVG 复制进 nativeui，不依赖 nativeTwemoji 全量资源包。"),
            resultApiRow("usage", "dom", "DOM-only attrs", "-", "-", "Naive 的 class/style/theme-class 等 Web 能力不暴露同名参数；Compose 使用 modifier 和主题覆盖。"),
            resultApiRow("usage", "events", "Events", "-", "-", "Result 没有事件回调。"),
            resultApiRow("usage", "methods", "Methods", "-", "-", "Result 没有命令式方法或 controller。"),
        ),
    )
}

@Composable
private fun ResultStatusDemo(
    status: NativeResultStatus,
    title: String,
    description: String,
    button: String,
) {
    NativeResult(
        status = status,
        title = title,
        description = description,
        footer = {
            NativeButton(text = button) {}
        },
    )
}

private fun resultCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = resultDemoTitleKey(id),
    descriptionKey = resultDemoDescriptionKey(id),
    content = content,
)

private fun resultStatusCode(
    status: String,
    title: String,
    description: String,
    button: String,
): String = """
NativeResult(
    status = NativeResultStatus.$status,
    title = "$title",
    description = "$description",
    footer = {
        NativeButton(text = "$button") {}
    },
)
""".trimIndent()

private fun resultSizeCode(): String = """
NativeResult(
    status = NativeResultStatus.Status404,
    title = "大！大！啊",
    description = "这么大",
    size = NativeResultSize.Huge,
    footer = {
        NativeButton(text = "哦") {}
    },
)
""".trimIndent()

private fun resultCustomCode(): String = """
NativeResult(
    title = "如何成功",
    description = "写好报告，搞乱项目，增本降效，做大蛋糕",
    icon = {
        Text(
            text = "底层逻辑是打通信息屏障，创建行业新生态……",
            modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(),
        )
    },
)
""".trimIndent()
