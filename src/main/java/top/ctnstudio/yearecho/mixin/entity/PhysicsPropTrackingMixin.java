package top.ctnstudio.yearecho.mixin.entity;

import top.ctnstudio.yearecho.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.yearecho.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.yearecho.events.BasinHeadLandingEvents;
import top.ctnstudio.yearecho.events.SnapCrackerTickEvents;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLookup.class)
public abstract class PhysicsPropTrackingMixin {
	@Inject(method = "add", at = @At("TAIL"))
	private void yearEcho$trackProp(EntityAccess entity, CallbackInfo callback) {
		if (!(entity instanceof PhysicsPropEntity) && !(entity instanceof ThrownSnapCracker)) {
			return;
		}
		EntityLookup<?> lookup = (EntityLookup<?>) (Object) this;
		if (lookup.getEntity(entity.getUUID()) != entity || lookup.getEntity(entity.getId()) != entity) {
			return;
		}
		if (entity instanceof PhysicsPropEntity prop) {
			BasinHeadLandingEvents.trackProp(prop);
		}
		if (entity instanceof ThrownSnapCracker snap) {
			SnapCrackerTickEvents.entityJoined(snap.level(), snap);
		}
	}

	@Inject(method = "remove", at = @At("HEAD"))
	private void yearEcho$untrackProp(EntityAccess entity, CallbackInfo callback) {
		if (entity instanceof PhysicsPropEntity prop) {
			BasinHeadLandingEvents.untrackProp(prop);
		}
		if (entity instanceof ThrownSnapCracker snap) {
			SnapCrackerTickEvents.entityLeft(snap.level(), snap);
		}
	}
}
