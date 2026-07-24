# NativeUI v4 人工目视验收手册

状态：2026-07-24 本机发布验收与 Maven Central 发布已记录，跨平台人工验收待外部执行
更新时间：2026-07-24
适用范围：V4-R2 Inspector、V4-R7 DevTools/ReorderableList/Painter/Desktop Window、V4-R8 DataTable/Pagination/FileDialog/Upload，以及 v4 改造后的整体视觉回归

## 1. 验收边界

自动化测试已经覆盖状态归一化、事件顺序、注册生命周期、统计窗口、主题覆盖枚举、图片缓存 key、三端编译和打包。人工验收只负责自动化无法可靠判断的内容：像素观感、真实指针/触摸手势、输入法、窗口管理器行为、平台辅助功能和控件遮挡。

以下情况不能记为人工通过：

- 只看到 Gradle 构建成功，没有实际打开对应页面。
- 只在一个 Desktop 系统完成窗口检查，却把 Windows、macOS、X11 或 Wayland 一并勾选。
- Web Canvas 已挂载但没有实际点击；Canvas 自动截图超时也不能作为像素证据。
- Android 只安装 APK，没有在真机或模拟器上完成触摸、IME 和 TalkBack 检查。
- 某项因平台不支持而降级，却没有记录平台、桌面环境和实际降级结果。

## 2. 证据与结论格式

每次验收先记录：

```text
日期/提交：
验收人：
平台与版本：
桌面环境/显示协议：例如 Windows 11、macOS 15、KDE Wayland、GNOME X11
设备/浏览器：
分辨率、缩放、DPI、字体缩放：
主题与语言：浅色/深色，zh-CN/en-US
Demo 启动命令或安装包：
日志/控制台错误：无，或附完整错误
证据路径：截图、录屏、日志
结论：PASS / FAIL / BLOCKED
```

单项通过必须同时满足：功能结果正确、布局无重叠或裁切、文字可读、操作后无异常日志。失败时保存操作前后截图或短录屏，并记录最短复现步骤；不能用“偶现”代替证据。

## 3. 启动入口

在仓库根目录执行。

Desktop：

```bash
bash ./gradlew :desktopDemo:run --console plain --no-configuration-cache
```

Web/Wasm：

```bash
bash ./gradlew :webDemo:wasmJsBrowserDevelopmentRun --console plain --no-configuration-cache
```

Android：

```bash
bash ./gradlew :androidDemo:assembleDebug :androidDemo:installDebug --console plain --no-configuration-cache
```

APK 位于 `androidDemo/build/outputs/apk/debug/androidDemo-debug.apk`。Android 验收时同时保留 `adb logcat`，Web 验收时保持浏览器 Console 打开，Desktop 验收时保留 Gradle 运行日志。

## 4. 最低平台矩阵

| 平台 | 最低人工覆盖 | 必查差异 |
| --- | --- | --- |
| Windows | Windows 11，100% 和 150% 缩放 | 标题栏拖拽、边缘缩放、最大化、系统吸附和阴影边界 |
| macOS | 当前支持版本，Retina 显示 | 全屏切换、Spaces、Dock、非原生 traffic-light 菜单边界 |
| Linux | 至少一套 X11 和一套 Wayland | 全局指针坐标、拖拽/resize 降级、托盘实现 |
| Android | 手机竖屏、手机横屏或平板，字体 1.0x 和 1.3x | 触摸长按、IME、返回键、TalkBack、窄屏换行 |
| Web | Chromium 和 Firefox；至少一个 390x844 触摸视口 | Canvas 尺寸、浏览器缩放、Pointer/Touch、Console |

每个平台至少跑一次浅色和深色。Desktop/Web 再覆盖一个不小于 150% 的高 DPI 或浏览器缩放场景，以及宽度 390 到 520 px 的窄视口。

## 5. Inspector 与 Popup root

入口：侧栏进入 `Customization`，找到“组件选择与边界高亮”卡片。

