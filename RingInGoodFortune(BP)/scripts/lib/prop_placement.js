import { system } from "@minecraft/server";

export const IGNITED = "ring_in_good_fortune:ignited";

// 不挡落体的薄方块
const PASSABLE = new Set([
  "minecraft:short_grass",
  "minecraft:tall_grass",
  "minecraft:fern",
  "minecraft:large_fern",
  "minecraft:dead_bush",
  "minecraft:vine",
  "minecraft:fire",
  "minecraft:soul_fire",
  "minecraft:torch",
  "minecraft:wall_torch",
  "minecraft:soul_torch",
  "minecraft:redstone_wire",
  "minecraft:snow_layer",
  "minecraft:light_block",
  "minecraft:structure_void",
]);

export function solidBlockAt(dimension, x, y, z) {
  try {
    const block = dimension.getBlock({ x: Math.floor(x), y: Math.floor(y), z: Math.floor(z) });
    if (!block || block.isAir || block.isLiquid || PASSABLE.has(block.typeId)) return undefined;
    return block;
  } catch {
    // 区块未加载或超出世界边界时按没有方块处理
    return undefined;
  }
}

// 实体用 minecraft:entity_placer 生成后可能悬空，没有支撑时竖直下落到脚底贴地
export function startFalling(dimension, entity) {
  let velocity = 0;
  const runId = system.runInterval(() => {
    if (!entity.isValid || entity.getDynamicProperty(IGNITED) === true) {
      system.clearRun(runId);
      return;
    }
    const position = entity.location;
    const groundY = Math.floor(position.y - 0.01);
    if (solidBlockAt(dimension, position.x, groundY, position.z)) {
      const restY = groundY + 1;
      if (Math.abs(restY - position.y) > 0.0001) entity.teleport({ x: position.x, y: restY, z: position.z });
      system.clearRun(runId);
      return;
    }

    velocity = Math.min(velocity + 0.04, 0.5);
    const nextY = position.y - velocity;
    const landingY = Math.floor(nextY - 0.01);
    if (solidBlockAt(dimension, position.x, landingY, position.z)) {
      entity.teleport({ x: position.x, y: landingY + 1, z: position.z });
      system.clearRun(runId);
      return;
    }
    entity.teleport({ x: position.x, y: nextY, z: position.z });
  }, 1);
  return runId;
}
