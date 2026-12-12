# 年声送福（Ring in Good Fortune）模组开发规范

处理本分支任务前，先读这两份项目说明。

1. [团队工具与协作速查](docs/team-tools.md) — 核对本分支工具、腾讯文档接入和策划表操作约定。
2. [本分支 Minecraft 开发技能](.agents/skills/minecraft-mod-development/SKILL.md) — 按当前版本的官方入口、运行环境与验证要求开发。

## 26.1.2 移植目标（本分支专供）

- 基线为 MC `26.1.2`、NeoForge `26.1.2.130`、JDK `25`、ModDevGradle `2.0.149`、Wrapper `9.2.1`；Mod ID `ring_in_good_fortune`，根包 `io.github.ctnstudio.ringingoodfortune`。以 `gradle.properties`、`build.gradle` 和 `neoforge.mods.toml` 模板的实际值为准。
- 本分支 `neo/26.1.2_dev` 目前只有模组入口 `RingInGoodFortune.java`、空的 `ring_in_good_fortune.mixins.json` 和 `neoforge.mods.toml` 模板；依赖已配好，尚无玩法代码。
- 实现源头是 `neo/1.21.1_dev`：137 个 Java 类，覆盖鞭炮与烟花、刚体物理、网络同步、客户端渲染、配方和成就。移植以该分支的既有行为为准，不重新设计玩法。
- 移植前在 26.1.2 实际依赖中核对类名、事件签名和客户端渲染入口，不整包照搬。玩法状态由服务端决定，客户端只消费已确认的状态并渲染表现。
- 资源分两类：语言、标签、配方、战利品表、进度、方块状态和模型由 DataGen 生成（26.1.2 起客户端与服务端 DataGen 拆成两次运行，统一用 `.\gradlew.bat generateData`；`runData` 只出 assets 且会清空 `src/generated/resources/`，`runServerData` 出 data 后由 `copyServerData` 回填。不手改产物）；动画、着色器、特效、贴图、音频及加载器／Mixin 元数据保留手写。
- 阶段目标：先让 `.\gradlew.bat compileJava` 通过，再按注册类 → 服务端玩法（引信／爆炸／容器交接）→ 网络同步 → 客户端渲染与粒子 → DataGen 与手写资源分批迁移，每批结束运行编译和对应运行场景验证。
- 验收按[开发与验收](docs/team-tools.md#开发与验收)分别记录静态检查、编译、DataGen／包体导入、实机行为与视觉结果；游戏问题看对应运行场景的完整日志，提交仅含本轮文件。
