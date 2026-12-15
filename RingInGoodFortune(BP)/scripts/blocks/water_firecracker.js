import {
  EquipmentSlot,
  GameMode,
  ItemStack,
  LocationInUnloadedChunkError,
  LocationOutOfWorldBoundariesError,
  Player,
  system,
  world,
} from "@minecraft/server";
import { notifyExplosion, registerChainTarget } from "./chain.js";
import { LIGHTER } from "../lib/lighter.js";

const WATER_FIRECRACKER = "ring_in_good_fortune:water_firecracker";
const BEHAVIOR = "ring_in_good_fortune:water_firecracker_behavior";
const WAXED = "ring_in_good_fortune:honeycomb_waterproof";
const LIT = "ring_in_good_fortune:lit";
const DEADLINE = "ring_in_good_fortune:fuse_deadline";
const OWNER = "ring_in_good_fortune:fuse_owner";
const EXPOSED = "ring_in_good_fortune:fuse_exposed";
const FUSE_TICKS = 100;
const BLAST_RADIUS = 3;
const MAX_DAMAGE = 3;
const WATER_EXTINGUISH_CHANCE = 0.7;
const IGNITERS = new Set([
  "minecraft:torch", "minecraft:soul_torch", "minecraft:flint_and_steel", "minecraft:fire_charge", LIGHTER,
]);
const AXES = new Set([
  "minecraft:wooden_axe", "minecraft:stone_axe", "minecraft:iron_axe",
  "minecraft:golden_axe", "minecraft:diamond_axe", "minecraft:netherite_axe", "minecraft:copper_axe",
]);
const pendingPlacements = new Map();

function blockAt(dimension, location) {
  try {
    return dimension.getBlock(location);
  } catch (error) {
    if (error instanceof LocationInUnloadedChunkError || error instanceof LocationOutOfWorldBoundariesError) {
      return undefined;
    }
    throw error;
  }
}

function water(block) {
  return block?.typeId === "minecraft:water" || block?.typeId === "minecraft:flowing_water";
}

function storageKey(dimension, location) {
  return "ring_in_good_fortune:water_cracker_" + dimension.id.replace(":", "_")
    + "_" + location.x + "_" + location.y + "_" + location.z;
}

// 保存物品上的全部动态属性，以及命名、说明和冒险模式限制。
// 截止时间使用世界保存的绝对 tick，回收、重放和重启都不会重新给五秒引信。
function capture(item) {
  return {
    properties: Object.fromEntries(item.getDynamicPropertyIds().map((id) => [id, item.getDynamicProperty(id)])),
    nameTag: item.nameTag,
    lore: item.getLore(),
    canDestroy: item.getCanDestroy(),
    canPlaceOn: item.getCanPlaceOn(),
    keepOnDeath: item.keepOnDeath,
    lockMode: item.lockMode,
  };
}

function restore(data) {
  const item = new ItemStack(WATER_FIRECRACKER);
  item.setDynamicProperties(data.properties);
  item.nameTag = data.nameTag;
  item.setLore(data.lore);
  item.setCanDestroy(data.canDestroy);
  item.setCanPlaceOn(data.canPlaceOn);
  item.keepOnDeath = data.keepOnDeath;
  if (data.lockMode !== undefined) item.lockMode = data.lockMode;
  return item;
}

function readData(block, permutation = block.permutation) {
  const saved = world.getDynamicProperty(storageKey(block.dimension, block.location));
  if (typeof saved === "string") return JSON.parse(saved);
  const data = capture(new ItemStack(WATER_FIRECRACKER));
  if (permutation.getState(WAXED)) data.properties[WAXED] = true;
  return data;
}

function saveData(block, data) {
  world.setDynamicProperty(storageKey(block.dimension, block.location), JSON.stringify(data));
  const permutation = block.permutation
    .withState(WAXED, data.properties[WAXED] === true)
    .withState(LIT, Number.isFinite(data.properties[DEADLINE]));
  block.setPermutation(permutation);
}

function center(block) {
  return { x: block.location.x + 0.5, y: block.location.y + 0.15, z: block.location.z + 0.5 };
}

function clearBlock(block) {
  world.setDynamicProperty(storageKey(block.dimension, block.location), undefined);
  block.setType(block.isWaterlogged ? "minecraft:water" : "minecraft:air");
}

function consumeHeld(player, slot, item, durability = false) {
  if (player.getGameMode() === GameMode.Creative) return;
  if (durability) {
    const component = item.getComponent("minecraft:durability");
    if (!component) return;
    const unbreaking = item.getComponent("minecraft:enchantable")?.getEnchantment("unbreaking")?.level ?? 0;
    if (Math.random() >= 1 / (unbreaking + 1)) return;
    component.damage += 1;
    slot.setItem(component.damage >= component.maxDurability ? undefined : item);
  } else if (item.amount > 1) {
    item.amount -= 1;
    slot.setItem(item);
  } else {
    slot.setItem(undefined);
  }
}

