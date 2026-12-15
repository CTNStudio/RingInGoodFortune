import { ItemStack, system, world } from "@minecraft/server";
import { registerEntityChainTarget } from "../blocks/chain.js";
import { burstAt } from "../lib/burst.js";
import { consumeIgniter, LIGHTER } from "../lib/lighter.js";
import { IGNITED, startFalling } from "../lib/prop_placement.js";

const FIRECRACKER_STRING = "ring_in_good_fortune:firecracker_string";
const BURST_PARTICLE = "ring_in_good_fortune:firecracker_string_burst";

// 8 响从下到上依次响，间隔 3 tick；高度对应模型里每颗鞭炮的位置（单位 1/16 格）
const POP_HEIGHTS = [2, 4, 6, 8, 10, 12, 13, 14];
const POP_INTERVAL_TICKS = 3;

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
  if (entity.typeId !== FIRECRACKER_STRING || event.cause === "Loaded") return;
  startFalling(entity.dimension, entity);
});

world.afterEvents.playerInteractWithEntity.subscribe((event) => {
  const target = event.target;
  if (target.typeId !== FIRECRACKER_STRING) return;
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
  if (target.typeId !== FIRECRACKER_STRING || target.getDynamicProperty(IGNITED) === true) return;
  recover(target);
});

export function igniteEntity(dimension, entity) {
  if (!entity.isValid || entity.getDynamicProperty(IGNITED) === true) return false;
  entity.setDynamicProperty(IGNITED, true);
  dimension.playSound("fire.ignite", entity.location);
  burn(dimension, entity);
  return true;
}

function burn(dimension, entity) {
  const origin = { x: entity.location.x, y: entity.location.y, z: entity.location.z };
  let popped = 0;
  let runId;

  const pop = () => {
    if (!entity.isValid) {
      if (runId !== undefined) system.clearRun(runId);
      return;
    }
    const finale = popped === POP_HEIGHTS.length - 1;
    const at = {
      x: origin.x + (Math.random() - 0.5) * 0.24,
      y: origin.y + POP_HEIGHTS[popped] / 16,
      z: origin.z + (Math.random() - 0.5) * 0.24,
    };
    popped += 1;

    // JE: FIREWORK_ROCKET_BLAST，末响更响并叠一声 TWINKLE
    dimension.playSound("firework.blast", at, {
      volume: finale ? 1.65 : 1.15,
      pitch: finale ? 1.05 : 1.35 + Math.random() * 0.35,
    });
    if (finale) dimension.playSound("firework.twinkle", at, { volume: 0.9, pitch: 1.35 });
    dimension.spawnParticle(BURST_PARTICLE, at);

    // 挂鞭每响走微响档：半径 2.5、伤害上限 0.5、击退 0.14、最低抬升 0.04
    burstAt(dimension, at, { radius: 2.5, maxDamage: 0.5, knockback: 0.14, minLift: 0.04 });

    if (finale) {
      entity.remove();
      system.clearRun(runId);
    }
  };

  pop();
  runId = system.runInterval(pop, POP_INTERVAL_TICKS);
}

function recover(entity) {
  const dimension = entity.dimension;
  const at = { x: entity.location.x, y: entity.location.y, z: entity.location.z };
  entity.remove();
  dimension.spawnItem(new ItemStack(FIRECRACKER_STRING), at);
}

registerEntityChainTarget(FIRECRACKER_STRING, {
  ignite: (dimension, entity) => igniteEntity(dimension, entity),
  detonate: (dimension, entity) => igniteEntity(dimension, entity),
});
