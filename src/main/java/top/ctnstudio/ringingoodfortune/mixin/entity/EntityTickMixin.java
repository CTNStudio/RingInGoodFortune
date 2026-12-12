package top.ctnstudio.ringingoodfortune.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.events.EntityMotionEvents;
import top.ctnstudio.ringingoodfortune.events.FirecrackerWorldEvents;
import top.ctnstudio.ringingoodfortune.events.client.FirecrackerClientEvents;

import java.util.function.Consumer;

@Mixin(Level.class)
public abstract class EntityTickMixin {
	@Inject(method = "guardEntityTick", at = @At("HEAD"))
	private void ringInGoodFortune$before(Consumer<Entity> tick, Entity entity, CallbackInfo callback) {
		EntityMotionEvents.beforeEntityTick(entity);
	}

	@Inject(method = "guardEntityTick", at = @At("RETURN"))
	private void ringInGoodFortune$after(Consumer<Entity> tick, Entity entity, CallbackInfo callback) {
		FirecrackerWorldEvents.itemTicked(entity);
		if (entity.level().isClientSide) FirecrackerClientEvents.entityTick(entity);
	}
}
