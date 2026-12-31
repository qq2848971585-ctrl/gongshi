# 版本变更记录

## 7.0（versionCode 63）

- 新增跨年账本、按年发薪统计与时薪衔接，修复报销汇总及 Excel 缓存。
- 新增可选文件夹同步、定期备份、PDF 导出和长按分享 Excel 至微信。
- 优化首页圆环、日历、动画和桌面小部件的记录同步。

## 6.0（versionCode 62）

- **100% Kotlin + Jetpack Compose + Room 原生重写**：移除 WebView、`assets/index.html` 与本机回环 HTTP 服务；不再申请 `INTERNET` 权限与存储权限
- 五页 Compose 界面（主页 / 日历 / 统计 / 工资 / 我的）与完整编辑抽屉；保留 5.25 全部 P0 业务规则、计算口径、多成员/多单位与五种主题色
- 数据层改为 Room 事务读写；JSON v3 双向兼容、Excel 模板填充导出（公式/样式/图表/7 表/drawing）、Excel 合并/覆盖导入、CSV、恢复上次自动备份
- SAF 导出/导入、Android 系统打印框架输出 A4 横向全年工时 PDF
- 开屏完整动效（Logo 呼吸、光晕、错峰上浮、幕布 `p^1.9` 扩散与卡片错峰入场）、主题切换圆形揭示、右下角深浅主题悬浮按钮动画、优化左右切页滑动与吸附动画
- 四种尺寸桌面小部件（2×2 / 4×2 / 4×3 / 4×4）与 `QuickInput`、静态快捷方式「记工时」「看工资」；小部件每日自动翻日（午夜唤醒闹钟 + 每小时 JobScheduler + 系统周期更新兜底，跨月/跨年自动归零）
- 断记提醒完整调度（3/5/7 天/关闭、通知渠道、权限申请、午夜刷新、开机恢复）
- 6.0 首启隐私弹窗重新同意、升级迁移向导、旧 WebView 数据待删标记与下次冷启动清理、主题色/深浅模式/断记提醒迁移、应用内隐私政策/权限说明/备案说明、清除全部本地数据
- 流畅度专项优化（完整保留开屏、主题揭示、切页吸附、卡片倾斜/上浮、数字滚动/图表生长、玻璃导航模糊折射等全部动画）：重构图表/卡片动画为图层级更新避免逐帧重组，移除空闲页面常驻下拉刷新动画，提交/备份/Room/小部件同步全部移至后台线程，缓存各页统计数据与主题配色，滑动与主题切换更跟手
- `allowBackup=false`、`usesCleartextTraffic=false`；权限仅通知/振动/开机启动（均可选）

## 5.25（versionCode 61）

- 修复「导出 JSON」「导出 CSV」在 5.23 / 5.24 失效的问题：
  - 根因：`MainActivity$Bridge.saveFile` 与 `saveFileB64` 的权限判断分支写反，Android 10+ 存储就绪时反而进入申请权限分支并直接返回，只弹出「请允许存储权限，授权后请再次导出」而不保存文件
  - 修复：两处条件改为 `if-nez`，仅在存储未就绪时申请权限，就绪时正常写入「下载」目录
  - Excel 模板导出走独立原生接口，不受影响
- 版本号 `5.25` / `versionCode 61`（后续 6.0 顺延为 `versionCode 62`）
- 权限、隐私政策、签名证书、原生 Liquid Glass 导航栏与所有业务逻辑均未改动；APK 大小与 5.24 相同（974,018 字节）
- 实机（小米 Android 17）从 5.24 覆盖安装验证：191 天工时与 2 笔发薪保留，「导出 JSON」成功写入 `Download/工时备份_2026-12-27.json`（19,636 字节，可正常解析），jsdom 测试全部通过

## 5.24（versionCode 60）

- 底部导航栏升级为原生 Jetpack Compose Liquid Glass 实现（基于 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 2.0.2：`io.github.kyant0:backdrop:2.0.2` + `io.github.kyant0:shapes:1.2.1`）
  - Android 7.0+（API 24+）：透明 `ComposeView` 叠加在 WebView 上方，用 `webView.draw(canvas)` 抓取导航栏背后区域作为玻璃背板，实时折射/模糊；支持点击与拖动切换、主题同步
  - Android 5.0–6.0（API 21–23）或原生初始化失败时自动回退原网页导航栏
  - 与网页双向同步标签选中、主题与内容刷新；隐私弹窗、底部抽屉、二级页面（`body.pushed`）打开期间自动隐藏
- 新增 `native-nav/` 原生源码与 `tests/test_native_nav.js` 自动化测试
- APK 体积由约 232 KB 增至约 952 KB：新增 R8 压缩后的 Compose payload `classes2.dex`（约 1.34 MB）及 4 个 ABI 的 `libandroidx.graphics.path.so`（约 7–10 KB/ABI，64 位已按 16KB 对齐）
- 保持既有权限、隐私政策、签名证书与所有业务功能不变；`targetSdk 35` / `minSdk 21`
- 实机（小米 Android 17）从 5.23 覆盖安装验证通过：数据保留、导航栏显示/切换、抽屉隐藏与恢复、深浅主题同步、logcat 无异常

## 5.23（versionCode 59）

- 升级 `targetSdkVersion` 到 35（Android 15），按小米《Android 15 应用适配指南》完成适配：
  - Edge-to-edge：沿用 `setDecorFitsSystemWindows(false)` + `WindowInsets` 将状态栏/手势条/输入法高度推给网页，实机验证布局正常
  - 预测性返回：清单显式关闭 `enableOnBackInvokedCallback`，保留 WebView 历史后退逻辑
  - 软件包停止状态：`PendingIntent` 均为 `FLAG_IMMUTABLE`，启动时重新注册刷新闹钟与 JobScheduler
  - 无 `.so` 原生库，16KB 页面大小无影响
  - 无 WebSQL 调用（使用 localStorage / IndexedDB）
  - 无前台服务、无音频焦点、无隐藏 API / 非 SDK 接口
- 已在小米澎湃 OS 4.0（Android 17）实机安装验证

## 5.22（versionCode 58）

- 应用内备案信息与公开隐私政策改为「本应用为单机离线应用，无需备案」
- 移除「待填写」备案号占位；保留工信部备案查询链接

## 5.21（versionCode 57）

- 彻底删除 WebDAV / 云端同步功能（前端入口与逻辑、原生 `WebDav` 类与桥接方法）
- 启动时清理旧版本遗留的 `gongshi.sync.v1` 本地配置
- 隐私政策、权限说明、隐私弹窗同步移除 WebDAV 描述；`INTERNET` 权限仅用于 `127.0.0.1` 本机回环页面

## 5.20（versionCode 56）

- 首次启动隐私政策弹窗（拒绝退出 / 同意进入）
- 应用内隐私政策页、权限说明页、清除全部本地数据
- 移除未使用的 `RECORD_AUDIO` 麦克风权限
- 安全配置：`allowBackup=false`、`usesCleartextTraffic=false`、仅允许 `127.0.0.1` / `localhost` 明文
- 重新打包并使用发布证书签名
