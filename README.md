# 年声送福（Ring in Good Fortune）

CTNStudio 的 Minecraft 国际基岩版 Add-On 项目。`bedrock/international_dev` 面向国际基岩版，粒子特效计划使用基岩版原生粒子系统。当前分支只有可导入的包骨架（两侧 `manifest.json` 与中文语言文件，资源包另有二踢脚的模型与贴图），还没有玩法内容。

## 命名约定

资源与行为包里的自注册标识符统一使用 `ring_in_good_fortune`，与 Java 分支的 `mod_id` 同名，写成 `ring_in_good_fortune:<名称>`；文件路径不加前缀。细节见[国际基岩版开发技能](.agents/skills/minecraft-mod-development/SKILL.md)。

## 目录约定

本分支的提交内容都在仓库目录 `RingInGoodFortune/` 下，包含 `RingInGoodFortune(BP)` 和 `RingInGoodFortune(RP)` 两份包。游戏实际加载的是工作区里的同名副本（`development_behavior_packs/`、`development_resource_packs/`），用于实机测试；改完先在工作区验证，再同步回仓库目录提交。README、许可证、团队文档和工具配置只在仓库目录维护，不放进游戏包。

## 开发入门

1. 确认目标游戏版本、设备和 Release 或 Preview 通道，以及运行环境是客户端、Bedrock Dedicated Server（BDS）还是 Realms。
2. 按 [Microsoft Minecraft Creator 入门指南](https://learn.microsoft.com/en-us/minecraft/creator/documents/gettingstarted) 准备开发环境。参考 [Mojang 官方示例](https://github.com/Mojang/bedrock-samples/releases/latest) 创建带独立 `manifest.json` 的行为包与资源包。若需要脚本，按目标版本核对稳定的 `@minecraft/server` 依赖。
3. 将原生粒子定义放在资源包的 `particles/` 目录。资源包接入测试世界后，可用 `/particle` 验证粒子标识和表现。

## 团队文档

本分支已有[团队工具与协作速查](docs/team-tools.md)和[国际基岩版开发技能](.agents/skills/minecraft-mod-development/SKILL.md)。

项目权利声明见 [LICENSE](LICENSE)。
