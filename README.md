# 工时（Gongshi）

一个 **本地离线** 的 Android 工时记录工具：记录每天的工作时长，按设置好的时薪计算工资，支持发薪、扣款、统计、Excel 导入导出、本地备份、桌面小部件与断记提醒。

- 应用名称：工时
- 包名：`cn.hgz.gongshi`
- 当前版本：**7.0**（`versionCode 63`）
- 系统要求：Android 7.0+（`minSdk 24`），`targetSdk 35`
- 技术栈：**100% Kotlin + Jetpack Compose + Room**，运行时无 WebView、无 `assets/index.html`、无本机回环 HTTP 服务
- 开发者联系邮箱：`2856047180@qq.com`

> 本应用为单机离线应用，不设账号体系，不申请网络权限，不接入广告、统计或任何第三方 SDK，不会将你的数据上传到开发者服务器；默认使用本机数据库，可自行授权文件夹同步或分享表格。

---

## 下载与升级

- GitHub Releases：<https://github.com/qq2848971585-ctrl/gongshi/releases>
- 5.25 及更早版本使用同一张发布证书签名；7.0 正式版继续使用同一张证书，可从 5.20–5.25 覆盖安装并保留数据。
- 从 5.25 及更早版本升级前请先在旧版「我的 → 数据与备份 → 导出 JSON」保存备份；升级后首次打开需重新阅读并同意 7.0 隐私政策，随后按迁移向导选择该 JSON 导入。
- 7.0 不会自动解析旧版 WebView 的 LevelDB / IndexedDB 业务数据；导入成功或明确选择「以空数据开始」后，旧 `app_webview` 目录仅标记待删，并在下一次冷启动时清理。
- 迁移同时会按规则恢复旧版主题色、深浅模式和断记提醒（优先 JSON `meta`，缺省读旧版 `gongshi_widget` snapshot）。

---

## 7.0 功能

- [下载 7.0 正式安装包](dist/gongshi-7.0.apk)，6.0 用户可直接覆盖升级。
- 日历切换年份，工资按年独立结算，年初沿用上年末时薪。
- 可选授权「工时」目录同步完整账本，按 3、7、15、30 天自动备份或关闭。外部文件为明文，卸载后仍保留。
- 在「我的」长按 900 毫秒将所选年份的 Excel 分享至微信，由用户确认发送。

- **五页 Compose 界面**：主页、日历、统计、工资、我的；顶部标题胶囊 + 悬浮 Liquid Glass 胶囊导航 + 左右滑动切页。
- **全部 P0 业务**：多成员、多工作单位、时薪多档、月目标、每日备注与 6 项报销、发薪、扣款、月度/年度统计、全部单位只读合并视图。
- **JSON v3 双向兼容**：7.0 可导入 5.25 备份，7.0 导出的 JSON 也可被 5.25 重新导入；保留合并/覆盖语义与旧扁平备份兼容。
- **Excel**：基于 `template.xlsx` 纯 Kotlin 填充导出，保留公式、样式、图表、7 个工作表与 drawing；支持 Excel 合并/覆盖导入，不引入 Apache POI。
- **导出与打印**：SAF 导出 Excel / JSON / CSV，系统打印框架输出 A4 横向全年工时表 PDF，支持恢复上次自动备份。
- **外观与动效**：五套主题色 × 浅色/深色/跟随系统；开屏呼吸/光晕/幕布扩散、主题切换圆形揭示、抽屉弹簧、卡片错峰入场、数字滚动、环形/柱状图生长、下拉刷新。
- **桌面小部件**：2×2、4×2、4×3、4×4 四种尺寸，快捷小时按钮、月度进度、全年环形图、`QuickInput` 快速输入卡片；小部件操作经本地 pending 队列回到 App 后合并入账；每日 0 点通过闹钟 + JobScheduler + 系统周期刷新自动翻日（跨月/跨年归零）。
- **快捷方式**：长按图标「记工时」「看工资」。
- **断记提醒**：3/5/7 天与关闭、通知渠道、每天最多一次、通知权限申请、通知设置跳转、午夜晚间刷新、开机恢复。
- **隐私与合规**：7.0 首次启动隐私弹窗（拒绝退出/同意继续）、应用内隐私政策/权限说明/备案说明、工信部备案查询跳转、「清除全部本地数据」（含撤回同意）。
- **本地存储**：Room 事务化读写，编辑自动保留上一版备份。

---

## 权限与隐私

公开隐私政策：

- GitHub Pages：<https://qq2848971585-ctrl.github.io/gongshi-privacy/>
- 仓库内：[`docs/privacy-policy.html`](docs/privacy-policy.html)

| 权限 | 用途 | 是否必需 |
| --- | --- | --- |
| `POST_NOTIFICATIONS` | 仅在开启断记提醒时申请，用于本地提醒通知 | 否 |
| `VIBRATE` | 按键、提醒等操作反馈 | 否 |
| `RECEIVE_BOOT_COMPLETED` | 重启后恢复本地提醒与小部件刷新 | 否 |

- **无 `INTERNET` 权限**，**无存储权限**：导出/导入通过 Android 系统文件选择器（SAF）完成，不读取无关文件。
- `allowBackup=false`、`usesCleartextTraffic=false`。
- 本应用为单机离线应用，无需 APP 备案；备案查询：<https://beian.miit.gov.cn/>。

---

## 源码结构

标准 Gradle 多模块工程（Kotlin / Compose / Room）：

```text
engine/     纯 Kotlin 计算内核、JSON v3、Excel/CSV/PDF 打印规格、金标准测试
glassnav/   Liquid Glass 底部导航栏（自定义 Compose 组件）
app/        Android 应用：Compose 五页界面、Room、小部件、提醒、迁移与 SAF
docs/       公开版隐私政策 HTML
BUILDING.md 构建、测试与签名说明
CHANGELOG.md 版本变更记录
```

- 计算规则与 5.25 金标准零误差（`engine` 模块独立单测）。
- 应用内不包含任何 WebView 或 HTML 页面；`assets/` 仅有 `template.xlsx`。
- Room schema 位于 `app/schemas/`。

---

## 文档

- [BUILDING.md](BUILDING.md)：构建、测试、签名与验收命令
- [CHANGELOG.md](CHANGELOG.md)：版本变更记录
- [隐私政策（公开版）](https://qq2848971585-ctrl.github.io/gongshi-privacy/)

---

## 安全与反馈

- 官方发布包只在 GitHub Releases 与 `dist/` 提供，请以 `SHA256SUMS.txt` 校验。
- 签名 keystore 与密码不公开；后续官方更新继续使用同一张发布证书。
- 问题反馈 / 安全反馈：`2856047180@qq.com`

## 版权与使用

本仓库未附带开源许可证（All rights reserved）。公开源码用于透明说明、应用审核与安全审计；除 GitHub 平台自身功能外，未授权将代码或安装包用于商业再分发或二次发布。如需引用、二次开发或再分发，请先联系作者授权。
