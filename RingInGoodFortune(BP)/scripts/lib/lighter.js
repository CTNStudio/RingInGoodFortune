import { GameMode } from "@minecraft/server";

export const LIGHTER = "ring_in_good_fortune:lighter";

function selectedSlot(player) {
  const inventory = player.getComponent("minecraft:inventory")?.container;
  if (!inventory) return undefined;
  return inventory.getSlot(player.selectedSlotIndex);
}

function consumeDurability(player, typeId) {
  if (player.getGameMode() === GameMode.Creative) return;
  const slot = selectedSlot(player);
  const item = slot?.getItem();
  if (item?.typeId !== typeId) return;
  const durability = item.getComponent("minecraft:durability");
  if (!durability) return;
  durability.damage += 1;
  slot.setItem(durability.damage >= durability.maxDurability ? undefined : item);
}

function consumeOne(player, typeId) {
  if (player.getGameMode() === GameMode.Creative) return;
  const slot = selectedSlot(player);
  const item = slot?.getItem();
  if (item?.typeId !== typeId) return;
  if (item.amount > 1) {
    item.amount -= 1;
    slot.setItem(item);
  } else {
    slot.setItem(undefined);
  }
}

export function consumeLighter(player) {
  consumeDurability(player, LIGHTER);
}

// 点着后扣点火物：打火机/打火石掉 1 点耐久，火焰弹消耗 1 个；火把不消耗
export function consumeIgniter(player, typeId) {
  if (typeId === LIGHTER || typeId === "minecraft:flint_and_steel") {
    consumeDurability(player, typeId);
  } else if (typeId === "minecraft:fire_charge") {
    consumeOne(player, typeId);
  }
}
