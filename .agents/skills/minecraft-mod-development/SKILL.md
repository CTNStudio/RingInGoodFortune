---
name: minecraft-mod-development
description: 在年声送福（Ring in Good Fortune）的国际基岩版分支开发、维护或排查 Minecraft Bedrock Add-On。
---

# 国际版 Minecraft Bedrock

- 本分支预留开发内容。实现前确认完整游戏版本、设备、Release 或 Preview，以及客户端、BDS 或 Realms 等目标宿主。使用 `minecraft-bedrock-development` 的 `international-bedrock.md`，跨平台迁移时先读 `platform-boundaries.md`。[Microsoft Creator 入门与工具](https://learn.microsoft.com/en-us/minecraft/creator/documents/gettingstarted)
- 行为包和资源包各自声明 `manifest.json`。采用 JavaScript 或 TypeScript 时，在行为包声明脚本模块及依赖，按目标运行时挑选支持的稳定 `@minecraft/server` 版本。需要 Preview 或实验开关时，先核对适用设备、运行时支持和授权范围。[官方 Add-On 样例](https://github.com/Mojang/bedrock-samples/releases/latest) · [官方脚本样例](https://github.com/microsoft/minecraft-scripting-samples) · [稳定 Script API](https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/minecraft-server?view=minecraft-bedrock-stable)
- 玩法状态由有权限的宿主负责，表现与资源依赖按目标平台验证。保留无关改动，分别记录静态检查、包体导入、实际游戏和视觉结果。下载、安装、运行、修改实验设置和发布按任务授权执行。

## 命名空间

- 所有自注册标识符统一使用 `ring_in_good_fortune`，与 Java 分支的 `mod_id` 同名。方块、物品、实体、粒子、声音事件、战利品表等写成 `ring_in_good_fortune:<名称>`，不要另起第二套前缀。
- 只有标识符带前缀，文件和目录路径不带（`textures/blocks/…`、`models/blocks/…`、`particles/…`）。几何标识沿用固定的 `geometry.<名称>` 格式。

## 粒子风暴（原生基岩粒子）

- 粒子 JSON 放在资源包的 `particles/` 下，以 `particle_effect.description.identifier` 的 `ring_in_good_fortune:<名称>` 引用。基岩分支直接使用这套资源格式，禁止引入 Java Particle Storm JAR。[Microsoft 粒子格式](https://learn.microsoft.com/en-us/minecraft/creator/reference/content/particlesreference/particlesintroduction?view=minecraft-bedrock-stable)
- 启用资源包后，在目标世界用 `/particle <标识> [x y z]` 调试。命令需要开启作弊并具备对应权限，省略坐标时使用执行者位置。按目标游戏完整版本、Release／Preview 和客户端／BDS／Realms 核对命令及粒子 JSON `format_version`。需要脚本触发时，另按行为包声明的 `@minecraft/server` 模块版本核对接口。[Microsoft `/particle` 命令](https://learn.microsoft.com/en-us/minecraft/creator/commands/commands/particle?view=minecraft-bedrock-stable)
