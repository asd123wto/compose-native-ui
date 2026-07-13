package xyz.labmem.compose.nativeui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.i18n.NativeI18nRegistry
import xyz.labmem.compose.nativeui.i18n.NativeMessageFormat
import xyz.labmem.compose.nativeui.i18n.nativeFormatMessageFallback
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for NativeConfig merge and locale fallback behavior.
 *
 * @author ltty
 */
class NativeConfigTest {
    @Test
    fun themeOverridesReplaceOnlyProvidedTokens() {
        val resolved = baseResolvedConfig().merge(
            NativeConfig(
                themeOverrides = NativeThemeOverrides(
                    paletteOverrides = NativePaletteOverrides(primary = Color.Red),
                    metricsOverrides = NativeMetricsOverrides(heightMedium = 42.dp),
                    motionOverrides = NativeMotionOverrides(durationFast = 99, durationSlow = 999),
                ),
            ),
        )

        assertEquals(Color.Red, resolved.palette.primary)
        assertEquals(LightPalette.text, resolved.palette.text)
        assertEquals(42.dp, resolved.metrics.heightMedium)
        assertEquals(DefaultMetrics.heightSmall, resolved.metrics.heightSmall)
        assertEquals(99, resolved.motion.durationFast)
        assertEquals(DefaultMotion.durationMid, resolved.motion.durationMid)
        assertEquals(999, resolved.motion.durationSlow)
    }

    @Test
    fun componentDefaultsMergeWithProviderPriority() {
        val resolved = baseResolvedConfig(
            componentDefaults = NativeComponentDefaults(
                input = NativeInputDefaults(size = NativeSize.Small, clearable = false),
                autoComplete = NativeAutoCompleteDefaults(size = NativeSize.Small, clearable = false),
                form = NativeFormDefaults(size = NativeSize.Small, showFeedback = true),
                checkbox = NativeSizeComponentDefaults(size = NativeSize.Small),
                descriptions = NativeSizeComponentDefaults(size = NativeSize.Small),
            ),
        ).merge(
            NativeConfig(
                componentDefaults = NativeComponentDefaults(
                    input = NativeInputDefaults(clearable = true),
                autoComplete = NativeAutoCompleteDefaults(clearable = true),
                form = NativeFormDefaults(showFeedback = false, showLabel = false),
                checkbox = NativeSizeComponentDefaults(size = NativeSize.Large),
                descriptions = NativeSizeComponentDefaults(size = NativeSize.Large),
                ),
            ),
        )

        assertEquals(NativeSize.Small, resolved.componentDefaults.input?.size)
        assertEquals(true, resolved.componentDefaults.input?.clearable)
        assertEquals(NativeSize.Small, resolved.componentDefaults.autoComplete?.size)
        assertEquals(true, resolved.componentDefaults.autoComplete?.clearable)
        assertEquals(NativeSize.Small, resolved.componentDefaults.form?.size)
        assertEquals(false, resolved.componentDefaults.form?.showFeedback)
        assertEquals(false, resolved.componentDefaults.form?.showLabel)
        assertEquals(NativeSize.Large, resolved.componentDefaults.checkbox?.size)
        assertEquals(NativeSize.Large, resolved.componentDefaults.descriptions?.size)
    }

    @Test
    fun tooltipThemeOverrideDoesNotMutateSliderTooltipTokens() {
        val base = baseResolvedConfig()
        val resolved = base.merge(
            NativeConfig(
                themeOverrides = NativeThemeOverrides(
                    componentThemeOverrides = NativeComponentThemeOverrides(
                        tooltip = { it.copy(color = Color.Red) },
                    ),
                ),
            ),
        )

        assertEquals(Color.Red, resolved.semantic.tooltip.color)
        assertEquals(base.semantic.slider.tooltipBackground, resolved.semantic.slider.tooltipBackground)
    }

