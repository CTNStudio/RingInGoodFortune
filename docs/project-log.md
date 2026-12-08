# NeoForge 1.21.1 项目日志

## 2026-12-08 · 鞭炮命名与实体放置

- 更新[鞭炮操作说明](design/firecrackers.md#91-抛物线与统一刚体物理底座)，记录按命中面和点位放置实体、副手粘液球粘附、挂鞭仅挂方块侧面或底面，以及所有合法方块面、实体面和水面命中的模型与方向预览。盆桶左击转动使用 `30%` 的旋转冲量系数。
- 中英名称从水上鞭炮／Water Firecracker 改为水雷鞭炮／Water Mine Firecracker，从“爆”竹／Explosive Bamboo 改为爆竹／Bamboo Firecracker，从爆竹／Firecracker String 改为挂鞭／Hanging Firecrackers。保留原注册 ID。水雷沿用从小鞭炮复制的造型，使用独立命名的物品、方块和实体资源。
- 挂鞭、爆竹实体补齐中英 DataGen 名称，与对应物品一致。飞行鞭炮已通过 `getTypeName` 按物品栈显示「小鞭炮」或「水雷鞭炮」。
- `runData` 成功更新 4 份资源，已核对挂鞭和爆竹的实体语言条目。最终 `compileJava` 成功，IDEA 对放置入口、预览、物品、挂鞭和桶盆实体的错误检查均通过。放置手感、联机粘附和开启光影后的画面待实机验收。
