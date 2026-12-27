# 原生 Compose Liquid Glass 导航栏（`glassnav` 模块）

基于 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 2.0.2：

- `io.github.kyant0:backdrop:2.0.2`
- `io.github.kyant0:shapes:1.2.1`
- Jetpack Compose Multiplatform 1.13.0（Android）

## 模块说明

- `glassnav/`：原生导航栏实现
  - `GlassNav.kt`：`GlassNav.install(activity, webView)` 入口、JS 桥 `NativeNavBridge`、`WebViewBackdrop`（用 `webView.draw(canvas)` 抓取导航栏背后区域作为玻璃背板）
  - `LiquidBottomTabs.kt` / `LiquidBottomTab.kt`：玻璃胶囊容器与标签按钮（vibrancy / blur / lens）
  - `TabIcons.kt`：与网页一致的 5 个标签图标（主页、日历、统计、工资、我的）
- `demo/`：独立演示 App，同时用于产出 R8 压缩后的 payload（`classes.dex`）与 `libandroidx.graphics.path.so`

## 构建 payload

环境：JDK 21，Android SDK（compileSdk 37 / build-tools 37），Gradle 9.9.3。

```bash
JAVA_HOME=/path/to/jdk-21 ANDROID_HOME=/path/to/android-sdk \
  gradle :demo:assembleRelease --no-daemon
```

产物：`demo/build/outputs/apk/release/demo-release-unsigned.apk`。

`demo/build.gradle.kts` 已启用 `isMinifyEnabled = true`、`isShrinkResources = true`，`demo/proguard-rules.pro` 保留：

- `cn.hgz.gongshi.glassnav.GlassNav` 及其 `install` 方法
- 所有 `@JavascriptInterface` 桥方法（`onReady` / `onTabChanged` / `onThemeChanged` / `onContentChanged` / `setVisible`）
- `org.jetbrains.annotations`（dontwarn）

## 合并进主 APK

1. 用 apktool 构建 `app/`（`apktool b app -o unsigned.apk --use-aapt2`）
2. 从 payload APK 中取：
   - `classes.dex` → 以 `classes2.dex` 写入主 APK
   - `lib/<abi>/libandroidx.graphics.path.so` → 以不压缩（STORED）方式写入主 APK 的对应 ABI 目录
3. `zipalign -f -p 4 ...` 对齐，再用发布 keystore `apksigner sign` 签名

主 `MainActivity.smali` 仅在 `Build.VERSION.SDK_INT >= 24` 时调用 `GlassNav.install`；Android 5/6（API 21–23）缺少 Compose 1.13 所需的最低 API，自动保留原网页底部导航栏作为兜底。若原生安装抛异常，`GlassNav.install` 返回 `false`，同样回退网页导航。

## JS 桥协议（`window.NativeNavBridge`）

| 方法 | 方向 | 说明 |
| --- | --- | --- |
| `onReady(tab, dark)` | 网页 → 原生 | 隐私政策已同意且首屏就绪，初始化标签与主题并显示导航栏 |
| `onTabChanged(tab)` | 网页 → 原生 | 网页内部切页后同步原生选中态 |
| `onThemeChanged(dark)` | 网页 → 原生 | 主题切换后同步玻璃明暗 |
| `onContentChanged()` | 网页 → 原生 | 内容渲染/滚动后刷新玻璃背板快照 |
| `setVisible(visible)` | 网页 → 原生 | 隐私弹窗、底部抽屉、二级页面（`body.pushed`）出现时隐藏导航栏，关闭后恢复 |
| `window.__nativeNavSetTab(tab)` | 原生 → 网页 | 点击/拖动原生标签时切换网页页面 |
