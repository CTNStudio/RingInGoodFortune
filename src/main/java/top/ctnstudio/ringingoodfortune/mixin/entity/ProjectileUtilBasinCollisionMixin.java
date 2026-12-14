package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

import java.util.List;
import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public abstract class ProjectileUtilBasinCollisionMixin {
	private static final String PICK = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;";
	private static final String RAYCAST = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;";

	@Inject(method = PICK, at = @At("RETURN"), cancellable = true)
	private static void ringInGoodFortune$pickBasin(
			Entity source,
			Vec3 start, Vec3 end,
			AABB search,
			Predicate<Entity> filter,
			double maxDistanceSqr,
			CallbackInfoReturnable<EntityHitResult> result) {
		result.setReturnValue(ringInGoodFortune$nearestBasin(source.level(), source, start, end, search,
				filter.and(target -> !target.isPassengerOfSameVehicle(source)), maxDistanceSqr, result.getReturnValue()));
	}

	@Inject(method = RAYCAST, at = @At("RETURN"), cancellable = true)
	private static void ringInGoodFortune$raycastBasinWithMargin(
			Level level,
			Entity source,
			Vec3 start, Vec3 end,
			AABB search,
			Predicate<Entity> filter,
			float margin,
			CallbackInfoReturnable<EntityHitResult> result) {
		result.setReturnValue(ringInGoodFortune$nearestBasin(level, source, start, end, search, filter, start.distanceToSqr(end), result.getReturnValue()));
	}

	@Redirect(method = {PICK, RAYCAST}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"))
	private static List<Entity> ringInGoodFortune$ordinaryTargets(Level level, Entity source, AABB area, Predicate<Entity> filter) {
		return level.getEntities(source, area, target -> !(target instanceof FlyingBasinEntity) && filter.test(target));
	}

	@Unique
	private static @Nullable EntityHitResult ringInGoodFortune$nearestBasin(
			Level level,
			Entity source,
			Vec3 start, Vec3 end,
			AABB search,
			Predicate<Entity> filter,
			double maxDistanceSqr,
			@Nullable EntityHitResult closest) {
		double closestDistance = closest == null ? maxDistanceSqr : start.distanceToSqr(closest.getLocation());
		for (Entity basin : level.getEntities(source, search,
				target -> target instanceof FlyingBasinEntity && filter.test(target))) {
			var contact = EntityContactBoxes.clip(basin, start, end).orElse(null);
			if (contact == null) {
				continue;
			}
			double distance = start.distanceToSqr(contact.position());
			if (distance <= closestDistance) {
				closest = new EntityHitResult(basin, contact.position());
				closestDistance = distance;
			}
		}
		return closest;
	}
}
