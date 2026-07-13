package xyz.labmem.compose.nativeui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import xyz.labmem.compose.nativeui.components.NativeCodeHighlighter
import xyz.labmem.compose.nativeui.components.NativeTabsSize
import xyz.labmem.compose.nativeui.components.NativeTabsTrigger
import xyz.labmem.compose.nativeui.components.NativeTabsType
import xyz.labmem.compose.nativeui.core.NativeCardSize
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.i18n.NativeI18nBundle
import xyz.labmem.compose.nativeui.i18n.NativeI18nBundles

/**
 * @author ltty
 */
@Immutable
data class NativePaletteOverrides(
    val body: Color? = null,
    val card: Color? = null,
    val cardAlt: Color? = null,
    val cardPressed: Color? = null,
    val border: Color? = null,
    val borderHover: Color? = null,
    val text: Color? = null,
    val textMuted: Color? = null,
    val textDisabled: Color? = null,
    val primary: Color? = null,
    val primaryHover: Color? = null,
    val primaryPressed: Color? = null,
    val primarySuppl: Color? = null,
    val info: Color? = null,
    val success: Color? = null,
    val warning: Color? = null,
    val error: Color? = null,
    val shadow: Color? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeMetricsOverrides(
    val radiusTiny: Dp? = null,
    val radiusSmall: Dp? = null,
    val radiusMedium: Dp? = null,
    val radiusLarge: Dp? = null,
    val heightTiny: Dp? = null,
    val heightSmall: Dp? = null,
    val heightMedium: Dp? = null,
    val heightLarge: Dp? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeMotionOverrides(
    val durationFast: Int? = null,
    val durationMid: Int? = null,
    val durationSlow: Int? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeComponentThemeOverrides(
    val button: ((NativeButtonTokens) -> NativeButtonTokens)? = null,
    val input: ((NativeInputTokens) -> NativeInputTokens)? = null,
    val select: ((NativeSelectTokens) -> NativeSelectTokens)? = null,
    val tag: ((NativeTagTokens) -> NativeTagTokens)? = null,
    val dropdown: ((NativeDropdownTokens) -> NativeDropdownTokens)? = null,
    val menu: ((NativeMenuTokens) -> NativeMenuTokens)? = null,
    val switch: ((NativeSwitchTokens) -> NativeSwitchTokens)? = null,
    val slider: ((NativeSliderTokens) -> NativeSliderTokens)? = null,
    val checkbox: ((NativeCheckboxTokens) -> NativeCheckboxTokens)? = null,
    val radio: ((NativeRadioTokens) -> NativeRadioTokens)? = null,
    val rate: ((NativeRateTokens) -> NativeRateTokens)? = null,
    val tabs: ((NativeTabsTokens) -> NativeTabsTokens)? = null,
    val message: ((NativeMessageTokens) -> NativeMessageTokens)? = null,
    val notification: ((NativeNotificationTokens) -> NativeNotificationTokens)? = null,
    val dialog: ((NativeDialogTokens) -> NativeDialogTokens)? = null,
    val modal: ((NativeModalTokens) -> NativeModalTokens)? = null,
    val drawer: ((NativeDrawerTokens) -> NativeDrawerTokens)? = null,
    val popover: ((NativePopoverTokens) -> NativePopoverTokens)? = null,
    val tooltip: ((NativeTooltipTokens) -> NativeTooltipTokens)? = null,
    val popconfirm: ((NativePopconfirmTokens) -> NativePopconfirmTokens)? = null,
    val split: ((NativeSplitTokens) -> NativeSplitTokens)? = null,
    val tree: ((NativeTreeTokens) -> NativeTreeTokens)? = null,
    val transfer: ((NativeTransferTokens) -> NativeTransferTokens)? = null,
    val upload: ((NativeUploadTokens) -> NativeUploadTokens)? = null,
    val scrollbar: ((NativeScrollbarTokens) -> NativeScrollbarTokens)? = null,
    val card: ((NativeCardTokens) -> NativeCardTokens)? = null,
    val skeleton: ((NativeSkeletonTokens) -> NativeSkeletonTokens)? = null,
    val carousel: ((NativeCarouselTokens) -> NativeCarouselTokens)? = null,
    val gradientText: ((NativeGradientTextTokens) -> NativeGradientTextTokens)? = null,
    val highlight: ((NativeHighlightTokens) -> NativeHighlightTokens)? = null,
    val pageHeader: ((NativePageHeaderTokens) -> NativePageHeaderTokens)? = null,
    val watermark: ((NativeWatermarkTokens) -> NativeWatermarkTokens)? = null,
    val backTop: ((NativeBackTopTokens) -> NativeBackTopTokens)? = null,
    val floatButton: ((NativeFloatButtonTokens) -> NativeFloatButtonTokens)? = null,
    val breadcrumb: ((NativeBreadcrumbTokens) -> NativeBreadcrumbTokens)? = null,
    val anchor: ((NativeAnchorTokens) -> NativeAnchorTokens)? = null,
    val avatar: ((NativeAvatarTokens) -> NativeAvatarTokens)? = null,
    val divider: ((NativeDividerTokens) -> NativeDividerTokens)? = null,
    val thing: ((NativeThingTokens) -> NativeThingTokens)? = null,
    val descriptions: ((NativeDescriptionsTokens) -> NativeDescriptionsTokens)? = null,
    val statistic: ((NativeStatisticTokens) -> NativeStatisticTokens)? = null,
    val timeline: ((NativeTimelineTokens) -> NativeTimelineTokens)? = null,
    val steps: ((NativeStepsTokens) -> NativeStepsTokens)? = null,
    val loadingBar: ((NativeLoadingBarTokens) -> NativeLoadingBarTokens)? = null,
    val code: ((NativeCodeTokens) -> NativeCodeTokens)? = null,
    val log: ((NativeLogTokens) -> NativeLogTokens)? = null,
    val qrCode: ((NativeQRCodeTokens) -> NativeQRCodeTokens)? = null,
    val calendar: ((NativeCalendarTokens) -> NativeCalendarTokens)? = null,
    val pagination: ((NativePaginationTokens) -> NativePaginationTokens)? = null,
    val table: ((NativeTableTokens) -> NativeTableTokens)? = null,
    val dataTable: ((NativeDataTableTokens) -> NativeDataTableTokens)? = null,
    val collapse: ((NativeCollapseTokens) -> NativeCollapseTokens)? = null,
    val list: ((NativeListTokens) -> NativeListTokens)? = null,
    val badge: ((NativeBadgeTokens) -> NativeBadgeTokens)? = null,
    val result: ((NativeResultTokens) -> NativeResultTokens)? = null,
    val progress: ((NativeProgressTokens) -> NativeProgressTokens)? = null,
    val alert: ((NativeAlertTokens) -> NativeAlertTokens)? = null,
    val typography: ((NativeTypographyTokens) -> NativeTypographyTokens)? = null,
    val heatmap: ((NativeHeatmapTokens) -> NativeHeatmapTokens)? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeThemeOverrides(
    val paletteOverrides: NativePaletteOverrides? = null,
    val metricsOverrides: NativeMetricsOverrides? = null,
    val motionOverrides: NativeMotionOverrides? = null,
    val componentThemeOverrides: NativeComponentThemeOverrides? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeButtonDefaults(
    val size: NativeSize? = null,
    val bordered: Boolean? = null,
    val strong: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeInputDefaults(
    val size: NativeSize? = null,
    val bordered: Boolean? = null,
    val clearable: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeAutoCompleteDefaults(
    val size: NativeSize? = null,
    val bordered: Boolean? = null,
    val clearable: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeSelectDefaults(
    val size: NativeSize? = null,
    val clearable: Boolean? = null,
    val consistentMenuWidth: Boolean? = null,
    val bordered: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTagDefaults(
    val size: NativeSize? = null,
    val bordered: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTabsDefaults(
    val size: NativeTabsSize? = null,
    val type: NativeTabsType? = null,
    val trigger: NativeTabsTrigger? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDialogDefaults(
    val closable: Boolean? = null,
    val closeOnEsc: Boolean? = null,
    val closeOnClickOutside: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeMessageDefaults(
    val closable: Boolean? = null,
    val durationMillis: Long? = null,
    val keepAliveOnHover: Boolean? = null,
    val max: Int? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeNotificationDefaults(
    val closable: Boolean? = null,
    val keepAliveOnHover: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeMenuDefaults(
    val inverted: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTransferDefaults(
    val size: NativeSize? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDropdownDefaults(
    val inverted: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeFormDefaults(
    val inline: Boolean? = null,
    val size: NativeSize? = null,
    val disabled: Boolean? = null,
    val showFeedback: Boolean? = null,
    val showLabel: Boolean? = null,
    val showRequireMark: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCardDefaults(
    val size: NativeCardSize? = null,
    val bordered: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeSkeletonDefaults(
    val size: NativeSize? = null,
    val animated: Boolean? = null,
    val sharp: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeAvatarDefaults(
    val size: NativeSize? = null,
    val round: Boolean? = null,
    val bordered: Boolean? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeSizeComponentDefaults(
    val size: NativeSize? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDynamicInputDefaults(
    val buttonSize: NativeSize? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeComponentDefaults(
    val button: NativeButtonDefaults? = null,
    val input: NativeInputDefaults? = null,
    val autoComplete: NativeAutoCompleteDefaults? = null,
    val select: NativeSelectDefaults? = null,
    val tag: NativeTagDefaults? = null,
    val tabs: NativeTabsDefaults? = null,
    val dialog: NativeDialogDefaults? = null,
    val message: NativeMessageDefaults? = null,
    val notification: NativeNotificationDefaults? = null,
    val menu: NativeMenuDefaults? = null,
    val transfer: NativeTransferDefaults? = null,
    val dropdown: NativeDropdownDefaults? = null,
    val form: NativeFormDefaults? = null,
    val checkbox: NativeSizeComponentDefaults? = null,
    val radio: NativeSizeComponentDefaults? = null,
    val switch: NativeSizeComponentDefaults? = null,
    val slider: NativeSizeComponentDefaults? = null,
    val dynamicInput: NativeDynamicInputDefaults? = null,
    val dynamicTags: NativeSizeComponentDefaults? = null,
    val inputOtp: NativeSizeComponentDefaults? = null,
    val colorPicker: NativeSizeComponentDefaults? = null,
    val rate: NativeSizeComponentDefaults? = null,
    val descriptions: NativeSizeComponentDefaults? = null,
    val card: NativeCardDefaults? = null,
    val skeleton: NativeSkeletonDefaults? = null,
    val avatar: NativeAvatarDefaults? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDateLocale(
    val bundle: NativeI18nBundle = NativeI18nBundles.zhCN,
) {
    val localeTag: String
        get() = bundle.localeTag
    val datePlaceholder: String
        get() = t("datePicker.datePlaceholder", "选择日期")
    val datetimePlaceholder: String
        get() = t("datePicker.datetimePlaceholder", "选择日期时间")
    val dateRangeStartPlaceholder: String
        get() = t("datePicker.dateRangeStartPlaceholder", "开始日期")
    val dateRangeEndPlaceholder: String
        get() = t("datePicker.dateRangeEndPlaceholder", "结束日期")
    val datetimeRangeStartPlaceholder: String
        get() = t("datePicker.datetimeRangeStartPlaceholder", "开始日期时间")
    val datetimeRangeEndPlaceholder: String
        get() = t("datePicker.datetimeRangeEndPlaceholder", "结束日期时间")
    val monthPlaceholder: String
        get() = t("datePicker.monthPlaceholder", "选择月份")
    val monthRangeStartPlaceholder: String
        get() = t("datePicker.monthRangeStartPlaceholder", "开始月份")
    val monthRangeEndPlaceholder: String
        get() = t("datePicker.monthRangeEndPlaceholder", "结束月份")
    val yearPlaceholder: String
        get() = t("datePicker.yearPlaceholder", "选择年份")
    val yearRangeStartPlaceholder: String
        get() = t("datePicker.yearRangeStartPlaceholder", "开始年份")
    val yearRangeEndPlaceholder: String
        get() = t("datePicker.yearRangeEndPlaceholder", "结束年份")
    val quarterPlaceholder: String
        get() = t("datePicker.quarterPlaceholder", "选择季度")
    val quarterRangeStartPlaceholder: String
        get() = t("datePicker.quarterRangeStartPlaceholder", "开始季度")
    val quarterRangeEndPlaceholder: String
        get() = t("datePicker.quarterRangeEndPlaceholder", "结束季度")
    val weekPlaceholder: String
        get() = t("datePicker.weekPlaceholder", "选择周")
    val timePlaceholder: String
        get() = t("timePicker.placeholder", "请选择时间")
    val clearText: String
        get() = t("datePicker.clear", "清除")
    val nowText: String
        get() = t("datePicker.now", "此刻")
    val todayText: String
        get() = t("datePicker.today", "今天")
    val confirmText: String
        get() = t("datePicker.confirm", "确认")
    val timeLabel: String
        get() = t("datePicker.timeLabel", "时间")
    val startTimeLabel: String
        get() = t("datePicker.startTimeLabel", "开始时间")
    val endTimeLabel: String
        get() = t("datePicker.endTimeLabel", "结束时间")
    val previousYearText: String
        get() = t("datePicker.previousYear", "上一年")
    val previousMonthText: String
        get() = t("datePicker.previousMonth", "上个月")
    val nextMonthText: String
        get() = t("datePicker.nextMonth", "下个月")
    val nextYearText: String
        get() = t("datePicker.nextYear", "下一年")

    val dateFormat: String
        get() = t("datePicker.dateFormat", "yyyy-MM-dd")
    val yearFormat: String
        get() = t("datePicker.yearFormat", if (localeTag.startsWith("zh") || localeTag == "ja-JP" || localeTag == "ko-KR") "yyyy年" else "yyyy")
    val monthFormat: String
        get() = t("datePicker.monthFormat", "MMM")
    val dayFormat: String
        get() = t("datePicker.dayFormat", "eeeeee")
    val monthBeforeYear: Boolean
        get() = t(
            "datePicker.monthBeforeYear",
            if (localeTag.startsWith("zh") || localeTag == "ja-JP" || localeTag == "ko-KR") "false" else "true",
        ).toBooleanStrictOrNull() ?: false
    val firstDayOfWeek: Int
        get() = t("datePicker.firstDayOfWeek", if (localeTag == "en-US") "6" else "0")
            .toIntOrNull()
            ?.coerceIn(0, 6)
            ?: 0

    private fun t(key: String, fallback: String): String {
        return bundle.message(key = key, fallback = fallback)
    }

    companion object {
        fun zhCN(): NativeDateLocale = NativeDateLocale(NativeI18nBundles.zhCN)

        fun enUS(): NativeDateLocale = NativeDateLocale(NativeI18nBundles.enUS)

        fun fromJson(localeTag: String, json: String): NativeDateLocale {
            return NativeDateLocale(NativeI18nBundle.fromJson(localeTag, json))
        }
    }
}

/**
 * @author ltty
 */
@Immutable
data class NativeLocale(
    val bundle: NativeI18nBundle = NativeI18nBundles.zhCN,
) {
    val localeTag: String
        get() = bundle.localeTag
    val inputPlaceholder: String
        get() = t("input.placeholder", fallback = "请输入")
    val inputNumberPlaceholder: String
        get() = t("inputNumber.placeholder", fallback = "请输入")
    val selectPlaceholder: String
        get() = t("select.placeholder", fallback = "请选择")
    val cascaderPlaceholder: String
        get() = t("cascader.placeholder", fallback = "请选择")
    val emptyDescription: String
        get() = t("empty.description", fallback = "无数据")
    val notFoundText: String
        get() = t("select.notFound", fallback = "暂无匹配")
    val loadingText: String
        get() = t("global.loading", fallback = "加载中")
    val dialogConfirmText: String
        get() = t("dialog.confirm", fallback = "确认")
    val dialogCancelText: String
        get() = t("dialog.cancel", fallback = "取消")
    val colorPickerConfirmText: String
        get() = t("colorPicker.confirm", fallback = "确认")
    val colorPickerClearText: String
        get() = t("colorPicker.clear", fallback = "清除")
    val colorPickerNativeChooserTitle: String
        get() = t("colorPicker.nativeChooserTitle", fallback = "选择颜色")
    val timePickerPlaceholderText: String
        get() = t("timePicker.placeholder", fallback = "请选择时间")
    val timePickerClearText: String
        get() = t("timePicker.clear", fallback = "清除")
    val timePickerNowText: String
        get() = t("timePicker.now", fallback = "此刻")
    val timePickerConfirmText: String
        get() = t("timePicker.confirm", fallback = "确认")
    val dataTableFilterConfirmText: String
        get() = t("dataTable.filterConfirm", fallback = "确认")
    val dataTableFilterResetText: String
        get() = t("dataTable.filterReset", fallback = "重置")
    val paginationGotoText: String
        get() = t("pagination.goto", fallback = "跳至")
    val paginationSelectionSuffixText: String
        get() = t("pagination.selectionSuffix", fallback = "页")
    val backTopLabelText: String
        get() = t("backTop.label", fallback = "回到顶部")
    val transferSelectAllText: String
        get() = t("transfer.selectAll", fallback = "全选")
    val transferUnselectAllText: String
        get() = t("transfer.unselectAll", fallback = "取消全选")
    val transferClearAllText: String
        get() = t("transfer.clearAll", fallback = "清除")
    val uploadButtonText: String
        get() = t("upload.buttonText", fallback = "上传文件")
    val uploadFileDialogTitle: String
        get() = t("upload.fileDialogTitle", fallback = "选择文件")
    val dynamicInputCreateText: String
        get() = t("dynamicInput.create", fallback = "添加")
    val date: NativeDateLocale
        get() = NativeDateLocale(bundle)

    fun t(
        key: String,
        args: Map<String, Any?> = emptyMap(),
        fallback: String? = null,
    ): String {
        return bundle.message(key = key, args = args, fallback = fallback)
    }

    fun createOptionLabel(value: String): String {
        return t("select.createOption", args = mapOf("value" to value), fallback = "创建选项：$value")
    }

    fun transferTotalText(count: Int): String {
        return t("transfer.total", args = mapOf("count" to count), fallback = "共 $count 项")
    }

    fun transferSelectedText(count: Int): String {
        return t("transfer.selected", args = mapOf("count" to count), fallback = "已选 $count 项")
    }

    companion object {
        fun zhCN(): NativeLocale = NativeLocale(NativeI18nBundles.zhCN)

        fun enUS(): NativeLocale = NativeLocale(NativeI18nBundles.enUS)

        fun forLocaleTag(localeTag: String): NativeLocale = NativeLocale(
            NativeI18nBundles.forLocaleTag(localeTag),
        )

        fun fromJson(localeTag: String, json: String): NativeLocale {
            return NativeLocale(NativeI18nBundle.fromJson(localeTag, json))
        }
    }
}

/**
 * @author ltty
 */
@Immutable
data class NativeConfig(
    val palette: NativePalette? = null,
    val metrics: NativeMetrics? = null,
    val motion: NativeMotion? = null,
    val themeOverrides: NativeThemeOverrides? = null,
    val componentDefaults: NativeComponentDefaults? = null,
    val locale: NativeLocale? = null,
    val codeHighlighter: NativeCodeHighlighter? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeResolvedConfig(
    val palette: NativePalette,
    val metrics: NativeMetrics,
    val motion: NativeMotion,
    val semantic: NativeSemanticTokens,
    val themeOverrides: NativeThemeOverrides,
    val componentDefaults: NativeComponentDefaults,
    val locale: NativeLocale,
    val codeHighlighter: NativeCodeHighlighter?,
)

internal fun NativePalette.applyOverrides(overrides: NativePaletteOverrides?): NativePalette {
    if (overrides == null) return this
    return copy(
        body = overrides.body ?: body,
        card = overrides.card ?: card,
        cardAlt = overrides.cardAlt ?: cardAlt,
        cardPressed = overrides.cardPressed ?: cardPressed,
        border = overrides.border ?: border,
        borderHover = overrides.borderHover ?: borderHover,
        text = overrides.text ?: text,
        textMuted = overrides.textMuted ?: textMuted,
        textDisabled = overrides.textDisabled ?: textDisabled,
        primary = overrides.primary ?: primary,
        primaryHover = overrides.primaryHover ?: primaryHover,
        primaryPressed = overrides.primaryPressed ?: primaryPressed,
        primarySuppl = overrides.primarySuppl ?: primarySuppl,
        info = overrides.info ?: info,
        success = overrides.success ?: success,
        warning = overrides.warning ?: warning,
        error = overrides.error ?: error,
        shadow = overrides.shadow ?: shadow,
    )
}

internal fun NativeMetrics.applyOverrides(overrides: NativeMetricsOverrides?): NativeMetrics {
    if (overrides == null) return this
    return copy(
        radiusTiny = overrides.radiusTiny ?: radiusTiny,
        radiusSmall = overrides.radiusSmall ?: radiusSmall,
        radiusMedium = overrides.radiusMedium ?: radiusMedium,
        radiusLarge = overrides.radiusLarge ?: radiusLarge,
        heightTiny = overrides.heightTiny ?: heightTiny,
        heightSmall = overrides.heightSmall ?: heightSmall,
        heightMedium = overrides.heightMedium ?: heightMedium,
        heightLarge = overrides.heightLarge ?: heightLarge,
    )
}

internal fun NativeMotion.applyOverrides(overrides: NativeMotionOverrides?): NativeMotion {
    if (overrides == null) return this
    return copy(
        durationFast = overrides.durationFast ?: durationFast,
        durationMid = overrides.durationMid ?: durationMid,
        durationSlow = overrides.durationSlow ?: durationSlow,
    )
}

private fun <T> chainOverrides(
    parent: ((T) -> T)?,
    child: ((T) -> T)?,
): ((T) -> T)? {
    return when {
        parent == null -> child
        child == null -> parent
        else -> { value -> child(parent(value)) }
    }
}

internal fun NativeComponentThemeOverrides.merge(other: NativeComponentThemeOverrides?): NativeComponentThemeOverrides {
    if (other == null) return this
    return copy(
        button = chainOverrides(button, other.button),
        input = chainOverrides(input, other.input),
        select = chainOverrides(select, other.select),
        tag = chainOverrides(tag, other.tag),
        dropdown = chainOverrides(dropdown, other.dropdown),
        menu = chainOverrides(menu, other.menu),
        switch = chainOverrides(switch, other.switch),
        slider = chainOverrides(slider, other.slider),
        checkbox = chainOverrides(checkbox, other.checkbox),
        radio = chainOverrides(radio, other.radio),
        rate = chainOverrides(rate, other.rate),
        tabs = chainOverrides(tabs, other.tabs),
        message = chainOverrides(message, other.message),
        notification = chainOverrides(notification, other.notification),
        dialog = chainOverrides(dialog, other.dialog),
        modal = chainOverrides(modal, other.modal),
        drawer = chainOverrides(drawer, other.drawer),
        popover = chainOverrides(popover, other.popover),
        tooltip = chainOverrides(tooltip, other.tooltip),
        popconfirm = chainOverrides(popconfirm, other.popconfirm),
        split = chainOverrides(split, other.split),
        tree = chainOverrides(tree, other.tree),
        transfer = chainOverrides(transfer, other.transfer),
        upload = chainOverrides(upload, other.upload),
        scrollbar = chainOverrides(scrollbar, other.scrollbar),
        card = chainOverrides(card, other.card),
        skeleton = chainOverrides(skeleton, other.skeleton),
        carousel = chainOverrides(carousel, other.carousel),
        gradientText = chainOverrides(gradientText, other.gradientText),
        highlight = chainOverrides(highlight, other.highlight),
        pageHeader = chainOverrides(pageHeader, other.pageHeader),
        watermark = chainOverrides(watermark, other.watermark),
        backTop = chainOverrides(backTop, other.backTop),
        floatButton = chainOverrides(floatButton, other.floatButton),
        breadcrumb = chainOverrides(breadcrumb, other.breadcrumb),
        anchor = chainOverrides(anchor, other.anchor),
        avatar = chainOverrides(avatar, other.avatar),
        divider = chainOverrides(divider, other.divider),
        thing = chainOverrides(thing, other.thing),
        descriptions = chainOverrides(descriptions, other.descriptions),
        statistic = chainOverrides(statistic, other.statistic),
        timeline = chainOverrides(timeline, other.timeline),
        steps = chainOverrides(steps, other.steps),
        loadingBar = chainOverrides(loadingBar, other.loadingBar),
        code = chainOverrides(code, other.code),
        log = chainOverrides(log, other.log),
        qrCode = chainOverrides(qrCode, other.qrCode),
        calendar = chainOverrides(calendar, other.calendar),
        pagination = chainOverrides(pagination, other.pagination),
        table = chainOverrides(table, other.table),
        dataTable = chainOverrides(dataTable, other.dataTable),
        collapse = chainOverrides(collapse, other.collapse),
        list = chainOverrides(list, other.list),
        badge = chainOverrides(badge, other.badge),
        result = chainOverrides(result, other.result),
        progress = chainOverrides(progress, other.progress),
        alert = chainOverrides(alert, other.alert),
        typography = chainOverrides(typography, other.typography),
        heatmap = chainOverrides(heatmap, other.heatmap),
    )
}

internal fun NativeThemeOverrides.merge(other: NativeThemeOverrides?): NativeThemeOverrides {
    if (other == null) return this
    return NativeThemeOverrides(
        paletteOverrides = (paletteOverrides ?: NativePaletteOverrides()).merge(other.paletteOverrides),
        metricsOverrides = (metricsOverrides ?: NativeMetricsOverrides()).merge(other.metricsOverrides),
        motionOverrides = (motionOverrides ?: NativeMotionOverrides()).merge(other.motionOverrides),
        componentThemeOverrides = (componentThemeOverrides ?: NativeComponentThemeOverrides()).merge(other.componentThemeOverrides),
    )
}

private fun NativePaletteOverrides.merge(other: NativePaletteOverrides?): NativePaletteOverrides {
    if (other == null) return this
    return copy(
        body = other.body ?: body,
        card = other.card ?: card,
        cardAlt = other.cardAlt ?: cardAlt,
        cardPressed = other.cardPressed ?: cardPressed,
        border = other.border ?: border,
        borderHover = other.borderHover ?: borderHover,
        text = other.text ?: text,
        textMuted = other.textMuted ?: textMuted,
        textDisabled = other.textDisabled ?: textDisabled,
        primary = other.primary ?: primary,
        primaryHover = other.primaryHover ?: primaryHover,
        primaryPressed = other.primaryPressed ?: primaryPressed,
        primarySuppl = other.primarySuppl ?: primarySuppl,
        info = other.info ?: info,
        success = other.success ?: success,
        warning = other.warning ?: warning,
        error = other.error ?: error,
        shadow = other.shadow ?: shadow,
    )
}

private fun NativeMetricsOverrides.merge(other: NativeMetricsOverrides?): NativeMetricsOverrides {
    if (other == null) return this
    return copy(
        radiusTiny = other.radiusTiny ?: radiusTiny,
        radiusSmall = other.radiusSmall ?: radiusSmall,
        radiusMedium = other.radiusMedium ?: radiusMedium,
        radiusLarge = other.radiusLarge ?: radiusLarge,
        heightTiny = other.heightTiny ?: heightTiny,
        heightSmall = other.heightSmall ?: heightSmall,
        heightMedium = other.heightMedium ?: heightMedium,
        heightLarge = other.heightLarge ?: heightLarge,
    )
}

private fun NativeMotionOverrides.merge(other: NativeMotionOverrides?): NativeMotionOverrides {
    if (other == null) return this
    return copy(
        durationFast = other.durationFast ?: durationFast,
        durationMid = other.durationMid ?: durationMid,
        durationSlow = other.durationSlow ?: durationSlow,
    )
}

internal fun NativeComponentDefaults.merge(other: NativeComponentDefaults?): NativeComponentDefaults {
    if (other == null) return this
    return NativeComponentDefaults(
        button = button.merge(other.button),
        input = input.merge(other.input),
        autoComplete = autoComplete.merge(other.autoComplete),
        select = select.merge(other.select),
        tag = tag.merge(other.tag),
        tabs = tabs.merge(other.tabs),
        dialog = dialog.merge(other.dialog),
        message = message.merge(other.message),
        notification = notification.merge(other.notification),
        menu = menu.merge(other.menu),
        transfer = transfer.merge(other.transfer),
        dropdown = dropdown.merge(other.dropdown),
        form = form.merge(other.form),
        checkbox = checkbox.merge(other.checkbox),
        radio = radio.merge(other.radio),
        switch = switch.merge(other.switch),
        slider = slider.merge(other.slider),
        dynamicInput = dynamicInput.merge(other.dynamicInput),
        dynamicTags = dynamicTags.merge(other.dynamicTags),
        inputOtp = inputOtp.merge(other.inputOtp),
        colorPicker = colorPicker.merge(other.colorPicker),
        rate = rate.merge(other.rate),
        descriptions = descriptions.merge(other.descriptions),
        card = card.merge(other.card),
        skeleton = skeleton.merge(other.skeleton),
        avatar = avatar.merge(other.avatar),
    )
}

private fun NativeButtonDefaults?.merge(other: NativeButtonDefaults?): NativeButtonDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        bordered = other.bordered ?: bordered,
        strong = other.strong ?: strong,
    )
}

private fun NativeDynamicInputDefaults?.merge(other: NativeDynamicInputDefaults?): NativeDynamicInputDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(buttonSize = other.buttonSize ?: buttonSize)
}

private fun NativeInputDefaults?.merge(other: NativeInputDefaults?): NativeInputDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        bordered = other.bordered ?: bordered,
        clearable = other.clearable ?: clearable,
    )
}

private fun NativeAutoCompleteDefaults?.merge(other: NativeAutoCompleteDefaults?): NativeAutoCompleteDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        bordered = other.bordered ?: bordered,
        clearable = other.clearable ?: clearable,
    )
}

private fun NativeSelectDefaults?.merge(other: NativeSelectDefaults?): NativeSelectDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        clearable = other.clearable ?: clearable,
        consistentMenuWidth = other.consistentMenuWidth ?: consistentMenuWidth,
        bordered = other.bordered ?: bordered,
    )
}

private fun NativeTagDefaults?.merge(other: NativeTagDefaults?): NativeTagDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        bordered = other.bordered ?: bordered,
    )
}

private fun NativeTabsDefaults?.merge(other: NativeTabsDefaults?): NativeTabsDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        type = other.type ?: type,
        trigger = other.trigger ?: trigger,
    )
}

private fun NativeDialogDefaults?.merge(other: NativeDialogDefaults?): NativeDialogDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        closable = other.closable ?: closable,
        closeOnEsc = other.closeOnEsc ?: closeOnEsc,
        closeOnClickOutside = other.closeOnClickOutside ?: closeOnClickOutside,
    )
}

private fun NativeMessageDefaults?.merge(other: NativeMessageDefaults?): NativeMessageDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        closable = other.closable ?: closable,
        durationMillis = other.durationMillis ?: durationMillis,
        keepAliveOnHover = other.keepAliveOnHover ?: keepAliveOnHover,
        max = other.max ?: max,
    )
}

private fun NativeNotificationDefaults?.merge(other: NativeNotificationDefaults?): NativeNotificationDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        closable = other.closable ?: closable,
        keepAliveOnHover = other.keepAliveOnHover ?: keepAliveOnHover,
    )
}

private fun NativeMenuDefaults?.merge(other: NativeMenuDefaults?): NativeMenuDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(inverted = other.inverted ?: inverted)
}

private fun NativeTransferDefaults?.merge(other: NativeTransferDefaults?): NativeTransferDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(size = other.size ?: size)
}

private fun NativeDropdownDefaults?.merge(other: NativeDropdownDefaults?): NativeDropdownDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(inverted = other.inverted ?: inverted)
}

private fun NativeFormDefaults?.merge(other: NativeFormDefaults?): NativeFormDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        inline = other.inline ?: inline,
        size = other.size ?: size,
        disabled = other.disabled ?: disabled,
        showFeedback = other.showFeedback ?: showFeedback,
        showLabel = other.showLabel ?: showLabel,
        showRequireMark = other.showRequireMark ?: showRequireMark,
    )
}

private fun NativeSizeComponentDefaults?.merge(other: NativeSizeComponentDefaults?): NativeSizeComponentDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(size = other.size ?: size)
}

