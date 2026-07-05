package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.labmem.compose.nativeui.core.NativeDesktopLinks
import xyz.labmem.compose.nativeui.theme.NativeBreadcrumbTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeBreadcrumbEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * 面包屑子项的数据入口。
 *
 * `to` 对接 NativeUI 的 Compose 内存路由，适合应用内页面路径；`href` 只作为桌面外链兼容入口。
 * 如果同时设置 `content` 与 `text`，会优先渲染 `content`；如果同时设置 `separatorContent` 与
 * `separator`，会优先渲染 `separatorContent`。
 * @author ltty
 */
@Immutable
data class NativeBreadcrumbItemSpec(
    val text: String? = null,
    val separator: String? = null,
    val href: String? = null,
    val to: NativeRouteTarget? = null,
    val replace: Boolean = false,
    val clickable: Boolean = true,
    val showSeparator: Boolean = true,
    val onClick: (() -> Unit)? = null,
    val icon: (@Composable () -> Unit)? = null,
    val separatorContent: (@Composable () -> Unit)? = null,
    val content: (@Composable RowScope.() -> Unit)? = null,
)

/**
 * @author ltty
 */
class NativeBreadcrumbScope internal constructor() {
    internal val items = mutableListOf<NativeBreadcrumbItemSpec>()

    /**
     * 添加字符串面包屑项。需要路由跳转时优先使用 `to`，外部网页才使用 `href`。
     */
    fun item(
        text: String,
        separator: String? = null,
        href: String? = null,
        to: NativeRouteTarget? = null,
        replace: Boolean = false,
        clickable: Boolean = true,
        showSeparator: Boolean = true,
        onClick: (() -> Unit)? = null,
        icon: (@Composable () -> Unit)? = null,
        separatorContent: (@Composable () -> Unit)? = null,
    ) {
        items += NativeBreadcrumbItemSpec(
            text = text,
            separator = separator,
            href = href,
            to = to,
            replace = replace,
            clickable = clickable,
            showSeparator = showSeparator,
            onClick = onClick,
            icon = icon,
            separatorContent = separatorContent,
        )
    }

    /**
     * 添加自定义内容面包屑项，适合组合 Dropdown、图标文字或业务自己的路由链接内容。
     */
    fun item(
        separator: String? = null,
        href: String? = null,
        to: NativeRouteTarget? = null,
        replace: Boolean = false,
        clickable: Boolean = true,
        showSeparator: Boolean = true,
        onClick: (() -> Unit)? = null,
        icon: (@Composable () -> Unit)? = null,
        separatorContent: (@Composable () -> Unit)? = null,
        content: @Composable RowScope.() -> Unit,
    ) {
        items += NativeBreadcrumbItemSpec(
            separator = separator,
            href = href,
            to = to,
            replace = replace,
            clickable = clickable,
            showSeparator = showSeparator,
            onClick = onClick,
            icon = icon,
            separatorContent = separatorContent,
            content = content,
        )
    }
}

/**
 * 使用 DSL 声明面包屑项。
 *
 * DSL 本身不是 composable；需要读取 i18n、主题或状态时，先在外层 Composable 中取值，再传给 `item(...)`。
 */
@Composable
fun NativeBreadcrumb(
    modifier: Modifier = Modifier,
    separator: String = "/",
    content: NativeBreadcrumbScope.() -> Unit,
) {
    val scope = NativeBreadcrumbScope().apply(content)
    NativeBreadcrumb(
        items = scope.items,
        modifier = modifier,
        separator = separator,
    )
}

/**
 * 使用列表数据渲染面包屑。
 */
@Composable
fun NativeBreadcrumb(
    items: List<NativeBreadcrumbItemSpec>,
    modifier: Modifier = Modifier,
    separator: String = "/",
) {
    val tokens = NativeThemeDefaults.semantic.breadcrumb
    NativeBreadcrumbTextProvider(
        color = tokens.itemTextColor,
        style = TextStyle(
            color = tokens.itemTextColor,
            fontSize = tokens.fontSize,
            lineHeight = tokens.fontSize.nativeBreadcrumbLineHeight(tokens.itemLineHeightRatio),
        ),
    ) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            items.forEachIndexed { index, item ->
                NativeBreadcrumbItem(
                    item = item,
                    isLast = index == items.lastIndex,
                    defaultSeparator = separator,
                    tokens = tokens,
                )
            }
        }
    }
}

