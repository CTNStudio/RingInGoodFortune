import { world } from "@minecraft/server";

const SNAP_CRACKER_PROJECTILE = "ring_in_good_fortune:thrown_snap_cracker";
const BURST_PARTICLE = "ring_in_good_fortune:snap_cracker_burst";
const POP_SOUND = "firework.blast";
// 摔炮是轻蹦档：只推一下周围实体，不产生爆炸、不伤方块
const KNOCKBACK_RADIUS = 1.5;
const KNOCKBACK_HORIZONTAL = 0.35;
const KNOCKBACK_VERTICAL = 0.2;

function popOnImpact(event) {
  // 命中后实体可能已被引擎回收，typeId 仍可读，所以不先判 isValid
  const projectile = event.projectile;
  if (!projectile || projectile.typeId !== SNAP_CRACKER_PROJECTILE) return;

  const { x, y, z } = event.location;
  const dimension = event.dimension;

  dimension.playSound(POP_SOUND, { x, y, z });
  dimension.spawnParticle(BURST_PARTICLE, { x, y, z });

  // 2.x 的 applyKnockback 只收 (VectorXZ, 竖直强度)，旧的四参数写法会直接抛错
  for (const target of dimension.getEntities({ location: { x, y, z }, maxDistance: KNOCKBACK_RADIUS })) {
    if (!target.isValid || target.typeId === SNAP_CRACKER_PROJECTILE) continue;

    const dx = target.x - x;
    const dz = target.z - z;
    const distance = Math.hypot(dx, dz);
    // 同一个方块上时 distance 为 0，实体已被回收时坐标为 NaN，两种情况都不推
    if (!(distance >= 0.01)) continue;

    target.applyKnockback(
      {
        x: (dx / distance) * KNOCKBACK_HORIZONTAL,
        z: (dz / distance) * KNOCKBACK_HORIZONTAL,
      },
      KNOCKBACK_VERTICAL
    );
  }

  if (projectile.isValid) {
    projectile.remove();
  }
}

world.afterEvents.projectileHitBlock.subscribe(popOnImpact);
world.afterEvents.projectileHitEntity.subscribe(popOnImpact);
