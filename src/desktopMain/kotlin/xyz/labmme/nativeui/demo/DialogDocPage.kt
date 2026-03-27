package xyz.labmme.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import xyz.labmme.nativeui.components.NativeButton
import xyz.labmme.nativeui.components.NativeButtonTone
import xyz.labmme.nativeui.components.NativeDialog
import xyz.labmme.nativeui.components.NativeDialogMode
import xyz.labmme.nativeui.components.NativeSection
import xyz.labmme.nativeui.theme.NativeThemeDefaults

@Composable
fun DialogPageAdvanced() {
    var status by remember { mutableStateOf("等待操作") }
    var basicOpen by remember { mutableStateOf(false) }
    var customTextOpen by remember { mutableStateOf(false) }
    var noCloseOpen by remember { mutableStateOf(false) }
    var dismissOpen by remember { mutableStateOf(false) }
    var softCloseOpen by remember { mutableStateOf(false) }
    var screenCenterOpen by remember { mutableStateOf(false) }

    DocPageHeader(
        title = "对话框 Dialog",
        subtitle = "执行关键操作前，请确认。",
    )

    DocIntroSection(
        summary = "Dialog 用于承载阻断式确认交互，适合删除、发布、覆盖等高风险操作。",
        notes = listOf(
            "默认不允许 ESC 和遮罩点击关闭，避免误触导致流程中断。",
            "通过 mode 可切换“主窗口内弹层”与“屏幕居中独立弹窗”两种方式。",
            "高风险流程建议保留右上角关闭开关与按钮文案双重确认。",
        ),
    )

    NativeSection(title = "演示", subtitle = "代码为当前卡片实现（省略 import）") {
        DocCardGrid(
            cards = listOf(
                DocDemoCardSpec(
                    title = "基础确认",
                    description = "展示 show、onConfirm、onCancel 的基础弹窗流程。",
                    code = """
                        NativeDialog(
                            show = basicOpen,
                            title = "删除确认",
                            content = "确定要删除这条记录吗？",
                            onConfirm = { basicOpen = false },
                            onCancel = { basicOpen = false }
                        )
                    """.trimIndent(),
                ) {
                    DocDemoRow {
                        NativeButton(text = "打开基础弹窗", tone = NativeButtonTone.Primary) { basicOpen = true }
                        Text("状态：$status", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
                    }
                },
                DocDemoCardSpec(
                    title = "自定义按钮文案",
                    description = "通过 confirmText / cancelText 让动作语义更明确。",
                    code = """
                        NativeDialog(
                            show = customTextOpen,
                            title = "发布确认",
                            content = "是否立即发布当前版本？",
                            confirmText = "立即发布",
                            cancelText = "稍后再说",
                            onConfirm = { customTextOpen = false },
                            onCancel = { customTextOpen = false }
                        )
                    """.trimIndent(),
                ) {
                    NativeButton(text = "打开自定义文案", tone = NativeButtonTone.Info) { customTextOpen = true }
                },
                DocDemoCardSpec(
                    title = "不可右上角关闭",
                    description = "设置 closable = false，适合强确认流程。",
                    code = """
                        NativeDialog(
                            show = noCloseOpen,
                            title = "强确认弹窗",
                            content = "该弹窗隐藏右上角关闭按钮。",
                            closable = false,
                            onConfirm = { noCloseOpen = false },
                            onCancel = { noCloseOpen = false }
                        )
                    """.trimIndent(),
                ) {
                    NativeButton(text = "打开不可右上角关闭", tone = NativeButtonTone.Warning) { noCloseOpen = true }
                },
                DocDemoCardSpec(
                    title = "默认阻止 ESC/遮罩关闭",
                    description = "不传关闭控制参数时，ESC 与遮罩点击不会触发关闭。",
                    code = """
                        NativeDialog(
                            show = dismissOpen,
                            title = "默认行为",
                            content = "ESC 和遮罩点击默认不会关闭。",
                            onConfirm = { dismissOpen = false },
                            onCancel = { dismissOpen = false }
                        )
                    """.trimIndent(),
                ) {
                    NativeButton(text = "打开默认关闭策略") { dismissOpen = true }
                },
                DocDemoCardSpec(
                    title = "允许 ESC + 遮罩关闭",
                    description = "开启 closeOnEsc 与 closeOnClickOutside，即可恢复轻量关闭方式。",
                    code = """
                        NativeDialog(
                            show = softCloseOpen,
                            title = "轻量关闭",
                            content = "允许 ESC 与遮罩点击关闭。",
                            closeOnEsc = true,
                            closeOnClickOutside = true,
                            onConfirm = { softCloseOpen = false },
                            onCancel = { softCloseOpen = false },
                            onDismissRequest = { softCloseOpen = false }
                        )
                    """.trimIndent(),
                ) {
                    NativeButton(text = "打开 ESC/遮罩可关闭示例") { softCloseOpen = true }
                },
                DocDemoCardSpec(
                    title = "屏幕居中弹窗",
                    description = "设置 mode = ScreenCentered，弹窗将作为独立窗口居中展示。",
                    code = """
                        NativeDialog(
                            show = screenCenterOpen,
                            mode = NativeDialogMode.ScreenCentered,
                            title = "屏幕居中",
                            content = "这是一个独立窗口模式。",
                            onConfirm = { screenCenterOpen = false },
                            onCancel = { screenCenterOpen = false }
                        )
                    """.trimIndent(),
                ) {
                    NativeButton(text = "打开屏幕居中弹窗", tone = NativeButtonTone.Success) { screenCenterOpen = true }
                },
            ),
        )
    }

    DocApiSection(
        title = "NativeDialog API",
        rows = listOf(
            DocApiRow("show", "Boolean", "-", "显示状态"),
            DocApiRow("mode", "NativeDialogMode", "InWindow", "弹窗模式：主窗口内或屏幕居中"),
            DocApiRow("title", "String", "-", "标题"),
            DocApiRow("content", "String", "-", "内容"),
            DocApiRow("confirmText", "String", "\"确定\"", "确认按钮文案"),
            DocApiRow("cancelText", "String", "\"取消\"", "取消按钮文案"),
            DocApiRow("closable", "Boolean", "true", "是否展示右上角关闭按钮"),
            DocApiRow("closeOnEsc", "Boolean", "false", "是否允许按 ESC 关闭"),
            DocApiRow("closeOnClickOutside", "Boolean", "false", "是否允许点击遮罩关闭"),
            DocApiRow("modifier", "Modifier", "Modifier", "面板布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onConfirm", "() -> Unit", "-", "确认回调"),
            DocApiRow("onCancel", "() -> Unit", "-", "取消回调"),
            DocApiRow("onDismissRequest", "(() -> Unit)?", "onCancel", "关闭请求回调"),
        ),
    )

    DocSummarySection(
        summary = "Dialog 页面聚焦确认类交互，覆盖关闭策略、文案定制与两种弹窗模式。",
        highlights = listOf(
            "默认关闭策略偏安全，避免 ESC/遮罩误关闭关键流程。",
            "支持主窗口内弹层与屏幕居中独立窗口两种使用方式。",
            "示例代码展示了 show、onConfirm、onCancel、onDismissRequest 的完整配合。",
        ),
    )

    NativeDialog(
        show = basicOpen,
        title = "删除确认",
        content = "确定要删除这条记录吗？",
        onConfirm = {
            status = "已确认"
            basicOpen = false
        },
        onCancel = {
            status = "已取消"
            basicOpen = false
        },
        onDismissRequest = {
            status = "已关闭"
            basicOpen = false
        },
    )

    NativeDialog(
        show = customTextOpen,
        title = "发布确认",
        content = "是否立即发布当前版本？",
        confirmText = "立即发布",
        cancelText = "稍后再说",
        onConfirm = {
            status = "已发布"
            customTextOpen = false
        },
        onCancel = {
            status = "延后发布"
            customTextOpen = false
        },
        onDismissRequest = {
            status = "已关闭"
            customTextOpen = false
        },
    )

    NativeDialog(
        show = noCloseOpen,
        title = "强确认弹窗",
        content = "该弹窗隐藏了右上角关闭按钮。",
        closable = false,
        onConfirm = {
            status = "已确认"
            noCloseOpen = false
        },
        onCancel = {
            status = "已取消"
            noCloseOpen = false
        },
        onDismissRequest = {
            status = "已关闭"
            noCloseOpen = false
        },
    )

    NativeDialog(
        show = dismissOpen,
        title = "默认行为",
        content = "ESC 和遮罩点击默认不会关闭，请点击按钮或右上角关闭。",
        onConfirm = {
            status = "已确认"
            dismissOpen = false
        },
        onCancel = {
            status = "已取消"
            dismissOpen = false
        },
        onDismissRequest = {
            status = "已关闭"
            dismissOpen = false
        },
    )

    NativeDialog(
        show = softCloseOpen,
        title = "轻量关闭",
        content = "现在可以通过 ESC 或点击遮罩关闭。",
        closeOnEsc = true,
        closeOnClickOutside = true,
        onConfirm = {
            status = "已确认"
            softCloseOpen = false
        },
        onCancel = {
            status = "已取消"
            softCloseOpen = false
        },
        onDismissRequest = {
            status = "ESC/遮罩关闭"
            softCloseOpen = false
        },
    )

    NativeDialog(
        show = screenCenterOpen,
        mode = NativeDialogMode.ScreenCentered,
        title = "屏幕居中",
        content = "这是一个独立窗口模式，适合全局确认场景。",
        onConfirm = {
            status = "已确认（屏幕居中）"
            screenCenterOpen = false
        },
        onCancel = {
            status = "已取消（屏幕居中）"
            screenCenterOpen = false
        },
        onDismissRequest = {
            status = "已关闭（屏幕居中）"
            screenCenterOpen = false
        },
    )
}