1. 确认卡片显示“选择组件”“清除选择”“打开 DevTools”和非零节点数，卡片内部 Button、Checkbox、Input、Select 均完整可见。
2. 点击“选择组件”，依次悬停 Card 空白、Button 文字、Checkbox 标签和 Input 输入区。高亮框必须紧贴当前公开 part，不能覆盖到无关控件，也不能在滚动后停留在旧位置。
3. 点击 Button 文字。选中节点应是最深的 `NativeButton / label`，而不是总是停在 Button root；再次选择 Input 输入区应是 `NativeInput / input`。
4. 在 Input 输入一段明确的测试秘密，例如 `visual-secret-7421`，再选中 Input。下方安全属性和 DevTools Layout 页只能显示 `<redacted>`，任何位置都不得出现原文。
5. 打开 Select，记录打开前节点数；选择 Popup 中的 option。Popup 节点必须使用独立 `rootId`，高亮坐标与弹层位置一致。关闭 Popup 后，相关节点应从 Components 页消失，节点数恢复，不能残留不可见节点。
6. 点击“退出选择”。之后 Button、Checkbox、Input、Select 必须恢复正常业务交互，Overlay 不得继续拦截点击。
7. 点击“清除选择”。高亮、选中节点和 Layout 详情同步清空。

通过标准：最深节点命中正确、边界随布局更新、输入始终脱敏、Popup 独立 root 挂载和清理正确、退出选择后不阻塞原控件。

## 6. Native DevTools 四页

仍在 Inspector 卡片中点击“打开 DevTools”。面板不应挤压或遮住关闭按钮，窄视口允许占据大部分宽度，但不能溢出屏幕。

### Components

1. 搜索 `NativeButton`，列表只保留匹配节点；清空搜索后完整树恢复。
2. 点击不同层级节点，选中背景和 Inspector 高亮同步变化。
3. 打开、关闭 Select Popup，确认独立 root 的节点随生命周期出现和消失。

### Layout

1. 对已选节点检查 `rootId`、`parentId`、`mounted`、`visibleBounds`。
2. `x/y/width/height` 应为有限数值，尺寸与高亮框一致，滚动页面后坐标应更新。
3. Input 的安全属性必须是 `<redacted>`；普通 Boolean、枚举和尺寸属性应可读。
4. “Select component/选择组件”和“Clear/清除”应与卡片外按钮控制同一状态。

### Compose

1. `mountedNodes` 应大于 0，mount/dispose 与打开关闭 Popup 的行为方向一致。
2. 连续点击 Checkbox、输入字符、打开关闭 Select，1 秒统计应短暂变化；停止操作并等待至少 6 秒，1 秒/5 秒窗口不能永久保留旧高峰。
3. 计数不能出现负数、NaN 或无限值。页面中的限制说明必须明确这些值是 NativeUI 插桩估算，不是完整 Compose 编译器/Slot Table 数据。

### Theme

1. 检查 effective palette 的色块和十六进制值可见，`isDark` 与当前主题一致。
2. 切换全局浅色/深色后重新打开面板，`isDark`、palette 色块和 semantic token 必须随主题变化。
3. component overrides 的 active 列表必须与当前 `NativeComponentThemeOverrides` 实际配置一致；没有覆盖时显示 `-`，不能伪报默认值为 override。

通过标准：四页都能滚动和切换，数据与当前选择/主题/生命周期一致，面板关闭后不再遮挡页面。

## 7. NativeReorderableList

入口：侧栏进入 `List`，找到“可重排列表”。示例包含 24 项，其中“安全策略”为固定项，“归档”为禁用项，并启用独立拖拽手柄。

### 鼠标与触控板

1. 从非手柄的文字区域开始拖动，列表不得重排。
2. 从普通项手柄开始拖动，拖动中的 item 视觉不能突然变高、缩小或导致列表横向跳动。
3. 在固定项同一侧移动普通项，松手后顺序和“移动结果”必须一致。
4. 尝试跨越“安全策略”，普通项不得穿过固定项。
5. 从“安全策略”手柄开始拖动，不能启动；从“归档”手柄开始拖动，也不能启动。
6. 快速拖动后取消或把指针移出窗口，列表不能卡在半透明/抬起状态。

