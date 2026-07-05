package xyz.labmem.compose.nativeui.core

import androidx.compose.runtime.Immutable

/**
 * @author ltty
 */
@Immutable
data class NativeRule(
    val key: String,
    val title: String,
    val requirement: String,
    val example: String,
)

/**
 * @author ltty
 */
@Immutable
data class NativeRuleGroup(
    val title: String,
    val rules: List<NativeRule>,
)

/**
 * @author ltty
 */
object NativeComponentStandards {
    val uiRules = NativeRuleGroup(
        title = "UI 规则",
        rules = listOf(
            NativeRule(
                key = "ui-token",
                title = "语义取色",
                requirement = "组件内禁止硬编码业务颜色，统一从 NativeThemeDefaults.semantic 或 palette 取色。",
                example = "按钮状态色来自 semantic.button；输入框来自 semantic.input。",
            ),
            NativeRule(
                key = "ui-size",
                title = "尺寸分级",
                requirement = "可交互控件统一提供 Tiny / Small / Medium / Large 四档尺寸；宽度优先内容自适应，必要时再提供固定宽度能力。",
                example = "按钮、输入框、选择器统一支持 Tiny/Small/Medium/Large，并保证文本不挤压。",
            ),
            NativeRule(
                key = "ui-state",
                title = "状态优先级",
                requirement = "状态优先级统一为：disabled > focused > status > hover > default。",
                example = "Input 边框在 focus 时必须覆盖 hover 状态。",
            ),
            NativeRule(
                key = "ui-feedback-complete",
                title = "反馈完整性",
                requirement = "所有可点击控件必须包含 hover、press、release、disabled 四态反馈；press 不应阻塞其他动画。",
                example = "按钮点击 loading 后，波纹与按压动画仍可顺滑结束。",
            ),
            NativeRule(
                key = "ui-contrast",
                title = "前景可读性",
                requirement = "当背景可动态变化（主题/状态/自定义色）时，文字与图标默认应基于背景亮度自动选择高对比前景色，同时保留显式覆盖能力。",
                example = "Switch 轨道在 railStyle 自定义背景色时，若未指定文字色，组件自动推导白字或深色字。",
            ),
            NativeRule(
                key = "ui-theme-parity",
                title = "明暗主题一致性",
                requirement = "同一组件在 Light / Dark 下的层级关系必须一致：边框可见、文本可读、类型色可辨，避免仅靠透明度硬调。",
                example = "Message 在浅色使用 #FFFFFF，在深色使用 #48484E，并保持类型边框可区分。",
            ),
            NativeRule(
                key = "ui-accessibility",
                title = "可访问与可操作",
                requirement = "键盘操作与鼠标操作语义一致；需要可聚焦的组件必须支持 Enter/Space/Esc 等关键按键路径。",
                example = "Dialog 支持可配置的 Esc 与遮罩关闭；Sider 触发器支持键盘切换。",
            ),
        ),
    )

    val motionRules = NativeRuleGroup(
        title = "动画规则",
        rules = listOf(
            NativeRule(
                key = "motion-duration",
                title = "时长统一",
                requirement = "动效时长统一来自 NativeThemeDefaults.motion，不在组件里写魔法数字。",
                example = "常规切换使用 durationMid，按压反馈使用 durationFast。",
            ),
            NativeRule(
                key = "motion-curve",
                title = "缓动统一",
                requirement = "基础交互动效统一使用 Naive 风格 cubic-bezier(0.4, 0, 0.2, 1)。",
                example = "Tabs 指示器、Dialog 入场、Message 进退场统一 easing。",
            ),
            NativeRule(
                key = "motion-exit",
                title = "退出后移除",
                requirement = "带退出动画的组件采用“先 Exiting 再移除节点”流程，避免瞬移。",
                example = "Message 先播放退出动画，再从队列移除。",
            ),
            NativeRule(
                key = "motion-floating-layer",
                title = "浮层不占位",
                requirement = "Popover/Tooltip 等悬浮反馈统一使用浮层渲染，不通过预留布局空间实现。",
                example = "Button 的 hover tag 使用 Popup 悬浮在按钮上方，不影响按钮排版。",
            ),
        ),
    )

