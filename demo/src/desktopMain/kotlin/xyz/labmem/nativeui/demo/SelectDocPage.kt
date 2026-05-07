@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.demo.generated.resources.Res
import try_compose_desktop.demo.generated.resources.dropdown_render_avatar
import xyz.labmem.nativeui.components.NativeButton
import xyz.labmem.nativeui.components.NativeButtonLevel
import xyz.labmem.nativeui.components.NativeSection
import xyz.labmem.nativeui.components.NativeSelect
import xyz.labmem.nativeui.components.NativeSelectEntry
import xyz.labmem.nativeui.components.NativeSelectGroupOption
import xyz.labmem.nativeui.components.NativeSelectOption
import xyz.labmem.nativeui.components.NativeSelectPlacement
import xyz.labmem.nativeui.components.rememberNativeSelectController
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun SelectPageAdvanced() {
    val palette = NativeThemeDefaults.palette
    val songOptions = remember { rubberSoulOptions() }
    val songEntries = remember(songOptions) { songOptions.map { it as NativeSelectEntry } }
    val songEntriesWithoutDisabled = remember { plainSongEntries() }
    val groupedEntries = remember { groupedSongEntries() }
    val customOptionEntries = remember { customOptionEntries() }
    val tagColorEntries = remember(palette) { moodTagEntries(palette) }
    val personEntries = remember { personEntries() }
    val manyEntries = remember { manyEntries() }
    val customFieldEntries = remember { customFieldEntries() }
    val longLabelEntries = remember { longLabelEntries() }

    var basicValue by remember { mutableStateOf<String?>(null) }
    var sizeValue by remember { mutableStateOf<String?>(null) }
    var multipleValues by remember { mutableStateOf(listOf("song3")) }
    var eventValue by remember { mutableStateOf<String?>(null) }
    var eventValues by remember { mutableStateOf(listOf<String>()) }
    var eventLog by remember { mutableStateOf("等待 update:value") }
    var filterValue by remember { mutableStateOf<String?>(null) }
    var filterValues by remember { mutableStateOf(listOf<String>()) }
    var tagValues by remember { mutableStateOf(listOf<String>()) }
    var tagSingleValue by remember { mutableStateOf<String?>(null) }
    var menuWidthValue by remember { mutableStateOf<String?>(null) }
    var menuWidthValues by remember { mutableStateOf(listOf<String>()) }
    var remoteValue by remember { mutableStateOf<String?>(null) }
    var remoteValues by remember { mutableStateOf(listOf<String>()) }
    var remoteKeyword by remember { mutableStateOf("") }
    var remoteLoading by remember { mutableStateOf(false) }
    var remoteOptions by remember { mutableStateOf(emptyList<NativeSelectEntry>()) }
    var clearableValue by remember { mutableStateOf<String?>(null) }
    var clearableValues by remember { mutableStateOf(listOf<String>()) }
    var clearableFilterValue by remember { mutableStateOf<String?>(null) }
    var clearableFilterValues by remember { mutableStateOf(listOf<String>()) }
    var scrollValue by remember { mutableStateOf<String?>(null) }
    var scrollOptions by remember { mutableStateOf(plainSongEntries()) }
    var groupValue by remember { mutableStateOf<String?>(null) }
    var manyValue by remember { mutableStateOf<String?>(null) }
    var manyValues by remember { mutableStateOf(listOf<String>()) }
    var customValue by remember { mutableStateOf<String?>(null) }
    var customSuffixShow1 by remember { mutableStateOf(false) }
    var customSuffixShow2 by remember { mutableStateOf(false) }
    var customSuffixValue1 by remember { mutableStateOf<String?>(null) }
    var customSuffixValue2 by remember { mutableStateOf<String?>(null) }
    var actionValue by remember { mutableStateOf<String?>(null) }
    var fallbackValue by remember { mutableStateOf<String?>("一个不知哪里来的值") }
    var fallbackValues by remember { mutableStateOf(listOf("一个不知哪里来的值", "两个不知哪里来的值")) }
    var maxTagResponsiveValues by remember { mutableStateOf(listOf("song1", "song2", "song4", "song5")) }
    var maxTagFixedValues by remember { mutableStateOf(listOf("song1", "song2", "song4", "song5")) }
    var tooltipValue by remember { mutableStateOf<String?>(null) }
    var renderTagValues by remember { mutableStateOf(listOf<String>()) }
    var personValue by remember { mutableStateOf<String?>(null) }
    var personFilterValue by remember { mutableStateOf<String?>(null) }
    var personValues by remember { mutableStateOf(listOf<String>()) }
    var personFilterValues by remember { mutableStateOf(listOf<String>()) }
    var tagInputValues by remember { mutableStateOf(listOf<String>()) }
    var statusWarningValue by remember { mutableStateOf<String?>(null) }
    var statusErrorValue by remember { mutableStateOf<String?>(null) }
    var customFieldValue by remember { mutableStateOf<String?>(null) }
    var customFieldValues by remember { mutableStateOf(listOf<String>()) }
    val focusController = rememberNativeSelectController()
    var focusDemoSignal by remember { mutableIntStateOf(0) }
    var focusValue by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(focusDemoSignal) {
        if (focusDemoSignal > 0) {
            focusController.focus()
            delay(1000)
            focusController.blur()
        }
    }

    LaunchedEffect(remoteKeyword) {
        if (remoteKeyword.isBlank()) {
            remoteLoading = false
            remoteOptions = emptyList()
            return@LaunchedEffect
        }
        remoteLoading = true
        delay(1000)
        remoteOptions = songEntriesWithoutDisabled.filter { entry ->
            val option = entry as NativeSelectOption
            option.label.contains(remoteKeyword, ignoreCase = false)
        }
        remoteLoading = false
    }

    DocPageHeader(
        title = "选择器 Select",
        subtitle = "选点啥！",
    )

    DocSection(title = "组件示例") {
        DocCardGrid {
            listOf(
                selectCard("基础用法", "选择器的基础用法。", basicSelectCode()) {
                    NativeSelect(
                        options = songEntries,
                        value = basicValue,
                        onValueChange = { basicValue = it },
                    )
                    NativeSelect(
                        options = songEntries,
                        value = basicValue,
                        onValueChange = { basicValue = it },
                        disabled = true,
                    )
                },
                selectCard("尺寸", "", sizeSelectCode()) {
                    NativeSelect(options = songEntries, value = sizeValue, onValueChange = { sizeValue = it }, size = NativeSize.Tiny)
                    NativeSelect(options = songEntries, value = sizeValue, onValueChange = { sizeValue = it }, size = NativeSize.Small)
                    NativeSelect(options = songEntries, value = sizeValue, onValueChange = { sizeValue = it }, size = NativeSize.Medium)
                    NativeSelect(options = songEntries, value = sizeValue, onValueChange = { sizeValue = it }, size = NativeSize.Large)
                },
                selectCard("多选", "多选值。", multipleSelectCode()) {
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        multiple = true,
                        values = multipleValues,
                        onValuesChange = { multipleValues = it },
                    )
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        multiple = true,
                        values = multipleValues,
                        onValuesChange = { multipleValues = it },
                        disabled = true,
                    )
                },
                selectCard("UpdateValue 事件", "监听值更新时返回 value 和 option。", eventsSelectCode()) {
                    NativeSelect(
                        options = songEntriesWithoutDisabled,
                        value = eventValue,
                        onValueChange = { eventValue = it },
                        placeholder = demoText("选择歌曲"),
                        onValueChangeWithOption = { value, option ->
                            eventLog = "value: ${value ?: "null"} / option: ${option?.label ?: "null"}"
                        },
                    )
                    NativeSelect(
                        options = songEntriesWithoutDisabled,
                        value = null,
                        onValueChange = {},
                        values = eventValues,
                        onValuesChange = { eventValues = it },
                        multiple = true,
                        placeholder = demoText("选择歌曲"),
                        onValuesChangeWithOptions = { values, options ->
                            eventLog = "value: ${values.joinToString()} / option: ${options.joinToString { it.label }}"
                        },
                    )
                    Text(text = eventLog, color = palette.textMuted, fontSize = 12.sp)
                },
                selectCard("可过滤", "上吧！过滤器。", filterableSelectCode()) {
                    NativeSelect(
                        options = songEntriesWithoutDisabled,
                        value = filterValue,
                        onValueChange = { filterValue = it },
                        filterable = true,
                        placeholder = demoText("选择歌曲"),
                    )
                    NativeSelect(
                        options = songEntriesWithoutDisabled,
                        value = null,
                        onValueChange = {},
                        values = filterValues,
                        onValuesChange = { filterValues = it },
                        multiple = true,
                        filterable = true,
                        placeholder = demoText("选择歌曲"),
                    )
                },
                selectCard("动态创建选项", "使用 `tag` 和 `filterable` 来允许动态创建选项。", tagSelectCode()) {
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        values = tagValues,
                        onValuesChange = { tagValues = it },
                        multiple = true,
                        filterable = true,
                        tag = true,
                    )
                    NativeSelect(
                        options = songEntries,
                        value = tagSingleValue,
                        onValueChange = { tagSingleValue = it },
                        filterable = true,
                        tag = true,
                    )
                },
                selectCard("菜单宽度", "菜单宽度可以跟随菜单内容（这种情况下无法进行虚拟滚动）。", menuWidthSelectCode()) {
                    NativeSelect(
                        options = longLabelEntries,
                        value = menuWidthValue,
                        onValueChange = { menuWidthValue = it },
                        consistentMenuWidth = false,
                    )
                    NativeSelect(
                        options = longLabelEntries,
                        value = null,
                        onValueChange = {},
                        values = menuWidthValues,
                        onValuesChange = { menuWidthValues = it },
                        multiple = true,
                        consistentMenuWidth = false,
                    )
                },
                selectCard("异步加载（单选）", "异步单选的例子。", remoteSelectCode()) {
                    NativeSelect(
                        options = remoteOptions,
                        value = remoteValue,
                        onValueChange = { remoteValue = it },
                        filterable = true,
                        placeholder = demoText("搜索歌曲"),
                        loading = remoteLoading,
                        clearable = true,
                        remote = true,
                        onSearch = { remoteKeyword = it },
                    )
                },
                selectCard("异步加载（多选）", "异步多选的例子。", remoteMultipleSelectCode()) {
                    NativeSelect(
                        options = remoteOptions,
                        value = null,
                        onValueChange = {},
                        values = remoteValues,
                        onValuesChange = { remoteValues = it },
                        multiple = true,
                        filterable = true,
                        placeholder = demoText("搜索歌曲"),
                        loading = remoteLoading,
                        clearable = true,
                        remote = true,
                        clearFilterAfterSelect = false,
                        onSearch = { remoteKeyword = it },
                    )
                },
                selectCard("可清空", "注意只有选了值才能清空值。", clearableSelectCode()) {
                    NativeSelect(options = songEntriesWithoutDisabled, value = clearableValue, onValueChange = { clearableValue = it }, clearable = true)
                    NativeSelect(options = songEntriesWithoutDisabled, value = null, onValueChange = {}, values = clearableValues, onValuesChange = { clearableValues = it }, multiple = true, clearable = true)
                    NativeSelect(options = songEntriesWithoutDisabled, value = clearableFilterValue, onValueChange = { clearableFilterValue = it }, filterable = true, clearable = true)
                    NativeSelect(options = songEntriesWithoutDisabled, value = null, onValueChange = {}, values = clearableFilterValues, onValuesChange = { clearableFilterValues = it }, multiple = true, filterable = true, clearable = true)
                },
                selectCard("滚动事件", "监听菜单滚动事件。", scrollEventSelectCode()) {
                    NativeSelect(
                        options = scrollOptions,
                        value = scrollValue,
                        onValueChange = { scrollValue = it },
                        onScroll = { progress ->
                            if (progress >= 0.999f) {
                                val base = scrollOptions.size
                                scrollOptions = scrollOptions + listOf(
                                    NativeSelectOption("v1-$base", "v1-$base"),
                                    NativeSelectOption("v2-$base", "v2-$base"),
                                )
                            }
                        },
                    )
                },
                selectCard("选项组", "把选项集合成组。", groupSelectCode()) {
                    NativeSelect(
                        options = groupedEntries,
                        value = groupValue,
                        onValueChange = { groupValue = it },
                        filterable = true,
                    )
                },
                selectCard("许多选项", "展示大量选项时的菜单滚动。", manyOptionsSelectCode()) {
                    NativeSelect(options = manyEntries, value = manyValue, onValueChange = { manyValue = it })
                    NativeSelect(
                        options = manyEntries,
                        value = null,
                        onValueChange = {},
                        values = manyValues,
                        onValuesChange = { manyValues = it },
                        multiple = true,
                    )
                },
                selectCard("自定义选项渲染", "通过 renderLabel / renderOption 自定义选项内容。", customOptionSelectCode()) {
                    NativeSelect(
                        options = customOptionEntries,
                        value = customValue,
                        onValueChange = { customValue = it },
                        renderLabel = { option, _ ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("♪", color = palette.text, fontSize = 16.sp)
                                Text(
                                    text = option.label,
                                    color = if (option.value == "song1") Color.Red else palette.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 4.dp),
                                )
                            }
                        },
                    )
                },
                selectCard("自定义箭头", "自定义选择器箭头。", customSuffixSelectCode()) {
                    NativeSelect(
                        options = songEntriesWithoutDisabled,
                        value = customSuffixValue1,
                        onValueChange = { customSuffixValue1 = it },
                        show = customSuffixShow1,
                        onShowChange = { customSuffixShow1 = it },
                        placeholder = demoText("选择歌曲"),
                        arrow = { expanded ->
                            DemoXIcon(
                                key = if (expanded) "ionicons5:Flash" else "ionicons5:FlashOutline",
                                size = 16.dp,
                                tint = palette.textMuted,
                            )
                        },
                    )
                    NativeSelect(
                        options = songEntriesWithoutDisabled,
                        value = customSuffixValue2,
                        onValueChange = { customSuffixValue2 = it },
                        show = customSuffixShow2,
                        onShowChange = { customSuffixShow2 = it },
                        filterable = true,
                        placeholder = demoText("选择歌曲"),
                        arrow = { expanded ->
                            if (expanded) {
                                DemoXIcon(key = "ionicons5:SearchOutline", size = 16.dp, tint = palette.textMuted)
                            }
                        },
                    )
                },
                selectCard("操作插槽", "通过 header / action 自定义菜单上下区域。", actionSelectCode()) {
                    NativeSelect(
                        options = songEntries.take(4),
                        value = actionValue,
                        onValueChange = { actionValue = it },
                        header = {
                            Text(demoText("不知道放点什么"), color = palette.textMuted, fontSize = 12.sp)
                        },
                        action = {
                            Text(demoText("如果你点开了这个例子，你可能需要它"), color = palette.textMuted, fontSize = 12.sp)
                        },
                    )
                },
                selectCard("回退选项", "如果不需要回退选项，设为 null 后只有出现在选项中的值才会被视为合法值。", fallbackSelectCode()) {
                    NativeSelect(
                        options = songEntries,
                        value = fallbackValue,
                        onValueChange = { fallbackValue = it },
                        fallbackOption = { raw ->
                            NativeSelectOption(
                                label = raw,
                                value = raw,
                            )
                        },
                    )
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        values = fallbackValues,
                        onValuesChange = { fallbackValues = it },
                        multiple = true,
                        fallbackOption = { raw -> NativeSelectOption(raw.take(2), raw) },
                    )
                    NativeSelect(
                        options = songEntries,
                        value = fallbackValue,
                        onValueChange = { fallbackValue = it },
                        fallbackOption = null,
                    )
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        values = fallbackValues,
                        onValuesChange = { fallbackValues = it },
                        multiple = true,
                        placeholder = demoText("无回退选项"),
                        fallbackOption = null,
                    )
                },
                selectCard("最大标签数量", "可以设定固定的最大标签数量。", maxTagCountSelectCode()) {
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        values = maxTagResponsiveValues,
                        onValuesChange = { maxTagResponsiveValues = it },
                        multiple = true,
                        placeholder = demoStaticText("maxTagCount = 2"),
                        maxTagCount = 2,
                        size = NativeSize.Small,
                    )
                    NativeSelect(
                        options = songEntries,
                        value = null,
                        onValueChange = {},
                        values = maxTagFixedValues,
                        onValuesChange = { maxTagFixedValues = it },
                        multiple = true,
                        placeholder = demoStaticText("maxTagCount = 3"),
                        maxTagCount = 3,
                    )
                },
                selectCard("给选项增加 Tooltip", "`render-option` 可以让你控制整个选项的渲染。", addTooltipSelectCode()) {
                    NativeSelect(
                        options = songEntries,
                        value = tooltipValue,
                        onValueChange = { tooltipValue = it },
                        renderOption = { option, selected, _ ->
                            SelectDemoTooltip(text = "Rubber Soul - ${option.label}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = option.label,
                                        color = when {
                                            option.disabled -> palette.textDisabled
                                            selected -> palette.primary
                                            else -> palette.text
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        },
                    )
                },
                selectCard("自定义标签渲染", "自定义多选标签内容。", renderTagSelectCode()) {
                    NativeSelect(
                        options = tagColorEntries,
                        value = null,
                        onValueChange = {},
                        values = renderTagValues,
                        onValuesChange = { renderTagValues = it },
                        multiple = true,
                        renderTag = { option, onClose ->
                            SelectMoodTag(option = option, onClose = onClose)
                        },
                    )
                },
                selectCard("手动 focus & blur", "", focusSelectCode()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeButton(text = demoText("聚焦，一秒后失效"), level = NativeButtonLevel.Secondary) {
                            focusDemoSignal += 1
                        }
                        NativeSelect(
                            options = emptyList(),
                            value = focusValue,
                            onValueChange = { focusValue = it },
                            controller = focusController,
                            modifier = Modifier.width(200.dp),
                        )
                    }
                },
                selectCard("选择人员", "我发现很多场景需要把 Select 改为一个人员选择器，这是一个教你如何定制的演示。", renderPersonSelectCode()) {
                    NativeSelect(
                        options = personEntries,
                        value = personValue,
                        onValueChange = { personValue = it },
                        renderLabel = { option, _ -> PersonSelectOptionLabel(option) },
                        renderTag = { option, _ -> PersonSelectSingleTag(option) },
                    )
                    NativeSelect(
                        options = personEntries,
                        value = personFilterValue,
                        onValueChange = { personFilterValue = it },
                        renderLabel = { option, _ -> PersonSelectOptionLabel(option) },
                        renderTag = { option, _ -> PersonSelectSingleTag(option) },
                        filterable = true,
                    )
                    NativeSelect(
                        options = personEntries,
                        value = null,
                        onValueChange = {},
                        values = personValues,
                        onValuesChange = { personValues = it },
                        multiple = true,
                        renderLabel = { option, _ -> PersonSelectOptionLabel(option) },
                        renderTag = { option, onClose ->
                            PersonSelectTag(option = option, onClose = onClose)
                        },
                    )
                    NativeSelect(
                        options = personEntries,
                        value = null,
                        onValueChange = {},
                        values = personFilterValues,
                        onValuesChange = { personFilterValues = it },
                        multiple = true,
                        filterable = true,
                        renderLabel = { option, _ -> PersonSelectOptionLabel(option) },
                        renderTag = { option, onClose ->
                            PersonSelectTag(option = option, onClose = onClose)
                        },
                    )
                },
                selectCard("作为 Tag 框输入使用", "使用 `tag` 和 `show = false` 来作为 Tag 框输入使用。", tagInputSelectCode()) {
                    NativeSelect(
                        options = emptyList(),
                        value = null,
                        onValueChange = {},
                        values = tagInputValues,
                        onValuesChange = { tagInputValues = it },
                        multiple = true,
                        filterable = true,
                        tag = true,
                        placeholder = demoText("输入，按回车确认"),
                        showArrow = false,
                        show = false,
                    )
                },
                selectCard("验证状态", "输入的验证状态可以脱离表单使用。", statusSelectCode()) {
                    NativeSelect(
                        options = emptyList(),
                        value = statusWarningValue,
                        onValueChange = { statusWarningValue = it },
                        status = NativeStatus.Warning,
                        placeholder = "",
                    )
                    NativeSelect(
                        options = emptyList(),
                        value = statusErrorValue,
                        onValueChange = { statusErrorValue = it },
                        status = NativeStatus.Error,
                        placeholder = "",
                    )
                },
                selectCard("自定义字段", "将业务数据映射为 NativeSelectOption。", customFieldCode()) {
                    NativeSelect(
                        options = customFieldEntries,
                        value = customFieldValue,
                        onValueChange = { customFieldValue = it },
                        filterable = true,
                        placeholder = demoText("选择歌曲"),
                    )
                    NativeSelect(
                        options = customFieldEntries,
                        value = null,
                        onValueChange = {},
                        values = customFieldValues,
                        onValuesChange = { customFieldValues = it },
                        multiple = true,
                        filterable = true,
                        placeholder = demoText("选择歌曲"),
                    )
                },
            )
        }
    }

    DocApiSection(
        title = "NativeSelect API",
        rows = listOf(
            DocApiRow("options", "List<NativeSelectEntry>", "-", "选项列表，支持 NativeSelectOption 和 NativeSelectGroupOption"),
            DocApiRow("value / onValueChange", "String? / (String?) -> Unit", "-", "单选值与回调"),
            DocApiRow("multiple", "Boolean", "false", "是否为多选"),
            DocApiRow("values / onValuesChange", "List<String> / ((List<String>) -> Unit)?", "emptyList() / null", "多选值与回调"),
            DocApiRow("placeholder", "String?", "locale.selectPlaceholder", "占位文本；默认读取 NativeLocale.Select"),
            DocApiRow("clearable", "Boolean?", "null", "显式值优先；null 时读取 Select 全局默认，最终默认 false"),
            DocApiRow("filterable", "Boolean", "false", "是否可以输入关键字过滤选项"),
            DocApiRow("remote", "Boolean", "false", "远程搜索模式；已选中的远程 option 会被缓存用于展示 label"),
            DocApiRow("tag", "Boolean", "false", "配合 filterable 允许创建选项；remote 模式下不创建本地选项，已选中值再次输入时不重复创建"),
            DocApiRow("loading", "Boolean", "false", "显示加载状态"),
            DocApiRow("size / menuSize", "NativeSize?", "null / size", "触发器尺寸显式优先；null 时继承 FormItem 或 Select 全局默认，最终默认 Medium"),
            DocApiRow("status", "NativeStatus?", "null", "显式值优先；null 时继承 FormItem 校验状态，最终默认 Default"),
            DocApiRow("bordered", "Boolean?", "null", "显式值优先；null 时读取 Select 全局默认，最终默认 true"),
            DocApiRow("showArrow / showCheckmark", "Boolean", "true / true", "是否显示箭头和菜单选中勾选标记"),
            DocApiRow("consistentMenuWidth", "Boolean?", "null", "显式值优先；false 时菜单最小宽度为触发器宽度并关闭虚拟滚动"),
            DocApiRow("menuMaxHeight", "Dp", "320.dp", "菜单最大高度"),
            DocApiRow("virtualScroll", "Boolean", "true", "是否启用虚拟滚动；consistentMenuWidth=false 时自动关闭"),
            DocApiRow("maxTagCount", "Int?", "null", "固定最大标签数量"),
            DocApiRow("clearFilterAfterSelect", "Boolean", "true", "选中后是否清空过滤关键字"),
            DocApiRow("clearCreatedOptionsOnClear", "Boolean", "true", "清空值时是否清除动态创建的临时选项"),
            DocApiRow("showOnFocus", "Boolean", "false", "获得焦点时是否打开菜单"),
            DocApiRow("show / onShowChange", "Boolean? / ((Boolean) -> Unit)?", "null / null", "受控展开状态"),
            DocApiRow("placement", "NativeSelectPlacement", "BottomStart", "菜单弹出位置；当前支持 top/bottom + start/end"),
            DocApiRow("fallbackOption", "((String) -> NativeSelectOption)?", "默认生成同值选项", "缺失值的回退选项；设为 null 后，多选操作会清理非法值"),
            DocApiRow("onCreate", "(String) -> NativeSelectOption", "同 label/value", "tag 创建选项时生成 option"),
            DocApiRow("filter", "((String, NativeSelectOption) -> Boolean)?", "null", "自定义本地过滤逻辑"),
            DocApiRow("renderLabel / renderOption / renderTag", "@Composable", "null", "自定义已选显示、菜单选项与多选标签渲染；renderOption 接管整行内容"),
            DocApiRow("header / action / empty / arrow", "@Composable", "null", "菜单头部、操作区、空状态与箭头插槽"),
            DocApiRow("controller", "NativeSelectController?", "null", "外部控制 clear / focus / blur / open / close；focus 只聚焦，不自动打开菜单"),
            DocApiRow("NativeSelectOption", "data class", "-", "选项模型：label、value、disabled、icon、tagColor"),
            DocApiRow("NativeSelectGroupOption", "data class", "-", "分组选项模型：key、label、children"),
        ),
        eventRows = listOf(
            DocApiRow("onSearch", "((String) -> Unit)?", "null", "搜索关键字变化"),
            DocApiRow("onScroll", "((Float) -> Unit)?", "null", "菜单滚动位置变化，Float 为 0..1 的滚动进度"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "清空时回调"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "焦点进入和离开回调"),
            DocApiRow("onValueChangeWithOption", "((String?, NativeSelectOption?) -> Unit)?", "null", "单选时同时返回 option"),
            DocApiRow("onValuesChangeWithOptions", "((List<String>, List<NativeSelectOption>) -> Unit)?", "null", "多选时同时返回 options"),
        ),
    )
}

