package xyz.labmem.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.logo_nativeui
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

    val cityOptions = remember {
        listOf<NativeSelectEntry>(
            NativeSelectOption("上海", "shanghai"),
            NativeSelectOption("杭州", "hangzhou"),
            NativeSelectOption("成都", "chengdu"),
            NativeSelectOption("深圳", "shenzhen"),
            NativeSelectOption("北京", "beijing"),
            NativeSelectOption("南京", "nanjing", disabled = true),
        )
    }
    val iconTagOptions = remember(
        palette.info,
        palette.success,
        palette.warning,
        palette.error,
    ) {
        listOf<NativeSelectEntry>(
                NativeSelectOption(
                    "上海",
                    "shanghai",
                    icon = { SelectCityIcon(color = palette.info, icon = Res.drawable.logo_nativeui) },
                    tagColor = palette.info,
                ),
                NativeSelectOption(
                    "杭州",
                    "hangzhou",
                    icon = { SelectCityXIcon(color = palette.success, iconKey = "ionicons5:EyeOutline") },
                    tagColor = palette.success,
                ),
                NativeSelectOption(
                    "成都",
                    "chengdu",
                    icon = { SelectCityXIcon(color = palette.warning, iconKey = "ionicons5:EyeOffOutline") },
                    tagColor = palette.warning,
                ),
                NativeSelectOption(
                    "深圳",
                    "shenzhen",
                    icon = { SelectCityXIcon(color = palette.error, iconKey = "ionicons5:Eye") },
                    tagColor = palette.error,
                ),
        )
    }
    val groupedOptions = remember {
        listOf<NativeSelectEntry>(
            NativeSelectGroupOption(
                key = "east",
                label = "华东",
                children = listOf(
                    NativeSelectOption("上海", "east-shanghai"),
                    NativeSelectOption("杭州", "east-hangzhou"),
                    NativeSelectOption("南京", "east-nanjing"),
                ),
            ),
            NativeSelectGroupOption(
                key = "south",
                label = "华南",
                children = listOf(
                    NativeSelectOption("深圳", "south-shenzhen"),
                    NativeSelectOption("广州", "south-guangzhou"),
                    NativeSelectOption("厦门", "south-xiamen"),
                ),
            ),
        )
    }
    val longOptions = remember {
        (1..240).map { index ->
            NativeSelectOption("数据选项 $index", "item-$index") as NativeSelectEntry
        }
    }
    val remotePool = remember {
        listOf(
            "Alpha", "Beta", "Gamma", "Delta", "Omega", "Lambda", "Kappa", "Sigma",
            "杭州研发中心", "上海总部", "深圳增长组", "成都交付组", "北京基础架构",
            "海外业务组", "低代码平台", "实时计算平台", "数据中台", "测试平台",
        )
    }

    var singleValue by remember { mutableStateOf<String?>(null) }
    var multipleValues by remember { mutableStateOf(listOf("shanghai", "chengdu")) }
    var disabledValue by remember { mutableStateOf<String?>(null) }
    var groupValue by remember { mutableStateOf<String?>(null) }
    var filterValue by remember { mutableStateOf<String?>(null) }
    var remoteValue by remember { mutableStateOf<String?>(null) }
    var remoteKeyword by remember { mutableStateOf("") }
    var remoteLoading by remember { mutableStateOf(false) }
    var remoteOptions by remember {
        mutableStateOf(
            remotePool.take(6).map { NativeSelectOption(it, it.lowercase()) as NativeSelectEntry },
        )
    }
    var tagValues by remember { mutableStateOf(listOf("alpha")) }
    var renderValues by remember { mutableStateOf(listOf("shanghai", "hangzhou")) }
    var controlledValue by remember { mutableStateOf<String?>(null) }
    var controlledShow by remember { mutableStateOf(false) }
    var placement by remember { mutableStateOf(NativeSelectPlacement.BottomStart) }
    var iconValue by remember { mutableStateOf<String?>(null) }
    var tagColorValues by remember { mutableStateOf(listOf("shanghai", "hangzhou")) }
    var focusValue by remember { mutableStateOf<String?>(null) }
    val focusController = rememberNativeSelectController()
    val longListController = rememberNativeSelectController()

    LaunchedEffect(remoteKeyword) {
        if (remoteKeyword.isBlank()) {
            remoteLoading = false
            remoteOptions = remotePool.take(6).map { NativeSelectOption(it, it.lowercase()) as NativeSelectEntry }
            return@LaunchedEffect
        }
        remoteLoading = true
        delay(320)
        remoteOptions = remotePool
            .filter { it.contains(remoteKeyword, ignoreCase = true) }
            .map { NativeSelectOption(it, it.lowercase()) as NativeSelectEntry }
        remoteLoading = false
    }

    DocPageHeader(
        title = "选择器 Select",
        subtitle = "选择器用于从预设集合中进行单选或多选，支持过滤、远程搜索、可创建与高级渲染。",
    )

    DocIntroSection(
        summary = "Select 组件按 Naive UI 的能力语义组织，覆盖基础选择、多选标签、过滤/远程、可创建和受控展开。",
        notes = listOf(
            "单选建议使用 value/onValueChange；多选建议使用 values/onValuesChange 并开启 multiple。",
            "过滤场景优先本地 filterable；数据量大或后端检索场景使用 remote + onSearch。",
            "可创建场景开启 tag，并结合 maxTagCount 与 renderTag 控制展示密度。",
        ),
    )

    NativeSection(title = "组件示例", subtitle = "代码为当前卡片实现（省略 import）") {
        DocCardGrid(
            cards = { listOf(
                DocDemoCardSpec(
                    title = "基础用法",
                    description = "单选、clearable 与默认占位文案。",
                    code = { """
                        var singleValue by remember { mutableStateOf<String?>(null) }
                        NativeSelect(
                            options = cityOptions,
                            value = singleValue,
                            onValueChange = { singleValue = it },
                            clearable = true
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = singleValue,
                        onValueChange = { singleValue = it },
                        clearable = true,
                        placeholder = "请选择城市",
                    )
                    Text(
                        text = "当前值：${singleValue ?: "未选择"}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "说明：fallbackOption 是兜底显示，不是回退到上一个值。",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "多选",
                    description = "multiple + maxTagCount，支持标签折叠展示。",
                    code = { """
                        var multipleValues by remember { mutableStateOf(listOf("shanghai", "chengdu")) }
                        NativeSelect(
                            options = cityOptions,
                            value = null,
                            onValueChange = {},
                            multiple = true,
                            values = multipleValues,
                            onValuesChange = { multipleValues = it },
                            clearable = true,
                            maxTagCount = 2
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = null,
                        onValueChange = {},
                        multiple = true,
                        values = multipleValues,
                        onValuesChange = { multipleValues = it },
                        clearable = true,
                        maxTagCount = 2,
                        placeholder = "请选择多个城市",
                    )
                },
                DocDemoCardSpec(
                    title = "禁用与状态",
                    description = "disabled 与 success / warning / error 状态。",
                    code = { """
                        NativeSelect(
                            options = cityOptions,
                            value = disabledValue,
                            onValueChange = { disabledValue = it },
                            disabled = true
                        )
                        NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, status = NativeStatus.Success)
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = disabledValue,
                        onValueChange = { disabledValue = it },
                        disabled = true,
                        placeholder = "禁用状态",
                    )
                    NativeSelect(
                        options = cityOptions,
                        value = singleValue,
                        onValueChange = { singleValue = it },
                        status = NativeStatus.Success,
                        placeholder = "成功状态",
                    )
                    NativeSelect(
                        options = cityOptions,
                        value = singleValue,
                        onValueChange = { singleValue = it },
                        status = NativeStatus.Warning,
                        placeholder = "警告状态",
                    )
                    NativeSelect(
                        options = cityOptions,
                        value = singleValue,
                        onValueChange = { singleValue = it },
                        status = NativeStatus.Error,
                        placeholder = "错误状态",
                    )
                },
                DocDemoCardSpec(
                    title = "尺寸",
                    description = "Tiny / Small / Medium / Large 四档尺寸。",
                    code = { """
                        NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Tiny)
                        NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Small)
                        NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Medium)
                        NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Large)
                    """.trimIndent() },
                ) {
                    NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Tiny, placeholder = "Tiny")
                    NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Small, placeholder = "Small")
                    NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Medium, placeholder = "Medium")
                    NativeSelect(options = cityOptions, value = singleValue, onValueChange = { singleValue = it }, size = NativeSize.Large, placeholder = "Large")
                },
                DocDemoCardSpec(
                    title = "分组选项",
                    description = "按分组展示并保持统一选择交互。",
                    code = { """
                        NativeSelect(
                            options = groupedOptions,
                            value = groupValue,
                            onValueChange = { groupValue = it },
                            placeholder = "请选择分组城市"
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = groupedOptions,
                        value = groupValue,
                        onValueChange = { groupValue = it },
                        placeholder = "请选择分组城市",
                    )
                },
                DocDemoCardSpec(
                    title = "本地过滤",
                    description = "先点击展开菜单，再输入关键字进行本地过滤。",
                    code = { """
                        NativeSelect(
                            options = cityOptions,
                            value = filterValue,
                            onValueChange = { filterValue = it },
                            filterable = true,
                            clearable = true
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = filterValue,
                        onValueChange = { filterValue = it },
                        filterable = true,
                        clearable = true,
                        placeholder = "点击展开后输入关键字",
                    )
                },
                DocDemoCardSpec(
                    title = "远程搜索",
                    description = "remote + onSearch，模拟服务端查询。",
                    code = { """
                        var remoteKeyword by remember { mutableStateOf("") }
                        var remoteLoading by remember { mutableStateOf(false) }
                        var remoteOptions by remember { mutableStateOf(listOf<NativeSelectEntry>()) }
                        LaunchedEffect(remoteKeyword) {
                            remoteLoading = true
                            delay(320)
                            remoteOptions = remotePool
                                .filter { it.contains(remoteKeyword, ignoreCase = true) }
                                .map<NativeSelectEntry> { NativeSelectOption(it, it.lowercase()) }
                            remoteLoading = false
                        }
                        NativeSelect(
                            options = remoteOptions,
                            value = remoteValue,
                            onValueChange = { remoteValue = it },
                            filterable = true,
                            remote = true,
                            loading = remoteLoading,
                            onSearch = { remoteKeyword = it },
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = remoteOptions,
                        value = remoteValue,
                        onValueChange = { remoteValue = it },
                        filterable = true,
                        remote = true,
                        loading = remoteLoading,
                        onSearch = { remoteKeyword = it },
                        placeholder = "输入关键字进行远程检索",
                        clearable = true,
                    )
                },
                DocDemoCardSpec(
                    title = "可创建与回退选项",
                    description = "tag 模式可创建新选项，结合 fallbackOption 兜底展示。",
                    code = { """
                        var tagValues by remember { mutableStateOf(listOf("alpha")) }
                        NativeSelect(
                            options = cityOptions,
                            value = null,
                            onValueChange = {},
                            multiple = true,
                            values = tagValues,
                            onValuesChange = { tagValues = it },
                            filterable = true,
                            tag = true,
                            fallbackOption = { raw -> NativeSelectOption("自定义: " + raw, raw) }
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = null,
                        onValueChange = {},
                        multiple = true,
                        values = tagValues,
                        onValuesChange = { tagValues = it },
                        filterable = true,
                        tag = true,
                        fallbackOption = { raw -> NativeSelectOption("自定义: $raw", raw) },
                        placeholder = "输入并回车创建",
                    )
                },
                DocDemoCardSpec(
                    title = "自定义渲染",
                    description = "renderOption / renderTag / renderLabel 定制展示。",
                    code = { """
                        NativeSelect(
                            options = cityOptions,
                            value = null,
                            onValueChange = {},
                            multiple = true,
                            values = renderValues,
                            onValuesChange = { renderValues = it },
                            renderOption = { option, selected, _ -> Row { Text(option.label); if (selected) Text(" 已选") } },
                            renderTag = { option, onClose -> DemoRenderTag(option.label, onClose) },
                            renderLabel = { option, _ -> Text("已选 ${'$'}{option.label}") },
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = null,
                        onValueChange = {},
                        multiple = true,
                        values = renderValues,
                        onValuesChange = { renderValues = it },
                        filterable = true,
                        renderLabel = { option, _ ->
                            Text("已选 ${option.label}", color = palette.text, fontWeight = FontWeight.Medium)
                        },
                        renderOption = { option, selected, _ ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(option.label, color = palette.text)
                                Text(if (selected) "已选" else option.value, color = palette.textMuted, fontSize = 12.sp)
                            }
                        },
                        renderTag = { option, onClose ->
                            Row(
                                modifier = Modifier
                                    .background(palette.primary.copy(alpha = if (palette.isDark) 0.24f else 0.14f), RoundedCornerShape(4.dp))
                                    .border(1.dp, palette.primary.copy(alpha = if (palette.isDark) 0.5f else 0.3f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(option.label, color = palette.primary, fontSize = 12.sp)
                                Text("×", color = palette.primary, modifier = Modifier.clickable { onClose() })
                            }
                        },
                    )
                },
                DocDemoCardSpec(
                    title = "受控展开 + 位置",
                    description = "show/onShowChange 控制展开，并支持上下方向位置。",
                    code = { """
                        var controlledShow by remember { mutableStateOf(false) }
                        var placement by remember { mutableStateOf(NativeSelectPlacement.BottomStart) }
                        NativeSelect(
                            options = cityOptions,
                            value = controlledValue,
                            onValueChange = { controlledValue = it },
                            show = controlledShow,
                            onShowChange = { controlledShow = it },
                            placement = placement
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = controlledValue,
                        onValueChange = { controlledValue = it },
                        show = controlledShow,
                        onShowChange = { controlledShow = it },
                        placement = placement,
                        placeholder = "受控展开示例",
                    )
                    DocDemoRow {
                        NativeButton(text = if (controlledShow) "收起" else "展开", size = NativeSize.Small) {
                            controlledShow = !controlledShow
                        }
                        NativeButton(text = "下方", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            placement = NativeSelectPlacement.BottomStart
                            controlledShow = true
                        }
                        NativeButton(text = "上方", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            placement = NativeSelectPlacement.TopStart
                            controlledShow = true
                        }
                    }
                    Text(
                        text = "当前 placement：${placement.name}",
                        color = palette.textMuted,
                        fontSize = 12.sp,
                    )
                },
                DocDemoCardSpec(
                    title = "图标、标签色与聚焦",
                    description = "内置图标与标签颜色，并支持 controller 聚焦/失焦。",
                    code = { """
                        val controller = rememberNativeSelectController()
                        NativeSelect(
                            options = cityOptions,
                            value = focusValue,
                            onValueChange = { focusValue = it },
                            filterable = true,
                            showOnFocus = true,
                            controller = controller
                        )
                        controller.focusInput()
                        controller.blurInput()
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = cityOptions,
                        value = focusValue,
                        onValueChange = { focusValue = it },
                        filterable = true,
                        showOnFocus = true,
                        controller = focusController,
                        placeholder = "点击“聚焦”自动展开",
                    )
                    DocDemoRow {
                        NativeButton(text = "聚焦", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            focusController.focusInput()
                        }
                        NativeButton(text = "失焦", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            focusController.blurInput()
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "实例控制与菜单设置",
                    description = "controller 手动清空/展开/收起，菜单宽度与滚动配置可控。",
                    code = { """
                        val controller = rememberNativeSelectController()
                        NativeSelect(
                            options = longOptions,
                            value = singleValue,
                            onValueChange = { singleValue = it },
                            controller = controller,
                            consistentMenuWidth = false,
                            menuMaxHeight = 220.dp,
                            virtualScroll = true
                        )
                        controller.open()
                        controller.close()
                        controller.clear()
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = longOptions,
                        value = singleValue,
                        onValueChange = { singleValue = it },
                        controller = longListController,
                        consistentMenuWidth = false,
                        menuMaxHeight = 220.dp,
                        virtualScroll = true,
                        placeholder = "长列表虚拟滚动",
                    )
                    DocDemoRow {
                        NativeButton(text = "展开", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            longListController.open()
                        }
                        NativeButton(text = "收起", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            longListController.close()
                        }
                        NativeButton(text = "清空", size = NativeSize.Small, level = NativeButtonLevel.Secondary) {
                            longListController.clear()
                        }
                    }
                },
                DocDemoCardSpec(
                    title = "图标选项",
                    description = "选项使用 svg 图标，单选场景展示图标与文本对齐。",
                    code = { """
                        var iconValue by remember { mutableStateOf<String?>(null) }
                        NativeSelect(
                            options = iconTagOptions,
                            value = iconValue,
                            onValueChange = { iconValue = it },
                            clearable = true
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = iconTagOptions,
                        value = iconValue,
                        onValueChange = { iconValue = it },
                        clearable = true,
                        placeholder = "请选择一个带图标的城市",
                    )
                },
                DocDemoCardSpec(
                    title = "标签色",
                    description = "多选标签使用 option.tagColor，便于区分不同选项。",
                    code = { """
                        var tagColorValues by remember { mutableStateOf(listOf("shanghai", "hangzhou")) }
                        NativeSelect(
                            options = iconTagOptions,
                            value = null,
                            onValueChange = {},
                            multiple = true,
                            values = tagColorValues,
                            onValuesChange = { tagColorValues = it },
                            clearable = true
                        )
                    """.trimIndent() },
                ) {
                    NativeSelect(
                        options = iconTagOptions,
                        value = null,
                        onValueChange = {},
                        multiple = true,
                        values = tagColorValues,
                        onValuesChange = { tagColorValues = it },
                        clearable = true,
                        placeholder = "请选择多个城市",
                    )
                },
            ) },
        )
    }

    DocApiSection(
        title = "NativeSelect API",
        rows = listOf(
            DocApiRow("options", "List<NativeSelectEntry>", "-", "选项数据（支持普通选项与分组）"),
            DocApiRow("value / onValueChange", "String? / (String?) -> Unit", "-", "单选值与回调"),
            DocApiRow("multiple", "Boolean", "false", "开启多选模式"),
            DocApiRow("values / onValuesChange", "List<String> / ((List<String>) -> Unit)?", "emptyList() / null", "多选值与回调"),
            DocApiRow("placeholder", "String", "\"请选择\"", "占位文本"),
            DocApiRow("disabled / clearable", "Boolean", "false", "禁用与清空按钮"),
            DocApiRow("filterable / remote", "Boolean", "false", "本地过滤与远程搜索"),
            DocApiRow("tag", "Boolean", "false", "允许创建自定义选项"),
            DocApiRow("loading", "Boolean", "false", "下拉加载状态"),
            DocApiRow("size", "NativeSize", "Medium", "尺寸（Tiny/Small/Medium/Large）"),
            DocApiRow("status", "NativeStatus", "Default", "状态（Success/Warning/Error）"),
            DocApiRow("showArrow / showCheckmark", "Boolean", "true / true", "是否显示箭头和选中勾选"),
            DocApiRow("consistentMenuWidth", "Boolean", "true", "菜单宽度是否与触发器一致"),
            DocApiRow("menuMaxHeight", "Dp", "320.dp", "菜单最大高度"),
            DocApiRow("virtualScroll", "Boolean", "true", "是否启用虚拟滚动容器"),
            DocApiRow("maxTagCount", "Int?", "null", "多选标签最大显示数量"),
            DocApiRow("clearFilterAfterSelect", "Boolean", "true", "选择后是否清空过滤词"),
            DocApiRow("clearCreatedOptionsOnClear", "Boolean", "true", "清空时是否移除动态创建项"),
            DocApiRow("showOnFocus", "Boolean", "false", "输入聚焦时自动展开"),
            DocApiRow("show / onShowChange", "Boolean? / ((Boolean) -> Unit)?", "null / null", "受控展开状态"),
            DocApiRow("placement", "NativeSelectPlacement", "BottomStart", "下拉位置（Bottom/Top + Start/End）"),
            DocApiRow("fallbackOption", "((String) -> NativeSelectOption)?", "默认回退", "值不存在时的兜底展示"),
            DocApiRow("onCreate", "(String) -> NativeSelectOption", "默认使用输入值", "创建新选项回调"),
            DocApiRow("renderLabel", "@Composable (NativeSelectOption, Boolean) -> Unit", "null", "触发器标签自定义"),
            DocApiRow("renderOption", "@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit", "null", "下拉选项自定义"),
            DocApiRow("renderTag", "@Composable (NativeSelectOption, () -> Unit) -> Unit", "null", "多选标签自定义"),
            DocApiRow("header / action / empty", "@Composable () -> Unit", "null", "菜单头部 / 底部动作 / 空态自定义"),
            DocApiRow("arrow", "@Composable (Boolean) -> Unit", "null", "箭头图标自定义"),
            DocApiRow("controller", "NativeSelectController?", "null", "实例控制器"),
            DocApiRow("modifier", "Modifier", "Modifier", "布局修饰"),
        ),
        eventRows = listOf(
            DocApiRow("onSearch", "((String) -> Unit)?", "null", "过滤词变化回调"),
            DocApiRow("onScroll", "((Float) -> Unit)?", "null", "菜单滚动回调"),
            DocApiRow("onClear", "(() -> Unit)?", "null", "清空回调"),
            DocApiRow("onFocus / onBlur", "(() -> Unit)?", "null", "展开与收起焦点回调"),
            DocApiRow("onShowChange", "((Boolean) -> Unit)?", "null", "菜单显隐变化回调"),
        ),
    )

    DocApiSection(
        title = "NativeSelectOption / NativeSelectGroupOption API",
        rows = listOf(
            DocApiRow("NativeSelectOption.label", "String", "-", "选项文案"),
            DocApiRow("NativeSelectOption.value", "String", "-", "选项值"),
            DocApiRow("NativeSelectOption.disabled", "Boolean", "false", "是否禁用"),
            DocApiRow("NativeSelectOption.icon", "@Composable (() -> Unit)?", "null", "选项图标（默认渲染可用）"),
            DocApiRow("NativeSelectOption.tagColor", "Color?", "null", "多选标签颜色（默认标签使用）"),
            DocApiRow("NativeSelectGroupOption.key", "String", "-", "分组唯一键"),
            DocApiRow("NativeSelectGroupOption.label", "String", "-", "分组标题"),
            DocApiRow("NativeSelectGroupOption.children", "List<NativeSelectOption>", "-", "分组选项列表"),
        ),
    )

    DocApiSection(
        title = "NativeSelectController API",
        rows = listOf(
            DocApiRow("open()", "() -> Unit", "-", "展开菜单"),
            DocApiRow("close()", "() -> Unit", "-", "收起菜单"),
            DocApiRow("focus() / focusInput()", "() -> Unit", "-", "聚焦并展开"),
            DocApiRow("blur() / blurInput()", "() -> Unit", "-", "失焦并收起"),
            DocApiRow("clear()", "() -> Unit", "-", "清空当前选择"),
        ),
    )

    DocSummarySection(
        summary = "Select 页面已经按统一标准完成：核心交互、扩展能力、示例代码与 API 文档全部可对照使用。",
        highlights = listOf(
            "覆盖单选、多选、分组、过滤、远程、可创建、自定义渲染与受控展开。",
            "支持 controller、菜单位置、虚拟滚动、标签折叠等复杂表单场景能力。",
            "术语和参数风格与现有 Button/Input/Tabs/Message/Notification 保持一致。",
        ),
    )
}

@Composable
private fun SelectCityIcon(
    color: Color,
    icon: org.jetbrains.compose.resources.DrawableResource,
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(13.dp),
        )
    }
}

@Composable
private fun SelectCityXIcon(
    color: Color,
    iconKey: String,
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        DemoXIcon(
            key = iconKey,
            size = 13.dp,
            tint = color,
        )
    }
}
