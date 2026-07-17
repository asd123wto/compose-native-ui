package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.demo.generated.resources.*
import xyz.labmem.compose.nativeui.theme.*

private fun carouselDemoTitleKey(id: String): String = "demo.carousel.demos.$id.title"

private fun carouselDemoDescriptionKey(id: String): String = "demo.carousel.demos.$id.description"

private fun carouselApiSectionKey(id: String): String = "demo.carousel.apiSections.$id"

private fun carouselApiRow(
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
    descriptionKey = "demo.carousel.api.$section.$key",
)

@Composable
private fun carouselMessage(
    key: String,
    fallback: String,
    args: Map<String, Any?> = emptyMap(),
): String {
    return NativeThemeDefaults.locale.demoMessage(key = key, args = args, fallback = fallback)
}

@Composable
fun CarouselPageAdvanced() {
    DocPageHeader(
        title = carouselMessage("demo.carousel.title", "轮播图 Carousel"),
        subtitle = carouselMessage("demo.carousel.subtitle", "一般用来播放一些好消息。"),
    )

    DocSection(title = carouselMessage("demo.carousel.section.demos", "演示")) {
        DocCardGrid {
            listOf(
                carouselCard("basic", "基础", "最简单的轮播图，使用 item(...) 添加每一页。", carouselBasicCode()) { CarouselBasicDemo() },
                carouselCard("arrow", "箭头", "设定 showArrow 来显示箭头。", carouselArrowCode()) { CarouselArrowDemo() },
                carouselCard("autoplay", "自动播放", "autoplay 会在鼠标悬浮和拖拽期间暂停，并保证间隔不短于过渡时长。", carouselAutoplayCode()) { CarouselAutoplayDemo() },
                carouselCard("dots", "指示点", "可以调整指示点样式、位置和方向。", carouselDotsCode()) { CarouselDotsDemo() },
                carouselCard("vertical", "垂直", "direction = Vertical 后，滑动方向和控制点方向都会变为竖向。", carouselVerticalCode()) { CarouselVerticalDemo() },
                carouselCard("spaceBetween", "相邻间距", "spaceBetween 设置 slide 之间的间距，可搭配拖拽或多页显示。", carouselSpaceBetweenCode()) { CarouselSpaceBetweenDemo() },
                carouselCard("slidesPerView", "每屏显示数量", "自定义每屏显示数量时 loop 按 Naive 语义禁用，拖拽会按实际 slide 几何落到最近页面。", carouselSlidesPerViewCode()) { CarouselSlidesPerViewDemo() },
                carouselCard("slidesPerViewAuto", "自动每屏显示数量", "使用 item 的 widthFraction 来模拟 Naive 的 slides-per-view=\"auto\"。", carouselSlidesPerViewAutoCode()) { CarouselSlidesPerViewAutoDemo() },
                carouselCard("centered", "居中", "centeredSlides 会将当前 slide 居中显示。", carouselCenteredCode()) { CarouselCenteredDemo() },
                carouselCard("effect", "过渡效果", "支持 slide、fade、card 和 custom 近似效果。", carouselEffectCode()) { CarouselEffectDemo() },
                carouselCard("transitionName", "自定义过渡效果", "Compose 侧使用 effect = Custom 和 transitionDurationMillis 表达常见过渡。", carouselTransitionNameCode()) { CarouselTransitionNameDemo() },
                carouselCard("hover", "鼠标经过指示点切换轮播图", "trigger = Hover 时鼠标经过指示点会切换；Android 和纯触屏 Web 自动按 Click 处理。", carouselHoverCode()) { CarouselHoverDemo() },
                carouselCard("keyboard", "按键控制", "keyboard 开启后，焦点在 Dots 上时只响应当前主轴方向键与 PageUp/PageDown。", carouselKeyboardCode()) { CarouselKeyboardDemo() },
                carouselCard("mousewheel", "鼠标滚轮控制", "mousewheel 会在轮播区域内消费滚轮事件并切换页面。", carouselMousewheelCode()) { CarouselMousewheelDemo() },
                carouselCard("simulateDrag", "模拟拖拽", "touchable 默认启用触摸/触控笔拖拽；draggable 额外启用鼠标拖拽，垂直页面滚动不会被横向轮播误吞。", carouselSimulateDragCode()) { CarouselSimulateDragDemo() },
                carouselCard("customArrowAndDots", "自定义箭头以及控制点", "通过 arrow 与 dots slot 接管箭头和指示点渲染。", carouselCustomArrowAndDotsCode()) { CarouselCustomArrowAndDotsDemo() },
                carouselCard("customCard", "自定义卡片效果", "使用 prevSlideScale 和 nextSlideScale 调整前后卡片。", carouselCustomCardCode()) { CarouselCustomCardDemo() },
                carouselCard("customDots", "自定义指示点", "dots slot 可以读取 currentIndex 和 total 渲染任意指示器。", carouselCustomDotsCode()) { CarouselCustomDotsDemo() },
                carouselCard("controller", "受控状态与控制器", "currentIndex 由调用方持有；controller.to 会 clamp，prev/next 只在有效单页 Slide loop 中循环。", carouselControllerCode()) { CarouselControllerDemo() },
                carouselCard("theme", "主题覆盖", "通过 NativeComponentThemeOverrides.carousel 覆盖箭头和指示点。", carouselThemeCode()) { CarouselThemeDemo() },
            )
        }
    }

    DocApiSection(
        title = "NativeCarousel Props",
        titleKey = carouselApiSectionKey("props"),
        rows = listOf(
            carouselApiRow("props", "defaultIndex", "defaultIndex", "Int", "0", "默认显示页。"),
            carouselApiRow("props", "currentIndex", "currentIndex", "Int?", "null", "受控当前页；为 null 时使用内部状态。"),
            carouselApiRow("props", "showArrow", "showArrow", "Boolean", "false", "是否显示箭头按钮。"),
            carouselApiRow("props", "dotType", "dotType", "NativeCarouselDotType", "Dot", "指示点样式：Dot / Line。"),
            carouselApiRow("props", "dotPlacement", "dotPlacement", "NativeCarouselDotPlacement", "Bottom", "指示点位置：Top / Bottom / Left / Right。"),
            carouselApiRow("props", "slidesPerView", "slidesPerView", "Float?", "1f", "每屏显示数量，支持小数；有限数值至少按 1 处理，null 时按 item 主轴尺寸自动布局。"),
            carouselApiRow("props", "spaceBetween", "spaceBetween", "Dp", "0.dp", "slide 之间的间距。"),
            carouselApiRow("props", "centeredSlides", "centeredSlides", "Boolean", "false", "是否居中显示当前页。"),
            carouselApiRow("props", "direction", "direction", "NativeCarouselDirection", "Horizontal", "显示方向：Horizontal / Vertical。"),
            carouselApiRow("props", "autoplay", "autoplay", "Boolean", "false", "是否自动播放。"),
            carouselApiRow("props", "intervalMillis", "intervalMillis", "Long", "5_000L", "自动播放间隔毫秒；实际延迟至少为 16ms 且不短于 transitionDurationMillis。"),
            carouselApiRow("props", "loop", "loop", "Boolean", "true", "是否循环播放；只在 Slide、slidesPerView=1、非 centeredSlides 时生效。"),
            carouselApiRow("props", "effect", "effect", "NativeCarouselEffect", "Slide", "切换效果：Slide / Fade / Card / Custom。"),
            carouselApiRow("props", "showDots", "showDots", "Boolean", "true", "是否展示指示点。"),
            carouselApiRow("props", "trigger", "trigger", "NativeCarouselTrigger", "Click", "指示点触发方式：Click / Hover；不支持鼠标悬浮的平台把 Hover 解析为 Click。"),
            carouselApiRow("props", "transitionDurationMillis", "transitionDurationMillis", "Int", "300", "过渡动画时长，对应 Naive transition-style.transitionDuration。"),
            carouselApiRow("props", "draggable", "draggable", "Boolean", "false", "是否通过鼠标拖拽切换。"),
            carouselApiRow("props", "touchable", "touchable", "Boolean", "true", "是否允许触摸或触控笔拖拽；Android 与触屏 Web 默认可滑动，鼠标仍由 draggable 单独控制。"),
            carouselApiRow("props", "mousewheel", "mousewheel", "Boolean", "false", "是否通过鼠标滚轮切换；桌面端按 Compose 滚轮 delta 做了更灵敏的阈值。"),
            carouselApiRow("props", "keyboard", "keyboard", "Boolean", "false", "是否在 dots 获得焦点时响应主轴方向键与 PageUp/PageDown；交叉轴方向键不消费。"),
            carouselApiRow("props", "prevSlideScale", "prevSlideScale", "Float", "0.82f", "card 效果中上一张 slide 的缩放。"),
            carouselApiRow("props", "nextSlideScale", "nextSlideScale", "Float", "0.82f", "card 效果中下一张 slide 的缩放。"),
            carouselApiRow("props", "controller", "controller", "NativeCarouselController", "rememberNativeCarouselController()", "命令式控制器。"),
            carouselApiRow("props", "style", "style", "NativeCarouselStyle", "NativeCarouselStyle()", "按 root、slides、slide、dots、dot、arrows、previous、next 公开 part 解析局部 Modifier。"),
            carouselApiRow("props", "interactions", "interactions", "NativeCarouselInteractions", "NativeCarouselInteractions()", "按 slide key/index 为轮播页、指示点和箭头解析语义交互；内置切换先执行。"),
            carouselApiRow("props", "modifier", "modifier", "Modifier", "Modifier", "外层容器修饰符；通常需要设置高度。"),
        ),
        eventRows = listOf(
            carouselApiRow("events", "onUpdateCurrentIndex", "onUpdateCurrentIndex", "(Int, Int) -> Unit", "null", "当前页变化时回调，参数为新页和旧页，对应 on-update:current-index。"),
        ),
    )

    DocApiSection(
        title = "Slots / Controller / Theme / Differences",
        titleKey = carouselApiSectionKey("usage"),
        rows = listOf(
            carouselApiRow("usage", "content", "content", "NativeCarouselDslScope.() -> Unit", "-", "默认内容；用 item(key=...) 添加 slide。动态插入或重排时稳定 key 会保留 slot 内 remember 状态。"),
            carouselApiRow("usage", "itemSizing", "item(widthFraction / heightFraction)", "Float?", "null", "单个 slide 的主轴尺寸比例；常用于 slidesPerView = null 的自动尺寸。"),
            carouselApiRow("usage", "arrow", "arrow", "BoxScope.(NativeCarouselState) -> Unit", "null", "自定义箭头 slot。"),
            carouselApiRow("usage", "dots", "dots", "BoxScope.(NativeCarouselState) -> Unit", "null", "自定义指示点 slot。"),
            carouselApiRow("usage", "itemScope", "NativeCarouselItemScope", "scope", "-", "slide 内容可读取 index / isPrev / isNext / isActive。"),
            carouselApiRow("usage", "controllerTo", "controller.to(index)", "(Int) -> Unit", "-", "滑动至某一页并 clamp 到有效范围，对应 Naive CarouselInst.to；不会因为 loop 包装越界 index。"),
            carouselApiRow("usage", "controllerPrevNext", "controller.prev / next", "() -> Unit", "-", "滑动至前一页或后一页；只有有效单页 Slide loop 会在边界循环。"),
            carouselApiRow("usage", "controllerGetCurrentIndex", "controller.getCurrentIndex", "() -> Int", "-", "获取当前页，对应 Naive CarouselInst.getCurrentIndex。"),
            carouselApiRow("usage", "tokens", "NativeComponentThemeOverrides.carousel", "((NativeCarouselTokens) -> NativeCarouselTokens)?", "null", "可覆盖 dot、line dot、arrow 的颜色、尺寸和圆角。"),
            carouselApiRow("usage", "transitionStyle", "transition-style", "-", "-", "Naive 的 transition-style 映射为 transitionDurationMillis；时间曲线使用组件内置 easing。"),
            carouselApiRow("usage", "transitionProps", "transition-props", "-", "-", "Naive 的 Vue TransitionProps 不暴露同名参数；Compose 使用 effect = Custom 与内容 modifier 组合。"),
            carouselApiRow("usage", "cssStyle", "prev-slide-style / next-slide-style", "-", "-", "Naive 接受 CSS 字符串；Compose 侧用 prevSlideScale / nextSlideScale 和 slide 内容 modifier 表达。"),
            carouselApiRow("usage", "auto", "slides-per-view=\"auto\"", "Float?", "null", "Compose 侧用 slidesPerView = null 加 item widthFraction / heightFraction 表达自动宽度。"),
            carouselApiRow("usage", "pointerTypes", "pointer input", "PointerType", "-", "Touchable 处理 Touch/Stylus/Eraser，draggable 处理 Mouse；主轴先通过 slop，交叉轴滚动继续交给外层容器。"),
            carouselApiRow("usage", "rtl", "RTL", "LayoutDirection", "-", "水平 slide 使用逻辑 start/end 坐标；RTL 下拖拽主轴与箭头方向会同步镜像。"),
            carouselApiRow("usage", "loopModel", "loop duplicate slides", "-", "-", "Naive slide 循环通过 DOM 副本实现；Compose 使用视觉循环坐标模拟单页 Slide 连续循环，其他模式按非循环处理。"),
            carouselApiRow("usage", "animationPerformance", "animation", "State<Float>", "-", "index、alpha、scale 和 card offset 在 layout/graphicsLayer 阶段读取，过渡帧不会重组整棵 slide 内容。"),
            carouselApiRow("usage", "compositionCost", "performance", "-", "-", "Carousel 会组合全部 slide；超大或重内容集合应限制数量，并在 item 内延迟加载昂贵资源。"),
        ),
    )
}