private fun NativeCardDefaults?.merge(other: NativeCardDefaults?): NativeCardDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        bordered = other.bordered ?: bordered,
    )
}

private fun NativeSkeletonDefaults?.merge(other: NativeSkeletonDefaults?): NativeSkeletonDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        animated = other.animated ?: animated,
        sharp = other.sharp ?: sharp,
    )
}

private fun NativeAvatarDefaults?.merge(other: NativeAvatarDefaults?): NativeAvatarDefaults? {
    if (this == null) return other
    if (other == null) return this
    return copy(
        size = other.size ?: size,
        round = other.round ?: round,
        bordered = other.bordered ?: bordered,
    )
}

internal fun NativeSemanticTokens.applyOverrides(overrides: NativeComponentThemeOverrides?): NativeSemanticTokens {
    if (overrides == null) return this
    return copy(
        button = overrides.button?.invoke(button) ?: button,
        input = overrides.input?.invoke(input) ?: input,
        select = overrides.select?.invoke(select) ?: select,
        tag = overrides.tag?.invoke(tag) ?: tag,
        dropdown = overrides.dropdown?.invoke(dropdown) ?: dropdown,
        menu = overrides.menu?.invoke(menu) ?: menu,
        switch = overrides.switch?.invoke(switch) ?: switch,
        slider = overrides.slider?.invoke(slider) ?: slider,
        checkbox = overrides.checkbox?.invoke(checkbox) ?: checkbox,
        radio = overrides.radio?.invoke(radio) ?: radio,
        rate = overrides.rate?.invoke(rate) ?: rate,
        tabs = overrides.tabs?.invoke(tabs) ?: tabs,
        message = overrides.message?.invoke(message) ?: message,
        notification = overrides.notification?.invoke(notification) ?: notification,
        dialog = overrides.dialog?.invoke(dialog) ?: dialog,
        modal = overrides.modal?.invoke(modal) ?: modal,
        drawer = overrides.drawer?.invoke(drawer) ?: drawer,
        popover = overrides.popover?.invoke(popover) ?: popover,
        tooltip = overrides.tooltip?.invoke(tooltip) ?: tooltip,
        popconfirm = overrides.popconfirm?.invoke(popconfirm) ?: popconfirm,
        split = overrides.split?.invoke(split) ?: split,
        tree = overrides.tree?.invoke(tree) ?: tree,
        transfer = overrides.transfer?.invoke(transfer) ?: transfer,
        upload = overrides.upload?.invoke(upload) ?: upload,
        scrollbar = overrides.scrollbar?.invoke(scrollbar) ?: scrollbar,
        card = overrides.card?.invoke(card) ?: card,
        skeleton = overrides.skeleton?.invoke(skeleton) ?: skeleton,
        carousel = overrides.carousel?.invoke(carousel) ?: carousel,
        gradientText = overrides.gradientText?.invoke(gradientText) ?: gradientText,
        highlight = overrides.highlight?.invoke(highlight) ?: highlight,
        pageHeader = overrides.pageHeader?.invoke(pageHeader) ?: pageHeader,
        watermark = overrides.watermark?.invoke(watermark) ?: watermark,
        backTop = overrides.backTop?.invoke(backTop) ?: backTop,
        floatButton = overrides.floatButton?.invoke(floatButton) ?: floatButton,
        breadcrumb = overrides.breadcrumb?.invoke(breadcrumb) ?: breadcrumb,
        anchor = overrides.anchor?.invoke(anchor) ?: anchor,
        avatar = overrides.avatar?.invoke(avatar) ?: avatar,
        divider = overrides.divider?.invoke(divider) ?: divider,
        thing = overrides.thing?.invoke(thing) ?: thing,
        descriptions = overrides.descriptions?.invoke(descriptions) ?: descriptions,
        statistic = overrides.statistic?.invoke(statistic) ?: statistic,
        timeline = overrides.timeline?.invoke(timeline) ?: timeline,
        steps = overrides.steps?.invoke(steps) ?: steps,
        loadingBar = overrides.loadingBar?.invoke(loadingBar) ?: loadingBar,
        code = overrides.code?.invoke(code) ?: code,
        log = overrides.log?.invoke(log) ?: log,
        qrCode = overrides.qrCode?.invoke(qrCode) ?: qrCode,
        calendar = overrides.calendar?.invoke(calendar) ?: calendar,
        pagination = overrides.pagination?.invoke(pagination) ?: pagination,
        table = overrides.table?.invoke(table) ?: table,
        dataTable = overrides.dataTable?.invoke(dataTable) ?: dataTable,
        collapse = overrides.collapse?.invoke(collapse) ?: collapse,
        list = overrides.list?.invoke(list) ?: list,
        badge = overrides.badge?.invoke(badge) ?: badge,
        result = overrides.result?.invoke(result) ?: result,
        progress = overrides.progress?.invoke(progress) ?: progress,
        alert = overrides.alert?.invoke(alert) ?: alert,
        typography = overrides.typography?.invoke(typography) ?: typography,
        heatmap = overrides.heatmap?.invoke(heatmap) ?: heatmap,
    )
}

