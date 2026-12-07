# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。`forge/1.20.1_dev` 是 Java 版 1.20.1 的移植开发分支，当前包含模组入口与开发依赖。基础鞭炮的玩法实现位于 `neo/1.21.1_dev`。

## 开发环境

使用 JDK 17、Minecraft Forge 47.4.29 和仓库自带的 Gradle Wrapper。模组 ID 为 `ring_in_good_fortune`，Java 根包和 Gradle 发布组均为 `io.github.ctnstudio.ringingoodfortune`。

在项目根目录运行 `.\gradlew.bat compileJava` 检查编译，运行 `.\gradlew.bat runData` 生成数据。Gradle 配置中列有 GeckoLib、Curios、Particle Storm 及开发期使用的 JEI、Jade 与森罗物语：厨房。[构建配置](build.gradle) · [分支开发指南](.agents/skills/minecraft-mod-development/SKILL.md)

## 许可

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。Forge 和 MDK 的许可与署名分别见 [Forge 许可](LICENSE.txt) 和[贡献者声明](CREDITS.txt)。
