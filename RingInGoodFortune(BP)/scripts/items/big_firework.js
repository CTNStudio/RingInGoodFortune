import { ItemStack, world } from "@minecraft/server";
import { registerEntityChainTarget } from "../blocks/chain.js";
import { burstAt } from "../lib/burst.js";
import { startFirework } from "../lib/firework.js";
import { consumeIgniter, LIGHTER } from "../lib/lighter.js";
import { IGNITED, startFalling } from "../lib/prop_placement.js";

const BIG_FIREWORK = "ring_in_good_fortune:big_firework";
const FUSE_PARTICLE = "ring_in_good_fortune:sparkler_star";
const TRAIL_PARTICLE = "ring_in_good_fortune:firework_trail";
const BURST_PARTICLE = "ring_in_good_fortune:firework_burst";

// 筒身 10x15x10 模型单位，原点在筒底中心
const LENGTH = 15 / 16;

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
  if (entity.typeId !== BIG_FIREWORK || event.cause === "Loaded") return;
  startFalling(entity.dimension, entity);
});

world.afterEvents.playerInteractWithEntity.subscribe((event) => {
  const target = event.target;
  if (target.typeId !== BIG_FIREWORK) return;

  const held = event.beforeItemStack;
  const player = event.player;
  const rideable = target.getComponent("minecraft:rideable");

  // 点燃后才有 rideable 组件组；手持物品时引擎可能顺手把玩家带上，先弹下来
  if (held && rideable?.getRiders().some((rider) => rider.id === player.id)) {
    rideable.ejectRider(player);
  }

  if (target.getDynamicProperty(IGNITED) === true) {
    if (held) return;
    rideable?.addRider(player);
    return;
  }

  if (held && IGNITERS.has(held.typeId)) {
    if (igniteEntity(target.dimension, target)) consumeIgniter(player, held.typeId);
  }
});

world.afterEvents.entityHitEntity.subscribe((event) => {
  const target = event.hitEntity;
  if (target.typeId !== BIG_FIREWORK || target.getDynamicProperty(IGNITED) === true) return;
  recover(target);
});

export function igniteEntity(dimension, entity) {
  if (!entity.isValid || entity.getDynamicProperty(IGNITED) === true) return false;
  entity.setDynamicProperty(IGNITED, true);
  // 点燃后才加上可骑乘组件组，未点燃时右键不会被引擎自动带上
  entity.triggerEvent("ring_in_good_fortune:ignite");
  dimension.playSound("fire.ignite", entity.location);
  startFirework(dimension, entity, {
    fuseTicks: 20,
    maxFlightTicks: 45,
    launchSpeed: 0.85,
    acceleration: 0.03,
    maxSpeed: 1.45,
    mouthLength: LENGTH,
    fuseParticle: FUSE_PARTICLE,
    trailParticle: TRAIL_PARTICLE,
    launchSound: { volume: 3.5, pitch: 0.85 },
    onBurst: (dim, at) => burst(dim, entity, at),
  });
  return true;
}

function recover(entity) {
  const dimension = entity.dimension;
  const at = { x: entity.location.x, y: entity.location.y, z: entity.location.z };
  entity.remove();
  dimension.spawnItem(new ItemStack(BIG_FIREWORK), at);
}

function burst(dimension, entity, at) {
  if (entity?.isValid) {
    entity.getComponent("minecraft:rideable")?.ejectRiders();
    entity.remove();
  }
  // JE: FIREWORK_ROCKET_LARGE_BLAST(5.0, 0.9) + FIREWORK_ROCKET_TWINKLE(4.0, 1.0)
  dimension.playSound("firework.large_blast", at, { volume: 5, pitch: 0.9 });
  dimension.playSound("firework.twinkle", at, { volume: 4, pitch: 1.0 });
  dimension.spawnParticle(BURST_PARTICLE, at);
  // 顶点档：伤害上限 5.0，半径 3 格，击退 0.32、最低抬升 0.10
  burstAt(dimension, at, { radius: 3, maxDamage: 5, knockback: 0.32, minLift: 0.10 });
}

registerEntityChainTarget(BIG_FIREWORK, {
  ignite: (dimension, entity) => igniteEntity(dimension, entity),
  detonate: (dimension, entity) => {
    if (!entity.isValid) return;
    burst(dimension, entity, { x: entity.location.x, y: entity.location.y, z: entity.location.z });
  },
});