### 键盘

1. 用 Tab 将焦点移到普通项或手柄。
2. 分别使用 `Ctrl+方向键` 和 `Alt+方向键` 移动；结果、回调来源和最终顺序必须正确。
3. 固定项与禁用项不能由键盘启动移动，也不能越过固定项。
4. 焦点应跟随被移动的业务 key，不能跳到旧 index 对应的另一项。
5. 完成一次移动后切换中英文，标签应更新但当前业务顺序和事件来源不能重置。

### 触摸与自动滚动

1. 在 Android 或触摸 Web 上短按普通项，不能误启动拖拽；长按手柄后才进入拖拽。
2. 长按后上下移动，列表应稳定换位；系统滚动手势与拖拽状态不能同时抢占造成抖动。
3. 自动滚动需要使用至少 20 项、内容高度明显大于视口的验收数据。把拖动项保持在视口顶部/底部边缘 2 秒，列表应连续向对应方向滚动；移回中部或松手后立即停止。
4. 开启“下次 Pointer 拖拽中刷新”，然后持续拖动普通项。演示会在拖拽开始后自动替换一个外部 key；当前拖拽应显示“已取消 / Pointer”并同步新顺序，不能在结束时提交旧 index。“立即刷新 key”可用于空闲状态的同路径检查。

通过标准：Pointer/Keyboard 两类结果一致；Touch 仅长按启动；fixed 是不可跨越边界；disabled 不能主动移动；取消、外部更新和自动滚动都不留下错误状态。

## 8. Image Painter、fallback 与缓存

入口：侧栏进入 `Image`，检查“共享 Painter 加载”“加载失败”和普通图片预览示例。

1. “共享 Painter 加载”必须最终显示图片，不能长期停留在 Loading，也不能出现空白 Canvas。
2. 切换到其他页面再返回 Image。相同 `src + rasterSize` 应复用缓存，第二次显示不能出现明显的长时间解码空白；这一步只做可见回归，缓存 key 正确性以自动化测试为准。
3. “加载失败”示例的主来源失败后必须显示 fallback；日志顺序应先 error 再 load，fallback 图不能被误当作可预览的主图。
4. 检查 Raster/SVG 在 1x 与高 DPI 下没有拉伸、裁切、锯齿突变；把无效 rasterSize 视为未指定尺寸，不能生成异常缓存条目。
5. 打开普通图片预览，验证旋转、原始尺寸、缩放、滚轮、拖动回弹、上一张/下一张、Esc 和关闭按钮。Popup 不应被 DevTools 或 Inspector 遮挡。
6. Web Console、Android logcat 和 Desktop 日志中不得出现未处理的 decode、fetch 或资源异常。

## 9. Desktop Window

入口：启动 `desktopDemo`，直接检查 `NativeUI Desktop` 主窗口。Windows、macOS、Linux X11 和 Linux Wayland 必须分别记录，不能互相代替。

### 通用窗口行为

1. 标题栏标题、应用图标和最小化/最大化/全屏/关闭控件完整可见，没有与页面导航重叠。
2. 在标题文字和空白区拖动窗口；按钮区域不能触发拖动。
3. 双击标题栏在普通与最大化间切换；最大化图标应同步变为还原，再次操作恢复原尺寸与位置。
4. 最小化后从任务栏/Dock 恢复。全屏进入和退出后，窗口内容、焦点和尺寸状态正确。
5. 从四边和四角 resize，最小尺寸生效，光标/命中区方向正确，内容不穿过标题栏。
6. 点击关闭。托盘可用时窗口隐藏且进程继续，从托盘恢复后状态保留；托盘不可用时按当前宿主策略退出。记录实际 fallback。
7. 使用一个 `NativeWindow(resizable = false)` 验收壳：不应显示最大化/还原按钮，双击标题栏不能最大化，边缘 resize 不能改变尺寸。

