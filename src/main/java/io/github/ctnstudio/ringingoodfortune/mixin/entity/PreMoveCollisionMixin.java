package io.github.ctnstudio.ringingoodfortune.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(CollisionGetter.class)
public interface PreMoveCollisionMixin {
	@WrapOperation(method = "getPreMoveCollisions", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/CollisionGetter;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
	private List<VoxelShape> ringInGoodFortune$ordinaryCollisions(
			CollisionGetter level, Entity mover, AABB box, Operation<List<VoxelShape>> original) {
		if (mover instanceof ServerPlayer player && BasinHeadLandingEvents.hasProps(player.level())) {
			return EntityMovementContacts.ordinaryShapes(player.level(), player, box);
		}
		return original.call(level, mover, box);
	}
}