private fun selectCard(
    title: String,
    description: String,
    code: String,
    content: @Composable ColumnScope.() -> Unit,
): DocDemoCardSpec = DocDemoCardSpec(title = title, description = description, code = code, content = content)

private fun rubberSoulOptions(): List<NativeSelectOption> = listOf(
    NativeSelectOption("Everybody's Got Something to Hide Except Me and My Monkey", "song0", disabled = true),
    NativeSelectOption("Drive My Car", "song1"),
    NativeSelectOption("Norwegian Wood", "song2"),
    NativeSelectOption("You Won't See", "song3", disabled = true),
    NativeSelectOption("Nowhere Man", "song4"),
    NativeSelectOption("Think For Yourself", "song5"),
    NativeSelectOption("The Word", "song6"),
    NativeSelectOption("Michelle", "song7", disabled = true),
    NativeSelectOption("What goes on", "song8"),
    NativeSelectOption("Girl", "song9"),
    NativeSelectOption("I'm looking through you", "song10"),
    NativeSelectOption("In My Life", "song11"),
    NativeSelectOption("Wait", "song12"),
)

private fun plainSongEntries(): List<NativeSelectEntry> = listOf(
    NativeSelectOption("Drive My Car", "song1"),
    NativeSelectOption("Norwegian Wood", "song2"),
    NativeSelectOption("You Won't See", "song3"),
    NativeSelectOption("Nowhere Man", "song4"),
    NativeSelectOption("Think For Yourself", "song5"),
    NativeSelectOption("The Word", "song6"),
    NativeSelectOption("Michelle", "song7"),
    NativeSelectOption("What goes on", "song8"),
    NativeSelectOption("Girl", "song9"),
    NativeSelectOption("I'm looking through you", "song10"),
    NativeSelectOption("In My Life", "song11"),
    NativeSelectOption("Wait", "song12"),
)

