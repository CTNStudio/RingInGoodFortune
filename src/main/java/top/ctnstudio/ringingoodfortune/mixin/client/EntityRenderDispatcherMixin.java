package top.ctnstudio.ringingoodfortune.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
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

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
	@Unique
	private static final float OBB_RED = 0.0F;
	@Unique
	private static final float OBB_GREEN = 0.95F;
	@Unique
	private static final float OBB_BLUE = 1.0F;
	@Unique
	private static final float OBB_ALPHA = 1.0F;

	@Inject(method = "renderHitbox", at = @At("TAIL"))
	private static void ringInGoodFortune$renderOrientedBox(
			PoseStack poseStack, VertexConsumer buffer, Entity entity,
			float partialTick, CallbackInfo ci) {
		if (!(entity instanceof PhysicsPropEntity) && !(entity instanceof ThrownSnapCracker)) {
			return;
		}

		double originX = Mth.lerp(partialTick, entity.xOld, entity.getX());
		double originY = Mth.lerp(partialTick, entity.yOld, entity.getY());
		double originZ = Mth.lerp(partialTick, entity.zOld, entity.getZ());

		Vec3 origin = new Vec3(originX, originY, originZ);
		PoseStack.Pose pose = poseStack.last();
		for (OrientedBox part : EntityContactBoxes.at(entity, origin, partialTick).parts()) {
			ringInGoodFortune$drawPart(pose, buffer, part, origin);
		}
	}

	@Unique
	private static void ringInGoodFortune$drawPart(PoseStack.Pose pose, VertexConsumer buffer, OrientedBox obb, Vec3 origin) {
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

		ringInGoodFortune$drawEdge(pose, buffer, corners[0], corners[1], axisX);
		ringInGoodFortune$drawEdge(pose, buffer, corners[2], corners[3], axisX);
		ringInGoodFortune$drawEdge(pose, buffer, corners[4], corners[5], axisX);
		ringInGoodFortune$drawEdge(pose, buffer, corners[6], corners[7], axisX);

		ringInGoodFortune$drawEdge(pose, buffer, corners[0], corners[2], axisY);
		ringInGoodFortune$drawEdge(pose, buffer, corners[1], corners[3], axisY);
		ringInGoodFortune$drawEdge(pose, buffer, corners[4], corners[6], axisY);
		ringInGoodFortune$drawEdge(pose, buffer, corners[5], corners[7], axisY);

		ringInGoodFortune$drawEdge(pose, buffer, corners[0], corners[4], axisZ);
		ringInGoodFortune$drawEdge(pose, buffer, corners[1], corners[5], axisZ);
		ringInGoodFortune$drawEdge(pose, buffer, corners[2], corners[6], axisZ);
		ringInGoodFortune$drawEdge(pose, buffer, corners[3], corners[7], axisZ);
	}

	@Unique
	private static void ringInGoodFortune$drawEdge(
			PoseStack.Pose pose, VertexConsumer buffer, Vec3 start, Vec3 end, Vec3 normal) {
		float normalX = (float) normal.x;
		float normalY = (float) normal.y;
		float normalZ = (float) normal.z;
		buffer.vertex(pose.pose(), (float) start.x, (float) start.y, (float) start.z)
				.color(OBB_RED, OBB_GREEN, OBB_BLUE, OBB_ALPHA)
				.normal(pose.normal(), normalX, normalY, normalZ).endVertex();
		buffer.vertex(pose.pose(), (float) end.x, (float) end.y, (float) end.z)
				.color(OBB_RED, OBB_GREEN, OBB_BLUE, OBB_ALPHA)
				.normal(pose.normal(), normalX, normalY, normalZ).endVertex();
	}
}
