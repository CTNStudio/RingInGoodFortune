package top.ctnstudio.yearecho.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.yearecho.events.EntityMotionEvents;
import top.ctnstudio.yearecho.events.FirecrackerWorldEvents;
import top.ctnstudio.yearecho.events.client.FirecrackerClientEvents;

import java.util.function.Consumer;

@Mixin(Level.class)
public abstract class EntityTickMixin {
	@Inject(method = "guardEntityTick", at = @At("HEAD"))
	private void yearEcho$before(Consumer<Entity> tick, Entity entity, CallbackInfo callback) {
		EntityMotionEvents.beforeEntityTick(entity);
	}

	@Inject(method = "guardEntityTick", at = @At("RETURN"))
	private void yearEcho$after(Consumer<Entity> tick, Entity entity, CallbackInfo callback) {
		FirecrackerWorldEvents.itemTicked(entity);
		if (entity.level().isClientSide) FirecrackerClientEvents.entityTick(entity);
	}
}
