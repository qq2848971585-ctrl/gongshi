# 工时（Gongshi）

一个 **本地离线** 的 Android 工时记录工具：记录每天的工作时长，按设置好的时薪计算工资，支持发薪、扣款、统计、Excel 导入导出、本地备份、桌面小部件与断记提醒。

- 应用名称：工时
- 包名：`cn.hgz.gongshi`
- 当前版本：**5.25**（`versionCode 61`）
- 系统要求：Android 5.0+（`minSdk 21`），`targetSdk 35`
  - Android 7.0+（API 24+）启用原生 Compose Liquid Glass 底部导航栏
  - Android 5.0–6.0（API 21–23）自动使用原网页底部导航栏
- 开发者联系邮箱：`2856047180@qq.com`

> 本应用为单机离线应用，不设账号体系，不接入广告、统计或任何第三方 SDK，不会将你的数据上传到开发者服务器；全部数据只保存在你的设备本地。

---

## 下载安装

- **最新版本下载**：<https://github.com/qq2848971585-ctrl/gongshi/releases/latest>
- 仓库内安装包：[`dist/gongshi-5.25.apk`](dist/gongshi-5.25.apk)
- 校验值见 [`dist/SHA256SUMS.txt`](dist/SHA256SUMS.txt)

当前版本 APK 的 SHA-256：

```text
a068f69037ae7e48591f1e1672adefa72d76758308285314710d0ddf418c71de  gongshi-5.25.apk
```

### 安装提示

- 从 5.20 起使用同一张发布证书签名，5.20 / 5.21 / 5.22 / 5.23 / 5.24 / 5.25 之间可以直接覆盖安装，不会丢数据。
- 如果你手机上是更早的 5.19 或来自其他渠道的版本（签名不同），请先备份数据，卸载旧版后再安装本仓库的 APK。
- 本仓库**不包含签名 keystore**。其他自行编译的 APK 签名不同，不能覆盖安装官方发布包。

---

## 功能特性

- **工时记录**：选择日期、填写工时（支持小数，如 7.5），快速增减
- **工资计算**：按时间段设置时薪，自动计算今日工资、本月应得
- **发薪与扣款**：记录发薪、扣款，统计实发/应发
- **日历与统计**：月度工时圆环、目标进度、每日明细、月度趋势
- **Excel 导入导出**：兼容原始表格模板，支持导出 `.xlsx`
- **本地备份**：JSON / CSV 导出与导入，支持恢复上次备份
- **桌面小部件**：小、中、大三种尺寸，支持快捷加/减工时与快速输入
- **断记提醒**：可选的每日提醒通知
- **深色模式**：跟随系统或手动切换
- **原生 Liquid Glass 导航栏（5.24）**：Android 7.0+ 使用 Jetpack Compose + AndroidLiquidGlass 2.0.2 实现的玻璃底部导航栏（实时折射/模糊、点击与拖动切换、主题同步）；低版本与初始化失败时保留网页导航栏
- **隐私与合规**：
  - 首次启动隐私政策弹窗（拒绝则退出，同意后进入）
  - 应用内独立隐私政策页、权限说明页、备案信息说明
  - 「清除全部本地数据」（同时视为撤回同意）
  - Android 15 适配：`targetSdk 35`、Edge-to-edge、预测性返回兼容等

---

## 隐私与权限

公开隐私政策：

- GitHub Pages：<https://qq2848971585-ctrl.github.io/gongshi-privacy/>
- 仓库内：[`docs/privacy-policy.html`](docs/privacy-policy.html)

权限说明：

| 权限 | 用途 |
| --- | --- |
| `INTERNET` | 仅用于加载 `127.0.0.1` 本机回环页面（应用界面），**不访问任何外部网络** |
| `POST_NOTIFICATIONS` | 断记提醒通知（Android 13+，开启提醒时才申请） |
| `VIBRATE` | 操作反馈振动 |
| `RECEIVE_BOOT_COMPLETED` | 开机后恢复桌面小部件与提醒 |
| `WRITE_EXTERNAL_STORAGE`（maxSdk 28） | 仅 Android 6–9 导出文件时申请 |

网络安全配置：`usesCleartextTraffic=false`，仅允许 `127.0.0.1` / `localhost` 本机回环明文，`allowBackup=false`。

