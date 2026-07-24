# NativeUI 0.4 功能建议

日期：2026-07-15

来源：使用 NativeUI v3 的外部项目。本文保留原始建议，采纳状态与实施阶段见 `V4_DEVELOPMENT_ROADMAP.md`。

## 1. 建议概览

希望 NativeUI 0.4 增加以下通用能力：

| 优先级 | 建议能力 |
| --- | --- |
| P0 | 完善组件右键、长按、双击和上下文菜单定位 |
| P0 | 保证 DataTable 行激活与单元格子交互的事件仲裁稳定 |
| P1 | DataTable 分页完整透传 Pagination 配置和插槽 |
| P0 | 增加 NativeUI Inspector 组件注册协议 |
| P0 | 增加组件选择、边界高亮和属性查看 |
| P0 | 为 NativeUpload 增加请求身份和终态保护 |
| P1 | 增加可选的组件组合执行统计 |
| P1 | 增加统一的 Native DevTools 面板 |
| P1 | 增加通用可重排列表和拖拽手柄 |
| P1 | 增加统一的跨平台文件选择 API |
| P2 | 公开图片资源到 `Painter` 的加载 API |
| P2 | 增加可选的 Compose Desktop 窗口 UI 适配模块 |

## 2. 上下文交互

### 2.1 统一事件模型

希望所有具有公开 part 的组件统一支持：

- 单击。
- 双击。
- 右键。
- 长按。
- Hover 变化。
- Focus 变化。

事件对象建议同时提供局部坐标和窗口坐标：

```kotlin
@Stable
class NativePointerEvent internal constructor(
    val position: Offset,
    val positionInWindow: Offset?,
    val targetBoundsInWindow: Rect?,
    val button: NativePointerButton,
    val modifiers: NativeKeyModifiers,
)
```

### 2.2 上下文菜单锚点

希望增加统一锚点模型，使右键菜单不需要调用方自行执行坐标换算：

```kotlin
@Immutable
data class NativeContextMenuAnchor(
    val positionInWindow: Offset,
    val targetBoundsInWindow: Rect?,
)
```

`NativeDropdown` 或新的 `NativeContextMenu` 可以直接接收该锚点：

```kotlin
NativeContextMenu(
    show = show,
    anchor = anchor,
    options = options,
    onShowChange = { show = it },
)
```

### 2.3 Tabs 支持

希望 `NativeTabs` 的每个 tab、label、close、add 等公开 part 都能获得稳定身份和上下文事件：

```kotlin
NativeTabsInteractions(
    tab = NativeTabsPartInteractions { scope ->
        NativeInteractions(
            onContextClick = { event ->
                openMenu(scope.index, event.contextMenuAnchor)
            },
        )
    },
)
```

需要覆盖横向、纵向、滚动、高 DPI、窗口边缘翻转以及 disabled 状态。

### 2.4 DataTable 行激活

希望 `NativeDataTable.onRowClick` 在文本选择、单元格渲染内容、滚动检测和子按钮同时存在时仍有明确、稳定的事件规则：

- 普通文本和非交互单元格单击应稳定触发行激活。
- 子按钮、复选框、展开按钮等交互控件应只执行自身动作，并明确是否冒泡到行。
- 轻微指针移动应使用公开的 click slop，不应随机取消点击。
- 单击、双击、右键和滚动之间应由统一手势仲裁器决定优先级。
- 提供 `NativeDataTableRowInteractions` 或等价 API，允许调用方分别处理 activate、double click、context click 和 hover。

建议为事件补充消费来源，便于调试复杂单元格：

```kotlin
@Immutable
data class NativeDataTableRowActivation(
    val rowKey: Any,
    val rowIndex: Int,
    val sourceColumnKey: Any?,
    val consumedByChild: Boolean,
    val pointer: NativePointerEvent,
)
```

### 2.5 DataTable 分页委托

希望 `NativeDataTablePagination` 直接复用并完整透传 `NativePagination` 的公开能力，而不是只保留少量分页字段。至少应支持：

