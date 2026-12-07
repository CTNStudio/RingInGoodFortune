package io.github.ctnstudio.ringingoodfortune.mixin.container;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import io.github.ctnstudio.ringingoodfortune.server.firecracker.FirecrackerScheduler;

@Mixin(HopperBlockEntity.class)
public abstract class FirecrackerHopperMixin {
    @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private void ringInGoodFortune$trackSlotChange(int slot, ItemStack stack, CallbackInfo callback) {
        HopperBlockEntity hopper = (HopperBlockEntity) (Object) this;
        if (hopper.getLevel() instanceof ServerLevel level && level.getServer().isSameThread()) {
            FirecrackerScheduler.containerChanged(level, hopper.getBlockPos(), hopper);
        }
    }
}
