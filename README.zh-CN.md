# NOVA PDF 安卓版

<div align="center">
  <img src="assets/cover.png" width="100%" alt="Portada del proyecto">
</div>

**NOVA PDF** 是一款使用 Kotlin 和 Jetpack Compose 开发的 Android 离线优先 PDF 阅读器和文档库。用户可以直接在设备上打开、阅读、整理 PDF、添加书签并跟踪阅读进度，无需注册账户，也不会将文档上传到云端。

**其他语言：** [English](README.md) · [Español](README.es.md) · [हिन्दी](README.hi.md) · [العربية](README.ar.md) · [Français](README.fr.md) · [Português](README.pt.md) · [বাংলা](README.bn.md) · [Русский](README.ru.md) · [اردو](README.ur.md) · [Bahasa Indonesia](README.id.md)

## 当前版本功能

- 使用 Android 系统文件选择器导入 PDF。
- 从其他应用通过“打开方式”或“分享”打开 PDF。
- 使用 Android 原生 `PdfRenderer` 按需渲染页面。
- 双指缩放阅读页面。
- 本地持久化文档库，保存名称、大小、页数、最近打开时间和阅读进度。
- 可从文档菜单修改 **NOVA PDF 内显示的名称**。名称保存在 Room 中，重启应用后仍保留；不会修改或重命名原始文件。
- 收藏、按文件名搜索、页面书签和私密阅读笔记。
- 恢复上次阅读的页面。
- Android 15（API 35）及以上版本支持 PDF 文本搜索。
- 将一张或多张图片创建为新的 PDF。
- 使用 Android 分享面板分享 PDF。
- 浅色、深色和跟随系统主题。
- 11 种应用语言：西班牙语、英语、简体中文、印地语、阿拉伯语、法语、葡萄牙语、孟加拉语、俄语、乌尔都语和印度尼西亚语；也可以跟随系统语言。
- 本地优先运行，应用不会将 PDF 上传到服务器。

## 项目状态

此仓库包含第一阶段项目结构和上面列出的功能。**它尚未实现原始产品规格中的所有功能**。本版本尚未实现页面画笔和高亮标注、将注释写入 PDF、OCR、相机扫描、合并/拆分/压缩、页面重排、表单编辑、签名和高级编辑。应用不会把这些功能显示为可用工具。

当前开发环境尚未在真实 Android 设备上完成构建和测试。发布前应完成构建，并在模拟器和真实设备上验证。

## 技术栈

Kotlin、Jetpack Compose、Material 3、MVVM、Navigation Compose、Room、DataStore、Android Storage Access Framework、Android `PdfRenderer`、`PdfDocument` 和 AndroidX AppCompat。

## 环境要求

- 与项目中 Android Gradle Plugin 兼容的 Android Studio
- JDK 17
- Android SDK Platform 37
- Android 8.0（API 26）或更高版本
- 首次 Gradle 同步和下载依赖时需要网络

## 打开和运行

1. 克隆或下载仓库。
2. 在 Android Studio 中打开包含 `settings.gradle.kts` 的 `NovaPDF` 文件夹。
3. 按提示安装 Android SDK Platform 37。
4. 等待 Gradle 同步完成。
5. 在模拟器或连接的 Android 设备上运行 `app` 配置。

Windows 调试 APK：

```bat
gradlew.bat assembleDebug
```

成功构建后，APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。生成发布 AAB：

```bat
gradlew.bat bundleRelease
```

发布前请安全配置签名，不要提交签名密钥、密码、`local.properties` 或构建产物。

## 导入、保留和重命名 PDF

选择“打开 PDF”或“导入”，然后从 Android 文件选择器中选择文件。应用使用 Room 保存文档记录和阅读进度。如果文件提供者授予持久访问权限，应用会保留该 URI 权限；对于仅提供临时权限的分享文件，应用会将文件复制到自己的私有存储中。

要修改资料库中显示的名称，打开文档的三点菜单并选择“重命名”。新名称保存在 NOVA PDF 中；原始文件名和内容不会改变。选择“从资料库移除”只会删除应用记录，不会删除原始 PDF。清除应用数据或卸载应用时，私有副本会被删除。

## 隐私与权限

无需账户；不声明通用存储或 Internet 权限；PDF 在设备本地处理且不会被上传。文件访问通过 Android 文件选择器或接收的分享 URI 授权。本版本未实现相机扫描，因此不会请求相机权限。

## 测试

包含文档名称规范化的单元测试。安装 Gradle 和 Android SDK 后，在项目根目录运行 `gradlew.bat test`。Compose 仪器测试需要已配置的模拟器或设备，可运行 `gradlew.bat connectedAndroidTest`。

查看 [ARCHITECTURE.md](ARCHITECTURE.md) 和 [ROADMAP.md](ROADMAP.md) 了解架构和后续计划。

## 许可证

尚未为本项目选择开源许可证。第三方依赖的许可证列在项目文档中。只有在确定希望授予的再利用和再分发权限后，才应添加项目许可证。