- `prefix`、`suffix`、`prev`、`next`、`goto` 和 `label` 插槽。
- `pageSlot`、`responsive`、`displayOrder` 和 `showQuickJumpDropdown`。
- 带自定义 label 和 disabled 状态的 `NativePaginationSizeOption`。
- Page-size picker 应默认不可清空，或公开独立 `sizePickerClearable` 配置，不应意外继承全局 Select 的 clearable 默认值。
- DataTable 本地分页与 remote 分页保持相同的布局和响应式行为。
- 允许调用方调整分页栏对齐、间距、上边距和是否占满宽度。

建议直接使用组合配置，减少两套 API 演进不同步：

```kotlin
@Immutable
data class NativeDataTablePagination(
    val pagination: NativePaginationOptions,
    val alignment: Alignment.Horizontal = Alignment.End,
)
```

## 3. NativeUI Inspector

### 3.1 支持范围

希望 Inspector 能查看：

- NativeUI 组件根节点。
- 组件公开 part。
- 组件父子关系。
- 组件稳定 key 或 index。
- 组件窗口坐标和实际尺寸。
- disabled、loading、selected、focused、expanded 等公开状态。
- size、type、placement 等公开配置。
- 当前生效的 palette、semantic token 和 component override。

对于普通 Compose 内容，可以通过显式 Modifier 加入 Inspector：

```kotlin
Modifier.nativeInspectable(
    name = "Toolbar",
    key = "main-toolbar",
)
```

### 3.2 建议数据模型

```kotlin
@Immutable
data class NativeInspectionNode(
    val id: String,
    val rootId: String,
    val parentId: String?,
    val component: String,
    val part: String?,
    val stableKey: String?,
    val boundsInWindow: Rect?,
    val state: NativePartState?,
    val properties: Map<String, NativeInspectionValue>,
    val composition: NativeCompositionStats?,
)
```

`NativeInspectionValue` 建议使用受控 sealed model，不接受任意对象，避免隐式执行昂贵或不安全的 `toString()`。

### 3.3 注册宿主

```kotlin
@Composable
fun NativeInspectionHost(
    enabled: Boolean,
    state: NativeInspectionState = rememberNativeInspectionState(),
    content: @Composable () -> Unit,
)
```

关闭时应完全停止节点注册、坐标监听和统计采样。

## 4. 组件选择和高亮

希望增加类似元素选择器的交互：

1. 进入选择模式。
2. 指针移动时命中最深层已登记节点。
3. 绘制组件边界、尺寸和名称。
4. 单击锁定节点。
5. 在 Inspector 中定位对应组件。

需要正确处理：

- 嵌套组件。
- Popup、Popover、Dropdown、Modal 和 Drawer。
- 多个 Compose root。
- 多窗口。
- 滚动和缩放。
- 虚拟列表中的动态挂载与卸载。

高亮层不能改变原组件测量结果，也不能阻塞正常绘制。

## 5. 组合执行统计

希望 NativeUI 在 Debug 模式下提供组件级组合执行统计：

```kotlin
@Immutable
data class NativeCompositionStats(
    val compositionPasses: Long,
    val estimatedRecompositionPasses: Long,
    val passesPerSecond: Double,
    val mountCount: Long,
    val disposeCount: Long,
    val lastComposedAtMillis: Long?,
    val accuracy: NativeCompositionMetricAccuracy,
)
```

建议展示：

- 首次组合时间。
- 累计组合执行次数。
- 最近 1 秒和 5 秒执行速率。
- Mount 和 Dispose 次数。
- 当前是否仍在布局树中。
- 高频执行警告。

实现时需要满足：

- 仅在 Debug 功能启用时计数。
- 统计写入不能触发被观察组件再次重组。
- 区分 composition、layout 和 draw invalidation。
- 默认只统计组件根和稳定公开 part。
- 明确标记数据是库内插桩还是编译器追踪结果。

库内插桩不能精确解释 State 触发来源、Compose 跳过原因、Slot Table 或完整 Modifier Node。这些信息应明确标记为不支持，不应使用近似数据冒充。

