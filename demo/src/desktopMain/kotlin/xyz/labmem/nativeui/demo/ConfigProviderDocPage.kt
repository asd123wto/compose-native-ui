package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeButtonType
import xyz.labmem.nativeui.components.NativeDatePicker
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSelectOption
import xyz.labmem.nativeui.components.NativeTag
import xyz.labmem.nativeui.components.NativeTagType
import xyz.labmem.nativeui.components.NativeTextField
import xyz.labmem.nativeui.components.NativeTimePicker
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeButtonDefaults
import xyz.labmem.nativeui.theme.NativeConfig
import xyz.labmem.nativeui.theme.NativeComponentDefaults
import xyz.labmem.nativeui.theme.NativeConfigProvider
import xyz.labmem.nativeui.theme.NativeInputDefaults
import xyz.labmem.nativeui.theme.NativeLocale
import xyz.labmem.nativeui.theme.NativeMetricsOverrides
import xyz.labmem.nativeui.theme.NativePaletteOverrides
import xyz.labmem.nativeui.theme.NativePalette
import xyz.labmem.nativeui.theme.NativeSelectDefaults
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativeui.theme.NativeThemeOverrides

private val ConfigProviderDemoLightPalette = NativePalette(
    isDark = false,
    body = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    cardAlt = Color(0xFFFAFAFC),
    cardPressed = Color(0xFFF3F3F5),
    border = Color(0xFFE0E0E6),
    borderHover = Color(0xFF36AD6A),
    text = Color(0xFF333639),
    textMuted = Color(0xFF767C82),
    textDisabled = Color(0xFFC2C2C7),
    primary = Color(0xFF18A058),
    primaryHover = Color(0xFF36AD6A),
    primaryPressed = Color(0xFF0C7A43),
    primarySuppl = Color(0xFF36AD6A),
    info = Color(0xFF2080F0),
    success = Color(0xFF18A058),
    warning = Color(0xFFF0A020),
    error = Color(0xFFD03050),
    shadow = Color(0x1A000000),
)

private val ConfigProviderDemoDarkPalette = NativePalette(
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
    info = Color(0xFF70C0E8),
    success = Color(0xFF63E2B7),
    warning = Color(0xFFF2C97D),
    error = Color(0xFFE88080),
    shadow = Color(0x29000000),
)

@Composable
fun ConfigProviderPageAdvanced() {
    val locale = NativeThemeDefaults.locale

    DocPageHeader(
        title = locale.t("demo.configProvider.title"),
        subtitle = locale.t("demo.configProvider.subtitle"),
    )

    DocSection(title = locale.t("demo.configProvider.examples")) {
        DocCardGrid(cards = { configProviderDocCards() })
    }

    DocApiSection(
        title = locale.t("demo.configProvider.propsTitle"),
        rows = listOf(
            DocApiRow("config", "NativeConfig", "-", locale.t("demo.configProvider.props.config")),
            DocApiRow("NativeConfig.locale", "NativeLocale?", "null", locale.t("demo.configProvider.props.locale")),
            DocApiRow("NativeConfig.themeOverrides", "NativeThemeOverrides?", "null", locale.t("demo.configProvider.props.themeOverrides")),
            DocApiRow("NativeConfig.componentDefaults", "NativeComponentDefaults?", "null", locale.t("demo.configProvider.props.componentDefaults")),
        ),
    )

    DocApiSection(
        title = locale.t("demo.configProvider.i18nApiTitle"),
        rows = listOf(
            DocApiRow("框架语言包", "JSON", "nativeui/src/commonMain/composeResources/files/i18n/*.json", locale.t("demo.configProvider.api.frameworkBundle")),
            DocApiRow("项目语言包", "JSON", "demo/src/desktopMain/resources/demo/i18n/*.json", locale.t("demo.configProvider.api.appBundle")),
            DocApiRow("NativeI18nRuntime.loadNativeUiDefaults", "() -> NativeI18nLoadResult", "-", locale.t("demo.configProvider.api.loadNativeUiDefaults")),
            DocApiRow("NativeI18nRuntime.loadResource", "(path, namespace) -> NativeI18nBundle", "-", locale.t("demo.configProvider.api.loadResource")),
            DocApiRow("NativeI18nRuntime.loadFile", "(path, namespace) -> NativeI18nBundle", "-", locale.t("demo.configProvider.api.loadFile")),
            DocApiRow("NativeI18nRegistry.registerJson", "(localeTag, json, namespace) -> NativeI18nBundle", "-", locale.t("demo.configProvider.api.registerJson")),
            DocApiRow("NativeLocale.forLocaleTag(localeTag)", "(String) -> NativeLocale", "zh-CN", locale.t("demo.configProvider.api.forLocaleTag")),
            DocApiRow("NativeLocale.fromJson(localeTag, json)", "(String, String) -> NativeLocale", "-", locale.t("demo.configProvider.api.fromJson")),
            DocApiRow("NativeThemeDefaults.locale.t", "(key, args, fallback) -> String", "-", locale.t("demo.configProvider.api.localeT")),
            DocApiRow("NativeI18nBundle.fromJson", "(localeTag, json, namespace) -> NativeI18nBundle", "-", locale.t("demo.configProvider.api.bundleFromJson")),
            DocApiRow("NativeMessageFormat.format", "(pattern, args, localeTag) -> String", "-", locale.t("demo.configProvider.api.messageFormat")),
        ),
    )
}

