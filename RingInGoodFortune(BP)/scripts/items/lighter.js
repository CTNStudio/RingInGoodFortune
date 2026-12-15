import { system, world } from "@minecraft/server";
import { consumeLighter, LIGHTER } from "../lib/lighter.js";

// 这些方块由各自的模块处理打火机点火，这里不重复处理
const HANDLED_ELSEWHERE = new Set([
  "ring_in_good_fortune:firecracker",
  "ring_in_good_fortune:two_stage_firecracker",
  "ring_in_good_fortune:water_firecracker",
  "ring_in_good_fortune:fuse",
  "ring_in_good_fortune:fast_fuse",
  "ring_in_good_fortune:strong_fuse",
]);

const FACE_OFFSETS = {
  Up: { x: 0, y: 1, z: 0 },
  Down: { x: 0, y: -1, z: 0 },
  North: { x: 0, y: 0, z: -1 },
  South: { x: 0, y: 0, z: 1 },
  East: { x: 1, y: 0, z: 0 },
  West: { x: -1, y: 0, z: 0 },
};

function isCandle(typeId) {
  return typeId === "minecraft:candle"
    || typeId === "minecraft:candle_cake"
    || typeId.endsWith("_candle")
    || typeId.endsWith("_candle_cake");
}

function canPlaceFire(dimension, location, face) {
  const offset = FACE_OFFSETS[face];
  const x = location.x + offset.x;
  const y = location.y + offset.y;
  const z = location.z + offset.z;
  const target = dimension.getBlock({ x, y, z });
  if (!target?.isAir) return false;
  const below = dimension.getBlock({ x, y: y - 1, z });
  return below !== undefined && !below.isAir && !below.isLiquid;
}

// 对齐 Java LighterItem：潜行点 TNT 不引爆；已点燃的营火/蜡烛不再处理
function actionFor(block, face, sneaking) {
  if (block.typeId === "minecraft:tnt" && !sneaking) return "tnt";
  if (block.typeId === "minecraft:campfire" || block.typeId === "minecraft:soul_campfire") {
    return block.permutation.getState("extinguished") === true ? "campfire" : undefined;
  }
  if (isCandle(block.typeId)) {
    return block.permutation.getState("lit") === false ? "candle" : undefined;
  }
  return canPlaceFire(block.dimension, block.location, face) ? "fire" : undefined;
}

world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  const held = event.itemStack;
  if (held?.typeId !== LIGHTER) return;

  const block = event.block;
  if (HANDLED_ELSEWHERE.has(block.typeId)) return;

  const face = event.blockFace;
  const kind = actionFor(block, face, event.player.isSneaking);
  if (!kind) return;

  event.cancel = true;
  if (!event.isFirstEvent) return;   // 按住交互键时只处理第一次

  const player = event.player;
  const dimension = block.dimension;
  const location = { x: block.location.x, y: block.location.y, z: block.location.z };
  system.run(() => {
    if (apply(kind, dimension, location, face)) consumeLighter(player);
  });
});

function apply(kind, dimension, location, face) {
  const block = dimension.getBlock(location);
  if (!block) return false;

  if (kind === "tnt") {
    if (block.typeId !== "minecraft:tnt") return false;
    const center = { x: location.x + 0.5, y: location.y, z: location.z + 0.5 };
    block.setType("minecraft:air");
    dimension.spawnEntity("minecraft:tnt", center);
    dimension.playSound("random.fuse", center);
    return true;
  }

  const sound = { volume: 0.85, pitch: 0.9 + Math.random() * 0.4 };
  if (kind === "campfire") {
    block.setPermutation(block.permutation.withState("extinguished", false));
    dimension.playSound("fire.ignite", block.location, sound);
    return true;
  }
  if (kind === "candle") {
    block.setPermutation(block.permutation.withState("lit", true));
    dimension.playSound("fire.ignite", block.location, sound);
    return true;
  }

  const offset = FACE_OFFSETS[face];
  const target = dimension.getBlock({
    x: location.x + offset.x,
    y: location.y + offset.y,
    z: location.z + offset.z,
  });
  if (!target?.isAir) return false;
  target.setType("minecraft:fire");
  dimension.playSound("fire.ignite", target.location, sound);
  return true;
}