private fun groupedSongEntries(): List<NativeSelectEntry> = listOf(
    NativeSelectGroupOption("Rubber Soul", "Rubber Soul", rubberSoulOptions()),
    NativeSelectGroupOption(
        "Let It Be Album",
        "Let It Be",
        listOf(
            NativeSelectOption("Two Of Us", "Two Of Us"),
            NativeSelectOption("Dig A Pony", "Dig A Pony"),
            NativeSelectOption("Across The Universe", "Across The Universe"),
            NativeSelectOption("I Me Mine", "I Me Mine"),
            NativeSelectOption("Dig It", "Dig It"),
            NativeSelectOption("Let It Be", "Let It Be"),
            NativeSelectOption("Maggie Mae", "Maggie Mae"),
            NativeSelectOption("I've Got A Feeling", "I've Got A Feeling"),
            NativeSelectOption("One After 909", "One After 909"),
            NativeSelectOption("The Long And Winding Road", "The Long And Winding Road"),
            NativeSelectOption("For You Blue", "For You Blue"),
            NativeSelectOption("Get Back", "Get Back"),
        ),
    ),
)

private fun longLabelEntries(): List<NativeSelectEntry> = rubberSoulOptions().map { it as NativeSelectEntry }

private fun manyEntries(): List<NativeSelectEntry> =
    List(42000) { index -> NativeSelectOption(label = index.toString(), value = index.toString()) as NativeSelectEntry }