@Composable
private fun NativeBreadcrumbItem(
    item: NativeBreadcrumbItemSpec,
    isLast: Boolean,
    defaultSeparator: String,
    tokens: NativeBreadcrumbTokens,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeBreadcrumbLink(
            item = item,
            isLast = isLast,
            tokens = tokens,
        )
        if (item.showSeparator && !isLast) {
            NativeBreadcrumbSeparator(item = item, defaultSeparator = defaultSeparator, tokens = tokens)
        }
    }
}

@Composable
private fun NativeBreadcrumbLink(
    item: NativeBreadcrumbItemSpec,
    isLast: Boolean,
    tokens: NativeBreadcrumbTokens,
) {
    val router = LocalNativeRouter.current
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val routeActive = item.to?.let { target -> router?.isActive(target) == true } == true
    val active = isLast || routeActive
    val hasClickAction = item.onClick != null || item.href != null || item.to != null
    val clickableVisual = item.clickable && !isLast
    val textColor by animateColorAsState(
        targetValue = when {
            active -> tokens.itemTextColorActive
            pressed && clickableVisual -> tokens.itemTextColorPressed
            hovered && clickableVisual -> tokens.itemTextColorHover
            else -> tokens.itemTextColor
        },
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeBreadcrumbEasing),
        label = "nativeBreadcrumbItemColor",
    )
    val backgroundTarget = when {
        pressed && clickableVisual -> tokens.itemColorPressed
        hovered && clickableVisual -> tokens.itemColorHover
        else -> tokens.itemColorHover.copy(alpha = 0f)
    }
    val backgroundColor by animateColorAsState(
        targetValue = backgroundTarget,
        animationSpec = tween(NativeThemeDefaults.motion.durationMid, easing = NativeBreadcrumbEasing),
        label = "nativeBreadcrumbItemBackground",
    )
    val shape = RoundedCornerShape(tokens.itemBorderRadius)

    NativeBreadcrumbTextProvider(
        color = textColor,
        style = LocalTextStyle.current.copy(
            color = textColor,
            fontWeight = if (active) FontWeight(tokens.fontWeightActive) else LocalTextStyle.current.fontWeight,
        ),
    ) {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(backgroundColor, shape)
                .hoverable(interactionSource)
                .then(if (clickableVisual) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true)) else Modifier)
                .then(
                    if (hasClickAction) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) {
                            item.onClick?.invoke()
                            val to = item.to
                            val href = item.href
                            when {
                                // Compose Desktop 没有浏览器 location，应用内页面路径交给 NativeRouter。
                                to != null && router != null -> {
                                    if (item.replace) router.replace(to) else router.navigate(to)
                                }

                                // href 只用于外部链接或显式需要系统浏览器的场景。
                                href != null -> {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            NativeDesktopLinks.openExternalLink(href)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .padding(tokens.itemPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (item.icon != null) {
                Box(
                    modifier = Modifier.size(tokens.iconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    item.icon.invoke()
                }
            }
            when {
                item.content != null -> item.content.invoke(this)
                item.text != null -> Text(item.text)
            }
        }
    }
}

@Composable
private fun NativeBreadcrumbSeparator(
    item: NativeBreadcrumbItemSpec,
    defaultSeparator: String,
    tokens: NativeBreadcrumbTokens,
) {
    Box(
        modifier = Modifier.padding(horizontal = tokens.separatorMarginHorizontal),
        contentAlignment = Alignment.Center,
    ) {
        NativeBreadcrumbTextProvider(
            color = tokens.separatorColor,
            style = LocalTextStyle.current.copy(color = tokens.separatorColor),
        ) {
            if (item.separatorContent != null) {
                item.separatorContent.invoke()
            } else {
                Text(item.separator ?: defaultSeparator)
            }
        }
    }
}

@Composable
private fun NativeBreadcrumbTextProvider(
    color: Color,
    style: TextStyle,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides color) {
        ProvideTextStyle(LocalTextStyle.current.merge(style), content = content)
    }
}

private fun TextUnit.nativeBreadcrumbLineHeight(ratio: Float): TextUnit {
    return if (isSpecified) {
        (value * ratio.coerceAtLeast(1f)).sp
    } else {
        TextUnit.Unspecified
    }
}
