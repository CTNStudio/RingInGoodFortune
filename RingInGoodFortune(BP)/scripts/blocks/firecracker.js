import { system, world } from "@minecraft/server";

const FIRECRACKER = "ring_in_good_fortune:firecracker";
const BURST_PARTICLE = "ring_in_good_fortune:snap_cracker_burst";
const BLAST_PARTICLE = "ring_in_good_fortune:firecracker_burst";

// Java 分支：普通鞭炮引信 100 tick，常规档伤害 3.0，推力约 3 格
const FUSE_TICKS = 100;
const BLAST_RADIUS = 2.5;

// Java 侧 FuseIgnitionUtil.isIgniter 认定的点火物
const IGNITERS = new Set([
  "minecraft:torch",
  "minecraft:soul_torch",
  "minecraft:flint_and_steel",
  "minecraft:fire_charge",
]);

world.afterEvents.playerInteractWithBlock.subscribe((event) => {
  if (event.block.typeId !== FIRECRACKER) return;

  const held = event.itemStack;
  if (!held || !IGNITERS.has(held.typeId)) return;

  ignite(event.block);
});

function ignite(block) {
  const dimension = block.dimension;
  const { x, y, z } = block.location;
  const center = { x: x + 0.5, y: y + 0.4, z: z + 0.5 };

  dimension.spawnParticle(BURST_PARTICLE, center);
  dimension.playSound("fire.ignite", center);

  system.runTimeout(() => {
    const current = dimension.getBlock({ x, y, z });
    if (!current || current.typeId !== FIRECRACKER) return;

    current.setType("minecraft:air");
    blowUp(dimension, center);
  }, FUSE_TICKS);
}

function blowUp(dimension, center) {
  dimension.spawnParticle(BLAST_PARTICLE, center);
  dimension.playSound("random.explode", center, { volume: 0.85, pitch: 1.8 });

  // 伤害与击退交给引擎爆炸：脚本侧 applyDamage / applyKnockback 在这个场景里
  // 实测不生效（targets 能搜到但实体毫无反应），引擎结算稳定可靠
  dimension.createExplosion(center, BLAST_RADIUS, {
    breaksBlocks: false,
    causesFire: false,
  });
}
