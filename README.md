# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。本分支 `neo/1.21.1_dev` 面向 Minecraft Java 1.21.1，使用 NeoForge 21.1.268 和 JDK 21。

## 基础鞭炮

在创造栏打开「年声送福」页，首项就是小鞭炮。

一手持鞭炮，另一手持火把，对空使用即可点燃一枚。普通引信持续 100 个游戏刻，物品图标上的条显示余量。按 Q 丢出后可被漏斗吸取；按住使用键蓄力、松手投掷；潜行对方块使用可放置。换手、投出或入箱时沿用点燃时的截止刻。操作细节、容器支持范围及待实机验证的场景见[基础鞭炮设计](docs/design/firecrackers.md)。

## 开发

- Java 根包和 Gradle 发布组为 `io.github.ctnstudio.ringingoodfortune`。游戏注册和资源使用 `ring_in_good_fortune` 命名空间。
- 自定义创造页的分类、分组与资源约定见[创造栏布局 API](docs/design/creative-tab-layout.md)。
- 在仓库根目录运行 `.\gradlew.bat compileJava` 检查编译，运行 `.\gradlew.bat runData` 更新配方、模型、粒子定义及语言文件。使用 macOS 或 Linux 时将命令前缀换成 `./gradlew`。
- 客户端使用 Particle Storm 播放红纸屑效果。开发环境还配置了 GeckoLib、Curios API、JEI、Jade 和森罗物语：厨房；具体版本以 [Gradle 配置](build.gradle) 为准。
- 协作入口见 [AGENTS.md](AGENTS.md) 和[团队工具速查](docs/team-tools.md)。

## 许可

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。NeoForge MDK 模板文件适用其[原始 MIT 许可](TEMPLATE_LICENSE.txt)。开发环境使用的 Mojang 映射另有[许可说明](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md)。