private fun moodTagEntries(palette: xyz.labmem.nativeui.theme.NativePalette): List<NativeSelectEntry> = listOf(
    NativeSelectOption("今天在摸鱼", "value1", tagColor = palette.success),
    NativeSelectOption("工作没做完", "value2", tagColor = palette.warning),
    NativeSelectOption("晚上要加班", "value3", tagColor = palette.error),
)

private fun personEntries(): List<NativeSelectEntry> = listOf(
    NativeSelectOption("07akioni", "07akioni"),
    NativeSelectOption("08akioni", "08akioni"),
    NativeSelectOption("09akioni", "09akioni"),
)

private fun customFieldEntries(): List<NativeSelectEntry> = groupedSongEntries()

private fun customOptionEntries(): List<NativeSelectEntry> = groupedSongEntries().map { entry ->
    when (entry) {
        is NativeSelectGroupOption -> entry.copy(label = "${entry.label}(Cool!)")
        is NativeSelectOption -> entry
    }
}

@Composable
private fun PersonSelectOptionLabel(option: NativeSelectOption) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectPersonAvatar(size = 24.dp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(option.label, color = NativeThemeDefaults.palette.text, fontSize = 14.sp)
            Text("description", color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PersonSelectSingleTag(option: NativeSelectOption) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectPersonAvatar(size = 24.dp)
        Text(
            text = option.label,
            color = NativeThemeDefaults.palette.text,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
private fun PersonSelectTag(option: NativeSelectOption, onClose: () -> Unit) {
    val palette = NativeThemeDefaults.palette
    Row(
        modifier = Modifier
            .background(Color(0xFFF3F5F6), RoundedCornerShape(999.dp))
            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
            .padding(start = 4.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SelectPersonAvatar(size = 22.dp)
        Text(option.label, color = palette.text, fontSize = 14.sp, maxLines = 1)
        Text(
            text = "×",
            color = palette.textMuted,
            fontSize = 12.sp,
            modifier = Modifier.clickable { onClose() },
        )
    }
}

@Composable
private fun SelectPersonAvatar(size: androidx.compose.ui.unit.Dp) {
    Image(
        painter = painterResource(Res.drawable.dropdown_render_avatar),
        contentDescription = null,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Color(0x14000000), RoundedCornerShape(999.dp)),
    )
}

@Composable
private fun SelectMoodTag(option: NativeSelectOption, onClose: () -> Unit) {
    val tone = option.tagColor ?: NativeThemeDefaults.palette.primary
    Row(
        modifier = Modifier
            .background(tone.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
            .border(1.dp, tone.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(option.label, color = tone, fontSize = 13.sp)
        Text("×", color = tone, fontSize = 12.sp, modifier = Modifier.clickable { onClose() })
    }
}

@Composable
private fun SelectDemoTooltip(text: String, content: @Composable () -> Unit) {
    var hovered by remember(text) { mutableStateOf(false) }
    var anchorBounds by remember(text) { mutableStateOf(IntRect.Zero) }
    Box(
        modifier = Modifier
            .onGloballyPositioned { anchorBounds = it.boundsInWindow().toIntRect() }
            .pointerHoverToggle(
                onEnter = { hovered = true },
                onExit = { hovered = false },
            ),
    ) {
        content()
        if (hovered && anchorBounds != IntRect.Zero) {
            Popup(
                popupPositionProvider = remember(anchorBounds) { SelectTooltipPositionProvider(anchorBounds) },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnClickOutside = false,
                    dismissOnBackPress = false,
                ),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1F2225), RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0x1A000000), RoundedCornerShape(6.dp)),
                    ) {
                        Text(
                            text = text,
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(10.dp, 5.dp)) {
                        val path = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width / 2f, size.height)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path, Color(0xFF1F2225))
                    }
                }
            }
        }
    }
}

