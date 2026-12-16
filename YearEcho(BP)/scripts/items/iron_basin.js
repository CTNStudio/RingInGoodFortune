import { GameMode, ItemStack, world } from "@minecraft/server";

world.afterEvents.entityHitEntity.subscribe(({ damagingEntity, hitEntity }) => {
  if (!hitEntity.isValid || hitEntity.typeId !== "yearecho:flying_basin") return;
  if (damagingEntity.typeId !== "minecraft:player") return;

  if (damagingEntity.isSneaking) {
    const { dimension, location } = hitEntity;
    hitEntity.remove();
    if (damagingEntity.getGameMode() !== GameMode.Creative) {
      dimension.spawnItem(new ItemStack("yearecho:iron_basin"), location);
    }
    return;
  }

  const direction = damagingEntity.getViewDirection();
  hitEntity.applyImpulse({ x: direction.x * 0.55, y: Math.max(0.12, direction.y * 0.55), z: direction.z * 0.55 });
});