### Windows

- 验证拖到屏幕边缘时窗口管理器的吸附结果。NativeUI 不承诺复制 Windows 11 最大化按钮的 snap-layout 菜单，因此缺少该原生菜单不判为组件 bug。
- 检查无边框窗口阴影和任务栏最大化边界；若由系统策略缺失，记录系统版本和截图，不把它写成跨平台已通过。

### macOS

- 验证 NativeUI 自绘控制、Dock 激活、全屏动画和 Spaces 切换。组件不模拟 traffic-light 长按菜单；不能按原生红黄绿按钮外观作为通过条件。
- 全屏退出后确认原窗口尺寸恢复，菜单栏/Dock 不永久遮住内容。

### Linux X11 与 Wayland

- 分别记录桌面环境和显示协议。X11 应完成拖动与边缘 resize；Wayland 若 compositor 拒绝全局指针坐标，允许拖动/resize 降级，但按钮状态和应用内容不能损坏。
- 验证当前托盘后端以及关闭到托盘/恢复；不同桌面环境的 AppIndicator、Dorkbox、AWT fallback 分别记录。

通过标准：NativeUI 自己控制的状态始终正确；系统不开放的 snap、阴影、traffic-light 菜单或 Wayland 坐标能力只可按文档降级，不能导致崩溃、假按钮或状态不同步。

## 10. Android 专项

1. 用手指完成 Inspector 选择、Select Popup、Reorder 长按拖拽和 Image 预览，不能只用模拟器鼠标。
2. Input 获取焦点后检查软键盘、输入、清除、返回键收起、再次聚焦；切换横竖屏后值和焦点策略符合页面预期。
3. 开启 TalkBack，逐项滑动到 Button、Input、Select、Reorder handle。角色、可操作状态和标签可理解；disabled/fixed 不能被播报为可移动。
4. 字体调到 1.3x，检查 DevTools tab、按钮、卡片 API 表和标题不重叠。无法容纳时应换行或滚动，不得裁掉最长单词。
5. 检查系统返回键依次关闭图片预览/Popup/当前浮层，不应直接留下透明遮罩或退出错误页面。

## 11. 整体视觉回归

每个平台最后对首页、Customization、List、Image 和至少一个 Popup 密集页面执行：

1. 浅色、深色各截一组同尺寸截图，检查前景/背景对比、边框、禁用态和焦点环。
2. 高 DPI/缩放下检查 1 px 边框、图标、文字基线和 Canvas 清晰度。
3. 窄视口检查侧栏、顶部工具、DevTools、Popup 和长文本；不得出现横向不可达内容、互相遮挡或按钮文字溢出。
4. 快速滚动页面并反复开关 Popup/DevTools 30 次。节点数应回落，内存不能持续无界增长，日志无异常。
5. 切换 zh-CN/en-US，检查标题、按钮和最长 API 文案。语言切换不能重置无关业务状态或产生重复节点。

## 12. V4-R8 DataTable、Pagination、文件对话框与 Upload

### DataTable 行激活

1. 普通文本、单元格空白和自定义非交互内容短点击各一次，确认 `onRowClick` 与 `onRowActivation` 各执行一次，row/key/index、来源列和窗口坐标正确。
2. 点击 selection checkbox 与 expand 按钮，确认只执行子控件动作；`onRowClick` 不执行，`onRowActivation` 恰好一次且 `consumedByChild = true`。
3. 在普通单元格内做小于 click slop 的轻微移动后释放，仍应激活；超过 slop 的拖选、触摸滚动和横向滚动均不得激活。
4. 检查固定列、横向滚动、虚拟行、键盘语义、双击和右键；来源列、行 identity 与上下文菜单锚点不能因滚动或高 DPI 偏移。

### DataTable Pagination

