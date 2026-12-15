package top.ctnstudio.ringingoodfortune.mixin.client;

import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleOptions;
import top.ctnstudio.ringingoodfortune.registry.RGFDataComponents;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.api.firework.FireworkProgram;
import top.ctnstudio.ringingoodfortune.client.firework.BloomEffects;
import top.ctnstudio.ringingoodfortune.common.firework.ShowItems;

@Mixin(FireworkRocketEntity.class)
public abstract class ShowBloomMixin {
	@Redirect(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void ringInGoodFortune$launchTrail(Level level, ParticleOptions particle, double east, double height, double south,
	                                            double speedX, double speedY, double speedZ) {
		var stack = ((FireworkRocketEntity)(Object)this).getItem();
		if (!stack.has(RGFDataComponents.TUBE_LAUNCH.get())) {
			level.addParticle(particle, east, height, south, speedX, speedY, speedZ);
		}
	}

	@Inject(method = "handleEntityEvent", at = @At("HEAD"), cancellable = true)
	private void ringInGoodFortune$bloom(byte event, CallbackInfo callback) {
		if (event != 17) return;
		FireworkRocketEntity rocket = (FireworkRocketEntity)(Object)this;
		var program = FireworkProgram.decode(ShowItems.data(rocket.getItem()));
		if (program == null || program.shot(0).usesVanillaBloom()) return;
		BloomEffects.start(rocket, rocket.getItem(), program.shot(0));
		callback.cancel();
	}
}
