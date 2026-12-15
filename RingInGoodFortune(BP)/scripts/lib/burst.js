import { notifyExplosion } from "../blocks/chain.js";

// 伤害与击退共用同一份线性衰减：maxDamage * (1 - 距离 / radius)，对齐 Java FirecrackerExplosion
export function burstAt(dimension, center, { radius, maxDamage, knockback, minLift }) {
  for (const target of dimension.getEntities({ location: center, maxDistance: radius })) {
    if (!target.isValid || !target.getComponent("minecraft:health")) continue;

    const dx = target.location.x - center.x;
    const dy = target.location.y - center.y;
    const dz = target.location.z - center.z;
    const distance = Math.hypot(dx, dy, dz);
    const falloff = 1 - distance / radius;
    if (!(falloff > 0)) continue;

    target.applyDamage(maxDamage * falloff, { cause: "entityExplosion" });
    if (!target.isValid) continue;

    const scale = distance > 0.0001 ? knockback * falloff / distance : 0;
    target.applyKnockback({ x: dx * scale, z: dz * scale }, Math.max(minLift * falloff, dy * scale));
  }
  notifyExplosion(dimension, center);
}
