package xyz.labmem.nativeui.demo

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonTone
import xyz.labmem.nativeui.components.NativeDialog
import xyz.labmem.nativeui.components.NativeDialogMode
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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
        subtitle = "执行之前，请确认。",
    )


    DocSection(title = "组件实例", subtitle = "代码展示为当前卡片实际实现（省略 import）") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础确认",
                    description = "最基础的确认弹窗，展示 show、onConfirm、onCancel 的配合方式。",
                    code = { """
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
                            }
                        )
                    """.trimIndent() },
                ) {
                    DocDemoRow {
                        NativeButton(text = demoText("打开基础弹窗"), tone = NativeButtonTone.Primary) { basicOpen = true }
                        Text(
                            demoText("状态：{status}", mapOf("status" to status)),
                            color = NativeThemeDefaults.palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
                DocDemoCardSpec(
                    title = "自定义按钮文案",
                    description = "通过 confirmText 和 cancelText 让动作表达更明确。",
                    code = { """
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
                                status = "稍后发布"
                                customTextOpen = false
                            }
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开自定义文案"), tone = NativeButtonTone.Info) { customTextOpen = true }
                },
                DocDemoCardSpec(
                    title = "隐藏右上角关闭",
                    description = "设置 closable = false，适合需要明确选择结果的流程。",
                    code = { """
                        NativeDialog(
                            show = noCloseOpen,
                            title = "强确认弹窗",
                            content = "该弹窗隐藏了右上角关闭按钮。",
                            closable = false,
                            onConfirm = { noCloseOpen = false },
                            onCancel = { noCloseOpen = false }
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开不可右上角关闭"), tone = NativeButtonTone.Warning) { noCloseOpen = true }
                },
                DocDemoCardSpec(
                    title = "默认关闭策略",
                    description = "默认不会因 ESC 或遮罩点击而关闭，适合关键确认场景。",
                    code = { """
                        NativeDialog(
                            show = dismissOpen,
                            title = "默认行为",
                            content = "ESC 和遮罩点击默认不会关闭，请通过按钮或右上角关闭。",
                            onConfirm = { dismissOpen = false },
                            onCancel = { dismissOpen = false }
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开默认关闭策略")) { dismissOpen = true }
                },
                DocDemoCardSpec(
                    title = "允许 ESC 与遮罩关闭",
                    description = "开启 closeOnEsc 和 closeOnClickOutside 后，可恢复轻量关闭方式。",
                    code = { """
                        NativeDialog(
                            show = softCloseOpen,
                            title = "轻量关闭",
                            content = "现在可以通过 ESC 或点击遮罩关闭。",
                            closeOnEsc = true,
                            closeOnClickOutside = true,
                            onConfirm = { softCloseOpen = false },
                            onCancel = { softCloseOpen = false },
                            onDismissRequest = { softCloseOpen = false }
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开 ESC/遮罩可关闭示例")) { softCloseOpen = true }
                },
                DocDemoCardSpec(
                    title = "屏幕居中弹窗",
                    description = "设置 mode = ScreenCentered 后，以独立窗口方式居中显示。",
                    code = { """
                        NativeDialog(
                            show = screenCenterOpen,
                            mode = NativeDialogMode.ScreenCentered,
                            title = "屏幕居中",
                            content = "这是一个独立窗口模式。",
                            onConfirm = { screenCenterOpen = false },
                            onCancel = { screenCenterOpen = false }
                        )
                    """.trimIndent() },
                ) {
                    NativeButton(text = demoText("打开屏幕居中弹窗"), tone = NativeButtonTone.Success) { screenCenterOpen = true }
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeDialog API",
        rows = listOf(
            DocApiRow("show", "Boolean", "-", "是否显示弹窗"),
            DocApiRow("mode", "NativeDialogMode", "InWindow", "弹窗模式：主窗口内或屏幕居中"),
            DocApiRow("title", "String", "-", "弹窗标题"),
            DocApiRow("content", "String", "-", "弹窗正文"),
            DocApiRow("confirmText", "String?", "locale.dialogConfirmText", "确认按钮文案"),
            DocApiRow("cancelText", "String?", "locale.dialogCancelText", "取消按钮文案"),
            DocApiRow("closable", "Boolean?", "null", "显式值优先；null 时读取 Dialog 全局默认，最终默认 true"),
            DocApiRow("closeOnEsc", "Boolean?", "null", "显式值优先；null 时读取 Dialog 全局默认，最终默认 false"),
            DocApiRow("closeOnClickOutside", "Boolean?", "null", "显式值优先；null 时读取 Dialog 全局默认，最终默认 false"),
            DocApiRow("modifier", "Modifier", "Modifier", "面板修饰符"),
        ),
        eventRows = listOf(
            DocApiRow("onConfirm", "() -> Unit", "-", "确认回调"),
            DocApiRow("onCancel", "() -> Unit", "-", "取消回调"),
            DocApiRow("onDismissRequest", "(() -> Unit)?", "onCancel", "关闭请求回调"),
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
            status = "稍后发布"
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
