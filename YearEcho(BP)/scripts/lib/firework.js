import { system } from "@minecraft/server";
import { solidBlockAt } from "./prop_placement.js";

// 引信倒计时 → 沿筒轴竖直加速升空 → 碰撞或飞满时限后绽放
export function startFirework(dimension, entity, config) {
  const {
    fuseTicks,
    maxFlightTicks,
    launchSpeed,
    acceleration,
    maxSpeed,
    mouthLength,
    fuseParticle,
    trailParticle,
    launchSound,
    onBurst,
  } = config;

  let fuse = fuseTicks;
  let flight = 0;
  let speed = launchSpeed;
  let position = { x: entity.location.x, y: entity.location.y, z: entity.location.z };

  const runId = system.runInterval(() => {
    if (!entity.isValid) {
      system.clearRun(runId);
      return;
    }

    if (fuse > 0) {
      fuse -= 1;
      dimension.spawnParticle(fuseParticle, { x: position.x, y: position.y + mouthLength, z: position.z });
      if (fuse === 0) dimension.playSound("firework.launch", position, launchSound);
      return;
    }

    speed = Math.min(speed + acceleration, maxSpeed);
    const next = { x: position.x, y: position.y + speed, z: position.z };
    flight += 1;
    if (flight >= maxFlightTicks) {
      system.clearRun(runId);
      onBurst(dimension, next);
      return;
    }
    if (solidBlockAt(dimension, next.x, next.y, next.z)) {
      system.clearRun(runId);
      onBurst(dimension, position);
      return;
    }
    entity.teleport(next, { keepVelocity: false });
    position = next;
    dimension.spawnParticle(trailParticle, next);
  }, 1);
  return runId;
}