    @Test
    fun localeCanBeReplacedByProviderConfig() {
        val resolved = baseResolvedConfig().merge(
            NativeConfig(
                locale = NativeLocale.fromJson(
                    localeTag = "en-X",
                    json = """
                        {
                          "name": "en-X",
                          "input": { "placeholder": "Type here" },
                          "empty": { "description": "Nothing here" },
                          "global": { "loading": "Loading" },
                          "colorPicker": { "nativeChooserTitle": "Choose color" },
                          "select": { "placeholder": "Pick one" },
                          "cascader": { "placeholder": "Pick path" }
                        }
                    """.trimIndent(),
                ),
            ),
        )

        assertEquals("Type here", resolved.locale.inputPlaceholder)
        assertEquals("Nothing here", resolved.locale.emptyDescription)
        assertEquals("Loading", resolved.locale.loadingText)
        assertEquals("Choose color", resolved.locale.colorPickerNativeChooserTitle)
        assertEquals("Pick one", resolved.locale.selectPlaceholder)
        assertEquals("Pick path", resolved.locale.cascaderPlaceholder)
    }

    @Test
    fun localeFactoriesExposeEnglishPreset() {
        val locale = NativeLocale.enUS()

        assertEquals("Please Input", locale.inputPlaceholder)
        assertEquals("Please Select", locale.selectPlaceholder)
        assertEquals("No Data", locale.emptyDescription)
        assertEquals("Loading", locale.loadingText)
        assertEquals("Undo", locale.t("global.undo"))
        assertEquals("Redo", locale.t("global.redo"))
        assertEquals("Confirm", locale.dialogConfirmText)
        assertEquals("Select Time", locale.timePickerPlaceholderText)
        assertEquals("Clear", locale.timePickerClearText)
        assertEquals("Now", locale.timePickerNowText)
        assertEquals("OK", locale.timePickerConfirmText)
        assertEquals("en-US", locale.date.localeTag)
        assertEquals("Select Date", locale.date.datePlaceholder)
        assertEquals("Now", locale.date.nowText)
    }

    @Test
    fun officialMessageFormatSupportsArgumentsPluralAndSelect() {
        val pattern = "{name}: {count, plural, =0 {none} one {# item} other {# items}} / {status, select, success {ok} other {fallback}}"

        assertEquals(
            "List: none / ok",
            NativeMessageFormat.format(
                pattern = pattern,
                args = mapOf("name" to "List", "count" to 0, "status" to "success"),
                localeTag = "en-US",
            ),
        )
        assertEquals(
            "List: 2 items / fallback",
            NativeMessageFormat.format(
                pattern = pattern,
                args = mapOf("name" to "List", "count" to 2, "status" to "unknown"),
                localeTag = "en-US",
            ),
        )
    }

    @Test
    fun messageFormatFallbackSupportsArgumentsPluralAndSelect() {
        val pattern = "{name}: {count, plural, =0 {none} one {# item} other {# items}} / {status, select, success {ok} other {fallback}}"

        assertEquals(
            "List: 2 items / fallback",
            nativeFormatMessageFallback(
                pattern = pattern,
                args = mapOf("name" to "List", "count" to 2, "status" to "unknown"),
                localeTag = "en-US",
            ),
        )
    }

    @Test
    fun registryMergesFrameworkAndApplicationBundlesDynamically() {
        try {
            NativeI18nRegistry.clear()
            NativeI18nRegistry.registerJson(
                localeTag = "en-US",
                namespace = "demo",
                json = """
                    {
                      "name": "en-US",
                      "demo": {
                        "summary": "{count, plural, =0 {No demo item} one {# demo item} other {# demo items}}"
                      }
                    }
                """.trimIndent(),
            )

            val locale = NativeLocale.forLocaleTag("en-US")

            assertEquals("Please Input", locale.inputPlaceholder)
            assertEquals(
                "2 demo items",
                locale.t("demo.summary", mapOf("count" to 2)),
            )
        } finally {
            NativeI18nRegistry.clear()
        }
    }

    private fun baseResolvedConfig(
        componentDefaults: NativeComponentDefaults = NativeComponentDefaults(),
    ): NativeResolvedConfig {
        return resolveNativeConfig(
            palette = LightPalette,
            metrics = DefaultMetrics,
            motion = DefaultMotion,
            themeOverrides = NativeThemeOverrides(),
            componentDefaults = componentDefaults,
            locale = NativeLocale(),
        )
    }
}
