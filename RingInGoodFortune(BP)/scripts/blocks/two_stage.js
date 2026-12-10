import { system, world } from "@minecraft/server";
import { notifyExplosion, registerChainTarget } from "./chain.js";

const TWO_STAGE = "ring_in_good_fortune:two_stage_firecracker";
const PRIMED_TWO_STAGE = "ring_in_good_fortune:primed_two_stage";
const TRAIL_PARTICLE = "ring_in_good_fortune:sparkler_star";
const BLAST_PARTICLE = "ring_in_good_fortune:firecracker_burst";

// 二踢脚：点燃后 1 秒地面第一响，随即弹射升空，30 tick 后在空中第二响
const GROUND_POP_TICKS = 20;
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
]);

world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  if (event.block.typeId !== TWO_STAGE) return;

  const held = event.itemStack;
  if (!held || !IGNITERS.has(held.typeId)) return;

  // 打火石会在方块面放火，先拦掉这次交互
  event.cancel = true;

  const dimension = event.block.dimension;
  const { x, y, z } = event.block.location;
  system.run(() => igniteAt(dimension, { x, y, z }));
});

export function igniteAt(dimension, location) {
  const block = dimension.getBlock(location);
  if (!block || block.typeId !== TWO_STAGE) return;

  const center = { x: location.x + 0.5, y: location.y + 0.3, z: location.z + 0.5 };

  block.setType("minecraft:air");
  const primed = dimension.spawnEntity(PRIMED_TWO_STAGE, center);
  dimension.spawnParticle(BLAST_PARTICLE, center);
  dimension.playSound("fire.ignite", center);

  system.runTimeout(() => {
    if (!primed.isValid) return;
    groundPop(dimension, primed);
  }, GROUND_POP_TICKS);
}

// 第一响：原地小爆，然后给实体一个向上的冲量
function groundPop(dimension, primed) {
  const center = primed.location;
  dimension.playSound("firework.blast", center, { volume: 0.8, pitch: 1.4 });
  dimension.createExplosion(center, GROUND_POWER, { breaksBlocks: false, causesFire: false });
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
  dimension.playSound("firework.blast", center, { volume: 1, pitch: 1.8 });
  dimension.createExplosion(center, AIR_POWER, { breaksBlocks: false, causesFire: false });
  notifyExplosion(dimension, center);
}

registerChainTarget(TWO_STAGE, { ignite: igniteAt, igniteChance: 0.5 });
