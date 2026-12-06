---
name: minecraft-mod-development
description: 在年声送福（Ring in Good Fortune）的 Minecraft Java 1.21.1 NeoForge 分支开发、维护或排查模组与资源。
---

# Minecraft 1.21.1 · NeoForge

- 基线为 Minecraft `1.21.1`、NeoForge `21.1.268`、JDK `21`、ModDevGradle `2.0.149` 和 Gradle Wrapper `9.2.1`。开工时核对 `gradle.properties`、`build.gradle` 和 wrapper 配置。[NeoForge 官方 MDK 固定 ZIP](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle/archive/82b1a8d55938b8209e09848c626e5b8d0f9caaf9.zip)
- 优先使用 `minecraft-modding`、`mc-mod-operations` 和 `minecraft-modder-neoforge` 技能。按 1.21.1 的注册、事件和资源格式实现，核对 `src/main/templates/META-INF/neoforge.mods.toml` 以及同版本实际依赖的签名。注册优先复用延迟注册，客户端类限定在客户端入口。
- 玩法状态由服务端负责。普通结构化资源与数据使用 DataGen。模型、动画、着色器、特效、贴图、音频及加载器与 Mixin 元数据可保留为手写资产。Java 类型通过 `import` 引入。
- 以本分支配置和同版本官方资料为准，保留无关改动。安装、联网下载、构建、DataGen、IDE 同步、运行游戏和发布按任务授权执行，分别记录静态检查、编译、数据和实机验证。
