import { world } from "@minecraft/server";

const SNAP_CRACKER_PROJECTILE = "ring_in_good_fortune:thrown_snap_cracker";
// 摔炮在策划表里是最轻的一档，只推周围实体，不破坏地形
const POP_RADIUS = 1.0;

function popOnImpact(event) {
  // 命中后实体可能已被引擎回收，typeId 仍可读，所以不先判 isValid
  const projectile = event.projectile;
  if (!projectile || projectile.typeId !== SNAP_CRACKER_PROJECTILE) return;

  const location = event.location;
  event.dimension.createExplosion(location, POP_RADIUS, {
    breaksBlocks: false,
    causesFire: false,
  });

  if (projectile.isValid) {
    projectile.remove();
  }
}

world.afterEvents.projectileHitBlock.subscribe(popOnImpact);
world.afterEvents.projectileHitEntity.subscribe(popOnImpact);
