package top.ctnstudio.ringingoodfortune.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import top.ctnstudio.ringingoodfortune.common.entity.firecracker.FlyingBasinEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public abstract class ProjectileUtilBasinCollisionMixin {
	@WrapMethod(method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;")
	private static @Nullable EntityHitResult ringInGoodFortune$pickBasin(
			Entity except,
			Vec3 from, Vec3 _to,
			AABB box,
			Predicate<Entity> matching,
			double maxValue,
			Operation<EntityHitResult> original) {
		EntityHitResult hit = original.call(except, from, _to, box,
				matching.and(target -> !(target instanceof FlyingBasinEntity)), maxValue);
		return ringInGoodFortune$nearestBasin(except.level(), except, from, _to, box,
				matching.and(target -> !target.isPassengerOfSameVehicle(except)), maxValue, hit);
	}

	@WrapMethod(method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/EntityHitResult;")
	private static @Nullable EntityHitResult ringInGoodFortune$raycastBasin(
			Level level,
			Projectile source,
			Vec3 from, Vec3 _to,
			AABB targetSearchArea,
			Predicate<Entity> matching,
			Operation<EntityHitResult> original) {
		EntityHitResult hit = original.call(level, source, from, _to, targetSearchArea,
				matching.and(target -> !(target instanceof FlyingBasinEntity)));
		return ringInGoodFortune$nearestBasin(level, source, from, _to, targetSearchArea, matching, from.distanceToSqr(_to), hit);
	}

	@WrapMethod(method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;")
	private static @Nullable EntityHitResult ringInGoodFortune$raycastBasinWithMargin(
			Level level,
			Entity source,
			Vec3 from, Vec3 _to,
			AABB targetSearchArea,
			Predicate<Entity> matching,
			float entityMargin,
			Operation<EntityHitResult> original) {
		EntityHitResult hit = original.call(level, source, from, _to, targetSearchArea,
				matching.and(target -> !(target instanceof FlyingBasinEntity)), entityMargin);
		return ringInGoodFortune$nearestBasin(level, source, from, _to, targetSearchArea, matching, from.distanceToSqr(_to), hit);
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