    val apiRules = NativeRuleGroup(
        title = "API 规则",
        rules = listOf(
            NativeRule(
                key = "api-callback",
                title = "回调命名",
                requirement = "回调命名统一：点击 onClick、输入 onValueChange、切换 onSelectedChange。",
                example = "弹窗关闭回调统一使用 onDismissRequest。",
            ),
            NativeRule(
                key = "api-structure",
                title = "参数结构",
                requirement = "参数顺序统一：核心值 -> 行为开关 -> 外观 -> 回调 -> modifier。",
                example = "Input 先 value/onValueChange，再 status/disabled，最后 modifier。",
            ),
            NativeRule(
                key = "api-doc",
                title = "文档结构",
                requirement = "每个组件页面固定“组件示例 + API 参数表 + 事件表”。",
                example = "Message 页面同时展示基础类型、高级用法和完整 API。",
            ),
            NativeRule(
                key = "api-controller",
                title = "受控与命令式能力",
                requirement = "输入类与弹层类组件默认提供受控值（value + onValueChange）与可选控制器（focus/blur/clear/open/close 等）。",
                example = "Input 提供 NativeInputController；Select 提供 controller 操作弹层。",
            ),
            NativeRule(
                key = "api-extensible",
                title = "可扩展插槽",
                requirement = "组件必须预留核心插槽/渲染钩子（前后缀、图标、标题区、额外操作区），避免后续再破坏 API。",
                example = "Input 的 prefix/suffix，Dialog 的 actions 区，Notification 的 extra 区域。",
            ),
        ),
    )

    val demoRules = NativeRuleGroup(
        title = "Demo 规则",
        rules = listOf(
            NativeRule(
                key = "demo-official-order",
                title = "官方顺序",
                requirement = "组件示例顺序优先对齐 Naive UI 官方文档，保持学习路径一致。",
                example = "Grid 按 basic -> gap -> offset -> responsive -> responsive-item -> collapse ... 排列。",
            ),
            NativeRule(
                key = "demo-card-atom",
                title = "一例一卡",
                requirement = "每个用法单独成卡，卡片必须包含中文说明、可运行示例、可切换查看当前示例代码。",
                example = "按钮的尺寸、状态、预览态、加载态分为独立卡片。",
            ),
            NativeRule(
                key = "demo-cross-component",
                title = "互相使用",
                requirement = "每个组件页至少包含 1 个“跨组件协同”示例，且必须复用已实现基础组件（Button/Input/Tabs/Message 等）而非纯文本说明。",
                example = "Tabs 页面使用 Input 演示 show/show:lazy 的状态保留差异。",
            ),
            NativeRule(
                key = "demo-interactive",
                title = "交互可验证",
                requirement = "关键行为必须提供可操作控件用于验证，不允许只有静态截图式演示。",
                example = "Grid 的 collapsedRows、itemCount、layoutShiftDisabled 都能实时切换。",
            ),
        ),
    )

    val qualityRules = NativeRuleGroup(
        title = "交付验收规则",
        rules = listOf(
            NativeRule(
                key = "quality-compile",
                title = "编译通过",
                requirement = "每次组件迭代必须通过 compileKotlinDesktop；禁止提交不可运行状态。",
                example = "提交前执行 ./gradlew.bat compileKotlinDesktop --rerun-tasks --console plain。",
            ),
            NativeRule(
                key = "quality-regression",
                title = "回归检查",
                requirement = "新组件上线前需回归 Button/Input/Tabs/Message/Dialog 的核心交互，避免主题或动效回退。",
                example = "检查 hover、focus、loading、overlay、队列动画是否被影响。",
            ),
            NativeRule(
                key = "quality-consistency",
                title = "文档与签名一致",
                requirement = "API 表默认值、参数名、事件名必须与真实组件签名一致，禁止文档漂移。",
                example = "若参数重命名，组件页 API 表与示例代码需同一提交内更新。",
            ),
        ),
    )
}
