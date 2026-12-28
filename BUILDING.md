# 构建与测试说明（6.0）

6.0 是标准 Android Gradle 多模块工程（Kotlin + Jetpack Compose + Room），不再使用 apktool/WebView。

## 环境要求

- JDK 21（`JAVA_HOME`）
- Android SDK：platform `android-37.2`（compileSdk 37）、build-tools 36/37
- Gradle 9.9.3（仓库不含 wrapper，可用本机安装的 `gradle`）
- 本地 `local.properties` 写入 `sdk.dir=/path/to/android-sdk`（已被 `.gitignore` 忽略，不要提交）

## 构建与单元测试

```bash
# 全部单元测试 + Debug（.dev 预览包）
gradle :engine:test :app:testDebugUnitTest :app:assembleDebug

# Release 未签名包（未提供签名环境变量时）
gradle :app:assembleRelease

# Debug 输出：app/build/outputs/apk/debug/app-debug.apk
#   package cn.hgz.gongshi.dev / versionName 6.0-dev / debug 签名
```

测试覆盖：
- `engine`：同 5.25 计算金标准、边界用例、打印规格
- `app`：Room 事务存取/导入回滚、状态映射、小部件快照/队列/环形渲染、QuickInput、断记提醒、迁移规则

## 正式版签名

官方发布包使用开发者私有 keystore，**keystore 与密码绝不在仓库中**。构建时通过环境变量（或本机 Gradle 属性）注入：

```bash
export GONGSHI_KEYSTORE=/path/to/release.keystore
export GONGSHI_STORE_PASSWORD='***'
export GONGSHI_KEY_ALIAS='***'
export GONGSHI_KEY_PASSWORD='***'
gradle :app:assembleRelease --offline
# 输出：app/build/outputs/apk/release/app-release.apk
# package cn.hgz.gongshi / versionCode 62 / versionName 6.0
```

未设置四项参数时，`release` 构建保持未签名，不会读取或写入任何密钥。

## 验收命令

```bash
SDK=/path/to/android-sdk
AS=$SDK/build-tools/37.0.0/apksigner
ZA=$SDK/build-tools/37.0.0/zipalign
AAPT=$SDK/build-tools/37.0.0/aapt2

$AS verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
$AS verify --print-certs /path/to/5.25.apk   # 证书 SHA-256 必须一致
$ZA -c 4 app/build/outputs/apk/release/app-release.apk && echo ALIGN_OK
$AAPT dump badging app/build/outputs/apk/release/app-release.apk | head -5
$AAPT dump permissions app/build/outputs/apk/release/app-release.apk
unzip -l app/build/outputs/apk/release/app-release.apk | grep assets/
```

验收硬指标：
- Release APK ≤ 5 MB；无 `INTERNET`、无存储权限；`allowBackup=false`、`usesCleartextTraffic=false`
- `minSdk 24` / `targetSdk 35`；`versionCode 62` / `versionName 6.0`
- 签名证书与 5.25 相同（可从 5.20–5.25 覆盖安装）
- 无 WebView / `index.html`，assets 仅 `template.xlsx`

## 主要代码位置

| 内容 | 位置 |
| --- | --- |
| 计算引擎 / JSON / Excel / 打印规格 | `engine/src/main/kotlin/cn/hgz/gongshi/engine/` |
| Compose 入口、主题与导航 | `app/src/main/kotlin/cn/hgz/gongshi/MainActivity.kt`、`ui/AppRoot.kt`、`ui/Theme.kt` |
| 五页界面与抽屉 | `app/src/main/kotlin/cn/hgz/gongshi/ui/` |
| 状态与业务动作 | `app/src/main/kotlin/cn/hgz/gongshi/AppViewModel.kt` |
| Room 数据层 | `app/src/main/kotlin/cn/hgz/gongshi/data/` |
| 小部件 / QuickInput / 提醒 | `app/src/main/kotlin/cn/hgz/gongshi/widget/` |
| 迁移与旧 WebView 清理 | `app/src/main/kotlin/cn/hgz/gongshi/LegacyMigration.kt`、`GongshiApp.kt` |
| 隐私弹窗与迁移向导 | `ui/PrivacyGate.kt`、`ui/MigrationWizard.kt` |
| 清单 / 资源 / 小部件布局 | `app/src/main/AndroidManifest.xml`、`app/src/main/res/` |
| 公开隐私政策 | `docs/privacy-policy.html` |