private fun Modifier.pointerHoverToggle(onEnter: () -> Unit, onExit: () -> Unit): Modifier =
    this
        .onPointerEvent(androidx.compose.ui.input.pointer.PointerEventType.Enter) { onEnter() }
        .onPointerEvent(androidx.compose.ui.input.pointer.PointerEventType.Exit) { onExit() }

private class SelectTooltipPositionProvider(
    private val anchorBounds: IntRect,
    private val gap: Int = 4,
    private val margin: Int = 8,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = (this.anchorBounds.left + (this.anchorBounds.width - popupContentSize.width) / 2)
            .coerceIn(margin, windowSize.width - popupContentSize.width - margin)
        val topY = this.anchorBounds.top - popupContentSize.height - gap
        val bottomY = this.anchorBounds.bottom + gap
        val y = if (topY >= margin) topY else bottomY.coerceAtMost(windowSize.height - popupContentSize.height - margin)
        return IntOffset(x, y)
    }
}

private fun androidx.compose.ui.geometry.Rect.toIntRect(): IntRect = IntRect(
    left = left.toInt(),
    top = top.toInt(),
    right = right.toInt(),
    bottom = bottom.toInt(),
)

private fun basicSelectCode() = """
    val options = rubberSoulOptions().map { it as NativeSelectEntry }
    var value by remember { mutableStateOf<String?>(null) }

    NativeSelect(
        options = options,
        value = value,
        onValueChange = { value = it },
    )
""".trimIndent()

