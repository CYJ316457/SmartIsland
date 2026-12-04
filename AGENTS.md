# Smart Island 项目协作指南

## 工作约定

- 始终使用中文回复，新增或改写的 Markdown 内容也使用中文。
- 先明确用户要解决的问题，再从相关入口、调用链和已有实现核实原因，按任务范围修改。
- 只有在用户明确许可后才提交变更。本仓库使用 Git；涉及 SVN 提交时使用 `--encoding UTF-8`。
- 在本机执行命令时遵循 `C:\Users\13603\.codex\RTK.md` 的输出约定。

## 项目入口

- `:app` 是 Android 应用模块。主源码位于 `app/src/main/java/com/agupta07505/smartisland/`。`SmartIslandApp` 是应用入口，`MainActivity` 是桌面启动入口，界面使用 Kotlin、Jetpack Compose 和 Material 3。
- 排查灵动岛悬浮层时从 `service/SmartIslandOverlayService.kt` 开始，排查通知接入时从 `service/SmartIslandNotificationListenerService.kt` 开始。两项服务均在 `app/src/main/AndroidManifest.xml` 注册。
- `:baselineprofile` 用于生成 Android 基线配置。日常 Debug 打包使用 `:app:assembleDebug`，无需重新生成基线配置。

## Windows 构建与部署

使用 JDK 17、Android SDK Platform 36 和仓库自带的 Gradle Wrapper。从仓库根目录构建 Debug APK：

```powershell
.\gradlew.bat :app:assembleDebug
```

用户下达“打包+安装”时，按以下顺序执行：

1. 运行上述命令，使用本次构建产出的 `app/build/outputs/apk/debug/app-debug.apk`。
2. 用 `adb devices -l` 确认当前在线设备，将 APK 覆盖安装到该设备。以当前连接为准，无需记录历史设备。
3. 安装成功后启动 `com.agupta07505.smartisland/.MainActivity`，报告构建、安装和启动结果。此指令禁止附带任何测试。
