import { ItemStack, system, world } from "@minecraft/server";

const SPARKLER = "ring_in_good_fortune:sparkler";
const SPARKLER_LIT = "ring_in_good_fortune:sparkler_lit";
const BURN_PARTICLE = "ring_in_good_fortune:sparkler_star";

// Java 分支 SparklerItem.BURN_DURATION，15 秒
const BURN_TICKS = 300;
const PARTICLE_INTERVAL = 2;

// 手端近似位置：从眼睛出发沿视线前移，再向持械手一侧偏一点
const HAND_FORWARD = 0.45;
const HAND_RIGHT = 0.3;
const HAND_DROP = 0.3;

// 基岩版在 26.70 之前没有副手，无法照搬 Java 的"另一只手拿点火物"，
// 这里退化为手持仙女棒直接右键点燃
world.afterEvents.itemUse.subscribe((event) => {
  if (event.itemStack.typeId !== SPARKLER) return;
  lightUp(event.source);
});

function lightUp(player) {
  const container = player.getComponent("minecraft:inventory").container;
  const slot = player.selectedSlotIndex;
  container.setItem(slot, new ItemStack(SPARKLER_LIT, 1));
  player.dimension.playSound("fire.ignite", player.location);

  let endId;
  const burnId = system.runInterval(() => {
    // 换手、切槽、丢弃或烧完都让粒子停下
    const stillHolding = container.getItem(slot)?.typeId === SPARKLER_LIT
      && player.selectedSlotIndex === slot;
    if (!stillHolding) {
      system.clearRun(burnId);
      system.clearRun(endId);
      return;
    }
    player.dimension.spawnParticle(BURN_PARTICLE, handPosition(player));
  }, PARTICLE_INTERVAL);

  endId = system.runTimeout(() => {
    system.clearRun(burnId);
    if (container.getItem(slot)?.typeId === SPARKLER_LIT) {
      container.setItem(slot, undefined);
    }
  }, BURN_TICKS);
}

function handPosition(player) {
  const eye = player.getHeadLocation();
  const dir = player.getViewDirection();
  const horizontal = Math.hypot(dir.x, dir.z) || 1;
  // 视线水平右向量 (-z, 0, x)
  const rightX = -dir.z / horizontal;
  const rightZ = dir.x / horizontal;

  return {
    x: eye.x + dir.x * HAND_FORWARD + rightX * HAND_RIGHT,
    y: eye.y + dir.y * HAND_FORWARD - HAND_DROP,
    z: eye.z + dir.z * HAND_FORWARD + rightZ * HAND_RIGHT,
  };
}