## 6. Native DevTools

希望提供统一的 NativeUI Debug 面板，建议包含：

- Components：组件树和搜索。
- Layout：坐标、尺寸、可见性和高亮。
- Compose：Recomposer 聚合状态和组件组合统计。
- Theme：palette、semantic tokens 和 component overrides。

建议 API：

```kotlin
@Composable
fun NativeDevTools(
    show: Boolean,
    onShowChange: (Boolean) -> Unit,
    inspectionState: NativeInspectionState,
    extensions: List<NativeDevToolsExtension> = emptyList(),
)
```

扩展接口只负责提供额外页面，不规定页面的数据来源：

```kotlin
interface NativeDevToolsExtension {
    val id: String
    val title: String
    val order: Int

    @Composable
    fun Content()
}
```

建议将 Inspector 和 DevTools 放入独立的 `nativeui-debug` artifact，避免普通构建默认携带完整调试实现。

## 7. 可重排列表

希望增加可复用的 `NativeReorderableList` 或等价能力，覆盖设置面板、列管理和导航排序等通用场景：

- 受控和非受控顺序。
- 鼠标拖拽、触摸长按拖拽和键盘移动。
- 可选拖拽手柄。
- 拖拽占位、插入位置和移动动画。
- 垂直滚动区域边缘自动滚动。
- disabled 项和固定项。
- 拖拽开始、移动、取消和完成事件。
- 稳定 key，避免顺序变化时丢失子项状态。

建议 API：

```kotlin
NativeReorderableList(
    items = items,
    key = { it.id },
    onMove = { from, to -> move(from, to) },
) { item, dragHandle ->
    NativeListItem(
        prefix = { dragHandle() },
        content = { NativeText(item.label) },
    )
}
```

拖拽实现应由组件内部统一处理 pointer、触摸、坐标换算、滚动和动画，调用方不需要自行添加 `pointerInput`。

## 8. 文件选择 API

希望公开独立于 Upload 组件的文件选择能力，覆盖：

- 打开单个文件。
- 打开多个文件。
- 选择保存路径和建议文件名。
- 选择目录。
- 扩展名、MIME 和文件类型过滤。
- 初始目录和最近目录策略。
- 宿主窗口绑定。
- 明确的取消结果。
- 协程调用和平台错误模型。

建议使用统一 options 和结果类型：

```kotlin
sealed interface NativeFileDialogMode {
    data object OpenFile : NativeFileDialogMode
    data object OpenFiles : NativeFileDialogMode
    data class SaveFile(val suggestedFileName: String? = null) : NativeFileDialogMode
    data object SelectDirectory : NativeFileDialogMode
}

@Immutable
data class NativeFileDialogOptions(
    val mode: NativeFileDialogMode,
    val title: String? = null,
    val initialDirectory: String? = null,
    val filters: List<NativeFileDialogFilter> = emptyList(),
)

suspend fun showNativeFileDialog(
    options: NativeFileDialogOptions,
): NativeFileDialogResult
```

Upload、InputFile 等组件应复用同一平台实现，但文件选择 API 本身不依赖任何具体组件。

## 9. Upload 任务状态一致性

希望 `NativeUpload` 为每次提交和重试生成稳定请求身份，所有进度、完成、失败和取消回调都绑定到对应请求，避免上一轮请求的迟到回调修改下一轮状态。

建议保证：

- 每次 submit/retry 都生成单调递增的 attempt 或 request token。
- `Pending -> Uploading -> Finished/Error/Removed` 到达终态后，迟到进度不能重新写回 `Uploading`。
- 取消后立即使当前 token 失效，后续进度和完成回调成为 no-op。
- retry 使用新 token，旧请求回调不能覆盖新请求。
- 取消与删除使用不同语义；取消被拒绝时必须保留文件项和当前状态，不能继续写成 `Error` 或 `Removed`。
- 请求可以显式进入不可取消的提交阶段，组件应隐藏或禁用取消入口，并允许展示对应状态。
- `registerCancel` 支持同步和异步取消完成通知，并能返回接受或拒绝结果。
- 受控 `fileList` 模式与非受控模式使用同一状态机规则。