1. 分别检查本地与 remote 分页的 prefix、suffix、prev、next、goto、label 插槽，切页和 page-size 更新只能回调一次。
2. 检查 custom size label、disabled size option、quick jumper、quick-jump dropdown、pageSlot 和 displayOrder；size picker 不得出现意外清空入口。
3. 切换 responsive Auto/Off，并在 390、640 和 1280 px 宽度检查 simple、size picker、quick jumper 和分页项布局；不得重叠或越界。
4. 切换 loading 与 pagination disabled，所有分页入口应统一不可操作；对齐、间距、上边距和 fillMaxWidth 应与配置一致。

### NativeFileDialog

1. Desktop、Android、Web 各执行单文件、多文件、目录、保存和取消。结果必须分别为非空 Selected、Cancelled 或明确 Error，不能把平台失败伪装成空选择。
2. 验证扩展名和 MIME 过滤、建议保存名、初始目录与最近目录策略。平台不支持的过滤或最近目录能力按文档降级，不得崩溃。
3. Desktop 用 Frame 与 Dialog owner 各打开一次，确认对话框绑定正确；Android 分别检查显式 owner 与预安装 bridge，并确认重启后仍可使用持久化的 content/tree Uri 权限。
4. Web 在 Chromium 和 Firefox 检查 input 单选/多选/目录；保存能力只在 File System Access API 可用且安全上下文中要求成功，不支持时必须返回 Unsupported。
5. 选择结果只读取元数据，不应因大文件选择立即产生整文件读取、明显内存峰值或 UI 卡顿。

### Upload 请求状态

1. 上传中取消返回 Accepted：文件保留并进入 cancelled Error，旧进度/完成回调全部无效；随后 retry 使用新 token 并可正常完成。
2. 上传中取消返回 Rejected：文件保持 Uploading、请求保持 active，后续进度和完成仍有效；快速重复取消不得并发调用取消处理多次。
3. 调用 `beginCommit()` 后显示 Committing，进度仍可更新但取消入口隐藏或无效；最终只能由 finish/fail 进入终态。
4. Finished/Error/Cancelled/Removed 后发送迟到 progress/finish/fail，UI 和受控 `fileList` 均不得回到 Uploading；受控与非受控模式各执行一次。
5. 分别检查新 request handle 与旧兼容回调/registerCancel。取消与删除必须是不同操作，卸载组件后外部请求不得继续向已释放组件写状态。

本节在本轮没有真实跨平台系统对话框与完整交互证据前保持 `BLOCKED`；自动化编译和状态机测试不能替代上述人工结果。

## 13. 2026-07-24 本机发布验收证据

本次验收基于 `a5026c95` 后待归档并标记为 `v0.4.0` 的发布工作树。以下结论只覆盖实际执行的平台和操作，不替代第 4 节的完整平台矩阵。

### Web Chromium 运行抽检

- 入口：`webDemo/build/dist/wasmJs/productionExecutable`，由本机 HTTP server 提供给 Codex 内置 Chromium 浏览器。
- Desktop viewport：`1280x720`。Compose root 与视口同尺寸，启动阶段达到 `rebuilt interactive ready`；实际打开 DataTable 的“行激活与子控件仲裁”和“完整 Pagination 委托”、Upload、Image 的 Painter/fallback/lazy/preview、Customization 和 Inspector 示例。
- DevTools 的 Components、Layout、Compose、Theme 四页均实际打开；可见 mounted nodes、composition/layout/draw passes、生效 palette 与 semantic token 等运行数据，“打开 DevTools”命令可用。
- Mobile viewport：`390x844`。页面宽度与视口一致，没有页面级横向溢出；移动头部和组件搜索实际可打开，启动阶段达到 `rebuilt interactive ready`。
- Console 无应用 error；Electron 自身 CSP warning 不属于应用异常。Image fallback 示例产生的无效图片请求是预期输入。
- BLOCKED：内置浏览器的 `Page.captureScreenshot` 对 Compose Canvas 超时，因此没有桌面或移动像素截图；Popup 生命周期、Reorder 指针/触摸、深浅色和高 DPI 也未在本次抽检重新完整执行。
- 结论：运行、关键页面交互和结构化窄屏 smoke `PASS`；像素和完整交互矩阵 `BLOCKED`。

