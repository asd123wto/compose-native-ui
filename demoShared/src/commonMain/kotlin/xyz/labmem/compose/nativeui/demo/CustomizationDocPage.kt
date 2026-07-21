package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.components.*
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.*

internal data class NativeCustomizationDemoSpec(
    val componentKey: String,
    val title: String,
    val supportedParts: List<String>,
    val supportsThemeTokens: Boolean,
    val supportsPartStyle: Boolean,
    val supportsPartInteractions: Boolean,
    val supportsInspector: Boolean = true,
    val supportsSlotScope: Boolean,
    val supportsPrimitive: Boolean,
    val cardKey: String,
    val demoKeys: List<String>,
    val card: @Composable () -> DocDemoCardSpec,
)

private fun r6CustomizationDemoSpec(
    componentKey: String,
    title: String,
    supportedParts: List<String>,
    card: @Composable () -> DocDemoCardSpec,
): NativeCustomizationDemoSpec = NativeCustomizationDemoSpec(
    componentKey = componentKey,
    title = title,
    supportedParts = supportedParts,
    supportsThemeTokens = true,
    supportsPartStyle = true,
    supportsPartInteractions = true,
    supportsSlotScope = false,
    supportsPrimitive = false,
    cardKey = "customization.$componentKey.card",
    demoKeys = listOf("tokens", "style", "interactions", "inspector"),
    card = card,
)

