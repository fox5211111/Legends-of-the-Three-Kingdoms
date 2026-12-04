# 三国杀 — 非官方 Android WebView 客户端

**基于 Kotlin 与 Jetpack Compose 的《三国杀》网页版 Android 封装。** 面向个人学习和自用，提供横屏沉浸式访问体验。

> **非官方项目。** 本项目与《三国杀》官方及运营方没有隶属、授权或合作关系；不提供游戏服务器、离线游戏或重新实现的游戏内容。

**文档语言：** [English](../../README.md) · **简体中文** · [日本語](README.ja-JP.md) · [한국어](README.ko-KR.md) · [Español](README.es-ES.md) · [Français](README.fr-FR.md)

## 下载 APK

在 [GitHub Releases](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/releases/tag/v1.0-personal) 页面的 **Assets** 区域下载个人预发行版 APK。

## 项目概览

| 项目 | 说明 |
| --- | --- |
| APP 名称 | 三国杀（SanGuoSha） |
| 项目类型 | 非官方 Android WebView 网页封装 |
| 开发技术 | Kotlin、Jetpack Compose、Material 3 |
| 网页引擎 | Android System WebView |
| 游戏地址 | [www.sanguosha.com](https://www.sanguosha.com/) |
| 最低系统 | Android 7.0（API 24） |
| 当前版本配置 | `versionName = "1.0"`，`versionCode = 1` |
| 应用 ID | `com.aistudio.sanguosha.webapp` |

## 已实现功能

- **访问官方网站**：使用 WebView 加载网页版游戏，外部链接按规则交给 Android 系统处理。
- **横屏沉浸显示**：提供全屏游戏界面。
- **Fox 启动动画**：短视频启动页与视频播放失败时的后备展示。
- **免责声明**：首次使用展示声明，可在本地保存“以后不再提醒”的选择。
- **网页会话支持**：Cookie、DOM Storage 与默认缓存；实际登录保持情况仍取决于官方网站。
- **前后台管理**：管理 WebView 计时器，以及页面 HTML `<audio>` / `<video>` 元素的暂停与恢复；不保证控制所有 Web Audio 或 iframe 音频。
- **错误处理**：区分主页面网络故障、SSL 证书错误和 Renderer 异常终止。
- **Renderer 恢复**：支持的 Android 版本上可清理失效 WebView，并在用户点击“重新加载”后创建新会话。
- **返回操作**：网页历史记录返回；根页面需连续两次返回以退出 APP。

**注意：** Renderer 异常后重新加载可能丢失当前未保存的对局，APP 无法恢复网页内存中的游戏状态。

## 技术架构

- 单 `MainActivity`，通过 Compose 切换免责声明、启动界面与游戏界面。
- `AndroidView` 嵌入系统 `WebView`。
- `WebViewLifecycleCoordinator` 管理生命周期、异步 JS 回调和资源释放。
- `GameWebViewSessionManager` 管理会话 ID、错误状态与异常恢复。
- 使用 JUnit、Robolectric 测试生命周期及恢复逻辑，项目包含 Roborazzi 测试依赖。

关键源文件包括 `MainActivity.kt`、`ui/screens/GameScreen.kt`、`FoxStartupScreen.kt`、`DisclaimerScreen.kt`、`ui/components/ErrorOverlay.kt` 和 `WebViewLifecycleCoordinatorTest.kt`。

## 构建与运行

1. 安装 Android Studio，配置兼容的 Android SDK、JDK 和 Gradle。
2. 克隆仓库：

   ```bash
   git clone https://github.com/fox5211111/Legends-of-the-Three-Kingdoms.git
   ```

3. 在 Android Studio 中打开项目并同步 Gradle。
4. 确认本地 Debug 签名配置，连接启用 USB 调试的 Android 7.0+ 设备。
5. 使用 **Debug** 变体构建、安装，确保可联网访问官方网站。

在 macOS、Linux 或兼容 Shell 中：

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

**Windows 提示：** 当前仓库有 `gradlew`，但没有 `gradlew.bat`，可以使用 Android Studio 的 Gradle 任务或兼容的 Shell。

**签名提示：** 当前 Debug 构建引用仓库根目录下的 `debug.keystore`，此文件没有提交至 Git。新环境可能需要配置本地调试密钥。覆盖安装需要保持应用 ID 和签名证书一致；请勿提交密钥库和密码。

本项目主要使用 **Debug 构建**供个人安装。

## 优化记录

| 阶段 | 内容 |
| --- | --- |
| 1 | WebView 生命周期、后台音频和资源释放 |
| 2 | 精简无用 Gradle 依赖 |
| 3A | OPPO K13 Turbo 真机体验与主进程内存采样 |
| 3B | Renderer 异常恢复、会话隔离、错误重试 |

第二阶段本地测试显示 Debug APK 从约 **21.72 MiB** 降至 **16.04 MiB**，减少约 **26.12%**；这不是其他环境中的固定包体积。OPPO K13 Turbo 测试表现流畅，后期内存采样趋于稳定，但不代表所有设备均如此。

审查基准：[`0dd22e5`](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/commit/0dd22e517298d2dd55bbdd962d5ecbfbe3bf7caa)。

## 限制与声明

项目依赖官方网站、网络和系统 WebView；不提供离线游戏。`onRenderProcessGone()` 从 API 26 起支持，API 24–25 不具备同等回调恢复能力。重新加载可能丢失未保存的游戏进度。本项目尚未完成正式 Release 发布验收。

**上述语言版本仅翻译 GitHub 文档，并不表示 APP 界面已经支持多语言。**

**本项目不是《三国杀》官方产品，与官方及运营方无任何关联。** 游戏名称、商标、美术资源和网页内容等权利属于其合法权利人；使用网站须遵守其条款和法律法规。

当前仓库未提供 `LICENSE` 文件；公开源码不等于授予代码或第三方素材的自由再分发许可。
