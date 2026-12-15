import { ItemStack, world } from "@minecraft/server";
import { registerEntityChainTarget } from "../blocks/chain.js";
import { burstAt } from "../lib/burst.js";
import { startFirework } from "../lib/firework.js";
import { consumeIgniter, LIGHTER } from "../lib/lighter.js";
import { IGNITED, startFalling } from "../lib/prop_placement.js";

const FESTIVAL_FIREWORK = "ring_in_good_fortune:festival_firework";
const FUSE_PARTICLE = "ring_in_good_fortune:sparkler_star";
const TRAIL_PARTICLE = "ring_in_good_fortune:firework_trail";
const BURST_PARTICLE = "ring_in_good_fortune:firework_burst";

// 筒身 6x10x6 模型单位，原点在筒底中心
const LENGTH = 10 / 16;

const IGNITERS = new Set([
  "minecraft:torch",
  "minecraft:soul_torch",
  "minecraft:flint_and_steel",
  "minecraft:fire_charge",
  LIGHTER,
]);

// 物品用 minecraft:entity_placer 原生生成实体，这里只补没有支撑时的下落
world.afterEvents.entitySpawn.subscribe((event) => {
  const entity = event.entity;
  if (entity.typeId !== FESTIVAL_FIREWORK || event.cause === "Loaded") return;
  startFalling(entity.dimension, entity);
});

world.afterEvents.playerInteractWithEntity.subscribe((event) => {
  const target = event.target;
  if (target.typeId !== FESTIVAL_FIREWORK) return;
  if (target.getDynamicProperty(IGNITED) === true) return;

  const held = event.beforeItemStack;
  if (held && IGNITERS.has(held.typeId)) {
    if (igniteEntity(target.dimension, target)) consumeIgniter(event.player, held.typeId);
    return;
  }
  if (!held && event.player.isSneaking) recover(target);
});

world.afterEvents.entityHitEntity.subscribe((event) => {
  const target = event.hitEntity;
  if (target.typeId !== FESTIVAL_FIREWORK || target.getDynamicProperty(IGNITED) === true) return;
  recover(target);
});

export function igniteEntity(dimension, entity) {
  if (!entity.isValid || entity.getDynamicProperty(IGNITED) === true) return false;
  entity.setDynamicProperty(IGNITED, true);
  dimension.playSound("fire.ignite", entity.location);
  startFirework(dimension, entity, {
    fuseTicks: 16,
    maxFlightTicks: 36,
    launchSpeed: 0.72,
    acceleration: 0.035,
    maxSpeed: 1.25,
    mouthLength: LENGTH,
    fuseParticle: FUSE_PARTICLE,
    trailParticle: TRAIL_PARTICLE,
    launchSound: { volume: 3, pitch: 1 },
    onBurst: (dim, at) => burst(dim, entity, at),
  });
  return true;
}

function recover(entity) {
  const dimension = entity.dimension;
  const at = { x: entity.location.x, y: entity.location.y, z: entity.location.z };
  entity.remove();
  dimension.spawnItem(new ItemStack(FESTIVAL_FIREWORK), at);
}

function burst(dimension, entity, at) {
  if (entity?.isValid) entity.remove();
  // JE: FIREWORK_ROCKET_LARGE_BLAST(4.0, 0.95~1.05) + FIREWORK_ROCKET_TWINKLE(3.0, 1.1)
  dimension.playSound("firework.large_blast", at, { volume: 4, pitch: 0.95 + Math.random() * 0.1 });
  dimension.playSound("firework.twinkle", at, { volume: 3, pitch: 1.1 });
  dimension.spawnParticle(BURST_PARTICLE, at);
  // 重响档：伤害上限 4.0，半径 3 格，击退 0.32、最低抬升 0.10
  burstAt(dimension, at, { radius: 3, maxDamage: 4, knockback: 0.32, minLift: 0.10 });
}

registerEntityChainTarget(FESTIVAL_FIREWORK, {
  ignite: (dimension, entity) => igniteEntity(dimension, entity),
  detonate: (dimension, entity) => {
    if (!entity.isValid) return;
    burst(dimension, entity, { x: entity.location.x, y: entity.location.y, z: entity.location.z });
  },
});