internal fun resolveNativeConfig(
    palette: NativePalette,
    metrics: NativeMetrics,
    motion: NativeMotion,
    themeOverrides: NativeThemeOverrides,
    componentDefaults: NativeComponentDefaults,
    locale: NativeLocale,
    codeHighlighter: NativeCodeHighlighter? = null,
): NativeResolvedConfig {
    val resolvedPalette = palette.applyOverrides(themeOverrides.paletteOverrides)
    val resolvedMetrics = metrics.applyOverrides(themeOverrides.metricsOverrides)
    val resolvedMotion = motion.applyOverrides(themeOverrides.motionOverrides)
    val semantic = buildSemanticTokens(resolvedPalette).applyOverrides(themeOverrides.componentThemeOverrides)
    return NativeResolvedConfig(
        palette = resolvedPalette,
        metrics = resolvedMetrics,
        motion = resolvedMotion,
        semantic = semantic,
        themeOverrides = themeOverrides,
        componentDefaults = componentDefaults,
        locale = locale,
        codeHighlighter = codeHighlighter,
    )
}

internal fun NativeResolvedConfig.merge(config: NativeConfig): NativeResolvedConfig {
    return resolveNativeConfig(
        palette = config.palette ?: palette,
        metrics = config.metrics ?: metrics,
        motion = config.motion ?: motion,
        themeOverrides = themeOverrides.merge(config.themeOverrides),
        componentDefaults = componentDefaults.merge(config.componentDefaults),
        locale = config.locale ?: locale,
        codeHighlighter = config.codeHighlighter ?: codeHighlighter,
    )
}
