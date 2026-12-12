package top.ctnstudio.ringingoodfortune.mixin.entity;

import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.ctnstudio.ringingoodfortune.events.BasinHeadLandingEvents;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import top.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import top.ctnstudio.ringingoodfortune.util.collision.OrientedBox;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPlayerCollisionValidationMixin {
	@WrapOperation(method = "handleMovePlayer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;noCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z"))
	private boolean ringInGoodFortune$validateOldPlayerBox(
			ServerLevel level,
			Entity mover,
			AABB box,
			Operation<Boolean> original) {
		if (!BasinHeadLandingEvents.hasProps(level)) {
			return original.call(level, mover, box);
		}
		if (!level.noBlockCollision(mover, box)
				|| !EntityMovementContacts.ordinaryShapes(level, mover, box).isEmpty()) {
			return false;
		}
		OrientedBox playerBox = OrientedBox.fromAabb(box);
		for (var target : BasinHeadLandingEvents.nearby(level, box)) {
			if (EntityMovementContacts.canCollide(mover, target)
					&& playerBox.intersects(EntityContactBoxes.at(target))) {
				return false;
			}
		}
		WorldBorder border = level.getWorldBorder();
		return !border.isInsideCloseToBorder(mover, box)
				|| !Shapes.joinIsNotEmpty(border.getCollisionShape(), Shapes.create(box), BooleanOp.AND);
	}

	@WrapOperation(method = "isEntityCollidingWithAnythingNew", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/LevelReader;getPreMoveCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/phys/Vec3;)Ljava/lang/Iterable;"))
	private Iterable<VoxelShape> ringInGoodFortune$ordinaryCollisions(
			LevelReader level,
			Entity mover,
			AABB box,
			Vec3 oldPos,
			Operation<Iterable<VoxelShape>> original) {
		if (!BasinHeadLandingEvents.hasProps(mover.level())) {
			return original.call(level, mover, box, oldPos);
		}
		return Iterables.concat(EntityMovementContacts.ordinaryShapes(mover.level(), mover, box),
				level.getBlockCollisions(mover, box));
	}

	@Inject(method = "isEntityCollidingWithAnythingNew", at = @At("RETURN"), cancellable = true)
	private void ringInGoodFortune$validatePropCollisions(
			LevelReader level,
			Entity entity,
			AABB oldAABB,
			double newX, double newY, double newZ,
			CallbackInfoReturnable<Boolean> result) {
		if (!result.getReturnValueZ() && BasinHeadLandingEvents.hasProps(entity.level())) {
			AABB newBox = entity.getBoundingBox().move(newX - entity.getX(), newY - entity.getY(), newZ - entity.getZ());
			if (EntityMovementContacts.hasNewPropCollision(entity, newBox, oldAABB)) {
				result.setReturnValue(true);
			}
		}
	}
}
