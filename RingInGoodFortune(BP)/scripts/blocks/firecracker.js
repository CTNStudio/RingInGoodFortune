import { system, world } from "@minecraft/server";

const FIRECRACKER = "ring_in_good_fortune:firecracker";
const PRIMED_FIRECRACKER = "ring_in_good_fortune:primed_firecracker";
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
]);

// 用 before 事件拦下交互：打火石会在方块面上直接放火，必须取消这次交互
world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  if (event.block.typeId !== FIRECRACKER) return;

  const held = event.itemStack;
  if (!held || !IGNITERS.has(held.typeId)) return;

  event.cancel = true;

  // before 事件里不能改世界，推迟到下一 tick 处理
  const dimension = event.block.dimension;
  const { x, y, z } = event.block.location;
  system.run(() => igniteAt(dimension, { x, y, z }));
});

// 仿原版 TNT：方块点燃后换成计时实体，引信与爆炸都由实体的 minecraft:explode 负责
function igniteAt(dimension, location) {
  const block = dimension.getBlock(location);
  if (!block || block.typeId !== FIRECRACKER) return;

  const center = { x: location.x + 0.5, y: location.y + 0.3, z: location.z + 0.5 };

  block.setType("minecraft:air");
  const primed = dimension.spawnEntity(PRIMED_FIRECRACKER, center);
  dimension.spawnParticle(BURST_PARTICLE, center);
  dimension.playSound("fire.ignite", center);

  // 提前一 tick 补纸屑与抖动，避免和引擎爆炸同一刻谁先谁后不确定
  system.runTimeout(() => {
    if (!primed.isValid) return;
    const at = primed.location;
    dimension.spawnParticle(BLAST_PARTICLE, at);
    shakeNearbyPlayers(dimension, at);
  }, FUSE_TICKS - 1);
}

function shakeNearbyPlayers(dimension, center) {
  for (const player of dimension.getPlayers({ location: center, maxDistance: SHAKE_RADIUS })) {
    const distance = Math.hypot(player.x - center.x, player.y - center.y, player.z - center.z);
    const intensity = SHAKE_INTENSITY * (1 - Math.min(distance / SHAKE_RADIUS, 1));
    if (intensity <= 0) continue;

    player.runCommand(`camerashake add @s ${intensity.toFixed(2)} ${SHAKE_SECONDS} rotational`);
  }
}
