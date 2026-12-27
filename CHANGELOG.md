# 版本变更记录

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
