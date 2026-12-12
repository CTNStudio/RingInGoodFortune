package top.ctnstudio.ringingoodfortune.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.ringingoodfortune.util.collision.SnapCrackerHitSelection;

import java.util.function.Predicate;

@Mixin(ThrowableProjectile.class)
public abstract class ThrowableProjectileCollisionMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getHitResultOnMoveVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"))
	private HitResult ringInGoodFortune$selectSnapCrackerHit(
			Entity source,
			Predicate<Entity> matching,
			Operation<HitResult> original) {
		if (source instanceof ThrownSnapCracker) {
			return SnapCrackerHitSelection.find(source, matching);
		}
		return original.call(source, matching);
	}
}
