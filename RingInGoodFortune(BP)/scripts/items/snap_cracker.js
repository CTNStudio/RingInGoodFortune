import { world } from "@minecraft/server";

const SNAP_CRACKER_PROJECTILE = "ring_in_good_fortune:thrown_snap_cracker";
const BURST_PARTICLE = "ring_in_good_fortune:snap_cracker_burst";
const POP_SOUND = "firework.blast";

// 以下数值对齐 Java 分支 ThrownSnapCracker#detonate 与 FirecrackerExplosion 的摔炮参数
const BLAST_RADIUS = 2.5;
const KNOCKBACK_STRENGTH = 0.28;
const MIN_IMPULSE_DISTANCE = 0.25;
const MIN_VERTICAL_FALLOFF = 0.08;
const POP_SOUND_VOLUME = 0.85;
const POP_SOUND_PITCH = 2.1;
const DAMAGE_LIGHT = 1.0;

function popOnImpact(event) {
  // 命中后实体可能已被引擎回收，typeId 仍可读，所以不先判 isValid
  const projectile = event.projectile;
  if (!projectile || projectile.typeId !== SNAP_CRACKER_PROJECTILE) return;

  const { x, y, z } = event.location;
  const dimension = event.dimension;
  // 直接命中的实体由实体定义里的 impact_damage 结算，这里只补溅射伤害
  const directHitId = event.entityHit?.id;

  dimension.playSound(POP_SOUND, { x, y, z }, { volume: POP_SOUND_VOLUME, pitch: POP_SOUND_PITCH });
  dimension.spawnParticle(BURST_PARTICLE, { x, y, z });

  // 2.x 的 applyKnockback 只收 (VectorXZ, 竖直强度)，旧的四参数写法会直接抛错
  for (const target of dimension.getEntities({ location: { x, y, z }, maxDistance: BLAST_RADIUS })) {
    if (!target.isValid || target.typeId === SNAP_CRACKER_PROJECTILE) continue;
    // Java 侧只处理 LivingEntity，物品、掉落物、投掷物都不受影响
    if (!target.getComponent("minecraft:health")) continue;

    const dx = target.x - x;
    const dy = target.y - y;
    const dz = target.z - z;
    const distance = Math.hypot(dx, dy, dz);
    // 坐标为 NaN（实体已被回收）或完全重合时没有可用方向
    if (!(distance >= 0.001)) continue;

    const clamped = Math.max(distance, MIN_IMPULSE_DISTANCE);
    const falloff = 1 - Math.min(clamped / BLAST_RADIUS, 1);
    const scale = (KNOCKBACK_STRENGTH * falloff) / clamped;

    // 伤害与推力共用同一个线性衰减，轻响档 1.0
    if (target.id !== directHitId) {
      target.applyDamage(DAMAGE_LIGHT * falloff, { cause: "entityExplosion" });
    }
    target.applyKnockback(
      { x: dx * scale, z: dz * scale },
      Math.max(dy * scale, MIN_VERTICAL_FALLOFF * falloff)
    );
  }

  if (projectile.isValid) {
    projectile.remove();
  }
}

world.afterEvents.projectileHitBlock.subscribe(popOnImpact);
world.afterEvents.projectileHitEntity.subscribe(popOnImpact);