应用已移除所有 WebDAV / 云同步功能（5.21 起），定位为纯本地离线工具；按小米现行规则属于单机应用，无需办理 APP 备案。若未来新增联网功能，需要重新办理 APP 备案并更新隐私政策。

---

## 源码结构

本仓库的源码主体是可直接用 apktool 重新构建的反编译工程（smali + 资源 + 前端页面），位于 [`app/`](app/)；5.24 起原生导航栏的 Kotlin 源码在 [`native-nav/`](native-nav/)：

```text
app/
├── AndroidManifest.xml      # 清单：权限、组件、安全配置
├── apktool.yml              # 版本号 / minSdk / targetSdk
├── assets/
│   ├── index.html           # 应用前端界面与全部业务逻辑（HTML/CSS/JS）
│   └── template.xlsx        # Excel 导出模板
├── res/                     # 布局、图标、字符串、小部件、网络安全配置等
└── smali/                   # 原生层（WebView 容器、本机回环服务、小部件、通知等）
native-nav/                  # 原生 Compose Liquid Glass 导航栏（Gradle 工程）
├── glassnav/                # GlassNav.install / WebViewBackdrop / LiquidBottomTabs
├── demo/                    # 独立演示 App，并产出 R8 payload（classes2.dex + lib）
└── README.md                # 原生模块构建与 JS 桥协议说明
tests/                       # jsdom 自动化测试（隐私合规、原生导航桥）
dist/
├── gongshi-5.23.apk
├── gongshi-5.24.apk
├── gongshi-5.25.apk         # 当前版本已签名发布包（与 Releases 资产一致）
└── SHA256SUMS.txt
docs/
└── privacy-policy.html      # 公开版隐私政策
BUILDING.md                  # 重新构建与签名说明
CHANGELOG.md                 # 版本变更记录
```

- 5.24 起 APK 含一个 Compose 路径解析用 `.so`（`libandroidx.graphics.path.so`，`arm64-v8a` / `armeabi-v7a` / `x86` / `x86_64`，64 位 ELF 已按 16KB 对齐）；其余业务仍为纯 Java/Smali + WebView。
- 数据保存使用 WebView `localStorage` / `IndexedDB`，无 WebSQL 调用。
- 原生层通过 `AndroidBridge` 暴露打开链接、打开系统设置、退出应用、导出分享等能力；5.24 起新增 `NativeNavBridge`（`onReady` / `onTabChanged` / `onThemeChanged` / `onContentChanged` / `setVisible`）与网页双向同步。

---

## 文档

- [BUILDING.md](BUILDING.md)：如何用 apktool 重新构建、对齐并签名
- [CHANGELOG.md](CHANGELOG.md)：版本变更记录
- [隐私政策（公开版）](https://qq2848971585-ctrl.github.io/gongshi-privacy/)

---

## 适配说明

- **原生导航栏（5.24）**：基于 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 2.0.2（`backdrop 2.0.2` + `shapes 1.2.1`）与 Jetpack Compose，R8 压缩后以 `classes2.dex` 合并进 APK；Android 12+ 玻璃折射/模糊效果最佳，低版本由库降级为半透明效果。
- **Android 15 / 小米适配**：`targetSdk 35`，已适配 Edge-to-edge（通过 `WindowInsets` 把状态栏/手势条/输入法高度推给页面）、`PendingIntent` 停止状态重注册、预测性返回（显式关闭，保留 WebView 返回逻辑）、无前台服务、无 WebSQL、无隐藏 API，详见 [CHANGELOG.md](CHANGELOG.md)。
- 已在小米澎湃 OS 4.0（Android 17）实机安装启动验证。
- 退回兼容说明：如果你后续把 `targetSdk` 提升到 37，Android 17 会要求本地网络权限，届时需额外适配 `127.0.0.1` 回环服务，请不要直接跳版本。

---

## 安全与反馈

- 官方发布包只在本仓库的 **Releases** 和 `dist/` 目录提供，请以 `dist/SHA256SUMS.txt` 校验下载文件。
- 签名 keystore 与密码不公开；后续官方更新必须继续使用同一张证书签名。
- 问题反馈 / 安全反馈：`2856047180@qq.com`

## 版权与使用

本仓库未附带开源许可证（All rights reserved）。公开源码用于透明说明、应用审核与安全审计；除 GitHub 平台自身功能外，未授权将代码或安装包用于商业再分发或二次发布。如需引用、二次开发或再分发，请先联系作者授权。
