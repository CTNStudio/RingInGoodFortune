package top.ctnstudio.ringingoodfortune.client.render.entity;

import top.ctnstudio.ringingoodfortune.common.resource.FireworkLocators;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import top.ctnstudio.ringingoodfortune.client.render.geo.SimpleGeoModel;
import top.ctnstudio.ringingoodfortune.common.entity.firework.FirecrackerChainEntity;
import top.ctnstudio.ringingoodfortune.util.collision.EntityContactBoxes;

public final class FirecrackerChainRenderer extends GeoEntityRenderer<FirecrackerChainEntity> {

	public FirecrackerChainRenderer(EntityRendererProvider.Context context) {
		super(context, new SimpleGeoModel<>("firecracker_chain"));
		this.shadowRadius = 0.22F;
	}

	@Override
	protected void applyRotations(
			FirecrackerChainEntity animatable,
			PoseStack poseStack,
			float ageInTicks,
			float rotationYaw,
			float partialTick) {
		double pivot = EntityContactBoxes.pivotY(animatable);
		poseStack.translate(0.0, pivot, 0.0);
		poseStack.mulPose(EntityContactBoxes.rotation(animatable, partialTick));
		poseStack.translate(0.0, -pivot, 0.0);
	}

	@Override
	public void preRender(
			PoseStack poseStack,
			FirecrackerChainEntity animatable,
			BakedGeoModel model,
			@Nullable MultiBufferSource bufferSource,
			@Nullable VertexConsumer buffer,
			boolean isReRender,
			float partialTick,
			int packedLight,
			int packedOverlay,
			float red, float green, float blue, float alpha) {
		super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
				partialTick, packedLight, packedOverlay, red, green, blue, alpha);
		int popped = animatable.getPoppedCount();
		for (int index = 0; index < FirecrackerChainEntity.STRING_CRACKER_COUNT; index++) {
			GeoBone bone = model.getBone(FireworkLocators.segment(index)).orElse(null);
			if (bone != null) {
				bone.setHidden(index < popped);
			}
		}
	}
}