private fun carouselCard(
    id: String,
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(
    title = title,
    description = description,
    code = { code },
    titleKey = carouselDemoTitleKey(id),
    descriptionKey = carouselDemoDescriptionKey(id),
    content = content,
)

@Composable
private fun CarouselBasicDemo() {
    DemoCarouselFrame {
        NativeCarousel(modifier = Modifier.fillMaxSize()) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselArrowDemo() {
    DemoCarouselFrame {
        NativeCarousel(modifier = Modifier.fillMaxSize(), showArrow = true) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselAutoplayDemo() {
    DemoCarouselFrame {
        NativeCarousel(modifier = Modifier.fillMaxSize(), autoplay = true, intervalMillis = 1800L) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselDotsDemo() {
    var dotType by remember { mutableStateOf(NativeCarouselDotType.Dot) }
    var placement by remember { mutableStateOf(NativeCarouselDotPlacement.Bottom) }
    var direction by remember { mutableStateOf(NativeCarouselDirection.Horizontal) }
    var showArrow by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButtonGroup {
            NativeButton(text = "dot", type = if (dotType == NativeCarouselDotType.Dot) NativeButtonType.Primary else NativeButtonType.Default) {
                dotType = NativeCarouselDotType.Dot
            }
            NativeButton(text = "line", type = if (dotType == NativeCarouselDotType.Line) NativeButtonType.Primary else NativeButtonType.Default) {
                dotType = NativeCarouselDotType.Line
            }
        }
        NativeButtonGroup {
            NativeCarouselDotPlacement.entries.forEach { option ->
                NativeButton(text = option.name.lowercase(), type = if (placement == option) NativeButtonType.Primary else NativeButtonType.Default) {
                    placement = option
                }
            }
        }
        NativeButtonGroup {
            NativeCarouselDirection.entries.forEach { option ->
                NativeButton(text = option.name.lowercase(), type = if (direction == option) NativeButtonType.Primary else NativeButtonType.Default) {
                    direction = option
                }
            }
        }
        NativeSpace(align = xyz.labmem.compose.nativeui.components.NativeSpaceAlign.Center) {
            NativeSwitch(value = showArrow, onValueChange = { showArrow = it == true })
            Text(
                text = if (showArrow) {
                    carouselMessage("demo.carousel.samples.showArrow", "显示箭头")
                } else {
                    carouselMessage("demo.carousel.samples.noArrow", "隐藏箭头")
                },
                color = NativeThemeDefaults.palette.textMuted,
                fontSize = 13.sp,
            )
        }
        DemoCarouselFrame {
            NativeCarousel(
                modifier = Modifier.fillMaxSize(),
                direction = direction,
                dotPlacement = placement,
                dotType = dotType,
                showArrow = showArrow,
            ) {
                carouselImages().forEachIndexed { index, image ->
                    item(key = index) { CarouselImage(image) }
                }
            }
        }
    }
}

@Composable
private fun CarouselVerticalDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            direction = NativeCarouselDirection.Vertical,
            dotPlacement = NativeCarouselDotPlacement.Right,
            showArrow = true,
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselSpaceBetweenDemo() {
    DemoCarouselFrame {
        NativeCarousel(modifier = Modifier.fillMaxSize(), spaceBetween = 20.dp, draggable = true) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselSlidesPerViewDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            slidesPerView = 3f,
            spaceBetween = 20.dp,
            loop = false,
            draggable = true,
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselSlidesPerViewAutoDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            slidesPerView = null,
            spaceBetween = 20.dp,
            loop = false,
            draggable = true,
        ) {
            listOf(0.60f, 0.20f, 0.40f, 0.10f).forEachIndexed { index, fraction ->
                item(key = index, widthFraction = fraction) { CarouselImage(carouselImages()[index]) }
            }
        }
    }
}

@Composable
private fun CarouselCenteredDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            slidesPerView = null,
            centeredSlides = true,
            spaceBetween = 30.dp,
            loop = false,
            draggable = true,
        ) {
            listOf(0.30f, 0.20f, 0.30f, 0.40f).forEachIndexed { index, fraction ->
                item(key = index, widthFraction = fraction) { CarouselImage(carouselImages()[index]) }
            }
        }
    }
}

@Composable
private fun CarouselEffectDemo() {
    var effect by remember { mutableStateOf(NativeCarouselEffect.Slide) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButtonGroup {
            listOf(NativeCarouselEffect.Slide, NativeCarouselEffect.Fade, NativeCarouselEffect.Card).forEach { option ->
                NativeButton(text = option.name.lowercase(), type = if (effect == option) NativeButtonType.Primary else NativeButtonType.Default) {
                    effect = option
                }
            }
        }
        DemoCarouselFrame {
            NativeCarousel(
                modifier = Modifier.fillMaxSize(),
                effect = effect,
                centeredSlides = effect == NativeCarouselEffect.Card,
                slidesPerView = if (effect == NativeCarouselEffect.Card) null else 1f,
                draggable = true,
            ) {
                carouselImages().forEachIndexed { index, image ->
                    item(key = index, widthFraction = if (effect == NativeCarouselEffect.Card) 0.60f else 1f) {
                        CarouselImage(image)
                    }
                }
            }
        }
    }
}

@Composable
private fun CarouselTransitionNameDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            effect = NativeCarouselEffect.Custom,
            showArrow = true,
            transitionDurationMillis = 300,
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselHoverDemo() {
    DemoCarouselFrame {
        NativeCarousel(modifier = Modifier.fillMaxSize(), trigger = NativeCarouselTrigger.Hover) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselKeyboardDemo() {
    var direction by remember { mutableStateOf(NativeCarouselDirection.Horizontal) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeButtonGroup {
            NativeCarouselDirection.entries.forEach { option ->
                NativeButton(text = option.name.lowercase(), type = if (direction == option) NativeButtonType.Primary else NativeButtonType.Default) {
                    direction = option
                }
            }
        }
        DemoCarouselFrame {
            NativeCarousel(
                modifier = Modifier.fillMaxSize(),
                keyboard = true,
                direction = direction,
                dotPlacement = if (direction == NativeCarouselDirection.Vertical) NativeCarouselDotPlacement.Right else NativeCarouselDotPlacement.Bottom,
            ) {
                carouselImages().forEachIndexed { index, image ->
                    item(key = index) { CarouselImage(image) }
                }
            }
        }
    }
}

@Composable
private fun CarouselMousewheelDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            direction = NativeCarouselDirection.Vertical,
            dotPlacement = NativeCarouselDotPlacement.Right,
            mousewheel = true,
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselSimulateDragDemo() {
    DemoCarouselFrame {
        NativeCarousel(modifier = Modifier.fillMaxSize(), draggable = true) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselCustomArrowAndDotsDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            autoplay = true,
            intervalMillis = 1800L,
            showArrow = true,
            arrow = { state -> CustomCarouselArrows(state) },
            dots = { state -> CustomCarouselDots(state) },
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselCustomCardDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            effect = NativeCarouselEffect.Card,
            slidesPerView = null,
            showDots = false,
            prevSlideScale = 0.74f,
            nextSlideScale = 0.74f,
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index, widthFraction = 0.60f) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselCustomDotsDemo() {
    DemoCarouselFrame {
        NativeCarousel(
            modifier = Modifier.fillMaxSize(),
            autoplay = true,
            intervalMillis = 1800L,
            dots = { state ->
                Text(
                    text = "${state.currentIndex + 1} / ${state.total}",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-7).dp)
                        .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            },
        ) {
            carouselImages().forEachIndexed { index, image ->
                item(key = index) { CarouselImage(image) }
            }
        }
    }
}

@Composable
private fun CarouselControllerDemo() {
    val controller = rememberNativeCarouselController()
    var currentIndex by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NativeButton(
                text = carouselMessage("demo.carousel.samples.previous", "上一页"),
                onClick = controller::prev,
            )
            NativeButton(
                text = carouselMessage("demo.carousel.samples.next", "下一页"),
                onClick = controller::next,
            )
            NativeButton(
                text = carouselMessage("demo.carousel.samples.toThird", "跳到第 3 页"),
                onClick = { controller.to(2) },
            )
        }
        Text(
            text = carouselMessage(
                "demo.carousel.samples.current",
                "当前页：{index}",
                args = mapOf("index" to currentIndex + 1),
            ),
            color = NativeThemeDefaults.palette.textMuted,
            fontSize = 13.sp,
        )
        DemoCarouselFrame {
            NativeCarousel(
                modifier = Modifier.fillMaxSize(),
                currentIndex = currentIndex,
                onUpdateCurrentIndex = { next, _ -> currentIndex = next },
                controller = controller,
                loop = false,
                showArrow = true,
            ) {
                carouselImages().forEachIndexed { index, image ->
                    item(key = "controller-$index") { CarouselImage(image) }
                }
            }
        }
    }
}

@Composable
private fun CarouselThemeDemo() {
    NativeConfigProvider(
        config = NativeConfig(
            themeOverrides = NativeThemeOverrides(
                componentThemeOverrides = NativeComponentThemeOverrides(
                    carousel = { tokens ->
                        tokens.copy(
                            dotColorActive = Color(0xFFFFD166),
                            dotColorFocus = Color(0xFFFFD166).copy(alpha = 0.72f),
                            arrowBackground = Color(0xFF073B4C).copy(alpha = 0.74f),
                            arrowBackgroundHover = Color(0xFF118AB2).copy(alpha = 0.86f),
                        )
                    },
                ),
            ),
        ),
    ) {
        DemoCarouselFrame {
            NativeCarousel(modifier = Modifier.fillMaxSize(), showArrow = true, dotType = NativeCarouselDotType.Line) {
                carouselImages().forEachIndexed { index, image ->
                    item(key = index) { CarouselImage(image) }
                }
            }
        }
    }
}

@Composable
private fun DemoCarouselFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(3.dp)),
        content = content,
    )
}

