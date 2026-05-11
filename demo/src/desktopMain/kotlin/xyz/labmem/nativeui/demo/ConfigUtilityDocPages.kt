package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.demo.generated.resources.Res
import try_compose_desktop.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeButtonType
import xyz.labmem.nativeui.components.NativeCollapseTransition
import xyz.labmem.nativeui.components.NativeDiscreteHost
import xyz.labmem.nativeui.components.NativeElement
import xyz.labmem.nativeui.components.NativeGlobalStyle
import xyz.labmem.nativeui.components.NativeScrollbar
import xyz.labmem.nativeui.components.NativeScrollbarTrigger
import xyz.labmem.nativeui.components.NativeScrollbarXPlacement
import xyz.labmem.nativeui.components.NativeScrollbarYPlacement
import xyz.labmem.nativeui.components.NativeSpace
import xyz.labmem.nativeui.components.NativeSwitch
import xyz.labmem.nativeui.components.NativeVirtualList
import xyz.labmem.nativeui.components.rememberNativeDiscreteApi
import xyz.labmem.nativeui.components.rememberNativeVirtualListState
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeComponentThemeOverrides
import xyz.labmem.nativeui.theme.NativeConfigProvider
import xyz.labmem.nativeui.theme.NativeMetricsOverrides
import xyz.labmem.nativeui.theme.NativePaletteOverrides
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativeui.theme.NativeThemeOverrides