@Composable
private fun configProviderDocCards(): List<DocDemoCardSpec> {
    val palette = NativeThemeDefaults.palette
    val activeLocale = NativeThemeDefaults.locale
    val selectOptions = remember {
        listOf(
            NativeSelectOption("song", "Drive My Car"),
            NativeSelectOption("movie", "A Wild Sheep Chase"),
            NativeSelectOption("book", "Norwegian Wood"),
        )
    }

    return listOf(
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.theme"),
            description = "设置 NativeConfigProvider 内部组件的主题。",
            code = { """
                var dark by remember { mutableStateOf(false) }
                NativeConfigProvider(
                    config = NativeConfig(
                        palette = if (dark) darkPalette else lightPalette
                    )
                ) {
                    NativeButton(text = "按钮") {}
                }
            """.trimIndent() },
        ) {
            var dark by remember { mutableStateOf(false) }
            NativeConfigProvider(
                config = NativeConfig(
                    palette = if (dark) ConfigProviderDemoDarkPalette else ConfigProviderDemoLightPalette,
                ),
            ) {
                val scopedPalette = NativeThemeDefaults.palette
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .then(
                            Modifier
                                .background(scopedPalette.card, RoundedCornerShape(4.dp))
                                .border(1.dp, scopedPalette.border, RoundedCornerShape(4.dp))
                                .padding(12.dp),
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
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
                    NativeButton(text = demoText("按钮")) {}
                    Text(
                        text = demoText("当前主题：{mode}", mapOf("mode" to if (dark) demoText("深色") else demoText("浅色"))),
                        color = scopedPalette.textMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.size"),
            description = "通过 componentDefaults 按组件维度配置尺寸。",
            code = { """
                NativeConfigProvider(
                    config = NativeConfig(
                        componentDefaults = NativeComponentDefaults(
                            button = NativeButtonDefaults(size = size),
                            input = NativeInputDefaults(size = size),
                            select = NativeSelectDefaults(size = size)
                        )
                    )
                ) { ... }
            """.trimIndent() },
        ) {
            var size by remember { mutableStateOf(NativeSize.Small) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DocDemoRow {
                    NativeButton(text = demoText("小一点儿"), level = NativeButtonLevel.Secondary, onClick = {
                        size = NativeSize.Small
                    })
                    NativeButton(text = demoText("中规中矩"), level = NativeButtonLevel.Secondary, onClick = {
                        size = NativeSize.Medium
                    })
                    NativeButton(text = demoText("大一点儿"), level = NativeButtonLevel.Secondary, onClick = {
                        size = NativeSize.Large
                    })
                }
                NativeConfigProvider(
                    config = NativeConfig(
                        componentDefaults = NativeComponentDefaults(
                            button = NativeButtonDefaults(size = size),
                            input = NativeInputDefaults(size = size),
                            select = NativeSelectDefaults(size = size),
                        ),
                    ),
                ) {
                    var value by remember { mutableStateOf("") }
                    var selected by remember { mutableStateOf<String?>(null) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NativeButton(text = demoText("按钮")) {}
                        NativeTextField(
                            value = value,
                            onValueChange = { value = it },
                            modifier = Modifier.width(220.dp),
                        )
                        NativeSelect(
                            options = selectOptions,
                            value = selected,
                            onValueChange = { selected = it },
                            modifier = Modifier.width(220.dp),
                        )
                    }
                }
            }
        },
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.inheritTheme"),
            description = "如果不设置 NativeConfigProvider 的主题，则默认继承外面的主题。",
            code = { """
                NativeConfigProvider(config = NativeConfig(palette = darkPalette)) {
                    NativeConfigProvider(config = NativeConfig()) {
                        NativeTag { NativeTagText("噢") }
                    }
                }
            """.trimIndent() },
        ) {
            NativeConfigProvider(config = NativeConfig(palette = ConfigProviderDemoDarkPalette)) {
                NativeConfigProvider(config = NativeConfig()) {
                    val scopedPalette = NativeThemeDefaults.palette
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(scopedPalette.card, RoundedCornerShape(4.dp))
                            .border(1.dp, scopedPalette.border, RoundedCornerShape(4.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NativeTag(type = NativeTagType.Primary) {
                            Text(demoText("噢"))
                        }
                        Text(
                            text = demoText("内部 provider 继承了外层深色主题。"),
                            color = scopedPalette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        },
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.locale"),
            description = "设置 NativeConfigProvider 内部组件的语言。",
            code = { """
                var localeTag by remember { mutableStateOf("zh-CN") }
                val locale = NativeLocale.forLocaleTag(localeTag)
                
                NativeConfigProvider(config = NativeConfig(locale = locale)) {
                    NativeTextField(value = value, onValueChange = { value = it })
                    NativeDatePicker()
                    NativeTimePicker()
                    NativeSelect(
                        options = emptyList(),
                        value = null,
                        onValueChange = {},
                        showOnFocus = true
                    )
                }
            """.trimIndent() },
        ) {
            var localeTag by remember { mutableStateOf(activeLocale.localeTag) }
            val scopedLocale = NativeLocale.forLocaleTag(localeTag)
            var inputValue by remember { mutableStateOf("") }
            var count by remember { mutableIntStateOf(0) }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DocDemoRow {
                    NativeButton(
                        text = activeLocale.t("demo.configProvider.buttons.zhCN"),
                        type = if (localeTag == "zh-CN") NativeButtonType.Primary else NativeButtonType.Default,
                        level = if (localeTag == "zh-CN") NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                        onClick = { localeTag = "zh-CN" },
                    )
                    NativeButton(
                        text = activeLocale.t("demo.configProvider.buttons.enUS"),
                        type = if (localeTag == "en-US") NativeButtonType.Primary else NativeButtonType.Default,
                        level = if (localeTag == "en-US") NativeButtonLevel.Solid else NativeButtonLevel.Secondary,
                        onClick = { localeTag = "en-US" },
                    )
                }
                NativeConfigProvider(config = NativeConfig(locale = scopedLocale)) {
                    val locale = NativeThemeDefaults.locale
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = locale.t("demo.language.current", mapOf("locale" to locale.localeTag)),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.width(180.dp)) {
                                NativeTextField(
                                    value = inputValue,
                                    onValueChange = { inputValue = it },
                                )
                            }
                            Box(modifier = Modifier.width(180.dp)) {
                                NativeSelect(
                                    options = emptyList(),
                                    value = null,
                                    onValueChange = {},
                                    showOnFocus = true,
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.width(180.dp)) {
                                NativeDatePicker()
                            }
                            Box(modifier = Modifier.width(180.dp)) {
                                NativeTimePicker()
                            }
                        }
                        DocDemoRow {
                            NativeButton(text = "+", level = NativeButtonLevel.Secondary, onClick = {
                                count += 1
                            })
                            NativeButton(text = locale.t("demo.i18n.actions.clear"), level = NativeButtonLevel.Secondary, onClick = {
                                count = 0
                            })
                        }
                        Text(
                            text = locale.t("demo.i18n.selectedSummary", mapOf("count" to count)),
                            color = palette.text,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        },
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.themeOverrides"),
            description = "通过 themeOverrides 覆盖主题变量。",
            code = { """
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            paletteOverrides = NativePaletteOverrides(primary = Color(0xFF8A2BE2)),
                            metricsOverrides = NativeMetricsOverrides(radiusMedium = 12.dp)
                        )
                    )
                ) { ... }
            """.trimIndent() },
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
                        radiusSmall = 8.dp,
                        radiusMedium = 12.dp,
                        radiusLarge = 14.dp,
                    ),
                )
            }
            NativeConfigProvider(config = NativeConfig(themeOverrides = overrides)) {
                var input by remember { mutableStateOf("") }
                var selected by remember { mutableStateOf<String?>(null) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DocDemoRow {
                        NativeButton(text = demoText("按钮"), type = NativeButtonType.Primary) {}
                        NativeButton(text = demoText("按钮"), level = NativeButtonLevel.Secondary) {}
                    }
                    NativeTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.width(220.dp),
                    )
                    NativeSelect(
                        options = selectOptions,
                        value = selected,
                        onValueChange = { selected = it },
                        modifier = Modifier.width(220.dp),
                    )
                }
            }
        },
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.messageFormat"),
            description = "语言包中的消息由 ICU4J MessageFormat 格式化，可以使用参数、plural 和 select。",
            code = { """
                val locale = NativeThemeDefaults.locale
                locale.t(
                    key = "demo.i18n.selectedSummary",
                    args = mapOf("count" to count)
                )
                locale.t(
                    key = "demo.i18n.status",
                    args = mapOf("status" to status)
                )
            """.trimIndent() },
        ) {
            var count by remember { mutableIntStateOf(0) }
            var status by remember { mutableStateOf("success") }
            val locale = NativeThemeDefaults.locale
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DocDemoRow {
                    NativeButton(text = "-", level = NativeButtonLevel.Secondary, onClick = {
                        count = (count - 1).coerceAtLeast(0)
                    })
                    NativeButton(text = "+", level = NativeButtonLevel.Secondary, onClick = {
                        count += 1
                    })
                    NativeButton(text = locale.t("demo.i18n.actions.success"), level = NativeButtonLevel.Secondary, onClick = {
                        status = "success"
                    })
                    NativeButton(text = locale.t("demo.i18n.actions.warning"), level = NativeButtonLevel.Secondary, onClick = {
                        status = "warning"
                    })
                }
                Text(
                    text = locale.t("demo.i18n.selectedSummary", mapOf("count" to count)),
                    color = palette.text,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = locale.t("demo.i18n.status", mapOf("status" to status)),
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }
        },
        DocDemoCardSpec(
            title = activeLocale.t("demo.configProvider.cards.jsonBundle"),
            description = "应用侧可以用 JSON 创建局部语言包。",
            code = { """
                val json = ${'"'}${'"'}${'"'}
                    {
                      "name": "en-US",
                      "input": { "placeholder": "JSON placeholder: {name}" },
                      "demo": {
                        "i18n": {
                          "selectedSummary": "{count, plural, =0 {No custom item} one {# custom item} other {# custom items}}"
                        }
                      }
                    }
                ${'"'}${'"'}${'"'}.trimIndent()
                val locale = NativeLocale.fromJson("en-US", json)
                
                NativeConfigProvider(config = NativeConfig(locale = locale)) {
                    NativeTextField(value = value, onValueChange = { value = it })
                }
            """.trimIndent() },
        ) {
            val json = remember {
                """
                    {
                      "name": "en-US",
                      "input": { "placeholder": "JSON placeholder: {name}" },
                      "demo": {
                        "i18n": {
                          "selectedSummary": "{count, plural, =0 {No custom item} one {# custom item} other {# custom items}}"
                        }
                      }
                    }
                """.trimIndent()
            }
            val locale = remember(json) { NativeLocale.fromJson("en-US", json) }
            var value by remember { mutableStateOf("") }
            var count by remember { mutableIntStateOf(0) }
            NativeConfigProvider(config = NativeConfig(locale = locale)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NativeTextField(
                        value = value,
                        onValueChange = { value = it },
                        placeholder = NativeThemeDefaults.locale.t(
                            "input.placeholder",
                            mapOf("name" to "Native UI"),
                        ),
                    )
                    DocDemoRow {
                        NativeButton(text = "+", level = NativeButtonLevel.Secondary, onClick = {
                            count += 1
                        })
                        NativeButton(text = NativeThemeDefaults.locale.t("demo.i18n.actions.clear"), level = NativeButtonLevel.Secondary, onClick = {
                            count = 0
                        })
                    }
                    Text(
                        text = NativeThemeDefaults.locale.t(
                            "demo.i18n.selectedSummary",
                            mapOf("count" to count),
                        ),
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        },
    )
}
