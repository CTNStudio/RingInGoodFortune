import { system, world } from "@minecraft/server";
import { notifyExplosion, registerChainTarget } from "./chain.js";
import { consumeLighter, LIGHTER } from "../lib/lighter.js";

const TWO_STAGE = "ring_in_good_fortune:two_stage_firecracker";
const PRIMED_TWO_STAGE = "ring_in_good_fortune:primed_two_stage";
const TRAIL_PARTICLE = "ring_in_good_fortune:sparkler_star";
const BLAST_PARTICLE = "ring_in_good_fortune:firecracker_burst";

// 二踢脚：引信 5 秒，然后地面第一响、弹射升空、30 tick 后空中第二响
const FUSE_TICKS = 100;
const FUSE_SPARK_INTERVAL = 10;
const FLIGHT_TICKS = 30;
const LAUNCH_IMPULSE = 0.9;
const GROUND_POWER = 0.8;
const AIR_POWER = 1.5;
const TRAIL_INTERVAL = 2;

// Java 侧 FuseIgnitionUtil.isIgniter 认定的点火物
const IGNITERS = new Set([
  "minecraft:torch",
  "minecraft:soul_torch",
  "minecraft:flint_and_steel",
  "minecraft:fire_charge",
  LIGHTER,
]);

world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  if (event.block.typeId !== TWO_STAGE) return;

  const held = event.itemStack;
  if (!held || !IGNITERS.has(held.typeId)) return;

  // 打火石会在方块面放火，先拦掉这次交互
  event.cancel = true;

  const player = event.player;
  const dimension = event.block.dimension;
  const { x, y, z } = event.block.location;
  system.run(() => {
    if (igniteAt(dimension, { x, y, z }) && held.typeId === LIGHTER) consumeLighter(player);
  });
});

export function igniteAt(dimension, location) {
  const block = dimension.getBlock(location);
  if (!block || block.typeId !== TWO_STAGE) return false;

  const center = { x: location.x + 0.5, y: location.y + 0.3, z: location.z + 0.5 };

  block.setType("minecraft:air");
  const primed = dimension.spawnEntity(PRIMED_TWO_STAGE, center);
  dimension.spawnParticle(BLAST_PARTICLE, center);
  // JE: TNT_PRIMED 0.9 / 1.2
  dimension.playSound("random.fuse", center, { volume: 0.9, pitch: 1.2 });

  // 引信等待段：筒口每 10 tick 冒一点火星，提示"已经点着了"
  const fuseSparks = system.runInterval(() => {
    if (!primed.isValid) {
      system.clearRun(fuseSparks);
      return;
    }
    dimension.spawnParticle(TRAIL_PARTICLE, primed.location);
  }, FUSE_SPARK_INTERVAL);

  system.runTimeout(() => {
    system.clearRun(fuseSparks);
    if (!primed.isValid) return;
    groundPop(dimension, primed);
  }, FUSE_TICKS);
  return true;
}

// 第一响：原地小爆，然后给实体一个向上的冲量
function groundPop(dimension, primed) {
  const center = primed.location;
  // JE: FIREWORK_ROCKET_BLAST(0.78) + FIREWORK_ROCKET_LAUNCH(1.15)
  dimension.playSound("firework.blast", center, { volume: 1, pitch: 0.8 });
  dimension.playSound("firework.launch", center, { volume: 1, pitch: 1.15 });
  explode(dimension, center, GROUND_POWER);
  notifyExplosion(dimension, center);

  primed.applyImpulse({ x: 0, y: LAUNCH_IMPULSE, z: 0 });

  const trail = system.runInterval(() => {
    if (!primed.isValid) {
      system.clearRun(trail);
    } else {
      dimension.spawnParticle(TRAIL_PARTICLE, primed.location);
    }
  }, TRAIL_INTERVAL);

  system.runTimeout(() => {
    system.clearRun(trail);
    if (primed.isValid) airBurst(dimension, primed);
  }, FLIGHT_TICKS);
}

// 第二响：空中大爆，实体随之消失
function airBurst(dimension, primed) {
  const center = primed.location;
  primed.remove();

  dimension.spawnParticle(BLAST_PARTICLE, center);
  // JE: FIREWORK_ROCKET_LARGE_BLAST(1.15) + FIREWORK_ROCKET_TWINKLE(1.25)
  dimension.playSound("firework.large_blast", center, { volume: 1, pitch: 1.2 });
  dimension.playSound("firework.twinkle", center, { volume: 1, pitch: 1.25 });
  explode(dimension, center, AIR_POWER);
  notifyExplosion(dimension, center);
}

// 贴世界上下限时 createExplosion 会抛 LocationOutOfWorldBoundariesError，
// 爆点纵向夹回世界高度范围内再炸，横向不考虑（世界边界远到碰不到）
function explode(dimension, center, power) {
  const heightRange = dimension.heightRange;
  const y = Math.min(Math.max(center.y, heightRange.min), heightRange.max);

  dimension.createExplosion({ x: center.x, y, z: center.z }, power, {
    breaksBlocks: false,
    causesFire: false,
  });
}

registerChainTarget(TWO_STAGE, { ignite: igniteAt, igniteChance: 0.5 });
