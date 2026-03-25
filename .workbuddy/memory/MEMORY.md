# try-compose-desktop 项目记忆

## 项目简介
Compose Desktop 组件库 Demo，作者自制的一套 JBU（JetBrains UI）组件：
- `JBU.Button` / `JBU.TextInput` / `JBU.Tabs`
- `JBM` 弹出层/消息管理器
- `GridBuild` 自适应栅格

## 主题适配架构（2026-03-23 新增）
- 新建 `xyz.labmme.jbu.theme.JBUColors` 数据类，定义所有组件颜色 token
- `lightJBUColors()` / `darkJBUColors()` 两套配色
- `LocalJBUColors` CompositionLocal + `JBUTheme(isDark) { }` 包裹函数
- 组件内通过 `val c = jbuColors`（即 `LocalJBUColors.current`）读取颜色
- **BtnEnums / InputEnums** 颜色函数签名改为接收 `JBUColors` 参数
- **ButtonBuilder / TextInputBuilder / TabsBuilder / MessageBuilder** 全部读 `jbuColors`
- **Main.kt** 层级：`MaterialTheme` → `JBUTheme(isDark)` → `Surface`

## NaiveUI 风格全面优化（2026-03-23）
所有组件已按 NaiveUI 设计规范重构：

### Button
- 圆角：tiny=2dp, small=3dp, medium=4dp, large=6dp（原统一 8dp）
- 动画：300ms cubic-bezier(0.4, 0, 0.2, 1)
- 新增：实色按钮阴影、Focus 蓝色聚焦环、hover 阴影加深
- 字间距调整为 0.05em 更紧凑

### Tabs
- 字号统一 14sp，选中字重 Medium
- 标签间距 24dp
- 底线高度 2dp，选中颜色 primary
- hover 时文字颜色渐变
- 动画统一 300ms NaiveEasing

### TextInput
- 圆角：small=3dp, default=4dp, large=6dp
- 字号统一 14sp
- 边框动画 300ms
- 聚焦边框颜色 primary

### Message
- 左侧新增 4dp 彩色指示条（根据 type 变化）
- 圆角、阴影优化
- 动画统一 300ms
- 布局改为 Row + Column 结构

### 主题颜色
- 语义色（primary/info/success/warning/error）调整为 NaiveUI 标准色值
- Light/Dark 两套配色完整适配

## 当前技术栈（2026-03-23 更新后）
- Kotlin: 2.1.20
- Compose Multiplatform: 1.8.0（已从 material 迁移到 material3）
- kotlinx-coroutines: 1.10.1（swing 调度器）
- Gradle: 9.4.1

## 架构
```
src/desktopMain/kotlin/
  xyz/labmme/
    demo/          # Demo 页面（Button/TextInput/Alert/Grid/Home）
    jbu/
      api/         # JBU（组件入口）、JBM（弹窗管理）、JBI（图标）、JBA（动画）
      module/      # 各组件实现（ButtonBuilder、TextInputBuilder 等）
      enums/       # 枚举（BtnEnums、InputEnums 等）
      style/       # 样式对象
      pojo/        # 数据类（TabsData）
      tool/        # 工具（toDp、density）
```

## 已知设计决策
- `ThemeMode` enum 定义在 Main.kt，亮/暗/系统三种模式
- `modal` 是全局 `JBM()` 实例，需在窗口关闭时调用 `modal.dispose()`
- 所有协程使用 `rememberCoroutineScope` 或 `LaunchedEffect`（无 GlobalScope）
- `BtnEnums.Level` 有 one/two/three/four/ghost 五级
- 统一动画曲线：`NaiveEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)`
