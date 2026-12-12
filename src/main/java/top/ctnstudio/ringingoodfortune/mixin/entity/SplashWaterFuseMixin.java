package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.server.firecracker.FuseExposure;

@Mixin(AbstractThrownPotion.class)
public abstract class SplashWaterFuseMixin {
	@Unique
	private boolean ringInGoodFortune$fusesSplashed;

	@Inject(method = "onHitAsWater", at = @At("HEAD"))
	private void ringInGoodFortune$splashFuses(ServerLevel level, CallbackInfo callback) {
		if (!ringInGoodFortune$fusesSplashed) {
			AbstractThrownPotion bottle = (AbstractThrownPotion) (Object) this;
			ringInGoodFortune$fusesSplashed = true;
			FuseExposure.splash(level, bottle, bottle.position());
		}
	}
}
