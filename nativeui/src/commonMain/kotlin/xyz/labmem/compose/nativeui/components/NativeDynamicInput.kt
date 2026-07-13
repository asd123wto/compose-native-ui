package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * @author ltty
 */
enum class NativeDynamicInputPreset {
    Input,
    Pair,
}

/**
 * 默认操作区排序按钮的移动方向。
 *
 * @author ltty
 */
enum class NativeDynamicInputMove {
    Up,
    Down,
}

internal data class NativeDynamicInputBounds(
    val min: Int,
    val max: Int?,
)

internal fun nativeDynamicInputBounds(min: Int, max: Int?): NativeDynamicInputBounds {
    val safeMin = min.coerceAtLeast(0)
    return NativeDynamicInputBounds(
        min = safeMin,
        max = max?.coerceAtLeast(safeMin),
    )
}

internal fun nativeDynamicInputIsControlled(value: List<Any?>?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeDynamicInputMoveTarget(
    type: NativeDynamicInputMove,
    index: Int,
    size: Int,
): Int? {
    val target = when (type) {
        NativeDynamicInputMove.Up -> index - 1
        NativeDynamicInputMove.Down -> index + 1
    }
    return target.takeIf { index in 0 until size && it in 0 until size }
}

/**
 * Pair 预设的数据项结构，对应 Naive UI 的 `{ key, value }`。
 *
 * @author ltty
 */
data class NativeDynamicInputPair(
    val key: String = "",
    val value: String = "",
)

/**
 * 空列表创建按钮的最小按钮属性集合。
 *
 * @author ltty
 */
data class NativeDynamicInputCreateButtonProps(
    val type: NativeButtonType? = null,
    val level: NativeButtonLevel = NativeButtonLevel.Ghost,
    val dashed: Boolean = true,
    val block: Boolean = true,
    val round: Boolean = false,
)

/**
 * 自定义内容 slot 的作用域。
 *
 * @author ltty
 */
data class NativeDynamicInputDefaultSlotScope(
    val value: Any?,
    val index: Int,
    val update: (Any?) -> Unit,
)

/**
 * 自定义操作 slot 的作用域。
 *
 * @author ltty
 */
data class NativeDynamicInputActionSlotScope(
    val value: Any?,
    val index: Int,
    val create: (Int) -> Unit,
    val remove: (Int) -> Unit,
    val move: (NativeDynamicInputMove, Int) -> Unit,
)

/**
 * Dynamic Input 动态输入组件。
 *
 * 组件状态语义对齐 Naive UI：`value` 传入时为受控模式，否则使用 `defaultValue`；
 * `create(index)` 会在 index 后插入新项，顶部创建按钮等价于在 -1 后插入。
 */
@Composable
fun NativeDynamicInput(
    value: List<Any?>? = null,
    defaultValue: List<Any?> = emptyList(),
    controlled: Boolean = false,
    modifier: Modifier = Modifier,
    preset: NativeDynamicInputPreset = NativeDynamicInputPreset.Input,
    min: Int = 0,
    max: Int? = null,
    keyField: ((Any?, Int) -> Any?)? = null,
    itemModifier: Modifier = Modifier,
    itemSpacing: Dp = 10.dp,
    placeholder: String = "",
    keyPlaceholder: String = "",
    valuePlaceholder: String = "",
    disabled: Boolean? = null,
    buttonSize: NativeSize? = null,
    showSortButton: Boolean = false,
    createButtonProps: NativeDynamicInputCreateButtonProps = NativeDynamicInputCreateButtonProps(),
    onCreate: ((Int) -> Any?)? = null,
    onRemove: ((Int) -> Unit)? = null,
    onUpdateValue: ((List<Any?>) -> Unit)? = null,
    onInput: ((List<Any?>) -> Unit)? = null,
    createButtonDefault: (@Composable () -> Unit)? = null,
    createButtonIcon: (@Composable () -> Unit)? = null,
    action: (@Composable (NativeDynamicInputActionSlotScope) -> Unit)? = null,
    content: (@Composable RowScope.(NativeDynamicInputDefaultSlotScope) -> Unit)? = null,
) {
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val controlledMode = nativeDynamicInputIsControlled(value, controlled)
    val mergedValue = if (controlledMode) value.orEmpty() else uncontrolledValue
    var latestOperationValue by remember { mutableStateOf(mergedValue) }
    var nextRowKey by remember { mutableStateOf(mergedValue.size) }
    var rowKeys by remember {
        mutableStateOf(List(mergedValue.size) { index -> "native-dynamic-input-row-$index" })
    }
    val objectRenderKeys = remember { NativeDynamicInputIdentityKeyStore() }
    val objectRenderKeyCounter = remember { NativeDynamicInputKeyCounter() }
    val formFieldState = rememberNativeFormFieldState(
        size = null,
        disabled = disabled,
        status = null,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedButtonSize = buttonSize ?: NativeThemeDefaults.componentDefaults.dynamicInput?.buttonSize
    val bounds = nativeDynamicInputBounds(min, max)
    val insertionDisabled = bounds.max != null && mergedValue.size >= bounds.max
    val removeDisabled = mergedValue.size <= bounds.min

    SideEffect {
        latestOperationValue = mergedValue
        val activeObjectItems = mutableListOf<Any>()
        mergedValue.forEach { item ->
            if (!nativeDynamicInputUsesIndexKey(item)) {
                activeObjectItems += item!!
            }
        }
        objectRenderKeys.retainAll(activeObjectItems)
    }

    LaunchedEffect(mergedValue.size) {
        if (rowKeys.size == mergedValue.size) return@LaunchedEffect
        rowKeys = if (rowKeys.size < mergedValue.size) {
            val appendCount = mergedValue.size - rowKeys.size
            val startKey = nextRowKey
            nextRowKey = startKey + appendCount
            rowKeys + List(appendCount) { index -> "native-dynamic-input-row-${startKey + index}" }
        } else {
            rowKeys.take(mergedValue.size)
        }
    }

    fun nextStableRowKey(): String {
        val key = "native-dynamic-input-row-$nextRowKey"
        nextRowKey += 1
        return key
    }

    fun doUpdateValue(next: List<Any?>) {
        latestOperationValue = next
        uncontrolledValue = next
        if (next == mergedValue) return
        onInput?.invoke(next)
        onUpdateValue?.invoke(next)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun updateItem(index: Int, nextItem: Any?) {
        val currentValue = latestOperationValue
        if (index !in currentValue.indices || resolvedDisabled) return
        val next = currentValue.toMutableList()
        nativeDynamicInputInheritObjectKey(
            keys = objectRenderKeys,
            counter = objectRenderKeyCounter,
            previous = next[index],
            next = nextItem,
        )
        next[index] = nextItem
        doUpdateValue(next)
    }

    fun createItem(index: Int) {
        val currentValue = latestOperationValue
        if (resolvedDisabled || (bounds.max != null && currentValue.size >= bounds.max)) return
        val insertIndex = (index + 1).coerceIn(0, currentValue.size)
        val nextItem = if (onCreate != null) {
            onCreate(insertIndex)
        } else {
            when {
                content != null -> null
                preset == NativeDynamicInputPreset.Pair -> NativeDynamicInputPair()
                else -> ""
            }
        }
        val next = currentValue.toMutableList()
        next.add(insertIndex, nextItem)
        rowKeys = rowKeys.toMutableList().also { keys ->
            keys.add(insertIndex.coerceIn(0, keys.size), nextStableRowKey())
        }
        doUpdateValue(next)
    }

    fun removeItem(index: Int) {
        val currentValue = latestOperationValue
        if (resolvedDisabled || currentValue.size <= bounds.min || index !in currentValue.indices) return
        onRemove?.invoke(index)
        val next = currentValue.toMutableList()
        next.removeAt(index)
        rowKeys = rowKeys.toMutableList().also { keys ->
            if (index in keys.indices) keys.removeAt(index)
        }
        doUpdateValue(next)
    }

    fun moveItem(type: NativeDynamicInputMove, index: Int) {
        val currentValue = latestOperationValue
        if (resolvedDisabled) return
        val targetIndex = nativeDynamicInputMoveTarget(type, index, currentValue.size) ?: return
        val next = currentValue.toMutableList()
        val current = next[index]
        next[index] = next[targetIndex]
        next[targetIndex] = current
        rowKeys = rowKeys.toMutableList().also { keys ->
            if (index in keys.indices && targetIndex in keys.indices) {
                val currentKey = keys[index]
                keys[index] = keys[targetIndex]
                keys[targetIndex] = currentKey
            }
        }
        doUpdateValue(next)
    }

    fun resolveRowIndex(rowKey: String, fallbackIndex: Int): Int {
        val keyIndex = rowKeys.indexOf(rowKey)
        return if (keyIndex >= 0) keyIndex else fallbackIndex
    }

    fun createItemByRow(rowKey: String, fallbackIndex: Int) {
        createItem(resolveRowIndex(rowKey, fallbackIndex))
    }

    fun removeItemByRow(rowKey: String, fallbackIndex: Int) {
        removeItem(resolveRowIndex(rowKey, fallbackIndex))
    }

    fun moveItemByRow(type: NativeDynamicInputMove, rowKey: String, fallbackIndex: Int) {
        moveItem(type, resolveRowIndex(rowKey, fallbackIndex))
    }

    Box(modifier = modifier.fillMaxWidth()) {
        if (mergedValue.isEmpty()) {
            NativeDynamicInputCreateButton(
                disabled = resolvedDisabled || insertionDisabled,
                buttonSize = resolvedButtonSize,
                createButtonProps = createButtonProps,
                createButtonDefault = createButtonDefault,
                createButtonIcon = createButtonIcon,
                onClick = { createItem(-1) },
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
            ) {
                mergedValue.forEachIndexed { index, item ->
                    val rowKey = rowKeys.getOrNull(index) ?: "native-dynamic-input-index-$index"
                    val renderKey = keyField?.invoke(item, index)
                        ?: nativeDynamicInputRenderKey(item, index, objectRenderKeys, objectRenderKeyCounter)
                    key(renderKey) {
                        NativeDynamicInputItem(
                            item = item,
                            index = index,
                            rowKey = rowKey,
                            itemModifier = itemModifier,
                            preset = preset,
                            placeholder = placeholder,
                            keyPlaceholder = keyPlaceholder,
                            valuePlaceholder = valuePlaceholder,
                            disabled = resolvedDisabled,
                            buttonSize = resolvedButtonSize,
                            showSortButton = showSortButton,
                            removeDisabled = removeDisabled,
                            insertionDisabled = insertionDisabled,
                            isLast = index == mergedValue.lastIndex,
                            content = content,
                            action = action,
                            onUpdateItem = ::updateItem,
                            onCreate = ::createItem,
                            onRemove = ::removeItem,
                            onMove = ::moveItem,
                            onCreateByRow = ::createItemByRow,
                            onRemoveByRow = ::removeItemByRow,
                            onMoveByRow = ::moveItemByRow,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeDynamicInputCreateButton(
    disabled: Boolean,
    buttonSize: NativeSize?,
    createButtonProps: NativeDynamicInputCreateButtonProps,
    createButtonDefault: (@Composable () -> Unit)?,
    createButtonIcon: (@Composable () -> Unit)?,
    onClick: () -> Unit,
) {
    NativeButton(
        text = "",
        modifier = if (createButtonProps.block) Modifier.fillMaxWidth() else Modifier,
        type = createButtonProps.type,
        level = createButtonProps.level,
        dashed = createButtonProps.dashed,
        block = createButtonProps.block,
        round = createButtonProps.round,
        size = buttonSize,
        disabled = disabled,
        icon = { createButtonIcon?.invoke() ?: NativeDynamicInputIcon(NativeDynamicInputIconKind.Add) },
        content = {
            val contentColor = LocalNativeButtonContentColor.current.takeIf { it != Color.Unspecified }
                ?: LocalContentColor.current
            CompositionLocalProvider(
                LocalNativeButtonContentColor provides contentColor,
                LocalContentColor provides contentColor,
            ) {
                if (createButtonDefault != null) {
                    createButtonDefault()
                } else {
                    androidx.compose.material3.Text(
                        text = NativeThemeDefaults.locale.dynamicInputCreateText,
                        color = contentColor,
                    )
                }
            }
        },
        onClick = onClick,
    )
}

@Composable
private fun NativeDynamicInputItem(
    item: Any?,
    index: Int,
    rowKey: String,
    itemModifier: Modifier,
    preset: NativeDynamicInputPreset,
    placeholder: String,
    keyPlaceholder: String,
    valuePlaceholder: String,
    disabled: Boolean,
    buttonSize: NativeSize?,
    showSortButton: Boolean,
    removeDisabled: Boolean,
    insertionDisabled: Boolean,
    isLast: Boolean,
    content: (@Composable RowScope.(NativeDynamicInputDefaultSlotScope) -> Unit)?,
    action: (@Composable (NativeDynamicInputActionSlotScope) -> Unit)?,
    onUpdateItem: (Int, Any?) -> Unit,
    onCreate: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onMove: (NativeDynamicInputMove, Int) -> Unit,
    onCreateByRow: (String, Int) -> Unit,
    onRemoveByRow: (String, Int) -> Unit,
    onMoveByRow: (NativeDynamicInputMove, String, Int) -> Unit,
) {
    Row(
        modifier = itemModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        if (content != null) {
            content(
                NativeDynamicInputDefaultSlotScope(
                    value = item,
                    index = index,
                    update = { onUpdateItem(index, it) },
                ),
            )
        } else {
            when (preset) {
                NativeDynamicInputPreset.Input -> NativeDynamicInputInputPreset(
                    value = item as? String ?: "",
                    placeholder = placeholder,
                    disabled = disabled,
                    onValueChange = { onUpdateItem(index, it) },
                )
                NativeDynamicInputPreset.Pair -> NativeDynamicInputPairPreset(
                    value = nativeDynamicInputPairFrom(item),
                    keyPlaceholder = keyPlaceholder,
                    valuePlaceholder = valuePlaceholder,
                    disabled = disabled,
                    onValueChange = { onUpdateItem(index, it) },
                )
            }
        }
        if (action != null) {
            action(
                NativeDynamicInputActionSlotScope(
                    value = item,
                    index = index,
                    create = onCreate,
                    remove = onRemove,
                    move = onMove,
                ),
            )
        } else {
            NativeDynamicInputDefaultAction(
                index = index,
                rowKey = rowKey,
                buttonSize = buttonSize,
                showSortButton = showSortButton,
                disabled = disabled,
                removeDisabled = removeDisabled,
                insertionDisabled = insertionDisabled,
                isLast = isLast,
                onCreate = onCreateByRow,
                onRemove = onRemoveByRow,
                onMove = onMoveByRow,
            )
        }
    }
}

@Composable
private fun RowScope.NativeDynamicInputInputPreset(
    value: String,
    placeholder: String,
    disabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    Box(modifier = Modifier.weight(1f)) {
        NativeFormIsolatedContent {
            NativeTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = placeholder,
                disabled = disabled,
            )
        }
    }
}

@Composable
private fun RowScope.NativeDynamicInputPairPreset(
    value: NativeDynamicInputPair,
    keyPlaceholder: String,
    valuePlaceholder: String,
    disabled: Boolean,
    onValueChange: (NativeDynamicInputPair) -> Unit,
) {
    Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeFormIsolatedContent {
            NativeTextField(
                value = value.key,
                onValueChange = { onValueChange(value.copy(key = it)) },
                modifier = Modifier.weight(1f),
                placeholder = keyPlaceholder,
                disabled = disabled,
            )
            NativeTextField(
                value = value.value,
                onValueChange = { onValueChange(value.copy(value = it)) },
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                placeholder = valuePlaceholder,
                disabled = disabled,
            )
        }
    }
}

@Composable
private fun NativeDynamicInputDefaultAction(
    index: Int,
    rowKey: String,
    buttonSize: NativeSize?,
    showSortButton: Boolean,
    disabled: Boolean,
    removeDisabled: Boolean,
    insertionDisabled: Boolean,
    isLast: Boolean,
    onCreate: (String, Int) -> Unit,
    onRemove: (String, Int) -> Unit,
    onMove: (NativeDynamicInputMove, String, Int) -> Unit,
) {
    Box(modifier = Modifier.padding(start = 20.dp)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            NativeButtonGroup(size = buttonSize, waveOverflowPadding = 0.dp) {
                NativeButton(
                    text = "",
                    circle = true,
                    disabled = disabled || removeDisabled,
                    icon = { NativeDynamicInputIcon(NativeDynamicInputIconKind.Remove) },
                    onClick = { onRemove(rowKey, index) },
                )
                NativeButton(
                    text = "",
                    circle = true,
                    disabled = disabled || insertionDisabled,
                    icon = { NativeDynamicInputIcon(NativeDynamicInputIconKind.Add) },
                    onClick = { onCreate(rowKey, index) },
                )
                if (showSortButton) {
                    NativeButton(
                        text = "",
                        circle = true,
                        disabled = disabled || index == 0,
                        icon = { NativeDynamicInputIcon(NativeDynamicInputIconKind.ArrowUp) },
                        onClick = { onMove(NativeDynamicInputMove.Up, rowKey, index) },
                    )
                    NativeButton(
                        text = "",
                        circle = true,
                        disabled = disabled || isLast,
                        icon = { NativeDynamicInputIcon(NativeDynamicInputIconKind.ArrowDown) },
                        onClick = { onMove(NativeDynamicInputMove.Down, rowKey, index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeDynamicInputIcon(kind: NativeDynamicInputIconKind) {
    val color = LocalNativeButtonContentColor.current.takeIf { it != Color.Unspecified }
        ?: LocalContentColor.current
    val painter = rememberNativeResourcePainter(kind.resourcePath) ?: return
    Image(
        painter = painter,
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = Modifier.size(16.dp),
    )
}

private enum class NativeDynamicInputIconKind(val resourcePath: String) {
    Add("drawable/dynamic_input_add.svg"),
    Remove("drawable/dynamic_input_remove.svg"),
    ArrowUp("drawable/dynamic_input_arrow_up.svg"),
    ArrowDown("drawable/dynamic_input_arrow_down.svg"),
}

private class NativeDynamicInputKeyCounter {
    private var value: Int = 0

    fun next(): String {
        value += 1
        return "native-dynamic-input-object-$value"
    }
}

private class NativeDynamicInputIdentityKeyStore {
    private data class Entry(val value: Any, val key: String)

    private val entries = mutableListOf<Entry>()

    fun getOrPut(value: Any, defaultValue: () -> String): String {
        return entries.firstOrNull { it.value === value }?.key
            ?: defaultValue().also { key -> entries += Entry(value, key) }
    }

    operator fun set(value: Any, key: String) {
        val index = entries.indexOfFirst { it.value === value }
        if (index >= 0) {
            entries[index] = Entry(value, key)
        } else {
            entries += Entry(value, key)
        }
    }

    fun retainAll(activeValues: List<Any>) {
        entries.removeAll { entry -> activeValues.none { active -> active === entry.value } }
    }
}

private fun nativeDynamicInputRenderKey(
    value: Any?,
    index: Int,
    objectKeys: NativeDynamicInputIdentityKeyStore,
    counter: NativeDynamicInputKeyCounter,
): Any {
    if (nativeDynamicInputUsesIndexKey(value)) return index
    return objectKeys.getOrPut(value!!) { counter.next() }
}

private fun nativeDynamicInputInheritObjectKey(
    keys: NativeDynamicInputIdentityKeyStore,
    counter: NativeDynamicInputKeyCounter,
    previous: Any?,
    next: Any?,
) {
    if (nativeDynamicInputUsesIndexKey(previous) || nativeDynamicInputUsesIndexKey(next)) return
    val previousKey = keys.getOrPut(previous!!) { counter.next() }
    keys[next!!] = previousKey
}

private fun nativeDynamicInputUsesIndexKey(value: Any?): Boolean {
    return value == null ||
        value is String ||
        value is Number ||
        value is Boolean ||
        value is Char ||
        value is Enum<*>
}

private fun nativeDynamicInputPairFrom(value: Any?): NativeDynamicInputPair {
    return when (value) {
        is NativeDynamicInputPair -> value
        is Pair<*, *> -> NativeDynamicInputPair(
            key = value.first?.toString().orEmpty(),
            value = value.second?.toString().orEmpty(),
        )
        is Map<*, *> -> NativeDynamicInputPair(
            key = value["key"]?.toString().orEmpty(),
            value = value["value"]?.toString().orEmpty(),
        )
        else -> NativeDynamicInputPair()
    }
}