@Composable
private fun CarouselImage(resource: DrawableResource) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun BoxScope.CustomCarouselArrows(state: NativeCarouselState) {
    Row(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 10.dp, bottom = 25.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CustomArrowButton(text = "‹", onClick = state::prev)
        CustomArrowButton(text = "›", onClick = state::next)
    }
}

@Composable
private fun CustomArrowButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = Color.White, fontSize = 20.sp)
    }
}

@Composable
private fun BoxScope.CustomCarouselDots(state: NativeCarouselState) {
    Row(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 20.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(state.total) { index ->
            Box(
                modifier = Modifier
                    .height(4.dp)
                    .width(if (index == state.currentIndex) 40.dp else 12.dp)
                    .background(
                        color = Color.White.copy(alpha = if (index == state.currentIndex) 1f else 0.4f),
                        shape = RoundedCornerShape(4.dp),
                    )
                    .clickable { state.to(index) },
            )
        }
    }
}

private fun carouselImages(): List<DrawableResource> = listOf(
    Res.drawable.carousel_1,
    Res.drawable.carousel_2,
    Res.drawable.carousel_3,
    Res.drawable.carousel_4,
)

private fun carouselBasicCode(): String = """
NativeCarousel(modifier = Modifier.fillMaxWidth().height(240.dp)) {
    images.forEachIndexed { index, image ->
        item(key = index) {
            Image(
                painter = painterResource(image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
""".trimIndent()

