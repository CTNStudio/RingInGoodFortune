package top.ctnstudio.yearecho.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.ctnstudio.yearecho.util.collision.EntityMovementContacts;

import java.util.ArrayList;
import java.util.List;

@Mixin(Entity.class)
public abstract class EntityMovementCollisionMixin {
	@Redirect(
			method = "collide",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
	private List<VoxelShape> yearEcho$entityShapes(
			Level level,
			Entity mover,
			AABB box) {
		return EntityMovementContacts.enabled(mover)
				? EntityMovementContacts.ordinaryShapes(level, mover, box)
				: level.getEntityCollisions(mover, box);
	}

	@Redirect(
			method = "collide",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 yearEcho$clipMovement(
			Entity mover,
			Vec3 motion,
			AABB box,
			Level level,
			List<VoxelShape> shapes) {
		if (!EntityMovementContacts.enabled(mover)) {
			return Entity.collideBoundingBox(mover, motion, box, level, shapes);
		}
		var contacts = EntityMovementContacts.find(mover, motion, box);
		if (contacts.isEmpty()) {
			return Entity.collideBoundingBox(mover, motion, box, level, shapes);
		}
		AABB swept = box.expandTowards(motion);
		if (mover.onGround() && motion.y <= 0) swept = swept.expandTowards(0, mover.maxUpStep(), 0);
		List<VoxelShape> obstacles = new ArrayList<>(shapes);
		var border = level.getWorldBorder();
		if (border.isInsideCloseToBorder(mover, swept)) obstacles.add(border.getCollisionShape());
		level.getBlockCollisions(mover, swept).forEach(obstacles::add);
		return EntityMovementContacts.clip(mover, motion, box, obstacles, contacts);
	}
}
