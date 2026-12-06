---
name: minecraft-mod-development
description: 在年声送福（Ring in Good Fortune）的 Minecraft Java 1.20.1 Forge 分支开发、维护或排查模组与资源。
---

# Minecraft 1.20.1 · Forge

- 基线为 Minecraft `1.20.1`、Forge `47.4.29`、64 位 JDK `17`、ForgeGradle `[7.0,8)` 和 Gradle Wrapper `9.8.2`。以 `gradle.properties`、`build.gradle` 和 wrapper 配置为准。[Forge 1.20.1 官方下载页](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html) · [Forge 官方 MDK](https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.29/forge-1.20.1-47.4.29-mdk.zip)
- 优先使用 `minecraft-modding` 的 `forge-1.20.1-api.md` 和 `mc-mod-operations`。沿用 `net.minecraftforge.*` 接口，核对 `src/main/resources/META-INF/mods.toml`、Forge 事件总线及 1.20.1 的 DataGen 和资源路径。[Forge 1.20.1 官方指南](https://docs.minecraftforge.net/en/1.20.1/gettingstarted/)
- 玩法状态由服务端负责。普通结构化资源与数据使用 DataGen。模型、动画、着色器、特效、贴图、音频及加载器与 Mixin 元数据可保留为手写资产。Java 类型通过 `import` 引入。
- 以本分支配置和同版本官方资料为准，保留无关改动。安装、联网下载、构建、DataGen、IDE 同步、运行游戏和发布按任务授权执行，分别记录静态检查、编译、数据和实机验证。
