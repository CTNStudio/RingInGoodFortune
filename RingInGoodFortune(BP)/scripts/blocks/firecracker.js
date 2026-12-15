import { system, world } from "@minecraft/server";
import { notifyExplosion, registerChainTarget } from "./chain.js";
import { consumeLighter, LIGHTER } from "../lib/lighter.js";

const FIRECRACKER = "ring_in_good_fortune:firecracker";
const PRIMED_FIRECRACKER = "ring_in_good_fortune:primed_firecracker";
const PRIMED_FIRECRACKER_INSTANT = "ring_in_good_fortune:primed_firecracker_instant";
const BURST_PARTICLE = "ring_in_good_fortune:snap_cracker_burst";
const BLAST_PARTICLE = "ring_in_good_fortune:firecracker_burst";

// 与实体定义里的 minecraft:explode.fuse_length 保持一致（5 秒）
const FUSE_TICKS = 100;

// 屏幕抖动：越靠近爆点晃得越厉害
const SHAKE_RADIUS = 8;
const SHAKE_INTENSITY = 0.35;
const SHAKE_SECONDS = 0.6;

// Java 侧 FuseIgnitionUtil.isIgniter 认定的点火物
const IGNITERS = new Set([
  "minecraft:torch",
  "minecraft:soul_torch",
  "minecraft:flint_and_steel",
  "minecraft:fire_charge",
  LIGHTER,
]);

// 用 before 事件拦下交互：打火石会在方块面上直接放火，必须取消这次交互
world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  if (event.block.typeId !== FIRECRACKER) return;

  const held = event.itemStack;
  if (!held || !IGNITERS.has(held.typeId)) return;

  event.cancel = true;

  // before 事件里不能改世界，推迟到下一 tick 处理
  const player = event.player;
  const dimension = event.block.dimension;
  const { x, y, z } = event.block.location;
  system.run(() => {
    if (igniteAt(dimension, { x, y, z }) && held.typeId === LIGHTER) consumeLighter(player);
  });
});

// 仿原版 TNT：方块点燃后换成计时实体，引信与爆炸都由实体的 minecraft:explode 负责
export function igniteAt(dimension, location) {
  return prime(dimension, location, PRIMED_FIRECRACKER);
}

// 连锁反应里的"直爆"：换成引信极短的实体，两 tick 内就炸
export function detonateAt(dimension, location) {
  return prime(dimension, location, PRIMED_FIRECRACKER_INSTANT);
}

registerChainTarget(FIRECRACKER, { ignite: igniteAt, detonate: detonateAt });

function prime(dimension, location, entityId) {
  const block = dimension.getBlock(location);
  if (!block || block.typeId !== FIRECRACKER) return false;

  const spawnCenter = { x: location.x + 0.5, y: location.y + 0.3, z: location.z + 0.5 };

  block.setType("minecraft:air");
  const primed = dimension.spawnEntity(entityId, spawnCenter);
  dimension.spawnParticle(BURST_PARTICLE, spawnCenter);
  dimension.playSound("fire.ignite", spawnCenter);

  // 提前一 tick 补纸屑、抖动和连锁，避免和引擎爆炸同一刻谁先谁后不确定。
  // 实体可能已经被引擎回收或所在区块卸载，坐标会变成 NaN，这时退回点燃时的位置。
  const isInstant = entityId === PRIMED_FIRECRACKER_INSTANT;
  system.runTimeout(() => {
    const at = primed.isValid ? primed.location : undefined;
    const blastCenter = isFiniteVector(at) ? at : spawnCenter;

    if (!isInstant) {
      dimension.spawnParticle(BLAST_PARTICLE, blastCenter);
      shakeNearbyPlayers(dimension, blastCenter);
    }
    // 连锁后的直爆也要继续往下传，否则传一层就断了
    notifyExplosion(dimension, blastCenter);
  }, isInstant ? 1 : FUSE_TICKS - 1);
  return true;
}

function isFiniteVector(vector) {
  return vector !== undefined
    && Number.isFinite(vector.x)
    && Number.isFinite(vector.y)
    && Number.isFinite(vector.z);
}

function shakeNearbyPlayers(dimension, center) {
  for (const player of dimension.getPlayers({ location: center, maxDistance: SHAKE_RADIUS })) {
    const distance = Math.hypot(player.x - center.x, player.y - center.y, player.z - center.z);
    if (!Number.isFinite(distance)) continue;

    const intensity = SHAKE_INTENSITY * (1 - Math.min(distance / SHAKE_RADIUS, 1));
    // 贴脸时强度会算到 0 以上但极小，命令不接受过大或非法值，这里兜在可用区间
    if (!(intensity > 0)) continue;

    player.runCommand(`camerashake add @s ${intensity.toFixed(2)} ${SHAKE_SECONDS} rotational`);
  }
}
