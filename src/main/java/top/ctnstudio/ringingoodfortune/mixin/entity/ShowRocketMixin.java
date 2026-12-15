package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.api.firework.FireworkProgram;
import top.ctnstudio.ringingoodfortune.common.firework.ShowItems;

@Mixin(FireworkRocketEntity.class)
public abstract class ShowRocketMixin {
	@Shadow private int life;
	@Shadow private int lifetime;
	@Shadow private boolean isAttachedToEntity() { throw new AssertionError(); }
	@Unique private FireworkProgram ringInGoodFortune$program;
	@Unique private boolean ringInGoodFortune$checked;

	@Inject(method = "tick", at = @At("HEAD"))
	private void ringInGoodFortune$flight(CallbackInfo callback) {
		FireworkRocketEntity rocket = (FireworkRocketEntity)(Object)this;
		if (!ringInGoodFortune$checked) {
			ringInGoodFortune$program = FireworkProgram.decode(ShowItems.data(rocket.getItem()));
			ringInGoodFortune$checked = true;
		}
		if (ringInGoodFortune$program == null || isAttachedToEntity()) return;
		var shot = ringInGoodFortune$program.shot(0);
		if (life == 0) {
			lifetime = 10 * (shot.flight() + 1) + ringInGoodFortune$program.fuse() - 1;
			Vec3 initial = rocket.getDeltaMovement();
			if (!rocket.isShotAtAngle()) initial = new Vec3(0.0, 1.0, 0.0);
			rocket.setDeltaMovement(initial.normalize().scale(shot.speed() / 10.0));
		}
		if (shot.trigger() == FireworkProgram.Trigger.APEX) {
			Vec3 movement = rocket.getDeltaMovement();
			if (life > 0 && movement.y <= 0.0) lifetime = life;
			else {
				lifetime = 120;
				rocket.setDeltaMovement(movement.add(0.0, -0.05, 0.0));
			}
		} else if (shot.trigger() == FireworkProgram.Trigger.IMPACT) {
			lifetime = 120;
			if (life > 0) rocket.setDeltaMovement(rocket.getDeltaMovement().add(0.0, -0.04, 0.0));
		}
		if (!rocket.isShotAtAngle()) {
			Vec3 movement = rocket.getDeltaMovement();
			rocket.setDeltaMovement(movement.x / 1.15, movement.y - 0.04, movement.z / 1.15);
		}
	}

	@Inject(method = {"onHitBlock", "onHitEntity"}, at = @At("HEAD"), cancellable = true)
	private void ringInGoodFortune$trigger(CallbackInfo callback) {
		if (ringInGoodFortune$program != null && !isAttachedToEntity()
				&& ringInGoodFortune$program.shot(0).trigger() != FireworkProgram.Trigger.IMPACT) callback.cancel();
	}
}