@Composable
fun ElementPageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "元素 Element",
                subtitle = "Element 上面有很多 Naive UI 提供的主题变量。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardGrid(cards = {
                    listOf(
                        DocDemoCardSpec(
                            title = "基础",
                            description = "和 Naive UI 的 n-el 一样，Element 用来让自定义内容读取当前 Config Provider 的主题变量。",
                            code = """
                                var dark by remember { mutableStateOf(false) }
                                val palette = if (dark) darkPalette else lightPalette
                                
                                NativeConfigProvider(config = NativeConfig(palette = palette)) {
                                    NativeElement(tag = "span") {
                                        Text(
                                            text = "我是个 span 标签",
                                            color = NativeThemeDefaults.palette.primary
                                        )
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            var dark by remember { mutableStateOf(false) }
                            val basePalette = NativeThemeDefaults.palette
                            val scopedPalette = if (dark) {
                                basePalette.copy(
                                    isDark = true,
                                    body = Color(0xFF101014),
                                    card = Color(0xFF18181C),
                                    cardAlt = Color(0xFF24242A),
                                    cardPressed = Color(0x17FFFFFF),
                                    border = Color(0x3DFFFFFF),
                                    borderHover = Color(0xFF63E2B7),
                                    text = Color(0xFFD1D1D6),
                                    textMuted = Color(0xFF85858A),
                                    textDisabled = Color(0xFF616166),
                                    primary = Color(0xFF63E2B7),
                                    primaryHover = Color(0xFF7FE7C4),
                                    primaryPressed = Color(0xFF5ACEA7),
                                    primarySuppl = Color(0xFF2A947D),
                                )
                            } else {
                                basePalette.copy(isDark = false)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                DocDemoRow {
                                    NativeButton(
                                        text = demoText("深色"),
                                        type = if (dark) NativeButtonType.Primary else NativeButtonType.Default,
                                        level = if (dark) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                        onClick = { dark = true },
                                    )
                                    NativeButton(
                                        text = demoText("浅色"),
                                        type = if (!dark) NativeButtonType.Primary else NativeButtonType.Default,
                                        level = if (!dark) NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                                        onClick = { dark = false },
                                    )
                                }
                                NativeConfigProvider(config = NativeConfig(palette = scopedPalette)) {
                                    val palette = NativeThemeDefaults.palette
                                    NativeElement(
                                        tag = "span",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(palette.cardAlt, RoundedCornerShape(4.dp))
                                            .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                                            .padding(14.dp),
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = demoText("我是个 span 标签"),
                                                color = palette.primary,
                                                fontWeight = FontWeight.Medium,
                                            )
                                            Text(
                                                text = demoText("这段自定义内容读取的是当前 provider 的 primary / textMuted / border。"),
                                                color = palette.textMuted,
                                                fontSize = 12.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "主题变量",
                            description = "Naive UI 在 n-el 上挂 CSS 变量；Compose 侧对应为读取 NativeThemeDefaults 的 palette、metrics 和 motion。",
                            code = """
                                NativeElement {
                                    val palette = NativeThemeDefaults.palette
                                    val metrics = NativeThemeDefaults.metrics
                                    val motion = NativeThemeDefaults.motion
                                    
                                    // palette.primary / palette.border / metrics.radiusMedium...
                                }
                            """.trimIndent(),
                        ) {
                            val palette = NativeThemeDefaults.palette
                            val metrics = NativeThemeDefaults.metrics
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ElementTokenRow("palette.primary", palette.primary, demoText("主色"))
                                ElementTokenRow("palette.primaryHover", palette.primaryHover, demoText("主色悬浮"))
                                ElementTokenRow("palette.border", palette.border, demoText("边框"))
                                ElementTokenRow("palette.cardAlt", palette.cardAlt, demoText("浅背景"))
                                Text(
                                    text = demoText(
                                        "圆角 radiusMedium = {value}",
                                        mapOf("value" to metrics.radiusMedium.toString()),
                                    ),
                                    color = palette.textMuted,
                                    fontSize = 12.sp,
                                )
                            }
                        },
                        DocDemoCardSpec(
                            title = "局部主题覆盖",
                            description = "Element 会跟随最近的 NativeConfigProvider，所以局部 themeOverrides 会直接影响自定义内容。",
                            code = """
                                val overrides = NativeThemeOverrides(
                                    paletteOverrides = NativePaletteOverrides(
                                        primary = Color(0xFF8A2BE2),
                                        borderHover = Color(0xFF8A2BE2)
                                    ),
                                    metricsOverrides = NativeMetricsOverrides(
                                        radiusMedium = 12.dp
                                    )
                                )
                                
                                NativeConfigProvider(
                                    config = NativeConfig(themeOverrides = overrides)
                                ) {
                                    NativeElement {
                                        Text("Theme Text", color = NativeThemeDefaults.palette.primary)
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val overrides = remember {
                                NativeThemeOverrides(
                                    paletteOverrides = NativePaletteOverrides(
                                        primary = Color(0xFF8A2BE2),
                                        primaryHover = Color(0xFF9B4DFF),
                                        primaryPressed = Color(0xFF6D20B8),
                                        borderHover = Color(0xFF8A2BE2),
                                    ),
                                    metricsOverrides = NativeMetricsOverrides(
                                        radiusMedium = 12.dp,
                                    ),
                                )
                            }
                            NativeConfigProvider(config = NativeConfig(themeOverrides = overrides)) {
                                val palette = NativeThemeDefaults.palette
                                val metrics = NativeThemeDefaults.metrics
                                NativeElement(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(palette.cardAlt, RoundedCornerShape(metrics.radiusMedium))
                                        .border(1.dp, palette.primary.copy(alpha = 0.42f), RoundedCornerShape(metrics.radiusMedium))
                                        .padding(14.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(demoText("主题文本"), color = palette.primary, fontWeight = FontWeight.Medium)
                                        Text(demoText("弱化文本"), color = palette.textMuted, fontSize = 12.sp)
                                        Box(
                                            modifier = Modifier
                                                .height(8.dp)
                                                .fillMaxWidth()
                                                .background(palette.primary, RoundedCornerShape(999.dp)),
                                        )
                                    }
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "Compose 语义",
                            description = "tag 在 Compose 侧不会创建 DOM，只保留和 Naive UI API 对齐的语义；真正的布局与样式由 modifier 和主题 token 表达。",
                            code = """
                                NativeElement(
                                    tag = "section",
                                    modifier = Modifier
                                        .background(NativeThemeDefaults.palette.cardAlt)
                                        .padding(12.dp)
                                ) {
                                    Text("Custom content")
                                }
                            """.trimIndent(),
                        ) {
                            val palette = NativeThemeDefaults.palette
                            NativeElement(
                                tag = "section",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.cardAlt, RoundedCornerShape(4.dp))
                                    .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                                    .padding(12.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("tag = \"section\"", color = palette.text, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = demoText("Compose 没有 DOM 标签，tag 用于表达组件语义；不要依赖它产生布局差异。"),
                                        color = palette.textMuted,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        },
                    )
                })
            }
        }
        item {
            DocApiSection(
                title = "Element Props",
                rows = listOf(
                    DocApiRow("tag", "String", "\"div\"", "n-element 需要渲染为什么元素；Compose 侧保留语义字段"),
                    DocApiRow("modifier", "Modifier", "Modifier", "Compose 布局修饰符"),
                    DocApiRow("content", "@Composable BoxScope.() -> Unit", "-", "元素内容"),
                ),
            )
        }
    }
}

