# 重新构建说明

本项目的源码是 apktool 工程（`app/`），不是 Android Studio 工程。前端界面与业务逻辑在 `app/assets/index.html`，原生层在 `app/smali/`，资源与清单在 `app/res/` 和 `app/AndroidManifest.xml`。

## 准备工具

- JDK 17
- Apktool 2.7+（需要能调用 `aapt2`）
- Android SDK Build-Tools（`zipalign`、`apksigner`），或使用 `uber-apk-signer` 等签名工具

## 构建未签名 APK

```bash
apktool b app -o unsigned.apk --use-aapt2
```

如果 apktool 自带的 aapt2 不可用，可把 Android SDK 的 `aapt2` 放到 `PATH` 中，或使用与 apktool 匹配的 `--use-aapt2` 参数。

## 对齐

```bash
zipalign -f 4 unsigned.apk aligned.apk
```

16KB 页面大小：本项目不含 `.so` 原生库，不涉及 16KB ELF 对齐；如需，可使用较新 build-tools 的 `zipalign -P 16`。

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
| 桌面小部件与提醒 | `app/smali/cn/hgz/gongshi/widget/` |
