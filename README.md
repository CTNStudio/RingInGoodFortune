# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。`neo/26.1.2_dev` 是 Java 版 26.1.2 的移植开发分支，当前包含模组入口与开发依赖。基础鞭炮的玩法实现位于 `neo/1.21.1_dev`。

## 开发环境

使用 JDK 25、NeoForge 26.1.2.130 和仓库自带的 Gradle Wrapper。模组 ID 为 `ring_in_good_fortune`，Java 根包和 Gradle 发布组均为 `io.github.ctnstudio.ringingoodfortune`。

在项目根目录运行 `.\gradlew.bat compileJava` 检查编译。数据生成任务以本分支 [Gradle 配置](build.gradle) 的 `neoForge.runs` 为准。开发环境包含 GeckoLib、Curios、Particle Storm、JEI、MezzConfig 和 Jade。[分支开发指南](.agents/skills/minecraft-mod-development/SKILL.md)

## 许可

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。NeoForge MDK 模板保留其[原始 MIT 许可](TEMPLATE_LICENSE.txt)。
