---
name: minecraft-mod-development
description: 在年声送福（Ring in Good Fortune）的 Minecraft Java 26.1.2 NeoForge 分支开发、维护或排查模组与资源。
---

# Minecraft 26.1.2 · NeoForge

- 基线为 Minecraft `26.1.2`、NeoForge `26.1.2.130`、JDK `25`、ModDevGradle `2.0.149` 和 Gradle Wrapper `9.2.1`。先核对 `gradle.properties`、`build.gradle` 和 wrapper 配置。[NeoForge 官方 MDK 固定源码](https://github.com/NeoForgeMDKs/MDK-26.1.2-ModDevGradle/tree/aff516c56094a94af08071e59c5370904ee5445d) · [固定 ZIP](https://codeload.github.com/NeoForgeMDKs/MDK-26.1.2-ModDevGradle/zip/aff516c56094a94af08071e59c5370904ee5445d)
- 优先使用 `minecraft-modder-neoforge` 和 `mc-mod-operations` 技能。迁移代码前，在 26.1.2 的实际依赖中核对类名、事件签名和客户端渲染入口。在 `src/main/templates/META-INF/neoforge.mods.toml` 核对依赖及版本边界，并分别检查客户端与专用服务端入口。
- 玩法状态由服务端负责。普通结构化资源与数据使用 DataGen。模型、动画、着色器、特效、贴图、音频及加载器与 Mixin 元数据可保留为手写资产。Java 类型通过 `import` 引入。
- 以本分支配置和同版本官方资料为准，保留无关改动。安装、联网下载、构建、DataGen、IDE 同步、运行游戏和发布按任务授权执行，分别记录静态检查、编译、数据和实机验证。
