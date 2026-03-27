package xyz.labmme.nativeui.core

import androidx.compose.runtime.Immutable

@Immutable
data class NativeRule(
    val key: String,
    val title: String,
    val requirement: String,
    val example: String,
)

@Immutable
data class NativeRuleGroup(
    val title: String,
    val rules: List<NativeRule>,
)

object NativeComponentStandards {
    val uiRules = NativeRuleGroup(
        title = "UI 规则",
        rules = listOf(
            NativeRule(
                key = "ui-token",
                title = "语义取色",
                requirement = "组件内禁止硬编码业务颜色，统一从 NativeThemeDefaults.semantic 或 palette 取色。",
                example = "按钮状态色来自 semantic.button，输入框来自 semantic.input。",
            ),
            NativeRule(
                key = "ui-size",
                title = "尺寸分级",
                requirement = "可交互控件统一提供 Small / Medium / Large 三档尺寸。",
                example = "按钮高度由 NativeMetrics.heightSmall/Medium/Large 驱动。",
            ),
            NativeRule(
                key = "ui-state",
                title = "状态优先级",
                requirement = "状态优先级统一为 disabled > focused > status > hover > default。",
                example = "Input 边框在 focus 时必须覆盖 hover 状态。",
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
        ),
    )
}