建议把裸回调收敛为带身份的请求句柄：

```kotlin
interface NativeUploadRequestHandle {
    val token: NativeUploadRequestToken
    val active: Boolean

    fun progress(value: NativeUploadTransferProgress): Boolean
    fun beginCommit(): Boolean
    fun finish(): Boolean
    fun fail(message: String? = null): Boolean
    fun registerCancel(cancel: suspend () -> NativeUploadCancelDecision)
}

sealed interface NativeUploadCancelDecision {
    data object Accepted : NativeUploadCancelDecision
    data class Rejected(val message: String? = null) : NativeUploadCancelDecision
}
```

返回 `Boolean` 可明确告知调用方本次状态提交是否仍属于当前有效请求。`beginCommit()` 成功后，取消必须返回 `Rejected`，文件项继续保留直到 `finish()` 或 `fail()`。组件内部仍需做最终状态校验，不能只依赖调用方自行过滤。

## 10. 图片 Painter API

希望公开 NativeUI 现有图片加载能力对应的 Painter API：

```kotlin
@Composable
fun rememberNativeImagePainter(
    src: String?,
    fallbackSrc: String? = null,
    rasterSize: IntSize? = null,
): NativePainterLoadResult
```

建议返回明确状态：

```kotlin
sealed interface NativePainterLoadResult {
    data object Loading : NativePainterLoadResult
    data class Success(val painter: Painter) : NativePainterLoadResult
    data class Error(val cause: Throwable? = null) : NativePainterLoadResult
}
```

需要与 `NativeImage` 复用同一套缓存、SVG 栅格化、fallback 和跨平台加载逻辑。

## 11. Desktop 窗口 UI

希望按需增加独立的 Desktop 扩展模块，例如 `nativeui-desktop-window`，提供：

- NativeUI 风格标题栏。
- 最小化、最大化、恢复和关闭按钮。
- 可拖拽区域。
- 双击标题栏最大化或恢复。
- 全屏状态切换控件。
- WindowState 与 NativeUI 主题同步。
- 窗口边框和 Resize 命中区。

该能力应作为 Desktop 专用 UI 扩展，不进入 `commonMain` 核心组件。

## 12. 性能和安全要求

- 所有 Debug 能力默认关闭。
- 关闭后不保留组件节点、坐标或统计数据。
- 组件卸载时必须及时注销 registry 节点。
- 虚拟列表只登记当前已组合的项目。
- 属性面板默认不读取输入内容。
- 不自动收集任意对象或文本值。
- Popup 和多窗口使用独立 `rootId`。
- Inspector 刷新应批量采样，不能让每次统计变化触发整棵 UI 重组。
- 不应把 Compose 内部非稳定 API 暴露成 NativeUI 公共契约。
- 文件选择结果不得隐式读取文件正文。
- Upload 终态校验应为常数复杂度，不能因进度更新扫描整个历史请求集合。

## 13. 验收建议

- Tabs 右键菜单不需要额外的 pointer 坐标适配。
- Inspector 能正确选择和高亮嵌套组件。
- Popup、Drawer、Modal 和多窗口节点能正确归属。
- 组件卸载后 registry 不残留节点。
- Debug 开关关闭时不启动采样任务。
- 组合统计不会形成自激重组。
- Painter API 与 `NativeImage` 使用相同缓存和错误语义。
- 可重排列表支持鼠标、触摸和键盘操作，滚动区域拖拽不丢失稳定 key。
- 文件选择 API 覆盖打开单文件、多文件、保存路径、目录和取消结果。
- Upload 取消、失败或完成后，迟到进度不能恢复为 Uploading。
- Upload 快速取消后重试时，旧请求回调不能覆盖新请求。
- Desktop、Android 和 Wasm 完成公共 API 编译验证。
- Desktop 和 Wasm 完成鼠标右键验证。
- Android 完成长按语义验证。
- 文档明确说明 NativeUI Inspector 不是 IDE Layout Inspector 的完整替代品。
