package top.ctnstudio.ringingoodfortune.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import top.ctnstudio.ringingoodfortune.util.collision.EntityMovementContacts;
import top.ctnstudio.ringingoodfortune.util.collision.OrientedBox;

import java.util.List;

@Mixin(Entity.class)
public abstract class EntityMovementCollisionMixin {
	@Shadow
	private static List<VoxelShape> collectColliders(
			Entity source,
			Level level,
			List<VoxelShape> entityColliders,
			AABB boundingBox) {
		throw new AssertionError();
	}

	@WrapOperation(
			method = "collide",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
	private List<VoxelShape> ringInGoodFortune$entityShapes(
			Level level,
			Entity mover,
			AABB box,
			Operation<List<VoxelShape>> original) {
		return EntityMovementContacts.enabled(mover)
				? EntityMovementContacts.ordinaryShapes(level, mover, box)
				: original.call(level, mover, box);
	}

	@WrapOperation(
			method = "collide",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 ringInGoodFortune$clipMovement(
			Entity source,
			Vec3 movement,
			AABB boundingBox,
			Level level,
			List<VoxelShape> entityColliders,
			Operation<Vec3> original,
			@Share("propContacts") LocalRef<List<OrientedBox>> shared) {
		if (!EntityMovementContacts.enabled(source)) {
			return original.call(source, movement, boundingBox, level, entityColliders);
		}
		var contacts = EntityMovementContacts.find(source, movement, boundingBox);
		if (contacts.isEmpty()) {
			return original.call(source, movement, boundingBox, level, entityColliders);
		}
		shared.set(contacts);
		return EntityMovementContacts.clip(source, movement, boundingBox,
				collectColliders(source, level, entityColliders, boundingBox.expandTowards(movement)), contacts);
	}

	@WrapOperation(
			method = "collide",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/Entity;collectCandidateStepUpHeights(Lnet/minecraft/world/phys/AABB;Ljava/util/List;FF)[F"))
	private float[] ringInGoodFortune$propStepHeights(
			AABB boundingBox,
			List<VoxelShape> colliders,
			float maxStepHeight,
			float stepHeightToSkip,
			Operation<float[]> original,
			@Share("propContacts") LocalRef<List<OrientedBox>> shared) {
		float[] heights = original.call(boundingBox, colliders, maxStepHeight, stepHeightToSkip);
		List<OrientedBox> contacts = shared.get();
		return contacts == null ? heights
				: EntityMovementContacts.stepHeights((Entity) (Object) this, boundingBox, maxStepHeight, stepHeightToSkip, heights, contacts);
	}

	@WrapOperation(
			method = "collide",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/Entity;collideWithShapes(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 ringInGoodFortune$clipStep(
			Vec3 movement,
			AABB boundingBox,
			List<VoxelShape> shapes,
			Operation<Vec3> original,
			@Share("propContacts") LocalRef<List<OrientedBox>> shared) {
		Entity mover = (Entity) (Object) this;
		List<OrientedBox> contacts = shared.get();
		if (contacts == null) {
			return original.call(movement, boundingBox, shapes);
		}
		return EntityMovementContacts.clip(mover, movement, boundingBox, shapes, contacts);
	}
}