internal val NativeCustomizationDemoRegistry = listOf(
    NativeCustomizationDemoSpec(
        componentKey = "button",
        title = "Button",
        supportedParts = listOf("root", "label", "icon"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = true,
        cardKey = "customization.button.card",
        demoKeys = listOf("tokens", "style", "interactions", "primitive"),
        card = { buttonCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "card",
        title = "Card",
        supportedParts = listOf("root", "header", "content", "footer", "action"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = true,
        supportsPrimitive = false,
        cardKey = "customization.card.card",
        demoKeys = listOf("tokens", "style", "interactions", "slot"),
        card = { cardCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "input",
        title = "Input",
        supportedParts = listOf("root", "input", "prefix", "suffix", "clear", "passwordToggle", "count"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.input.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { inputCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "select",
        title = "Select",
        supportedParts = listOf("trigger", "value", "clear", "arrow", "menu", "option", "group", "header", "action"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.select.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { selectCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "menu",
        title = "Menu",
        supportedParts = listOf("root", "item", "icon", "label", "extra", "arrow", "group", "divider"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.menu.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { menuCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "transfer",
        title = "Transfer",
        supportedParts = listOf(
            "root",
            "sourcePanel",
            "targetPanel",
            "header",
            "filter",
            "list",
            "item",
            "checkbox",
            "label",
            "close",
            "empty",
        ),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.transfer.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { transferCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "data-table",
        title = "DataTable",
        supportedParts = listOf(
            "root",
            "table",
            "header",
            "headerCell",
            "body",
            "row",
            "cell",
            "selection",
            "expand",
            "expandedRow",
            "summary",
            "loading",
            "empty",
            "pagination",
        ),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.data-table.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { dataTableCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "tree",
        title = "Tree",
        supportedParts = listOf(
            "root",
            "node",
            "switcher",
            "checkbox",
            "prefix",
            "label",
            "suffix",
            "dropIndicator",
            "empty",
        ),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.tree.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { treeCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "checkbox",
        title = "Checkbox",
        supportedParts = listOf("root", "box", "mark", "label"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.checkbox.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { checkboxCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "radio",
        title = "Radio",
        supportedParts = listOf("root", "indicator", "mark", "label"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.radio.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { radioCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "switch",
        title = "Switch",
        supportedParts = listOf("root", "rail", "thumb", "icon", "checkedContent", "uncheckedContent"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.switch.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { switchCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "tabs",
        title = "Tabs",
        supportedParts = listOf("root", "nav", "tab", "label", "close", "add", "indicator", "prefix", "suffix"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.tabs.card",
        demoKeys = listOf("tokens", "style", "interactions"),
        card = { tabsCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "tooltip",
        title = "Tooltip",
        supportedParts = listOf("trigger", "panel", "arrow", "content"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.tooltip.card",
        demoKeys = listOf("style", "interactions"),
        card = { tooltipCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "popover",
        title = "Popover",
        supportedParts = listOf("trigger", "panel", "arrow", "header", "content", "footer"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.popover.card",
        demoKeys = listOf("style", "interactions"),
        card = { popoverCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "popconfirm",
        title = "Popconfirm",
        supportedParts = listOf("trigger", "panel", "icon", "content", "action", "positiveButton", "negativeButton"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.popconfirm.card",
        demoKeys = listOf("style", "interactions"),
        card = { popconfirmCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "popselect",
        title = "Popselect",
        supportedParts = listOf("trigger", "panel", "menu", "option", "group", "header", "action", "empty", "checkmark"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.popselect.card",
        demoKeys = listOf("style", "interactions"),
        card = { popselectCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "dropdown",
        title = "Dropdown",
        supportedParts = listOf("trigger", "menu", "option", "group", "divider", "icon", "label", "arrow"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.dropdown.card",
        demoKeys = listOf("style", "interactions"),
        card = { dropdownCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "auto-complete",
        title = "AutoComplete",
        supportedParts = listOf("input", "menu", "option", "group", "empty"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.auto-complete.card",
        demoKeys = listOf("style", "interactions"),
        card = { autoCompleteCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "cascader",
        title = "Cascader",
        supportedParts = listOf("trigger", "value", "tag", "clear", "arrow", "menu", "column", "option", "checkbox", "loading", "empty"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.cascader.card",
        demoKeys = listOf("style", "interactions"),
        card = { cascaderCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "color-picker",
        title = "ColorPicker",
        supportedParts = listOf("trigger", "preview", "value", "panel", "saturation", "hue", "alpha", "mode", "input", "swatch", "action"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.color-picker.card",
        demoKeys = listOf("style", "interactions"),
        card = { colorPickerCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "date-picker",
        title = "DatePicker",
        supportedParts = listOf("trigger", "input", "clear", "icon", "panel", "header", "navigation", "calendar", "cell", "time", "action", "shortcut"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.date-picker.card",
        demoKeys = listOf("style", "interactions"),
        card = { datePickerCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "time-picker",
        title = "TimePicker",
        supportedParts = listOf("trigger", "input", "clear", "icon", "panel", "column", "option", "action"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.time-picker.card",
        demoKeys = listOf("style", "interactions"),
        card = { timePickerCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "tree-select",
        title = "TreeSelect",
        supportedParts = listOf("trigger", "value", "tag", "clear", "arrow", "menu", "tree", "header", "action", "empty"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.tree-select.card",
        demoKeys = listOf("style", "interactions"),
        card = { treeSelectCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "mention",
        title = "Mention",
        supportedParts = listOf("input", "menu", "option", "loading", "empty"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.mention.card",
        demoKeys = listOf("style", "interactions"),
        card = { mentionCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "dynamic-input",
        title = "DynamicInput",
        supportedParts = listOf("root", "createButton", "item", "content", "action", "remove", "add", "moveUp", "moveDown"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.dynamic-input.card",
        demoKeys = listOf("style", "interactions"),
        card = { dynamicInputCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "dynamic-tags",
        title = "DynamicTags",
        supportedParts = listOf("root", "tag", "input", "trigger"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.dynamic-tags.card",
        demoKeys = listOf("style", "interactions"),
        card = { dynamicTagsCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "form",
        title = "Form",
        supportedParts = listOf("root", "item", "label", "content", "feedback"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.form.card",
        demoKeys = listOf("style", "interactions"),
        card = { formCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "input-number",
        title = "InputNumber",
        supportedParts = listOf("root", "input", "prefix", "suffix", "clear", "add", "minus"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.input-number.card",
        demoKeys = listOf("style", "interactions"),
        card = { inputNumberCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "input-otp",
        title = "Input OTP",
        supportedParts = listOf("root", "cell"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.input-otp.card",
        demoKeys = listOf("style", "interactions"),
        card = { inputOtpCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "rate",
        title = "Rate",
        supportedParts = listOf("root", "item", "icon"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.rate.card",
        demoKeys = listOf("style", "interactions"),
        card = { rateCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "slider",
        title = "Slider",
        supportedParts = listOf("root", "rail", "fill", "thumb", "mark", "markLabel", "tooltip"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.slider.card",
        demoKeys = listOf("style", "interactions"),
        card = { sliderCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "upload",
        title = "Upload",
        supportedParts = listOf("root", "trigger", "dragger", "fileList", "file", "name", "action", "progress"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.upload.card",
        demoKeys = listOf("style", "interactions"),
        card = { uploadCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "alert",
        title = "Alert",
        supportedParts = listOf("root", "icon", "header", "content", "close"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.alert.card",
        demoKeys = listOf("style", "interactions"),
        card = { alertCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "dialog",
        title = "Dialog",
        supportedParts = listOf("root", "mask", "panel", "icon", "header", "content", "action", "positiveButton", "negativeButton", "close"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.dialog.card",
        demoKeys = listOf("style", "interactions"),
        card = { dialogCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "drawer",
        title = "Drawer",
        supportedParts = listOf("root", "mask", "panel", "header", "content", "footer", "close", "resizer"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.drawer.card",
        demoKeys = listOf("style", "interactions"),
        card = { drawerCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "message",
        title = "Message",
        supportedParts = listOf("root", "icon", "header", "content", "timestamp", "close"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.message.card",
        demoKeys = listOf("style", "interactions"),
        card = { messageCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "modal",
        title = "Modal",
        supportedParts = listOf("root", "mask", "panel", "header", "content", "footer", "action", "close", "positiveButton", "negativeButton"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.modal.card",
        demoKeys = listOf("style", "interactions"),
        card = { modalCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "notification",
        title = "Notification",
        supportedParts = listOf("root", "avatar", "header", "description", "content", "meta", "action", "close"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.notification.card",
        demoKeys = listOf("style", "interactions"),
        card = { notificationCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "loading-bar",
        title = "LoadingBar",
        supportedParts = listOf("root", "bar"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.loading-bar.card",
        demoKeys = listOf("style", "interactions"),
        card = { loadingBarCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "spin",
        title = "Spin",
        supportedParts = listOf("root", "content", "overlay", "indicator", "description"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.spin.card",
        demoKeys = listOf("style", "interactions"),
        card = { spinCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "avatar",
        title = "Avatar",
        supportedParts = listOf("root", "image", "content"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.avatar.card",
        demoKeys = listOf("style", "interactions"),
        card = { avatarCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "carousel",
        title = "Carousel",
        supportedParts = listOf("root", "slides", "slide", "dots", "dot", "arrows", "previous", "next"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.carousel.card",
        demoKeys = listOf("style", "interactions"),
        card = { carouselCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "collapse",
        title = "Collapse",
        supportedParts = listOf("root", "item", "header", "arrow", "headerExtra", "content"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.collapse.card",
        demoKeys = listOf("style", "interactions"),
        card = { collapseCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "page-header",
        title = "PageHeader",
        supportedParts = listOf("root", "header", "main", "back", "avatar", "title", "subtitle", "extra", "content", "footer"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.page-header.card",
        demoKeys = listOf("style", "interactions"),
        card = { pageHeaderCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "tag",
        title = "Tag",
        supportedParts = listOf("root", "leading", "content", "close"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.tag.card",
        demoKeys = listOf("style", "interactions"),
        card = { tagCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "float-button",
        title = "FloatButton",
        supportedParts = listOf("root", "body", "icon", "description", "close", "menu"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.float-button.card",
        demoKeys = listOf("style", "interactions"),
        card = { floatButtonCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "affix",
        title = "Affix",
        supportedParts = listOf("root"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.affix.card",
        demoKeys = listOf("style", "interactions"),
        card = { affixCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "anchor",
        title = "Anchor",
        supportedParts = listOf("root", "rail", "indicator", "background", "link"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.anchor.card",
        demoKeys = listOf("style", "interactions"),
        card = { anchorCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "back-top",
        title = "BackTop",
        supportedParts = listOf("root", "button", "content"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.back-top.card",
        demoKeys = listOf("style", "interactions"),
        card = { backTopCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "breadcrumb",
        title = "Breadcrumb",
        supportedParts = listOf("root", "item", "link", "separator"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.breadcrumb.card",
        demoKeys = listOf("style", "interactions"),
        card = { breadcrumbCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "pagination",
        title = "Pagination",
        supportedParts = listOf("root", "prefix", "item", "sizePicker", "quickJumper", "suffix"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.pagination.card",
        demoKeys = listOf("style", "interactions"),
        card = { paginationCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "steps",
        title = "Steps",
        supportedParts = listOf("root", "item", "indicator", "title", "description", "separator"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.steps.card",
        demoKeys = listOf("style", "interactions"),
        card = { stepsCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "calendar",
        title = "Calendar",
        supportedParts = listOf("root", "header", "grid", "dateHeader", "cell"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.calendar.card",
        demoKeys = listOf("style", "interactions"),
        card = { calendarCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "image",
        title = "Image",
        supportedParts = listOf("root", "image", "placeholder", "error", "preview", "toolbar", "action"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.image.card",
        demoKeys = listOf("style", "interactions"),
        card = { imageCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "list",
        title = "List",
        supportedParts = listOf("root", "header", "item", "prefix", "main", "suffix", "footer"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.list.card",
        demoKeys = listOf("style", "interactions"),
        card = { listCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "table",
        title = "Table",
        supportedParts = listOf("root", "head", "body", "row", "headerCell", "dataCell"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.table.card",
        demoKeys = listOf("style", "interactions"),
        card = { tableCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "descriptions",
        title = "Descriptions",
        supportedParts = listOf("root", "header", "title", "table", "row", "label", "content"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.descriptions.card",
        demoKeys = listOf("style", "interactions"),
        card = { descriptionsCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "timeline",
        title = "Timeline",
        supportedParts = listOf("root", "item", "axis", "line", "marker", "title", "content", "meta"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.timeline.card",
        demoKeys = listOf("style", "interactions"),
        card = { timelineCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "infinite-scroll",
        title = "InfiniteScroll",
        supportedParts = listOf("root", "content"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.infinite-scroll.card",
        demoKeys = listOf("style", "interactions"),
        card = { infiniteScrollCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "heatmap",
        title = "Heatmap",
        supportedParts = listOf("root", "content", "table", "labels", "cell", "footer", "indicator"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.heatmap.card",
        demoKeys = listOf("style", "interactions"),
        card = { heatmapCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "scrollbar",
        title = "Scrollbar",
        supportedParts = listOf("root", "viewport", "content", "verticalTrack", "verticalThumb", "horizontalTrack", "horizontalThumb"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.scrollbar.card",
        demoKeys = listOf("style", "interactions"),
        card = { scrollbarCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "virtual-list",
        title = "VirtualList",
        supportedParts = listOf("root", "viewport", "item"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.virtual-list.card",
        demoKeys = listOf("style", "interactions"),
        card = { virtualListCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "split",
        title = "Split",
        supportedParts = listOf("root", "pane1", "pane2", "trigger"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.split.card",
        demoKeys = listOf("style", "interactions"),
        card = { splitCustomizationCard() },
    ),
    NativeCustomizationDemoSpec(
        componentKey = "watermark",
        title = "Watermark",
        supportedParts = listOf("root", "content", "overlay"),
        supportsThemeTokens = true,
        supportsPartStyle = true,
        supportsPartInteractions = true,
        supportsSlotScope = false,
        supportsPrimitive = false,
        cardKey = "customization.watermark.card",
        demoKeys = listOf("style", "interactions"),
        card = { watermarkCustomizationCard() },
    ),
    r6CustomizationDemoSpec("divider", "Divider", listOf("root", "leftLine", "title", "rightLine")) { dividerCustomizationCard() },
    r6CustomizationDemoSpec("ellipsis", "Ellipsis", listOf("root")) { ellipsisCustomizationCard() },
    r6CustomizationDemoSpec("gradient-text", "GradientText", listOf("root")) { gradientTextCustomizationCard() },
    r6CustomizationDemoSpec("icon", "Icon", listOf("root")) { iconCustomizationCard() },
    r6CustomizationDemoSpec("typography", "Typography", listOf("root")) { typographyCustomizationCard() },
    r6CustomizationDemoSpec("countdown", "Countdown", listOf("root")) { countdownCustomizationCard() },
    r6CustomizationDemoSpec("code", "Code", listOf("root")) { codeCustomizationCard() },
    r6CustomizationDemoSpec("empty", "Empty", listOf("root", "icon", "description", "extra")) { emptyCustomizationCard() },
    r6CustomizationDemoSpec("log", "Log", listOf("root", "viewport", "content", "loader")) { logCustomizationCard() },
    r6CustomizationDemoSpec("number-animation", "NumberAnimation", listOf("root")) { numberAnimationCustomizationCard() },
    r6CustomizationDemoSpec("qr-code", "QRCode", listOf("root", "code", "icon")) { qrCodeCustomizationCard() },
    r6CustomizationDemoSpec("statistic", "Statistic", listOf("root", "label", "value", "prefix", "content", "suffix")) { statisticCustomizationCard() },
    r6CustomizationDemoSpec(
        "thing",
        "Thing",
        listOf("root", "avatar", "main", "header", "title", "headerExtra", "description", "content", "footer", "action"),
    ) { thingCustomizationCard() },
    r6CustomizationDemoSpec("time", "Time", listOf("root")) { timeCustomizationCard() },
    r6CustomizationDemoSpec("highlight", "Highlight", listOf("root")) { highlightCustomizationCard() },
    r6CustomizationDemoSpec("badge", "Badge", listOf("root", "content", "badge")) { badgeCustomizationCard() },
    r6CustomizationDemoSpec("marquee", "Marquee", listOf("root")) { marqueeCustomizationCard() },
    r6CustomizationDemoSpec("progress", "Progress", listOf("root", "rail", "fill", "indicator")) { progressCustomizationCard() },
    r6CustomizationDemoSpec("result", "Result", listOf("root", "icon", "header", "title", "description", "content", "footer")) { resultCustomizationCard() },
    r6CustomizationDemoSpec("skeleton", "Skeleton", listOf("root", "item")) { skeletonCustomizationCard() },
    r6CustomizationDemoSpec("flex", "Flex", listOf("root")) { flexCustomizationCard() },
    r6CustomizationDemoSpec("layout", "Layout", listOf("root", "header", "footer", "content", "sider", "resizeHandle", "trigger")) { layoutCustomizationCard() },
    r6CustomizationDemoSpec("grid", "Grid", listOf("root")) { gridCustomizationCard() },
    r6CustomizationDemoSpec("space", "Space", listOf("root")) { spaceCustomizationCard() },
    r6CustomizationDemoSpec("element", "Element", listOf("root")) { elementCustomizationCard() },
).map { spec ->
    if (spec.supportsThemeTokens && "tokens" !in spec.demoKeys) {
        spec.copy(demoKeys = listOf("tokens") + spec.demoKeys)
    } else {
        spec
    }
}

@Composable
fun CustomizationPageAdvanced() {
    val locale = NativeThemeDefaults.locale
    DocLazyPage(
        estimatedItemSizeForContentType = { contentType ->
            when (contentType) {
                "customization-header" -> 132.dp
                "customization-support" -> 280.dp
                "customization-inspector" -> 520.dp
                "customization-component-section" -> 980.dp
                "demo-card-section-header" -> 72.dp
                "demo-card" -> 360.dp
                else -> 160.dp
            }
        },
        lazyCacheAhead = 720.dp,
        lazyCacheBehind = 360.dp,
        rightNavigation = true,
    ) {
        item(key = "customization.header", contentType = "customization-header") {
            DocPageHeader(
                title = locale.demoMessage("demo.customization.title", fallback = "自定义样式 Customization"),
                subtitle = locale.demoMessage(
                    "demo.customization.subtitle",
                    fallback = "使用主题 token、公开 part、语义交互和 primitive 构建自己的设计系统。",
                ),
            )
        }
        item(key = "customization.support", contentType = "customization-support") {
            CustomizationSupportSummary(NativeCustomizationDemoRegistry)
        }
        item(
            key = "customization.inspector",
            contentType = "customization-inspector",
            anchor = docLazyDemoAnchor(
                title = "组件选择与边界高亮",
                titleKey = "demo.customization.inspector.cardTitle",
            ),
        ) {
            DocSection(
                title = locale.demoMessage("demo.customization.inspector.sectionTitle", fallback = "Inspector"),
                subtitle = locale.demoMessage(
                    "demo.customization.inspector.sectionDescription",
                    fallback = "选择 NativeUI 公开节点并查看边界、状态与安全属性。",
                ),
            ) {
                customizationLazyDemoCard(
                    anchorId = docLazyDemoAnchor(
                        title = "组件选择与边界高亮",
                        titleKey = "demo.customization.inspector.cardTitle",
                    ).id,
                    card = ::inspectorCustomizationCard,
                )
            }
        }
        NativeCustomizationDemoRegistry.forEach { spec ->
            val specAnchor = docLazyDemoAnchor(
                title = "${spec.title} Customization",
                titleKey = "demo.customization.${spec.componentKey}.card.title",
            )
            item(
                key = spec.cardKey,
                contentType = "customization-component-section",
                anchor = specAnchor,
            ) {
                DocSection(
                    title = spec.title,
                    subtitle = locale.demoMessage(
                        "demo.customization.components.${spec.componentKey}.summary",
                        fallback = "Parts: ${spec.supportedParts.joinToString()}",
                    ),
                ) {
                    customizationLazyDemoCard(
                        anchorId = specAnchor.id,
                        card = spec.card,
                    )
                }
            }
        }
    }
}

@Composable
private fun customizationLazyDemoCard(
    anchorId: String,
    card: @Composable () -> DocDemoCardSpec,
) {
    DocDemoCard(card(), anchorId = anchorId)
}

@Composable
private fun CustomizationSupportSummary(specs: List<NativeCustomizationDemoSpec>) {
    val palette = NativeThemeDefaults.palette
    val locale = NativeThemeDefaults.locale
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = locale.demoMessage("demo.customization.supportedTitle", fallback = "当前支持组件"),
            color = palette.text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = locale.demoMessage(
                "demo.customization.supportedDescription",
                fallback = "以下清单由 demo 注册表生成，仅包含已经完成并验证的组件。",
            ),
            color = palette.textMuted,
            fontSize = 13.sp,
            lineHeight = 21.sp,
        )
        if (specs.isEmpty()) {
            Text(
                text = locale.demoMessage(
                    "demo.customization.emptyState",
                    fallback = "尚无已完成的个性化组件。",
                ),
                color = palette.textMuted,
                fontSize = 13.sp,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                specs.forEach { spec ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = spec.title,
                            color = palette.text,
                            fontWeight = FontWeight.SemiBold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CustomizationCapabilityTag("token", spec.supportsThemeTokens)
                            CustomizationCapabilityTag("style", spec.supportsPartStyle)
                            CustomizationCapabilityTag("events", spec.supportsPartInteractions)
                            CustomizationCapabilityTag("inspector", spec.supportsInspector)
                            CustomizationCapabilityTag("slot", spec.supportsSlotScope)
                            CustomizationCapabilityTag("primitive", spec.supportsPrimitive)
                        }
                        Text(
                            text = spec.supportedParts.joinToString(" / "),
                            color = palette.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
        Text(
            text = locale.demoMessage(
                "demo.customization.platformNote",
                fallback = "Desktop 与鼠标 Web 在次键释放时触发；Android/触屏使用独立长按。Compose Web 全局阻止 canvas 浏览器菜单，KeepDefault 无法恢复。",
            ),
            color = palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
        Text(
            text = locale.demoMessage(
                "demo.customization.anatomyNote",
                fallback = "样式与事件只保证作用于上方列出的公开 part。",
            ),
            color = palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun CustomizationCapabilityTag(label: String, supported: Boolean) {
    val palette = NativeThemeDefaults.palette
    NativeTag(
        size = NativeSize.Tiny,
        bordered = true,
        color = NativeTagColor(
            color = if (supported) palette.primary.copy(alpha = 0.12f) else palette.cardAlt,
            borderColor = if (supported) palette.primary.copy(alpha = 0.36f) else palette.border,
            textColor = if (supported) palette.primary else palette.textDisabled,
        ),
    ) {
        NativeTagText(label)
    }
}

@Composable
private fun buttonCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val eventLabel = locale.demoMessage("demo.customization.event.label", fallback = "事件")
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val buttonStyle = NativeButtonStyle(
        root = NativePartStyle { state ->
            val background = when {
                state.disabled -> Color(0xFF9CA3AF)
                state.pressed -> Color(0xFFBE123C)
                state.hovered -> Color(0xFFE11D48)
                else -> Color(0xFF9F1239)
            }
            Modifier
                .background(background, RoundedCornerShape(10.dp))
                .border(
                    width = if (state.focused) 2.dp else 0.dp,
                    color = if (state.focused) Color(0xFFF59E0B) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                )
        },
        label = NativePartStyle { state ->
            Modifier.padding(horizontal = if (state.pressed) 2.dp else 0.dp)
        },
        icon = NativePartStyle { state ->
            Modifier.background(
                Color.White.copy(alpha = if (state.hovered) 0.24f else 0.12f),
                RoundedCornerShape(4.dp),
            )
        },
    )
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.button.card.title", fallback = "Button 个性化"),
        description = locale.demoMessage(
            "demo.customization.button.card.description",
            fallback = "同一张组件卡覆盖 token、root/label/icon、语义事件和 headless primitive。",
        ),
        code = { buttonCustomizationCode() },
    ) {
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.button.tokens.title", fallback = "局部品牌 token"),
                description = locale.demoMessage(
                    "demo.customization.button.tokens.description",
                    fallback = "仅覆盖 NativeConfigProvider 子树内的 Button token。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                button = { tokens ->
                                    tokens.copy(
                                        primaryTone = tokens.primaryTone.copy(
                                            accent = Color(0xFF0F766E),
                                            accentHover = Color(0xFF0D9488),
                                            accentPressed = Color(0xFF115E59),
                                            ripple = Color(0xFF14B8A6),
                                        ),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    DocDemoRow {
                        NativeButton(
                            text = locale.demoMessage("demo.customization.button.labels.brand", fallback = "品牌按钮"),
                            type = NativeButtonType.Primary,
                            onClick = {},
                        )
                        NativeButton(
                            text = locale.demoMessage("demo.customization.button.labels.secondary", fallback = "次要按钮"),
                            level = NativeButtonLevel.Secondary,
                            onClick = {},
                        )
                    }
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.button.style.title", fallback = "root / label / icon 状态样式"),
                description = locale.demoMessage(
                    "demo.customization.button.style.description",
                    fallback = "悬浮、按下、焦点和禁用状态分别解析公开 part 样式。",
                ),
            ) {
                DocDemoRow {
                    NativeButton(
                        text = locale.demoMessage("demo.customization.button.labels.inspect", fallback = "查看状态"),
                        bordered = false,
                        icon = { DemoXIcon("ionicons5:ColorPaletteOutline", size = 17.dp) },
                        style = buttonStyle,
                        textColor = Color.White,
                        onClick = {},
                    )
                    NativeButton(
                        text = locale.demoMessage("demo.customization.button.labels.disabled", fallback = "禁用"),
                        disabled = true,
                        bordered = false,
                        icon = { DemoXIcon("ionicons5:ColorPaletteOutline", size = 17.dp) },
                        style = buttonStyle,
                        textColor = Color.White,
                        onClick = {},
                    )
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.button.interactions.title", fallback = "公开 part 语义事件"),
                description = locale.demoMessage(
                    "demo.customization.button.interactions.description",
                    fallback = "label 双击先命中 part；次键点击与长按保持独立。",
                ),
            ) {
                NativeButton(
                    text = locale.demoMessage("demo.customization.button.labels.interaction", fallback = "右键 / 双击"),
                    interactions = NativeButtonInteractions(
                        root = NativeInteractions(
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.button.events.context", fallback = "Button 右键")
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.button.events.longPress", fallback = "Button 长按")
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        label = NativeInteractions(
                            onDoubleClick = {
                                status = locale.demoMessage("demo.customization.button.events.labelDouble", fallback = "label 双击")
                                it.consume()
                            },
                        ),
                    ),
                    onClick = {
                        status = locale.demoMessage("demo.customization.button.events.click", fallback = "Button 主点击")
                    },
                )
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.button.primitive.title", fallback = "Headless primitive"),
                description = locale.demoMessage(
                    "demo.customization.button.primitive.description",
                    fallback = "NativeButtonBehavior 保留焦点、键盘与语义，视觉完全由调用方绘制。",
                ),
            ) {
                NativeButtonBehavior(
                    modifier = Modifier
                        .background(Color(0xFF111827), RoundedCornerShape(6.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    interactions = NativeInteractions(
                        onContextClick = {
                            status = locale.demoMessage("demo.customization.button.events.primitiveContext", fallback = "primitive 右键")
                            it.consume()
                        },
                        onLongPress = {
                            status = locale.demoMessage("demo.customization.button.events.primitiveLong", fallback = "primitive 长按")
                        },
                        contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                    ),
                    onClick = {
                        status = locale.demoMessage("demo.customization.button.events.primitiveClick", fallback = "primitive 主点击")
                    },
                ) { state ->
                    Text(
                        text = if (state.pressed) {
                            locale.demoMessage("demo.customization.button.labels.pressed", fallback = "按下")
                        } else {
                            locale.demoMessage("demo.customization.button.labels.headless", fallback = "Headless Button")
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Text(text = "$eventLabel: $status", color = palette.textMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun cardCustomizationCard(): DocDemoCardSpec {
    val locale = NativeThemeDefaults.locale
    val palette = NativeThemeDefaults.palette
    val eventLabel = locale.demoMessage("demo.customization.event.label", fallback = "事件")
    val waiting = locale.demoMessage("demo.customization.event.waiting", fallback = "等待操作")
    val cardStyle = NativeCardStyle(
        root = NativePartStyle { state ->
            Modifier.border(
                2.dp,
                if (state.hovered) Color(0xFF0891B2) else Color(0xFF64748B),
                RoundedCornerShape(8.dp),
            )
        },
        header = NativePartStyle { state ->
            Modifier.background(
                if (palette.isDark) {
                    if (state.hovered) Color(0xFF155E75) else Color(0xFF164E63)
                } else {
                    if (state.hovered) Color(0xFFECFEFF) else Color(0xFFF8FAFC)
                },
            )
        },
        content = NativePartStyle {
            Modifier.background(if (palette.isDark) Color(0xFF0F172A) else Color.White)
        },
        footer = NativePartStyle {
            Modifier.background(if (palette.isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
        },
        action = NativePartStyle {
            Modifier.background(if (palette.isDark) Color(0xFF431407) else Color(0xFFFFF7ED))
        },
    )
    return DocDemoCardSpec(
        title = locale.demoMessage("demo.customization.card.card.title", fallback = "Card 个性化"),
        description = locale.demoMessage(
            "demo.customization.card.card.description",
            fallback = "同一张组件卡覆盖 token、五个公开 part、事件传播和 scoped header。",
        ),
        code = { cardCustomizationCode() },
    ) {
        var status by remember(locale.localeTag) { mutableStateOf(waiting) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.card.tokens.title", fallback = "局部 Card token"),
                description = locale.demoMessage(
                    "demo.customization.card.tokens.description",
                    fallback = "覆盖当前 Provider 子树的表面、边框、标题和 action。",
                ),
            ) {
                NativeConfigProvider(
                    config = NativeConfig(
                        themeOverrides = NativeThemeOverrides(
                            componentThemeOverrides = NativeComponentThemeOverrides(
                                card = { tokens ->
                                    tokens.copy(
                                        color = if (palette.isDark) Color(0xFF27272A) else Color(0xFFFFFBEB),
                                        borderColor = Color(0xFFF59E0B),
                                        titleTextColor = if (palette.isDark) Color(0xFFFDE68A) else Color(0xFF92400E),
                                        actionColor = if (palette.isDark) Color(0xFF3F3F46) else Color(0xFFFFF7ED),
                                    )
                                },
                            ),
                        ),
                    ),
                ) {
                    NativeCard(
                        title = locale.demoMessage("demo.customization.card.labels.brand", fallback = "品牌卡片"),
                        action = {
                            Text(locale.demoMessage("demo.customization.card.labels.action", fallback = "操作区"))
                        },
                    ) {
                        Text(locale.demoMessage("demo.customization.card.labels.providerContent", fallback = "仅影响当前 Provider 子树。"))
                    }
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.card.style.title", fallback = "五个公开 part 的样式"),
                description = locale.demoMessage(
                    "demo.customization.card.style.description",
                    fallback = "root、header、content、footer 与 action 独立解析状态样式。",
                ),
            ) {
                NativeCard(
                    title = locale.demoMessage("demo.customization.card.labels.styled", fallback = "公开 anatomy"),
                    style = cardStyle,
                    footer = { Text(locale.demoMessage("demo.customization.card.labels.footer", fallback = "底部")) },
                    action = { Text(locale.demoMessage("demo.customization.card.labels.action", fallback = "操作区")) },
                ) {
                    Text(locale.demoMessage("demo.customization.card.labels.content", fallback = "内容区"))
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.card.interactions.title", fallback = "part -> root 事件"),
                description = locale.demoMessage(
                    "demo.customization.card.interactions.description",
                    fallback = "header 双击先命中 header；consume 后不再传播到 root。",
                ),
            ) {
                NativeCard(
                    title = locale.demoMessage("demo.customization.card.labels.interaction", fallback = "双击标题或右键卡片"),
                    interactions = NativeCardInteractions(
                        root = NativeInteractions(
                            onClick = {
                                status = locale.demoMessage("demo.customization.card.events.rootClick", fallback = "Card root 主点击")
                            },
                            onContextClick = {
                                status = locale.demoMessage("demo.customization.card.events.context", fallback = "Card 右键")
                                it.consume()
                            },
                            onLongPress = {
                                status = locale.demoMessage("demo.customization.card.events.longPress", fallback = "Card 长按")
                            },
                            contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                        ),
                        header = NativeInteractions(
                            onDoubleClick = {
                                status = locale.demoMessage("demo.customization.card.events.headerDouble", fallback = "header 双击")
                                it.consume()
                            },
                        ),
                    ),
                ) {
                    Text("$eventLabel: $status", color = palette.textMuted)
                }
            }

            CustomizationDemoBlock(
                title = locale.demoMessage("demo.customization.card.slot.title", fallback = "Scoped header slot"),
                description = locale.demoMessage(
                    "demo.customization.card.slot.description",
                    fallback = "将 scope.modifier 挂到自定义 header 根节点，并读取 part state。",
                ),
            ) {
                NativeCard(
                    headerScoped = {
                        Row(
                            modifier = modifier
                                .fillMaxWidth()
                                .background(
                                    if (palette.isDark) Color(0xFF064E3B) else Color(0xFFECFDF5),
                                    RoundedCornerShape(5.dp),
                                )
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                locale.demoMessage("demo.customization.card.labels.scoped", fallback = "自定义 header"),
                                color = if (palette.isDark) Color(0xFFA7F3D0) else Color(0xFF065F46),
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                if (state.hovered) {
                                    locale.demoMessage("demo.customization.card.labels.hover", fallback = "悬浮")
                                } else {
                                    locale.demoMessage("demo.customization.card.labels.rest", fallback = "静止")
                                },
                                color = if (palette.isDark) Color(0xFF6EE7B7) else Color(0xFF047857),
                            )
                        }
                    },
                    style = NativeCardStyle(
                        header = NativePartStyle { state ->
                            Modifier.border(
                                1.dp,
                                if (state.hovered) Color(0xFF10B981) else Color(0xFF6EE7B7),
                                RoundedCornerShape(5.dp),
                            )
                        },
                    ),
                ) {
                    Text(locale.demoMessage("demo.customization.card.labels.slotContent", fallback = "slot 保留公开 part 样式。"))
                }
            }
        }
    }
}

@Composable
internal fun CustomizationDemoBlock(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            color = palette.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = description,
            color = palette.textMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        content()
    }
}

private fun buttonCustomizationCode(): String = """
@Composable
fun CustomizedButtonExamples() {
    var eventText by remember { mutableStateOf("Waiting") }
    val style = NativeButtonStyle(
        root = NativePartStyle { state ->
            val color = when {
                state.disabled -> Color(0xFF9CA3AF)
                state.pressed -> Color(0xFFBE123C)
                state.hovered -> Color(0xFFE11D48)
                else -> Color(0xFF9F1239)
            }
            Modifier.background(color, RoundedCornerShape(10.dp))
        },
        label = NativePartStyle { state ->
            Modifier.padding(horizontal = if (state.pressed) 2.dp else 0.dp)
        },
        icon = NativePartStyle { state ->
            Modifier.alpha(if (state.hovered) 1f else 0.72f)
        },
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeConfigProvider(
            config = NativeConfig(
                themeOverrides = NativeThemeOverrides(
                    componentThemeOverrides = NativeComponentThemeOverrides(
                        button = { tokens ->
                            tokens.copy(
                                primaryTone = tokens.primaryTone.copy(
                                    accent = Color(0xFF0F766E),
                                    accentHover = Color(0xFF0D9488),
                                    accentPressed = Color(0xFF115E59),
                                ),
                            )
                        },
                    ),
                ),
            ),
        ) {
            NativeButton(text = "Brand", type = NativeButtonType.Primary, onClick = {})
        }

        NativeButton(
            text = "Inspect state",
            bordered = false,
            icon = { Text("+") },
            style = style,
            textColor = Color.White,
            onClick = {},
        )

        NativeButton(
            text = "Context / double",
            interactions = NativeButtonInteractions(
                root = NativeInteractions(
                    onContextClick = {
                        eventText = "button context"
                        it.consume()
                    },
                    onLongPress = { eventText = "button long press" },
                    contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                ),
                label = NativeInteractions(
                    onDoubleClick = {
                        eventText = "label double click"
                        it.consume()
                    },
                ),
            ),
            onClick = { eventText = "button click" },
        )

        NativeButtonBehavior(
            modifier = Modifier
                .background(Color(0xFF111827), RoundedCornerShape(6.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            interactions = NativeInteractions(
                onLongPress = { eventText = "primitive long press" },
            ),
            onClick = { eventText = "primitive click" },
        ) { state ->
            Text(
                text = if (state.pressed) "Pressed" else "Headless Button",
                color = Color.White,
            )
        }
        Text("Event: ${'$'}eventText")
    }
}
""".trimIndent()

private fun cardCustomizationCode(): String = """
@Composable
fun CustomizedCardExamples() {
    var eventText by remember { mutableStateOf("Waiting") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NativeConfigProvider(
            config = NativeConfig(
                themeOverrides = NativeThemeOverrides(
                    componentThemeOverrides = NativeComponentThemeOverrides(
                        card = { tokens ->
                            tokens.copy(
                                color = Color(0xFFFFFBEB),
                                borderColor = Color(0xFFF59E0B),
                                titleTextColor = Color(0xFF92400E),
                                actionColor = Color(0xFFFFF7ED),
                            )
                        },
                    ),
                ),
            ),
        ) {
            NativeCard(title = "Brand card") { Text("Scoped tokens") }
        }

        NativeCard(
            headerScoped = {
                Row(
                    modifier = modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Scoped header")
                    Text(if (state.hovered) "Hover" else "Rest")
                }
            },
            footer = { Text("Footer") },
            action = { Text("Action") },
            style = NativeCardStyle(
                root = NativePartStyle { state ->
                    Modifier.border(
                        2.dp,
                        if (state.hovered) Color(0xFF0891B2) else Color(0xFF64748B),
                        RoundedCornerShape(8.dp),
                    )
                },
                header = NativePartStyle { state ->
                    Modifier.background(
                        if (state.hovered) Color(0xFFECFEFF) else Color(0xFFF8FAFC),
                    )
                },
                content = NativePartStyle { Modifier.background(Color.White) },
                footer = NativePartStyle { Modifier.background(Color(0xFFF1F5F9)) },
                action = NativePartStyle { Modifier.background(Color(0xFFFFF7ED)) },
            ),
            interactions = NativeCardInteractions(
                root = NativeInteractions(
                    onClick = { eventText = "card root click" },
                    onContextClick = {
                        eventText = "card context"
                        it.consume()
                    },
                    onLongPress = { eventText = "card long press" },
                    contextMenuBehavior = NativeContextMenuBehavior.SuppressDefault,
                ),
                header = NativeInteractions(
                    onDoubleClick = {
                        eventText = "header double click"
                        it.consume()
                    },
                ),
            ),
        ) {
            Text("Content")
            Text("Event: ${'$'}eventText")
        }
    }
}
""".trimIndent()