@Composable
fun GlobalStylePageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "全局样式 Global Style",
                subtitle = "通过 Global Style 将 Config Provider 提供的主题同步到根内容。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardGrid(cards = {
                    listOf(
                        DocDemoCardSpec(
                            title = "基础",
                            description = "Naive UI 的 n-global-style 同步 document.body；Compose 侧没有 body，所以用根容器承接 body 背景、文字色和主题切换语义。",
                            code = """
                                var dark by remember { mutableStateOf(false) }
                                val palette = if (dark) darkPalette else lightPalette
                                
                                NativeConfigProvider(config = NativeConfig(palette = palette)) {
                                    NativeGlobalStyle(modifier = Modifier.fillMaxSize()) {
                                        AppContent()
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            var dark by remember { mutableStateOf(false) }
                            val basePalette = NativeThemeDefaults.palette
                            val scopedPalette = if (dark) {
                                basePalette.copy(
                                    isDark = true,
                                    body = Color(0xFF101014),
                                    card = Color(0xFF18181C),
                                    cardAlt = Color(0xFF24242A),
                                    text = Color(0xFFD1D1D6),
                                    textMuted = Color(0xFF85858A),
                                    primary = Color(0xFF63E2B7),
                                    primaryHover = Color(0xFF7FE7C4),
                                    primaryPressed = Color(0xFF5ACEA7),
                                )
                            } else {
                                basePalette.copy(
                                    isDark = false,
                                    body = Color(0xFFFFFFFF),
                                    card = Color(0xFFFFFFFF),
                                    cardAlt = Color(0xFFFAFAFC),
                                    text = Color(0xFF333639),
                                    textMuted = Color(0xFF767C82),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                DocDemoRow {
                                    NativeButton(
                                        text = demoText("深色"),
                                        level = NativeButtonLevel.Secondary,
                                        onClick = { dark = true },
                                    )
                                    NativeButton(
                                        text = demoText("浅色"),
                                        level = NativeButtonLevel.Secondary,
                                        onClick = { dark = false },
                                    )
                                }
                                NativeConfigProvider(config = NativeConfig(palette = scopedPalette)) {
                                    NativeGlobalStyle(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(178.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                    ) {
                                        val palette = NativeThemeDefaults.palette
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Text(demoText("根背景已跟随局部主题"), color = palette.text, fontWeight = FontWeight.Medium)
                                            Text(
                                                demoText("这个区域的背景来自 palette.body，内部卡片来自 palette.card。"),
                                                color = palette.textMuted,
                                                fontSize = 12.sp,
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(palette.card, RoundedCornerShape(4.dp))
                                                    .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                                                    .padding(10.dp),
                                            ) {
                                                NativeButton(text = demoText("按钮"), type = NativeButtonType.Primary) {}
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "和 Provider 的关系",
                            description = "Global Style 只把当前 provider 的全局样式同步到根容器；Text、Button 等子组件的颜色来自 NativeConfigProvider 本身。",
                            code = """
                                NativeSpace(vertical = true, size = 10.dp) {
                                    Text("Outside")
                                    NativeConfigProvider(config = NativeConfig(palette = localPalette)) {
                                        NativeGlobalStyle {
                                            // NativeGlobalStyle applies palette.body to this root.
                                            // Descendant components read tokens from NativeConfigProvider.
                                            NativeSpace(vertical = true, size = 8.dp) {
                                                Text("Inside")
                                                NativeButton(text = "Button") {}
                                            }
                                        }
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val outerPalette = NativeThemeDefaults.palette
                            val localPalette = outerPalette.copy(
                                isDark = false,
                                body = Color(0xFFEEF7FF),
                                card = Color(0xFFFFFFFF),
                                cardAlt = Color(0xFFDFF0FF),
                                cardPressed = Color(0xFFE3F2FF),
                                border = Color(0xFFC9DDF0),
                                borderHover = Color(0xFF4098FC),
                                text = Color(0xFF1F2D3D),
                                textMuted = Color(0xFF5E6F82),
                                textDisabled = Color(0xFFB8C2CC),
                                primary = Color(0xFF2080F0),
                                primaryHover = Color(0xFF4098FC),
                                primaryPressed = Color(0xFF1060C9),
                                primarySuppl = Color(0xFF4098FC),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = demoText("外层内容仍使用当前页面主题。"),
                                    color = outerPalette.textMuted,
                                    fontSize = 12.sp,
                                )
                                NativeConfigProvider(config = NativeConfig(palette = localPalette)) {
                                    NativeGlobalStyle(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 172.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                    ) {
                                        val palette = NativeThemeDefaults.palette
                                        NativeSpace(
                                            modifier = Modifier.padding(14.dp),
                                            vertical = true,
                                            size = 8.dp,
                                        ) {
                                            Text(demoText("局部根容器"), color = palette.text, fontWeight = FontWeight.Medium)
                                            Text(
                                                text = demoText("根背景由 NativeGlobalStyle 应用 palette.body。"),
                                                color = palette.textMuted,
                                                fontSize = 12.sp,
                                            )
                                            Text(
                                                text = demoText("文字色和按钮主色来自 NativeConfigProvider 的主题 token。"),
                                                color = palette.textMuted,
                                                fontSize = 12.sp,
                                            )
                                            NativeButton(
                                                text = demoText("按钮"),
                                                type = NativeButtonType.Primary,
                                            ) {}
                                        }
                                    }
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "应用入口",
                            description = "实际应用中通常把 NativeGlobalStyle 放在 NativeConfigProvider 内、页面内容外，用它承接窗口根背景。",
                            code = """
                                NativeTheme {
                                    NativeConfigProvider(config = appConfig) {
                                        NativeGlobalStyle(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            AppScaffold()
                                        }
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val palette = NativeThemeDefaults.palette
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.cardAlt, RoundedCornerShape(4.dp))
                                    .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("NativeTheme", color = palette.textMuted, fontSize = 12.sp)
                                Text("  NativeConfigProvider", color = palette.textMuted, fontSize = 12.sp)
                                Text("    NativeGlobalStyle", color = palette.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("      AppScaffold", color = palette.textMuted, fontSize = 12.sp)
                            }
                        },
                    )
                })
            }
        }
        item {
            DocApiSection(
                title = "Global Style API",
                rows = listOf(
                    DocApiRow("modifier", "Modifier", "Modifier", "Compose 根容器修饰符"),
                    DocApiRow("content", "(@Composable BoxScope.() -> Unit)?", "null", "需要同步主题背景的根内容；为 null 时不渲染任何内容"),
                ),
            )
        }
    }
}

@Composable
private fun ElementTokenRow(
    name: String,
    color: Color,
    description: String,
) {
    val palette = NativeThemeDefaults.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .background(color, RoundedCornerShape(4.dp))
                .border(1.dp, palette.border, RoundedCornerShape(4.dp)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(description, color = palette.textMuted, fontSize = 11.sp)
        }
    }
}

@Composable
fun CollapseTransitionPageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "折叠渐变 Collapse Transition",
                subtitle = "一个没什么封装的 collapse item。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardGrid(cards = {
                    listOf(
                        DocDemoCardSpec(
                            title = "基础用法",
                            description = "",
                            code = """
                                var show by remember { mutableStateOf(true) }
                                
                                NativeSpace(vertical = true) {
                                    NativeSwitch(
                                        value = show,
                                        onValueChange = { show = it as Boolean },
                                        checkedContent = { Text("展开") },
                                        uncheckedContent = { Text("折叠") },
                                    )
                                    // show=false removes the transition content after the height/opacity leave animation.
                                    // Naive UI Space wraps children, so the item gap remains after collapse.
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        NativeCollapseTransition(show = show) {
                                            Text("感知度，方法论，组合拳，引爆点，点线面，精细化，差异化，平台化，结构化，影响力，耦合性，便捷性，一致性，端到端，短平快，护城河，体验感，颗粒度")
                                        }
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            var show by remember { mutableStateOf(true) }
                            val palette = NativeThemeDefaults.palette
                            NativeSpace(vertical = true, size = 12.dp) {
                                NativeSwitch(
                                    value = show,
                                    onValueChange = { show = it as Boolean },
                                    checkedContent = { Text(demoText("展开"), fontSize = 11.sp) },
                                    uncheckedContent = { Text(demoText("折叠"), fontSize = 11.sp) },
                                )
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    NativeCollapseTransition(show = show) {
                                        Text(
                                            text = demoText("感知度，方法论，组合拳，引爆点，点线面，精细化，差异化，平台化，结构化，影响力，耦合性，便捷性，一致性，端到端，短平快，护城河，体验感，颗粒度"),
                                            color = palette.text,
                                            lineHeight = 22.sp,
                                        )
                                    }
                                }
                            }
                        },
                    )
                })
            }
        }
        item {
            DocApiSection(
                title = "CollapseTransition Props",
                rows = listOf(
                    DocApiRow("appear", "Boolean", "false", "是否在首次出现时播放动画"),
                    DocApiRow("show", "Boolean", "true", "是否展示内容"),
                    DocApiRow("collapsed", "Boolean?", "null", "已废弃；保留 Naive UI 历史兼容语义，传入后优先于 show"),
                    DocApiRow("modifier", "Modifier", "Modifier", "Compose 外层布局修饰"),
                    DocApiRow("durationMillis", "Int?", "null", "Compose 增强；动画时长，null 时使用 300ms"),
                ),
            )
        }
        item {
            DocApiSection(
                title = "CollapseTransition Slots",
                rows = listOf(
                    DocApiRow("default", "@Composable BoxScope.() -> Unit", "-", "渐变的内容"),
                ),
            )
        }
    }
}