private fun sizeSelectCode() = """
    NativeSelect(
        options = songEntries,
        value = value,
        onValueChange = { value = it },
        size = NativeSize.Tiny,
    )
""".trimIndent()

private fun multipleSelectCode() = """
    var values by remember { mutableStateOf(listOf("song3")) }

    NativeSelect(
        options = songEntries,
        // 多选使用 values / onValuesChange，单选 value 保持 null。
        value = null,
        onValueChange = {},
        multiple = true,
        values = values,
        onValuesChange = { values = it },
    )
""".trimIndent()

private fun eventsSelectCode() = """
    NativeSelect(
        options = plainSongEntries(),
        value = value,
        onValueChange = { value = it },
        onValueChangeWithOption = { next, option ->
            eventLog = "value: ${'$'}next / option: ${'$'}{option?.label}"
        },
    )
""".trimIndent()

private fun filterableSelectCode() = """
    NativeSelect(
        options = plainSongEntries(),
        value = value,
        onValueChange = { value = it },
        filterable = true,
        placeholder = "选择歌曲",
    )
""".trimIndent()

private fun tagSelectCode() = """
    NativeSelect(
        options = songEntries,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        // tag 需要和 filterable 一起使用；remote 模式下不会创建本地选项。
        filterable = true,
        tag = true,
    )
""".trimIndent()

