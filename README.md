# 年声送福 · Ring in Good Fortune

CTNStudio 的 Minecraft 春节模组。本分支 `neo/1.21.1_dev` 面向 Minecraft Java 1.21.1，使用 NeoForge 21.1.268 和 JDK 21。

## 基础鞭炮

在创造栏打开「年声送福」页，首项就是小鞭炮。

一手持鞭炮，另一手持火把，对空使用即可点燃一枚。普通引信持续 100 个游戏刻，物品图标上的条显示余量。按 Q 丢出后可被漏斗吸取；按住使用键蓄力、松手投掷；潜行对方块使用可放置。换手、投出或入箱时沿用点燃时的截止刻。操作细节、容器支持范围及待实机验证的场景见[基础鞭炮设计](docs/design/firecrackers.md)。

## 鞭炮碎纸与扫把

鞭炮、擦炮和挂鞭在陆上炸响时，红纸屑会翻滚飘落，落在地面、台阶或地毯上。附近再次爆响能把纸屑掀起。纸屑从首次落地起保留一分钟（1200 游戏刻），再次飘起沿用原来的消失时间。接触火、灵魂火或熔岩时，纸屑会提前消失。

在工作台的上两行各放一根居中的木棍，底行放满三个小麦，合成一把扫把。主手或副手拿着扫把，对准地面按使用键，即可扫掉落点周围 1.5 格的地面纸屑。纸屑与清扫效果由各自的客户端显示，切换世界时清空。粒子设置为「最少」时跳过碎纸效果。

## 开发

- Java 根包和 Gradle 发布组均为 `top.ctnstudio.ringingoodfortune`。游戏注册和资源使用 `ring_in_good_fortune` 命名空间。
- 运行 `.\gradlew.bat check` 会执行 `verifySimulation`，对比引信到期索引与全量扫描，检查组合碰撞盒的间隙、位移和扫掠接触，并核对编译类路径中的 Mixin 目标方法和调用点。可选模组不在类路径时会单独提示。该检查不启动游戏，不能替代 Mixin 实际加载、物理 GameTest 和客户端画面验收。
- 更新 DataGen 产物后运行 `.\gradlew.bat preparePortResources`，在 `build/port-resources/1.20.1` 和 `build/port-resources/26.1.2` 生成适配后的 JSON。1.20.1 核对后同步至目标分支；26.1.2 使用本分支的 `generateData` 生成，转换结果仅用于对照。该任务不会修改其他分支，也不复制手工模型、贴图和动画。
- 自定义创造页的分类、分组与资源约定见[创造栏布局 API](docs/design/creative-tab-layout.md)。
- 福字、竖联、横批、菱形字画与毛笔的使用和验收步骤见[贴饰与书写](docs/design/paper-decoration.md)。
- 在仓库根目录运行 `.\gradlew.bat compileJava` 检查编译，运行 `.\gradlew.bat runData` 更新配方、模型、粒子定义及语言文件。使用 macOS 或 Linux 时将命令前缀换成 `./gradlew`。
- 客户端使用 Particle Storm 播放闪光、火星等特效，独立模拟碎红纸。开发环境还配置了 GeckoLib、Curios API、JEI、Jade 和森罗物语：厨房；具体版本以 [Gradle 配置](build.gradle) 为准。
- 协作入口见 [AGENTS.md](AGENTS.md) 和[团队工具速查](docs/team-tools.md)。

## 许可

秦琼门画、尉迟恭门画贴图作者：壹無贰隨。

金元宝、铜钱物品图标署名：壹無贰隨,星零大队长。现用的金元宝、铜钱和铁盆物品图标由星零大队长绘制。

项目原创代码采用 MIT 许可，原创美术与音频资源保留所有权利（详见 [LICENSE](LICENSE)）。