@Composable
fun DiscretePageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "脱离上下文的 API",
                subtitle = "如果你想在 setup 外使用 useDialog、useMessage、useNotification、useLoadingBar，可以通过 createDiscreteApi 来构建对应的 API。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardColumn(cards = {
                    listOf(
                        DocDemoCardSpec(
                            title = "基础用法",
                            description = "使用 createDiscreteApi 来创建一系列 API。",
                            code = """
                                val api = rememberNativeDiscreteApi()
                                
                                NativeDiscreteHost(api = api, config = config) {
                                    NativeButton(text = "message") {
                                        api.message.info("Message")
                                    }
                                    NativeButton(text = "notification") {
                                        api.notification.open(title = "Notification")
                                    }
                                    NativeButton(text = "dialog") {
                                        api.dialog.open(title = "Dialog", content = "")
                                    }
                                    NativeButton(text = "loadingBar") {
                                        api.loadingBar.start()
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val api = rememberNativeDiscreteApi()
                            var dark by remember { mutableStateOf(false) }
                            val scope = rememberCoroutineScope()
                            val basePalette = NativeThemeDefaults.palette
                            val hostPalette = if (dark) {
                                basePalette.copy(
                                    isDark = true,
                                    body = Color(0xFF101014),
                                    card = Color(0xFF18181C),
                                    cardAlt = Color(0xFF24242A),
                                    border = Color(0x3DFFFFFF),
                                    text = Color(0xFFD1D1D6),
                                    textMuted = Color(0xFF85858A),
                                    primary = Color(0xFF63E2B7),
                                    primaryHover = Color(0xFF7FE7C4),
                                    primaryPressed = Color(0xFF5ACEA7),
                                    primarySuppl = Color(0xFF2A947D),
                                )
                            } else {
                                basePalette.copy(isDark = false)
                            }
                            NativeDiscreteHost(
                                api = api,
                                config = NativeConfig(palette = hostPalette),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(236.dp)
                                    .background(NativeThemeDefaults.palette.cardAlt, RoundedCornerShape(6.dp))
                                    .border(1.dp, NativeThemeDefaults.palette.border, RoundedCornerShape(6.dp)),
                            ) {
                                NativeSpace(
                                    modifier = Modifier.padding(16.dp),
                                    size = 10.dp,
                                ) {
                                    NativeButton(text = "theme: ${if (dark) "dark" else "light"}", onClick = { dark = !dark })
                                    NativeButton(text = "message", onClick = { api.message.info("Message") })
                                    NativeButton(text = "notification", onClick = { api.notification.open(title = "Notification") })
                                    NativeButton(text = "dialog", onClick = { api.dialog.open(title = "Dialog", content = "") })
                                    NativeButton(text = "loadingBar", onClick = {
                                        api.loadingBar.start()
                                        scope.launch {
                                            kotlinx.coroutines.delay(1000)
                                            api.loadingBar.finish()
                                        }
                                    })
                                }
                            }
                        },
                    )
                })
            }
        }
        item {
            DocApiSection(
                title = "createDiscreteApi",
                rows = listOf(
                    DocApiRow("rememberNativeDiscreteApi", "() -> NativeDiscreteApi", "-", "创建离散 message / dialog / notification / loadingBar API"),
                    DocApiRow("NativeDiscreteHost", "@Composable", "-", "挂载离散 API 的渲染容器"),
                    DocApiRow("config", "NativeConfig?", "null", "手动同步 Config Provider 配置"),
                    DocApiRow("messagePlacement", "NativeMessagePlacement", "Top", "消息的显示位置"),
                    DocApiRow("notificationPlacement", "NativeNotificationPlacement", "TopRight", "通知的显示位置"),
                ),
            )
        }
    }
}

@Composable
fun ScrollbarPageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "滚动条 Scrollbar",
                subtitle = "看起来好看点，但是我能保证这个没有原生滚动条可靠。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardGrid(cards = {
                    listOf(
                        DocDemoCardSpec(
                            title = "基础用法",
                            description = "纵向滚动，hover 时显示滚动条。",
                            code = """
                                NativeScrollbar(modifier = Modifier.height(120.dp)) {
                                    Text(longContent)
                                }
                            """.trimIndent(),
                        ) {
                            NativeScrollbar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                            ) {
                                ScrollbarPoem()
                            }
                        },
                        DocDemoCardSpec(
                            title = "横向滚动",
                            description = "开启 xScrollable 后支持横向滚动。",
                            code = """
                                NativeScrollbar(xScrollable = true) {
                                    Row(
                                        modifier = Modifier
                                            .width(1200.dp)
                                            .padding(12.dp)
                                    ) {
                                        Text(longContent, maxLines = 1, softWrap = false)
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            NativeScrollbar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(76.dp),
                                xScrollable = true,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .width(1200.dp)
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = demoText(scrollbarLongLine()),
                                        color = NativeThemeDefaults.palette.textMuted,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "触发方式",
                            description = "trigger=\"none\" 会让滚动条一直显示，trigger=\"hover\" 会让滚动条在鼠标悬浮的时候显示。",
                            code = """
                                NativeScrollbar(
                                    modifier = Modifier.height(120.dp),
                                    trigger = NativeScrollbarTrigger.None
                                ) {
                                    Text(longContent)
                                }
                            """.trimIndent(),
                        ) {
                            NativeScrollbar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                trigger = NativeScrollbarTrigger.None,
                            ) {
                                ScrollbarPoem()
                            }
                        },
                        DocDemoCardSpec(
                            title = "滚动条位置",
                            description = "通过 yPlacement 和 xPlacement 去控制滚动条的位置。",
                            code = """
                                NativeSpace(vertical = true) {
                                    NativeScrollbar(yPlacement = NativeScrollbarYPlacement.Left) {
                                        Text(longContent)
                                    }
                                    NativeScrollbar(
                                        xScrollable = true,
                                        xPlacement = NativeScrollbarXPlacement.Top
                                    ) {
                                        Text(longContent, maxLines = 1, softWrap = false)
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            NativeSpace(vertical = true, size = 12.dp) {
                                NativeScrollbar(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    trigger = NativeScrollbarTrigger.None,
                                    yPlacement = NativeScrollbarYPlacement.Left,
                                ) {
                                    Box(modifier = Modifier.padding(start = 14.dp)) {
                                        ScrollbarPoem()
                                    }
                                }
                                NativeScrollbar(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(76.dp),
                                    xScrollable = true,
                                    trigger = NativeScrollbarTrigger.None,
                                    xPlacement = NativeScrollbarXPlacement.Top,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .width(1200.dp)
                                            .padding(12.dp),
                                    ) {
                                        Text(
                                            text = demoText(scrollbarLongLine()),
                                            color = NativeThemeDefaults.palette.textMuted,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "自定义样式",
                            description = "通过 themeOverrides 去控制滚动条的样式。",
                            code = """
                                NativeConfigProvider(
                                    config = NativeConfig(
                                        themeOverrides = NativeThemeOverrides(
                                            componentThemeOverrides = NativeComponentThemeOverrides(
                                                scrollbar = { it.copy(width = 8.dp, borderRadius = 0.dp) }
                                            )
                                        )
                                    )
                                ) {
                                    NativeScrollbar(
                                        modifier = Modifier.height(120.dp),
                                        trigger = NativeScrollbarTrigger.None
                                    ) {
                                        Text(longContent)
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val palette = NativeThemeDefaults.palette
                            NativeConfigProvider(
                                config = NativeConfig(
                                    themeOverrides = NativeThemeOverrides(
                                        componentThemeOverrides = NativeComponentThemeOverrides(
                                            scrollbar = {
                                                it.copy(
                                                    width = 8.dp,
                                                    height = 8.dp,
                                                    borderRadius = 0.dp,
                                                    color = palette.primary.copy(alpha = 0.54f),
                                                    colorHover = palette.primary,
                                                )
                                            },
                                        ),
                                    ),
                                ),
                            ) {
                                NativeScrollbar(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    trigger = NativeScrollbarTrigger.None,
                                ) {
                                    ScrollbarPoem()
                                }
                            }
                        },
                    )
                })
            }
        }
        item {
            DocApiSection(
                title = "Scrollbar Props",
                rows = listOf(
                    DocApiRow("size", "Dp", "Dp.Unspecified", "滚动条的大小"),
                    DocApiRow("trigger", "NativeScrollbarTrigger", "Hover", "显示滚动条的时机"),
                    DocApiRow("xScrollable", "Boolean", "false", "是否可以横向滚动"),
                    DocApiRow("xPlacement", "NativeScrollbarXPlacement", "Bottom", "横向滚动时滚动条的位置"),
                    DocApiRow("yPlacement", "NativeScrollbarYPlacement", "Right", "纵向滚动时滚动条的位置"),
                    DocApiRow("onScroll", "((top: Int, left: Int) -> Unit)?", "null", "滚动的回调"),
                    DocApiRow("state.scrollTo", "(top: Int?, left: Int?) -> Unit", "-", "滚动内容"),
                    DocApiRow("state.scrollBy", "(top: Int, left: Int) -> Unit", "-", "滚动特定距离"),
                ),
            )
        }
    }
}