export function igniteAt(dimension, location, owner) {
  const block = blockAt(dimension, location);
  if (block?.typeId !== WATER_FIRECRACKER) return false;
  const data = readData(block);
  if (Number.isFinite(data.properties[DEADLINE])) return false;
  data.properties[DEADLINE] = world.getAbsoluteTime() + FUSE_TICKS;
  if (owner !== undefined) data.properties[OWNER] = owner;
  delete data.properties[EXPOSED];
  saveData(block, data);
  dimension.playSound("fire.ignite", center(block));
  return true;
}

export function detonateAt(dimension, location) {
  const block = blockAt(dimension, location);
  if (block?.typeId !== WATER_FIRECRACKER) return;
  const data = readData(block);
  const at = center(block);
  clearBlock(block);
  burst(dimension, at, data.properties[OWNER]);
}

// 只手工结算一次生物伤害，避免原生爆炸叠加或超过常规档的 3 点上限。
function burst(dimension, at, ownerId) {
  dimension.playSound("firework.blast", at, { volume: 1, pitch: 1.2 });
  dimension.spawnParticle("ring_in_good_fortune:water_firecracker_burst", at);
  const owner = ownerId ? world.getEntity(ownerId) : undefined;
  for (const target of dimension.getEntities({ location: at, maxDistance: BLAST_RADIUS })) {
    if (!target.isValid || !target.getComponent("minecraft:health")) continue;
    const position = target.location;
    const dx = position.x - at.x;
    const dy = position.y - at.y;
    const dz = position.z - at.z;
    const distance = Math.hypot(dx, dy, dz);
    const falloff = 1 - distance / BLAST_RADIUS;
    if (!(falloff > 0)) continue;
    const damageSource = { cause: "entityExplosion" };
    if (owner?.isValid) damageSource.damagingEntity = owner;
    target.applyDamage(MAX_DAMAGE * falloff, damageSource);
    if (!target.isValid) continue;
    const scale = distance > 0.0001 ? 0.32 * falloff / distance : 0;
    target.applyKnockback({ x: dx * scale, z: dz * scale }, Math.max(0.1 * falloff, dy * scale));
  }
  notifyExplosion(dimension, at);
}

// 仅在进入水接触状态时判定一次，避免逐 tick 掷骰把 70% 变成必然熄灭。
function updateExposure(data, wet, dimension, at) {
  const properties = data.properties;
  if (!Number.isFinite(properties[DEADLINE]) || properties[WAXED] === true) return false;
  const wasExposed = properties[EXPOSED] === true;
  if (wet === wasExposed) return false;
  if (wet && Math.random() < WATER_EXTINGUISH_CHANCE) {
    delete properties[DEADLINE];
    delete properties[OWNER];
    delete properties[EXPOSED];
    dimension.playSound("random.fizz", at, { volume: 0.5, pitch: 1.5 });
  } else {
    properties[EXPOSED] = wet;
  }
  return true;
}

function tickBlock(block) {
  if (block.permutation.getState(LIT) !== true) return;
  const data = readData(block);
  if (!Number.isFinite(data.properties[DEADLINE])) return;
  const at = center(block);
  const below = blockAt(block.dimension, { ...block.location, y: block.location.y - 1 });
  if (updateExposure(data, block.isWaterlogged || water(below), block.dimension, at)) saveData(block, data);
  const deadline = data.properties[DEADLINE];
  if (!Number.isFinite(deadline)) return;
  if (deadline <= world.getAbsoluteTime()) {
    detonateAt(block.dimension, block.location);
  } else if (world.getAbsoluteTime() % 10 === 0) {
    block.dimension.spawnParticle("ring_in_good_fortune:sparkler_star", { ...at, y: block.location.y + 0.4 });
  }
}

system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => {
  blockComponentRegistry.registerCustomComponent(BEHAVIOR, {
    beforeOnPlayerPlace(event) {
      const item = event.player?.getComponent("minecraft:inventory")?.container?.getItem(event.player.selectedSlotIndex);
      if (item?.typeId !== WATER_FIRECRACKER) return;
      const below = blockAt(event.block.dimension, { ...event.block.location, y: event.block.location.y - 1 });
      if (water(below) && below.permutation.getState("liquid_depth") !== 0) {
        event.cancel = true;
        return;
      }
      // beforeOnPlayerPlace 处于受限执行模式，getCanDestroy/getCanPlaceOn 会抛错；
      // 这里只读动态属性决定初始状态，完整捕获交给非受限的 onPlace
      const waxed = item.getDynamicProperty(WAXED) === true;
      const lit = Number.isFinite(item.getDynamicProperty(DEADLINE));
      event.permutationToPlace = event.permutationToPlace
        .withState(WAXED, waxed)
        .withState(LIT, lit);
      const key = storageKey(event.block.dimension, event.block.location);
      pendingPlacements.set(key, item);
      system.run(() => {
        if (pendingPlacements.get(key) === item) pendingPlacements.delete(key);
      });
    },
    onPlace({ block }) {
      const key = storageKey(block.dimension, block.location);
      const pending = pendingPlacements.get(key);
      pendingPlacements.delete(key);
      const data = pending ? capture(pending) : capture(new ItemStack(WATER_FIRECRACKER));
      saveData(block, data);
    },
    onBreak({ block, brokenBlockPermutation, entitySource }) {
      const data = readData(block, brokenBlockPermutation);
      world.setDynamicProperty(storageKey(block.dimension, block.location), undefined);
      if (entitySource instanceof Player && entitySource.getGameMode() === GameMode.Creative) return;
      block.dimension.spawnItem(restore(data), center(block));
    },
    onTick({ block }) {
      tickBlock(block);
    },
  });
});

