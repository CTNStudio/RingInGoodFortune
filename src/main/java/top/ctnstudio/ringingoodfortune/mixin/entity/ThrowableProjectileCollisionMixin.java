package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.ringingoodfortune.util.collision.SnapCrackerHitSelection;

import java.util.function.Predicate;

@Mixin(ThrowableProjectile.class)
public abstract class ThrowableProjectileCollisionMixin {
	@Redirect(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"))
	private HitResult ringInGoodFortune$selectSnapCrackerHit(Entity projectile, Predicate<Entity> filter) {
		if (projectile instanceof ThrownSnapCracker) {
			return SnapCrackerHitSelection.find(projectile, filter);
		}
		return ProjectileUtil.getHitResultOnMoveVector(projectile, filter);
	}
}