private fun carouselArrowCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    showArrow = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselAutoplayCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    autoplay = true,
    intervalMillis = 1800L,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselDotsCode(): String = """
var dotType by remember { mutableStateOf(NativeCarouselDotType.Dot) }
var placement by remember { mutableStateOf(NativeCarouselDotPlacement.Bottom) }
var direction by remember { mutableStateOf(NativeCarouselDirection.Horizontal) }
var showArrow by remember { mutableStateOf(false) }

NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    direction = direction,
    dotPlacement = placement,
    dotType = dotType,
    showArrow = showArrow,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselVerticalCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    direction = NativeCarouselDirection.Vertical,
    dotPlacement = NativeCarouselDotPlacement.Right,
    showArrow = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselSpaceBetweenCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    spaceBetween = 20.dp,
    draggable = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselSlidesPerViewCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    slidesPerView = 3f,
    spaceBetween = 20.dp,
    loop = false,
    draggable = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselSlidesPerViewAutoCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    slidesPerView = null,
    spaceBetween = 20.dp,
    loop = false,
    draggable = true,
) {
    listOf(0.60f, 0.20f, 0.40f, 0.10f).forEachIndexed { index, fraction ->
        item(key = index, widthFraction = fraction) {
            CarouselImage(images[index])
        }
    }
}
""".trimIndent()