private fun menuWidthSelectCode() = """
    NativeSelect(
        options = longLabelEntries(),
        value = value,
        onValueChange = { value = it },
        consistentMenuWidth = false,
    )
""".trimIndent()

private fun remoteSelectCode() = """
    NativeSelect(
        options = remoteOptions,
        value = value,
        onValueChange = { value = it },
        // remote 下由 onSearch 更新 options，已选 option 会缓存用于展示 label。
        filterable = true,
        remote = true,
        loading = loading,
        clearable = true,
        onSearch = { keyword = it },
    )
""".trimIndent()

private fun remoteMultipleSelectCode() = """
    NativeSelect(
        options = remoteOptions,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        filterable = true,
        remote = true,
        loading = loading,
        clearable = true,
        // 多选远程搜索通常保留输入，方便连续选择。
        clearFilterAfterSelect = false,
        onSearch = { keyword = it },
    )
""".trimIndent()

private fun clearableSelectCode() = """
    NativeSelect(
        options = plainSongEntries(),
        value = value,
        onValueChange = { value = it },
        clearable = true,
    )
""".trimIndent()

private fun scrollEventSelectCode() = """
    var options by remember { mutableStateOf(plainSongEntries()) }

    NativeSelect(
        options = options,
        value = value,
        onValueChange = { value = it },
        onScroll = { progress ->
            if (progress >= 0.999f) {
                val base = options.size
                options = options + listOf(
                    NativeSelectOption("v1-${'$'}base", "v1-${'$'}base"),
                    NativeSelectOption("v2-${'$'}base", "v2-${'$'}base"),
                )
            }
        },
    )
""".trimIndent()

