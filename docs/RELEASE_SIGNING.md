# Release 签名与打包说明

本文对应当前 `app/build.gradle.kts` 和 `.github/workflows/release.yml`。2026年12月4日已生成本仓库独立的Release密钥，并用它完成本地签名构建。

## 一、签名身份

| 项目 | 配置 |
| --- | --- |
| 应用ID | `com.agupta07505.smartisland` |
| 密钥别名 | `smartisland-release` |
| 密钥库格式 | PKCS12 |
| 密钥算法 | RSA，4096位 |
| 证书签名算法 | SHA256withRSA |
| 证书主体 | `CN=SmartIsland Release, O=SmartIsland, C=CN` |
| 证书有效期 | 2026年12月4日至2054年4月21日 |
| 公钥证书 | [smartisland-release-cert.pem](signing/smartisland-release-cert.pem) |

证书SHA-256指纹：

```text
60:EC:0B:38:1A:48:0A:0F:57:68:F7:6C:AD:55:86:59:A4:62:3A:D8:B9:2E:5A:46:59:D6:A5:EB:84:C3:9A:3E
```

公钥证书用于核对签名身份，不能用于生成应用签名。后续版本应持续使用同一私钥；新密钥与Debug或其他发行方的签名身份不同，不能直接覆盖由不同密钥签名的已安装应用。

## 二、本机密钥与密码备份

密钥保存在仓库外：

```text
%USERPROFILE%\.android\keystores\SmartIsland\
  smartisland-release.keystore
  keystore-password.dpapi
  release-signing.json
```

- 目录已限制为当前Windows账户和SYSTEM可访问。
- 密钥库使用随机生成的密码，密钥密码与密钥库密码相同，以兼容现有GitHub工作流。
- `keystore-password.dpapi` 由Windows DPAPI加密，需在原Windows账户环境中解密；仅复制该文件到另一台电脑并不足以恢复密码。
- 迁移电脑或重装系统前，应在原账户下将密码另行备份到密码管理器，并安全备份密钥库。不要重新生成密钥来代替备份。
- 不在命令行参数、构建日志、Git历史或本文中保存明文密码。

## 三、本地构建带签名的Release包

在项目根目录用PowerShell执行：

```powershell
$ErrorActionPreference = 'Stop'
$keyDir = Join-Path $env:USERPROFILE '.android\keystores\SmartIsland'
$encrypted = (Get-Content -LiteralPath (Join-Path $keyDir 'keystore-password.dpapi') -Raw).Trim()
$secure = ConvertTo-SecureString $encrypted

try {
    $env:SIGNING_STORE_FILE = Join-Path $keyDir 'smartisland-release.keystore'
    $env:SIGNING_STORE_PASSWORD = [System.Net.NetworkCredential]::new('', $secure).Password
    $env:SIGNING_KEY_ALIAS = 'smartisland-release'
    $env:SIGNING_KEY_PASSWORD = $env:SIGNING_STORE_PASSWORD

    $proxyArgs = @()
    if ($env:HTTPS_PROXY) {
        $proxyUri = [Uri]$env:HTTPS_PROXY
        $proxyArgs = @(
            "-Dhttps.proxyHost=$($proxyUri.Host)",
            "-Dhttps.proxyPort=$($proxyUri.Port)",
            "-Dhttp.proxyHost=$($proxyUri.Host)",
            "-Dhttp.proxyPort=$($proxyUri.Port)"
        )
    }

    .\gradlew.bat @proxyArgs :app:assembleRelease --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Release构建失败' }
} finally {
    Remove-Item Env:SIGNING_STORE_FILE, Env:SIGNING_STORE_PASSWORD,
        Env:SIGNING_KEY_ALIAS, Env:SIGNING_KEY_PASSWORD -ErrorAction SilentlyContinue
    $secure = $null
    $encrypted = $null
}
```

此命令仅构建Release，不安装或启动应用。产物为：

```text
app/build/outputs/apk/release/app-release.apk
```

如果未提供全部四个 `SIGNING_*` 环境变量，项目仍按原配置生成未签名Release包，不能把 `app-release-unsigned.apk` 当作签名包交付。

## 四、GitHub上的签名保存与使用

仓库 `CYJ316457/SmartIsland` 的Actions Secrets已配置：

| Secret名称 | 用途 |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | 密钥库二进制的Base64内容，通过GitHub CLI加密上传 |
| `ANDROID_KEYSTORE_PASSWORD` | 密钥库密码，同时用作密钥密码 |

Base64仅为传输编码；保密性由Actions Secrets提供。私钥和密码通过标准输入上传，没有写入Git文件。

工作流在临时目录恢复密钥库，自动读取别名，并注入Gradle需要的四个签名环境变量。无需修改应用签名代码。

可用以下命令检查Secret名称和更新时间，不输出Secret值：

```powershell
gh secret list --repo CYJ316457/SmartIsland --json name,updatedAt
```

仓库只提交公钥证书与本文；密钥库、Base64文件和密码继续保持私密。

## 五、现有Release工作流的实际触发条件

工作流名称为 `Release`，文件为 `.github/workflows/release.yml`：

1. 向 `main` 推送且涉及 `app/build.gradle.kts` 时触发，或在Actions中手动触发。
2. 检查当前 `versionName` 对应的 `v版本号` 标签是否已存在；存在则跳过后续发布。
3. 不存在时构建签名APK、执行签名验证、上传Actions产物，并继续创建GitHub Release及执行工作流内的通知步骤。

因此，手动运行该工作流可能发布版本。本次仅进行了本地签名构建、Secrets配置和证书/说明推送，没有手动触发Release工作流，也没有创建新版本标签。

## 六、2026年12月4日本地交付验证

- 应用版本：`7.6.0`，`versionCode=9`，未改版本号。
- `:app:assembleRelease` 成功，保留混淆和资源压缩，构建日志为 `build/release-signed-build.log`。
- APK：`app/build/outputs/apk/release/app-release.apk`，10,641,900字节。
- APK SHA-256：`80282256d2f2de6b1315314c4f287cfb9706780cc97eb11b020b3209321c6c65`。
- `apksigner verify --verbose --print-certs` 返回成功，APK Signature Scheme v2验证通过。
- APK签名证书与本文公钥证书的SHA-256指纹一致。
- 产物核对记录：`build/release-signed-verification.json`。APK和本机构建记录不提交到Git。
- 未安装、启动或测试设备，未执行GitHub Actions远程签名构建；Secrets上传成功不等于远程构建已通过。