### Linux/KDE Wayland 运行抽检

- 入口：`desktopDemo/build/compose/binaries/main/app/NativeUI Demo/bin/NativeUI Demo`，对应 Debian 包 `desktopDemo/build/compose/binaries/main/deb/nativeui-demo_0.4.0-1_amd64.deb`。
- `createDistributable` 与 `packageDistributionForCurrentOS` 的 80 个任务通过；app image classpath 含五个 `0.4.0` JAR。Debian 包元数据为 `nativeui-demo / 0.4.0-1 / amd64`，SHA-256 为 `d86fd0101f74328a6f53574b1a5dcb4b882769b0ea57f8d5fdd46ab6b2cca6df`。
- 分发版启动日志在约 2.37 秒达到 `rebuilt interactive ready`，AppIndicator 托盘安装成功；进程稳定运行 20 秒，无应用异常后由 smoke timeout 终止。既有同版本候选还在 KDE Wayland 创建过 `1660x993` 的 `NativeUI Desktop` 窗口。
- BLOCKED：当前 Wayland 会话不能稳定激活并定向截取该 XWayland 窗口，因此没有窗口像素证据，也未据此宣称标题栏拖拽、resize、托盘恢复或 `resizable=false` 全部通过。
- 结论：分发版启动、窗口创建与托盘安装 `PASS`；窗口交互与像素验收 `BLOCKED`。

未执行项：Windows、macOS、Linux X11、Android 真机触摸/IME/TalkBack、Web Firefox、完整深浅色和高 DPI。它们保持 `BLOCKED`，不能由本机 smoke 推断为通过。

## 14. 最终签字表

| 验收项 | Windows | macOS | Linux X11 | Linux Wayland | Android | Web Chromium | Web Firefox |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Inspector/Popup root | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未完整执行 | BLOCKED：未执行 | PARTIAL：最深节点 PASS，Popup/像素 BLOCKED | BLOCKED：未执行 |
| DevTools 四页 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未完整执行 | BLOCKED：未执行 | PARTIAL：运行 PASS，像素 BLOCKED | BLOCKED：未执行 |
| Reorder Pointer/Keyboard | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未完整执行 | BLOCKED：未执行 | BLOCKED：未完整执行 | BLOCKED：未执行 |
| Reorder Touch/自动滚动 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 |
| Painter/fallback/预览 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未完整执行 | BLOCKED：未执行 | PARTIAL：加载 PASS，预览/像素 BLOCKED | BLOCKED：未执行 |
| DataTable/Pagination R8 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | PARTIAL：两组 demo/委托页面运行 PASS，完整手势/像素 BLOCKED | BLOCKED：未执行 |
| NativeFileDialog | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 |
| Upload 请求状态 R8 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 |
| Desktop Window | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | PARTIAL：启动/窗口/托盘 PASS，交互/像素 BLOCKED | 不适用 | 不适用 | 不适用 |
| 浅色/深色/高 DPI/窄屏 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未完整执行 | BLOCKED：未执行 | PARTIAL：390x844 边界 PASS，其余 BLOCKED | BLOCKED：未执行 |
| Console/logcat/运行日志 | BLOCKED：未执行 | BLOCKED：未执行 | BLOCKED：未执行 | PASS：启动日志无应用异常 | BLOCKED：未执行 | PASS：Console 无应用 error | BLOCKED：未执行 |

只有所有适用格都有 `PASS + 证据路径`，或有经过确认的平台降级记录，才可以把“完整跨平台人工目视验收”标记完成。当前表中的 `BLOCKED` 是发布后继续跟踪的已知验收缺口，不得改写为已覆盖平台。