private fun carouselCenteredCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    slidesPerView = null,
    centeredSlides = true,
    spaceBetween = 30.dp,
    loop = false,
    draggable = true,
) {
    listOf(0.30f, 0.20f, 0.30f, 0.40f).forEachIndexed { index, fraction ->
        item(key = index, widthFraction = fraction) {
            CarouselImage(images[index])
        }
    }
}
""".trimIndent()

private fun carouselEffectCode(): String = """
var effect by remember { mutableStateOf(NativeCarouselEffect.Slide) }

NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    effect = effect,
    centeredSlides = effect == NativeCarouselEffect.Card,
    slidesPerView = if (effect == NativeCarouselEffect.Card) null else 1f,
    draggable = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index, widthFraction = if (effect == NativeCarouselEffect.Card) 0.60f else 1f) {
            CarouselImage(image)
        }
    }
}
""".trimIndent()

private fun carouselTransitionNameCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    effect = NativeCarouselEffect.Custom,
    showArrow = true,
    transitionDurationMillis = 300,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselHoverCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    trigger = NativeCarouselTrigger.Hover,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselKeyboardCode(): String = """
var direction by remember { mutableStateOf(NativeCarouselDirection.Horizontal) }

NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    keyboard = true,
    direction = direction,
    dotPlacement = if (direction == NativeCarouselDirection.Vertical) {
        NativeCarouselDotPlacement.Right
    } else {
        NativeCarouselDotPlacement.Bottom
    },
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselMousewheelCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    direction = NativeCarouselDirection.Vertical,
    dotPlacement = NativeCarouselDotPlacement.Right,
    mousewheel = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselSimulateDragCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    draggable = true,
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselCustomArrowAndDotsCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    autoplay = true,
    showArrow = true,
    arrow = { state ->
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 25.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NativeButton(text = "‹", onClick = state::prev)
            NativeButton(text = "›", onClick = state::next)
        }
    },
    dots = { state ->
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(state.total) { index ->
                Box(
                    modifier = Modifier
                        .height(4.dp)
                        .width(if (index == state.currentIndex) 40.dp else 12.dp)
                        .background(
                            Color.White.copy(alpha = if (index == state.currentIndex) 1f else 0.4f),
                            RoundedCornerShape(4.dp),
                        )
                        .clickable { state.to(index) },
                )
            }
        }
    },
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselCustomCardCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    effect = NativeCarouselEffect.Card,
    slidesPerView = null,
    showDots = false,
    prevSlideScale = 0.74f,
    nextSlideScale = 0.74f,
) {
    images.forEachIndexed { index, image ->
        item(key = index, widthFraction = 0.60f) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselCustomDotsCode(): String = """
NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    autoplay = true,
    dots = { state ->
        Text(
            text = "${'$'}{state.currentIndex + 1} / ${'$'}{state.total}",
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    },
) {
    images.forEachIndexed { index, image ->
        item(key = index) { CarouselImage(image) }
    }
}
""".trimIndent()

private fun carouselControllerCode(): String = """
val controller = rememberNativeCarouselController()
var currentIndex by remember { mutableIntStateOf(0) }

Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    NativeButton(text = "Previous", onClick = controller::prev)
    NativeButton(text = "Next", onClick = controller::next)
    NativeButton(text = "Go to page 3", onClick = { controller.to(2) })
}

NativeCarousel(
    modifier = Modifier.fillMaxWidth().height(240.dp),
    currentIndex = currentIndex,
    onUpdateCurrentIndex = { next, _ -> currentIndex = next },
    controller = controller,
    loop = false,
    showArrow = true,
) {
    records.forEach { record ->
        item(key = record.id) {
            AuditSlide(record)
        }
    }
}
""".trimIndent()

private fun carouselThemeCode(): String = """
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            componentThemeOverrides = NativeComponentThemeOverrides(
                carousel = { tokens ->
                    tokens.copy(
                        dotColorActive = Color(0xFFFFD166),
                        arrowBackground = Color(0xFF073B4C).copy(alpha = 0.74f),
                    )
                },
            ),
        ),
    ),
) {
    NativeCarousel(
        modifier = Modifier.fillMaxWidth().height(240.dp),
        showArrow = true,
        dotType = NativeCarouselDotType.Line,
    ) {
        images.forEachIndexed { index, image ->
            item(key = index) { CarouselImage(image) }
        }
    }
}
""".trimIndent()
