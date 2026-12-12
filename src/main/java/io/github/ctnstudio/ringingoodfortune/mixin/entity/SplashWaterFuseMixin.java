package io.github.ctnstudio.ringingoodfortune.mixin.entity;

import io.github.ctnstudio.ringingoodfortune.server.firecracker.FuseExposure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractThrownPotion.class)
public abstract class SplashWaterFuseMixin {
	@Unique
	private boolean ringInGoodFortune$fusesSplashed;

	@Inject(method = "onHitAsWater", at = @At("HEAD"))
	private void ringInGoodFortune$splashFuses(ServerLevel level, CallbackInfo callback) {
		AbstractThrownPotion bottle = (AbstractThrownPotion) (Object) this;
		if (!ringInGoodFortune$fusesSplashed
				&& bottle.getItem().is(Items.SPLASH_POTION)) {
			ringInGoodFortune$fusesSplashed = true;
			FuseExposure.splash(level, bottle, bottle.position());
		}
	}
}