world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  if (event.block.typeId !== WATER_FIRECRACKER) return;
  const held = event.itemStack;
  const recovering = !held && event.player.isSneaking;
  if (!recovering && !IGNITERS.has(held?.typeId) && held?.typeId !== "minecraft:honeycomb" && !AXES.has(held?.typeId)) return;
  event.cancel = true;
  if (!event.isFirstEvent) return;
  const player = event.player;
  const dimension = event.block.dimension;
  const location = { ...event.block.location };
  const slotIndex = player.selectedSlotIndex;
  system.run(() => {
    if (!player.isValid || player.getGameMode() === GameMode.Spectator) return;
    const block = blockAt(dimension, location);
    if (block?.typeId !== WATER_FIRECRACKER) return;
    const inventory = player.getComponent("minecraft:inventory")?.container;
    if (!inventory || player.selectedSlotIndex !== slotIndex) return;
    const slot = inventory.getSlot(slotIndex);
    const item = slot.getItem();
    if (item?.typeId !== held?.typeId) return;
    if (recovering) {
      if (!player.isSneaking) return;
      const recovered = restore(readData(block));
      if (player.getGameMode() !== GameMode.Creative) slot.setItem(recovered);
      clearBlock(block);
      return;
    }
    if (IGNITERS.has(item.typeId)) {
      if (igniteAt(dimension, location, player.id)) {
        if (item.typeId === "minecraft:flint_and_steel" || item.typeId === LIGHTER) consumeHeld(player, slot, item, true);
        if (item.typeId === "minecraft:fire_charge") consumeHeld(player, slot, item);
      }
      return;
    }
    const data = readData(block);
    const waxing = item.typeId === "minecraft:honeycomb";
    if ((data.properties[WAXED] === true) === waxing) return;
    if (waxing) data.properties[WAXED] = true;
    else delete data.properties[WAXED];
    delete data.properties[EXPOSED];
    saveData(block, data);
    consumeHeld(player, slot, item, !waxing);
    dimension.playSound(waxing ? "copper.wax.on" : "copper.wax.off", center(block));
  });
});

// 玩家挖掘由 onBreak 回收，支撑方块消失或爆炸破坏也走同一份带数据的掉落。
// 空手潜行回收和脚本爆响通过 setType 清除，setType 不触发 onBreak。
function tickItem(item, dimension, at) {
  if (item?.typeId !== WATER_FIRECRACKER || !Number.isFinite(item.getDynamicProperty(DEADLINE))) return undefined;
  const data = capture(item);
  const contact = blockAt(dimension, { x: Math.floor(at.x), y: Math.floor(at.y), z: Math.floor(at.z) });
  const changed = updateExposure(data, water(contact) || contact?.isWaterlogged === true, dimension, at);
  if (data.properties[DEADLINE] <= world.getAbsoluteTime()) return { explode: true, owner: data.properties[OWNER] };
  return changed ? { item: restore(data) } : undefined;
}

// 已回收的引信在玩家背包、副手和已加载的掉落物中继续计时。
// 遍历开始时固定掉落物快照，避免同 tick 再处理替换后生成的新实体。
system.runInterval(() => {
  const drops = ["overworld", "nether", "the_end"].flatMap((id) =>
    world.getDimension(id).getEntities({ type: "minecraft:item" }));
  for (const player of world.getAllPlayers()) {
    const inventory = player.getComponent("minecraft:inventory")?.container;
    if (inventory) {
      for (let index = 0; index < inventory.size; index++) {
        const item = inventory.getItem(index);
        const result = tickItem(item, player.dimension, player.location);
        if (!result) continue;
        inventory.setItem(index, result.item);
        if (result.explode) burst(player.dimension, player.location, result.owner);
      }
    }
    const equipment = player.getComponent("minecraft:equippable");
    const offhand = equipment?.getEquipment(EquipmentSlot.Offhand);
    const result = tickItem(offhand, player.dimension, player.location);
    if (result) {
      equipment.setEquipment(EquipmentSlot.Offhand, result.item);
      if (result.explode) burst(player.dimension, player.location, result.owner);
    }
  }
  for (const drop of drops) {
    if (!drop.isValid) continue;
    const item = drop.getComponent("minecraft:item")?.itemStack;
    const result = tickItem(item, drop.dimension, drop.location);
    if (!result) continue;
    const dimension = drop.dimension;
    const at = drop.location;
    if (result.item) {
      const replacement = dimension.spawnItem(result.item, at);
      replacement.clearVelocity();
      replacement.applyImpulse(drop.getVelocity());
    }
    drop.remove();
    if (result.explode) burst(dimension, at, result.owner);
  }
}, 1);

registerChainTarget(WATER_FIRECRACKER, { ignite: igniteAt, detonate: detonateAt });
