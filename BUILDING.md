# 重新构建说明

本项目的源码是 apktool 工程（`app/`），不是完整的 Android Studio 工程。前端界面与业务逻辑在 `app/assets/index.html`，原生层在 `app/smali/`，资源与清单在 `app/res/` 和 `app/AndroidManifest.xml`。5.24 起原生 Compose 导航栏源码在 `native-nav/`（单独的 Gradle 工程），构建出 R8 payload 后以 `classes2.dex` 与 `lib/` 合并进主 APK。

## 准备工具

- JDK 17
- Apktool 2.7+（需要能调用 `aapt2`）
- Android SDK Build-Tools（`zipalign`、`apksigner`），或使用 `uber-apk-signer` 等签名工具

## 构建未签名 APK

```bash
apktool b app -o unsigned.apk --use-aapt2
```

如果 apktool 自带的 aapt2 不可用，可把 Android SDK 的 `aapt2` 放到 `PATH` 中，或使用与 apktool 匹配的 `--use-aapt2` 参数。

## 构建原生导航栏 payload（5.24+）

`native-nav/` 是独立的 Gradle 工程（JDK 21、Android SDK compileSdk 37、Gradle 9.9.3），详细说明见 [`native-nav/README.md`](native-nav/README.md)。

```bash
cd native-nav
JAVA_HOME=/path/to/jdk-21 ANDROID_HOME=/path/to/android-sdk \
  gradle :demo:assembleRelease --no-daemon
```

从 `demo/build/outputs/apk/release/demo-release-unsigned.apk` 中提取：

- `classes.dex` → 作为 `classes2.dex` 写入主 APK
- `lib/<abi>/libandroidx.graphics.path.so` → 以 STORED（不压缩）方式写入主 APK 对应 ABI 目录（`arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64`）

主 `MainActivity.smali` 仅在 `Build.VERSION.SDK_INT >= 24` 时调用 `GlassNav.install(activity, webView)`；低于 API 24 或调用失败时自动保留网页底部导航栏。

## 对齐

```bash
zipalign -f -p 4 unsigned.apk aligned.apk
```

16KB 页面大小：5.24 起含 Compose 的 `libandroidx.graphics.path.so`，64 位库（`arm64-v8a` / `x86_64`）ELF LOAD 段已按 `0x4000` 对齐，使用 `-p` 参数确保 `.so` 在 APK 中也按页对齐。

## 签名

官方发布包使用开发者私有的 keystore 签名，**keystore 和密码不在本仓库中**。自行编译时请使用自己的 keystore：

```bash
keytool -genkeypair -keystore my-release.keystore -alias mykey \
  -keyalg RSA -keysize 2048 -validity 10000
apksigner sign --ks my-release.keystore --ks-key-alias mykey \
  --out gongshi-signed.apk aligned.apk
```

或使用 `uber-apk-signer`：

```bash
java -jar uber-apk-signer.jar -a aligned.apk -o signed \
  --ks my-release.keystore --ksAlias mykey \
  --ksPass '你的密码' --ksKeyPass '你的密码'
```

> 注意：用其他 keystore 签名的 APK **不能覆盖安装**官方发布包（签名不一致），也无法作为官方更新推送给已安装用户。发布官方更新时必须继续使用同一张发布证书。

## 验证

```bash
# 版本与 targetSdk
aapt dump badging gongshi-signed.apk | head -3

# 权限
aapt dump permissions gongshi-signed.apk

# 对齐
zipalign -c 4 gongshi-signed.apk && echo OK

# 签名
apksigner verify --verbose gongshi-signed.apk

# 校验值
sha256sum gongshi-signed.apk
```

## 常见修改位置

| 修改内容 | 文件 |
| --- | --- |
| 版本号、`targetSdk`/`minSdk` | `app/apktool.yml` |
| 应用内显示的版本、开发者名称、联系邮箱、备案说明 | `app/assets/index.html`（`APP_VERSION`、`APP_DEV_NAME`、`APP_CONTACT_EMAIL`、`APP_FILING_NO`） |
| 隐私政策（应用内 / 公开版） | `app/assets/index.html` 与 `docs/privacy-policy.html` |
| 权限、组件、网络安全配置 | `app/AndroidManifest.xml`、`app/res/xml/network_security_config.xml` |
| 原生 WebView 容器 / 本机回环服务 | `app/smali/cn/hgz/gongshi/MainActivity.smali` 及内部类 |
| 原生 Compose 导航栏 / 图标 / 桥接 | `native-nav/glassnav/src/main/java/cn/hgz/gongshi/glassnav/` |
| 原生导航栏与网页同步逻辑 | `app/assets/index.html`（搜索 `NativeNavBridge` / `notifyNativeContent` / `syncNativeNav`） |
| 桌面小部件与提醒 | `app/smali/cn/hgz/gongshi/widget/` |


## 自动化测试

`tests/` 下为 jsdom 测试脚本（需要 Node.js 与 `jsdom`）：

```bash
cd tests
npm install
# 默认读取 ../app/assets/index.html；如需针对最终 APK 测试，可先解压覆盖：
# unzip -p ../dist/gongshi-5.25.apk assets/index.html > index_from_apk.html
node test_native_nav.js
node test2.js
node test_nostorage.js
node test.js
```