@Composable
fun VirtualListPageAdvanced() {
    DocLazyPage {
        item {
            DocPageHeader(
                title = "虚拟列表 Virtual List",
                subtitle = "当谈到虚拟列表时，能让你感觉列表像是无限长的。",
            )
        }
        item {
            DocSection(title = "组件示例") {
                DocCardGrid(cards = {
                    listOf(
                        DocDemoCardSpec(
                            title = "基础尺寸",
                            description = "使用 LazyColumn 实现虚拟滚动，只渲染可见项。",
                            code = """
                                val items = List(10000) { index ->
                                    VirtualDemoItem(key = "${'$'}index", value = index)
                                }
                                
                                NativeVirtualList(
                                    items = items,
                                    itemSize = 42.dp,
                                    modifier = Modifier.height(240.dp)
                                ) { item, index ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.dropdown_render_avatar),
                                            contentDescription = null,
                                            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(999.dp))
                                        )
                                        Text(text = item.value.toString())
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val items = remember {
                                List(10000) { index ->
                                    VirtualDemoItem(key = index.toString(), value = index)
                                }
                            }
                            NativeVirtualList(
                                items = items,
                                itemSize = 42.dp,
                                key = { it.key },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .border(1.dp, NativeThemeDefaults.palette.border, RoundedCornerShape(4.dp)),
                            ) { item, index ->
                                VirtualDemoRow(item, index)
                            }
                        },
                        DocDemoCardSpec(
                            title = "动态尺寸",
                            description = "设定 itemResizable 它可以渲染未知大小的项目。",
                            code = """
                                val items = List(10000) { index ->
                                    VirtualDemoItem(
                                        key = "${'$'}index",
                                        value = index,
                                        message = messages[index % messages.size]
                                    )
                                }
                                
                                NativeVirtualList(
                                    items = items,
                                    itemSize = 42.dp,
                                    itemResizable = true
                                ) { item, index ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 42.dp)
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.dropdown_render_avatar),
                                            contentDescription = null,
                                            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(999.dp))
                                        )
                                        Text(text = "${'$'}index - ${'$'}{item.message}")
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val items = remember {
                                List(10000) { index ->
                                    VirtualDemoItem(
                                        key = index.toString(),
                                        value = index,
                                        message = virtualDemoMessages[index % virtualDemoMessages.size],
                                    )
                                }
                            }
                            NativeVirtualList(
                                items = items,
                                itemSize = 42.dp,
                                itemResizable = true,
                                key = { it.key },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .border(1.dp, NativeThemeDefaults.palette.border, RoundedCornerShape(4.dp)),
                            ) { item, index ->
                                VirtualDemoRow(item, index, dynamic = true)
                            }
                        },
                        DocDemoCardSpec(
                            title = "滚动",
                            description = "通过 state 滚动到指定 key、位置、index 或距离。",
                            code = """
                                val state = rememberNativeVirtualListState()
                                val scope = rememberCoroutineScope()
                                val items = List(10000) { index ->
                                    VirtualDemoItem(key = "${'$'}index", value = index)
                                }
                                
                                NativeSpace(vertical = true) {
                                    NativeSpace {
                                        NativeButton(text = "滚动") {
                                            scope.launch { state.scrollToIndex(88) }
                                        }
                                        NativeButton(text = "滚动到指定位置") {
                                            scope.launch { state.scrollToBottom(items.size) }
                                        }
                                        NativeButton(text = "滚动到指定 Index") {
                                            scope.launch { state.scrollToIndex(200) }
                                        }
                                        NativeButton(text = "滚动到指定距离") {
                                            scope.launch { state.scrollToIndex(2, 16) }
                                        }
                                    }
                                    NativeVirtualList(
                                        state = state,
                                        items = items,
                                        itemSize = 42.dp,
                                        modifier = Modifier.height(240.dp)
                                    ) { item, index ->
                                        VirtualDemoRow(item, index)
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            val state = rememberNativeVirtualListState()
                            val scope = rememberCoroutineScope()
                            val items = remember {
                                List(10000) { index ->
                                    VirtualDemoItem(key = index.toString(), value = index)
                                }
                            }
                            NativeSpace(vertical = true, size = 10.dp) {
                                NativeSpace(size = 8.dp) {
                                    NativeButton(text = demoText("滚动"), level = NativeButtonLevel.Secondary, onClick = {
                                        scope.launch { state.scrollToIndex(88) }
                                    })
                                    NativeButton(text = demoText("滚动到指定位置"), level = NativeButtonLevel.Secondary, onClick = {
                                        scope.launch { state.scrollToBottom(items.size) }
                                    })
                                    NativeButton(text = demoText("滚动到指定 Index"), level = NativeButtonLevel.Secondary, onClick = {
                                        scope.launch { state.scrollToIndex(200) }
                                    })
                                    NativeButton(text = demoText("滚动到指定距离"), level = NativeButtonLevel.Secondary, onClick = {
                                        scope.launch { state.scrollToIndex(2, 16) }
                                    })
                                }
                                NativeVirtualList(
                                    items = items,
                                    itemSize = 42.dp,
                                    state = state,
                                    key = { it.key },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .border(1.dp, NativeThemeDefaults.palette.border, RoundedCornerShape(4.dp)),
                                ) { item, index ->
                                    VirtualDemoRow(item, index)
                                }
                            }
                        },
                        DocDemoCardSpec(
                            title = "保持状态",
                            description = "用 remember 持有 state，列表隐藏再显示后保留滚动位置。",
                            code = """
                                val state = rememberNativeVirtualListState()
                                var showVirtualList by remember { mutableStateOf(true) }
                                val items = List(10000) { index ->
                                    VirtualDemoItem(key = "${'$'}index", value = index)
                                }
                                
                                NativeSpace(vertical = true) {
                                    NativeButton(text = "切换可见性") {
                                        showVirtualList = !showVirtualList
                                    }
                                    if (showVirtualList) {
                                        NativeVirtualList(
                                            state = state,
                                            items = items,
                                            itemSize = 42.dp,
                                            modifier = Modifier.height(240.dp)
                                        ) { item, index ->
                                            VirtualDemoRow(item, index)
                                        }
                                    }
                                }
                            """.trimIndent(),
                        ) {
                            var showVirtualList by remember { mutableStateOf(true) }
                            val state = rememberNativeVirtualListState()
                            val items = remember {
                                List(10000) { index ->
                                    VirtualDemoItem(key = index.toString(), value = index)
                                }
                            }
                            NativeSpace(vertical = true, size = 10.dp) {
                                NativeButton(
                                    text = demoText("切换可见性"),
                                    level = NativeButtonLevel.Secondary,
                                    onClick = { showVirtualList = !showVirtualList },
                                )
                                if (showVirtualList) {
                                    NativeVirtualList(
                                        items = items,
                                        itemSize = 42.dp,
                                        state = state,
                                        key = { it.key },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(240.dp)
                                            .border(1.dp, NativeThemeDefaults.palette.border, RoundedCornerShape(4.dp)),
                                    ) { item, index ->
                                        VirtualDemoRow(item, index)
                                    }
                                }
                            }
                        },
                    )
                })
            }
        }
        item {
            DocApiSection(
                title = "Virtual List Props",
                rows = listOf(
                    DocApiRow("items", "List<T>", "emptyList()", "需要展示的数据"),
                    DocApiRow("itemSize", "Dp", "required", "显示项目的最小高度，用于计算滚动大小和位置"),
                    DocApiRow("defaultScrollIndex", "Int?", "null", "默认滚动的 Index"),
                    DocApiRow("defaultScrollKey", "Any?", "null", "默认滚动的 Key"),
                    DocApiRow("itemResizable", "Boolean", "false", "是否启用动态尺寸；Compose LazyColumn 天然支持动态高度"),
                    DocApiRow("scrollbarTrigger", "NativeScrollbarTrigger", "Hover", "显示滚动条的时机"),
                    DocApiRow("onScroll", "((index, offset) -> Unit)?", "null", "滚动的回调函数"),
                    DocApiRow("state.scrollToIndex", "(index: Int, scrollOffset: Int) -> Unit", "-", "滚动到指定 Index"),
                    DocApiRow("state.scrollToBottom", "(totalItems: Int) -> Unit", "-", "滚动到列表底部"),
                ),
            )
        }
    }
}

private data class VirtualDemoItem(
    val key: String,
    val value: Int,
    val message: String? = null,
)

@Composable
private fun ScrollbarPoem() {
    Column(
        modifier = Modifier.padding(end = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val lines = listOf(
            "我们在田野上面找猪",
            "想象中已找到了三只",
            "小鸟在白云上面追逐",
            "它们在树底下跳舞",
            "啦啦啦啦啦啦啦啦咧",
            "啦啦啦啦咧",
            "我们在想象中度过了许多年",
            "想象中我们是如此的疯狂",
            "我们在城市里面找猪",
            "想象中已找到了几百万只",
            "小鸟在公园里面唱歌",
            "它们独自在想象里跳舞",
            "啦啦啦啦啦啦啦啦咧",
            "啦啦啦啦咧",
            "我们在想象中度过了许多年",
            "许多年之后我们又开始想象",
            "啦啦啦啦啦啦啦啦咧",
        )
        lines.forEach { line ->
            Text(demoText(line), color = NativeThemeDefaults.palette.textMuted, fontSize = 13.sp)
        }
    }
}

private fun scrollbarLongLine(): String {
    return "我们在田野上面找猪 想象中已找到了三只 小鸟在白云上面追逐 它们在树底下跳舞 啦啦啦啦啦啦啦啦咧 啦啦啦啦咧 我们在想象中度过了许多年 想象中我们是如此的疯狂 我们在城市里面找猪 想象中已找到了几百万只 小鸟在公园里面唱歌 它们独自在想象里跳舞 啦啦啦啦啦啦啦啦咧 啦啦啦啦咧 我们在想象中度过了许多年 许多年之后我们又开始想象 啦啦啦啦啦啦啦啦咧"
}

private val virtualDemoMessages = listOf(
    "生活就像一场盛大的魔术表演，我们时而扮演着魔术师，时而又成了被戏弄的观众，最后发现，最大的魔术其实是时间，它把我们的青春和钱包都变得不见了",
    "复杂度不会消失，只会转移，当你听到一些人对于精致的概念模型侃侃而谈，请保持清醒",
    "当谈到虚拟列表时，能让你感觉列表像是无限长的，但实际上它只是在偷偷隐藏那些不可见的元素",
    "问题有时候本身就是答案，追寻的过程就是一种答案，语言具有破坏的能力",
    "弗洛伊德阅读梦，发现一条直达潜意识的秘密通道。海明威阅读海，发现生命是一条要花一辈子才会上钩的鱼",
)

@Composable
private fun VirtualDemoRow(
    item: VirtualDemoItem,
    index: Int,
    dynamic: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = if (dynamic) Alignment.Top else Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.dropdown_render_avatar),
            contentDescription = null,
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(999.dp)),
        )
        if (dynamic) {
            Text(
                text = "$index - ${demoText(item.message ?: "")}",
                color = NativeThemeDefaults.palette.text,
                lineHeight = 20.sp,
            )
        } else {
            Text(item.value.toString(), color = NativeThemeDefaults.palette.text)
        }
    }
}