private fun groupSelectCode() = """
    NativeSelect(
        options = groupedSongEntries(),
        value = value,
        onValueChange = { value = it },
        filterable = true,
    )
""".trimIndent()

private fun manyOptionsSelectCode() = """
    val options = manyEntries()

    NativeSelect(
        options = options,
        value = value,
        onValueChange = { value = it },
    )
""".trimIndent()

private fun customOptionSelectCode() = """
    NativeSelect(
        options = customOptionEntries(),
        value = value,
        onValueChange = { value = it },
        // renderLabel 会同时影响菜单选项和已选 label。
        renderLabel = { option, _ ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("♪", fontSize = 14.sp)
                Text(
                    text = option.label,
                    color = if (option.value == "song1") Color.Red else NativeThemeDefaults.palette.text,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        },
    )
""".trimIndent()

private fun customSuffixSelectCode() = """
    NativeSelect(
        options = plainSongEntries(),
        value = value,
        onValueChange = { value = it },
        show = show,
        onShowChange = { show = it },
        arrow = { expanded ->
            DemoXIcon(
                key = if (expanded) "ionicons5:Flash" else "ionicons5:FlashOutline",
                size = 16.dp,
                tint = NativeThemeDefaults.palette.textMuted,
            )
        },
    )
""".trimIndent()

private fun actionSelectCode() = """
    NativeSelect(
        options = songEntries.take(4),
        value = value,
        onValueChange = { value = it },
        header = { Text("不知道放点什么") },
        action = { Text("如果你点开了这个例子，你可能需要它") },
    )
""".trimIndent()

private fun fallbackSelectCode() = """
    NativeSelect(
        options = songEntries,
        value = "一个不知哪里来的值",
        onValueChange = { value = it },
    )

    NativeSelect(
        options = songEntries,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        // 缺失值可以通过 fallbackOption 转成可展示的 option。
        fallbackOption = { raw -> NativeSelectOption(raw.take(2), raw) },
    )

    NativeSelect(
        options = songEntries,
        value = "一个不知哪里来的值",
        onValueChange = { value = it },
        placeholder = "无回退选项",
        // 设置为 null 后，缺失值不会生成回退选项。
        fallbackOption = null,
    )

    NativeSelect(
        options = songEntries,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        placeholder = "无回退选项",
        fallbackOption = null,
    )
""".trimIndent()

private fun maxTagCountSelectCode() = """
    NativeSelect(
        options = songEntries,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        maxTagCount = 2,
    )
""".trimIndent()

private fun addTooltipSelectCode() = """
    NativeSelect(
        options = songEntries,
        value = value,
        onValueChange = { value = it },
        // renderOption 接管整行选项内容；需要自己处理 disabled/selected 视觉。
        renderOption = { option, selected, _ ->
            SelectDemoTooltip(text = "Rubber Soul - ${'$'}{option.label}") {
                Text(
                    text = option.label,
                    color = when {
                        option.disabled -> NativeThemeDefaults.palette.textDisabled
                        selected -> NativeThemeDefaults.palette.primary
                        else -> NativeThemeDefaults.palette.text
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    )
""".trimIndent()

private fun renderTagSelectCode() = """
    NativeSelect(
        options = moodTagEntries(NativeThemeDefaults.palette),
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        renderTag = { option, onClose ->
            SelectMoodTag(option, onClose)
        },
    )
""".trimIndent()

private fun focusSelectCode() = """
    val controller = rememberNativeSelectController()

    NativeButton(text = "聚焦，一秒后失效") {
        // focus 只聚焦选择框，不打开下拉菜单；需要打开时调用 controller.open()。
        controller.focus()
        // 一秒后调用 controller.blur()
    }

    NativeSelect(
        options = emptyList(),
        value = value,
        onValueChange = { value = it },
        controller = controller,
        modifier = Modifier.width(200.dp),
    )
""".trimIndent()

private fun renderPersonSelectCode() = """
    NativeSelect(
        options = personEntries(),
        value = value,
        onValueChange = { value = it },
        // renderLabel 定制菜单项和单选展示，renderTag 定制已选展示。
        renderLabel = { option, _ -> PersonSelectOptionLabel(option) },
        renderTag = { option, _ -> PersonSelectSingleTag(option) },
    )
""".trimIndent()

private fun tagInputSelectCode() = """
    NativeSelect(
        options = emptyList(),
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        filterable = true,
        tag = true,
        showArrow = false,
        // show = false 时作为纯 Tag 输入框使用；回车创建，重复值不再追加。
        show = false,
    )
""".trimIndent()

private fun statusSelectCode() = """
    NativeSelect(
        options = emptyList(),
        value = value,
        onValueChange = { value = it },
        status = NativeStatus.Warning,
        placeholder = "",
    )
""".trimIndent()

private fun customFieldCode() = """
    val backendOptions = backendAlbums.map { album ->
        NativeSelectGroupOption(
            key = album.id,
            label = album.name,
            children = album.songs.map { song ->
                // Compose 侧用类型安全映射，不使用 labelField/valueField 字符串字段名。
                NativeSelectOption(label = song.name, value = song.id)
            },
        )
    }

    NativeSelect(
        options = backendOptions,
        value = value,
        onValueChange = { value = it },
        filterable = true,
    )
    NativeSelect(
        options = backendOptions,
        value = null,
        onValueChange = {},
        values = values,
        onValuesChange = { values = it },
        multiple = true,
        filterable = true,
    )
""".trimIndent()
