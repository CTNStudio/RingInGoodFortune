package io.github.ctnstudio.ringingoodfortune.mixin.client;

import io.github.ctnstudio.ringingoodfortune.common.entity.physics.PhysicsPropEntity;
import io.github.ctnstudio.ringingoodfortune.common.entity.projectile.firecracker.ThrownSnapCracker;
import io.github.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;
import io.github.ctnstudio.ringingoodfortune.util.collision.OrientedBox;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityRenderDispatcherMixin {
	@Inject(method = "showHitboxes", at = @At("TAIL"))
	private void ringInGoodFortune$renderOrientedBox(Entity entity, float partialTick, boolean server, CallbackInfo ci) {
		if (!(entity instanceof PhysicsPropEntity) && !(entity instanceof ThrownSnapCracker)) {
			return;
		}

		double originX = Mth.lerp(partialTick, entity.xOld, entity.getX());
		double originY = Mth.lerp(partialTick, entity.yOld, entity.getY());
		double originZ = Mth.lerp(partialTick, entity.zOld, entity.getZ());

		Vec3 origin = new Vec3(originX, originY, originZ);
		for (OrientedBox part : EntityContactBoxes.at(entity, origin, partialTick).parts()) {
			ringInGoodFortune$drawPart(part);
		}
	}

	@Unique
	private static void ringInGoodFortune$drawPart(OrientedBox obb) {
		Vec3 center = obb.center();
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

		for (int index = 0; index < corners.length; index++) {
			for (int bit = 1; bit <= 4; bit <<= 1) {
				if ((index & bit) == 0) Gizmos.line(corners[index], corners[index | bit], 0xFF00F2FF);
			}
		}
	}
}
