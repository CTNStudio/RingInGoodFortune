package io.github.ctnstudio.ringingoodfortune.mixin.entity;

import io.github.ctnstudio.ringingoodfortune.server.firecracker.FuseExposure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownPotion.class)
public abstract class SplashWaterFuseMixin {
    @Unique
    private boolean ringInGoodFortune$fusesSplashed;

    @Inject(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ThrownPotion;applyWater()V"))
    private void ringInGoodFortune$splashFuses(HitResult hit, CallbackInfo callback) {
        ThrownPotion bottle = (ThrownPotion) (Object) this;
        if (!ringInGoodFortune$fusesSplashed && bottle.level() instanceof ServerLevel level
                && bottle.getItem().is(Items.SPLASH_POTION)) {
            ringInGoodFortune$fusesSplashed = true;
            FuseExposure.splash(level, bottle, hit.getLocation());
        }
    }
}
