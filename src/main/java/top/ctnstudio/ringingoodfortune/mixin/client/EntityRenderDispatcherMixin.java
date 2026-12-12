package top.ctnstudio.ringingoodfortune.mixin.client;

import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import top.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import top.ctnstudio.ringingoodfortune.util.collision.OrientedBox;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityRenderDispatcherMixin {
	@Unique
	private static final int OBB_COLOR = 0xFF00F2FF;

	@Inject(method = "showHitboxes", at = @At("TAIL"))
	private static void ringInGoodFortune$renderOrientedBox(
			Entity entity,
			float partialTicks,
			boolean isServerEntity,
			CallbackInfo ci) {
		if (!(entity instanceof PhysicsPropEntity) && !(entity instanceof ThrownSnapCracker)) {
			return;
		}

		Vec3 origin = entity.getPosition(partialTicks);
		for (OrientedBox part : EntityContactBoxes.at(entity, origin, partialTicks).parts()) {
			ringInGoodFortune$drawPart(part, origin);
		}
	}

	@Unique
	private static void ringInGoodFortune$drawPart(OrientedBox obb, Vec3 origin) {
		Vec3 center = obb.center().subtract(origin);
		Vec3 axisX = obb.axisX();
		Vec3 axisY = obb.axisY();
		Vec3 axisZ = obb.axisZ();
		Vec3 halfX = axisX.scale(obb.halfExtents().x);
		Vec3 halfY = axisY.scale(obb.halfExtents().y);
		Vec3 halfZ = axisZ.scale(obb.halfExtents().z);

		Vec3[] corners = {
				center.subtract(halfX).subtract(halfY).subtract(halfZ),
				center.add(halfX).subtract(halfY).subtract(halfZ),
				center.subtract(halfX).add(halfY).subtract(halfZ),
				center.add(halfX).add(halfY).subtract(halfZ),
				center.subtract(halfX).subtract(halfY).add(halfZ),
				center.add(halfX).subtract(halfY).add(halfZ),
				center.subtract(halfX).add(halfY).add(halfZ),
				center.add(halfX).add(halfY).add(halfZ)
		};

		ringInGoodFortune$drawEdge(origin, corners[0], corners[1]);
		ringInGoodFortune$drawEdge(origin, corners[2], corners[3]);
		ringInGoodFortune$drawEdge(origin, corners[4], corners[5]);
		ringInGoodFortune$drawEdge(origin, corners[6], corners[7]);

		ringInGoodFortune$drawEdge(origin, corners[0], corners[2]);
		ringInGoodFortune$drawEdge(origin, corners[1], corners[3]);
		ringInGoodFortune$drawEdge(origin, corners[4], corners[6]);
		ringInGoodFortune$drawEdge(origin, corners[5], corners[7]);

		ringInGoodFortune$drawEdge(origin, corners[0], corners[4]);
		ringInGoodFortune$drawEdge(origin, corners[1], corners[5]);
		ringInGoodFortune$drawEdge(origin, corners[2], corners[6]);
		ringInGoodFortune$drawEdge(origin, corners[3], corners[7]);
	}

	@Unique
	private static void ringInGoodFortune$drawEdge(Vec3 origin, Vec3 start, Vec3 end) {
		Gizmos.line(origin.add(start), origin.add(end), OBB_COLOR);
	}
}
